package it.unisa.nc13.faris.client.per.storage;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import it.unisa.nc13.faris.common.dto.ErroreApiDTO;
import it.unisa.nc13.faris.common.exception.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Objects;

/**
 * Converte le risposte HTTP di errore del Server FARIS nelle corrispondenti
 * eccezioni di dominio {@link FarisException} ({@code DG_04}, {@code DG_07}).
 *
 * <p>La mappatura privilegia il codice applicativo presente nel payload
 * {@link ErroreApiDTO} generato da {@code GlobalExceptionHandler} e ricade
 * sullo status HTTP qualora il corpo sia assente o non interpretabile.</p>
 *
 * @author Andrea Rainone
 * @version 1.0
 * @since 1.0
 */
public final class MappatoreErroriHttp {

    private static final Logger LOG = LoggerFactory.getLogger(MappatoreErroriHttp.class);

    private final ObjectMapper objectMapper;

    /**
     * Crea un nuovo mappatore di errori HTTP.
     *
     * @param objectMapper mapper Jackson configurato per i tipi {@code java.time}
     * @throws NullPointerException se {@code objectMapper} è {@code null}
     */
    public MappatoreErroriHttp(ObjectMapper objectMapper){
        this.objectMapper = Objects.requireNonNull(objectMapper, "objectMapper non può essere null");
    }

    /**
     * Traduce uno status HTTP non di successo ({@code >= 400}) e il relativo corpo
     * nella corrispondente eccezione di dominio.
     *
     * @param statusCode codice di stato HTTP ricevuto dal server
     * @param body       corpo testuale della risposta (può essere {@code null} o vuoto)
     * @return l'eccezione {@link FarisException} corrispondente all'errore
     */
    public FarisException mappaErrore(int statusCode, String body){
        ErroreApiDTO erroreApi = deserializzaErrore(body);
        String messaggio = estraiMessaggio(statusCode, erroreApi);

        if(erroreApi != null && erroreApi.codice() != null && !erroreApi.codice().isBlank()){
            FarisException daCodice = mappaPerCodice(erroreApi.codice().trim(),messaggio);
            if(daCodice != null){
                return daCodice;
            }
        }
        return mappaPerStatus(statusCode, messaggio);
    }

    private ErroreApiDTO deserializzaErrore(String body){
        if(body == null || body.isBlank()){
            return null;
        }
        try{
            return objectMapper.readValue(body, ErroreApiDTO.class);
        }catch (JsonProcessingException ex){
            LOG.debug("Corpo errore HTTP non deserializzabile come ErroreApiDTO: {}", ex.getOriginalMessage());
            return null;
        }
    }

    private String estraiMessaggio(int statusCode, ErroreApiDTO erroreApi){
        if(erroreApi != null && erroreApi.messaggio() != null && !erroreApi.messaggio().isBlank()){
            return erroreApi.messaggio().trim();
        }
        return "Errore nella comunicazione con il Server FARIS (HTTP " + statusCode + ")";
    }

    private FarisException mappaPerCodice(String codice, String messaggio){
        return switch (codice) {
            case ValidazioneException.CODICE -> new ValidazioneException(messaggio);
            case AutenticazioneException.CODICE -> new AutenticazioneException(messaggio);
            case SessioneScadutaException.CODICE -> new SessioneScadutaException(messaggio);
            case AutorizzazioneException.CODICE -> new AutorizzazioneException(messaggio);
            case RisorsaNonTrovataException.CODICE -> new RisorsaNonTrovataException(messaggio);
            case ConflittoDatiException.CODICE -> new ConflittoDatiException(messaggio);
            case TokenNonValidoException.CODICE -> new TokenNonValidoException(messaggio);
            case FeedNonValidoException.CODICE -> new FeedNonValidoException(messaggio);
            case ConnessioneServerException.CODICE -> new ConnessioneServerException(messaggio, null);
            case ArchivioException.CODICE -> new ArchivioException(messaggio);
            default -> null;
        };
    }

    private FarisException mappaPerStatus(int statusCode, String messaggio){
        return switch (statusCode){
            case 400, 422 -> new ValidazioneException(messaggio);
            case 401 -> new AutenticazioneException(messaggio);
            case 403 -> new AutorizzazioneException(messaggio);
            case 404 -> new RisorsaNonTrovataException(messaggio);
            case 409 -> new ConflittoDatiException(messaggio);
            case 502, 503, 504 -> new ConnessioneServerException(messaggio, null);
            default -> new ArchivioException(messaggio);
        };
    }
}
