package ar.edu.unlu.brisca.model;

import ar.edu.unlu.brisca.model.enums.EstadoPartida;
import ar.edu.unlu.brisca.model.enums.ModoJuego;
import ar.edu.unlu.brisca.model.enums.Palo;
import ar.edu.unlu.rmimvc.observer.IObservableRemoto;

import java.rmi.RemoteException;
import java.util.List;
import java.util.UUID;

public interface IBrisca extends IObservableRemoto {

    void crearPartida(ModoJuego modoJuego, List<String> nombreJugadores) throws RemoteException;

    void registrarJugador(String nombre) throws RemoteException;

    List<String> getJugadoresRegistrados() throws RemoteException;

    List<Carta> getMano(UUID jugadorId) throws RemoteException;

    void validarModo(ModoJuego modoJuego, List<String> nombreJugadores) throws RemoteException;

    void crearEquipos(ModoJuego modoJuego, List<String> nombreJugadores) throws RemoteException;

    // Para obtener una lista de los jugadores, en orden cruzado: E1J1, E2J1, E1J2, E2J2
    void obtenerJugadores(ModoJuego modoJuego) throws RemoteException;

    // Este metodo es para cuando inicia el juego, donde se reparten las tres cartas a cada jugador y se define la carta de triunfo
    void iniciarPartida() throws RemoteException;

    void jugarRonda() throws RemoteException;

    void jugarCarta(UUID jugadorId, Carta carta) throws RemoteException;

    Jugador finalizarRonda() throws RemoteException;

    void avanzarRonda() throws RemoteException;

    // Reparto una carta a cada jugador en cada ronda nueva, empezando por el que gano la baza en la ronda anterior.
    void repartirCartas() throws RemoteException;

    boolean isPartidaTerminada() throws RemoteException;

    boolean isPartidaEnCurso() throws RemoteException;

    void finalizarPartida() throws RemoteException;

    List<Equipo> getEquipos() throws RemoteException;

    List<Jugador> getJugadores() throws RemoteException;

    Palo getPaloTriunfo() throws RemoteException;

    Baraja getBaraja() throws RemoteException;

    Carta getCartaTriunfo() throws RemoteException;

    int getIndiceIniciaRonda() throws RemoteException;

    int getIndiceJugadorActual() throws RemoteException;

    Baza getBazaActual() throws RemoteException;

    boolean isRondaActiva() throws RemoteException;

    Equipo getEquipoGanador() throws RemoteException;

    EstadoPartida getEstadoPartida() throws RemoteException;

    int getNumeroRonda() throws RemoteException;

    void guardarPartida() throws RemoteException;

    void cargarPartida() throws RemoteException;

    void sustituirCartaTriunfo(String nombreJugador, Carta cartaMano) throws RemoteException;

    void setJugadorDesconectado(String nombreJugador) throws RemoteException;

    List<String> getNombresJugadoresPartida() throws RemoteException;

    void confirmarPresencia(String nombre) throws RemoteException;

    void retirarPresencia(String nombre) throws RemoteException;

    boolean isPartidaCompleta() throws RemoteException;

    void desregistrarJugador(String nombre) throws RemoteException;

    void enviarSenia(Senia senia) throws RemoteException;
}
