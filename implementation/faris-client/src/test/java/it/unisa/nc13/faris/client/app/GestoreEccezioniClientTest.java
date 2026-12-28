package it.unisa.nc13.faris.client.app;

import it.unisa.nc13.faris.client.navigazione.Dialoghi;
import it.unisa.nc13.faris.common.exception.SessioneScadutaException;
import it.unisa.nc13.faris.common.exception.ValidazioneException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.awt.*;
import java.util.concurrent.CompletionException;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class GestoreEccezioniClientTest {

    @Mock
    private Dialoghi dialoghi;

    @Mock
    private Runnable onSessioneScaduta;

    private GestoreEccezioniClient gestore;

    @BeforeEach
    void setUp(){
        gestore = new GestoreEccezioniClient(dialoghi, onSessioneScaduta, Runnable::run);
    }

    @Test
    void gestisci_eccezioneDominio_mostraErroreSenzaRedirect(){
        ValidazioneException errore = new ValidazioneException("Email non valida");

        gestore.gestisci(errore);

        verify(dialoghi).mostraErrore(errore);
        verifyNoInteractions(onSessioneScaduta);
    }

    @Test
    void gestisci_sessioneScaduta_esegueRedirectPrimaDelDialogo(){
        SessioneScadutaException errore = new SessioneScadutaException("Sessione scaduta");

        gestore.gestisci(errore);

        InOrder ordine = inOrder(onSessioneScaduta, dialoghi);
        ordine.verify(onSessioneScaduta).run();
        ordine.verify(dialoghi).mostraErrore(errore);
    }

    @Test
    void gestisci_completionException_estraeCausaReale() {
        SessioneScadutaException causa = new SessioneScadutaException("Token scaduto");
        CompletionException wrapper = new CompletionException(causa);

        gestore.gestisci(wrapper);

        verify(onSessioneScaduta).run();
        verify(dialoghi).mostraErrore(causa);
    }

    @Test
    void gestisci_eccezioneNulla_mostraErroreGenerico() {
        gestore.gestisci(null);

        verify(dialoghi).mostraErrore(anyString(), anyString());
        verifyNoInteractions(onSessioneScaduta);
    }

    @Test
    void uncaughtException_delegaAlDialogo() {
        IllegalStateException errore = new IllegalStateException("Stato incoerente");

        gestore.uncaughtException(Thread.currentThread(), errore);

        verify(dialoghi).mostraErrore(errore);
        verifyNoInteractions(onSessioneScaduta);
    }

    @Test
    void gestisci_erroreDuranteNotificaUi_nonPropagaEccezione() {
        doThrow(new RuntimeException("Errore grafico")).when(dialoghi).mostraErrore(any(Throwable.class));

        assertDoesNotThrow(() -> gestore.gestisci(new RuntimeException("Errore applicativo")));
    }
}
