package org.vse.hlubina.data;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class NastaveniTest {

    @Test
    void nactePredepsaneHodnotyZGdd() {
        Nastaveni n = new Nacitac().getNastaveni();
        assertEquals(20, n.pocatecniKyslik());
        assertEquals(1, n.cenaPresunu());
        assertEquals(2, n.cenaPresunuSKapitanem());
        assertEquals(2, n.trestZaSpatnyKod());
        assertEquals(10, n.bonusSvicky());
        assertEquals(4, n.kapacitaInventare());
        assertEquals("1987", n.spravnyKod());
        assertEquals("kajuta", n.startovniLokalita());
        assertFalse(n.uvodniText().isBlank());
    }

    @Test
    void chybejiciSouborVyhodiChybuSNazvemSouboru() {
        DataException e = assertThrows(DataException.class, () -> new Nacitac().nactiNastaveni("neexistuje.json"));
        assertTrue(e.getMessage().contains("neexistuje.json"));
    }

    @Test
    void neplatnyKodSeOdmitne() {
        Nastaveni spatne = new Nastaveni(20, 1, 2, 2, 10, 4, "12", "kajuta", "text");
        DataException e = assertThrows(DataException.class, () -> Validator.overNastaveni(spatne, "nastaveni.json"));
        assertTrue(e.getMessage().contains("spravnyKod"));
    }
}
