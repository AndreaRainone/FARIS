package it.unisa.nc13.faris.client.per.application;

import it.unisa.nc13.faris.common.dto.sync.LocaleDTO;
import it.unisa.nc13.faris.common.exception.ArchivioException;

import java.util.Optional;

/**
 * Contratto dell'adapter di persistenza locale SQLite/JPA ({@code DAOLocale}).
 *
 * <p>Estende {@link LetturaDati} per le letture in modalità offline ({@code DG_02}, {@code RNF_AF_01})
 * ed espone esclusivamente le operazioni interne di mantenimento coordinate da {@code ArchivioService}:
 * aggiornamento della copia locale, gestione delle credenziali locali per il login offline
 * e rilascio delle risorse all'arresto ({@code UCBC_01}, {@code UCBC_02}, {@code UCBC_03}).</p>
 *
 * <p>Non espone alcuna operazione di scrittura applicativa sui dati condivisi, garantendo
 * la sola lettura in modalità offline.</p>
 *
 * @author Andrea Rainone
 * @version 1.0
 * @since 1.0
 */
public interface DatiLocali extends LetturaDati{

    /**
     * Aggiorna in modo atomico la copia locale SQLite con i dati scaricati
     * dal server remoto (profilo, sorgenti seguite, catalogo interessi, ultime 20 notizie
     * per ciascun interesse e relative note degli esperti).
     *
     * @param datiCopiaLocale snapshot dei dati da salvare nella copia locale (non {@code null})
     * @throws NullPointerException se {@code datiCopiaLocale} è {@code null}
     * @throws ArchivioException    in caso di errore di scrittura o rollback sulla base dati locale
     */
    void aggiornaCopiaLocale(LocaleDTO datiCopiaLocale);

    /**
     * Verifica se la copia locale contiene dati sincronizzati da almeno un precedente accesso online
     * (distingue lo stato popolato {@code CL-A}/{@code CL-B} dallo stato vuoto {@code CL-C}).
     *
     * @return {@code true} se la copia locale è popolata, {@code false} se è vuota
     * @throws ArchivioException in caso di errore di accesso al database locale
     */
    boolean isCopiaLocalePopolata();

    /**
     * Inserisce o aggiorna le credenziali locali (con hash della password e timestamp dell'ultimo
     * login online) al completamento di un login online riuscito o di un aggiornamento profilo
     * ({@code SDD sez. 3.4}, {@code TS_PER_08}).
     *
     * @param credenziali credenziali locali da persistere (non {@code null})
     * @throws NullPointerException se {@code credenziali} è {@code null}
     * @throws ArchivioException    in caso di errore di salvataggio su SQLite
     */
    void salvaCredenzialiLocali(CredenzialiLocali credenziali);

    /**
     * Recupera le credenziali locali associate allo username indicato per la verifica offline ({@code RF_GU_03}).
     *
     * @param username username dell'utente (non {@code null})
     * @return {@link Optional} con le credenziali locali se presenti, altrimenti vuoto
     * @throws NullPointerException se {@code username} è {@code null}
     * @throws ArchivioException    in caso di errore di lettura da SQLite
     */
    Optional<CredenzialiLocali> trovaCredenzialiLocali(String username);

    /**
     * Rimuove completamente dalla copia locale sia le credenziali locali sia tutti i dati associati
     * all'utente indicato; invocato alla cancellazione account ({@code RF_GU_07}, {@code TC_GU_35})
     * o al rilevamento di account rimosso sul server ({@code UCBC_03}, {@code TS_PER_10}).
     *
     * @param idUtente identificativo dell'utente da rimuovere (non {@code null})
     * @throws NullPointerException se {@code idUtente} è {@code null}
     * @throws ArchivioException    in caso di errore durante la rimozione
     */
    void eliminaCopiaLocaleUtente(Integer idUtente);

    /**
     * Termina eventuali transazioni pendenti e rilascia le connessioni verso la copia locale SQLite
     * durante l'arresto dell'applicazione ({@code UCBC_02}, {@code TS_PER_09}).
     */
    void chiudi();

}
