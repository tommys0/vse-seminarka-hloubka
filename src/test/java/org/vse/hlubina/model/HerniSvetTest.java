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
    }

    @Test
    void presunJenDoSouseda() {
        assertEquals(VysledekPresunu.NENI_SOUSED, svet.presun("kapsle"));
        assertEquals(VysledekPresunu.NENI_SOUSED, svet.presun("neexistuje"));
        assertEquals(VysledekPresunu.NENI_SOUSED, svet.presun(null));
        assertEquals(20, svet.getKyslik());
    }

    @Test
    void strojovnaChcePristroj() {
        postav("zadni");
        assertEquals(VysledekPresunu.ZABLOKOVANO, svet.presun("strojovna"));
        assertEquals("Bez přístroje ne.", svet.hlaskaZablokovani("strojovna"));

        postav("torpedova");
        assertTrue(svet.vezmiPredmet("pristroj"));
        postav("zadni");
        assertEquals(VysledekPresunu.PRESUNUTO, svet.presun("strojovna"));
        // ven jde vždy
        assertEquals(VysledekPresunu.PRESUNUTO, svet.presun("zadni"));
    }

    @Test
    void doStrojovnyNejdeSKapitanem() {
        postav("torpedova");
        svet.vezmiPredmet("pristroj");
        postav("zadni");
        svet.setKapitan(new KapitanSHracem());
        assertEquals(VysledekPresunu.ZABLOKOVANO, svet.presun("strojovna"));
        assertEquals("Kapitán nemůže pod vodu.", svet.hlaskaZablokovani("strojovna"));
        assertEquals(20, svet.getKyslik());
    }

    @Test
    void kapsleAzPoZapnutiJistice() {
        postav("zadni");
        assertEquals(VysledekPresunu.ZABLOKOVANO, svet.presun("kapsle"));
        svet.nastavPriznak("jistic_zapnuty");
        assertEquals(VysledekPresunu.PRESUNUTO, svet.presun("kapsle"));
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
    void zranenyKapitanNicNestoji() {
        svet.setKapitan(new Kapitan());
        postav("predni");
        svet.presun("zadni");
        assertEquals(19, svet.getKyslik());
    }

    @Test
    void prohraPriNuleKyslikuIVKapsli() {
        postav("zadni");
        svet.nastavPriznak("jistic_zapnuty");
        svet.zmenKyslik(-19);
        assertFalse(svet.isKonec());
        assertEquals(VysledekPresunu.PRESUNUTO, svet.presun("kapsle"));
        assertEquals(0, svet.getKyslik());
        assertTrue(svet.jeKyslikVycerpan());
        assertTrue(svet.isKonec());
        assertEquals(HerniSvet.KONEC_KYSLIK, svet.getIdKonce());
    }

    @Test
    void kyslikNemaHorniLimit() {
        svet.zmenKyslik(10);
        assertEquals(30, svet.getKyslik());
        svet.zmenKyslik(-2);
        assertEquals(28, svet.getKyslik());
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

    @Test
    void plnyInventarNechaPredmetVLokalite() {
        svet.getInventar().pridej(predmet("x1", "x1", null));
        svet.getInventar().pridej(predmet("x2", "x2", null));
        svet.getInventar().pridej(predmet("x3", "x3", null));
        svet.getInventar().pridej(predmet("x4", "x4", null));
        assertFalse(svet.vezmiPredmet("pacidlo"));
        assertTrue(svet.predmetyVLokalite("kajuta").contains(svet.getPredmet("pacidlo")));
    }

    @Test
    void vzatyAPolozenyPredmet() {
        assertTrue(svet.vezmiPredmet("pacidlo"));
        assertFalse(svet.predmetyVLokalite("kajuta").contains(svet.getPredmet("pacidlo")));
        svet.presunPredmet("pacidlo", "predni");
        assertFalse(svet.getInventar().obsahuje("pacidlo"));
        assertTrue(svet.predmetyVLokalite("predni").contains(svet.getPredmet("pacidlo")));
    }

    @Test
    void skrytyPredmetSeOdhaliProhlednutimObjektu() {
        Predmet svicka = svet.getPredmet("svicka");
        assertFalse(svet.predmetyVLokalite("kajuta").contains(svicka));
        assertEquals(List.of(svicka), svet.prohledniObjekt("skrinka"));
        assertTrue(svet.predmetyVLokalite("kajuta").contains(svicka));
        // podruhé už nic nového
        assertEquals(List.of(), svet.prohledniObjekt("skrinka"));
    }

    @Test
    void prohlednutiNastaviPriznak() {
        svet.prohledniPredmet("zapisnik");
        svet.prohledniObjekt("plaketa");
        assertTrue(svet.mamePriznak("videl_zapisnik"));
        assertTrue(svet.mamePriznak("videl_plaketu"));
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
        svet.vezmiPredmet("lekarnicka");
        svet.spotrebujPredmet("lekarnicka");
        assertFalse(svet.getInventar().obsahuje("lekarnicka"));
        assertTrue(svet.jeSpotrebovany("lekarnicka"));
        assertTrue(svet.predmetyVLokalite("predni").isEmpty());
    }

    @Test
    void objektyVLokalite() {
        assertEquals(List.of(svet.getObjekt("skrinka")), svet.objektyVLokalite("kajuta"));
        assertNull(svet.getObjekt("neexistuje"));
        assertNull(svet.getLokalita("neexistuje"));
    }
}
