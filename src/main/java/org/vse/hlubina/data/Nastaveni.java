package org.vse.hlubina.data;

/**
 * Parametry hry z nastaveni.json (GDD kap. 7). Načítá je {@link Nacitac}.
 * Kód kapsle v datech není, generuje se náhodně při každé nové hře ({@link Nacitac#vygenerujKod}).
 */
public record Nastaveni(
        int pocatecniKyslik,
        int cenaPresunu,
        int cenaPresunuSKapitanem,
        int trestZaSpatnyKod,
        int bonusSvicky,
        int kapacitaInventare,
        int delkaKodu,
        String startovniLokalita,
        String uvodniText) {
}
