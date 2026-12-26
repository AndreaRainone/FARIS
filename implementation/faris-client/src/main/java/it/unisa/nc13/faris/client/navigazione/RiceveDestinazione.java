package it.unisa.nc13.faris.client.navigazione;

/**
 * Contratto opzionale per controller di finestre secondarie già aperte
 * (es. chat assistente) che desiderano aggiornare il proprio contesto
 * quando l'utente invoca nuovamente la stessa destinazione.
 *
 * @param <D> tipo specifico della destinazione gestita
 * @author Andrea Rainone
 * @version 1.0
 * @since 1.0
 */
public interface RiceveDestinazione<D extends Destinazione> {

    /**
     * Restituisce la classe della destinazione supportata dal controller
     *
     * @return classe della destinazione
     */
    Class<D> tipoDestinazione();

    /**
     * Aggiorna lo stato della finestra già aperta in base alla nuova destinazione
     *
     * @param destinazione nuova istanza della destinazione
     */
    void aggiorna(D destinazione);

}
