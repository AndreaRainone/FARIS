package it.unisa.nc13.faris.common.exception;

/**
 * Eccezione sollevata quando il token di sessione è scaduto (oltre le 24 ore previste
 * da {@code DG_05}) o non è più riconosciuto dal server.
 *
 * @author Andrea Rainone
 * @version 1.0
 * @since 1.0
 */

public class SessioneScadutaException extends FarisException {

    /**
     * Codice errore di sessione scaduta
     */
    public static final String CODICE = "SESSIONE_SCADUTA";

    /**
     * Crea un'eccezione di sessione scaduta
     *
     * @param messaggio descrizione errore
     */
    public SessioneScadutaException(String messaggio){
        super(CODICE, messaggio);
    }

}
