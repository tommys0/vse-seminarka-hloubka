package org.vse.hlubina.data;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class NastaveniTest {

    @Test
    void nactePredepsaneHodnotyZGdd() {
        Nastaveni n = new Nacitac().getNastaveni();
        assertEquals(20, n.pocatecniKyslik());
        assertEquals(1, n.cenaPresunu());
        assertEquals(2, n.cenaPresunuSKapitanem());
        assertEquals(2, n.trestZaSpatnyKod());
        assertEquals(10, n.bonusSvicky());
        assertEquals(4, n.kapacitaInventare());
        assertEquals(6, n.delkaKodu());
        assertEquals("kajuta", n.startovniLokalita());
        assertFalse(n.uvodniText().isBlank());
    }

    @Test
    void chybejiciSouborVyhodiChybuSNazvemSouboru() {
        DataException e = assertThrows(DataException.class, () -> new Nacitac().nactiNastaveni("neexistuje.json"));
        assertTrue(e.getMessage().contains("neexistuje.json"));
    }

    @Test
    void neplatnaDelkaKoduSeOdmitne() {
        Nastaveni spatne = new Nastaveni(20, 1, 2, 2, 10, 4, 0, "kajuta", "text");
        DataException e = assertThrows(DataException.class, () -> Validator.overNastaveni(spatne, "nastaveni.json"));
        assertTrue(e.getMessage().contains("delkaKodu"));
    }

    @Test
    void vygenerovanyKodMaSpravnouDelkuAJenCislice() {
        for (int i = 0; i < 200; i++) {
            String kod = Nacitac.vygenerujKod(6);
            assertEquals(6, kod.length());
            assertTrue(kod.matches("\\d{6}"), kod);
        }
    }

    @Test
    void kodyJsouNahodne() {
        java.util.Set<String> ruzne = new java.util.HashSet<>();
        for (int i = 0; i < 50; i++) {
            ruzne.add(Nacitac.vygenerujKod(6));
        }
        assertTrue(ruzne.size() > 1);
    }

    @Test
    void stejneSemenoDaStejnyKod() {
        assertEquals(Nacitac.vygenerujKod(6, new java.util.Random(42)), Nacitac.vygenerujKod(6, new java.util.Random(42)));
    }
}
