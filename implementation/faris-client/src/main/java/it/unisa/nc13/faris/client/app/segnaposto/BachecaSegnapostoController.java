package it.unisa.nc13.faris.client.app.segnaposto;

import it.unisa.nc13.faris.client.navigazione.Destinazione;
import it.unisa.nc13.faris.client.navigazione.Dialoghi;
import it.unisa.nc13.faris.client.navigazione.Navigatore;
import it.unisa.nc13.faris.client.per.application.ArchivioPort;
import it.unisa.nc13.faris.common.dto.auth.SessioneDTO;
import it.unisa.nc13.faris.common.dto.bacheca.NotaEspertoDTO;
import it.unisa.nc13.faris.common.dto.bacheca.NotiziaDTO;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Controller provvisorio della bacheca notizie per verificare layout, foglio di stile,
 * blocco Nota dell'Esperto e flusso di disconnessione prima del sottosistema {@code VBN}.
 *
 * @author Andrea Rainone
 * @version 1.0
 * @since 1.0
 */
public class BachecaSegnapostoController {

    private final ArchivioPort archivioPort;
    private final AtomicReference<SessioneDTO> sessioneCorrente;
    private final Navigatore navigatore;
    private final Dialoghi dialoghi;

    @FXML
    private Label utenteLabel;

    @FXML
    private Label statoConnessioneLabel;

    @FXML
    private VBox contenitoreNotizie;

    public BachecaSegnapostoController(ArchivioPort archivioPort, AtomicReference<SessioneDTO> sessioneCorrente, Navigatore navigatore, Dialoghi dialoghi) {
        this.archivioPort = archivioPort;
        this.sessioneCorrente = sessioneCorrente;
        this.navigatore = navigatore;
        this.dialoghi = dialoghi;
    }

    @FXML
    private void initialize(){
        SessioneDTO sessione = sessioneCorrente.get();
        if(sessione == null){
            navigatore.chiudiFinestreSecondarie();
            navigatore.vaiA(new Destinazione.Login());
            return;
        }

        utenteLabel.setText(sessione.username() + " (" + sessione.ruolo() + ")");
        aggiornaBadgeConnessione();
        caricaNotizie(sessione.idUtente());
    }

    private void aggiornaBadgeConnessione(){
        boolean online = archivioPort.isOnline();
        statoConnessioneLabel.setText(online ? "Connesso" : "Offline (sola lettura");
        statoConnessioneLabel.getStyleClass().removeAll("badge-online", "badge-offline");
        statoConnessioneLabel.getStyleClass().add(online ? "badge-online" : "badge-offline");
    }

    private void caricaNotizie(Integer idUtente){
        contenitoreNotizie.getChildren().clear();
        List<NotiziaDTO> notizie = archivioPort.getNotizieBacheca(idUtente);

        if(notizie.isEmpty()){
            Label vuoto = new Label("Nessuna notizia disponibile per gli interessi correnti");
            vuoto.getStyleClass().add("testo-secondario");
            contenitoreNotizie.getChildren().add(vuoto);
            return;
        }

        for(NotiziaDTO notizia : notizie){
            contenitoreNotizie.getChildren().add(creaCardNotizia(notizia));
        }
    }

    private VBox creaCardNotizia(NotiziaDTO notizia){
        VBox card = new VBox(8);
        card.getStyleClass().add("card-notizia");

        Label meta = new Label(notizia.nomeSorgente() + " * #" + notizia.tagInteresse());
        meta.getStyleClass().add("meta-notizia");

        Label titolo = new Label(notizia.titolo());
        titolo.getStyleClass().add("titolo-notizia");
        titolo.setWrapText(true);

        Label descrizione = new Label(notizia.descrizione() != null ? notizia.descrizione() : "");
        descrizione.getStyleClass().add("descrizione-notizia");
        descrizione.setWrapText(true);

        card.getChildren().addAll(meta, titolo, descrizione);

        if(notizia.note() != null){
            for(NotaEspertoDTO nota : notizia.note()){
                card.getChildren().add(creaBloccoNotaEsperto(nota));
            }
        }

        return card;
    }

    private VBox creaBloccoNotaEsperto(NotaEspertoDTO nota){
        VBox boxNota = new VBox(4);
        boxNota.getStyleClass().add("nota-esperto-titolo");

        Label intestazione = new Label("Nota dell'esperto * " + nota.autoreUsername());
        intestazione.getStyleClass().add("nota-esperto-titolo");

        Label corpo = new Label(nota.testo());
        corpo.getStyleClass().add("nota-esperto-testo");
        corpo.setWrapText(true);

        boxNota.getChildren().addAll(intestazione, corpo);
        return boxNota;
    }

    @FXML
    private void handleSezioneNonDisponibile(){
        dialoghi.mostraInfo("Sessione in preparazione", "Questa schermata verrà collegata con l'implementazione del relativo sottosistema");
    }

    @FXML
    private void handleDisconnetti(){
        boolean confermato = dialoghi.chiediConferma("Conferma disconnessione", "Vuoi davvero uscire dalla sessione corrente?");
        if(!confermato){
            return;
        }

        SessioneDTO sessione = sessioneCorrente.getAndSet(null);
        if(sessione != null){
            archivioPort.logout(sessione.tokenSessione());
        }
        navigatore.chiudiFinestreSecondarie();
        navigatore.vaiA(new Destinazione.Login());
    }
}
