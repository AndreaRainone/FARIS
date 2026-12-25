package it.unisa.nc13.faris.client.gac.application;

import it.unisa.nc13.faris.common.dto.chat.MessaggioChatDTO;
import it.unisa.nc13.faris.common.exception.LLMException;

import java.util.List;
import java.util.function.Consumer;

/**
 * Porta del dominio verso il motore Large Language Model locale (Adapter Pattern).
 *
 * <p>Disaccoppia {@code AssistenteService} dalla libreria sottostante (LangChain4j / Ollama)
 * {@code DG_01}, {@code DG_11} e {@code DG_12}. L'adapter impone un timeout massimo di 30 secondi ({@code DG_10}).
 * Allo scadere interrompe lo stream e solleva {@link LLMException} con {@code timeout = true} e il testo parziale già generato.</p>
 *
 * @author Andrea Rainone
 * @version 1.0
 * @since 1.0
 */
public interface LLMPort {

    /**
     * Verifica se il motore LLM locale è installato, avviato e raggiungibile
     *
     * @return {@code true} se il motore LLM è operativo, {@code false} altrimenti
     */
    boolean isDisponibile();

    /**
     * Invia una richiesta contestualizzata al motore LLM locale
     * ricevendo progressivamente i frammenti di risposta ({@code onChunk}
     *
     * @param prompt richiesta dell'utente in linguaggio naturale
     * @param contesto testo della notizia (e relative note) o sintesi delle notizie di interesse
     * @param storico sequenza dei messaggi precedenti della conversazione
     * @param onChunk callback progressiva per ogni frammento di testo generato
     * @throws LLMException in caso di time-out(30sec), motore non raggiungibile o errore di generazione
     */
    void generaRisposta(
            String prompt,
            String contesto,
            List<MessaggioChatDTO> storico,
            Consumer<String> onChunk
    );

    /**
     * Interrompe l'eventuale generazione in corso.
     * È invocato alla chiusura della chat o all'arresto dell'applicazione ({@code UCBC_02})
     */
    void interrompiGenerazione();

}
