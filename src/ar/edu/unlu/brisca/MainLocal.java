package ar.edu.unlu.brisca;

import ar.edu.unlu.brisca.controller.Controlador;
import ar.edu.unlu.brisca.model.Brisca;
import ar.edu.unlu.brisca.view.VistaConsola;
import ar.edu.unlu.brisca.view.VistaGUI;

import javax.swing.*;
import java.rmi.RemoteException;

public class MainLocal {
    public static void main(String[] args) {
        String vista = (args.length > 0) ? args[0].toLowerCase() : "consola";
        
        String nombre = JOptionPane.showInputDialog(
                null,
                "Ingrese su nombre de jugador:",
                "Nombre de jugador",
                JOptionPane.QUESTION_MESSAGE
        );
        if (nombre == null || nombre.isBlank()) nombre = "Jugador";

        try {
            Controlador controlador = new Controlador();
            Brisca modelo = new Brisca();
            controlador.setModeloRemoto(modelo);
            modelo.agregarObservador(controlador);

            if (vista.equals("consola")) {
                new VistaConsola(controlador).iniciar();
            } else {
                String finalNombre = nombre;
                SwingUtilities.invokeLater(() -> new VistaGUI(controlador, finalNombre).iniciar());
            }
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }
}
