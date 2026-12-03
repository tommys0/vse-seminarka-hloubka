package org.vse.hlubina.data;

/** Kontrola odkazů mezi daty (neexistující ID, chybějící soubor). Když něco nesedí, hra se nespustí. */
public class Validator {

    static void overNastaveni(Nastaveni n, String soubor) {
        zaporne(n.pocatecniKyslik(), "pocatecniKyslik", soubor, false);
        zaporne(n.cenaPresunu(), "cenaPresunu", soubor, true);
        zaporne(n.cenaPresunuSKapitanem(), "cenaPresunuSKapitanem", soubor, true);
        zaporne(n.trestZaSpatnyKod(), "trestZaSpatnyKod", soubor, true);
        zaporne(n.bonusSvicky(), "bonusSvicky", soubor, true);
        zaporne(n.kapacitaInventare(), "kapacitaInventare", soubor, false);
        if (n.spravnyKod() == null || !n.spravnyKod().matches("\\d{4}")) {
            throw new DataException(soubor, "spravnyKod", "kód musí mít čtyři číslice");
        }
        if (n.startovniLokalita() == null || n.startovniLokalita().isBlank()) {
            throw new DataException(soubor, "startovniLokalita", "chybí startovní lokalita");
        }
        if (n.uvodniText() == null || n.uvodniText().isBlank()) {
            throw new DataException(soubor, "uvodniText", "chybí úvodní text");
        }
    }

    private static void zaporne(int hodnota, String pole, String soubor, boolean povolNulu) {
        if (hodnota < 0 || (hodnota == 0 && !povolNulu)) {
            throw new DataException(soubor, pole, "neplatná hodnota " + hodnota);
        }
    }
}
