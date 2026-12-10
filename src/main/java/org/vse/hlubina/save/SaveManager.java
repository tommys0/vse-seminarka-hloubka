package org.vse.hlubina.save;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import org.vse.hlubina.model.HerniSvet;
import org.vse.hlubina.model.Predmet;
import org.vse.hlubina.model.VypisLokality;
import org.vse.hlubina.postavy.Kapitan;
import org.vse.hlubina.postavy.Marie;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

/**
 * Ukládání a načítání rozehrané hry do JSON souborů ve složce {@code saves/} (GDD kap. 8).
 * <p>
 * Pravidla pro příkazy {@code uloz} a {@code nahraj}:
 * <ul>
 *   <li>Ukládání ani načítání nestojí kyslík, {@code SaveManager} kyslík při ukládání nijak nemění.</li>
 *   <li>Nefungují během dialogu. To nehlídá tato třída, ale herní smyčka a příkazy (blok C):
 *       když je dialog aktivní, příkaz se vůbec nezavolá, hráč dostane hlášku o dialogu.</li>
 *   <li>Rozehraný dialog se neukládá, hra se ukládá jen mimo dialog.</li>
 *   <li>Při chybě (neexistující nebo poškozený save) běžící hra pokračuje beze změny.</li>
 * </ul>
 */
public class SaveManager {
    static final String PRIPONA = ".json";

    private final Path slozka;
    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();

    private final Marie marie;   // může být null, pak se varování MARIE neukládají

    public SaveManager() {
        this(Path.of("saves"), null);
    }

    public SaveManager(Path slozka) {
        this(slozka, null);
    }

    /** Hra s MARIE: ukládá i to, která varování o kyslíku už zazněla, aby se po načtení neopakovala. */
    public SaveManager(Marie marie) {
        this(Path.of("saves"), marie);
    }

    public SaveManager(Path slozka, Marie marie) {
        this.slozka = slozka;
        this.marie = marie;
    }

    /** Uloží hru pod názvem (stávající save se stejným názvem přepíše). Vrací text pro hráče. */
    public String uloz(String nazev, HerniSvet svet) {
        if (nazev == null || nazev.isBlank()) {
            return "Zadej název uložené hry.";
        }
        String jmeno = nazev.trim();
        if (!jmeno.matches("[a-z0-9_-]{1,40}")) {
            return "Název smí mít jen malá písmena bez diakritiky, číslice, _ a - (nejvýš 40 znaků).";
        }
        Path cil = slozka.resolve(jmeno + PRIPONA);
        Path docasny = slozka.resolve(jmeno + PRIPONA + ".tmp");
        try {
            Files.createDirectories(slozka);
            try (Writer out = Files.newBufferedWriter(docasny, StandardCharsets.UTF_8)) {
                gson.toJson(vytvorSave(svet), out);
            }
            Files.move(docasny, cil, StandardCopyOption.REPLACE_EXISTING);   // nepovedený zápis nezničí starý save
        } catch (IOException e) {
            return "Hru se nepodařilo uložit.";
        }
        return "Hra byla uložena jako „" + jmeno + "“.";
    }

    /**
     * Načte uloženou hru do světa. Bez názvu vypíše seznam uložených her. Při chybě se běžící hra nezmění.
     * Nejdřív se save celý přečte a zkontroluje, až potom se stav použije.
     */
    public String nahraj(String nazev, HerniSvet svet) {
        if (nazev == null || nazev.isBlank()) {
            List<String> ulozene = seznam();
            return ulozene.isEmpty() ? "Nemáš žádnou uloženou hru."
                    : "Uložené hry: " + String.join(", ", ulozene) + ".";
        }
        String jmeno = nazev.trim();
        Path soubor = slozka.resolve(jmeno + PRIPONA);
        if (!jmeno.matches("[a-z0-9_-]{1,40}") || !Files.isRegularFile(soubor)) {
            return "Uloženou hru s tímto názvem nemám.";
        }
        UlozenaHra save;
        try (Reader in = Files.newBufferedReader(soubor, StandardCharsets.UTF_8)) {
            save = gson.fromJson(in, UlozenaHra.class);
        } catch (IOException | JsonParseException e) {
            return "Uloženou hru se nepodařilo načíst.";
        }
        if (!jePlatna(save, svet)) {
            return "Uloženou hru se nepodařilo načíst.";
        }
        pouzij(save, svet);
        return "Hra „" + jmeno + "“ byla načtena.\n\n" + VypisLokality.popis(svet);
    }

    /** Názvy uložených her, seřazené podle abecedy. */
    public List<String> seznam() {
        if (!Files.isDirectory(slozka)) {
            return List.of();
        }
        try (Stream<Path> soubory = Files.list(slozka)) {
            return soubory.map(p -> p.getFileName().toString())
                    .filter(n -> n.endsWith(PRIPONA))
                    .map(n -> n.substring(0, n.length() - PRIPONA.length()))
                    .sorted()
                    .toList();
        } catch (IOException e) {
            return List.of();
        }
    }

    // ---------- převod mezi světem a savem ----------

    private UlozenaHra vytvorSave(HerniSvet svet) {
        List<String> inventar = svet.getInventar().getPredmety().stream().map(Predmet::getId).toList();
        Map<String, String> mimoVychozi = new HashMap<>();
        svet.getUmisteniPredmetu().forEach((id, lokalita) -> {
            Predmet p = svet.getPredmet(id);
            if (p != null && !lokalita.equals(p.getVychoziLokalita())) {
                mimoVychozi.put(id, lokalita);
            }
        });
        Kapitan kapitan = svet.getKapitan();
        return new UlozenaHra(
                svet.getAktualniLokalita().getId(),
                svet.getKyslik(),
                svet.getSpravnyKod(),
                inventar,
                mimoVychozi,
                new ArrayList<>(svet.getSpotrebovane()),
                new ArrayList<>(svet.getOdhalene()),
                new ArrayList<>(svet.getPriznaky()),
                kapitan == null ? null : kapitan.getStav().name(),
                kapitan == null ? null : kapitan.getIdLokality(),
                marie == null ? List.of() : marie.getZobrazenaVarovani().stream().sorted().toList());
    }

    /** Zkontroluje, že save odkazuje jen na věci, které ve hře existují. Nic se tu nemění. */
    private boolean jePlatna(UlozenaHra save, HerniSvet svet) {
        if (save == null || save.lokalitaHrace() == null || save.kodKapsle() == null || save.inventar() == null
                || save.umisteniMimoVychozi() == null || save.spotrebovane() == null || save.odhalene() == null
                || save.priznaky() == null) {
            return false;
        }
        if (svet.getLokalita(save.lokalitaHrace()) == null
                || save.inventar().size() > svet.getInventar().getKapacita()) {
            return false;
        }
        for (String id : concat(save.inventar(), save.spotrebovane(), save.odhalene(), save.umisteniMimoVychozi().keySet())) {
            if (id == null || svet.getPredmet(id) == null) {
                return false;
            }
        }
        for (String lokalita : save.umisteniMimoVychozi().values()) {
            if (lokalita == null || svet.getLokalita(lokalita) == null) {
                return false;
            }
        }
        if (svet.getKapitan() != null) {
            if (save.kapitanStav() == null || save.kapitanLokalita() == null
                    || svet.getLokalita(save.kapitanLokalita()) == null) {
                return false;
            }
            try {
                Kapitan.Stav.valueOf(save.kapitanStav());
            } catch (IllegalArgumentException e) {
                return false;
            }
        }
        return true;
    }

    private void pouzij(UlozenaHra save, HerniSvet svet) {
        svet.obnovStav(save.lokalitaHrace(), save.kyslik(), save.kodKapsle(), save.inventar(),
                save.umisteniMimoVychozi(), save.spotrebovane(), save.odhalene(), save.priznaky());
        Kapitan kapitan = svet.getKapitan();
        if (kapitan != null) {
            kapitan.nastavStav(Kapitan.Stav.valueOf(save.kapitanStav()));
            kapitan.presunNaLokalitu(save.kapitanLokalita());
        }
        if (marie != null) {
            marie.nastavZobrazenaVarovani(save.varovaniMarie());   // null (starší save) = žádné varování ještě nezaznělo
        }
    }

    @SafeVarargs
    private static List<String> concat(java.util.Collection<String>... casti) {
        List<String> vsechno = new ArrayList<>();
        for (java.util.Collection<String> c : casti) {
            vsechno.addAll(c);
        }
        return vsechno;
    }
}
