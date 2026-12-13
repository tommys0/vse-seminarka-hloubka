package org.vse.hlubina.postavy;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.vse.hlubina.data.DataException;
import org.vse.hlubina.model.HerniSvet;
import org.vse.hlubina.model.Lokalita;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit testy hlavního a vedlejšího questu ve všech variantách splnění.
 * @author Jiří Jež
 */
class QuestManagerTest {

    private HerniSvet svet;
    private Kapitan kapitan;
    private QuestManager questManager;

    private static HerniSvet novySvet(Kapitan kapitan) {
        List<Lokalita> lokality = List.of(
                new Lokalita("kajuta", "Kajuta", "", List.of("predni"), false),
                new Lokalita("ridici", "Řídicí místnost", "", List.of("predni"), false),
                new Lokalita("kapsle", "Záchranná kapsle", "", List.of("zadni"), true));
        HerniSvet s = new HerniSvet(lokality, List.of(), List.of(), List.of(), "kajuta", 20, 4, 1, 2);
        s.setKapitan(kapitan);
        return s;
    }

    @BeforeEach
    void setUp() {
        kapitan = new Kapitan();
        svet = novySvet(kapitan);
        questManager = new QuestManager(svet);
    }

    @Test
    void hlavniQuestAktivniOdZacatkuAVedlejsiSkryty() {
        Quest hlavni = questManager.getQuest("uniknout_z_kosatky").orElseThrow();
        Quest vedlejsi = questManager.getQuest("pomoc_kapitanovi").orElseThrow();

        assertTrue(hlavni.isAktivni());
        assertFalse(hlavni.isSplneny());
        assertFalse(vedlejsi.isAktivni());
        assertFalse(vedlejsi.isSplneny());

        String vypis = questManager.vypisUkolu();
        assertTrue(vypis.contains("Uniknout z Kosatky (hlavní úkol)"));
        assertTrue(vypis.contains("  [ ] Zapnout proud ke kapsli"));
        assertTrue(vypis.contains("  [ ] Zjistit kód"));
        assertTrue(vypis.contains("  [ ] Spustit kapsli"));
        assertFalse(vypis.contains("Pomoc kapitánovi"));
    }

    @Test
    void splneniKrokuZjistitKodPresZapisnikNeboKapitana() {
        svet.nastavPriznak("videl_zapisnik");
        questManager.vyhodnot();
        Quest hlavni = questManager.getQuest("uniknout_z_kosatky").orElseThrow();
        assertTrue(hlavni.getKroky().get(1).isSplneno());

        HerniSvet druhySvet = novySvet(new Kapitan());
        QuestManager druhyManager = new QuestManager(druhySvet);
        druhySvet.nastavPriznak("kod_znam");
        druhyManager.vyhodnot();
        assertTrue(druhyManager.getQuest("uniknout_z_kosatky").orElseThrow().getKroky().get(1).isSplneno());
    }

    @Test
    void hlavniQuestSeSplniPriVyhreNePriProhreKyslikem() {
        svet.nastavPriznak("jistic_zapnuty");
        svet.nastavPriznak("kod_znam");
        svet.ukonciHru(HerniSvet.KONEC_KYSLIK);
        questManager.vyhodnot();

        Quest prohrany = questManager.getQuest("uniknout_z_kosatky").orElseThrow();
        assertFalse(prohrany.getKroky().get(2).isSplneno());
        assertFalse(prohrany.isSplneny());

        HerniSvet vyherniSvet = novySvet(new Kapitan());
        QuestManager vyherniManager = new QuestManager(vyherniSvet);
        vyherniSvet.nastavPriznak("jistic_zapnuty");
        vyherniSvet.nastavPriznak("kod_znam");
        vyherniSvet.ukonciHru(Konec.SAM_PREZIL);
        vyherniManager.vyhodnot();

        Quest vyhrany = vyherniManager.getQuest("uniknout_z_kosatky").orElseThrow();
        assertTrue(vyhrany.isSplneny());
        assertTrue(vyhrany.getKroky().stream().allMatch(Quest.Krok::isSplneno));
        assertTrue(vyherniManager.vypisUkolu().contains("Uniknout z Kosatky (hlavní úkol, splněno)"));
    }

    @Test
    void vedlejsiQuestPrijatyPresDialogAPakSplneny() {
        svet.nastavPriznak("ukol_kapitan_prijat");
        String predOsetrenim = questManager.vypisUkolu();
        assertTrue(predOsetrenim.contains("Pomoc kapitánovi (vedlejší úkol)"));
        assertTrue(predOsetrenim.contains("  [ ] Přinést kapitánovi lékárničku z ošetřovny"));

        kapitan.osetri();
        svet.nastavPriznak("kapitan_osetreny");
        String poOsetreni = questManager.vypisUkolu();
        Quest vedlejsi = questManager.getQuest("pomoc_kapitanovi").orElseThrow();
        assertTrue(vedlejsi.isAktivni());
        assertTrue(vedlejsi.isSplneny());
        assertTrue(poOsetreni.contains("Pomoc kapitánovi (vedlejší úkol, splněno)"));
        assertTrue(poOsetreni.contains("  [x] Přinést kapitánovi lékárničku z ošetřovny"));
    }

    @Test
    void osetreniKapitanaPredPrijatimQuestuZapiseQuestRovnouJakoSplneny() {
        kapitan.osetri();
        questManager.vyhodnot();

        Quest vedlejsi = questManager.getQuest("pomoc_kapitanovi").orElseThrow();
        assertTrue(vedlejsi.isAktivni());
        assertTrue(vedlejsi.isSplneny());
        assertTrue(questManager.vypisUkolu().contains("Pomoc kapitánovi (vedlejší úkol, splněno)"));
    }

    @Test
    void chybejiciSouborVyhodiVyjimku() {
        assertThrows(DataException.class, () -> QuestManager.nacti(svet, "neexistuje.json"));
    }
}
