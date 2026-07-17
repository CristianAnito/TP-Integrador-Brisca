package ar.edu.unlu.brisca.model;

import java.io.Serializable;

public class EstadoEvento implements Serializable {

    public enum Tipo{
        PARTIDA_CREADA,
        PARTIDA_INICIADA,
        RONDA_INICIADA,
        CARTA_JUGADA,
        RONDA_FINALIZADA,
        PARTIDA_FINALIZADA,
        PARTIDA_PAUSADA,
        ERROR,
        JUGADOR_DESCONECTADO,
        JUGADOR_CONECTADO,
        CARTA_TRIUNFO_SUSTITUIDA,
        SENIA
    }

    private final Tipo tipo;
    private final Object object;

    public EstadoEvento(Tipo tipo, Object object) {
        this.tipo = tipo;
        this.object = object;
    }

    public Tipo getTipo() {
        return tipo;
    }

    public Object getObject() {
        return object;
    }
}
