package org.vse.hlubina.model;

import java.util.List;

/**
 * Jedna místnost ponorky. Je neměnná. Sousedy odkazuje přes id, ne přes objekty,
 * protože data se načítají z lokality.json (viz také {@link Pruchod} pro podmíněné průchody).
 */
public class Lokalita {
    private final String id;
    private final String nazev;
    private final String popis;
    private final List<String> sousede;
    private final boolean cil;

    public Lokalita(String id, String nazev, String popis, List<String> sousede, boolean cil) {
        this.id = id;
        this.nazev = nazev;
        this.popis = popis;
        this.sousede = List.copyOf(sousede);
        this.cil = cil;
    }

    public String getId() { return id; }
    public String getNazev() { return nazev; }
    public String getPopis() { return popis; }
    public List<String> getSousede() { return sousede; }
    public boolean isCil() { return cil; }

    public boolean jeSoused(String idLokality) {
        return sousede.contains(idLokality);
    }
}
