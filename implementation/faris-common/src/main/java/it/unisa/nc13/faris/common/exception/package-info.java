/**
 * Gerarchia delle eccezioni di dominio del sistema FARIS.
 *
 * <p>Permette di gestire in modo uniforme le condizioni anomale su client e server senza
 * esporre dettagli infrastrutturali (JPA, HTTP, LangChain4j) e senza provocare arresti
 * improvvisi dell'applicazione ({@code DG_04}, {@code DG_10}).</p>
 *
 * @since 1.0
 */

package it.unisa.nc13.faris.common.exception;