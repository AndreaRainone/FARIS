package it.unisa.nc13.faris.common.dto.utente;

/**
 * Richiesta di promozione da Lettore a Esperto tramite token di convalida ({@code RF_GU_08}).
 *
 * @param codiceToken codice del token di convalida (max 64 caratteri)
 * @author Andrea Rainone
 * @version 1.0
 * @since 1.0
 */

public record AbilitaEspertoRequest(
        String codiceToken
) {
    @Override
    public String toString() {
        return "AbilitaEspertoRequest[codice=***]";
    }
}
