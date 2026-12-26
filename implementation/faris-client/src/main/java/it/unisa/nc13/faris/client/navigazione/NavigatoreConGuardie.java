package it.unisa.nc13.faris.client.navigazione;

import java.util.List;
import java.util.Objects;

/**
 * Implementazione di {@link Navigatore} che esegue una catena ordinata di
 * {@link GuardiaNavigazione} prima di delegare al {@link VisualizzatoreSchermate}.
 *
 * @author Andrea Rainone
 * @version 1.0
 * @since 1.0
 */
public class NavigatoreConGuardie implements Navigatore{

    private static final int MAX_REINDIRIZZAMENTI = 5;
    private final VisualizzatoreSchermate visualizzatore;
    private final List<GuardiaNavigazione> guardie;

    /**
     * Crea il navigatore configurato con guardie fornite
     *
     * @param visualizzatore layer grafico incaricato del rendering delle viste
     * @param guardie elenco ordinato delle guardie da applicare (può essere vuoto)
     */
    public NavigatoreConGuardie(VisualizzatoreSchermate visualizzatore, List<GuardiaNavigazione> guardie){
        this.visualizzatore = Objects.requireNonNull(visualizzatore, "Il visualizzatore non può essere null");
        this.guardie = List.copyOf(Objects.requireNonNull(guardie, "Le guardie non possono essere null"));
    }

    @Override
    public void vaiA(Destinazione destinazione){
        Objects.requireNonNull(destinazione, "La destinazione non può essere null");
        Destinazione corrente = destinazione;
        boolean reindirizzato = false;

        for(int tentativo = 0; tentativo <= MAX_REINDIRIZZAMENTI; tentativo++){
            EsitoGuardia esito = eseguiGuardie(corrente);
            switch (esito){
                case EsitoGuardia.Consenti ignored -> {
                    if(reindirizzato){
                        visualizzatore.chiudiFinestreSecondarie();
                    }
                    visualizzatore.mostra(corrente);
                    return;
                }
                case EsitoGuardia.Blocca ignored -> {
                    return;
                }
                case EsitoGuardia.Reindirizza r -> {
                    reindirizzato = true;
                    corrente = r.alternativa();
                }
            }
        }
        throw new IllegalStateException("Troppi reinderizzamenti consecutivi " +
                "durante la navigazione verso la destinazione" + destinazione);
    }

    private EsitoGuardia eseguiGuardie(Destinazione destinazione){
        for(GuardiaNavigazione guardia : guardie){
            EsitoGuardia esito = Objects.requireNonNull(
                    guardia.controlla(destinazione),
                    "La Guardia " + guardia.getClass().getName() + " ha restituito null"
            );
            if(!(esito instanceof EsitoGuardia.Consenti)) {
                return esito;
            }
        }
        return new EsitoGuardia.Consenti();
    }

    @Override
    public void chiudiFinestra(Class<? extends Destinazione> tipo) {
        Objects.requireNonNull(tipo, "Il tipo della destinazione non può essere null");
        visualizzatore.chiudiFinestra(tipo);
    }

    @Override
    public void chiudiFinestreSecondarie() {
        visualizzatore.chiudiFinestreSecondarie();
    }

    @Override
    public void chiudiTutto() {
        visualizzatore.chiudiTutto();
    }
}
