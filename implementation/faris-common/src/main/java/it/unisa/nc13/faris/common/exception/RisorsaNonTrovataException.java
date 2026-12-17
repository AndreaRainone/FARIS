package it.unisa.nc13.faris.common.exception;

/**
 * Eccezione sollevata quando la risorsa richiesta (notizia, nota, sorgente, utente
 * o identificativo di sincronizzazione) non esiste.
 *
 * @author Andrea Rainone
 * @version 1.0
 * @since 1.0
 */

public class RisorsaNonTrovataException extends FarisException {

    /**
     * Codice errore per risorsa inesistente
     */
    public static final String CODICE = "RISORSA_NON_TROVATA";

    /**
     * Crea eccezione di risorsa non trovata
     *
     * @param messaggio descrizione errore
     */
    public RisorsaNonTrovataException(String messaggio){
        super(CODICE, messaggio);
    }

}
