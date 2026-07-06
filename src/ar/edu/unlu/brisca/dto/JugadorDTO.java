package ar.edu.unlu.brisca.dto;
import java.io.Serializable;
import java.util.UUID;

public class JugadorDTO implements Serializable {
    private static final long serialVersionUID = 1L;
    private final UUID id;
    private final String nombre;
    private final int cantidadCartas;
    private final boolean esMiTurno;

    public JugadorDTO(UUID id, String nombre, int cantidadCartas, boolean esMiTurno) {
        this.id = id;
        this.nombre = nombre;
        this.cantidadCartas = cantidadCartas;
        this.esMiTurno = esMiTurno;
    }

    public UUID getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public int getCantidadCartas() {
        return cantidadCartas;
    }

    public boolean isEsMiTurno() {
        return esMiTurno;
    }
}

