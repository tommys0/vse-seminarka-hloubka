
package org.vse.hlubina.prikaz;

import java.text.Normalizer;
import java.util.Locale;

public class Parser {

    public String[] rozparsuj(String radek) {
        if (radek == null || radek.isBlank()) {
            return new String[0];
        }

        // Odstranění přebytečných mezer a převedení na malá písmena
        String upraveny = radek.trim()
                .toLowerCase(Locale.ROOT)
                .replaceAll("\\s+", " ");

        // Odstranění diakritiky
        upraveny = Normalizer.normalize(upraveny, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "");

        // Rozdělení příkazu a parametrů
        return upraveny.split(" ");
    }
}
