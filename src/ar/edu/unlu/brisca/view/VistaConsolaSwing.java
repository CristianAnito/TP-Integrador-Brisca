package ar.edu.unlu.brisca.view;

import ar.edu.unlu.brisca.controller.Controlador;
import ar.edu.unlu.brisca.dto.EquipoDTO;
import ar.edu.unlu.brisca.dto.JugadorDTO;
import ar.edu.unlu.brisca.model.*;
import ar.edu.unlu.brisca.model.enums.ModoJuego;
import ar.edu.unlu.brisca.model.enums.Figura;
import ar.edu.unlu.brisca.observer.Observador;

import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.util.UUID;

public class VistaConsolaSwing extends JFrame implements IVista, Observador {

    private JTextArea areaChat;
    private JTextField campoEntrada;
    private JButton botonEnviar;
    private final Controlador controlador;
    private final String miNombre;
    private UUID miId;

    private enum Estado {
        MENU_PRINCIPAL, MENU_CONFIGURACION, ELIGIENDO_MODO, ESPERANDO_JUGADORES, JUGANDO, VER_RANKING, SELECCIONANDO_SENIA
    }
    private Estado estado = Estado.MENU_PRINCIPAL;
    private ModoJuego modoJuego;

    public VistaConsolaSwing(Controlador controlador, String miNombre) {
        this.controlador = controlador;
        this.miNombre = miNombre;
        this.controlador.agregarObservador(this);
        configurarVentana();
    }

    private void configurarVentana() {
        setTitle("Brisca - " + miNombre);
        setSize(600, 700);
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        areaChat = new JTextArea();
        areaChat.setEditable(false);
        areaChat.setLineWrap(true);
        add(new JScrollPane(areaChat), BorderLayout.CENTER);

        JPanel panelEntrada = new JPanel(new BorderLayout());
        campoEntrada = new JTextField();
        botonEnviar = new JButton("Enviar");
        panelEntrada.add(campoEntrada, BorderLayout.CENTER);
        panelEntrada.add(botonEnviar, BorderLayout.EAST);
        add(panelEntrada, BorderLayout.SOUTH);

        java.awt.event.ActionListener enviar = e -> {
            String texto = campoEntrada.getText().trim();
            campoEntrada.setText("");
            if (!texto.isEmpty() || estado == Estado.VER_RANKING) {
                procesarEntrada(texto);
            }
        };
        botonEnviar.addActionListener(enviar);
        campoEntrada.addActionListener(enviar);

        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                cerrarAplicacion();
            }
        });
    }

    @Override
    public void iniciar() {
        setVisible(true);
        mostrarMenuPrincipal();
    }

    private void log(String texto) {
        areaChat.append(texto + "\n");
        areaChat.setCaretPosition(areaChat.getDocument().getLength());
    }

    private void limpiar() {
        areaChat.setText("");
    }

    // ================= MENÚ PRINCIPAL =================

    private void mostrarMenuPrincipal() {
        estado = Estado.MENU_PRINCIPAL;
        limpiar();
        log("--------------------------------------------------");
        log("--                     BRISCA                    --");
        log("--------------------------------------------------");
        log("-- 1 - Nueva Partida");
        log("-- 2 - Cargar Partida");
        log("-- 3 - Ranking (Top 5)");
        log("-- 0 - Salir");
        log("--------------------------------------------------");
    }

    private void manejarMenuPrincipal(String texto) {
        switch (texto) {
            case "1" -> mostrarMenuConfiguracion();
            case "2" -> cargarPartida();
            case "3" -> mostrarRanking();
            case "0" -> cerrarAplicacion();
            default -> log(">> Opción inválida.");
        }
    }

    // ================= MENÚ CONFIGURACIÓN =================

    private void mostrarMenuConfiguracion() {
        estado = Estado.MENU_CONFIGURACION;
        limpiar();
        log("--------------------------------------------------");
        log("--            Menú de Configuración              --");
        log("--------------------------------------------------");
        log("-- 1 - Elegir modo de juego");
        log("-- 2 - Ver conectados");
        log("-- 3 - Comenzar Partida");
        log("-- 0 - Atrás");
        log("--------------------------------------------------");
        if (modoJuego != null) log(">> Modo elegido: " + modoJuego);
    }

    private void manejarMenuConfiguracion(String texto) {
        switch (texto) {
            case "1" -> mostrarOpcionesModo();
            case "2" -> {
                List<String> conectados = controlador.getJugadoresRegistrados();
                log(conectados.isEmpty() ? ">> Nadie conectado." : ">> Conectados: " + conectados);
            }
            case "3" -> comenzarPartida();
            case "0" -> mostrarMenuPrincipal();
            default -> log(">> Opción inválida.");
        }
    }

    private void mostrarOpcionesModo() {
        if (modoJuego != null) {
            log(">> Ya se eligió el modo de juego.");
            return;
        }
        estado = Estado.ELIGIENDO_MODO;
        log("--------------------------------------------------");
        log("-- 1 - 1 vs 1");
        log("-- 2 - 1 vs 1 vs 1");
        log("-- 3 - 2 vs 2");
        log("-- 4 - 3 vs 3");
        log("--------------------------------------------------");
    }

    private void manejarEligiendoModo(String texto) {
        int[] cantidades = {2, 3, 4, 6};
        ModoJuego[] modos = {ModoJuego.UNO_VS_UNO, ModoJuego.UNO_VS_UNO_VS_UNO, ModoJuego.DOS_VS_DOS, ModoJuego.TRES_VS_TRES};
        int opcion;
        try {
            opcion = Integer.parseInt(texto);
        } catch (NumberFormatException ex) {
            log(">> Ingrese un número entre 1 y 4.");
            return;
        }
        if (opcion < 1 || opcion > 4) {
            log(">> Opción inválida.");
            return;
        }
        int conectados = controlador.getJugadoresRegistrados().size();
        if (conectados != cantidades[opcion - 1]) {
            log(">> Conectados: " + conectados + ". Ese modo requiere " + cantidades[opcion - 1] + ".");
            return;
        }
        modoJuego = modos[opcion - 1];
        log(">> Modo seleccionado: " + modoJuego);
        mostrarMenuConfiguracion();
    }

    private void comenzarPartida() {
        if (modoJuego == null) {
            log(">> Debe elegir un modo de juego primero.");
            return;
        }
        List<String> conectados = controlador.getJugadoresRegistrados();
        if (conectados.size() != modoJuego.getCantidadJugadores()) {
            log(">> Conectados: " + conectados.size() + ". Requeridos: " + modoJuego.getCantidadJugadores());
            return;
        }
        miId = null;
        controlador.crearPartida(modoJuego, conectados);
    }

    // ================= CARGAR PARTIDA =================

    private void cargarPartida() {
        controlador.cargarPartida();
        if (!controlador.hayPartidaActiva()) {
            log(">> No existe partida guardada.");
            return;
        }
        List<String> nombresPartida = controlador.getNombresJugadoresPartida();
        boolean pertenece = nombresPartida.stream()
                .anyMatch(n -> n.trim().equalsIgnoreCase(miNombre.trim()));
        if (!pertenece) {
            log(">> Tu nombre no pertenece a esta partida. Requeridos: " + nombresPartida);
            return;
        }
        resolverMiId();
        controlador.confirmarPresencia(miNombre);
        if (!controlador.isPartidaCompleta()) {
            estado = Estado.ESPERANDO_JUGADORES;
            log(">> Esperando jugadores: " + nombresPartida);
            return;
        }
        entrarAJuego();
    }

    // ================= RANKING =================

    private void mostrarRanking() {
        limpiar();
        Ranking ranking = controlador.getRanking();
        List<RegistroRanking> top5 = ranking.getTop5();
        log("--------------------- TOP 5 ------------------------");
        if (top5.isEmpty()) {
            log(">> No hay partidas registradas.");
        } else {
            int pos = 1;
            for (RegistroRanking r : top5) {
                log(pos + "° - " + String.join(", ", r.getNombreJugadores()) + " - " + r.getPuntos() + " puntos");
                pos++;
            }
        }
        log("--------------------------------------------------");
        log("(Presione ENTER para volver al menú)");
        estado = Estado.VER_RANKING; 
    }

    // ================= JUEGO =================

    private void resolverMiId() {
        if (miId != null) return;
        List<EquipoDTO> equipos = controlador.getEquiposDTO();
        if (equipos == null) return;
        for (EquipoDTO e : equipos) {
            for (JugadorDTO j : e.getJugadores()) {
                if (j.getNombre().trim().equalsIgnoreCase(miNombre.trim())) {
                    miId = j.getId();
                    return;
                }
            }
        }
    }

    private void entrarAJuego() {
        estado = Estado.JUGANDO;
        mostrarEstadoJuego();
    }

    private void mostrarEstadoJuego() {
        limpiar();
        log("Ronda: " + controlador.getNumeroRonda() + " | Carta Triunfo: " + controlador.getCartaTriunfoString());
        log("--------------------------------------------------");
        mostrarPuntajes();
        log("--------------------------------------------------");
        mostrarMesa();
        log("--------------------------------------------------");
        mostrarMano();
    }

    private void mostrarPuntajes() {
        List<Equipo> equipos = controlador.getEquipos();
        if (equipos == null) return;
        for (Equipo eq : equipos) {
            String nombres = eq.getJugadores().stream()
                    .map(Jugador::getNombre)
                    .reduce((a, b) -> a + ", " + b)
                    .orElse("");
            log("Equipo " + eq.getNumero() + " (" + nombres + "): " + eq.calcularPuntos() + " pts");
        }
    }

    private void mostrarMesa() {
        List<Jugada> jugadas = controlador.getJugadas();
        if (jugadas == null || jugadas.isEmpty()) {
            log("Mesa: (vacía)");
            return;
        }
        log("Mesa:");
        for (Jugada j : jugadas) {
            log("  " + j.getJugador().getNombre() + " jugó: " + j.getCarta());
        }
    }

    private void mostrarMano() {
        if (miId == null) return;
        List<Carta> mano = controlador.getMisCartas(miId);
        Jugador actual = controlador.getJugadorActual();
        boolean esMiTurno = actual != null && actual.getId().equals(miId);

        if (esMiTurno) {
            log(">> ES TU TURNO. Tus cartas:");
            for (int i = 0; i < mano.size(); i++) {
                log((i + 1) + " - " + mano.get(i));
            }
        } else {
            log(">> Esperando turno de: " + (actual != null ? actual.getNombre() : "..."));
        }

        String ayuda = "(Escriba 'guardar' para guardar y salir";
        if (tengoCompanero()) ayuda += ", o 'senia' para hacer una seña";
        if (esMiTurno) ayuda += ", o el número de carta para jugar";
        ayuda += ")";
        log(ayuda);
    }

    private boolean tengoCompanero() {
        List<EquipoDTO> equipos = controlador.getEquiposDTO();
        if (equipos == null || miId == null) return false;
        for (EquipoDTO eq : equipos) {
            boolean estoyAqui = eq.getJugadores().stream().anyMatch(j -> j.getId().equals(miId));
            if (estoyAqui && eq.getJugadores().size() > 1) return true;
        }
        return false;
    }

    private Carta buscarCartaSustituible() {
        if (miId == null) return null;
        Carta cartaTriunfoActual = controlador.getCartaTriunfo();
        if (cartaTriunfoActual == null) return null;
        List<Carta> mano = controlador.getMisCartas(miId);
        if (mano == null) return null;

        boolean esValor = cartaTriunfoActual.getFigura() == Figura.AS || cartaTriunfoActual.getFigura() == Figura.TRES ||
                cartaTriunfoActual.getFigura() == Figura.REY || cartaTriunfoActual.getFigura() == Figura.CABALLO ||
                cartaTriunfoActual.getFigura() == Figura.SOTA;
        Figura buscada = esValor ? Figura.SIETE : Figura.DOS;

        for (Carta c : mano) {
            if (c.getPalo() == cartaTriunfoActual.getPalo() && c.getFigura() == buscada) {
                return c;
            }
        }
        return null;
    }

    private void manejarJugando(String texto) {
        if (texto.equalsIgnoreCase("guardar")) {
            controlador.guardarPartida();
            return;
        }
        if (texto.equalsIgnoreCase("senia")) {
            if (!tengoCompanero()) {
                log(">> No tenés compañero en esta partida.");
                return;
            }
            mostrarOpcionesSenia();
            return;
        }
        if (texto.equalsIgnoreCase("sustituir")) {
            Carta cartaSustituta = buscarCartaSustituible();
            if (cartaSustituta == null) {
                log(">> No tenés una carta con la que sustituir la carta de triunfo.");
                return;
            }
            controlador.sustituirCartaTriunfo(miNombre, cartaSustituta);
            return;
        }
        int indice;
        try {
            indice = Integer.parseInt(texto) - 1;
        } catch (NumberFormatException ex) {
            String msg = ">> Ingrese un número válido, o 'guardar' para guardar y salir";
            if (tengoCompanero()) msg += ", o 'senia'";
            if (buscarCartaSustituible() != null) msg += ", o 'sustituir'";
            log(msg + ".");
            return;
        }
        List<Carta> mano = controlador.getMisCartas(miId);
        if (indice < 0 || indice >= mano.size()) {
            log(">> Carta inválida.");
            return;
        }
        controlador.jugarCarta(miId, mano.get(indice));
    }

    private void mostrarOpcionesSenia() {
        log("--------------------------------------------------");
        log("-- Elija una seña:");
        TipoSenia[] senias = TipoSenia.values();
        for (int i = 0; i < senias.length; i++) {
            log((i + 1) + " - " + senias[i].getDescripcion());
        }
        log("(Escriba el número, o 'cancelar')");
        estado = Estado.SELECCIONANDO_SENIA;
    }

    private void manejarSeleccionSenia(String texto) {
        if (texto.equalsIgnoreCase("cancelar")) {
            estado = Estado.JUGANDO;
            mostrarEstadoJuego();
            return;
        }
        try {
            int idx = Integer.parseInt(texto) - 1;
            TipoSenia[] senias = TipoSenia.values();
            if (idx < 0 || idx >= senias.length) {
                log(">> Opción inválida.");
                return;
            }
            controlador.enviarSenia(miId, senias[idx]);
            log(">> Seña enviada: " + senias[idx].getDescripcion());
            estado = Estado.JUGANDO;
            mostrarEstadoJuego();
        } catch (NumberFormatException ex) {
            log(">> Ingrese un número válido.");
        }
    }

    // ================= DISPATCH DE ENTRADA =================

    private void procesarEntrada(String texto) {
        switch (estado) {
            case MENU_PRINCIPAL -> manejarMenuPrincipal(texto);
            case MENU_CONFIGURACION -> manejarMenuConfiguracion(texto);
            case ELIGIENDO_MODO -> manejarEligiendoModo(texto);
            case JUGANDO -> manejarJugando(texto);
            case ESPERANDO_JUGADORES -> log(">> Esperando a los demás jugadores...");
            case VER_RANKING -> mostrarMenuPrincipal();
            case SELECCIONANDO_SENIA -> manejarSeleccionSenia(texto);
        }
    }

    // ================= CIERRE =================

    private void cerrarAplicacion() {
        if (controlador.isPartidaEnCurso()) {
            controlador.guardarPartida();
        }
        if (miNombre != null) {
            controlador.retirarPresencia(miNombre);
            controlador.desregistrarJugador(miNombre);
        }
        controlador.quitarObservadorRemoto();
        dispose();
        System.exit(0);
    }

    // ================= OBSERVER =================

    @Override
    public void actualizar(EstadoEvento evento) {
        SwingUtilities.invokeLater(() -> {
            switch (evento.getTipo()) {

                case PARTIDA_CREADA -> {
                    miId = null;        // <-- forzar re-resolución, la partida es nueva
                    resolverMiId();
                    log(">> Partida creada correctamente.");
                }

                case RONDA_INICIADA -> {
                    resolverMiId();
                    estado = Estado.JUGANDO;
                    mostrarEstadoJuego();
                }

                case CARTA_JUGADA -> {
                    Jugada jugada = (Jugada) evento.getObject();
                    log(">> " + jugada.getJugador().getNombre() + " jugó: " + jugada.getCarta());
                    if (estado == Estado.JUGANDO) mostrarEstadoJuego();
                }

                case RONDA_FINALIZADA -> {
                    Jugador ganador = (Jugador) evento.getObject();
                    log(">> Ganador de la baza: " + ganador.getNombre());
                    
                    Timer timer = new Timer(2000, e -> controlador.continuarJuego());
                    timer.setRepeats(false);
                    timer.start();
                }

                case JUGADOR_CONECTADO -> {
                    resolverMiId();
                    if (estado == Estado.ESPERANDO_JUGADORES && controlador.isPartidaCompleta() && miId != null) {
                        entrarAJuego();
                    }
                }

                case PARTIDA_PAUSADA -> {
                    JOptionPane.showMessageDialog(this,
                        "La partida fue guardada. Volviendo al menú.");
                    modoJuego = null;
                    miId = null;
                    try { controlador.registrarJugador(miNombre); } catch (Exception ignored) {}
                    mostrarMenuPrincipal();
                }

                case PARTIDA_FINALIZADA -> {
                    Equipo eq = (Equipo) evento.getObject();
                    JOptionPane.showMessageDialog(this,
                        "¡Fin de la Partida!\n\n>> Ganador: Equipo " + eq.getNumero() +
                        "\n>> Puntos: " + eq.calcularPuntos(),
                        "Partida finalizada.",
                        JOptionPane.INFORMATION_MESSAGE
                    );
                    modoJuego = null;
                    miId = null;
                    try { controlador.registrarJugador(miNombre); } catch (Exception ignored) {}
                    mostrarMenuPrincipal();
                }

                case SENIA -> {
                    Senia senia = (Senia) evento.getObject();
                    if (controlador.sonCompanieros(miId, senia.getEmisorId())) {
                        log(">> Tu compañero indica: " + senia.getTipo().getDescripcion());
                    }
                }

                case CARTA_TRIUNFO_SUSTITUIDA -> {
                    log(">> Carta de triunfo sustituida: " + evento.getObject());
                    if (estado == Estado.JUGANDO) mostrarEstadoJuego();
                }

                case ERROR -> log(">> ERROR: " + evento.getObject());
            }
        });
    }
}
