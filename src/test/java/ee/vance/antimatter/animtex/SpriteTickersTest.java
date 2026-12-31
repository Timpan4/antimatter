package ee.vance.antimatter.animtex;

import org.junit.jupiter.api.Test;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.MethodInsnNode;

import java.util.Objects;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class SpriteTickersTest {
    /** A ticker that was left alone stands where vanilla's would after as many ticks. */
    @Test
    void movingOnEqualsTickingEveryTick() {
        Random r = new Random(5);
        for (int run = 0; run < 300; run++) {
            int[] times = new int[1 + r.nextInt(9)];
            for (int i = 0; i < times.length; i++) times[i] = 1 + r.nextInt(6);
            int frame = 0, sub = 0, keptFrame = 0, keptSub = 0, owed = 0;
            for (int tick = 0; tick < 400; tick++) {
                // SpriteContents.Ticker.tickAndUpload
                if (++sub >= times[frame]) {
                    frame = (frame + 1) % times.length;
                    sub = 0;
                }
                owed++;
                if (r.nextInt(30) == 0) {
                    long at = SpriteTickers.advance(keptFrame, keptSub, times, owed);
                    keptFrame = SpriteTickers.frame(at);
                    keptSub = SpriteTickers.sub(at);
                    owed = 0;
                    assertEquals(frame, keptFrame);
                    assertEquals(sub, keptSub);
                }
            }
        }
        long at = SpriteTickers.advance(1, 2, new int[]{3, 4}, 7_000_000_003L);
        assertEquals(0, SpriteTickers.frame(at));
        assertEquals(1, SpriteTickers.sub(at));
        at = SpriteTickers.advance(1, 2, new int[]{3, 4}, 0);
        assertEquals(1, SpriteTickers.frame(at));
        assertEquals(2, SpriteTickers.sub(at));
    }

    /** The rule simulated above is still vanilla's, and every private field that is looked up is there. */
    @Test
    void vanillaHasTheFieldsTheTickersAreMovedBy() {
        assertDoesNotThrow(() -> Class.forName(SpriteTickers.class.getName() + "$Vanilla"));
    }

    @Test
    void theHookedCallsAreInVanilla() throws Exception {
        assertTrue(calls("net/minecraft/client/renderer/texture/TextureAtlas", "cycleAnimationFrames", "tickAndUpload"));
        assertTrue(node("net/minecraft/client/resources/model/ModelBakery$ModelBakerImpl").methods.stream()
                .anyMatch(m -> m.name.equals("bakeUncached") && m.desc.contains("Ljava/util/function/Function;")));
        assertTrue(node("net/minecraft/client/Minecraft").methods.stream()
                .anyMatch(m -> m.name.equals("wrapRunnable") && m.desc.equals("(Ljava/lang/Runnable;)Ljava/lang/Runnable;")));
    }

    private boolean calls(String owner, String method, String called) throws Exception {
        for (var m : node(owner).methods) {
            if (!m.name.equals(method)) continue;
            for (var i : m.instructions) if (i instanceof MethodInsnNode c && c.name.equals(called)) return true;
        }
        return false;
    }

    private ClassNode node(String name) throws Exception {
        ClassNode n = new ClassNode();
        try (var in = getClass().getResourceAsStream("/" + name + ".class")) {
            new ClassReader(Objects.requireNonNull(in)).accept(n, ClassReader.SKIP_DEBUG);
        }
        return n;
    }
}
