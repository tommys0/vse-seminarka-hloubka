package org.vse.hlubina.prikaz;

import org.vse.hlubina.model.HerniSvet;
import org.vse.hlubina.model.Predmet;

public class PolozPrikaz implements Prikaz {
    private final HerniSvet svet;

    public PolozPrikaz(HerniSvet svet) {
        this.svet = svet;
    }

    @Override
    public String getNazev() {
        return "poloz";
    }

    @Override
    public String proved(String[] parametry) {
        if (parametry == null || parametry.length == 0) {
            return "Co chceš položit?";
        }
        String hledany = Hledani.spoj(parametry);
        Predmet predmet = svet.getInventar().getPredmety().stream()
                .filter(p -> Hledani.shoda(p.getId(), p.getNazev(), hledany))
                .findFirst().orElse(null);
        if (predmet == null) {
            return "Nic takového u sebe nemáš.";
        }
        String zakaz = svet.hlaskaNelzePolozit(predmet.getId());
        if (zakaz != null) {
            return zakaz;
        }
        svet.presunPredmet(predmet.getId(), svet.getAktualniLokalita().getId());
        return "Položil jsi: " + predmet.getNazev() + ".";
    }
}
