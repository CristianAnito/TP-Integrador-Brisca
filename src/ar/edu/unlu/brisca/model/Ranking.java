package ar.edu.unlu.brisca.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Ranking implements Serializable {

    private List<RegistroRanking> top5 = new ArrayList<>();

    public void agregarRegistro(RegistroRanking registro){
        top5.add(registro); // Agrego el registro a la lista de top5
        top5.sort((a,b) -> Integer.compare(b.getPuntos(), a.getPuntos())); // Ordeno de mayor a menor

        if (top5.size() > 5){
            top5 = new ArrayList<>(top5.subList(0,5)); // Mantengo los primeros 5
        }

    }

    public List<RegistroRanking> getTop5() {
        return top5;
    }
}
