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
import java.util.List;
import java.util.Objects;
import java.util.function.Supplier;

public class Dialog {
    private static final String SOUBOR_DIALOGY = "dialogy.json";

    private final HerniSvet svet;
    private final Supplier<String> kodSupplier;
    private final List<DialogData> dialogy;

    private Npc aktivniNpc;
    private DialogData aktivniDialog;
    private List<Volba> aktualniVolby = List.of();
    private boolean aktivni;

    public Dialog(HerniSvet svet) {
        this(svet, () -> "{kod}", SOUBOR_DIALOGY);
    }

    public Dialog(HerniSvet svet, Supplier<String> kodSupplier) {
        this(svet, kodSupplier, SOUBOR_DIALOGY);
    }

    private Dialog(HerniSvet svet, Supplier<String> kodSupplier, String soubor) {
        this.svet = svet;
        this.kodSupplier = kodSupplier;
        this.dialogy = nactiData(soubor);
    }

    static Dialog nacti(HerniSvet svet, Supplier<String> kodSupplier, String soubor) {
        return new Dialog(svet, kodSupplier, soubor);
    }

    private static List<DialogData> nactiData(String soubor) {
        DialogData[] data;
        try (InputStream in = Dialog.class.getResourceAsStream("/" + soubor)) {
            if (in == null) {
                throw new DataException(soubor, "soubor nebyl nalezen v resources");
            }
            try (Reader reader = new InputStreamReader(in, StandardCharsets.UTF_8)) {
                data = new Gson().fromJson(reader, DialogData[].class);
            }
        } catch (IOException | JsonParseException e) {
            throw new DataException(soubor, "soubor nejde přečíst: " + e.getMessage());
        }

        if (data == null || data.length == 0) {
            throw new DataException(soubor, "soubor neobsahuje žádné dialogy");
        }
        return List.of(data);
    }

    public String zahaj(Npc npc) {
        if (npc == null) {
            return "Nikdo takový tu není.";
        }
        String stav = (npc instanceof Kapitan k) ? k.getStav().name() : npc.getAktualniStav();
        DialogData nalezeny = dialogy.stream()
                .filter(d -> Objects.equals(d.npcId(), npc.getId()) && Objects.equals(d.stav(), stav))
                .findFirst()
                .orElse(null);
        if (nalezeny == null) {
            return npc.getJmeno() + " teď nemá co říct.";
        }

        if (nalezeny.priznakPriZahajeni() != null && !nalezeny.priznakPriZahajeni().isBlank()) {
            svet.nastavPriznak(nalezeny.priznakPriZahajeni());
        }

        this.aktivniNpc = npc;
        this.aktivniDialog = nalezeny;
        this.aktualniVolby = vyfiltrujVolby(nalezeny.volby());
        this.aktivni = true;

        return dosadKod(nalezeny.uvodniReplika()) + "\n" + formatujVolby(aktualniVolby);
    }

    public String odpovez(int volba) {
        if (!aktivni) {
            return "Teď s nikým nemluvíš.";
        }
        if (volba < 1 || volba > aktualniVolby.size()) {
            return "Vyber jednu z nabízených možností (1–" + aktualniVolby.size() + ").";
        }

        Volba vybrana = aktualniVolby.get(volba - 1);
        aplikujDusledek(vybrana);
        String odpoved = dosadKod(vybrana.odpoved());

        if (vybrana.ukonciDialog()) {
            ukonci();
            return odpoved;
        }

        aktualniVolby = vyfiltrujVolby(aktivniDialog.volby());
        if (aktualniVolby.isEmpty()) {
            ukonci();
            return odpoved;
        }
        return odpoved + "\n" + formatujVolby(aktualniVolby);
    }

    public String zpracujVstup(String vstup) {
        if (!aktivni) {
            return "Teď s nikým nemluvíš.";
        }
        if (vstup != null) {
            try {
                int cislo = Integer.parseInt(vstup.trim());
                return odpovez(cislo);
            } catch (NumberFormatException ignored) {
                // neplatny vstup nize vrati napovedu s rozsahem
            }
        }
        return "Vyber jednu z nabízených možností (1–" + aktualniVolby.size() + ").";
    }

    public boolean jeAktivni() {
        return aktivni;
    }

    public int getPocetVoleb() {
        return aktualniVolby.size();
    }

    private void aplikujDusledek(Volba volba) {
        if (volba.nastavPriznak() != null && !volba.nastavPriznak().isBlank()) {
            svet.nastavPriznak(volba.nastavPriznak());
        }
        if (volba.novyStavKapitana() != null && aktivniNpc instanceof Kapitan k) {
            switch (volba.novyStavKapitana()) {
                case "JDE_S_HRACEM" -> k.pripojSeKHraci();
                case "OSETRENY" -> {
                    String lokalita = svet.getAktualniLokalita() != null
                            ? svet.getAktualniLokalita().getId()
                            : k.getIdLokality();
                    k.pockejTady(lokalita);
                }
                default -> { }
            }
        }
    }

    private List<Volba> vyfiltrujVolby(List<Volba> volby) {
        if (volby == null) {
            return List.of();
        }
        return volby.stream()
                .filter(v -> v.skryjPriPriznaku() == null || !svet.mamePriznak(v.skryjPriPriznaku()))
                .toList();
    }

    private String formatujVolby(List<Volba> volby) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < volby.size(); i++) {
            if (i > 0) {
                sb.append('\n');
            }
            sb.append(i + 1).append(") ").append(volby.get(i).text());
        }
        return sb.toString();
    }

    private String dosadKod(String text) {
        if (text == null) {
            return "";
        }
        String kod = kodSupplier != null ? kodSupplier.get() : "{kod}";
        return text.replace("{kod}", kod != null ? kod : "{kod}");
    }

    private void ukonci() {
        this.aktivni = false;
        this.aktivniNpc = null;
        this.aktivniDialog = null;
        this.aktualniVolby = List.of();
    }

    private record DialogData(
            String npcId,
            String stav,
            String uvodniReplika,
            String priznakPriZahajeni,
            List<Volba> volby
    ) {
    }

    private record Volba(
            String text,
            String odpoved,
            String skryjPriPriznaku,
            String nastavPriznak,
            String novyStavKapitana,
            boolean ukonciDialog
    ) {
    }
}
