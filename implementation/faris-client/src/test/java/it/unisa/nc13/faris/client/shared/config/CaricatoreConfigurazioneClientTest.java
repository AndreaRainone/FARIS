package it.unisa.nc13.faris.client.shared.config;

import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.Map;
import java.util.Properties;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Test unitari per {@link ConfigurazioneClient} e {@link CaricatoreConfigurazioneClient}
 */
public class CaricatoreConfigurazioneClientTest {

    @Test
    void caricaConfigurazioneDefaultDalClasspath(){
        ConfigurazioneClient config = CaricatoreConfigurazioneClient.carica();

        assertEquals("http://localhost:8080", config.serverBaseUrl());
        assertEquals("http://localhost:11434", config.ollamaBaseUrl());
        assertFalse(config.ollamaModel().isBlank());
        assertEquals(Duration.ofSeconds(30), config.ollamaTimeout());
        assertEquals(Duration.ofMinutes(30), config.intervalloCopiaLocale());
        assertEquals(Duration.ofHours(24), config.durataSessione());
        assertEquals(20, config.maxNotiziePerInteresse());
        assertEquals(7, config.maxGiorniLoginOffline());
        assertTrue(config.isServerLocale());
        assertFalse(config.isServerHttps());
        assertTrue(config.isServerLocale());
        assertFalse(config.isServerHttps());
        assertTrue(config.isOllamaLocale());
        assertTrue(config.getSqliteParentDirectory().isPresent());
        assertFalse(config.sqliteDbPath().contains("${user.home}"));
        assertTrue(config.getSqliteJdbcUrl().startsWith("jdbc:sqlite:"));
    }

    @Test
    void rispettaOrdineDiPrecedenzaTraFileEnvESystemProperties(){
        Properties base = creaProprietaValide();
        Properties esterno = new Properties();
        esterno.setProperty("faris.server.base-url", "https://file.faris.local/");
        esterno.setProperty("faris.ollama.model", "modello-da-file");

        Map<String, String> env = Map.of("FARIS_SERVER_BASE_URL", "https://env.faris.local/", "FARIS_OLLAMA_MODEL", "modello-da-env");
        Map<String, String> sys = Map.of("faris.server.base-url", "https://sys.faris.local///", "user.home", "/tmp/faris-test-home");

        ConfigurazioneClient config = CaricatoreConfigurazioneClient.costruisci(base, esterno, sys::get, env::get);

        assertEquals("https://sys.faris.local", config.serverBaseUrl());
        assertTrue(config.isServerHttps());
        assertFalse(config.isServerLocale());
        assertEquals("modello-da-env", config.ollamaModel());
        assertTrue(config.sqliteDbPath().contains("faris-test-home"));
    }

    @Test
    void supportaSqliteInMemorySenzaTrasformarloInPath(){
        Properties base = creaProprietaValide();
        base.setProperty("faris.sqlite.db-path", ":memory:");

        ConfigurazioneClient config = CaricatoreConfigurazioneClient.costruisci(base, null, k -> null, k -> null);
        assertTrue(config.isSqliteInMemory());
        assertTrue(config.getSqliteParentDirectory().isEmpty());
        assertEquals("jdbc:sqlite::memory:", config.getSqliteJdbcUrl());
    }

    @Test
    void rifiutaUrlNonSicuriOMalformati() {
        Properties schemaErrato = creaProprietaValide();
        schemaErrato.setProperty("faris.server.base-url", "ftp://localhost:8080");
        assertThrows(IllegalArgumentException.class, () -> CaricatoreConfigurazioneClient.costruisci(schemaErrato, null, k -> null, k -> null));

        Properties conCredenziali = creaProprietaValide();
        conCredenziali.setProperty("faris.server.base-url", "https://user:secret@faris.example.org");
        assertThrows(IllegalArgumentException.class, () -> CaricatoreConfigurazioneClient.costruisci(conCredenziali, null, k -> null, k -> null));

        Properties conQuery = creaProprietaValide();
        conQuery.setProperty("faris.ollama.base-url", "http://localhost:11434?debug=true");
        assertThrows(IllegalArgumentException.class, () -> CaricatoreConfigurazioneClient.costruisci(conQuery, null, k -> null, k -> null));

        Properties conFragment = creaProprietaValide();
        conFragment.setProperty("faris.server.base-url", "http://localhost:8080#sezione");
        assertThrows(IllegalArgumentException.class, () -> CaricatoreConfigurazioneClient.costruisci(conFragment, null, k -> null, k -> null));

        Properties portaZero = creaProprietaValide();
        portaZero.setProperty("faris.server.base-url", "http://localhost:0");
        assertThrows(IllegalArgumentException.class, () -> CaricatoreConfigurazioneClient.costruisci(portaZero, null, k -> null, k -> null));
    }

    @Test
    void rifiutaPercorsoSqliteConCaratteriNonConsentiti(){
        Properties conQueryUri = creaProprietaValide();
        conQueryUri.setProperty("faris.sqlite.db-path", "/tmp/faris.db?mode=ro");
        assertThrows(IllegalArgumentException.class, () -> CaricatoreConfigurazioneClient.costruisci(conQueryUri, null, k->null, k -> null));
    }

    @Test
    void rifiutaTimeoutNegativoONonNumerico() {
        Properties timeoutZero = creaProprietaValide();
        timeoutZero.setProperty("faris.ollama.timeout-seconds", "0");
        assertThrows(IllegalArgumentException.class, () -> CaricatoreConfigurazioneClient.costruisci(timeoutZero, null, k -> null, k -> null));

        Properties nonNumerico = creaProprietaValide();
        nonNumerico.setProperty("faris.ollama.timeout-seconds", "trenta");
        assertThrows(IllegalArgumentException.class, () -> CaricatoreConfigurazioneClient.costruisci(nonNumerico, null, k -> null, k -> null));
    }

    @Test
    void rifiutaTemperaturaFuoriIntervallo() {
        Properties base = creaProprietaValide();
        base.setProperty("faris.ollama.temperature", "2.5");

        assertThrows(IllegalArgumentException.class, () -> CaricatoreConfigurazioneClient.costruisci(base, null, k -> null, k -> null));
    }

    private Properties creaProprietaValide() {
        Properties p = new Properties();
        p.setProperty("faris.server.base-url", "http://localhost:8080");
        p.setProperty("faris.server.connect-timeout-seconds", "5");
        p.setProperty("faris.server.read-timeout-seconds", "20");
        p.setProperty("faris.ollama.base-url", "http://localhost:11434");
        p.setProperty("faris.ollama.model", "llama3.2:3b");
        p.setProperty("faris.ollama.timeout-seconds", "30");
        p.setProperty("faris.ollama.temperature", "0.3");
        p.setProperty("faris.sync.local-copy-interval-minutes", "30");
        p.setProperty("faris.sync.polling-interval-seconds", "2");
        p.setProperty("faris.sync.polling-timeout-seconds", "120");
        p.setProperty("faris.connectivity.check-interval-seconds", "30");
        p.setProperty("faris.session.duration-hours", "24");
        p.setProperty("faris.offline.max-news-per-interest", "20");
        p.setProperty("faris.offline.max-days-since-online-login", "7");
        p.setProperty("faris.sqlite.db-path", "${user.home}/.faris/faris-local.db");
        return p;
    }
}
