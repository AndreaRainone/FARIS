package it.unisa.nc13.faris.client.gu.application;

import it.unisa.nc13.faris.common.dto.auth.SessioneDTO;
import it.unisa.nc13.faris.common.dto.bacheca.InteresseDTO;
import it.unisa.nc13.faris.common.dto.utente.AbilitaEspertoRequest;
import it.unisa.nc13.faris.common.dto.utente.ModificaProfiloRequest;
import it.unisa.nc13.faris.common.dto.utente.RegistrazioneRequest;
import it.unisa.nc13.faris.common.dto.utente.UtenteDTO;
import it.unisa.nc13.faris.common.exception.*;

import java.util.List;
import java.util.Set;

/**
 * Interfaccia dei servizi del sottosistema Gestione Utente e Profilazione ({@code GU}).
 *
 * <p>Realizza {@code UC_GU_01} ({@code RF_GU_01}, {@code RF_GU_02}) e la gestione
 * dell'area utente ({@code RF_GU_05}, {@code RF_GU_06}, {@code RF_GU_07}, {@code RF_GU_08}).</p>
 *
 * @author Andrea Rainone
 * @version 1.0
 * @since 1.0
 */
public interface GestioneUtenteService {

    /**
     * Verifica username se disponibile durante la fase di registrazione
     *
     * @param username username candidato
     * @return {@code true} se disponibile, {@code false} se già registrato
     * @throws OfflineModeException se il client è offline
     * @throws ConnessioneServerException se il server remoto non è raggiungibile
     */
    boolean isUsernameDisponibile(String username);

    /**
     * Verifica se il token di convalida a Esperto è disponibile e valido
     *
     * @param codiceToken codice token inserito
     * @return {@code true} se disponibile ed esiste, {@code false} altrimenti
     * @throws OfflineModeException se il client è offline
     * @throws ConnessioneServerException se il server remoto non è raggiungibile
     */
    boolean isTokenEspertoValido(String codiceToken);

    /**
     * Registra un nuovo utente. (Lettore se {@code codiceToken} è assente, Esperto dopo aver verificato validità e disponibilità del token).
     * Attiva la sessione, associa le sorgenti feed RSS predefinite
     * ({@code RF_GU_01}, {@code RF_GU_02}, {@code RF_GSF_01})
     *
     * @param request dati anagrafici, credenziali, interessi e token (opzionale)
     * @return sessione autenticata del nuovo utente
     * @throws OfflineModeException se il client è offline
     * @throws ConflittoDatiException se lo username è già presente
     * @throws TokenNonValidoException se il token esperto indicato è invalido
     * @throws ConnessioneServerException se il server remoto non è raggiungibile
     * @throws ArchivioException in caso di errore durante il salvataggio
     */
    SessioneDTO registraUtente(RegistrazioneRequest request);

    /**
     * Recupera i dati personali, ruolo e interessi dell'utente autenticato ({@code RF_GU_05})
     *
     * @return DTO con profilo utente corrente
     * @throws SessioneScadutaException se la sessione è scaduta
     * @throws RisorsaNonTrovataException se l'account non esiste più nell'archivio
     * @throws ArchivioException in caso di errore nel recupero dati
     */
    UtenteDTO visualizzaAreaUtente();

    /**
     * Modifica dati anagrafici e/o password dell'utente autenticato {@code RF_GU_06})
     *
     * @param request nuovi dati profilo
     * @return profilo utente aggiornato
     * @throws OfflineModeException se il client è offline
     * @throws SessioneScadutaException se la sessione è scaduta
     * @throws ValidazioneException se i nuovi dati o password attuale non sono validi
     * @throws ConnessioneServerException se il server remoto non è raggiungibile
     * @throws ArchivioException in caso di errore durante l'aggiornamento
     */
    UtenteDTO modificaProfilo(ModificaProfiloRequest request);

    /**
     * Aggiorna gli interessi delezionati dall'utente autenticato dal catalogo predefinito
     *
     * @param tagInteressi insieme di tag di interesse scelti
     * @throws OfflineModeException se il client è offline
     * @throws SessioneScadutaException se la sessione è scaduta
     * @throws ValidazioneException se la selezione contiene tag non validi o {@code ALTRO}
     * @throws ConnessioneServerException se il server remoto non è raggiungibile
     * @throws ArchivioException in caso di errore durante l'aggiornamento
     */
    void aggiornaInteressi(Set<String> tagInteressi);

    /**
     * Restituisce il catalogo gerarchico degli interessi selezionabili dell'utente, escludendo i tag di sistema {@code ALTRO}
     *
     * @return lista degli interessi selezionabili
     * @throws ArchivioException in caso di errore durante la lettura del catalogo
     */
    List<InteresseDTO> getCatalogoInteressiSelezionabili();

    /**
     * Abilita l'utente autenticato (LETTORE) al ruolo esperto tramite codice token valido ({@code RF_GU_08}),
     * aggiornando il ruolo della sessione corrente
     *
     * @param request richiesta contenente il codice di convalida
     * @return profilo utente aggiornato con ruolo Esperto
     * @throws OfflineModeException se il client è offline
     * @throws SessioneScadutaException se la sessione è scaduta
     * @throws TokenNonValidoException se il token non è valido o già usato
     * @throws ConnessioneServerException se il server remoto non è raggiungibile
     * @throws ArchivioException in caso di errore durante l'aggiornamento
     */
    UtenteDTO abilitaRuoloEsperto(AbilitaEspertoRequest request);

    /**
     * Elimina in modo definitivo l'account e le note dell'utente autenticato ({@code RF_GU_07})
     * invalidando la sessione locale corrente
     */
    void cancellaAccount();

}
