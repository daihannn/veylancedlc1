package ru.veylance.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.module.misc.AppleFarmerModule;
import ru.veylance.client.module.misc.AutoReznyaModule;
import ru.veylance.client.api.BackgroundClientManager;
import ru.veylance.client.module.movement.FlyModule;
import ru.veylance.client.module.ModuleRegistry;
import ru.veylance.client.module.combat.killaura.RotationController;

@Mixin(value = LocalPlayer.class, priority = 1200)
public abstract class LocalPlayerMixin11 {
    @Unique
    public boolean veylance$fenceGroundSync;
    @Unique
    public boolean veylance$fenceWasGrounded;

    @Inject(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/TickThrottler;tick()V", shift = Shift.AFTER))
    private void h17fe9(CallbackInfo ci) {
        if (!BackgroundClientManager.check6()) {
            FlyModule flyModule = (FlyModule)ModuleRegistry.INSTANCE.getByClass(FlyModule.class);
            if (flyModule != null) {
                flyModule.update132(Minecraft.getInstance());
            }
        }
    }

    @Inject(method = "aiStep", at = @At("HEAD"))
    private void hf827e(CallbackInfo ci) {
        RotationController.update170((LocalPlayer)(Object)this);
    }

    @Inject(method = "aiStep", at = @At("RETURN"))
    private void h11d82(CallbackInfo ci) {
        RotationController.process263();
    }

    @Inject(method = "aiStep", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/ClientInput;tick()V", shift = Shift.AFTER))
    private void ha6766(CallbackInfo ci) {
        LocalPlayer obj = (LocalPlayer)(Object)this;
        FlyModule flyModule = (FlyModule)ModuleRegistry.INSTANCE.getByClass(FlyModule.class);
        if (flyModule != null) {
            obj.input.keyPresses = flyModule.resolveInput2(obj.input.keyPresses);
        }

        AppleFarmerModule.update84(obj);
        AutoReznyaModule.steer(obj);
        RotationController.update176((LocalPlayer)(Object)this);
    }

    @Inject(method = "applyInput", at = @At("RETURN"))
    private void h4017c(CallbackInfo ci) {
        RotationController.update172((LocalPlayer)(Object)this);
    }

    @Inject(method = "sendChanges", at = @At("HEAD"))
    private void h0e0df(CallbackInfo ci) {
        LocalPlayer obj = (LocalPlayer)(Object)this;
        FlyModule flyModule = (FlyModule)ModuleRegistry.INSTANCE.getByClass(FlyModule.class);
        this.veylance$fenceWasGrounded = obj.onGround();
        this.veylance$fenceGroundSync = flyModule != null && flyModule.check218(obj);
        RotationController.update171(obj);
    }

    @Inject(method = "sendChanges", at = @At("RETURN"))
    private void h36765(CallbackInfo ci) {
        LocalPlayer obj = (LocalPlayer)(Object)this;
        RotationController.update169(obj);
        if (this.veylance$fenceGroundSync) {
            obj.setOnGround(this.veylance$fenceWasGrounded);
        }

        this.veylance$fenceGroundSync = false;
    }
}
