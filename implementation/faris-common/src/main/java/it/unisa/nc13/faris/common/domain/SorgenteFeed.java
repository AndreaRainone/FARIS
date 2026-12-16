package it.unisa.nc13.faris.common.domain;

import java.time.LocalDateTime;

/**
 * Rappresenta una sorgente RSS/Atom configurata nel sistema FARIS.
 *
 * <p>Mappa l'entità {@code Sorgente Feed} del Dizionario dei Dati SDD.</p>
 *
 * @author Andrea Rainone
 * @version 1.0
 * @since 1.0
 */

public class SorgenteFeed {

    private Integer idSorgente;
    private String url;
    private String nome;
    private LocalDateTime ultimoAggiornamento;
    private boolean predefinita;

    /**
     * Costruttore vuoto per JPA
     */
    public SorgenteFeed(){

    }

}
