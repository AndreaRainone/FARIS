package it.unisa.nc13.faris.client.navigazione;

import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Modality;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.net.URL;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Implementazione JavaFX di {@link VisualizzatoreSchermate}.
 *
 * <p>Risolve le viste tramite {@link RegistroViste}, istanzia i controller tramite {@link FactoryControllerVista},
 * applica il foglio di stile globale e garantisce il rilascio singolo e sicuro delle risorse del controller {@link Rilasciabile}</p>
 *
 * @author Andrea Rainone
 * @version 1.0
 * @since 1.0
 */
public class VisualizzatoreFx implements VisualizzatoreSchermate{

    private static final Logger LOG = LoggerFactory.getLogger(VisualizzatoreFx.class);
    private static final String CSS_FARIS = "/css/faris.css";
    private static final double LARGHEZZA_INIZIALE = 1120;
    private static final double ALTEZZA_INIZIALE = 720;

    private final Stage stagePrimario;
    private final RegistroViste registroViste;
    private final FactoryControllerVista factoryController;
    private final Dialoghi dialoghi;

    private Object controllerPrimario;
    private final Map<Class<? extends Destinazione>, FinestraSecondaria> secondarieAperte = new HashMap<>();

    /**
     * Crea il visualizzatore legato allo stage primario dell'applicazione
     *
     * @param stagePrimario stage principale creato da JavaFx
     * @param registroViste mappatura tra destinazione e configurazioni vista
     * @param factoryController factory per l'iniezione delle dipendenze nei controller
     * @param dialoghi servizio dialoghi per segnalare eventuali errori di caricamento
     */
    public VisualizzatoreFx(Stage stagePrimario, RegistroViste registroViste, FactoryControllerVista factoryController, Dialoghi dialoghi){
        this.stagePrimario = Objects.requireNonNull(stagePrimario, "Stage Primario non può essere null");
        this.registroViste = Objects.requireNonNull(registroViste, "Il registro viste non può essere null");
        this.factoryController = Objects.requireNonNull(factoryController, "Il factory controller non può essere null");
        this.dialoghi = Objects.requireNonNull(dialoghi, "Dialoghi non può essere null");
    }

    @Override
    public void mostra(Destinazione destinazione){
        Objects.requireNonNull(destinazione, "Destinazione non può essere null");
        eseguiSuFx(() ->{
            ConfigurazioneVista config = registroViste.risolvi(destinazione);
            switch (config.modalita()){
                case PRIMARIA -> mostraPrimaria(destinazione, config);
                case SECONDARIA_NON_MODALE -> mostraSecondaria(destinazione, config, Modality.NONE);
                case MODALE -> mostraSecondaria(destinazione, config, Modality.WINDOW_MODAL);
            }
        });
    }

    @Override
    public void chiudiFinestra(Class<? extends Destinazione> tipo){
        Objects.requireNonNull(tipo, "Tipo destinazione non può essere null");
        eseguiSuFx(() -> {
            FinestraSecondaria finestra = secondarieAperte.remove(tipo);
            if(finestra != null){
                rilasciaSeSupportato(finestra.controller());
                finestra.stage().close();
            }
        });
    }

    @Override
    public void chiudiFinestreSecondarie(){
        eseguiSuFx(() -> {
            List<FinestraSecondaria> daChiudere = List.copyOf(secondarieAperte.values());
            secondarieAperte.clear();
            for(FinestraSecondaria finestra : daChiudere){
                rilasciaSeSupportato(finestra.controller());
                finestra.stage().close();
            }
        });
    }

    @Override
    public void chiudiTutto(){
        eseguiSuFx(() -> {
            chiudiFinestreSecondarie();
            rilasciaSeSupportato(controllerPrimario);
            controllerPrimario = null;
        });
    }

    private void mostraPrimaria(Destinazione destinazione, ConfigurazioneVista config){
        try{
            VistaCaricata vista = caricaFxml(destinazione, config);

            rilasciaSeSupportato(controllerPrimario);
            controllerPrimario = vista.controller();

            Scene scena = stagePrimario.getScene();
            if(scena == null){
                scena = new Scene(vista.root(), LARGHEZZA_INIZIALE, ALTEZZA_INIZIALE);
                applicaCss(scena);
                stagePrimario.setScene(scena);
            }else{
                scena.setRoot(vista.root());
            }

            stagePrimario.setTitle(config.titolo());
            if(!stagePrimario.isShowing()){
                stagePrimario.centerOnScreen();
                stagePrimario.show();
            }
        } catch (IOException | RuntimeException ex){
            LOG.error("Errore nel caricamento della destinazione {}", destinazione, ex);
            dialoghi.mostraErrore("Errore caricamento vista", "Impossibile aprire la schermata " + config.titolo() + ".");
        }
    }

    private void mostraSecondaria(Destinazione destinazione, ConfigurazioneVista config, Modality modalita){
        Class<? extends Destinazione> chiave = destinazione.getClass();
        FinestraSecondaria esistente = secondarieAperte.get(chiave);
        if(esistente != null && esistente.stage().isShowing()){
            try {
                aggiornaSeSupportato(esistente.controller(), destinazione);
            }catch (RuntimeException ex){
                LOG.error("Errore nell'aggiornamento della finestra{}", destinazione, ex);
                dialoghi.mostraErrore("Errore aggiornamento finestra", "Impossibile aggiornare la finestra " + config.titolo() + ".");
                return;
            }
            esistente.stage().setTitle(config.titolo());
            esistente.stage().toFront();
            esistente.stage().requestFocus();
            return;
        }

        try{
            VistaCaricata vista = caricaFxml(destinazione, config);

            Stage stageSecondario = new Stage();
            stageSecondario.initOwner(stagePrimario);
            stageSecondario.initModality(modalita);
            stageSecondario.setTitle(config.titolo());

            Scene scena = new Scene(vista.root());
            applicaCss(scena);
            stageSecondario.setScene(scena);

            FinestraSecondaria registrata = new FinestraSecondaria(stageSecondario, vista.controller());
            secondarieAperte.put(chiave, registrata);

            stageSecondario.setOnHidden(event -> {
                FinestraSecondaria rimossa = secondarieAperte.remove(chiave);
                if(rimossa != null){
                    rilasciaSeSupportato(rimossa.controller());
                }
            });

            stageSecondario.centerOnScreen();
            stageSecondario.show();
        } catch (IOException | RuntimeException ex){
            LOG.error("Errore nell'apertura della finestra secondaria {}", destinazione, ex);
            dialoghi.mostraErrore("Errore apertura finestra", "Impossibile aprire la finestra " + config.titolo() + ".");
        }
    }

    private VistaCaricata caricaFxml(Destinazione destinazione, ConfigurazioneVista config) throws IOException{
        URL risorsa = getClass().getResource(config.percorsoFXML());
        if(risorsa == null){
            throw new IOException("Risorsa FXML non trovata: " + config.percorsoFXML());
        }
        FXMLLoader loader = new FXMLLoader(risorsa);
        loader.setControllerFactory(tipo -> factoryController.crea(tipo, destinazione));
        Parent root = loader.load();
        return new VistaCaricata(root, loader.getController());
    }

    private void applicaCss(Scene scena){
        URL css = getClass().getResource(CSS_FARIS);
        if(css != null){
            scena.getStylesheets().add(css.toExternalForm());
        }else{
            LOG.warn("Foglio di stile {} non trovato nel classpath", CSS_FARIS);
        }
    }

    @SuppressWarnings("unchecked")
    private <D extends Destinazione> void aggiornaSeSupportato(Object controller, Destinazione destinazione){
        if(!(controller instanceof RiceveDestinazione<?> ricevente)){
            return;
        }
        RiceveDestinazione<D> tipizzato = (RiceveDestinazione<D>) ricevente;
        Class<D> atteso = tipizzato.tipoDestinazione();
        if(!atteso.isInstance(destinazione)){
            throw new IllegalArgumentException(
                    "Destinazione non compatibile per " + controller.getClass().getSimpleName()
                    + ": attesa " + atteso.getSimpleName()
                    + ", ricevuta " + destinazione.getClass().getSimpleName()
            );
        }
        tipizzato.aggiorna(atteso.cast(destinazione));
    }

    private void rilasciaSeSupportato(Object controller){
        if(controller instanceof Rilasciabile rilasciabile){
            try{
                rilasciabile.rilascia();
            } catch (RuntimeException ex){
                LOG.warn("Errore durante il rilascio del controller {}", controller.getClass().getSimpleName(), ex);
            }
        }
    }

    private void eseguiSuFx(Runnable azione){
        if(Platform.isFxApplicationThread()){
            azione.run();
        } else{
            Platform.runLater(azione);
        }
    }

    private record VistaCaricata(Parent root, Object controller){}

    private record FinestraSecondaria(Stage stage, Object controller) {}

}
