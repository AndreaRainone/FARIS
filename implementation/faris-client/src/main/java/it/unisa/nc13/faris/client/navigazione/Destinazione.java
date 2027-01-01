package it.unisa.nc13.faris.client.navigazione;

import it.unisa.nc13.faris.common.dto.bacheca.NotaEspertoDTO;

import java.util.Objects;

/**
 * Gerarchia chiusa delle destinazioni logiche navigabili nel client FARIS.
 *
 * <p>Ogni destinazione trasporta esclusivamente i parametri richiesti dalla vista
 * di destinazione, garantendo verifica dei tipi a compile-time.</p>
 *
 * @author Andrea Rainone
 * @version 1.0
 * @since 1.0
 */

public sealed interface Destinazione {

    /** Schermata di accesso online e offline */
    record Login() implements Destinazione{

    }

    /** Schermata registrazione nuovo utente (Lettore ed Esperto) */
    record Registrazione() implements Destinazione{

    }

    /** Bacheca con notizie personalizzate */
    record Bacheca() implements Destinazione{

    }

    /**
     * Schermata dettaglio notizia con note esperti
     *
     * @param idNotizia identificativo della nota da visualizzare
     */
    record DettaglioNotizia(int idNotizia) implements Destinazione{

    }

    /** Area personale dell'utente autenticato */
    record AreaUtente() implements Destinazione{

    }

    /** Gestione sorgenti RSS seguite e sincronizzazione manuale */
    record GestioneFonti() implements Destinazione{

    }

    /**
     * Schermata chat con assistente conversazionale locale
     *
     * @param idNotizia identificativo notizia di contesto, oppure {@code null} per chat generica
     */
    record ChatAssistente(Integer idNotizia) implements Destinazione{

        /** Crea una destinazione per avviare una conversazione generale */
        public ChatAssistente(){
            this(null);
        }

        /**
         * Indica se la conversazione è contestualizzata con una specifica notizia
         *
         * @return {@code true} se è presente un {@code idNotizia}, {@code false} altrimenti
         */
        public boolean haContestoNotizia(){
            return idNotizia != null;
        }
    }

    /**
     * Finestra modale di inserimento ({@code RF_GNE_01}) o modifica ({@code RF_GNE_02})
     * di una nota dell'esperto
     *
     * @param idNotizia identificativo notizia associata
     * @param notaEsistente nota esistente da modificare, oppure {@code null} per una nuova aggiunta
     */
    record NotaEsperto(int idNotizia, NotaEspertoDTO notaEsistente) implements Destinazione{

        /**
         * Crea la destinazione per l'inserimento di una nuova nota
         *
         * @param idNotizia identificativo notizia
         */
        public NotaEsperto(int idNotizia){
            this(idNotizia, null);
        }

        /**
         * Crea una destinazione per l'inserimento di una nuova nota sulla notizia indicata
         *
         * @param idNotizia identificativo notizia
         * @return destinazione configurata per l'inserimento
         */
        public static NotaEsperto perInserimento(int idNotizia){
            return new NotaEsperto(idNotizia, null);
        }

        /**
         * Crea una destinazione per la modifica di una nota esistente
         *
         * @param idNotizia identificativo notizia
         * @param notaEsistente nota da modificare (not null)
         * @return destinazione configurata per la notizia
         * @throws NullPointerException se {@code notaEsistente} è {@code null}
         */
        public static NotaEsperto perModifica(int idNotizia, NotaEspertoDTO notaEsistente){
            Objects.requireNonNull(notaEsistente, "La nota da modificare non può essere null");
            return new NotaEsperto(idNotizia, notaEsistente);
        }

        /**
         * Indica se la destinazione riguarda la modifica di una nota esistente
         *
         * @return {@code true} se modifica, {@code false} se nuovo inserimento
         */
        public boolean isModifica(){
            return notaEsistente != null;
        }

    }


}
