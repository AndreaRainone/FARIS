package it.unisa.nc13.faris.common.dto.auth;

import it.unisa.nc13.faris.common.domain.Ruolo;

import java.time.Instant;

/**
 * Dati della sessione autenticata restituiti a seguito di login o registrazione.
 *
 * @param tokenSessione token opaco o JWT da inviare nell'header {@code Authorization}
 * @param idUtente      identificativo univoco dell'utente autenticato
 * @param username      username dell'utente autenticato
 * @param ruolo         ruolo dell'utente ({@link Ruolo#LETTORE} o {@link Ruolo#ESPERTO})
 * @param scadenza      istante di scadenza della sessione (24 ore dal login, rif. {@code DG_05})
 * @author Andrea Rainone
 * @version 1.0
 * @since 1.0
 */
public record SessioneDTO(
        String tokenSessione,
        Integer idUtente,
        String username,
        Ruolo ruolo,
        Instant scadenza
) {

    @Override
    public String toString(){
        return "SessioneDTO[token=***, idUtente=" + idUtente + ", scadenza=" + scadenza + "]";
    }
}
