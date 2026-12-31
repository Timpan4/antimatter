package ee.vance.antimatter.quad;

import ee.vance.antimatter.core.ForeignPatches;
import net.minecraft.client.renderer.block.model.BakedQuad;

import java.lang.invoke.MethodHandles;
import java.lang.invoke.VarHandle;
import java.util.List;

/** Fusion owns one tint index. Gnetum changes colours only while drawing the HUD. */
record ItemHooks(boolean fusion, VarHandle rendering) {
    static ItemHooks detect(List<ForeignPatches.Hit> hits) throws ReflectiveOperationException {
        boolean fusion = false;
        VarHandle rendering = null;
        for (var hit : hits) {
            switch (hit.mixin() + "." + hit.handler()) {
                case "com.supermartijn642.fusion.mixin.ItemRendererMixin.renderQuadList" -> fusion = true;
                case "me.decce.gnetum.mixins.compat.ItemRendererMixin.gnetum$getColor$fixAlpha" ->
                        rendering = MethodHandles.publicLookup().findStaticVarHandle(Class.forName("me.decce.gnetum.Gnetum"), "rendering", boolean.class);
                default -> {
                    return null;
                }
            }
        }
        return new ItemHooks(fusion, rendering);
    }

    boolean drawingHud() {
        return rendering != null && (boolean) rendering.getVolatile();
    }

    boolean owns(BakedQuad quad) {
        return fusion && quad.getTintIndex() == 39216;
    }
}
