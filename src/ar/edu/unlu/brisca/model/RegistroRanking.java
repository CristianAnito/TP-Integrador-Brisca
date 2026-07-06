package ar.edu.unlu.brisca.model;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

public class RegistroRanking implements Serializable {
    private List<String> nombreJugadores;
    private int puntos;
    private LocalDateTime fecha;

    public RegistroRanking(List<String> nombreJugadores, int puntos) {
        this.nombreJugadores = nombreJugadores;
        this.puntos = puntos;
        this.fecha = LocalDateTime.now();
    }

    public List<String> getNombreJugadores() {
        return nombreJugadores;
    }

    public int getPuntos() {
        return puntos;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }
}
