package org.vse.hlubina.save;

import org.vse.hlubina.model.HerniSvet;

import java.util.List;

public class SaveManager {

    /** Uloží hru pod názvem (stávající save přepíše). Vrací text pro hráče. */
    public String uloz(String nazev, HerniSvet svet) {
        throw new UnsupportedOperationException("TODO (A): uloz");
    }

    /** Aplikuje uložený stav na čerstvě načtený svět. Vrací text pro hráče. */
    public String nahraj(String nazev, HerniSvet svet) {
        throw new UnsupportedOperationException("TODO (A): nahraj");
    }

    public List<String> seznam() {
        throw new UnsupportedOperationException("TODO (A): seznam");
    }
}
