package ar.edu.unlu.brisca.model;

import java.io.Serializable;
import java.util.UUID;

public class Senia implements Serializable {
    private static final long serialVersionUID = 1L;
    private final UUID emisorId;
    private final TipoSenia tipo;

    public Senia(UUID emisorId, TipoSenia tipo) {
        this.emisorId = emisorId;
        this.tipo = tipo;
    }

    public UUID getEmisorId() { return emisorId; }
    public TipoSenia getTipo() { return tipo; }
}
