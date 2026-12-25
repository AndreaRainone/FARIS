package it.unisa.nc13.faris.client.gac.application;

import it.unisa.nc13.faris.common.dto.bacheca.NotiziaDTO;
import it.unisa.nc13.faris.common.dto.chat.MessaggioChatDTO;
import it.unisa.nc13.faris.common.exception.ArchivioException;
import it.unisa.nc13.faris.common.exception.LLMException;
import it.unisa.nc13.faris.common.exception.ValidazioneException;

import java.util.List;
import java.util.function.Consumer;

/**
 * Interfaccia dei servizi del sottosistema Gestione Assistente Conversazionale ({@code GAC}).
 *
 * <p>Realizza {@code UC_GAC_01} ({@code RF_GAC_01}, {@code RF_GAC_02}), gestendo la conversazione
 * in memoria (non persistita) e l'interazione con il motore LLM locale tramite {@code LLMPort}
 * entro 30 secondi ({@code DG_01}, {@code DG_10}). Operativo anche in modalità offline.</p>
 *
 * @author Andrea Rainone
 * @version 1.0
 * @since 1.0
 */

public interface AssistenteService {

    /**
     * Verifica la disponibilità e raggiungibilità del motore LLM
     *
     * @return {@code true} se l'assistente è operativo, {@code false} altrimenti
     */
    boolean verificaConnessioneAssistente();

    /**
     * Avvia una nuova conversazione generale, contestualizzata sulle notizie di interesse
     * dell'utente corrente (senza storico precedente)
     */
    void avviaConversazione();

    /**
     * Avvia una nuova conversazione contestualizzata sulla notizia e relative note esperti (senza storico precedente)
     *
     * @param notizia dettaglio notizia da usare come contesto (non nullo)
     * @throws NullPointerException se {@code notizia} è {@code null}
     */
    void avviaConversazione(NotiziaDTO notizia);

    /**
     * Restituisce una vista ddi messaggi scambiati nella conversazione corrente
     *
     * @return lista ordinata cronologicamente dei messaggi della chat
     */
    List<MessaggioChatDTO> getStoricoConversazione();

    /**
     * Inoltra una domanda in linguaggio naturale all'assistente conversazionale,
     * ricevendo la risposta progressivamente entro 30 secondi ({@code RF_GAC_01}).
     *
     * @param domanda testo della domanda dell'utente
     * @param onChunk callback invocata progressivamente per ciascun frammento generato
     * @throws ValidazioneException se {@code domanda} è null o vuota
     * @throws LLMException in caso di timeout (30sec), LLM non raggiungibile o errore di generazione
     * @throws ArchivioException in caso di errore nel recupero delle notizie di contesto
     */
    void interrogaAssistente(String domanda, Consumer<String> onChunk);

    /**
     * Genera una sintesi contestualizzata delle notizie recenti di interesse dell'utente
     * e delle relative note degli esperti quando non è selezionata una singola notizia ({@code RF_GAC_02})
     *
     * @param onChunk callback invocata progressivamente per ciascun frammento generato
     * @throws LLMException in caso di timeout (30sec), LLM non raggiungibile o errore di generazione
     * @throws ArchivioException in caso di errore nel recupero delle notizie di contesto
     */
    void generaSintesi(Consumer<String> onChunk);

    /**
     * Interrompe eventuali generazioni in corso e azzera lo stato della conversazione corrente
     */
    void chiudiConversazione();

}
