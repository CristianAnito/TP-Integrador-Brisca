package ar.edu.unlu.brisca.model;

import ar.edu.unlu.brisca.model.enums.Palo;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Baza implements Serializable {

    private static final long serialVersionUID = 1L;
    private List<Jugada> jugadas = new ArrayList<>();

    // La Baza inicia vacía; las cartas se agregan durante la ronda para mantener encapsulamiento.

    public int calcularPuntos(){
        int puntos = 0;
        for (Jugada jugada : jugadas){
            puntos += jugada.getCarta().getPuntos();
        }
        return puntos;
    }

    public void agregarJugada(Jugada jugada){
        if (jugada == null) {
            throw new IllegalArgumentException("La jugada no puede ser nula.");
        }
        jugadas.add(jugada);
    }

    public Palo getPaloSalida() {
        if (jugadas.isEmpty()) {
            throw new IllegalStateException("La baza está vacía.");
        }
        return jugadas.getFirst().getCarta().getPalo();
    }

    public boolean isVacia(){
        return jugadas.isEmpty();
    }

    public Jugador getGanador(Palo paloTriunfo){
        if (jugadas.isEmpty()) {
            throw new IllegalStateException("No se puede calcular ganador de una baza vacía.");
        }

        Palo paloSalida = getPaloSalida();
        Carta cartaGanadora = jugadas.getFirst().getCarta(); // Defino la primera carta de la baza como la ganadora
        Jugador jugador = jugadas.getFirst().getJugador(); // Tomo el indice de la primera carta ganadora

        for (int i = 1; i < jugadas.size(); i++){ // Reccorro la baza
            Carta actual = jugadas.get(i).getCarta(); // Tomo la segunda carta de la baza para poder realizar la comparacion

            if(leGana(actual, cartaGanadora, paloSalida, paloTriunfo)){
                cartaGanadora = actual; // Si la carta actual es la ganadora, remlazo
                jugador = jugadas.get(i).getJugador(); // Tomo al jugador de la carta ganadora
            }
        }
        return jugador;
    }

    private boolean leGana(Carta actual, Carta cartaGanadora, Palo paloSalida, Palo paloTriunfo){

        // Regla 1: triunfo
        if (actual.getPalo() == paloTriunfo && cartaGanadora.getPalo() != paloTriunfo)
            return true;
        if (actual.getPalo() == paloTriunfo && cartaGanadora.getPalo() == paloTriunfo)
            return actual.getFigura().getJerarquia() > cartaGanadora.getFigura().getJerarquia();

        // Regla 2: Salida
        if (actual.getPalo() == paloSalida && cartaGanadora.getPalo() != paloSalida)
            return true;
        if (actual.getPalo() == paloSalida && cartaGanadora.getPalo() == paloSalida)
            return actual.getFigura().getJerarquia() > cartaGanadora.getFigura().getJerarquia();

        // Regla 3: No es carta triunfo ni carta salida, no puede ganar
        return false;
    }

    public List<Jugada> getJugadas() {
        return Collections.unmodifiableList(jugadas);
    }
}
