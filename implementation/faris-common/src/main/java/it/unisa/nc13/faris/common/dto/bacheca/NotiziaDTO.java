package it.unisa.nc13.faris.common.dto.bacheca;

import it.unisa.nc13.faris.common.domain.NotaEsperto;

import java.nio.file.DirectoryNotEmptyException;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Rappresentazione serializzabile di una notizia completa di eventuali note editoriali.
 *
 * @param idNotizia         identificativo univoco della notizia
 * @param idSorgente        identificativo della sorgente RSS di origine
 * @param nomeSorgente      nome della testata giornalistica da mostrare nella bacheca
 * @param tagInteresse      tag di interesse assegnato alla notizia
 * @param url               URL dell'articolo originale
 * @param titolo            titolo dell'articolo
 * @param descrizione       estratto o sommario dell'articolo (opzionale)
 * @param dataPubblicazione data e ora di pubblicazione (opzionale)
 * @param immagine          URL dell'immagine di anteprima (opzionale)
 * @param note              elenco delle note editoriali degli esperti associate alla notizia
 * @author Andrea Rainone
 * @version 1.0
 * @since 1.0
 */
public record NotiziaDTO(
        Integer idNotizia,
        Integer idSorgente,
        String nomeSorgente,
        String tagInteresse,
        String url,
        String titolo,
        String descrizione,
        LocalDateTime dataPubblicazione,
        String immagine,
        List<NotaEspertoDTO> note
) {
}
