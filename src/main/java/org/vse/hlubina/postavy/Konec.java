package org.vse.hlubina.postavy;

import org.vse.hlubina.data.DataException;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Konec hry načtený z konce.json a formátování závěrečného výpisu.
 * @author Jiří Jež
 */
public class Konec {
    public static final String OBA_PREZILI = "oba_prezili";
    public static final String SAM_PREZIL = "sam_prezil";
    public static final String DOSEL_KYSLIK = "dosel_kyslik";

    private static final String SOUBOR_KONCE = "konce.json";

    private String id;
    private String nazev;
    private boolean vyhra;
    private String podminka;
    private String text;

    public Konec(String id, String nazev, boolean vyhra, String podminka, String text) {
        this.id = id;
        this.nazev = nazev;
        this.vyhra = vyhra;
        this.podminka = podminka;
        this.text = text;
    }

    public String getId() {
        return id;
    }

    public String getNazev() {
        return nazev;
    }

    public boolean isVyhra() {
        return vyhra;
    }

    public String getPodminka() {
        return podminka;
    }

    public String getText() {
        return text;
    }

    /** Sestaví závěrečný text s názvem konce a zbývajícím kyslíkem (minimálně 0). */
    public String formatujVypis(int zbyvajiciKyslik) {
        return text + "\n\nKONEC: " + nazev + "\nZbývající kyslík: " + Math.max(0, zbyvajiciKyslik);
    }

    /** Načte všechny konce hry z konce.json. */
    public static Map<String, Konec> nactiKonce() {
        return nactiKonce(SOUBOR_KONCE);
    }

    static Map<String, Konec> nactiKonce(String soubor) {
        Konec[] data = JsonNacitac.nacti(soubor, Konec[].class);

        if (data == null || data.length == 0) {
            throw new DataException(soubor, "soubor neobsahuje žádné konce");
        }

        Map<String, Konec> vysledek = new LinkedHashMap<>();
        for (Konec k : data) {
            if (k.getId() == null || k.getId().isBlank()) {
                throw new DataException(soubor, "chybí id u konce hry");
            }
            if (k.getNazev() == null || k.getNazev().isBlank()) {
                throw new DataException(soubor, k.getId(), "chybí název konce");
            }
            if (k.getText() == null || k.getText().isBlank()) {
                throw new DataException(soubor, k.getId(), "chybí závěrečný text");
            }
            vysledek.put(k.getId(), k);
        }
        return vysledek;
    }
}
