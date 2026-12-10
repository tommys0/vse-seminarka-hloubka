
package org.vse.hlubina.prikaz;

import org.vse.hlubina.model.HerniSvet;
import org.vse.hlubina.model.Lokalita;
import org.vse.hlubina.model.Predmet;
import org.vse.hlubina.postavy.Npc;

import java.util.Collection;
import java.util.List;

public class JdiPrikaz implements Prikaz {

    private final HerniSvet svet;
    private final Collection<Npc> npc;

    public JdiPrikaz(HerniSvet svet, Collection<Npc> npc) {
        this.svet = svet;
        this.npc = npc;
    }

    @Override
    public String getNazev() {
        return "jdi";
    }

    @Override
    public String proved(String[] parametry) {
        if (parametry == null || parametry.length == 0) {
            return "Musíš zadat, kam chceš jít.";
        }

        int zacatek = parametry[0].equals("do") ? 1 : 0;

        if (zacatek >= parametry.length) {
            return "Musíš zadat cílovou lokaci.";
        }

        String cil = String.join(" ",
                java.util.Arrays.copyOfRange(parametry, zacatek, parametry.length));

        Lokalita cilovaLokalita = svet.getLokalita(cil);

        if (cilovaLokalita == null) {
            return "Taková lokalita neexistuje.";
        }

        String blokovani = svet.hlaskaZablokovani(cil);

        if (blokovani != null) {
            return blokovani;
        }

        HerniSvet.VysledekPresunu vysledek = svet.presun(cil);

        if (vysledek != HerniSvet.VysledekPresunu.PRESUNUTO) {
            return "Tam se teď nemůžeš dostat.";
        }

        Lokalita aktualni = svet.getAktualniLokalita();
        StringBuilder zprava = new StringBuilder();

        zprava.append(aktualni.getNazev().toUpperCase())
                .append("\n")
                .append(aktualni.getPopis())
                .append("\n\n");

        List<Predmet> predmety =
                svet.predmetyVLokalite(aktualni.getId());

        if (!predmety.isEmpty()) {
            zprava.append("Vidíš zde: ");
            zprava.append(String.join(", ",
                    predmety.stream().map(Predmet::getNazev).toList()));
            zprava.append(".\n");
        }

        for (Npc postava : npc) {
            if (postava.jeVLokalite(aktualni.getId())) {
                zprava.append("Postava: ")
                        .append(postava.getJmeno())
                        .append(".\n");
            }
        }

        zprava.append("Východy: ");

        zprava.append(String.join(", ",
                aktualni.getSousede().stream()
                        .map(id -> svet.getLokalita(id).getNazev())
                        .toList()));

        zprava.append("\nKyslík: ")
                .append(svet.getKyslik());

        if (svet.isKonec()) {
            zprava.append("\nDošel ti kyslík. Hra končí.");
        }

        return zprava.toString();
    }
}
