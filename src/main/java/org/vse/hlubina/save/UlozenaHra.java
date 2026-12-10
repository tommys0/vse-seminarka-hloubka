package org.vse.hlubina.save;

import java.util.List;
import java.util.Map;

/**
 * Stav rozehrané hry (GDD kap. 8). Obsahuje jen to, co se během hraní změnilo, popisy, dialogy a propojení
 * lokalit se po načtení znovu vezmou z resources.
 * <p>
 * Stav questů se tu neukládá zvlášť: kroky se odškrtávají automaticky podle příznaků světa
 * (např. {@code jistic_zapnuty}, {@code kod_znam}, {@code ukol_kapitan_prijat}, {@code kapitan_osetreny}),
 * a ty jsou uložené v {@link #priznaky()}. Po načtení tedy stav questů vyplyne z příznaků sám.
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
        String kapitanLokalita,
        List<Integer> varovaniMarie) {   // limity kyslíku, při kterých už MARIE varovala (10, 5), může chybět
}
