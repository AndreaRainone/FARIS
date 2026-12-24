package it.unisa.nc13.faris.client.navigazione;

/**
 * Definisce il comportamento di apertura di una finestra nel client JavaFX.
 *
 * @author Andrea Rainone
 * @version 1.0
 * @since 1.0
 */
public enum ModalitaApertura {

    /** Sostituisce la vista nello stage principale dell'applicazione */
    PRIMARIA,

    /** Apre una finestra secondaria non bloccante (es. chat assistente) */
    SECONDARIA_NON_MODALE,

    /** Apre una finestra secondaria modale rispetto allo stage principale */
    MODALE

}
