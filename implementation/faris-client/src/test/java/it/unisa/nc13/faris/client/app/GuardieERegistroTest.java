package it.unisa.nc13.faris.client.app;

import it.unisa.nc13.faris.client.navigazione.ConfigurazioneVista;
import it.unisa.nc13.faris.client.navigazione.Destinazione;
import it.unisa.nc13.faris.client.navigazione.EsitoGuardia;
import it.unisa.nc13.faris.client.navigazione.ModalitaApertura;
import it.unisa.nc13.faris.common.dto.bacheca.NotaEspertoDTO;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.*;

public class GuardieERegistroTest {

    @Test
    void guardiaSessioneContentePubblicheEReindirizzaProtette(){
        AtomicBoolean autenticato = new AtomicBoolean(false);
        AtomicBoolean notificato = new AtomicBoolean(false);
        Destinazione login = new Destinazione.Login();

        GuardiaSessione guardia = new GuardiaSessione(autenticato::get, login, () -> notificato.set(true));

        assertInstanceOf(EsitoGuardia.Consenti.class, guardia.controlla(new Destinazione.Registrazione()));
        assertFalse(notificato.get());

        EsitoGuardia esito = guardia.controlla(new Destinazione.Bacheca());
        assertEquals(new EsitoGuardia.Reindirizza(login), esito);
        assertTrue(notificato.get());

        autenticato.set(true);
        assertInstanceOf(EsitoGuardia.Consenti.class, guardia.controlla(new Destinazione.Bacheca()));
    }

    @Test
    void guardiaSoloEspertoBloccaSoloNotaEspertoPerLettore(){
        AtomicBoolean esperto = new AtomicBoolean(false);
        AtomicBoolean notificato = new AtomicBoolean(false);

        GuardiaSoloEsperto guardia = new GuardiaSoloEsperto(esperto::get, () -> notificato.set(true));

        assertInstanceOf(EsitoGuardia.Consenti.class, guardia.controlla(new Destinazione.Bacheca()));
        assertInstanceOf(EsitoGuardia.Blocca.class, guardia.controlla((Destinazione.NotaEsperto.perInserimento(5))));
        assertTrue(notificato.get());

        esperto.set(true);
        assertInstanceOf(EsitoGuardia.Consenti.class, guardia.controlla(Destinazione.NotaEsperto.perInserimento(5)));
    }

    @Test
    void registroVisteRisolveTutteLeDestinazioni(){

        RegistroVisteFaris registro = new RegistroVisteFaris();
        NotaEspertoDTO nota = new NotaEspertoDTO(1, "Nota", LocalDateTime.now(), 2, "nicoletta", 10);

        List<Destinazione> tutte = List.of(
                new Destinazione.Login(),
                new Destinazione.Registrazione(),
                new Destinazione.Bacheca(),
                new Destinazione.DettaglioNotizia(1),
                new Destinazione.AreaUtente(),
                new Destinazione.GestioneFonti(),
                new Destinazione.ChatAssistente(),
                Destinazione.NotaEsperto.perInserimento(10),
                Destinazione.NotaEsperto.perModifica(10, nota)
        );

        for (Destinazione d : tutte){
            ConfigurazioneVista cfg = registro.risolvi(d);
            assertNotNull(cfg);
            assertTrue(cfg.percorsoFXML().startsWith("/view/"));
        }

        assertEquals(ModalitaApertura.SECONDARIA_NON_MODALE, registro.risolvi(new Destinazione.ChatAssistente()).modalita());
        assertEquals(ModalitaApertura.MODALE, registro.risolvi(Destinazione.NotaEsperto.perInserimento(10)).modalita());
        assertNotEquals(
                registro.risolvi(Destinazione.NotaEsperto.perInserimento(10)).titolo(),
                registro.risolvi(Destinazione.NotaEsperto.perModifica(10, nota)).titolo()
        );
    }
}
