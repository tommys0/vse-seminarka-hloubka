package org.vse.hlubina.prikaz;

import org.vse.hlubina.postavy.QuestManager;

/** Výpis úkolů (GDD kap. 6.7). Úkoly a jejich kroky spravuje {@link QuestManager}. */
public class UkolyPrikaz implements Prikaz {
    private final QuestManager questy;

    public UkolyPrikaz(QuestManager questy) {
        this.questy = questy;
    }

    @Override
    public String getNazev() {
        return "ukoly";
    }

    @Override
    public String proved(String[] parametry) {
        return questy.vypisUkolu();
    }
}
