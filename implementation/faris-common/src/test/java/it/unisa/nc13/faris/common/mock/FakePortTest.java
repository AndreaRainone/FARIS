package it.unisa.nc13.faris.common.mock;

import it.unisa.nc13.faris.common.domain.Ruolo;
import it.unisa.nc13.faris.common.domain.StatoSincronizzazione;
import it.unisa.nc13.faris.common.dto.auth.SessioneDTO;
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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

public class FakePortTest {

    private FakeArchivioPort archivio;
    private FakeLLMPort llm;

    @BeforeEach
    void setUp(){
        archivio = new FakeArchivioPort();
        llm = new FakeLLMPort();
    }

    // ======== AUTENTICAZIONE ======

    @Test
    void loginOnlineSessioneRuoloCorrettoTest(){
        SessioneDTO sessione = archivio.loginOnline("sabryterm", "sabrina123");
        assertEquals(Ruolo.LETTORE, sessione.ruolo());
    }

    @Test
    void loginOnlinePassErrataLanciaEccezioneTest(){
        assertThrows(
                AutenticazioneException.class,
                () -> archivio.loginOnline("sabryterm", "PasswordErrata")
        );
    }

    @Test
    void verificaValiditaSessioneTrueDopoLogin(){
        SessioneDTO sessione = archivio.loginOnline("nicoletta", "esperto123");
        assertTrue(archivio.verificaValiditaSessione(sessione.tokenSessione()));
    }

    @Test
    void logoutInvalidaSessioneAttivaTest(){
        SessioneDTO sessione = archivio.loginOnline("sabryterm", "sabrina123");
        archivio.logout(sessione.tokenSessione());
        assertFalse(archivio.verificaValiditaSessione(sessione.tokenSessione()));
    }

    // ======== MODALITA' OFFLINE ========

    @Test
    void loginOfflineFunzionaSenzaConnessioneTest(){
        archivio.setOnline(false);
        SessioneDTO sessione = archivio.loginOffline("sabryterm", "sabrina123");
        assertEquals("sabryterm", sessione.username());
    }

    @Test
    void scritturaModalitaOfflineLanciaEccezioneTest(){
        archivio.setOnline(false);
        assertThrows(
                OfflineModeException.class,
                () -> archivio.loginOnline("sabryterm", "sabrina123")
        );
    }

    // ====== GESTIONE UTENTE =====
    @Test
    void registraUtenteTokenValidoAssegnaEspertoTest(){
        RegistrazioneRequest req = new RegistrazioneRequest(
                "mario", "password123", "Mario", "Rossi",
                "Italia", LocalDate.of(1998,3,15),
                "ILM-001", Set.of("TECNOLOGIA")
        );
        SessioneDTO sessione = archivio.registraUtente(req);
        assertEquals(Ruolo.ESPERTO, sessione.ruolo());
    }

    @Test
    void registraUtenteConUsernameEsistenteLanciaEccezioneTest(){
        RegistrazioneRequest req = new RegistrazioneRequest(
                "sabryterm", "sabrina123", "Sabrina", "Terminiello",
                "Italia", LocalDate.of(2004, 6, 16),
                null, Set.of("ANIME")
        );
        assertThrows(ConflittoDatiException.class, () -> archivio.registraUtente(req));
    }

    @Test
    void abilitaEspertoTokenEsistenteLanciaEccezioneTest(){
        assertThrows(
                TokenNonValidoException.class,
                () -> archivio.abilitaRuoloEsperto(1, new AbilitaEspertoRequest("TOKEN-ERRATO"))
        );
    }

    @Test
    void modificaProfiloAggiornaNazioneTest(){
        ModificaProfiloRequest req = new ModificaProfiloRequest(
                "Sabrina", "Terminiello", LocalDate.of(2004, 6, 16),
                "Francia", null, null
        );
        UtenteDTO aggiornato = archivio.modificaProfilo(1, req);
        assertEquals("Francia", aggiornato.nazione());
    }

    @Test
    void aggiornaInteressiUtenteSostituisceTagSalvatiTest(){
        archivio.aggiornaInteressiUtente(1, Set.of("ATTUALITA"));
        UtenteDTO profilo = archivio.getProfiloUtente(1);
        assertEquals(Set.of("ATTUALITA"), profilo.tagInteressi());
    }

    @Test
    void cancellaAccountRimuoveUtenteArchivioTest(){
        archivio.cancellaAccount(1);
        assertThrows(RisorsaNonTrovataException.class, () -> archivio.getProfiloUtente(1));
    }

    // ==== FEED E SYNC ====
    @Test
    void aggiungiSorgenteIncrementaElencoSorgentiSeguiteTest(){
        archivio.aggiungiSorgente(1, new NuovaSorgenteRequest("https://example.com/rss.xml", "Example news"));
        List<SorgenteFeedDTO> seguite = archivio.getSorgentiSeguite(1);
        assertEquals(3, seguite.size());
    }

    @Test
    void eliminaSorgenteRimuoveFeedSeguiteTest(){
        archivio.eliminaSorgente(1,1);
        List<SorgenteFeedDTO> seguite = archivio.getSorgentiSeguite(1);
        assertEquals(1, seguite.size());
    }

    @Test
    void avviaSincronizzazioneManualeRestituisceCompletataTest(){
        StatoSincronizzazioneDTO stato = archivio.avviaSincronizzazioneManuale(1);
        assertEquals(StatoSincronizzazione.COMPLETATA, stato.stato());
    }

    // ==== BACHECA E NOTE ESPERTO ===
    @Test
    void getNotizieBachecaFiltrataPerTagTest(){
        List<NotiziaDTO> notizie = archivio.getNotizieBacheca(1, "SPORT");
        assertEquals(1, notizie.size());
    }

    @Test
    void inserisciNotaEspertoAggiungeNotaNotiziaTest(){
        archivio.inserisciNota(2,2,new NotaRequest("Commento tecnico partita"));
        NotiziaDTO dettaglio = archivio.getDettaglioNotizia(2);
        assertEquals(1, dettaglio.note().size());
    }

    @Test
    void inserisciNotaLettoreLanciaEccezioneTest(){
        assertThrows(
                AutorizzazioneException.class,
                () -> archivio.inserisciNota(1,1,new NotaRequest("Tentativo non autorizzato"))
        );
    }

    @Test
    void modificaNotaAggiornaTestoTest(){
        NotaEspertoDTO aggiornata = archivio.modificaNota(2, 1, new NotaRequest("Testo modificato"));
        assertEquals("Testo modificato", aggiornata.testo());
    }

    @Test
    void eliminaNotaRimuoveNotaDallaNotiziaTest(){
        archivio.eliminaNota(2, 1);
        NotiziaDTO dettaglio = archivio.getDettaglioNotizia(1);
        assertTrue(dettaglio.note().isEmpty());
    }

    // ====== FAKE LLM PORT =====

    @Test
    void llmGeneraRispostaPassaIlContenutoAllaCallback(){
        StringBuilder risposta = new StringBuilder();
        llm.generaRisposta("Cosa è FARIS?", "", List.of(), risposta::append);
        assertTrue(risposta.toString().contains("Cosa è FARIS?"));
    }

    @Test
    void llmNonDisponibileLanciaLLMException(){
        llm.setDisponibile(false);
        assertThrows(
                LLMException.class,
                () -> llm.generaRisposta("Ciao", "", List.of(), chunk -> {})
        );
    }

}
