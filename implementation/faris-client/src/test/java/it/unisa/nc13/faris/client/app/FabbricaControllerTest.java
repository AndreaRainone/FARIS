package it.unisa.nc13.faris.client.app;

import it.unisa.nc13.faris.client.navigazione.Destinazione;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class FabbricaControllerTest {

    private FabbricaController fabbrica;

    @BeforeEach
    void setUp(){
        fabbrica = new FabbricaController();
    }

    @Test
    void creaNuoveIstanteDaSupplierRegistrato(){
        fabbrica.registra(ControllerConDipendenza.class, () -> new ControllerConDipendenza("ok"));

        assertTrue(fabbrica.isRegistrato(ControllerConDipendenza.class));
        Object prima = fabbrica.crea(ControllerConDipendenza.class, new Destinazione.Login());
        Object seconda = fabbrica.crea(ControllerConDipendenza.class, new Destinazione.Login());

        assertInstanceOf(ControllerConDipendenza.class, prima);
        assertEquals("ok", ((ControllerConDipendenza) prima).valore());
        assertNotSame(prima, seconda);
    }

    @Test
    void iniettaDestinazioneTipizzataNelController(){
        fabbrica.registra(ControllerDettaglio.class, Destinazione.DettaglioNotizia.class, d -> new ControllerDettaglio(d.idNotizia()));

        Object istanza = fabbrica.crea(ControllerDettaglio.class, new Destinazione.DettaglioNotizia(42));
        assertInstanceOf(ControllerDettaglio.class, istanza);
        assertEquals(42, ((ControllerDettaglio) istanza).idNotizia());
    }

    @Test
    void rifiutaDestinazioneIncompatibileONull(){
        fabbrica.registra(ControllerDettaglio.class, Destinazione.DettaglioNotizia.class, d -> new ControllerDettaglio(d.idNotizia()));
        assertThrows(IllegalArgumentException.class, () -> fabbrica.crea(ControllerDettaglio.class, new Destinazione.Bacheca()));
        assertThrows(IllegalArgumentException.class, () -> fabbrica.crea(ControllerDettaglio.class, null));
    }

    @Test
    void fallbackSuCostruttorePubblicoSenzaArgomenti(){
        Object istanza = fabbrica.crea(ControllerDefault.class, new Destinazione.Bacheca());
        assertInstanceOf(ControllerDefault.class, istanza);
    }

    @Test
    void lanciaEccezioneSeNonRegistratoESenzaContruttoreDefault(){
        assertThrows(IllegalStateException.class, () -> fabbrica.crea(ControllerConDipendenza.class, new Destinazione.Login()));
    }

    @Test
    void rifiutaRegistrazioniNull(){
        assertThrows(NullPointerException.class, () -> fabbrica.registra(null, Object::new));
        assertThrows(NullPointerException.class, () -> fabbrica.registra(Object.class, null));
        assertThrows(NullPointerException.class, () -> fabbrica.registra(ControllerDettaglio.class, null, d -> new ControllerDettaglio(1)));
    }

    public static class ControllerDefault{
        public ControllerDefault(){}
    }

    public record ControllerConDipendenza(String valore){}

    public record ControllerDettaglio(int idNotizia){}
}
