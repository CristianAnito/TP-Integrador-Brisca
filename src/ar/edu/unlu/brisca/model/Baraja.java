package ar.edu.unlu.brisca.model;

import ar.edu.unlu.brisca.model.enums.Figura;
import ar.edu.unlu.brisca.model.enums.Palo;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Baraja implements Serializable {

    private static final long serialVersionUID = 1L;
    // La clase Baraja encapsula la creación y administración del mazo, delegando las reglas del juego al controlador.
    private List<Carta> cartas = new ArrayList<>();

    // La baraja se genera a partir de los valores definidos en los enumerados Palo y Figura, garantizando la creación de las 40 cartas reglamentarias.
    public Baraja() {
        for (Palo palo : Palo.values()){
            for (Figura figura : Figura.values()){
                Carta carta = new Carta(palo,figura);
                cartas.add(carta);
            }
        }
    }

    // Baraja las cartas del mazo.
    public void barajar(){
        Collections.shuffle(cartas);
    }

    // Roba una carta del mazo, eliminándola de la lista de cartas disponibles. Si no quedan cartas, lanza una excepción.   
    public Carta robarCarta(){
        if (cartas.isEmpty()){
            throw new IllegalStateException("No quedan cartas por repartir.");
        }
        return cartas.removeFirst();
    }

    public boolean hayCartas(){
        return !cartas.isEmpty();   // “Hay cartas” = la lista NO está vacía
    }

    public List<Carta> getCartas() {
        return Collections.unmodifiableList(cartas);
    }
}
