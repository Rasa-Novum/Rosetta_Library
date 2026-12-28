package net.rasanovum.rosetta.util;

import net.minecraft.util.Mth;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MathCompatRegressionTest {
    @Test
    void preservesNumericOverloadsAndExceptionalBounds() {
        assertEquals(0, MathCompat.clamp(5, 10, 0));
        assertEquals(Long.MAX_VALUE, MathCompat.clamp(Long.MAX_VALUE, 0L, Long.MAX_VALUE));
        assertEquals(10f, MathCompat.clamp(5f, 10f, 0f));
        assertEquals(-0.0, MathCompat.clamp(-0.0, 0.0, 1.0));
        assertTrue(Double.isNaN(MathCompat.clamp(Double.NaN, 0, 1)));
    }

    //? if >=26.3 {
    /*@Test
    void commonProfilePreservesVanillaCallSites() {
        int count = Mth.clamp(9, 0, 4);
        long ticks = net.minecraft.util.Mth.clamp(15L, 1L, 10L);
        float pitch = Mth.clamp(0.5f, 1f, 0f);
        double offset = Mth.clamp(-0.0, 0.0, 1.0);
        assertEquals(4, count);
        assertEquals(10L, ticks);
        assertEquals(1f, pitch);
        assertEquals(-0.0, offset);
    }
    *///?}
}
