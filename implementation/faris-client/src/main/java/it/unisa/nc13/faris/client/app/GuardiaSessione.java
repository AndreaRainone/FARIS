package it.unisa.nc13.faris.client.app;

import it.unisa.nc13.faris.client.navigazione.Destinazione;
import it.unisa.nc13.faris.client.navigazione.EsitoGuardia;
import it.unisa.nc13.faris.client.navigazione.GuardiaNavigazione;

import java.util.Objects;
import java.util.function.BooleanSupplier;

/**
 * Guardia che protegge le destinazioni riservate agli utenti autenticati,
 * reindirizzando al login se la sessione risulta assente o scaduta ({@code DG_05}).
 *
 * @author Andrea Rainone
 * @version 1.0
 * @since 1.0
 */
public class GuardiaSessione implements GuardiaNavigazione {

    private final BooleanSupplier verificaSessione;
    private final Destinazione destinazioneLogin;
    private final Runnable onSessioneNonValida;

    /**
     * Crea guardia sessione
     *
     * @param verificaSessione booleano che verifica la validità della sessione
     * @param destinazioneLogin destinazione a cui reindirizzare in caso di sessione assente/scaduta
     * @param onSessioneNonValida callback invocata al reindirizzamento
     */
    public GuardiaSessione(BooleanSupplier verificaSessione, Destinazione destinazioneLogin, Runnable onSessioneNonValida){

        this.verificaSessione = Objects.requireNonNull(verificaSessione, "Verifica della sessione non può essere null");
        this.destinazioneLogin = Objects.requireNonNull(destinazioneLogin, "Destinazione login non può essere null");
        this.onSessioneNonValida = (onSessioneNonValida != null) ? onSessioneNonValida : () -> {};
    }

    @Override
    public EsitoGuardia controlla(Destinazione destinazione){
        Objects.requireNonNull(destinazione, "La destinazione non può essere null");
        if(richiedeSessione(destinazione) && !verificaSessione.getAsBoolean()){
            onSessioneNonValida.run();
            return new EsitoGuardia.Reindirizza(destinazioneLogin);
        }
        return new EsitoGuardia.Consenti();
    }

    private boolean richiedeSessione(Destinazione destinazione){
        return switch (destinazione){
            case Destinazione.Login ignored -> false;
            case Destinazione.Registrazione ignored -> false;
            case Destinazione.Bacheca ignored -> true;
            case Destinazione.DettaglioNotizia ignored -> true;
            case Destinazione.AreaUtente ignored -> true;
            case Destinazione.GestioneFonti ignored -> true;
            case Destinazione.ChatAssistente ignored -> true;
            case Destinazione.NotaEsperto ignored -> true;
        };
    }

}
