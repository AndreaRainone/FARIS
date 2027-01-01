package it.unisa.nc13.faris.common.dto.bacheca;

/**
 * Rappresentazione serializzabile di un interesse del catalogo gerarchico.
 *
 * @param tag           identificativo univoco dell'interesse usato dall'LLM (max 50 caratteri)
 * @param nomeInteresse nome leggibile mostrato nella UI (max 50 caratteri)
 * @param parentTag     tag dell'interesse padre, oppure {@code null} per una categoria radice
 * @author Andrea Rainone
 * @version 1.0
 * @since 1.0
 */

public record InteresseDTO(
        String tag,
        String nomeInteresse,
        String parentTag
) {
}
