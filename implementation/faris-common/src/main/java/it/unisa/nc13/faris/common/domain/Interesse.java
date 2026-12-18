package it.unisa.nc13.faris.common.domain;

import java.util.Objects;

/**
 * Rappresenta un nodo del catalogo gerarchico degli interessi (autorelazione {@code APPROFONDISCE}).
 *
 * <p>Mappa l'entità {@code Interesse} del Dizionario dei Dati SDD. Il tag di sistema
 * {@link #TAG_ALTRO} è riservato al fallback di categorizzazione LLM e non è selezionabile
 * dagli utenti.</p>
 *
 * @author Andrea Rainone
 * @version 1.0
 * @since 1.0
 */

public class Interesse {

    /**
     * Tag di sistema assegnato da {@code SYNC} quando l'LLM non riesce a categorizzare
     */
    public static final String TAG_ALTRO = "ALTRO";

    private String tag;
    private String nomeInteresse;
    private String parentTag;

    /**
     * Costruttore vuoto per JPA
     */
    public Interesse(){

    }

    /**
     * Crea un interesse del catalogo
     *
     * @param tag identificativo univoco dell'interesse [PK, max 50 caratteri]
     * @param nomeInteresse nome leggibile all'utente dell'interesse [univoco, max 50 caratteri]
     * @param parentTag tag dell'interesse padre nella gerarchia, oppure {@code null} se radice.
     */
    public Interesse(String tag, String nomeInteresse, String parentTag) {
        this.tag = tag;
        this.nomeInteresse = nomeInteresse;
        this.parentTag = parentTag;
    }

    /**
     * Indica se l'interesse è una categoria radice del catalogo
     *
     * @return {@code true} se {@code parentTag} è assente o vuoto, {@code false} altrimenti
     */
    public boolean isRadice(){
        return parentTag == null || parentTag.isBlank();
    }

    /**
     * Indica se l'interesse corrisponde al fallback {@link #TAG_ALTRO}
     *
     * @return {@code true} se il tag è {@code ALTRO}, {@code false} altrimenti
     */
    public boolean isAltro(){
        return TAG_ALTRO.equalsIgnoreCase(tag);
    }

    /**
     * Restituisce il tag univoco dell'interesse
     *
     * @return tag dell'interesse
     */
    public String getTag() {
        return tag;
    }

    /**
     * Imposta il tag univoco dell'interesse
     *
     * @param tag tag dell'interesse
     */
    public void setTag(String tag) {
        this.tag = tag;
    }

    /**
     * Restituisce il nome visualizzato all'utente dell'interesse
     *
     * @return nome dell'interesse
     */
    public String getNomeInteresse() {
        return nomeInteresse;
    }

    /**
     * Imposta il nome dell'interesse
     *
     * @param nomeInteresse nome dell'interesse
     */
    public void setNomeInteresse(String nomeInteresse) {
        this.nomeInteresse = nomeInteresse;
    }

    /**
     * Restituisce il tag dell'interesse padre nella gerarchia
     *
     * @return tag del padre, oppure {@code null} se categoria radice
     */
    public String getParentTag() {
        return parentTag;
    }

    /**
     * Imposta il tag dell'interesse padre nella gerarchia
     *
     * @param parentTag tag dell'interesse padre, oppure {@code null} se categoria radice
     */
    public void setParentTag(String parentTag) {
        this.parentTag = parentTag;
    }


    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Interesse interesse = (Interesse) o;
        return Objects.equals(tag, interesse.tag);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(tag);
    }
}
