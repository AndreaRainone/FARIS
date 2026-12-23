package it.unisa.nc13.faris.client.mock;

import it.unisa.nc13.faris.common.dto.chat.MessaggioChatDTO;
import it.unisa.nc13.faris.common.exception.LLMException;
import it.unisa.nc13.faris.client.gac.application.LLMPort;

import java.util.List;
import java.util.function.Consumer;

/**
 * Implementazione in-memory di {@link LLMPort} per sviluppare {@code GAC}
 * senza dipendere da Ollama
 */
public class FakeLLMPort implements LLMPort{

    private volatile boolean disponibile = true;

    public void setDisponibile(boolean disponibile){
        this.disponibile = disponibile;
    }

    @Override
    public boolean isDisponibile(){
        return disponibile;
    }

    @Override
    public void generaRisposta(String prompt, String contesto, List<MessaggioChatDTO> storico, Consumer<String> onChunk){
        if(!disponibile){
            throw new LLMException("Motore LLM locale non disponibile", null);
        }
        if(onChunk != null){
            onChunk.accept("Risposta simulata per: " + prompt);
        }
    }

    @Override
    public void interrompiGenerazione(){
        //Nessuna operazione nel fake sincrono
    }

}
