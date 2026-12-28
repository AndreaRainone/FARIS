package it.unisa.nc13.faris.client.shared.config;

import java.net.URI;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Objects;
import java.util.Optional;

/**
 * Configurazione immutabile del client desktop FARIS ({@code DG_11})
 *
 * <p>Centralizza gli indirizzi del server FARIS e di Ollama locale, modello LLM, intervalli scheduler, timeout operativi
 * e percorso database locale SQLite, permettendo la modifica di ambiente senza ricompilare il codice</p>
 *
 * @param serverBaseUrl URL base del Server FARIS (es. {@code http://localhost:8080})
 * @param serverConnectTimeout timeout massimo connessione HTTP verso il server ({@code DG_09})
 * @param serverReadTimeout timeout massimo lettura HTTP dal server ({@code DG_08})
 * @param ollamaBaseUrl URL base del motore Ollama ({@code DG_01})
 * @param ollamaModel identificativo del modello LLM locale da interrogare tramite LangChain4j
 * @param ollamaTimeout Timeout massimo di generazione dell'assistente ({@code DG_10}, default 30s)
 * @param ollamaTemperature temperatura di campionamento del modello LLM nell'intervallo ({@code [0.0, 2.0]})
 * @param intervalloCopiaLocale periodo di aggiornamento automatico della copia locale SQLite (default 30m)
 * @param intervalloPollingSync intervallo di polling dello stato di sincronizzazione verso {@code SYNC}
 * @param timeoutPollingSync durata massima polling prima di interrompere l'attesa
 * @param intervalloControlloRete intervallo di verifica raggiungibilità server in modalità offline ({@code UCBC_03})
 * @param durataSessione durata massima validità sessione utente ({@code DG_05}, default 24h)
 * @param maxNotiziePerInteresse numero massimo di notizie salvate in copia locale per interesse ({@code DG_02})
 * @param maxGiorniLoginOffline finestra massima in giorni dall'ultimo login online per accedere offline ({@code UCBC_01})
 * @param sqliteDbPath percorso file database SQLite locale oppure {@code ":memory:"}
 *
 * @author Andrea Rainone
 * @version 1.0
 * @since 1.0
 */
public record ConfigurazioneClient(
        String serverBaseUrl,
        Duration serverConnectTimeout,
        Duration serverReadTimeout,
        String ollamaBaseUrl,
        String ollamaModel,
        Duration ollamaTimeout,
        double ollamaTemperature,
        Duration intervalloCopiaLocale,
        Duration intervalloPollingSync,
        Duration timeoutPollingSync,
        Duration intervalloControlloRete,
        Duration durataSessione,
        int maxNotiziePerInteresse,
        int maxGiorniLoginOffline,
        String sqliteDbPath
){

    /** Valore per testing SQLite database in memoria */
    public static final String SQLITE_IN_MEMORY = ":memory:";

    /**
     * Valida e normalizza i parametri di configurazione
     *
     * @throws IllegalArgumentException se uno o più parametri risultano mancanti, non sicuri o fuori intervallo
     */
    public ConfigurazioneClient{
        serverBaseUrl = normalizzaEValidaUrlHttp(serverBaseUrl, "faris.server.base-url");
        validaDurataPositiva(serverConnectTimeout, "faris.server.connect-timeout-seconds");
        validaDurataPositiva(serverReadTimeout, "faris.server.read-timeout-seconds");

        ollamaBaseUrl = normalizzaEValidaUrlHttp(ollamaBaseUrl, "faris.ollama.base-url");
        if(ollamaModel == null || ollamaModel.isBlank()){
            throw new IllegalArgumentException("faris.ollama.model non può essere null o vuoto");
        }
        ollamaModel = ollamaModel.trim();
        validaDurataPositiva(ollamaTimeout, "faris.ollama.timeout-seconds");
        if(Double.isNaN(ollamaTemperature) || ollamaTemperature < 0.0 || ollamaTemperature > 2.0){
            throw new IllegalArgumentException("faris.ollama.temperature deve essere compreso tra 0.0 e 2.0, ricevuto: " + ollamaTemperature);
        }

        validaDurataPositiva(intervalloCopiaLocale, "faris.sync.local-copy-interval-minutes");
        validaDurataPositiva(intervalloPollingSync, "faris.sync.polling-interval-seconds");
        validaDurataPositiva(timeoutPollingSync, "faris.sync.polling-timeout-seconds");
        if(timeoutPollingSync.compareTo(intervalloPollingSync) < 0){
            throw new IllegalArgumentException("faris.sync.polling-timeout-seconds non può essere inferiore a faris.sync.polling-interval-seconds");
        }

        validaDurataPositiva(intervalloControlloRete, "faris.connectivity.check-interval-seconds");
        validaDurataPositiva(durataSessione, "faris.session.duration-hours");

        if(maxNotiziePerInteresse <= 0){
            throw new IllegalArgumentException("faris.offline.max-news-per-interest deve essere positivo");
        }

        if(maxGiorniLoginOffline <= 0){
            throw new IllegalArgumentException("faris.offline.max-days-since-online-login deve essere positivo");
        }

        if(sqliteDbPath == null || sqliteDbPath.isBlank()){
            throw new IllegalArgumentException("faris.sqlite.db-path non può essere null o vuoto");
        }

        sqliteDbPath = normalizzaPercorsoSqlite(sqliteDbPath);
    }

    /**
     * Costruisce la stringa di connessione JDBC per Hibernate/JPA su SQLite
     *
     * @return URL JDBC pronto per {@code jakarta.persistance.jdbc.url}
     */
    public String getSqliteJdbcUrl(){
        return "jdbc:sqlite:" + sqliteDbPath;
    }

    /**
     * Indica se il database SQLite configurato è in memoria
     *
     * @return {@code true} se {@link #sqliteDbPath()} vale {@code ":memory:"}, {@code false} altrimenti
     */
    public boolean isSqliteInMemory(){
        return SQLITE_IN_MEMORY.equals(sqliteDbPath);
    }

    /**
     * Restituisce la directory padre del file SQLite. Utile per crearla al primo avvio del client.
     *
     * @return directory padre se il database è su disco, {@link Optional#empty()} se in memoria
     */
    public Optional<Path> getSqliteParentDirectory(){
        if(isSqliteInMemory()){
            return Optional.empty();
        }
        return Optional.ofNullable(Path.of(sqliteDbPath).getParent());
    }

    /**
     * Verifica che la connessione verso il Server FARIS usa HTTPS ({@code DG_05})
     *
     * @return {@code true} se lo schema di {@link #serverBaseUrl()} è {@code https}
     */
    public boolean isServerHttps(){
        return "https".equalsIgnoreCase(URI.create(serverBaseUrl).getScheme());
    }

    /**
     * Verifica se il Server FARIS punta all'host locale
     *
     * @return {@code true} se l'host è {@code localhost}, {@code 127.0.0.1} o {@code ::1}
     */
    public boolean isServerLocale(){
        return isHostLocale(serverBaseUrl);
    }

    /**
     * Verifica se l'endpoint Ollama configurato è locale ({@code DG_01})
     *
     * @return {@code true} se l'host di {@link #ollamaBaseUrl()} è locale
     */
    public boolean isOllamaLocale(){
        return isHostLocale(ollamaBaseUrl);
    }

    private static boolean isHostLocale(String url){
        String host = URI.create(url).getHost();
        return "localhost".equalsIgnoreCase(host)
                || "127.0.0.1".equals(host)
                || "::1".equals(host)
                || "[::1]".equals(host);
    }

    private static String normalizzaEValidaUrlHttp(String url, String chiave) {
        if(url == null || url.isBlank()){
            throw new IllegalArgumentException(chiave + " non può essere nullo o vuoto");
        }
        String pulito = url.trim();
        while(pulito.endsWith("/")){
            pulito = pulito.substring(0, pulito.length() - 1);
        }
        if(pulito.isBlank()){
            throw new IllegalArgumentException(chiave + " non contiene un url valido");
        }

        URI uri;
        try{
            uri = URI.create(pulito);
        }catch (IllegalArgumentException ex){
            throw new IllegalArgumentException(chiave + " non è un URI valido: " + url, ex);
        }

        String schema = uri.getScheme();
        if(schema == null || (!"http".equalsIgnoreCase(schema) && !"https".equalsIgnoreCase(schema))){
            throw new IllegalArgumentException(chiave + " deve usare schema http o https: " + url);
        }
        if(uri.getHost() == null || uri.getHost().isBlank()){
            throw new IllegalArgumentException(chiave + " deve specificare un host valido: " + url);
        }
        if(uri.getRawUserInfo() != null){
            throw new IllegalArgumentException(chiave + " non deve contenere credenziali nell'URL");
        }
        if(uri.getRawQuery() != null || uri.getRawFragment() != null){
            throw new IllegalArgumentException(chiave + " deve essere un URL base senza query o fragment: " + url);
        }

        int porta = uri.getPort();
        if(porta != -1 && (porta < 1 || porta > 65535)){
            throw new IllegalArgumentException(chiave + " specifica una porta non valida: " + porta);
        }

        return pulito;
    }

    private static void validaDurataPositiva(Duration durata, String chiave){
        Objects.requireNonNull(durata, chiave + " non può essere null");
        if(durata.isZero() || durata.isNegative()){
            throw new IllegalArgumentException(chiave + " deve essere strettamente positiva. Ricevuto: " + durata);
        }
    }

    private static String normalizzaPercorsoSqlite(String percorso){
        String pulito = percorso.trim();
        if(SQLITE_IN_MEMORY.equals(pulito)){
            return SQLITE_IN_MEMORY;
        }
        if(pulito.indexOf('\0') >= 0 || pulito.indexOf('\r') >= 0 || pulito.indexOf('\n') >= 0 || pulito.indexOf('?') >= 0) {
            throw new IllegalArgumentException("faris.sqlite.db-path contiene caratteri non consentiti");
        }
        try{
            return Path.of(pulito).toAbsolutePath().normalize().toString();
        }catch (InvalidPathException ex){
            throw new IllegalArgumentException("faris.sqlite.db-path non è un percorso valido: " + percorso, ex);
        }
    }
}
