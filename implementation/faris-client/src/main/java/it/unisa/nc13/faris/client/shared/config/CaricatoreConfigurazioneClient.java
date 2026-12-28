package it.unisa.nc13.faris.client.shared.config;


import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Locale;
import java.util.Objects;
import java.util.Properties;
import java.util.function.Function;

/**
 * Loader della {@link ConfigurazioneClient} con risoluzione gerarchica delle sorgenti.
 *
 * <p>Ordine di precedenza (dal più alto al più basso):</p>
 * <ol>
 *     <li>System properties JVM ({@code -Dfaris.server.base-url=...})</li>
 *     <li>Variabili d'ambiente ({@code FARIS_SERVER_BASE_URL=...})</li>
 *     <li>File di override esterno (specificato via {@code -Dfaris.config} / {@code FARIS_CONFIG}
 *         oppure {@code ./faris-client.properties} nella directory corrente se presente)</li>
 *     <li>File predefinito dal classpath ({@code /config.properties})</li>
 * </ol>
 *
 * @author Andrea Rainone
 * @version 1.0
 * @since 1.0
 */

public final class CaricatoreConfigurazioneClient {

    private static final Logger LOG = LoggerFactory.getLogger(CaricatoreConfigurazioneClient.class);

    /** Risorsa predefinita nel classpath del client" */
    public static final String RISORSA_DEFAULT = "/config.properties";

    /** Chiave per indicare un percorso esplicito di file di configurazione esterno */
    public static final String CHIAVE_FILE_ESTERNO = "faris.config";

    /** Nome opzionale del file di override nella directory di lavoro corrente */
    public static final String FILE_ESTERNO_PREDEFINITO = "faris-client.properties";

    private static final String PLACEHOLDER_USE_HOME = "${user.home}";

    private CaricatoreConfigurazioneClient(){}

    /**
     * Carica la configurazione client applicando tutte le sorgenti di override disponibili
     * e registra eventuali avvisi di sicurezza ({@code DG_01}, {@code DG_05})
     *
     * @return istanza immutabile e validata di {@link ConfigurazioneClient}
     * @throws IllegalStateException se la risorsa di default o un file esterno esplicito non sono leggibili
     * @throws IllegalArgumentException se un valore configurato ha formato non valido o fuori intervallo
     */
    public static ConfigurazioneClient carica() {
        Properties base = caricaDaClasspath(RISORSA_DEFAULT);
        Properties esterne = caricaFileEsternoOpzionale(System::getProperty, System::getenv);
        ConfigurazioneClient config = costruisci(base, esterne, System::getProperty, System::getenv);

        if(!config.isServerLocale() && !config.isServerHttps()){
            LOG.warn("Connessione verso server remoto senza HTTPS ({}): usare HTTPS in produzione (DG_05).", config.serverBaseUrl());
        }
        if(!config.isOllamaLocale()){
            LOG.warn("Endpoint Ollama non locale ({}): verificare conformità privacy locale (DG_01)", config.ollamaBaseUrl());
        }

        return config;
    }

    /**
     * Costruisce la configurazione a partire da sorgenti iniettate (utile per test unitari isolati)
     *
     * @param base proprietà predefinite di base
     * @param overrideFile proprietà provenienti da file esterno (può essere {@code null} o vuoto)
     * @param systemPropLookup funzione di lettura delle system properties
     * @param envLookup funzione di lettura delle variabili d'ambiente
     * @return configurazione costruita e validata
     * @throws IllegalArgumentException se una chiave obbligatoria manca o contiene un valore non valido
     */
    public static ConfigurazioneClient costruisci(Properties base, Properties overrideFile, Function<String, String> systemPropLookup, Function<String, String> envLookup){
        Objects.requireNonNull(base, "Le proprietà di base non possono essere null");
        Objects.requireNonNull(systemPropLookup, "SystemPropLookup non può essere null");
        Objects.requireNonNull(envLookup, "Envlookup non può essere null");

        Properties unite = new Properties();
        unite.putAll(base);
        if(overrideFile != null){
            unite.putAll(overrideFile);
        }

        Function<String, String> risolvi = chiave -> risolviValore(chiave, unite, systemPropLookup, envLookup);

        String userHome = systemPropLookup.apply("user.home");
        if(userHome == null || userHome.isBlank()){
            userHome =".";
        }

        String sqlitePathGrezzo = richiediStringa(risolvi, "faris.sqlite.db-path");
        String sqlitePathEspanso = sqlitePathGrezzo.replace(PLACEHOLDER_USE_HOME, userHome);

        return new ConfigurazioneClient(
                richiediStringa(risolvi, "faris.server.base-url"),
                Duration.ofSeconds(richiediInt(risolvi, "faris.server.connect-timeout-seconds")),
                Duration.ofSeconds(richiediInt(risolvi, "faris.server.read-timeout-seconds")),
                richiediStringa(risolvi, "faris.ollama.base-url"),
                richiediStringa(risolvi, "faris.ollama.model"),
                Duration.ofSeconds(richiediInt(risolvi, "faris.ollama.timeout-seconds")),
                richiediDouble(risolvi, "faris.ollama.temperature"),
                Duration.ofMinutes(richiediInt(risolvi, "faris.sync.local-copy-interval-minutes")),
                Duration.ofSeconds(richiediInt(risolvi, "faris.sync.polling-interval-seconds")),
                Duration.ofSeconds(richiediInt(risolvi, "faris.sync.polling-timeout-seconds")),
                Duration.ofSeconds(richiediInt(risolvi, "faris.connectivity.check-interval-seconds")),
                Duration.ofHours(richiediInt(risolvi, "faris.session.duration-hours")),
                richiediInt(risolvi, "faris.offline.max-news-per-interest"),
                richiediInt(risolvi, "faris.offline.max-days-since-online-login"),
                sqlitePathEspanso
        );

    }

    /**
     * Converte una chiave in stile {@code faris.server.base-url} nel corrispondente nome di variabile d'ambiente {@code FARIS_SERVER_BASE_URL}
     *
     * @param chiave chiave di configurazione
     * @return nome variabile ambiente in maiuscolo
     */
    public static String inNomeVariabileAmbiente(String chiave){
        Objects.requireNonNull(chiave, "La chiave non può essere null");
        return chiave.toUpperCase(Locale.ROOT).replace('.', '_').replace('-', '_');
    }

    private static Properties caricaDaClasspath(String percorsoRisorsa){
        Properties props = new Properties();
        try (InputStream is = CaricatoreConfigurazioneClient.class.getResourceAsStream(percorsoRisorsa)){
            if(is == null){
                throw new IllegalStateException("File di configurazione mancante nel classpath: " + percorsoRisorsa);
            }
            try (Reader reader = new InputStreamReader(is, StandardCharsets.UTF_8)){
                props.load(reader);
            }
            return props;
        }catch (IOException ex){
            throw new IllegalStateException("Errore durante la lettura di " + percorsoRisorsa, ex);
        }
    }

    private static Properties caricaFileEsternoOpzionale(Function<String, String> systemPropLookup, Function<String, String> envLookup){
        String percorsoEsplicito = systemPropLookup.apply(CHIAVE_FILE_ESTERNO);
        if(percorsoEsplicito == null || percorsoEsplicito.isBlank()){
            percorsoEsplicito = envLookup.apply(inNomeVariabileAmbiente(CHIAVE_FILE_ESTERNO));
        }

        if(percorsoEsplicito != null && !percorsoEsplicito.isBlank()){
            Path path = Path.of(percorsoEsplicito.trim());
            if(!Files.isRegularFile(path)){
                throw new IllegalStateException("File di configurazione esterno non trovato: " + path.toAbsolutePath());
            }
            LOG.info("Caricamento configurazione client esterna da {}", path.toAbsolutePath());
            return caricaDaFile(path);
        }

        Path locale = Path.of(FILE_ESTERNO_PREDEFINITO);
        if(Files.isRegularFile(locale)){
            LOG.info("Rilevato file di override locale {}", locale.toAbsolutePath());
            return caricaDaFile(locale);
        }

        return new Properties();
    }

    private static Properties caricaDaFile(Path path) {
        Properties props = new Properties();
        try (Reader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            props.load(reader);
            return props;
        } catch (IOException ex) {
            throw new IllegalStateException("Impossibile leggere il file di configurazione: " + path, ex);
        }
    }

    private static String risolviValore(
            String chiave,
            Properties props,
            Function<String, String> systemPropLookup,
            Function<String, String> envLookup
    ) {
        String daSystem = systemPropLookup.apply(chiave);
        if (daSystem != null && !daSystem.isBlank()) {
            return daSystem.trim();
        }
        String daEnv = envLookup.apply(inNomeVariabileAmbiente(chiave));
        if (daEnv != null && !daEnv.isBlank()) {
            return daEnv.trim();
        }
        String daFile = props.getProperty(chiave);
        return (daFile != null) ? daFile.trim() : null;
    }

    private static String richiediStringa(Function<String, String> risolvi, String chiave) {
        String valore = risolvi.apply(chiave);
        if (valore == null || valore.isBlank()) {
            throw new IllegalArgumentException("Proprietà obbligatoria mancante o vuota: " + chiave);
        }
        return valore;
    }

    private static int richiediInt(Function<String, String> risolvi, String chiave) {
        String valore = richiediStringa(risolvi, chiave);
        try {
            return Integer.parseInt(valore);
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Valore intero non valido per " + chiave + ": '" + valore + "'", ex);
        }
    }

    private static double richiediDouble(Function<String, String> risolvi, String chiave) {
        String valore = richiediStringa(risolvi, chiave);
        try {
            return Double.parseDouble(valore);
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Valore decimale non valido per " + chiave + ": '" + valore + "'", ex);
        }
    }

}
