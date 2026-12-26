package ru.veylance.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.module.misc.FPSBoosterModule;

@Mixin(EntityRenderer.class)
public abstract class EntityRendererMixin1 {
    @WrapOperation(
        method = "shouldRender",
        at = @At(value = "INVOKE", ordinal = 0, target = "Lnet/minecraft/client/renderer/culling/Frustum;isVisible(Lnet/minecraft/world/phys/AABB;)Z")
    )
    private boolean hec5f9(
        Frustum frustum,
        AABB aABB,
        Operation<Boolean> op,
        @Local(argsOnly = true) Entity entity2,
        @Local(argsOnly = true, ordinal = 0) double d,
        @Local(argsOnly = true, ordinal = 1) double d2,
        @Local(argsOnly = true, ordinal = 2) double d3
    ) {
        return op.call(frustum, aABB) && FPSBoosterModule.check130(entity2, aABB, d, d2, d3);
    }

    @Inject(method = "extractShadow", at = @At("HEAD"), cancellable = true)
    private void hb4e8c(EntityRenderState entityRenderState, Minecraft mc, Level level, CallbackInfo ci) {
        if (FPSBoosterModule.check134()) {
            ci.cancel();
        }

    }
}
