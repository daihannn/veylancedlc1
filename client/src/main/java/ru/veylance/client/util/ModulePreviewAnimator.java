package ru.veylance.client.util;

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import org.jspecify.annotations.Nullable;

public final class ModulePreviewAnimator {
    public static final ModulePreviewAnimator INSTANCE;
    private static final float OPEN_SECONDS = 0.85F;
    private static final float CLOSE_SECONDS = 0.7F;
    private static final float ratio1648 = 2.0F;
    private static final float HAND_HIDE_PROGRESS = 0.1F;
    private static final float PROGRESS_VELOCITY_SCALE = 1.7647058F;
    private static final float CAMERA_YAW_OFFSET_DEGREES = -24.0F;
    private static final float CAMERA_PITCH_DEGREES = 14.0F;
    private static final float ratio1649 = 0.32F;
    private static final double PLAYER_BOUNDS_PADDING = 0.35;
    private static final Vec3 UP;
    private long lastFrameNanos;
    private float horizontalOffset = 0.5F;
    private float progress;
    private float progressVelocity;
    private float linearProgress;
    private boolean requested;
    private boolean cameraActive;
    private boolean cameraOutsidePlayer;
    private boolean showSelfTag = true;
    private Vec3 cameraPosition = Vec3.ZERO;
    private float lastHeadYaw;
    private float lastHeadPitch;
    private long lastHeadPoseNanos;

    public static ModulePreviewAnimator.Phases phases(float f) {
        return new ModulePreviewAnimator.Phases(f, f);
    }

    private ModulePreviewAnimator() {
    }

    public void request(float horizontalOffset) {
        this.requestWithSelfTag(horizontalOffset, true);
    }

    public void requestWithSelfTag(float horizontalOffset, boolean showSelfTag) {
        this.horizontalOffset = Mth.clamp(horizontalOffset, -0.9F, 0.9F);
        this.requested = true;
        this.showSelfTag = showSelfTag;
    }

    public void release() {
        this.requested = false;
    }

    public boolean active() {
        return this.requested || this.progress > 0.0F;
    }

    public float progress() {
        return this.progress;
    }

    public float normalizedProgressVelocity() {
        return Mth.clamp(this.progressVelocity / 1.7647058F, -1.0F, 1.0F);
    }

    public float hudHideProgress() {
        return smoothstep(0.0F, 0.55F, this.progress);
    }

    public boolean isCameraActive() {
        return this.cameraActive;
    }

    public boolean isCameraInactive() {
        return !this.cameraActive;
    }

    public float handVisibility() {
        return handVisibility(this.progress);
    }

    public static float handVisibility(float f) {
        return 1.0F - smoothstep(0.0F, 0.1F, f);
    }

    public boolean isCameraOutsidePlayer() {
        return this.cameraActive && this.cameraOutsidePlayer;
    }

    public float selfTagVisibility() {
        return this.isCameraOutsidePlayer() && this.showSelfTag ? smoothstep(0.6F, 1.0F, this.progress) : 0.0F;
    }

    private void advanceFrame() {
        long lastFrameNanos = System.nanoTime();
        float f = this.lastFrameNanos == 0L ? 0.0F : Math.min(1.0F, (float)(lastFrameNanos - this.lastFrameNanos) / 1.0E9F);
        this.lastFrameNanos = lastFrameNanos;
        boolean requested = this.requested;
        this.requested = false;
        this.step(f, requested);
    }

    public void step(float f, boolean flag) {
        float progress = this.progress;
        float f2 = 1.0F / (flag ? 0.85F : 0.7F);
        this.linearProgress = Mth.clamp(this.linearProgress + (flag ? f2 : -f2) * f, 0.0F, 1.0F);
        this.progress = smoothstep(0.0F, 1.0F, this.linearProgress);
        this.progressVelocity = f > 0.0F ? (this.progress - progress) / f : 0.0F;
    }

    public ModulePreviewAnimator.@Nullable Pose camera(@Nullable Entity obj, @Nullable Level obj2, Vec3 vec, float f, float f2, float f3) {
        this.advanceFrame();
        this.cameraActive = false;
        this.cameraOutsidePlayer = false;
        Minecraft minecraft = Minecraft.getInstance();
        if (!(this.progress <= 0.0F) && obj != null && obj2 != null && obj == minecraft.player) {
            LocalPlayer player = minecraft.player;
            float bbHeight = player.getBbHeight();
            Vec3 vec3 = new Vec3(
                Mth.lerp(f3, player.xOld, player.getX()),
                Mth.lerp(f3, player.yOld, player.getY()) + bbHeight * 0.62F,
                Mth.lerp(f3, player.zOld, player.getZ())
            );
            float fov = minecraft.gameRenderer.mainCamera().getFov();
            double d = Math.tan(Math.toRadians(fov > 1.0F ? fov : minecraft.options.fov().get().intValue()) * 0.5);
            double d2 = (double)minecraft.getWindow().getWidth() / Math.max(1, minecraft.getWindow().getHeight());
            double d3 = Mth.clamp(bbHeight / (0.64F * d), 2.8, 6.0);
            float f4 = (float)Math.toDegrees(Math.atan(this.horizontalOffset * d * d2));
            ModulePreviewAnimator.Pose pose = trajectory(vec, vec3, f, f2, f, d3, f4, this.progress);
            ModulePreviewAnimator.Pose pose2 = trajectory(vec, vec3, f, f2, f, d3, f4, 1.0F);
            float f5 = Mth.wrapDegrees(f + -24.0F - (f + 180.0F));
            float f6 = f5 + Mth.wrapDegrees(pose2.yaw() - (f + f5));
            float f7 = f + f6 * this.progress;
            float f8 = Mth.lerp(this.progress, f2, pose2.pitch());
            Vec3 vec2 = pose.position().subtract(vec3);
            Vec3 vec4 = vec2.lengthSqr() > 1.0E-8 ? vec2.normalize() : UP;
            double d4 = collisionDistance(obj2, obj, vec3, vec4, vec2.length());
            Vec3 cameraPosition = vec3.add(vec4.scale(d4));
            this.cameraActive = this.progress > 0.1F;
            this.cameraOutsidePlayer = this.cameraActive && !player.getBoundingBox().inflate(0.35).contains(cameraPosition);
            this.cameraPosition = cameraPosition;
            return new ModulePreviewAnimator.Pose(cameraPosition, f7, f8);
        } else {
            return null;
        }
    }

    public static ModulePreviewAnimator.Pose firstPersonHandoff(Vec3 vec, float f, float f2, ModulePreviewAnimator.Pose pose, float f3) {
        float obj = 1.0F - handVisibility(f3);
        return new ModulePreviewAnimator.Pose(
            vec.lerp(pose.position(), obj), f + Mth.wrapDegrees(pose.yaw() - f) * obj, Mth.lerp(obj, f2, pose.pitch())
        );
    }

    public static ModulePreviewAnimator.Pose trajectory(Vec3 vec, Vec3 vec2, float f, float f2, float f3, double d, float f4, float f5) {
        float obj = Mth.clamp(f5, 0.0F, 1.0F);
        Vec3 vec3 = direction(f + 180.0F, f2);
        Vec3 vec4 = direction(f3 + -24.0F, 14.0F);
        Vec3 vec5 = vec2.add(vec4.scale(d));
        Vec3 vec6 = vec.add(vec3.scale(d * 0.55));
        Vec3 vec7 = vec6.subtract(vec2);
        Vec3 vec8 = vec7.lengthSqr() > 1.0E-8 ? slerpDirection(vec4, vec7.normalize(), 0.45) : vec4;
        Vec3 vec9 = vec2.add(vec8.scale(d));
        float f6 = 1.0F - obj;
        Vec3 vec10 = vec.scale(f6 * f6 * f6)
            .add(vec6.scale(3.0F * f6 * f6 * obj))
            .add(vec9.scale(3.0F * f6 * obj * obj))
            .add(vec5.scale(obj * obj * obj));
        Vec3 vec11 = vec2.subtract(vec10);
        float f7 = (float)Math.toDegrees(Math.atan2(-vec11.x, vec11.z)) - f4;
        float f8 = (float)(-Math.toDegrees(Math.atan2(vec11.y, Math.hypot(vec11.x, vec11.z))));
        return new ModulePreviewAnimator.Pose(vec10, f7, f8);
    }

    public static float lookWeight(float f) {
        return smoothstep(0.04F, 0.92F, f);
    }

    public void applyHeadLook(LivingEntity entity, LivingEntityRenderState state, float partialTick) {
        if (this.cameraActive && entity == Minecraft.getInstance().player) {
            float obj = smoothstep(0.2F, 0.9F, this.progress);
            if (!(obj <= 0.0F)) {
                Vec3 eyePosition = entity.getEyePosition(partialTick);
                double d = this.cameraPosition.x - eyePosition.x;
                double d2 = this.cameraPosition.y - eyePosition.y;
                double d3 = this.cameraPosition.z - eyePosition.z;
                float f = (float)Math.toDegrees(Math.atan2(-d, d3));
                float f2 = (float)(-Math.toDegrees(Math.atan2(d2, Math.hypot(d, d3))));
                float f3 = Mth.clamp(Mth.wrapDegrees(f - state.bodyRot), -50.0F, 50.0F);
                state.yRot = state.yRot + Mth.wrapDegrees(f3 - state.yRot) * obj;
                state.xRot = state.xRot + (Mth.clamp(f2, -35.0F, 35.0F) - state.xRot) * obj;
                this.lastHeadYaw = state.bodyRot + state.yRot;
                this.lastHeadPitch = state.xRot;
                this.lastHeadPoseNanos = System.nanoTime();
            }
        }
    }

    public float @Nullable [] recentHeadLook() {
        return this.isCameraOutsidePlayer() && System.nanoTime() - this.lastHeadPoseNanos < 150000000L
            ? new float[]{this.lastHeadYaw, this.lastHeadPitch}
            : null;
    }

    public static HudElement slideAway(HudElement element, float horizontalFraction, float verticalFraction) {
        return makeReturn503(element, horizontalFraction, verticalFraction);
    }

    public static HudElement hideDuringPreview(HudElement element) {
        return makeReturn504(element);
    }

    private static double collisionDistance(Level level, Entity entity, Vec3 origin, Vec3 direction, double distance) {
        Vec3 obj = origin.add(direction.scale(distance + 0.3));
        BlockHitResult blockHitResult = level.clip(new ClipContext(origin, obj, Block.VISUAL, Fluid.NONE, entity));
        return blockHitResult.getType() == Type.MISS ? distance : Math.max(0.2, Math.min(distance, blockHitResult.getLocation().distanceTo(origin) - 0.3));
    }

    private static Vec3 direction(float yaw, float pitch) {
        double obj = Math.toRadians(yaw);
        double d = Math.toRadians(pitch);
        return new Vec3(-Math.sin(obj) * Math.cos(d), Math.sin(d), Math.cos(obj) * Math.cos(d));
    }

    private static Vec3 slerpDirection(Vec3 from, Vec3 to, double progress) {
        double obj = Mth.clamp(from.dot(to), -1.0, 1.0);
        if (obj > 0.9995) {
            return from.add(to.subtract(from).scale(progress)).normalize();
        }

        Vec3 obj2 = to.subtract(from.scale(obj));
        if (obj2.lengthSqr() < 1.0E-8) {
            obj2 = Math.abs(from.y) < 0.9 ? UP.subtract(from.scale(from.y)) : new Vec3(1.0, 0.0, 0.0);
        }

        obj2 = obj2.normalize();
        double d = Math.acos(obj) * progress;
        return from.scale(Math.cos(d)).add(obj2.scale(Math.sin(d)));
    }

    public static float smoothstep(float f, float f2, float f3) {
        float obj = Mth.clamp((f3 - f) / (f2 - f), 0.0F, 1.0F);
        return obj * obj * (3.0F - 2.0F * obj);
    }

    private static void lmb_hideDuringPreview_0(HudElement hudElement, GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
        if (INSTANCE.hudHideProgress() <= 0.001F) {
            hudElement.extractRenderState(graphics, deltaTracker);
        }
    }

    private static void lmb_slideAway_0(HudElement hudElement, float f, float f2, GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
        float obj = INSTANCE.hudHideProgress();
        if (!(obj >= 0.999F)) {
            if (obj <= 0.001F) {
                hudElement.extractRenderState(graphics, deltaTracker);
            } else {
                graphics.pose().pushMatrix();
                graphics.pose().translate(f * obj * graphics.guiWidth(), f2 * obj * graphics.guiHeight());
                hudElement.extractRenderState(graphics, deltaTracker);
                graphics.pose().popMatrix();
            }
        }
    }

    public static HudElement makeReturn503(HudElement hudElement, float f, float f2) {
        return (_p0, _p1) -> { ModulePreviewAnimator.writeValue869(hudElement, f, f2, _p0, _p1); };
    }

    public static HudElement makeReturn504(HudElement hudElement) {
        return (_p0, _p1) -> { ModulePreviewAnimator.writeValue870(hudElement, _p0, _p1); };
    }

    public static void writeValue869(HudElement hudElement, float f, float f2, GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
        lmb_slideAway_0(hudElement, f, f2, graphics, deltaTracker);
    }

    public static void writeValue870(HudElement hudElement, GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
        lmb_hideDuringPreview_0(hudElement, graphics, deltaTracker);
    }

    static {
        ModulePreviewAnimator instance = new ModulePreviewAnimator();
        INSTANCE = instance;
        Vec3 up = new Vec3(0.0, 1.0, 0.0);
        UP = up;
    }

    public record Phases(float pull, float orbit) {
        @Override
        public final String toString() {
            return RecordSupport.toString(this, ModulePreviewAnimator.Phases.class, "pull;orbit", "1:pull\n1:orbit");
        }

        @Override
        public final int hashCode() {
            return RecordSupport.hashCode(this, ModulePreviewAnimator.Phases.class, "pull;orbit", "1:pull\n1:orbit");
        }

        @Override
        public final boolean equals(Object obj) {
            return RecordSupport.equals(this, obj, ModulePreviewAnimator.Phases.class, "pull;orbit", "1:pull\n1:orbit");
        }
    }

    public record Pose(Vec3 position, float yaw, float pitch) {
        @Override
        public final String toString() {
            return RecordSupport.toString(this, ModulePreviewAnimator.Pose.class, "position;yaw;pitch", "1:position\n1:yaw\n1:pitch");
        }

        @Override
        public final int hashCode() {
            return RecordSupport.hashCode(this, ModulePreviewAnimator.Pose.class, "position;yaw;pitch", "1:position\n1:yaw\n1:pitch");
        }

        @Override
        public final boolean equals(Object obj) {
            return RecordSupport.equals(this, obj, ModulePreviewAnimator.Pose.class, "position;yaw;pitch", "1:position\n1:yaw\n1:pitch");
        }
    }

}
