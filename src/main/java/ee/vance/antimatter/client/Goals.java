package ee.vance.antimatter.client;

import ee.vance.antimatter.api.PackLevels;
import ee.vance.antimatter.core.Config;
import ee.vance.antimatter.core.Feature;
import ee.vance.antimatter.core.Live;
import ee.vance.antimatter.core.Log;
import ee.vance.antimatter.early.Goal;
import ee.vance.antimatter.early.HardwareDefaults;
import ee.vance.antimatter.early.Ladder;
import ee.vance.antimatter.early.Presets;
import ee.vance.antimatter.machine.Machine;
import net.minecraft.client.Minecraft;

import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** The presets of Video Settings at work: {@link Presets} knows which one counts, this class reads and sets the settings. */
public final class Goals {
    private static Presets presets;
    private static boolean started;

    private Goals() {
    }

    private static Presets presets() {
        if (presets == null) presets = new Presets(Config.videoGoal, Config.videoGoalValues, Config.videoGoalOwn);
        return presets;
    }

    /** The preset whose button is lit. */
    public static String chosen(Minecraft mc) {
        return presets().lit(defaults(mc));
    }

    static boolean graphics() {
        return presets().goal().equals(Goal.GRAPHICS);
    }

    /** Best Graphics itself has set something. */
    static void adjusted(Map<String, String> values) {
        values.forEach(presets()::adjusted);
        Config.videoGoalValues = presets().values();
    }

    static Map<String, String> now(Minecraft mc) {
        Map<String, String> out = new LinkedHashMap<>();
        VideoValues.all(mc).forEach((k, v) -> out.put(k, v.get().get()));
        return out;
    }

    /** Settings High FPS returns to Auto that have no place in {@link VideoValues}. */
    private static Map<String, String> autos() {
        Map<String, String> m = new LinkedHashMap<>();
        m.put(HardwareDefaults.SHARPEN_KEY, Config.sharpenMode);
        m.put(HardwareDefaults.FAR_TERRAIN_MODE_KEY, Config.fileValue(Feature.FAR_TERRAIN) ? Config.farTerrainMode : "full");
        return m;
    }

    /** All that a click on High FPS changes, for the way back: also the capes. Distant Land is a matter of its own, no preset touches it. */
    private static Map<String, String> all(Minecraft mc) {
        Map<String, String> m = now(mc);
        m.putAll(autos());
        m.put(Feature.CAPE_PHYSICS.id, String.valueOf(Config.fileValue(Feature.CAPE_PHYSICS)));
        for (Feature f : Feature.values()) if (HardwareDefaults.KEYS.contains(f.id)) m.put(f.id, String.valueOf(Config.fileValue(f)));
        return m;
    }

    /** Whether everything is as this computer gets it, also the quality of our own packs. */
    private static boolean defaults(Minecraft mc) {
        if (!DeviceSettings.asDefault(mc)) return false;
        var packs = PackLevels.source();
        if (packs != null) for (var e : packs.chosen().entrySet()) if (!e.getValue().equals(packs.standard(e.getKey()))) return false;
        return true;
    }

    /** One click. */
    public static void choose(Minecraft mc, String goal) {
        boolean defaults = defaults(mc);
        if (goal.equals(Goal.CUSTOM)) {
            Map<String, String> back = presets().custom(defaults);
            save();
            if (!back.isEmpty()) set(mc, back);
        } else {
            Map<String, String> before = now(mc);
            presets().leave(all(mc), defaults);
            if (goal.equals(Goal.GRAPHICS)) {
                presets().took(goal, Map.of());
                Reaching.chosen(mc);
                VideoValues.settle(mc, before);
            } else {
                DeviceSettings.apply(mc);
                var packs = PackLevels.source();
                if (packs != null) for (String p : packs.chosen().keySet()) packs.choose(p, packs.standard(p));
                took(mc);
            }
            save();
        }
        if (!graphics()) Reaching.forget();
        Log.info("Video Settings: " + Goal.name(goal) + "; " + Goal.text(now(mc)));
    }

    private static void took(Minecraft mc) {
        Map<String, String> values = now(mc);
        values.putAll(autos());
        presets().took(Goal.FPS, values);
    }

    /** The player's own settings again, those that differ. */
    private static void set(Minecraft mc, Map<String, String> back) {
        Map<String, String> was = now(mc), is = all(mc), rest = new LinkedHashMap<>();
        var values = VideoValues.all(mc);
        back.forEach((k, v) -> {
            if (v.equals(is.get(k)) || !is.containsKey(k)) return;
            if (values.containsKey(k)) values.get(k).set().accept(v);
            else rest.put(k, v);
        });
        String capes = rest.remove(Feature.CAPE_PHYSICS.id);
        if (capes != null) Live.choose(List.of(Feature.CAPE_PHYSICS), Boolean.parseBoolean(capes));
        StartupVideo.apply(rest);
        VideoValues.settle(mc, was);
    }

    /** What was changed in the menus from before the game was there, and still has to be set. */
    public record Edits(Map<String, String> video, Map<String, String> options) {
    }

    /** A preset chosen there comes first. Of its settings only those stay that were changed after it, and then they are the player's own. */
    public static Edits early(Map<String, String> video, Map<String, String> options) {
        Minecraft mc = Minecraft.getInstance();
        String goal = video.get(Goal.KEY), from = video.get(Goal.FROM_KEY);
        if (goal == null) return new Edits(video, options);
        Set<String> after = new HashSet<>();
        if (from != null) {
            after.addAll(List.of(video.getOrDefault(Goal.AFTER_KEY, "").split(",")));
            if (!from.equals(presets().goal())) choose(mc, from);
            presets().stop();
            save();
        } else choose(mc, goal);
        if (goal.equals(Goal.CUSTOM) && from == null) return new Edits(video, options);
        return new Edits(left(video, after), left(options, after));
    }

    private static Map<String, String> left(Map<String, String> edits, Set<String> after) {
        Map<String, String> out = new LinkedHashMap<>(edits);
        out.keySet().removeIf(k -> Goal.OWNED.contains(k) && !after.contains(k));
        return out;
    }

    /** The first start has set this computer's defaults, all but what the player had already changed in the early menu. */
    static void defaults(Minecraft mc, Set<String> kept) {
        took(mc);
        if (kept.stream().anyMatch(Goal.OWNED::contains)) presets().stop();
        save();
    }

    static void save() {
        Config.videoGoal = presets().goal();
        Config.videoGoalValues = presets().values();
        Config.videoGoalOwn = presets().own();
        Config.set(Goal.KEY, Config.videoGoal);
        Config.set(Goal.VALUES_KEY, Config.videoGoalValues);
        Config.set(Goal.OWN_KEY, Config.videoGoalOwn);
    }

    /** Once a tick. A setting of the preset that the player has changed: from now on all of them are the player's own. */
    public static void tick(Minecraft mc) {
        if (Presets.preset(presets().goal()) && !Config.safeMode()) {
            Map<String, String> now = now(mc);
            now.putAll(autos());
            if (!started) presets().start(now);
            String key = presets().changed(now);
            if (key != null) {
                save();
                Reaching.forget();
                Log.info("Video Settings: Custom, because " + key + " was changed to " + now.get(key));
            }
        }
        started = true;
        Reaching.tick(mc);
    }

    /** What may be raised on this computer now. */
    static Ladder ladder(Minecraft mc) {
        boolean pack = Reaching.pack();
        var recommended = Config.hardware();
        return new Ladder(DeviceSettings.table(), VideoValues.MODERN, pack, Config.fileValue(Feature.DISTANT_LAND), Machine.MAX_HEAP,
                pack ? recommended.packScale() : recommended.worldScale(), pack && FastRenderingOption.there(), pack ? Reaching.ours() : null);
    }
}
