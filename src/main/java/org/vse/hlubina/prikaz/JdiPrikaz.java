
package org.vse.hlubina.prikaz;

import org.vse.hlubina.model.HerniSvet;
import org.vse.hlubina.model.Lokalita;
import org.vse.hlubina.model.VypisLokality;
import org.vse.hlubina.postavy.Npc;

import java.util.Collection;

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
            return "Takové místo na lodi neznám.";
        }

        String blokovani = svet.hlaskaZablokovani(cil);

        if (blokovani != null) {
            return blokovani;
        }

        HerniSvet.VysledekPresunu vysledek = svet.presun(cil);

        if (vysledek != HerniSvet.VysledekPresunu.PRESUNUTO) {
            return "Odsud se tam přímo dostat nedá.";
        }

        return VypisLokality.popis(svet);
    }
}
