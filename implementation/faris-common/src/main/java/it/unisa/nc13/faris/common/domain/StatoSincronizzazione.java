package it.unisa.nc13.faris.common.domain;

/**
 * Stato di avanzamento di un ciclo asincrono di sincronizzazione feed gestito da {@code SYNC}.
 *
 * @author Andrea Rainone
 * @version 1.0
 * @since 1.0
 */

public enum StatoSincronizzazione {

    /**
     * Sincronizzazione attualmente in esecuzione in background
     */
    IN_CORSO,

    /**
     * Sincronizzazione conclusa con successo
     */
    COMPLETATA,

    /**
     * Sincronizzazione interrotta a causa di un errore
     */
    FALLITA

}
