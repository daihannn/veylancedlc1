package ru.veylance.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.module.movement.BaggerModule;
import ru.veylance.client.module.ModuleRegistry;
import ru.veylance.client.module.movement.SpiderModule;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin2 {
    @Inject(method = "jumpFromGround", at = @At("HEAD"), cancellable = true)
    private void ha0a8e(CallbackInfo ci) {
        if ((Object)(Object)this == Minecraft.getInstance().player) {
            BaggerModule baggerModule = (BaggerModule)ModuleRegistry.INSTANCE.getByClass(BaggerModule.class);
            if (baggerModule == null || !baggerModule.isValid10()) {
                SpiderModule spiderModule = (SpiderModule)ModuleRegistry.INSTANCE.getByClass(SpiderModule.class);
                if (spiderModule != null && spiderModule.isValid17()) {
                    ci.cancel();
                }
            }
        }

    }

    @ModifyExpressionValue(method = "jumpFromGround", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;getYRot()F"))
    private float h83382(float f) {
        return (Object)(Object)this == Minecraft.getInstance().player ? SpiderModule.compute183(f) : f;
    }
}
