package org.vse.hlubina.model;

import java.util.List;

/** Podmíněný průchod jedním směrem (odkud -> kam). Pro oba směry se zapíše dvakrát. */
public class Pruchod {
    private final String odkud;
    private final String kam;
    private final List<Podminka> podminky;

    public Pruchod(String odkud, String kam, List<Podminka> podminky) {
        this.odkud = odkud;
        this.kam = kam;
        this.podminky = List.copyOf(podminky);
    }

    public String getOdkud() { return odkud; }
    public String getKam() { return kam; }
    public List<Podminka> getPodminky() { return podminky; }

    public boolean jeProchozi(HerniSvet svet) {
        return hlaskaZablokovani(svet) == null;
    }

    /** Hláška první nesplněné podmínky, null když se dá projít. */
    public String hlaskaZablokovani(HerniSvet svet) {
        for (Podminka podminka : podminky) {
            if (!podminka.jeSplnena(svet)) {
                return podminka.getHlaska();
            }
        }
        return null;
    }
}
