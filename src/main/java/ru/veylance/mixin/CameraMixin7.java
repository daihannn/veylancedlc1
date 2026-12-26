package ru.veylance.mixin;

import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.util.BikeRideController;
import ru.veylance.client.module.visuals.FreeCameraModule;

@Mixin(Camera.class)
public abstract class CameraMixin7 {
    @Shadow
    private Entity entity;
    @Shadow
    private Vec3 position;
    @Shadow
    private boolean detached;

    @Shadow
    protected abstract void setPosition(Vec3 vec);

    @Inject(method = "alignWithEntity", at = @At("TAIL"), order = 1150)
    private void h7f58a(float f, CallbackInfo ci) {
        if (this.entity != null && this.entity == Minecraft.getInstance().player && !FreeCameraModule.invoke11()) {
            Vec3 obj = BikeRideController.INSTANCE.resolveVec32(f, this.position, this.detached);
            if (obj != null) {
                this.setPosition(this.position.add(obj));
            }
        }
    }
}
