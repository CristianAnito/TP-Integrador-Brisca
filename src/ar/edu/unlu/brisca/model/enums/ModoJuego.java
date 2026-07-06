package ar.edu.unlu.brisca.model.enums;

public enum ModoJuego {
    UNO_VS_UNO(2, 2), UNO_VS_UNO_VS_UNO(3,3), DOS_VS_DOS(2,4), TRES_VS_TRES(3,6);

    private int cantidadEquipos;
    private int cantidadJugadores;

    ModoJuego(int cantidadEquipos, int cantidadJugadores) {
        this.cantidadEquipos = cantidadEquipos;
        this.cantidadJugadores = cantidadJugadores;
    }

    public int getCantidadEquipos() {
        return cantidadEquipos;
    }

    public int getCantidadJugadores() {
        return cantidadJugadores;
    }
}
