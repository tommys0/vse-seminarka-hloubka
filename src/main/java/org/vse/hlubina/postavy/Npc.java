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
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class Npc {
    private static final String SOUBOR_NPC = "npc.json";

    private String id;
    private String jmeno;
    private String popis;
    private String idLokality;
    private List<String> stavy = List.of();
    private String aktualniStav;
    private boolean vsudeDostupne;

    protected Npc() {
    }

    public Npc(String id, String jmeno, String popis, String idLokality) {
        this(id, jmeno, popis, idLokality, List.of(), null, false);
    }

    public Npc(String id, String jmeno, String popis, String idLokality,
               List<String> stavy, String vychoziStav, boolean vsudeDostupne) {
        this.id = id;
        this.jmeno = jmeno;
        this.popis = popis;
        this.idLokality = idLokality;
        this.stavy = stavy != null ? List.copyOf(stavy) : List.of();
        this.aktualniStav = vychoziStav;
        this.vsudeDostupne = vsudeDostupne;
    }

    public String getId() {
        return id;
    }

    public String getJmeno() {
        return jmeno;
    }

    public String getPopis() {
        return popis;
    }

    public String getIdLokality() {
        return idLokality;
    }

    public List<String> getStavy() {
        return stavy;
    }

    public String getAktualniStav() {
        return aktualniStav;
    }

    public boolean isVsudeDostupne() {
        return vsudeDostupne;
    }

    public boolean jeVLokalite(String lokalitaId) {
        return vsudeDostupne || Objects.equals(idLokality, lokalitaId);
    }

    protected void setIdLokality(String idLokality) {
        this.idLokality = idLokality;
    }

    protected void setAktualniStav(String aktualniStav) {
        this.aktualniStav = aktualniStav;
    }

    public static Map<String, Npc> nactiNpc() {
        return nactiNpc(SOUBOR_NPC);
    }

    static Map<String, Npc> nactiNpc(String soubor) {
        NpcData[] data;
        try (InputStream in = Npc.class.getResourceAsStream("/" + soubor)) {
            if (in == null) {
                throw new DataException(soubor, "soubor nebyl nalezen v resources");
            }
            try (Reader reader = new InputStreamReader(in, StandardCharsets.UTF_8)) {
                data = new Gson().fromJson(reader, NpcData[].class);
            }
        } catch (IOException | JsonParseException e) {
            throw new DataException(soubor, "soubor nejde přečíst: " + e.getMessage());
        }

        if (data == null || data.length == 0) {
            throw new DataException(soubor, "soubor neobsahuje žádné NPC");
        }

        Map<String, Npc> vysledek = new LinkedHashMap<>();
        for (NpcData d : data) {
            if (d.id() == null || d.id().isBlank()) {
                throw new DataException(soubor, "chybí id u záznamu NPC");
            }
            if (d.jmeno() == null || d.jmeno().isBlank()) {
                throw new DataException(soubor, d.id(), "chybí jméno NPC");
            }

            Npc npc;
            if ("kapitan".equals(d.id())) {
                Kapitan.Stav vychoziStav = Kapitan.Stav.ZRANENY;
                if (d.vychoziStav() != null) {
                    try {
                        vychoziStav = Kapitan.Stav.valueOf(d.vychoziStav());
                    } catch (IllegalArgumentException e) {
                        throw new DataException(soubor, d.id(), "neplatný stav kapitána: " + d.vychoziStav());
                    }
                }
                npc = new Kapitan(d.id(), d.jmeno(), d.popis(), d.vychoziLokalita(), vychoziStav);
            } else {
                npc = new Npc(d.id(), d.jmeno(), d.popis(), d.vychoziLokalita(),
                        d.stavy(), d.vychoziStav(), d.vsudeDostupne());
            }
            vysledek.put(npc.getId(), npc);
        }
        return vysledek;
    }

    private record NpcData(
            String id,
            String jmeno,
            String popis,
            String vychoziLokalita,
            List<String> stavy,
            String vychoziStav,
            boolean vsudeDostupne
    ) {
    }
}
