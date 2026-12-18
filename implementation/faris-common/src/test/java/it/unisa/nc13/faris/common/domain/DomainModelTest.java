package it.unisa.nc13.faris.common.domain;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.UnsupportedTemporalTypeException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

public class DomainModelTest {

    // ======= RUOLO E STATO DI SINCRONIZZAZIONE =======

    @ParameterizedTest
    @CsvSource({
            "true, ESPERTO",
            "false, LETTORE"
    })
    void ruoloFromBoolean(boolean esperto, Ruolo atteso){
        assertEquals(atteso, Ruolo.fromBoolean(esperto));
    }

    @ParameterizedTest
    @CsvSource({
            "ESPERTO, true",
            "LETTORE, false"
    })
    void ruoloToBoolean(Ruolo ruolo, boolean atteso){
        assertEquals(atteso, ruolo.toBoolean());
    }

    @Test
    void statoSincronizzazionePrevisti(){

        assertArrayEquals(new StatoSincronizzazione[]{
                StatoSincronizzazione.IN_CORSO,
                StatoSincronizzazione.COMPLETATA,
                StatoSincronizzazione.FALLITA
        },
                StatoSincronizzazione.values()
        );
    }

    // ==================== INTERESSE ===========================

    @Test
    void interesseParentNullRisultatoRadice(){
        Interesse interesse = new Interesse("SPORT", "Sport", null);
        assertTrue(interesse.isRadice());
    }

    @Test
    void interesseParentBlankRisultatoRadice(){
        Interesse interesse = new Interesse("TECH", "Tecnologia", " ");
        assertTrue(interesse.isRadice());
    }

    @Test
    void interesseConValoreParentRisultatoRadice(){
        Interesse interesse = new Interesse("SERIE_A", "Serie A", "SPORT");
        assertFalse(interesse.isRadice());
    }

    @ParameterizedTest
    @CsvSource({
            "ALTRO, true",
            "altro, true",
            "SPORT, false"
    })
    void interesseIsAltroValoreAtteso(String tag, boolean atteso){
        Interesse interesse = new Interesse(tag, "Nome", null);
        assertEquals(atteso, interesse.isAltro());
    }

    @Test
    void interesseEqualsSuTag(){
        Interesse i1 = new Interesse("SPORT", "Sport", null);
        Interesse i2 = new Interesse("SPORT", "Altro nome", "ROOT");
        assertEquals(i1, i2);
    }

    @Test
    void interesseConTagDiverso(){
        Interesse i1 = new Interesse("SPORT", "Sport", null);
        Interesse i2 = new Interesse("CULTURA", "Cultura", null);
        assertNotEquals(i1, i2);
    }

    @Test
    void interesseHashEdEqualsCoerenti(){
        Interesse i1 = new Interesse("SPORT", "Sport", null);
        Interesse i2 = new Interesse("SPORT", "Altro nome", null);
        assertEquals(i1.hashCode(), i2.hashCode());
    }

    // ==================== UTENTE ===========================

    @Test
    void utenteEspertoRestituisceValoreAtteso(){
        Utente esperto = new Utente(1, "nico", "Nicoletta", "Carbone", LocalDate.of(1994, 11, 22), "Italia", Ruolo.ESPERTO);
        assertTrue(esperto.isEsperto());
    }

    @Test
    void utenteLettoreRestituisceValoreAtteso(){
        Utente lettore = new Utente(2, "sabryterm", "Sabrina", "Terminiello", LocalDate.of(2004, 6, 16), "Italia", Ruolo.LETTORE);
        assertFalse(lettore.isEsperto());
    }

    @Test
    void utenteTagInteressiNullRestituisceSetVuoto(){
        Utente utente = new Utente();
        utente.setTagInteressi(null);
        assertEquals(Set.of(), utente.getTagInteressi());
    }

    @Test
    void utenteSetIDSorgenteSeguiteNullRestituisceSetVuoto(){
        Utente utente = new Utente();
        utente.setIdSorgentiSeguite(null);
        assertEquals(Set.of(), utente.getIdSorgentiSeguite());
    }

    @Test
    void utenteSetTagInteressiCopia(){
        Utente utente = new Utente();
        Set<String> esterni = new HashSet<>(Set.of("SPORT"));
        utente.setTagInteressi(esterni);
        esterni.add("CULTURA");
        assertEquals(Set.of("SPORT"), utente.getTagInteressi());
    }

    @Test
    void utenteSetIDSorgentiSeguiteCopia(){
        Utente utente = new Utente();
        Set<Integer> esterne = new HashSet<>(Set.of(10));
        utente.setIdSorgentiSeguite(esterne);
        esterne.add(20);
        assertEquals(Set.of(10), utente.getIdSorgentiSeguite());
    }

    @Test
    void utenteEqualsSuID(){
        Utente u1 = new Utente(1, "marios", "Mario", "Rossi", LocalDate.of(1990, 1, 1), "Italia", Ruolo.LETTORE);
        Utente u2 = new Utente();
        u2.setIdUtente(1);
        assertEquals(u1, u2);
    }

    @Test
    void utenteHashEdEqualsCoerenti(){
        Utente u1 = new Utente();
        u1.setIdUtente(1);
        Utente u2 = new Utente();
        u2.setIdUtente(1);
        assertEquals(u1.hashCode(), u2.hashCode());
    }

    // ==================== TOKEN ===========================

    @Test
    void tokenNonAssociatoRisultatoAtteso(){
        Token token = new Token("INF-001", null);
        assertFalse(token.isUtilizzato());
    }

    @Test
    void tokenAssociatoRisultatoAtteso(){
        Token token = new Token("INF-002", 5);
        assertTrue(token.isUtilizzato());
    }

    @Test
    void equalsTokenSuCodice(){
        Token t1 = new Token("INF-001", null);
        Token t2 = new Token("INF-001", 5);
        assertEquals(t1, t2);
    }

    // ==================== SORGENTE FEED ===========================

    @Test
    void equalSorgenteSuID(){
        SorgenteFeed s1 = new SorgenteFeed(1, "https://ansa.it/rss.xml", "ANSA", LocalDateTime.of(2026, 12, 17, 10, 30), true);
        SorgenteFeed s2 = new SorgenteFeed();
        s2.setIdSorgente(1);
        assertEquals(s1, s2);
    }

    // ==================== NOTIZIA ===========================

    @Test
    void notiziaConNoteNullProduceListaVuota(){
        Notizia notizia = new Notizia();
        notizia.setNote(null);
        assertEquals(List.of(), notizia.getNote());
    }

    @Test
    void notiziaConNoteEsegueCopia(){
        Notizia notizia = new Notizia();
        NotaEsperto nota = new NotaEsperto(1, "Approfondimento", LocalDateTime.of(2026, 12, 17, 9, 0), 7, 100);
        List<NotaEsperto> listaEsterne = new ArrayList<>(List.of(nota));
        notizia.setNote(listaEsterne);
        listaEsterne.clear();
        assertEquals(1, notizia.getNote().size());
    }

    @Test
    void notiziaEqualsSuID(){
        Notizia notizia1 = new Notizia(1, "SPORT", 100, "https://ansa.it/news/1", "Titolo", null, null, null);
        Notizia notizia2 = new Notizia();
        notizia2.setIdNotizia(100);
        assertEquals(notizia1, notizia2);
    }

    // ==================== NOTA ESPERTO ===========================
    @Test
    void notaEspertoEqualsID(){
        NotaEsperto ne1 = new NotaEsperto(50, "Testo nota", LocalDateTime.of(2026, 12, 17, 11, 0), 2, 100);
        NotaEsperto ne2 = new NotaEsperto();
        ne2.setIdNota(50);
        assertEquals(ne1, ne2);
    }

}
