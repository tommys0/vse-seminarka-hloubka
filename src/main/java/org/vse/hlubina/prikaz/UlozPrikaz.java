package org.vse.hlubina.prikaz;

import org.vse.hlubina.model.HerniSvet;
import org.vse.hlubina.save.SaveManager;

public class UlozPrikaz implements Prikaz {
    private final HerniSvet svet;
    private final SaveManager save;

    public UlozPrikaz(HerniSvet svet, SaveManager save) {
        this.svet = svet;
        this.save = save;
    }

    @Override
    public String getNazev() {
        return "uloz";
    }

    @Override
    public String proved(String[] parametry) {
        return save.uloz(parametry == null || parametry.length == 0 ? null : parametry[0], svet);
    }
}
