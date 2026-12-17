package org.vse.hlubina.postavy;

import org.vse.hlubina.data.DataException;
import org.vse.hlubina.model.HerniSvet;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Správa questů načtených z questy.json a jejich výpis pro příkaz ukoly.
 * @author Jiří Jež
 */
public class QuestManager {
    private static final String SOUBOR_QUESTY = "questy.json";

    private final HerniSvet svet;
    private final List<Quest> questy;

    public QuestManager(HerniSvet svet) {
        this(svet, nactiQuesty(SOUBOR_QUESTY));
    }

    private QuestManager(HerniSvet svet, List<Quest> questy) {
        this.svet = svet;
        this.questy = questy;
        vyhodnot();
    }

    static QuestManager nacti(HerniSvet svet, String soubor) {
        return new QuestManager(svet, nactiQuesty(soubor));
    }

    private static List<Quest> nactiQuesty(String soubor) {
        QuestData[] data = JsonNacitac.nacti(soubor, QuestData[].class);
        if (data == null || data.length == 0) {
            throw new DataException(soubor, "soubor neobsahuje žádné questy");
        }

        return List.of(data).stream()
                .map(q -> prevedQuest(q, soubor))
                .toList();
    }

    private static Quest prevedQuest(QuestData q, String soubor) {
        if (q.id() == null || q.id().isBlank()) {
            throw new DataException(soubor, "chybí id u questu");
        }
        if (q.nazev() == null || q.nazev().isBlank()) {
            throw new DataException(soubor, q.id(), "chybí název questu");
        }
        if (q.kroky() == null || q.kroky().isEmpty()) {
            throw new DataException(soubor, q.id(), "quest musí mít aspoň jeden krok");
        }

        List<Quest.Krok> kroky = q.kroky().stream()
                .map(k -> new Quest.Krok(
                        k.id(),
                        k.text(),
                        k.splnenoPriznaky(),
                        k.splnenoKoncemHry(),
                        k.splnenoOsetrenimKapitana()))
                .toList();
        return new Quest(q.id(), q.nazev(), q.zadani(), q.odmena(), q.hlavni(), q.spousteciPriznak(), kroky);
    }

    /** Přepočítá stav všech questů podle aktuálního stavu světa. */
    public void vyhodnot() {
        questy.forEach(q -> q.vyhodnot(svet));
    }

    /** Vrátí textový přehled aktivních a splněných questů s odškrtnutými kroky. */
    public String vypisUkolu() {
        vyhodnot();
        return questy.stream()
                .filter(Quest::isAktivni)
                .map(this::formatujQuest)
                .collect(Collectors.joining("\n\n"));
    }

    public List<Quest> getQuesty() {
        return Collections.unmodifiableList(questy);
    }

    public Optional<Quest> getQuest(String id) {
        return questy.stream()
                .filter(q -> q.getId().equals(id))
                .findFirst();
    }

    private String formatujQuest(Quest q) {
        StringBuilder sb = new StringBuilder();
        sb.append(q.getNazev())
                .append(" (")
                .append(q.isHlavni() ? "hlavní úkol" : "vedlejší úkol")
                .append(q.isSplneny() ? ", splněno" : "")
                .append(")");
        for (Quest.Krok krok : q.getKroky()) {
            sb.append('\n')
                    .append(krok.isSplneno() ? "  [x] " : "  [ ] ")
                    .append(krok.getText());
        }
        return sb.toString();
    }

    private record QuestData(
            String id,
            String nazev,
            String zadani,
            String odmena,
            boolean hlavni,
            String spousteciPriznak,
            List<KrokData> kroky
    ) {
    }

    private record KrokData(
            String id,
            String text,
            List<String> splnenoPriznaky,
            boolean splnenoKoncemHry,
            boolean splnenoOsetrenimKapitana
    ) {
    }
}
