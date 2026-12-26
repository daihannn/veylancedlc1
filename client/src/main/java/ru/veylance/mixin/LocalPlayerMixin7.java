package ru.veylance.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.veylance.client.api.BackgroundClientManager;
import ru.veylance.client.util.ClientActionQueue;
import ru.veylance.client.module.movement.ElytraAccelerationModule;
import ru.veylance.client.module.movement.ElytraMotionModule;
import ru.veylance.client.module.visuals.FreeCameraModule;
import ru.veylance.client.module.player.GodModeModule;
import ru.veylance.client.module.movement.GrimGlideModule;
import ru.veylance.client.module.ModuleRegistry;
import ru.veylance.client.module.movement.NoFallModule;
import ru.veylance.client.module.movement.NoSlowModule;
import ru.veylance.client.module.movement.SpiderModule;

@Mixin(LocalPlayer.class)
public abstract class LocalPlayerMixin7 {
    @Inject(method = "sendPosition", at = @At("HEAD"))
    private void h32f45(CallbackInfo ci) {
        if (!BackgroundClientManager.check6()) {
            ElytraAccelerationModule elytraAccelerationModule = (ElytraAccelerationModule)ModuleRegistry.INSTANCE.getByClass(ElytraAccelerationModule.class);
            if (elytraAccelerationModule != null && elytraAccelerationModule.isEnabled()) {
                elytraAccelerationModule.update130((LocalPlayer)(Object)this);
            } else {
                GrimGlideModule grimGlideModule = (GrimGlideModule)ModuleRegistry.INSTANCE.getByClass(GrimGlideModule.class);
                if (grimGlideModule != null) {
                    grimGlideModule.update134((LocalPlayer)(Object)this);
                }
            }
        }
    }

    @Inject(method = "sendPosition", at = @At("HEAD"), cancellable = true)
    private void hc97b6(CallbackInfo ci) {
        if (!BackgroundClientManager.check6()) {
            LocalPlayer obj = (LocalPlayer)(Object)this;
            ElytraMotionModule elytraMotionModule = ElytraMotionModule.active();
            if (Minecraft.getInstance().getCameraEntity() == obj && (elytraMotionModule == null || !elytraMotionModule.check217()) && FreeCameraModule.resolveFreeCameraModule() == null) {
                NoFallModule noFallModule = (NoFallModule)ModuleRegistry.INSTANCE.getByClass(NoFallModule.class);
                if (noFallModule != null && noFallModule.isValid15(obj)) {
                    ci.cancel();
                }
            }
        }

    }

    @Inject(method = "tick", at = @At("HEAD"))
    private void hfe177(CallbackInfo ci) {
        if (!BackgroundClientManager.check6()) {
            GodModeModule godModeModule = (GodModeModule)ModuleRegistry.INSTANCE.getByClass(GodModeModule.class);
            if (godModeModule != null) {
                godModeModule.process260();
            }

            NoFallModule noFallModule = (NoFallModule)ModuleRegistry.INSTANCE.getByClass(NoFallModule.class);
            if (noFallModule != null) {
                noFallModule.process247();
            }

            NoSlowModule noSlowModule = (NoSlowModule)ModuleRegistry.INSTANCE.getByClass(NoSlowModule.class);
            if (noSlowModule != null) {
                noSlowModule.beforePlayerTick();
            }

            ClientActionQueue.step();
        }
    }

    @Inject(method = "sendChanges", at = @At("HEAD"))
    private void hadb64(CallbackInfo ci) {
        if (!BackgroundClientManager.check6()) {
            SpiderModule spiderModule = (SpiderModule)ModuleRegistry.INSTANCE.getByClass(SpiderModule.class);
            if (spiderModule != null) {
                spiderModule.process251();
            }
        }
    }

    @Inject(method = "tick", at = @At("RETURN"))
    private void h48d85(CallbackInfo ci) {
        if (!BackgroundClientManager.check6()) {
            NoSlowModule noSlowModule = (NoSlowModule)ModuleRegistry.INSTANCE.getByClass(NoSlowModule.class);
            if (noSlowModule != null) {
                noSlowModule.afterMovement();
            }
        }
    }

    @ModifyExpressionValue(method = "modifyInput", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;itemUseSpeedMultiplier()F"))
    private float had0b9(float f) {
        if (BackgroundClientManager.check6()) {
            return f;
        }

        NoSlowModule noSlowModule = (NoSlowModule)ModuleRegistry.INSTANCE.getByClass(NoSlowModule.class);
        return noSlowModule != null && noSlowModule.bypassesUseSpeedMultiplier() ? 1.0F : f;
    }

    @Inject(method = "isSlowDueToUsingItem", at = @At("HEAD"), cancellable = true)
    private void h33ccb(CallbackInfoReturnable<Boolean> cir) {
        if (!BackgroundClientManager.check6()) {
            NoSlowModule noSlowModule = (NoSlowModule)ModuleRegistry.INSTANCE.getByClass(NoSlowModule.class);
            if (noSlowModule != null && noSlowModule.suppressesUseSlowdown()) {
                cir.setReturnValue(false);
            }
        }

    }
}
