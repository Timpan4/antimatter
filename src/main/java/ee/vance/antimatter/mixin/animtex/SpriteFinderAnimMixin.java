package ee.vance.antimatter.mixin.animtex;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import ee.vance.antimatter.animtex.AnimTex;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Collection;
import java.util.function.Consumer;

/**
 * Applied Energistics looks sprites up by their UVs, and reads those of the whole atlas once to do so, sometimes in the middle of a
 * section's compile. That draws nothing. Only this one walk is left out: what a found sprite is used for counts as before.
 */
@Pseudo
@Mixin(targets = "appeng.thirdparty.fabric.SpriteFinderImpl", remap = false)
abstract class SpriteFinderAnimMixin {
    @WrapOperation(method = "<init>", at = @At(value = "INVOKE", target = "Ljava/util/Collection;forEach(Ljava/util/function/Consumer;)V"), require = 0)
    private void antimatter$index(Collection<?> sprites, Consumer<?> insert, Operation<Void> original) {
        AnimTex.indexing(true);
        try {
            original.call(sprites, insert);
        } finally {
            AnimTex.indexing(false);
        }
    }
}
