package it.unisa.nc13.faris.common.dto.feed;

/**
 * Richiesta di inserimento e prima sincronizzazione di una nuova sorgente RSS personale.
 *
 * @param url  URL del feed RSS/Atom da validare tramite ROME (max 2048 caratteri)
 * @param nome nome descrittivo assegnato alla sorgente (max 50 caratteri)
 * @author Andrea Rainone
 * @version 1.0
 * @since 1.0
 */
public record NuovaSorgenteRequest(
        String url,
        String nome
) {
}
