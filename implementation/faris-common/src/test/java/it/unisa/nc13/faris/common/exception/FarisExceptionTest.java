package it.unisa.nc13.faris.common.exception;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.io.IOException;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;


public class FarisExceptionTest {

    @Test
    void testCodiceErroreFarisException(){
        FarisException ex = new FarisException("CUSTOM", "Messaggio");
        assertEquals("CUSTOM", ex.getCodiceErrore());
    }

    @Test
    void testMessaggioErroreFarisException(){
        FarisException ex = new FarisException("CUSTOM", "Messaggio da conservare");
        assertEquals("Messaggio da conservare", ex.getMessage());
    }

    @Test
    void testCausaFarisException(){
        Throwable causa = new IllegalStateException("root");
        FarisException ex = new FarisException("CUSTOM", "Messaggio", causa);
        assertSame(causa, ex.getCause());
    }

    @Test
    void llmExceptionCodiceTimeoutTest(){
        LLMException ex = new LLMException("Timeout 30s", true, "Testo parziale...", null);
        assertEquals(LLMException.CODICE_TIMEOUT, ex.getCodiceErrore());
    }

    @Test
    void llmExceptionFlagTimeoutTrueTest(){
        LLMException ex = new LLMException("Timeout 30s", true, "Testo parziale...", null);
        assertTrue(ex.isTimeout());
    }

    @Test
    void llmExceptionConservaTestoTest(){
        LLMException ex = new LLMException("Timeout 30s", true, "Testo parziale..", null);
        assertEquals("Testo parziale..", ex.getTestoParziale());
    }

    @Test
    void llmExceptionGenericaCodiceErrore(){
        LLMException ex = new LLMException("Ollama offline", new RuntimeException("down"));
        assertEquals(LLMException.CODICE_ERRORE, ex.getCodiceErrore());
    }

    @Test
    void llmExceptionGenericaFlagTimeout(){
        LLMException ex = new LLMException("Ollama offline", new RuntimeException("down"));
        assertFalse(ex.isTimeout());
    }

    @Test
    void llmExceptionGenericaTestoParzialeNull(){
        LLMException ex = new LLMException("Ollama offline", new RuntimeException("down"));
        assertNull(ex.getTestoParziale());
    }

    @Test
    void llmExceptionGenericaConservaCausa(){
        RuntimeException causa = new RuntimeException("down");
        LLMException ex = new LLMException("Ollama offline", causa);
        assertSame(causa, ex.getCause());
    }

    static Stream<Arguments> eccezioneECodiciAttesi(){
        IOException io = new IOException("Connessione rifiutata");
        return Stream.of(
                Arguments.of(new OfflineModeException("Offline"), OfflineModeException.CODICE),
                Arguments.of(new AutenticazioneException("Credenziali errate"), AutenticazioneException.CODICE),
                Arguments.of(new SessioneScadutaException("Sessione scaduta"), SessioneScadutaException.CODICE),
                Arguments.of(new AutorizzazioneException("Solo esperti"), AutorizzazioneException.CODICE),
                Arguments.of(new TokenNonValidoException("Token già usato"), TokenNonValidoException.CODICE),
                Arguments.of(new ConflittoDatiException("Username già in uso"), ConflittoDatiException.CODICE),
                Arguments.of(new RisorsaNonTrovataException("Non trovata"), RisorsaNonTrovataException.CODICE),
                Arguments.of(new ValidazioneException("Campo mancante"), ValidazioneException.CODICE),
                Arguments.of(new FeedNonValidoException("URL non valido"), FeedNonValidoException.CODICE),
                Arguments.of(new FeedNonValidoException("Errore ROME"), FeedNonValidoException.CODICE),
                Arguments.of(new ConnessioneServerException("Server offline", io), ConnessioneServerException.CODICE),
                Arguments.of(new ArchivioException("Errore SQLite"), ArchivioException.CODICE)
        );
    }

    @ParameterizedTest
    @MethodSource("eccezioneECodiciAttesi")
    void sottoclassiEspongonoErroreAtteso(FarisException eccezione, String codiceAtteso){
        assertEquals(codiceAtteso, eccezione.getCodiceErrore());
    }

    @Test
    void feedNonValidoExceptionCausaTest(){
        IOException io = new IOException("Errore ROME");
        FeedNonValidoException ex = new FeedNonValidoException("Feed invalido", io);
        assertSame(io, ex.getCause());
    }

    @Test
    void connessioneServerExceptionCausaTest(){
        IOException io = new IOException("Connessione rifiutata");
        ConnessioneServerException ex = new ConnessioneServerException("Server offline", io);
        assertSame(io, ex.getCause());
    }

    @Test
    void archivioExceptionCausaTest(){
        IOException io = new IOException("Errore di SQLite");
        ArchivioException ex = new ArchivioException("Errore archivio", io);
        assertSame(io, ex.getCause());
    }

}
