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

    /**
     * Crea una sorgente feed con tutti gli attributi dello schema ER nell'SDD
     *
     * @param idSorgente identificativo univoco della sorgente [PK]
     * @param url URL del feed RSS/Atom (univoco, max 2048 caratteri)
     * @param nome nome della testta (max 50 caratteri)
     * @param ultimoAggiornamento timestamp dell'ultima sincronizzazione, {@code null} altrimenti
     * @param predefinita {@code true} se è una sorgente predefinita
     */

    public SorgenteFeed(Integer idSorgente, String url, String nome, LocalDateTime ultimoAggiornamento, boolean predefinita) {
        this.idSorgente = idSorgente;
        this.url = url;
        this.nome = nome;
        this.ultimoAggiornamento = ultimoAggiornamento;
        this.predefinita = predefinita;
    }

    /**
     * Restituisce l'identificativo della sorgente
     *
     * @return identificativo della sorgente
     */
    public Integer getIdSorgente() {
        return idSorgente;
    }

    /**
     * Imposta l'identificativo della sorgente
     *
     * @param idSorgente identificativo della sorgente
     */
    public void setIdSorgente(Integer idSorgente) {
        this.idSorgente = idSorgente;
    }

    /**
     * Restituisce l'url della sorgente feed RSS/Atom
     *
     * @return url della sorgente
     */
    public String getUrl() {
        return url;
    }

    /**
     * Imposta l'url della sorgente
     *
     * @param url URL della sorgente
     */
    public void setUrl(String url) {
        this.url = url;
    }

    /**
     * Restituisce il nome della sorgente
     *
     * @return nome della sorgente
     */
    public String getNome() {
        return nome;
    }

    /**
     * Imposta il nome della sorgente
     *
     * @param nome nome della sorgente
     */
    public void setNome(String nome) {
        this.nome = nome;
    }

    /**
     * Restituisce la data e l'ora dell'ultima sincronizzazione eseguita da {@code SYNC}
     *
     * @return timestamp dell'ultimo aggiornamento, oppure {@code null}
     */
    public LocalDateTime getUltimoAggiornamento() {
        return ultimoAggiornamento;
    }

    /**
     * Imposta la data e l'ora dell'ultima sincronizzazione
     *
     * @param ultimoAggiornamento timestamp dell'ultimo aggiornamento
     */
    public void setUltimoAggiornamento(LocalDateTime ultimoAggiornamento) {
        this.ultimoAggiornamento = ultimoAggiornamento;
    }

    /**
     * Indica se la sorgente appartiene al catalogo predefinito associato ai nuovi utenti
     *
     * @return {@code true} se predefinita, {@code false} altrimenti.
     */
    public boolean isPredefinita() {
        return predefinita;
    }

    /**
     * Imposta il flag di sorgente predefinita
     *
     * @param predefinita {@code true} se predefinita
     */
    public void setPredefinita(boolean predefinita) {
        this.predefinita = predefinita;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if(!(o instanceof SorgenteFeed sorgente)) return false;
        return idSorgente != null && idSorgente.equals(sorgente.idSorgente);
    }

    @Override
    public int hashCode() {
        return idSorgente != null ? idSorgente.hashCode() : System.identityHashCode(this);
    }

}
