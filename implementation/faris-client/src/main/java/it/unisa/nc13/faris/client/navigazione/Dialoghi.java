package it.unisa.nc13.faris.client.navigazione;

/**
 * Servizio centralizzato per avvisi, errori e richieste di conferma {@code DG_04}.
 *
 * @author Andrea Rainone
 * @version 1.0
 * @since 1.0
 */

public interface Dialoghi {

    /**
     * Mostra un messaggio informativo dell'utente
     *
     * @param titolo titolo finestra dialogo
     * @param messaggio testo informativo
     */
    void mostraInfo(String titolo, String messaggio);

    /**
     * Mostra un avviso non bloccante (es. modalità offline o sessione scaduta)
     *
     * @param titolo titolo della finestra dialogo
     * @param messaggio testo dell'avviso
     */
    void mostraAvviso(String titolo, String messaggio);

    /**
     * Mostra un messaggio di errore leggibile all'utente
     *
     * @param titolo titolo finestra dialogo
     * @param messaggio testo dell'avviso
     */
    void mostraErrore(String titolo, String messaggio);

    /**
     * Traduce un'eccezione applicativa in un dialogo comprensibile dall'utente
     *
     * @param errore eccezione che si verifica
     */
    void mostraErrore(Throwable errore);

    /**
     * Chiede una conferma esplicita all'utente
     *
     * @param titolo titolo finestra dialogo
     * @param messaggio domanda di conferma
     * @return {@code true} se l'utente conferma, {@code false} altrimenti
     */
    boolean chiediConferma(String titolo, String messaggio);

}
