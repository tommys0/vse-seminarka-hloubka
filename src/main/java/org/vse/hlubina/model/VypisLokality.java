package org.vse.hlubina.model;

import java.util.List;

/** Textový výpis aktuální lokality podle GDD kap. 9 (po přesunu a po načtení hry). */
public final class VypisLokality {
    private VypisLokality() {
    }

    /** Název velkými písmeny, popis, viditelné předměty, východy a řádek s kyslíkem. */
    public static String popis(HerniSvet svet) {
        Lokalita lokalita = svet.getAktualniLokalita();
        StringBuilder sb = new StringBuilder();
        sb.append(lokalita.getNazev().toUpperCase()).append('\n');
        sb.append(lokalita.getPopis()).append('\n');
        List<Predmet> predmety = svet.predmetyVLokalite(lokalita.getId());
        if (!predmety.isEmpty()) {
            sb.append("Vidíš: ");
            sb.append(String.join(", ", predmety.stream().map(p -> p.getNazev() + " (" + p.getId() + ")").toList()));
            sb.append('\n');
        }
        List<Objekt> objekty = svet.objektyVLokalite(lokalita.getId());
        if (!objekty.isEmpty()) {
            sb.append("Můžeš prozkoumat: ");
            sb.append(String.join(", ", objekty.stream().map(o -> o.getNazev() + " (" + o.getId() + ")").toList()));
            sb.append('\n');
        }
        if (svet.getKapitan() != null && svet.getKapitan().jeVLokalite(lokalita.getId())) {
            sb.append("Je tu: ").append(svet.getKapitan().getJmeno()).append('\n');
        }
        sb.append("Východy: ").append(String.join(", ", lokalita.getSousede())).append('\n');
        sb.append("Kyslík: ").append(Math.max(0, svet.getKyslik()));
        return sb.toString();
    }
}
