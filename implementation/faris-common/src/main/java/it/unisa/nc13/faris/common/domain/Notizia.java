package it.unisa.nc13.faris.common.domain;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Rappresenta un articolo informativo estratto da un feed RSS e classificato per interesse.
 *
 * <p>Mappa l'entità {@code Notizia} del Dizionario dei Dati SDD e raccoglie le eventuali
 * {@link NotaEsperto} ad essa associate.</p>
 *
 * @author Andrea Rainone
 * @version 1.0
 * @since 1.0
 */

public class Notizia {

    private Integer idSorgente;
    private String tagInteresse;
    private Integer idNotizia;
    private String url;
    private String titolo;
    private String descrizione;
    private LocalDateTime dataPubblicazione;
    private String immagine;
    private List<NotaEsperto> note = new ArrayList<>();

    /**
     * Costruttore vuoto per JPA
     */
    public Notizia(){

    }

    /**
     * Crea una notizia con tutti gli attributi dell'ER nel dizionario dei dati in SDD
     *
     * @param idSorgente identificativo sorgente feed di provenienza [FK]
     * @param tagInteresse tag dell'interesse assegnato [FK, oppure {@code ALTRO}]
     * @param idNotizia identificativo univoco della notizia [PK]
     * @param url URL normalizzato dell'articolo (max 2048 caratteri)
     * @param titolo titolo dell'articolo (max 255 caratteri)
     * @param descrizione estratto testuale dell'articolo (opzionale se non fornito dal feed)
     * @param dataPubblicazione data e ora pubblicazione articolo (opzionale se non fornito dal feed)
     * @param immagine (URL dell'immagine di anteprima (opzionale, max 2048 caratteri))
     */
    public Notizia(Integer idSorgente, String tagInteresse, Integer idNotizia, String url, String titolo,String descrizione, LocalDateTime dataPubblicazione, String immagine) {
        this.idSorgente = idSorgente;
        this.tagInteresse = tagInteresse;
        this.idNotizia = idNotizia;
        this.url = url;
        this.titolo = titolo;
        this.descrizione = descrizione;
        this.dataPubblicazione = dataPubblicazione;
        this.immagine = immagine;
    }

    /**
     * Restituisce l'identificativo della sorgente feed di provenienza della notizia
     *
     * @return identificativo sorgente
     */
    public Integer getIdSorgente() {
        return idSorgente;
    }

    /**
     * Imposta l'identificativo della sorgente feed di provenienza
     *
     * @param idSorgente identificativo sorgente
     */
    public void setIdSorgente(Integer idSorgente) {
        this.idSorgente = idSorgente;
    }

    /**
     * Restituisce il tag assegnato alla notizia
     *
     * @return tag di interesse
     */
    public String getTagInteresse() {
        return tagInteresse;
    }

    /**
     * Imposta il tag di interesse assegnato alla notizia
     *
     * @param tagInteresse tag interesse
     */
    public void setTagInteresse(String tagInteresse) {
        this.tagInteresse = tagInteresse;
    }

    /**
     * Restituisce l'identificativo della notizia
     *
     * @return identificativo notizia
     */
    public Integer getIdNotizia() {
        return idNotizia;
    }

    /**
     * Imposta l'identificativo della notizia
     *
     * @param idNotizia identificativo notizia
     */
    public void setIdNotizia(Integer idNotizia) {
        this.idNotizia = idNotizia;
    }

    /**
     * Restituisce l'url della notizia
     *
     * @return url notizia
     */
    public String getUrl() {
        return url;
    }

    /**
     * Imposta l'url della notizia
     *
     * @param url url notizia
     */
    public void setUrl(String url) {
        this.url = url;
    }

    /**
     * Restituisce il titolo della notizia
     *
     * @return titolo notizia
     */
    public String getTitolo() {
        return titolo;
    }

    /**
     * Imposta il titolo della notizia
     *
     * @param titolo identificativo notizia
     */
    public void setTitolo(String titolo) {
        this.titolo = titolo;
    }

    /**
     * Restituisce la descrizione della notizia se fornito dal feed
     *
     * @return descrizione notizia, {@code null} altrimenti
     */
    public String getDescrizione() {
        return descrizione;
    }

    /**
     * Imposta la descrizione della notizia
     *
     * @param descrizione descrizione, oppure {@code null}
     */
    public void setDescrizione(String descrizione) {
        this.descrizione = descrizione;
    }

    /**
     * Restituisce la data e ora di pubblicazione della notizia se fornito dal feed
     *
     * @return data e ora pubblicazione notizia, {@code null} altrimenti
     */
    public LocalDateTime getDataPubblicazione() {
        return dataPubblicazione;
    }

    /**
     * Imposta data e ora di pubblicazione della notizia
     *
     * @param dataPubblicazione data di pubblicazione
     */
    public void setDataPubblicazione(LocalDateTime dataPubblicazione) {
        this.dataPubblicazione = dataPubblicazione;
    }

    /**
     * Restituisce l'url dell'immagine della notizia
     *
     * @return immagine notizia, {@code null} altrimenti
     */
    public String getImmagine() {
        return immagine;
    }

    /**
     * Imposta l'URL dell'immagine di anteprima
     *
     * @param immagine immagine anteprima notizia
     */
    public void setImmagine(String immagine) {
        this.immagine = immagine;
    }

    /**
     * Restituisce le note editoriali degli esperti, associate alla notizia
     *
     * @return lista delle note, mai {@code null}
     */
    public List<NotaEsperto> getNote() {
        return note;
    }

    /**
     * Imposta le note editoriali associate alla notizia
     *
     * @param note lista delle note
     */
    public void setNote(List<NotaEsperto> note) {
        this.note = (note != null) ? new ArrayList<>(note) : new ArrayList<>();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if(!(o instanceof Notizia notizia)) return false;
        return idNotizia != null && idNotizia.equals(notizia.idNotizia);
    }

    @Override
    public int hashCode() {
        return idNotizia != null ? idNotizia.hashCode() : System.identityHashCode(this);
    }
}
