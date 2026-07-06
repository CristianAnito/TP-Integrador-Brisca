package ar.edu.unlu.brisca.observer;

import ar.edu.unlu.brisca.model.EstadoEvento;

public interface Observable {
    void agregarObservador(Observador o);
    void quitarObservador(Observador o);
    void notificar(EstadoEvento evento);
}
