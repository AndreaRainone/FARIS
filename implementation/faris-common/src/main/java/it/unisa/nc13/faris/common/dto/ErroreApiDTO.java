package it.unisa.nc13.faris.common.dto;

import java.time.Instant;

/**
 * Payload di errore restituito dagli endpoint REST di {@code SRV} e {@code SYNC}.
 *
 * @param codice    codice macchina dell'errore (es. {@code SESSIONE_SCADUTA}, {@code CONFLITTO_DATI})
 * @param messaggio descrizione leggibile destinata all'utente o al log
 * @param timestamp istante UTC in cui si è verificato l'errore
 * @author Andrea Rainone
 * @version 1.0
 * @since 1.0
 */

public record ErroreApiDTO(String codice, String messaggio, Instant timestamp) {

}
