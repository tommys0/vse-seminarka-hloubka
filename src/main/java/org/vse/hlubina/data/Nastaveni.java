package org.vse.hlubina.data;

/** Parametry hry z nastaveni.json (GDD kap. 7). Načítá je {@link Nacitac}. */
public record Nastaveni(
        int pocatecniKyslik,
        int cenaPresunu,
        int cenaPresunuSKapitanem,
        int trestZaSpatnyKod,
        int bonusSvicky,
        int kapacitaInventare,
        String spravnyKod,
        String startovniLokalita,
        String uvodniText) {
}
