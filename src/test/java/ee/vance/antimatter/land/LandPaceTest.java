package ee.vance.antimatter.land;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class LandPaceTest {
    /** How many of the frames of twenty seconds draw the land twice. */
    private static int twice(int range, double pixels) {
        LandPace p = new LandPace(3, 2, 4096, 8192, 4);
        p.wish(range, pixels, 0);
        int n = 0;
        for (int i = 1; i <= 2000; i++) {
            if (p.twice()) n++;
            p.frame(i * 10_000_000L, 10_000_000, 0, false);
        }
        return n;
    }

    @Test
    void whoHasChosenBothPaysForNoMeasurement() {
        assertEquals(0, twice(4096, 3));
        assertTrue(twice(0, 0) > 0);
        assertTrue(twice(4096, 0) > 0, "the detail still has to be found");
        assertTrue(twice(0, 3) > 0, "the distance still has to be found");
    }

    @Test
    void measuringStopsAndStartsWithTheChoice() {
        LandPace p = new LandPace(3, 2, 4096, 8192, 4);
        long now = 0;
        while (!p.twice()) p.frame(now += 10_000_000, 10_000_000, 0, false);
        p.wish(4096, 3, 0);
        assertFalse(p.twice(), "at once, also within a measurement");
        for (int i = 0; i < 1000; i++) p.frame(now += 10_000_000, 10_000_000, 0, false);
        p.wish(0, 0, 0);
        assertFalse(p.twice(), "a measurement starts from its beginning");
        int n = 0;
        for (int i = 0; i < 1000; i++, n += p.twice() ? 1 : 0) p.frame(now += 10_000_000, 10_000_000, 0, false);
        assertTrue(n > 0);
    }
}
