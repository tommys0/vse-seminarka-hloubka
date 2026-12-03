package org.vse.hlubina.data;

/** Chyba v datových souborech. Zpráva říká, který soubor a záznam je špatně. */
public class DataException extends RuntimeException {
    public DataException(String soubor, String problem) {
        super("Chyba dat v souboru " + soubor + ": " + problem);
    }

    public DataException(String soubor, String zaznam, String problem) {
        super("Chyba dat v souboru " + soubor + ", záznam '" + zaznam + "': " + problem);
    }
}
