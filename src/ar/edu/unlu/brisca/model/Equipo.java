package ar.edu.unlu.brisca.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Equipo implements Serializable {

    private static final long serialVersionUID = 1L;
    private int numero;
    private List<Jugador> jugadores = new ArrayList<>();
    private List<Baza> bazasGanadas = new ArrayList<>();

    public Equipo(int numero) {
        this.numero = numero;
    }

    // Agrega un jugador al equipo, verificando que no sea nulo y que no esté ya presente en el equipo.
    public void agregarJugador(Jugador jugador){
        if (jugador == null){
            throw new IllegalArgumentException("El jugador no puede ser nulo.");
        }
        if (jugadores.contains(jugador)) {
            throw new IllegalArgumentException("El jugador ya pertenece al equipo.");
        }

        jugadores.add(jugador);
    }

    // Agrega una baza ganada al equipo, verificando que no sea nula y que no esté vacía.
    public void agregarBaza(Baza baza){
        if (baza == null){
            throw new IllegalArgumentException("La baza no puede ser nula.");
        }
        if (baza.isVacia()){
            throw new IllegalArgumentException("No se puede agregar una baza vacia.");
        }
        bazasGanadas.add(baza);
    }

    // Calcula los puntos del equipo sumando los puntos de todas las bazas ganadas.
    public int calcularPuntos(){
        int puntos = 0;
        for (Baza baza : bazasGanadas){
            puntos += baza.calcularPuntos();
        }
        return puntos;
    }

    public List<Jugador> getJugadores() {
        return Collections.unmodifiableList(jugadores);
    }

    public List<Baza> getBazasGanadas() {
        return Collections.unmodifiableList(bazasGanadas);
    }

    public Jugador getJugador(int posicion) {
        return jugadores.get(posicion);
    }

    public int getNumero() {
        return numero;
    }
}
