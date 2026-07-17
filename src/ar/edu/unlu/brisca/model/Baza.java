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

    // Calcula los puntos de la baza sumando los puntos de cada carta jugada.
    public int calcularPuntos(){
        int puntos = 0;
        for (Jugada jugada : jugadas){
            puntos += jugada.getCarta().getPuntos();
        }
        return puntos;
    }

    // Agrega una jugada a la baza, verificando que no sea nula.
    public void agregarJugada(Jugada jugada){
        if (jugada == null) {
            throw new IllegalArgumentException("La jugada no puede ser nula.");
        }
        jugadas.add(jugada);
    }

    // Devuelve el palo de la carta de salida.
    public Palo getPaloSalida() {
        if (jugadas.isEmpty()) {
            throw new IllegalStateException("La baza está vacía.");
        }
        return jugadas.getFirst().getCarta().getPalo();
    }

    // Verifica si la baza está vacía.
    public boolean isVacia(){
        return jugadas.isEmpty();
    }

    // Determina el jugador ganador de la baza según las reglas del juego, considerando el palo de triunfo y el palo de salida.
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
                cartaGanadora = actual; // Si la carta actual es la ganadora, remplazo
                jugador = jugadas.get(i).getJugador(); // Tomo al jugador de la carta ganadora
            }
        }
        return jugador;
    }

    // Verifica si la carta actual le gana a la carta ganadora según las reglas del juego, considerando el palo de salida y el palo de triunfo.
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

    // Devuelve una lista inmodificable de las jugadas realizadas en la baza.
    public List<Jugada> getJugadas() {
        return Collections.unmodifiableList(jugadas);
    }
}
