package org.vse.hlubina.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.vse.hlubina.postavy.Kapitan;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PodminkaAPruchodTest {

    private HerniSvet svet;
    private Predmet pristroj;

    @BeforeEach
    void setUp() {
        pristroj = new Predmet("pristroj", "dýchací přístroj", "", false, null, null, null, null, null);
        svet = new HerniSvet(
                List.of(new Lokalita("zadni", "Zadní chodba", "", List.of("strojovna"), false),
                        new Lokalita("strojovna", "Strojovna", "", List.of("zadni"), false)),
                List.of(pristroj), List.of(), List.of(), "zadni", 20, 4, 1, 2);
    }

    @Test
    void podminkaPriznakuJeSplnenaAzPoNastaveni() {
        Podminka p = new Podminka(Podminka.Typ.PRIZNAK, "jistic_zapnuty", "Bez proudu.");
        assertFalse(p.jeSplnena(svet));
        svet.nastavPriznak("jistic_zapnuty");
        assertTrue(p.jeSplnena(svet));
    }

    @Test
    void podminkaPredmetuChceMitPredmetVInventari() {
        Podminka p = new Podminka(Podminka.Typ.PREDMET, "pristroj", "Bez přístroje ne.");
        assertFalse(p.jeSplnena(svet));
        svet.getInventar().pridej(pristroj);
        assertTrue(p.jeSplnena(svet));
    }

    @Test
    void podminkaKapitanNejdeJeSplnenaBezKapitanaIKdyzNejde() {
        Podminka p = new Podminka(Podminka.Typ.KAPITAN_NEJDE, null, "Kapitán nemůže pod vodu.");
        assertTrue(p.jeSplnena(svet));     // žádný kapitán
        svet.setKapitan(new Kapitan());
        assertTrue(p.jeSplnena(svet));     // zraněný kapitán s hráčem nejde
        svet.setKapitan(new Kapitan() {
            @Override
            public boolean jdeSHracem() { return true; }
        });
        assertFalse(p.jeSplnena(svet));
    }

    @Test
    void podminkaUchovaHlaskuATyp() {
        Podminka p = new Podminka(Podminka.Typ.PRIZNAK, "x", "Hláška.");
        assertEquals("Hláška.", p.getHlaska());
        assertEquals(Podminka.Typ.PRIZNAK, p.getTyp());
        assertEquals("x", p.getHodnota());
    }

    @Test
    void pruchodBezPodminekJeVzdyProchozi() {
        Pruchod pruchod = new Pruchod("zadni", "strojovna", List.of());
        assertTrue(pruchod.jeProchozi(svet));
        assertNull(pruchod.hlaskaZablokovani(svet));
    }

    @Test
    void pruchodVraciHlaskuPrvniNesplneneePodminky() {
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

    @Test
    void pruchodUchovaSmer() {
        Pruchod pruchod = new Pruchod("zadni", "strojovna", List.of());
        assertEquals("zadni", pruchod.getOdkud());
        assertEquals("strojovna", pruchod.getKam());
        assertTrue(pruchod.getPodminky().isEmpty());
    }
}
