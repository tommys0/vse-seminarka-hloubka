package org.vse.hlubina.postavy;

import org.vse.hlubina.data.DataException;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Společná třída pro herní postavy (NPC) a jejich načítání z npc.json.
 * @author Jiří Jež
 */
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

    /** Vrací true, pokud je postava v dané lokalitě (nebo je dostupná všude, např. MARIE). */
    public boolean jeVLokalite(String lokalitaId) {
        return vsudeDostupne || Objects.equals(idLokality, lokalitaId);
    }

    protected void setIdLokality(String idLokality) {
        this.idLokality = idLokality;
    }

    protected void setAktualniStav(String aktualniStav) {
        this.aktualniStav = aktualniStav;
    }

    /** Načte všechny postavy z npc.json (pro kapitána vytvoří instanci třídy Kapitan). */
    public static Map<String, Npc> nactiNpc() {
        return nactiNpc(SOUBOR_NPC);
    }

    static Map<String, Npc> nactiNpc(String soubor) {
        NpcData[] data = JsonNacitac.nacti(soubor, NpcData[].class);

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
