package it.unisa.nc13.faris.client.shared.async;

/**
 * Handle restituito da {@link EsecutoreAsincrono} per consentire l'annullamento
 * di un'operazione asincrona o periodica, tramite {@code Rilasciabile}
 *
 * @author Andrea Rainone
 * @version 1.0
 * @since 1.0
 */
@FunctionalInterface
public interface AttivitaCancellabile {
    /**
     * Tenta di annullare l'attività pianificata o in esecuzione. L'operazione è idempotente
     */
    void annulla();
}
