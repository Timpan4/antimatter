package ee.vance.antimatter.mixin.animtex;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import ee.vance.antimatter.animtex.AnimTex;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.ModelState;
import net.minecraft.client.resources.model.UnbakedModel;
import org.spongepowered.asm.mixin.Mixin;

import java.util.function.Function;

/** While a model is baked, the quad builders of NeoForge and some mods read UVs as vanilla's does. Optional: without it those sprites always animate. */
@Mixin(targets = "net.minecraft.client.resources.model.ModelBakery$ModelBakerImpl")
abstract class ModelBakerAnimMixin {
    @WrapMethod(method = "bakeUncached(Lnet/minecraft/client/resources/model/UnbakedModel;Lnet/minecraft/client/resources/model/ModelState;Ljava/util/function/Function;)Lnet/minecraft/client/resources/model/BakedModel;", require = 0)
    private BakedModel antimatter$model(UnbakedModel model, ModelState state, Function<Material, TextureAtlasSprite> sprites, Operation<BakedModel> original) {
        AnimTex.model(true);
        try {
            return original.call(model, state, sprites);
        } finally {
            AnimTex.model(false);
        }
    }
}
