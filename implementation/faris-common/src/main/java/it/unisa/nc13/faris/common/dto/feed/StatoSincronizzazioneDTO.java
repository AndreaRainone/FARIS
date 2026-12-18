package it.unisa.nc13.faris.common.dto.feed;

import it.unisa.nc13.faris.common.domain.StatoSincronizzazione;

/**
 * Stato corrente di una sincronizzazione asincrona restituito da {@code SYNC} per il polling client.
 *
 * @param idSincronizzazione identificativo univoco del ciclo di sincronizzazione
 * @param stato              stato corrente ({@code IN_CORSO}, {@code COMPLETATA} o {@code FALLITA})
 * @param notizieAggiunte    numero di nuove notizie salvate nel ciclo corrente
 * @param messaggioErrore    descrizione dell'eventuale errore se lo stato è {@code FALLITA}, altrimenti {@code null}
 * @author Andrea Rainone
 * @version 1.0
 * @since 1.0
 */

public record StatoSincronizzazioneDTO(
        Integer idSincronizzazione,
        StatoSincronizzazione stato,
        int notizieAggiunte,
        String messaggioErrore
) {
}
