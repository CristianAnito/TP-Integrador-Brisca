package ar.edu.unlu.brisca.observer;

import ar.edu.unlu.brisca.model.EstadoEvento;

public interface Observador {
    void actualizar(EstadoEvento evento);
}
