package it.unisa.nc13.faris.common.exception;

/**
 * Eccezione sollevata quando i dati in ingresso non soddisfano i vincoli di formato,
 * lunghezza od obbligatorietà previsti dal dominio.
 *
 * @author Andrea Rainone
 * @version 1.0
 * @since 1.0
 */

public class ValidazioneException extends FarisException {

    /**
     * Codice errore validazione
     */
    public static final String CODICE = "VALIDAZIONE_FALLITA";

    /**
     * Crea eccezione validazione
     *
     * @param messaggio descrizione errore
     */
    public ValidazioneException(String messaggio){
        super(CODICE, messaggio);
    }

}
