package ee.vance.antimatter.replay;

import ee.vance.antimatter.core.ForeignPatches;
import ee.vance.antimatter.core.Log;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.util.List;
import java.util.Set;

/**
 * {@link HookCheck} gives up the light shortcut when any mod is in {@code LevelRenderer.getLightColor}. Two of them are known:
 * Supplementaries looks at the block state alone, which Replay compares anyway, and Ars Nouveau does nothing while its dynamic
 * lights are off, which is asked every frame. With only these two there the shortcut comes back.
 */
final class LightGate {
    private static final String ARS = "com.hollingsworth.arsnouveau.common.mixin.light.LevelRendererMixin";
    private static final String SUPPLEMENTARIES = "net.mehvahdjukaar.supplementaries.mixins.neoforge.LevelRendererMixin";
    /** 0 not asked yet, 1 only the known ones, -1 not for this session. */
    static int state;
    static boolean ars;

    private LightGate() {
    }

    /** Found by name: neither mod has to be there. */
    private static final class Dynamic {
        static final MethodHandle ON = find();

        private static MethodHandle find() {
            try {
                return MethodHandles.publicLookup().findStatic(Class.forName("com.hollingsworth.arsnouveau.common.light.LightManager"),
                        "shouldUpdateDynamicLight", MethodType.methodType(boolean.class));
            } catch (ReflectiveOperationException e) {
                throw new IllegalStateException(e);
            }
        }
    }

    static boolean known(List<ForeignPatches.Hit> hits) {
        return !hits.isEmpty() && hits.stream().allMatch(h -> h.mixin().equals(ARS) || h.mixin().equals(SUPPLEMENTARIES));
    }

    /** Before anything is replayed in a frame. True when the shortcut has changed, and nothing kept so far may be trusted. */
    static boolean changed() {
        if (state < 0) {
            return false;
        }
        boolean open = false;
        try {
            if (state == 0) {
                state = -1;
                if (HookCheck.lightShortcut) {
                    return false;
                }
                List<ForeignPatches.Hit> hits = ForeignPatches.hits("net.minecraft.client.renderer.LevelRenderer", Set.of("getLightColor"));
                if (!known(hits)) {
                    return false;
                }
                ars = hits.stream().anyMatch(h -> h.mixin().equals(ARS));
                state = 1;
                Log.info("Replay: the changes to LevelRenderer.getLightColor are known, block entity light is only looked up while dynamic lights are on");
            }
            open = !ars || !(boolean) Dynamic.ON.invokeExact();
        } catch (Throwable t) {
            state = -1;
            Log.warn("Replay: dynamic lights cannot be asked, block entity light is looked up every frame (" + t + ")");
        }
        if (open == HookCheck.lightShortcut) {
            return false;
        }
        HookCheck.lightShortcut = open;
        return true;
    }
}
