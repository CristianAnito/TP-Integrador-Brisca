package ar.edu.unlu.brisca.model;

import ar.edu.unlu.brisca.model.enums.EstadoPartida;
import ar.edu.unlu.brisca.model.enums.Figura;
import ar.edu.unlu.brisca.model.enums.ModoJuego;
import ar.edu.unlu.brisca.model.enums.Palo;
import ar.edu.unlu.brisca.observer.Observador;
import ar.edu.unlu.brisca.persistencia.Serializador;
import ar.edu.unlu.rmimvc.observer.ObservableRemoto;

import java.io.Serializable;
import java.rmi.RemoteException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

public class Brisca extends ObservableRemoto implements Serializable, IBrisca {

    private static final long serialVersionUID = 1L;
    private List<Equipo> equipos = new ArrayList<>();
    private List<Jugador> jugadores = new ArrayList<>();
    private List<String> jugadoresConectadosAPartida = new ArrayList<>();
    private int numeroRonda;
    private Palo paloTriunfo;
    private Baraja baraja;
    private Carta cartaTriunfo;
    private int indiceIniciaRonda; // Cambia en cada ronda
    private int indiceJugadorActual; // Cambia en cada turno
    private Baza bazaActual;
    private boolean rondaActiva;
    private Equipo equipoGanador;
    private EstadoPartida estadoPartida;
    private List<String> jugadoresRegistrados = new ArrayList<>();

    public Brisca() {
        this.indiceIniciaRonda = 0;
        this.rondaActiva = false;
        this.baraja = new Baraja();
        this.estadoPartida = EstadoPartida.PARTIDA_NO_INICIADA;
        this.numeroRonda = 0;
        this.bazaActual = new Baza();
    }

    // Carga una partida previamente guardada desde el almacenamiento persistente. Si no hay partida guardada, lanza una excepción. Actualiza el estado interno del juego con los datos cargados y notifica a los observadores sobre la reanudación de la partida.
    @Override
    public synchronized void cargarPartida() throws RemoteException {
        Brisca partidaCargada = Serializador.cargarPartida();

        if (partidaCargada == null) {
            throw new IllegalStateException("No hay partida para cargar.");
        }

        this.equipos = partidaCargada.equipos;
        this.jugadores = partidaCargada.jugadores;
        this.numeroRonda = partidaCargada.numeroRonda;
        this.paloTriunfo = partidaCargada.paloTriunfo;
        this.baraja = partidaCargada.baraja;
        this.cartaTriunfo = partidaCargada.cartaTriunfo;
        this.indiceIniciaRonda = partidaCargada.indiceIniciaRonda;
        this.indiceJugadorActual = partidaCargada.indiceJugadorActual;
        this.bazaActual = partidaCargada.bazaActual;
        this.rondaActiva = partidaCargada.rondaActiva;
        this.equipoGanador = partidaCargada.equipoGanador;
        this.estadoPartida = EstadoPartida.PARTIDA_EN_CURSO;
        
        // === DIAGNÓSTICO ===
        System.out.println("[SERVER cargarPartida] rondaActiva=" + this.rondaActiva
            + " bazaActual.hash=" + System.identityHashCode(this.bazaActual)
            + " jugadas=" + this.bazaActual.getJugadas().size()
            + " numeroRonda=" + this.numeroRonda);
        // === FIN DIAGNÓSTICO ===

        // Fix: Repopulate jugadoresRegistrados from the loaded game data
        this.jugadoresRegistrados.clear();
        for (Jugador j : jugadores) {
            this.jugadoresRegistrados.add(j.getNombre());
        }
        
        notificarObservadores(
                new EstadoEvento(EstadoEvento.Tipo.PARTIDA_INICIADA, cartaTriunfo)
        );
    }

    // Guarda el estado actual de la partida en el almacenamiento persistente y cambia el estado de la partida a "PARTIDA_PAUSADA". Limpia las listas de jugadores registrados y conectados, y notifica a los observadores sobre la pausa de la partida.
    @Override
    public synchronized void guardarPartida() throws RemoteException {
        if (rondaActiva && !bazaActual.isVacia()) {
            throw new IllegalStateException(
                "No se puede guardar con cartas ya jugadas en la mesa. Esperá a que termine la baza actual.");
        }
        this.estadoPartida = EstadoPartida.PARTIDA_PAUSADA;
        Serializador.guardarPartida(this);
        jugadoresRegistrados.clear();
        jugadoresConectadosAPartida.clear();
        notificarObservadores(new EstadoEvento(EstadoEvento.Tipo.PARTIDA_PAUSADA, null));
    }
    
    // Para saber si la partida esta en curso, es decir, si se ha iniciado y no se ha finalizado.
    @Override
    public boolean isPartidaEnCurso() throws RemoteException {
        return estadoPartida == EstadoPartida.PARTIDA_EN_CURSO;
    }

    // Desregistrar un jugador de la lista de jugadores registrados y notificar a los observadores sobre el cambio en la lista de jugadores conectados.
    @Override
    public void desregistrarJugador(String nombre) throws RemoteException {
        jugadoresRegistrados.remove(nombre);
        notificarObservadores(new EstadoEvento(EstadoEvento.Tipo.JUGADOR_CONECTADO, new ArrayList<>(jugadoresRegistrados)));
    }

    // Crear una nueva partida con el modo de juego y los nombres de los jugadores proporcionados. Reinicia el estado del juego, valida el modo de juego y la cantidad de jugadores, crea los equipos y obtiene la lista de jugadores en orden cruzado. Notifica a los observadores sobre la creación de la partida.
    @Override
    public void crearPartida(ModoJuego modoJuego, List<String> nombreJugadores) throws RemoteException {
        reiniciarEstado();
        validarModo(modoJuego, nombreJugadores);
        crearEquipos(modoJuego, nombreJugadores);
        obtenerJugadores(modoJuego);
        notificarObservadores(new EstadoEvento(EstadoEvento.Tipo.PARTIDA_CREADA, null));
    }

    // Reinicia el estado interno del juego, limpiando las listas de equipos y jugadores, reiniciando los contadores y estados de la partida, y creando una nueva baraja. Este método se utiliza para preparar el juego para una nueva partida.
    private void reiniciarEstado() {
        equipos.clear();
        jugadores.clear();

        numeroRonda = 0;
        paloTriunfo = null;
        cartaTriunfo = null;
        bazaActual = new Baza();

        indiceIniciaRonda = 0;
        indiceJugadorActual = 0;

        rondaActiva = false;
        equipoGanador = null;

        baraja = new Baraja();

        estadoPartida = EstadoPartida.PARTIDA_NO_INICIADA;
        jugadoresConectadosAPartida.clear();
    }

    // Valida el modo de juego y la cantidad de jugadores proporcionados. Lanza una excepción si la cantidad de jugadores no coincide con la requerida por el modo de juego.
    @Override
    public void validarModo(ModoJuego modoJuego, List<String> nombreJugadores) throws RemoteException {
        if (nombreJugadores.size() != modoJuego.getCantidadJugadores()) { // comparo si la cantidad de jugadores que ingreso por parametros es igual a la definida en el modo de juego.
            throw new IllegalArgumentException("La cantidad de jugadores es incorrecta.");
        }
    }

    @Override
    public void crearEquipos(ModoJuego modoJuego, List<String> nombreJugadores) throws RemoteException {

        //primero creo los equipos de forma dinamica
        for (int i = 0; i < modoJuego.getCantidadEquipos(); i++) {
            equipos.add(new Equipo(i + 1));
        }

        // creo los jugadores y los agrego al equipo correspondiente
        for (int i = 0; i < nombreJugadores.size(); i++) {
            Jugador jugador = new Jugador(nombreJugadores.get(i)); // Crea una nueva instancia de Jugador con el nombre en la posición. Cada iteración crea un jugador distinto
            Equipo equipo = equipos.get(i % equipos.size());  // Determina a qué equipo asignar al jugador, i % equipos.size() permite repartir los jugadores de forma alternada
            equipo.agregarJugador(jugador);
        }
    }

    // Para obtener una lista de los jugadores, en orden cruzado: E1J1, E2J1, E1J2, E2J2
    @Override
    public void obtenerJugadores(ModoJuego modoJuego) throws RemoteException {
        jugadores.clear(); //por si se llama otra vez por error.
        int jugadoresPorEquipo = equipos.getFirst().getJugadores().size(); //tomamos el tamaño de un equipo como referencia.

        for (int i = 0; i < jugadoresPorEquipo; i++) { // El indice ira de 0 hasta el tamaño de jugadores que hay en un equipo.
            for (Equipo equipo : equipos) {
                jugadores.add(equipo.getJugador(i));
            }
        }
    }

    // Este metodo es para cuando inicia el juego, donde se reparten las tres cartas a cada jugador y se define la carta de triunfo
    @Override
    public void iniciarPartida() throws RemoteException {
        estadoPartida = EstadoPartida.PARTIDA_EN_CURSO;
        baraja.barajar();

        for (int i = 0; i < 3; i++) {    // reparto tres cartas a cada jugador
            for (Jugador jugador : jugadores) {
                jugador.recibirCarta(baraja.robarCarta());
            }
        }

        cartaTriunfo = baraja.robarCarta();
        paloTriunfo = cartaTriunfo.getPalo();

        notificarObservadores(new EstadoEvento(EstadoEvento.Tipo.PARTIDA_INICIADA, cartaTriunfo));
    }

    @Override
    public synchronized void jugarRonda() throws RemoteException {
        if (rondaActiva) {
            throw new IllegalStateException("Ya hay una ronda en curso.");
        }
        if (estadoPartida != EstadoPartida.PARTIDA_EN_CURSO) {
            throw new IllegalStateException("La partida no esta en curso.");
        }
        rondaActiva = true;
        bazaActual = new Baza(); // se crea una nueva baza en cada ronda
        
        // === DIAGNÓSTICO ===
        System.out.println("[SERVER jugarRonda] nueva bazaActual.hash=" + System.identityHashCode(bazaActual)
            + " numeroRonda=" + (numeroRonda + 1));
        // === FIN DIAGNÓSTICO ===
        
        indiceJugadorActual = indiceIniciaRonda; // se define que el indice del jugador actual al inicio de la ronda, sera igual al indice de quien inicia la ronda.
        numeroRonda++;

        notificarObservadores(new EstadoEvento(EstadoEvento.Tipo.RONDA_INICIADA, indiceJugadorActual));
    }

    @Override
    public synchronized void jugarCarta(UUID jugadorId, Carta carta) throws RemoteException {
        // Validaciones
        if (!rondaActiva) {
            throw new IllegalStateException("No hay una ronda activa.");
        }

        // Verifico que el jugador que intenta jugar la carta sea el jugador actual
        Jugador jugadorReal = jugadores.stream()
                .filter(j -> j.getId().equals(jugadorId))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Jugador no encontrado"));

        // Si el jugador que intenta jugar la carta no es el jugador actual, lanzo una excepción.
        if (!jugadorReal.equals(jugadores.get(indiceJugadorActual))) {
            throw new IllegalStateException("No es el turno");
        }

        // Se juega la carta, se crea la jugada y se añade a la baza.
        jugadorReal.jugarCarta(carta);
        Jugada jugada = new Jugada(jugadorReal, carta);
        bazaActual.agregarJugada(jugada);

        // === DIAGNÓSTICO ===
        System.out.println("[SERVER jugarCarta] jugador=" + jugadorReal.getNombre()
            + " carta=" + carta + " bazaActual.hash=" + System.identityHashCode(bazaActual)
            + " jugadas.size()=" + bazaActual.getJugadas().size());
        // === FIN DIAGNÓSTICO ===

        // Esto es para avanzar al siguiente jugador, si llego al final de la lista, empieza en 0, osea da la vuelta.
        indiceJugadorActual = (indiceJugadorActual + 1) % jugadores.size();

        notificarObservadores(new EstadoEvento(EstadoEvento.Tipo.CARTA_JUGADA, jugada));
    }

    @Override
    public synchronized Jugador finalizarRonda() throws RemoteException {
        // Calculo al ganador de la baza
        Jugador ganador = bazaActual.getGanador(paloTriunfo);

        // === DIAGNÓSTICO ===
        System.out.println("[SERVER finalizarRonda] bazaActual.hash=" + System.identityHashCode(bazaActual)
            + " ganador=" + ganador.getNombre());
        // === FIN DIAGNÓSTICO ===

        // Recorro los equipos en busqueda de a que equipo pertenece el jugador ganador y a ese equipo añado la baza.
        for (Equipo equipo : equipos) {
            if (equipo.getJugadores().contains(ganador)) { // Si la lista de jugadores del equipo, contiene al ganador, le agrego la baza a ese equipo
                equipo.agregarBaza(bazaActual);
                break;
            }
        }

        // Defino quien sera el siguiente que inicie la ronda.
        indiceIniciaRonda = jugadores.indexOf(ganador);
        rondaActiva = false;

        notificarObservadores(new EstadoEvento(EstadoEvento.Tipo.RONDA_FINALIZADA, ganador));

        return ganador;
    }

    @Override
    public synchronized void avanzarRonda() throws RemoteException {
        if (rondaActiva) {
            return; // otra llamada concurrente ya avanzó
        }
        if (isPartidaTerminada()) {
            finalizarPartida();
        } else {
            repartirCartas();
            jugarRonda();
        }
    }

    // Reparto una carta a cada jugador en cada ronda nueva, empezando por el que gano la baza en la ronda anterior.
    @Override
    public synchronized void repartirCartas() throws RemoteException {
        if (baraja.getCartas().size() < jugadores.size()) {
            return;
        }
        if (estadoPartida != EstadoPartida.PARTIDA_EN_CURSO) {
            throw new IllegalStateException("La partida no esta en curso.");
        }
        if (rondaActiva) {
            throw new IllegalStateException("Ronda en curso, no se puede repartir en este momento.");
        }

        int indice = indiceIniciaRonda;
        for (int i = 0; i < jugadores.size(); i++) {
            Jugador jugador = jugadores.get(indice);
            if (!jugador.isManoCompleta()) {
                jugador.recibirCarta(baraja.robarCarta());
            }
            indice = (indice + 1) % jugadores.size();
        }
    }

    @Override
    public boolean isPartidaTerminada() throws RemoteException {
        for (Jugador jugador : jugadores) {
            if (!jugador.getMano().isEmpty()) { // Verifico si la mano del jugador no esta vacia.
                return false;
            }
        }
        return true;
    }

    @Override
    public void finalizarPartida() throws RemoteException {
        if (estadoPartida == EstadoPartida.PARTIDA_FINALIZADA) {
            return;
        }
        // Me va a devolver el equipo que gano la partida.
        equipoGanador = equipos.getFirst();
        int puntosGanador = equipoGanador.calcularPuntos();

        for (Equipo equipo : equipos) {
            int puntos = equipo.calcularPuntos();
            if (puntos > puntosGanador) {
                equipoGanador = equipo;
                puntosGanador = puntos;
            }
        }
        estadoPartida = EstadoPartida.PARTIDA_FINALIZADA;

        // Persistir Ranking
        Ranking ranking = Serializador.cargarRanking();
        if (ranking == null) {
            ranking = new Ranking();
        }

        List<String> nombres = equipoGanador.getJugadores()
                .stream()
                .map(Jugador::getNombre)
                .toList();

        ranking.agregarRegistro(new RegistroRanking(nombres, equipoGanador.calcularPuntos()));
        Serializador.guardarRanking(ranking);

        // Limpiar jugadores para permitir nuevo registro
        jugadoresRegistrados.clear();
        jugadoresConectadosAPartida.clear();

        notificarObservadores(new EstadoEvento(EstadoEvento.Tipo.PARTIDA_FINALIZADA, equipoGanador));
    }

    @Override
    public List<Equipo> getEquipos() throws RemoteException {
        return equipos;
    }

    @Override
    public List<Jugador> getJugadores() throws RemoteException {
        return jugadores;
    }

    @Override
    public void sustituirCartaTriunfo(String nombreJugador, Carta cartaMano) throws RemoteException {
        // Validar que la partida esté en curso y no sea el último turno (baraja vacía)
        if (estadoPartida != EstadoPartida.PARTIDA_EN_CURSO) {
            throw new IllegalStateException("La partida no está en curso.");
        }
        if (baraja.getCartas().isEmpty()) {
            throw new IllegalStateException("No se puede sustituir en el último turno.");
        }

        Jugador jugador = jugadores.stream()
                .filter(j -> j.getNombre().equals(nombreJugador))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Jugador no encontrado."));

        // Validar la regla: Solo se puede sustituir si es un 7 o un 2 de triunfo,
        // y la carta de triunfo en mesa es una carta con valor (AS, TRES, REY, CABALLO, SOTA)
        boolean esCartaValor = cartaTriunfo.getFigura() == Figura.AS || cartaTriunfo.getFigura() == Figura.TRES ||
                cartaTriunfo.getFigura() == Figura.REY || cartaTriunfo.getFigura() == Figura.CABALLO ||
                cartaTriunfo.getFigura() == Figura.SOTA;

        if (esCartaValor && cartaMano.getFigura() != Figura.SIETE) {
            throw new IllegalStateException("Solo puede sustituir el Siete si la carta de triunfo es una carta de valor.");
        }
        if (!esCartaValor && cartaMano.getFigura() != Figura.DOS) {
            throw new IllegalStateException("Solo puede sustituir el Dos si la carta de triunfo no es de valor.");
        }
        if (cartaMano.getPalo() != paloTriunfo) {
            throw new IllegalStateException("La carta de la mano debe ser del palo de triunfo.");
        }
        if (!jugador.getMano().contains(cartaMano)) {
            throw new IllegalArgumentException("El jugador no tiene esa carta.");
        }

        // Realizar intercambio
        Carta cartaAux = cartaTriunfo;
        cartaTriunfo = cartaMano;
        jugador.jugarCarta(cartaMano);
        jugador.recibirCarta(cartaAux);

        notificarObservadores(new EstadoEvento(EstadoEvento.Tipo.CARTA_TRIUNFO_SUSTITUIDA, cartaTriunfo));
    }

    @Override
    public Palo getPaloTriunfo() throws RemoteException {
        return paloTriunfo;
    }

    @Override
    public Baraja getBaraja() throws RemoteException {
        return baraja;
    }

    @Override
    public Carta getCartaTriunfo() throws RemoteException {
        return cartaTriunfo;
    }

    @Override
    public int getIndiceIniciaRonda() throws RemoteException {
        return indiceIniciaRonda;
    }

    @Override
    public int getIndiceJugadorActual() throws RemoteException {
        return indiceJugadorActual;
    }

    @Override
    public Baza getBazaActual() throws RemoteException {
        System.out.println("[SERVER getBazaActual] hash=" + System.identityHashCode(bazaActual)
            + " jugadas=" + bazaActual.getJugadas().size());
        return bazaActual;
    }

    @Override
    public boolean isRondaActiva() throws RemoteException {
        return rondaActiva;
    }

    @Override
    public Equipo getEquipoGanador() throws RemoteException {
        return equipoGanador;
    }

    @Override
    public EstadoPartida getEstadoPartida() throws RemoteException {
        return estadoPartida;
    }

    @Override
    public int getNumeroRonda() throws RemoteException {
        return numeroRonda;
    }

    @Override
    public void enviarSenia(Senia senia) throws RemoteException {
        notificarObservadores(new EstadoEvento(EstadoEvento.Tipo.SENIA, senia));
    }

    @Override
    public void setJugadorDesconectado(String nombreJugador) throws RemoteException {
        for (Jugador jugador : jugadores) {
            if (jugador.getNombre().equals(nombreJugador)) {
                jugador.setConectado(false);
                notificarObservadores(new EstadoEvento(EstadoEvento.Tipo.JUGADOR_DESCONECTADO, jugador));
                break;
            }
        }
    }

    @Override
    public void registrarJugador(String nombre) throws RemoteException {
        if (jugadoresRegistrados.contains(nombre)) {
            throw new IllegalArgumentException("Ese nombre ya está en uso.");
        }
        jugadoresRegistrados.add(nombre);
        try {
            notificarObservadores(new EstadoEvento(EstadoEvento.Tipo.JUGADOR_CONECTADO, new ArrayList<>(jugadoresRegistrados)));
        } catch (RemoteException ignored) {
            // Observador muerto: no interrumpir el registro por culpa de un observador que no responde
        }
    }

    @Override
    public List<String> getJugadoresRegistrados() throws RemoteException {
        return new ArrayList<>(jugadoresRegistrados);
    }

    @Override
    public List<Carta> getMano(UUID jugadorId) throws RemoteException {
        for (Jugador j : jugadores) {
            if (j.getId().equals(jugadorId)) {
                return j.getMano();
            }
        }
        return Collections.emptyList();
    }

    @Override
    public List<String> getNombresJugadoresPartida() throws RemoteException {
        List<String> nombres = new ArrayList<>();
        for (Jugador j : jugadores) {
            nombres.add(j.getNombre());
        }
        return nombres;
    }

    @Override
    public void confirmarPresencia(String nombre) throws RemoteException {
        if (!jugadoresConectadosAPartida.contains(nombre)) {
            jugadoresConectadosAPartida.add(nombre);
        }
        notificarObservadores(new EstadoEvento(EstadoEvento.Tipo.JUGADOR_CONECTADO,
            new ArrayList<>(jugadoresConectadosAPartida)));
    }

    @Override
    public void retirarPresencia(String nombre) throws RemoteException {
        jugadoresConectadosAPartida.remove(nombre);
    }

    @Override
    public boolean isPartidaCompleta() throws RemoteException {
        List<String> nombresPartida = getNombresJugadoresPartida();
        return jugadoresConectadosAPartida.containsAll(nombresPartida)
            && jugadoresConectadosAPartida.size() == nombresPartida.size();
    }
}
