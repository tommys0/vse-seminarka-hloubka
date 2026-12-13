package org.vse.hlubina.postavy;

import org.vse.hlubina.model.HerniSvet;

import java.util.List;

/**
 * Jeden úkol (quest) a vyhodnocování jeho dílčích kroků.
 * @author Jiří Jež
 */
public class Quest {
    private final String id;
    private final String nazev;
    private final String zadani;
    private final String odmena;
    private final boolean hlavni;
    private final String spousteciPriznak;
    private final List<Krok> kroky;

    private boolean aktivni;
    private boolean splneny;

    public Quest(String id, String nazev, String zadani, String odmena,
                 boolean hlavni, String spousteciPriznak, List<Krok> kroky) {
        this.id = id;
        this.nazev = nazev;
        this.zadani = zadani;
        this.odmena = odmena;
        this.hlavni = hlavni;
        this.spousteciPriznak = spousteciPriznak;
        this.kroky = kroky != null ? List.copyOf(kroky) : List.of();
        this.aktivni = hlavni;
    }

    public String getId() {
        return id;
    }

    public String getNazev() {
        return nazev;
    }

    public String getZadani() {
        return zadani;
    }

    public String getOdmena() {
        return odmena;
    }

    public boolean isHlavni() {
        return hlavni;
    }

    public String getSpousteciPriznak() {
        return spousteciPriznak;
    }

    public List<Krok> getKroky() {
        return kroky;
    }

    public boolean isAktivni() {
        return aktivni;
    }

    public boolean isSplneny() {
        return splneny;
    }

    /** Přepočítá všechny kroky; splněný úkol se zároveň označí jako aktivní (např. ošetření před přijetím). */
    public void vyhodnot(HerniSvet svet) {
        kroky.forEach(k -> k.vyhodnot(svet));
        boolean vseSplneno = !kroky.isEmpty() && kroky.stream().allMatch(Krok::isSplneno);
        if (vseSplneno) {
            this.splneny = true;
            this.aktivni = true;
        } else {
            this.splneny = false;
            this.aktivni = hlavni || (spousteciPriznak != null && svet.mamePriznak(spousteciPriznak));
        }
    }

    /** Dílčí krok questu se svými podmínkami splnění. */
    public static class Krok {
        private final String id;
        private final String text;
        private final List<String> splnenoPriznaky;
        private final boolean splnenoKoncemHry;
        private final boolean splnenoOsetrenimKapitana;
        private boolean splneno;

        public Krok(String id, String text, List<String> splnenoPriznaky,
                    boolean splnenoKoncemHry, boolean splnenoOsetrenimKapitana) {
            this.id = id;
            this.text = text;
            this.splnenoPriznaky = splnenoPriznaky != null ? List.copyOf(splnenoPriznaky) : List.of();
            this.splnenoKoncemHry = splnenoKoncemHry;
            this.splnenoOsetrenimKapitana = splnenoOsetrenimKapitana;
        }

        public String getId() {
            return id;
        }

        public String getText() {
            return text;
        }

        public boolean isSplneno() {
            return splneno;
        }

        /** Vyhodnotí krok podle příznaků světa, výherního konce nebo ošetření kapitána. */
        void vyhodnot(HerniSvet svet) {
            boolean dlePriznaku = splnenoPriznaky.stream().anyMatch(svet::mamePriznak);
            boolean dleKonce = splnenoKoncemHry && svet.isKonec()
                    && !HerniSvet.KONEC_KYSLIK.equals(svet.getIdKonce());
            boolean dleKapitana = splnenoOsetrenimKapitana && svet.getKapitan() != null
                    && svet.getKapitan().getStav() != Kapitan.Stav.ZRANENY;
            this.splneno = dlePriznaku || dleKonce || dleKapitana;
        }
    }
}
