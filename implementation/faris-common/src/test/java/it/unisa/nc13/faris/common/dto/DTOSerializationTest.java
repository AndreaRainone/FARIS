package it.unisa.nc13.faris.common.dto;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import it.unisa.nc13.faris.common.domain.Ruolo;
import it.unisa.nc13.faris.common.domain.StatoSincronizzazione;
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
import it.unisa.nc13.faris.common.dto.chat.MessaggioChatDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class DTOSerializationTest {

    private ObjectMapper mapper;

    @BeforeEach
    void setup(){
        mapper = new ObjectMapper()
                .registerModule(new JavaTimeModule())
                .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
    }

    static Stream<Object> dto(){
        InteresseDTO radice = new InteresseDTO("SPORT", "Sport", null);
        InteresseDTO foglia = new InteresseDTO("SERIE_A", "Serie A", "SPORT");
        NotaEspertoDTO nota = new NotaEspertoDTO(10, "Approfondimento tecnico", LocalDateTime.of(2026, 12, 17, 19, 15), 2, "Alessio", 100);
        NotiziaDTO notizia = new NotiziaDTO(100, 1, "ANSA", "SERIE_A", "https://ansa.it/sport/100", "Risultati giornata", "Sommario articolo", LocalDateTime.of(2026, 12, 17, 18, 30), "https://ansa.it/img/100.jpg", List.of(nota));
        SorgenteFeedDTO sorgente = new SorgenteFeedDTO(1, "https://ansa.it/rss.xml", "ANSA", LocalDateTime.of(2026, 12, 17, 18, 0), true);
        UtenteDTO profilo = new UtenteDTO(1, "sabryterm", "Sabrina", "Terminiello", LocalDate.of(2004,6,16), "Italia", Ruolo.LETTORE, Set.of("ANIME", "SPORT"));

        return Stream.of(
                new ErroreApiDTO("SESSIONE_SCADUTA", "Sessione scaduta", Instant.parse("2026-12-17T20:00:00Z")),
                new LoginRequest("andrea", "PasswordSegretissima"),
                new SessioneDTO("tok-abc-123", 1, "andrea", Ruolo.LETTORE, Instant.parse("2026-12-17T20:00:00Z")),
                new RegistrazioneRequest("andrea", "Pass123!", "Andrea", "Rainone", LocalDate.of(1996, 10, 11), "Italia", null, Set.of("SPORT", "SERIE_A")),
                new RegistrazioneRequest("nico", "PasswordAhah!", "Nicoletta" , "Carbone",LocalDate.of(1994, 11, 22), "Italia", "GPD-001", Set.of("LEGGE")),
                new UtenteDTO(1, "nico", "Nicoletta", "Carbone", LocalDate.of(1994, 11, 22), "Italia", Ruolo.ESPERTO, Set.of("ATTUALITA")),
                new ModificaProfiloRequest("Andrea", "Rainone", LocalDate.of(1996, 10, 11), "Italia", null, null),
                new AbilitaEspertoRequest("ILM-001"),
                sorgente,
                new NuovaSorgenteRequest("https://ilpost.it/feed/", "Il Post"),
                new StatoSincronizzazioneDTO(1, StatoSincronizzazione.IN_CORSO, 0, null),
                new StatoSincronizzazioneDTO(2, StatoSincronizzazione.FALLITA, 3, "Timeout RSS"),
                radice,
                foglia,
                nota,
                new NotaRequest("Nuovo commento"),
                notizia,
                new LocaleDTO(profilo, List.of(radice, foglia), List.of(sorgente), List.of(notizia), List.of(nota)),
                new MessaggioChatDTO(MessaggioChatDTO.Mittente.UTENTE, "Riassumi l'aritocolo", LocalDateTime.of(2026, 12, 17, 19, 30)),
                new MessaggioChatDTO(MessaggioChatDTO.Mittente.ASSISTENTE, "Ecco i punti chiave", LocalDateTime.of(2026,12, 12, 19, 31))

        );

    }

    @ParameterizedTest
    @MethodSource("dto")
    void dtoSupportaRoundTripJson(Object originale) throws Exception{
        String json = mapper.writeValueAsString(originale);
        Object deserializzato = mapper.readValue(json, originale.getClass());
        assertEquals(originale, deserializzato);
    }

    @Test
    void messaggioChatRifiutaCampiNull(){
        LocalDateTime now = LocalDateTime.of(2026, 12, 17, 19, 30);
        assertThrows(NullPointerException.class, () -> new MessaggioChatDTO(null, "testo", now));
        assertThrows(NullPointerException.class, () -> new MessaggioChatDTO(MessaggioChatDTO.Mittente.UTENTE, null, now));
        assertThrows(NullPointerException.class, () -> new MessaggioChatDTO(MessaggioChatDTO.Mittente.UTENTE, "testo", null));
    }

}
