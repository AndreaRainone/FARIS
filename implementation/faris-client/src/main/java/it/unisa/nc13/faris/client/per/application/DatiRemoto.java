package it.unisa.nc13.faris.client.per.application;

import it.unisa.nc13.faris.common.dto.auth.SessioneDTO;
import it.unisa.nc13.faris.common.dto.bacheca.NotaEspertoDTO;
import it.unisa.nc13.faris.common.dto.bacheca.NotaRequest;
import it.unisa.nc13.faris.common.dto.feed.NuovaSorgenteRequest;
import it.unisa.nc13.faris.common.dto.feed.StatoSincronizzazioneDTO;
import it.unisa.nc13.faris.common.dto.sync.LocaleDTO;
import it.unisa.nc13.faris.common.dto.utente.AbilitaEspertoRequest;
import it.unisa.nc13.faris.common.dto.utente.ModificaProfiloRequest;
import it.unisa.nc13.faris.common.dto.utente.RegistrazioneRequest;
import it.unisa.nc13.faris.common.dto.utente.UtenteDTO;
import it.unisa.nc13.faris.common.exception.*;

import java.util.Set;

/**
 * Contratto dell'adapter REST verso il Server FARIS ({@code SRV} e {@code SYNC}).
 *
 * <p>Estende {@link LetturaDati} per partecipare allo Strategy Pattern in lettura e aggiunge
 * tutte le operazioni disponibili esclusivamente in modalità online: autenticazione remota,
 * scritture su account/sorgenti/note, operazioni di sincronizzazione verso {@code SYNC}
 * e download dello snapshot per la copia locale ({@code DG_06}).</p>
 *
 * @author Andrea Rainone
 * @version 1.0
 * @since 1.0
 */
public interface DatiRemoto extends LetturaDati{

    // === AUTENTICAZIONE E SESSIONE =====

    /**
     * Autentica l'utente sul server remoto tramite HTTPS e restituisce la nuova sessione ({@code RF_GU_03}).
     *
     * @param username username dell'utente
     * @param password password in chiaro trasmessa esclusivamente su canale HTTPS ({@code RNF_LEG_02})
     * @return sessione autenticata con token valido 24 ore ({@code DG_05})
     * @throws AutenticazioneException    se le credenziali non sono valide
     * @throws ConnessioneServerException se il server remoto non è raggiungibile
     * @throws ArchivioException          in caso di errore imprevisto lato server
     */
    SessioneDTO loginOnline(String username, String password);

    /**
     * Invalida sul server remoto il token di sessione indicato ({@code RF_GU_04}).
     *
     * @param tokenSessione token della sessione da terminare
     * @throws ConnessioneServerException se il server remoto non è raggiungibile
     * @throws ArchivioException          in caso di errore durante la disconnessione
     */
    void logout(String tokenSessione);

    /**
     * Verifica sul server remoto se il token di sessione indicato è ancora valido ({@code DG_05}, {@code UCBC_03}).
     *
     * @param tokenSessione token di sessione da validare
     * @return {@code true} se il token è attivo e non scaduto, {@code false} altrimenti
     * @throws ConnessioneServerException se il server remoto non è raggiungibile
     * @throws ArchivioException          in caso di errore imprevisto lato server
     */
    boolean verificaValiditaSessione(String tokenSessione);

    // ===== GESTIONE UTENTE ======

    /**
     * Verifica sul server se lo username non è già associato a un altro account.
     *
     * @param username username da controllare
     * @return {@code true} se disponibile, {@code false} se già in uso
     * @throws ConnessioneServerException se il server remoto non è raggiungibile
     * @throws ArchivioException          in caso di errore lato server
     */
    boolean isUsernameDisponibile(String username);

    /**
     * Verifica sul server se il token di convalida Esperto esiste ed è ancora disponibile.
     *
     * @param codiceToken codice del token di convalida
     * @return {@code true} se valido e disponibile, {@code false} altrimenti
     * @throws ConnessioneServerException se il server remoto non è raggiungibile
     * @throws ArchivioException          in caso di errore lato server
     */
    boolean isTokenEspertoDisponibile(String codiceToken);

    /**
     * Registra un nuovo account (Lettore o Esperto) nell'archivio condiviso, associando le fonti predefinite
     * ({@code RF_GU_01}, {@code RF_GU_02}, {@code RF_GSF_01}).
     *
     * @param request dati anagrafici, credenziali, interessi e token opzionale
     * @return sessione autenticata del nuovo utente
     * @throws ValidazioneException       se uno o più campi violano i vincoli di formato
     * @throws ConflittoDatiException     se lo username è già registrato
     * @throws TokenNonValidoException    se il token esperto è inesistente o già associato
     * @throws ConnessioneServerException se il server remoto non è raggiungibile
     * @throws ArchivioException          in caso di errore durante il salvataggio
     */
    SessioneDTO registraUtente(RegistrazioneRequest request);

    /**
     * Aggiorna i dati anagrafici e/o la password dell'utente sul server remoto ({@code RF_GU_06}).
     *
     * @param idUtente identificativo dell'utente autenticato
     * @param request  nuovi dati del profilo
     * @return profilo utente aggiornato
     * @throws SessioneScadutaException   se la sessione è scaduta
     * @throws AutorizzazioneException    se si tenta di modificare un account altrui
     * @throws ValidazioneException       se i nuovi dati non rispettano i vincoli
     * @throws RisorsaNonTrovataException se l'account non esiste più sul server
     * @throws ConnessioneServerException se il server remoto non è raggiungibile
     * @throws ArchivioException          in caso di errore durante l'aggiornamento
     */
    UtenteDTO modificaProfilo(Integer idUtente, ModificaProfiloRequest request);

    /**
     * Aggiorna l'insieme dei tag di interesse associati all'utente sul server remoto.
     *
     * @param idUtente     identificativo dell'utente autenticato
     * @param tagInteressi insieme dei tag selezionati dal catalogo (escluso {@code ALTRO})
     * @throws SessioneScadutaException   se la sessione è scaduta
     * @throws ValidazioneException       se l'insieme è vuoto o contiene tag non validi
     * @throws RisorsaNonTrovataException se l'utente non esiste
     * @throws ConnessioneServerException se il server remoto non è raggiungibile
     * @throws ArchivioException          in caso di errore durante l'aggiornamento
     */
    void aggiornaInteressiUtente(Integer idUtente, Set<String> tagInteressi);

    /**
     * Abilita un utente Lettore al ruolo Esperto tramite token di convalida ({@code RF_GU_08}).
     *
     * @param idUtente identificativo dell'utente autenticato
     * @param request  richiesta contenente il codice del token di convalida
     * @return profilo aggiornato con ruolo Esperto
     * @throws SessioneScadutaException   se la sessione è scaduta
     * @throws TokenNonValidoException    se il token è inesistente o già associato
     * @throws RisorsaNonTrovataException se l'utente non esiste
     * @throws ConnessioneServerException se il server remoto non è raggiungibile
     * @throws ArchivioException          in caso di errore durante l'aggiornamento
     */
    UtenteDTO abilitaRuoloEsperto(Integer idUtente, AbilitaEspertoRequest request);

    /**
     * Elimina definitivamente l'account utente e le relative note dall'archivio remoto ({@code RF_GU_07}).
     *
     * @param idUtente identificativo dell'utente autenticato
     * @throws SessioneScadutaException   se la sessione è scaduta
     * @throws AutorizzazioneException    se l'operazione non è autorizzata
     * @throws RisorsaNonTrovataException se l'utente non esiste
     * @throws ConnessioneServerException se il server remoto non è raggiungibile
     * @throws ArchivioException          in caso di errore durante la cancellazione
     */
    void cancellaAccount(Integer idUtente);

    // ====== SORGENTI FEED E SYNC ======

    /**
     * Inoltra al sottosistema {@code SYNC} la richiesta di validazione, salvataggio e prima sincronizzazione
     * di una nuova sorgente RSS ({@code RF_GSF_02}).
     *
     * @param idUtente identificativo dell'utente autenticato
     * @param request  URL e nome della nuova sorgente
     * @return stato iniziale del ciclo di sincronizzazione avviato
     * @throws SessioneScadutaException   se la sessione è scaduta
     * @throws ValidazioneException       se i parametri della richiesta non sono validi
     * @throws FeedNonValidoException     se l'URL non è raggiungibile o non espone un feed RSS/Atom valido
     * @throws ConflittoDatiException     se la sorgente è già seguita dall'utente
     * @throws ConnessioneServerException se il server remoto non è raggiungibile
     * @throws ArchivioException          in caso di errore lato server
     */
    StatoSincronizzazioneDTO aggiungiSorgente(Integer idUtente, NuovaSorgenteRequest request);

    /**
     * Rimuove la sorgente feed indicata dalla lista personale dell'utente sul server ({@code RF_GSF_03}).
     *
     * @param idUtente   identificativo dell'utente autenticato
     * @param idSorgente identificativo della sorgente da rimuovere
     * @throws SessioneScadutaException   se la sessione è scaduta
     * @throws RisorsaNonTrovataException se la sorgente non risulta seguita dall'utente
     * @throws ConnessioneServerException se il server remoto non è raggiungibile
     * @throws ArchivioException          in caso di errore durante la rimozione
     */
    void eliminaSorgente(Integer idUtente, Integer idSorgente);

    /**
     * Richiede al sottosistema {@code SYNC} l'avvio asincrono della sincronizzazione
     * delle sorgenti seguite dall'utente ({@code RF_GSF_05}).
     *
     * @param idUtente identificativo dell'utente autenticato
     * @return stato iniziale con l'identificativo del ciclo avviato
     * @throws SessioneScadutaException   se la sessione è scaduta
     * @throws ConnessioneServerException se il server remoto non è raggiungibile
     * @throws ArchivioException          in caso di errore durante l'avvio
     */
    StatoSincronizzazioneDTO avviaSincronizzazioneManuale(Integer idUtente);

    /**
     * Interroga il sottosistema {@code SYNC} per conoscere lo stato corrente di una sincronizzazione avviata.
     *
     * @param idSincronizzazione identificativo del ciclo di sincronizzazione
     * @return stato aggiornato ({@code IN_CORSO}, {@code COMPLETATA} o {@code FALLITA})
     * @throws SessioneScadutaException   se la sessione è scaduta
     * @throws RisorsaNonTrovataException se l'identificativo di sincronizzazione è sconosciuto
     * @throws ConnessioneServerException se il server remoto non è raggiungibile
     * @throws ArchivioException          in caso di errore lato server
     */
    StatoSincronizzazioneDTO getStatoSincronizzazione(Integer idSincronizzazione);

    // ======= NOTA ESPERTO (SCRITTURE) =======

    /**
     * Pubblica una nuova nota dell'esperto collegata alla notizia indicata ({@code RF_GNE_01}).
     *
     * @param idUtente  identificativo dell'esperto autenticato
     * @param idNotizia identificativo della notizia di riferimento
     * @param request   testo della nota
     * @return nota creata e persistita
     * @throws SessioneScadutaException   se la sessione è scaduta
     * @throws AutorizzazioneException    se l'utente non ha ruolo Esperto
     * @throws ValidazioneException       se il testo della nota è vuoto o composto solo da spazi
     * @throws RisorsaNonTrovataException se la notizia non esiste
     * @throws ConnessioneServerException se il server remoto non è raggiungibile
     * @throws ArchivioException          in caso di errore di persistenza
     */
    NotaEspertoDTO inserisciNota(Integer idUtente, Integer idNotizia, NotaRequest request);

    /**
     * Modifica il testo di una nota precedentemente pubblicata dall'esperto corrente ({@code RF_GNE_02}).
     *
     * @param idUtente identificativo dell'esperto autenticato
     * @param idNota   identificativo della nota da aggiornare
     * @param request  nuovo contenuto testuale
     * @return nota aggiornata
     * @throws SessioneScadutaException   se la sessione è scaduta
     * @throws AutorizzazioneException    se l'utente non è Esperto o non è l'autore della nota
     * @throws ValidazioneException       se il testo è vuoto o non valido
     * @throws RisorsaNonTrovataException se la nota non esiste
     * @throws ConnessioneServerException se il server remoto non è raggiungibile
     * @throws ArchivioException          in caso di errore di persistenza
     */
    NotaEspertoDTO modificaNota(Integer idUtente, Integer idNota, NotaRequest request);

    /**
     * Elimina una nota precedentemente pubblicata dall'esperto corrente ({@code RF_GNE_03}).
     *
     * @param idUtente identificativo dell'esperto autenticato
     * @param idNota   identificativo della nota da rimuovere
     * @throws SessioneScadutaException   se la sessione è scaduta
     * @throws AutorizzazioneException    se l'utente non è Esperto o non è l'autore della nota
     * @throws RisorsaNonTrovataException se la nota non esiste
     * @throws ConnessioneServerException se il server remoto non è raggiungibile
     * @throws ArchivioException          in caso di errore di persistenza
     */
    void eliminaNota(Integer idUtente, Integer idNota);

    // ===== COPIA LOCALE E CICLO DI VITA ====

    /**
     * Scarica dal server lo snapshot necessario ad aggiornare la copia locale dell'utente:
     * profilo, sorgenti seguite, catalogo interessi e ultime 20 notizie per ciascun interesse
     * con le relative note degli esperti ({@code DG_02}, {@code RNF_AF_01}).
     *
     * @param idUtente identificativo dell'utente autenticato
     * @return snapshot pronto per il salvataggio tramite {@link DatiLocali#aggiornaCopiaLocale(LocaleDTO)}
     * @throws SessioneScadutaException   se la sessione è scaduta
     * @throws RisorsaNonTrovataException se l'account non esiste più sul server ({@code UCBC_03})
     * @throws ConnessioneServerException se il server remoto non è raggiungibile
     * @throws ArchivioException          in caso di errore lato server
     */
    LocaleDTO getDatiCopiaLocale(Integer idUtente);

    /**
     * Rilascia le risorse di rete (es. {@code HttpClient}) dell'adapter remoto
     * durante l'arresto dell'applicazione ({@code UCBC_02}).
     */
    void chiudi();

}
