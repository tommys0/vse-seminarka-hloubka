package org.vse.hlubina.model;

/**
 * Přenosný předmět (páčidlo, zápisník, lékárnička...). Je neměnný, kde leží a zda je odhalený,
 * si pamatuje {@link HerniSvet}. Skrytý předmět se objeví až po prohlédnutí objektu, který ho odhaluje.
 */
public class Predmet {
    private final String id;
    private final String nazev;
    private final String popis;
    private final boolean skryty;
    private final String odhaluje;              // id objektu, který předmět odhalí (palanda, skrinka), jinak null
    private final String vychoziLokalita;
    private final String priznakPoProhlednuti;  // např. videl_zapisnik, jinak null
    private final String nelzePolozitV;         // id lokality, kde ho nejde položit (pristroj -> strojovna), jinak null
    private final String hlaskaNelzePolozit;

    public Predmet(String id, String nazev, String popis, boolean skryty, String odhaluje, String vychoziLokalita,
                   String priznakPoProhlednuti, String nelzePolozitV, String hlaskaNelzePolozit) {
        this.id = id;
        this.nazev = nazev;
        this.popis = popis;
        this.skryty = skryty;
        this.odhaluje = odhaluje;
        this.vychoziLokalita = vychoziLokalita;
        this.priznakPoProhlednuti = priznakPoProhlednuti;
        this.nelzePolozitV = nelzePolozitV;
        this.hlaskaNelzePolozit = hlaskaNelzePolozit;
    }

    public String getId() { return id; }
    public String getNazev() { return nazev; }
    public String getPopis() { return popis; }
    public boolean isSkryty() { return skryty; }
    public String getOdhaluje() { return odhaluje; }
    public String getVychoziLokalita() { return vychoziLokalita; }
    public String getPriznakPoProhlednuti() { return priznakPoProhlednuti; }
    public String getNelzePolozitV() { return nelzePolozitV; }
    public String getHlaskaNelzePolozit() { return hlaskaNelzePolozit; }
}
