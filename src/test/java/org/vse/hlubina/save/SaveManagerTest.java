package org.vse.hlubina.save;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.vse.hlubina.data.Nacitac;
import org.vse.hlubina.model.HerniSvet;
import org.vse.hlubina.postavy.Kapitan;
import org.vse.hlubina.postavy.Marie;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class SaveManagerTest {

    /** Příklad z GDD kap. 8: páčidlo zůstane v přední chodbě, přístroj je u hráče, jistič zapnutý. */
    @Test
    void ulozenaHraSeNactePresneAChybyNezmeniBeziciHru(@TempDir Path slozka) throws Exception {
        Nacitac nacitac = new Nacitac();
        HerniSvet hra = nacitac.nactiSvet();
        hra.prohledniObjekt("palanda");
        hra.vezmiPredmet("pacidlo");
        hra.najdiInterakci("pacidlo", "dvere").get().getNastavPriznaky().forEach(hra::nastavPriznak);
        hra.presun("predni");
        hra.presunPredmet("pacidlo", "predni");           // páčidlo nechá v přední chodbě
        hra.presun("torpedova");
        hra.vezmiPredmet("pristroj");
        hra.presun("predni");
        hra.presun("zadni");
        hra.presun("strojovna");
        hra.nastavPriznak("jistic_zapnuty");
        hra.presun("zadni");
        hra.getKapitan().osetri();

        SaveManager save = new SaveManager(slozka);
        assertEquals("Zadej název uložené hry.", save.uloz("", hra));
        assertTrue(save.uloz("moje", hra).contains("moje"));
        assertEquals(java.util.List.of("moje"), save.seznam());

        HerniSvet nova = nacitac.nactiSvet();             // čerstvý svět, jiný náhodný kód
        String vysledek = save.nahraj("moje", nova);

        assertTrue(vysledek.contains("ZADNÍ CHODBA"));
        assertEquals("zadni", nova.getAktualniLokalita().getId());
        assertEquals(hra.getKyslik(), nova.getKyslik());
        assertEquals(hra.getSpravnyKod(), nova.getSpravnyKod());
        assertTrue(nova.getInventar().obsahuje("pristroj"));
        assertTrue(nova.predmetyVLokalite("predni").stream().anyMatch(p -> p.getId().equals("pacidlo")));
        assertTrue(nova.predmetyVLokalite("torpedova").isEmpty());
        assertTrue(nova.mamePriznak("dvere_kajuty_otevrene") && nova.mamePriznak("jistic_zapnuty"));
        assertEquals(Kapitan.Stav.OSETRENY, nova.getKapitan().getStav());

        // chyby: běžící hra zůstane beze změny
        int kyslik = nova.getKyslik();
        assertEquals("Uloženou hru s tímto názvem nemám.", save.nahraj("neexistuje", nova));
        Files.writeString(slozka.resolve("rozbite.json"), "{ tohle neni json");
        assertEquals("Uloženou hru se nepodařilo načíst.", save.nahraj("rozbite", nova));
        Files.writeString(slozka.resolve("spatne.json"), "{\"lokalitaHrace\":\"neexistuje\",\"kodKapsle\":\"1\","
                + "\"inventar\":[],\"umisteniMimoVychozi\":{},\"spotrebovane\":[],\"odhalene\":[],\"priznaky\":[]}");
        assertEquals("Uloženou hru se nepodařilo načíst.", save.nahraj("spatne", nova));
        assertEquals("zadni", nova.getAktualniLokalita().getId());
        assertEquals(kyslik, nova.getKyslik());

        // varování MARIE se uloží a po načtení se neopakují
        Marie marieHra = new Marie(hra);
        assertTrue(marieHra.zkontrolujVarovani(9).isPresent());
        SaveManager sMarii = new SaveManager(slozka, marieHra);
        sMarii.uloz("smarii", hra);
        HerniSvet jina = nacitac.nactiSvet();
        Marie marieJina = new Marie(jina);
        new SaveManager(slozka, marieJina).nahraj("smarii", jina);
        assertEquals(marieHra.getZobrazenaVarovani(), marieJina.getZobrazenaVarovani());
        assertTrue(marieJina.zkontrolujVarovani(9).isEmpty());
    }
}
