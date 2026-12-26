package it.unisa.nc13.faris.client.navigazione;

import it.unisa.nc13.faris.common.exception.*;
import javafx.application.Platform;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.DialogPane;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.URL;
import java.util.Optional;
import java.util.function.Supplier;

/**
 * Implementazione JavaFX di {@link Dialoghi} stilizzata con il tema grafico FARIS.
 *
 * @author Andrea Rainone
 * @version 1.0
 * @since 1.0
 */
public class DialoghiFx implements Dialoghi{

    private static final Logger LOG = LoggerFactory.getLogger(DialoghiFx.class);
    private static final String CSS_FARIS = "/css/faris.css";

    private final Supplier<Stage> ownerSupplier;

    /**
     * Crea il gestore dei dialoghi JavaFX associato allo stage proprietario corrente
     *
     * @param ownerSupplier fornitore dello {@link Stage} proprietario (può essere {@code null})
     */
    public DialoghiFx(Supplier<Stage> ownerSupplier){
        this.ownerSupplier = (ownerSupplier != null) ? ownerSupplier : () -> null;
    }

    @Override
    public void mostraInfo(String titolo, String messaggio){
        eseguiSuFx(() -> creaAlert(Alert.AlertType.INFORMATION, titolo, messaggio).showAndWait());
    }

    @Override
    public void mostraAvviso(String titolo, String messaggio){
        eseguiSuFx(() -> creaAlert(Alert.AlertType.WARNING, titolo, messaggio).showAndWait());
    }

    @Override
    public void mostraErrore(String titolo, String messaggio) {
        eseguiSuFx(() -> creaAlert(Alert.AlertType.ERROR, titolo, messaggio).showAndWait());
    }

    @Override
    public void mostraErrore(Throwable errore){
        if(errore == null){
            mostraErrore("Errore", "Si è verificato un errore imprevisto");
            return;
        }
        LOG.error("Errore applicativo gestito dalla UI", errore);

        if(errore instanceof OfflineModeException){
            mostraAvviso("Modalità offline", messaggioSicuro(errore, "Operazione non disponibile in modalità offline."));
        } else if (errore instanceof SessioneScadutaException) {
            mostraAvviso("Sessione scaduta", messaggioSicuro(errore, "La sessione è scaduta. Effettua nuovamente l'accesso."));
        } else if(errore instanceof ConnessioneServerException){
            mostraAvviso("Server non raggiungibile", messaggioSicuro(errore, "Impossibile contattare il server FARIS. Verifica la connessione"));
        } else if(errore instanceof LLMException llmEx){
            String titolo = llmEx.isTimeout() ? "Timeout assistente AI" : "Assistente AI non disponibile.";
            mostraAvviso(titolo, messaggioSicuro(llmEx, "L'assistente locale non ha completato la risposta"));
        } else if (errore instanceof FarisException){
            mostraErrore("Operazione non completata", messaggioSicuro(errore, "Impossibile completare l'operazione richiesta"));
        }else {
            mostraErrore("Errore imprevisto", "Si è verificato un errore interno. Riprova o consulta i log dell'applicazione");
        }
    }

    @Override
    public boolean chiediConferma(String titolo, String messaggio){
        if(!Platform.isFxApplicationThread()){
            throw new IllegalStateException("chiediConferma deve essere invocato sul JavaFX Application Thread");
        }
        Alert alert = creaAlert(Alert.AlertType.CONFIRMATION, titolo, messaggio);
        ButtonType conferma = new ButtonType("Conferma", ButtonBar.ButtonData.OK_DONE);
        ButtonType annulla = new ButtonType("Annulla", ButtonBar.ButtonData.CANCEL_CLOSE);
        alert.getButtonTypes().setAll(conferma, annulla);

        Optional<ButtonType> esito = alert.showAndWait();
        return esito.isPresent() && esito.get() == conferma;
    }

    private Alert creaAlert(Alert.AlertType tipo, String titolo, String messaggio){
        Alert alert = new Alert(tipo);
        alert.setTitle(titolo);
        alert.setHeaderText(null);
        alert.setContentText(messaggio);

        Stage owner = ownerSupplier.get();
        if(owner != null && owner.isShowing()){
            alert.initOwner(owner);
        }

        DialogPane pane = alert.getDialogPane();
        URL css = getClass().getResource(CSS_FARIS);
        if(css != null){
            pane.getStylesheets().add(css.toExternalForm());
        }
        pane.getStyleClass().add("faris-dialog");
        return alert;
    }

    private void eseguiSuFx(Runnable azione){
        if(Platform.isFxApplicationThread()){
            azione.run();
        }else{
            Platform.runLater(azione);
        }
    }

    private String messaggioSicuro(Throwable errore, String fallback){
        String msg = errore.getMessage();
        return (msg != null && !msg.isBlank()) ? msg : fallback;
    }

}
