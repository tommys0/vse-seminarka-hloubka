package org.vse.hlubina.model;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class KodAInterakceTest {

    @Test
    void dosadiKodDoTextuANajdeInterakci() {
        HerniSvet svet = new HerniSvet(
                List.of(new Lokalita("kajuta", "Kajuta", "", List.of(), false)),
                List.of(), List.of(), List.of(), "kajuta", 20, 4, 1, 2);
        assertEquals("Kód je {kod}.", svet.dosadKod("Kód je {kod}."));   // kód ještě není nastavený

        svet.setSpravnyKod("123456");
        assertEquals("Kód je 123456.", svet.dosadKod("Kód je {kod}."));

        Interakce dvere = new Interakce("pacidlo", "dvere", "kajuta", "dvere_kajuty_otevrene",
                List.of("dvere_kajuty_otevrene"), 0, false, false, "Otevřeno.", "Už otevřeno.");
        svet.setInterakce(List.of(dvere));
        assertTrue(svet.najdiInterakci("pacidlo", "dvere").isPresent());
        assertTrue(svet.najdiInterakci("svicka", "dvere").isEmpty());
        assertTrue(svet.najdiInterakci("pacidlo", null).isEmpty());
    }
}
