package org.vse.hlubina.model;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class LokalitaTest {

    @Test
    void uchovaZakladniUdaje() {
        Lokalita l = new Lokalita("kapsle", "Záchranná kapsle", "Dvě sedadla.", List.of("zadni"), true);
        assertEquals("kapsle", l.getId());
        assertEquals("Záchranná kapsle", l.getNazev());
        assertEquals("Dvě sedadla.", l.getPopis());
        assertTrue(l.isCil());
    }

    @Test
    void jeSousedJenProUvedeneLokality() {
        Lokalita predni = new Lokalita("predni", "Přední chodba", "", List.of("kajuta", "ridici"), false);
        assertTrue(predni.jeSoused("kajuta"));
        assertTrue(predni.jeSoused("ridici"));
        assertFalse(predni.jeSoused("strojovna"));
        assertFalse(predni.jeSoused("predni"));
        assertFalse(predni.isCil());
    }

    @Test
    void zmenaPuvodnihoSeznamuSousedaNeovlivniLokalitu() {
        List<String> sousede = new ArrayList<>(List.of("predni"));
        Lokalita l = new Lokalita("kajuta", "Kajuta", "", sousede, false);
        sousede.add("kapsle");
        assertFalse(l.jeSoused("kapsle"));
        assertThrows(UnsupportedOperationException.class, () -> l.getSousede().add("kapsle"));
    }
}
