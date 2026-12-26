package ru.veylance.mixin;

import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.module.player.KTLeaveModule;
import ru.veylance.client.module.combat.killaura.RotationController;

@Mixin(Camera.class)
public abstract class CameraMixin3 {
    @Shadow
    private boolean detached;

    @Shadow
    protected abstract void setPosition(Vec3 vec);

    @Shadow
    protected abstract void setRotation(float f, float f2);

    @Inject(method = "alignWithEntity", at = @At("TAIL"))
    private void h613d4(float f, CallbackInfo ci) {
        Vec3 obj = KTLeaveModule.resolveVec315();
        if (obj != null && !this.detached) {
            this.setPosition(obj);
        }

        LocalPlayer player = Minecraft.getInstance().player;
        if (!this.detached && KTLeaveModule.check257(player)) {
            this.setRotation(RotationController.interpolatedYaw(f), RotationController.interpolatedPitch(f));
        }
    }
}
