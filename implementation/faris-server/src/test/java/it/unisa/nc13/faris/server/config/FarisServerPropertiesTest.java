package it.unisa.nc13.faris.server.config;

import org.junit.jupiter.api.Test;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

import java.nio.file.Path;
import java.time.Duration;

import static org.junit.jupiter.api.Assertions.*;
/**
 * Test unitari per {@link FarisServerProperties}
 */
public class FarisServerPropertiesTest {

    @Test
    void applicaDefaultQuandoSezioniSonoNull(){
        FarisServerProperties props = new FarisServerProperties(null, null, null, null, null);

        assertEquals("http://localhost:11434", props.ollama().baseUrl());
        assertTrue(props.ollama().isLocale());
        assertEquals(Duration.ofSeconds(30), props.ollama().timeout());
        assertEquals(3, props.ollama().maxErroriConsecutivi());
        assertEquals("ALTRO", props.ollama().tagFallback());
        assertEquals(Duration.ofMinutes(30), props.sync().intervalloPeriodico());
        assertTrue(props.sync().avviaAlloStartup());
        assertEquals(Duration.ofHours(24), props.sessione().durata());
        assertEquals(20, props.copiaLocale().maxNotiziePerInteresse());
        assertTrue(props.backup().abilitato());
        assertTrue(props.backup().directory().isAbsolute());
    }

    @Test
    void normalizzaSlashFinaleETagFallbackInMaiuscolo(){
        FarisServerProperties.Ollama ollama = new FarisServerProperties.Ollama("http://localhost:11434///", "llama3.2:3b", Duration.ofSeconds(30), 3, "altro");
        assertEquals("http://localhost:11434", ollama.baseUrl());
        assertEquals("ALTRO", ollama.tagFallback());
    }

    @Test
    void rifiutaUrlOllamaConCredenzialiQueryOFragment() {
        assertThrows(IllegalArgumentException.class, () -> new FarisServerProperties.Ollama("http://user:pass@localhost:11434", "llama3.2:3b", Duration.ofSeconds(30), 3, "ALTRO"));
        assertThrows(IllegalArgumentException.class, () -> new FarisServerProperties.Ollama("http://localhost:11434?k=v", "llama3.2:3b", Duration.ofSeconds(30), 3, "ALTRO"));
        assertThrows(IllegalArgumentException.class, () -> new FarisServerProperties.Ollama("http://localhost:11434#frag", "llama3.2:3b", Duration.ofSeconds(30), 3, "ALTRO"));
    }

    @Test
    void rifiutaCronNonValida() {
        assertThrows(IllegalArgumentException.class, () -> new FarisServerProperties.Backup(true, "non-e-una-cron", Path.of("./backups"), 7));
    }

    @Test
    void rifiutaDurateNonPositiveOErroriNonPositivi() {
        assertThrows(IllegalArgumentException.class, () -> new FarisServerProperties.Ollama("http://localhost:11434", "llama3.2:3b", Duration.ZERO, 3, "ALTRO"));
        assertThrows(IllegalArgumentException.class, () -> new FarisServerProperties.Ollama("http://localhost:11434", "llama3.2:3b", Duration.ofSeconds(30), 0, "ALTRO"));
        assertThrows(IllegalArgumentException.class, () -> new FarisServerProperties.Sessione(Duration.ofHours(-1)));
    }

    @Test
    void durataSessioneDiDefaultVentiquattroOre(){
        new ApplicationContextRunner()
                .withUserConfiguration(BindingConfig.class)
                .run(context -> {
                    FarisServerProperties props = context.getBean(FarisServerProperties.class);
                    assertEquals(Duration.ofHours(24), props.sessione().durata());
                });
    }

    @EnableConfigurationProperties(FarisServerProperties.class)
    static class BindingConfig{}
}
