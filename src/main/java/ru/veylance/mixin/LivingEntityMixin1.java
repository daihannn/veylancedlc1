package ru.veylance.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.Slice;
import org.spongepowered.asm.mixin.injection.At.Shift;
import ru.veylance.client.module.combat.killaura.AttackAuraModule;
import ru.veylance.client.module.player.AutoBrewModule;
import ru.veylance.client.module.combat.AutoCrystallModule;
import ru.veylance.client.module.ModuleRegistry;
import ru.veylance.client.module.combat.killaura.RotationController;
import ru.veylance.client.module.movement.SpiderModule;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin1 {
    @Redirect(
        method = "tick",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;getYRot()F"),
        slice = @Slice(
            from = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;aiStep()V", shift = Shift.AFTER),
            to = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;tickHeadTurn(F)V")
        ),
        require = 2
    )
    private float h39c3a(LivingEntity living) {
        return this.veylance$visualBodyFacing(living);
    }

    @Redirect(method = "tickHeadTurn", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;getYRot()F"))
    private float ha901d(LivingEntity living) {
        return this.veylance$visualBodyFacing(living);
    }

    @Unique
    private float veylance$visualBodyFacing(LivingEntity living) {
        Minecraft minecraft = Minecraft.getInstance();
        if (living != minecraft.player) {
            return living.getYRot();
        } else {
            AutoCrystallModule autoCrystallModule = (AutoCrystallModule)ModuleRegistry.INSTANCE.getByClass(AutoCrystallModule.class);
            if (autoCrystallModule != null && autoCrystallModule.check72(minecraft)) {
                return autoCrystallModule.interpolate22(1.0F);
            } else if (RotationController.check280(minecraft.player)) {
                return RotationController.yaw();
            } else if (SpiderModule.check232()) {
                return SpiderModule.compute179();
            } else if (ModuleRegistry.INSTANCE.getByClass(AutoBrewModule.class) instanceof AutoBrewModule autoBrewModule && autoBrewModule.showsRotation(minecraft.player)) {
                return autoBrewModule.visualYaw(1.0F);
            } else {
                AttackAuraModule attackAuraModule = (AttackAuraModule)ModuleRegistry.INSTANCE.getByClass(AttackAuraModule.class);
                return attackAuraModule != null && attackAuraModule.check68() ? attackAuraModule.resolveLookRotation(1.0F).yaw() : living.getYRot();
            }
        }
    }
}
