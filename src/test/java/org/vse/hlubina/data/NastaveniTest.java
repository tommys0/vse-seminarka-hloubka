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

}
