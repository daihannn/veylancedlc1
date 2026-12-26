package ru.veylance.mixin;

import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.module.visuals.CameraSettingsModule;
import ru.veylance.client.module.visuals.FreeCameraModule;
import ru.veylance.client.module.visuals.FreeLookModule;
import ru.veylance.client.util.ModulePreviewAnimator;

@Mixin(Camera.class)
public abstract class CameraMixin8 {
    @Shadow
    private Level level;
    @Shadow
    private Entity entity;
    @Shadow
    private Vec3 position;
    @Shadow
    @Final
    private MutableBlockPos blockPosition;
    @Shadow
    private boolean detached;
    @Unique
    public Vec3 veylance$eye = Vec3.ZERO;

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

    @Inject(method = "alignWithEntity", at = @At("HEAD"), order = 900)
    private void hb947b(float f, CallbackInfo ci) {
        FreeLookModule.process294();
    }

    @Inject(method = "alignWithEntity", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/CameraType;isFirstPerson()Z"))
    private void hc4d71(float f, CallbackInfo ci) {
        this.veylance$eye = this.position;
    }

    @Redirect(method = "alignWithEntity", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;getViewYRot(F)F"))
    private float h152ff(Entity entity2, float f) {
        return FreeLookModule.check309() && entity2 == Minecraft.getInstance().player ? FreeLookModule.compute219() : entity2.getViewYRot(f);
    }

    @Redirect(method = "alignWithEntity", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;getViewXRot(F)F"))
    private float ha9acf(Entity entity2, float f) {
        return FreeLookModule.check309() && entity2 == Minecraft.getInstance().player ? FreeLookModule.compute218() : entity2.getViewXRot(f);
    }

    @Inject(method = "alignWithEntity", at = @At("TAIL"), order = 950)
    private void h14c61(float f, CallbackInfo ci) {
        if (this.entity != null
            && this.entity == Minecraft.getInstance().player
            && !FreeCameraModule.invoke11()
            && !(ModulePreviewAnimator.INSTANCE.progress() > 0.0F)) {
            Entity entity = this.entity;
            if (entity instanceof LivingEntity && ((LivingEntity)entity).isSleeping()) {
                return;
            }

            float obj = 1.0F;
            float f3 = 4.0F;
            if (this.entity instanceof LivingEntity living) {
                obj = living.getScale();
                f3 = (float)living.getAttributeValue(Attributes.CAMERA_DISTANCE);
            }

            float obj2 = obj;
            float f4 = f3;
            if (this.entity.isPassenger() && this.entity.getVehicle() instanceof LivingEntity living2) {
                obj2 = living2.getScale();
                f4 = (float)living2.getAttributeValue(Attributes.CAMERA_DISTANCE);
            }

            float obj3 = CameraSettingsModule.compute200(Math.max(obj * f3, obj2 * f4));
            FreeLookModule.Pose pose = FreeLookModule.resolvePose5(this.entity.getViewYRot(f), this.entity.getViewXRot(f), obj3);
            if (pose != null) {
                this.setRotation(pose.yaw(), pose.pitch());
                this.setPosition(this.veylance$eye);
                float f2 = pose.distance() > 0.01F ? this.getMaxZoom(pose.distance()) : 0.0F;
                if (f2 > 0.0F) {
                    this.move(-f2, 0.0F, 0.0F);
                }

                this.detached = pose.keepDetached() || f2 > 0.45F;
            }
        }
    }

    @Inject(method = "extractRenderState", at = @At("TAIL"))
    private void haf65e(CameraRenderState cameraRenderState, DeltaTracker deltaTracker, CallbackInfo ci) {
        if (FreeLookModule.isInRange() && this.level != null && this.level.getBlockState(this.blockPosition).isSolidRender()) {
            cameraRenderState.smartCull = false;
        }
    }
}
