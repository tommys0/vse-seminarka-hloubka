package org.vse.hlubina.postavy;

import java.util.List;

public class Kapitan extends Npc {
    public enum Stav { ZRANENY, OSETRENY, JDE_S_HRACEM }

    private Stav stav;

    public Kapitan() {
        this("kapitan", "kapitán Novotný", "Kapitán ponorky Kosatka.", "ridici", Stav.ZRANENY);
    }

    public Kapitan(String id, String jmeno, String popis, String idLokality, Stav vychoziStav) {
        super(id, jmeno, popis, idLokality,
                List.of("ZRANENY", "OSETRENY", "JDE_S_HRACEM"),
                vychoziStav != null ? vychoziStav.name() : Stav.ZRANENY.name(),
                false);
        this.stav = vychoziStav != null ? vychoziStav : Stav.ZRANENY;
    }

    public Stav getStav() {
        return stav;
    }

    public boolean jdeSHracem() {
        return stav == Stav.JDE_S_HRACEM;
    }

    public void osetri() {
        if (stav == Stav.ZRANENY) {
            stav = Stav.OSETRENY;
            setAktualniStav(stav.name());
        }
    }

    public boolean pripojSeKHraci() {
        if (stav != Stav.OSETRENY) {
            return false;
        }
        stav = Stav.JDE_S_HRACEM;
        setAktualniStav(stav.name());
        return true;
    }

    public boolean pockejTady(String idLokality) {
        if (stav != Stav.JDE_S_HRACEM) {
            return false;
        }
        stav = Stav.OSETRENY;
        setAktualniStav(stav.name());
        if (idLokality != null) {
            setIdLokality(idLokality);
        }
        return true;
    }

    public boolean pockejTady() {
        return pockejTady(getIdLokality());
    }

    public void presunNaLokalitu(String id) {
        setIdLokality(id);
    }

    // pro nacteni ulozene hry
    public void nastavStav(Stav novyStav) {
        if (novyStav != null) {
            this.stav = novyStav;
            setAktualniStav(novyStav.name());
        }
    }

    public String getStavText() {
        return switch (stav) {
            case ZRANENY -> "zraněný";
            case OSETRENY -> "ošetřený";
            case JDE_S_HRACEM -> "jde s tebou";
        };
    }

    public String textPoOsetreni(String kod) {
        return "Obvázal jsi kapitánovi nohu.\nKapitán: „Díky. Kód ke kapsli je " + kod + ".“";
    }
}
