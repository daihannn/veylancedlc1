package ru.veylance.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.FirstPersonHandsAndItemsRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.level.FirstPersonHandsAndItemsRenderState;
import net.minecraft.client.renderer.state.level.PlayerRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.cosmetic.KnifeCosmeticRenderer;

@Mixin(FirstPersonHandsAndItemsRenderer.class)
public abstract class FirstPersonHandsAndItemsRendererMixin6 {
    @Inject(method = "submitHandsWithItems", at = @At("HEAD"))
    private void hcf92a(
        float f, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, PlayerRenderState playerRenderState, FirstPersonHandsAndItemsRenderState firstPersonHandsAndItemsRenderState, CallbackInfo ci
    ) {
        KnifeCosmeticRenderer.beginHandSubmission(firstPersonHandsAndItemsRenderState.mainHandRenderState, firstPersonHandsAndItemsRenderState.offHandRenderState);
    }

    @Inject(method = "submitHandsWithItems", at = @At("RETURN"))
    private void he60dd(
        float f, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, PlayerRenderState playerRenderState, FirstPersonHandsAndItemsRenderState firstPersonHandsAndItemsRenderState, CallbackInfo ci
    ) {
        KnifeCosmeticRenderer.endHandSubmission();
    }
}
