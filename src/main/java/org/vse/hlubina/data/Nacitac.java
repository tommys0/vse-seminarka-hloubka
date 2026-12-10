package org.vse.hlubina.data;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import org.vse.hlubina.model.HerniSvet;
import org.vse.hlubina.model.Interakce;
import org.vse.hlubina.model.Lokalita;
import org.vse.hlubina.model.Objekt;
import org.vse.hlubina.model.Podminka;
import org.vse.hlubina.model.Predmet;
import org.vse.hlubina.model.Pruchod;
import org.vse.hlubina.postavy.Kapitan;
import org.vse.hlubina.postavy.Npc;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;

/** Načte všechna herní data z resources. */
public class Nacitac {
    static final String SOUBOR_NASTAVENI = "nastaveni.json";
    static final String ID_KAPITANA = "kapitan";
    static final String SOUBOR_DIALOGY = "dialogy.json";
    static final String SOUBOR_LOKALITY = "lokality.json";
    static final String SOUBOR_PRUCHODY = "pruchody.json";
    static final String SOUBOR_PREDMETY = "predmety.json";
    static final String SOUBOR_OBJEKTY = "objekty.json";
    static final String SOUBOR_INTERAKCE = "interakce.json";

    private static final Random NAHODA = new SecureRandom();

    private final Gson gson = new Gson();
    private Nastaveni nastaveni;

    /** Sestaví celý svět ze všech datových souborů. Při chybě dat vyhodí výjimku s názvem souboru a záznamu. */
    public HerniSvet nactiSvet() {
        Nastaveni n = getNastaveni();
        List<Lokalita> lokality = nactiLokality();
        List<Predmet> predmety = nactiPredmety(lokality);
        List<Objekt> objekty = nactiObjekty(lokality, predmety);
        List<Pruchod> pruchody = nactiPruchody(lokality, predmety);
        Map<String, Npc> npc = Npc.nactiNpc();
        List<Interakce> interakce = nactiInterakce(lokality, predmety, objekty, npc.keySet());

        Validator.overStartovniLokalitu(n, lokality, SOUBOR_NASTAVENI);
        Validator.overNpc(npc.values(), lokality, "npc.json");
        overDialogy(SOUBOR_DIALOGY, npc);

        HerniSvet svet = new HerniSvet(lokality, predmety, objekty, pruchody, n.startovniLokalita(),
                n.pocatecniKyslik(), n.kapacitaInventare(), n.cenaPresunu(), n.cenaPresunuSKapitanem());
        svet.setInterakce(interakce);
        svet.setSpravnyKod(vygenerujKod(n.delkaKodu()));
        if (npc.get(ID_KAPITANA) instanceof Kapitan kapitan) {
            svet.setKapitan(kapitan);
        } else {
            throw new DataException("npc.json", ID_KAPITANA, "chybí kapitán");
        }
        return svet;
    }

    /** Náhodný číselný kód dané délky (úvodní nuly jsou povolené, proto String). */
    public static String vygenerujKod(int delka) {
        return vygenerujKod(delka, NAHODA);
    }

    static String vygenerujKod(int delka, Random random) {
        if (delka < 1) {
            throw new IllegalArgumentException("Délka kódu musí být aspoň 1.");
        }
        StringBuilder kod = new StringBuilder(delka);
        for (int i = 0; i < delka; i++) {
            kod.append(random.nextInt(10));
        }
        return kod.toString();
    }

    /** Načte nastaveni.json z resources (jen poprvé, pak z paměti). */
    public Nastaveni getNastaveni() {
        if (nastaveni == null) {
            nastaveni = nactiNastaveni(SOUBOR_NASTAVENI);
        }
        return nastaveni;
    }

    Nastaveni nactiNastaveni(String soubor) {
        Nastaveni n = cti(soubor, Nastaveni.class);
        Validator.overNastaveni(n, soubor);
        return n;
    }

    // ---------- lokality, průchody, předměty ----------

    private record LokalitaData(String id, String nazev, String popis, List<String> sousede, boolean cil) { }

    private record PodminkaData(Podminka.Typ typ, String hodnota, String hlaska) { }

    private record PruchodData(String odkud, String kam, List<PodminkaData> podminky) { }

    private record PredmetData(String id, String nazev, String popis, boolean skryty, String odhaluje,
                               String vychoziLokalita, String priznakPoProhlednuti, String nelzePolozitV,
                               String hlaskaNelzePolozit) { }

    private record ObjektData(String id, String nazev, String popis, String idLokality, String priznakPoProhlednuti) { }

    private record InterakceData(String predmet, String cil, String lokalita, String jizProvedenoPriznak,
                                 List<String> nastavPriznaky, int zmenaKysliku, boolean osetriKapitana,
                                 boolean spotrebujePredmet, String textUspech, String textJizProvedeno) { }

    public List<Lokalita> nactiLokality() {
        return nactiLokality(SOUBOR_LOKALITY);
    }

    List<Lokalita> nactiLokality(String soubor) {
        LokalitaData[] data = cti(soubor, LokalitaData[].class);
        List<Lokalita> vysledek = new ArrayList<>();
        for (LokalitaData d : data) {
            vysledek.add(new Lokalita(d.id(), d.nazev(), d.popis(),
                    d.sousede() == null ? List.of() : d.sousede(), d.cil()));
        }
        Validator.overLokality(vysledek, soubor);
        return vysledek;
    }

    public List<Pruchod> nactiPruchody(List<Lokalita> lokality, List<Predmet> predmety) {
        return nactiPruchody(SOUBOR_PRUCHODY, lokality, predmety);
    }

    List<Pruchod> nactiPruchody(String soubor, List<Lokalita> lokality, List<Predmet> predmety) {
        PruchodData[] data = cti(soubor, PruchodData[].class);
        List<Pruchod> vysledek = new ArrayList<>();
        for (PruchodData d : data) {
            List<Podminka> podminky = new ArrayList<>();
            for (PodminkaData p : d.podminky() == null ? List.<PodminkaData>of() : d.podminky()) {
                podminky.add(new Podminka(p.typ(), p.hodnota(), p.hlaska()));
            }
            vysledek.add(new Pruchod(d.odkud(), d.kam(), podminky));
        }
        Validator.overPruchody(vysledek, lokality, predmety, soubor);
        return vysledek;
    }

    public List<Predmet> nactiPredmety(List<Lokalita> lokality) {
        return nactiPredmety(SOUBOR_PREDMETY, lokality);
    }

    List<Predmet> nactiPredmety(String soubor, List<Lokalita> lokality) {
        PredmetData[] data = cti(soubor, PredmetData[].class);
        List<Predmet> vysledek = new ArrayList<>();
        for (PredmetData d : data) {
            vysledek.add(new Predmet(d.id(), d.nazev(), d.popis(), d.skryty(), d.odhaluje(), d.vychoziLokalita(),
                    d.priznakPoProhlednuti(), d.nelzePolozitV(), d.hlaskaNelzePolozit()));
        }
        Validator.overPredmety(vysledek, lokality, soubor);
        return vysledek;
    }

    public List<Objekt> nactiObjekty(List<Lokalita> lokality, List<Predmet> predmety) {
        return nactiObjekty(SOUBOR_OBJEKTY, lokality, predmety);
    }

    List<Objekt> nactiObjekty(String soubor, List<Lokalita> lokality, List<Predmet> predmety) {
        ObjektData[] data = cti(soubor, ObjektData[].class);
        List<Objekt> vysledek = new ArrayList<>();
        for (ObjektData d : data) {
            vysledek.add(new Objekt(d.id(), d.nazev(), d.popis(), d.idLokality(), d.priznakPoProhlednuti()));
        }
        Validator.overObjekty(vysledek, lokality, predmety, soubor);
        return vysledek;
    }

    /** idNpc jsou id postav z npc.json (cílem použití může být i postava, např. kapitán). */
    public List<Interakce> nactiInterakce(List<Lokalita> lokality, List<Predmet> predmety, List<Objekt> objekty,
                                          Set<String> idNpc) {
        return nactiInterakce(SOUBOR_INTERAKCE, lokality, predmety, objekty, idNpc);
    }

    List<Interakce> nactiInterakce(String soubor, List<Lokalita> lokality, List<Predmet> predmety,
                                   List<Objekt> objekty, Set<String> idNpc) {
        InterakceData[] data = cti(soubor, InterakceData[].class);
        List<Interakce> vysledek = new ArrayList<>();
        for (InterakceData d : data) {
            vysledek.add(new Interakce(d.predmet(), d.cil(), d.lokalita(), d.jizProvedenoPriznak(),
                    d.nastavPriznaky() == null ? List.of() : d.nastavPriznaky(), d.zmenaKysliku(),
                    d.osetriKapitana(), d.spotrebujePredmet(), d.textUspech(), d.textJizProvedeno()));
        }
        Validator.overInterakce(vysledek, lokality, predmety, objekty, idNpc, soubor);
        return vysledek;
    }

    /** Zkontroluje dialogy.json proti postavám z npc.json (načítá je i třída Dialog, tady jde jen o kontrolu). */
    void overDialogy(String soubor, Map<String, Npc> npc) {
        Validator.DialogZaznam[] data = cti(soubor, Validator.DialogZaznam[].class);
        Validator.overDialogy(List.of(data), npc, soubor);
    }

    /** Přečte JSON soubor z resources. Chybějící nebo rozbitý soubor = DataException s názvem souboru. */
    private <T> T cti(String soubor, Class<T> typ) {
        T vysledek;
        try (InputStream in = Nacitac.class.getResourceAsStream("/" + soubor)) {
            if (in == null) {
                throw new DataException(soubor, "soubor nebyl nalezen v resources");
            }
            try (Reader reader = new InputStreamReader(in, StandardCharsets.UTF_8)) {
                vysledek = gson.fromJson(reader, typ);
            }
        } catch (IOException | JsonParseException e) {
            throw new DataException(soubor, "soubor nejde přečíst: " + e.getMessage());
        }
        if (vysledek == null) {
            throw new DataException(soubor, "soubor je prázdný");
        }
        return vysledek;
    }
}
