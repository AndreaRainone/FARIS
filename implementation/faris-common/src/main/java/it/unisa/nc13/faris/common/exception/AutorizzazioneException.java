package it.unisa.nc13.faris.common.exception;

/**
 * Eccezione sollevata quando un utente tenta un'operazione per la quale non dispone
 * dei permessi necessari (es. un Lettore tenta di gestire note esperto o un Esperto
 * modifica una nota altrui).
 *
 * @author Andrea Rainone
 * @version 1.0
 * @since 1.0
 */

public class AutorizzazioneException extends FarisException {

    /**
     * Codice errore di autorizzazione negata
     */
    public static final String CODICE = "AUTORIZZAZIONE NEGATA";

    /**
     * Crea un'eccezione di autorizzazione
     *
     * @param messagio descrizione errore
     */
    public AutorizzazioneException(String messagio){
        super(CODICE, messagio);
    }

}
