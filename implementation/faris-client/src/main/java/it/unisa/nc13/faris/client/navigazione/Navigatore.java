package it.unisa.nc13.faris.client.navigazione;

/**
 * Contratto navigazione tra destinazioni logiche
 *
 * @author Andrea Rainone
 * @version 1.0
 * @since 1.0
 */
public interface Navigatore {

    /**
     * Avvia la navigazione verso la destinazione indicata
     *
     * @param destinazione destinazione di arrivo
     */
    void vaiA(Destinazione destinazione);

    /**
     * Chiude la finestra secondaria corrispondente al tipo di destinazione indicata, se aperta
     *
     * @param tipo classe destinazione secondaria da chiudere
     */
    void chiudiFinestra(Class<? extends Destinazione> tipo);

    /**
     * Chiude tutte le finestre secondarie (modali e non modali) attualmente aperte
     */
    void chiudiFinestreSecondarie();

    /**
     * Rilascia le risorse di tutte le viste attive e chiude le finestre secondarie
     */
    void chiudiTutto();

}
