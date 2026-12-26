package ru.veylance.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.module.combat.killaura.AttackAuraModule;
import ru.veylance.client.module.player.AutoBrewModule;
import ru.veylance.client.module.combat.AutoCrystallModule;
import ru.veylance.client.module.combat.killaura.LookRotation;
import ru.veylance.client.module.ModuleRegistry;
import ru.veylance.client.module.combat.killaura.RotationController;
import ru.veylance.client.util.SilentHeadState;
import ru.veylance.client.module.movement.SpiderModule;

@Mixin(LivingEntityRenderer.class)
public abstract class LivingEntityRendererMixin4 {
    @ModifyArg(
        method = "extractRenderState(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;F)V",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/entity/LivingEntityRenderer;solveBodyRot(Lnet/minecraft/world/entity/LivingEntity;FF)F"
        ),
        index = 1
    )
    private float h8ce2b(LivingEntity living, float f, float f2) {
        Minecraft minecraft = Minecraft.getInstance();
        if (living != minecraft.player) {
            return f;
        }

        AutoCrystallModule autoCrystallModule = (AutoCrystallModule)ModuleRegistry.INSTANCE.getByClass(AutoCrystallModule.class);
        if (autoCrystallModule != null && autoCrystallModule.check72(minecraft)) {
            return autoCrystallModule.interpolate22(f2);
        }

        if (RotationController.check280(minecraft.player)) {
            return RotationController.interpolatedYaw(f2);
        }

        if (SpiderModule.check232()) {
            return SpiderModule.compute179();
        }

        AutoBrewModule autoBrewModule = (AutoBrewModule)ModuleRegistry.INSTANCE.getByClass(AutoBrewModule.class);
        if (autoBrewModule != null && autoBrewModule.showsRotation(minecraft.player)) {
            return autoBrewModule.visualYaw(f2);
        }

        AttackAuraModule attackAuraModule = (AttackAuraModule)ModuleRegistry.INSTANCE.getByClass(AttackAuraModule.class);
        return attackAuraModule != null && attackAuraModule.check68() ? attackAuraModule.resolveLookRotation(f2).yaw() : f;
    }

    @Inject(
        method = "extractRenderState(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;F)V",
        at = @At("RETURN")
    )
    private void hab0f8(LivingEntity living, LivingEntityRenderState livingEntityRenderState, float f, CallbackInfo ci) {
        SilentHeadState obj = (SilentHeadState)livingEntityRenderState;
        obj.veylance$captureSilentHead(false, livingEntityRenderState.xRot);
        Minecraft minecraft = Minecraft.getInstance();
        if (living == minecraft.player) {
            AutoCrystallModule autoCrystallModule = (AutoCrystallModule)ModuleRegistry.INSTANCE.getByClass(AutoCrystallModule.class);
            float f2;
            float f3;
            if (autoCrystallModule != null && autoCrystallModule.check72(minecraft)) {
                f2 = autoCrystallModule.interpolate22(f);
                f3 = autoCrystallModule.interpolate21(f);
            } else if (RotationController.check280(minecraft.player)) {
                f2 = RotationController.interpolatedYaw(f);
                f3 = RotationController.interpolatedPitch(f);
            } else if (SpiderModule.check232()) {
                f2 = SpiderModule.compute179();
                f3 = SpiderModule.compute178();
            } else if (ModuleRegistry.INSTANCE.getByClass(AutoBrewModule.class) instanceof AutoBrewModule autoBrewModule && autoBrewModule.showsRotation(minecraft.player)) {
                f2 = autoBrewModule.visualYaw(f);
                f3 = autoBrewModule.visualPitch(f);
            } else {
                AttackAuraModule attackAuraModule = (AttackAuraModule)ModuleRegistry.INSTANCE.getByClass(AttackAuraModule.class);
                if (attackAuraModule == null || !attackAuraModule.check68()) {
                    return;
                }

                LookRotation obj2 = attackAuraModule.resolveLookRotation(f);
                f2 = obj2.yaw();
                f3 = obj2.pitch();
            }

            obj.veylance$captureSilentHead(true, livingEntityRenderState.xRot);
            livingEntityRenderState.yRot = Mth.wrapDegrees(f2 - livingEntityRenderState.bodyRot) * (livingEntityRenderState.isUpsideDown ? -1 : 1);
            livingEntityRenderState.xRot = f3 * (livingEntityRenderState.isUpsideDown ? -1 : 1);
        }
    }

    @Redirect(
        method = "setupRotations(Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;FF)V",
        at = @At(value = "FIELD", target = "Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;xRot:F")
    )
    private float h4df31(LivingEntityRenderState livingEntityRenderState) {
        SilentHeadState obj = (SilentHeadState)livingEntityRenderState;
        return obj.veylance$hasSilentHead() ? obj.veylance$nativeBodyPitch() : livingEntityRenderState.xRot;
    }
}
