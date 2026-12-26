package ru.veylance.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.FireworkRocketEntity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import ru.veylance.client.ClientRuntimeAdapters;
import ru.veylance.client.module.movement.ElytraBoosterModule;

@Mixin(FireworkRocketEntity.class)
public abstract class FireworkRocketEntityMixin {
    @WrapOperation(
        method = "tick",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;getLookAngle()Lnet/minecraft/world/phys/Vec3;")
    )
    private Vec3 h14d28(LivingEntity living, Operation<Vec3> operation) {
        return veylance$look(living, operation.call(living));
    }

    @WrapOperation(
        method = "tick",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;setDeltaMovement(Lnet/minecraft/world/phys/Vec3;)V")
    )
    private void ha1778(LivingEntity living, Vec3 vec, Operation<Void> operation) {
        Vec3 deltaMovement = living.getDeltaMovement();
        operation.call(living, ElytraBoosterModule.resolveVec311(living, veylance$look(living, living.getLookAngle()), deltaMovement, vec));
    }

    private static Vec3 veylance$look(LivingEntity living, Vec3 vec) {
        return (Vec3)ClientRuntimeAdapters.resolveObject753(living, vec);
    }
}
