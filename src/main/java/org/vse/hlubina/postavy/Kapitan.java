package org.vse.hlubina.postavy;

// Kostra podle kontraktu, aby šel přeložit model. Implementace je na D.
public class Kapitan {
    public enum Stav { ZRANENY, OSETRENY, JDE_S_HRACEM }

    private Stav stav = Stav.ZRANENY;
    private String idLokality;

    public Stav getStav() { return stav; }
    public String getIdLokality() { return idLokality; }
    public boolean jdeSHracem() { return stav == Stav.JDE_S_HRACEM; }
    public void osetri() { }
    public void presunNaLokalitu(String id) { idLokality = id; }
}
