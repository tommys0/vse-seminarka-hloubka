package org.vse.hlubina.prikaz;

import org.vse.hlubina.data.Nastaveni;
import org.vse.hlubina.model.HerniSvet;
import org.vse.hlubina.postavy.Dialog;
import org.vse.hlubina.postavy.Kapitan;
import org.vse.hlubina.postavy.Konec;
import org.vse.hlubina.postavy.Marie;
import org.vse.hlubina.postavy.MluvPrikaz;
import org.vse.hlubina.postavy.Npc;
import org.vse.hlubina.postavy.QuestManager;
import org.vse.hlubina.save.SaveManager;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Herní smyčka bez konzole: jeden řádek dovnitř, odpověď ven (dá se testovat bez klávesnice). */
public class Hra {
    private final HerniSvet svet;
    private final Parser parser = new Parser();
    private final Map<String, Prikaz> prikazy = new LinkedHashMap<>();
    private final Dialog dialog;
    private final Marie marie;
    private final QuestManager questManager;
    private final Map<String, Konec> konce;

    /** Slovesa, která hráč přirozeně napíše (Parser už odstranil diakritiku), na názvy příkazů. */
    private static final Map<String, String> ALIASY = Map.ofEntries(
            Map.entry("prohledej", "prohledni"), Map.entry("prozkoumej", "prohledni"), Map.entry("prohlidni", "prohledni"),
            Map.entry("seber", "vezmi"), Map.entry("vem", "vezmi"), Map.entry("zvedni", "vezmi"),
            Map.entry("odloz", "poloz"), Map.entry("zahod", "poloz"),
            Map.entry("bez", "jdi"), Map.entry("jit", "jdi"),
            Map.entry("pouzit", "pouzij"), Map.entry("pouzi", "pouzij"),
            Map.entry("promluv", "mluv"), Map.entry("mluvit", "mluv"),
            Map.entry("pomoc", "napoveda"), Map.entry("help", "napoveda"));

    private boolean konec = false;
    private boolean cekaNaPotvrzeniKonce = false;

    public Hra(HerniSvet svet, Nastaveni nastaveni) {
        this.svet = svet;
        this.marie = new Marie(svet);
        this.dialog = new Dialog(svet, svet::getSpravnyKod);
        this.questManager = new QuestManager(svet);
        this.konce = Konec.nactiKonce();
        SaveManager save = new SaveManager(marie);

        Kapitan kapitan = svet.getKapitan();
        List<Npc> postavy = kapitan == null ? List.of() : List.of(kapitan);   // MARIE se v lokalitách nevypisuje
        Map<String, Npc> mapa = new LinkedHashMap<>();
        postavy.forEach(p -> mapa.put(p.getId(), p));

        registruj(new JdiPrikaz(svet, postavy));
        registruj(new ProhledniPrikaz(svet, postavy));
        registruj(new VezmiPrikaz(svet));
        registruj(new PolozPrikaz(svet));
        registruj(new PouzijPrikaz(svet));
        registruj(new MluvPrikaz(svet, mapa, dialog, marie));
        registruj(new ZadejPrikaz(svet, nastaveni));
        registruj(new InventarPrikaz(svet));
        registruj(new StavPrikaz(svet));
        registruj(new UkolyPrikaz(questManager));
        registruj(new NapovedaPrikaz());
        registruj(new UlozPrikaz(svet, save));
        registruj(new NahrajPrikaz(svet, save));
    }

    private void registruj(Prikaz prikaz) {
        prikazy.put(prikaz.getNazev(), prikaz);
    }

    public String zpracujVstup(String radek) {
        if (konec) {
            return "Hra už skončila.";
        }
        if (radek == null || radek.isBlank()) {
            return "Nezadal jsi žádný příkaz.";
        }
        String odpoved;
        if (cekaNaPotvrzeniKonce) {
            odpoved = potvrzeniKonce(radek);
        } else if (dialog.jeAktivni()) {
            odpoved = dialog(radek);
        } else {
            odpoved = proved(radek);
        }
        return poPrikazu(odpoved);
    }

    public boolean jeKonec() {
        return konec;
    }

    private String proved(String radek) {
        String[] tokeny = parser.rozparsuj(radek);
        String nazev = ALIASY.getOrDefault(tokeny[0], tokeny[0]);   // např. prohledej -> prohledni
        String[] parametry = Arrays.copyOfRange(tokeny, 1, tokeny.length);

        if (nazev.equals("konec")) {
            cekaNaPotvrzeniKonce = true;
            return "Opravdu skončit? (ano/ne)";
        }
        if (nazev.matches("\\d+")) {
            return "Kód se zadává příkazem: zadej <kód> (v záchranné kapsli).";
        }
        Prikaz prikaz = prikazy.get(nazev);
        if (prikaz == null) {
            return "Tomu nerozumím. Napiš napoveda pro seznam příkazů.";
        }
        return prikaz.proved(parametry);
    }

    /** Během dialogu fungují jen čísla odpovědí (GDD kap. 6.6). */
    private String dialog(String radek) {
        try {
            Integer.parseInt(radek.trim());
        } catch (NumberFormatException e) {
            return "Teď mluvíš s kapitánem. Vyber jednu z možností (1–" + dialog.getPocetVoleb() + ").";
        }
        return dialog.zpracujVstup(radek);
    }

    private String potvrzeniKonce(String radek) {
        String odpoved = Hledani.normalizuj(radek);
        if (odpoved.equals("ano")) {
            konec = true;
            cekaNaPotvrzeniKonce = false;
            return "Hra ukončena.";
        }
        if (odpoved.equals("ne")) {
            cekaNaPotvrzeniKonce = false;
            return "Pokračuješ ve hře.";
        }
        return "Opravdu skončit? (ano/ne)";
    }

    /** Po každém příkazu: konec hry (kyslík, kód) nebo varování MARIE o nízkém kyslíku. */
    private String poPrikazu(String odpoved) {
        questManager.vyhodnot();
        StringBuilder sb = new StringBuilder(odpoved);
        if (svet.isKonec()) {
            konec = true;
            Konec k = konce.get(svet.getIdKonce());
            if (!odpoved.isEmpty()) {
                sb.append("\n\n");
            }
            sb.append(k == null ? "KONEC" : k.formatujVypis(svet.getKyslik()));
        } else if (!dialog.jeAktivni()) {
            marie.zkontrolujVarovani(svet.getKyslik()).ifPresent(varovani -> sb.append("\n\n").append(varovani));
        }
        return sb.toString();
    }
}
