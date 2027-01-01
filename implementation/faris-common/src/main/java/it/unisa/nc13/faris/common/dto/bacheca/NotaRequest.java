package it.unisa.nc13.faris.common.dto.bacheca;

/**
 * Richiesta di inserimento o modifica di una nota editoriale da parte di un Esperto.
 *
 * @param testo contenuto testuale della nota (non nullo né vuoto)
 * @author Andrea Rainone
 * @version 1.0
 * @since 1.0
 */

public record NotaRequest(
        String testo
) {
}
