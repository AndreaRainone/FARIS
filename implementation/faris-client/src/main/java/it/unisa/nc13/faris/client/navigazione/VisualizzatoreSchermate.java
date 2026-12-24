package it.unisa.nc13.faris.client.navigazione;

/**
 * Porta verso il layer grafico responsabile del caricamento e ciclo di vita delle finestre.
 *
 * <p>Permette di testare {@link NavigatoreConGuardie} in ambiente headless senza JavaFX.</p>
 *
 * @author Andrea Rainone
 * @version 1.0
 * @since 1.0
 */
public interface VisualizzatoreSchermate {

    /**
     * Carica e visualizza la vista corrispondente alla destinazione indicata
     *
     * @param destinazione destinazione da mostrare
     */
    void mostra(Destinazione destinazione);

    /**
     * Chiude la finestra secondaria associata al tipo di destinazione indicato, se aperta
     *
     * @param tipo classe destinazione secondaria da chiudere
     */
    void chiudiFinestra(Class<? extends Destinazione> tipo);

    /**
     * Chiude tutte le finestre secondarie attualmente aperte
     */
    void chiudiFinestreSecondarie();

    /**
     * Chiude tutte le finestre secondarie e rilascia i controller attivi
     */
    void chiudiTutto();
}
