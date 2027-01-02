package it.unisa.nc13.faris.client.per.storage;

import it.unisa.nc13.faris.client.per.application.ConnettivitaChecker;
import it.unisa.nc13.faris.client.per.application.ListenerConnettivita;
import it.unisa.nc13.faris.client.shared.async.AttivitaCancellabile;
import it.unisa.nc13.faris.client.shared.async.EsecutoreAsincrono;
import it.unisa.nc13.faris.client.shared.config.ConfigurazioneClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.BooleanSupplier;


/**
 * Implementazione HTTP di {@link ConnettivitaChecker} basata su {@link HttpClient} (JDK 21)
 * e {@link ScheduledExecutorService}.
 *
 * <p>Verifica la raggiungibilità del Server FARIS tramite un endpoint di health configurabile
 * (predefinito {@value #PATH_HEALTH_DEFAULT}) rispettando i timeout e gli intervalli definiti in
 * {@link ConfigurazioneClient} ({@code DG_08}, {@code DG_09}, {@code DG_11}).
 * Quando il server risulta irraggiungibile, avvia un controllo periodico in background su thread
 * daemon e lo interrompe automaticamente al ripristino della connessione ({@code UCBC_03}).</p>
 *
 * @author Andrea Rainone
 * @version 1.0
 * @since 1.0
 */
public class ConnettivitaCheckerHttp implements ConnettivitaChecker {

    private static final Logger LOG = LoggerFactory.getLogger(ConnettivitaCheckerHttp.class);

    /** Percorso predefinito dell'endpoint di health-check esposto dal Server FARIS. */
    public static final String PATH_HEALTH_DEFAULT = "/api/health";

    private final BooleanSupplier sondaRaggiungibilita;
    private final EsecutoreAsincrono esecutoreAsincrono;
    private final HttpClient httpClientInterno;
    private final Duration intervalloOffline;

    private final AtomicBoolean online = new AtomicBoolean(true);
    private final AtomicBoolean arrestato = new AtomicBoolean(false);
    private final List<ListenerConnettivita> listener = new CopyOnWriteArrayList<>();

    private final Object lockPolling = new Object();
    private AttivitaCancellabile taskPeriodico;

    /**
     * Crea un checker HTTP a partire dalla configurazione del client utilizzando
     * il percorso predefinito {@value #PATH_HEALTH_DEFAULT}.
     *
     * @param configurazione     configurazione immutabile del client FARIS
     * @param esecutoreAsincrono esecutore asincrono condiviso per il polling offline
     * @return istanza pronta all'uso per il client desktop
     * @throws NullPointerException se {@code configurazione} o {@code esecutoreAsincrono} sono {@code null}
     */
    public static ConnettivitaCheckerHttp daConfigurazione(
            ConfigurazioneClient configurazione,
            EsecutoreAsincrono esecutoreAsincrono
    ) {
        return daConfigurazione(configurazione, PATH_HEALTH_DEFAULT, esecutoreAsincrono);
    }

    /**
     * Crea un checker HTTP a partire dalla configurazione del client con percorso
     * di health-check personalizzabile (es. {@code /api/health} oppure {@code /actuator/health}).
     *
     * @param configurazione     configurazione immutabile del client FARIS
     * @param pathHealth         percorso relativo dell'endpoint di health (non nullo né vuoto)
     * @param esecutoreAsincrono esecutore asincrono condiviso per il polling offline
     * @return istanza configurata di {@link ConnettivitaCheckerHttp}
     * @throws NullPointerException     se {@code configurazione} o {@code esecutoreAsincrono} sono {@code null}
     * @throws IllegalArgumentException se {@code pathHealth} non è valido
     */
    public static ConnettivitaCheckerHttp daConfigurazione(
            ConfigurazioneClient configurazione,
            String pathHealth,
            EsecutoreAsincrono esecutoreAsincrono
    ) {
        Objects.requireNonNull(configurazione, "La configurazione del client non può essere null");
        return crea(
                configurazione.serverBaseUrl(),
                pathHealth,
                configurazione.serverConnectTimeout(),
                configurazione.serverReadTimeout(),
                configurazione.intervalloControlloRete(),
                esecutoreAsincrono
        );
    }

    /**
     * Crea un checker HTTP con parametri espliciti di endpoint, timeout e intervallo offline.
     *
     * @param serverBaseUrl      URL base del Server FARIS (non nullo né vuoto)
     * @param pathHealth         percorso relativo dell'endpoint di health (non nullo né vuoto)
     * @param connectTimeout     timeout massimo di connessione TCP/TLS (positivo)
     * @param readTimeout        timeout massimo di risposta della sonda HTTP (positivo)
     * @param intervalloOffline  intervallo tra due controlli consecutivi in modalità offline (positivo)
     * @param esecutoreAsincrono esecutore asincrono condiviso per il polling offline
     * @return istanza configurata di {@link ConnettivitaCheckerHttp}
     * @throws NullPointerException     se un parametro oggetto obbligatorio è {@code null}
     * @throws IllegalArgumentException se URL, path o durate non sono validi
     */
    public static ConnettivitaCheckerHttp crea(
            String serverBaseUrl,
            String pathHealth,
            Duration connectTimeout,
            Duration readTimeout,
            Duration intervalloOffline,
            EsecutoreAsincrono esecutoreAsincrono
    ) {
        URI uriHealth = costruisciUriHealth(serverBaseUrl, pathHealth);
        validaDurataPositiva(connectTimeout, "connectTimeout");
        validaDurataPositiva(readTimeout, "readTimeout");
        validaDurataPositiva(intervalloOffline, "intervalloOffline");
        Objects.requireNonNull(esecutoreAsincrono, "L'esecutore asincrono non può essere null");

        HttpClient client = HttpClient.newBuilder()
                .connectTimeout(connectTimeout)
                .build();

        BooleanSupplier sondaHttp = () -> eseguiPingHttp(client, uriHealth, readTimeout);
        return new ConnettivitaCheckerHttp(sondaHttp, esecutoreAsincrono, client, intervalloOffline);
    }

    /**
     * Costruttore con dipendenze iniettabili per test unitari deterministici.
     *
     * @param sondaRaggiungibilita funzione che interroga il server restituendo {@code true} se raggiungibile
     * @param esecutoreAsincrono   esecutore asincrono per il controllo periodico in modalità offline
     * @param intervalloOffline    intervallo tra controlli consecutivi in modalità offline (positivo)
     */
    public ConnettivitaCheckerHttp(
            BooleanSupplier sondaRaggiungibilita,
            EsecutoreAsincrono esecutoreAsincrono,
            Duration intervalloOffline
    ) {
        this(sondaRaggiungibilita, esecutoreAsincrono, null, intervalloOffline);
    }

    private ConnettivitaCheckerHttp(
            BooleanSupplier sondaRaggiungibilita,
            EsecutoreAsincrono esecutoreAsincrono,
            HttpClient httpClientInterno,
            Duration intervalloOffline
    ) {
        this.sondaRaggiungibilita = Objects.requireNonNull(
                sondaRaggiungibilita, "La sonda di raggiungibilità non può essere null"
        );
        this.esecutoreAsincrono = Objects.requireNonNull(
                esecutoreAsincrono, "L'esecutore asincrono non può essere null"
        );
        validaDurataPositiva(intervalloOffline, "intervalloOffline");
        this.httpClientInterno = httpClientInterno;
        this.intervalloOffline = intervalloOffline;
    }

    @Override
    public boolean isOnline() {
        return online.get();
    }

    @Override
    public boolean verificaRaggiungibilita() {
        if (arrestato.get()) {
            return false;
        }
        boolean raggiungibile = eseguiSondaSicura();
        aggiornaStato(raggiungibile);
        return !arrestato.get() && raggiungibile;
    }

    @Override
    public void segnalaPerditaConnessione() {
        if (arrestato.get()) {
            return;
        }
        aggiornaStato(false);
    }

    @Override
    public boolean isControlloPeriodicoAttivo() {
        synchronized (lockPolling) {
            return taskPeriodico != null;
        }
    }

    @Override
    public void aggiungiListener(ListenerConnettivita nuovoListener) {
        Objects.requireNonNull(nuovoListener, "Il listener di connettività non può essere null");
        if (!listener.contains(nuovoListener)) {
            listener.add(nuovoListener);
        }
    }

    @Override
    public void rimuoviListener(ListenerConnettivita listenerDaRimuovere) {
        if (listenerDaRimuovere != null) {
            listener.remove(listenerDaRimuovere);
        }
    }

    @Override
    public void arresta() {
        synchronized (lockPolling) {
            if (!arrestato.compareAndSet(false, true)) {
                return;
            }
            fermaPollingOffline();
        }
        if (httpClientInterno != null) {
            try {
                httpClientInterno.shutdownNow();
            } catch (RuntimeException ex) {
                LOG.warn("Errore durante la chiusura del client HTTP di connettività", ex);
            }
        }
        LOG.info("ConnettivitaChecker arrestato correttamente.");
    }

    private void aggiornaStato(boolean nuovoStatoOnline) {
        boolean precedente;
        synchronized (lockPolling) {
            if (arrestato.get()) {
                return;
            }
            precedente = online.getAndSet(nuovoStatoOnline);
            if (nuovoStatoOnline) {
                fermaPollingOffline();
            } else {
                avviaPollingOfflineSeNecessario();
            }
        }

        if (nuovoStatoOnline && !precedente) {
            LOG.info("Connessione al Server FARIS ripristinata: ritorno in modalità online.");
            notificaRipristino();
        } else if (!nuovoStatoOnline && precedente) {
            LOG.warn("Server FARIS non raggiungibile: passaggio in modalità offline.");
            notificaPerdita();
        }
    }

    private void avviaPollingOfflineSeNecessario() {
        synchronized (lockPolling) {
            if (arrestato.get() || taskPeriodico != null) {
                return;
            }
            taskPeriodico = esecutoreAsincrono.pianificaPeriodico(
                    this::eseguiCicloControlloOffline,
                    intervalloOffline,
                    intervalloOffline
            );
            LOG.debug("Avviato controllo periodico di connettività offline ogni {} s.",
                    intervalloOffline.toSeconds());
        }
    }

    private void fermaPollingOffline() {
        synchronized (lockPolling) {
            if (taskPeriodico != null) {
                AttivitaCancellabile daAnnullare = taskPeriodico;
                taskPeriodico = null;
                try {
                    daAnnullare.annulla();
                } catch (RuntimeException ex) {
                    LOG.warn("Errore durante l'annullamento del controllo periodico di connettività", ex);
                }
                LOG.debug("Controllo periodico di connettività offline arrestato.");
            }
        }
    }

    private void eseguiCicloControlloOffline() {
        if (arrestato.get() || online.get()) {
            fermaPollingOffline();
            return;
        }
        boolean raggiungibile = eseguiSondaSicura();
        if (raggiungibile) {
            aggiornaStato(true);
        }
    }

    private boolean eseguiSondaSicura() {
        try {
            return sondaRaggiungibilita.getAsBoolean();
        } catch (RuntimeException ex) {
            LOG.debug("Errore durante la verifica della raggiungibilità del server", ex);
            return false;
        }
    }

    private void notificaPerdita() {
        for (ListenerConnettivita l : listener) {
            try {
                l.onConnessionePersa();
            } catch (RuntimeException ex) {
                LOG.error("Errore nella notifica di perdita connessione al listener {}",
                        l.getClass().getSimpleName(), ex);
            }
        }
    }

    private void notificaRipristino() {
        for (ListenerConnettivita l : listener) {
            try {
                l.onConnessioneRipristinata();
            } catch (RuntimeException ex) {
                LOG.error("Errore nella notifica di ripristino connessione al listener {}",
                        l.getClass().getSimpleName(), ex);
            }
        }
    }

    private static boolean eseguiPingHttp(HttpClient client, URI uriHealth, Duration timeoutLettura) {
        HttpRequest request = HttpRequest.newBuilder(uriHealth)
                .GET()
                .timeout(timeoutLettura)
                .build();
        try {
            HttpResponse<Void> response = client.send(request, HttpResponse.BodyHandlers.discarding());
            int status = response.statusCode();
            boolean raggiungibile = status >= 200 && status < 300;
            if (!raggiungibile) {
                LOG.debug("Endpoint health {} ha restituito stato HTTP {}.", uriHealth, status);
            }
            return raggiungibile;
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            LOG.debug("Verifica di connettività verso {} interrotta.", uriHealth);
            return false;
        } catch (IOException | RuntimeException ex) {
            LOG.debug("Server FARIS non raggiungibile su {}: {}", uriHealth, ex.getMessage());
            return false;
        }
    }

    private static URI costruisciUriHealth(String serverBaseUrl, String pathHealth) {
        if (serverBaseUrl == null || serverBaseUrl.isBlank()) {
            throw new IllegalArgumentException("serverBaseUrl non può essere nullo o vuoto");
        }
        if (pathHealth == null || pathHealth.isBlank()) {
            throw new IllegalArgumentException("pathHealth non può essere nullo o vuoto");
        }
        String baseNormalizzata = serverBaseUrl.trim();
        while (baseNormalizzata.endsWith("/")) {
            baseNormalizzata = baseNormalizzata.substring(0, baseNormalizzata.length() - 1);
        }
        String pathNormalizzato = pathHealth.trim();
        if (!pathNormalizzato.startsWith("/")) {
            pathNormalizzato = "/" + pathNormalizzato;
        }
        return URI.create(baseNormalizzata + pathNormalizzato);
    }

    private static void validaDurataPositiva(Duration durata, String nomeParametro) {
        Objects.requireNonNull(durata, nomeParametro + " non può essere null");
        if (durata.isZero() || durata.isNegative()) {
            throw new IllegalArgumentException(nomeParametro + " deve essere strettamente positiva");
        }
    }

}
