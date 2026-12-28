package it.unisa.nc13.faris.server.srv.interfaces;

import it.unisa.nc13.faris.common.exception.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.*;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

public class GlobalExceptionHandlerTest {

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new DummyController())
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void validazioneException_restituisce400() throws Exception {
        mockMvc.perform(get("/test/validazione"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codice").value(ValidazioneException.CODICE))
                .andExpect(jsonPath("$.messaggio").value("Campo non valido"))
                .andExpect(jsonPath("$.timestamp").exists());
    }

    @Test
    void beanValidation_restituisce400ConDettaglioCampo() throws Exception {
        mockMvc.perform(post("/test/bean-validation")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codice").value(ValidazioneException.CODICE))
                .andExpect(jsonPath("$.messaggio", containsString("nome")))
                .andExpect(jsonPath("$.timestamp").exists());
    }

    @Test
    void jsonMalformato_restituisce400() throws Exception {
        mockMvc.perform(post("/test/bean-validation")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("\"json-rotto\""))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codice").value(ValidazioneException.CODICE));
    }

    @Test
    void parametroMancanteOTipoErrato_restituisce400() throws Exception {
        mockMvc.perform(get("/test/param"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codice").value(ValidazioneException.CODICE));

        mockMvc.perform(get("/test/tipo/non-un-numero"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codice").value(ValidazioneException.CODICE));
    }

    @Test
    void autenticazioneESessione_restituiscono401() throws Exception {
        mockMvc.perform(get("/test/autenticazione"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.codice").value(AutenticazioneException.CODICE));

        mockMvc.perform(get("/test/sessione"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.codice").value(SessioneScadutaException.CODICE));
    }

    @Test
    void autorizzazione_restituisce403() throws Exception {
        mockMvc.perform(get("/test/autorizzazione"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.codice").value(AutorizzazioneException.CODICE));
    }

    @Test
    void risorsaNonTrovata_restituisce404() throws Exception {
        mockMvc.perform(get("/test/non-trovata"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.codice").value(RisorsaNonTrovataException.CODICE));
    }

    @Test
    void metodoNonSupportato_restituisce405() throws Exception {
        mockMvc.perform(post("/test/validazione"))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(jsonPath("$.codice").value("METODO_NON_SUPPORTATO"));
    }

    @Test
    void conflittoDatiEIntegritaJpa_restituiscono409SenzaDettagliSql() throws Exception {
        mockMvc.perform(get("/test/conflitto"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.codice").value(ConflittoDatiException.CODICE));

        mockMvc.perform(get("/test/integrita"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.codice").value(ConflittoDatiException.CODICE))
                .andExpect(jsonPath("$.messaggio", not(containsString("uk_email"))));
    }

    @Test
    void mediaTypeNonSupportato_restituisce415() throws Exception {
        mockMvc.perform(post("/test/bean-validation")
                        .contentType(MediaType.TEXT_PLAIN)
                        .content("testo"))
                .andExpect(status().isUnsupportedMediaType())
                .andExpect(jsonPath("$.codice").value("MEDIA_TYPE_NON_SUPPORTATO"));
    }

    @Test
    void tokenEFeedNonValidi_restituiscono422() throws Exception {
        mockMvc.perform(get("/test/token"))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.codice").value(TokenNonValidoException.CODICE));

        mockMvc.perform(get("/test/feed"))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.codice").value(FeedNonValidoException.CODICE));
    }

    @Test
    void eccezioneImprevista_restituisce500SenzaEsporreDettagliInterni() throws Exception {
        mockMvc.perform(get("/test/imprevisto"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.codice").value("ERRORE_INTERNO"))
                .andExpect(jsonPath("$.messaggio", not(containsString("segreto-interno"))));
    }

    @RestController
    @RequestMapping("/test")
    static class DummyController {

        @GetMapping("/validazione")
        void validazione() {
            throw new ValidazioneException("Campo non valido");
        }

        @PostMapping(value = "/bean-validation", consumes = MediaType.APPLICATION_JSON_VALUE)
        void beanValidation(@Valid @RequestBody PayloadTest payload) {
            // Nessuna azione: usato solo per testare @Valid e Jackson
        }

        @GetMapping("/param")
        void param(@RequestParam("filtro") String filtro) {
            // Nessuna azione
        }

        @GetMapping("/tipo/{id}")
        void tipo(@PathVariable("id") Long id) {
            // Nessuna azione
        }

        @GetMapping("/autenticazione")
        void autenticazione() {
            throw new AutenticazioneException("Credenziali errate");
        }

        @GetMapping("/sessione")
        void sessione() {
            throw new SessioneScadutaException("Sessione scaduta");
        }

        @GetMapping("/autorizzazione")
        void autorizzazione() {
            throw new AutorizzazioneException("Accesso negato");
        }

        @GetMapping("/non-trovata")
        void nonTrovata() {
            throw new RisorsaNonTrovataException("Notizia non trovata");
        }

        @GetMapping("/conflitto")
        void conflitto() {
            throw new ConflittoDatiException("Email già registrata");
        }

        @GetMapping("/integrita")
        void integrita() {
            throw new DataIntegrityViolationException("Duplicate entry for key 'uk_email'");
        }

        @GetMapping("/token")
        void token() {
            throw new TokenNonValidoException("Token non valido");
        }

        @GetMapping("/feed")
        void feed() {
            throw new FeedNonValidoException("RSS non valido");
        }

        @GetMapping("/imprevisto")
        void imprevisto() {
            throw new RuntimeException("dettaglio segreto-interno");
        }
    }

    record PayloadTest(@NotBlank(message = "obbligatorio") String nome) {
    }

}
