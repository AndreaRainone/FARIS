package it.unisa.nc13.faris.client.navigazione;

import it.unisa.nc13.faris.common.dto.bacheca.NotaEspertoDTO;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class NavigatoreConGuardieTest {

    @Mock
    private VisualizzatoreSchermate visualizzatore;

    @Test
    void tutteLeGuardieConsentonoMostraDestinazione(){
        NavigatoreConGuardie navigatore = new NavigatoreConGuardie(visualizzatore, List.of(d -> new EsitoGuardia.Consenti()));
        Destinazione bacheca = new Destinazione.Bacheca();

        navigatore.vaiA(bacheca);

        verify(visualizzatore, never()).chiudiFinestreSecondarie();
        verify(visualizzatore).mostra(bacheca);
    }

    @Test
    void guardiaCheBloccaInterrompeSenzaToccareLeFinestre(){
        GuardiaNavigazione guardiaSeconda = mock(GuardiaNavigazione.class);
        NavigatoreConGuardie navigatore = new NavigatoreConGuardie(visualizzatore, List.of(d -> new EsitoGuardia.Blocca(), guardiaSeconda));
        navigatore.vaiA(new Destinazione.NotaEsperto(10));

        verifyNoInteractions(guardiaSeconda);
        verifyNoInteractions(visualizzatore);
    }

    @Test
    void guardiaCheReindirizzaChiudeFinestreSecondarieEMostraAlternativa(){
        Destinazione login = new Destinazione.Login();
        GuardiaNavigazione guardia = d -> (d instanceof Destinazione.Login) ? new EsitoGuardia.Consenti() : new EsitoGuardia.Reindirizza(login);
        NavigatoreConGuardie navigatore = new NavigatoreConGuardie(visualizzatore, List.of(guardia));

        navigatore.vaiA(new Destinazione.Bacheca());

        verify(visualizzatore).chiudiFinestreSecondarie();
        verify(visualizzatore).mostra(login);
        verify(visualizzatore, never()).mostra(new Destinazione.Bacheca());

    }

    @Test
    void reindirizzamentoCiclicoLanciaIllegalStateException(){
        NavigatoreConGuardie navigatore = new NavigatoreConGuardie(visualizzatore, List.of(d -> new EsitoGuardia.Reindirizza(d)));
        assertThrows(IllegalStateException.class, () -> navigatore.vaiA(new Destinazione.Bacheca()));
    }

    @Test
    void chiusureDelegateAlVisualizzatore(){
        NavigatoreConGuardie navigatore = new NavigatoreConGuardie(visualizzatore, List.of());

        navigatore.chiudiFinestra(Destinazione.ChatAssistente.class);
        navigatore.chiudiFinestreSecondarie();
        navigatore.chiudiTutto();

    }

    @Test
    void destinazioneConParametriEspongonoStatoCorretto(){
        Destinazione.ChatAssistente generale = new Destinazione.ChatAssistente();
        assertFalse(generale.haContestoNotizia());
        Destinazione.ChatAssistente contestuale = new Destinazione.ChatAssistente(7);
        assertTrue(contestuale.haContestoNotizia());
        assertEquals(7, contestuale.idNotizia());

        Destinazione.NotaEsperto inserimento = Destinazione.NotaEsperto.perInserimento(10);
        assertFalse(inserimento.isModifica());
        assertEquals(10, inserimento.idNotizia());

        NotaEspertoDTO nota = new NotaEspertoDTO(1, "Testo", LocalDateTime.now(), 2, "nicoletta", 10);
        Destinazione.NotaEsperto modifica = Destinazione.NotaEsperto.perModifica(10, nota);
        assertTrue(modifica.isModifica());
        assertEquals(nota, modifica.notaEsistente());
    }
}
