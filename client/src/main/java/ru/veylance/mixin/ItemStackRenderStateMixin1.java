package ru.veylance.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.cosmetic.KnifeCosmeticRenderer;

@Mixin(ItemStackRenderState.class)
public abstract class ItemStackRenderStateMixin1 {
    @Inject(method = "submit", at = @At("HEAD"), cancellable = true)
    private void had79d(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int i, int i2, int i3, CallbackInfo ci) {
        if (KnifeCosmeticRenderer.submitThirdPersonItem(this, poseStack, submitNodeCollector, i)) {
            ci.cancel();
        }

    }
}
