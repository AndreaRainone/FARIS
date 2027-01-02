package it.unisa.nc13.faris.client.app;

import it.unisa.nc13.faris.client.app.segnaposto.BachecaSegnapostoController;
import it.unisa.nc13.faris.client.app.segnaposto.LoginSegnapostoController;
import it.unisa.nc13.faris.client.gac.application.LLMPort;
import it.unisa.nc13.faris.client.mock.FakeArchivioPort;
import it.unisa.nc13.faris.client.mock.FakeLLMPort;
import it.unisa.nc13.faris.client.navigazione.*;
import it.unisa.nc13.faris.client.per.application.ArchivioPort;
import it.unisa.nc13.faris.client.per.application.ConnettivitaChecker;
import it.unisa.nc13.faris.client.per.storage.ConnettivitaCheckerHttp;
import it.unisa.nc13.faris.client.shared.async.EsecutoreAsincrono;
import it.unisa.nc13.faris.client.shared.async.EsecutoreAsincronoFx;
import it.unisa.nc13.faris.client.shared.config.CaricatoreConfigurazioneClient;
import it.unisa.nc13.faris.client.shared.config.ConfigurazioneClient;
import it.unisa.nc13.faris.common.domain.Ruolo;
import it.unisa.nc13.faris.common.dto.auth.SessioneDTO;
import javafx.application.Application;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

public class FarisFxApplication extends Application {

    private static final Logger LOG = LoggerFactory.getLogger(FarisFxApplication.class);
    private static final double MIN_LARGHEZZA = 960;
    private static final double MIN_ALTEZZA = 640;

    private Navigatore navigatore;
    private LLMPort llmPort;
    private ConnettivitaChecker connettivitaChecker;

    private EsecutoreAsincrono esecutoreAsincrono;
    private GestoreEccezioniClient gestoreEccezioni;

    private final AtomicBoolean risorseRilasciate = new AtomicBoolean(false);
    private ConfigurazioneClient configurazione;

    @Override
    public void start(Stage primaryStage){

        LOG.info("Avvio client desktop FARIS");

        primaryStage.setMinWidth(MIN_LARGHEZZA);
        primaryStage.setMinHeight(MIN_ALTEZZA);

        Dialoghi dialoghi = new DialoghiFx(() -> primaryStage);

        // CONTROLLO CARICAMENTO CONFIGURAZIONE CLIENT
        try{
            this.configurazione = CaricatoreConfigurazioneClient.carica();
            LOG.info(
                    "Configurazione client caricata: server={}, ollama={}, modello={}, sync={}m",
                    configurazione.serverBaseUrl(),
                    configurazione.ollamaBaseUrl(),
                    configurazione.ollamaModel(),
                    configurazione.intervalloCopiaLocale().toMinutes()
            );
        }catch (RuntimeException ex){
            LOG.error("Configurazione client non valida", ex);
            dialoghi.mostraErrore("Errore di configurazione", "Impossibile avviare FARIS: verifica il file config.properties (" + ex.getMessage() + ").");
            return;
        }

        //Porte applicative: cambiare i mock con le implementazioni appena PER e GAC sono pronte
        ArchivioPort archivioPort = new FakeArchivioPort();
        this.llmPort = new FakeLLMPort();

        //stato di sessione provvisorio (da sostituire dopo aver implementato "AutenticazioneService")
        AtomicReference<SessioneDTO> sessioneCorrente = new AtomicReference<>();

        RegistroViste registroViste = new RegistroVisteFaris();
        FabbricaController fabbricaController = new FabbricaController();
        VisualizzatoreSchermate visualizzatore = new VisualizzatoreFx(
                primaryStage,
                registroViste,
                fabbricaController,
                dialoghi
        );

        GuardiaNavigazione guardiaSessione = new GuardiaSessione(
                () -> {
                    SessioneDTO s = sessioneCorrente.get();
                    return s != null && archivioPort.verificaValiditaSessione(s.tokenSessione());
                },
                new Destinazione.Login(),
                () -> {
                    sessioneCorrente.set(null);
                    dialoghi.mostraAvviso("Sessione richiesta", "Effettua l'accesso per continuare.");
                }
        );

        GuardiaNavigazione guardiaSoloEsperto = new GuardiaSoloEsperto(
                () -> {
                    SessioneDTO s = sessioneCorrente.get();
                    return s != null && s.ruolo() == Ruolo.ESPERTO;
                },
                () -> dialoghi.mostraAvviso(
                        "Accesso riservato",
                        "La gestione delle note editoriali è riservata agli utenti con ruolo Esperto."
                )
        );

        this.navigatore = new NavigatoreConGuardie(visualizzatore, List.of(guardiaSessione, guardiaSoloEsperto));

        this.gestoreEccezioni = GestoreEccezioniClient.perJavaFx(dialoghi, () -> {
            if (sessioneCorrente.get() != null){
                sessioneCorrente.set(null);
                navigatore.chiudiFinestreSecondarie();
                navigatore.vaiA(new Destinazione.Login());
            }
        });

        this.gestoreEccezioni.installa();
        this.esecutoreAsincrono = EsecutoreAsincronoFx.perJavaFx(gestoreEccezioni::gestisci, gestoreEccezioni);

        this.connettivitaChecker = ConnettivitaCheckerHttp.daConfigurazione(configurazione, esecutoreAsincrono);

        registraControllerSegnaposto(fabbricaController, archivioPort, sessioneCorrente, dialoghi);

        primaryStage.setOnCloseRequest(event -> rilasciaRisorse());
        navigatore.vaiA(new Destinazione.Login());

        avviaVerificaConnettivitaIniziale();
    }

    private void avviaVerificaConnettivitaIniziale(){
        esecutoreAsincrono.esegui(
                connettivitaChecker::verificaRaggiungibilita,
                online -> LOG.info("Verifica connettività iniziale completata: modalità {}", Boolean.TRUE.equals(online) ? "ONLINE" : "OFFLINE")
        );
    }

    private void registraControllerSegnaposto(FabbricaController fabbrica, ArchivioPort archivioPort, AtomicReference<SessioneDTO> sessioneCorrente, Dialoghi dialoghi){
        fabbrica.registra(LoginSegnapostoController.class, () -> new LoginSegnapostoController(archivioPort, sessioneCorrente, navigatore, dialoghi));
        fabbrica.registra(BachecaSegnapostoController.class, () -> new BachecaSegnapostoController(archivioPort, sessioneCorrente, navigatore, dialoghi));
    }

    @Override
    public void stop(){
        rilasciaRisorse();
        LOG.info("Client FARIS terminato correttamente.");
    }

    private void rilasciaRisorse(){
        if (!risorseRilasciate.compareAndSet(false, true)){
            return;
        }
        if(connettivitaChecker != null){
            try{
                connettivitaChecker.arresta();
            }catch (RuntimeException ex){
                LOG.warn("Errore durante l'arresto di ConnettivitaChecker", ex);
            }
        }
        if(llmPort != null){
            try{
                llmPort.interrompiGenerazione();
            } catch (RuntimeException ex){
                LOG.warn("Errore durante interruzione LLM in chiusura", ex);
            }
        }
        if(navigatore != null){
            navigatore.chiudiTutto();
        }

        if(esecutoreAsincrono != null){
            try{
                esecutoreAsincrono.arresta();
            }catch (RuntimeException ex){
                LOG.warn("Errore durante l'arresto dell'esecutore asincrono", ex);
            }
        }
    }


}
