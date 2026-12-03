package org.vse.hlubina.model;

import org.vse.hlubina.postavy.Kapitan;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public class HerniSvet {
    public enum VysledekPresunu { PRESUNUTO, NENI_SOUSED, ZABLOKOVANO }

    public static final String KONEC_KYSLIK = "dosel_kyslik";

    public HerniSvet(Collection<Lokalita> lokality, Collection<Predmet> predmety, Collection<Objekt> objekty,
                     Collection<Pruchod> pruchody, String startovniLokalita, int kyslik, int kapacitaInventare,
                     int cenaPresunu, int cenaPresunuSKapitanem) {
        // TODO
    }

    // lokace
    public Lokalita getAktualniLokalita() { return null; }
    public void presunHrace(String idLokality) { }
    public Lokalita getLokalita(String id) { return null; }
    public Optional<Pruchod> najdiPruchod(String odId, String kamId) { return Optional.empty(); }

    // pravidla pohybu (kap. 6.1)
    public VysledekPresunu presun(String kamId) { return VysledekPresunu.NENI_SOUSED; }
    public String hlaskaZablokovani(String kamId) { return null; }

    // inventář a předměty
    public Inventar getInventar() { return null; }
    public Predmet getPredmet(String id) { return null; }
    public List<Predmet> predmetyVLokalite(String idLokality) { return List.of(); }
    public void presunPredmet(String idPredmetu, String idLokality) { }
    public boolean vezmiPredmet(String idPredmetu) { return false; }
    public String hlaskaNelzePolozit(String idPredmetu) { return null; }
    public void odhalPredmet(String idPredmetu) { }
    public void spotrebujPredmet(String idPredmetu) { }
    public Objekt getObjekt(String id) { return null; }
    public List<Objekt> objektyVLokalite(String idLokality) { return List.of(); }
    public List<Predmet> prohledniObjekt(String idObjektu) { return List.of(); }
    public void prohledniPredmet(String idPredmetu) { }

    // příznaky světa
    public boolean mamePriznak(String priznak) { return false; }
    public void nastavPriznak(String priznak) { }

    // kyslík
    public int getKyslik() { return 0; }
    public void zmenKyslik(int delta) { }
    public boolean jeKyslikVycerpan() { return false; }

    // konec hry
    public boolean isKonec() { return false; }
    public void ukonciHru(String idKonce) { }
    public String getIdKonce() { return null; }

    // NPC
    public Kapitan getKapitan() { return null; }
    public void setKapitan(Kapitan kapitan) { }
    public boolean kapitanJdeSHracem() { return false; }
}
