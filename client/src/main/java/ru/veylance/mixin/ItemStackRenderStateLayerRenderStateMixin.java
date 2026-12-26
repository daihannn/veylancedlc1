package ru.veylance.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.util.HandCosmeticReplacement;

@Mixin(targets = "net.minecraft.client.renderer.item.ItemStackRenderState$LayerRenderState")
public abstract class ItemStackRenderStateLayerRenderStateMixin {
    @Inject(
        method = "submit",
        at = @At(
            value = "INVOKE",
            shift = Shift.AFTER,
            target = "Lnet/minecraft/client/renderer/item/ItemStackRenderState$LayerRenderState;applyTransform(Lcom/mojang/blaze3d/vertex/PoseStack$Pose;)V"
        ),
        cancellable = true
    )
    private void h4145b(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int i, int i2, int i3, CallbackInfo ci) {
        if (HandCosmeticReplacement.replaceLayer(poseStack, submitNodeCollector, i)) {
            poseStack.popPose();
            ci.cancel();
        }

    }
}
