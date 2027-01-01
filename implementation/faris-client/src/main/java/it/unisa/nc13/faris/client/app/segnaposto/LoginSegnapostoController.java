package it.unisa.nc13.faris.client.app.segnaposto;

import it.unisa.nc13.faris.client.navigazione.Destinazione;
import it.unisa.nc13.faris.client.navigazione.Dialoghi;
import it.unisa.nc13.faris.client.navigazione.Navigatore;
import it.unisa.nc13.faris.client.per.application.ArchivioPort;
import it.unisa.nc13.faris.common.dto.auth.SessioneDTO;
import it.unisa.nc13.faris.common.exception.FarisException;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;


import java.util.concurrent.atomic.AtomicReference;

/**
 * Controller provvisorio della schermata di accesso per verificare lo scheletro
 * JavaFX prima dell'implementazione del sottosistema {@code AUT}.
 *
 * @author Andrea Rainone
 * @version 1.0
 * @since 1.0
 */

public class LoginSegnapostoController {

    private final ArchivioPort archivioPort;
    private final AtomicReference<SessioneDTO> sessioneCorrente;
    private final Navigatore navigatore;
    private final Dialoghi dialoghi;

    @FXML
    private TextField usernameField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private Label statoLabel;

    public LoginSegnapostoController (ArchivioPort archivioPort, AtomicReference<SessioneDTO> sessioneCorrente, Navigatore navigatore, Dialoghi dialoghi){
        this.archivioPort = archivioPort;
        this.sessioneCorrente = sessioneCorrente;
        this.navigatore = navigatore;
        this.dialoghi = dialoghi;
    }

    @FXML
    private void initialize(){
        usernameField.setText("sabryterm");
        passwordField.setText("sabrina123");
        statoLabel.setText(archivioPort.isOnline() ? "Modalità online attiva" : "Modalità offline attiva");
    }

    @FXML
    private void handleAccedi(){
        String username = usernameField.getText() != null ? usernameField.getText().trim() : "";
        String password = passwordField.getText() != null ? passwordField.getText() : "";

        if(username.isEmpty() || password.isEmpty()){
            dialoghi.mostraAvviso("Campi obbligatori", "Inserisci username e password per accedere.");
            return;
        }


        try{
            SessioneDTO sessione = archivioPort.isOnline()
                    ? archivioPort.loginOnline(username, password)
                    : archivioPort.loginOffline(username, password);
            sessioneCorrente.set(sessione);
            navigatore.vaiA(new Destinazione.Bacheca());
        }catch (FarisException ex){
            dialoghi.mostraErrore(ex);
        }
    }

    @FXML
    private void handleRegistrazione(){
        dialoghi.mostraInfo("In sviluppo", "La schermata di registrazione sarà integrata nel sottosistema GU");
    }

}
