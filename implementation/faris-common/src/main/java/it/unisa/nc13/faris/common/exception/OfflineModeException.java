package it.unisa.nc13.faris.common.exception;

/**
 * Eccezione sollevata quando si tenta un'operazione di scrittura o sincronizzazione
 * in modalità offline ({@code DG_02}, {@code DG_06}).
 *
 * @author Andrea Rainone
 * @version 1.0
 * @since 1.0
 */

public class OfflineModeException extends FarisException {

    /**
     * Codice standard per operazioni non consentite offline
     */
    public static final String CODICE = "OFFLINE_MODE";

    /**
     * Crea un'eccezione per modalità offline
     *
     * @param messaggio messaggio per l'utente
     */
    public OfflineModeException(String messaggio){
        super(CODICE, messaggio);
    }

}
