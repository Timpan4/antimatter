package ee.vance.antimatter.quad;

import ee.vance.antimatter.core.ForeignPatches;
import me.decce.gnetum.Gnetum;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.core.Direction;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ItemHooksTest {
    private static final ForeignPatches.Hit FUSION = hit("com.supermartijn642.fusion.mixin.ItemRendererMixin", "renderQuadList");
    private static final ForeignPatches.Hit GNETUM = hit("me.decce.gnetum.mixins.compat.ItemRendererMixin", "gnetum$getColor$fixAlpha");

    private static ForeignPatches.Hit hit(String mixin, String handler) {
        return new ForeignPatches.Hit(mixin, handler, "()V", "ModifyExpressionValue", "INVOKE", "", false, false);
    }

    private static BakedQuad quad(int tint) {
        return new BakedQuad(new int[32], tint, Direction.UP, null, true);
    }

    @Test
    void unknownHandlersStillDisableTheShortcut() throws ReflectiveOperationException {
        assertNull(ItemHooks.detect(List.of(FUSION, hit(FUSION.mixin(), "other"))));
        assertNull(ItemHooks.detect(List.of(hit("a.B", "renderQuadList"))));
    }

    @Test
    void onlyFusionTintsAndGnetumsHudNeedVanilla() throws ReflectiveOperationException {
        var plain = ItemHooks.detect(List.of());
        var hooks = ItemHooks.detect(List.of(FUSION, GNETUM));
        assertFalse(plain.owns(quad(39216)));
        assertFalse(hooks.owns(quad(-1)));
        assertFalse(hooks.owns(quad(0)));
        assertTrue(hooks.owns(quad(39216)));
        assertFalse(hooks.drawingHud());
        Gnetum.rendering = true;
        try {
            assertTrue(hooks.drawingHud());
            assertFalse(plain.drawingHud());
        } finally {
            Gnetum.rendering = false;
        }
    }
}
