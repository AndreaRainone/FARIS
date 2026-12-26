package it.unisa.nc13.faris.common.domain;

import java.time.LocalDateTime;

/**
 * Rappresenta una nota editoriale o approfondimento pubblicato da un utente Esperto
 * su una specifica {@link Notizia}.
 *
 * <p>Mappa l'entità {@code Nota Esperto} del Dizionario dei Dati SDD.</p>
 *
 * @author Andrea Rainone
 * @version 1.0
 * @since 1.0
 */

public class NotaEsperto {

    private Integer idNota;
    private String testo;
    private LocalDateTime dataPubblicazione;
    private Integer idUtente;
    private Integer idNotizia;

    /**
     * Costruttore vuoto per JPA
     */
    public NotaEsperto(){

    }

    /**
     * Crea una nota esperto con tutti gli attributi definiti nel dizionario dei dati dell'SDD
     *
     * @param idNota identificativo univoco nota [PK]
     * @param testo contenuto testuale della nota
     * @param dataPubblicazione data e ora della pubblicazione
     * @param idUtente identificativo dell'autore eperto [FK]
     * @param idNotizia identificativo della notizia associata [FK]
     */

    public NotaEsperto(Integer idNota, String testo, LocalDateTime dataPubblicazione, Integer idUtente, Integer idNotizia) {
        this.idNota = idNota;
        this.testo = testo;
        this.dataPubblicazione = dataPubblicazione;
        this.idUtente = idUtente;
        this.idNotizia = idNotizia;
    }

    /**
     * Restituisce l'identificativo della nota
     *
     * @return identificativo della nota
     */
    public Integer getIdNota() {
        return idNota;
    }

    /**
     * Imposta l'identificativo della nota
     *
     * @param idNota identificativo nota
     */
    public void setIdNota(Integer idNota) {
        this.idNota = idNota;
    }

    /**
     * Restituisce il testo della nota
     *
     * @return testo della nota
     */
    public String getTesto() {
        return testo;
    }

    /**
     * Imposta il testo della nota
     *
     * @param testo testo della nota
     */
    public void setTesto(String testo) {
        this.testo = testo;
    }

    /**
     * Restituisce la data e l'ora della pubblicazione della nota
     *
     * @return identificativo della nota
     */
    public LocalDateTime getDataPubblicazione() {
        return dataPubblicazione;
    }

    /**
     * Imposta la data e ora di pubblicazione della nota
     *
     * @param dataPubblicazione data e ora pubblicazione nota
     */
    public void setDataPubblicazione(LocalDateTime dataPubblicazione) {
        this.dataPubblicazione = dataPubblicazione;
    }

    /**
     * Restituisce l'identificativo dell'autore della nota
     *
     * @return identificativo dell'autore della nota
     */
    public Integer getIdUtente() {
        return idUtente;
    }

    /**
     * Imposta l'identificativo dell'autore della nota
     *
     * @param idUtente identificativo autore nota
     */
    public void setIdUtente(Integer idUtente) {
        this.idUtente = idUtente;
    }

    /**
     * Restituisce l'identificativo della notizia a cui è associata la nota
     *
     * @return identificativo della notizia
     */
    public Integer getIdNotizia() {
        return idNotizia;
    }

    /**
     * Imposta l'identificativo della notizia a cui è associata la nota
     *
     * @param idNotizia identificativo notizia
     */
    public void setIdNotizia(Integer idNotizia) {
        this.idNotizia = idNotizia;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if(!(o instanceof NotaEsperto nota)) return false;
        return idNota != null && idNota.equals(nota.idNota);
    }

    @Override
    public int hashCode() {
        return idNota != null ? idNota.hashCode() : System.identityHashCode(this);
    }

}
