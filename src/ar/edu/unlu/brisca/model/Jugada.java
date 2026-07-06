package ar.edu.unlu.brisca.model;

import java.io.Serializable;

public class Jugada implements Serializable {

    private static final long serialVersionUID = 1L;
    private Jugador jugador;
    private Carta carta;

    public Jugada(Jugador jugador, Carta carta) {
        if (jugador == null || carta == null) {
            throw new IllegalArgumentException("Jugador y carta no pueden ser nulos");
        }
        this.jugador = jugador;
        this.carta = carta;
    }


    public Jugador getJugador() {
        return jugador;
    }

    public Carta getCarta() {
        return carta;
    }
}
