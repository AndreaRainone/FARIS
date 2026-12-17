package it.unisa.nc13.faris.common.exception;

/**
 * Eccezione sollevata in caso di credenziali errate o accesso offline non consentito
 * (ultimo login online oltre i 7 giorni, rif. {@code UCBC_01}).
 *
 * @author Andrea Rainone
 * @version 1.0
 * @since 1.0
 */
public class AutenticazioneException extends FarisException {

    /**
     * Codice errore standard di autenticazione
     */
    private static final String CODICE = "AUTENTICAZIONE_FALLITA";

    /**
     * Crea un'eccezione di autenticazione
     *
     * @param messaggio descrizione dell'errore
     */

    public AutenticazioneException(String messaggio){
        super(CODICE, messaggio);
    }
}
