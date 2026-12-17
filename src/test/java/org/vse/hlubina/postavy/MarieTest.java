package org.vse.hlubina.postavy;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.vse.hlubina.data.DataException;
import org.vse.hlubina.model.HerniSvet;
import org.vse.hlubina.model.Lokalita;
import org.vse.hlubina.model.Predmet;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit testy nápověd MARIE a jednorázových varování při nízkém kyslíku.
 * @author Jiří Jež
 */
class MarieTest {

    private HerniSvet svet;
    private Marie marie;

    @BeforeEach
    void setUp() {
        List<Lokalita> lokality = List.of(
                new Lokalita("kajuta", "Kajuta", "", List.of("predni"), false),
                new Lokalita("torpedova", "Torpédová komora", "", List.of("predni"), false));
        List<Predmet> predmety = List.of(
                new Predmet("pristroj", "dýchací přístroj", "", false, null, "torpedova", null, null, null));
        svet = new HerniSvet(lokality, predmety, List.of(), List.of(), "kajuta", 20, 4, 1, 2);
        marie = new Marie(svet);
    }

    @Test
    void napovedaPostupujePodleKroku() {
        assertFalse(marie.getUvodniHlaska().isBlank());

        assertTrue(marie.nahoda().contains("Dveře kajuty"));

        svet.nastavPriznak("dvere_kajuty_otevrene");
        assertTrue(marie.nahoda().contains("zprovoznit záchrannou kapsli"));

        svet.nastavPriznak("mluvil_s_kapitanem");
        assertTrue(marie.nahoda().contains("dýchacího přístroje"));

        svet.vezmiPredmet("pristroj");
        assertTrue(marie.nahoda().contains("hlavní jistič"));

        svet.nastavPriznak("jistic_zapnuty");
        assertTrue(marie.nahoda().contains("kód"));

        svet.nastavPriznak("videl_zapisnik");
        assertTrue(marie.nahoda().contains("záchranné kapsle a zadej kód"));
    }

    @Test
    void preskociKrokKapsleKdyzUzMaPristrojNeboZkusilDvere() {
        svet.nastavPriznak("dvere_kajuty_otevrene");
        svet.nastavPriznak("zkusil_dvere_kapsle");
        assertTrue(marie.nahoda().contains("dýchacího přístroje"));

        svet.vezmiPredmet("pristroj");
        assertTrue(marie.nahoda().contains("hlavní jistič"));
    }

    @Test
    void varovaniKyslikuZazniJenJednou() {
        assertEquals(Optional.empty(), marie.zkontrolujVarovani(15));

        Optional<String> varovani10 = marie.zkontrolujVarovani(10);
        assertTrue(varovani10.isPresent());
        assertTrue(varovani10.get().contains("polovinu"));

        // pri dalsim poklesu nad 5 uz se stejne varovani neopakuje
        assertEquals(Optional.empty(), marie.zkontrolujVarovani(9));

        Optional<String> varovani5 = marie.zkontrolujVarovani(5);
        assertTrue(varovani5.isPresent());
        assertTrue(varovani5.get().contains("kriticky"));
        assertEquals(Optional.empty(), marie.zkontrolujVarovani(3));

        // ani po doplneni kysliku svickou a novem poklesu uz varovani znovu nezazni
        assertEquals(Optional.empty(), marie.zkontrolujVarovani(13));
        assertEquals(Optional.empty(), marie.zkontrolujVarovani(9));
        assertEquals(Optional.empty(), marie.zkontrolujVarovani(4));
    }

    @Test
    void udrziStavVarovaniProSaveALoad() {
        marie.zkontrolujVarovani(10);
        Set<Integer> ulozene = marie.getZobrazenaVarovani();
        assertEquals(Set.of(10), ulozene);

        Marie novaMarie = new Marie(svet);
        novaMarie.nastavZobrazenaVarovani(ulozene);
        assertEquals(Optional.empty(), novaMarie.zkontrolujVarovani(8));
        assertTrue(novaMarie.zkontrolujVarovani(5).isPresent());
    }

    @Test
    void chybejiciSouborVyhodiVyjimku() {
        assertThrows(DataException.class, () -> Marie.nacti(svet, "neexistuje.json"));
    }
}
