package ru.aeroshield.app.eco;

import org.junit.Test;
import static org.junit.Assert.*;

public class EcoRulesTest {
    @Test public void acceptsOnlyValidCounts() {
        assertEquals(0.0, EcoRules.amount("0", false), 0);
        assertEquals(100000.0, EcoRules.amount("100000", false), 0);
        for (String value : new String[]{"", "-1", "2.5", "100001", "NaN", "1e2", "Infinity", "0,5"})
            assertNull(value, EcoRules.amount(value, false));
    }
    @Test public void kilogramsAllowTwoDecimalPlaces() {
        assertEquals(0.25, EcoRules.amount("0,25", true), 0);
        assertEquals(25.5, EcoRules.amount("25.50", true), 0);
        assertNull(EcoRules.amount("0,005", true));
        assertNull(EcoRules.amount("100000,01", true));
        assertEquals(0.3, EcoRules.rounded(.1 + .2), 0);
    }
    @Test public void sixBottleFormatsCalculateMassAndCapacity() {
        int[] q = {1, 2, 3, 4, 5, 6};
        assertEquals(50.33, EcoRules.capacity(q), 1e-8);
        assertEquals(1067, EcoRules.plasticGrams(q));
        assertEquals(0, EcoRules.bottleCount("100001"));
        assertEquals(0, EcoRules.plasticGrams(new int[6]));
    }
}
