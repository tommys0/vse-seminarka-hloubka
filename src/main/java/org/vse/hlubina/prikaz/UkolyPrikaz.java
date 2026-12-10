package org.vse.hlubina.prikaz;

import org.vse.hlubina.model.HerniSvet;

/** Výpis questů (GDD kap. 6.7). Kroky se odškrtávají podle příznaků světa. */
public class UkolyPrikaz implements Prikaz {
    private final HerniSvet svet;

    public UkolyPrikaz(HerniSvet svet) {
        this.svet = svet;
    }

    @Override
    public String getNazev() {
        return "ukoly";
    }

    @Override
    public String proved(String[] parametry) {
        StringBuilder sb = new StringBuilder("Uniknout z Kosatky (hlavní úkol)\n");
        sb.append(krok(svet.mamePriznak("jistic_zapnuty"), "Zapnout proud ke kapsli")).append('\n');
        sb.append(krok(svet.mamePriznak("kod_znam") || svet.mamePriznak("videl_zapisnik"), "Zjistit kód")).append('\n');
        sb.append(krok(svet.isKonec(), "Spustit kapsli"));
        boolean osetreny = svet.mamePriznak("kapitan_osetreny");
        if (osetreny || svet.mamePriznak("ukol_kapitan_prijat")) {
            sb.append("\n\nPomoc kapitánovi (vedlejší úkol)\n");
            sb.append(krok(osetreny, "Přinést kapitánovi lékárničku z ošetřovny"));
        }
        return sb.toString();
    }

    private static String krok(boolean hotovo, String text) {
        return (hotovo ? "  [x] " : "  [ ] ") + text;
    }
}
