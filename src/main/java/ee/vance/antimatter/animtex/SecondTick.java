package ee.vance.antimatter.animtex;

/**
 * Two ticks in one frame: the second has no terrain pass of its own behind it, so nothing would be known about what is
 * visible and every sprite would upload. Nothing was drawn between the two, so what the first one knew still holds,
 * once, as long as no section got another mesh. The animation itself advances as always.
 */
final class SecondTick {
    private int firstTick;
    private int firstPass;
    private long firstChanges;
    private boolean ready;
    /** This tick goes by what the one before knew. */
    boolean repeat;

    void reset() {
        ready = repeat = false;
    }

    /**
     * @param known    the terrain of the last frame is known by itself
     * @param eligible in a world, whose last pass was marked and in which nothing unknown was seen lately
     */
    void begin(int tick, int pass, long changes, boolean known, boolean eligible) {
        repeat = eligible && !known && ready && tick - firstTick == 1 && pass == firstPass && changes == firstChanges;
        ready = known && eligible;
        if (ready) {
            firstTick = tick;
            firstPass = pass;
            firstChanges = changes;
        }
    }

    /** The tick a sprite's age is counted to: what the last frame drew is as young as it was in the first tick. */
    int ageTick(int tick) {
        return repeat ? tick - 1 : tick;
    }
}
