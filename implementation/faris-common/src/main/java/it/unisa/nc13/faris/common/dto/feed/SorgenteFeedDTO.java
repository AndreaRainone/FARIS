package it.unisa.nc13.faris.common.dto.feed;

import java.time.LocalDateTime;

/**
 * Rappresentazione serializzabile di una sorgente RSS/Atom.
 *
 * @param idSorgente          identificativo univoco della sorgente
 * @param url                 URL del feed RSS/Atom
 * @param nome                nome della testata o sorgente
 * @param ultimoAggiornamento data e ora dell'ultima sincronizzazione, oppure {@code null}
 * @param predefinita         {@code true} se è una sorgente predefinita del sistema
 * @author Andrea Rainone
 * @version 1.0
 * @since 1.0
 */
public record SorgenteFeedDTO(
        Integer idSorgente,
        String url,
        String nome,
        LocalDateTime ultimoAggiornamento,
        boolean predefinita
) {
}
