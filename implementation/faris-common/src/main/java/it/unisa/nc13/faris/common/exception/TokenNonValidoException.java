package it.unisa.nc13.faris.common.exception;

/**
 * Eccezione sollevata quando un token di abilitazione Esperto non esiste
 * oppure è già stato riscattato da un altro utente.
 *
 * @author Andrea Rainone
 * @version 1.0
 * @since 1.0
 */

public class TokenNonValidoException extends FarisException {

    /**
     * Codice errore per token esperto non valido
     */
    public static final String CODICE = "TOKEN_NON_VALIDO";

    /**
     * Crea un'eccezione per token non valido
     *
     * @param messaggio descrizione errore
     */
    public TokenNonValidoException(String messaggio){
        super(CODICE, messaggio);
    }
}
