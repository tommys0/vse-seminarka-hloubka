package org.vse;

import org.vse.hlubina.data.DataException;
import org.vse.hlubina.data.Nacitac;
import org.vse.hlubina.data.Nastaveni;
import org.vse.hlubina.model.HerniSvet;
import org.vse.hlubina.model.Lokalita;
import org.vse.hlubina.model.Predmet;
import org.vse.hlubina.prikaz.Hra;
import org.vse.hlubina.zvuk.Hudba;

import java.nio.file.Path;
import java.util.Scanner;

import java.util.List;

public class Main {

    public static void main(String[] args) {
        Nacitac nacitac = new Nacitac();
        HerniSvet svet;
        Nastaveni nastaveni;
        try {
            nastaveni = nacitac.getNastaveni();
            svet = nacitac.nactiSvet();
        } catch (DataException e) {
            // chybná data = hra se nespustí a řekne, který soubor a záznam je špatně
            System.err.println(e.getMessage());
            System.exit(1);
            return;
        }

        Hudba hudba = new Hudba(nastaveni.hudba() == null ? null : Path.of(nastaveni.hudba()));
        hudba.spust();   // bez souboru s hudbou hra prostě hraje potichu

        System.out.println(nastaveni.uvodniText());
        System.out.println();
        System.out.println(popisLokality(svet));

        Hra hra = new Hra();
        Scanner vstup = new Scanner(System.in);
        while (!hra.jeKonec()) {
            System.out.print("> ");
            if (!vstup.hasNextLine()) {
                break;
            }
            String radek = vstup.nextLine();
            // Dočasně: konec řeší Main, dokud Hra nemá vlastní příkaz konec (GDD kap. 9, s potvrzením).
            if (radek.trim().equalsIgnoreCase("konec")) {
                break;
            }
            System.out.println(hra.zpracujVstup(radek));
        }
        hudba.zastav();
    }

    /** Výpis lokality podle GDD kap. 9: název velkými písmeny, popis, předměty, východy, kyslík. */
    static String popisLokality(HerniSvet svet) {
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
        sb.append("Východy: ").append(String.join(", ", lokalita.getSousede())).append('\n');
        sb.append("Kyslík: ").append(svet.getKyslik());
        return sb.toString();
    }
}
