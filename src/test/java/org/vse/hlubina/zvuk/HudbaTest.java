package org.vse.hlubina.zvuk;

import org.junit.jupiter.api.Test;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class HudbaTest {

    @Test
    void chybejiciSouborNeshodiHruAJenNezacne() {
        Hudba hudba = new Hudba(Path.of("hudba/neexistuje.mp3"));
        assertFalse(hudba.spust());
        assertFalse(hudba.isHraje());
        assertDoesNotThrow(hudba::zastav);
    }
}
