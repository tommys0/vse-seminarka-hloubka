package org.vse.hlubina.model;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class LokalitaTest {

    @Test
    void jeSousedJenProUvedeneLokality() {
        Lokalita predni = new Lokalita("predni", "Přední chodba", "", List.of("kajuta", "ridici"), false);
        assertTrue(predni.jeSoused("kajuta"));
        assertTrue(predni.jeSoused("ridici"));
        assertFalse(predni.jeSoused("strojovna"));
    }
}
