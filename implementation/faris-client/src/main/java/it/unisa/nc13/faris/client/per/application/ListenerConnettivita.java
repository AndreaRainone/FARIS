package it.unisa.nc13.faris.client.per.application;

/**
 * Observer delle transizioni di stato della connettività verso il Server FARIS
 * ({@code UCBC_03}, {@code DG_02}).
 *
 * <p>Consente ai componenti applicativi (es. {@code ArchivioService}, {@code AutenticazioneService},
 * scheduler di copia locale e ViewModel) di reagire alla perdita e al ripristino della rete
 * senza introdurre dipendenze dirette dal sottosistema {@code PER} verso la UI o gli altri sottosistemi.</p>
 *
 * @author Andrea Rainone
 * @version 1.0
 * @since 1.0
 */
public interface ListenerConnettivita {

    /**
     * Invocato quando il client passa dallo stato online allo stato offline
     */
    default void onConnessionePersa(){
        //Implementare i listener interessati solo al ripristino
    }

    /**
     * Invocato quando il controllo periodico in modalità offline rileva nuovamente
     * la raggiungibilità del Server FARIS
     */
    default void onConnessioneRipristinata(){
        //Implementare i listener interessati solo alla perdita
    }

}
