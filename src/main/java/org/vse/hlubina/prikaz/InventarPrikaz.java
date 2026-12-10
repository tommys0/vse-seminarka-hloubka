package org.vse.hlubina.prikaz;

import org.vse.hlubina.model.HerniSvet;

public class InventarPrikaz implements Prikaz {
    private final HerniSvet svet;

    public InventarPrikaz(HerniSvet svet) {
        this.svet = svet;
    }

    @Override
    public String getNazev() {
        return "inventar";
    }

    @Override
    public String proved(String[] parametry) {
        return svet.getInventar().vypis();
    }
}
