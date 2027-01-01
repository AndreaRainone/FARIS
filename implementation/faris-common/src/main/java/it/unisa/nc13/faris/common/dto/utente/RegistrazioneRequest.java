package it.unisa.nc13.faris.common.dto.utente;

import java.time.LocalDate;
import java.util.Set;

/**
 * Richiesta di registrazione di un nuovo utente (Lettore o Esperto se presente un token valido).
 *
 * @param username     username univoco scelto dall'utente (max 30 caratteri)
 * @param password     password scelta dall'utente (trasmessa solo via HTTPS)
 * @param nome         nome dell'utente (max 50 caratteri)
 * @param cognome      cognome dell'utente (max 50 caratteri)
 * @param dataNascita  data di nascita dell'utente
 * @param nazione      nazione di residenza (max 60 caratteri)
 * @param codiceToken  token di convalida esperto opzionale ({@code null} per registrazione Lettore)
 * @param tagInteressi insieme dei tag di interesse selezionati dal catalogo
 * @author Andrea Rainone
 * @version 1.0
 * @since 1.0
 */

public record RegistrazioneRequest(
        String username,
        String password,
        String nome,
        String cognome,
        LocalDate dataNascita,
        String nazione,
        String codiceToken,
        Set<String> tagInteressi
) {

    @Override
    public String toString() {
        return "RegistrazioneRequest[username=" + username
                + ", password=***, nome=" + nome
                + ", cognome=" + cognome
                + ", dataNascita=" + dataNascita
                + ", nazione=" + nazione
                + ", codiceToken=" + (codiceToken != null ? "****" : "null")
                + ", tagInteressi=" + tagInteressi + "]";
    }
}
