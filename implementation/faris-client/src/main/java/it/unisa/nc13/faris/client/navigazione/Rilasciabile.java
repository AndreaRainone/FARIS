package it.unisa.nc13.faris.client.navigazione;

/**
 * Contratto opzionale per controller che gestiscono risorse attive
 * (es. streaming LLM o polling di sincronizzazione) da rilasciare alla chiusura della vista.
 *
 * @author Andrea Rainone
 * @version 1.0
 * @since 1.0
 */
@FunctionalInterface
public interface Rilasciabile {

    /**
     * Rilascia le risorse allocate dal controller prima della distribuzione della vista
     */
    void rilascia();

}
