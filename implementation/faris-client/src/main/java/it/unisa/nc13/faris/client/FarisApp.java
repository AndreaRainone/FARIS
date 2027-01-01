package it.unisa.nc13.faris.client;

import it.unisa.nc13.faris.client.app.FarisFxApplication;
import javafx.application.Application;

/**
 * Punto di avvio del client FARIS invocato da {@link Launcher}.
 *
 * @author Andrea Rainone
 * @version 1.0
 * @since 1.0
 */
public final class FarisApp {

    private FarisApp(){

    }

    /**
     * Avvia JavaFx delegando a {@link FarisFxApplication}
     *
     * @param args argomenti da riga di comando
     */
    public static void main(String[] args) {
        Application.launch(FarisFxApplication.class, args);
    }
}
