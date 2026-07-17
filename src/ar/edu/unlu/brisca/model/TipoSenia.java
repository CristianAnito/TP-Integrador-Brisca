package ar.edu.unlu.brisca.model;

public enum TipoSenia {
    AS_TRIUNFO("Alzar los ojos: As de triunfo"),
    TRES_TRIUNFO("Guiñar un ojo: Tres de triunfo"),
    REY_TRIUNFO("Extender los labios: Rey de triunfo"),
    CABALLO_TRIUNFO("Torcer los labios a la derecha: Caballo de triunfo"),
    SOTA_TRIUNFO("Sacar la lengua: Sota de triunfo"),
    BRISCAS("Torcer la cabeza: tengo Briscas"),
    SIN_TRIUNFO("Cerrar los ojos: no tengo triunfo"),
    PEDIR_CARTA_VALOR("Soplar: juega carta de valor sin brisca"),
    PREGUNTAR_CARTAS("Mirar fijamente: ¿qué cartas tenés?");

    private final String descripcion;
    TipoSenia(String descripcion) { this.descripcion = descripcion; }
    public String getDescripcion() { return descripcion; }
}
