package ee.vance.antimatter.quad;

import ee.vance.antimatter.core.ForeignPatches;
import net.minecraft.client.renderer.block.model.BakedQuad;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.util.List;

/**
 * Known patches in {@code ItemRenderer.renderQuadList}, both at the colour lookup. Fusion's only acts on quads with a tint index of its
 * own, Gnetum's only while it draws the HUD. Lists they have a say in go through the original method.
 */
final class ItemHooks {
    static final int FUSION_TINT = 39216;
    private static final String FUSION = "com.supermartijn642.fusion.mixin.ItemRendererMixin.renderQuadList";
    private static final String GNETUM = "me.decce.gnetum.mixins.compat.ItemRendererMixin.gnetum$getColor$fixAlpha";
    static boolean fusion;
    static boolean gnetum;

    private ItemHooks() {
    }

    /** Found by name: the mod does not have to be there. */
    private static final class Hud {
        static final MethodHandle DRAWING = find();

        private static MethodHandle find() {
            try {
                return MethodHandles.publicLookup().findStaticGetter(Class.forName("me.decce.gnetum.Gnetum"), "rendering", boolean.class);
            } catch (ReflectiveOperationException e) {
                throw new IllegalStateException(e);
            }
        }

        static boolean drawing() {
            try {
                return (boolean) DRAWING.invokeExact();
            } catch (Throwable t) {
                return true;
            }
        }
    }

    /** The patches nobody here knows, as text, or null when there are none. Remembers which of the known ones are there. */
    static String unknown(List<ForeignPatches.Hit> hits) {
        fusion = gnetum = false;
        for (ForeignPatches.Hit h : hits) {
            String name = h.mixin() + "." + h.handler();
            if (name.equals(FUSION)) {
                fusion = true;
            } else if (name.equals(GNETUM)) {
                gnetum = true;
            } else {
                return ForeignPatches.text(hits);
            }
        }
        if (gnetum) {
            Hud.drawing(); // throws here, where the caller steps aside, when Gnetum has no such field
        }
        return null;
    }

    /** One of them changes how this list looks now. */
    static boolean concerned(List<BakedQuad> quads) {
        if (gnetum && Hud.drawing()) {
            return true;
        }
        if (fusion) {
            for (int i = 0, n = quads.size(); i < n; i++) {
                if (quads.get(i).getTintIndex() == FUSION_TINT) {
                    return true;
                }
            }
        }
        return false;
    }
}
