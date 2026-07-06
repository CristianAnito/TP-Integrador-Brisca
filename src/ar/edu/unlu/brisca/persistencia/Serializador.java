package ar.edu.unlu.brisca.persistencia;

import ar.edu.unlu.brisca.model.Brisca;
import ar.edu.unlu.brisca.model.Ranking;

import java.io.*;

public class Serializador {
    private static final String ARCHIVO_PARTIDA = "partida.dat";
    private static final String ARCHIVO_RANKING = "ranking.dat";

    public static void guardarPartida(Brisca juego){
        try (ObjectOutputStream guardar = new ObjectOutputStream(new FileOutputStream(ARCHIVO_PARTIDA))) {

            guardar.writeObject(juego);
            System.out.println(">> Partida guardada correctamente.");

        } catch (IOException e) {
            System.out.println(">> Error al guardar partida.");
        }
    }

    public static Brisca cargarPartida(){
        try (ObjectInputStream cargar = new ObjectInputStream(new FileInputStream(ARCHIVO_PARTIDA))) {

            return (Brisca) cargar.readObject();

        } catch (Exception e) {
            System.out.println(">> No existe partida guardada.");
            return null;
        }
    }

    public static void guardarRanking(Ranking ranking){
        try (ObjectOutputStream guardar = new ObjectOutputStream(new FileOutputStream(ARCHIVO_RANKING))) {

            guardar.writeObject(ranking);

        } catch (IOException e) {
            System.out.println(">> Error al registrar ranking.");
        }
    }

    public static Ranking cargarRanking(){
        try (ObjectInputStream cargar = new ObjectInputStream(new FileInputStream(ARCHIVO_RANKING))) {

            return (Ranking) cargar.readObject();

        } catch (Exception e) {
            System.out.println(">> No existe ranking guardado.");
            return null;
        }
    }
}
