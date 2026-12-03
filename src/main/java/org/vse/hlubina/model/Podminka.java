package org.vse.hlubina.model;

/** Jedna podmínka průchodu. Když není splněná, hráč dostane její hlášku. */
public class Podminka {
    public enum Typ { PRIZNAK, PREDMET, KAPITAN_NEJDE }

    private final Typ typ;
    private final String hodnota;   // název příznaku nebo id předmětu, u KAPITAN_NEJDE null
    private final String hlaska;

    public Podminka(Typ typ, String hodnota, String hlaska) {
        this.typ = typ;
        this.hodnota = hodnota;
        this.hlaska = hlaska;
    }

    public Typ getTyp() { return typ; }
    public String getHodnota() { return hodnota; }
    public String getHlaska() { return hlaska; }

    public boolean jeSplnena(HerniSvet svet) {
        return switch (typ) {
            case PRIZNAK -> svet.mamePriznak(hodnota);
            case PREDMET -> svet.getInventar().obsahuje(hodnota);
            case KAPITAN_NEJDE -> !svet.kapitanJdeSHracem();
        };
    }
}
