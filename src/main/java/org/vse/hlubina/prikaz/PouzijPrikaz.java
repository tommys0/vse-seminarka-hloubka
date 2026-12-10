package org.vse.hlubina.prikaz;

import org.vse.hlubina.model.HerniSvet;
import org.vse.hlubina.model.Interakce;
import org.vse.hlubina.model.Objekt;
import org.vse.hlubina.model.Predmet;
import org.vse.hlubina.postavy.Kapitan;

import java.util.Optional;

/** pouzij &lt;předmět&gt; [cíl] nebo pouzij &lt;objekt&gt;. Platné kombinace jsou v interakce.json (GDD kap. 6.4). */
public class PouzijPrikaz implements Prikaz {
    private static final String NEMA_PREDMET = "Nic takového u sebe nemáš.";
    private static final String NENI_CIL = "Nic takového tu nevidíš.";
    private static final String BEZ_UCINKU = "To tady nemá žádný účinek.";

    private final HerniSvet svet;

    public PouzijPrikaz(HerniSvet svet) {
        this.svet = svet;
    }

    @Override
    public String getNazev() {
        return "pouzij";
    }

    @Override
    public String proved(String[] parametry) {
        if (parametry == null || parametry.length == 0) {
            return "Co chceš použít?";
        }
        String predmetId = null;
        String cilId = null;

        if (parametry.length == 1) {
            // buď předmět z inventáře (svíčka), nebo objekt v lokalitě (jistič)
            String hledany = Hledani.normalizuj(parametry[0]);
            Predmet predmet = najdiVInventari(hledany);
            if (predmet != null) {
                predmetId = predmet.getId();
            } else {
                cilId = najdiCil(hledany);
                if (cilId == null) {
                    return NEMA_PREDMET;
                }
            }
        } else {
            Predmet predmet = najdiVInventari(Hledani.normalizuj(parametry[0]));
            if (predmet == null) {
                return NEMA_PREDMET;
            }
            predmetId = predmet.getId();
            cilId = najdiCil(Hledani.spoj(java.util.Arrays.copyOfRange(parametry, 1, parametry.length)));
            if (cilId == null) {
                return NENI_CIL;
            }
        }

        Optional<Interakce> nalezena = svet.najdiInterakci(predmetId, cilId);
        if (nalezena.isEmpty()) {
            return BEZ_UCINKU;
        }
        Interakce i = nalezena.get();
        if (i.getLokalita() != null && !i.getLokalita().equals(svet.getAktualniLokalita().getId())) {
            return BEZ_UCINKU;
        }
        if (i.getJizProvedenoPriznak() != null && svet.mamePriznak(i.getJizProvedenoPriznak())) {
            return svet.dosadKod(i.getTextJizProvedeno());
        }

        i.getNastavPriznaky().forEach(svet::nastavPriznak);
        if (i.isOsetriKapitana() && svet.getKapitan() != null) {
            svet.getKapitan().osetri();
        }
        if (i.getZmenaKysliku() != 0) {
            svet.zmenKyslik(i.getZmenaKysliku());
        }
        if (i.isSpotrebujePredmet() && predmetId != null) {
            svet.spotrebujPredmet(predmetId);
        }
        return svet.dosadKod(i.getTextUspech());
    }

    private Predmet najdiVInventari(String hledany) {
        return svet.getInventar().getPredmety().stream()
                .filter(p -> Hledani.shoda(p.getId(), p.getNazev(), hledany))
                .findFirst().orElse(null);
    }

    /** Id objektu nebo postavy (kapitán), která je v aktuální lokalitě, jinak null. */
    private String najdiCil(String hledany) {
        String lokalita = svet.getAktualniLokalita().getId();
        for (Objekt o : svet.objektyVLokalite(lokalita)) {
            if (Hledani.shoda(o.getId(), o.getNazev(), hledany)) {
                return o.getId();
            }
        }
        Kapitan kapitan = svet.getKapitan();
        if (kapitan != null && kapitan.jeVLokalite(lokalita)
                && Hledani.shoda(kapitan.getId(), kapitan.getJmeno(), hledany)) {
            return kapitan.getId();
        }
        return null;
    }
}
