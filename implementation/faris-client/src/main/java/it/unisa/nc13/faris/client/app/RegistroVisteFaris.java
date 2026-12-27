package it.unisa.nc13.faris.client.app;

import it.unisa.nc13.faris.client.navigazione.ConfigurazioneVista;
import it.unisa.nc13.faris.client.navigazione.Destinazione;
import it.unisa.nc13.faris.client.navigazione.ModalitaApertura;
import it.unisa.nc13.faris.client.navigazione.RegistroViste;

import java.util.Objects;

/**
 * Mappatura tra le {@link Destinazione} di FARIS e le relative
 * risorse FXML, titoli finestra e modalità di apertura.
 *
 * @author Andrea Rainone
 * @version 1.0
 * @since 1.0
 */
public class RegistroVisteFaris implements RegistroViste {

    @Override
    public ConfigurazioneVista risolvi(Destinazione destinazione){
        Objects.requireNonNull(destinazione, "La destinazione non può essere null");
        return switch (destinazione){

            case Destinazione.Login ignored -> new ConfigurazioneVista(
                    "/view/aut/login.fxml",
                    "FARIS - Login",
                    ModalitaApertura.PRIMARIA
            );

            case Destinazione.Registrazione ignored -> new ConfigurazioneVista(
                    "/view/gu/registrazione.fxml",
                    "FARIS - Registrati",
                    ModalitaApertura.PRIMARIA
            );

            case Destinazione.Bacheca ignored -> new ConfigurazioneVista(
                    "/view/vbn/bacheca.fxml",
                    "FARIS - Bacheca Notizie",
                    ModalitaApertura.PRIMARIA
            );

            case Destinazione.DettaglioNotizia ignored -> new ConfigurazioneVista(
                    "/view/vbn/dettaglioNotizia.fxml",
                    "FARIS - Dettaglio Notizia",
                    ModalitaApertura.PRIMARIA
            );

            case Destinazione.AreaUtente ignored -> new ConfigurazioneVista(
                    "/view/gu/areaUtente.fxml",
                    "FARIS - Profilo e Interessi",
                    ModalitaApertura.PRIMARIA
            );

            case Destinazione.GestioneFonti ignored -> new ConfigurazioneVista(
                    "/view/gsf/gestioneFonti.fxml",
                    "FARIS - Gestione fonti RSS",
                    ModalitaApertura.PRIMARIA
            );

            case Destinazione.ChatAssistente ignored -> new ConfigurazioneVista(
                    "/view/gac/chatAssistente.fxml",
                    "FARIS - Assistente Conversazionale",
                    ModalitaApertura.SECONDARIA_NON_MODALE
            );

            case Destinazione.NotaEsperto nota -> new ConfigurazioneVista(
                    "/view/gne/notaEsperto.fxml",
                    nota.isModifica() ? "Faris - Modifica Nota" : "Faris - Aggiungi Nota",
                    ModalitaApertura.MODALE
            );
        };
    }

}
