package it.unisa.nc13.faris.client.navigazione;

import java.util.Objects;

/**
 * Descrittore grafico di una vista JavaFX associata a una {@link Destinazione}.
 *
 * @param percorsoFXML percorso della risorsa FXML
 * @param titolo       titolo da assegnare alla finestra
 * @param modalita     modalità di apertura della finestra
 * @author Andrea Rainone
 * @version 1.0
 * @since 1.0
 */
public record ConfigurazioneVista(
        String percorsoFXML,
        String titolo,
        ModalitaApertura modalita
) {

    public ConfigurazioneVista {
        if(percorsoFXML == null || percorsoFXML.isBlank()){
            throw new IllegalArgumentException("Il percorso dell'fxml non può essere null o vuoto");
        }
        if(titolo == null || titolo.isBlank()){
            throw new IllegalArgumentException("Il titolo non può essere nullo o vuoto");
        }
        Objects.requireNonNull(modalita, "La modalità non può essere null");
    }


}
