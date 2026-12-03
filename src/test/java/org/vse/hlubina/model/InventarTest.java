package org.vse.hlubina.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class InventarTest {

    private static Predmet predmet(String id, String nazev) {
        return new Predmet(id, nazev, "", false, null, null, null, null, null);
    }

    @Test
    void kapacitaCtyriPatyPredmetSeNevejde() {
        Inventar inventar = new Inventar(4);
        for (int i = 1; i <= 4; i++) {
            assertTrue(inventar.pridej(predmet("p" + i, "předmět " + i)));
        }
        assertTrue(inventar.jePlny());
        assertFalse(inventar.pridej(predmet("p5", "předmět 5")));
        assertEquals(4, inventar.getPredmety().size());
    }
}
