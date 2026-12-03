package org.vse.hlubina.data;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import org.vse.hlubina.model.HerniSvet;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.Random;

/** Načte všechna herní data z resources. */
public class Nacitac {
    static final String SOUBOR_NASTAVENI = "nastaveni.json";

    private static final Random NAHODA = new SecureRandom();

    private final Gson gson = new Gson();
    private Nastaveni nastaveni;

    /** Sestaví celý svět ze všech datových souborů. Při chybě dat vyhodí výjimku s názvem souboru a záznamu. */
    public HerniSvet nactiSvet() {
        throw new UnsupportedOperationException("TODO (A): nactiSvet");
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
