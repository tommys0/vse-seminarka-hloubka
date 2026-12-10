package org.vse.hlubina.model;

import java.util.List;

/**
 * Jedna platná kombinace pro příkaz {@code pouzij} (GDD kap. 6.4). Data jsou v interakce.json,
 * pravidla (kdo ji spustí a kdy) řeší příkaz PouzijPrikaz.
 * Předmět i cíl můžou být null: {@code pouzij svicka} nemá cíl, {@code pouzij jistic} nemá předmět.
 */
public class Interakce {
    private final String predmet;
    private final String cil;
    private final String lokalita;              // kde platí, null = kdekoli
    private final String jizProvedenoPriznak;   // když je příznak nastavený, hráč dostane textJizProvedeno
    private final List<String> nastavPriznaky;
    private final int zmenaKysliku;
    private final boolean osetriKapitana;
    private final boolean spotrebujePredmet;
    private final String textUspech;
    private final String textJizProvedeno;

    public Interakce(String predmet, String cil, String lokalita, String jizProvedenoPriznak,
                     List<String> nastavPriznaky, int zmenaKysliku, boolean osetriKapitana,
                     boolean spotrebujePredmet, String textUspech, String textJizProvedeno) {
        this.predmet = predmet;
        this.cil = cil;
        this.lokalita = lokalita;
        this.jizProvedenoPriznak = jizProvedenoPriznak;
        this.nastavPriznaky = List.copyOf(nastavPriznaky);
        this.zmenaKysliku = zmenaKysliku;
        this.osetriKapitana = osetriKapitana;
        this.spotrebujePredmet = spotrebujePredmet;
        this.textUspech = textUspech;
        this.textJizProvedeno = textJizProvedeno;
    }

    public String getPredmet() { return predmet; }
    public String getCil() { return cil; }
    public String getLokalita() { return lokalita; }
    public String getJizProvedenoPriznak() { return jizProvedenoPriznak; }
    public List<String> getNastavPriznaky() { return nastavPriznaky; }
    public int getZmenaKysliku() { return zmenaKysliku; }
    public boolean isOsetriKapitana() { return osetriKapitana; }
    public boolean isSpotrebujePredmet() { return spotrebujePredmet; }
    public String getTextUspech() { return textUspech; }
    public String getTextJizProvedeno() { return textJizProvedeno; }

    /** Sedí tato kombinace na zadaný předmět a cíl (oba můžou být null)? */
    public boolean odpovida(String idPredmetu, String idCile) {
        return java.util.Objects.equals(predmet, idPredmetu) && java.util.Objects.equals(cil, idCile);
    }
}
