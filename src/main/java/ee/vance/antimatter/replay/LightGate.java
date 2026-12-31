package ee.vance.antimatter.replay;

import ee.vance.antimatter.core.ForeignPatches;
import ee.vance.antimatter.core.Log;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.util.List;
import java.util.Set;

/** Supplementaries reads block state, already compared by Replay. Ars Nouveau also needs a live light check. */
final class LightGate {
    private static final String ARS = "com.hollingsworth.arsnouveau.common.mixin.light.LevelRendererMixin";
    private static final String SUPPLEMENTARIES = "net.mehvahdjukaar.supplementaries.mixins.neoforge.LevelRendererMixin";
    private boolean checked;
    private MethodHandle dynamic;

    void detect(List<ForeignPatches.Hit> hits) throws ReflectiveOperationException {
        checked = true;
        if (hits.isEmpty()) return;
        boolean ars = false;
        for (var hit : hits) {
            if (hit.kind().equals("unreadable")) return;
            if (hit.mixin().equals(ARS)) ars = true;
            else if (!hit.mixin().equals(SUPPLEMENTARIES)) return;
        }
        if (ars) {
            dynamic = MethodHandles.publicLookup().findStatic(Class.forName("com.hollingsworth.arsnouveau.common.light.LightManager"),
                    "shouldUpdateDynamicLight", MethodType.methodType(boolean.class));
        } else {
            HookCheck.lightShortcut = true;
        }
    }

    /** Invalidate the cache on either transition, including a failed light query. */
    boolean changed() {
        boolean before = HookCheck.lightShortcut;
        try {
            if (!checked) {
                if (before) checked = true;
                else detect(ForeignPatches.hits("net.minecraft.client.renderer.LevelRenderer", Set.of("getLightColor")));
            }
            if (dynamic != null) HookCheck.lightShortcut = !(boolean) dynamic.invokeExact();
        } catch (Throwable t) {
            checked = true;
            dynamic = null;
            HookCheck.lightShortcut = false;
            Log.warn("Replay: checking block entity light every frame (" + t + ")");
        }
        return before != HookCheck.lightShortcut;
    }
}
