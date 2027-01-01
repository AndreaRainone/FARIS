package it.unisa.nc13.faris.common.dto.sync;

import it.unisa.nc13.faris.common.dto.bacheca.InteresseDTO;
import it.unisa.nc13.faris.common.dto.bacheca.NotaEspertoDTO;
import it.unisa.nc13.faris.common.dto.bacheca.NotiziaDTO;
import it.unisa.nc13.faris.common.dto.feed.SorgenteFeedDTO;
import it.unisa.nc13.faris.common.dto.utente.UtenteDTO;

import java.util.List;

/**
 * Pacchetto completo restituito da {@code SRV} per aggiornare la copia locale SQLite del client
 * con le ultime 20 notizie per interesse, le relative note, le sorgenti seguite e il catalogo
 * ({@code DG_02}).
 *
 * @param profilo profilo dell'utente autenticato, con i propri interessi e il suo ruolo
 * @param catalogoInteressi catalogo gerarchico completo degli interessi
 * @param sorgentiSeguite   elenco delle sorgenti feed seguite dall'utente
 * @param notizie           ultime 20 notizie per ciascun interesse seguito dall'utente
 * @param note              note editoriali associate alle notizie incluse nello snapshot
 * @author Andrea Rainone
 * @version 1.0
 * @since 1.0
 */

public record LocaleDTO(
        UtenteDTO profilo,
        List<InteresseDTO> catalogoInteressi,
        List<SorgenteFeedDTO> sorgentiSeguite,
        List<NotiziaDTO> notizie,
        List<NotaEspertoDTO> note
) {

    public LocaleDTO{
        catalogoInteressi = (catalogoInteressi == null) ? List.of() : List.copyOf(catalogoInteressi);
        sorgentiSeguite = (sorgentiSeguite == null) ? List.of() : List.copyOf(sorgentiSeguite);
        notizie = (notizie == null) ? List.of() : List.copyOf(notizie);
        note = (note == null) ? List.of() : List.copyOf(note);
    }
}
