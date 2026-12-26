package ru.veylance.client.util;
import ru.veylance.client.module.visuals.BlockBreakModule;
import ru.veylance.client.module.visuals.BlockOverlayModule;
import ru.veylance.client.module.ModuleRegistry;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import com.mojang.math.Axis;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.SubmitNodeCollector.CustomGeometryRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class BlockPreviewAnimation {
    private static final float ratio1379 = 1.3F;
    private static final float ratio1380 = 1.0F;
    private static final float ratio1381 = 1.75F;
    private static final float ratio1382 = 2.7F;
    private static final float ratio1383 = 4.0F;
    private static final float ratio1384 = 4.6F;
    private static final float ratio1385 = 1.4F;
    private static final float ratio1386 = 6.6F;
    private static final float ratio1387 = 3.2F;
    private static BlockPreviewAnimation.Mode mode;
    private static long modeStartedNanos;
    private static boolean breakTriggered;
    private static float playerScale = 1.0F;
    private static float cubeScale;
    private static float ratio1388;
    private static float ratio1389;
    private static float playerYawOffset;
    private static float ratio1390;
    private static float ratio1391;
    private static float ratio1392;
    private static AABB previewBounds;
    private static boolean overlayReady;
    private static boolean closing;
    private static long closeStartedNanos;
    private static float closeCubeScale;
    private static float closePlayerScale;
    private static float closePlayerYawOffset;
    private static final float ratio1393 = 1.3F;
    private static float snappedPlayerYaw;

    private BlockPreviewAnimation() {
    }

    private static BlockPreviewAnimation.Mode selectedMode() {
        ModuleRegistry instance = ModuleRegistry.INSTANCE;
        if (instance == null || !BlockPreviewAnimation.NameTagsPreviewBridge.showsPlayer()) {
            return BlockPreviewAnimation.Mode.NONE;
        } else if (ModulePreviewSelection.isSelectedAndVisible(instance.getByClass(BlockBreakModule.class))) {
            return BlockPreviewAnimation.Mode.BREAK;
        } else {
            return ModulePreviewSelection.isSelectedAndVisible(instance.getByClass(BlockOverlayModule.class))
                ? BlockPreviewAnimation.Mode.OVERLAY
                : BlockPreviewAnimation.Mode.NONE;
        }
    }

    private static void update(float partialTick) {
        BlockPreviewAnimation.Mode mode2 = selectedMode();
        long l = System.nanoTime();
        LocalPlayer player = Minecraft.getInstance().player;
        if (mode2 != mode && !closing && mode != BlockPreviewAnimation.Mode.NONE && (cubeScale > 0.01F || playerScale < 0.99F)) {
            closing = true;
            overlayReady = false;
            closeStartedNanos = l;
            closeCubeScale = cubeScale;
            closePlayerScale = playerScale;
            closePlayerYawOffset = playerYawOffset;
        }

        if (closing) {
            float obj = (float)(l - closeStartedNanos) / 1.0E9F / 1.3F;
            if (obj < 1.0F && player != null) {
                cubeScale = closeCubeScale * (1.0F - smooth(obj / 0.45F));
                float f4 = smooth((obj - 0.15F) / 0.85F);
                playerScale = closePlayerScale + (1.0F - closePlayerScale) * f4;
                playerYawOffset = closePlayerYawOffset % 360.0F + (1.0F - f4) * (1.0F - f4) * 540.0F;
                ratio1389 = (1.0F - cubeScale) * 180.0F;
                ratio1392 = 0.0F;
                ratio1390 = 0.0F;
                ratio1391 = 0.0F;
                ratio1388 = 0.0F;
                double d3 = Mth.lerp(partialTick, player.xOld, player.getX());
                double d4 = Mth.lerp(partialTick, player.yOld, player.getY());
                double d = Mth.lerp(partialTick, player.zOld, player.getZ());
                previewBounds = new AABB(d3 - 0.5, d4, d - 0.5, d3 + 0.5, d4 + 1.0, d + 0.5);
                return;
            }

            closing = false;
            mode = BlockPreviewAnimation.Mode.NONE;
        }

        if (mode2 != mode) {
            mode = mode2;
            modeStartedNanos = l;
            overlayReady = false;
            breakTriggered = false;
            if (player != null) {
                snappedPlayerYaw = Math.round(player.getYRot() / 90.0F) * 90.0F;
            }
        }

        if (mode != BlockPreviewAnimation.Mode.NONE && player != null) {
            float obj3 = (float)(l - modeStartedNanos) / 1.0E9F;
            float f = mode == BlockPreviewAnimation.Mode.BREAK ? obj3 % 6.6F : obj3;
            if (mode == BlockPreviewAnimation.Mode.BREAK && f < 0.05F) {
                breakTriggered = false;
            }

            if (!(f < 4.0F) && mode != BlockPreviewAnimation.Mode.OVERLAY) {
                cubeScale = 0.0F;
                ratio1388 = 0.0F;
                float f5 = smooth((f - 4.6F) / 1.4F);
                playerScale = f < 4.6F ? 0.0F : f5;
                playerYawOffset = f < 4.6F ? 0.0F : 720.0F * (1.0F - f5) * (1.0F - f5);
            } else {
                float obj2 = Mth.clamp(f / 1.3F, 0.0F, 1.0F);
                playerYawOffset = 1080.0F * obj2 * obj2 * obj2;
                playerScale = 1.0F - smooth((f - 0.45F) / 0.84999996F);
                if (f < 1.0F) {
                    cubeScale = 0.0F;
                } else {
                    cubeScale = 1.0F;
                    float f2 = Mth.clamp((f - 1.0F) / 0.75F, 0.0F, 1.0F);
                    ratio1390 = 3.2F * (1.0F - f2 * f2);
                    float f3 = f - 1.75F;
                    ratio1391 = f3 < 0.0F ? -0.12F * f2 : (float)(Math.exp(-f3 * 4.2) * Math.cos(f3 * 15.0F) * 0.42);
                    if (f3 > 0.0F && f3 < 0.35F) {
                        ratio1390 = (float)(Math.sin(f3 / 0.35 * Math.PI) * 0.35 * Math.exp(-f3 * 2.0F));
                    }

                    ratio1389 = (1.0F - smooth(f2)) * 200.0F;
                }

                ratio1392 = mode == BlockPreviewAnimation.Mode.BREAK && f > 2.7F ? (float)Math.sin((f - 2.7F) * 3.2) * 0.035F : 0.0F;
                overlayReady = f > 2.7F;
                ratio1388 = mode == BlockPreviewAnimation.Mode.BREAK && f > 3.3F ? (f - 3.3F) / 0.7F : 0.0F;
            }

            if (mode == BlockPreviewAnimation.Mode.BREAK && f >= 4.0F && !breakTriggered) {
                breakTriggered = true;
                if (previewBounds != null) {
                    BlockBreakModule blockBreakModule = (BlockBreakModule)ModuleRegistry.INSTANCE.getByClass(BlockBreakModule.class);
                    if (blockBreakModule != null) {
                        blockBreakModule.apply21(previewBounds);
                    }
                }
            }

            double obj4 = Mth.lerp(partialTick, player.xOld, player.getX());
            double d5 = Mth.lerp(partialTick, player.yOld, player.getY());
            double d2 = Mth.lerp(partialTick, player.zOld, player.getZ());
            previewBounds = new AABB(obj4 - 0.5, d5, d2 - 0.5, obj4 + 0.5, d5 + 1.0, d2 + 0.5);
        } else {
            playerScale = 1.0F;
            playerYawOffset = 0.0F;
            cubeScale = 0.0F;
            previewBounds = null;
        }
    }

    public static AABB overlayBounds(BlockOverlayModule module) {
        return mode == BlockPreviewAnimation.Mode.OVERLAY && cubeScale > 0.6F && overlayReady && !closing ? previewBounds : null;
    }

    public static void applyPlayerState(LivingEntity entity, LivingEntityRenderState renderState) {
        if ((mode != BlockPreviewAnimation.Mode.NONE || closing) && entity == Minecraft.getInstance().player) {
            renderState.scale = renderState.scale * Math.max(0.001F, playerScale);
            renderState.bodyRot = renderState.bodyRot + playerYawOffset;
            if (playerScale < 0.02F) {
                renderState.isInvisible = true;
            }
        }
    }

    public static void submit(LevelRenderContext context) {
        if (!ModuleSuspension.isSuspended()) {
            update(Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(true));
            LocalPlayer player = Minecraft.getInstance().player;
            if ((mode != BlockPreviewAnimation.Mode.NONE || closing) && previewBounds != null && !(cubeScale < 0.01F) && player != null) {
                Identifier obj = player.getSkin().body().texturePath();
                Vec3 pos = context.levelState().cameraRenderState.pos;
                Vec3 center = previewBounds.getCenter();
                PoseStack poseStack2 = context.poseStack();
                poseStack2.pushPose();
                float f = (float)(System.nanoTime() % 1000000000000L) / 1.0E9F;
                float f2 = ratio1388 * ratio1388 * 0.06F;
                float f3 = 1.0F - ratio1391 + ratio1392;
                float f4 = 1.0F + ratio1391 * 0.6F - ratio1392 * 0.5F;
                poseStack2.translate(
                    center.x - pos.x + Math.sin(f * 61.0F) * f2,
                    center.y - 0.5 + 0.5 * f3 - pos.y + ratio1390 + Math.sin(f * 47.0F) * f2 * 0.5,
                    center.z - pos.z + Math.cos(f * 53.0F) * f2
                );
                poseStack2.rotateDegrees(Axis.YP, 180.0F - snappedPlayerYaw + ratio1389);
                poseStack2.rotateDegrees(Axis.ZP, ratio1388 * (float)Math.sin(f * 40.0F) * 4.0F);
                poseStack2.scale(cubeScale * f4, cubeScale * f3, cubeScale * f4);
                context.submitNodeCollector().submitCustomGeometry(poseStack2, RenderTypes.entityCutout(obj), ((CustomGeometryRenderer)((_p0, _p1) -> { BlockPreviewAnimation.writeValue114(_p0, _p1); })));
                poseStack2.popPose();
            }
        }
    }

    private static void drawSkinCube(Pose pose, VertexConsumer vertices) {
        drawFace(pose, vertices, new float[]{-0.5F, -0.5F, -0.5F, 0.5F, -0.5F, -0.5F, 0.5F, 0.5F, -0.5F, -0.5F, 0.5F, -0.5F}, 8, 8, 0.0F, 0.0F, -1.0F);
        drawFace(pose, vertices, new float[]{0.5F, -0.5F, 0.5F, -0.5F, -0.5F, 0.5F, -0.5F, 0.5F, 0.5F, 0.5F, 0.5F, 0.5F}, 24, 8, 0.0F, 0.0F, 1.0F);
        drawFace(pose, vertices, new float[]{-0.5F, -0.5F, 0.5F, -0.5F, -0.5F, -0.5F, -0.5F, 0.5F, -0.5F, -0.5F, 0.5F, 0.5F}, 0, 8, -1.0F, 0.0F, 0.0F);
        drawFace(pose, vertices, new float[]{0.5F, -0.5F, -0.5F, 0.5F, -0.5F, 0.5F, 0.5F, 0.5F, 0.5F, 0.5F, 0.5F, -0.5F}, 16, 8, 1.0F, 0.0F, 0.0F);
        drawFace(pose, vertices, new float[]{-0.5F, 0.5F, -0.5F, 0.5F, 0.5F, -0.5F, 0.5F, 0.5F, 0.5F, -0.5F, 0.5F, 0.5F}, 8, 0, 0.0F, 1.0F, 0.0F);
        drawFace(pose, vertices, new float[]{-0.5F, -0.5F, 0.5F, 0.5F, -0.5F, 0.5F, 0.5F, -0.5F, -0.5F, -0.5F, -0.5F, -0.5F}, 16, 0, 0.0F, -1.0F, 0.0F);
    }

    private static void drawFace(Pose pose, VertexConsumer vertices, float[] positions, int textureX, int textureY, float normalX, float normalY, float normalZ) {
        float obj = textureX / 64.0F;
        float f = (textureX + 8) / 64.0F;
        float f2 = textureY / 64.0F;
        float f3 = (textureY + 8) / 64.0F;
        float[][] floats = new float[][]{{obj, f3}, {f, f3}, {f, f2}, {obj, f2}};

        for (int i = 0; i < 4; i++) {
            vertices.addVertex(pose, positions[i * 3], positions[i * 3 + 1], positions[i * 3 + 2])
                .setColor(-1)
                .setUv(floats[i][0], floats[i][1])
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(15728880)
                .setNormal(pose, normalX, normalY, normalZ);
        }
    }

    private static float smooth(float progress) {
        progress = Mth.clamp(progress, 0.0F, 1.0F);
        return progress * progress * (3.0F - 2.0F * progress);
    }

    private static float easeOutBack(float progress) {
        progress = Mth.clamp(progress, 0.0F, 1.0F);
        float f = progress - 1.0F;
        return 1.0F + 2.9F * f * f * f + 1.9F * f * f;
    }

    private static void lmb_submit_0(Pose pose, VertexConsumer vertexConsumer) {
        drawSkinCube(pose, vertexConsumer);
    }

    public static void writeValue114(Pose pose, VertexConsumer vertexConsumer) {
        lmb_submit_0(pose, vertexConsumer);
    }

    static {
        BlockPreviewAnimation.Mode mode2 = BlockPreviewAnimation.Mode.NONE;
        mode = mode2;
    }

    public enum Mode {
        NONE,
        BREAK,
        OVERLAY;

        private static BlockPreviewAnimation.Mode[] $values() {
            return new BlockPreviewAnimation.Mode[]{NONE, BREAK, OVERLAY};
        }
    }

    public static final class NameTagsPreviewBridge {
        private NameTagsPreviewBridge() {
        }

        public static boolean showsPlayer() {
            return ModulePreviewAnimator.INSTANCE.isCameraOutsidePlayer();
        }
    }

}
