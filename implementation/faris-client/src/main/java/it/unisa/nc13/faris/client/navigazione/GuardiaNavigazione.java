package it.unisa.nc13.faris.client.navigazione;

/**
 * Controllo componibile eseguito prima dell'apertura di una {@link Destinazione}
 * (es. verifica sessione attiva, autorizzazione per ruolo).
 *
 * @author Andrea Rainone
 * @version 1.0
 * @since 1.0
 */
@FunctionalInterface
public interface GuardiaNavigazione {

    /**
     * Verifica che la navigazione verso la destinazione è consentita.
     *
     * @param destinazione destinazione richiesta
     * @return esito valutazione ({@link EsitoGuardia.Consenti}, {@link EsitoGuardia.Blocca} o {@link EsitoGuardia.Reindirizza}
     */
    EsitoGuardia controlla(Destinazione destinazione);
}
