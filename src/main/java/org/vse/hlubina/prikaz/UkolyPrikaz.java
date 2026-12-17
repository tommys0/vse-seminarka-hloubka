package org.vse.hlubina.prikaz;

import org.vse.hlubina.model.HerniSvet;
import org.vse.hlubina.postavy.QuestManager;

/** Výpis questů (GDD kap. 6.7). Kroky se odškrtávají podle příznaků světa. */
public class UkolyPrikaz implements Prikaz {
    private final QuestManager questManager;

    public UkolyPrikaz(HerniSvet svet) {
        this(new QuestManager(svet));
    }

    public UkolyPrikaz(QuestManager questManager) {
        this.questManager = questManager;
    }

    @Override
    public String getNazev() {
        return "ukoly";
    }

    @Override
    public String proved(String[] parametry) {
        return questManager.vypisUkolu();
    }
}
