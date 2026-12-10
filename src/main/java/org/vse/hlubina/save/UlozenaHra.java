package org.vse.hlubina.save;

import java.util.List;
import java.util.Map;

/**
 * Stav rozehrané hry (GDD kap. 8). Obsahuje jen to, co se během hraní změnilo, popisy, dialogy a propojení
 * lokalit se po načtení znovu vezmou z resources.
 * <p>
 * Zatím chybí stav questů a které varování MARIE už zazněla, doplní se, až budou hotové třídy
 * {@code QuestManager} a {@code Marie} (blok D).
 */
public record UlozenaHra(
        String lokalitaHrace,
        int kyslik,
        String kodKapsle,
        List<String> inventar,
        Map<String, String> umisteniMimoVychozi,   // předmět -> lokalita, jen když neleží na výchozím místě
        List<String> spotrebovane,
        List<String> odhalene,
        List<String> priznaky,
        String kapitanStav,
        String kapitanLokalita) {
}
