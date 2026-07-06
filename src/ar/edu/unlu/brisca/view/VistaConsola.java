package ar.edu.unlu.brisca.view;

import ar.edu.unlu.brisca.controller.Controlador;
import ar.edu.unlu.brisca.model.*;
import ar.edu.unlu.brisca.model.enums.ModoJuego;
import ar.edu.unlu.brisca.observer.Observador;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class VistaConsola implements Observador, IVista {
    private final Controlador controlador;
    private final Scanner sc;
    private ModoJuego modoJuego;
    private final List<String> nombreJugadores = new ArrayList<>();
    private List<Jugador> jugadores;
    private boolean partidaFinalizada = false;

    public VistaConsola(Controlador controlador) {
        this.controlador = controlador;
        this.controlador.agregarObservador(this);
        sc = new Scanner(System.in);
    }

    @Override
    public void iniciar(){

        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            if (controlador.hayPartidaActiva() && !controlador.verificarPartidaTerminada()) {
                controlador.guardarPartida();
            }
        }));

        int opcion;
        do {
            opcion = mostrarMenuPrincipal();
            switch (opcion){
                case 1:
                    limpiarConsola();
                    menuNuevaPartida();
                    break;
                case 2:
                    limpiarConsola();
                    controlador.cargarPartida();
                    if (controlador.hayPartidaActiva()){
                        jugar();
                    }
                    break;
                case 3:
                    limpiarConsola();
                    mostrarRanking();
                    esperarEnter();
                    limpiarConsola();
                    break;
            }
        } while (opcion != 0);
    }

    public void menuNuevaPartida(){

        int opcion;
        modoJuego = null;
        nombreJugadores.clear();

        do {
            opcion = mostrarMenuNuevaPartida();
            switch (opcion){
                case 1:
                    // Establecer modo de juego
                    if (modoJuego != null){
                        System.out.println(">> Ya se eligio el modo de juego.");
                        esperarEnter();
                        limpiarConsola();
                    }else {
                        limpiarConsola();
                        modoJuego = establecerModoJuego();
                        limpiarConsola();
                    }
                    break;
                case 2:
                    // Agregar jugador
                    if (modoJuego == null){
                        System.out.println(">> Debe ingresar un modo de juego primero.");
                        esperarEnter();
                        limpiarConsola();
                        break;
                    }
                    if (nombreJugadores.size() == modoJuego.getCantidadJugadores()){
                        System.out.println(">> No se pueden agregar mas jugadores.");
                        esperarEnter();
                        limpiarConsola();
                        break;
                    }
                    limpiarConsola();
                    agregarJugadores();
                    limpiarConsola();
                    break;
                case 3:
                    // Comenzar la partida
                    if (modoJuego == null){
                        System.out.println(">> Debe ingresar un modo de juego primero.");
                        esperarEnter();
                        limpiarConsola();
                        break;
                    }
                    if (nombreJugadores.size() != modoJuego.getCantidadJugadores()){
                        System.out.println(">> Debe agregar la cantidad correcta de jugadores.");
                        esperarEnter();
                        limpiarConsola();
                        break;
                    }

                    controlador.crearPartida(modoJuego, nombreJugadores);
                    limpiarConsola();
                    jugar();
                    opcion = 0;
                    break;
            }
        } while (opcion != 0);
    }

    private int mostrarMenuPrincipal(){
        int opcion = -1;
        while (opcion < 0 || opcion > 3) {
            System.out.println("--------------------------------------------------------");
            System.out.println("--                       BRISCA                       --");
            System.out.println("--------------------------------------------------------");
            System.out.println("-- 1 - Nueva Partida                                  --");
            System.out.println("-- 2 - Cargar partida reciente                        --");
            System.out.println("-- 3 - Obtener Ranking (Top 5)                        --");
            System.out.println("--------------------------------------------------------");
            System.out.println("-- 0 - Salir del juego                                --");
            System.out.println("--------------------------------------------------------");
            opcion = sc.nextInt();
            sc.nextLine(); //limpio del buffer
        }
        return opcion;
    }

    private int mostrarMenuNuevaPartida(){
        int opcion = -1;
        while (opcion < 0 || opcion > 3) {
            System.out.println("--------------------------------------------------------");
            System.out.println("--                       BRISCA                       --");
            System.out.println("--------------------------------------------------------");
            System.out.println();
            System.out.println("--------------------------------------------------------");
            System.out.println("--               Menú de Configuración                --");
            System.out.println("--------------------------------------------------------");
            System.out.println("--                      Opciones                      --");
            System.out.println("--------------------------------------------------------");
            System.out.println("-- 1 - Establecer el modo de juego                    --");
            System.out.println("-- 2 - Agregar Jugador                                --");
            System.out.println("-- 3 - Comenzar Partida                               --");
            System.out.println("--------------------------------------------------------");
            System.out.println("-- 0 - Salir del juego                                --");
            System.out.println("--------------------------------------------------------");
            opcion = sc.nextInt();
            sc.nextLine(); //limpio del buffer
        }
        return opcion;
    }

    private ModoJuego establecerModoJuego(){
        int opcion = -1;
        while (opcion < 1 || opcion > 4) {
            System.out.println("--------------------------------------------------------");
            System.out.println("--                   Modo de Juego                    --");
            System.out.println("--------------------------------------------------------");
            System.out.println("-- 1 - 1 vs 1                                         --");
            System.out.println("-- 2 - 1 vs 1 vs 1                                    --");
            System.out.println("-- 3 - 2 vs 2                                         --");
            System.out.println("-- 4 - 3 vs 3                                         --");
            System.out.println("--------------------------------------------------------");
            opcion = sc.nextInt();
            sc.nextLine();
        }

        return switch (opcion) {
            case 1 -> ModoJuego.UNO_VS_UNO;
            case 2 -> ModoJuego.UNO_VS_UNO_VS_UNO;
            case 3 -> ModoJuego.DOS_VS_DOS;
            default -> ModoJuego.TRES_VS_TRES;
        };

    }

    private void agregarJugadores(){

        System.out.println("--------------------------------------------------------");
        System.out.println("--                 Agregando Jugadores                --");
        System.out.println("--------------------------------------------------------");

        int cantidadJugadores = modoJuego.getCantidadJugadores();
        int jugadoresXequipo = cantidadJugadores / modoJuego.getCantidadEquipos();

        for (int i = 0; i < modoJuego.getCantidadEquipos(); i++){
            for (int j = 0; j < jugadoresXequipo; j++){

                String nombre = "";
                while (nombre.isEmpty()){
                    System.out.println("--------");
                    System.out.println("Nombre del jugador " + (j + 1) + " Del equipo " + (i + 1) + ": ");
                    nombre = sc.nextLine().trim();
                }

                nombreJugadores.add(nombre);
            }
        }
    }

    public void jugar(){

        jugadores = controlador.getJugadores();
        partidaFinalizada = false;

        System.out.println("--------------------------------------------------------");
        System.out.println("--                 Partida en curso                   --");
        System.out.println("--------------------------------------------------------");

        while (controlador.hayPartidaActiva() && !partidaFinalizada){

            // Muestro la ronda y las cartas de los jugadores
            System.out.println("--------------------------------------------------------");
            System.out.println("-- Ronda " + (controlador.getNumeroRonda()));
            System.out.println("--------------------------------------------------------");
            System.out.println("-- Carta Triunfo: "
                    + controlador.getCartaTriunfoString());

            mostrarEstadoJugadores();
            esperarEnter();
            limpiarConsola();

            System.out.println("1 - Continuar.");
            System.out.println("2 - Guardar Partida.");
            System.out.println("3 - Salir.");

            int opcion = sc.nextInt();
            sc.nextLine();

            if (opcion == 2){
                controlador.guardarPartida();
                esperarEnter();
                limpiarConsola();
                return; // Regresar al menú principal tras guardar
            } else if (opcion == 3) {
                limpiarConsola();
                return;
            } else {
                limpiarConsola();
                eleccionCarta();
            }

            if (!controlador.hayPartidaActiva()){
                return;
            }
        }
    }

    private void eleccionCarta(){

        if (!controlador.hayPartidaActiva()){
            return;
        }

        int indiceInicia = controlador.getIndiceIniciaRonda();

        for (int i = 0; i < jugadores.size(); i++){
            Jugador jugador = jugadores.get(indiceInicia);
            List<Carta> mano = jugador.getMano();

            System.out.println("-------------------------------------------");
            System.out.println("-- Turno del jugador: " + jugador.getNombre());
            System.out.println("-------------------------------------------");
            System.out.println("-- Cartas en mano: ");

            for (int j = 0; j < mano.size(); j++){
                Carta c = mano.get(j);
                System.out.println((j + 1)
                        + " - "
                        + c.toString());
            }

            int opcion;

            do {
                System.out.print("");
                System.out.println("Seleccione una carta (1 - " + mano.size() + "):");
                opcion = sc.nextInt();
                sc.nextLine();
            } while (opcion < 1 || opcion > mano.size());

            Carta carta = mano.get(opcion - 1);
            controlador.jugarCarta(jugador.getId(),carta);

            if (!controlador.hayPartidaActiva()){
                return;
            }

            indiceInicia = controlador.getIndiceJugadorActual();
        }

        limpiarConsola();
    }

    public void resultadoFinal(){
        System.out.println("--------------------------------------------------------");
        System.out.println("--                       BRISCA                       --");
        System.out.println("--------------------------------------------------------");
        System.out.println();
        System.out.println("--------------------------------------------------------");
        System.out.println("--             Tabla de Resultado Final               --");
        System.out.println("--------------------------------------------------------");
        List<Equipo> equipos = controlador.getEquipos();
        for (Equipo equipo : equipos){
            System.out.println("-- Equipo: " + equipo.getNumero() + " --");
            List<Jugador> jugadors = equipo.getJugadores();
            System.out.println("-- Jugadores: ");
            for (Jugador jugador : jugadors){
                System.out.println(jugador.getNombre() + " ");
            }

            List<Baza> bazas = equipo.getBazasGanadas();
            int puntos = 0;
            for (Baza baza : bazas){
                puntos += baza.calcularPuntos();
            }
            System.out.println("-- Puntos ganados: " + puntos);
        }
    }

    private void mostrarEstadoJugadores() {
        for (Equipo equipo : controlador.getEquipos()) {
            System.out.println("--------------------------------------------------------");
            System.out.println("-- Equipo " + equipo.getNumero());
            for (Jugador jugador : equipo.getJugadores()) {
                System.out.println("-- " + jugador.getNombre() + " Cartas: " + jugador.getMano().size());
            }
        }
    }

    public void mostrarRanking(){

        System.out.println("--------------------------------------------------------");
        System.out.println("--                       TOP 5                        --");
        System.out.println("--------------------------------------------------------");

        Ranking ranking = controlador.getRanking();

        List<RegistroRanking> top5 = ranking.getTop5();

        if (top5.isEmpty()){
            System.out.println("No hay partidas registradas.");
            return;
        }

        int posicionRanking = 1;

        for (RegistroRanking registro : top5){
            System.out.println(posicionRanking + "° Lugar");
            System.out.print("Equipo: ");

            for (String nombre : registro.getNombreJugadores()){
                System.out.println(nombre + " ");
            }

            System.out.println("\nPuntos: " + registro.getPuntos());
            System.out.println("--------------------------------------------------------");

            posicionRanking++;
        }
    }

    private void esperarEnter(){
        System.out.println("Presione ENTER para continuar...");
        sc.nextLine();
    }

    private void limpiarConsola(){
        for (int i = 0; i < 60; i++){
            System.out.println();
        }
    }

    @Override
    public void actualizar(EstadoEvento evento) {
        switch (evento.getTipo()) {
            case PARTIDA_CREADA ->
                    System.out.println(">> Partida creada correctamente");

            case RONDA_INICIADA ->
                    System.out.println(">> Comienza una nueva ronda");

            case CARTA_JUGADA -> {
                Jugada jugada = (Jugada) evento.getObject();
                System.out.println(">> " + jugada.getJugador().getNombre() + " jugó una carta");
                System.out.println(" ");
            }

            case ERROR -> {
                String mensajeError = (String) evento.getObject();
                System.out.println(">> ERROR: " + mensajeError);
            }

            case RONDA_FINALIZADA -> {
                Jugador ganador = (Jugador) evento.getObject();
                System.out.println("--------------------------------------------------------");
                System.out.println(">> Ganador de la baza: " + ganador.getNombre());
                System.out.println("--------------------------------------------------------");
                esperarEnter();
                limpiarConsola();
            }

            case PARTIDA_FINALIZADA -> {
                Equipo eq = (Equipo) evento.getObject();
                System.out.println(">> Fin de la partida.");
                System.out.println("--------------------------------------------------------");
                System.out.println("--               Ganador de la Partida                --");
                System.out.println("--------------------------------------------------------");
                System.out.println("-- Equipo " + eq.getNumero());
                System.out.println("-- Puntos: " + eq.calcularPuntos());
                esperarEnter();
                limpiarConsola();
                resultadoFinal();
                esperarEnter();
                limpiarConsola();
                partidaFinalizada = true;
            }
        }
    }
}
