package it.unisa.nc13.faris.client.vbn.application;

import it.unisa.nc13.faris.common.dto.bacheca.InteresseDTO;
import it.unisa.nc13.faris.common.dto.bacheca.NotiziaDTO;
import it.unisa.nc13.faris.common.exception.ArchivioException;
import it.unisa.nc13.faris.common.exception.RisorsaNonTrovataException;
import it.unisa.nc13.faris.common.exception.SessioneScadutaException;

import java.util.List;

/**
 * Interfaccia dei servizi del sottosistema Visualizzazione Bacheca Notizie ({@code VBN}).
 *
 * <p>Realizza {@code UC_VBN_01} ({@code RF_VBN_01}, {@code RF_VBN_02}, {@code RF_VBN_03}),
 * operando sia online sia offline tramite {@code ArchivioPort}.</p>
 *
 * @author Andrea Rainone
 * @version 1.0
 * @since 1.0
 */
public interface BachecaService {

    /**
     * Carica le notizie della bacheca filtrate in base agli interessi e alle sorgenti seguite dall'utente autenticato ({@code RF_VBN_01})
     *
     * @return lista delle notizie pertinenti (escluse quelle con il tag {@code ALTRO})
     * @throws SessioneScadutaException se la sessione online è scaduta
     * @throws ArchivioException in caso di errore nel recupero notizie
     */
    List<NotiziaDTO> visualizzaBacheca();

    /**
     * Filtra la bacheca con le notizie appartenenti alla tematica specifica ({@code RF_VBN_03}).
     *
     * @param tagInteresse tematica su cui filtrare (se {@code null} o vuoto è uguale a {@link #visualizzaBacheca()} )
     * @return lista notizie filtrate per tag indicato
     * @throws SessioneScadutaException se la sessione online è scaduta
     * @throws ArchivioException in caso di errore nel recupero notizie
     */
    List<NotiziaDTO> filtraBacheca(String tagInteresse);

    /**
     * Recupera il dettaglio dell'articolo comprensivo delle eventuali note degli esperti ({@code RF_VBN_02})
     *
     * @param idNotizia identificativo notizia selezionata
     * @return DTO della notizia comprensivo della lista delle note esperto
     * @throws SessioneScadutaException se la sessione online è scaduta
     * @throws RisorsaNonTrovataException se la notizia richiesta non è disponibile
     * @throws ArchivioException in caso di errore durante il caricamento
     */
    NotiziaDTO consultaArticoloENote(Integer idNotizia);

    /**
     * Recupera catalogo interessi selezionabili per popolare i filtri della bacheca
     *
     * @return lista degli interessi del catalogo (escluso {@code ALTRO})
     * @throws ArchivioException in caso di errore durante la lettura del catalogo
     */
    List<InteresseDTO> getCatalogoInteressi();
}
