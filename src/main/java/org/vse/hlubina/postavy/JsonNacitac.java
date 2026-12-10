package org.vse.hlubina.postavy;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import org.vse.hlubina.data.DataException;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;

final class JsonNacitac {
    private static final Gson GSON = new Gson();

    private JsonNacitac() {
    }

    static <T> T nacti(String soubor, Class<T> typ) {
        try (InputStream in = JsonNacitac.class.getResourceAsStream("/" + soubor)) {
            if (in == null) {
                throw new DataException(soubor, "soubor nebyl nalezen v resources");
            }
            try (Reader reader = new InputStreamReader(in, StandardCharsets.UTF_8)) {
                return GSON.fromJson(reader, typ);
            }
        } catch (IOException | JsonParseException e) {
            throw new DataException(soubor, "soubor nejde přečíst: " + e.getMessage());
        }
    }
}
