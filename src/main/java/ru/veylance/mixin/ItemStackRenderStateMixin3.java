package ru.veylance.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.util.HandCosmeticReplacement;

@Mixin(value = ItemStackRenderState.class, priority = 1100)
public abstract class ItemStackRenderStateMixin3 {
    @Inject(method = "submit", at = @At("HEAD"))
    private void h8223e(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int i, int i2, int i3, CallbackInfo ci) {
        HandCosmeticReplacement.begin(this);
    }

    @Inject(method = "submit", at = @At("RETURN"))
    private void h6a463(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int i, int i2, int i3, CallbackInfo ci) {
        HandCosmeticReplacement.end();
    }
}
