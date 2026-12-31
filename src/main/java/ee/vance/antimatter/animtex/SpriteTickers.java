package ee.vance.antimatter.animtex;

import ee.vance.antimatter.core.Feature;
import ee.vance.antimatter.core.Log;
import net.minecraft.client.renderer.texture.SpriteContents;
import net.minecraft.client.renderer.texture.SpriteTicker;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;

import java.lang.reflect.Field;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

/** Only vanilla tickers can be advanced from frame durations alone. Render thread, one block atlas at a time. */
final class SpriteTickers {
    private static final Map<TextureAtlasSprite.Ticker, Entry> entries = new IdentityHashMap<>();
    static long skipped, moved;

    private final Class<?> wrapper = Class.forName(TextureAtlasSprite.class.getName() + "$1");
    private final Class<?> ticker = Class.forName(SpriteContents.class.getName() + "$Ticker");
    private final Class<?> frameInfo = Class.forName(SpriteContents.class.getName() + "$FrameInfo");
    private final Field wrapped = captured(SpriteTicker.class), sprite = captured(TextureAtlasSprite.class);
    private final Field x = field(TextureAtlasSprite.class, "x"), y = field(TextureAtlasSprite.class, "y");
    private final Field info = field(ticker, "animationInfo"), blend = field(ticker, "interpolationData");
    private final Field frames = field(info.getType(), "frames"), row = field(info.getType(), "frameRowSize");
    private final Field index = field(frameInfo, "index"), time = field(frameInfo, "time");
    private final Field frame = field(ticker, "frame"), sub = field(ticker, "subFrame");

    SpriteTickers() throws ReflectiveOperationException {
    }

    private static Field field(Class<?> owner, String name) throws NoSuchFieldException {
        Field f = owner.getDeclaredField(name);
        f.setAccessible(true);
        return f;
    }

    // The compiler names the anonymous wrapper's captures.
    private Field captured(Class<?> type) throws NoSuchFieldException {
        Field found = null;
        for (Field f : wrapper.getDeclaredFields()) {
            if (f.getType() != type) continue;
            if (found != null) throw new NoSuchFieldException("Ambiguous capture of " + type);
            found = f;
        }
        if (found == null) throw new NoSuchFieldException(type.getName());
        found.setAccessible(true);
        return found;
    }

    private Entry read(TextureAtlasSprite.Ticker owner, int tick) throws IllegalAccessException {
        if (owner.getClass() != wrapper) return null;
        Object inner = wrapped.get(owner);
        TextureAtlasSprite sp = (TextureAtlasSprite) sprite.get(owner);
        if (inner == null || inner.getClass() != ticker || sp.getClass() != TextureAtlasSprite.class
                || sp.contents().getClass() != SpriteContents.class) return null;
        SpriteState state = ((SpriteSlot) sp).antimatter$anim();
        if (state == null) return null;
        Entry entry = new Entry(state, inner, x.getInt(sp), y.getInt(sp), tick);
        return entry.interpolation == null || AnimTexGl.canBlend() ? entry : null;
    }

    final class Entry {
        private final SpriteState state;
        private final Object inner, interpolation;
        private final int[] times, indices;
        private final int columns, atlasX, atlasY;
        private int synced;
        private boolean behind;

        Entry(SpriteState state, Object inner, int x, int y, int tick) throws IllegalAccessException {
            this.state = state;
            this.inner = inner;
            atlasX = x;
            atlasY = y;
            synced = tick;
            interpolation = blend.get(inner);
            Object animation = info.get(inner);
            columns = row.getInt(animation);
            List<?> list = (List<?>) frames.get(animation);
            if (columns <= 0 || list.isEmpty()) throw new IllegalArgumentException("Invalid animation layout");
            times = new int[list.size()];
            indices = new int[list.size()];
            for (int i = 0; i < times.length; i++) {
                times[i] = time.getInt(list.get(i));
                indices[i] = index.getInt(list.get(i));
                if (times[i] <= 0) throw new IllegalArgumentException("Invalid frame duration");
            }
        }

        boolean skip(int tick, boolean hidden) {
            if (synced == tick) return true; // A read already replayed this tick.
            if (hidden) {
                behind = true;
                state.dirty = true;
                skipped++;
                return true;
            }
            catchUp(tick - 1);
            synced = tick;
            return false;
        }

        boolean catchUp(int tick) {
            if (!behind) return true;
            try {
                Position at = advance(frame.getInt(inner), sub.getInt(inner), times, Integer.toUnsignedLong(tick - synced));
                frame.setInt(inner, at.frame);
                sub.setInt(inner, at.sub);
                synced = tick;
                behind = false;
                moved++;
                state.x = atlasX;
                state.y = atlasY;
                int picture = indices[at.frame];
                // Vanilla skips interpolation between identical pictures.
                state.blendOwed = interpolation != null && at.sub > 0 && picture != indices[(at.frame + 1) % indices.length];
                if (state.blendOwed) {
                    state.interpolation = interpolation;
                    state.ticker = inner;
                } else {
                    state.frameX = picture % columns * state.contents.width();
                    state.frameY = picture / columns * state.contents.height();
                    state.images = state.contents.byMipLevel;
                }
                return true;
            } catch (IllegalAccessException | RuntimeException e) {
                disable(e);
                return false;
            }
        }
    }

    static void clear() {
        for (var entry : entries.values()) entry.state.entry = null;
        entries.clear();
    }

    private static void disable(Exception e) {
        for (var entry : entries.values()) {
            if (entry.behind) entry.state.dirty = false;
        }
        clear();
        Log.warn("Animated textures: running all sprite tickers (" + e + ")");
    }

    static void load(List<TextureAtlasSprite.Ticker> tickers, int tick) {
        if (!Feature.ANIM_TEX.on()) return;
        try {
            SpriteTickers vanilla = new SpriteTickers();
            var seen = new IdentityHashMap<SpriteState, TextureAtlasSprite.Ticker>();
            for (var ticker : tickers) {
                var entry = vanilla.read(ticker, tick);
                if (entry == null) continue;
                // Two tickers cannot share a single pending upload.
                var first = seen.putIfAbsent(entry.state, ticker);
                if (first == null) entries.put(ticker, entry);
                else entries.remove(first);
            }
            for (var entry : entries.values()) entry.state.entry = entry;
        } catch (ReflectiveOperationException | RuntimeException e) {
            disable(e);
        }
    }

    static boolean skip(TextureAtlasSprite.Ticker ticker, int tick) {
        var entry = entries.get(ticker);
        return entry != null && entry.skip(tick, AnimTex.unseen(entry.state));
    }

    record Position(int frame, int sub) {
    }

    static Position advance(int frame, int sub, int[] times, long ticks) {
        long cycle = 0;
        for (int time : times) cycle += time;
        ticks %= cycle;
        while (ticks >= times[frame] - sub) {
            ticks -= times[frame] - sub;
            sub = 0;
            frame = (frame + 1) % times.length;
        }
        return new Position(frame, sub + (int) ticks);
    }
}
