package it.unisa.nc13.faris.client.navigazione;

/**
 * Contratto astratto per istanziare i controller FXML ricevendo la {@link Destinazione}
 * corrente, così da consentire constructor injection type-safe.
 *
 * @author Andrea Rainone
 * @version 1.0
 * @since 1.0
 */
@FunctionalInterface
public interface FactoryControllerVista {

    /**
     * Crea un'istanza del controller richiesto per la destinazione indicata
     *
     * @param tipoController classe del controller dichiarata nell'FXML
     * @param destinazione destinazione logica in fase di apertura
     * @return istanza del controller
     */
    Object crea(Class<?> tipoController, Destinazione destinazione);
}
