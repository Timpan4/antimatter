package ee.vance.antimatter.animtex;

import java.util.ArrayList;

/**
 * Render thread. Keep one entry per distinct sprite, in first-use order. A water sprite shared by hundreds
 * of sections needs only one mark per tick. A partial walk, including an unknown mesh, cannot be reused.
 */
final class VisibleSprites {
    final ArrayList<SpriteState> sprites = new ArrayList<>();
    private long stamp;
    private long changes;
    private Object list;
    private long firstChanges;
    private boolean repeatable;

    /** A second tick before the next draw can reuse the first tick's visibility if no mesh changed. */
    int ageTick(int tick, int age, boolean samePass, long published) {
        boolean repeat = samePass && age == 2 && repeatable && firstChanges == published;
        repeatable = samePass && age == 1;
        firstChanges = published;
        return repeat ? tick - 1 : tick;
    }

    boolean matches(Object visible, long stamp, long changes) {
        return list != null && list == visible && this.stamp == stamp && this.changes == changes;
    }

    void clear() {
        list = null;
        repeatable = false;
        for (int i = 0; i < sprites.size(); i++) {
            sprites.get(i).listed = false;
        }
        sprites.clear();
    }

    void add(SpriteState s) {
        if (s.listed) {
            return;
        }
        sprites.add(s);
        s.listed = true;
    }

    void complete(Object visible, long stamp, long changes) {
        this.list = visible;
        this.stamp = stamp;
        this.changes = changes;
    }
}
