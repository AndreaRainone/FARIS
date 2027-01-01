package it.unisa.nc13.faris.server.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;
import org.springframework.scheduling.support.CronExpression;

import java.net.URI;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Locale;
import java.util.Objects;

/**
 * Proprietà tipizzate del Server FARIS ({@code SRV} e {@code SYNC}) caricate
 * dal prefisso {@code faris} in {@code application.yml} ({@code DG_11}).
 *
 * <p>Valida tutti i parametri al bootstrap dell'applicazione ed espone
 * valori tipizzati per l'adapter Ollama di categorizzazione, lo scheduler dei feed RSS,
 * la scadenza delle sessioni, i limiti della copia locale e il backup giornaliero.</p>
 *
 * @param ollama      impostazioni del motore LLM locale per la categorizzazione ({@code SYNC})
 * @param sync        intervalli e timeout del sottosistema di sincronizzazione feed ({@code SYNC})
 * @param sessione    parametri di validità delle sessioni autenticate ({@code SRV})
 * @param copiaLocale limiti dei dati forniti per la copia offline ({@code SRV})
 * @param backup      pianificazione e destinazione del backup giornaliero ({@code SRV})
 *
 * @author Andrea Rainone
 * @version 1.0
 * @since 1.0
 */

@ConfigurationProperties(prefix = "faris")
public record FarisServerProperties (Ollama ollama, Sync sync, Sessione sessione, CopiaLocale copiaLocale, Backup backup) {

    /**
     * Inizializza con i valori predefiniti eventuali omissioni nel file YAML
     */
    public FarisServerProperties{
        ollama = (ollama != null) ? ollama : Ollama.predefinita();
        sync = (sync != null) ? sync : Sync.predefinita();
        sessione = (sessione != null) ? sessione : Sessione.predefinita();
        copiaLocale = (copiaLocale != null) ? copiaLocale : CopiaLocale.predefinita();
        backup = (backup != null) ? backup : Backup.predefinita();
    }

    /**
     * Configurazione modere LLM locale usato da {@code SYNC} per categorizzare le notizie.
     *
     * @param baseUrl URL base del server Ollama locale senza '/' finale
     * @param model nome del modello LLM locale
     * @param timeout timeout per singola notizia (SDD sez 3.6, default 30s)
     * @param maxErroriConsecutivi numero di errori consecutivi prima di forzare il fallback (SDD sez 3.6, default 3)
     * @param tagFallback tag assegnato in caso di fallimento o categoria non determinabile ({@code ALTRO})
     */
    public record Ollama(
            @DefaultValue("http://localhost:11434") String baseUrl,
            @DefaultValue("llama3.2:3b") String model,
            @DefaultValue("30s") Duration timeout,
            @DefaultValue("3") int maxErroriConsecutivi,
            @DefaultValue("ALTRO") String tagFallback
    ){
        /**
         * Valida e normalizza i parametri Ollama
         *
         * @throws IllegalArgumentException se un parametro è mancante, non sicuro o fuori intervallo
         */
        public Ollama {
            baseUrl = normalizzaEValidaUrlHttp(baseUrl, "faris.ollama.base-url");
            model = validaNonVuoto(model, "faris.ollama.model");
            validaDurataPositiva(timeout, "faris.ollama.timeout");
            if(maxErroriConsecutivi <= 0){
                throw new IllegalArgumentException("faris.ollama.max-errori-consecutivi deve essere positivo");
            }
            tagFallback = validaNonVuoto(tagFallback, "faris.ollama.tag-fallback").toUpperCase(Locale.ROOT);
        }

        /**
         * Verifica se l'endpoint Ollama configurato punta all'host locale ({@code DG_01}).
         *
         * @return {@code true} se l'host è {@code localhost}, {@code 127.0.0.1} o {@code ::1}
         */
        public boolean isLocale(){
            String host = URI.create(baseUrl).getHost();
            return "localhost".equalsIgnoreCase(host) || "127.0.0.1".equals(host) || "::1".equals(host) || "[::1]".equals(host);
        }

        /**
         * Restituisce la configurazione Ollama predefinita
         *
         * @return configurazione predefinita
         */
        public static Ollama predefinita(){
            return new Ollama("http://localhost:11434", "llama3.2:3b", Duration.ofSeconds(30), 3, "ALTRO");
        }
    }

    public record Sync(
            @DefaultValue("30m") Duration intervalloPeriodico,
            @DefaultValue("true") boolean avviaAlloStartup,
            @DefaultValue("10s") Duration feedConnectTimeout,
            @DefaultValue("15s") Duration feedReadTimeout,
            @DefaultValue("60m") Duration ritenzioneStati
    ){

        /**
         * Valida gli intervalli e i timeout sincronizzazione
         *
         * @throws IllegalArgumentException se una durata non è positiva
         */
        public Sync {
            validaDurataPositiva(intervalloPeriodico, "faris.sync.intervallo-periodico");
            validaDurataPositiva(feedConnectTimeout, "faris.sync.feed-connect-timeout");
            validaDurataPositiva(feedReadTimeout, "faris.sync.feed-read-timeout");
            validaDurataPositiva(ritenzioneStati, "faris.sync.ritenzione-stati");
        }

        /**
         * Restituisce la configurazione di sincronizzazione predefinita
         *
         * @return configurazione predefinita
         */
        public static Sync predefinita(){
            return new Sync(Duration.ofMinutes(30), true, Duration.ofSeconds(10), Duration.ofSeconds(15), Duration.ofMinutes(60));
        }

    }

    /**
     * Configurazione sessione lato server ({@code DG_05}, {@code RNF_LEG_03})
     *
     * @param durata durata validità token di sessione (default 24 ore)
     */
    public record Sessione(@DefaultValue("24h") Duration durata){

        /**
         * Valida la durata della sessione.
         *
         * @throws IllegalArgumentException se la durata non è positiva
         */
        public Sessione{
            validaDurataPositiva(durata, "faris.sessione.durata");
        }

        /**
         * Restituisce la configurazione di sessione predefinita (24ore)
         *
         * @return configurazione predefinita
         */
        public static Sessione predefinita(){
            return new Sessione(Duration.ofHours(24));
        }
    }

    /**
     * Configurazione della parte di dati esportati verso la copia locale client ({@code DG_02})
     *
     * @param maxNotiziePerInteresse numero massimo di notizie recenti restituite per ciascun interesse (default 20)
     */
    public record CopiaLocale(@DefaultValue("20") int maxNotiziePerInteresse){

        /**
         * Valida il limite di notizie per interesse
         *
         * @throws IllegalArgumentException se il limite non è positivo
         */
        public CopiaLocale{
            if(maxNotiziePerInteresse <= 0){
                throw new IllegalArgumentException("faris.copia-locale.max-notizie-per-interesse deve essere positivo");
            }
        }

        /**
         * Restituisce la configurazione predefinita della copia locale (20 notizie per interesse)
         *
         * @return configurazione predefinita
         */
        public static CopiaLocale predefinita(){
            return new CopiaLocale(20);
        }
    }

    /**
     * Configurazione backup giornaliero dell'archivio condiviso ({@code DG_07}, {@code RNF_OP_02})
     *
     * @param abilitato se {@code true}, abilita il salvataggio periodico
     * @param cron espressione cron Spring a 6 campi (default {@code 0 0 3 * * *})
     * @param directory cartella assoluta normalizzata di destinazione dei file di backup
     * @param giorniRitenzione numero di giorni di conservazione dei backup precedenti
     */
    public record Backup(
            @DefaultValue("true") boolean abilitato,
            @DefaultValue("0 0 3 * * *") String cron,
            @DefaultValue("./backups")Path directory,
            @DefaultValue("7") int giorniRitenzione)
    {

        /**
         * Valida espressione cron, directory e ritenzione backup
         *
         * @throws IllegalArgumentException se l'espressione cron o la ritenzione non sono valide
         */
        public Backup{
            cron = validaNonVuoto(cron, "faris.backup.cron");
            if(!CronExpression.isValidExpression(cron)){
                throw new IllegalArgumentException("Espressione cron non valida per faris.backup.cron: " + cron);
            }
            Objects.requireNonNull(directory, "faris.backup.directory non può essere null");
            directory = directory.toAbsolutePath().normalize();
            if(giorniRitenzione <= 0){
                throw new IllegalArgumentException("faris.backup.giorni-ritenzione deve essere positivo");
            }
        }

        /**
         * Restituisce la configurazione di backup predefinita (giornaliero alle 03:00, ritenzione 7 giorni)
         *
         * @return configurazione predefinita
         */
        public static Backup predefinita(){
            return new Backup(true, "0 0 3 * * *", Path.of("./backups"), 7);
        }

    }

    private static String normalizzaEValidaUrlHttp(String url, String chiave){
        String pulito = validaNonVuoto(url, chiave);
        while(pulito.endsWith("/")){
            pulito = pulito.substring(0, pulito.length() - 1);
        }
        if(pulito.isBlank()){
            throw new IllegalArgumentException(chiave + " non contiene un URL valido");
        }
        URI uri;
        try{
            uri = URI.create(pulito);
        } catch (IllegalArgumentException ex){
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

    private static String validaNonVuoto(String valore, String chiave){
        if(valore == null || valore.isBlank()){
            throw new IllegalArgumentException(chiave + " non può essere null o vuoto");
        }
        return valore.trim();
    }

    private static void validaDurataPositiva(Duration durata, String chiave){
        Objects.requireNonNull(durata, chiave + " non può essere null");
        if(durata.isZero() || durata.isNegative()){
            throw new IllegalArgumentException(chiave + " deve essere strettamente positiva, ricevuto: " + durata);
        }
    }


}
