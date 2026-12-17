package it.unisa.nc13.faris.common.exception;

/**
 * Eccezione base per tutte le anomalie applicative e di dominio del sistema FARIS.
 *
 * @author Andrea Rainone
 * @version 1.0
 * @since 1.0
 */

public class FarisException extends RuntimeException {

    private final String codiceErrore;

    /**
     * Crea un'eccezione di dominio con codice e messaggio.
     *
     * @param codiceErrore codice identificativo dell'errore
     * @param message      descrizione leggibile dell'errore
     */
    public FarisException(String codiceErrore, String message){
        super(message);
        this.codiceErrore = codiceErrore;
    }

    /**
     * Crea un'eccezione di dominio con codice, messaggio e causa sottostante.
     *
     * @param codiceErrore codice identificativo dell'errore
     * @param message      descrizione leggibile dell'errore
     * @param cause        eccezione originale che ha causato il problema
     */
    public FarisException(String codiceErrore, String message, Throwable cause){
        super(message, cause);
        this.codiceErrore = codiceErrore;
    }

    /**
     * Restituisce il codice macchina associato all'errore.
     *
     * @return codice errore
     */
    public String getCodiceErrore(){
        return codiceErrore;
    }

}
