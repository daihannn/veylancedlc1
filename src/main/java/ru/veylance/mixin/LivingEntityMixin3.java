package ru.veylance.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.module.movement.BaggerModule;
import ru.veylance.client.module.ModuleRegistry;
import ru.veylance.client.module.player.NoDelayModule;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin3 {
    @Shadow
    private int noJumpDelay;

    @Redirect(
        method = "aiStep",
        at = @At(value = "FIELD", target = "Lnet/minecraft/world/entity/LivingEntity;noJumpDelay:I", opcode = 180, ordinal = 2),
        require = 1
    )
    private int had5d6(LivingEntity living) {
        if (!(living instanceof LocalPlayer)) {
            return this.noJumpDelay;
        } else {
            NoDelayModule noDelayModule = (NoDelayModule)ModuleRegistry.INSTANCE.getByClass(NoDelayModule.class);
            if (noDelayModule != null && noDelayModule.check263(Minecraft.getInstance(), living)) {
                return noDelayModule.check268() ? 0 : 1;
            } else {
                return this.noJumpDelay;
            }
        }
    }

    @Inject(method = "jumpFromGround", at = @At("HEAD"), cancellable = true)
    private void hbbe83(CallbackInfo ci) {
        if ((Object)this instanceof LocalPlayer) {
            BaggerModule baggerModule = (BaggerModule)ModuleRegistry.INSTANCE.getByClass(BaggerModule.class);
            if (baggerModule == null || !baggerModule.isValid10()) {
                NoDelayModule noDelayModule = (NoDelayModule)ModuleRegistry.INSTANCE.getByClass(NoDelayModule.class);
                if (noDelayModule != null && noDelayModule.check263(Minecraft.getInstance(), (LivingEntity)(Object)this) && !noDelayModule.check268()) {
                    ci.cancel();
                }
            }
        }

    }

    @Inject(method = "jumpFromGround", at = @At(value = "FIELD", target = "Lnet/minecraft/world/entity/LivingEntity;needsSync:Z", opcode = 181), require = 1)
    private void hc81e2(CallbackInfo ci) {
        if ((Object)this instanceof LocalPlayer) {
            NoDelayModule noDelayModule = (NoDelayModule)ModuleRegistry.INSTANCE.getByClass(NoDelayModule.class);
            if (noDelayModule != null) {
                noDelayModule.update161(Minecraft.getInstance(), (LivingEntity)(Object)this);
            }
        }
    }
}
