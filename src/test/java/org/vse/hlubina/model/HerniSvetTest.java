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
    void dvereKajutyBlokujiObemaSmeryDokudNejsouOtevrene() {
        assertEquals(VysledekPresunu.ZABLOKOVANO, svet.presun("predni"));
        assertEquals("Dveře jsou zaseknuté.", svet.hlaskaZablokovani("predni"));
        assertEquals("kajuta", svet.getAktualniLokalita().getId());
        assertEquals(20, svet.getKyslik());

        svet.nastavPriznak("dvere_kajuty_otevrene");
        assertEquals(VysledekPresunu.PRESUNUTO, svet.presun("predni"));
        assertEquals(VysledekPresunu.PRESUNUTO, svet.presun("kajuta"));
        assertEquals(18, svet.getKyslik());
        assertEquals(VysledekPresunu.NENI_SOUSED, svet.presun("kapsle"));
        assertEquals(18, svet.getKyslik());
    }

    @Test
    void strojovnaChcePristrojAKapitanNesmiJitSHracem() {
        postav("zadni");
        assertEquals(VysledekPresunu.ZABLOKOVANO, svet.presun("strojovna"));
        assertEquals("Bez přístroje ne.", svet.hlaskaZablokovani("strojovna"));

        postav("torpedova");
        assertTrue(svet.vezmiPredmet("pristroj"));
        postav("zadni");
        svet.setKapitan(new KapitanSHracem());
        assertEquals(VysledekPresunu.ZABLOKOVANO, svet.presun("strojovna"));
        assertEquals("Kapitán nemůže pod vodu.", svet.hlaskaZablokovani("strojovna"));
        assertEquals(20, svet.getKyslik());

        svet.setKapitan(new Kapitan());   // zraněný kapitán zůstal jinde
        assertEquals(VysledekPresunu.PRESUNUTO, svet.presun("strojovna"));
        assertEquals(VysledekPresunu.PRESUNUTO, svet.presun("zadni"));   // ven jde vždy
    }

    @Test
    void sKapitanemStojiPresunDvaAKapitanJdeTaky() {
        Kapitan kapitan = new KapitanSHracem();
        svet.setKapitan(kapitan);
        postav("predni");
        assertEquals(VysledekPresunu.PRESUNUTO, svet.presun("zadni"));
        assertEquals(18, svet.getKyslik());
        assertEquals("zadni", kapitan.getIdLokality());
    }

    @Test
    void prohraPriNuleKyslikuIVKapsli() {
        postav("zadni");
        svet.nastavPriznak("jistic_zapnuty");
        svet.zmenKyslik(-19);
        assertFalse(svet.isKonec());
        assertEquals(VysledekPresunu.PRESUNUTO, svet.presun("kapsle"));
        assertEquals(0, svet.getKyslik());
        assertTrue(svet.isKonec());
        assertEquals(HerniSvet.KONEC_KYSLIK, svet.getIdKonce());
    }

    @Test
    void skrytyPredmetSeOdhaliProhlednutimObjektu() {
        Predmet svicka = svet.getPredmet("svicka");
        assertFalse(svet.predmetyVLokalite("kajuta").contains(svicka));
        assertEquals(List.of(svicka), svet.prohledniObjekt("skrinka"));
        assertTrue(svet.predmetyVLokalite("kajuta").contains(svicka));
        assertEquals(List.of(), svet.prohledniObjekt("skrinka"));   // podruhé už nic nového
    }

    @Test
    void pristrojNejdeOdlozitVeStrojovne() {
        postav("strojovna");
        assertEquals(SUNDAT, svet.hlaskaNelzePolozit("pristroj"));
        assertNull(svet.hlaskaNelzePolozit("pacidlo"));
        postav("zadni");
        assertNull(svet.hlaskaNelzePolozit("pristroj"));
    }

    @Test
    void spotrebovanyPredmetZmiziZeHry() {
        postav("predni");
        assertTrue(svet.vezmiPredmet("lekarnicka"));
        svet.spotrebujPredmet("lekarnicka");
        assertFalse(svet.getInventar().obsahuje("lekarnicka"));
        assertTrue(svet.jeSpotrebovany("lekarnicka"));
        assertTrue(svet.predmetyVLokalite("predni").isEmpty());
    }
}
