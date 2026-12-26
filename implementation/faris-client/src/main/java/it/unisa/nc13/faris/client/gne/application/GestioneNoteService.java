package it.unisa.nc13.faris.client.gne.application;

import it.unisa.nc13.faris.common.dto.bacheca.NotaEspertoDTO;
import it.unisa.nc13.faris.common.dto.bacheca.NotaRequest;
import it.unisa.nc13.faris.common.exception.*;

/**
 * Interfaccia dei servizi del sottosistema Gestione Note Esperto ({@code GNE}).
 *
 * <p>Consente agli utenti accreditati con ruolo Esperto di inserire, modificare ed eliminare
 * le proprie note editoriali sulle notizie ({@code RF_GNE_01}, {@code RF_GNE_02}, {@code RF_GNE_03}).
 * Non disponibile in modalità offline.</p>
 *
 * @author Andrea Rainone
 * @version 1.0
 * @since 1.0
 */

public interface GestioneNoteService {

    /**
     * Pubblica una nota di approfondimento associata alla notizia ({@code RF_GNE_01})
     *
     * @param idNotizia identificativo notizia a cui si riferisce la nota
     * @param request contenuto testuale nota
     * @return nota creata e persistita
     * @throws OfflineModeException se il client è offline
     * @throws SessioneScadutaException se la sessione è scaduta
     * @throws AutorizzazioneException se l'utente corrente non ha ruolo Esperto
     * @throws RisorsaNonTrovataException se la notizia indicata non esiste
     * @throws ValidazioneException se il testo della nota è vuota o non valido
     * @throws ConnessioneServerException se il server remoto non è raggiungibile
     * @throws ArchivioException in caso di errore di persistenza
     */
    NotaEspertoDTO inserisciNota(Integer idNotizia, NotaRequest request);

    /**
     * Modifica una nota precedentemente pubblicata dall'esperto corrente ({@code RF_GNE_02})
     *
     * @param idNota identificativo nota da aggiornare
     * @param request nuovo testo della nota
     * @return nota aggiornata
     * @throws OfflineModeException se il client è offline
     * @throws SessioneScadutaException se la sessione è scaduta
     * @throws AutorizzazioneException se l'utente corrente non ha ruolo Esperto o non è l'autore della nota
     * @throws RisorsaNonTrovataException se nota non esiste
     * @throws ValidazioneException se il nuovo testo della nota è vuota o non valido
     * @throws ConnessioneServerException se il server remoto non è raggiungibile
     * @throws ArchivioException in caso di errore di persistenza
     */
    NotaEspertoDTO modificaNota(Integer idNota, NotaRequest request);

    /**
     * Elimina una nota editoriale precedentemente pubblicata dall'esperto corrente ({@code RF_GNE_03})
     *
     * @param idNota identificativo nota da rimuovere
     * @throws OfflineModeException se il client è offline
     * @throws SessioneScadutaException se la sessione è scaduta
     * @throws AutorizzazioneException se l'utente corrente non ha ruolo Esperto o non è l'autore della nota
     * @throws RisorsaNonTrovataException se la nota indicata non esiste
     * @throws ConnessioneServerException se il server remoto non è raggiungibile
     * @throws ArchivioException in caso di errore di persistenza
     */
    void eliminaNota(Integer idNota);

}
