package org.vse.hlubina.prikaz;

import org.junit.jupiter.api.Test;
import org.vse.hlubina.data.Nacitac;
import org.vse.hlubina.model.HerniSvet;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.*;

class HraTest {

    /** Celá hra o samotě přes textové příkazy: kód se zjistí v zápisníku, výhra stojí 7 jednotek kyslíku. */
    @Test
    void projdeSeCelaHraOSamotePresPrikazy() {
        Nacitac nacitac = new Nacitac();
        HerniSvet svet = nacitac.nactiSvet();
        Hra hra = new Hra(svet, nacitac.getNastaveni());

        assertTrue(hra.zpracujVstup("jdi predni").contains("zaseklé"));       // dveře jsou zavřené
        assertTrue(hra.zpracujVstup("123456").contains("zadej <kód>"));     // holé číslo = nápověda, ne chyba
        assertTrue(hra.zpracujVstup("prohledej palanda").contains("páčidlo"));   // přirozené sloveso jako alias
        assertTrue(hra.zpracujVstup("prohledni palanda").contains("páčidlo"));
        hra.zpracujVstup("vezmi pacidlo");
        hra.zpracujVstup("pouzij pacidlo dvere");
        String zapisnik = hra.zpracujVstup("prohledni zapisnik");
        Matcher kod = Pattern.compile("\\d{6}").matcher(zapisnik);
        assertTrue(kod.find(), "zápisník prozradí kód: " + zapisnik);

        hra.zpracujVstup("vezmi zapisnik");
        hra.zpracujVstup("jdi predni");
        hra.zpracujVstup("jdi torpedova");
        hra.zpracujVstup("vezmi pristroj");
        hra.zpracujVstup("jdi predni");
        hra.zpracujVstup("jdi zadni");
        assertTrue(hra.zpracujVstup("jdi kapsle").contains("bez proudu"));      // bez jističe se nejde
        hra.zpracujVstup("jdi strojovna");
        hra.zpracujVstup("pouzij jistic");
        hra.zpracujVstup("jdi zadni");
        hra.zpracujVstup("jdi kapsle");

        assertTrue(hra.zpracujVstup("zadej 000000").contains("Nesprávný kód") || kod.group().equals("000000"));
        String konec = hra.zpracujVstup("zadej " + kod.group());

        assertTrue(hra.jeKonec());
        assertTrue(konec.contains("SÁM PŘEŽIL"), konec);
    }
}
