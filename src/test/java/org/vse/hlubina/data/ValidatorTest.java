package org.vse.hlubina.data;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ValidatorTest {

    @Test
    void neplatnaDelkaKoduSeOdmitneSNazvemSouboru() {
        Nastaveni spatne = new Nastaveni(20, 1, 2, 2, 10, 4, 0, "kajuta", "Úvod", null, null);
        DataException e = assertThrows(DataException.class, () -> Validator.overNastaveni(spatne, "nastaveni.json"));
        assertTrue(e.getMessage().contains("nastaveni.json"));
        assertTrue(e.getMessage().contains("delkaKodu"));
    }
}
