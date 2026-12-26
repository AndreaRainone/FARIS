package it.unisa.nc13.faris.common.domain;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

/**
 * Rappresenta un utente registrato sulla piattaforma FARIS.
 *
 * <p>Mappa l'entità {@code Utente} del Dizionario dei Dati SDD e include i riferimenti alle
 * associazioni molti-a-molti {@code Possiede} (interessi) e {@code Segue} (sorgenti feed).
 * In conformità a {@code DG_05}, la password non è mai inclusa nel modello condiviso.</p>
 *
 * @author Andrea Rainone
 * @version 1.0
 * @since 1.0
 */

public class Utente {

    private Integer idUtente;
    private String username;
    private String nome;
    private String cognome;
    private LocalDate dataNascita;
    private String nazione;
    private Ruolo ruolo;
    private Set<String> tagInteressi = new HashSet<>();
    private Set<Integer> idSorgentiSeguite = new HashSet<>();

    /**
     * Costruttore vuoto per JPA / JSON
     */
    public Utente(){
    }

    /**
     *
     * @param idUtente identificativo univoco utente [PK]
     * @param username username univoco (max 30 caratteri)
     * @param nome nome utente (max 50 caratteri)
     * @param cognome cognome utente (max 50 caratteri)
     * @param dataNascita data di nascita utente
     * @param nazione nazione di residenza utente (max 60 caratteri)
     * @param ruolo ruolo ricoperto dall'utente ({@link Ruolo#LETTORE} o {@link Ruolo#ESPERTO})
     */
    public Utente(Integer idUtente, String username, String nome, String cognome, LocalDate dataNascita, String nazione, Ruolo ruolo) {
        this.idUtente = idUtente;
        this.username = username;
        this.nome = nome;
        this.cognome = cognome;
        this.dataNascita = dataNascita;
        this.nazione = nazione;
        this.ruolo = ruolo;
    }

    /**
     * Verifica se l'utente ricopre il ruolo di ESPERTO
     *
     * @return {@code true} se il ruolo è {@link Ruolo#ESPERTO} , {@code false} altrimenti
     */
    public boolean isEsperto(){
        return ruolo == Ruolo.ESPERTO;
    }

    /**
     * Restituisce l'identificativo dell'utente
     *
     * @return identificativo utente
     */
    public Integer getIdUtente() {
        return idUtente;
    }

    /**
     * Imposta l'identificativo dell'utente
     *
     * @param idUtente identificativo utente
     */
    public void setIdUtente(Integer idUtente) {
        this.idUtente = idUtente;
    }

    /**
     * Restituisce l'username dell'utente
     *
     * @return username utente
     */
    public String getUsername() {
        return username;
    }

    /**
     * Imposta lo username dell'utente
     *
     * @param username username utente
     */
    public void setUsername(String username) {
        this.username = username;
    }

    /**
     * Restituisce il nome dell'utente
     *
     * @return nome utente
     */
    public String getNome() {
        return nome;
    }

    /**
     * Imposta il nome dell'utente
     *
     * @param nome nome utente
     */
    public void setNome(String nome) {
        this.nome = nome;
    }

    /**
     * Restituisce il cognome dell'utente
     *
     * @return cognome utente
     */
    public String getCognome() {
        return cognome;
    }

    /**
     * Imposta il cognome dell'utente
     *
     * @param cognome cognome utente
     */
    public void setCognome(String cognome) {
        this.cognome = cognome;
    }

    /**
     * Restituisce la data di nascita dell'utente
     *
     * @return data di nascita utente
     */
    public LocalDate getDataNascita() {
        return dataNascita;
    }

    /**
     * Imposta la data di nascita dell'utente
     *
     * @param dataNascita data di nascita utente
     */
    public void setDataNascita(LocalDate dataNascita) {
        this.dataNascita = dataNascita;
    }

    /**
     * Restituisce la nazione dell'utente
     *
     * @return nazione utente
     */
    public String getNazione() {
        return nazione;
    }

    /**
     * Imposta la nazione di residenza dell'utente
     *
     * @param nazione nazione utente
     */
    public void setNazione(String nazione) {
        this.nazione = nazione;
    }

    /**
     * Restituisce il ruolo dell'utente
     *
     * @return ruolo utente
     */
    public Ruolo getRuolo() {
        return ruolo;
    }

    /**
     * Imposta il ruolo dell'utente
     *
     * @param ruolo identificativo utente
     */
    public void setRuolo(Ruolo ruolo) {
        this.ruolo = ruolo;
    }

    /**
     * Restituisce i tag degli interessi seguiti dall'utente (relazione {@code Possiede})
     *
     * @return insieme dei tag di interesse (mai {@code null})
     */
    public Set<String> getTagInteressi() {
        return tagInteressi;
    }

    /**
     * Imposta i tag degli interessi seguiti dell'utente
     *
     * @param tagInteressi identificativo utente
     */
    public void setTagInteressi(Set<String> tagInteressi) {
        this.tagInteressi = (tagInteressi != null) ? new HashSet<>(tagInteressi) : new HashSet<>();
    }

    /**
     * Restituisce gli identificativi delle sorgenti feed seguite dall'utente (relazione {@code Segue})
     *
     * @return insieme degli ID sorgente (mai {@code null})
     */
    public Set<Integer> getIdSorgentiSeguite() {
        return idSorgentiSeguite;
    }

    /**
     * Imnposta gli identificativi delle sorgenti feed seguite (relazione {@code Segue})
     *
     * @param idSorgentiSeguite insieme degli ID sorgente
     */
    public void setIdSorgentiSeguite(Set<Integer> idSorgentiSeguite) {
        this.idSorgentiSeguite = (idSorgentiSeguite != null) ? new HashSet<>(idSorgentiSeguite) : new HashSet<>();
    }


    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if(!(o instanceof Utente utente)) return false;
        return idUtente != null && idUtente.equals(utente.idUtente);
    }

    @Override
    public int hashCode() {
        return idUtente != null ? idUtente.hashCode() : System.identityHashCode(this);
    }
}

