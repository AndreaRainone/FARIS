package it.unisa.nc13.faris.common.domain;

import java.util.Objects;

/**
 * Rappresenta un token di convalida per l'abilitazione al ruolo di Esperto.
 *
 * <p>Mappa l'entità {@code Token} del Dizionario dei Dati SDD. Un token è ancora
 * disponibile finché {@code idUtente} è {@code null}.</p>
 *
 * @author Andrea Rainone
 * @version 1.0
 * @since 1.0
 */

public class Token {

    private String codiceToken;
    private Integer idUtente;

    /**
     * Costruttore vuoto per JPA
     */
    public Token(){

    }

    /**
     * Creazione token di convalida
     *
     * @param codiceToken codice univoco del token [PK, max 64 caratteri]
     * @param idUtente identificativo dell'utente associato, oppure {@code null}
     */
    public Token(String codiceToken, Integer idUtente){
        this.codiceToken = codiceToken;
        this.idUtente = idUtente;
    }

    /**
     * Indica se il token è già riscattato da un altro utente
     *
     * @return {@code true} se associato a un utente, {@code false} se disponibile
     */
    public boolean isUtilizzato(){
        return idUtente != null;
    }

    /**
     * Restituisce il codice univoco del token
     *
     * @return codice token
     */
    public String getCodiceToken() {
        return codiceToken;
    }

    /**
     * Imposta il codice univoco token
     *
     * @param codiceToken codice token
     */
    public void setCodiceToken(String codiceToken) {
        this.codiceToken = codiceToken;
    }

    /**
     * Restituisce l'id dell'utente associato al token
     *
     * @return identificativo utente, oppure {@code null} se non ancora usato
     */
    public Integer getIdUtente() {
        return idUtente;
    }

    /**
     * Imposta l'identificativo utente associato al token
     *
     * @param idUtente identificativo utente
     */
    public void setIdUtente(Integer idUtente) {
        this.idUtente = idUtente;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Token token = (Token) o;
        return Objects.equals(codiceToken, token.codiceToken);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(codiceToken);
    }
}
