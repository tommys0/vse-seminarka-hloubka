package org.vse.hlubina.postavy;

import org.junit.jupiter.api.Test;
import org.vse.hlubina.data.DataException;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit testy stavového automatu kapitána a načítání npc.json.
 * @author Jiří Jež
 */
class KapitanTest {

    @Test
    void prechodyStavuKapitana() {
        Kapitan kapitan = new Kapitan();
        assertEquals(Kapitan.Stav.ZRANENY, kapitan.getStav());
        assertEquals("ridici", kapitan.getIdLokality());
        assertFalse(kapitan.jdeSHracem());

        // zraneny kapitan nemuze jit s hracem
        assertFalse(kapitan.pripojSeKHraci());
        assertEquals(Kapitan.Stav.ZRANENY, kapitan.getStav());

        kapitan.osetri();
        assertEquals(Kapitan.Stav.OSETRENY, kapitan.getStav());

        assertTrue(kapitan.pripojSeKHraci());
        assertEquals(Kapitan.Stav.JDE_S_HRACEM, kapitan.getStav());
        assertTrue(kapitan.jdeSHracem());

        // opakovane osetreni nesmi shodit stav JDE_S_HRACEM
        kapitan.osetri();
        assertEquals(Kapitan.Stav.JDE_S_HRACEM, kapitan.getStav());

        kapitan.presunNaLokalitu("zadni");
        assertEquals("zadni", kapitan.getIdLokality());

        assertTrue(kapitan.pockejTady("zadni"));
        assertEquals(Kapitan.Stav.OSETRENY, kapitan.getStav());
        assertEquals("zadni", kapitan.getIdLokality());
        assertFalse(kapitan.jdeSHracem());
    }

    @Test
    void textPoOsetreniDosadiKod() {
        Kapitan kapitan = new Kapitan();
        String text = kapitan.textPoOsetreni("482910");
        assertTrue(text.contains("Obvázal jsi kapitánovi nohu."));
        assertTrue(text.contains("482910"));
    }

    @Test
    void nacteniNpcZJsonu() {
        Map<String, Npc> npc = Npc.nactiNpc();
        assertEquals(2, npc.size());

        Npc k = npc.get("kapitan");
        assertInstanceOf(Kapitan.class, k);
        assertEquals("kapitán Novotný", k.getJmeno());
        assertEquals("ridici", k.getIdLokality());
        assertTrue(k.jeVLokalite("ridici"));
        assertFalse(k.jeVLokalite("kajuta"));
        assertEquals(Kapitan.Stav.ZRANENY, ((Kapitan) k).getStav());

        Npc m = npc.get("marie");
        assertNotNull(m);
        assertTrue(m.isVsudeDostupne());
        assertTrue(m.jeVLokalite("kajuta"));
        assertTrue(m.jeVLokalite("strojovna"));
    }

    @Test
    void chybejiciSouborVyhodiVyjimku() {
        assertThrows(DataException.class, () -> Npc.nactiNpc("neexistuje.json"));
    }
}
