package it.unisa.nc13.faris.common.dto.utente;

import java.time.LocalDate;

/**
 * Richiesta di aggiornamento dei dati anagrafici e/o della password dell'utente autenticato.
 *
 * @param nome            nuovo nome (max 50 caratteri)
 * @param cognome         nuovo cognome (max 50 caratteri)
 * @param dataNascita     nuova data di nascita
 * @param nazione         nuova nazione (max 60 caratteri)
 * @param passwordAttuale password attuale, obbligatoria solo se {@code nuovaPassword} è valorizzata
 * @param nuovaPassword   nuova password desiderata, oppure {@code null} se non modificata
 * @author Andrea Rainone
 * @version 1.0
 * @since 1.0
 */

public record ModificaProfiloRequest(
        String nome,
        String cognome,
        LocalDate dataNascita,
        String nazione,
        String passwordAttuale,
        String nuovaPassword
) {

    @Override
    public String toString() {
        return "ModificaProfiloRequest[nome=" + nome + ", cognome=" + cognome
                + ", dataNascita=" + dataNascita + ", nazione=" + nazione
                + ", passwordAttuale=****, nuovaPassword=****]";
    }
}
