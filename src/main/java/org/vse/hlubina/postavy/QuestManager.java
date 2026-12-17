package org.vse.hlubina.postavy;

import org.vse.hlubina.data.DataException;
import org.vse.hlubina.model.HerniSvet;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Výpis úkolů a hlášení splněných úkolů (GDD kap. 6.7). Úkoly jsou v questy.json a závisí na příznacích světa. */
public class QuestManager {
    private static final String SOUBOR_QUESTY = "questy.json";

    private final HerniSvet svet;
    private final List<Quest> questy;
    private final Set<String> ohlasene = new HashSet<>();   // id úkolů, o jejichž splnění už hráč ví

    public QuestManager(HerniSvet svet) {
        this(svet, SOUBOR_QUESTY);
    }

    QuestManager(HerniSvet svet, String soubor) {
        this.svet = svet;
        Quest[] data = JsonNacitac.nacti(soubor, Quest[].class);
        if (data == null || data.length == 0) {
            throw new DataException(soubor, "soubor neobsahuje žádné úkoly");
        }
        for (Quest q : data) {
            if (q.id() == null || q.nazev() == null || q.kroky() == null || q.kroky().isEmpty()) {
                throw new DataException(soubor, String.valueOf(q.id()), "úkol musí mít id, název a aspoň jeden krok");
            }
        }
        this.questy = List.of(data);
        synchronizuj();
    }

    /** Text pro příkaz ukoly: viditelné úkoly s odškrtnutými kroky. */
    public String vypisUkolu() {
        StringBuilder sb = new StringBuilder();
        for (Quest q : questy) {
            if (!q.jeViditelny(svet)) {
                continue;
            }
            if (sb.length() > 0) {
                sb.append("\n\n");
            }
            sb.append(q.nazev()).append(" (").append(q.typ()).append(")");
            for (Quest.Krok krok : q.kroky()) {
                sb.append("\n").append(krok.jeSplnen(svet) ? "  [x] " : "  [ ] ").append(krok.text());
            }
        }
        return sb.toString();
    }

    /** Volá se po každém příkazu. Vrací hlášku o úkolech, které se právě splnily (jinak prázdný text). */
    public String vyhodnot() {
        StringBuilder sb = new StringBuilder();
        for (Quest q : questy) {
            if (q.jeViditelny(svet) && q.jeSplnen(svet) && ohlasene.add(q.id())) {
                if (sb.length() > 0) {
                    sb.append("\n");
                }
                sb.append("Úkol splněn: ").append(q.nazev());
            }
        }
        return sb.toString();
    }

    /** Po načtení hry: úkoly splněné v uložené hře se znovu neoznamují. */
    public void synchronizuj() {
        ohlasene.clear();
        for (Quest q : questy) {
            if (q.jeViditelny(svet) && q.jeSplnen(svet)) {
                ohlasene.add(q.id());
            }
        }
    }
}
