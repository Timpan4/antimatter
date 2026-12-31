package ee.vance.antimatter.quad;

import ee.vance.antimatter.core.ForeignPatches;
import me.decce.gnetum.Gnetum;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.core.Direction;
import org.junit.jupiter.api.AfterEach;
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

    @AfterEach
    void reset() {
        ItemHooks.unknown(List.of());
        Gnetum.rendering = false;
    }

    @Test
    void anotherHandlerOfAKnownModIsStillUnknown() {
        assertNull(ItemHooks.unknown(List.of()));
        assertNull(ItemHooks.unknown(List.of(FUSION, GNETUM)));
        assertNotNull(ItemHooks.unknown(List.of(FUSION, hit("com.supermartijn642.fusion.mixin.ItemRendererMixin", "other"))));
        assertNotNull(ItemHooks.unknown(List.of(hit("a.B", "renderQuadList"))));
    }

    @Test
    void fusionsOwnTintGoesTheUsualWay() {
        List<BakedQuad> plain = List.of(quad(-1), quad(0)), own = List.of(quad(-1), quad(39216));
        assertFalse(ItemHooks.concerned(own), "without Fusion the number means nothing");
        ItemHooks.unknown(List.of(FUSION));
        assertFalse(ItemHooks.concerned(plain));
        assertTrue(ItemHooks.concerned(own));
    }

    @Test
    void gnetumOnlyWhileItDraws() {
        ItemHooks.unknown(List.of(GNETUM));
        assertFalse(ItemHooks.concerned(List.of(quad(0))));
        Gnetum.rendering = true;
        assertTrue(ItemHooks.concerned(List.of(quad(0))));
        ItemHooks.unknown(List.of(FUSION));
        assertFalse(ItemHooks.concerned(List.of(quad(0))));
    }
}
