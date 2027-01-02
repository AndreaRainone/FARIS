package it.unisa.nc13.faris.client.per.storage;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpServer;
import it.unisa.nc13.faris.client.shared.config.ConfigurazioneClient;
import it.unisa.nc13.faris.common.domain.Ruolo;
import it.unisa.nc13.faris.common.domain.StatoSincronizzazione;
import it.unisa.nc13.faris.common.dto.auth.SessioneDTO;
import it.unisa.nc13.faris.common.dto.bacheca.InteresseDTO;
import it.unisa.nc13.faris.common.dto.bacheca.NotaEspertoDTO;
import it.unisa.nc13.faris.common.dto.bacheca.NotaRequest;
import it.unisa.nc13.faris.common.dto.bacheca.NotiziaDTO;
import it.unisa.nc13.faris.common.dto.feed.NuovaSorgenteRequest;
import it.unisa.nc13.faris.common.dto.feed.SorgenteFeedDTO;
import it.unisa.nc13.faris.common.dto.feed.StatoSincronizzazioneDTO;
import it.unisa.nc13.faris.common.dto.sync.LocaleDTO;
import it.unisa.nc13.faris.common.dto.utente.AbilitaEspertoRequest;
import it.unisa.nc13.faris.common.dto.utente.ModificaProfiloRequest;
import it.unisa.nc13.faris.common.dto.utente.RegistrazioneRequest;
import it.unisa.nc13.faris.common.dto.utente.UtenteDTO;
import it.unisa.nc13.faris.common.exception.ArchivioException;
import it.unisa.nc13.faris.common.exception.AutenticazioneException;
import it.unisa.nc13.faris.common.exception.AutorizzazioneException;
import it.unisa.nc13.faris.common.exception.ConflittoDatiException;
import it.unisa.nc13.faris.common.exception.ConnessioneServerException;
import it.unisa.nc13.faris.common.exception.FeedNonValidoException;
import it.unisa.nc13.faris.common.exception.RisorsaNonTrovataException;
import it.unisa.nc13.faris.common.exception.SessioneScadutaException;
import it.unisa.nc13.faris.common.exception.TokenNonValidoException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.IOException;
import java.io.OutputStream;
import java.net.ConnectException;
import java.net.InetSocketAddress;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpTimeoutException;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class DAORemotoTest {

    private HttpServer server;
    private HttpClient httpClient;
    private ObjectMapper mapper;
    private String baseUrl;
    private AtomicReference<String> tokenCorrente;
    private DAORemoto daoRemoto;

    @Mock
    private HttpClient mockHttpClient;

    @BeforeEach
    void setUp() throws IOException {
        mapper = DAORemoto.creaObjectMapperPredefinito();
        tokenCorrente = new AtomicReference<>("tok-sessione-valida");
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.start();

        baseUrl = "http://127.0.0.1:" + server.getAddress().getPort();
        httpClient = HttpClient.newHttpClient();
        daoRemoto = new DAORemoto(
                baseUrl,
                Duration.ofSeconds(5),
                httpClient,
                tokenCorrente::get,
                mapper
        );
    }

    @AfterEach
    void tearDown() {
        daoRemoto.chiudi();
        httpClient.shutdownNow();
        server.stop(0);
    }

    private void rispondiJson(String path, int status, Object payload) {
        server.createContext(path, exchange -> {
            byte[] bytes = (payload == null)
                    ? new byte[0]
                    : (payload instanceof String s ? s : mapper.writeValueAsString(payload)).getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().add("Content-Type", "application/json");
            exchange.sendResponseHeaders(status, bytes.length == 0 ? -1 : bytes.length);
            if (bytes.length > 0) {
                try (OutputStream os = exchange.getResponseBody()) {
                    os.write(bytes);
                }
            }
            exchange.close();
        });
    }

    // ==================== COSTRUTTORE, FACTORY E CICLO DI VITA ====================

    @Test
    @DisplayName("Costruttore rifiuta baseUrl con schema diverso da http/https")
    void costruttoreRifiutaSchemaNonHttp() {
        assertThrows(IllegalArgumentException.class,
                () -> new DAORemoto("ftp://example.com", Duration.ofSeconds(2), httpClient, () -> null, mapper));
    }

    @Test
    @DisplayName("Costruttore rifiuta baseUrl contenente query string")
    void costruttoreRifiutaBaseUrlConQuery() {
        assertThrows(IllegalArgumentException.class,
                () -> new DAORemoto("http://localhost:8080?x=1", Duration.ofSeconds(2), httpClient, () -> null, mapper));
    }

    @Test
    @DisplayName("Costruttore rifiuta timeout non positivo")
    void costruttoreRifiutaTimeoutNonPositivo() {
        assertThrows(IllegalArgumentException.class,
                () -> new DAORemoto(baseUrl, Duration.ZERO, httpClient, () -> null, mapper));
    }

    @Test
    @DisplayName("daConfigurazione costruisce DAORemoto funzionante e chiudibile")
    void daConfigurazioneCostruisceIstanzaFunzionante() {
        rispondiJson("/api/v1/interessi", 200, List.of(new InteresseDTO("ATTUALITA", "Attualità", null)));
        ConfigurazioneClient cfg = mock(ConfigurazioneClient.class);
        when(cfg.serverBaseUrl()).thenReturn(baseUrl + "/");
        when(cfg.serverConnectTimeout()).thenReturn(Duration.ofSeconds(2));
        when(cfg.serverReadTimeout()).thenReturn(Duration.ofSeconds(2));

        DAORemoto creato = DAORemoto.daConfigurazione(cfg, tokenCorrente::get);
        List<InteresseDTO> interessi = creato.getCatalogoInteressi();
        creato.chiudi();

        assertEquals(1, interessi.size());
    }

    @Test
    @DisplayName("Chiamata successiva a chiudi() lancia IllegalStateException")
    void chiamataDopoChiudiLanciaIllegalState() {
        daoRemoto.chiudi();
        assertThrows(IllegalStateException.class, () -> daoRemoto.getCatalogoInteressi());
    }

    @Test
    @DisplayName("chiudi() è idempotente su invocazioni ripetute")
    void chiudiIdempotente() {
        daoRemoto.chiudi();
        assertDoesNotThrow(() -> daoRemoto.chiudi());
    }

    // ==================== AUTENTICAZIONE (SRV) ====================

    @Test
    @DisplayName("TC_GU_22: loginOnline deserializza SessioneDTO per utente valido")
    void loginOnlineRestituisceSessione() {
        SessioneDTO attesa = new SessioneDTO("jwt-123", 1, "Paolo_Greco", Ruolo.LETTORE, Instant.parse("2026-12-20T12:00:00Z"));
        rispondiJson("/api/v1/auth/login", 200, attesa);

        SessioneDTO effettiva = daoRemoto.loginOnline("Paolo_Greco", "Faris_Paolo1");

        assertEquals("Paolo_Greco", effettiva.username());
    }

    @Test
    @DisplayName("TC_GU_21: loginOnline con 401 lancia AutenticazioneException")
    void loginOnlineConCredenzialiErrateLanciaEccezione() {
        rispondiJson("/api/v1/auth/login", 401,
                "{\"codice\":\"AUTENTICAZIONE_FALLITA\",\"messaggio\":\"Password errata\",\"timestamp\":\"2026-12-19T10:00:00Z\"}");

        assertThrows(AutenticazioneException.class,
                () -> daoRemoto.loginOnline("Paolo_Greco", "PasswordSbagliata9"));
    }

    @Test
    @DisplayName("loginOnline rifiuta username blank")
    void loginOnlineRifiutaUsernameBlank() {
        assertThrows(IllegalArgumentException.class, () -> daoRemoto.loginOnline("   ", "Faris_Paolo1"));
    }

    @Test
    @DisplayName("logout invia POST con header Authorization Bearer esplicito")
    void logoutInviaTokenEsplicito() {
        AtomicReference<String> authRicevuto = new AtomicReference<>();
        server.createContext("/api/v1/auth/logout", exchange -> {
            authRicevuto.set(exchange.getRequestHeaders().getFirst("Authorization"));
            exchange.sendResponseHeaders(204, -1);
            exchange.close();
        });

        daoRemoto.logout("tok-da-invalidare");

        assertEquals("Bearer tok-da-invalidare", authRicevuto.get());
    }

    @Test
    @DisplayName("logout con token blank non effettua richieste HTTP")
    void logoutConTokenBlankNonChiamaServer() {
        AtomicInteger chiamate = new AtomicInteger(0);
        server.createContext("/api/v1/auth/logout", exchange -> {
            chiamate.incrementAndGet();
            exchange.sendResponseHeaders(204, -1);
            exchange.close();
        });

        daoRemoto.logout("   ");

        assertEquals(0, chiamate.get());
    }

    @Test
    @DisplayName("verificaValiditaSessione restituisce true su 200 true")
    void verificaValiditaSessioneValidaRestituisceTrue() {
        rispondiJson("/api/v1/auth/sessione/valida", 200, Boolean.TRUE);

        assertTrue(daoRemoto.verificaValiditaSessione("tok-valido"));
    }

    @Test
    @DisplayName("verificaValiditaSessione restituisce false su 401 SESSIONE_SCADUTA")
    void verificaValiditaSessioneScadutaRestituisceFalse() {
        rispondiJson("/api/v1/auth/sessione/valida", 401,
                "{\"codice\":\"SESSIONE_SCADUTA\",\"messaggio\":\"Sessione scaduta\",\"timestamp\":\"2026-12-19T10:00:00Z\"}");

        assertFalse(daoRemoto.verificaValiditaSessione("tok-scaduto"));
    }

    @Test
    @DisplayName("verificaValiditaSessione restituisce false su token blank")
    void verificaValiditaSessioneBlankRestituisceFalse() {
        assertFalse(daoRemoto.verificaValiditaSessione("   "));
    }

    // ==================== GESTIONE UTENTE (SRV) ====================

    @Test
    @DisplayName("isUsernameDisponibile invia query param codificato")
    void isUsernameDisponibileInviaQueryCodificata() {
        AtomicReference<String> query = new AtomicReference<>();
        server.createContext("/api/v1/utenti/disponibilita-username", exchange -> {
            query.set(exchange.getRequestURI().getRawQuery());
            byte[] bytes = "true".getBytes(StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(200, bytes.length);
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(bytes);
            }
            exchange.close();
        });

        daoRemoto.isUsernameDisponibile("Dolores_Silvestro");

        assertEquals("username=Dolores_Silvestro", query.get());
    }

    @Test
    @DisplayName("isTokenEspertoDisponibile invia POST e restituisce true")
    void isTokenEspertoDisponibileRestituisceTrue() {
        rispondiJson("/api/v1/utenti/token-esperto/verifica", 200, Boolean.TRUE);

        assertTrue(daoRemoto.isTokenEspertoDisponibile("ILM-001"));
    }

    @Test
    @DisplayName("TS_GU_11 / TC_GU_16: registraUtente invia POST e restituisce SessioneDTO")
    void registraUtenteInviaRichiestaRest() {
        SessioneDTO attesa = new SessioneDTO("jwt-new", 7, "Dolores_Silvestro", Ruolo.LETTORE, Instant.parse("2026-12-20T12:00:00Z"));
        rispondiJson("/api/v1/utenti/registrazione", 201, attesa);

        RegistrazioneRequest req = new RegistrazioneRequest(
                "Dolores_Silvestro", "ForzaNapoli", "Dolores", "Silvestro",
                LocalDate.of(2005, 5, 9), "Italia", null, Set.of("SERIE_A"));

        SessioneDTO effettiva = daoRemoto.registraUtente(req);

        assertEquals(Ruolo.LETTORE, effettiva.ruolo());
    }

    @Test
    @DisplayName("TC_GU_03: registraUtente con username duplicato lancia ConflittoDatiException")
    void registraUtenteDuplicatoLanciaConflitto() {
        rispondiJson("/api/v1/utenti/registrazione", 409,
                "{\"codice\":\"CONFLITTO_DATI\",\"messaggio\":\"Username Paolo_Greco già in uso\",\"timestamp\":\"2026-12-19T10:00:00Z\"}");

        RegistrazioneRequest req = new RegistrazioneRequest(
                "Paolo_Greco", "ForzaNapoli", "Dolores", "Silvestro",
                LocalDate.of(2005, 5, 9), "Italia", null, Set.of("SERIE_A"));

        assertThrows(ConflittoDatiException.class, () -> daoRemoto.registraUtente(req));
    }

    @Test
    @DisplayName("TC_GU_17: registraUtente con 422 TOKEN_NON_VALIDO lancia TokenNonValidoException")
    void registraUtenteConTokenNonValidoLanciaEccezione() {
        rispondiJson("/api/v1/utenti/registrazione", 422,
                "{\"codice\":\"TOKEN_NON_VALIDO\",\"messaggio\":\"Token non valido\",\"timestamp\":\"2026-12-19T10:00:00Z\"}");

        RegistrazioneRequest req = new RegistrazioneRequest(
                "Dolores_Silvestro", "ForzaNapoli", "Dolores", "Silvestro",
                LocalDate.of(2005, 5, 9), "Italia", "TOK-ERRATO", Set.of("SERIE_A"));

        assertThrows(TokenNonValidoException.class, () -> daoRemoto.registraUtente(req));
    }

    @Test
    @DisplayName("getProfiloUtente deserializza UtenteDTO")
    void getProfiloUtenteRestituisceUtente() {
        UtenteDTO atteso = new UtenteDTO(1, "sabryterm", "Sabrina", "Terminiello",
                LocalDate.of(2004, 6, 16), "Italia", Ruolo.LETTORE, Set.of("ANIME"));
        rispondiJson("/api/v1/utenti/1", 200, atteso);

        UtenteDTO effettivo = daoRemoto.getProfiloUtente(1);

        assertEquals("sabryterm", effettivo.username());
    }

    @Test
    @DisplayName("getProfiloUtente con 401 SESSIONE_SCADUTA lancia SessioneScadutaException")
    void getProfiloUtenteConTokenScadutoLanciaSessioneScaduta() {
        rispondiJson("/api/v1/utenti/1", 401,
                "{\"codice\":\"SESSIONE_SCADUTA\",\"messaggio\":\"Sessione scaduta\",\"timestamp\":\"2026-12-19T10:00:00Z\"}");

        assertThrows(SessioneScadutaException.class, () -> daoRemoto.getProfiloUtente(1));
    }

    @Test
    @DisplayName("getProfiloUtente rifiuta id non positivo")
    void getProfiloUtenteRifiutaIdNonPositivo() {
        assertThrows(IllegalArgumentException.class, () -> daoRemoto.getProfiloUtente(0));
    }

    @Test
    @DisplayName("modificaProfilo invia PUT su /api/v1/utenti/{id} e restituisce UtenteDTO")
    void modificaProfiloInviaPutERestituisceUtente() throws Exception {
        UtenteDTO atteso = new UtenteDTO(1, "sabryterm", "Sabrina", "Terminiello",
                LocalDate.of(2004, 6, 16), "Italia", Ruolo.LETTORE, Set.of("ANIME"));
        rispondiJson("/api/v1/utenti/1", 200, atteso);

        ObjectMapper spyMapper = spy(mapper);
        ModificaProfiloRequest request = mock(ModificaProfiloRequest.class);
        doReturn("{\"nome\":\"Sabrina\"}").when(spyMapper).writeValueAsString(request);

        DAORemoto daoConSpy = new DAORemoto(baseUrl, Duration.ofSeconds(5), httpClient, tokenCorrente::get, spyMapper);
        UtenteDTO effettivo = daoConSpy.modificaProfilo(1, request);

        assertEquals("Sabrina", effettivo.nome());
    }

    @Test
    @DisplayName("aggiornaInteressiUtente invia PUT su /api/v1/utenti/{id}/interessi")
    void aggiornaInteressiUtenteInviaPut() {
        AtomicReference<String> metodoRicevuto = new AtomicReference<>();
        server.createContext("/api/v1/utenti/1/interessi", exchange -> {
            metodoRicevuto.set(exchange.getRequestMethod());
            exchange.sendResponseHeaders(204, -1);
            exchange.close();
        });

        daoRemoto.aggiornaInteressiUtente(1, Set.of("SPORT", "ANIME"));

        assertEquals("PUT", metodoRicevuto.get());
    }

    @Test
    @DisplayName("abilitaRuoloEsperto invia POST e restituisce UtenteDTO con ruolo ESPERTO")
    void abilitaRuoloEspertoRestituisceEsperto() {
        UtenteDTO atteso = new UtenteDTO(1, "sabryterm", "Sabrina", "Terminiello",
                LocalDate.of(2004, 6, 16), "Italia", Ruolo.ESPERTO, Set.of("ANIME"));
        rispondiJson("/api/v1/utenti/1/abilita-esperto", 200, atteso);

        UtenteDTO effettivo = daoRemoto.abilitaRuoloEsperto(1, new AbilitaEspertoRequest("ILM-001"));

        assertEquals(Ruolo.ESPERTO, effettivo.ruolo());
    }

    @Test
    @DisplayName("cancellaAccount invia DELETE su /api/v1/utenti/{id}")
    void cancellaAccountInviaDelete() {
        AtomicReference<String> metodoRicevuto = new AtomicReference<>();
        server.createContext("/api/v1/utenti/1", exchange -> {
            metodoRicevuto.set(exchange.getRequestMethod());
            exchange.sendResponseHeaders(204, -1);
            exchange.close();
        });

        daoRemoto.cancellaAccount(1);

        assertEquals("DELETE", metodoRicevuto.get());
    }

    // ==================== SORGENTI E SINCRONIZZAZIONE (SRV / SYNC) ====================

    @Test
    @DisplayName("getSorgentiSeguite deserializza lista di SorgenteFeedDTO")
    void getSorgentiSeguiteRestituisceLista() {
        SorgenteFeedDTO s1 = new SorgenteFeedDTO(1, "https://ansa.it/rss.xml", "ANSA",
                LocalDateTime.of(2026, 12, 19, 9, 0), true);
        rispondiJson("/api/v1/utenti/1/sorgenti", 200, List.of(s1));

        List<SorgenteFeedDTO> sorgenti = daoRemoto.getSorgentiSeguite(1);

        assertEquals(1, sorgenti.size());
    }

    @Test
    @DisplayName("TS_GSF_09 / TS_PER_05: aggiungiSorgente inoltra POST a SYNC")
    void aggiungiSorgenteInoltraASync() {
        StatoSincronizzazioneDTO atteso = new StatoSincronizzazioneDTO(42, StatoSincronizzazione.IN_CORSO, 0, null);
        rispondiJson("/api/v1/sync/sorgenti", 202, atteso);

        StatoSincronizzazioneDTO stato = daoRemoto.aggiungiSorgente(1, new NuovaSorgenteRequest("https://ansa.it/rss.xml", "ANSA"));

        assertEquals(StatoSincronizzazione.IN_CORSO, stato.stato());
    }

    @Test
    @DisplayName("TS_GSF_04: aggiungiSorgente con 422 FEED_NON_VALIDO lancia FeedNonValidoException")
    void aggiungiSorgenteNonValidaLanciaFeedNonValido() {
        rispondiJson("/api/v1/sync/sorgenti", 422,
                "{\"codice\":\"FEED_NON_VALIDO\",\"messaggio\":\"Feed RSS non valido\",\"timestamp\":\"2026-12-19T10:00:00Z\"}");

        assertThrows(FeedNonValidoException.class,
                () -> daoRemoto.aggiungiSorgente(1, new NuovaSorgenteRequest("https://esempio.it/no-rss", "Test")));
    }

    @Test
    @DisplayName("eliminaSorgente invia DELETE su /api/v1/utenti/{id}/sorgenti/{idSorgente}")
    void eliminaSorgenteInviaDelete() {
        AtomicReference<String> metodoRicevuto = new AtomicReference<>();
        server.createContext("/api/v1/utenti/1/sorgenti/3", exchange -> {
            metodoRicevuto.set(exchange.getRequestMethod());
            exchange.sendResponseHeaders(204, -1);
            exchange.close();
        });

        daoRemoto.eliminaSorgente(1, 3);

        assertEquals("DELETE", metodoRicevuto.get());
    }

    @Test
    @DisplayName("avviaSincronizzazioneManuale invia POST su /api/v1/sync/manuale")
    void avviaSincronizzazioneManualeRestituisceStato() {
        StatoSincronizzazioneDTO atteso = new StatoSincronizzazioneDTO(15, StatoSincronizzazione.IN_CORSO, 0, null);
        rispondiJson("/api/v1/sync/manuale", 202, atteso);

        StatoSincronizzazioneDTO stato = daoRemoto.avviaSincronizzazioneManuale(1);

        assertEquals(15, stato.idSincronizzazione());
    }

    @Test
    @DisplayName("getStatoSincronizzazione invia GET su /api/v1/sync/stato/{id}")
    void getStatoSincronizzazioneRestituisceStato() {
        StatoSincronizzazioneDTO atteso = new StatoSincronizzazioneDTO(15, StatoSincronizzazione.COMPLETATA, 4, null);
        rispondiJson("/api/v1/sync/stato/15", 200, atteso);

        StatoSincronizzazioneDTO stato = daoRemoto.getStatoSincronizzazione(15);

        assertEquals(StatoSincronizzazione.COMPLETATA, stato.stato());
    }

    // ==================== BACHECA, INTERESSI E NOTE (SRV) ====================

    @Test
    @DisplayName("getCatalogoInteressi deserializza lista di InteresseDTO")
    void getCatalogoInteressiRestituisceLista() {
        rispondiJson("/api/v1/interessi", 200, List.of(
                new InteresseDTO("SPORT", "Sport", null),
                new InteresseDTO("SERIE_A", "Serie A", "SPORT")));

        List<InteresseDTO> interessi = daoRemoto.getCatalogoInteressi();

        assertEquals(2, interessi.size());
    }

    @Test
    @DisplayName("TS_SRV_08: getNotizieBacheca allega header Authorization Bearer")
    void richiestaAutenticataInviaHeaderBearer() {
        AtomicReference<String> authRicevuto = new AtomicReference<>();
        server.createContext("/api/v1/utenti/1/bacheca", exchange -> {
            authRicevuto.set(exchange.getRequestHeaders().getFirst("Authorization"));
            byte[] bytes = "[]".getBytes(StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(200, bytes.length);
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(bytes);
            }
            exchange.close();
        });

        daoRemoto.getNotizieBacheca(1);

        assertEquals("Bearer tok-sessione-valida", authRicevuto.get());
    }

    @Test
    @DisplayName("TS_VBN_06: getNotizieBacheca con filtro tag invia query param codificato")
    void getNotizieBachecaConTagInviaQueryParam() {
        AtomicReference<String> queryRicevuta = new AtomicReference<>();
        server.createContext("/api/v1/utenti/1/bacheca", exchange -> {
            queryRicevuta.set(exchange.getRequestURI().getRawQuery());
            NotiziaDTO n1 = new NotiziaDTO(1, 10, "ANSA", "ATTUALITA", "https://ansa.it/n1",
                    "Approvato il piano nazionale", "Descrizione", LocalDateTime.of(2026, 12, 19, 9, 0), null, List.of());
            byte[] bytes = mapper.writeValueAsBytes(List.of(n1));
            exchange.sendResponseHeaders(200, bytes.length);
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(bytes);
            }
            exchange.close();
        });

        daoRemoto.getNotizieBacheca(1, "ATTUALITA");

        assertEquals("tag=ATTUALITA", queryRicevuta.get());
    }

    @Test
    @DisplayName("getNotizieBacheca con tag blank delega alla richiesta senza query param")
    void getNotizieBachecaConTagBlankNonInviaQuery() {
        AtomicReference<String> queryRicevuta = new AtomicReference<>("NON_NULL");
        server.createContext("/api/v1/utenti/1/bacheca", exchange -> {
            queryRicevuta.set(exchange.getRequestURI().getRawQuery());
            byte[] bytes = "[]".getBytes(StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(200, bytes.length);
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(bytes);
            }
            exchange.close();
        });

        daoRemoto.getNotizieBacheca(1, "   ");

        assertNull(queryRicevuta.get());
    }

    @Test
    @DisplayName("getDettaglioNotizia deserializza NotiziaDTO")
    void getDettaglioNotiziaRestituisceNotizia() {
        NotiziaDTO attesa = new NotiziaDTO(1, 10, "ANSA", "ATTUALITA", "https://ansa.it/n1",
                "Titolo notizia", "Descrizione", LocalDateTime.of(2026, 12, 19, 9, 0), null, List.of());
        rispondiJson("/api/v1/notizie/1", 200, attesa);

        NotiziaDTO effettiva = daoRemoto.getDettaglioNotizia(1);

        assertEquals("Titolo notizia", effettiva.titolo());
    }

    @Test
    @DisplayName("getDettaglioNotizia su 404 lancia RisorsaNonTrovataException")
    void getDettaglioNotiziaInesistenteLanciaRisorsaNonTrovata() {
        rispondiJson("/api/v1/notizie/999", 404,
                "{\"codice\":\"RISORSA_NON_TROVATA\",\"messaggio\":\"Notizia non trovata\",\"timestamp\":\"2026-12-19T10:00:00Z\"}");

        assertThrows(RisorsaNonTrovataException.class, () -> daoRemoto.getDettaglioNotizia(999));
    }

    @Test
    @DisplayName("TS_GNE_07 / TC_GNE_04: inserisciNota invia POST su /api/v1/notizie/{id}/note")
    void inserisciNotaRestituisceNotaCreata() {
        NotaEspertoDTO attesa = new NotaEspertoDTO(
                5, "Il provvedimento va letto insieme alla normativa regionale.",
                LocalDateTime.of(2026, 12, 19, 11, 0), 2, "nicoletta", 1);
        rispondiJson("/api/v1/notizie/1/note", 201, attesa);

        NotaEspertoDTO effettiva = daoRemoto.inserisciNota(2, 1, new NotaRequest(attesa.testo()));

        assertEquals(5, effettiva.idNota());
    }

    @Test
    @DisplayName("TS_SRV_05: inserisciNota da lettore con 403 lancia AutorizzazioneException")
    void inserisciNotaNonAutorizzataLanciaAutorizzazioneException() {
        rispondiJson("/api/v1/notizie/1/note", 403,
                "{\"codice\":\"AUTORIZZAZIONE_NEGATA\",\"messaggio\":\"Operazione riservata ad Esperti\",\"timestamp\":\"2026-12-19T10:00:00Z\"}");

        assertThrows(AutorizzazioneException.class,
                () -> daoRemoto.inserisciNota(1, 1, new NotaRequest("Testo nota")));
    }

    @Test
    @DisplayName("modificaNota invia PUT su /api/v1/note/{idNota} e restituisce NotaEspertoDTO")
    void modificaNotaRestituisceNotaAggiornata() {
        NotaEspertoDTO attesa = new NotaEspertoDTO(
                5, "Testo aggiornato.", LocalDateTime.of(2026, 12, 19, 11, 0), 2, "nicoletta", 1);
        rispondiJson("/api/v1/note/5", 200, attesa);

        NotaEspertoDTO effettiva = daoRemoto.modificaNota(2, 5, new NotaRequest("Testo aggiornato."));

        assertEquals("Testo aggiornato.", effettiva.testo());
    }

    @Test
    @DisplayName("eliminaNota invia DELETE su /api/v1/note/{idNota}")
    void eliminaNotaInviaDelete() {
        AtomicReference<String> metodoRicevuto = new AtomicReference<>();
        server.createContext("/api/v1/note/5", exchange -> {
            metodoRicevuto.set(exchange.getRequestMethod());
            exchange.sendResponseHeaders(204, -1);
            exchange.close();
        });

        daoRemoto.eliminaNota(2, 5);

        assertEquals("DELETE", metodoRicevuto.get());
    }

    // ==================== COPIA LOCALE (SRV) ====================

    @Test
    @DisplayName("getDatiCopiaLocale invia GET su /api/v1/utenti/{id}/copia-locale")
    void getDatiCopiaLocaleRestituisceCopiaLocale() throws Exception {
        rispondiJson("/api/v1/utenti/1/copia-locale", 200, "{}");

        ObjectMapper spyMapper = spy(mapper);
        LocaleDTO attesa = mock(LocaleDTO.class);
        doReturn(attesa).when(spyMapper).readValue("{}", LocaleDTO.class);

        DAORemoto daoConSpy = new DAORemoto(baseUrl, Duration.ofSeconds(5), httpClient, tokenCorrente::get, spyMapper);
        LocaleDTO effettiva = daoConSpy.getDatiCopiaLocale(1);

        assertSame(attesa, effettiva);
    }

    // ==================== ERRORI DI RETE E DESERIALIZZAZIONE ====================

    @Test
    @DisplayName("ConnectException viene convertita in ConnessioneServerException")
    @SuppressWarnings("unchecked")
    void connectExceptionDiventaConnessioneServerException() throws Exception {
        when(mockHttpClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class)))
                .thenThrow(new ConnectException("Connection refused"));

        DAORemoto daoConMock = new DAORemoto("http://localhost:8080", Duration.ofSeconds(2), mockHttpClient, () -> "tok", mapper);

        assertThrows(ConnessioneServerException.class, daoConMock::getCatalogoInteressi);
    }

    @Test
    @DisplayName("HttpTimeoutException viene convertita in ConnessioneServerException")
    @SuppressWarnings("unchecked")
    void timeoutDiventaConnessioneServerException() throws Exception {
        when(mockHttpClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class)))
                .thenThrow(new HttpTimeoutException("Read timed out"));

        DAORemoto daoConMock = new DAORemoto("http://localhost:8080", Duration.ofSeconds(2), mockHttpClient, () -> "tok", mapper);

        assertThrows(ConnessioneServerException.class, () -> daoConMock.avviaSincronizzazioneManuale(1));
    }

    @Test
    @DisplayName("InterruptedException viene convertita in ConnessioneServerException")
    @SuppressWarnings({"unchecked", "ResultOfMethodCallIgnored"})
    void interruptedExceptionDiventaConnessioneServerException() throws Exception {
        when(mockHttpClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class)))
                .thenThrow(new InterruptedException("Interrotta"));

        DAORemoto daoConMock = new DAORemoto("http://localhost:8080", Duration.ofSeconds(2), mockHttpClient, () -> "tok", mapper);

        try {
            assertThrows(ConnessioneServerException.class, daoConMock::getCatalogoInteressi);
        } finally {
            Thread.interrupted();
        }
    }

    @Test
    @DisplayName("InterruptedException ripristina il flag interrupt sul thread corrente")
    @SuppressWarnings("unchecked")
    void interruptedExceptionRipristinaFlagInterrupt() throws Exception {
        when(mockHttpClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class)))
                .thenThrow(new InterruptedException("Interrotta"));

        DAORemoto daoConMock = new DAORemoto("http://localhost:8080", Duration.ofSeconds(2), mockHttpClient, () -> "tok", mapper);

        try {
            daoConMock.getCatalogoInteressi();
        } catch (ConnessioneServerException ignored) {
            // verifica del flag interrupt eseguita nell'asserzione sottostante
        }

        assertTrue(Thread.interrupted());
    }

    @Test
    @DisplayName("JSON malformato in risposta 200 lancia ArchivioException")
    void jsonMalformatoLanciaArchivioException() {
        rispondiJson("/api/v1/utenti/1", 200, "{json-non-valido");

        assertThrows(ArchivioException.class, () -> daoRemoto.getProfiloUtente(1));
    }

    @Test
    @DisplayName("Corpo vuoto su risposta 200 attesa con DTO lancia ArchivioException")
    void corpoVuotoLanciaArchivioException() {
        rispondiJson("/api/v1/utenti/1", 200, "");

        assertThrows(ArchivioException.class, () -> daoRemoto.getProfiloUtente(1));
    }

    @Test
    @DisplayName("Corpo JSON letterale null su risposta 200 lancia ArchivioException")
    void corpoJsonNullLanciaArchivioException() {
        rispondiJson("/api/v1/utenti/1", 200, "null");

        assertThrows(ArchivioException.class, () -> daoRemoto.getProfiloUtente(1));
    }

    @Test
    @DisplayName("Lista JSON contenente elementi nulli lancia ArchivioException")
    void listaConElementoNulloLanciaArchivioException() {
        rispondiJson("/api/v1/interessi", 200, "[null]");

        assertThrows(ArchivioException.class, () -> daoRemoto.getCatalogoInteressi());
    }

}
