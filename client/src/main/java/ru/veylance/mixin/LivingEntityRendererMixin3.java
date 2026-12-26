package ru.veylance.mixin;

import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.module.visuals.SeeInvisibleModule;

@Mixin(LivingEntityRenderer.class)
public abstract class LivingEntityRendererMixin3 {
    @Inject(
        method = "extractRenderState(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;F)V",
        at = @At("TAIL")
    )
    private void h824a4(LivingEntity living, LivingEntityRenderState livingEntityRenderState, float f, CallbackInfo ci) {
        SeeInvisibleModule.process337(living, livingEntityRenderState);
    }

    @ModifyConstant(method = "submit", constant = @Constant(intValue = 654311423))
    private int h6ca45(int i) {
        return SeeInvisibleModule.computeIndex154(i);
    }
}
