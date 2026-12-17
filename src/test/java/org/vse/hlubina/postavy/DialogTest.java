package org.vse.hlubina.postavy;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.vse.hlubina.data.DataException;
import org.vse.hlubina.model.HerniSvet;
import org.vse.hlubina.model.Lokalita;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit testy dialogů, přečíslování voleb a příkazu mluv.
 * @author Jiří Jež
 */
class DialogTest {

    private HerniSvet svet;
    private Kapitan kapitan;
    private Dialog dialog;
    private Marie marie;
    private Map<String, Npc> npcMapa;

    @BeforeEach
    void setUp() {
        List<Lokalita> lokality = List.of(
                new Lokalita("kajuta", "Kajuta", "", List.of("predni"), false),
                new Lokalita("ridici", "Řídicí místnost", "", List.of("predni"), false),
                new Lokalita("zadni", "Zadní chodba", "", List.of("predni"), false));
        svet = new HerniSvet(lokality, List.of(), List.of(), List.of(), "ridici", 20, 4, 1, 2);
        npcMapa = Npc.nactiNpc();
        kapitan = (Kapitan) npcMapa.get("kapitan");
        svet.setKapitan(kapitan);
        marie = new Marie(svet);
        dialog = new Dialog(svet, () -> "482910");
    }

    @Test
    void zranenyKapitanJednorazovaVolbaAPrecislovani() {
        String uvod = dialog.zahaj(kapitan);
        assertTrue(dialog.jeAktivni());
        assertTrue(svet.mamePriznak("mluvil_s_kapitanem"));
        assertTrue(uvod.contains("1) Jak se odsud dostanu?"));
        assertTrue(uvod.contains("2) Jaký je kód ke kapsli?"));
        assertTrue(uvod.contains("3) Musím jít."));

        // po volbe 2 se nastavi priznak a zbyvajici volby se precisluji od 1
        String poVolbe2 = dialog.odpovez(2);
        assertTrue(svet.mamePriznak("ukol_kapitan_prijat"));
        assertTrue(poVolbe2.contains("Nový úkol: Pomoc kapitánovi"));
        assertTrue(poVolbe2.contains("1) Jak se odsud dostanu?"));
        assertTrue(poVolbe2.contains("2) Musím jít."));
        assertFalse(poVolbe2.contains("Jaký je kód"));
        assertEquals(2, dialog.getPocetVoleb());

        // neplatna volba i text nechaji dialog otevreny
        assertEquals("Vyber jednu z nabízených možností (1–2).", dialog.odpovez(3));
        assertEquals("Vyber jednu z nabízených možností (1–2).", dialog.odpovez(0));
        assertEquals("Vyber jednu z nabízených možností (1–2).", dialog.zpracujVstup("inventar"));
        assertTrue(dialog.jeAktivni());

        // volba 2 nyni ukonci dialog
        String konec = dialog.odpovez(2);
        assertTrue(konec.contains("Hni sebou"));
        assertFalse(dialog.jeAktivni());
    }

    @Test
    void osetrenyKapitanRekneKodAPrijdeKHraci() {
        kapitan.osetri();
        dialog.zahaj(kapitan);

        String odpovedKod = dialog.odpovez(2);
        assertTrue(odpovedKod.contains("482910"));
        assertTrue(svet.mamePriznak("kod_znam"));
        assertTrue(dialog.jeAktivni());

        String pojde = dialog.odpovez(1);
        assertTrue(pojde.contains("dvojnásob kyslíku"));
        assertEquals(Kapitan.Stav.JDE_S_HRACEM, kapitan.getStav());
        assertFalse(dialog.jeAktivni());
    }

    @Test
    void kapitanJdouciSHracemMuzePockatVAktualniLokalite() {
        kapitan.osetri();
        kapitan.pripojSeKHraci();
        svet.presunHrace("zadni");
        kapitan.presunNaLokalitu("zadni");

        dialog.zahaj(kapitan);
        dialog.odpovez(1);

        assertFalse(dialog.jeAktivni());
        assertEquals(Kapitan.Stav.OSETRENY, kapitan.getStav());
        assertEquals("zadni", kapitan.getIdLokality());
    }

    @Test
    void mluvPrikazOverujeLokalituAMarieFungujeVsude() {
        MluvPrikaz mluv = new MluvPrikaz(svet, npcMapa, dialog, marie);
        assertEquals("mluv", mluv.getNazev());
        assertEquals("S kým chceš mluvit?", mluv.proved(new String[0]));

        svet.presunHrace("kajuta");
        assertEquals("Nikdo takový tu není.", mluv.proved(new String[]{"kapitan"}));
        assertTrue(mluv.proved(new String[]{"marie"}).contains("MARIE:"));
        assertTrue(mluv.proved(new String[]{"MARIE"}).contains("MARIE:"));
        assertFalse(dialog.jeAktivni());

        svet.presunHrace("ridici");
        String vysledek = mluv.proved(new String[]{"kapitan"});
        assertTrue(vysledek.contains("Kapitán:"));
        assertTrue(dialog.jeAktivni());
    }

    @Test
    void zranenyKapitanSeNeopakujePoVycerpaniVoleb() {
        String prvni = dialog.zahaj(kapitan);
        assertTrue(prvni.contains("Petr… díky bohu"));
        String poVolbe1 = dialog.odpovez(1);
        assertTrue(svet.mamePriznak("vi_o_jistici"));
        assertFalse(poVolbe1.contains("Jak se odsud dostanu?"));
        dialog.odpovez(2); // Musim jit.
        assertFalse(dialog.jeAktivni());

        String druhy = dialog.zahaj(kapitan);
        assertTrue(druhy.contains("Ještě něco potřebuješ?"));
        assertFalse(druhy.contains("Petr… díky bohu"));
        assertTrue(druhy.contains("1) Jaký je kód ke kapsli?"));
        assertTrue(druhy.contains("2) Musím jít."));

        // po posledni otazce se dialog rovnou uzavre
        String poVolbeKod = dialog.odpovez(1);
        assertTrue(poVolbeKod.contains("Nový úkol: Pomoc kapitánovi"));
        assertFalse(dialog.jeAktivni());

        // dalsi osloveni zraneneho kapitana uz jen pripomene lekarnicku bez menu
        String treti = dialog.zahaj(kapitan);
        assertFalse(dialog.jeAktivni());
        assertTrue(treti.contains("Už jsem ti řekl všechno"));

        // po osetreni se ale normalne otevre dialog pro osetreneho kapitana
        kapitan.osetri();
        String osetreny = dialog.zahaj(kapitan);
        assertTrue(dialog.jeAktivni());
        assertTrue(osetreny.contains("Pojďte se mnou."));
    }

    @Test
    void chybejiciSouborVyhodiVyjimku() {
        assertThrows(DataException.class, () -> Dialog.nacti(svet, () -> "123456", "neexistuje.json"));
    }
}
