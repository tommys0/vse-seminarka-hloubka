package org.vse.hlubina.postavy;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import org.vse.hlubina.data.DataException;
import org.vse.hlubina.model.HerniSvet;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

public class Marie extends Npc {
    private static final String SOUBOR_MARIE = "marie.json";

    private final HerniSvet svet;
    private final String uvodniHlaska;
    private final String vychoziNapoveda;
    private final List<Napoveda> napovedy;
    private final List<Varovani> varovani;
    private final Set<Integer> zobrazenaVarovani = new HashSet<>();

    public Marie(HerniSvet svet) {
        this(svet, nactiData(SOUBOR_MARIE));
    }

    private Marie(HerniSvet svet, MarieData data) {
        super("marie", "MARIE",
                "Palubní počítač ponorky Kosatka. Mluví z reproduktorů po celé lodi.",
                null, List.of("AKTIVNI"), "AKTIVNI", true);
        this.svet = svet;
        this.uvodniHlaska = data.uvodniHlaska();
        this.vychoziNapoveda = data.vychoziNapoveda();
        this.napovedy = List.copyOf(data.napovedy());
        this.varovani = data.varovani().stream()
                .sorted(Comparator.comparingInt(Varovani::limitKysliku))
                .toList();
    }

    static Marie nacti(HerniSvet svet, String soubor) {
        return new Marie(svet, nactiData(soubor));
    }

    private static MarieData nactiData(String soubor) {
        MarieData data;
        try (InputStream in = Marie.class.getResourceAsStream("/" + soubor)) {
            if (in == null) {
                throw new DataException(soubor, "soubor nebyl nalezen v resources");
            }
            try (Reader reader = new InputStreamReader(in, StandardCharsets.UTF_8)) {
                data = new Gson().fromJson(reader, MarieData.class);
            }
        } catch (IOException | JsonParseException e) {
            throw new DataException(soubor, "soubor nejde přečíst: " + e.getMessage());
        }

        if (data == null || data.napovedy() == null || data.varovani() == null) {
            throw new DataException(soubor, "chybí nápovědy nebo varování");
        }
        return data;
    }

    public String getUvodniHlaska() {
        return uvodniHlaska;
    }

    public String nahoda() {
        return napovedy.stream()
                .filter(n -> !jeKrokSplnen(n))
                .map(Napoveda::text)
                .findFirst()
                .orElse(vychoziNapoveda);
    }

    private boolean jeKrokSplnen(Napoveda n) {
        boolean priznak = n.splnenoPriznaky() != null
                && n.splnenoPriznaky().stream().anyMatch(svet::mamePriznak);
        boolean predmet = n.splnenoPredmety() != null
                && n.splnenoPredmety().stream().anyMatch(id -> svet.getInventar().obsahuje(id));
        return priznak || predmet;
    }

    public Optional<String> zkontrolujVarovani(int kyslik) {
        List<Varovani> nova = varovani.stream()
                .filter(v -> kyslik <= v.limitKysliku() && !zobrazenaVarovani.contains(v.limitKysliku()))
                .toList();
        if (nova.isEmpty()) {
            return Optional.empty();
        }
        nova.forEach(v -> zobrazenaVarovani.add(v.limitKysliku()));
        // varovani jsou serazena od nejnizsiho limitu, vezme se nejnaléhavejsi
        return Optional.of(nova.getFirst().text());
    }

    public Set<Integer> getZobrazenaVarovani() {
        return Collections.unmodifiableSet(zobrazenaVarovani);
    }

    public void nastavZobrazenaVarovani(Collection<Integer> limity) {
        zobrazenaVarovani.clear();
        if (limity != null) {
            zobrazenaVarovani.addAll(limity);
        }
    }

    private record MarieData(
            String uvodniHlaska,
            String vychoziNapoveda,
            List<Napoveda> napovedy,
            List<Varovani> varovani
    ) {
    }

    private record Napoveda(
            String id,
            List<String> splnenoPriznaky,
            List<String> splnenoPredmety,
            String text
    ) {
    }

    private record Varovani(
            int limitKysliku,
            String text
    ) {
    }
}
