package it.unisa.nc13.faris.client.shared.async;

import java.time.Duration;
import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * Contratto per l'esecuzione asincrona e periodica delle operazioni client
 * al di fuori del JavaFX Application Thread ({@code DG_09}, SDD sez. 3.6).
 *
 * <p>Consente di iniettare un'implementazione sincrona o controllata nei test unitari
 * dei ViewModel senza richiedere l'avvio del runtime JavaFX.</p>
 *
 * @author Andrea Rainone
 * @version 1.0
 * @since 1.0
 */

public interface EsecutoreAsincrono {

    /**
     * Esegue un'operazione con risultato in background e consegna esito o l'errore sul thread dell'interfaccia grafica
     *
     * @param azioneBackground bloccante (REST, SQLite, LLM)
     * @param onSuccesso callback invocata sul thread UI con il risultato (può essere {@code null})
     * @param onErrore callback invocata sul thread UI in caso di eccezione; se {@code null}
     * @param <T> tipo del risultato prodotto
     *
     * @return handle per annullare l'attività
     */
    <T> AttivitaCancellabile esegui(Supplier<T> azioneBackground, Consumer<T> onSuccesso, Consumer<Throwable> onErrore);

    /**
     * Esegue un'operazione con risultato in background delegando eventuali eccezioni al gestore globale
     *
     * @param azioneBackground bloccante
     * @param onSuccesso callback invocata sul thread UI con il risultato (può essere {@code null})
     * @param <T> tipo del risultato prodotto
     *
     * @return handle per annullare l'attività
     */
    default <T> AttivitaCancellabile esegui(Supplier<T> azioneBackground, Consumer<T> onSuccesso){
        return esegui(azioneBackground, onSuccesso, null);
    }

    /**
     * Esegue un'operazione senza valore di ritorno in background
     *
     * @param azioneBackground operazione bloccante da eseguire
     * @param onSuccesso callback invocata sul thread UI al completamento, può essere {@code null}
     * @param onErrore callback invocata sul thread UI in caso di eccezione, se {@code null}
     *
     * @return handle per annullare l'attività
     */
    AttivitaCancellabile eseguiAzione(Runnable azioneBackground, Runnable onSuccesso, Consumer<Throwable> onErrore);

    /**
     * Esegue un'operazione senza valore di ritorno in background delegando eventuali eccezioni al gestore globale
     *
     * @param azioneBackground azione bloccante da eseguire
     * @param onSuccesso callback invocata sul thread UI al completamento (può essere {@code null})
     *
     * @return handle per annullare l'attività
     */
    default AttivitaCancellabile eseguiAzione(Runnable azioneBackground, Runnable onSuccesso){
        return eseguiAzione(azioneBackground, onSuccesso, null);
    }

    /**
     * Pianifica un'attività periodica in background (es. copia locale ogni 30 min, polling sincronizzazione, controllo connettività)
     * registrando eventuali errori sul log senza interrompere i cicli successivi
     *
     * @param azione operazione periodica da eseguire
     * @param ritardoIniziale attesa prima della prima esecuzione (deve essere {@code >= 0}
     * @param periodo intervallo fisso tra la fine di un'esecuzione e l'inizio della successiva ({@code > 0})
     *
     * @return handle per interrompere la pianificazione
     */
    default AttivitaCancellabile pianificaPeriodico(Runnable azione, Duration ritardoIniziale, Duration periodo){
        return pianificaPeriodico(azione, ritardoIniziale, periodo, null);
    }

    /**
     * Pianifica un'attività periodica in background con callback opzionale sul thread UI in caso di errore.
     *
     * @param azione operazione periodica da eseguire
     * @param ritardoIniziale attesa prima della prima esecuzione (deve essere {@code >= 0}
     * @param periodo intervallo fisso tra la fine di un'esecuzione e l'inizio della successiva ({@code > 0})
     * @param onErrore callback opzionale sul thread UI; se {@code null} l'errore viene solo registrato su uno
     *
     * @return handle per interrompere la pianificazione
     */
    AttivitaCancellabile pianificaPeriodico(Runnable azione, Duration ritardoIniziale, Duration periodo, Consumer<Throwable> onErrore);

    /**
     * Esegue un aggiornamento direttamente sul thread UI (es. ricevendo chunks come risposta dell'LLM)
     *
     * @param azioneUi azione da eseguire sul thread UI
     */
    void eseguiSuUi(Runnable azioneUi);

    /**
     * Arresta ordinatamente i pool di thread interni durante la chiusura dell'applicazione ({@code UCBC_02})
     */
    void arresta();
}
