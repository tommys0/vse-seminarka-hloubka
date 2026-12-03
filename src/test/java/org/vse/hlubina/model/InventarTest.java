package org.vse.hlubina.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class InventarTest {

    private Inventar inventar;

    private static Predmet predmet(String id, String nazev) {
        return new Predmet(id, nazev, "", false, null, null, null, null, null);
    }

    @BeforeEach
    void setUp() {
        inventar = new Inventar(4);
    }

    @Test
    void novyInventarJePrazdnyANeniPlny() {
        assertTrue(inventar.getPredmety().isEmpty());
        assertFalse(inventar.jePlny());
        assertEquals(4, inventar.getKapacita());
        assertEquals("Nemáš u sebe nic.", inventar.vypis());
    }

    @Test
    void pridanyPredmetJeVInventari() {
        assertTrue(inventar.pridej(predmet("pacidlo", "páčidlo")));
        assertTrue(inventar.obsahuje("pacidlo"));
        assertFalse(inventar.obsahuje("zapisnik"));
    }

    @Test
    void kapacitaCtyriPatyPredmetSeNevejde() {
        for (int i = 1; i <= 4; i++) {
            assertTrue(inventar.pridej(predmet("p" + i, "předmět " + i)));
        }
        assertTrue(inventar.jePlny());
        assertFalse(inventar.pridej(predmet("p5", "předmět 5")));
        assertFalse(inventar.obsahuje("p5"));
        assertEquals(4, inventar.getPredmety().size());
    }

    @Test
    void stejnyPredmetSeNedaPridatDvakrat() {
        assertTrue(inventar.pridej(predmet("pacidlo", "páčidlo")));
        assertFalse(inventar.pridej(predmet("pacidlo", "páčidlo")));
        assertEquals(1, inventar.getPredmety().size());
    }

    @Test
    void odebraniUvolniMisto() {
        for (int i = 1; i <= 4; i++) {
            inventar.pridej(predmet("p" + i, "předmět " + i));
        }
        assertTrue(inventar.odeber("p2"));
        assertFalse(inventar.obsahuje("p2"));
        assertFalse(inventar.jePlny());
        assertTrue(inventar.pridej(predmet("p5", "předmět 5")));
    }

    @Test
    void odebraniNeexistujicihoPredmetuVratiFalse() {
        assertFalse(inventar.odeber("neexistuje"));
    }

    @Test
    void vypisUkazeObsazenostANazvy() {
        inventar.pridej(predmet("pacidlo", "páčidlo"));
        inventar.pridej(predmet("zapisnik", "zápisník"));
        assertEquals("Máš u sebe (2/4): páčidlo, zápisník.", inventar.vypis());
    }

    @Test
    void getPredmetyVracíKopiiKterouNejdeMenit() {
        inventar.pridej(predmet("pacidlo", "páčidlo"));
        assertThrows(UnsupportedOperationException.class, () -> inventar.getPredmety().clear());
    }
}
