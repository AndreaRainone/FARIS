package it.unisa.nc13.faris.client;

/**
 * Punto di ingresso per avviare il client JavaFX
 *
 * @author Andrea Rainone
 * @version 1.0
 * @since 1.0
 */
public final class Launcher {

    private Launcher(){

    }

    /**
     * Avvio runtime JavaFX a {@link FarisApp#main(String[])}
     *
     * @param args argomenti da riga di comando
     */
    public static void main(String[] args){
        FarisApp.main(args);
    }

}
