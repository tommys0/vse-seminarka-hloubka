package org.vse.hlubina.prikaz;

public class NapovedaPrikaz implements Prikaz {
    @Override
    public String getNazev() {
        return "napoveda";
    }

    @Override
    public String proved(String[] parametry) {
        return """
                Příkazy:
                  jdi <lokalita>            přesun do sousední lokality (stojí kyslík)
                  prohledni [věc]           popis lokality nebo věci
                  vezmi <předmět>           vezme předmět do inventáře
                  poloz <předmět>           položí předmět
                  pouzij <předmět> [cíl]    použije předmět nebo objekt
                  mluv <postava>            dialog s postavou (marie radí)
                  zadej <kód>               zadá kód v záchranné kapsli
                  inventar, stav, ukoly     výpisy
                  uloz <název>, nahraj [název]   uloží nebo načte hru
                  konec                     ukončí hru""";
    }
}
