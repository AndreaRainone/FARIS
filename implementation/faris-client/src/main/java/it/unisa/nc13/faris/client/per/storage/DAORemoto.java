package it.unisa.nc13.faris.client.per.storage;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import it.unisa.nc13.faris.client.per.application.DatiRemoto;
import it.unisa.nc13.faris.client.shared.config.ConfigurazioneClient;
import it.unisa.nc13.faris.common.dto.auth.LoginRequest;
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
import it.unisa.nc13.faris.common.exception.ConnessioneServerException;
import it.unisa.nc13.faris.common.exception.SessioneScadutaException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Supplier;
/**
 * Adapter REST del sottosistema Persistenza ({@code PER}) verso il Server FARIS
 * (sottosistemi {@code SRV} e {@code SYNC}).
 *
 * <p>Implementa {@link DatiRemoto} utilizzando {@link HttpClient} standard (JDK 21),
 * serializzazione JSON tramite Jackson, propagazione del token di sessione mediante
 * header {@code Authorization: Bearer} ({@code RNF_LEG_02}) e traduzione delle
 * risposte di errore in eccezioni di dominio tramite {@link MappatoreErroriHttp}
 * ({@code DG_04}, {@code DG_08}, {@code DG_09}).</p>
 *
 * @author Andrea Rainone
 * @version 1.0
 * @since 1.0
 */
public class DAORemoto implements DatiRemoto {

    private static final Logger LOG = LoggerFactory.getLogger(DAORemoto.class);

    /** Prefisso base degli endpoint REST del Server FARIS. */
    public static final String API_PREFIX = "/api/v1";

    static final String PATH_LOGIN = API_PREFIX + "/auth/login";
    static final String PATH_LOGOUT = API_PREFIX + "/auth/logout";
    static final String PATH_SESSIONE_VALIDA = API_PREFIX + "/auth/sessione/valida";
    static final String PATH_UTENTI = API_PREFIX + "/utenti";
    static final String PATH_DISPONIBILITA_USERNAME = PATH_UTENTI + "/disponibilita-username";
    static final String PATH_VERIFICA_TOKEN_ESPERTO = PATH_UTENTI + "/token-esperto/verifica";
    static final String PATH_REGISTRAZIONE = PATH_UTENTI + "/registrazione";
    static final String PATH_INTERESSI = API_PREFIX + "/interessi";
    static final String PATH_NOTIZIE = API_PREFIX + "/notizie";
    static final String PATH_NOTE = API_PREFIX + "/note";
    static final String PATH_SYNC_SORGENTI = API_PREFIX + "/sync/sorgenti";
    static final String PATH_SYNC_MANUALE = API_PREFIX + "/sync/manuale";
    static final String PATH_SYNC_STATO = API_PREFIX + "/sync/stato";

    static final String HEADER_AUTHORIZATION = "Authorization";
    static final String PREFIX_BEARER = "Bearer ";
    private static final String HEADER_ACCEPT = "Accept";
    private static final String HEADER_CONTENT_TYPE = "Content-Type";
    private static final String MEDIA_TYPE_JSON = "application/json";

    private static final TypeReference<List<SorgenteFeedDTO>> TIPO_LISTA_SORGENTI = new TypeReference<>() {};
    private static final TypeReference<List<InteresseDTO>> TIPO_LISTA_INTERESSI = new TypeReference<>() {};
    private static final TypeReference<List<NotiziaDTO>> TIPO_LISTA_NOTIZIE = new TypeReference<>() {};

    private final String baseUrl;
    private final Duration readTimeout;
    private final HttpClient httpClient;
    private final boolean chiudiClientSuClose;
    private final Supplier<String> fornitoreToken;
    private final ObjectMapper objectMapper;
    private final MappatoreErroriHttp mappatoreErrori;
    private final AtomicBoolean chiuso = new AtomicBoolean(false);

    /**
     * Crea un'istanza di {@code DAORemoto} a partire dalla configurazione client.
     *
     * @param configurazione parametri di connessione al Server FARIS
     * @param fornitoreToken fornitore del token di sessione corrente (può restituire {@code null} se non autenticato)
     * @return nuova istanza pronta all'uso
     * @throws NullPointerException     se {@code configurazione} o {@code fornitoreToken} sono {@code null}
     * @throws IllegalArgumentException se URL o timeout in {@code configurazione} non sono validi
     */
    public static DAORemoto daConfigurazione(ConfigurazioneClient configurazione, Supplier<String> fornitoreToken){
        Objects.requireNonNull(configurazione, "configurazione non può essere null");
        Objects.requireNonNull(fornitoreToken, "fornitoreToken non può essere null");

        String urlNormalizzato = validaENormalizzaBaseUrl(configurazione.serverBaseUrl());
        Duration connectTimeout = validaDurataPositiva(configurazione.serverConnectTimeout(), "connectTimeout");
        Duration readTimeout = validaDurataPositiva(configurazione.serverReadTimeout(), "readTimeout");

        avvisaSeRemotoSenzaHttps(urlNormalizzato);

        HttpClient client = HttpClient.newBuilder()
                .connectTimeout(connectTimeout)
                .followRedirects(HttpClient.Redirect.NEVER)
                .build();

        return new DAORemoto(
                urlNormalizzato,
                readTimeout,
                client,
                true,
                fornitoreToken,
                creaObjectMapperPredefinito()
        );
    }

    /**
     * Costruttore completo pensato per dependency injection e testing con
     * {@link HttpClient} simulato o server HTTP locale.
     *
     * @param baseUrl        URL base del Server FARIS (schema {@code http} o {@code https})
     * @param readTimeout    timeout massimo di lettura per ciascuna richiesta HTTP (positivo)
     * @param httpClient     client HTTP da utilizzare per l'invio delle richieste
     * @param fornitoreToken fornitore del token di sessione corrente
     * @param objectMapper   mapper Jackson per serializzazione/deserializzazione JSON
     * @throws NullPointerException     se un parametro obbligatorio è {@code null}
     * @throws IllegalArgumentException se {@code baseUrl} o {@code readTimeout} non sono validi
     */
    public DAORemoto(String baseUrl, Duration readTimeout, HttpClient httpClient, Supplier<String> fornitoreToken, ObjectMapper objectMapper){
        this(baseUrl, readTimeout, httpClient, false, fornitoreToken, objectMapper);
    }

    private DAORemoto(String baseUrl, Duration readTimeout, HttpClient httpClient, boolean chiudiClientSuClose, Supplier<String> fornitoreToken, ObjectMapper objectMapper){
        this.baseUrl = validaENormalizzaBaseUrl(baseUrl);
        this.readTimeout = validaDurataPositiva(readTimeout, "readTimeout");
        this.httpClient = Objects.requireNonNull(httpClient, "httpClient non può essere null");
        this.chiudiClientSuClose = chiudiClientSuClose;
        this.fornitoreToken = Objects.requireNonNull(fornitoreToken, "fornitoreToken non può essere null");
        this.objectMapper = Objects.requireNonNull(objectMapper, "objectMapper non può essere null");
        this.mappatoreErrori = new MappatoreErroriHttp(this.objectMapper);
    }

    /**
     * Restituisce un {@link ObjectMapper} configurato con {@link JavaTimeModule}
     * coerente con i DTO del modulo {@code faris-common}.
     *
     * @return mapper Jackson configurato
     */
    public static ObjectMapper creaObjectMapperPredefinito() {
        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());
        mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        mapper.disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);
        return mapper;
    }

    // ===== AUTENTICAZIONE (SRV) ===========

    /** {@inheritDoc} */
    @Override
    public SessioneDTO loginOnline(String username, String password) {
        validaNonVuoto(username, "username");
        validaNonVuoto(password, "password");
        LoginRequest request = new LoginRequest(username, password);
        return inviaPost(PATH_LOGIN, request, false, SessioneDTO.class);
    }

    /** {@inheritDoc} */
    @Override
    public void logout(String tokenSessione) {
        if (tokenSessione == null || tokenSessione.isBlank()) {
            return;
        }
        inviaSenzaCorpoRisposta("POST", PATH_LOGOUT, null, tokenSessione);
    }

    /** {@inheritDoc} */
    @Override
    public boolean verificaValiditaSessione(String tokenSessione) {
        if (tokenSessione == null || tokenSessione.isBlank()) {
            return false;
        }
        try {
            Boolean valida = inviaGet(PATH_SESSIONE_VALIDA, true, tokenSessione, Boolean.class);
            return Boolean.TRUE.equals(valida);
        } catch (AutenticazioneException | SessioneScadutaException ex) {
            LOG.debug("Token di sessione non valido o scaduto: {}", ex.getMessage());
            return false;
        }
    }

    // ===== GESTIONE UTENTE (SRV) =========
    /** {@inheritDoc} */
    @Override
    public boolean isUsernameDisponibile(String username) {
        validaNonVuoto(username, "username");
        String path = PATH_DISPONIBILITA_USERNAME + "?username=" + codificaQuery(username.trim());
        Boolean disponibile = inviaGet(path, false, null, Boolean.class);
        return Boolean.TRUE.equals(disponibile);
    }

    /** {@inheritDoc} */
    @Override
    public boolean isTokenEspertoDisponibile(String codiceToken) {
        validaNonVuoto(codiceToken, "codiceToken");
        AbilitaEspertoRequest body = new AbilitaEspertoRequest(codiceToken.trim());
        Boolean disponibile = inviaPost(PATH_VERIFICA_TOKEN_ESPERTO, body, false, Boolean.class);
        return Boolean.TRUE.equals(disponibile);
    }

    /** {@inheritDoc} */
    @Override
    public SessioneDTO registraUtente(RegistrazioneRequest request) {
        Objects.requireNonNull(request, "request non può essere null");
        return inviaPost(PATH_REGISTRAZIONE, request, false, SessioneDTO.class);
    }

    /** {@inheritDoc} */
    @Override
    public UtenteDTO getProfiloUtente(Integer idUtente) {
        validaIdPositivo(idUtente, "idUtente");
        return inviaGet(PATH_UTENTI + "/" + idUtente, true, null, UtenteDTO.class);
    }

    /** {@inheritDoc} */
    @Override
    public UtenteDTO modificaProfilo(Integer idUtente, ModificaProfiloRequest request) {
        validaIdPositivo(idUtente, "idUtente");
        Objects.requireNonNull(request, "request non può essere null");
        return inviaPut(PATH_UTENTI + "/" + idUtente, request, UtenteDTO.class);
    }

    /** {@inheritDoc} */
    @Override
    public void aggiornaInteressiUtente(Integer idUtente, Set<String> tagInteressi) {
        validaIdPositivo(idUtente, "idUtente");
        Objects.requireNonNull(tagInteressi, "tagInteressi non può essere null");
        inviaSenzaCorpoRisposta("PUT", PATH_UTENTI + "/" + idUtente + "/interessi", tagInteressi, null);
    }

    /** {@inheritDoc} */
    @Override
    public UtenteDTO abilitaRuoloEsperto(Integer idUtente, AbilitaEspertoRequest request) {
        validaIdPositivo(idUtente, "idUtente");
        Objects.requireNonNull(request, "request non può essere null");
        return inviaPost(PATH_UTENTI + "/" + idUtente + "/abilita-esperto", request, true, UtenteDTO.class);
    }

    /** {@inheritDoc} */
    @Override
    public void cancellaAccount(Integer idUtente) {
        validaIdPositivo(idUtente, "idUtente");
        inviaSenzaCorpoRisposta("DELETE", PATH_UTENTI + "/" + idUtente, null, null);
    }

    // ==================== SORGENTI E SINCRONIZZAZIONE (SRV / SYNC) ====================

    /** {@inheritDoc} */
    @Override
    public List<SorgenteFeedDTO> getSorgentiSeguite(Integer idUtente) {
        validaIdPositivo(idUtente, "idUtente");
        return inviaGetLista(PATH_UTENTI + "/" + idUtente + "/sorgenti", true, TIPO_LISTA_SORGENTI);
    }

    /** {@inheritDoc} */
    @Override
    public StatoSincronizzazioneDTO aggiungiSorgente(Integer idUtente, NuovaSorgenteRequest request) {
        validaIdPositivo(idUtente, "idUtente");
        Objects.requireNonNull(request, "request non può essere null");
        return inviaPost(PATH_SYNC_SORGENTI, request, true, StatoSincronizzazioneDTO.class);
    }

    /** {@inheritDoc} */
    @Override
    public void eliminaSorgente(Integer idUtente, Integer idSorgente) {
        validaIdPositivo(idUtente, "idUtente");
        validaIdPositivo(idSorgente, "idSorgente");
        inviaSenzaCorpoRisposta("DELETE", PATH_UTENTI + "/" + idUtente + "/sorgenti/" + idSorgente, null, null);
    }

    /** {@inheritDoc} */
    @Override
    public StatoSincronizzazioneDTO avviaSincronizzazioneManuale(Integer idUtente) {
        validaIdPositivo(idUtente, "idUtente");
        return inviaPost(PATH_SYNC_MANUALE, null, true, StatoSincronizzazioneDTO.class);
    }

    /** {@inheritDoc} */
    @Override
    public StatoSincronizzazioneDTO getStatoSincronizzazione(Integer idSincronizzazione) {
        validaIdPositivo(idSincronizzazione, "idSincronizzazione");
        return inviaGet(PATH_SYNC_STATO + "/" + idSincronizzazione, true, null, StatoSincronizzazioneDTO.class);
    }

    // ==================== BACHECA, INTERESSI E NOTE (SRV) ====================

    /** {@inheritDoc} */
    @Override
    public List<InteresseDTO> getCatalogoInteressi() {
        return inviaGetLista(PATH_INTERESSI, false, TIPO_LISTA_INTERESSI);
    }

    /** {@inheritDoc} */
    @Override
    public List<NotiziaDTO> getNotizieBacheca(Integer idUtente) {
        validaIdPositivo(idUtente, "idUtente");
        return inviaGetLista(PATH_UTENTI + "/" + idUtente + "/bacheca", true, TIPO_LISTA_NOTIZIE);
    }

    /** {@inheritDoc} */
    @Override
    public List<NotiziaDTO> getNotizieBacheca(Integer idUtente, String tagInteresse) {
        validaIdPositivo(idUtente, "idUtente");
        if (tagInteresse == null || tagInteresse.isBlank()) {
            return getNotizieBacheca(idUtente);
        }
        String path = PATH_UTENTI + "/" + idUtente + "/bacheca?tag=" + codificaQuery(tagInteresse.trim());
        return inviaGetLista(path, true, TIPO_LISTA_NOTIZIE);
    }

    /** {@inheritDoc} */
    @Override
    public NotiziaDTO getDettaglioNotizia(Integer idNotizia) {
        validaIdPositivo(idNotizia, "idNotizia");
        return inviaGet(PATH_NOTIZIE + "/" + idNotizia, true, null, NotiziaDTO.class);
    }

    /** {@inheritDoc} */
    @Override
    public NotaEspertoDTO inserisciNota(Integer idUtente, Integer idNotizia, NotaRequest request) {
        validaIdPositivo(idUtente, "idUtente");
        validaIdPositivo(idNotizia, "idNotizia");
        Objects.requireNonNull(request, "request non può essere null");
        return inviaPost(PATH_NOTIZIE + "/" + idNotizia + "/note", request, true, NotaEspertoDTO.class);
    }

    /** {@inheritDoc} */
    @Override
    public NotaEspertoDTO modificaNota(Integer idUtente, Integer idNota, NotaRequest request) {
        validaIdPositivo(idUtente, "idUtente");
        validaIdPositivo(idNota, "idNota");
        Objects.requireNonNull(request, "request non può essere null");
        return inviaPut(PATH_NOTE + "/" + idNota, request, NotaEspertoDTO.class);
    }

    /** {@inheritDoc} */
    @Override
    public void eliminaNota(Integer idUtente, Integer idNota) {
        validaIdPositivo(idUtente, "idUtente");
        validaIdPositivo(idNota, "idNota");
        inviaSenzaCorpoRisposta("DELETE", PATH_NOTE + "/" + idNota, null, null);
    }

    // ==================== COPIA LOCALE & CICLO DI VITA ====================

    /** {@inheritDoc} */
    @Override
    public LocaleDTO getDatiCopiaLocale(Integer idUtente) {
        validaIdPositivo(idUtente, "idUtente");
        return inviaGet(PATH_UTENTI + "/" + idUtente + "/copia-locale", true, null, LocaleDTO.class);
    }

    /** {@inheritDoc} */
    @Override
    public void chiudi() {
        if (!chiuso.compareAndSet(false, true)) {
            return;
        }
        if (chiudiClientSuClose) {
            try {
                httpClient.shutdownNow();
            } catch (RuntimeException ex) {
                LOG.warn("Errore durante la chiusura del client HTTP di DAORemoto", ex);
            }
        }
        LOG.info("DAORemoto chiuso correttamente.");
    }

    // ==================== INFRASTRUTTURA HTTP INTERNA ====================

    private <T> T inviaGet(String path, boolean allegaToken, String tokenEsplicito, Class<T> tipoRisposta) {
        HttpRequest request = costruisciRichiesta("GET", path, null, allegaToken, tokenEsplicito);
        HttpResponse<String> response = esegui(request);
        return deserializza(response.body(), tipoRisposta);
    }

    private <T> List<T> inviaGetLista(String path, boolean allegaToken, TypeReference<List<T>> tipoLista) {
        HttpRequest request = costruisciRichiesta("GET", path, null, allegaToken, null);
        HttpResponse<String> response = esegui(request);
        List<T> risultato = deserializza(response.body(), tipoLista);
        if (risultato.stream().anyMatch(Objects::isNull)) {
            throw new ArchivioException("Risposta contenente elementi nulli ricevuta dal Server FARIS");
        }
        return List.copyOf(risultato);
    }

    private <T> T inviaPost(String path, Object body, boolean allegaToken, Class<T> tipoRisposta) {
        HttpRequest request = costruisciRichiesta("POST", path, body, allegaToken, null);
        HttpResponse<String> response = esegui(request);
        return deserializza(response.body(), tipoRisposta);
    }

    private <T> T inviaPut(String path, Object body, Class<T> tipoRisposta) {
        HttpRequest request = costruisciRichiesta("PUT", path, body, true, null);
        HttpResponse<String> response = esegui(request);
        return deserializza(response.body(), tipoRisposta);
    }

    private void inviaSenzaCorpoRisposta(String metodo, String path, Object body, String tokenEsplicito) {
        HttpRequest request = costruisciRichiesta(metodo, path, body, true, tokenEsplicito);
        esegui(request);
    }

    private HttpRequest costruisciRichiesta(String metodo, String path, Object body, boolean allegaToken, String tokenEsplicito) {
        if (chiuso.get()) {
            throw new IllegalStateException("DAORemoto è già stato chiuso");
        }

        HttpRequest.Builder builder = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + path))
                .timeout(readTimeout)
                .header(HEADER_ACCEPT, MEDIA_TYPE_JSON);

        if (allegaToken) {
            String token = (tokenEsplicito != null) ? tokenEsplicito : fornitoreToken.get();
            if (token != null && !token.isBlank()) {
                builder.header(HEADER_AUTHORIZATION, PREFIX_BEARER + token.trim());
            }
        }

        HttpRequest.BodyPublisher publisher;
        if (body != null) {
            String json = serializza(body);
            builder.header(HEADER_CONTENT_TYPE, MEDIA_TYPE_JSON);
            publisher = HttpRequest.BodyPublishers.ofString(json, StandardCharsets.UTF_8);
        } else {
            publisher = HttpRequest.BodyPublishers.noBody();
        }

        return builder.method(metodo, publisher).build();
    }

    private HttpResponse<String> esegui(HttpRequest request) {
        try {
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            int status = response.statusCode();
            if (status >= 200 && status < 300) {
                return response;
            }
            LOG.warn("Risposta HTTP {} da {} {}", status, request.method(), request.uri().getPath());
            throw mappatoreErrori.mappaErrore(status, response.body());
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            LOG.warn("Richiesta HTTP interrotta verso {} {}", request.method(), request.uri().getPath(), ex);
            throw new ConnessioneServerException("Richiesta verso il Server FARIS interrotta", ex);
        } catch (IOException ex) {
            LOG.warn("Errore di rete/timeout verso {} {}: {}", request.method(), request.uri().getPath(), ex.getMessage());
            throw new ConnessioneServerException("Impossibile comunicare con il Server FARIS", ex);
        }
    }

    private String serializza(Object oggetto) {
        try {
            return objectMapper.writeValueAsString(oggetto);
        } catch (JsonProcessingException ex) {
            throw new ArchivioException("Errore nella serializzazione JSON della richiesta", ex);
        }
    }

    private <T> T deserializza(String json, Class<T> tipo) {
        if (json == null || json.isBlank()) {
            throw new ArchivioException("Risposta vuota ricevuta dal Server FARIS per " + tipo.getSimpleName());
        }
        try {
            T valore = objectMapper.readValue(json, tipo);
            if (valore == null) {
                throw new ArchivioException("Risposta nulla ricevuta dal Server FARIS per " + tipo.getSimpleName());
            }
            return valore;
        } catch (JsonProcessingException ex) {
            LOG.error("Errore nella deserializzazione JSON verso {}", tipo.getSimpleName(), ex);
            throw new ArchivioException("Risposta non valida ricevuta dal Server FARIS", ex);
        }
    }

    private <T> T deserializza(String json, TypeReference<T> tipo) {
        if (json == null || json.isBlank()) {
            throw new ArchivioException("Risposta vuota ricevuta dal Server FARIS");
        }
        try {
            T valore = objectMapper.readValue(json, tipo);
            if (valore == null) {
                throw new ArchivioException("Risposta nulla ricevuta dal Server FARIS");
            }
            return valore;
        } catch (JsonProcessingException ex) {
            LOG.error("Errore nella deserializzazione JSON della collezione", ex);
            throw new ArchivioException("Risposta non valida ricevuta dal Server FARIS", ex);
        }
    }

    private static String codificaQuery(String valore) {
        return URLEncoder.encode(valore, StandardCharsets.UTF_8);
    }

    private static String validaENormalizzaBaseUrl(String url) {
        if (url == null || url.isBlank()) {
            throw new IllegalArgumentException("baseUrl non può essere null o vuoto");
        }
        String pulito = url.trim();
        while (pulito.endsWith("/")) {
            pulito = pulito.substring(0, pulito.length() - 1);
        }
        if (pulito.isBlank()) {
            throw new IllegalArgumentException("baseUrl non valido");
        }
        URI uri = URI.create(pulito);
        String scheme = uri.getScheme();
        if ((!"http".equalsIgnoreCase(scheme) && !"https".equalsIgnoreCase(scheme))) {
            throw new IllegalArgumentException("baseUrl deve utilizzare schema http o https");
        }
        if (uri.getHost() == null || uri.getHost().isBlank()) {
            throw new IllegalArgumentException("baseUrl deve specificare un host valido");
        }
        if (uri.getRawQuery() != null || uri.getRawFragment() != null) {
            throw new IllegalArgumentException("baseUrl non deve contenere query string o fragment");
        }
        return pulito;
    }

    private static void avvisaSeRemotoSenzaHttps(String baseUrl) {
        URI uri = URI.create(baseUrl);
        if ("https".equalsIgnoreCase(uri.getScheme())) {
            return;
        }
        String host = uri.getHost().toLowerCase(Locale.ROOT);
        boolean locale = "localhost".equals(host) || "127.0.0.1".equals(host) || "::1".equals(host) || "[::1]".equals(host);
        if (!locale) {
            LOG.warn("Server FARIS remoto configurato senza HTTPS ({}): usare HTTPS in produzione (RNF_LEG_02).", baseUrl);
        }
    }

    private static Duration validaDurataPositiva(Duration durata, String nomeParametro) {
        Objects.requireNonNull(durata, nomeParametro + " non può essere null");
        if (durata.isZero() || durata.isNegative()) {
            throw new IllegalArgumentException(nomeParametro + " deve essere strettamente positiva");
        }
        return durata;
    }

    private static void validaIdPositivo(Integer id, String nome) {
        Objects.requireNonNull(id, nome + " non può essere null");
        if (id <= 0) {
            throw new IllegalArgumentException(nome + " deve essere strettamente positivo");
        }
    }

    private static void validaNonVuoto(String valore, String nome) {
        if (valore == null || valore.isBlank()) {
            throw new IllegalArgumentException(nome + " non può essere null o vuoto");
        }
    }

}
