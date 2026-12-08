package org.vse.hlubina.postavy;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import org.vse.hlubina.data.DataException;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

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

    public String formatujVypis(int zbyvajiciKyslik) {
        return text + "\n\nKONEC: " + nazev + "\nZbývající kyslík: " + Math.max(0, zbyvajiciKyslik);
    }

    public static Map<String, Konec> nactiKonce() {
        return nactiKonce(SOUBOR_KONCE);
    }

    static Map<String, Konec> nactiKonce(String soubor) {
        Konec[] data;
        try (InputStream in = Konec.class.getResourceAsStream("/" + soubor)) {
            if (in == null) {
                throw new DataException(soubor, "soubor nebyl nalezen v resources");
            }
            try (Reader reader = new InputStreamReader(in, StandardCharsets.UTF_8)) {
                data = new Gson().fromJson(reader, Konec[].class);
            }
        } catch (IOException | JsonParseException e) {
            throw new DataException(soubor, "soubor nejde přečíst: " + e.getMessage());
        }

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
