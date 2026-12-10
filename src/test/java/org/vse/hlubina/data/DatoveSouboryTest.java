package org.vse.hlubina.data;

import org.junit.jupiter.api.Test;
import org.vse.hlubina.model.Interakce;
import org.vse.hlubina.model.Lokalita;
import org.vse.hlubina.model.Objekt;
import org.vse.hlubina.model.Predmet;
import org.vse.hlubina.model.Pruchod;

import org.vse.hlubina.postavy.Npc;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class DatoveSouboryTest {

    @Test
    void nactePoctyZGddAOdkazyVDatechSedi() {
        Nacitac nacitac = new Nacitac();
        List<Lokalita> lokality = nacitac.nactiLokality();
        List<Predmet> predmety = nacitac.nactiPredmety(lokality);
        List<Pruchod> pruchody = nacitac.nactiPruchody(lokality, predmety);
        List<Objekt> objekty = nacitac.nactiObjekty(lokality, predmety);
        List<Interakce> interakce = nacitac.nactiInterakce(lokality, predmety, objekty, Npc.nactiNpc().keySet());

        assertEquals(9, lokality.size());
        assertEquals(5, predmety.size());
        assertEquals(4, pruchody.size());
        assertEquals(5, objekty.size());
        assertEquals(4, interakce.size());
        assertTrue(lokality.stream().filter(Lokalita::isCil).allMatch(l -> l.getId().equals("kapsle")));
    }
}
