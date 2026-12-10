package org.vse.hlubina.data;

import org.vse.hlubina.model.Lokalita;
import org.vse.hlubina.model.Podminka;
import org.vse.hlubina.model.Predmet;
import org.vse.hlubina.model.Pruchod;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Kontrola odkazů mezi daty (neexistující ID, chybějící soubor). Když něco nesedí, hra se nespustí. */
public class Validator {

    static void overNastaveni(Nastaveni n, String soubor) {
        zaporne(n.pocatecniKyslik(), "pocatecniKyslik", soubor, false);
        zaporne(n.cenaPresunu(), "cenaPresunu", soubor, true);
        zaporne(n.cenaPresunuSKapitanem(), "cenaPresunuSKapitanem", soubor, true);
        zaporne(n.trestZaSpatnyKod(), "trestZaSpatnyKod", soubor, true);
        zaporne(n.bonusSvicky(), "bonusSvicky", soubor, true);
        zaporne(n.kapacitaInventare(), "kapacitaInventare", soubor, false);
        zaporne(n.delkaKodu(), "delkaKodu", soubor, false);
        if (n.startovniLokalita() == null || n.startovniLokalita().isBlank()) {
            throw new DataException(soubor, "startovniLokalita", "chybí startovní lokalita");
        }
        if (n.uvodniText() == null || n.uvodniText().isBlank()) {
            throw new DataException(soubor, "uvodniText", "chybí úvodní text");
        }
    }

    private static void zaporne(int hodnota, String pole, String soubor, boolean povolNulu) {
        if (hodnota < 0 || (hodnota == 0 && !povolNulu)) {
            throw new DataException(soubor, pole, "neplatná hodnota " + hodnota);
        }
    }

    static void overLokality(List<Lokalita> lokality, String soubor) {
        Set<String> ids = new HashSet<>();
        for (Lokalita l : lokality) {
            if (l.getId() == null || l.getId().isBlank()) {
                throw new DataException(soubor, "chybí id lokality");
            }
            if (!ids.add(l.getId())) {
                throw new DataException(soubor, l.getId(), "duplicitní id");
            }
            if (l.getNazev() == null || l.getNazev().isBlank() || l.getPopis() == null || l.getPopis().isBlank()) {
                throw new DataException(soubor, l.getId(), "chybí název nebo popis");
            }
        }
        for (Lokalita l : lokality) {
            for (String soused : l.getSousede()) {
                if (!ids.contains(soused)) {
                    throw new DataException(soubor, l.getId(), "soused '" + soused + "' neexistuje");
                }
            }
        }
    }

    static void overPredmety(List<Predmet> predmety, List<Lokalita> lokality, String soubor) {
        Set<String> lokalitaIds = idLokalit(lokality);
        Set<String> ids = new HashSet<>();
        for (Predmet p : predmety) {
            if (p.getId() == null || p.getId().isBlank()) {
                throw new DataException(soubor, "chybí id předmětu");
            }
            if (!ids.add(p.getId())) {
                throw new DataException(soubor, p.getId(), "duplicitní id");
            }
            if (p.getVychoziLokalita() == null || !lokalitaIds.contains(p.getVychoziLokalita())) {
                throw new DataException(soubor, p.getId(), "výchozí lokalita '" + p.getVychoziLokalita() + "' neexistuje");
            }
            if (p.getNelzePolozitV() != null && !lokalitaIds.contains(p.getNelzePolozitV())) {
                throw new DataException(soubor, p.getId(), "lokalita '" + p.getNelzePolozitV() + "' neexistuje");
            }
            if (p.isSkryty() && (p.getOdhaluje() == null || p.getOdhaluje().isBlank())) {
                throw new DataException(soubor, p.getId(), "skrytý předmět musí mít uvedeno, který objekt ho odhalí");
            }
        }
    }

    static void overPruchody(List<Pruchod> pruchody, List<Lokalita> lokality, List<Predmet> predmety, String soubor) {
        Set<String> lokalitaIds = idLokalit(lokality);
        Set<String> predmetIds = new HashSet<>();
        predmety.forEach(p -> predmetIds.add(p.getId()));
        for (Pruchod p : pruchody) {
            String zaznam = p.getOdkud() + " -> " + p.getKam();
            if (!lokalitaIds.contains(p.getOdkud()) || !lokalitaIds.contains(p.getKam())) {
                throw new DataException(soubor, zaznam, "lokalita neexistuje");
            }
            for (Podminka podminka : p.getPodminky()) {
                if (podminka.getTyp() == null) {
                    throw new DataException(soubor, zaznam, "chybí typ podmínky");
                }
                if (podminka.getHlaska() == null || podminka.getHlaska().isBlank()) {
                    throw new DataException(soubor, zaznam, "chybí hláška podmínky");
                }
                if (podminka.getTyp() != Podminka.Typ.KAPITAN_NEJDE
                        && (podminka.getHodnota() == null || podminka.getHodnota().isBlank())) {
                    throw new DataException(soubor, zaznam, "podmínka " + podminka.getTyp() + " potřebuje hodnotu");
                }
                if (podminka.getTyp() == Podminka.Typ.PREDMET && !predmetIds.contains(podminka.getHodnota())) {
                    throw new DataException(soubor, zaznam, "předmět '" + podminka.getHodnota() + "' neexistuje");
                }
            }
        }
    }

    private static Set<String> idLokalit(List<Lokalita> lokality) {
        Set<String> ids = new HashSet<>();
        lokality.forEach(l -> ids.add(l.getId()));
        return ids;
    }
}
