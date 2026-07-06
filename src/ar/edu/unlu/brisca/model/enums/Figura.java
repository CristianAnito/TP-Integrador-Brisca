package ar.edu.unlu.brisca.model.enums;

public enum Figura {
    AS(11,10,"AS"), TRES(10,9,"TRES"), REY(4,8,"REY"), CABALLO(3,7,"CABALLO"),
    SOTA(2,6,"SOTA"), SIETE(0,5,"SIETE"), SEIS(0,4,"SEIS"), CINCO(0,3,"CINCO"),
    CUATRO(0,2,"CUATRO"), DOS(0,1,"DOS");

    private int puntos;
    private int jerarquia;
    private String numero;

    Figura(int puntos, int jerarquia, String numero) {
        this.puntos = puntos;
        this.jerarquia = jerarquia;
        this.numero = numero;
    }

    public int getPuntos() {
        return puntos;
    }

    public int getJerarquia() {
        return jerarquia;
    }

    public String getNumero() {
        return numero;
    }
}
