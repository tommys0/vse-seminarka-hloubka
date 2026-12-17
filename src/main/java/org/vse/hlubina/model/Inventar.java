package org.vse.hlubina.model;

import java.util.ArrayList;
import java.util.List;

/** Inventář hráče s pevnou kapacitou. Každý předmět v něm může být nejvýš jednou. */
public class Inventar {
    private final int kapacita;
    private final List<Predmet> predmety = new ArrayList<>();

    public Inventar(int kapacita) {
        this.kapacita = kapacita;
    }

    public int getKapacita() { return kapacita; }
    public List<Predmet> getPredmety() { return List.copyOf(predmety); }

    /** Vrátí false, když je inventář plný (nebo předmět už v něm je). */
    public boolean pridej(Predmet predmet) {
        if (jePlny() || obsahuje(predmet.getId())) {
            return false;
        }
        predmety.add(predmet);
        return true;
    }

    /** Vrátí true, když předmět v inventáři byl a odebral se. */
    public boolean odeber(String idPredmetu) {
        return predmety.removeIf(p -> p.getId().equals(idPredmetu));
    }

    public boolean obsahuje(String idPredmetu) {
        return predmety.stream().anyMatch(p -> p.getId().equals(idPredmetu));
    }

    public boolean jePlny() {
        return predmety.size() >= kapacita;
    }

    /** Např. „Máš u sebe (2/4): páčidlo, zápisník.“ */
    public String vypis() {
        if (predmety.isEmpty()) {
            return "Nemáš u sebe nic.";
        }
        List<String> nazvy = predmety.stream().map(Predmet::getNazev).toList();
        return "Máš u sebe (" + predmety.size() + "/" + kapacita + "): " + String.join(", ", nazvy) + ".";
    }
}
