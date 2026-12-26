package ru.veylance.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.world.entity.Avatar;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import ru.veylance.client.module.combat.killaura.AttackAuraModule;
import ru.veylance.client.module.combat.AutoCrystallModule;
import ru.veylance.client.module.ModuleRegistry;
import ru.veylance.client.module.combat.killaura.RotationController;

@Mixin(AvatarRenderer.class)
public abstract class AvatarRendererMixin3 {
    @Redirect(
        method = "extractFlightData",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Avatar;getViewVector(F)Lnet/minecraft/world/phys/Vec3;")
    )
    private Vec3 hbbec0(Avatar avatar, float f) {
        Minecraft minecraft = Minecraft.getInstance();
        if (avatar != minecraft.player) {
            return avatar.getViewVector(f);
        }

        AutoCrystallModule autoCrystallModule = (AutoCrystallModule)ModuleRegistry.INSTANCE.getByClass(AutoCrystallModule.class);
        if (autoCrystallModule != null && autoCrystallModule.check72(minecraft)) {
            return Vec3.directionFromRotation(autoCrystallModule.interpolate21(f), autoCrystallModule.interpolate22(f));
        }

        if (RotationController.check280(minecraft.player)) {
            return Vec3.directionFromRotation(RotationController.pitch(), RotationController.yaw());
        }

        AttackAuraModule attackAuraModule = (AttackAuraModule)ModuleRegistry.INSTANCE.getByClass(AttackAuraModule.class);
        return attackAuraModule != null && attackAuraModule.check68()
            ? Vec3.directionFromRotation(attackAuraModule.compute137(f), attackAuraModule.compute139(f))
            : avatar.getViewVector(f);
    }
}
