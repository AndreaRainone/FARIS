package it.unisa.nc13.faris.common.dto.chat;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Rappresenta una singola conversazione mantenuta in memoria con l'assistente LLM locale.
 *
 * <p>La conversazione non viene memorizzata su database ma esiste solo per la durata della
 * sessione di chat ({@code UC_GAC_01}). Gli invarianti sui campi obbligatori sono garantiti
 * dal costruttore.</p>
 *
 * @param ruolo     mittente del messaggio ({@link Mittente#UTENTE} o {@link Mittente#ASSISTENTE})
 * @param contenuto testo del messaggio (non nullo)
 * @param timestamp data e ora di creazione del messaggio (non nullo)
 * @author Andrea Rainone
 * @version 1.0
 * @since 1.0
 */
public record MessaggioChatDTO(
        Mittente ruolo,
        String contenuto,
        LocalDateTime timestamp
) {

    /**
     * Garantisce l'integrità dei campi obbligatori del messaggio.
     *
     * @throws NullPointerException se {@code ruolo}, {@code contenuto} o {@code timestamp} è {@code null}
     */
    public MessaggioChatDTO{
        Objects.requireNonNull(ruolo, "Il mittente del messaggio non può essere null");
        Objects.requireNonNull(contenuto, "Il contenuto del messaggio non può essere null");
        Objects.requireNonNull(timestamp, "Il timestamp del messaggio non può essere null");
    }

    /**
     * Ruolo del mittente di un messaggio nella chat con l'assistente
     */
    public enum Mittente {
        /** Messaggio inviato dall'utente */
        UTENTE,
        /** Risposta generata dal motore LLM locale */
        ASSISTENTE
    }

}
