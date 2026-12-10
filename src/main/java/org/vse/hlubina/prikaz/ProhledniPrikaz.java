
package org.vse.hlubina.prikaz;

import org.vse.hlubina.model.HerniSvet;
import org.vse.hlubina.model.Lokalita;
import org.vse.hlubina.model.Objekt;
import org.vse.hlubina.model.Predmet;
import org.vse.hlubina.postavy.Npc;

import java.text.Normalizer;
import java.util.Collection;
import java.util.List;
import java.util.Locale;

public class ProhledniPrikaz implements Prikaz {

    private final HerniSvet svet;
    private final Collection<Npc> npc;

    public ProhledniPrikaz(HerniSvet svet, Collection<Npc> npc) {
        this.svet = svet;
        this.npc = npc;
    }

    @Override
    public String getNazev() {
        return "prohledni";
    }

    @Override
    public String proved(String[] parametry) {

        Lokalita aktualni = svet.getAktualniLokalita();

        // Bez parametrů popíše aktuální lokaci.
        if (parametry == null || parametry.length == 0) {
            return aktualni.getNazev().toUpperCase()
                    + "\n" + aktualni.getPopis();
        }

        String hledany = normalizuj(String.join(" ", parametry));

        // 1. Hledání předmětu v aktuální lokaci.
        List<Predmet> predmety =
                svet.predmetyVLokalite(aktualni.getId());

        Predmet predmet = predmety.stream()
                .filter(p -> odpovida(p.getId(), p.getNazev(), hledany))
                .findFirst()
                .orElse(null);

        // 2. Hledání předmětu v inventáři.
        if (predmet == null) {
            predmet = svet.getInventar().getPredmety().stream()
                    .filter(p -> odpovida(p.getId(), p.getNazev(), hledany))
                    .findFirst()
                    .orElse(null);
        }

        if (predmet != null) {
            svet.prohledniPredmet(predmet.getId());

            return predmet.getNazev() + "\n" + predmet.getPopis();
        }

        // 3. Hledání objektu v aktuální lokaci.
        List<Objekt> objekty =
                svet.objektyVLokalite(aktualni.getId());

        Objekt objekt = objekty.stream()
                .filter(o -> odpovida(o.getId(), o.getNazev(), hledany))
                .findFirst()
                .orElse(null);

        if (objekt != null) {
            List<Predmet> odhalene =
                    svet.prohledniObjekt(objekt.getId());

            StringBuilder zprava = new StringBuilder();
            zprava.append(objekt.getNazev())
                    .append("\n")
                    .append(objekt.getPopis());

            if (!odhalene.isEmpty()) {
                zprava.append("\nNašel jsi: ");
                zprava.append(String.join(", ",
                        odhalene.stream()
                                .map(Predmet::getNazev)
                                .toList()));
                zprava.append(".");
            }

            return zprava.toString();
        }

        // 4. Hledání NPC v aktuální lokaci.
        if (npc != null) {
            Npc postava = npc.stream()
                    .filter(n -> n.jeVLokalite(aktualni.getId()))
                    .filter(n -> odpovida(
                            n.getId(), n.getJmeno(), hledany))
                    .findFirst()
                    .orElse(null);

            if (postava != null) {
                return postava.getJmeno()
                        + "\n" + postava.getPopis();
            }
        }

        return "Nic takového tu nevidíš.";
    }

    private boolean odpovida(
            String id, String nazev, String hledany) {

        return normalizuj(id).equals(hledany)
                || normalizuj(nazev).equals(hledany);
    }

    private String normalizuj(String text) {
        return Normalizer.normalize(
                        text.toLowerCase(Locale.ROOT).trim(),
                        Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "");
    }
}
