package zako.opt.mixin.entity;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.List;
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.feature.FeatureFrameContext;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer.Submit;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.util.Exceptions;
import zako.opt.entity.AnimFreeze;
import zako.opt.entity.ParallelModelHook;
import zako.opt.entity.StateEntity;
import zako.opt.feature.Features;

@Mixin(ModelFeatureRenderer.class)
public class ModelFeatureRendererMixin {
    @Inject(method = "buildGroup", at = @At("HEAD"), cancellable = true)
    private void zakoopt$parallel(FeatureFrameContext context, List<Submit<?>> submits, CallbackInfo ci) {
        try {
            if (ParallelModelHook.buildGroup((ModelFeatureRenderer)(Object)this, submits)) {
                ci.cancel();
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    @WrapOperation(
        method = "prepareModel",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/model/Model;renderToBuffer(Lcom/mojang/blaze3d/vertex/PoseStack;Lcom/mojang/blaze3d/vertex/VertexConsumer;III)V"
        )
    )
    private void zakoopt$frozenAnimation(
        Model<?> model, PoseStack poseStack, VertexConsumer consumer, int light, int overlay, int color, Operation<Void> original, Submit<?> submit
    ) {
        if (Features.ENTITY_ANIM_FREEZE.on && submit.sheetedDecalPose() == null && submit.state() instanceof EntityRenderState state) {
            Entity entity = ((StateEntity)state).zakoopt$entity();
            if (entity != null
                && AnimFreeze.render(
                    entity,
                    model,
                    submit.renderType(),
                    null,
                    poseStack.last().pose(),
                    consumer,
                    target -> original.call(model, poseStack, target, light, overlay, color)
                )) {
                return;
            }
        }

        original.call(model, poseStack, consumer, light, overlay, color);
    }
}
