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

    @Test
    void stejnyPredmetSeNedaPridatDvakrat() {
        Inventar inventar = new Inventar(4);
        Predmet pacidlo = predmet("pacidlo", "páčidlo");
        assertTrue(inventar.pridej(pacidlo));
        assertFalse(inventar.pridej(pacidlo));
        assertEquals(1, inventar.getPredmety().size());
    }

    @Test
    void odeberVratiTrueJenKdyzPredmetBylVInventari() {
        Inventar inventar = new Inventar(4);
        inventar.pridej(predmet("pacidlo", "páčidlo"));
        assertTrue(inventar.odeber("pacidlo"));
        assertFalse(inventar.odeber("pacidlo"));
        assertFalse(inventar.obsahuje("pacidlo"));
    }

    @Test
    void vypisPrazdnehoAPlnehoInventare() {
        Inventar inventar = new Inventar(4);
        assertEquals("Nemáš u sebe nic.", inventar.vypis());
        inventar.pridej(predmet("pacidlo", "páčidlo"));
        inventar.pridej(predmet("zapisnik", "zápisník"));
        assertEquals("Máš u sebe (2/4): páčidlo, zápisník.", inventar.vypis());
    }
}
