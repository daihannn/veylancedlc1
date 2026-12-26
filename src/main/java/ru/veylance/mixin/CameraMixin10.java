package ru.veylance.mixin;

import net.minecraft.client.Camera;
import net.minecraft.client.CameraType;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;
import ru.veylance.client.module.visuals.AnimationsModule;
import ru.veylance.client.module.visuals.CameraSettingsModule;
import ru.veylance.client.util.ModulePreviewAnimator;

@Mixin(Camera.class)
public abstract class CameraMixin10 {
    @Shadow
    private Entity entity;
    @Shadow
    private boolean detached;
    @Shadow
    private float eyeHeight;
    @Shadow
    private float eyeHeightOld;
    @Shadow
    private Vec3 position;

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

    @Inject(method = "calculateFov", at = @At("RETURN"), cancellable = true)
    private void h60970(float f, CallbackInfoReturnable<Float> cir) {
        cir.setReturnValue(cir.getReturnValueF() * CameraSettingsModule.compute203());

    }

    @Inject(method = "alignWithEntity", at = @At("TAIL"), order = 1100)
    private void h2d823(float f, CallbackInfo ci) {
        if (this.entity != null) {
            boolean obj = this.detached && ModulePreviewAnimator.INSTANCE.progress() <= 0.0F;
            double d = CameraSettingsModule.interpolate24(this.position.y, obj);
            if (d != this.position.y) {
                this.setPosition(new Vec3(this.position.x, d, this.position.z));
            }
        }
    }

    @Inject(method = "alignWithEntity", at = @At("TAIL"))
    private void hee87d(float f, CallbackInfo ci) {
        AnimationsModule.Transition obj = AnimationsModule.resolveTransition();
        if (obj != null && this.entity != null && !(ModulePreviewAnimator.INSTANCE.progress() > 0.0F)) {
            Entity entity = this.entity;
            if (entity instanceof LivingEntity && ((LivingEntity)entity).isSleeping()) {
                return;
            }

            float viewYRot = this.entity.getViewYRot(f);
            float viewXRot = this.entity.getViewXRot(f);
            float f2 = 4.0F;
            if (this.entity instanceof LivingEntity living) {
                f2 = (float)(living.getScale() * living.getAttributeValue(Attributes.CAMERA_DISTANCE));
            }

            float obj2 = CameraSettingsModule.compute200(f2);
            float[] floats = veylance$view(obj.from(), viewYRot, viewXRot, obj2);
            float[] floats2 = veylance$view(obj.to(), viewYRot, viewXRot, obj2);
            float f3 = obj.progress();
            float f4 = floats[0] + Mth.wrapDegrees(floats2[0] - floats[0]) * f3;
            float f5 = Mth.lerp(f3, floats[1], floats2[1]);
            float f6 = Mth.lerp(f3, floats[2], floats2[2]);
            if (floats[2] > 0.0F && floats2[2] > 0.0F) {
                f6 += obj2 * 0.15F * (float)Math.sin(Math.PI * f3);
            }

            Vec3 vec3 = new Vec3(
                Mth.lerp(f, this.entity.xo, this.entity.getX()),
                Mth.lerp(f, this.entity.yo, this.entity.getY()) + Mth.lerp(f, this.eyeHeightOld, this.eyeHeight),
                Mth.lerp(f, this.entity.zo, this.entity.getZ())
            );
            this.setRotation(f4, f5);
            this.setPosition(vec3);
            float f7 = f6 > 0.01F ? this.getMaxZoom(f6) : 0.0F;
            if (f7 > 0.0F) {
                this.move(-f7, 0.0F, 0.0F);
            }

            this.detached = f7 > 0.45F;
        }
    }

    private static float[] veylance$view(CameraType cameraType, float f, float f2, float f3) {
        if (cameraType.isFirstPerson()) {
            return new float[]{f, f2, 0.0F};
        } else {
            return cameraType.isMirrored() ? new float[]{f + 180.0F, -f2, f3} : new float[]{f, f2, f3};
        }
    }

    @ModifyArgs(method = "update", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Camera;setupPerspective(FFFFF)V"))
    private void h9ab93(Args args) {
        float obj = args.<Float>get(3);
        float f = args.<Float>get(4);
        args.set(3, CameraSettingsModule.compute202(obj, f));
    }

    @Inject(method = "alignWithEntity", at = @At("HEAD"))
    private void h2328c(float f, CallbackInfo ci) {
        AnimationsModule.process267();
    }

    @ModifyArg(method = "alignWithEntity", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Camera;getMaxZoom(F)F"))
    private float h324ef(float f) {
        return CameraSettingsModule.compute200(f);
    }
}
