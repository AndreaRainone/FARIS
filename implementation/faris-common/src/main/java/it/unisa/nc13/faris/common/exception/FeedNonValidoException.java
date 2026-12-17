package it.unisa.nc13.faris.common.exception;

/**
 * Eccezione sollevata da {@code SYNC} quando l'URL fornito per una nuova sorgente
 * non è raggiungibile o non rappresenta un feed RSS/Atom valido.
 *
 * @author Andrea Rainone
 * @version 1.0
 * @since 1.0
 */

public class FeedNonValidoException extends FarisException {

    /**
     * Codice errore per sorgente feed non valida
     */
    public static final String CODICE = "FEED_NON_VALIDO";

    /**
     * Crea eccezione per feed non valido
     *
     * @param messaggio descrizione errore
     */
    public FeedNonValidoException(String messaggio){
        super(CODICE, messaggio);
    }

    /**
     * Crea eccezione per feed non valido con causa
     *
     * @param messaggio descrizione errore
     * @param causa eccezzione rete o parsing ROME
     */
    public FeedNonValidoException(String messaggio, Throwable causa){
        super(CODICE, messaggio, causa);
    }
}
