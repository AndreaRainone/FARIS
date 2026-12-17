package it.unisa.nc13.faris.common.exception;

/**
 * Eccezione sollevata in caso di violazione di unicità (es. username già registrato
 * o sorgente feed già seguita dall'utente).
 *
 * @author Andrea Rainone
 * @version 1.0
 * @since 1.0
 */

public class ConflittoDatiException extends FarisException {

    /**
     * Codice errore conflitto dati
     */
    public static final String CODICE = "CONFLITTO_DATI";

    /**
     * Crea un'eccezione di conflitto dati
     *
     * @param messaggio descrizione errore
     */
    public ConflittoDatiException(String messaggio){
        super(CODICE, messaggio);
    }
}
