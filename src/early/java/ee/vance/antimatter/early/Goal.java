package ee.vance.antimatter.early;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * What the video settings aim for: the highest frame rate (what a first start gives), or the best graphics
 * that hold the refresh rate of the monitor. Two large buttons and a small one for the player's own settings at the very top of Video Settings, the same in the early menu and in the
 * game: here is what both show, and how they look.
 */
public final class Goal {
    /** The goal chosen last: {@link #FPS}, {@link #GRAPHICS}, {@link #CUSTOM} or "none" yet, the values it has set, "renderDistance=16;particles=ALL", and the player's own from before it. */
    public static final String KEY = "video.goal", VALUES_KEY = "video.goalValues", OWN_KEY = "video.goalOwn";
    /** Only in the early menu: a setting was changed after this preset was chosen, and which ones. */
    public static final String FROM_KEY = "video.goalFrom", AFTER_KEY = "video.goalAfter";
    public static final String NONE = "none", FPS = "fps", GRAPHICS = "graphics", CUSTOM = "custom";
    public static final String FPS_NAME = "High FPS", GRAPHICS_NAME = "Best Graphics", CUSTOM_NAME = "Custom";
    /** The buttons reach over two rows of the list, which are 25 apart. */
    public static final int HEIGHT = 42, ROW = VideoTabs.ROW;
    /** Two wide buttons and a small one, with the room between them: as wide as the rows below. */
    public static final int WIDTH = 120, SMALL = 60, BETWEEN = 5;
    public static final String FPS_HELP = "High FPS while still making the game look as good as it can.";
    public static final String GRAPHICS_HELP = "Matches your monitor's refresh rate and keeps your settings as high as possible while you play.";

    public static final String CUSTOM_HELP = "Your own settings.";
    /** The buttons from the left. */
    public static final List<String> ALL = List.of(FPS, GRAPHICS, CUSTOM);
    /** Every setting that belongs to a preset, by its name in the files. Changed by the player it means {@link #CUSTOM}. Nothing else does: brightness, the window, Distant Land. */
    public static final Set<String> OWNED = Set.of("renderDistance", "simulationDistance", "graphicsMode", "graphicsPreset", "renderClouds", "particles", "entityDistanceScaling", "biomeBlendRadius",
            "mipmapLevels", "entityShadows", "maxFps", "enableVsync", "textureFiltering", "improvedFog", "cutoutLeaves", "vignette", "weatherRadius", HardwareDefaults.SCALE_KEY, HardwareDefaults.SCALE_MODE_KEY,
            HardwareDefaults.SHADOW_KEY, HardwareDefaults.FAST_KEY, HardwareDefaults.SHARPEN_KEY, "terrain.farTerrain", HardwareDefaults.FAR_TERRAIN_MODE_KEY);

    private Goal() {
    }

    /** The quality of a pack of ours, with the name of the pack behind it. */
    public static final String PACK = "shaders.quality.";

    public static int width(String goal) {
        return goal.equals(CUSTOM) ? SMALL : WIDTH;
    }

    /** A row of the list puts its controls 160 apart: how far this button moves from there. */
    public static int shift(String goal) {
        return ALL.indexOf(goal) * (WIDTH + BETWEEN - 160);
    }

    public static String name(String goal) {
        return goal.equals(GRAPHICS) ? GRAPHICS_NAME : goal.equals(FPS) ? FPS_NAME : CUSTOM_NAME;
    }

    public static String help(String goal) {
        return goal.equals(GRAPHICS) ? GRAPHICS_HELP : goal.equals(FPS) ? FPS_HELP : CUSTOM_HELP;
    }

    public static boolean matches(String query) {
        return !query.isEmpty() && "presets custom own high fps highest fps best graphics frame rate quality vsync refresh rate goal mode performance restore recommended settings hardware automatic defaults for this device".contains(query);
    }

    /** "a=1;b=2" and back. A value may hold anything but a semicolon. */
    public static Map<String, String> values(String text) {
        Map<String, String> out = new LinkedHashMap<>();
        for (String s : text.split(";")) {
            int at = s.indexOf('=');
            if (at > 0) out.put(s.substring(0, at), s.substring(at + 1));
        }
        return out;
    }

    public static String text(Map<String, String> values) {
        StringBuilder s = new StringBuilder();
        values.forEach((k, v) -> s.append(s.isEmpty() ? "" : ";").append(k).append('=').append(v));
        return s.toString();
    }

    /** One of the buttons. The one that counts is lit like the open tab. The words of all three have the same size. */
    public static void button(Glow.Canvas c, Glow.State s, float x, float y, float w, float h, String goal, boolean chosen, boolean hot) {
        float k = Math.min(1.5f, (WIDTH - 34f) / c.width(GRAPHICS_NAME));
        Glow.goal(c, s, x, y, w, h, name(goal), goal.equals(GRAPHICS) ? "cube" : goal.equals(FPS) ? "gauge" : null, k, chosen, hot);
    }
}
