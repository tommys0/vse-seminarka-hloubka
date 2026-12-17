package org.vse.hlubina.postavy;

import org.vse.hlubina.model.HerniSvet;

import java.util.List;

/**
 * Úkol z questy.json. Kroky se odškrtávají automaticky podle příznaků světa: krok je splněný, když je nastavený
 * kterýkoli z jeho příznaků. Vedlejší úkol se ukáže, až když je nastavený některý z příznaků v zobrazitPriPriznaku
 * (prázdný seznam = vidět hned od začátku).
 */
public record Quest(String id, String nazev, String typ, List<String> zobrazitPriPriznaku, List<Krok> kroky) {

    public record Krok(String text, List<String> splnenoPriznaky) {
        public boolean jeSplnen(HerniSvet svet) {
            return splnenoPriznaky != null && splnenoPriznaky.stream().anyMatch(svet::mamePriznak);
        }
    }

    public boolean jeViditelny(HerniSvet svet) {
        return zobrazitPriPriznaku == null || zobrazitPriPriznaku.isEmpty()
                || zobrazitPriPriznaku.stream().anyMatch(svet::mamePriznak);
    }

    public boolean jeSplnen(HerniSvet svet) {
        return kroky.stream().allMatch(k -> k.jeSplnen(svet));
    }
}
