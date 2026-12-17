package org.vse.hlubina.prikaz;

import org.vse.hlubina.data.Nastaveni;
import org.vse.hlubina.model.HerniSvet;
import org.vse.hlubina.postavy.Konec;

/** zadej &lt;kód&gt; v záchranné kapsli (GDD kap. 6.8). Správný kód hru ukončí výhrou. */
public class ZadejPrikaz implements Prikaz {
    private final HerniSvet svet;
    private final Nastaveni nastaveni;

    public ZadejPrikaz(HerniSvet svet, Nastaveni nastaveni) {
        this.svet = svet;
        this.nastaveni = nastaveni;
    }

    @Override
    public String getNazev() {
        return "zadej";
    }

    @Override
    public String proved(String[] parametry) {
        if (!svet.getAktualniLokalita().isCil()) {
            return "Tady není nic, kam by se dal kód zadat.";
        }
        String kod = parametry == null ? "" : String.join("", parametry);
        if (!kod.matches("\\d{" + nastaveni.delkaKodu() + "}")) {
            return "Kód má " + slovo(nastaveni.delkaKodu()) + " číslic.";
        }
        if (kod.equals(svet.getSpravnyKod())) {
            svet.nastavPriznak("kapsle_spustena");   // poslední krok hlavního úkolu
            svet.ukonciHru(svet.kapitanJdeSHracem() ? Konec.OBA_PREZILI : Konec.SAM_PREZIL);
            return "";   // závěrečný text vypíše Hra
        }
        svet.zmenKyslik(-nastaveni.trestZaSpatnyKod());
        return "Nesprávný kód. Systém se resetuje…\nKyslík: " + Math.max(0, svet.getKyslik());
    }

    private static String slovo(int pocet) {
        return switch (pocet) {
            case 4 -> "čtyři";
            case 5 -> "pět";
            case 6 -> "šest";
            case 7 -> "sedm";
            case 8 -> "osm";
            default -> String.valueOf(pocet);
        };
    }
}
