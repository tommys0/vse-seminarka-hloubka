# Hlubina: útěk z ponorky

**Tým:**

| Jméno | GitHub | Blok |
| :-- | :-- | :-- |
| Tomáš Dvořáček | [tommys0](https://github.com/tommys0) | A: data, načítání, save/load |
| Oleksandr Bilyk | [bublik1812](https://github.com/bublik1812) | B: model světa a pravidla |
| Antonín Hejna | [ZombomaN68](https://github.com/ZombomaN68) | C: parser, příkazy, herní smyčka |
| Jiří Jež | [Jurazej](https://github.com/Jurazej) | D: NPC, dialogy, questy, MARIE |

Textová adventura v Javě (VŠE seminářka). Hráč je lodní technik Petr Horák, který musí v potopené ponorce *Kosatka* zprovoznit záchrannou kapsli a uniknout dřív, než mu dojde kyslík. Pokud to zvládne chytře, zachrání i zraněného kapitána.

Kompletní zadání: **GDD – Hlubina: útěk z ponorky** (kapitoly v tomto README odkazují na jeho číslování).

---

## Jak hru spustit

Potřebuješ JDK 27 (nastaveno v `pom.xml`) a Maven.

- **IntelliJ:** otevři projekt jako Maven projekt a spusť třídu `org.vse.Main`.
- **Terminál:** `mvn -q compile org.codehaus.mojo:exec-maven-plugin:3.5.0:java -Dexec.mainClass=org.vse.Main`
- **Testy:** `mvn clean test`

Hra se ovládá příkazy, seznam vypíše `napoveda`. Začátek hry: `prohledni palanda`, `vezmi pacidlo`, `pouzij pacidlo dvere`, `jdi predni`. Příkazy se píšou bez diakritiky, na velikosti písmen nezáleží.

- **Hudba:** soubor `hudba/salutations.mp3` není v repozitáři (autorská práva). Bez něj hra hraje potichu, nic nespadne. Hlasitost je v `nastaveni.json` (`hlasitostHudby`, 0 až 1).
- **Uložené hry:** příkazy `uloz <název>` a `nahraj <název>`, soubory jsou ve složce `saves/` (git ji ignoruje).

---

## Obsah

1. [Rychlý přehled hry](#1-rychlý-přehled-hry)
2. [Architektura a balíčky](#2-architektura-a-balíčky)
3. [Společné rozhraní (kontrakt mezi členy týmu)](#3-společné-rozhraní-kontrakt-mezi-členy-týmu)
4. [Rozdělení práce na 4 lidi](#4-rozdělení-práce-na-4-lidi)
5. [Integrace a závěrečné úkoly](#5-integrace-a-závěrečné-úkoly)
6. [Testovací scénáře](#6-testovací-scénáře)
7. [Práce s Gitem](#7-práce-s-gitem)

---

## 1. Rychlý přehled hry

- **Svět:** 9 lokalit, 5 přenosných předmětů, 5 objektů, 2 NPC (kapitán Novotný, počítač MARIE), 3 podmíněné průchody.
- **Cíl:** zapnout jistič ve strojovně, zjistit **šestimístný kód** (náhodně generovaný při každé nové hře), v kapsli zadat `zadej <kód>`. Kód prozradí ošetřený kapitán nebo ho najdeš v zápisníku důstojníka.
- **Kyslík:** start 20. Stojí jen úspěšný přesun (1, s kapitánem 2) a špatný kód (2). Prohlížení, sbírání, mluvení a neúspěšné příkazy jsou zdarma. Svíčka +10 (jednou). Při 0 a méně okamžitá prohra.
- **Konce:** Oba přežili (kapitán jde s hráčem), Sám přežil, Došel kyslík (prohra). Příkaz `konec` je ukončení hry, ne konec příběhu.
- **Všechen obsah je v datových souborech v `resources`**, program obsahuje jen pravidla (GDD kap. 7).
- **Stav světa = sada pojmenovaných příznaků** (`dvere_kajuty_otevrene`, `jistic_zapnuty`, `kod_znam`, `videl_zapisnik`, `videl_plaketu`, ...).

### Příkazy

| Příkaz | Co dělá | Kyslík |
| :-- | :-- | :-- |
| `jdi <lokalita>` | přesun do sousední lokality | 1 (s kapitánem 2) |
| `prohledni [věc]` | popis lokality / podrobný popis věci (může odhalit skrytý předmět) | 0 |
| `vezmi <předmět>` / `poloz <předmět>` | inventář, kapacita 4 | 0 |
| `pouzij <předmět> [cíl]` | použití předmětu nebo objektu | 0 |
| `mluv <postava>` | dialog (pak jen čísla odpovědí) | 0 |
| `zadej <kód>` | kód v kapsli | špatný kód 2 |
| `inventar`, `stav`, `ukoly`, `napoveda` | výpisy | 0 |
| `uloz <název>` / `nahraj [název]` | save / load | 0 |
| `konec` | „Opravdu skončit? (ano/ne)“ | 0 |

Vstup: nezáleží na velikosti písmen, diakritika se odstraní, přebytečné mezery se ignorují, prázdný řádek se přeskočí.

---

## 2. Architektura a balíčky

Základní balíček `org.vse.hlubina` (stávající `org.vse.Main` jen spouští hru). Každý člen týmu vlastní **svůj balíček**, aby se při práci nepřepisovali v souborech.

```
src/main/java/org/vse/
├── Main.java                      # spuštění: new Hra(...).spust()
└── hlubina/
    ├── model/      # [B] čisté datové třídy a stav světa
    ├── data/       # [A] načítání a validace dat z resources
    ├── save/       # [A] ukládání a načítání rozehrané hry
    ├── prikaz/     # [C] parser, příkazy, herní smyčka, konzole
    └── postavy/    # [D] NPC, dialogy, questy, MARIE, konce hry

src/main/resources/
├── nastaveni.json                 # [A]  parametry hry (kyslík, ceny, kód...)
├── lokality.json, pruchody.json   # [A]
├── predmety.json, objekty.json    # [A]
├── interakce.json                 # [A]  platné kombinace pouzij
├── hlasky.json, konce.json        # [C]/[D]
├── npc.json, dialogy.json         # [D]
├── questy.json, marie.json        # [D]
└── saves/ (nebo ~/.hlubina/saves) # [A]  ukládané hry
```

Doporučená knihovna pro JSON: **Gson** (jednoduchá, stačí přidat do `pom.xml`). Změnu `pom.xml` (včetně JUnit 5 pro testy) udělá člen **A** v prvním PR, ostatní si pak jen stáhnou `main`.

---

## 3. Společné rozhraní (kontrakt mezi členy týmu)

Aby mohli všichni pracovat současně, domluvíme se hned na tomto kontraktu. **Názvy a podpisy neměnit bez domluvy v týmu.** Detaily uvnitř tříd jsou na každém.

### Kdo co vlastní

| Třída | Balíček | Vlastník | Poznámka |
| :-- | :-- | :-- | :-- |
| `Lokalita`, `Predmet`, `Objekt`, `Pruchod` | model | B | čistá data, getry |
| `Inventar` | model | B | kapacita z nastavení |
| `HerniSvet` | model | B | **jediný zdroj pravdy o stavu hry** |
| `Prikaz` (interface), `Parser`, `Hra`, `Konzole` | prikaz | C | herní smyčka |
| `Npc`, `Kapitan`, `Marie`, `Dialog`, `Quest`, `Konec` | postavy | D | |
| `Nacitac`, `Validator`, `Nastaveni` | data | A | |
| `UlozenaHra`, `SaveManager` | save | A | |

### `HerniSvet` (B vystavuje, ostatní používají)

```java
public class HerniSvet {
    // lokace
    Lokalita getAktualniLokalita();
    void presunHrace(String idLokality);          // jen změní polohu, nic neplatí
    Lokalita getLokalita(String id);              // null pokud neexistuje
    Optional<Pruchod> najdiPruchod(String odId, String kamId);

    // inventář a předměty
    Inventar getInventar();
    Predmet getPredmet(String id);
    List<Predmet> predmetyVLokalite(String idLokality);   // jen viditelné
    void presunPredmet(String idPredmetu, String idLokality); // z/do světa
    void odhalPredmet(String idPredmetu);
    void spotrebujPredmet(String idPredmetu);
    Objekt getObjekt(String id);
    List<Objekt> objektyVLokalite(String idLokality);

    // příznaky světa
    boolean mamePriznak(String priznak);
    void nastavPriznak(String priznak);

    // kyslík
    int getKyslik();
    void zmenKyslik(int delta);                   // kladné i záporné, bez horního limitu
    boolean jeKyslikVycerpan();                   // <= 0

    // kód kapsle (6 číslic, náhodně generovaný při startu nové hry, ukládá se do save)
    String getSpravnyKod();
    void setSpravnyKod(String kod);
    String dosadKod(String text);                 // nahradí v textu {kod} aktuálním kódem (kapitán, zápisník)

    // interakce pro příkaz pouzij (z interakce.json)
    void setInterakce(Collection<Interakce> interakce);
    List<Interakce> getInterakce();
    Optional<Interakce> najdiInterakci(String idPredmetu, String idCile);   // předmět i cíl můžou být null

    // konec hry
    boolean isKonec();
    void ukonciHru(String idKonce);
    String getIdKonce();

    // NPC se drží ve svém stavu (D), svět o nich jen ví
    Kapitan getKapitan();                         // D implementuje třídu, B drží referenci
}
```

### Příkazy a herní smyčka (C vystavuje)

```java
public interface Prikaz {
    String getNazev();                            // "jdi", "vezmi", ...
    String proved(String[] parametry);            // vrací text pro hráče; stav mění jen přes HerniSvet
}

public class Hra {
    public String zpracujVstup(String radek);     // jeden řádek dovnitř, odpověď ven (testovatelné bez konzole)
    public boolean jeKonec();
}
```

Každý příkaz vrací **text**, nepíše přímo do konzole. Díky tomu jdou příkazy testovat unit testy.

### NPC a questy (D vystavuje)

```java
public class Kapitan {
    enum Stav { ZRANENY, OSETRENY, JDE_S_HRACEM }
    Stav getStav();
    String getIdLokality();
    boolean jdeSHracem();
    void osetri();                                // volá interakce pouzij lekarnicka kapitan
    void presunNaLokalitu(String id);             // volá jdi, když kapitán jde s hráčem
}

public class Dialog {
    String zahaj(Npc npc);                        // úvodní replika + číslované volby
    String odpovez(int volba);                    // vrací reakci a další volby, nebo konec dialogu
    boolean jeAktivni();
}

public class QuestManager {
    String vypisUkolu();                          // pro příkaz ukoly
    void vyhodnot();                              // C zavolá po každém příkazu, odškrtne kroky podle příznaků
}

public class Marie {
    String nahoda();                              // nápověda k prvnímu nesplněnému kroku (mluv marie)
    Optional<String> zkontrolujVarovani(int kyslik); // 10 a 5, jen jednou
}
```

### Data a ukládání (A vystavuje)

```java
public class Nacitac {
    HerniSvet nactiSvet();                        // celý svět z resources, jinak výjimka s názvem souboru a záznamu
    Nastaveni getNastaveni();
    static String vygenerujKod(int delka);        // náhodných `delka` číslic (6), povoleny i úvodní nuly
}

public class SaveManager {
    String uloz(String nazev, HerniSvet svet);    // přepíše stávající
    String nahraj(String nazev, HerniSvet svet);  // aplikuje stav na čerstvě načtený svět
    List<String> seznam();
}
```

---

## 4. Rozdělení práce na 4 lidi

Každý blok je samostatný a dá se dělat paralelně. Do fáze integrace se bloky nepotřebují navzájem, stačí kontrakt z kapitoly 3. Kdo bere který blok, si domluvíte v týmu a připíšete jméno k nadpisu (vedle `Vlastník: ...`).

> Úkoly v **Fázi 0** jsou startovní a dělají se nejdřív. Zbytek jde paralelně.

### Člen A: Data, načítání, validace a save/load
**Vlastník:** Tomáš Dvořáček | Balíčky: `data`, `save` | Kapitoly GDD: 7, 8

Fáze 0
- [x] Přidat do `pom.xml` Gson a JUnit 5, upravit verzi Javy, pokud je potřeba (aby šlo `mvn test`).
- [x] Vytvořit prázdné třídy z kontraktu (kapitola 3) v balíčcích, aby ostatní měli co importovat. Pushnout hned do `main`.

Načítání dat (kap. 7)
- [x] `Nastaveni`: počáteční kyslík 20, cena přesunu 1 a 2, trest za špatný kód 2, bonus svíčky 10, kapacita inventáře 4, délka kódu 6 (kód se při startu hry náhodně vygeneruje, v datech není), startovní lokalita `kajuta`, úvodní text.
- [x] `nastaveni.json`
- [x] `lokality.json`: 9 lokalit (ID, název, popis, sousedé, příznak cíle; umístění předmětů a objektů je v `predmety.json` a `objekty.json`). Texty z GDD kap. 3.
- [x] `pruchody.json`: 4 podmínky z tabulky v kap. 6.1 (typ podmínky: příznak světa / předmět v inventáři / kapitán nejde s hráčem, hláška při zablokování).
- [x] `predmety.json`: 5 předmětů (skrytý, kdo ho odhalí, výchozí lokalita, příznak po prohlédnutí, např. zápisník nastaví `videl_zapisnik`).
- [x] `objekty.json`: 5 objektů (dvere, plaketa, jistic, palanda, skrinka).
- [x] `interakce.json`: 4 platné kombinace z kap. 6.4 (předmět + cíl, kde, podmínka, výsledek, spotřebuje se, text úspěchu, text „už provedeno“).
- [x] `Nacitac.nactiSvet()`: sestaví `HerniSvet` ze všech souborů.
- [x] `Validator` (nastavení, lokality, předměty, průchody, objekty, interakce, NPC a dialogy): když data odkazují na neexistující ID nebo soubor chybí, hra se **nespustí** a vypíše, který soubor a záznam je chybný.
- [x] Unit testy: načtení správných dat, chybějící soubor, neexistující ID.

Save a load (kap. 8)
- [x] `UlozenaHra` (DTO; stav questů vyplyne z uložených příznaků, varování MARIE jsou v `varovaniMarie`): lokalita hráče, kyslík, vygenerovaný kód kapsle, inventář, umístění předmětů mimo výchozí místo, spotřebované předměty, odhalené skryté předměty, příznaky, stav a lokalita kapitána, stav questů a kroků, které varování MARIE už zazněla.
- [x] `SaveManager.uloz(název)`: uloží jen změny oproti výchozím datům, přepíše stejný název, bez názvu vrátí „Zadej název uložené hry.“
- [x] `SaveManager.nahraj(název)`: stav ze save se aplikuje na čerstvě načtená data. Po načtení vypíše potvrzení, popis lokality a kyslík. Bez názvu vypíše seznam uložených her.
- [x] Chyby: neexistující save „Uloženou hru s tímto názvem nemám.“, poškozený „Uloženou hru se nepodařilo načíst.“ (běžící hra pokračuje beze změny).
- [x] Ukládání nestojí kyslík a nefunguje během dialogu (kontroluje C, ale A to musí zdokumentovat).
  - Zdokumentováno v Javadocu třídy `SaveManager`. `uloz` ani `nahraj` kyslík nemění. Blok C musí oba příkazy při aktivním dialogu nepustit dál (hráč dostane hlášku „Teď mluvíš s kapitánem. Vyber jednu z možností (1–N).“) a `Hra` musí mít `SaveManager`.
- [x] Test z příkladu v GDD: páčidlo zůstane v přední chodbě, přístroj už není v torpédové, jistič zapnutý, kyslík 12.

### Člen B: Model světa a herní pravidla
**Vlastník:** Oleksandr Bilyk | Balíček: `model` | Kapitoly GDD: 2, 3, 4, 6.1 až 6.5

Fáze 0
- [x] Hned vystavit třídy z kontraktu (`HerniSvet`, `Lokalita`, `Predmet`, `Objekt`, `Pruchod`, `Inventar`) i s prázdnými metodami, ať se na ně můžou ostatní napojit.

Model
- [x] `Lokalita`: ID, název, popis, sousedé, příznak cíle.
- [x] `Predmet`: ID, název, popis, skrytý ano/ne, kdo ho odhalí, příznak po prohlédnutí.
- [x] `Objekt`: ID, název, popis, lokalita, příznak po prohlédnutí.
- [x] `Pruchod`: odkud, kam, podmínka, hláška při zablokování. Metoda `jeProchozi(HerniSvet)`.
- [x] `Inventar`: kapacita 4, `pridej`, `odeber`, `obsahuje`, `jePlny`, výpis „Máš u sebe (2/4): páčidlo, zápisník.“
- [x] `HerniSvet`: všechny metody z kontraktu (kap. 3), stav hry na jednom místě.

Pravidla
- [x] Logika pohybu (kap. 6.1): kontrola souseda, průchodu a kyslíku. Zablokované průchody:
  - kajuta ↔ predni (dokud nejsou dveře otevřené, trvale po otevření),
  - zadni → strojovna (potřeba `pristroj` v inventáři **a** kapitán nejde s hráčem, kontroluje se při každém vstupu, ven jde vždy),
  - zadni → kapsle (potřeba `jistic_zapnuty`, trvale po zapnutí).
- [x] Kyslík (kap. 6.5): 1 za přesun, 2 s kapitánem, 2 za špatný kód, +10 svíčka, bez horního limitu, okamžitá prohra při `<= 0` (i po příchodu do kapsle).
- [x] Příznaky světa a jejich kontrola v podmínkách.
- [x] Skryté předměty: odhalení přes `prohledni palanda` / `prohledni skrinka`.
- [x] Odložení přístroje ve strojovně zakázáno: „Pod vodou si dýchací přístroj sundat nemůžeš.“
- [x] Spotřebované předměty (svíčka, lékárnička) mizí ze hry.
- [x] Unit testy: průchody, kapacita inventáře, cena kyslíku, prohra při 0, strojovna s kapitánem.

### Člen C: Parser, příkazy, herní smyčka a konzole
**Vlastník:** Antonín Hejna | Balíček: `prikaz` | Kapitoly GDD: 6.1 až 6.4, 6.6 (část), 6.8, 9

Fáze 0
- [x] `Prikaz` (interface), `Hra` a `Main` tak, aby spuštění vypsalo úvod a čekalo na vstup (`>`). Pushnout jako první, aby bylo na čem integrovat.

Vstup a smyčka (kap. 9)
- [x] `Parser`: malá/velká písmena, odstranění diakritiky, přebytečné mezery, prázdný řádek se přeskočí, rozdělení na příkaz a parametry.
- [x] `Hra.zpracujVstup(String)`: najde příkaz, spustí ho, po každém příkazu zavolá `QuestManager.vyhodnot()`, `Marie.zkontrolujVarovani(...)` a kontrolu konce hry.
- [x] `Konzole`: výzva `>`, čtení z `System.in`, výpis textů, úvodní text. *(vyřešeno jinak: čtení vstupu a výpis jsou přímo v `Main`)*
- [x] Režim dialogu: během aktivního dialogu fungují jen čísla odpovědí. Jiný vstup vrátí „Teď mluvíš s kapitánem. Vyber jednu z možností (1–N).“
- [x] Potvrzení `konec`: „Opravdu skončit? (ano/ne)“.

Příkazy
- [x] `JdiPrikaz`: využije logiku pohybu z modelu (B). Po přesunu vypíše název velkými písmeny, popis, viditelné předměty, NPC, východy a řádek „Kyslík: N“. Když jde kapitán, přesune ho s hráčem.
- [x] `ProhledniPrikaz`: bez parametru popis lokality, s parametrem podrobný popis předmětu/objektu/NPC (v lokalitě nebo inventáři), odhalení skrytých věcí, nastavení příznaků (`videl_zapisnik`, `videl_plaketu`). Neúspěch „Nic takového tu nevidíš.“
- [x] `VezmiPrikaz`, `PolozPrikaz`, `InventarPrikaz`: hlášky „Nic takového tu není.“, „Víc toho neuneseš. Nejdřív něco polož.“, „To se vzít nedá.“, „Nic takového u sebe nemáš.“
- [x] `PouzijPrikaz`: platné kombinace z `interakce.json` (A), hlášky „To tady nemá žádný účinek.“, „Dveře už jsou otevřené.“ a spol. Napojení na `Kapitan.osetri()` a na kyslík u svíčky.
- [x] `ZadejPrikaz`: jen v lokalitě s příznakem cíle, formát 6 číslic („Kód má šest číslic.“, kyslík neubude), porovnání s `HerniSvet.getSpravnyKod()`, špatný kód −2 kyslíku, správný kód vyhodnotí konec (kapitán jde s hráčem = „Oba přežili“, jinak „Sám přežil“).
- [x] `StavPrikaz` (kyslík a stav kapitána s lokalitou), `NapovedaPrikaz` (seznam příkazů), `KonecPrikaz`.
- [x] `UlozPrikaz`, `NahrajPrikaz` jako tenké obaly nad `SaveManager` (A), zablokované během dialogu.
- [x] `hlasky.json`: obecné chybové texty a text nápovědy (neznámý příkaz „Tomu nerozumím. Napiš napoveda pro seznam příkazů.“, „Kam chceš jít?“, „Co chceš vzít?“, „S kým chceš mluvit?“ ...). *(vyřešeno jinak: texty hlášek jsou přímo ve třídách příkazů)*
- [ ] Unit testy přes `Hra.zpracujVstup(...)`: všechny chybové situace z tabulky v kap. 9 (žádná nesmí změnit stav ani spotřebovat kyslík). *(zatím: `HraTest` projde celou hru, `ParserTest` testuje parser; chybí testy jednotlivých chybových hlášek)*

### Člen D: NPC, dialogy, questy, MARIE a konce hry
**Vlastník:** Jiří Jež | Balíček: `postavy` | Kapitoly GDD: 5, 6.6, 6.7, konce z kap. 1 a 6.8

Fáze 0
- [x] Vystavit `Kapitan`, `Marie`, `Dialog`, `QuestManager` jako prázdné kostry podle kontraktu (kap. 3).

NPC a dialogy
- [x] `Npc` (společná třída): ID, jméno, popis, lokalita, stavy.
- [x] `Kapitan`: stavy `ZRANENY` → `OSETRENY` → `JDE_S_HRACEM`, kdykoli zpět z `JDE_S_HRACEM` na `OSETRENY` (volba „Počkejte tady“, zůstane v aktuální lokalitě). Když jde s hráčem, je vždy v lokalitě hráče. Ošetření řekne náhodně vygenerovaný kód (do textu se dosadí `{kod}`, viz kap. 3).
- [x] `npc.json`, `dialogy.json`: dialogy pro každý ze 3 stavů přesně podle tabulky v kap. 5 (úvodní replika, volby, odpověď, důsledek: spustit quest, změnit stav, odhalit informaci, ukončit dialog). Jednorázové volby (přijetí úkolu) se po splnění už nenabízejí a ostatní se přečíslují od 1.
- [x] `Dialog`: `zahaj`, `odpovez(int)`, neplatné číslo nebo text vrátí „Vyber jednu z nabízených možností (1–N).“ a dialog zůstane otevřený. Každý dialog má volbu, která ho ukončí.
- [x] `MluvPrikaz` (předá C): „Nikdo takový tu není.“, `mluv marie` vždy funguje.

MARIE
- [x] `marie.json`: seřazený seznam (podmínka kroku ještě nesplněn + text nápovědy): dveře kajuty → co potřebuje kapsle (přeskočí se, když hráč mluvil s kapitánem, zkusil dveře kapsle, nebo už má přístroj/jistič) → dýchací přístroj → jistič → kód → jít do kapsle.
- [x] `Marie.nahoda()`: nápověda k prvnímu nesplněnému kroku.
- [x] `Marie.zkontrolujVarovani(kyslik)`: poprvé při ≤ 10 a poprvé při ≤ 5, každé jen jednou (stav se ukládá do save, A).
- [x] Úvodní hláška MARIE na startu hry.

Questy (kap. 6.7)
- [x] `questy.json` a `QuestManager`: hlavní quest „Uniknout z Kosatky“ (3 kroky: proud ke kapsli, zjistit kód, spustit kapsli), vedlejší „Pomoc kapitánovi“ (začne volbou 2, splní se lékárničkou).
- [x] Ošetření kapitána před přijetím questu zapíše quest rovnou jako splněný.
- [x] Krok „zjistit kód“ se splní, když kód řekne kapitán, **nebo** když hráč prohlédne zápisník (ten kód ukazuje také, plaketa je už jen doplňující předmět).
- [x] `UkolyPrikaz`: aktivní a splněné questy s odškrtnutými kroky.

Konce hry
- [x] `konce.json` a třída `Konec`: „Oba přežili“, „Sám přežil“, „Došel kyslík“ včetně závěrečných textů. Výpis zbývajícího kyslíku.
- [x] Unit testy: stavový automat kapitána, přečíslování voleb, varování MARIE jen jednou, splnění questů ve všech variantách.

---

## 5. Integrace a závěrečné úkoly

Dělá se, až jsou hotové bloky A až D (společně, nejlépe jeden večer).

- [x] Spojit všechny bloky v `Main`: načtení dat → vytvoření `HerniSvet` → `Hra` → `Konzole`. *(místo `Konzole` čte vstup `Main`)*
- [x] Projít ukázku A i B z GDD (kap. 10) a porovnat výstup s textem.
- [x] Projít všechny testovací scénáře z kapitoly 6. *(výhra o samotě je v `HraTest`, výhra s kapitánem a prohra ověřeny ručně)*
- [x] Doladit texty (diakritika ve výpisu, formát výpisu lokality).
- [x] Zkontrolovat, že přidání nové místnosti/předmětu jde **jen úpravou dat** bez zásahu do kódu.
- [x] Ověřit save/load uprostřed hry (MARIE neradí kroky, které už jsou hotové).
- [x] Návod ke spuštění je v README (sekce „Jak hru spustit“). Složka `.idea` zatím zůstává v repozitáři.
- [ ] Odevzdání: dokumentace, případné diagramy tříd podle zadání předmětu.

---

## 6. Testovací scénáře

Čísla kyslíku vycházejí z GDD (kap. 6.5), všechna jsou v datech.

| Scénář | Postup | Očekávání |
| :-- | :-- | :-- |
| Nejkratší výhra o samotě | páčidlo → dveře → torpédová (přístroj) → zápisník (kód) → strojovna (jistič) → kapsle → `zadej <kód ze zápisníku>` | výhra „Sám přežil“, cena **7** jednotek kyslíku |
| Nejkratší výhra s kapitánem | přístroj, jistič, pak lékárnička, kapitán až nakonec | výhra „Oba přežili“, cena **16** |
| Kapitán hned po ošetření | vzít kapitána hned a jít přes celou loď | asi **22** jednotek, bez svíčky nevyjde |
| Prohra | chodit zbytečně dokola | při kyslíku ≤ 0 okamžitě prohra, i po příchodu do kapsle před zadáním kódu |
| Zablokované průchody | `jdi predni` před vypáčením, `jdi strojovna` bez přístroje, se zraněným kapitánem, `jdi kapsle` bez jističe | správná hláška, kyslík neubude |
| Špatný kód | `zadej` s jiným šestimístným číslem než kód, `zadej 12` | „Nesprávný kód. Systém se resetuje…“ (−2) / „Kód má šest číslic.“ (0) |
| Plný inventář | vzít 4 předměty a pokusit se o pátý | „Víc toho neuneseš. Nejdřív něco polož.“ |
| Dialog | `inventar` během dialogu | „Teď mluvíš s kapitánem. Vyber jednu z možností (1–N).“ |
| Save/load | uložit se vším rozděláno, načíst | stav přesně odpovídá (kap. 8, příklad) |

---

## 7. Práce s Gitem

- Větev `main` je vždy funkční (musí jít přeložit).
- Každý člen pracuje na **své větvi**, např. `feature/a-data`, `feature/b-model`, `feature/c-prikazy`, `feature/d-postavy`.
- Menší commity často, zprávy stručně (`Add Inventar capacity check`).
- Před pushem: `git pull --rebase origin main`.
- Do `main` se vrací přes **Pull Request**, který aspoň jeden další člen projde.
- Fázi 0 (kostry tříd z kontraktu) pushne každý co nejdřív, ať se ostatní mají na co napojit.
- Do cizího balíčku nezasahujeme. Pokud potřebuješ změnu, napiš vlastníkovi nebo otevři issue.
- Změna kontraktu (kapitola 3) se nejdřív domluví v týmu a pak se upraví tento README.

---

## 8. Důkaz vyřešení merge konfliktu

Při slučování PR #1 (`feature/b-model` do `main`) vznikl konflikt v souboru `pom.xml`: větev `feature/b-model` i `main` přidaly stejné závislosti (JUnit 5 a surefire), `main` navíc Gson.

- **Stav na GitHubu před opravou** (PR #1, „This branch has conflicts that must be resolved“, soubor `pom.xml`):
  ![Konflikt v PR #1](docs/konflikt-pr1-github.png)
- **Konfliktní soubor `pom.xml`** (řádky 19–26, značky `<<<<<<<`, `=======`, `>>>>>>>`):
  ![Konflikt v pom.xml](docs/konflikt-pom-xml.png)
- **Řešení:** ponechána verze z `main` (Gson + JUnit 5 + surefire), značky odstraněny, `mvn clean test` prošel. Vyřešeno merge commitem `1d7b33a` („Merge branch 'main' ... into feature/b-model“), který je vidět v historii: `git log --graph --oneline` a `git show 1d7b33a`.

---

## 9. Hudba

Hra umí přehrávat hudbu na pozadí (MP3, knihovna JLayer, třída `org.vse.hlubina.zvuk.Hudba`). Hraje dokola ve vlastním vlákně, dokud se hra neukončí.

- Cesta k souboru je v `nastaveni.json` (`"hudba": "hudba/salutations.mp3"`).
- Složka `hudba/` je v `.gitignore`, protože hudba je chráněná autorským právem a repozitář je veřejný. **Každý si MP3 dá do `hudba/` sám lokálně.**
- Bez souboru (nebo bez zvukové karty) hra normálně běží potichu, nic nespadne.
