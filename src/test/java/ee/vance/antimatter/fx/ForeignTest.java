package ee.vance.antimatter.fx;

import ee.vance.antimatter.core.ForeignPatches;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ForeignTest {
    private static ForeignPatches.Hit hit(String mixin) {
        return new ForeignPatches.Hit(mixin, "h", "()V", "Inject", "HEAD", "", false, false);
    }

    @Test
    void oneCompatiblePatchDoesNotHideAnother() {
        var unreadable = new ForeignPatches.Hit("a.Known", "", "", "unreadable", "", "", true);
        assertEquals("a.Known (unreadable)", Foreign.first(List.of(unreadable), "a.Known"));
        assertNull(Foreign.first(List.of(hit("a.Known")), "a.Known"));
        assertEquals("a.Known.h", Foreign.first(List.of(hit("a.Known")), null));
        assertEquals("b.Other.h", Foreign.first(List.of(hit("a.Known"), hit("b.Other")), "a.Known"));
    }
}
