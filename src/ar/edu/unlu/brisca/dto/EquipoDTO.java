package ar.edu.unlu.brisca.dto;

import java.io.Serializable;
import java.util.List;

public class EquipoDTO implements Serializable {
    private static final long serialVersionUID = 1L;
    private final int numero;
    private final int puntos;
    private final List<JugadorDTO> jugadores;

    public EquipoDTO(int numero, int puntos, List<JugadorDTO> jugadores) {
        this.numero = numero;
        this.puntos = puntos;
        this.jugadores = jugadores;
    }

    public int getNumero() { return numero; }
    public int getPuntos() { return puntos; }
    public List<JugadorDTO> getJugadores() { return jugadores; }
}
