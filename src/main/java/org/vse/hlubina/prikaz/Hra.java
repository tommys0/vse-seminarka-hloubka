
package org.vse.hlubina.prikaz;

public class Hra {

    private boolean konec = false;

    public String zpracujVstup(String radek) {
        if (radek == null || radek.isBlank()) {
            return "Nezadal jsi žádný příkaz.";
        }

        return "Příkaz zatím není implementován: " + radek;
    }

    public boolean jeKonec() {
        return konec;
    }
}
