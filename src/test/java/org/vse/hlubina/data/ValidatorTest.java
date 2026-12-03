package org.vse.hlubina.data;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ValidatorTest {

    private static Nastaveni nastaveni(int kyslik, int cena, int cenaKap, int trest, int bonus, int kap, int delka,
                                       String start, String uvod) {
        return new Nastaveni(kyslik, cena, cenaKap, trest, bonus, kap, delka, start, uvod);
    }

    private static void ocekavejChybu(Nastaveni n, String pole) {
        DataException e = assertThrows(DataException.class, () -> Validator.overNastaveni(n, "nastaveni.json"));
        assertTrue(e.getMessage().contains("nastaveni.json"), e.getMessage());
        assertTrue(e.getMessage().contains(pole), e.getMessage());
    }

    @Test
    void platneNastaveniProjde() {
        assertDoesNotThrow(() -> Validator.overNastaveni(
                nastaveni(20, 1, 2, 2, 10, 4, 6, "kajuta", "Úvod"), "nastaveni.json"));
    }

    @Test
    void nulovaNeboZapornaHodnotaSeOdmitne() {
        ocekavejChybu(nastaveni(0, 1, 2, 2, 10, 4, 6, "kajuta", "Úvod"), "pocatecniKyslik");
        ocekavejChybu(nastaveni(20, -1, 2, 2, 10, 4, 6, "kajuta", "Úvod"), "cenaPresunu");
        ocekavejChybu(nastaveni(20, 1, 2, 2, 10, 0, 6, "kajuta", "Úvod"), "kapacitaInventare");
        ocekavejChybu(nastaveni(20, 1, 2, 2, 10, 4, 0, "kajuta", "Úvod"), "delkaKodu");
    }

    @Test
    void nulovaCenaPresunuJeDovolena() {
        assertDoesNotThrow(() -> Validator.overNastaveni(
                nastaveni(20, 0, 0, 0, 0, 4, 6, "kajuta", "Úvod"), "nastaveni.json"));
    }

    @Test
    void chybejiciStartovniLokalitaNeboUvodSeOdmitne() {
        ocekavejChybu(nastaveni(20, 1, 2, 2, 10, 4, 6, null, "Úvod"), "startovniLokalita");
        ocekavejChybu(nastaveni(20, 1, 2, 2, 10, 4, 6, "  ", "Úvod"), "startovniLokalita");
        ocekavejChybu(nastaveni(20, 1, 2, 2, 10, 4, 6, "kajuta", null), "uvodniText");
        ocekavejChybu(nastaveni(20, 1, 2, 2, 10, 4, 6, "kajuta", ""), "uvodniText");
    }

    @Test
    void zpravaVyjimkyObsahujeSouborAZaznam() {
        DataException e = new DataException("lokality.json", "kajuta", "neznámý soused 'xyz'");
        assertEquals("Chyba dat v souboru lokality.json, záznam 'kajuta': neznámý soused 'xyz'", e.getMessage());
        assertEquals("Chyba dat v souboru x.json: chybí", new DataException("x.json", "chybí").getMessage());
    }
}
