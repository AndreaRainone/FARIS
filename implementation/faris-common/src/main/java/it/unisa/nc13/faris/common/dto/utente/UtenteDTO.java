package it.unisa.nc13.faris.common.dto.utente;

import it.unisa.nc13.faris.common.domain.Ruolo;

import java.time.LocalDate;
import java.util.Set;

/**
 * Rappresentazione pubblica del profilo utente esposta dalle API REST.
 *
 * @param idUtente     identificativo univoco dell'utente
 * @param username     username univoco
 * @param nome         nome dell'utente
 * @param cognome      cognome dell'utente
 * @param dataNascita  data di nascita
 * @param nazione      nazione di residenza
 * @param ruolo        ruolo corrente dell'utente
 * @param tagInteressi insieme dei tag di interesse attualmente seguiti
 * @author Andrea Rainone
 * @version 1.0
 * @since 1.0
 */

public record UtenteDTO(
        Integer idUtente,
        String username,
        String nome,
        String cognome,
        LocalDate dataNascita,
        String nazione,
        Ruolo ruolo,
        Set<String> tagInteressi
) {
}
