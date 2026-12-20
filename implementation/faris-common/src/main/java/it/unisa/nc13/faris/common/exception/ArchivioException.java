package it.unisa.nc13.faris.common.exception;

/**
 * Eccezione lanciata in caso di errore di lettura o scrittura sull'archivio dati
 * (copia locale SQLite o persistenza applicativa, rif. {@code RNF_AF_03}, {@code DG_04}).
 *
 * @author Andrea Rainone
 * @version 1.0
 * @since 1.0
 */
public class ArchivioException extends FarisException {

    /**
     * Codice errore per accesso all'archivio
     */
    public static final String CODICE = "ERRORE_ARCHIVIO";

    /**
     * Eccezione archivio con messaggio
     *
     * @param messaggio descrizione dell'errore sull'archivio
     */
    public ArchivioException(String messaggio){
        super(CODICE, messaggio);
    }

    /**
     * Eccezione archivio con messaggio e causa
     *
     * @param messaggio descrizione dell'errore sull'archivio
     * @param causa causa dell'errore
     */
    public ArchivioException(String messaggio, Throwable causa){
        super(CODICE, messaggio, causa);
    }
}
