package ee.vance.antimatter.animtex;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** Which reads of a sprite make it animate always, and what the second tick of a frame may still know. */
class SpriteReadsTest {
    private static SpriteState sprite() {
        return new SpriteState(null, 0);
    }

    @Test
    void anIndexOfAllSpritesPinsNone() {
        SpriteState s = sprite();
        AnimTex.indexing(true);
        try {
            s.touch();
        } finally {
            AnimTex.indexing(false);
        }
        assertFalse(s.sticky);
        s.touch();
        assertTrue(s.sticky);
    }

    @Test
    void anIndexBuiltWithinACompileIsNoUse() {
        SpriteState indexed = sprite(), used = sprite();
        assertTrue(AnimTex.beginCompile());
        AnimTex.indexing(true);
        try {
            indexed.touch();
        } finally {
            AnimTex.indexing(false);
        }
        used.touch();
        AnimTex.endCompile(true);
        assertArrayEquals(new SpriteState[]{used}, AnimTex.COLLECTOR.get().take());
        assertFalse(indexed.sticky);
    }

    @Test
    void anUnknownReaderWithinAModelBakeStillPins() {
        SpriteState s = sprite();
        AnimTex.model(true);
        try {
            s.touch();
        } finally {
            AnimTex.model(false);
        }
        assertTrue(s.sticky, "this test is no known quad builder");
    }

    @Test
    void theKnownQuadBuilders() {
        assertTrue(ModelReads.buildsQuads("net.neoforged.neoforge.client.model.obj.ObjModel", "makeQuad"));
        assertTrue(ModelReads.buildsQuads("appeng.parts.automation.PlaneBakedModel", "<init>"));
        assertFalse(ModelReads.buildsQuads("net.neoforged.neoforge.client.model.obj.ObjModel", "bake"));
        assertFalse(ModelReads.buildsQuads("a.B", "bake"));
        assertFalse(ModelReads.provisional());
    }

    @Test
    void theSecondTickOfAFrameGoesByTheFirst() {
        var second = new SecondTick();
        second.begin(10, 3, 7, true, true);
        assertFalse(second.repeat);
        assertEquals(10, second.ageTick(10));
        second.begin(11, 3, 7, false, true);
        assertTrue(second.repeat);
        assertEquals(10, second.ageTick(11));
        second.begin(12, 3, 7, false, true);
        assertFalse(second.repeat, "only once");
    }

    @Test
    void nothingIsReusedWhenAnythingChanged() {
        Object[][] cases = {{11, 4, 7L, true}, {11, 3, 8L, true}, {12, 3, 7L, true}, {11, 3, 7L, false}};
        for (Object[] c : cases) {
            var second = new SecondTick();
            second.begin(10, 3, 7, true, true);
            second.begin((int) c[0], (int) c[1], (long) c[2], false, (boolean) c[3]);
            assertFalse(second.repeat);
        }
        var second = new SecondTick();
        second.begin(10, 3, 7, true, true);
        second.reset();
        second.begin(11, 3, 7, false, true);
        assertFalse(second.repeat);
    }
}
