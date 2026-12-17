package org.vse.hlubina.postavy;

import org.junit.jupiter.api.Test;
import org.vse.hlubina.data.Nacitac;
import org.vse.hlubina.model.HerniSvet;

import static org.junit.jupiter.api.Assertions.*;

class QuestManagerTest {

    @Test
    void ukolyOdskrtavajiKrokyPodlePriznakuAHlasiSplneni() {
        HerniSvet svet = new Nacitac().nactiSvet();
        QuestManager questy = new QuestManager(svet);

        // na začátku je vidět jen hlavní úkol, nic není splněno
        assertEquals("Uniknout z Kosatky (hlavní úkol)\n  [ ] Zapnout proud ke kapsli\n  [ ] Zjistit kód\n  [ ] Spustit kapsli",
                questy.vypisUkolu());
        assertEquals("", questy.vyhodnot());

        // kód se dá zjistit i ze zápisníku, bez kapitána
        svet.nastavPriznak("videl_zapisnik");
        assertTrue(questy.vypisUkolu().contains("[x] Zjistit kód"));

        // vedlejší úkol se objeví, až když ho hráč přijme, a po ošetření kapitána se ohlásí jako splněný
        svet.nastavPriznak("ukol_kapitan_prijat");
        assertTrue(questy.vypisUkolu().contains("Pomoc kapitánovi (vedlejší úkol)\n  [ ] Přinést kapitánovi lékárničku"));
        svet.nastavPriznak("kapitan_osetreny");
        assertEquals("Úkol splněn: Pomoc kapitánovi", questy.vyhodnot());
        assertEquals("", questy.vyhodnot());   // podruhé už ne

        // ošetření kapitána dřív, než hráč úkol přijal: úkol se rovnou ukáže jako splněný
        HerniSvet jiny = new Nacitac().nactiSvet();
        QuestManager dalsi = new QuestManager(jiny);
        jiny.nastavPriznak("kapitan_osetreny");
        assertTrue(dalsi.vypisUkolu().contains("[x] Přinést kapitánovi lékárničku"));

        // po spuštění kapsle je splněný i hlavní úkol
        svet.nastavPriznak("jistic_zapnuty");
        svet.nastavPriznak("kapsle_spustena");
        assertEquals("Úkol splněn: Uniknout z Kosatky", questy.vyhodnot());
    }
}
