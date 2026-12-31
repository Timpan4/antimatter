package ee.vance.antimatter.client;

import ee.vance.antimatter.core.Config;
import ee.vance.antimatter.core.Log;
import ee.vance.antimatter.early.DeviceTable;
import ee.vance.antimatter.early.HardwareDefaults;
import ee.vance.antimatter.machine.Machine;
import net.minecraft.client.CloudStatus;
import net.minecraft.client.Minecraft;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.Options;
import net.minecraft.client.TextureFilteringMethod;
import net.minecraft.client.gui.screens.options.VideoSettingsScreen;
import net.minecraft.server.level.ParticleStatus;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

/**
 * The recommended video settings for this device ({@link DeviceTable}): applied once at the first start in an
 * instance, and again from the High FPS button in Video Settings. Settings
 * that cost frame time change, the frame rate limit becomes Unlimited and VSync turns off on every device; comfort and
 * gameplay settings (view bobbing, field of view, GUI scale, menu blur, chat, accessibility, sound, controls, smooth
 * lighting) and the fullscreen resolution stay as they are.
 */
public final class DeviceSettings {
    private static boolean firstStartChecked;
    /** options.txt and Antimatter keys the player changed in the early menus of this start: the first start keeps them. */
    private static final Set<String> EARLY_EDITS = new HashSet<>();

    private DeviceSettings() {
    }

    /** The row for the probed adapter, or null when the device is not recognised (no vanilla setting changes). */
    public static DeviceTable table() {
        return DeviceTable.of(Machine.gpuKind, Machine.glVendor, Machine.glRenderer,
                Machine.vramKb, Machine.THREADS, Machine.TOTAL_RAM, Machine.MAX_HEAP);
    }

    /** The class of this device in the table, for the report of the benchmark. */
    public static String row() {
        return tier().name();
    }

    /** Where the settings differ from the table's row for this device: name and value in use. */
    public static Map<String, Integer> changed(Minecraft mc) {
        Map<String, Integer> out = new TreeMap<>();
        DeviceTable t = table();
        if (t == null) return out;
        Options o = mc.options;
        differs(out, "renderDistance", o.renderDistance().get(), t.renderDistance());
        differs(out, "simulationDistance", o.simulationDistance().get(), t.simulationDistance());
        differs(out, "clouds", o.cloudStatus().get().ordinal(), t.clouds());
        differs(out, "particles", o.particles().get().ordinal(), t.particles());
        differs(out, "entityDistance", (int) Math.round(o.entityDistanceScaling().get() * 100), t.entityDistance());
        differs(out, "mipmapLevels", o.mipmapLevels().get(), t.mipmapLevels());
        differs(out, "biomeBlend", o.biomeBlendRadius().get(), t.biomeBlend());
        return out;
    }

    /** Everything is as this computer gets it by default. */
    static boolean asDefault(Minecraft mc) {
        Options o = mc.options;
        return table() != null && changed(mc).isEmpty() && o.framerateLimit().get() == DeviceTable.framerateLimit() && o.enableVsync().get() == DeviceTable.vsync();
    }

    private static void differs(Map<String, Integer> out, String name, int now, int row) {
        if (now != row) out.put(name, now);
    }

    static DeviceTable.Tier tier() {
        return DeviceTable.tier(Machine.gpuKind, HardwareDefaults.classOf(Machine.gpuKind, Machine.glVendor, Machine.glRenderer),
                Machine.glRenderer, Machine.vramKb, Machine.THREADS, Machine.TOTAL_RAM, Machine.MAX_HEAP);
    }

    /**
     * Apply the table to the game's options, return Antimatter's hardware settings to Auto, and save options.txt. Returns the names of the vanilla settings that changed.
     */
    public static List<String> apply(Minecraft mc) {
        return apply(mc, Set.of());
    }

    /** The early menus of this start: what the player changed there (options.txt and Antimatter keys). */
    public static void noteEarlyEdits(Collection<String> keys) {
        EARLY_EDITS.addAll(keys);
    }

    /** Antimatter keys that {@link Config#restoreRecommended()} returns to Auto. */
    static boolean touchesRecommended(Set<String> keep) {
        return keep.stream().anyMatch(k -> HardwareDefaults.KEYS.contains(k) || HardwareDefaults.SCALE_KEYS.contains(k)
                || k.equals(HardwareDefaults.SHADOW_KEY) || k.equals(HardwareDefaults.SHARPEN_KEY) || k.equals(HardwareDefaults.FAST_KEY)
                || k.equals(HardwareDefaults.FAR_TERRAIN_MODE_KEY) || k.equals(ee.vance.antimatter.core.Feature.FAR_TERRAIN.id));
    }

    /** As {@link #apply(Minecraft)}, leaving out the settings in {@code keep} (options.txt keys and Antimatter keys). */
    static List<String> apply(Minecraft mc, Set<String> keep) {
        Options o = mc.options;
        List<String> changed = new ArrayList<>();
        DeviceTable t = table();
        if (t != null) {
            set(keep, "renderDistance", o.renderDistance(), t.renderDistance(), "render distance", changed);
            set(keep, "simulationDistance", o.simulationDistance(), t.simulationDistance(), "simulation distance", changed);
            // The game's Fancy and Fast are groups of single options here. Improved transparency (Fabulous) is a choice the table never makes.
            boolean fancy = t.graphics() != DeviceTable.FAST;
            TextureFilteringMethod filtering = o.textureFiltering().get();
            set(keep, "cutoutLeaves", o.cutoutLeaves(), true, "see-through leaves", changed); // on every device
            // Off on every device: a second picture of the sky for the fog, 6 percent of the frames on a Meteor Lake laptop, and at noon and at sunset nobody sees it.
            set(keep, "improvedFog", o.improvedFog(), false, "improved fog", changed);
            set(keep, "improvedTransparency", o.improvedTransparency(), false, "improved transparency", changed);
            // The game's own default. RGSS reads the texture four times for every pixel, 12 percent of the frames there, for a far ground that looks the same.
            set(keep, "textureFiltering", o.textureFiltering(), TextureFilteringMethod.NONE, "texture filtering", changed);
            // The dark rim of the screen came with Fancy graphics before this version; here it is a setting of its own.
            set(keep, "vignette", o.vignette(), fancy, "vignette", changed);
            set(keep, "weatherRadius", o.weatherRadius(), fancy ? 10 : 5, "weather radius", changed);
            set(keep, "renderClouds", o.cloudStatus(), switch (t.clouds()) {
                case DeviceTable.CLOUDS_OFF -> CloudStatus.OFF;
                case DeviceTable.CLOUDS_FAST -> CloudStatus.FAST;
                default -> CloudStatus.FANCY;
            }, "clouds", changed);
            set(keep, "particles", o.particles(), switch (t.particles()) {
                case DeviceTable.PARTICLES_ALL -> ParticleStatus.ALL;
                case DeviceTable.PARTICLES_DECREASED -> ParticleStatus.DECREASED;
                default -> ParticleStatus.MINIMAL;
            }, "particles", changed);
            set(keep, "entityDistanceScaling", o.entityDistanceScaling(), t.entityDistance() / 100.0, "entity distance", changed);
            set(keep, "biomeBlendRadius", o.biomeBlendRadius(), t.biomeBlend(), "biome blend", changed);
            int mip = o.mipmapLevels().get();
            set(keep, "mipmapLevels", o.mipmapLevels(), t.mipmapLevels(), "mipmap levels", changed);
            if (o.mipmapLevels().get() != mip || o.textureFiltering().get() != filtering) {
                // Video Settings does this when it closes; here the atlases follow the new level the same way.
                VideoValues.textures(mc);
            }
        } else {   // an unrecognised device keeps the game's own values, but no default goes further than these
            set(keep, "renderDistance", o.renderDistance(), Math.min(o.renderDistance().get(), DeviceTable.MOST_RENDER_DISTANCE), "render distance", changed);
            set(keep, "simulationDistance", o.simulationDistance(), Math.min(o.simulationDistance().get(), DeviceTable.MOST_SIMULATION_DISTANCE), "simulation distance", changed);
        }
        // Every device class, recognised or not: an unlimited frame rate with VSync off.
        set(keep, "maxFps", o.framerateLimit(), DeviceTable.framerateLimit(), "max framerate", changed);
        set(keep, "enableVsync", o.enableVsync(), DeviceTable.vsync(), "VSync", changed);
        if (!touchesRecommended(keep)) Config.restoreRecommended();
        if (!"false".equals(Config.firstBoot) && !Config.overridden(Config.FIRST_BOOT_KEY)) {
            Config.set(Config.FIRST_BOOT_KEY, "done");
            Config.firstBoot = "done";
        }
        o.save();
        Goals.defaults(mc, keep);
        return changed;
    }

    private static <T> void set(Set<String> keep, String key, OptionInstance<T> option, T value, String name,
                                List<String> changed) {
        if (keep.contains(key) || Objects.equals(option.get(), value)) return;
        option.set(value);
        if (Objects.equals(option.get(), value)) changed.add(name);
    }

    /** What the log and the confirmation screen say about this device. */
    static String summary() {
        DeviceTable t = table();
        return t == null ? tier().label + ": distances and quality settings unchanged" : tier().label + ": " + t.describe();
    }

    // ------------------------------------------------------------------ first start

    /** pending (or true from the command line): apply now; done or false: never again. */
    static boolean wanted(String firstBoot, boolean safe) {
        if (safe) return false;
        if ("true".equals(firstBoot)) return true;
        return "pending".equals(firstBoot);
    }

    /** Client tick: once the adapter is known and the first load finished, apply the table if this is the first start. */
    public static void tick() {
        Minecraft mc = Minecraft.getInstance();
        Goals.tick(mc);
        if (firstStartChecked) return;
        if (!Machine.ready() || mc.gui.overlay() != null || mc.options == null) return;
        firstStartChecked = true;
        if (!Config.videoGoal.equals(ee.vance.antimatter.early.Goal.NONE)) {   // a preset was chosen in the early menus: that was the first start
            if ("pending".equals(Config.firstBoot)) Config.set(Config.FIRST_BOOT_KEY, Config.firstBoot = "done");
            return;
        }
        if (!wanted(Config.firstBoot, Config.safeMode())) {
            return;
        }
        try {
            List<String> changed = apply(mc, Set.copyOf(EARLY_EDITS));
            if (!EARLY_EDITS.isEmpty()) Log.info("First start: kept the settings changed in the early menus: " + EARLY_EDITS);
            Log.info("First start: applied recommended settings for " + summary()
                    + "; max framerate Unlimited and VSync off"
                    + (changed.isEmpty() ? "; every value was already set" : "; changed " + String.join(", ", changed)));
            if (mc.gui.screen() instanceof VideoSettingsScreen open) {
                open.resize(mc.getWindow().getGuiScaledWidth(), mc.getWindow().getGuiScaledHeight());
            }
        } catch (RuntimeException e) {
            Log.warn("First start: could not apply the recommended settings: " + e);
        }
    }

    // ------------------------------------------------------------------ Video Settings button
}
