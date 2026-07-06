package ar.edu.unlu.brisca.view;

import ar.edu.unlu.brisca.controller.Controlador;
import ar.edu.unlu.brisca.dto.EquipoDTO;
import ar.edu.unlu.brisca.dto.JugadorDTO;
import ar.edu.unlu.brisca.model.*;
import ar.edu.unlu.brisca.model.enums.ModoJuego;
import ar.edu.unlu.brisca.observer.Observador;


import javax.swing.*;
import javax.swing.Timer;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.*;
import java.util.List;

public class VistaGUI implements Observador, IVista{

    private final Controlador controlador;
    private JFrame frame;
    private JPanel panelMesa;
    private JPanel panelMano;
    private JPanel panelRaiz;
    private JPanel panelJugadores;
    private Map<Jugador, JLabel> lbJugadores;
    private CardLayout cardLayout;
    private JLabel lbRonda;
    private JLabel lbTriunfo;
    private JLabel lbTitulo;

    private static final String MenuPrincipal = "MenuPrincipal";
    private static final String Menu = "Menu";
    private static final String Juego = "Juego";

    private ModoJuego modoJuego;
    private UUID miId;
    private String miNombre;

    public VistaGUI(Controlador controlador, String miNombre) {
        this.controlador = controlador;
        this.controlador.agregarObservador(this);
        this.miNombre = miNombre;
    }

    // ... (iniciar, inicializarComponentes, crearPanelMenuPrincipal se mantienen iguales)

    @Override
    public void iniciar() {
        frame = new JFrame("Brisca - " + miNombre); // Creo y Nombro a la ventana
        frame.setSize(1000, 800); // Le doy un tamaño a la ventana
        frame.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE); // Esto es para que al cerrar la ventana aun no se cierre el proyecto, para a continuacion se guarde la partida.
        frame.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                cerrarAplicacion();
            }
        });
        frame.setLocationRelativeTo(null); // Se utiliza para centrar la ventana, como se le pasa un null la ventana estará centrada en la pantalla

        inicializarComponentes();

        frame.setVisible(true); // Es para hacer visible la ventana
    }

    private void cerrarAplicacion() {
        if (controlador.hayPartidaActiva() && !controlador.verificarPartidaTerminada()){
            controlador.guardarPartida();
        }
        // Desregistrarse del servidor para limpiar observadores muertos
        controlador.quitarObservadorRemoto();
        if (frame != null) {
            frame.dispose();
        }
        System.exit(0);
    }

    // configuro la ventana para manejar varias pantallas (vistas) usando un CardLayout
    private void inicializarComponentes(){
        cardLayout = new CardLayout(); // layout especial que permite tener varios paneles y mostrar uno solo
        panelRaiz = new JPanel(cardLayout); // Usa cardLayout, o sea que admite varias vistas intercambiables.

        panelRaiz.add(crearPanelMenuPrincipal(), MenuPrincipal);
        panelRaiz.add(crearPanelMenu(), Menu); // Se agrega el panel del menú al contenedor raíz. MENU es una clave (String) para identificar esa “pantalla”.
        panelRaiz.add(crearPanelJuego(), Juego);

        frame.setContentPane(panelRaiz); // Se le dice al JFrame: “Tu contenido principal ahora es este panel que maneja pantallas”
        cardLayout.show(panelRaiz, MenuPrincipal); // Se indica qué pantalla mostrar al inicio.
    }

    private JPanel crearPanelMenuPrincipal() {

        // Panel principal que utiliza BorderLayout que permite centrar
        //JPanel panelPrincipal = new JPanel( new BorderLayout());

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS)); // BoxLayout vertical: Los componentes se colocan uno debajo del otro.

        JLabel lbTitulo = new JLabel("BRISCA");
        lbTitulo.setAlignmentX(Component.CENTER_ALIGNMENT); // Centra el label horizontalmente dentro del BoxLayout.
        lbTitulo.setFont(new Font("Arial", Font.BOLD,26));

        JButton btNueva = new JButton("Nueva Partida");
        JButton btCargar = new JButton("Cargar Partida");
        JButton btRanking = new JButton("Ranking (Top 5)");
        JButton btSalir = new JButton("Salir");

        // Hago que los botones tengan el mismo tamaño
        Dimension tamanioButton = new Dimension(200, 40);

        for (JButton jb : new JButton[]{btNueva, btCargar, btRanking, btSalir}){
            jb.setPreferredSize(tamanioButton);
            jb.setMinimumSize(tamanioButton);
            jb.setMaximumSize(tamanioButton);
            jb.setAlignmentX(Component.CENTER_ALIGNMENT);
        }

        panel.add(Box.createVerticalGlue()); // Empuja los componentes hacia el centro verticalmente.

        panel.add(lbTitulo);
        panel.add(Box.createVerticalStrut(30)); // Agrega espacio vertical (20 px).

        panel.add(btNueva);
        panel.add(Box.createVerticalStrut(15));

        panel.add(btCargar);
        panel.add(Box.createVerticalStrut(15));

        panel.add(btRanking);
        panel.add(Box.createVerticalStrut(15));

        panel.add(btSalir);

        panel.add(Box.createVerticalGlue());

        //panelPrincipal.add(panel, BorderLayout.CENTER);

        // Acciones

        btNueva.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                cardLayout.show(panelRaiz, Menu);
            }
        });

        btCargar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                controlador.cargarPartida();

                if (!controlador.hayPartidaActiva()) {
                    JOptionPane.showMessageDialog(frame, "No existe partida guardada.");
                    return;
                }

                // Obtener nombres de jugadores en la partida guardada
                List<String> nombresPartida = controlador.getNombresJugadoresPartida();

                // Validar que el nombre del cliente coincida con alguien en la partida
                boolean perteneceALaPartida = nombresPartida.stream()
                        .anyMatch(n -> n.trim().equalsIgnoreCase(miNombre.trim()));

                if (!perteneceALaPartida) {
                    JOptionPane.showMessageDialog(frame,
                        "Tu nombre (" + miNombre + ") no pertenece a esta partida guardada.\n" +
                        "Jugadores requeridos: " + nombresPartida);
                    return;
                }

                // Buscar y asignar miId del cliente en la partida cargada
                List<EquipoDTO> equipos = controlador.getEquiposDTO();
                miId = null;
                if (equipos != null) {
                    for (EquipoDTO eq : equipos) {
                        for (JugadorDTO j : eq.getJugadores()) {
                            if (j.getNombre().trim().equalsIgnoreCase(miNombre.trim())) {
                                miId = j.getId();
                                break;
                            }
                        }
                    }
                }

                // Confirmar presencia en la partida cargada
                controlador.confirmarPresencia(miNombre);

                // Verificar si todos los jugadores están conectados
                if (!controlador.isPartidaCompleta()) {
                    JOptionPane.showMessageDialog(frame,
                        "Esperando a que se conecten los demás jugadores.\n" +
                        "Jugadores requeridos: " + nombresPartida);
                    return;
                }

                // Cargar estado visual de la partida
                lbRonda.setText("Ronda: " + controlador.getNumeroRonda());
                Carta cartaTriunfo = controlador.getCartaTriunfo();

                if (cartaTriunfo != null){
                    ImageIcon icon = iconEscalado(
                            cartaTriunfo.getRutaImagen(),
                            80,
                            120);
                    lbTriunfo.setIcon(icon);
                    lbTriunfo.setText("");
                }
                actualizarMano();
                actualizarMesa();
                actualizarTurno();
                actualizarPanelJugadores();

                cardLayout.show(panelRaiz, Juego);
            }
        });

        btRanking.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                Ranking ranking = controlador.getRanking();

                List<RegistroRanking> top5 = ranking.getTop5();

                if (top5.isEmpty()){
                    JOptionPane.showMessageDialog(
                            frame,
                            "No hay partidas registradas",
                            "Ranking",
                            JOptionPane.INFORMATION_MESSAGE
                    );

                    return;
                }

                StringBuilder sb = new StringBuilder();
                sb.append("Top 5 - Ranking\n\n");

                int posicionRanking = 1;

                for (RegistroRanking registro : top5){
                    sb.append(posicionRanking)
                            .append(") ");

                    sb.append(String.join(", ", registro.getNombreJugadores()))
                            .append(" - ")
                            .append(registro.getPuntos())
                            .append(" puntos\n");

                    posicionRanking++;
                }

                JOptionPane.showMessageDialog(
                        frame,
                        sb.toString(),
                        "Ranking",
                        JOptionPane.INFORMATION_MESSAGE
                );
            }
        });

        btSalir.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                cerrarAplicacion();
            }
        });

        return panel;
    }

    private JPanel crearPanelMenu() {

        // Panel principal que utiliza BorderLayout que permite centrar
        JPanel panelPrincipal = new JPanel( new BorderLayout());

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS)); // BoxLayout vertical: Los componentes se colocan uno debajo del otro.

        JLabel lbTitulo = new JLabel("Menú de Configuración.");
        lbTitulo.setAlignmentX(Component.CENTER_ALIGNMENT); // Centra el label horizontalmente dentro del BoxLayout.

        JButton btModo = new JButton("Elegir modo de juego.");
        JButton btVerConectados = new JButton("Ver conectados");
        JButton btComenzar = new JButton("Comenzar Partida.");

        // Hago que los botones tengan el mismo tamaño
        Dimension tamanioButton = new Dimension(200, 40);

        for (JButton jb : new JButton[]{btModo, btVerConectados, btComenzar}){
            jb.setPreferredSize(tamanioButton);
            jb.setMinimumSize(tamanioButton);
            jb.setMaximumSize(tamanioButton);
            jb.setAlignmentX(Component.CENTER_ALIGNMENT);
        }

        panel.add(Box.createVerticalGlue()); // Empuja los componentes hacia el centro verticalmente.

        panel.add(lbTitulo);
        panel.add(Box.createVerticalStrut(20)); // Agrega espacio vertical (20 px).

        panel.add(btModo);
        panel.add(Box.createVerticalStrut(15));

        panel.add(btVerConectados);
        panel.add(Box.createVerticalStrut(15));

        panel.add(btComenzar);
        panel.add(Box.createVerticalStrut(15));

        JButton btAtras = new JButton("Atrás");
        btAtras.setPreferredSize(tamanioButton);
        btAtras.setMinimumSize(tamanioButton);
        btAtras.setMaximumSize(tamanioButton);
        btAtras.setAlignmentX(Component.CENTER_ALIGNMENT);

        btAtras.addActionListener(e -> cardLayout.show(panelRaiz, MenuPrincipal));

        panel.add(btAtras);
        panel.add(Box.createVerticalStrut(15));

        panel.add(Box.createVerticalGlue());

        panelPrincipal.add(panel, BorderLayout.CENTER);

        // Acciones

        btModo.addActionListener(e -> elegirModo());

        btVerConectados.addActionListener(e -> {
            List<String> conectados = controlador.getJugadoresRegistrados();
            JOptionPane.showMessageDialog(frame,
                    conectados.isEmpty() ? "Nadie conectado." : String.join("\n", conectados));
        });

        btComenzar.addActionListener(e -> comenzarPartida());

        return panelPrincipal;
    }

    private JPanel crearPanelJuego() {
        JPanel panel = new JPanel(new BorderLayout());

        // Panel Superior
        JPanel panelSuperior = new JPanel(new BorderLayout());

        lbTitulo = new JLabel("BRISCA", SwingConstants.CENTER);
        lbTitulo.setFont(new Font("Arial", Font.BOLD, 26));

        lbRonda = new JLabel("Ronda: ");
        lbRonda.setFont(new Font("Arial", Font.BOLD,18));
        lbRonda.setBorder(BorderFactory.createEmptyBorder(10,20,10,20));

        // Panel Triunfo (superior)
        JPanel panelTriunfo = new JPanel(new BorderLayout());

        JLabel tituloTriunfo = new JLabel("Carta Triunfo: ", SwingConstants.CENTER);

        lbTriunfo = new JLabel();
        lbTriunfo.setHorizontalAlignment(SwingConstants.CENTER);

        panelTriunfo.add(tituloTriunfo, BorderLayout.NORTH);
        panelTriunfo.add(lbTriunfo, BorderLayout.CENTER);

        // Panel con identificación del jugador
        JPanel panelIdentificacion = new JPanel(new BorderLayout());
        panelIdentificacion.add(lbTitulo, BorderLayout.CENTER);
        
        JLabel lbMiNombre = new JLabel("Jugando como: " + miNombre, SwingConstants.CENTER);
        lbMiNombre.setFont(new Font("Arial", Font.ITALIC, 14));
        panelIdentificacion.add(lbMiNombre, BorderLayout.SOUTH);

        panelSuperior.add(lbRonda, BorderLayout.WEST);
        panelSuperior.add(panelTriunfo, BorderLayout.EAST);
        panelSuperior.add(panelIdentificacion, BorderLayout.CENTER);

        // Panel Centro - Mesa -
        panelMesa = new JPanel();
        panelMesa.setLayout(new BoxLayout(panelMesa, BoxLayout.Y_AXIS));
        panelMesa.setBorder(BorderFactory.createTitledBorder("Mesa"));

        // Panel Inferior - Mano -
        panelMano = new JPanel();
        panelMano.setBorder(BorderFactory.createTitledBorder("Tu Mano"));

        // Panel lateral - Jugadores -
        panelJugadores = new JPanel();
        panelJugadores.setLayout(new BoxLayout(panelJugadores,BoxLayout.Y_AXIS));
        panelJugadores.setBorder(BorderFactory.createTitledBorder("Jugadores"));

        lbJugadores = new HashMap<>();

        // Crear panel inferior
        JPanel panelInferior = new JPanel(new BorderLayout());

        panelInferior.add(panelMano, BorderLayout.CENTER);
        panelInferior.add(crearPanelGuardar(), BorderLayout.SOUTH);

        panel.add(panelSuperior, BorderLayout.NORTH);
        panel.add(panelMesa, BorderLayout.CENTER);
        panel.add(panelJugadores, BorderLayout.EAST);
        panel.add(panelInferior, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel crearPanelGuardar() {
        JPanel panelGuardar = new JPanel(new FlowLayout(FlowLayout.RIGHT));

        JButton btGuardarSalir = new JButton("Guardar y salir");
        btGuardarSalir.setPreferredSize(new Dimension(160, 35));

        btGuardarSalir.addActionListener(e -> controlador.guardarPartida());

        panelGuardar.add(btGuardarSalir);

        return panelGuardar;
    }

    private void elegirModo(){
        if (modoJuego != null){
            JOptionPane.showMessageDialog(frame,"Ya se eligio el modo de juego.");
            return;
        }

        int conectados = controlador.getJugadoresRegistrados().size();

        String[] options = {"1 vs 1", "1 vs 1 vs 1", "2 vs 2", "3 vs 3"};
        int[] cantidades = {2, 3, 4, 6};

        List<Integer> validos = new ArrayList<>();
        for (int i = 0; i < cantidades.length; i++){
            if (cantidades[i] == conectados) validos.add(i);
        }

        if (validos.isEmpty()){
            JOptionPane.showMessageDialog(frame,
                "Conectados: " + conectados + ". Ningún modo coincide.");
            return;
        }

        String[] disponibles = validos.stream().map(i -> options[i]).toArray(String[]::new);

        int opcion = JOptionPane.showOptionDialog(
            frame, "Seleccione el modo de juego", "Modo de juego",
            JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE,
            null, disponibles, disponibles[0]
        );

        if (opcion == -1) return;

        int indiceReal = validos.get(opcion);

        modoJuego = switch (indiceReal){
            case 0 -> ModoJuego.UNO_VS_UNO;
            case 1 -> ModoJuego.UNO_VS_UNO_VS_UNO;
            case 2 -> ModoJuego.DOS_VS_DOS;
            default -> ModoJuego.TRES_VS_TRES;
        };
    }



    private void comenzarPartida(){
        if (modoJuego == null){
            JOptionPane.showMessageDialog(frame,"Debe ingresar un modo de juego primero.");
            return;
        }
        List<String> conectados = controlador.getJugadoresRegistrados();
        if (conectados.size() != modoJuego.getCantidadJugadores()){
            JOptionPane.showMessageDialog(frame,
                "Conectados: " + conectados.size() + ". Requeridos: " + modoJuego.getCantidadJugadores());
            return;
        }
        controlador.crearPartida(modoJuego, conectados);
    }

    // Es como el elecciónCarta() de la vistaConsola
    private void actualizarMano(){
        panelMano.removeAll(); // Elimina todos los componentes del panel

        if (miId == null){ // Validación: Si aún no tenemos nuestro ID, no podemos pedir cartas
            panelMano.revalidate();
            panelMano.repaint();
            return;
        }

        // PEDIMOS LAS CARTAS SEGURAS AL CONTROLADOR
        List<Carta> misCartas = controlador.getMisCartas(this.miId);

        for (Carta carta : misCartas){

            ImageIcon icon = iconEscalado(
                    carta.getRutaImagen(),
                    120,
                    180
            );
            JButton btCarta = new JButton(icon);

            btCarta.setText("");
            btCarta.setBorderPainted(false);
            btCarta.setContentAreaFilled(false);

            btCarta.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    // Enviamos el UUID para jugar de manera segura
                    controlador.jugarCarta(miId, carta); 
                }
            });

            panelMano.add(btCarta); // El botón pasa a formar parte de la interfaz
        }

        panelMano.revalidate(); // recalcula el layout
        panelMano.repaint(); // vuelve a dibujar el panel
    }

    private void actualizarMesa(){
        panelMesa.removeAll();

        for (Jugada jugada : controlador.getJugadas()){

            ImageIcon icon = iconEscalado( // Obtiene la imagen de la carta jugada y la escala a tamaño 100x150 píxeles.
                    jugada.getCarta().getRutaImagen(),
                    100,
                    150
            );

            // Panel contenedor de cada carta
            JPanel panelCarta = new JPanel(); // Crea un panel contenedor para representar una carta en la mesa.
            panelCarta.setLayout(new BorderLayout()); // Define que ese panel usará BorderLayout
            panelCarta.setBorder(BorderFactory.createEmptyBorder(5,10,5,10)); // Agrega márgenes internos (espaciado) alrededor del panel.

            // Nombre del jugador
            JLabel lbNombreJugador = new JLabel( // Crea un JLabel con el nombre del jugador que hizo esa jugada. Lo centra H
                    jugada.getJugador().getNombre(),
                    SwingConstants.CENTER
            );
            lbNombreJugador.setFont(lbNombreJugador.getFont().deriveFont(Font.BOLD)); // Pone el texto del nombre en negrita.

            // Imagen de la carta
            JLabel lbCarta = new JLabel(icon);
            lbCarta.setHorizontalAlignment(SwingConstants.CENTER); // Centra la imagen dentro del label.

            panelCarta.add(lbNombreJugador, BorderLayout.NORTH); // Agrega el nombre del jugador en la parte superior del panel.
            panelCarta.add(lbCarta, BorderLayout.CENTER); // Agrega la carta en el centro del panel.

            panelMesa.add(panelCarta);
        }

        panelMesa.revalidate();
        panelMesa.repaint();
    }

    private void actualizarTurno(){
        Jugador jugadorActual = controlador.getJugadorActual();

        if (jugadorActual == null){
            deshabilitarMano();
            return;
        }

        for (Component c : panelMano.getComponents()){
            c.setEnabled(true);
        }
    }

    private void deshabilitarMano(){
        for (Component c : panelMano.getComponents()){
            c.setEnabled(false);
        }
    }

    private ImageIcon iconEscalado(String ruta, int ancho, int alto){
        ImageIcon imagenOriginal = new ImageIcon(Objects.requireNonNull(getClass().getResource(ruta))); // Busca la imagen dentro del classpath y verifica que exista, si asi es, crea una nueva imagen
        Image imagenEscalada = imagenOriginal.getImage().getScaledInstance(ancho,alto,Image.SCALE_SMOOTH); // Escala la imagen y mejora la calidad

        return new ImageIcon(imagenEscalada);
    }

    private void cargaJugadoresPanel(){
        panelJugadores.removeAll();
        lbJugadores.clear();

        for (Equipo equipo : controlador.getEquipos()){
            JLabel labelEquipo = new JLabel(
                    "Equipo " + equipo.getNumero() +
                    " - " + equipo.calcularPuntos() + " pts");

            labelEquipo.setFont(labelEquipo.getFont().deriveFont(Font.BOLD)); // Cambia la fuente a negrita.
            labelEquipo.setAlignmentX(Component.LEFT_ALIGNMENT); // Alinea el label a la izquierda dentro del BoxLayout.

            panelJugadores.add(labelEquipo); // Agrega el label del equipo al panel.

            for (Jugador jugador : equipo.getJugadores()){
                JLabel labelJugador = new JLabel(" " + jugador.getNombre());
                labelJugador.setAlignmentX(Component.LEFT_ALIGNMENT);

                lbJugadores.put(jugador, labelJugador); // Guarda en el Map la relación: Jugador → su JLabel, esto permite modificar ese label después
                panelJugadores.add(labelJugador);
            }

            panelJugadores.add(Box.createVerticalStrut(10)); // Agrega un espacio vertical de 10px entre equipos.
        }

        panelJugadores.revalidate();
        panelJugadores.repaint();
    }

    private void actualizarPanelJugadores(){
        List<EquipoDTO> equiposDTO = controlador.getEquiposDTO();

        panelJugadores.removeAll();

        if (equiposDTO == null) return;

        for (EquipoDTO equipo : equiposDTO) {
            JLabel labelEquipo = new JLabel(
                    "Equipo " + equipo.getNumero() +
                    " - " + equipo.getPuntos() + " pts");

            labelEquipo.setFont(labelEquipo.getFont().deriveFont(Font.BOLD));
            labelEquipo.setAlignmentX(Component.LEFT_ALIGNMENT);

            panelJugadores.add(labelEquipo);

            for (JugadorDTO j : equipo.getJugadores()){
                JLabel labelJugador = new JLabel(" " + j.getNombre() + " (" + j.getCantidadCartas() + " cartas)");
                labelJugador.setAlignmentX(Component.LEFT_ALIGNMENT);

                if (j.isEsMiTurno()){
                    labelJugador.setForeground(Color.GREEN); // Marca de quien es el turno, resalta el nombre en verde
                    labelJugador.setFont(labelJugador.getFont().deriveFont(Font.BOLD));
                }

                panelJugadores.add(labelJugador);
            }

            panelJugadores.add(Box.createVerticalStrut(10)); // Espacio entre equipos
        }

        panelJugadores.revalidate();
        panelJugadores.repaint();
    }

    private void mostrarBannerTemporal(String texto, int duracionMs){
        JLabel banner = new JLabel(texto, SwingConstants.CENTER);
        banner.setOpaque(true);
        banner.setBackground(Color.YELLOW);
        banner.setFont(banner.getFont().deriveFont(Font.BOLD, 16f));
        banner.setBorder(BorderFactory.createEmptyBorder(8,8,8,8));
        banner.setAlignmentX(Component.CENTER_ALIGNMENT);

        panelMesa.add(banner); // Agregado al final (debajo)
        panelMesa.revalidate();
        panelMesa.repaint();

        Timer timer = new Timer(duracionMs, e -> {
            panelMesa.remove(banner);
            panelMesa.revalidate();
            panelMesa.repaint();
        });
        timer.setRepeats(false);
        timer.start();
    }

    @Override
    public void actualizar(EstadoEvento evento) {
        SwingUtilities.invokeLater(() -> {

            // Auto-identificación robusta: intentar identificar ID si es null
            if (miId == null && miNombre != null) {
                List<EquipoDTO> equipos = controlador.getEquiposDTO();
                if (equipos != null) {
                    for (EquipoDTO e : equipos) {
                        for (JugadorDTO j : e.getJugadores()) {
                            if (j.getNombre().trim().equalsIgnoreCase(miNombre.trim())) {
                                this.miId = j.getId();
                                break;
                            }
                        }
                    }
                }
            }

            switch (evento.getTipo()) {

                case PARTIDA_CREADA -> {
                    if (this.miId != null) {
                        actualizarMano();
                    }
                    JOptionPane.showMessageDialog(frame, "Partida creada correctamente.");
                    actualizarPanelJugadores();
                    cardLayout.show(panelRaiz, Juego);
                }

                case RONDA_INICIADA -> {
                    lbRonda.setText("Ronda: " + controlador.getNumeroRonda());

                    Carta cartaTriunfo = controlador.getCartaTriunfo();

                    ImageIcon icon = iconEscalado(
                            cartaTriunfo.getRutaImagen(),
                            80,
                            120);

                    lbTriunfo.setIcon(icon);
                    lbTriunfo.setText("");

                    actualizarMesa();
                    actualizarMano();
                    actualizarTurno();
                    actualizarPanelJugadores();
                }

                case CARTA_JUGADA -> {
                    actualizarMesa();
                    actualizarMano();
                    actualizarTurno();
                    actualizarPanelJugadores();
                }

                case RONDA_FINALIZADA -> {
                    Jugador ganadorBaza = (Jugador) evento.getObject();
                    actualizarMesa();
                    actualizarPanelJugadores();
                    mostrarBannerTemporal(">> Ganador de la baza: " + ganadorBaza.getNombre(), 2000);
                }

                case JUGADOR_CONECTADO -> {
                    // Si se conectó otro jugador y ahora la partida está completa,
                    // intentar mostrar el tablero
                    if (controlador.isPartidaCompleta() && miId != null) {
                        lbRonda.setText("Ronda: " + controlador.getNumeroRonda());
                        Carta cartaTriunfo = controlador.getCartaTriunfo();
                        if (cartaTriunfo != null){
                            ImageIcon icon = iconEscalado(
                                    cartaTriunfo.getRutaImagen(),
                                    80,
                                    120);
                            lbTriunfo.setIcon(icon);
                            lbTriunfo.setText("");
                        }
                        actualizarMano();
                        actualizarMesa();
                        actualizarTurno();
                        actualizarPanelJugadores();
                        cardLayout.show(panelRaiz, Juego);
                    }
                }

                case PARTIDA_PAUSADA -> {
                    JOptionPane.showMessageDialog(frame,
                        "La partida fue guardada por otro jugador. Volviendo al menú.");
                    cardLayout.show(panelRaiz, MenuPrincipal);
                    panelMesa.removeAll();
                    panelMano.removeAll();
                    deshabilitarMano();
                    panelMesa.revalidate();
                    panelMesa.repaint();
                    panelMano.revalidate();
                    panelMano.repaint();
                    modoJuego = null;
                }

                case PARTIDA_FINALIZADA -> {
                    Equipo equipoGanador = (Equipo) evento.getObject();

                    JOptionPane.showMessageDialog(frame,
                            "¡Fin de la Partida!\n\n" +
                                    ">> Ganador: Equipo " + equipoGanador.getNumero() + "\n" +
                                    ">> Puntos: " + equipoGanador.calcularPuntos(),
                            "Partida finalizada.",
                            JOptionPane.INFORMATION_MESSAGE
                    );

                    cardLayout.show(panelRaiz, MenuPrincipal);

                    panelMesa.removeAll();
                    panelMano.removeAll();
                    deshabilitarMano();

                    panelMesa.revalidate();
                    panelMesa.repaint();
                    panelMano.revalidate();
                    panelMano.repaint();

                    modoJuego = null;
                }

                case ERROR -> {
                    JOptionPane.showMessageDialog(
                            frame,
                            evento.getObject().toString(),
                            "Error",
                            JOptionPane.ERROR_MESSAGE
                    );
                }
            }
        });
    }
}
