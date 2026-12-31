package ee.vance.antimatter.land;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Random;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** What comes from Antimatter Server, without a game: the packets are those of the plugin. */
class LandServerTest {
    private static byte[] hello(long world, String... dimensions) {
        ByteBuffer b = ByteBuffer.allocate(512).put((byte) 1).put((byte) 2).putLong(world);
        LandServer.putVarint(b, 4096);
        LandServer.putVarint(b, dimensions.length);
        for (String d : dimensions) {
            text(b, d);
            LandServer.putSigned(b, -64);
            LandServer.putSigned(b, 63);
        }
        return Arrays.copyOf(b.array(), b.position());
    }

    private static void text(ByteBuffer b, String s) {
        LandServer.putVarint(b, s.length());
        b.put(s.getBytes(StandardCharsets.UTF_8));
    }

    @Test
    void numbersOfAnySize() {
        ByteBuffer b = ByteBuffer.allocate(4096);
        int[] all = {0, 1, -1, 63, 64, -64, -65, 127, 128, 16383, 16384, -937_500, Integer.MAX_VALUE, Integer.MIN_VALUE};
        for (int v : all) LandServer.putSigned(b, v);
        for (int v : all) LandServer.putVarint(b, v);
        b.flip();
        for (int v : all) assertEquals(v, LandServer.signed(b));
        for (int v : all) assertEquals(v, LandServer.varint(b));
        assertFalse(b.hasRemaining());
    }

    @Test
    void everyWorldHasItsOwnLand(@TempDir Path shared) {
        LandServer.received(hello(5, "minecraft:overworld", "minecraft:the_end"));
        LandServer.Source over = LandServer.source("minecraft:overworld", shared), end = LandServer.source("minecraft:the_end", shared);
        assertTrue(over.current() && end.current() && LandServer.has("minecraft:the_end"));
        assertEquals(4096, over.range());
        assertNull(LandServer.source("minecraft:the_nether", shared));
        Path a = LandServer.folder(over, shared), b = LandServer.folder(end, shared);
        // The same world once more, as when the plugin was started again: what is open stays open.
        LandServer.received(hello(5, "minecraft:overworld", "minecraft:the_end"));
        assertTrue(over.current());
        LandServer.received(hello(6, "minecraft:overworld", "minecraft:the_end"));
        assertFalse(over.current());
        Path c = LandServer.folder(LandServer.source("minecraft:overworld", shared), shared);
        assertEquals(3, new HashSet<>(Set.of(a, b, c)).size());
        for (Path p : new Path[]{a, b, c}) assertTrue(p.startsWith(shared) && p.getNameCount() == shared.getNameCount() + 2);
    }

    @Test
    void theServerSaysHowManyChunksItTakesToSeeEverybody(@TempDir Path shared) {
        LandServer.received(hello(8, "minecraft:overworld"));
        LandServer.Source s = LandServer.source("minecraft:overworld", shared);
        assertEquals(0, s.least(), "nothing said yet");
        LandServer.received(new byte[]{4, 20});
        assertEquals(20, s.least());
        LandServer.received(new byte[]{4, 12});
        assertEquals(12, s.least());
    }

    @Test
    void aNameCannotLeadOutOfTheFolder(@TempDir Path shared) {
        LandServer.received(hello(7, "../../..:/../x"));
        Path p = LandServer.folder(LandServer.source("../../..:/../x", shared), shared).normalize();
        assertTrue(p.startsWith(shared) && !p.equals(shared), p.toString());
    }

    @Test
    void whateverComesNothingFallsOver() {
        LandServer.received(hello(5, "minecraft:overworld"));
        Random r = new Random(5);
        for (int i = 0; i < 20_000; i++) {
            byte[] b = new byte[r.nextInt(80)];
            r.nextBytes(b);
            if (b.length > 0) b[0] = (byte) r.nextInt(5);
            LandServer.received(b);
        }
        LandServer.received(new byte[0]);
    }

    @Test
    void whatIsHereNowIsNewerThanWhatTheServerSays(@TempDir Path folder) {
        LandStore s = new LandStore(new LandFiles(folder), 64);
        long mine = LandColumn.of(LandColumn.GROUND, 70, 70, 0x112233, 0, false), theirs = LandColumn.of(LandColumn.GROUND, 90, 90, 0x445566, 0, false), filled = LandColumn.of(LandColumn.GROUND, 60, 60, 0x778899, 0, false);
        long[] seen = new long[256];
        Arrays.fill(seen, mine);
        s.seen(0, 0, seen, k -> { });
        s.seen(1, 0, seen, k -> { });
        long key = LandKey.of(0, 0, 0);
        long[] columns = new long[LandKey.COLUMNS];
        // They know the upper half, but leave out the second chunk of it: somebody has built there.
        for (int i = 0; i < columns.length; i++) if (i / LandKey.SIZE < 16 && i % LandKey.SIZE < 16) columns[i] = LandColumn.markSeen(theirs);
        Set<Long> changed = new HashSet<>();
        s.take(key, columns, (x, z) -> x == 0 && z == 0, c -> {
            for (int i = 0; i < c.length; i++) if (c[i] == 0) c[i] = filled;
        }, changed::add);
        assertEquals(70, LandColumn.top(at(s, key, 5, 5)), "the chunk is loaded here");
        assertEquals(70, LandColumn.top(at(s, key, 20, 5)), "left out: what was seen stays");
        assertEquals(60, LandColumn.top(at(s, key, 5, 20)), "nobody knows it: computed");
        assertTrue(changed.contains(key));
        // The player has gone away. Now the server knows better.
        s.take(key, columns, (x, z) -> false, c -> { }, changed::add);
        assertEquals(90, LandColumn.top(at(s, key, 5, 5)));
        assertEquals(70, LandColumn.top(at(s, key, 20, 5)));
        assertNotEquals(0, at(s, key, 20, 20));
        assertTrue(s.any(key) && !s.any(LandKey.of(0, 50, 50)));
    }

    private static long at(LandStore s, long key, int x, int z) {
        return s.known(key)[z * LandKey.SIZE + x];
    }
}
