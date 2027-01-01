package it.unisa.nc13.faris.client.app;

import it.unisa.nc13.faris.client.navigazione.Destinazione;
import it.unisa.nc13.faris.client.navigazione.FactoryControllerVista;

import java.lang.reflect.InvocationTargetException;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * Factory leggera per l'iniezione delle dipendenze (e della {@link Destinazione} corrente)
 * nei controller JavaFX caricati da FXML.
 *
 * @author Andrea Rainone
 * @version 1.0
 * @since 1.0
 */
public class FabbricaController implements FactoryControllerVista {

    private final Map< Class<?>, Function<Destinazione, ?>> fornitori = new HashMap<>();

    /**
     * Registra un fornitore per un controller che non richiede dati alla destinazione
     *
     * @param tipoController classe del controller JavaFx
     * @param fornitore supplier invocato a ogni caricamento della vista
     * @param <C> tipo del controller
     */
    public <C> void registra (Class<C> tipoController, Supplier <C> fornitore){
        Objects.requireNonNull(tipoController, "Tipo controller non può essere null");
        Objects.requireNonNull(fornitore, "Il fornitore non può essere null");
        fornitori.put(tipoController, destinazione -> fornitore.get());
    }


    /**
     * Registra un fornitore type-safe che riceve la {@link Destinazione} specifica
     *
     * @param tipoController classe del controller JavaFX
     * @param tipoDestinazione tipo esatto destinazione atteso
     * @param fornitore funzione che costruisce il controller a partire dalla destinazione
     * @param <C> tipo controller
     * @param <D> tipo destinazione
     */
    public <C, D extends Destinazione> void registra(Class<C> tipoController, Class<D> tipoDestinazione, Function<D,C> fornitore){
        Objects.requireNonNull(tipoController, "Tipo controller non può essere null");
        Objects.requireNonNull(tipoDestinazione, "Il tipo della destinazione non può essere null");
        Objects.requireNonNull(fornitore, "Il fornitore non può essere null");
        fornitori.put(tipoController, destinazione -> {
            if(!tipoDestinazione.isInstance(destinazione)){
                String ricevuta = (destinazione != null) ? destinazione.getClass().getSimpleName() : "null";
                throw new IllegalArgumentException(
                        "Destinazione non compatibile per " + tipoController.getSimpleName()
                        + ": attesa " + tipoDestinazione.getSimpleName()
                        + ", ricevuta " + ricevuta
                );
            }
            return fornitore.apply(tipoDestinazione.cast(destinazione));
        });
    }


    /**
     * Verifica se un controller risulta registrato esplicitamente
     *
     * @param tipoController classe controller
     * @return {@code true} se registrato, {@code false} altrimenti
     */
    public boolean isRegistrato(Class<?> tipoController){
        return tipoController != null && fornitori.containsKey(tipoController);
    }

    @Override
    public Object crea(Class<?> tipoController, Destinazione destinazione){
        Objects.requireNonNull(tipoController, "Tipo controller non può essere null");
        Function<Destinazione, ?> fornitore = fornitori.get(tipoController);
        if(fornitore != null){
            return Objects.requireNonNull(
                    fornitore.apply(destinazione),
                    "Il fornitore registrato per " + tipoController.getName() + " ha restituito null"
            );
        }
        try{
            return tipoController.getDeclaredConstructor().newInstance();
        }catch (NoSuchMethodException | InstantiationException | IllegalAccessException | InvocationTargetException ex){
            throw new IllegalStateException(
                    "Impossibile istanziare il controller " + tipoController.getName()
                    + ": registrarlo in FabbricaController oppure fornire un costruttore pubblico senza argomenti",
                    ex
            );
        }
    }

}
