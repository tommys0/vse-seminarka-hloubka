package org.vse.hlubina.postavy;

import java.util.List;

/**
 * Kapitán Novotný a jeho stavový automat (zraněný, ošetřený, jde s hráčem).
 * @author Jiří Jež
 */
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

    /** Ošetří zraněného kapitána (přechod ZRANENY -> OSETRENY). */
    public void osetri() {
        if (stav == Stav.ZRANENY) {
            stav = Stav.OSETRENY;
            setAktualniStav(stav.name());
        }
    }

    /** Připojí ošetřeného kapitána k hráči (přechod OSETRENY -> JDE_S_HRACEM). */
    public boolean pripojSeKHraci() {
        if (stav != Stav.OSETRENY) {
            return false;
        }
        stav = Stav.JDE_S_HRACEM;
        setAktualniStav(stav.name());
        return true;
    }

    /** Nechá kapitána čekat v zadané lokalitě (návrat JDE_S_HRACEM -> OSETRENY). */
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

    /** Přesune kapitána do zadané lokality (volá se při pohybu s hráčem). */
    public void presunNaLokalitu(String id) {
        setIdLokality(id);
    }

    /** Nastaví stav kapitána přímo (pro načtení uložené hry). */
    public void nastavStav(Stav novyStav) {
        if (novyStav != null) {
            this.stav = novyStav;
            setAktualniStav(novyStav.name());
        }
    }

    /** Krátký český popis aktuálního stavu pro příkaz stav. */
    public String getStavText() {
        return switch (stav) {
            case ZRANENY -> "zraněný";
            case OSETRENY -> "ošetřený";
            case JDE_S_HRACEM -> "jde s tebou";
        };
    }

    /** Hláška po ošetření kapitána s dosazeným kódem kapsle. */
    public String textPoOsetreni(String kod) {
        return "Obvázal jsi kapitánovi nohu.\nKapitán: „Díky. Kód ke kapsli je " + kod + ".“";
    }
}
