package it.unisa.nc13.faris.common.domain;

public enum Ruolo {
    LETTORE,
    ESPERTO;

    /**
     * Converte la rappresentazione booleana del database nel corrispondente valore dell'enum.
     *
     * @param esperto {@code true} per {@link #ESPERTO}, {@code false} per {@link #LETTORE}
     * @return il ruolo corrispondente
     */
    public static Ruolo fromBoolean(boolean esperto){
        return esperto ? ESPERTO : LETTORE;
    }

    /**
     * Converte il ruolo nella rappresentazione booleana prevista dal database.
     *
     * @return {@code true} se {@link #ESPERTO}, {@code false} se {@link #LETTORE}
     */
    public boolean toBoolean(){
        return this == ESPERTO;
    }
}
