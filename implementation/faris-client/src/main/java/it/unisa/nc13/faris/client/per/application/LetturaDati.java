package it.unisa.nc13.faris.client.per.application;

import it.unisa.nc13.faris.common.dto.bacheca.InteresseDTO;
import it.unisa.nc13.faris.common.dto.bacheca.NotiziaDTO;
import it.unisa.nc13.faris.common.dto.feed.SorgenteFeedDTO;
import it.unisa.nc13.faris.common.dto.utente.UtenteDTO;
import it.unisa.nc13.faris.common.exception.ArchivioException;
import it.unisa.nc13.faris.common.exception.ConnessioneServerException;
import it.unisa.nc13.faris.common.exception.RisorsaNonTrovataException;
import it.unisa.nc13.faris.common.exception.SessioneScadutaException;

import java.util.List;

/**
 * Interfaccia Strategy per le operazioni di sola lettura comuni all'archivio remoto
 * e alla copia locale SQLite ({@code DG_02}, {@code DG_06}, {@code DG_11}).
 *
 * <p>Permette ad {@code ArchivioService} di selezionare in modo trasparente la sorgente dati
 * tra {@link DatiRemoto} (modalità online) e {@link DatiLocali} (modalità offline),
 * evitando logica condizionale sulla connessione nei sottosistemi client.</p>
 *
 * @author Andrea Rainone
 * @version 1.0
 * @since 1.0
 */
public interface LetturaDati {

    /**
     * Recupera i dati personali, ruolo e interessi dell'utente ({@code RF_GU_05})
     *
     * @param idUtente identificativo univoco utente
     * @return profilo utente completo di interessi e ruolo
     * @throws RisorsaNonTrovataException se l'utente non esiste nell'archivio interrogato
     * @throws SessioneScadutaException   se la sessione online risulta scaduta o non valida
     * @throws ConnessioneServerException se l'archivio remoto non è raggiungibile
     * @throws ArchivioException          in caso di errore di lettura dall'archivio
     */
    UtenteDTO getProfiloUtente(Integer idUtente);

    /**
     * Restituisce l'elenco delle sorgenti feed RSS seguite dall'utente indicato.
     *
     * @param idUtente identificativo univoco dell'utente
     * @return lista delle sorgenti seguite (eventualmente vuota)
     * @throws RisorsaNonTrovataException se l'utente non esiste
     * @throws SessioneScadutaException   se la sessione online risulta scaduta
     * @throws ConnessioneServerException se l'archivio remoto non è raggiungibile
     * @throws ArchivioException          in caso di errore di lettura dall'archivio
     */
    List<SorgenteFeedDTO> getSorgentiSeguite(Integer idUtente);

    /**
     * Restituisce l'intero catalogo gerarchico degli interessi di sistema.
     *
     * @return lista degli interessi del catalogo
     * @throws ConnessioneServerException se l'archivio remoto non è raggiungibile
     * @throws ArchivioException          in caso di errore di lettura del catalogo
     */
    List<InteresseDTO> getCatalogoInteressi();

    /**
     * Recupera le notizie della bacheca filtrate sugli interessi e sulle sorgenti seguite
     * dall'utente, escludendo il tag di sistema {@code ALTRO} e includendo le relative note ({@code RF_VBN_01}).
     *
     * @param idUtente identificativo univoco dell'utente
     * @return lista ordinata delle notizie pertinenti con relative note degli esperti
     * @throws RisorsaNonTrovataException se l'utente non esiste
     * @throws SessioneScadutaException   se la sessione online risulta scaduta
     * @throws ConnessioneServerException se l'archivio remoto non è raggiungibile
     * @throws ArchivioException          in caso di errore di lettura dall'archivio
     */
    List<NotiziaDTO> getNotizieBacheca(Integer idUtente);

    /**
     * Recupera le notizie della bacheca ristrette a una specifica tematica (e relativi sotto-interessi)
     * tra quelle appartenenti alle sorgenti seguite dall'utente ({@code RF_VBN_03}).
     *
     * @param idUtente     identificativo univoco dell'utente
     * @param tagInteresse tag della tematica selezionata per il filtro
     * @return lista delle notizie filtrate con relative note degli esperti
     * @throws RisorsaNonTrovataException se l'utente non esiste
     * @throws SessioneScadutaException   se la sessione online risulta scaduta
     * @throws ConnessioneServerException se l'archivio remoto non è raggiungibile
     * @throws ArchivioException          in caso di errore di lettura dall'archivio
     */
    List<NotiziaDTO> getNotizieBacheca(Integer idUtente, String tagInteresse);

    /**
     * Recupera il dettaglio di una singola notizia completo delle note degli esperti associate ({@code RF_VBN_02}).
     *
     * @param idNotizia identificativo univoco della notizia
     * @return dettaglio della notizia con le note associate
     * @throws RisorsaNonTrovataException se la notizia non è presente nell'archivio interrogato
     * @throws SessioneScadutaException   se la sessione online risulta scaduta
     * @throws ConnessioneServerException se l'archivio remoto non è raggiungibile
     * @throws ArchivioException          in caso di errore di lettura dall'archivio
     */
    NotiziaDTO getDettaglioNotizia(Integer idNotizia);
}
