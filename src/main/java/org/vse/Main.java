package org.vse;

import org.vse.hlubina.data.DataException;
import org.vse.hlubina.data.Nacitac;
import org.vse.hlubina.data.Nastaveni;
import org.vse.hlubina.model.HerniSvet;
import org.vse.hlubina.model.VypisLokality;
import org.vse.hlubina.prikaz.Hra;
import org.vse.hlubina.zvuk.Hudba;

import java.nio.file.Path;
import java.util.Scanner;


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

        Hudba hudba = new Hudba(nastaveni.hudba() == null ? null : Path.of(nastaveni.hudba()),
                nastaveni.hlasitostHudby() == null ? 1.0 : nastaveni.hlasitostHudby());
        hudba.spust();   // bez souboru s hudbou hra prostě hraje potichu

        System.out.println(nastaveni.uvodniText());
        System.out.println();
        System.out.println(VypisLokality.popis(svet));

        Hra hra = new Hra(svet, nastaveni);
        Scanner vstup = new Scanner(System.in);
        while (!hra.jeKonec()) {
            System.out.print("> ");
            if (!vstup.hasNextLine()) {
                break;
            }
            System.out.println(hra.zpracujVstup(vstup.nextLine()));
        }
        hudba.zastav();
    }
}
