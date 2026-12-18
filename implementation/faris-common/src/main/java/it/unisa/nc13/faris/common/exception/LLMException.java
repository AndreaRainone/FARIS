package it.unisa.nc13.faris.common.exception;

/**
 * Eccezione di dominio per errori o timeout (30 secondi) del motore LLM locale
 * ({@code DG_04}, {@code DG_10}).
 *
 * <p>In caso di timeout durante lo streaming, trasporta l'eventuale testo parziale già
 * generato così che l'interfaccia possa mantenerlo visualizzato all'utente.</p>
 *
 * @author Andrea Rainone
 * @version 1.0
 * @since 1.0
 */

public class LLMException extends FarisException {

    /**
     * Codice di errore per superamento soglia 30 secondi
     */
    public static final String CODICE_TIMEOUT = "LLM_TIMEOUT";

    /**
     * Codice errore generico motore LLM
     */
    public static final String CODICE_ERRORE = "LLM_ERROR";

    private boolean timeout;
    private String testoParziale;

    /**
     * Crea un'eccezione LLM con informazione su timeout e testo parziale.
     *
     * @param messaggio       messaggio di errore
     * @param timeout       {@code true} se l'errore è dovuto al timeout di 30 secondi
     * @param testoParziale testo parziale eventualmente ricevuto prima dell'interruzione (può essere {@code null})
     * @param causa         causa tecnica sottostante (può essere {@code null})
     */
    public LLMException(String messaggio, boolean timeout, String testoParziale, Throwable causa){
        super(timeout ? CODICE_TIMEOUT : CODICE_ERRORE, messaggio, causa);
        this.timeout = timeout;
        this.testoParziale = testoParziale;
    }

    /**
     * Crea un'eccezione LLM generica senza testo parziale.
     *
     * @param messaggio messaggio di errore
     * @param causa   causa tecnica sottostante
     */
    public LLMException(String messaggio, Throwable causa){
        this(messaggio, false, null, causa);
    }

    /**
     * Indica se l'eccezione è causata dal superamento dei 30 secondi
     *
     * @return {@code true} in caso di timeout, {@code false} altrimenti
     */
    public boolean isTimeout(){
        return timeout;
    }

    /**
     * Restituisce l'eventuale testo parziale generato prima dell'interruzione.
     *
     * @return testo parziale, oppure {@code null} se assente
     */
    public String getTestoParziale(){
        return testoParziale;
    }


}
