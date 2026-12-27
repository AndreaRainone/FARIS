package it.unisa.nc13.faris.server.srv.interfaces;

import it.unisa.nc13.faris.common.dto.ErroreApiDTO;
import it.unisa.nc13.faris.common.exception.*;
import jakarta.validation.ConstraintViolationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.time.Instant;
import java.util.stream.Collectors;

/**
 * Gestore globale delle eccezioni REST per i controller di {@code SRV} e {@code SYNC}
 * ({@code DG_04}, {@code DG_07}).
 *
 * <p>Traduce la gerarchia {@link FarisException} e le eccezioni Spring/JPA in risposte
 * HTTP coerenti con payload {@link ErroreApiDTO}, registrando ogni anomalia sul file di log.</p>
 *
 * @author Andrea Rainone
 * @version 1.0
 * @since 1.0
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger LOG = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(ValidazioneException.class)
    public ResponseEntity<ErroreApiDTO> handleValidazione(ValidazioneException ex){
        LOG.warn("Validazione fallita [{}]: {}", ex.getCodiceErrore(), ex.getMessage());
        return risposta(HttpStatus.BAD_REQUEST, ex.getCodiceErrore(), ex.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public  ResponseEntity<ErroreApiDTO> handleBeanValidation(MethodArgumentNotValidException ex){
        String dettagli = ex.getBindingResult().getFieldErrors().stream()
                .map(err -> err.getField() + ": " + err.getDefaultMessage())
                .collect(Collectors.joining("; "));
        String messaggio = dettagli.isBlank() ? "Dati della richiesta non validi" : dettagli;
        LOG.warn("Payload richiesta non valido: {}", messaggio);
        return risposta(HttpStatus.BAD_REQUEST, ValidazioneException.CODICE, messaggio);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ErroreApiDTO> handleConstraintViolation(ConstraintViolationException ex){
        String dettagli = ex.getConstraintViolations().stream()
                .map(v -> v.getMessage())
                .filter(m -> m != null && !m.isBlank())
                .collect(Collectors.joining("; "));
        String messaggio = dettagli.isBlank() ? "Parametri della richiesta non validi" : dettagli;
        LOG.warn("Violazione vincoli parametri: {}", messaggio);
        return risposta(HttpStatus.BAD_REQUEST, ValidazioneException.CODICE, messaggio);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErroreApiDTO> handleJsonMalformato(HttpMessageNotReadableException ex) {
        LOG.warn("Corpo JSON non leggibile: {}", ex.getMessage());
        return risposta(HttpStatus.BAD_REQUEST, ValidazioneException.CODICE, "Formato della richiesta non valido");
    }

    @ExceptionHandler({
            MissingServletRequestParameterException.class,
            MethodArgumentTypeMismatchException.class
    })
    public ResponseEntity<ErroreApiDTO> handleParametriNonValidi(Exception ex) {
        LOG.warn("Parametri HTTP non validi: {}", ex.getMessage());
        return risposta(HttpStatus.BAD_REQUEST, ValidazioneException.CODICE, "Parametri della richiesta non validi");
    }

    @ExceptionHandler({AutenticazioneException.class, SessioneScadutaException.class})
    public ResponseEntity<ErroreApiDTO> handleNonAutenticato(FarisException ex) {
        LOG.warn("Accesso non autenticato [{}]: {}", ex.getCodiceErrore(), ex.getMessage());
        return risposta(HttpStatus.UNAUTHORIZED, ex.getCodiceErrore(), ex.getMessage());
    }

    @ExceptionHandler(AutorizzazioneException.class)
    public ResponseEntity<ErroreApiDTO> handleAutorizzazione(AutorizzazioneException ex) {
        LOG.warn("Operazione non autorizzata [{}]: {}", ex.getCodiceErrore(), ex.getMessage());
        return risposta(HttpStatus.FORBIDDEN, ex.getCodiceErrore(), ex.getMessage());
    }

    @ExceptionHandler(RisorsaNonTrovataException.class)
    public ResponseEntity<ErroreApiDTO> handleNonTrovata(RisorsaNonTrovataException ex) {
        LOG.warn("Risorsa non trovata [{}]: {}", ex.getCodiceErrore(), ex.getMessage());
        return risposta(HttpStatus.NOT_FOUND, ex.getCodiceErrore(), ex.getMessage());
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ErroreApiDTO> handleEndpointNonTrovato(NoResourceFoundException ex) {
        LOG.warn("Endpoint non trovato: {}", ex.getResourcePath());
        return risposta(HttpStatus.NOT_FOUND, RisorsaNonTrovataException.CODICE, "Risorsa richiesta non trovata");
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ErroreApiDTO> handleMetodoNonSupportato(HttpRequestMethodNotSupportedException ex) {
        LOG.warn("Metodo HTTP non supportato: {}", ex.getMethod());
        return risposta(HttpStatus.METHOD_NOT_ALLOWED, "METODO_NON_SUPPORTATO", "Metodo HTTP non supportato");
    }

    @ExceptionHandler(ConflittoDatiException.class)
    public ResponseEntity<ErroreApiDTO> handleConflitto(ConflittoDatiException ex) {
        LOG.warn("Conflitto dati [{}]: {}", ex.getCodiceErrore(), ex.getMessage());
        return risposta(HttpStatus.CONFLICT, ex.getCodiceErrore(), ex.getMessage());
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErroreApiDTO> handleIntegritaDati(DataIntegrityViolationException ex) {
        LOG.error("Violazione vincolo di integrità sul database", ex);
        return risposta(HttpStatus.CONFLICT, ConflittoDatiException.CODICE, "Operazione in conflitto con dati esistenti");
    }

    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<ErroreApiDTO> handleMediaTypeNonSupportato(HttpMediaTypeNotSupportedException ex) {
        LOG.warn("Content-Type non supportato: {}", ex.getContentType());
        return risposta(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "MEDIA_TYPE_NON_SUPPORTATO", "Formato del contenuto non supportato");
    }

    @ExceptionHandler({TokenNonValidoException.class, FeedNonValidoException.class})
    public ResponseEntity<ErroreApiDTO> handleEntitaNonProcessabile(FarisException ex) {
        LOG.warn("Richiesta non processabile [{}]: {}", ex.getCodiceErrore(), ex.getMessage());
        return risposta(HttpStatus.UNPROCESSABLE_ENTITY, ex.getCodiceErrore(), ex.getMessage());
    }

    @ExceptionHandler(FarisException.class)
    public ResponseEntity<ErroreApiDTO> handleFarisGenerica(FarisException ex) {
        LOG.error("Errore applicativo server [{}]: {}", ex.getCodiceErrore(), ex.getMessage(), ex);
        return risposta(HttpStatus.INTERNAL_SERVER_ERROR, ex.getCodiceErrore(), "Errore interno del server");
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErroreApiDTO> handleImprevista(Exception ex) {
        LOG.error("Errore interno imprevisto sul server FARIS", ex);
        return risposta(HttpStatus.INTERNAL_SERVER_ERROR, "ERRORE_INTERNO", "Si è verificato un errore interno imprevisto");
    }

    private ResponseEntity<ErroreApiDTO> risposta(HttpStatus status, String codice, String messaggio) {
        String testo = (messaggio != null && !messaggio.isBlank()) ? messaggio : status.getReasonPhrase();
        return ResponseEntity.status(status).body(new ErroreApiDTO(codice, testo, Instant.now()));
    }
}
