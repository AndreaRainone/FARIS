package it.unisa.nc13.faris.common.exception;

/**
 * Eccezione sollevata lato client quando il server FARIS risulta irraggiungibile
 *  * durante una chiamata REST ({@code UCBC_03}).
 *  *
 *  * @author Andrea Rainone
 *  * @version 1.0
 *  * @since 1.0
 */

public class ConnessioneServerException extends FarisException {

    /**
     * Codice errore per mancata raggiungibilità server
     */
    public static final String CODICE = "SERVER_NON_RAGGIUNGIBILE";

    /**
     * Crea eccezione connessione server
     *
     * @param messaggio descrizione errore
     * @param causa causa di rete sottostante
     */
    public ConnessioneServerException(String messaggio, Throwable causa){
        super(CODICE, messaggio, causa);
    }
}
