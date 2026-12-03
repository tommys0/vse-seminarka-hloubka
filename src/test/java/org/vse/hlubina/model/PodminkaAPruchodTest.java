package org.vse.hlubina.model;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PodminkaAPruchodTest {

    @Test
    void pruchodVraciHlaskuPrvniNesplnenePodminky() {
        Predmet pristroj = new Predmet("pristroj", "dýchací přístroj", "", false, null, null, null, null, null);
        HerniSvet svet = new HerniSvet(
                List.of(new Lokalita("zadni", "Zadní chodba", "", List.of("strojovna"), false),
                        new Lokalita("strojovna", "Strojovna", "", List.of("zadni"), false)),
                List.of(pristroj), List.of(), List.of(), "zadni", 20, 4, 1, 2);
        Pruchod pruchod = new Pruchod("zadni", "strojovna", List.of(
                new Podminka(Podminka.Typ.PREDMET, "pristroj", "Bez přístroje ne."),
                new Podminka(Podminka.Typ.PRIZNAK, "neco", "Druhá hláška.")));

        assertFalse(pruchod.jeProchozi(svet));
        assertEquals("Bez přístroje ne.", pruchod.hlaskaZablokovani(svet));

        svet.getInventar().pridej(pristroj);
        assertEquals("Druhá hláška.", pruchod.hlaskaZablokovani(svet));

        svet.nastavPriznak("neco");
        assertTrue(pruchod.jeProchozi(svet));
    }
}
