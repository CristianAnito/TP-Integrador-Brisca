package ar.edu.unlu.brisca.cliente;

import ar.edu.unlu.brisca.controller.Controlador;
import ar.edu.unlu.brisca.view.IVista;
import ar.edu.unlu.brisca.view.VistaGUI;
import ar.edu.unlu.rmimvc.RMIMVCException;
import ar.edu.unlu.rmimvc.Util;
import ar.edu.unlu.rmimvc.cliente.Cliente;

import javax.swing.*;
import java.rmi.RemoteException;
import java.util.ArrayList;

public class AppCliente {
    private static Controlador controlador;
    private static IVista vista;
    private static Cliente c;

    public static void main(String[] args) throws RemoteException {
        ArrayList<String> ips = Util.getIpDisponibles();
        String ip = (String) JOptionPane.showInputDialog(
                null,
                "Seleccione la IP en la que escuchará peticiones el cliente", "IP del cliente",
                JOptionPane.QUESTION_MESSAGE,
                null,
                ips.toArray(),
                null
        );
        String port = (String) JOptionPane.showInputDialog(
                null,
                "Seleccione el puerto en el que escuchará peticiones el cliente", "Puerto del cliente",
                JOptionPane.QUESTION_MESSAGE,
                null,
                null,
                9999
        );
        String ipServidor = (String) JOptionPane.showInputDialog(
                null,
                "Seleccione la IP en la corre el servidor", "IP del servidor",
                JOptionPane.QUESTION_MESSAGE,
                null,
                null,
                null
        );
        String portServidor = (String) JOptionPane.showInputDialog(
                null,
                "Seleccione el puerto en el que corre el servidor", "Puerto del servidor",
                JOptionPane.QUESTION_MESSAGE,
                null,
                null,
                8888
        );
        controlador = new Controlador();
        c = new Cliente(ip, Integer.parseInt(port), ipServidor, Integer.parseInt(portServidor));
        try {
            c.iniciar(controlador);
            // Verificar si ya hay una partida en curso
            if (controlador.isPartidaEnCurso()) {
                JOptionPane.showMessageDialog(null,
                    "Ya hay una partida en curso en el servidor. Debe esperar a que finalice.");
                System.exit(0);
            }
        } catch (RemoteException | RMIMVCException e) {
            JOptionPane.showMessageDialog(null,
                "No se pudo iniciar el cliente. Verifique que el puerto no esté en uso.\n" + e.getMessage());
            System.exit(1);
        }

        // Obtener el nombre del jugador PRIMERO
        String nombre = "";
        boolean registrado = false;
        while (!registrado) {
            nombre = JOptionPane.showInputDialog(
                    null,
                    "Ingrese su nombre de jugador:",
                    "Nombre de jugador",
                    JOptionPane.QUESTION_MESSAGE
            );
            
            // Si canceló el diálogo, salir de la aplicación
            if (nombre == null) {
                System.exit(0);
            }
            
            // Si dejó el campo vacío, reintentar
            if (nombre.isBlank()) {
                JOptionPane.showMessageDialog(null, "El nombre no puede estar vacío.", 
                    "Nombre vacío", JOptionPane.WARNING_MESSAGE);
                continue;
            }
            
            try {
                controlador.registrarJugador(nombre.trim());
                registrado = true;
            } catch (RuntimeException e) {
                // Mostrar el mensaje de error real, no un texto fijo
                JOptionPane.showMessageDialog(null, 
                    "Error al registrar: " + e.getMessage(), 
                    "Error de registro", 
                    JOptionPane.ERROR_MESSAGE);
            }
        }
        
        // Seleccionar vista
        String[] vistas = {"GUI", "Consola"};
        String seleccion = (String) JOptionPane.showInputDialog(
                null,
                "Seleccione la vista:",
                "Tipo de vista",
                JOptionPane.QUESTION_MESSAGE,
                null,
                vistas,
                vistas[0]
        );

        // Crear la vista CON el nombre ya registrado
        if ("Consola".equals(seleccion)) {
            vista = new ar.edu.unlu.brisca.view.VistaConsolaSwing(controlador, nombre.trim());
        } else {
            vista = new VistaGUI(controlador, nombre.trim());
        }
        vista.iniciar();
    }
}
