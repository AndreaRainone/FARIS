package it.unisa.nc13.faris.client.aut.application;

import it.unisa.nc13.faris.common.domain.Ruolo;
import it.unisa.nc13.faris.common.dto.auth.LoginRequest;
import it.unisa.nc13.faris.common.dto.auth.SessioneDTO;
import it.unisa.nc13.faris.common.exception.ArchivioException;
import it.unisa.nc13.faris.common.exception.AutenticazioneException;
import it.unisa.nc13.faris.common.exception.ConnessioneServerException;

import java.util.Optional;

/**
 * Interfaccia dei servizi del sottosistema Autenticazione ({@code AUT}).
 *
 * <p>Gestisce login online e offline ({@code RF_GU_03})
 * logout ({@code RF_GU_04}),
 * validità della sessione di 24 ore ({@code DG_05}),
 * condivisione dello stato di sessione verso gli altri sottosistemi client.</p>
 *
 * @author Andrea Rainone
 * @version 1.0
 * @since 1.0
 */
public interface AutenticazioneService {

    /**
     * Effettua l'accesso identificandosi sul server remoto oppure, se il client è offline,
     * passa alla verifica locale delle credenziali.
     *
     * @param request credenziali accesso utente
     * @return sessione autenticata
     * @throws AutenticazioneException se le credenziali sono errate o l'accesso offline non è consentito
     * @throws ConnessioneServerException se il server non è raggiungibile in modalità online
     * @throws ArchivioException in caso di errore di accesso alla copia locale
     */
    SessioneDTO login(LoginRequest request);

    /**
     * Valida le credenziali in modalità offline, confrontando l'hash memorizzato nella copia locale.
     * Inoltre verifica che l'ultimo accesso online risalga a meno di 7 giorni prima ({@code UCBC_01})
     *
     * @param request credenziali inserite dall'utente
     * @return sessione offline in sola lettura
     * @throws AutenticazioneException se le credenziali locali mancano, non coincidono o hanno superato la validità di 7 giorni
     * @throws ArchivioException in caso di errore di lettura alla copia locale
     */
    SessioneDTO verificaCredenzialiOffline(LoginRequest request);

    /**
     * Termina la sessione corrente invalidando il token sul server (se online) e pulendo lo stato locale in memoria
     *
     * @throws ConnessioneServerException se il server remoto non è raggiungibile durante il logout online
     * @throws ArchivioException in caso di errore nella pulizia locale
     */
    void logout();

    /**
     * Registra in memoria una sessione già ottenuta
     *
     * @param sessione sessione da impostare come attiva
     */
    void registraSessione(SessioneDTO sessione);

    /**
     * Aggiorna il ruolo associato alla sessione corrente in memoria (es. abilitazione esperto tramite {@code RF_GU_08})
     *
     * @param nuovoRuolo ruolo aggiornato all'utente corrente
     */
    void aggiornaRuoloCorrente(Ruolo nuovoRuolo);

    /**
     * Termina la sessione locale senza effettuare chiamate di logout remoto
     * (es. dopo cancellazione account o sessione scaduta)
     */
    void invalidaSessioneLocale();

    /**
     * Restituisce la sessione dell'utente attualmente autenticato
     *
     * @return {@link Optional} con la sessione corrente, oppure vuoto se nessun utente è autenticato
     */
    Optional<SessioneDTO> getSessioneCorrente();

    /**
     * Restituisce il ruolo dell'utente attualmente autenticato
     *
     * @return {@link Optional} contenente {@link Ruolo#LETTORE} o {@link Ruolo#ESPERTO}, oppure vuoto se non autenticato
     */
    Optional<Ruolo> getRuoloCorrente();

    /**
     * Verifica se l'utente corrente è autenticato e possiede il ruolo Esperto
     *
     * @return {@code true} se l'utente ha ruolo {@link Ruolo#ESPERTO}, {@code false} altrimenti
     */
    boolean isEsperto();

    /**
     * Verifica se la sessione corrente è attiva o se è stata superata la durata massima di 24 ore ({@code DG_05})
     *
     * @return {@code true} se la sessione è valida, {@code false} se assente o scaduta
     */
    boolean isSessioneValida();

}
