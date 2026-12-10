package org.vse.hlubina.data;

import org.junit.jupiter.api.Test;
import org.vse.hlubina.model.Lokalita;
import org.vse.hlubina.model.Predmet;
import org.vse.hlubina.model.Pruchod;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class DatoveSouboryTest {

    @Test
    void nactePoctyZGddAOdkazyVDatechSedi() {
        Nacitac nacitac = new Nacitac();
        List<Lokalita> lokality = nacitac.nactiLokality();
        List<Predmet> predmety = nacitac.nactiPredmety(lokality);
        List<Pruchod> pruchody = nacitac.nactiPruchody(lokality, predmety);

        assertEquals(9, lokality.size());
        assertEquals(5, predmety.size());
        assertEquals(4, pruchody.size());
        assertTrue(lokality.stream().filter(Lokalita::isCil).allMatch(l -> l.getId().equals("kapsle")));
    }
}
