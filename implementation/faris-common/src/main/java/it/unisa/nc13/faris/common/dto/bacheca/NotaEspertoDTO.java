package it.unisa.nc13.faris.common.dto.bacheca;

import java.time.LocalDateTime;

/**
 * Rappresentazione serializzabile di una nota editoriale pubblicata da un Esperto.
 *
 * @param idNota            identificativo univoco della nota
 * @param testo             contenuto testuale della nota
 * @param dataPubblicazione data e ora di pubblicazione
 * @param idUtente          identificativo dell'esperto autore
 * @param autoreUsername    username dell'esperto autore da mostrare nell'interfaccia
 * @param idNotizia         identificativo della notizia associata
 * @author Andrea Rainone
 * @version 1.0
 * @since 1.0
 */

public record NotaEspertoDTO(
        Integer idNota,
        String testo,
        LocalDateTime dataPubblicazione,
        Integer idUtente,
        String autoreUsername,
        Integer idNotizia
) {
}
