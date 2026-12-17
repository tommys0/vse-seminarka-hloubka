package org.vse.hlubina.postavy;

import org.vse.hlubina.model.HerniSvet;
import org.vse.hlubina.prikaz.Prikaz;

import java.util.Locale;
import java.util.Map;

/**
 * Příkaz mluv: zahájí rozhovor s NPC v aktuální lokalitě, MARIE funguje všude.
 * @author Jiří Jež
 */
public class MluvPrikaz implements Prikaz {
    private final HerniSvet svet;
    private final Map<String, Npc> npcMapa;
    private final Dialog dialog;
    private final Marie marie;

    public MluvPrikaz(HerniSvet svet, Map<String, Npc> npcMapa, Dialog dialog, Marie marie) {
        this.svet = svet;
        this.npcMapa = npcMapa;
        this.dialog = dialog;
        this.marie = marie;
    }

    @Override
    public String getNazev() {
        return "mluv";
    }

    /** Zpracuje příkaz mluv podle zadaného ID postavy. */
    @Override
    public String proved(String[] parametry) {
        if (parametry == null || parametry.length == 0 || parametry[0] == null || parametry[0].isBlank()) {
            return "S kým chceš mluvit?";
        }

        String id = parametry[0].trim().toLowerCase(Locale.ROOT);
        if ("marie".equals(id)) {
            return marie.nahoda();
        }

        Npc npc = npcMapa != null ? npcMapa.get(id) : null;
        if (npc == null && "kapitan".equals(id)) {
            npc = svet.getKapitan();
        }

        if (npc == null || svet.getAktualniLokalita() == null
                || !npc.jeVLokalite(svet.getAktualniLokalita().getId())) {
            return "Nikdo takový tu není.";
        }
        return dialog.zahaj(npc);
    }
}
