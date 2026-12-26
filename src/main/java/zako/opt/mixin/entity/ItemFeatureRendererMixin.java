package zako.opt.mixin.entity;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import java.util.List;
import net.minecraft.client.renderer.feature.ItemFeatureRenderer;
import net.minecraft.client.renderer.feature.ItemFeatureRenderer.Submit;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import zako.opt.entity.ItemLod;

@Mixin(ItemFeatureRenderer.class)
public class ItemFeatureRendererMixin {
    @WrapOperation(
        method = {"prepareMainSubmit", "prepareOutlineSubmit"},
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/feature/ItemFeatureRenderer$Submit;quads()Ljava/util/List;")
    )
    private List<BakedQuad> zakoopt$lod(Submit submit, Operation<List<BakedQuad>> original) {
        List<BakedQuad> quads = original.call(submit);
        if (!ItemLod.applies(submit.displayContext())) {
            return quads;
        } else {
            return ItemLod.far(submit.pose().pose()) ? ItemLod.flat(quads) : quads;
        }
    }
}
