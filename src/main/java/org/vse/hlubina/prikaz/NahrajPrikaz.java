package org.vse.hlubina.prikaz;

import org.vse.hlubina.model.HerniSvet;
import org.vse.hlubina.save.SaveManager;

public class NahrajPrikaz implements Prikaz {
    private final HerniSvet svet;
    private final SaveManager save;

    public NahrajPrikaz(HerniSvet svet, SaveManager save) {
        this.svet = svet;
        this.save = save;
    }

    @Override
    public String getNazev() {
        return "nahraj";
    }

    @Override
    public String proved(String[] parametry) {
        return save.nahraj(parametry == null || parametry.length == 0 ? null : parametry[0], svet);
    }
}
