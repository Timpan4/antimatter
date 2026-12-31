package ee.vance.antimatter.animtex;

import ee.vance.antimatter.core.Feature;
import ee.vance.antimatter.core.Log;
import net.minecraft.client.renderer.texture.SpriteContents;
import net.minecraft.client.renderer.texture.SpriteTicker;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Set;

/**
 * Leaves the tickers of unseen block sprites alone. Their uploads were held back anyway ({@link AnimTex}), but every ticker still
 * ran each tick. A skipped sprite owes an upload, which is paid before it is next drawn, and just before that its ticker is
 * moved on to the current tick: where vanilla's ticker stands after so many ticks follows from the frame times alone.
 *
 * <p>Only plain vanilla tickers of plain vanilla sprites. Any other ticker may do more than count, and runs as ever. Render thread.
 */
final class SpriteTickers {
    static final class Entry {
        final TextureAtlasSprite.Ticker owner;
        final SpriteState state;
        final Object ticker;
        final Object blend;
        final SpriteContents contents;
        final int[] times;
        final int[] frames;
        final int row;
        final int x;
        final int y;
        /** The tick the ticker's fields stand at. */
        int synced;
        boolean behind;

        Entry(TextureAtlasSprite.Ticker owner, SpriteState state, Object ticker, Object blend, SpriteContents contents,
              int[] times, int[] frames, int row, int x, int y, int synced) {
            this.owner = owner;
            this.state = state;
            this.ticker = ticker;
            this.blend = blend;
            this.contents = contents;
            this.times = times;
            this.frames = frames;
            this.row = row;
            this.x = x;
            this.y = y;
            this.synced = synced;
        }
    }

    private static final Entry[] NONE = {};
    private static boolean failed;
    private static List<TextureAtlasSprite.Ticker> source;
    private static Entry[] entries = NONE;
    private static int cursor;
    private static boolean managed;
    static long skipped;
    static long moved;

    private SpriteTickers() {
    }

    /** Vanilla's private fields. If one is gone, all tickers run. */
    private static final class Vanilla {
        static final Class<?> WRAPPER = type("TextureAtlasSprite$1");
        static final Class<?> TICKER = type("SpriteContents$Ticker");
        /** Captured variables: their names are the compiler's, so they are found by type. */
        static final Field WRAPPED = typed(WRAPPER, SpriteTicker.class);
        static final Field SPRITE = typed(WRAPPER, TextureAtlasSprite.class);
        static final Field X = field(TextureAtlasSprite.class, "x");
        static final Field Y = field(TextureAtlasSprite.class, "y");
        static final Field FRAME = field(TICKER, "frame");
        static final Field SUB = field(TICKER, "subFrame");
        static final Field INFO = field(TICKER, "animationInfo");
        static final Field BLEND = field(TICKER, "interpolationData");
        static final Field FRAMES = field(INFO.getType(), "frames");
        static final Field ROW = field(INFO.getType(), "frameRowSize");
        static final Field INDEX = field(type("SpriteContents$FrameInfo"), "index");
        static final Field TIME = field(type("SpriteContents$FrameInfo"), "time");

        private static Class<?> type(String name) {
            try {
                return Class.forName("net.minecraft.client.renderer.texture." + name);
            } catch (ClassNotFoundException gone) {
                throw new IllegalStateException(gone);
            }
        }

        private static Field field(Class<?> owner, String name) {
            try {
                Field f = owner.getDeclaredField(name);
                f.setAccessible(true);
                return f;
            } catch (NoSuchFieldException gone) {
                throw new IllegalStateException(gone);
            }
        }

        private static Field typed(Class<?> owner, Class<?> type) {
            Field found = null;
            for (Field f : owner.getDeclaredFields()) {
                if (f.getType() != type) {
                    continue;
                }
                if (found != null) {
                    throw new IllegalStateException(owner + " has two of " + type);
                }
                found = f;
            }
            if (found == null) {
                throw new IllegalStateException(owner + " has no " + type);
            }
            found.setAccessible(true);
            return found;
        }
    }

    private static void fail(Throwable why) {
        failed = true;
        managed = false;
        Log.warn("Animated textures: the tickers of unseen sprites run again (" + why + ")");
    }

    /** The atlas gives its images and tickers back. */
    static void clear() {
        for (Entry e : entries) {
            if (e != null) {
                e.state.entry = null;
            }
        }
        entries = NONE;
        source = null;
        managed = false;
    }

    /** The block atlas starts a tick. Its list is walked in order right after this. */
    static void begin(List<TextureAtlasSprite.Ticker> tickers, int tick) {
        managed = false;
        if (failed) {
            return;
        }
        cursor = 0;
        if (tickers != source) {
            if (!Feature.ANIM_TEX.on()) {
                return;
            }
            clear();
            try {
                entries = read(tickers, tick - 1);
                source = tickers;
            } catch (Throwable why) {
                fail(why);
                return;
            }
        }
        managed = true;
    }

    private static Entry[] read(List<TextureAtlasSprite.Ticker> tickers, int before) throws IllegalAccessException {
        Entry[] made = new Entry[tickers.size()];
        boolean canBlend = AnimTexGl.canBlend();
        Set<SpriteState> once = Collections.newSetFromMap(new IdentityHashMap<>());
        Set<SpriteState> twice = Collections.newSetFromMap(new IdentityHashMap<>());
        for (int i = 0; i < made.length; i++) {
            Entry e = made[i] = entry(tickers.get(i), before, canBlend);
            if (e != null && !once.add(e.state)) {
                twice.add(e.state);
            }
        }
        for (int i = 0; i < made.length; i++) {
            if (made[i] == null) {
                continue;
            }
            if (twice.contains(made[i].state)) {
                made[i] = null; // two tickers behind one state cannot both be owed
            } else {
                made[i].state.entry = made[i];
            }
        }
        return made;
    }

    /** Null for anything but vanilla's own ticker. */
    private static Entry entry(TextureAtlasSprite.Ticker owner, int before, boolean canBlend) throws IllegalAccessException {
        if (owner.getClass() != Vanilla.WRAPPER) {
            return null;
        }
        Object ticker = Vanilla.WRAPPED.get(owner);
        TextureAtlasSprite sprite = (TextureAtlasSprite) Vanilla.SPRITE.get(owner);
        if (ticker == null || ticker.getClass() != Vanilla.TICKER || sprite.getClass() != TextureAtlasSprite.class) {
            return null;
        }
        SpriteContents contents = sprite.contents();
        SpriteState state = contents.getClass() == SpriteContents.class ? ((SpriteSlot) sprite).antimatter$anim() : null;
        Object info = Vanilla.INFO.get(ticker);
        Object blend = Vanilla.BLEND.get(ticker);
        List<?> list = (List<?>) Vanilla.FRAMES.get(info);
        if (state == null || blend != null && !canBlend || list.isEmpty()) {
            return null;
        }
        int[] times = new int[list.size()];
        int[] frames = new int[times.length];
        for (int i = 0; i < times.length; i++) {
            times[i] = Vanilla.TIME.getInt(list.get(i));
            frames[i] = Vanilla.INDEX.getInt(list.get(i));
            if (times[i] <= 0) {
                return null;
            }
        }
        return new Entry(owner, state, ticker, blend, contents, times, frames, Vanilla.ROW.getInt(info),
                Vanilla.X.getInt(sprite), Vanilla.Y.getInt(sprite), before);
    }

    /** True when this ticker must not run in this tick. */
    static boolean skip(TextureAtlasSprite.Ticker ticker, int tick) {
        if (!managed || cursor >= entries.length) {
            return false;
        }
        Entry e = entries[cursor++];
        if (e == null || e.owner != ticker) {
            return false;
        }
        if (AnimTex.unseen(e.state)) {
            e.behind = true;
            e.state.dirty = true;
            skipped++;
            return true;
        }
        if (e.synced == tick) {
            return true; // something read the sprite earlier in this tick: it was moved on and uploaded then
        }
        if (e.behind) {
            try {
                move(e, tick - 1);
            } catch (Throwable why) {
                fail(why);
            }
        }
        e.synced = tick;
        return false;
    }

    /** Before a held-back upload is made: it has to be the one of this tick. False when nobody can say which that is. */
    static boolean current(SpriteState s, int tick) {
        Entry e = s.entry;
        if (e == null || !e.behind) {
            return true;
        }
        if (!failed) {
            try {
                move(e, tick);
                return true;
            } catch (Throwable why) {
                fail(why);
            }
        }
        return false;
    }

    private static void move(Entry e, int tick) throws IllegalAccessException {
        long at = advance(Vanilla.FRAME.getInt(e.ticker), Vanilla.SUB.getInt(e.ticker), e.times, Math.max(0, tick - e.synced));
        int frame = frame(at);
        int sub = sub(at);
        Vanilla.FRAME.setInt(e.ticker, frame);
        Vanilla.SUB.setInt(e.ticker, sub);
        e.synced = tick;
        e.behind = false;
        moved++;
        SpriteState s = e.state;
        s.dirty = true;
        s.x = e.x;
        s.y = e.y;
        int index = e.frames[frame];
        // Between two equal pictures vanilla does not blend, and none has been uploaded for the frame before.
        s.blendOwed = e.blend != null && sub > 0 && index != e.frames[(frame + 1) % e.frames.length];
        if (s.blendOwed) {
            s.interpolation = e.blend;
            s.ticker = e.ticker;
        } else {
            s.frameX = index % e.row * e.contents.width();
            s.frameY = index / e.row * e.contents.height();
            s.images = e.contents.byMipLevel;
        }
    }

    /** Where {@code SpriteContents.Ticker} stands after so many calls of tickAndUpload: the frame in the high half, the ticks within it in the low one. */
    static long advance(int frame, int sub, int[] times, long ticks) {
        long cycle = 0;
        for (int time : times) {
            cycle += time;
        }
        if (ticks > cycle) {
            ticks %= cycle; // after all frames it is back where it was
        }
        while (ticks > 0) {
            int left = Math.max(1, times[frame] - sub);
            if (ticks < left) {
                sub += (int) ticks;
                break;
            }
            ticks -= left;
            sub = 0;
            frame = (frame + 1) % times.length;
        }
        return (long) frame << 32 | sub;
    }

    static int frame(long at) {
        return (int) (at >> 32);
    }

    static int sub(long at) {
        return (int) at;
    }
}
