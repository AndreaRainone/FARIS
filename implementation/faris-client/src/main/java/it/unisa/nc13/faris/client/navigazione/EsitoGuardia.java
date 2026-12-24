package it.unisa.nc13.faris.client.navigazione;

import java.util.Objects;

/**
 * Esito restituito da una {@link GuardiaNavigazione} prima di aprire una vista.
 *
 * @author Andrea Rainone
 * @version 1.0
 * @since 1.0
 */
public sealed interface EsitoGuardia {

    /** Permette di passare alla guardia successiva o alla vista richiesta */
    record Consenti() implements EsitoGuardia{

    }

    /** Interrompe la navigazione mantenendo invariata la vista corrente. */
    record Blocca() implements EsitoGuardia{

    }

    /**
     * Interrompe il flusso corrente e reindirizza verso una destinazione alternativa
     *
     * @param alternativa destinazione verso cui reindirizzare (not null)
     */
    record Reindirizza(Destinazione alternativa) implements EsitoGuardia{

        /**
         * Garantisce che la destinazione alternativa sia presente
         *
         * @throws NullPointerException se {@code alternativa} è {@code null}
         */
        public Reindirizza {
            Objects.requireNonNull(alternativa, "L'alternativa non può essere null");
        }

    }

}
