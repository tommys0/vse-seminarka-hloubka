package org.vse.hlubina.prikaz;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ParserTest {

    @Test
    void sjednotiVelikostPismenDiakritikuAMezeryARozdeliPrikazNaSlova() {
        Parser parser = new Parser();
        assertArrayEquals(new String[]{"jdi", "ridici"}, parser.rozparsuj("  JDI   Řídicí "));
        assertArrayEquals(new String[]{"pouzij", "pacidlo", "dvere"}, parser.rozparsuj("Použij páčidlo dveře"));
        assertEquals(0, parser.rozparsuj("   ").length);
        assertEquals(0, parser.rozparsuj(null).length);
    }
}
