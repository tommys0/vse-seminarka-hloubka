package org.vse.hlubina.data;

import org.vse.hlubina.model.Interakce;
import org.vse.hlubina.model.Lokalita;
import org.vse.hlubina.model.Objekt;
import org.vse.hlubina.model.Podminka;
import org.vse.hlubina.model.Predmet;
import org.vse.hlubina.model.Pruchod;
import org.vse.hlubina.postavy.Npc;

import java.util.Collection;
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

    static void overObjekty(List<Objekt> objekty, List<Lokalita> lokality, List<Predmet> predmety, String soubor) {
        Set<String> lokalitaIds = idLokalit(lokality);
        Set<String> ids = new HashSet<>();
        for (Objekt o : objekty) {
            if (o.getId() == null || o.getId().isBlank()) {
                throw new DataException(soubor, "chybí id objektu");
            }
            if (!ids.add(o.getId())) {
                throw new DataException(soubor, o.getId(), "duplicitní id");
            }
            if (o.getIdLokality() == null || !lokalitaIds.contains(o.getIdLokality())) {
                throw new DataException(soubor, o.getId(), "lokalita '" + o.getIdLokality() + "' neexistuje");
            }
            if (o.getNazev() == null || o.getNazev().isBlank() || o.getPopis() == null || o.getPopis().isBlank()) {
                throw new DataException(soubor, o.getId(), "chybí název nebo popis");
            }
        }
        // skrytý předmět musí odkazovat na existující objekt, který ho odhalí
        for (Predmet p : predmety) {
            if (p.isSkryty() && !ids.contains(p.getOdhaluje())) {
                throw new DataException("predmety.json", p.getId(), "objekt '" + p.getOdhaluje() + "' neexistuje");
            }
        }
    }

    static void overInterakce(List<Interakce> interakce, List<Lokalita> lokality, List<Predmet> predmety,
                              List<Objekt> objekty, Set<String> idNpc, String soubor) {
        Set<String> lokalitaIds = idLokalit(lokality);
        Set<String> predmetIds = new HashSet<>();
        predmety.forEach(p -> predmetIds.add(p.getId()));
        Set<String> cileIds = new HashSet<>(idNpc);
        objekty.forEach(o -> cileIds.add(o.getId()));
        for (Interakce i : interakce) {
            String zaznam = i.getPredmet() + " + " + i.getCil();
            if (i.getPredmet() == null && i.getCil() == null) {
                throw new DataException(soubor, zaznam, "musí mít předmět nebo cíl");
            }
            if (i.getPredmet() != null && !predmetIds.contains(i.getPredmet())) {
                throw new DataException(soubor, zaznam, "předmět '" + i.getPredmet() + "' neexistuje");
            }
            if (i.getCil() != null && !cileIds.contains(i.getCil())) {
                throw new DataException(soubor, zaznam, "cíl '" + i.getCil() + "' neexistuje");
            }
            if (i.getLokalita() != null && !lokalitaIds.contains(i.getLokalita())) {
                throw new DataException(soubor, zaznam, "lokalita '" + i.getLokalita() + "' neexistuje");
            }
            if (i.getTextUspech() == null || i.getTextUspech().isBlank()) {
                throw new DataException(soubor, zaznam, "chybí text úspěchu");
            }
            if (i.getJizProvedenoPriznak() != null
                    && (i.getTextJizProvedeno() == null || i.getTextJizProvedeno().isBlank())) {
                throw new DataException(soubor, zaznam, "chybí text 'už provedeno'");
            }
        }
    }

    static void overStartovniLokalitu(Nastaveni n, List<Lokalita> lokality, String soubor) {
        if (!idLokalit(lokality).contains(n.startovniLokalita())) {
            throw new DataException(soubor, "startovniLokalita", "lokalita '" + n.startovniLokalita() + "' neexistuje");
        }
    }

    /** Každá postava s pevnou lokalitou musí stát v existující lokalitě (MARIE je všude, lokalitu nemá). */
    static void overNpc(Collection<Npc> npc, List<Lokalita> lokality, String soubor) {
        Set<String> lokalitaIds = idLokalit(lokality);
        for (Npc n : npc) {
            if (!n.isVsudeDostupne() && !lokalitaIds.contains(n.getIdLokality())) {
                throw new DataException(soubor, n.getId(), "lokalita '" + n.getIdLokality() + "' neexistuje");
            }
        }
    }
}
