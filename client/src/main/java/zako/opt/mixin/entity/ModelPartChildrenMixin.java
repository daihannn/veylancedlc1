package zako.opt.mixin.entity;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.Collection;
import java.util.Iterator;
import java.util.Map;
import net.minecraft.client.model.geom.ModelPart;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import zako.opt.entity.PartIterator;
import zako.opt.feature.Features;

@Mixin(ModelPart.class)
public class ModelPartChildrenMixin {
    @Shadow
    @Final
    private Map<String, ModelPart> children;
    @Unique
    private PartIterator zakoopt$children;

    @WrapOperation(
        method = "render(Lcom/mojang/blaze3d/vertex/PoseStack;Lcom/mojang/blaze3d/vertex/VertexConsumer;III)V",
        at = @At(value = "INVOKE", target = "Ljava/util/Collection;iterator()Ljava/util/Iterator;")
    )
    private Iterator<ModelPart> zakoopt$children(Collection<ModelPart> values, Operation<Iterator<ModelPart>> original) {
        if (Features.FEWER_ALLOCATIONS.on && RenderSystem.isOnRenderThread()) {
            PartIterator it = this.zakoopt$children;
            if (it == null || it.parts.length != this.children.size()) {
                this.zakoopt$children = it = new PartIterator(values.toArray(new ModelPart[0]));
            }

            it.next = 0;
            return it;
        } else {
            return original.call(values);
        }
    }
}
