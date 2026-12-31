package ee.vance.antimatter.early;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * The settings {@link Goal#GRAPHICS} may raise on one computer, from what High FPS sets there (never less) to the best that makes sense. Every step
 * has a price, as a share of the work of a frame at the lowest steps, and says how much of it one sees. The prices were measured one by
 * one on a graphics card of the middle class and on integrated graphics; a computer's own prices are learned from what a frame
 * really costs ({@link Reach}).
 */
public final class Ladder {
    /**
     * One setting. {@code live}: it changes from one frame to the next. All others rebuild the world or load textures, so they change only at the
     * start, in menus and before a world is joined.
     *
     * @param cpu   and {@code gpu}: the price of each value as a share of the work at the lowest values
     * @param pixel not null: the share of the pixels that are drawn, and the graphics card's work goes with it
     * @param sight how much better the picture is with it, 0 for the first
     */
    public record Knob(String key, boolean live, String[] values, double[] cpu, double[] gpu, double[] pixel, double[] sight, int whole) {
        public Knob(String key, boolean live, String[] values, double[] cpu, double[] gpu, double[] pixel, double[] sight) {
            this(key, live, values, cpu, gpu, pixel, sight, Integer.MAX_VALUE);
        }

        /**
         * Whether one goes from one step to the other from one frame to the next. Fast Rendering off is another set of programs than any of its sizes
         * ({@code whole}: the step from which on it is off).
         */
        public boolean smooth(int from, int to) {
            return live && (from >= whole) == (to >= whole);
        }

        /** Whether one step down from here means another set of programs for a pack: made beside the frames, and then one late frame. */
        public boolean programs(int from) {
            return slow() || key.equals("shaders.shadowQuality") || from == whole;
        }

        /** The quality of a pack: seen by everybody when it changes, and made for seconds. */
        public boolean slow() {
            return key.startsWith(Goal.PACK);
        }

        public int of(String value) {
            for (int i = 0; i < values.length; i++) if (values[i].equals(value)) return i;
            return -1;
        }
    }

    public final List<Knob> knobs = new ArrayList<>();
    /** What has one value for this goal, whatever it costs. */
    public final Map<String, String> fixed = new LinkedHashMap<>();
    /** How much of the graphics card's work goes with the number of pixels. */
    public final double pixels;

    /**
     * @param row    what High FPS sets on this computer, null when the graphics device is not known
     * @param modern 26.4.1, where Fancy is several settings
     * @param pack   a shader pack draws
     * @param land   Distant Land is on: it shows what lies behind the chunks, so they need not go as far
     * @param scale  the render scale High FPS has here, in percent; with a pack the one for packs
     * @param fast   Fast Rendering draws packs here
     */
    public Ladder(DeviceTable row, boolean modern, boolean pack, boolean land, long heap, int scale, boolean fast) {
        this(row, modern, pack, land, heap, scale, fast, null);
    }

    /** @param ours the name of the pack that draws, if it is one of ours with levels of quality, or null */
    public Ladder(DeviceTable row, boolean modern, boolean pack, boolean land, long heap, int scale, boolean fast, String ours) {
        boolean card = row != null && (row.tier() == DeviceTable.Tier.DISCRETE_HIGH || row.tier() == DeviceTable.Tier.DISCRETE || row.tier() == DeviceTable.Tier.IGPU_HIGH);
        int least = row == null ? 8 : row.renderDistance(), most = land ? Math.max(least, 16) : 32;
        // The chunks themselves have to fit into the game's memory.
        most = Math.min(most, heap <= 0 || heap < 2L << 30 ? least : heap < 3L << 30 ? Math.max(least, 12) : heap < 5L << 30 ? 20 : heap < 7L << 30 ? 26 : 32);
        double area = card ? .0012 : .0025;
        List<String> d = new ArrayList<>();
        for (int r = least; r <= most; r += 2) d.add(Integer.toString(r));
        double[] price = new double[d.size()], sight = new double[d.size()];
        for (int i = 0; i < price.length; i++) {
            int r = least + 2 * i;
            price[i] = area * (r * r - least * least);
            // Every chunk further is worth less than the one before: what is far is small.
            sight[i] = (land ? .5 : 1) * 60 * (Math.log(r) - Math.log(least));
        }
        knobs.add(new Knob("renderDistance", false, d.toArray(new String[0]), price, price, null, sight));
        int least2 = Math.min(row == null ? 8 : row.simulationDistance(), DeviceTable.MOST_SIMULATION_DISTANCE);
        fixed.put("simulationDistance", Integer.toString(card ? DeviceTable.MOST_SIMULATION_DISTANCE : least2));
        fixed.put("maxFps", "260");
        fixed.put("enableVsync", "true");
        fixed.put("mipmapLevels", "4");
        fixed.put("entityShadows", "true");
        if (modern) {
            fixed.put("cutoutLeaves", "true");
            fixed.put("vignette", "true");
            fixed.put("weatherRadius", "10");
            knobs.add(new Knob("textureFiltering", false, new String[]{"NONE", "RGSS"}, new double[]{0, 0}, card ? new double[]{0, .21} : new double[]{0, .13}, null, new double[]{0, 14}));
            if (!pack) knobs.add(new Knob("improvedFog", true, new String[]{"false", "true"}, new double[]{0, 0}, new double[]{0, .067}, null, new double[]{0, 6}));
        } else {
            boolean plain = row != null && row.graphics() == DeviceTable.FAST;
            if (plain) knobs.add(new Knob("graphicsMode", false, new String[]{"FAST", "FANCY"}, new double[]{0, .02}, new double[]{0, .08}, null, new double[]{0, 22}));
            else fixed.put("graphicsMode", "FANCY");
        }
        int clouds = row == null ? 1 : row.clouds();
        String[] c = {"OFF", "FAST", "FANCY"};
        double[] cg = {0, card ? .023 : .049, card ? .031 : .075}, cs = {0, 12, 18};
        if (clouds < 2) knobs.add(new Knob("renderClouds", true, java.util.Arrays.copyOfRange(c, clouds, 3), new double[3 - clouds], less(cg, clouds), null, less(cs, clouds)));
        else fixed.put("renderClouds", "FANCY");
        if (row != null && row.particles() != DeviceTable.PARTICLES_ALL) knobs.add(new Knob("particles", true, new String[]{"DECREASED", "ALL"}, new double[]{0, .02}, new double[]{0, .02}, null, new double[]{0, 7}));
        else fixed.put("particles", "ALL");
        knobs.add(new Knob("entityDistanceScaling", true, new String[]{"1.0", "1.25", "1.5"}, new double[]{0, .02, .045}, new double[]{0, .01, .025}, null, new double[]{0, 2, 3.5}));
        int blend = row == null ? 2 : row.biomeBlend();
        // It costs nothing in a frame, only when chunks are built.
        fixed.put("biomeBlendRadius", Integer.toString(card ? 5 : Math.max(blend, 2)));
        pixels = ours != null ? .4 : pack ? .85 : card ? .45 : .6;
        if (pack && fast) {
            fixed.put("render.scale", "auto");
            // A pack draws a part of the width and height, put together to the full size.
            knobs.add(new Knob("shaders.fastRendering", true, new String[]{"50", "58", "67", "off"}, new double[4], new double[4], new double[]{.25, .336, .449, 1}, new double[]{0, 14, 24, 40}, 3));
        } else {
            List<String> v = new ArrayList<>(List.of("auto"));
            List<Double> part = new ArrayList<>(List.of(scale >= 100 ? 1. : scale * scale / 1e4)), seen = new ArrayList<>(List.of(0.));
            for (int p : new int[]{66, 75, 90, 100}) {
                if (p <= scale) continue;
                v.add(p == 100 ? "off" : Integer.toString(p));
                part.add(p * p / 1e4);
                seen.add(1.2 * (p - scale));
            }
            // On most graphics cards all pixels are drawn whatever the goal is.
            if (v.size() == 1) fixed.put("render.scale", "auto");
            else knobs.add(new Knob("render.scale", true, v.toArray(new String[0]), new double[v.size()], new double[v.size()], part.stream().mapToDouble(x -> x).toArray(), seen.stream().mapToDouble(x -> x).toArray()));
        }
        // Low has no shadows of the sun and no light in the air: the largest step of all. High is the same picture with finer clouds and reflections.
        // This, the size of the shadows and Fast Rendering off mean another set of programs. It is made beside the frames, but the change itself costs one
        // late frame (measured: 8 to 19 ms on 26.4.1, 11 to 40 on 1.21.1), so it waits for a menu or the next world.
        if (pack && ours != null) knobs.add(new Knob(Goal.PACK + ours, false, new String[]{"low", "medium", "high"}, new double[]{0, .1, .3}, new double[]{0, .35, .7}, null, new double[]{0, 60, 65}));
        if (pack) knobs.add(new Knob("shaders.shadowQuality", false, new String[]{"auto", "off"}, new double[2], new double[]{0, .12}, null, new double[]{0, 13}));
    }

    private static double[] less(double[] all, int from) {
        double[] out = new double[all.length - from];
        for (int i = 0; i < out.length; i++) out[i] = all[from + i] - all[from];
        return out;
    }

    /** The work of the processor (0) or the graphics card (1) at these steps, as a multiple of the lowest ones. */
    public double work(int[] at, int side) {
        double sum = 1, share = 1;
        for (int i = 0; i < at.length; i++) {
            Knob k = knobs.get(i);
            sum += (side == 0 ? k.cpu : k.gpu)[at[i]];
            if (side == 1 && k.pixel != null) share = 1 - pixels + pixels * k.pixel[at[i]];
        }
        return sum * share;
    }

    /**
     * The best picture for a budget: one step after the other, always the one that shows the most for what it costs.
     *
     * @param base   the work of a frame at the lowest steps, processor and graphics card, in milliseconds
     * @param budget the milliseconds a frame may take
     * @param held   steps that stay as they are, by the place of the setting, or null
     */
    public int[] plan(double[] base, double budget, int[] held, Set<Integer> mayMove) {
        int[] at = new int[knobs.size()];
        for (int i = 0; i < at.length; i++) if (mayMove != null && !mayMove.contains(i)) at[i] = held[i];
        while (true) {
            int best = -1;
            double most = 0, now = Math.max(base[0] * work(at, 0), base[1] * work(at, 1));
            for (int i = 0; i < at.length; i++) {
                Knob k = knobs.get(i);
                if (mayMove != null && !mayMove.contains(i) || at[i] + 1 >= k.values.length) continue;
                at[i]++;
                double cost = Math.max(base[0] * work(at, 0), base[1] * work(at, 1));
                at[i]--;
                if (cost > budget) continue;
                double worth = (k.sight[at[i] + 1] - k.sight[at[i]]) / (Math.max(0, cost - now) + budget * .002);
                if (worth > most) {
                    most = worth;
                    best = i;
                }
            }
            if (best < 0) return at;
            at[best]++;
        }
    }

    /**
     * The first picture on a computer nobody has measured, from what a frame may cost there. What cannot go down again while somebody plays is not
     * raised on an estimate: the whole picture of a pack, its best level and its largest shadows wait for real numbers.
     */
    public int[] first(double[] guess, double budget) {
        int[] at = plan(guess, budget, null, null);
        for (int i = 0; i < at.length; i++) {
            Knob k = knobs.get(i);
            if (k.whole < k.values.length) at[i] = Math.min(at[i], k.whole - 1);
            if (k.slow()) at[i] = Math.min(at[i], 1);
            if (k.key.equals("shaders.shadowQuality")) at[i] = 0;
        }
        return at;
    }

    /** The values of these steps, with the fixed ones. */
    public Map<String, String> values(int[] at) {
        Map<String, String> out = new LinkedHashMap<>(fixed);
        for (int i = 0; i < at.length; i++) out.put(knobs.get(i).key, knobs.get(i).values[at[i]]);
        return out;
    }

    /**
     * What a frame at the lowest steps costs a computer nobody has measured yet, in milliseconds: processor, graphics card. By its class, from the
     * few that were measured; the graphics card's with the number of pixels.
     */
    public static double[] guess(DeviceTable.Tier tier, long windowPixels, boolean pack) {
        return guess(tier, windowPixels, pack, false);
    }

    /** @param ours one of the two packs of the add-on: they cost little more than the plain world */
    public static double[] guess(DeviceTable.Tier tier, long windowPixels, boolean pack, boolean ours) {
        double area = Math.max(.5, windowPixels / (2560. * 1440));
        double[] w = switch (tier) {
            case DISCRETE_HIGH -> new double[]{.9, .75};
            case DISCRETE, IGPU_HIGH -> new double[]{1.4, 1.5};
            case DISCRETE_LOW -> new double[]{2, 4};
            case IGPU_MID -> new double[]{2, 3.6};
            case IGPU_LOW -> new double[]{3, 8};
            case UNKNOWN -> new double[]{3, 6};
        };
        double share = pack ? .85 : .5;
        return new double[]{w[0] * (pack ? 1.3 : 1), w[1] * (ours ? 1.2 : pack ? 5 : 1) * (1 - share + share * area)};
    }
}
