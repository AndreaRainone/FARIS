package it.unisa.nc13.faris.client.shared.async;

import dev.langchain4j.internal.VirtualThreadUtils;
import javafx.application.Platform;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;
import java.util.Objects;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * Implementazione di {@link EsecutoreAsincrono} basata su pool di thread daemon
 * e dispatch verso il JavaFX Application Thread.
 *
 * @author Andrea Rainone
 * @version 1.0
 * @since 1.0
 */
public class EsecutoreAsincronoFx implements EsecutoreAsincrono{

    private static final Logger LOG = LoggerFactory.getLogger(EsecutoreAsincronoFx.class);
    private static final int WORKER_PREDEFINITI = 4;
    private static final int SCHEDULER_PREDEFINITI = 2;
    private static final long TIMEOUT_ARRESTO_SECONDI = 3;

    private final ExecutorService workerPool;
    private final ScheduledExecutorService schedulerPool;
    private final Executor uiExecutor;
    private final Consumer<Throwable> gestoreErroriPredefinito;

    /**
     * Crea un esecutore configurato per l'ambiente desktop JavaFX
     *
     * @param gestoreErroriPredefinito gestore invocato per errori non gestiti localmente
     * @param uncaughtHandler handler assegnato ai thread daemon creati dal pool
     *
     * @return istanza pronta all'uso per il client JavaFX
     */
    public static EsecutoreAsincronoFx perJavaFx(Consumer<Throwable> gestoreErroriPredefinito, Thread.UncaughtExceptionHandler uncaughtHandler){
        Executor fxExecutor = azione -> {
            if(Platform.isFxApplicationThread()){
                azione.run();
            }else {
                Platform.runLater(azione);
            }
        };
        return new EsecutoreAsincronoFx(
                Executors.newFixedThreadPool(WORKER_PREDEFINITI, creaThreadFactory("faris-worker-", uncaughtHandler)),
                Executors.newScheduledThreadPool(SCHEDULER_PREDEFINITI, creaThreadFactory("faris-scheduler-", uncaughtHandler)),
                fxExecutor, gestoreErroriPredefinito
        );
    }

    /**
     * Costruttore parametrizzato per iniettare pool ed esecutore UI sui test unitari.
     *
     * @param workerPool pool dedicato a operazioni asincrone puntuali
     * @param schedulerPool pool dedicato a polling e attività periodiche
     * @param uiExecutor esecutore incaricato di aggiornare la UI
     * @param gestoreErroriPredefinito gestore globale di fallback per le eccezioni
     */
    public EsecutoreAsincronoFx(ExecutorService workerPool, ScheduledExecutorService schedulerPool, Executor uiExecutor, Consumer<Throwable> gestoreErroriPredefinito){
        this.workerPool = Objects.requireNonNull(workerPool, "WorkerPool non può essere null");
        this.schedulerPool = Objects.requireNonNull(schedulerPool, "SchedulerPool non può essere null");
        this.uiExecutor = Objects.requireNonNull(uiExecutor, "uiExecutor non può essere null");
        this.gestoreErroriPredefinito = Objects.requireNonNull(gestoreErroriPredefinito, "gestoreErroriPredefinito non può essere null");
    }

    /**
     * Esegue un'operazione con risultato in background e consegna esito o l'errore sul thread dell'interfaccia grafica
     *
     * @param azioneBackground bloccante (REST, SQLite, LLM)
     * @param onSuccesso       callback invocata sul thread UI con il risultato (può essere {@code null})
     * @param onErrore         callback invocata sul thread UI in caso di eccezione; se {@code null}
     * @return handle per annullare l'attività
     */
    @Override
    public <T> AttivitaCancellabile esegui(Supplier<T> azioneBackground, Consumer<T> onSuccesso, Consumer<Throwable> onErrore) {
        Objects.requireNonNull(azioneBackground, "AzioneBackground non può essere null");
        AtomicBoolean annullata = new AtomicBoolean(false);
        try{
            Future<?> future = workerPool.submit(() -> {
                if(annullata.get()){
                    return;
                }
                try{
                    T risultato = azioneBackground.get();
                    if(annullata.get() || Thread.interrupted()){
                        return;
                    }
                    if(onSuccesso != null){
                        eseguiSuUi(() -> {
                            if(!annullata.get()){
                                onSuccesso.accept(risultato);
                            }
                        });
                    }
                }catch (Throwable errore){
                    if(errore instanceof VirtualMachineError vmError){
                        throw vmError;
                    }
                    if(annullata.get() || Thread.interrupted() || isInterruzione(errore)) {
                        return;
                    }
                    gestisciErrore(errore, onErrore, annullata);
                }
            });
            return () -> {
                annullata.set(true);
                future.cancel(true);
            };
        } catch (RejectedExecutionException ex){
            LOG.debug("Task asincrono ignorato: esecutore già in arresto");
            return () -> {};
        }
    }

    /**
     * Esegue un'operazione senza valore di ritorno in background
     *
     * @param azioneBackground operazione bloccante da eseguire
     * @param onSuccesso       callback invocata sul thread UI al completamento, può essere {@code null}
     * @param onErrore         callback invocata sul thread UI in caso di eccezione, se {@code null}
     * @return handle per annullare l'attività
     */
    @Override
    public AttivitaCancellabile eseguiAzione(Runnable azioneBackground, Runnable onSuccesso, Consumer<Throwable> onErrore) {
        Objects.requireNonNull(azioneBackground, "AzioneBackground non può essere null");
        return esegui(
                () -> {
                    azioneBackground.run();
                    return null;
                },
                (onSuccesso != null) ? ignored -> onSuccesso.run() : null,
                onErrore
        );
    }

    /**
     * Pianifica un'attività periodica in background con callback opzionale sul thread UI in caso di errore.
     *
     * @param azione          operazione periodica da eseguire
     * @param ritardoIniziale attesa prima della prima esecuzione (deve essere {@code >= 0}
     * @param periodo         intervallo fisso tra la fine di un'esecuzione e l'inizio della successiva ({@code > 0})
     * @param onErrore        callback opzionale sul thread UI; se {@code null} l'errore viene solo registrato su uno
     * @return handle per interrompere la pianificazione
     */
    @Override
    public AttivitaCancellabile pianificaPeriodico(Runnable azione, Duration ritardoIniziale, Duration periodo, Consumer<Throwable> onErrore) {
        Objects.requireNonNull(azione, "Azione non può essere null");
        Objects.requireNonNull(ritardoIniziale, "RitardoIniziale non può essere null");
        Objects.requireNonNull(periodo, "Periodo non può essere null");
        if(ritardoIniziale.isNegative() || periodo.isNegative() || periodo.isZero()){
            throw new IllegalArgumentException("ritardo iniziale deve essere >= 0 e periodo deve essere > 0");
        }

        AtomicBoolean annullata = new AtomicBoolean(false);
        try{
            ScheduledFuture<?> future = schedulerPool.scheduleWithFixedDelay(() -> {
                if(annullata.get()){
                    return;
                }
                try{
                    azione.run();
                }catch (Throwable errore){
                    if(errore instanceof VirtualMachineError vmError){
                        throw vmError;
                    }
                    if(annullata.get() || Thread.interrupted() || isInterruzione(errore)){
                        return;
                    }
                    // Non propaga l'eccezione per mantenere attivi i cicli futuri dello scheduler
                    if(onErrore != null){
                        LOG.warn("Errore durante l'esecuzione del task periodico: {}", errore.getMessage());
                        eseguiSuUi(() -> {
                            if(!annullata.get()) {
                                onErrore.accept(errore);
                            }
                        });
                    } else{
                        LOG.error("Errore durante l'esecuzione del task periodico", errore);
                    }
                }
            }, ritardoIniziale.toMillis(), periodo.toMillis(), TimeUnit.MILLISECONDS);

            return () -> {
                annullata.set(true);
                future.cancel(true);
            };
        } catch (RejectedExecutionException ex){
            LOG.debug("Task periodico ignorato: scheduler già in arresto");
            return () -> {};
        }
    }

    /**
     * Esegue un aggiornamento direttamente sul thread UI (es. ricevendo chunks come risposta dell'LLM)
     *
     * @param azioneUi azione da eseguire sul thread UI
     */
    @Override
    public void eseguiSuUi(Runnable azioneUi) {
        Objects.requireNonNull(azioneUi, "AzioneUI non può essere null");
        uiExecutor.execute(() -> {
            try{
                azioneUi.run();
            } catch (Throwable errore){
                if(errore instanceof VirtualMachineError vmError){
                    throw vmError;
                }
                gestoreErroriPredefinito.accept(errore);
            }
        });
    }

    /**
     * Arresta ordinatamente i pool di thread interni durante la chiusura dell'applicazione ({@code UCBC_02})
     */
    @Override
    public void arresta() {
        arrestaPool(schedulerPool, "scheduler");
        arrestaPool(workerPool, "worker");
    }

    private void gestisciErrore(Throwable errore, Consumer<Throwable> onErrore, AtomicBoolean annullata){
        if(onErrore != null){
            eseguiSuUi(() -> {
                if(!annullata.get()){
                    onErrore.accept(errore);
                }
            });
        }else{
            gestoreErroriPredefinito.accept(errore);
        }
    }

    private boolean isInterruzione(Throwable errore){
        Throwable corrente = errore;
        int profondita = 0;
        while (corrente != null && profondita < 20){
            if(corrente instanceof InterruptedException || corrente instanceof CancellationException){
                return true;
            }
            Throwable prossima = corrente.getCause();
            corrente = (prossima != corrente) ? prossima : null;
            profondita++;
        }
        return false;
    }

    private void arrestaPool(ExecutorService pool, String nome){
        pool.shutdown();
        try{
            if(!pool.awaitTermination(TIMEOUT_ARRESTO_SECONDI, TimeUnit.SECONDS)){
                pool.shutdownNow();
            }
        }catch (InterruptedException ex){
            pool.shutdownNow();
            Thread.currentThread().interrupt();
            LOG.warn("Arresto del pool {} interrotto", nome, ex);
        }
    }

    private static ThreadFactory creaThreadFactory(String prefisso, Thread.UncaughtExceptionHandler uncaughtHandler){
        AtomicInteger contatore = new AtomicInteger(1);
        return runnable -> {
            Thread thread = new Thread(runnable, prefisso + contatore.getAndIncrement());
            thread.setDaemon(true);
            if(uncaughtHandler != null){
                thread.setUncaughtExceptionHandler(uncaughtHandler);
            }
            return thread;
        };
    }
}
