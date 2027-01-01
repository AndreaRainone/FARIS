package it.unisa.nc13.faris.common.dto.auth;

/**
 * Richiesta di autenticazione inviata dal client al server (o validata localmente offline).
 *
 * @param username username dell'utente registrato
 * @param password password in chiaro trasmessa esclusivamente su canale HTTPS ({@code DG_05})
 * @author Andrea Rainone
 * @version 1.0
 * @since 1.0
 */

public record LoginRequest(String username, String password) {
    /**
     * @return Richiesta login con password mascherato
     */
    @Override
    public String toString() {
        return "LoginRequest[username= " + username + ", password=***]";
    }
}
