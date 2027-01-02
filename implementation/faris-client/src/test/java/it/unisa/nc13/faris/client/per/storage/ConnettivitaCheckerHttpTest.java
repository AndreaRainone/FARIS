package it.unisa.nc13.faris.client.per.storage;

import com.sun.net.httpserver.HttpServer;
import it.unisa.nc13.faris.client.per.application.ListenerConnettivita;
import it.unisa.nc13.faris.client.shared.async.AttivitaCancellabile;
import it.unisa.nc13.faris.client.shared.async.EsecutoreAsincrono;
import it.unisa.nc13.faris.client.shared.config.ConfigurazioneClient;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.time.Duration;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

/**
 * Test unitari per {@link ConnettivitaCheckerHttp}.
 *
 * <p>Verifica i requisiti di rilevamento connettività ({@code UCBC_01}, {@code UCBC_03},
 * {@code UCBC_02}), l'integrazione con {@link ConfigurazioneClient} ed {@link EsecutoreAsincrono},
 * il controllo periodico in modalità offline ({@code SDD 3.6}, {@code TS_PER_06}, {@code TS_PER_09})
 * e la resilienza alle anomalie ({@code RNF_AF_03}). Ogni metodo {@code @Test} esegue una singola asserzione.</p>
 *
 * @author Andrea Rainone
 * @version 1.0
 * @since 1.0
 */
@ExtendWith(MockitoExtension.class)
class ConnettivitaCheckerHttpTest {

    private static final Duration INTERVALLO_TEST = Duration.ofSeconds(10);

    @Mock
    private EsecutoreAsincrono esecutoreMock;

    @Mock
    private AttivitaCancellabile attivitaMock;

    @Mock
    private ListenerConnettivita listenerMock;

    private AtomicReference<Runnable> taskSchedulato;
    private HttpServer serverLocale;
    private ConnettivitaCheckerHttp checkerHttp;

    @BeforeEach
    void setupEsecutore() {
        taskSchedulato = new AtomicReference<>();
        lenient().when(esecutoreMock.pianificaPeriodico(
                any(Runnable.class), any(Duration.class), any(Duration.class)
        )).thenAnswer(invocation -> {
            taskSchedulato.set(invocation.getArgument(0));
            return attivitaMock;
        });
    }

    @AfterEach
    void tearDown() {
        if (checkerHttp != null) {
            checkerHttp.arresta();
        }
        if (serverLocale != null) {
            serverLocale.stop(0);
        }
    }

    // ==================== VALIDAZIONE PARAMETRI ====================

    @Test
    void daConfigurazione_configurazioneNull_lanciaNullPointerException() {
        assertThrows(
                NullPointerException.class,
                () -> ConnettivitaCheckerHttp.daConfigurazione(null, esecutoreMock)
        );
    }

    @Test
    void daConfigurazione_esecutoreNull_lanciaNullPointerException() {
        ConfigurazioneClient config = creaConfigurazioneDiTest("http://127.0.0.1:8080");

        assertThrows(
                NullPointerException.class,
                () -> ConnettivitaCheckerHttp.daConfigurazione(config, null)
        );
    }

    @Test
    void daConfigurazione_pathHealthVuoto_lanciaIllegalArgumentException() {
        ConfigurazioneClient config = creaConfigurazioneDiTest("http://127.0.0.1:8080");

        assertThrows(
                IllegalArgumentException.class,
                () -> ConnettivitaCheckerHttp.daConfigurazione(config, "   ", esecutoreMock)
        );
    }

    @Test
    void crea_serverBaseUrlVuoto_lanciaIllegalArgumentException() {
        assertThrows(
                IllegalArgumentException.class,
                () -> ConnettivitaCheckerHttp.crea(
                        "   ", "/api/health", Duration.ofSeconds(1), Duration.ofSeconds(1), INTERVALLO_TEST, esecutoreMock
                )
        );
    }

    @Test
    void crea_connectTimeoutNonPositivo_lanciaIllegalArgumentException() {
        assertThrows(
                IllegalArgumentException.class,
                () -> ConnettivitaCheckerHttp.crea(
                        "http://127.0.0.1:8080", "/api/health", Duration.ZERO, Duration.ofSeconds(1), INTERVALLO_TEST, esecutoreMock
                )
        );
    }

    @Test
    void crea_readTimeoutNegativo_lanciaIllegalArgumentException() {
        assertThrows(
                IllegalArgumentException.class,
                () -> ConnettivitaCheckerHttp.crea(
                        "http://127.0.0.1:8080", "/api/health", Duration.ofSeconds(1), Duration.ofSeconds(-1), INTERVALLO_TEST, esecutoreMock
                )
        );
    }

    // ==================== SONDA HTTP REALE + CONFIGURAZIONE (UCBC_01) ====================

    @Test
    void daConfigurazione_serverRisponde200SuPathDefault_restituisceTrue() throws IOException {
        String baseUrl = avviaServerConStato(ConnettivitaCheckerHttp.PATH_HEALTH_DEFAULT, 200);
        checkerHttp = ConnettivitaCheckerHttp.daConfigurazione(creaConfigurazioneDiTest(baseUrl), esecutoreMock);

        assertTrue(checkerHttp.verificaRaggiungibilita());
    }

    @Test
    void daConfigurazione_pathPersonalizzatoSenzaSlashIniziale_restituisceTrue() throws IOException {
        String baseUrl = avviaServerConStato("/actuator/health", 200);
        checkerHttp = ConnettivitaCheckerHttp.daConfigurazione(
                creaConfigurazioneDiTest(baseUrl), "actuator/health", esecutoreMock
        );

        assertTrue(checkerHttp.verificaRaggiungibilita());
    }

    @Test
    void verificaRaggiungibilita_serverRisponde503_restituisceFalse() throws IOException {
        String baseUrl = avviaServerConStato(ConnettivitaCheckerHttp.PATH_HEALTH_DEFAULT, 503);
        checkerHttp = ConnettivitaCheckerHttp.daConfigurazione(creaConfigurazioneDiTest(baseUrl), esecutoreMock);

        assertFalse(checkerHttp.verificaRaggiungibilita());
    }

    @Test
    void verificaRaggiungibilita_serverIrraggiungibile_restituisceFalse() throws IOException {
        String baseUrlChiuso = ottieniUrlPortaNonInAscolto();
        checkerHttp = ConnettivitaCheckerHttp.daConfigurazione(creaConfigurazioneDiTest(baseUrlChiuso), esecutoreMock);

        assertFalse(checkerHttp.verificaRaggiungibilita());
    }

    // ==================== PERDITA E POLLING OFFLINE (UCBC_03 / TS_PER_06) ====================

    @Test
    void verificaRaggiungibilita_serverNonRaggiungibile_impostaStatoOffline() {
        try (ConnettivitaCheckerHttp checker = new ConnettivitaCheckerHttp(() -> false, esecutoreMock, INTERVALLO_TEST)) {
            checker.verificaRaggiungibilita();

            assertFalse(checker.isOnline());
        }
    }

    @Test
    void verificaRaggiungibilita_serverNonRaggiungibile_avviaControlloPeriodico() {
        try (ConnettivitaCheckerHttp checker = new ConnettivitaCheckerHttp(() -> false, esecutoreMock, INTERVALLO_TEST)) {
            checker.verificaRaggiungibilita();

            verify(esecutoreMock, times(1)).pianificaPeriodico(
                    any(Runnable.class), eq(INTERVALLO_TEST), eq(INTERVALLO_TEST)
            );
        }
    }

    @Test
    void verificaRaggiungibilita_serverNonRaggiungibile_segnaControlloPeriodicoAttivo() {
        try (ConnettivitaCheckerHttp checker = new ConnettivitaCheckerHttp(() -> false, esecutoreMock, INTERVALLO_TEST)) {
            checker.verificaRaggiungibilita();

            assertTrue(checker.isControlloPeriodicoAttivo());
        }
    }

    @Test
    void verificaRaggiungibilita_serverRaggiungibile_nonAvviaControlloPeriodico() {
        try (ConnettivitaCheckerHttp checker = new ConnettivitaCheckerHttp(() -> true, esecutoreMock, INTERVALLO_TEST)) {
            checker.verificaRaggiungibilita();

            verify(esecutoreMock, never()).pianificaPeriodico(any(), any(), any());
        }
    }

    @Test
    void segnalaPerditaConnessione_notificaListenerPerdita() {
        try (ConnettivitaCheckerHttp checker = new ConnettivitaCheckerHttp(() -> false, esecutoreMock, INTERVALLO_TEST)) {
            checker.aggiungiListener(listenerMock);

            checker.segnalaPerditaConnessione();

            verify(listenerMock, times(1)).onConnessionePersa();
        }
    }

    @Test
    void segnalaPerditaConnessione_giaOffline_nonDuplicaNotifica() {
        try (ConnettivitaCheckerHttp checker = new ConnettivitaCheckerHttp(() -> false, esecutoreMock, INTERVALLO_TEST)) {
            checker.aggiungiListener(listenerMock);

            checker.segnalaPerditaConnessione();
            checker.segnalaPerditaConnessione();

            verify(listenerMock, times(1)).onConnessionePersa();
        }
    }

    @Test
    void segnalaPerditaConnessione_giaOffline_nonAvviaDoppioPolling() {
        try (ConnettivitaCheckerHttp checker = new ConnettivitaCheckerHttp(() -> false, esecutoreMock, INTERVALLO_TEST)) {
            checker.segnalaPerditaConnessione();
            checker.segnalaPerditaConnessione();

            verify(esecutoreMock, times(1)).pianificaPeriodico(any(), any(), any());
        }
    }

    @Test
    void rimuoviListener_listenerRimossoNonRiceveNotifica() {
        try (ConnettivitaCheckerHttp checker = new ConnettivitaCheckerHttp(() -> false, esecutoreMock, INTERVALLO_TEST)) {
            checker.aggiungiListener(listenerMock);
            checker.rimuoviListener(listenerMock);

            checker.segnalaPerditaConnessione();

            verify(listenerMock, never()).onConnessionePersa();
        }
    }

    // ==================== RIPRISTINO CONNESSIONE (UCBC_03 / TS_PER_06) ====================

    @Test
    void controlloPeriodico_serverTornaRaggiungibile_ripristinaStatoOnline() {
        AtomicBoolean raggiungibile = new AtomicBoolean(false);
        try (ConnettivitaCheckerHttp checker = new ConnettivitaCheckerHttp(raggiungibile::get, esecutoreMock, INTERVALLO_TEST)) {
            checker.verificaRaggiungibilita();

            raggiungibile.set(true);
            taskSchedulato.get().run();

            assertTrue(checker.isOnline());
        }
    }

    @Test
    void controlloPeriodico_serverTornaRaggiungibile_notificaListenerRipristino() {
        AtomicBoolean raggiungibile = new AtomicBoolean(false);
        try (ConnettivitaCheckerHttp checker = new ConnettivitaCheckerHttp(raggiungibile::get, esecutoreMock, INTERVALLO_TEST)) {
            checker.aggiungiListener(listenerMock);
            checker.verificaRaggiungibilita();

            raggiungibile.set(true);
            taskSchedulato.get().run();

            verify(listenerMock, times(1)).onConnessioneRipristinata();
        }
    }

    @Test
    void controlloPeriodico_serverTornaRaggiungibile_annullaTaskPeriodico() {
        AtomicBoolean raggiungibile = new AtomicBoolean(false);
        try (ConnettivitaCheckerHttp checker = new ConnettivitaCheckerHttp(raggiungibile::get, esecutoreMock, INTERVALLO_TEST)) {
            checker.verificaRaggiungibilita();

            raggiungibile.set(true);
            taskSchedulato.get().run();

            verify(attivitaMock, times(1)).annulla();
        }
    }

    @Test
    void controlloPeriodico_serverAncoraIrraggiungibile_restaOffline() {
        try (ConnettivitaCheckerHttp checker = new ConnettivitaCheckerHttp(() -> false, esecutoreMock, INTERVALLO_TEST)) {
            checker.verificaRaggiungibilita();

            taskSchedulato.get().run();

            assertFalse(checker.isOnline());
        }
    }

    // ==================== RESILIENZA E ARRESTO (RNF_AF_03 / UCBC_02 / TS_PER_09) ====================

    @Test
    void verificaRaggiungibilita_eccezioneNellaSonda_restituisceFalseSenzaCrash() {
        try (ConnettivitaCheckerHttp checker = new ConnettivitaCheckerHttp(
                () -> {
                    throw new IllegalStateException("Errore rete simulato");
                },
                esecutoreMock,
                INTERVALLO_TEST
        )) {
            assertFalse(checker.verificaRaggiungibilita());
        }
    }

    @Test
    void segnalaPerditaConnessione_eccezioneInPrimoListener_notificaComunqueSecondoListener() {
        ListenerConnettivita listenerDifettoso = mock(ListenerConnettivita.class);
        doThrow(new RuntimeException("Errore UI simulato")).when(listenerDifettoso).onConnessionePersa();

        try (ConnettivitaCheckerHttp checker = new ConnettivitaCheckerHttp(() -> false, esecutoreMock, INTERVALLO_TEST)) {
            checker.aggiungiListener(listenerDifettoso);
            checker.aggiungiListener(listenerMock);

            checker.segnalaPerditaConnessione();

            verify(listenerMock, times(1)).onConnessionePersa();
        }
    }

    @Test
    void arresta_conPollingAttivo_annullaTaskPeriodico() {
        try (ConnettivitaCheckerHttp checker = new ConnettivitaCheckerHttp(() -> false, esecutoreMock, INTERVALLO_TEST)) {
            checker.segnalaPerditaConnessione();

            checker.arresta();

            verify(attivitaMock, times(1)).annulla();
        }
    }

    @Test
    void arresta_conPollingAttivo_disattivaFlagControlloPeriodico() {
        try (ConnettivitaCheckerHttp checker = new ConnettivitaCheckerHttp(() -> false, esecutoreMock, INTERVALLO_TEST)) {
            checker.segnalaPerditaConnessione();

            checker.arresta();

            assertFalse(checker.isControlloPeriodicoAttivo());
        }
    }

    @Test
    void verificaRaggiungibilita_dopoArresto_restituisceFalse() {
        try (ConnettivitaCheckerHttp checker = new ConnettivitaCheckerHttp(() -> true, esecutoreMock, INTERVALLO_TEST)) {
            checker.arresta();

            assertFalse(checker.verificaRaggiungibilita());
        }
    }

    // ==================== HELPER ====================

    private static ConfigurazioneClient creaConfigurazioneDiTest(String serverBaseUrl) {
        return new ConfigurazioneClient(
                serverBaseUrl,
                Duration.ofSeconds(2),
                Duration.ofSeconds(2),
                "http://127.0.0.1:11434",
                "llama3",
                Duration.ofSeconds(30),
                0.2,
                Duration.ofMinutes(30),
                Duration.ofSeconds(2),
                Duration.ofSeconds(60),
                INTERVALLO_TEST,
                Duration.ofHours(24),
                20,
                7,
                ConfigurazioneClient.SQLITE_IN_MEMORY
        );
    }

    private String avviaServerConStato(String path, int httpStatus) throws IOException {
        serverLocale = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        serverLocale.createContext(path, exchange -> {
            exchange.sendResponseHeaders(httpStatus, -1);
            exchange.close();
        });
        serverLocale.start();
        return "http://127.0.0.1:" + serverLocale.getAddress().getPort();
    }

    private String ottieniUrlPortaNonInAscolto() throws IOException {
        HttpServer temporaneo = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        int porta = temporaneo.getAddress().getPort();
        temporaneo.stop(0);
        return "http://127.0.0.1:" + porta;
    }
}