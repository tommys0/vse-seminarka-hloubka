package org.vse.hlubina.data;

import org.junit.jupiter.api.Test;
import org.vse.hlubina.model.HerniSvet;

import static org.junit.jupiter.api.Assertions.*;

class NactiSvetTest {

    @Test
    void sestaviSvetSeVsimPotrebnym() {
        Nacitac nacitac = new Nacitac();
        HerniSvet svet = nacitac.nactiSvet();

        assertEquals("kajuta", svet.getAktualniLokalita().getId());
        assertEquals(20, svet.getKyslik());
        assertEquals(4, svet.getInventar().getKapacita());
        assertEquals("ridici", svet.getKapitan().getIdLokality());
        assertEquals(4, svet.getInterakce().size());
        assertTrue(svet.getSpravnyKod().matches("\\d{6}"));
        assertTrue(svet.najdiInterakci("pacidlo", "dvere").isPresent());
        assertTrue(svet.dosadKod("{kod}").matches("\\d{6}"));
        assertFalse(svet.predmetyVLokalite("kajuta").stream().anyMatch(p -> p.getId().equals("pacidlo")),
                "páčidlo je skryté, dokud se neprohledne palanda");
    }
}
