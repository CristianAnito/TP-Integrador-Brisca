package ar.edu.unlu.brisca.model;

import ar.edu.unlu.brisca.model.enums.Figura;
import ar.edu.unlu.brisca.model.enums.Palo;

import java.io.Serializable;
import java.util.Objects;

public class Carta implements Serializable {

    private static final long serialVersionUID = 1L;
    private Palo palo;
    private Figura figura;

    public Carta(Palo palo, Figura figura) {
        this.palo = palo;
        this.figura = figura;
    }

    public Palo getPalo() {
        return palo;
    }

    public Figura getFigura() {
        return figura;
    }

    public int getPuntos() {
        return figura.getPuntos();
    }

    public String toString(){
        return getFigura().getNumero() + " de " + getPalo();
    }

    public String getRutaImagen(){

        String nombreFigura = figura.getNumero().toLowerCase(); // Obtiene el numero/nombre de la figura y lo convierte todoo en minusculas
        nombreFigura = nombreFigura.substring(0,1).toUpperCase() + nombreFigura.substring(1); // Toma la primera letra, la convierte en mayuscula y luego la concatena con el resto de caracteres

        String nombrePalo = palo.name().toLowerCase();
        nombrePalo = nombrePalo.substring(0,1).toUpperCase() + nombrePalo.substring(1);

        return "/ar/edu/unlu/brisca/cartas/" + nombreFigura + "_" + nombrePalo + ".jfif";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Carta)) return false;
        Carta carta = (Carta) o;
        return figura == carta.figura && palo == carta.palo;
    }

    @Override
    public int hashCode() {
        return Objects.hash(figura, palo);
    }

}
