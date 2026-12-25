package it.unisa.nc13.faris.client.app;

import it.unisa.nc13.faris.client.navigazione.Destinazione;
import it.unisa.nc13.faris.client.navigazione.EsitoGuardia;
import it.unisa.nc13.faris.client.navigazione.GuardiaNavigazione;

import java.util.Objects;
import java.util.function.BooleanSupplier;

/**
 * Guardia che limita l'apertura della gestione note ({@link Destinazione.NotaEsperto})
 * agli utenti con ruolo Esperto ({@code RF_GNE_01}, {@code RF_GNE_02}).
 *
 * @author Andrea Rainone
 * @version 1.0
 * @since 1.0
 */

public class GuardiaSoloEsperto implements GuardiaNavigazione {

    private final BooleanSupplier verificaEsperto;
    private final Runnable onAccessoNegato;

    public GuardiaSoloEsperto(BooleanSupplier verificaEsperto, Runnable onAccessoNegato){
        this.verificaEsperto = Objects.requireNonNull(verificaEsperto, "Verifica esperto non può essere null");
        this.onAccessoNegato = (onAccessoNegato != null) ? onAccessoNegato : () -> {};
    }

    @Override
    public EsitoGuardia controlla(Destinazione destinazione){
        Objects.requireNonNull(destinazione, "La destinazione non può essere null");
        if(destinazione instanceof Destinazione.NotaEsperto && !verificaEsperto.getAsBoolean()){
            onAccessoNegato.run();
            return new EsitoGuardia.Blocca();
        }
        return new EsitoGuardia.Consenti();
    }
}
