package org.vse.hlubina.prikaz;

import java.text.Normalizer;
import java.util.Locale;

/** Pomocné funkce pro příkazy: porovnání zadaného textu s id nebo názvem věci bez ohledu na diakritiku. */
final class Hledani {
    private Hledani() {
    }

    static String normalizuj(String text) {
        return Normalizer.normalize(text.toLowerCase(Locale.ROOT).trim(), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "");
    }

    static boolean shoda(String id, String nazev, String hledany) {
        return normalizuj(id).equals(hledany) || normalizuj(nazev).equals(hledany);
    }

    static String spoj(String[] parametry) {
        return normalizuj(String.join(" ", parametry));
    }
}
