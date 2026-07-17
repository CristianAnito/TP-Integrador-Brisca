package ar.edu.unlu.brisca.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

public class Jugador implements Serializable {

    private static final long serialVersionUID = 1L;
    private final UUID id;
    private String nombre;
    private List<Carta> mano = new ArrayList<>();
    private boolean conectado = true;

    public Jugador(String nombre) {
        if (nombre == null || nombre.isBlank()){
            throw new IllegalArgumentException("El nombre del Jugador no puede ser nulo o vacio.");
        }
        this.nombre = nombre;
        this.id = UUID.randomUUID();
    }

    public UUID getId() {
        return id;
    }

    public boolean isConectado() {
        return conectado;
    }

    public void setConectado(boolean conectado) {
        this.conectado = conectado;
    }

    // Recibe una carta y la agrega a la mano del jugador, verificando que no sea nula.
    public void recibirCarta(Carta carta){
        if (carta == null){
            throw new IllegalArgumentException("La carta no puede ser nula.");
        }
        mano.add(carta);
    }

    public String getNombre() {
        return nombre;
    }

    // Se juega una carta de la mano del jugador, eliminándola de la lista de cartas disponibles. Lanza excepciones si la carta no está en la mano o si la mano está vacía.
    public void jugarCarta(Carta carta){
        if (mano.isEmpty()){
            throw new IllegalStateException("El jugador no tiene cartas para jugar.");
        }
        if (carta == null){
            throw new IllegalArgumentException("La carta a jugar no puede ser nulo.");
        }
        if (!mano.contains(carta)){
            throw new IllegalStateException("La carta no forma parte de la mano del jugador");
        }
        mano.remove(carta);
    }

    public List<Carta> getMano() {
        return Collections.unmodifiableList(mano); // Para que no se pueda hacer Jugador.getMano().Clear();
    }

    public boolean isManoCompleta(){
        return mano.size() == 3;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Jugador)) return false;
        Jugador jugador = (Jugador) o;
        return nombre.equals(jugador.nombre);
    }

    @Override
    public int hashCode() {
        return nombre.hashCode();
    }
}