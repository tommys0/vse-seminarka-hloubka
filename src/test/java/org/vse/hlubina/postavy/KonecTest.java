package org.vse.hlubina.postavy;

import org.junit.jupiter.api.Test;
import org.vse.hlubina.data.DataException;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit testy načítání konců hry a formátování závěrečného výpisu.
 * @author Jiří Jež
 */
class KonecTest {

    @Test
    void nacteVsechnyKonceZJsonu() {
        Map<String, Konec> konce = Konec.nactiKonce();
        assertEquals(3, konce.size());
        assertTrue(konce.get(Konec.OBA_PREZILI).isVyhra());
        assertTrue(konce.get(Konec.SAM_PREZIL).isVyhra());
        assertFalse(konce.get(Konec.DOSEL_KYSLIK).isVyhra());
    }

    @Test
    void formatujeZaverecnyVypis() {
        Konec konec = Konec.nactiKonce().get(Konec.OBA_PREZILI);
        String vypis = konec.formatujVypis(2);
        assertTrue(vypis.contains("Kapsle se se zaduněním odpojila"));
        assertTrue(vypis.contains("KONEC: OBA PŘEŽILI"));
        assertTrue(vypis.contains("Zbývající kyslík: 2"));

        // zaporny kyslik se vypise jako 0
        String prohra = Konec.nactiKonce().get(Konec.DOSEL_KYSLIK).formatujVypis(-1);
        assertTrue(prohra.contains("Zbývající kyslík: 0"));
    }

    @Test
    void chybejiciSouborVyhodiVyjimku() {
        assertThrows(DataException.class, () -> Konec.nactiKonce("neexistuje.json"));
    }
}
