package it.unisa.nc13.faris.client.navigazione;

/**
 * Strategia di risoluzione tra una {@link Destinazione} logica e la relativa
 * {@link ConfigurazioneVista} grafica.
 *
 * @author Andrea Rainone
 * @version 1.0
 * @since 1.0
 */
public interface RegistroViste {
    /**
     * Risolve percorso FXML, titolo e modalità apertura della destinazione indicata
     *
     * @param destinazione destinazione logica da aprire
     * @return configurazione grafica corrispondente
     */
    ConfigurazioneVista risolvi(Destinazione destinazione);
}
