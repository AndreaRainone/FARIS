package it.unisa.nc13.faris.client.gsf.application;

import it.unisa.nc13.faris.common.dto.feed.NuovaSorgenteRequest;
import it.unisa.nc13.faris.common.dto.feed.SorgenteFeedDTO;
import it.unisa.nc13.faris.common.dto.feed.StatoSincronizzazioneDTO;
import it.unisa.nc13.faris.common.exception.*;

import java.util.List;

/**
 * Interfaccia dei servizi del sottosistema Gestione Sorgenti Feed ({@code GSF}).
 *
 * <p>Consente di visualizzare le sorgenti seguite, aggiungere o rimuovere canali RSS
 * ({@code RF_GSF_02}, {@code RF_GSF_03}) e avviare/monitorare la sincronizzazione
 * manuale asincrona ({@code RF_GSF_05}, {@code DG_09}).</p>
 *
 * @author Andrea Rainone
 * @version 1.0
 * @since 1.0
 */
public interface GestioneFontiService {

    /**
     * Restituisce l'elenco delle sorgenti RSS seguite dall'utente autenticato
     *
     * @return lista sorgenti seguite
     * @throws SessioneScadutaException se la sessione online è scaduta
     * @throws ArchivioException in caso di errore nel recupero delle sorgenti
     */
    List<SorgenteFeedDTO> visualizzaFontiSeguite();

    /**
     * Aggiunge una nuova sorgente RSS personale, avviando la validazione, salvataggio e prima sincronizzazione ({@code RF_GSF_02})
     *
     * @param request URL e nome sorgente da aggiungere
     * @return stato iniziale ciclo sincronizzazione avviato
     * @throws OfflineModeException se il client è offline
     * @throws SessioneScadutaException se la sessione è scaduta
     * @throws ValidazioneException se i campi della richiesta sono vuoti o nulli
     * @throws FeedNonValidoException se l'URL non è valido o non espone un feed RSS/Atom
     * @throws ConflittoDatiException se la sorgente è già seguita dall'utente
     * @throws ConnessioneServerException se il server remoto non è raggiungibile
     * @throws ArchivioException in caso di errore di persistenza
     */
    StatoSincronizzazioneDTO inserisciNuovaSorgente(NuovaSorgenteRequest request);

    /**
     * Rimuove una sorgente feed dalla lista personale dell'utente ({@code RF_GSF_03})
     *
     * @param idSorgente identificativo sorgente da eliminare
     * @throws OfflineModeException se il client è offline
     * @throws SessioneScadutaException se la sessione è scaduta
     * @throws RisorsaNonTrovataException se la sorgente non risulta seguita dall'utente
     * @throws ConnessioneServerException se il server remoto non è raggiungibile
     * @throws ArchivioException in caso di errore durante l'eliminazione
     */
    void eliminaSorgente(Integer idSorgente);

    /**
     * Avvia manualmente (asincrono) la sincronizzazione delle sorgenti seguite dall'utente autenticato ({@code RF_GSF_05})
     *
     * @return stato iniziale del ciclo di sincronizzazione avviato
     * @throws OfflineModeException se il client è offline
     * @throws SessioneScadutaException se la sessione è scaduta
     * @throws ConnessioneServerException se il server remoto non è raggiungibile
     * @throws ArchivioException in caso di errore durante l'avvio
     */
    StatoSincronizzazioneDTO avviaAggiornamentoManuale();

    /**
     * Interroga lo stato di avanzamento ({@code IN_CORSO}, {@code COMPLETATA}, {@code FALLITA} di una sincronizzazione precedentemente avviata
     *
     * @param idSincronizzazione identificativo ciclo di sincronizzazione
     * @return stato corrente del processo di sincronizzazione
     * @throws OfflineModeException se il client è offline
     * @throws SessioneScadutaException se la sessione è scaduta
     * @throws RisorsaNonTrovataException se l'identificativo non è riconosciuto
     * @throws ConnessioneServerException se il server remoto non è raggiungibile
     */
    StatoSincronizzazioneDTO controllaStatoSincronizzazione(Integer idSincronizzazione);
}
