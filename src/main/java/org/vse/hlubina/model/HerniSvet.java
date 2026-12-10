package org.vse.hlubina.model;

import org.vse.hlubina.postavy.Kapitan;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/** Jediný zdroj pravdy o stavu hry. */
public class HerniSvet {
    public enum VysledekPresunu { PRESUNUTO, NENI_SOUSED, ZABLOKOVANO }

    public static final String KONEC_KYSLIK = "dosel_kyslik";

    private final Map<String, Lokalita> lokality = new LinkedHashMap<>();
    private final Map<String, Predmet> predmety = new LinkedHashMap<>();
    private final Map<String, Objekt> objekty = new LinkedHashMap<>();
    private final List<Pruchod> pruchody;
    private final Inventar inventar;
    private final int cenaPresunu;
    private final int cenaPresunuSKapitanem;

    // předmět -> lokalita, kde leží (předměty v inventáři a spotřebované tu nejsou)
    private final Map<String, String> umisteni = new HashMap<>();
    private final Set<String> odhalene = new HashSet<>();
    private final Set<String> spotrebovane = new HashSet<>();
    private final Set<String> priznaky = new HashSet<>();

    private String aktualniLokalita;
    private int kyslik;
    private String idKonce;
    private Kapitan kapitan;
    private String spravnyKod;
    private final List<Interakce> interakce = new ArrayList<>();

    public HerniSvet(Collection<Lokalita> lokality, Collection<Predmet> predmety, Collection<Objekt> objekty,
                     Collection<Pruchod> pruchody, String startovniLokalita, int kyslik, int kapacitaInventare,
                     int cenaPresunu, int cenaPresunuSKapitanem) {
        lokality.forEach(l -> this.lokality.put(l.getId(), l));
        predmety.forEach(p -> this.predmety.put(p.getId(), p));
        objekty.forEach(o -> this.objekty.put(o.getId(), o));
        this.pruchody = List.copyOf(pruchody);
        this.aktualniLokalita = startovniLokalita;
        this.kyslik = kyslik;
        this.inventar = new Inventar(kapacitaInventare);
        this.cenaPresunu = cenaPresunu;
        this.cenaPresunuSKapitanem = cenaPresunuSKapitanem;
        for (Predmet p : predmety) {
            if (p.getVychoziLokalita() != null) {
                umisteni.put(p.getId(), p.getVychoziLokalita());
            }
        }
    }

    // ---------- lokace ----------

    public Lokalita getAktualniLokalita() {
        return lokality.get(aktualniLokalita);
    }

    /** Jen změní polohu, nic neplatí a nic nekontroluje (např. pro load). */
    public void presunHrace(String idLokality) {
        aktualniLokalita = idLokality;
    }

    public Lokalita getLokalita(String id) {
        return lokality.get(id);
    }

    public Optional<Pruchod> najdiPruchod(String odId, String kamId) {
        return pruchody.stream()
                .filter(p -> p.getOdkud().equals(odId) && p.getKam().equals(kamId))
                .findFirst();
    }

    // ---------- pravidla pohybu (kap. 6.1, 6.5) ----------

    /**
     * Přesun hráče do sousední lokality. Zkontroluje souseda a průchod, zaplatí kyslík
     * (s kapitánem víc) a kapitána, který jde s hráčem, vezme s sebou.
     * Když kyslík klesne na 0, hra hned končí (i v kapsli).
     */
    public VysledekPresunu presun(String kamId) {
        if (kamId == null || !getAktualniLokalita().jeSoused(kamId)) {
            return VysledekPresunu.NENI_SOUSED;
        }
        if (hlaskaZablokovani(kamId) != null) {
            return VysledekPresunu.ZABLOKOVANO;
        }
        boolean sKapitanem = kapitanJdeSHracem();
        presunHrace(kamId);
        if (sKapitanem) {
            kapitan.presunNaLokalitu(kamId);
        }
        zmenKyslik(-(sKapitanem ? cenaPresunuSKapitanem : cenaPresunu));
        return VysledekPresunu.PRESUNUTO;
    }

    /** Hláška, proč z aktuální lokality nejde projít do kamId, nebo null. */
    public String hlaskaZablokovani(String kamId) {
        return najdiPruchod(aktualniLokalita, kamId)
                .map(p -> p.hlaskaZablokovani(this))
                .orElse(null);
    }

    // ---------- inventář a předměty ----------

    public Inventar getInventar() {
        return inventar;
    }

    public Predmet getPredmet(String id) {
        return predmety.get(id);
    }

    /** Jen viditelné předměty ležící v lokalitě (bez neodhalených skrytých). */
    public List<Predmet> predmetyVLokalite(String idLokality) {
        List<Predmet> vysledek = new ArrayList<>();
        for (Predmet p : predmety.values()) {
            if (idLokality.equals(umisteni.get(p.getId())) && (!p.isSkryty() || odhalene.contains(p.getId()))) {
                vysledek.add(p);
            }
        }
        return vysledek;
    }

    /** Položí předmět do lokality (když ho má hráč, vyndá ho z inventáře). */
    public void presunPredmet(String idPredmetu, String idLokality) {
        inventar.odeber(idPredmetu);
        umisteni.put(idPredmetu, idLokality);
    }

    /** Vezme předmět ze světa do inventáře. False, když je inventář plný. */
    public boolean vezmiPredmet(String idPredmetu) {
        Predmet p = predmety.get(idPredmetu);
        if (p == null || !inventar.pridej(p)) {
            return false;
        }
        umisteni.remove(idPredmetu);
        return true;
    }

    /** Proč předmět nejde položit v aktuální lokalitě (přístroj ve strojovně), jinak null. */
    public String hlaskaNelzePolozit(String idPredmetu) {
        Predmet p = predmety.get(idPredmetu);
        if (p != null && aktualniLokalita.equals(p.getNelzePolozitV())) {
            return p.getHlaskaNelzePolozit();
        }
        return null;
    }

    public void odhalPredmet(String idPredmetu) {
        odhalene.add(idPredmetu);
    }

    /** Předmět zmizí ze hry (svíčka, lékárnička). */
    public void spotrebujPredmet(String idPredmetu) {
        inventar.odeber(idPredmetu);
        umisteni.remove(idPredmetu);
        spotrebovane.add(idPredmetu);
    }

    public Objekt getObjekt(String id) {
        return objekty.get(id);
    }

    public List<Objekt> objektyVLokalite(String idLokality) {
        return objekty.values().stream().filter(o -> idLokality.equals(o.getIdLokality())).toList();
    }

    /** Prohlédnutí objektu: nastaví jeho příznak a odhalí v něm skryté předměty. Vrací nově odhalené. */
    public List<Predmet> prohledniObjekt(String idObjektu) {
        Objekt o = objekty.get(idObjektu);
        if (o == null) {
            return List.of();
        }
        if (o.getPriznakPoProhlednuti() != null) {
            nastavPriznak(o.getPriznakPoProhlednuti());
        }
        List<Predmet> nove = new ArrayList<>();
        for (Predmet p : predmety.values()) {
            if (p.isSkryty() && idObjektu.equals(p.getOdhaluje())
                    && !odhalene.contains(p.getId()) && !spotrebovane.contains(p.getId())) {
                odhalPredmet(p.getId());
                nove.add(p);
            }
        }
        return nove;
    }

    /** Prohlédnutí předmětu nastaví jeho příznak (zápisník -> videl_zapisnik). */
    public void prohledniPredmet(String idPredmetu) {
        Predmet p = predmety.get(idPredmetu);
        if (p != null && p.getPriznakPoProhlednuti() != null) {
            nastavPriznak(p.getPriznakPoProhlednuti());
        }
    }

    public boolean jeOdhaleny(String idPredmetu) {
        return odhalene.contains(idPredmetu);
    }

    public boolean jeSpotrebovany(String idPredmetu) {
        return spotrebovane.contains(idPredmetu);
    }

    // ---------- příznaky světa ----------

    public boolean mamePriznak(String priznak) {
        return priznaky.contains(priznak);
    }

    public void nastavPriznak(String priznak) {
        priznaky.add(priznak);
    }

    // ---------- kyslík ----------

    public int getKyslik() {
        return kyslik;
    }

    /** Kladné i záporné, bez horního limitu. Při <= 0 hra okamžitě končí. */
    public void zmenKyslik(int delta) {
        kyslik += delta;
        if (jeKyslikVycerpan() && !isKonec()) {
            ukonciHru(KONEC_KYSLIK);
        }
    }

    public boolean jeKyslikVycerpan() {
        return kyslik <= 0;
    }

    // ---------- konec hry ----------

    public boolean isKonec() {
        return idKonce != null;
    }

    public void ukonciHru(String idKonce) {
        this.idKonce = idKonce;
    }

    public String getIdKonce() {
        return idKonce;
    }

    // ---------- NPC ----------

    public Kapitan getKapitan() {
        return kapitan;
    }

    public void setKapitan(Kapitan kapitan) {
        this.kapitan = kapitan;
    }

    public boolean kapitanJdeSHracem() {
        return kapitan != null && kapitan.jdeSHracem();
    }

    // ---------- kód kapsle ----------

    /** Kód kapsle (6 číslic), náhodně vygenerovaný při startu nové hry. */
    public String getSpravnyKod() {
        return spravnyKod;
    }

    public void setSpravnyKod(String spravnyKod) {
        this.spravnyKod = spravnyKod;
    }

    /** Nahradí v textu {kod} aktuálním kódem (kapitán, zápisník). Bez nastaveného kódu text nemění. */
    public String dosadKod(String text) {
        if (text == null || spravnyKod == null) {
            return text;
        }
        return text.replace("{kod}", spravnyKod);
    }

    // ---------- interakce (pouzij) ----------

    public void setInterakce(Collection<Interakce> interakce) {
        this.interakce.clear();
        this.interakce.addAll(interakce);
    }

    public List<Interakce> getInterakce() {
        return Collections.unmodifiableList(interakce);
    }

    /** Najde platnou kombinaci pro pouzij (předmět i cíl můžou být null). */
    public Optional<Interakce> najdiInterakci(String idPredmetu, String idCile) {
        return interakce.stream().filter(i -> i.odpovida(idPredmetu, idCile)).findFirst();
    }

    // ---------- pro save (A) ----------

    /**
     * Přepíše celý stav hry stavem z uložené hry (nahraj). Vychází z výchozího rozmístění předmětů
     * a použije jen rozdíly, které jsou v save. Id musí zkontrolovat volající (SaveManager) předem,
     * aby se při chybném save hra nezměnila jen napůl.
     */
    public void obnovStav(String lokalita, int kyslik, String kod, Collection<String> idInventar,
                          Map<String, String> umisteniMimoVychozi, Collection<String> spotrebovane,
                          Collection<String> odhalene, Collection<String> priznaky) {
        this.aktualniLokalita = lokalita;
        this.kyslik = kyslik;
        this.spravnyKod = kod;
        this.idKonce = null;

        this.priznaky.clear();
        this.priznaky.addAll(priznaky);
        this.odhalene.clear();
        this.odhalene.addAll(odhalene);
        this.spotrebovane.clear();
        this.spotrebovane.addAll(spotrebovane);

        umisteni.clear();
        for (Predmet p : predmety.values()) {
            if (p.getVychoziLokalita() != null) {
                umisteni.put(p.getId(), p.getVychoziLokalita());
            }
        }
        umisteni.putAll(umisteniMimoVychozi);
        for (String id : spotrebovane) {
            umisteni.remove(id);
        }

        for (Predmet p : inventar.getPredmety()) {
            inventar.odeber(p.getId());
        }
        for (String id : idInventar) {
            umisteni.remove(id);
            inventar.pridej(predmety.get(id));
        }

        if (jeKyslikVycerpan()) {
            ukonciHru(KONEC_KYSLIK);
        }
    }


    public Set<String> getPriznaky() { return Collections.unmodifiableSet(priznaky); }
    public Set<String> getOdhalene() { return Collections.unmodifiableSet(odhalene); }
    public Set<String> getSpotrebovane() { return Collections.unmodifiableSet(spotrebovane); }
    public Map<String, String> getUmisteniPredmetu() { return Collections.unmodifiableMap(umisteni); }
}
