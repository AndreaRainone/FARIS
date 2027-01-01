package it.unisa.nc13.faris.client.per.application;

import it.unisa.nc13.faris.common.dto.auth.SessioneDTO;
import it.unisa.nc13.faris.common.dto.bacheca.InteresseDTO;
import it.unisa.nc13.faris.common.dto.bacheca.NotaEspertoDTO;
import it.unisa.nc13.faris.common.dto.bacheca.NotaRequest;
import it.unisa.nc13.faris.common.dto.bacheca.NotiziaDTO;
import it.unisa.nc13.faris.common.dto.feed.NuovaSorgenteRequest;
import it.unisa.nc13.faris.common.dto.feed.SorgenteFeedDTO;
import it.unisa.nc13.faris.common.dto.feed.StatoSincronizzazioneDTO;
import it.unisa.nc13.faris.common.dto.utente.AbilitaEspertoRequest;
import it.unisa.nc13.faris.common.dto.utente.ModificaProfiloRequest;
import it.unisa.nc13.faris.common.dto.utente.RegistrazioneRequest;
import it.unisa.nc13.faris.common.dto.utente.UtenteDTO;
import it.unisa.nc13.faris.common.exception.*;

import java.util.List;
import java.util.Set;

/**
 * Porta del dominio per l'accesso ai dati persistenti e ai servizi di sincronizzazione
 * da parte dei sottosistemi client (Architettura Esagonale).
 *
 * <p>L'implementazione concreta nel sottosistema {@code PER} ({@code ArchivioService})
 * applica lo Strategy Pattern per instradare le letture verso il server remoto (online)
 * oppure verso la copia locale SQLite in sola lettura (offline), garantendo
 * {@code DG_02}, {@code DG_06} e {@code DG_11}. Tutte le operazioni di scrittura in
 * modalità offline sollevano {@link OfflineModeException}.</p>
 *
 * @author Andrea Rainone
 * @version 1.0
 * @since 1.0
 */

public interface ArchivioPort {

    // ============== CONNETTIVITA' E COPIA LOCALE (PER) ================
    /**
     * Indica se il client è attualmente connesso al server remoto FARIS
     *
     * @return {@code true} se la modalità online è attiva, {@code false} se offline
     */
    boolean isOnline();

    /**
     * Riallinea la copia locale SQLite con il server remoto, salvando interessi, sorgenti seguite,
     * ultime 20 notizie per interesse e relative note ({@code DG_02})
     *
     * @param idUtente identificativo utente corrente
     * @throws OfflineModeException se il client è offline
     * @throws SessioneScadutaException se la sessione corrente è scaduta
     * @throws ConnessioneServerException se il server remoto non è raggiungibile
     * @throws ArchivioException in caso di errore nella scrittura della copia locale
     */
    void sincronizzaCopiaLocale(Integer idUtente);


    // ============== AUTENTICAZIONE E SESSIONE (AUT) ================
    /**
     * Autentica un utente sul server remoto e aggiorna le credenziali locali per l'accesso offline
     *
     * @param username identificativo univoco utente
     * @param password password trasmessa tramite HTTPS
     * @return dati sessione autenticata comprensivi di token e ruolo
     * @throws AutenticazioneException se le credenziali non sono valide
     * @throws ArchivioException in caso di errore di comunicazione con il server
     */
    SessioneDTO loginOnline(String username, String password) throws AutenticazioneException, ArchivioException;

    /**
     * Autentica un utente in modalità offline verificando l'hash salvato localmente.
     * Limite di 7 giorni dall'ultimo login online ({@code UCBC_01}).
     *
     * @param username identificativo univoco utente
     * @param password password inserita dall'utente
     * @return dati della sessione offline in sola lettura
     * @throws AutenticazioneException se le credenziali non corrispondono, sono assenti o l'ultimo login risale a oltre 7 giorni prima
     * @throws ArchivioException in caso di errore di accesso alla copia locale SQLite
     */
    SessioneDTO loginOffline(String username, String password) throws AutenticazioneException, ArchivioException;

    /**
     * Termina la sessione corrente invalidando il relativo token sul server (se online).
     *
     * @param tokenSessione token identificativo della sessione da terminare
     * @throws ConnessioneServerException se il server remoto non è raggiungibile in modalità online
     * @throws ArchivioException in caso di errore durante la pulizia locale
     */
    void logout(String tokenSessione) throws ArchivioException;

    /**
     * Verifica se il token di sessione è ancora valido (24 ore) ({@code DG_05}).
     *
     * @param tokenSessione token di sessione da controllare
     * @return {@code true} se la sessione è attiva e valida, {@code false} altrimenti
     * @throws ArchivioException in caso di errore durante la verifica
     */
    boolean verificaValiditaSessione(String tokenSessione);

    // ============ GESTIONE UTENTE ================

    /**
     * Verifica se un username è disponibile per una nuova registrazione
     *
     * @param username username scelto per la verifica
     * @return {@code true} se disponibile, {@code false} se già utilizzato
     * @throws OfflineModeException se il client è offline
     * @throws ConnessioneServerException se il server remoto non è raggiungibile
     */
    boolean isUsernameDisponibile(String username);

    /**
     * Verifica se un token di convalida Esperto esiste ed è ancora inutilizzato.
     *
     * @param codiceToken codice del token da controllare
     * @return {@code true} se il token è valido e disponibile, {@code false} altrimenti
     * @throws OfflineModeException       se il client è offline
     * @throws ConnessioneServerException se il server remoto non è raggiungibile
     */
    boolean isTokenEspertoDisponibile(String codiceToken);

    /**
     * Registra un nuovo account (Lettore o Esperto se presente {@code codiceToken}),
     * salva gli interessi selezionati e associa le sorgenti RSS predefinite ({@code RF_GSF_01}).
     *
     * @param request dati completi di registrazione
     * @return sessione autenticata del nuovo utente
     * @throws OfflineModeException se il client è offline
     * @throws ConflittoDatiException se lo username è già registrato
     * @throws TokenNonValidoException se il token esperto fornito non è valido o è già usato
     * @throws ValidazioneException se uno o più campi obbligatori non sono validi
     * @throws ConnessioneServerException se il server remoto non è raggiungibile
     * @throws ArchivioException in caso di errore durante il salvataggio
     */
    SessioneDTO registraUtente(RegistrazioneRequest request);

    /**
     * Recupera i dati anagrafici, il ruolo e gli interessi dell'utente specificato.
     *
     * @param idUtente identificativo dell'utente
     * @return profilo pubblico dell'utente
     * @throws SessioneScadutaException se la sessione online è scaduta
     * @throws RisorsaNonTrovataException se l'account non esiste nell'archivio
     * @throws ArchivioException in caso di errore di lettura dall'archivio
     */
    UtenteDTO getProfiloUtente(Integer idUtente);

    /**
     * Aggiorna i dati anagrafici e/o la password dell'utente specificato
     *
     * @param idUtente identificativo dell'utente
     * @param request nuovi dati del profilo
     * @return profilo utente aggiornato
     * @throws  OfflineModeException se il client è offline
     * @throws SessioneScadutaException se il token è scaduto
     * @throws ValidazioneException se i nuovi dati o password attuale non sono validi
     * @throws ConnessioneServerException se il server remoto è raggiungibile
     * @throws ArchivioException in caso di errore di aggiornamento
     */
    UtenteDTO modificaProfilo(Integer idUtente, ModificaProfiloRequest request);

    /**
     * Aggiorna l'insieme dei tag di interesse associati all'utente.
     *
     * @param idUtente identificativo utente
     * @param tagInteressi insieme tag selezionati nel catalogo predefinito
     * @throws OfflineModeException se il client è offline
     * @throws SessioneScadutaException se il token è scaduto
     * @throws ValidazioneException se i nuovi dati o password attuale non sono validi
     * @throws ConnessioneServerException se il server remoto è raggiungibile
     * @throws ArchivioException in caso di errore di aggiornamento
     */
    void aggiornaInteressiUtente(Integer idUtente, Set<String> tagInteressi);

    /**
     * Promuove un lettore al ruolo Esperto tramite token di convalida ({@code RF_GU_08})
     *
     * @param idUtente indentificativo utente
     * @param request richiesta contenente il codice del token
     * @return profilo utente aggiornato con ruolo Esperto
     * @throws  OfflineModeException se il client è offline
     * @throws SessioneScadutaException se il token è scaduto
     * @throws ValidazioneException se i nuovi dati o password attuale non sono validi
     * @throws ConnessioneServerException se il server remoto è raggiungibile
     * @throws ArchivioException in caso di errore di aggiornamento
     * @throws TokenNonValidoException se il token non esiste o è già associato a un altro utente
     */
    UtenteDTO abilitaRuoloEsperto(Integer idUtente, AbilitaEspertoRequest request);

    /**
     * Elimina l'account utente, le sue note e dati locali associati
     *
     * @param idUtente identificativo utente da eliminare
     * @throws  OfflineModeException se il client è offline
     * @throws SessioneScadutaException se il token è scaduto
     * @throws ValidazioneException se i nuovi dati o password attuale non sono validi
     * @throws ConnessioneServerException se il server remoto è raggiungibile
     * @throws ArchivioException in caso di errore di aggiornamento
     */
    void cancellaAccount(Integer idUtente);

    /* ====================================================
                SORGENTE FEED (GSF -> PER -> SYNC)
       ==================================================== */

    /**
     * Recuper le sorgenti RSS attualmente seguite dall'utente
     *
     * @param idUtente identificativo utente
     * @return lista delle sorgenti seguite (personali e predefinite)
     * @throws SessioneScadutaException se la sessione online è scaduta
     * @throws ArchivioException in caso di errore durante la lettura dell'archivio
     */
    List<SorgenteFeedDTO> getSorgentiSeguite(Integer idUtente);

    /**
     * Invia al sottosistema {@code SYNC} la richiesta di validazione, salvataggio
     * e prima sincronizzazione di una nuova sorgente RSS per l'utente che lo richiede
     *
     * @param idUtente identificativo utente
     * @param request URL e nome nuova sorgente RSS/Atom
     * @return stato iniziale del ciclo di sincronizzazione avviato
     * @throws  OfflineModeException se il client è offline
     * @throws SessioneScadutaException se il token di sessione è scaduto
     * @throws FeedNonValidoException se l'URL non è valido o non espone il feed RSS/Atom
     * @throws ConflittoDatiException se la sorgente è già seguita dall'utente
     * @throws  ConnessioneServerException se il server remoto non è raggiungibile
     * @throws ArchivioException in aso di errore di persistenza
     */
    StatoSincronizzazioneDTO aggiungiSorgente(Integer idUtente, NuovaSorgenteRequest request);

    /**
     * Rimuove una sorgente feed dalla lista delle fonti seguite dall'utente indicato
     *
     * @param idUtente identificativo utente
     * @param idSorgente identificativo sorgente da rimuovere
     * @throws OfflineModeException se il client è offline
     * @throws  SessioneScadutaException se il token di sessione è scaduto
     * @throws RisorsaNonTrovataException se la sorgente non risulta associata all'utente
     * @throws ConnessioneServerException se il server remoto non è raggiungibile
     * @throws  ArchivioException in caso di errore durante la rimozione
     */
    void eliminaSorgente(Integer idUtente, Integer idSorgente);

    /**
     * Avvia la sincronizzazione manuale asincrona delle sorgenti seguite
     * dall'utente indicato nel sottosistema {@code SYNC}
     *
     * @param idUtente identificativo utente
     * @return stato iniziale ciclo di sincronizzazione avviato
     * @throws OfflineModeException se il client è offline
     * @throws SessioneScadutaException se il token di sessione è scaduto
     * @throws ConnessioneServerException se il server remoto non è raggiungibile
     * @throws ArchivioException in caso di errore di avvio
     */
    StatoSincronizzazioneDTO avviaSincronizzazioneManuale(Integer idUtente);

    /**
     * Interroga {@code SYNC} sullo stato di avanzamento di una sincronizzazione asincrona
     *
     * @param idSincronizzazione identificativo ciclo di sincronizzazione
     * @return stato corrente {@code IN_CORSO}, {@code COMPLETATA} o {@code FALLITA}
     * @throws OfflineModeException se il client è offline
     * @throws SessioneScadutaException se il token di sessione è scaduto
     * @throws  RisorsaNonTrovataException se l'identificativo non corrisponde ad alcuna sincronizzazione
     * @throws ConnessioneServerException se il server remoto non è raggiungibile
     */
    StatoSincronizzazioneDTO getStatoSincronizzazione(Integer idSincronizzazione);


    /* ======================================================================
       CATALOGO INTERESSI E VISUALIZZAZIONE BACHECA NOTIZIE (VBN - GU - GAC )
       ====================================================================== */

    /**
     * Restituisce il catalogo gerarchico degli interessi in sola lettura
     *
     * @return lista completa interessi del catalogo
     * @throws ArchivioException in caso di errore durante la lettura del catalogo
     */
    List<InteresseDTO> getCatalogoInteressi();

    /**
     * Recupera le notizie pertinenti agli interessi e alle sorgenti seguite dall'utente.
     * In modalità offline restituisce fino alle ultime 20 notizie per interesse della copia locale ({@code DG_02})
     *
     * @param idUtente identificativo utente
     * @return lista notizie bacheca
     * @throws  SessioneScadutaException se la sessione online è scaduta
     * @throws ArchivioException in caso di errore durante il caricamento
     */
    List<NotiziaDTO> getNotizieBacheca(Integer idUtente);

    /**
     * Recupera le notizie della bacheca dell'utente per una specifica tematica
     *
     * @param idUtente identificativo utente
     * @param tagInteresse tag della tematica su cui filtrare (non nullo nè vuoto)
     * @return lista delle notizie corrispondenti al tag indicato
     * @throws SessioneScadutaException se la sessione online è scaduta
     * @throws ArchivioException in caso di errore durante il caricamento
     */
    List<NotiziaDTO> getNotizieBacheca(Integer idUtente, String tagInteresse);

    /**
     * Recupera il dettaglio completo della notizia, compreso le note editoriali degli esperti
     *
     * @param idNotizia identificativo notizia
     * @return DTO della notizia con la lista delle note esperti
     * @throws SessioneScadutaException se la sessione online è scaduta
     * @throws RisorsaNonTrovataException se la notizia non è presente nell'archivio corrente
     * @throws ArchivioException in caso di errore durante il caricamento
     */
    NotiziaDTO getDettaglioNotizia(Integer idNotizia);

    /* ====================================================
                GESTIONE NOTE ESPERTO (GNE)
       ==================================================== */

    /**
     * Salva una nota editoriale associata alla notizia.
     * Il ruolo Esperto viene verificato lato client e server ({@code SRV})
     *
     * @param idUtente identificativo utente
     * @param idNotizia identificativo notizia
     * @param request contenuto testuale nota
     * @return nota creata e persistente
     * @throws OfflineModeException se il client è offline
     * @throws SessioneScadutaException se il token di sessione è scaduto
     * @throws AutorizzazioneException se l'utente non è un Esperto
     * @throws RisorsaNonTrovataException se la notizia indicata non esiste
     * @throws ValidazioneException se il testo della nota è vuoto o non valido
     * @throws ConnessioneServerException se il server remoto è raggiungibile
     * @throws ArchivioException in caso di errore di persistenza
     */
    NotaEspertoDTO inserisciNota(Integer idUtente, Integer idNotizia, NotaRequest request);

    /**
     * Modifica il testo di una nota esperto precedentemente creata dallo stesso.
     *
     * @param idUtente identificativo utente
     * @param idNota identificativo nota
     * @param request nuovo testo della nota
     * @return nota aggiornata
     * @throws OfflineModeException se il client è offline
     * @throws SessioneScadutaException se il token di sessione è scaduto
     * @throws AutorizzazioneException se l'utente non è un Esperto o non è l'autore della nota
     * @throws RisorsaNonTrovataException se la nota indicata non esiste
     * @throws ValidazioneException se il testo della nota è vuoto o non valido
     * @throws ConnessioneServerException se il server remoto è raggiungibile
     * @throws ArchivioException in caso di errore di persistenza
     */
    NotaEspertoDTO modificaNota(Integer idUtente, Integer idNota, NotaRequest request);

    /**
     * Elimina una nota editoriale pubblicata dall'esperto
     *
     * @param idUtente identificativo utente
     * @param idNota identificativo nota
     * @throws OfflineModeException se il client è offline
     * @throws SessioneScadutaException se il token di sessione è scaduto
     * @throws AutorizzazioneException se l'utente non è un Esperto o non è l'autore della nota
     * @throws RisorsaNonTrovataException se la nota indicata non esiste
     * @throws ConnessioneServerException se il server remoto è raggiungibile
     * @throws ArchivioException in caso di errore di persistenza
     */
    void eliminaNota(Integer idUtente, Integer idNota);

}