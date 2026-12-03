package org.vse.hlubina.data;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import org.vse.hlubina.model.HerniSvet;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;

/** Načte všechna herní data z resources. */
public class Nacitac {
    static final String SOUBOR_NASTAVENI = "nastaveni.json";

    private final Gson gson = new Gson();
    private Nastaveni nastaveni;

    /** Sestaví celý svět ze všech datových souborů. Při chybě dat vyhodí výjimku s názvem souboru a záznamu. */
    public HerniSvet nactiSvet() {
        throw new UnsupportedOperationException("TODO (A): nactiSvet");
    }

    /** Načte nastaveni.json z resources (jen poprvé, pak z paměti). */
    public Nastaveni getNastaveni() {
        if (nastaveni == null) {
            nastaveni = nactiNastaveni(SOUBOR_NASTAVENI);
        }
        return nastaveni;
    }

    Nastaveni nactiNastaveni(String soubor) {
        Nastaveni n;
        try (InputStream in = Nacitac.class.getResourceAsStream("/" + soubor)) {
            if (in == null) {
                throw new DataException(soubor, "soubor nebyl nalezen v resources");
            }
            try (Reader reader = new InputStreamReader(in, StandardCharsets.UTF_8)) {
                n = gson.fromJson(reader, Nastaveni.class);
            }
        } catch (IOException | JsonParseException e) {
            throw new DataException(soubor, "soubor nejde přečíst: " + e.getMessage());
        }
        if (n == null) {
            throw new DataException(soubor, "soubor je prázdný");
        }
        Validator.overNastaveni(n, soubor);
        return n;
    }
}
