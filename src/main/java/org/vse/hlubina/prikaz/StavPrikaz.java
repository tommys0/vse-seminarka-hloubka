package org.vse.hlubina.prikaz;

import org.vse.hlubina.model.HerniSvet;
import org.vse.hlubina.postavy.Kapitan;

public class StavPrikaz implements Prikaz {
    private final HerniSvet svet;

    public StavPrikaz(HerniSvet svet) {
        this.svet = svet;
    }

    @Override
    public String getNazev() {
        return "stav";
    }

    @Override
    public String proved(String[] parametry) {
        StringBuilder sb = new StringBuilder("Kyslík: " + Math.max(0, svet.getKyslik()));
        Kapitan kapitan = svet.getKapitan();
        if (kapitan != null) {
            sb.append("\nKapitán: ").append(kapitan.getStavText())
                    .append(" (").append(svet.getLokalita(kapitan.getIdLokality()).getNazev()).append(")");
        }
        return sb.toString();
    }
}
