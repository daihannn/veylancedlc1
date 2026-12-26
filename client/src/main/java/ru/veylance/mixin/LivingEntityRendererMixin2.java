package ru.veylance.mixin;

import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.util.BlockPreviewAnimation;
import ru.veylance.client.util.ModulePreviewAnimator;

@Mixin(LivingEntityRenderer.class)
public abstract class LivingEntityRendererMixin2 {
    @Inject(
        method = "extractRenderState(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;F)V",
        at = @At("TAIL")
    )
    private void h7dbaa(LivingEntity living, LivingEntityRenderState livingEntityRenderState, float f, CallbackInfo ci) {
        ModulePreviewAnimator.INSTANCE.applyHeadLook(living, livingEntityRenderState, f);
        BlockPreviewAnimation.applyPlayerState(living, livingEntityRenderState);
    }
}
