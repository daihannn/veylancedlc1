package ru.veylance.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import ru.veylance.client.module.movement.WaterSpeedModule;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin4 {
    @WrapOperation(method = "travelInWater", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;isSprinting()Z"))
    private boolean hf898a(LivingEntity living, Operation<Boolean> operation) {
        Minecraft minecraft = Minecraft.getInstance();
        return (living != minecraft.player || WaterSpeedModule.active() == null) && operation.call(living);
    }

    @ModifyExpressionValue(method = "travelInWater", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;getWaterSlowDown()F"))
    private float hf7637(float f) {
        Minecraft minecraft = Minecraft.getInstance();
        WaterSpeedModule waterSpeedModule = WaterSpeedModule.active();
        return waterSpeedModule != null && (Object)(Object)this == minecraft.player && waterSpeedModule.hasMatch17(minecraft.player) ? 0.9F : f;
    }
}
