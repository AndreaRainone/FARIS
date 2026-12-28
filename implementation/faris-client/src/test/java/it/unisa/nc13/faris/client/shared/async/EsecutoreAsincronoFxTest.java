package it.unisa.nc13.faris.client.shared.async;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

public class EsecutoreAsincronoFxTest {

    private List<Throwable> erroriGlobali;
    private EsecutoreAsincronoFx esecutore;

    @BeforeEach
    void setUp(){
        erroriGlobali = new CopyOnWriteArrayList<>();
        esecutore = new EsecutoreAsincronoFx(Executors.newSingleThreadExecutor(), Executors.newSingleThreadScheduledExecutor(), Runnable::run, erroriGlobali::add);
    }

    @AfterEach
    void tearDown(){
        esecutore.arresta();
    }

    @Test
    void esegui_conSuccesso_invocaCallbackSuUi() throws InterruptedException{
        CountDownLatch latch = new CountDownLatch(1);
        AtomicReference<String> risultato = new AtomicReference<>();

        esecutore.esegui(
                () -> "risultato-ok",
                val -> {
                    risultato.set(val);
                    latch.countDown();
                }
        );

        assertTrue(latch.await(2, TimeUnit.SECONDS));
        assertEquals("risultato-ok", risultato.get());
        assertTrue(erroriGlobali.isEmpty());
    }

    @Test
    void esegui_conErroreECallbackLocale_invocaOnErroreNonGlobale() throws InterruptedException {
        CountDownLatch latch = new CountDownLatch(1);
        AtomicReference<Throwable> erroreLocale = new AtomicReference<>();

        esecutore.esegui(
                () -> {
                    throw new IllegalStateException("errore locale");
                },
                val -> fail("onSuccesso non doveva essere invocato"),
                err -> {
                    erroreLocale.set(err);
                    latch.countDown();
                }
        );

        assertTrue(latch.await(2, TimeUnit.SECONDS));
        assertInstanceOf(IllegalStateException.class, erroreLocale.get());
        assertTrue(erroriGlobali.isEmpty());
    }

    @Test
    void esegui_conErroreSenzaCallbackLocale_delegaAlGestoreGlobale() throws InterruptedException {
        CountDownLatch latch = new CountDownLatch(1);
        EsecutoreAsincronoFx esecutoreConLatch = new EsecutoreAsincronoFx(
                Executors.newSingleThreadExecutor(),
                Executors.newSingleThreadScheduledExecutor(),
                Runnable::run,
                err -> {
                    erroriGlobali.add(err);
                    latch.countDown();
                }
        );
        try {
            esecutoreConLatch.esegui(
                    () -> {
                        throw new RuntimeException("errore globale");
                    },
                    val -> fail("onSuccesso non doveva essere invocato")
            );

            assertTrue(latch.await(2, TimeUnit.SECONDS));
            assertEquals(1, erroriGlobali.size());
            assertEquals("errore globale", erroriGlobali.get(0).getMessage());
        } finally {
            esecutoreConLatch.arresta();
        }
    }

    @Test
    void eseguiAzione_conSuccesso_invocaOnSuccesso() throws InterruptedException {
        CountDownLatch latch = new CountDownLatch(1);
        AtomicBoolean eseguita = new AtomicBoolean(false);

        esecutore.eseguiAzione(
                () -> eseguita.set(true),
                latch::countDown
        );

        assertTrue(latch.await(2, TimeUnit.SECONDS));
        assertTrue(eseguita.get());
        assertTrue(erroriGlobali.isEmpty());
    }

    @Test
    void esegui_annullataPrimaDelCompletamento_nonInvocaOnSuccesso() throws InterruptedException {
        CountDownLatch iniziata = new CountDownLatch(1);
        CountDownLatch sblocca = new CountDownLatch(1);
        AtomicBoolean successoInvocato = new AtomicBoolean(false);

        AttivitaCancellabile attivita = esecutore.esegui(
                () -> {
                    iniziata.countDown();
                    try {
                        sblocca.await(2, TimeUnit.SECONDS);
                    } catch (InterruptedException ex) {
                        Thread.currentThread().interrupt();
                    }
                    return "tardivo";
                },
                val -> successoInvocato.set(true)
        );

        assertTrue(iniziata.await(2, TimeUnit.SECONDS));
        attivita.annulla();
        sblocca.countDown();

        // Verifica che la coda del worker si svuoti senza eseguire onSuccesso
        CountDownLatch sentinella = new CountDownLatch(1);
        esecutore.eseguiAzione(() -> {}, sentinella::countDown);
        assertTrue(sentinella.await(2, TimeUnit.SECONDS));

        assertFalse(successoInvocato.get());
        assertTrue(erroriGlobali.isEmpty());
    }

    @Test
    void pianificaPeriodico_continuaAncheDopoEccezioneEsiFermaConAnnulla() throws InterruptedException {
        AtomicInteger esecuzioni = new AtomicInteger(0);
        CountDownLatch secondaEsecuzione = new CountDownLatch(1);

        AttivitaCancellabile attivita = esecutore.pianificaPeriodico(
                () -> {
                    int n = esecuzioni.incrementAndGet();
                    if (n == 1) {
                        throw new IllegalStateException("errore transitorio");
                    }
                    secondaEsecuzione.countDown();
                },
                Duration.ZERO,
                Duration.ofMillis(20)
        );

        assertTrue(secondaEsecuzione.await(2, TimeUnit.SECONDS));
        attivita.annulla();
        assertTrue(esecuzioni.get() >= 2);
        assertTrue(erroriGlobali.isEmpty());
    }

    @Test
    void pianificaPeriodico_parametriNonValidi_lanciaIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class,
                () -> esecutore.pianificaPeriodico(() -> {}, Duration.ofMillis(-1), Duration.ofSeconds(1)));
        assertThrows(IllegalArgumentException.class,
                () -> esecutore.pianificaPeriodico(() -> {}, Duration.ZERO, Duration.ZERO));
        assertThrows(IllegalArgumentException.class,
                () -> esecutore.pianificaPeriodico(() -> {}, Duration.ZERO, Duration.ofSeconds(-5)));
    }

    @Test
    void eseguiSuUi_eccezioneInUi_delegaAlGestoreGlobale() {
        esecutore.eseguiSuUi(() -> {
            throw new IllegalArgumentException("errore ui");
        });

        assertEquals(1, erroriGlobali.size());
        assertInstanceOf(IllegalArgumentException.class, erroriGlobali.get(0));
    }

    @Test
    void dopoArresta_nuoveSottomissioniNonLancianoEccezioni() {
        esecutore.arresta();

        assertDoesNotThrow(() -> esecutore.esegui(() -> "ok", val -> {}));
        assertDoesNotThrow(() -> esecutore.pianificaPeriodico(() -> {}, Duration.ZERO, Duration.ofSeconds(1)));
    }

}
