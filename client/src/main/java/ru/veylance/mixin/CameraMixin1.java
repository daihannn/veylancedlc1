package ru.veylance.mixin;

import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.module.visuals.SpatialModule;

@Mixin(Camera.class)
public abstract class CameraMixin1 {
    @Shadow
    private Entity entity;
    @Shadow
    private float eyeHeight;
    @Shadow
    private float eyeHeightOld;
    @Shadow
    private boolean detached;

    @Shadow
    protected abstract void setRotation(float f, float f2);

    @Shadow
    protected abstract void setPosition(Vec3 vec);

    @Shadow
    protected abstract void move(float f, float f2, float f3);

    @Shadow
    private float getMaxZoom(float f) {
        throw new AssertionError();
    }

    @Inject(method = "alignWithEntity", at = @At("TAIL"), order = 1300)
    private void h746af(float f, CallbackInfo ci) {
        if (SpatialModule.check327() && this.entity != null && this.entity == Minecraft.getInstance().player) {
            float obj = SpatialModule.compute230();
            float viewYRot = this.entity.getViewYRot(f);
            float viewXRot = this.entity.getViewXRot(f);
            Vec3 vec3 = new Vec3(
                Mth.lerp(f, this.entity.xo, this.entity.getX()),
                Mth.lerp(f, this.entity.yo, this.entity.getY()) + Mth.lerp(f, this.eyeHeightOld, this.eyeHeight),
                Mth.lerp(f, this.entity.zo, this.entity.getZ())
            );
            float f2 = viewYRot + 180.0F + 24.0F;
            float f3 = viewYRot + Mth.wrapDegrees(f2 - viewYRot) * obj;
            float f4 = Mth.lerp(obj, viewXRot, 8.0F);
            this.setRotation(f3, f4);
            this.setPosition(vec3);
            float f5 = 2.4F * obj;
            if (f5 > 0.01F) {
                this.move(-this.getMaxZoom(f5), -0.12F * obj, 0.0F);
            }

            this.move(0.0F, 0.0F, 0.75F * obj);
            this.detached = obj > 0.02F;
        }
    }
}
