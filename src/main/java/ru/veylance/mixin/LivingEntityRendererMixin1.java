package ru.veylance.mixin;

import com.mojang.blaze3d.platform.Window;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3fc;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.module.visuals.SpatialModule;

@Mixin(value = LivingEntityRenderer.class, priority = 1100)
public abstract class LivingEntityRendererMixin1 {
    @Inject(
        method = "extractRenderState(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;F)V",
        at = @At("RETURN")
    )
    private void hee8c7(LivingEntity living, LivingEntityRenderState livingEntityRenderState, float f, CallbackInfo ci) {
        Minecraft minecraft = Minecraft.getInstance();
        if (living == minecraft.player && SpatialModule.check327()) {
            Camera obj = minecraft.gameRenderer.mainCamera();
            Window window = minecraft.getWindow();
            double d = minecraft.mouseHandler.xpos() / Math.max(1, window.getScreenWidth()) - 0.5;
            double d2 = minecraft.mouseHandler.ypos() / Math.max(1, window.getScreenHeight()) - 0.5;
            Vector3fc vector3fc = obj.forwardVector();
            Vector3fc vector3fc2 = obj.leftVector();
            Vector3fc vector3fc3 = obj.upVector();
            double d3 = (double)window.getScreenWidth() / Math.max(1, window.getScreenHeight());
            Vec3 vec = obj.position()
                .add(vector3fc.x() * 1.2, vector3fc.y() * 1.2, vector3fc.z() * 1.2)
                .add(vector3fc2.x() * -d * 1.6 * d3, vector3fc2.y() * -d * 1.6 * d3, vector3fc2.z() * -d * 1.6 * d3)
                .add(vector3fc3.x() * -d2 * 1.6, vector3fc3.y() * -d2 * 1.6, vector3fc3.z() * -d2 * 1.6);
            Vec3 eyePosition = living.getEyePosition(f);
            Vec3 vec2 = vec.subtract(eyePosition);
            float f2 = (float)Math.toDegrees(Math.atan2(-vec2.x, vec2.z));
            float f3 = (float)Math.toDegrees(-Math.atan2(vec2.y, Math.sqrt(vec2.x * vec2.x + vec2.z * vec2.z)));
            float f4 = SpatialModule.compute230();
            float f5 = Mth.clamp(Mth.wrapDegrees(f2 - livingEntityRenderState.bodyRot), -70.0F, 70.0F);
            livingEntityRenderState.yRot = Mth.lerp(f4, livingEntityRenderState.yRot, f5);
            livingEntityRenderState.xRot = Mth.lerp(f4, livingEntityRenderState.xRot, Mth.clamp(f3, -60.0F, 60.0F));
        }
    }
}
