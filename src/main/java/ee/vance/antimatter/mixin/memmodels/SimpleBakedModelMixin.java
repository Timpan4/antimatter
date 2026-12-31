package ee.vance.antimatter.mixin.memmodels;

import ee.vance.antimatter.core.Feature;
import ee.vance.antimatter.core.Guard;
import ee.vance.antimatter.memory.ModelShare;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.resources.model.SimpleBakedModel;
import net.minecraft.core.Direction;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;
import java.util.Map;

/** A finished simple model: face lists trimmed, quad vertex arrays shared (ModelShare). */
@Mixin(SimpleBakedModel.class)
public abstract class SimpleBakedModelMixin {
    @Shadow
    @Final
    @Mutable
    protected List<BakedQuad> unculledFaces;
    @Shadow
    @Final
    @Mutable
    protected Map<Direction, List<BakedQuad>> culledFaces;

    @Inject(method = "<init>(Ljava/util/List;Ljava/util/Map;ZZZLnet/minecraft/client/renderer/texture/TextureAtlasSprite;Lnet/minecraft/client/renderer/block/model/ItemTransforms;Lnet/minecraft/client/renderer/block/model/ItemOverrides;Lnet/neoforged/neoforge/client/RenderTypeGroup;)V", at = @At("RETURN"))
    private void antimatter$share(CallbackInfo ci) {
        if (!Feature.MEM_MODELS.on() || (Object) this.getClass() != SimpleBakedModel.class) {
            return;
        }
        try {
            this.unculledFaces = ModelShare.compact(this.unculledFaces);
            this.culledFaces = ModelShare.faces(this.culledFaces);
        } catch (Throwable t) {
            Guard.fail(Feature.MEM_MODELS, t);
        }
    }
}
