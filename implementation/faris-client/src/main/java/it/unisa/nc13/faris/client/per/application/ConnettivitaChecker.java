package it.unisa.nc13.faris.client.per.application;

/**
 * Contratto per la verifica della raggiungibilità del Server FARIS e per il controllo
 * periodico della connettività in modalità offline ({@code UCBC_01}, {@code UCBC_03},
 * {@code DG_02}, {@code DG_09}).
 *
 * <p>Espone lo stato corrente in modo non bloccante per la selezione della strategia
 * di lettura in {@code ArchivioService} (Strategy Pattern, {@code ODD 2.1}) e gestisce
 * il ciclo di polling in background esclusivamente quando il client è offline.</p>
 *
 * @author Andrea Rainone
 * @version 1.0
 * @since 1.0
 */
public interface ConnettivitaChecker extends AutoCloseable{

    /**
     * Restituisce l'ultimo stato noto della connessione al Server FARIS senza eseguire I/O di rete.
     *
     * @return {@code true} se il server risulta raggiungibile (modalità online),
     *         {@code false} se il client opera in modalità offline
     */
    boolean isOnline();

    /**
     * Esegue una verifica attiva immediata della raggiungibilità del Server FARIS
     * (es. all'avvio dell'applicazione in {@code UCBC_01}).
     *
     * <p>Se il server non è raggiungibile, imposta la modalità offline e avvia il
     * controllo periodico in background. Se torna raggiungibile da uno stato offline,
     * arresta il polling e notifica i listener registrati.</p>
     *
     * @return {@code true} se il server ha risposto positivamente, {@code false} altrimenti
     */
    boolean verificaRaggiungibilita();

    /**
     * Segnala una perdita di connessione rilevata durante una chiamata REST verso il server
     * ({@code UCBC_03}, step 1).
     *
     * <p>Imposta immediatamente lo stato offline, avvia il controllo periodico in background
     * e notifica i listener in caso di transizione da online a offline.</p>
     */
    void segnalaPerditaConnessione();

    /**
     * Indica se il task periodico di verifica in modalità offline è attualmente attivo.
     *
     * @return {@code true} se il controllo periodico è schedulato e attivo, {@code false} altrimenti
     */
    boolean isControlloPeriodicoAttivo();

    /**
     * Registra un observer per le transizioni di stato online/offline.
     *
     * @param listener osservatore da registrare (non {@code null})
     * @throws NullPointerException se {@code listener} è {@code null}
     */
    void aggiungiListener(ListenerConnettivita listener);

    /**
     * Rimuove un observer precedentemente registrato.
     *
     * @param listener osservatore da rimuovere
     */
    void rimuoviListener(ListenerConnettivita listener);

    /**
     * Arresta l'eventuale controllo periodico e rilascia le risorse di rete e threading
     * alla chiusura dell'applicazione ({@code UCBC_02}, {@code TS_PER_09}).
     */
    void arresta();

    @Override
    default void close(){
        arresta();
    }

}
