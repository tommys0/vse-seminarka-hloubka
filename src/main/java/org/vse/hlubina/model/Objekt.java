package org.vse.hlubina.model;

/**
 * Pevný objekt v lokalitě (dveře, palanda, jistič), který hráč nemůže vzít, jen prohlížet nebo použít.
 * Je neměnný, jeho stav (např. zapnutý jistič) je v příznacích {@link HerniSvet}.
 */
public class Objekt {
    private final String id;
    private final String nazev;
    private final String popis;
    private final String idLokality;
    private final String priznakPoProhlednuti;  // např. videl_plaketu, jinak null

    public Objekt(String id, String nazev, String popis, String idLokality, String priznakPoProhlednuti) {
        this.id = id;
        this.nazev = nazev;
        this.popis = popis;
        this.idLokality = idLokality;
        this.priznakPoProhlednuti = priznakPoProhlednuti;
    }

    public String getId() { return id; }
    public String getNazev() { return nazev; }
    public String getPopis() { return popis; }
    public String getIdLokality() { return idLokality; }
    public String getPriznakPoProhlednuti() { return priznakPoProhlednuti; }
}
