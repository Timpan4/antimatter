package ee.vance.antimatter.land;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.*;

/** More files with something new in them than may be open at once. */
class LandFilesTest {
    private static long[] piece(int n) {
        long[] c = new long[LandKey.COLUMNS];
        for (int i = 0; i < c.length; i++) c[i] = LandColumn.of(LandColumn.GROUND, n % 200, n % 200, 0x100000 + n, 0, false);
        return c;
    }

    /** A piece in a file of its own, or the second one there. */
    private static long key(int file, int second) {
        return LandKey.of(0, (file % 20 << 4) + second, file / 20 << 4);
    }

    @Test
    void nothingIsLostBeyondTheLimit(@TempDir Path folder) {
        LandFiles f = new LandFiles(folder);
        int files = 200;
        for (int i = 0; i < files; i++) f.write(key(i, 0), piece(i));
        for (int i = 0; i < files; i++) assertArrayEquals(piece(i), f.read(key(i, 0)), "file " + i + " before saving");
        for (int i = 0; i < files; i++) f.write(key(i, 1), piece(i + 1000));
        f.save();
        LandFiles again = new LandFiles(folder);
        for (int i = 0; i < files; i++) {
            assertArrayEquals(piece(i), again.read(key(i, 0)), "file " + i);
            assertArrayEquals(piece(i + 1000), again.read(key(i, 1)), "second piece of file " + i);
        }
    }

    @Test
    void writersAndSavesAtTheSameTime(@TempDir Path folder) throws Exception {
        LandFiles f = new LandFiles(folder);
        int threads = 4, each = 150;
        AtomicBoolean done = new AtomicBoolean();
        try (var pool = Executors.newFixedThreadPool(threads + 1)) {
            var saver = pool.submit(() -> {
                while (!done.get()) f.save();
            });
            List<Callable<Void>> writers = new ArrayList<>();
            for (int t = 0; t < threads; t++) {
                int from = t;
                writers.add(() -> {
                    for (int i = 0; i < each; i++) {
                        // All threads meet in the same files.
                        long key = key(i, from);
                        f.write(key, piece(from * each + i));
                        assertArrayEquals(piece(from * each + i), f.read(key));
                    }
                    return null;
                });
            }
            try {
                for (var w : pool.invokeAll(writers)) w.get();
            } finally {
                done.set(true);
            }
            saver.get();
        }
        f.save();
        LandFiles again = new LandFiles(folder);
        for (int t = 0; t < threads; t++) for (int i = 0; i < each; i++) assertArrayEquals(piece(t * each + i), again.read(key(i, t)));
    }
}
