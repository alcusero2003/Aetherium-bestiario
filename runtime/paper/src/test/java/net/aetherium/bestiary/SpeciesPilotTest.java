package net.aetherium.bestiary;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class SpeciesPilotTest {
    @Test
    void pilotIdentityIsStableAndNamespaced() {
        assertEquals("aetherium:jade_whisperfox", SpeciesPilot.SPECIES_ID);
        assertTrue(SpeciesPilot.SPECIES_ID.matches("[a-z0-9_.-]+:[a-z0-9_./-]+"));
    }
    @Test
    void pilotHasPositiveProgressionValues() {
        assertTrue(SpeciesPilot.LEVEL > 0);
        assertTrue(SpeciesPilot.MAX_HEALTH > 0);
        assertEquals("Zorrito Susurrante de Jade", SpeciesPilot.DISPLAY_NAME);
    }
}
