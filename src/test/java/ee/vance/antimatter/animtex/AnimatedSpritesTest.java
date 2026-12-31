package ee.vance.antimatter.animtex;

import com.mojang.blaze3d.platform.NativeImage;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class AnimatedSpritesTest {
    private static SpriteState sprite() {
        return new SpriteState(null, 0);
    }

    @Test
    void measuringAtlasSpaceDoesNotPinSpritesButUntrackedReadsStillDo() {
        var texture = sprite();
        AnimTex.baking(true);
        try {
            texture.touch();
            texture.touch();
        } finally {
            AnimTex.baking(false);
        }
        assertTrue(texture.mayHold(2, true, false));
        texture.touch();
        assertFalse(texture.mayHold(2, true, false));
    }

    @Test
    void aWalkKeepsEverySpriteOnceInFirstDrawOrderAndDropsOldMembers() {
        var visible = new VisibleSprites();
        var list = new Object();
        var random = new Random(217);
        SpriteState[] atlas = new SpriteState[591];
        Arrays.setAll(atlas, i -> sprite());
        for (int pass = 0; pass < 80; pass++) {
            visible.clear();
            var expected = new LinkedHashSet<SpriteState>();
            int limit = pass % 2 == 0 ? 4 : atlas.length;
            for (int section = 0; section < 2000; section++) {
                SpriteState sprite = atlas[random.nextInt(limit)];
                visible.add(sprite);
                expected.add(sprite);
            }
            assertFalse(visible.matches(list, pass, 7));
            visible.complete(list, pass, 7);
            assertTrue(visible.matches(list, pass, 7));
            assertFalse(visible.matches(new Object(), pass, 7));
            assertFalse(visible.matches(list, pass + 1, 7));
            assertFalse(visible.matches(list, pass, 8));
            assertEquals(expected.size(), visible.sprites.size());
            int i = 0;
            for (SpriteState s : expected) {
                assertSame(s, visible.sprites.get(i++));
            }
        }
        visible.clear();
        assertEquals(0, visible.sprites.size());
        for (SpriteState s : atlas) {
            assertFalse(s.listed);
        }
    }

    @Test
    void aPartialWalkCannotReviveThePreviousResult() {
        var visible = new VisibleSprites();
        var list = new Object();
        var water = sprite();
        visible.add(water);
        visible.complete(list, 3, 4);
        visible.clear();
        visible.add(water);
        assertFalse(visible.matches(list, 3, 4));
        visible.clear();
        visible.add(water);
        assertEquals(1, visible.sprites.size());
    }

    @Test
    void emptyAndNestedCompilesLeaveDistinctImmutableResults() {
        var c = new AnimTex.Collector();
        assertTrue(c.begin());
        c.end();
        SpriteState[] empty = c.take();
        assertEquals(0, empty.length);
        assertNull(c.take(), "No collector result on the empty-region path");

        SpriteState[] expected = new SpriteState[17];
        Arrays.setAll(expected, i -> sprite());
        assertTrue(c.begin());
        for (SpriteState s : expected) {
            c.add(s);
            assertFalse(c.begin());
            c.add(s);
        }
        c.end();
        SpriteState[] first = c.take();
        assertTrue(c.begin());
        c.end();
        assertSame(empty, c.take());
        assertTrue(c.begin());
        c.add(sprite());
        c.end();
        assertEquals(1, c.take().length);
        assertArrayEquals(expected, first);
    }

    @Test
    void rebuildsKeepSpritesFromBothMeshesWithoutReplacingUnchangedArrays() {
        var lava = sprite();
        var fire = sprite();
        var water = sprite();
        SpriteState[] old = {lava, fire};
        assertSame(old, AnimTex.merge(null, old));
        assertSame(old, AnimTex.merge(old, new SpriteState[0]));
        assertSame(old, AnimTex.merge(old, new SpriteState[]{fire, lava}));
        assertArrayEquals(new SpriteState[]{lava, fire, water}, AnimTex.merge(old, new SpriteState[]{water, lava}));
        assertArrayEquals(new SpriteState[]{lava, fire}, old);
    }

    @Test
    void onlyUnusedOrdinarySpritesCanSleepInMenus() {
        var s = sprite();
        assertFalse(s.mayHold(10, false, false));
        assertFalse(s.mayHold(10, false, true));
        assertTrue(s.mayHold(10, true, false));
        s.menuEligible = true;
        assertTrue(s.mayHold(10, false, true));
        s.lastUsedTick = 10;
        assertFalse(s.mayHold(11, false, true));
        assertFalse(s.mayHold(11, true, false));
        assertTrue(s.mayHold(12, false, true));
        assertTrue(s.mayHold(12, true, false));
        s.sticky = true;
        assertFalse(s.mayHold(13, true, false));
        assertFalse(s.mayHold(13, false, true));
    }

    @Test
    void atlasReplacementCannotReplayOldImagesOrTickers() {
        var s = sprite();
        s.images = new NativeImage[4];
        s.ticker = new Object();
        s.interpolation = new Object();
        s.menuEligible = true;
        s.dirty = true;
        s.blendOwed = true;
        s.retire();
        assertFalse(s.menuEligible);
        assertFalse(s.dirty);
        assertFalse(s.blendOwed);
        assertNull(s.images);
        assertNull(s.interpolation);
        assertNull(s.ticker);
    }

    @Test
    void indexingNeitherPinsNorAddsSpritesToTheMesh() {
        SpriteState indexed = sprite(), used = sprite();
        AnimTex.indexing(true);
        try {
            indexed.touch();
            assertTrue(AnimTex.beginCompile());
            indexed.touch();
        } finally {
            AnimTex.indexing(false);
        }
        used.touch();
        AnimTex.endCompile(true);
        assertArrayEquals(new SpriteState[]{used}, AnimTex.COLLECTOR.get().take());
        assertFalse(indexed.sticky);
        indexed.touch();
        assertTrue(indexed.sticky);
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
        assertTrue(AnimTex.buildsQuads("net.neoforged.neoforge.client.model.obj.ObjModel", "makeQuad"));
        assertTrue(AnimTex.buildsQuads("appeng.parts.automation.PlaneBakedModel", "<init>"));
        assertFalse(AnimTex.buildsQuads("net.neoforged.neoforge.client.model.obj.ObjModel", "bake"));
        assertFalse(AnimTex.buildsQuads("a.B", "bake"));
    }

    @Test
    void onlyOneMoreTickMayReuseAnUnchangedTerrainPass() {
        var visible = new VisibleSprites();
        assertEquals(10, visible.ageTick(10, 1, true, 7));
        assertEquals(10, visible.ageTick(11, 2, true, 7));
        assertEquals(12, visible.ageTick(12, 3, true, 7));
        visible.ageTick(13, 1, true, 7);
        assertEquals(14, visible.ageTick(14, 2, true, 8));
        visible.ageTick(15, 1, true, 8);
        assertEquals(16, visible.ageTick(16, 2, false, 8));
        visible.ageTick(17, 1, true, 8);
        visible.clear();
        assertEquals(18, visible.ageTick(18, 2, true, 8));
    }
}
