package org.vse.hlubina.prikaz;

import org.vse.hlubina.model.HerniSvet;
import org.vse.hlubina.model.Lokalita;
import org.vse.hlubina.model.Objekt;
import org.vse.hlubina.model.Predmet;

import java.text.Normalizer;
import java.util.List;
import java.util.Locale;

public class VezmiPrikaz implements Prikaz {

    private final HerniSvet svet;

    public VezmiPrikaz(HerniSvet svet) {
        this.svet = svet;
    }

    @Override
    public String getNazev() {
        return "vezmi";
    }

    @Override
    public String proved(String[] parametry) {
        if (parametry == null || parametry.length == 0) {
            return "Co chceš vzít?";
        }

        String hledany = normalizuj(String.join(" ", parametry));
        Lokalita aktualni = svet.getAktualniLokalita();

        List<Predmet> predmety = svet.predmetyVLokalite(aktualni.getId());

        Predmet predmet = predmety.stream()
                .filter(p -> odpovida(p.getId(), p.getNazev(), hledany))
                .findFirst()
                .orElse(null);

        if (predmet == null) {
            List<Objekt> objekty = svet.objektyVLokalite(aktualni.getId());

            boolean jeObjekt = objekty.stream()
                    .anyMatch(o -> odpovida(o.getId(), o.getNazev(), hledany));

            if (jeObjekt) {
                return "To se vzít nedá.";
            }

            org.vse.hlubina.postavy.Kapitan kapitan = svet.getKapitan();
            if (kapitan != null && kapitan.jeVLokalite(aktualni.getId())
                    && odpovida(kapitan.getId(), kapitan.getJmeno(), hledany)) {
                return "Kapitána nemůžeš jen tak vzít. Promluv si s ním (mluv kapitan). "
                        + "Až ho ošetříš lékárničkou, může jít s tebou.";
            }

            return "Nic takového tu není.";
        }

        if (svet.getInventar().jePlny()) {
            return "Víc toho neuneseš. Nejdřív něco polož.";
        }

        if (!svet.vezmiPredmet(predmet.getId())) {
            return "To se vzít nedá.";
        }

        return "Vzal jsi: " + predmet.getNazev() + ".";
    }

    private boolean odpovida(String id, String nazev, String hledany) {
        return normalizuj(id).equals(hledany)
                || normalizuj(nazev).equals(hledany);
    }

    private String normalizuj(String text) {
        return Normalizer.normalize(
                text.toLowerCase(Locale.ROOT).trim(),
                Normalizer.Form.NFD
        ).replaceAll("\\p{M}", "");
    }
}