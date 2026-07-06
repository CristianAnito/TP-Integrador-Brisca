package ar.edu.unlu.brisca.controller;

import ar.edu.unlu.brisca.dto.EquipoDTO;
import ar.edu.unlu.brisca.dto.JugadorDTO;
import ar.edu.unlu.brisca.model.*;
import java.util.UUID;
import java.rmi.server.UnicastRemoteObject;
import ar.edu.unlu.brisca.model.enums.ModoJuego;
import ar.edu.unlu.brisca.observer.Observable;
import ar.edu.unlu.brisca.observer.Observador;
import ar.edu.unlu.brisca.persistencia.Serializador;
import ar.edu.unlu.rmimvc.cliente.IControladorRemoto;
import ar.edu.unlu.rmimvc.observer.IObservableRemoto;

import java.rmi.RemoteException;
import java.util.ArrayList;
import java.util.List;

public class Controlador implements Observable, IControladorRemoto {
    private IBrisca juego;
    private List<Observador> observadors = new ArrayList<>();
    private Ranking ranking;

    public Controlador() throws RemoteException {
        ranking = Serializador.cargarRanking();

        if (ranking == null) {
            ranking = new Ranking();
        }
    }


    // =========================
    // CREACIÓN DE PARTIDA
    // =========================
    public void crearPartida(ModoJuego modoJuego, List<String> nombreJugadores) {

        try {
            juego.crearPartida(modoJuego, nombreJugadores);
            juego.iniciarPartida();
            juego.jugarRonda();

        } catch (Exception e) {
            // Capturar cualquier excepción (RemoteException, IllegalArgumentException, etc.)
            // y notificar a la vista con el error real
            e.printStackTrace();
            notificar(new EstadoEvento(EstadoEvento.Tipo.ERROR, e.getMessage()));
        }
    }

    public void registrarJugador(String nombre) {
        try {
            juego.registrarJugador(nombre);
        } catch (RemoteException e) {
            throw new RuntimeException(e);
        }
    }

    public List<String> getJugadoresRegistrados() {
        try {
            return juego.getJugadoresRegistrados();
        } catch (RemoteException e) {
            e.printStackTrace();
        }
        return new ArrayList<>();
    }

    // =========================
    // JUEGO
    // =========================
    public void jugarCarta(UUID jugadorId, Carta carta) {
        try {
            juego.jugarCarta(jugadorId, carta);

            if (juego.getBazaActual().getJugadas().size() == juego.getJugadores().size()) {
                juego.finalizarRonda();

                if (juego.isPartidaTerminada()) {
                    juego.finalizarPartida();
                    actualizarRanking();
                } else {
                    // Esperar 2 segundos para que todos los clientes vean las cartas y el ganador de la baza
                    new javax.swing.Timer(2000, e -> {
                        try {
                            juego.repartirCartas();
                            juego.jugarRonda();
                        } catch (RemoteException ex) {
                            ex.printStackTrace();
                        }
                        ((javax.swing.Timer) e.getSource()).stop();
                    }).start();
                }
            }
        } catch (Exception e) {
            notificar(new EstadoEvento(EstadoEvento.Tipo.ERROR, e.getMessage()));
        }
    }

    private void actualizarRanking() {
        try {
            Equipo equipoGanador = juego.getEquipoGanador();

            List<String> nombres = equipoGanador.getJugadores()
                    .stream()
                    .map(Jugador::getNombre)
                    .toList();

            RegistroRanking registro =
                    new RegistroRanking(nombres, equipoGanador.calcularPuntos());

            ranking.agregarRegistro(registro);
            Serializador.guardarRanking(ranking);

        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    public boolean hayPartidaActiva() {
        return juego != null;
    }

    public boolean verificarPartidaTerminada() {
        try {
            return juego != null && juego.isPartidaTerminada();
        } catch (RemoteException e) {
            e.printStackTrace();
        }
        return false;
    }

    // =========================
    // SERIALIZADOR
    // =========================

    public void guardarPartida() {
        try {
            juego.guardarPartida();
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    public void cargarPartida() {
        try {
            juego.cargarPartida();
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    public void quitarObservadorRemoto() {
        try {
            juego.removerObservador(this);
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    public boolean isRondaActiva() {
        try {
            return juego.isRondaActiva();
        } catch (RemoteException e) {
            e.printStackTrace();
        }
        return false;
    }

    // =========================
    // GETTERS
    // =========================

    public Ranking getRanking() {
        return ranking;
    }

    public Jugador getJugadorActual() {
        try {
            if (juego == null || !juego.isRondaActiva()) {
                return null;
            }

            return juego.getJugadores().get(juego.getIndiceJugadorActual());
        } catch (RemoteException e) {
            e.printStackTrace();
        }
        return null;
    }

    public List<Jugada> getJugadas() {
        try {
            return juego.getBazaActual().getJugadas();
        } catch (RemoteException e) {
            e.printStackTrace();
        }
        return null;
    }

    public List<Jugador> getJugadores() {
        try {
            return juego.getJugadores();
        } catch (RemoteException e) {
            e.printStackTrace();
        }
        return null;
    }

    public int getNumeroRonda() {
        try {
            return juego.getNumeroRonda();
        } catch (RemoteException e) {
            e.printStackTrace();
        }
        return 0;
    }

    public Carta getCartaTriunfo() {
        try {
            return juego.getCartaTriunfo();
        } catch (RemoteException e) {
            e.printStackTrace();
        }
        return null;
    }

    public String getCartaTriunfoString() {
        try {
            return juego.getCartaTriunfo().toString();
        } catch (RemoteException e) {
            e.printStackTrace();
        }
        return null;
    }

    public int getIndiceIniciaRonda() {
        try {
            return juego.getIndiceIniciaRonda();
        } catch (RemoteException e) {
            e.printStackTrace();
        }
        return 0;
    }

    public int getIndiceJugadorActual() {
        try {
            return juego.getIndiceJugadorActual();
        } catch (RemoteException e) {
            e.printStackTrace();
        }
        return 0;
    }

    public List<Equipo> getEquipos() {
        try {
            return juego.getEquipos();
        } catch (RemoteException e) {
            e.printStackTrace();
        }
        return null;
    }

    public Baza getBazaActual() {
        try {
            return juego.getBazaActual();
        } catch (RemoteException e) {
            e.printStackTrace();
        }

        return null;
    }

    public List<JugadorDTO> getJugadoresDTO() {
        try {
            List<Jugador> jugadores = juego.getJugadores();
            int indiceActual = juego.getIndiceJugadorActual();
            List<JugadorDTO> dtos = new ArrayList<>();

            for (int i = 0; i < jugadores.size(); i++) {
                Jugador j = jugadores.get(i);
                dtos.add(new JugadorDTO(
                        j.getId(),
                        j.getNombre(),
                        j.getMano().size(),
                        i == indiceActual
                ));
            }
            return dtos;
        } catch (RemoteException e) {
            e.printStackTrace();
        }
        return null;
    }

    public List<EquipoDTO> getEquiposDTO() {
        try {
            List<Equipo> equipos = juego.getEquipos();
            int indiceActual = juego.getIndiceJugadorActual();
            List<EquipoDTO> equiposDTO = new ArrayList<>();
            List<Jugador> jugadoresGlobales = juego.getJugadores();

            for (Equipo e : equipos) {
                List<JugadorDTO> jugadoresDTO = new ArrayList<>();
                for (Jugador j : e.getJugadores()) {
                    int indiceJugador = jugadoresGlobales.indexOf(j);
                    jugadoresDTO.add(new JugadorDTO(
                            j.getId(),
                            j.getNombre(),
                            j.getMano().size(),
                            indiceJugador == indiceActual
                    ));
                }
                equiposDTO.add(new EquipoDTO(e.getNumero(), e.calcularPuntos(), jugadoresDTO));
            }
            return equiposDTO;
        } catch (RemoteException e) {
            e.printStackTrace();
        }
        return null;
    }

    public List<Carta> getMisCartas(UUID id) {
        try {
            return juego.getMano(id);
        } catch (RemoteException e) {
            e.printStackTrace();
        }
        return null;
    }

    // =========================
    // OBSERVABLE (CONTROLADOR → VISTAS)
    // =========================
    @Override
    public void agregarObservador(Observador o) {
        observadors.add(o);
    }

    @Override
    public void quitarObservador(Observador o) {
        observadors.remove(o);
    }

    public List<String> getNombresJugadoresPartida() {
        try {
            return juego.getNombresJugadoresPartida();
        } catch (RemoteException e) {
            e.printStackTrace();
        }
        return new ArrayList<>();
    }

    public void confirmarPresencia(String nombre) {
        try {
            juego.confirmarPresencia(nombre);
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    public boolean isPartidaCompleta() {
        try {
            return juego.isPartidaCompleta();
        } catch (RemoteException e) {
            e.printStackTrace();
        }
        return false;
    }

    @Override
    public void notificar(EstadoEvento evento) {
        for (Observador observador : observadors){
            observador.actualizar(evento);
        }
    }

    // =========================
    // INYECCIÓN DEL MODELO REMOTO
    // =========================
    @Override
    public <T extends IObservableRemoto> void setModeloRemoto(T modeloRemoto) throws RemoteException {
        this.juego = (IBrisca) modeloRemoto;
    }

    // =========================
    // OBSERVER REMOTO (MODELO → CONTROLADOR)
    // =========================
    @Override
    public void actualizar(IObservableRemoto modelo, Object evento) throws RemoteException {
        EstadoEvento estado = (EstadoEvento) evento;

        // Primero notificamos siempre a la vista para que se entere de todo
        notificar(estado);
    }
}
