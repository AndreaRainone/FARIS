package it.unisa.nc13.faris.client.per.application;

import it.unisa.nc13.faris.common.domain.Ruolo;

import java.time.Duration;
import java.time.Instant;
import java.util.Objects;

/**
 * Credenziali memorizzate nella copia locale SQLite
 * per consentire l'autenticazione in modalità offline ({@code RF_GU_03}, {@code DG_02}, {@code UCBC_01}).
 *
 * <p>La password è sempre memorizzata esclusivamente sotto forma di hash ({@code RNF_LEG_02})
 * e viene oscurata nella rappresentazione testuale ({@link #toString()}).</p>
 *
 * @param idUtente
 * @param username
 * @param ruolo
 * @param ultimoLoginOnline
 *
 * @author Andrea Rainone
 * @version 1.0
 * @since 1.0
 */
public record CredenzialiLocali(
        Integer idUtente,
        String username,
        String hashPassword,
        Ruolo ruolo,
        Instant ultimoLoginOnline
){

    /**
     * Tempo validità per l'accesso offline rispetto l'ultimo login online
     */
    public static final Duration VALIDITA_OFFLINE = Duration.ofDays(7);

    /**
     * Valida le invarianti del record e normalizza lo username
     *
     * @param idUtente identificativo utente
     * @param username username dell'utente
     * @param hashPassword hash della password
     * @param ruolo ruolo dell'utente
     * @param ultimoLoginOnline istante dell'ultimo accesso online
     * @throws NullPointerException se {@code idUtente}, {@code ruolo} o {code ultimoLoginOnline} sono {@code null}
     * @throws IllegalArgumentException se {@code idUtente <= 0}, oppure se {@code username} o {@code hashPassword} sono {@code null} o vuoti
     */
    public CredenzialiLocali{
        Objects.requireNonNull(idUtente, "idUtente non può essere null");
        if(idUtente <= 0){
            throw new IllegalArgumentException("idUtente deve essere positivo");
        }
        if(username == null || username.isBlank()){
            throw new IllegalArgumentException("Lo username non può essere null o vuoto");
        }
        if(hashPassword == null || hashPassword.isBlank()){
            throw new IllegalArgumentException("L'hash della password non può essere null o vuoto");
        }
        Objects.requireNonNull(ruolo, "Il ruolo non può essere null");
        Objects.requireNonNull(ultimoLoginOnline, "ultimoLoginOnline non può essere null");
        username = username.trim();
    }

    /**
     * Verifica se l'accesso offline è consentito rispetto il riferimento fornito
     * <p>L'accesso è consentito esclusivamente se l'ultimo login online non è nel futuro e risale
     * a meno di 7 giorni prima rispetto {@code riferimento}</p>
     *
     * @param riferimento istante corrente rispetto al quale valutare la scadenza offline (non {@code null})
     * @return {@code true} se l'ultimo accesso risale a meno di 7 giorni prima, {@code false} altrimenti
     * @throws NullPointerException se {@code riferimento} è {@code null}
     */
    public boolean isAccessoOfflineConsentito(Instant riferimento){
        Objects.requireNonNull(riferimento, "L'istante di riferimento non può essere null");
        Duration trascorso = Duration.between(ultimoLoginOnline, riferimento);
        return !trascorso.isNegative() && trascorso.compareTo(VALIDITA_OFFLINE) < 0;
    }

    /**
     * Verifica se l'accesso offline è consentito rispetto all'istante corrente del sistema
     *
     * @return {@code true} se l'ultimo accesso online risale a meno di 7 giorni fa, {@code false} altrimenti
     */
    public boolean isAccessoOfflineConsentito(){
        return isAccessoOfflineConsentito(Instant.now());
    }

    @Override
    public String toString(){
        return "CredenzialiLocali["
                + "idUtente=" + idUtente
                + ", username=" + username
                + ", hashPassword=[NASCOSTO]"
                + ", ruolo=" + ruolo
                + ", ultimoLoginOnline=" + ultimoLoginOnline
                + "]";
    }

}
