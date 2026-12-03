package org.vse.hlubina.model;

import java.util.ArrayList;
import java.util.List;

public class Inventar {
    private final int kapacita;
    private final List<Predmet> predmety = new ArrayList<>();

    public Inventar(int kapacita) {
        this.kapacita = kapacita;
    }

    public int getKapacita() { return kapacita; }
    public List<Predmet> getPredmety() { return List.copyOf(predmety); }

    public boolean pridej(Predmet predmet) { return false; } // TODO
    public boolean odeber(String idPredmetu) { return false; } // TODO
    public boolean obsahuje(String idPredmetu) { return false; } // TODO
    public boolean jePlny() { return false; } // TODO
    public String vypis() { return ""; } // TODO
}
