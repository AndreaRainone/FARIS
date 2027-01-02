package it.unisa.nc13.faris.client.per.storage;

import it.unisa.nc13.faris.common.exception.ArchivioException;
import it.unisa.nc13.faris.common.exception.AutenticazioneException;
import it.unisa.nc13.faris.common.exception.AutorizzazioneException;
import it.unisa.nc13.faris.common.exception.ConflittoDatiException;
import it.unisa.nc13.faris.common.exception.ConnessioneServerException;
import it.unisa.nc13.faris.common.exception.FarisException;
import it.unisa.nc13.faris.common.exception.FeedNonValidoException;
import it.unisa.nc13.faris.common.exception.RisorsaNonTrovataException;
import it.unisa.nc13.faris.common.exception.SessioneScadutaException;
import it.unisa.nc13.faris.common.exception.TokenNonValidoException;
import it.unisa.nc13.faris.common.exception.ValidazioneException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class MappatoreErroriHttpTest {

    private MappatoreErroriHttp mappatore;

    @BeforeEach
    void setUp(){
        mappatore = new MappatoreErroriHttp(DAORemoto.creaObjectMapperPredefinito());
    }

    @Test
    @DisplayName("Costruttore rifiuta ObjectMapper null")
    void costruttoreRifiutaObjectMapperNull(){
        assertThrows(NullPointerException.class, () -> new MappatoreErroriHttp(null));
    }

    @Test
    @DisplayName("HTTP 400 con VALIDAZIONE_FALLITA mappato in ValidazioneException")
    void mappaValidazioneDaCodice() {
        String json = "{\"codice\":\"VALIDAZIONE_FALLITA\",\"messaggio\":\"Nome non valido\",\"timestamp\":\"2026-12-19T10:00:00Z\"}";
        FarisException ex = mappatore.mappaErrore(400, json);
        assertInstanceOf(ValidazioneException.class, ex);
    }

    @Test
    @DisplayName("TC_GU_03: HTTP 409 con CONFLITTO_DATI mappato in ConflittoDatiException")
    void mappaConflittoDatiDaCodice() {
        String json = "{\"codice\":\"CONFLITTO_DATI\",\"messaggio\":\"Username già in uso\",\"timestamp\":\"2026-12-19T10:00:00Z\"}";
        FarisException ex = mappatore.mappaErrore(409, json);
        assertInstanceOf(ConflittoDatiException.class, ex);
    }

    @Test
    @DisplayName("TC_GU_17/TC_GU_18: HTTP 422 con TOKEN_NON_VALIDO mappato in TokenNonValidoException")
    void mappaTokenNonValidoDaCodice() {
        String json = "{\"codice\":\"TOKEN_NON_VALIDO\",\"messaggio\":\"Token inesistente o già associato\",\"timestamp\":\"2026-12-19T10:00:00Z\"}";
        FarisException ex = mappatore.mappaErrore(422, json);
        assertInstanceOf(TokenNonValidoException.class, ex);
    }

    @Test
    @DisplayName("TS_GSF_04: HTTP 422 con FEED_NON_VALIDO mappato in FeedNonValidoException")
    void mappaFeedNonValidoDaCodice() {
        String json = "{\"codice\":\"FEED_NON_VALIDO\",\"messaggio\":\"URL non è un feed RSS valido\",\"timestamp\":\"2026-12-19T10:00:00Z\"}";
        FarisException ex = mappatore.mappaErrore(422, json);
        assertInstanceOf(FeedNonValidoException.class, ex);
    }

    @Test
    @DisplayName("TC_GU_20/TC_GU_21: HTTP 401 con AUTENTICAZIONE_FALLITA mappato in AutenticazioneException")
    void mappaAutenticazioneFallitaDaCodice() {
        String json = "{\"codice\":\"AUTENTICAZIONE_FALLITA\",\"messaggio\":\"Credenziali non valide\",\"timestamp\":\"2026-12-19T10:00:00Z\"}";
        FarisException ex = mappatore.mappaErrore(401, json);
        assertInstanceOf(AutenticazioneException.class, ex);
    }

    @Test
    @DisplayName("TS_SRV_12: HTTP 401 con SESSIONE_SCADUTA mappato in SessioneScadutaException")
    void mappaSessioneScadutaDaCodice() {
        String json = "{\"codice\":\"SESSIONE_SCADUTA\",\"messaggio\":\"Token scaduto\",\"timestamp\":\"2026-12-19T10:00:00Z\"}";
        FarisException ex = mappatore.mappaErrore(401, json);
        assertInstanceOf(SessioneScadutaException.class, ex);
    }

    @Test
    @DisplayName("TS_SRV_05/TS_SRV_12: HTTP 403 con AUTORIZZAZIONE_NEGATA mappato in AutorizzazioneException")
    void mappaAutorizzazioneNegataDaCodice() {
        String json = "{\"codice\":\"AUTORIZZAZIONE_NEGATA\",\"messaggio\":\"Permessi insufficienti\",\"timestamp\":\"2026-12-19T10:00:00Z\"}";
        FarisException ex = mappatore.mappaErrore(403, json);
        assertInstanceOf(AutorizzazioneException.class, ex);
    }

    @Test
    @DisplayName("TS_SYNC_08: HTTP 404 con RISORSA_NON_TROVATA mappato in RisorsaNonTrovataException")
    void mappaRisorsaNonTrovataDaCodice() {
        String json = "{\"codice\":\"RISORSA_NON_TROVATA\",\"messaggio\":\"Sincronizzazione non trovata\",\"timestamp\":\"2026-12-19T10:00:00Z\"}";
        FarisException ex = mappatore.mappaErrore(404, json);
        assertInstanceOf(RisorsaNonTrovataException.class, ex);
    }

    @Test
    @DisplayName("HTTP 405 METODO_NON_SUPPORTATO mappato in ArchivioException")
    void mappaMetodoNonSupportatoInArchivioException() {
        String json = "{\"codice\":\"METODO_NON_SUPPORTATO\",\"messaggio\":\"Metodo HTTP non supportato\",\"timestamp\":\"2026-12-19T10:00:00Z\"}";
        FarisException ex = mappatore.mappaErrore(405, json);
        assertInstanceOf(ArchivioException.class, ex);
    }

    @Test
    @DisplayName("HTTP 415 MEDIA_TYPE_NON_SUPPORTATO mappato in ArchivioException")
    void mappaMediaTypeNonSupportatoInArchivioException() {
        String json = "{\"codice\":\"MEDIA_TYPE_NON_SUPPORTATO\",\"messaggio\":\"Formato del contenuto non supportato\",\"timestamp\":\"2026-12-19T10:00:00Z\"}";
        FarisException ex = mappatore.mappaErrore(415, json);
        assertInstanceOf(ArchivioException.class, ex);
    }

    @Test
    @DisplayName("HTTP 500 ERRORE_INTERNO mappato in ArchivioException")
    void mappaErroreInternoInArchivioException() {
        String json = "{\"codice\":\"ERRORE_INTERNO\",\"messaggio\":\"Errore interno imprevisto\",\"timestamp\":\"2026-12-19T10:00:00Z\"}";
        FarisException ex = mappatore.mappaErrore(500, json);
        assertInstanceOf(ArchivioException.class, ex);
    }

    @Test
    @DisplayName("Preserva il messaggio proveniente da ErroreApiDTO")
    void preservaMessaggioErroreApi() {
        String json = "{\"codice\":\"VALIDAZIONE_FALLITA\",\"messaggio\":\"Nome non valido\",\"timestamp\":\"2026-12-19T10:00:00Z\"}";
        FarisException ex = mappatore.mappaErrore(400, json);
        assertEquals("Nome non valido", ex.getMessage());
    }

    @Test
    @DisplayName("Fallback su HTTP 503 con corpo HTML produce ConnessioneServerException")
    void fallback503ProduceConnessioneServerException() {
        FarisException ex = mappatore.mappaErrore(503, "<html>Service Unavailable</html>");
        assertInstanceOf(ConnessioneServerException.class, ex);
    }

    @Test
    @DisplayName("Fallback su HTTP 422 con corpo malformato produce ValidazioneException")
    void fallback422ProduceValidazioneException() {
        FarisException ex = mappatore.mappaErrore(422, "not-json");
        assertInstanceOf(ValidazioneException.class, ex);
    }

    @Test
    @DisplayName("Fallback su HTTP 500 con corpo null genera messaggio predefinito con status")
    void fallback500ConCorpoNullGeneraMessaggioPredefinito() {
        FarisException ex = mappatore.mappaErrore(500, null);
        assertEquals("Errore nella comunicazione con il Server FARIS (HTTP 500)", ex.getMessage());
    }

}
