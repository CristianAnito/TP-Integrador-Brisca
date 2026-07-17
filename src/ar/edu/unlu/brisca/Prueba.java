package ar.edu.unlu.brisca;

import ar.edu.unlu.brisca.controller.Controlador;
import ar.edu.unlu.brisca.model.Brisca;
import ar.edu.unlu.brisca.view.VistaConsolaSwing;
import ar.edu.unlu.brisca.view.VistaGUI;

import javax.swing.*;
import java.rmi.RemoteException;

/**
 * CLASE DE PRUEBA LOCAL
 * Esta clase se utiliza únicamente para pruebas locales de la interfaz y la lógica
 * sin necesidad de levantar el servidor RMI. No es el punto de entrada principal
 * de la aplicación distribuida (utilice AppCliente y AppServidor).
 */
public class Prueba {
    public static void main(String[] args) {
        String vista = (args.length > 0) ? args[0].toLowerCase() : "consola";

        try {
            Controlador controlador = new Controlador();
            Brisca modelo = new Brisca();
            controlador.setModeloRemoto(modelo);
            modelo.agregarObservador(controlador);

            if (vista.equals("consola")) {
                String nombre = JOptionPane.showInputDialog(
                        null,
                        "Ingrese su nombre de jugador:",
                        "Nombre de jugador",
                        JOptionPane.QUESTION_MESSAGE
                );
                if (nombre == null || nombre.isBlank()) nombre = "Jugador";
                
                String finalNombre = nombre;
                SwingUtilities.invokeLater(() -> new VistaConsolaSwing(controlador, finalNombre).iniciar());
            } else {
                String nombre = JOptionPane.showInputDialog(
                        null,
                        "Ingrese su nombre de jugador:",
                        "Nombre de jugador",
                        JOptionPane.QUESTION_MESSAGE
                );
                if (nombre == null || nombre.isBlank()) nombre = "Jugador";
                
                String finalNombre = nombre;
                SwingUtilities.invokeLater(() -> new VistaGUI(controlador, finalNombre).iniciar());
            }
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }
}
