package org.vse.hlubina.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.vse.hlubina.model.HerniSvet.VysledekPresunu;
import org.vse.hlubina.postavy.Kapitan;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class HerniSvetTest {

    private static final String SUNDAT = "Pod vodou si dýchací přístroj sundat nemůžeš.";

    private HerniSvet svet;

    /** Kapitán, který jde s hráčem (stavy řeší D, tady jen potřebujeme jdeSHracem). */
    private static class KapitanSHracem extends Kapitan {
        @Override
        public boolean jdeSHracem() { return true; }
    }

    private static Predmet predmet(String id, String nazev, String lokalita) {
        return new Predmet(id, nazev, "", false, null, lokalita, null, null, null);
    }

    @BeforeEach
    void setUp() {
        List<Lokalita> lokality = List.of(
                new Lokalita("kajuta", "Kajuta", "", List.of("predni"), false),
                new Lokalita("predni", "Přední chodba", "", List.of("kajuta", "zadni", "torpedova"), false),
                new Lokalita("torpedova", "Torpédová komora", "", List.of("predni"), false),
                new Lokalita("zadni", "Zadní chodba", "", List.of("predni", "strojovna", "kapsle"), false),
                new Lokalita("strojovna", "Strojovna", "", List.of("zadni"), false),
                new Lokalita("kapsle", "Záchranná kapsle", "", List.of("zadni"), true));
        List<Predmet> predmety = List.of(
                predmet("pacidlo", "páčidlo", "kajuta"),
                new Predmet("zapisnik", "zápisník", "", false, null, "kajuta", "videl_zapisnik", null, null),
                new Predmet("pristroj", "dýchací přístroj", "", false, null, "torpedova", null, "strojovna", SUNDAT),
                new Predmet("svicka", "svíčka", "", true, "skrinka", "kajuta", null, null, null),
                predmet("lekarnicka", "lékárnička", "predni"));
        List<Objekt> objekty = List.of(
                new Objekt("skrinka", "skříňka", "", "kajuta", null),
                new Objekt("plaketa", "plaketa", "", "predni", "videl_plaketu"));
        List<Pruchod> pruchody = List.of(
                new Pruchod("kajuta", "predni", List.of(
                        new Podminka(Podminka.Typ.PRIZNAK, "dvere_kajuty_otevrene", "Dveře jsou zaseknuté."))),
                new Pruchod("predni", "kajuta", List.of(
                        new Podminka(Podminka.Typ.PRIZNAK, "dvere_kajuty_otevrene", "Dveře jsou zaseknuté."))),
                new Pruchod("zadni", "strojovna", List.of(
                        new Podminka(Podminka.Typ.PREDMET, "pristroj", "Bez přístroje ne."),
                        new Podminka(Podminka.Typ.KAPITAN_NEJDE, null, "Kapitán nemůže pod vodu."))),
                new Pruchod("zadni", "kapsle", List.of(
                        new Podminka(Podminka.Typ.PRIZNAK, "jistic_zapnuty", "Kapsle nemá proud."))));
        svet = new HerniSvet(lokality, predmety, objekty, pruchody, "kajuta", 20, 4, 1, 2);
    }

    /** Hráče rovnou postaví do lokality, aniž by platil kyslík. */
    private void postav(String idLokality) {
        svet.presunHrace(idLokality);
    }

    @Test
    void inventarMaKapacituCtyri() {
        Inventar inv = new Inventar(4);
        assertEquals("Nemáš u sebe nic.", inv.vypis());
        assertTrue(inv.pridej(predmet("a", "páčidlo", null)));
        assertTrue(inv.pridej(predmet("b", "zápisník", null)));
        assertEquals("Máš u sebe (2/4): páčidlo, zápisník.", inv.vypis());
        assertTrue(inv.pridej(predmet("c", "c", null)));
        assertTrue(inv.pridej(predmet("d", "d", null)));
        assertTrue(inv.jePlny());
        assertFalse(inv.pridej(predmet("e", "e", null)));
        assertTrue(inv.odeber("a"));
        assertFalse(inv.obsahuje("a"));
        assertFalse(inv.odeber("a"));
    }

}
