package it.unisa.nc13.faris.client.app;

import it.unisa.nc13.faris.client.navigazione.Dialoghi;
import it.unisa.nc13.faris.common.exception.*;
import javafx.application.Platform;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.reflect.InvocationTargetException;
import java.util.Objects;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Executor;

/**
 * Gestore globale delle eccezioni lato client ({@code DG_04}, {@code DG_07}, {@code RNF_AF_03}).
 *
 * <p>Intercetta sia le eccezioni non catturate sui thread JVM/JavaFX sia gli errori
 * provenienti dalle operazioni asincrone, registra i dettagli nel file di log senza
 * esporre stack trace all'utente e notifica la UI sempre sul thread grafico.</p>
 *
 * @author Andrea Rainone
 * @version 1.0
 * @since 1.0
 */
public class GestoreEccezioniClient implements Thread.UncaughtExceptionHandler {

    private static final Logger LOG = LoggerFactory.getLogger(GestoreEccezioniClient.class);
    private static final int MAX_PROFONDITA_UNWRAP = 20;

    private final Dialoghi dialoghi;
    private final Runnable onSessioneScaduta;
    private final Executor uiExecutor;

    /**
     * Crea il gestore configurato per l'esecuzione desktop JavaFX.
     *
     * @param dialoghi          servizio dialoghi UI per notificare l'utente
     * @param onSessioneScaduta azione opzionale eseguita sul thread FX su {@link SessioneScadutaException}
     * @return istanza pronta per l'applicazione JavaFX
     */
    public static GestoreEccezioniClient perJavaFx(Dialoghi dialoghi, Runnable onSessioneScaduta){
        Executor fxExecutor = azione -> {
            if(Platform.isFxApplicationThread()){
                azione.run();
            }else{
                Platform.runLater(azione);
            }
        };
        return new GestoreEccezioniClient(dialoghi, onSessioneScaduta, fxExecutor);
    }

    /**
     * Costruttore con {@link Executor} UI iniettabile (es. {@code Runnable::run} nei test unitari).
     *
     * @param dialoghi          servizio dialoghi UI
     * @param onSessioneScaduta azione opzionale in caso di sessione scaduta
     * @param uiExecutor        esecutore del thread grafico
     */
    public GestoreEccezioniClient(Dialoghi dialoghi, Runnable onSessioneScaduta, Executor uiExecutor){
        this.dialoghi = Objects.requireNonNull(dialoghi, "Dialoghi non può essere null");
        this.onSessioneScaduta = (onSessioneScaduta != null) ? onSessioneScaduta : () -> {};
        this.uiExecutor = Objects.requireNonNull(uiExecutor, "UIExecutor non può essere null");
    }

    /** Registra questo gestore sia come default globale della JVM sia sul thread corrente */
    public void installa(){
        Thread.setDefaultUncaughtExceptionHandler(this);
        Thread.currentThread().setUncaughtExceptionHandler(this);
    }

    @Override
    public void uncaughtException(Thread thread, Throwable errore){
        String nomeThread = (thread != null) ? thread.getName() : "sconosciuto";
        gestisci(errore, "Eccezione non catturata sul thread [" + nomeThread + "]");
    }

    /**
     * Gestisce un'eccezione proveniente da un ViewModel o da un task asincrono
     *
     * @param errore eccezione verificatasi
     */
    public void gestisci(Throwable errore){
        gestisci(errore, "Errore applicativo intercettato");
    }

    public void gestisci(Throwable erroreOriginale, String contesto){
        Throwable causa = estraiCausaReale(erroreOriginale);
        if(causa == null){
            LOG.error("{}: eccezione nulla ricevuta", contesto);
            eseguiSuUiSicuro(() -> dialoghi.mostraErrore("Errore imprevisto", "Si è verificato un errore interno"));
            return;
        }
        if(causa instanceof VirtualMachineError){
            LOG.error("{}: errore critico JVM", contesto, causa);
            return;
        }

        tracciaSuLog(contesto, causa);

        eseguiSuUiSicuro(() -> {
            if(causa instanceof SessioneScadutaException){
                onSessioneScaduta.run();
            }
            dialoghi.mostraErrore(causa);
        });
    }

    private void eseguiSuUiSicuro(Runnable azione){
        uiExecutor.execute(() -> {
            try{
                azione.run();
            } catch (Throwable ex){
                LOG.error("Errore durante la notifica UI di un'eccezione", ex);
            }
        });
    }

    private void tracciaSuLog(String contesto, Throwable causa){
        if(isAnomaliaDominioAttesa(causa)){
            FarisException fx = (FarisException) causa;
            LOG.warn("{} [{}]: {}", contesto, fx.getCodiceErrore(), fx.getMessage());
        }else if(causa instanceof FarisException fx){
            LOG.error("{} [{}]: {}", contesto, fx.getCodiceErrore(), fx.getMessage(), causa);
        }else{
            LOG.error("{}: errore imprevisto", contesto, causa);
        }
    }

    private boolean isAnomaliaDominioAttesa(Throwable errore){
        return errore instanceof ValidazioneException
                || errore instanceof AutenticazioneException
                || errore instanceof AutorizzazioneException
                || errore instanceof ConflittoDatiException
                || errore instanceof RisorsaNonTrovataException
                || errore instanceof TokenNonValidoException
                || errore instanceof FeedNonValidoException
                || errore instanceof OfflineModeException
                || errore instanceof SessioneScadutaException;
    }

    private Throwable estraiCausaReale(Throwable errore){
        Throwable corrente = errore;
        int profondita = 0;
        while((corrente instanceof CompletionException
                || corrente instanceof ExecutionException
                || corrente instanceof InvocationTargetException)
                && corrente.getCause() != null
                && corrente.getCause() != corrente
                && profondita < MAX_PROFONDITA_UNWRAP){
            corrente = corrente.getCause();
            profondita++;
        }
        return corrente;
    }

}
