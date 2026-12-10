package org.vse.hlubina.data;

import org.junit.jupiter.api.Test;

import org.vse.hlubina.postavy.Npc;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Data, která odkazují na neexistující ID, musí hru zastavit a říct, který soubor a záznam je špatně (GDD kap. 7). */
class NeplatnaDataTest {

    @Test
    void odkazNaNeexistujiciIdVyhodiChybuSeSouboremAZaznamem() {
        Nacitac nacitac = new Nacitac();

        DataException lokality = assertThrows(DataException.class, () -> nacitac.nactiLokality("lokality-spatne.json"));
        assertTrue(lokality.getMessage().contains("lokality-spatne.json"), lokality.getMessage());
        assertTrue(lokality.getMessage().contains("kajuta"), lokality.getMessage());
        assertTrue(lokality.getMessage().contains("neexistuje"), lokality.getMessage());

        // správné lokality, ale průchod vede do lokality, která v datech není
        var dobreLokality = nacitac.nactiLokality();
        var predmety = nacitac.nactiPredmety(dobreLokality);
        DataException pruchody = assertThrows(DataException.class,
                () -> nacitac.nactiPruchody("pruchody-spatne.json", dobreLokality, predmety));
        assertTrue(pruchody.getMessage().contains("pruchody-spatne.json"), pruchody.getMessage());
        assertTrue(pruchody.getMessage().contains("kajuta -> neexistuje"), pruchody.getMessage());

        // dialog, ze kterého by hráč nemohl odejít
        DataException dialog = assertThrows(DataException.class,
                () -> nacitac.overDialogy("dialogy-spatne.json", Npc.nactiNpc()));
        assertTrue(dialog.getMessage().contains("dialogy-spatne.json"), dialog.getMessage());
        assertTrue(dialog.getMessage().contains("kapitan / ZRANENY"), dialog.getMessage());
    }
}
