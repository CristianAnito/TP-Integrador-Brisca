package ar.edu.unlu.brisca.model;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

public class RegistroRanking implements Serializable {
    private List<String> nombreJugadores;
    private int puntos;
    private LocalDateTime fecha;

    // Constructor de la clase RegistroRanking que inicializa los nombres de los jugadores, los puntos obtenidos y la fecha de creación del registro. La fecha se establece automáticamente al momento de la creación del objeto.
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
