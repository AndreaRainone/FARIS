package it.unisa.nc13.faris.client.per.application;

import it.unisa.nc13.faris.common.domain.Ruolo;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Test unitari per {@link CredenzialiLocali}: invarianti, oscuramento dell'hash in {@code toString()}
 * e regola di validità offline entro 7 giorni dall'ultimo accesso online
 * ({@code TCS} §2.5 {@code CL-A}/{@code CL-B}, {@code TC_GU_25}, {@code TC_GU_26},
 * {@code TS_AUT_03}, {@code TS_AUT_04}).
 *
 * @author Andrea Rainone
 * @version 1.0
 * @since 1.0
 */
public class CredenzialiLocaliTest {

    private static final Instant ORA = Instant.parse("2026-12-20T10:00:00Z");
    private static final String HASH_ESEMPIO = "$2a$10$hashValidoDiEsempio";

    @Test
    @DisplayName("Rifiuta idUtente nullo")
    void costruttoreRifiutaIdUtenteNullo(){
        assertThrows(NullPointerException.class, () ->
                new CredenzialiLocali(null, "Paolo_Greco", HASH_ESEMPIO, Ruolo.LETTORE, ORA));
    }

    @Test
    @DisplayName("Rifiuta idUtente non positivo")
    void costruttoreRifiutaIdUtenteNonPositivo(){
        assertThrows(IllegalArgumentException.class, () ->
                new CredenzialiLocali(0, "Paolo_Greco", HASH_ESEMPIO, Ruolo.LETTORE, ORA));
    }

    @Test
    @DisplayName("Rifiuta username nullo")
    void costruttoreRifiutaUsernameNullo(){
        assertThrows(IllegalArgumentException.class, () ->
                new CredenzialiLocali(1, null, HASH_ESEMPIO, Ruolo.LETTORE, ORA));
    }

    @Test
    @DisplayName("Rifiuta username composto solo da spazi")
    void costruttoreRifiutaUsernameVuoto(){
        assertThrows(IllegalArgumentException.class, () ->
                new CredenzialiLocali(1, "   ", HASH_ESEMPIO, Ruolo.LETTORE, ORA));
    }

    @Test
    @DisplayName("Rifiuta hashPassword nullo")
    void costruttoreRifiutaHashPasswordNullo(){
        assertThrows(IllegalArgumentException.class, () ->
                new CredenzialiLocali(1, "Paolo_Greco", null, Ruolo.LETTORE, ORA));
    }

    @Test
    @DisplayName("Rifiuta hashPassword vuoto")
    void costruttoreRifiutaHashPasswordVuoto(){
        assertThrows(IllegalArgumentException.class, () ->
                new CredenzialiLocali(1, "Paolo_Greco", "", Ruolo.LETTORE, ORA));
    }

    @Test
    @DisplayName("Rifiuta ruolo nullo")
    void costruttoreRifiutaRuoloNullo() {
        assertThrows(NullPointerException.class, () ->
                new CredenzialiLocali(1, "Paolo_Greco", HASH_ESEMPIO, null, ORA));
    }

    @Test
    @DisplayName("Rifiuta ultimoLoginOnline nullo")
    void costruttoreRifiutaUltimoLoginNullo() {
        assertThrows(NullPointerException.class, () ->
                new CredenzialiLocali(1, "Paolo_Greco", HASH_ESEMPIO, Ruolo.LETTORE, null));
    }

    @Test
    @DisplayName("Normalizza gli spazi esterni dello username")
    void costruttoreNormalizzaUsernameConSpazi() {
        CredenzialiLocali credenziali = new CredenzialiLocali(
                1, "  Paolo_Greco  ", HASH_ESEMPIO, Ruolo.LETTORE, ORA);

        assertEquals("Paolo_Greco", credenziali.username());
    }

    @Test
    @DisplayName("Oscura hashPassword in toString() per prevenire leak nei log")
    void toStringOscuraHashPassword() {
        CredenzialiLocali credenziali = new CredenzialiLocali(
                1, "Paolo_Greco", HASH_ESEMPIO, Ruolo.LETTORE, ORA);

        assertFalse(credenziali.toString().contains(HASH_ESEMPIO));
    }

    @Test
    @DisplayName("TC_GU_26 / TS_AUT_03 (CL-A): accesso offline consentito con ultimo login 2 giorni prima")
    void accessoOfflineConsentitoConUltimoLoginDueGiorniFa() {
        Instant dueGiorniFa = ORA.minus(Duration.ofDays(2));
        CredenzialiLocali credenziali = new CredenzialiLocali(
                1, "Paolo_Greco", HASH_ESEMPIO, Ruolo.LETTORE, dueGiorniFa);

        assertTrue(credenziali.isAccessoOfflineConsentito(ORA));
    }

    @Test
    @DisplayName("Accesso offline consentito un secondo prima della soglia dei 7 giorni")
    void accessoOfflineConsentitoUnSecondoPrimaDiSetteGiorni() {
        Instant limiteInferiore = ORA.minus(Duration.ofDays(7)).plusSeconds(1);
        CredenzialiLocali credenziali = new CredenzialiLocali(
                1, "Paolo_Greco", HASH_ESEMPIO, Ruolo.LETTORE, limiteInferiore);

        assertTrue(credenziali.isAccessoOfflineConsentito(ORA));
    }

    @Test
    @DisplayName("TP UA1: accesso offline negato esattamente alla soglia dei 7 giorni")
    void accessoOfflineNegatoAllaSogliaEsattaDiSetteGiorni() {
        Instant setteGiorniFa = ORA.minus(Duration.ofDays(7));
        CredenzialiLocali credenziali = new CredenzialiLocali(
                1, "Paolo_Greco", HASH_ESEMPIO, Ruolo.LETTORE, setteGiorniFa);

        assertFalse(credenziali.isAccessoOfflineConsentito(ORA));
    }

    @Test
    @DisplayName("TC_GU_25 / TS_AUT_04 (CL-B): accesso offline negato con ultimo login 10 giorni prima")
    void accessoOfflineNegatoConUltimoLoginDieciGiorniFa() {
        Instant dieciGiorniFa = ORA.minus(Duration.ofDays(10));
        CredenzialiLocali credenziali = new CredenzialiLocali(
                1, "Paolo_Greco", HASH_ESEMPIO, Ruolo.LETTORE, dieciGiorniFa);

        assertFalse(credenziali.isAccessoOfflineConsentito(ORA));
    }

    @Test
    @DisplayName("Rifiuta istante di riferimento nullo (fail-fast)")
    void accessoOfflineRifiutaRiferimentoNullo() {
        CredenzialiLocali credenziali = new CredenzialiLocali(
                1, "Paolo_Greco", HASH_ESEMPIO, Ruolo.LETTORE, ORA);

        assertThrows(NullPointerException.class, () -> credenziali.isAccessoOfflineConsentito(null));
    }

    @Test
    @DisplayName("Accesso offline negato se ultimoLoginOnline risulta nel futuro rispetto al riferimento")
    void accessoOfflineNegatoSeUltimoLoginNelFuturo() {
        Instant futuro = ORA.plus(Duration.ofMinutes(5));
        CredenzialiLocali credenziali = new CredenzialiLocali(
                1, "Paolo_Greco", HASH_ESEMPIO, Ruolo.LETTORE, futuro);

        assertFalse(credenziali.isAccessoOfflineConsentito(ORA));
    }

    @Test
    @DisplayName("Overload senza parametri valuta correttamente rispetto all'orologio di sistema")
    void accessoOfflineSenzaParametriUsaIstanteCorrente() {
        Instant unOraFa = Instant.now().minus(Duration.ofHours(1));
        CredenzialiLocali credenziali = new CredenzialiLocali(
                1, "Paolo_Greco", HASH_ESEMPIO, Ruolo.LETTORE, unOraFa);

        assertTrue(credenziali.isAccessoOfflineConsentito());
    }



}
