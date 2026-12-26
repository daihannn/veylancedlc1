package ru.veylance.client.cosmetic;
import ru.veylance.client.util.ChatHandPicker;
import ru.veylance.client.module.ModuleRegistry;
import ru.veylance.client.util.ModuleSuspension;
import ru.veylance.client.module.visuals.ViewModelModule;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import com.mojang.math.Axis;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.SubmitNodeCollector.CustomGeometryRenderer;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.FirstPersonHandsAndItemsRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity.SwingDescription;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.PlayerModelType;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public final class KnifeCosmeticRenderer {
    private static final float ratio738 = 0.15F;
    private static final float ratio739 = 0.7F;
    private static Object thirdPersonItemState;
    private static ItemStack thirdPersonStack;
    private static boolean thirdPersonLeftHand;
    private static Player thirdPersonPlayer;
    private static String activeKnifeId;
    private static BedrockModel.Clip currentClip;
    private static BedrockModel.Clip previousClip;
    private static long clipStartedNanos;
    private static float previousClipTime;
    private static float lastSoundTime;
    private static int meleeVariant;
    private static int lastSelectedSlot = -1;
    private static boolean wasHoldingKnife;
    private static SwingDescription lastSwing;

    private KnifeCosmeticRenderer() {
    }

    private static float secondsSince(long startedNanos) {
        return (float)(System.nanoTime() - startedNanos) / 1.0E9F;
    }

    private static void play(KnifeCatalog.Model model, BedrockModel.Clip clip) {
        if (clip != null) {
            if (currentClip != null) {
                previousClip = currentClip;
                previousClipTime = currentClip.local(secondsSince(clipStartedNanos));
            }

            currentClip = clip;
            clipStartedNanos = System.nanoTime();
            lastSoundTime = -1.0F;
            activeKnifeId = model.knife.id();
        }
    }

    private static BedrockModel.Clip pick(KnifeCatalog.Model model, String prefix) {
        List obj = model.variants(prefix);
        return obj.isEmpty() ? null : (BedrockModel.Clip)obj.get(ThreadLocalRandom.current().nextInt(obj.size()));
    }

    private static boolean playing(String prefix) {
        return currentClip != null
            && (currentClip.name.equals(prefix) || currentClip.name.startsWith(prefix + "_"))
            && secondsSince(clipStartedNanos) < currentClip.duration;
    }

    public static void beginHandSubmission(Object mainHandState, Object offHandState) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player != null) {
            KnifeCatalog.Model obj = localModel();
            boolean wasHoldingKnife2 = obj != null && replacesLocalStack(player.getMainHandItem());
            int selectedSlot = player.getInventory().getSelectedSlot();
            if (wasHoldingKnife2 && (!obj.knife.id().equals(activeKnifeId) || currentClip == null)) {
                previousClip = null;
                currentClip = null;
                activeKnifeId = obj.knife.id();
            }

            if (wasHoldingKnife2 && (!wasHoldingKnife || selectedSlot != lastSelectedSlot)) {
                previousClip = null;
                currentClip = null;
                play(obj, pick(obj, "draw"));
            }

            wasHoldingKnife = wasHoldingKnife2;
            lastSelectedSlot = selectedSlot;
            SwingDescription currentSwing = player.getCurrentSwing();
            if (wasHoldingKnife2 && currentSwing != null && currentSwing != lastSwing && currentSwing.hand() == InteractionHand.MAIN_HAND && !playing("draw")) {
                BedrockModel.Clip obj2 = player.fallDistance > 0.0 && !player.onGround() && !player.isInWater() && !player.onClimbable()
                    ? (BedrockModel.Clip)obj.clips.get("melee_3")
                    : null;
                if (obj2 == null) {
                    obj2 = (BedrockModel.Clip)obj.clips.get("melee_" + (meleeVariant + 1));
                    meleeVariant ^= 1;
                }

                play(obj, obj2);
            }

            lastSwing = currentSwing;
            if (wasHoldingKnife2) {
                if (currentClip == null || !currentClip.looping && secondsSince(clipStartedNanos) >= currentClip.duration) {
                    play(obj, (BedrockModel.Clip)obj.clips.get("static_idle"));
                }

                sounds();
            }
        }
    }

    private static void sounds() {
        if (currentClip != null && currentClip.soundTimes.length != 0) {
            float lastSoundTime2 = currentClip.local(secondsSince(clipStartedNanos));
            if (lastSoundTime2 < lastSoundTime) {
                lastSoundTime = -1.0F;
            }

            for (int i = 0; i < currentClip.soundTimes.length; i++) {
                if (currentClip.soundTimes[i] > lastSoundTime && currentClip.soundTimes[i] <= lastSoundTime2) {
                    KnifeSounds.play(currentClip.soundEffects[i], 0.7F);
                }
            }

            lastSoundTime = lastSoundTime2;
        }
    }

    public static void endHandSubmission() {
    }

    public static boolean submitFirstPersonHands(
        PoseStack poseStack, SubmitNodeCollector collector, int packedLight, AvatarRenderState avatarState, FirstPersonHandsAndItemsRenderState handsState
    ) {
        KnifeCatalog.Model obj = localModel();
        if (obj == null) {
            return false;
        }

        BedrockModel geometry = obj.geometry;
        Matrix4f[] matrixArr = geometry.newPoseArray();
        float f = currentClip == null ? 0.0F : currentClip.local(secondsSince(clipStartedNanos));
        float f2 = previousClip == null ? 1.0F : Math.min(1.0F, secondsSince(clipStartedNanos) / 0.15F);
        if (f2 >= 1.0F) {
            previousClip = null;
        }

        if (previousClip != null) {
            geometry.samplePose(matrixArr, previousClip, previousClipTime, currentClip, f, smooth(f2));
        } else {
            geometry.samplePose(matrixArr, currentClip, f, null, 0.0F, 0.0F);
        }

        Matrix4f obj2 = geometry.bonePivotTransform(matrixArr, obj.idleViewBoneIndex).invert();
        boolean flag = avatarState.mainArm == HumanoidArm.LEFT;
        boolean flag2 = handsState.handRenderSelection.renderOffHand && !handsState.offHandItem.isEmpty();
        boolean flag3 = avatarState.isUsingItem && avatarState.useItemHand == InteractionHand.OFF_HAND;
        HumanoidArm opposite = avatarState.mainArm.getOpposite();
        ItemStackRenderState itemStackRenderState = flag ? avatarState.rightHandItemState : avatarState.leftHandItemState;
        boolean flag4 = flag2
            && obj.leftHandBoneIndex >= 0
            && !flag3
            && !handsState.offHandItem.has(DataComponents.MAP_ID)
            && ItemStack.isSameItemSameComponents(handsState.offHandItem, avatarState.getUseItemStackForArm(opposite))
            && !itemStackRenderState.isEmpty();
        AvatarRenderer renderer = Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(avatarState);
        ViewModelModule viewModelModule = (ViewModelModule)ModuleRegistry.INSTANCE.getByClass(ViewModelModule.class);
        HumanoidArm humanoidArm = ChatHandPicker.setCapturedArm(avatarState.mainArm);

        try {
            poseStack.pushPose();
            applyViewModel(poseStack, viewModelModule, avatarState.mainArm, flag);
            poseStack.mulPose(obj2);
            submitLocalSkin(poseStack, collector, packedLight, obj, matrixArr, flag2);
            if (obj.rightHandBoneIndex >= 0 && !avatarState.isInvisible) {
                submitArmAndItem(poseStack, matrixArr[obj.rightHandBoneIndex], flag, renderer, avatarState, avatarState.mainArm, collector, packedLight, null);
            }

            poseStack.popPose();
            if (flag4 || obj.leftHandBoneIndex >= 0 && !flag2 && !avatarState.isInvisible) {
                ChatHandPicker.setCapturedArm(opposite);
                poseStack.pushPose();
                applyViewModel(poseStack, viewModelModule, opposite, flag);
                if (flag4) {
                    Matrix4f obj3 = carryPose(obj2.mul(matrixArr[obj.leftHandBoneIndex]), avatarState.skin.model() == PlayerModelType.SLIM);
                    submitArmAndItem(poseStack, obj3, flag, renderer, avatarState, opposite, collector, packedLight, itemStackRenderState);
                } else {
                    poseStack.mulPose(obj2);
                    submitArmAndItem(poseStack, matrixArr[obj.leftHandBoneIndex], flag, renderer, avatarState, opposite, collector, packedLight, null);
                }

                poseStack.popPose();
            }
        } finally {
            ChatHandPicker.setCapturedArm(humanoidArm);
        }

        return flag4;
    }

    private static void applyViewModel(PoseStack poseStack, ViewModelModule viewModel, HumanoidArm arm, boolean mirror) {
        if (viewModel != null) {
            viewModel.render178(poseStack, arm);
        }

        if (mirror) {
            poseStack.scale(-1.0F, 1.0F, 1.0F);
        }

        poseStack.scale(0.0625F, 0.0625F, 0.0625F);
    }

    private static float smooth(float progress) {
        return progress * progress * (3.0F - 2.0F * progress);
    }

    public static Matrix4f carryPose(Matrix4f transform, boolean slim) {
        float obj = slim ? 5.5F : 6.0F;
        Vector3f vector3f = transform.transformPosition(obj, 20.0F, -2.0F, new Vector3f());
        Vector3f vector3f2 = transform.transformDirection(0.0F, 1.0F, 0.0F, new Vector3f());
        if (vector3f2.lengthSquared() > 1.0E-6F) {
            vector3f2.normalize();
        }

        return new Matrix4f()
            .translation(
                -8.0F + Mth.clamp(vector3f.x * 0.1F, -1.25F, 1.25F),
                -4.0F + Mth.clamp(vector3f.y * 0.08F, -1.0F, 1.0F),
                -17.0F + Mth.clamp(vector3f.z * 0.06F, -1.0F, 1.0F)
            )
            .rotateY((float)Math.toRadians(-22.0F + 6.0F * vector3f2.x))
            .rotateX((float)Math.toRadians(-65.0F + 6.0F * vector3f2.y))
            .rotateY((float) Math.PI)
            .translate(-obj, -20.0F, 2.0F);
    }

    private static void submitArmAndItem(
        PoseStack poseStack,
        Matrix4f transform,
        boolean mirror,
        AvatarRenderer renderer,
        AvatarRenderState avatarState,
        HumanoidArm arm,
        SubmitNodeCollector collector,
        int packedLight,
        ItemStackRenderState itemState
    ) {
        boolean obj = arm == HumanoidArm.RIGHT;
        ModelPart modelPart = obj ? ((net.minecraft.client.model.player.PlayerModel)renderer.getModel()).rightArm : ((net.minecraft.client.model.player.PlayerModel)renderer.getModel()).leftArm;
        PartPose initialPose = modelPart.getInitialPose();
        poseStack.pushPose();
        poseStack.mulPose(transform);
        if (mirror) {
            poseStack.scale(-1.0F, 1.0F, 1.0F);
        }

        poseStack.translate(0.0F, 8.0F, 0.0F);
        poseStack.scale(16.0F, 16.0F, 16.0F);
        poseStack.translate(initialPose.x() / 16.0F, initialPose.y() / 16.0F, initialPose.z() / 16.0F);
        if (!avatarState.isInvisible) {
            poseStack.pushPose();
            poseStack.rotate(new Quaternionf().rotationZ(obj ? -0.1F : 0.1F));
            poseStack.translate(-initialPose.x() / 16.0F, -initialPose.y() / 16.0F, -initialPose.z() / 16.0F);
            Identifier id = avatarState.skin.body().texturePath();
            if (obj) {
                renderer.renderRightHand(poseStack, collector, packedLight, id, avatarState.showRightSleeve);
            } else {
                renderer.renderLeftHand(poseStack, collector, packedLight, id, avatarState.showLeftSleeve);
            }

            poseStack.popPose();
        }

        if (itemState != null) {
            int obj2 = obj ? 1 : -1;
            if (avatarState.skin.model() == PlayerModelType.SLIM) {
                poseStack.translate(obj2 * 0.5F / 16.0F, 0.0F, 0.0F);
            }

            poseStack.rotateDegrees(Axis.XP, -90.0F);
            poseStack.rotateDegrees(Axis.YP, 180.0F);
            poseStack.translate(obj2 / 16.0F, 0.125F, -0.625F);
            itemState.submit(poseStack, collector, packedLight, OverlayTexture.NO_OVERLAY, 0);
        }

        poseStack.popPose();
    }

    private static void submitLocalSkin(
        PoseStack poseStack, SubmitNodeCollector collector, int packedLight, KnifeCatalog.Model model, Matrix4f[] boneTransforms, boolean showOffHand
    ) {
        submitKnife(poseStack, collector, packedLight, model, boneTransforms, showOffHand, CosmeticManager.INSTANCE.resolveLabel17());
    }

    private static void submitKnife(
        PoseStack poseStack,
        SubmitNodeCollector collector,
        int packedLight,
        KnifeCatalog.Model model,
        Matrix4f[] boneTransforms,
        boolean showOffHand,
        String skinId
    ) {
        KnifeCatalog.Paint obj = model.paint(skinId);
        int i = showOffHand ? model.leftPushBoneIndex : -1;
        collector.submitCustomGeometry(
            poseStack,
            RenderTypes.entityCutout(model.textureAtlas.id()),
            ChatHandPicker.attachTexture(model.textureAtlas, makeCustomGeometryRenderer7(model, boneTransforms, i, obj, packedLight))
        );
        if (obj.skinTexture != null) {
            collector.submitCustomGeometry(
                poseStack,
                RenderTypes.entityCutout(obj.skinTexture.id()),
                ChatHandPicker.attachTexture(obj.skinTexture, makeCustomGeometryRenderer8(model, boneTransforms, i, obj, packedLight))
            );
        }
    }

    private static void emitVertex(
        VertexConsumer consumer,
        Pose pose,
        float x,
        float y,
        float z,
        float u,
        float v,
        float normalX,
        float normalY,
        float normalZ,
        int color,
        int packedLight
    ) {
        consumer.addVertex(pose, x, y, z)
            .setColor(color)
            .setUv(u, v)
            .setOverlay(OverlayTexture.NO_OVERLAY)
            .setLight(packedLight)
            .setNormal(pose, normalX, normalY, normalZ);
    }

    public static void captureThirdPersonItem(Object itemState, ItemStack stack, boolean leftHand, Player player) {
        thirdPersonItemState = itemState;
        thirdPersonStack = stack;
        thirdPersonLeftHand = leftHand;
        thirdPersonPlayer = player;
    }

    public static void clearThirdPersonItem() {
        thirdPersonItemState = null;
        thirdPersonStack = ItemStack.EMPTY;
        thirdPersonPlayer = null;
    }

    public static boolean submitThirdPersonItem(Object itemState, PoseStack poseStack, SubmitNodeCollector collector, int packedLight) {
        if (itemState != null && itemState == thirdPersonItemState && !thirdPersonStack.isEmpty() && thirdPersonStack.is(ItemTags.SWORDS)) {
            KnifeCatalog.Model obj = playerModel(thirdPersonPlayer);
            if (obj == null) {
                return false;
            }

            Matrix4f[] obj2 = obj.geometry.newPoseArray();
            obj.geometry.samplePose(obj2, null, 0.0F, null, 0.0F, 0.0F);
            KnifeCatalog.Placement placement = thirdPersonLeftHand ? obj.leftHandPlacement : obj.rightHandPlacement;
            float f = thirdPersonLeftHand ? -1.0F : 1.0F;
            poseStack.pushPose();
            poseStack.translate(f * placement.tx() / 16.0F, placement.ty() / 16.0F, placement.tz() / 16.0F);
            poseStack.rotate(
                new Quaternionf()
                    .rotationXYZ((float)Math.toRadians(placement.rx()), (float)Math.toRadians(f * placement.ry()), (float)Math.toRadians(f * placement.rz()))
            );
            poseStack.scale(placement.sx() / 16.0F, placement.sy() / 16.0F, placement.sz() / 16.0F);
            poseStack.mulPose(obj.geometry.bonePivotTransform(obj2, obj.thirdPersonHandBoneIndex).invert());
            submitKnife(poseStack, collector, packedLight, obj, obj2, false, RemoteCosmeticResolver.knifeSkin(thirdPersonPlayer));
            poseStack.popPose();
            return true;
        } else {
            return false;
        }
    }

    private static KnifeCatalog.Model localModel() {
        return itemModel(CosmeticManager.INSTANCE.resolveItem(CosmeticManager.Slot.KNIFE));
    }

    private static KnifeCatalog.Model playerModel(Player player) {
        return itemModel(RemoteCosmeticResolver.wornCosmetic(player, CosmeticManager.Slot.KNIFE));
    }

    private static KnifeCatalog.Model itemModel(CosmeticManager.Item item) {
        return item != null && item.id().startsWith("knife_") ? KnifeCatalog.model(item.id().substring("knife_".length())) : null;
    }

    public static boolean isLocalKnifeActive() {
        return !ModuleSuspension.isSuspended() && localModel() != null;
    }

    public static boolean replacesLocalStack(ItemStack stack) {
        return !stack.isEmpty() && stack.is(ItemTags.SWORDS) && !ModuleSuspension.isSuspended() && localModel() != null;
    }

    public static boolean replacesPlayerStack(ItemStack stack, Player player) {
        return !stack.isEmpty() && stack.is(ItemTags.SWORDS) && playerModel(player) != null;
    }

    public static void handleInspectKey(Minecraft minecraft, int key, int action) {
        if (action == 1
            && key == CosmeticManager.INSTANCE.computeIndex61()
            && minecraft.player != null
            && minecraft.gui.screen() == null
            && replacesLocalStack(minecraft.player.getMainHandItem())) {
            KnifeCatalog.Model obj = localModel();
            if (obj != null
                && !playing("draw")
                && !playing("melee")
                && (!playing("inspect") || !(secondsSince(clipStartedNanos) < currentClip.duration - 0.3F))) {
                play(obj, pick(obj, "inspect"));
            }
        }
    }

    private static void lmb_submitKnife_2(
        KnifeCatalog.Model model, Matrix4f[] matrixArr, int i, KnifeCatalog.Paint paint, int i2, Pose pose, VertexConsumer vertexConsumer
    ) {
        model.geometry.emit(matrixArr, new Matrix4f(), i, makeSink3(paint, vertexConsumer, pose, i2));
    }

    private static void lmb_submitKnife_3(
        KnifeCatalog.Paint paint,
        VertexConsumer vertexConsumer,
        Pose pose,
        int i,
        BedrockModel.Quad quad,
        int i2,
        float f,
        float f2,
        float f3,
        float f4,
        float f5,
        float f6,
        float f7,
        float f8
    ) {
        if (paint.usesSkin(quad.quadId)) {
            emitVertex(
                vertexConsumer, pose, f, f2, f3, paint.u(quad.quadId, i2), paint.v(quad.quadId, i2), f6, f7, f8, paint.faceColor(quad.quadId), i
            );
        }
    }

    private static void lmb_submitKnife_0(
        KnifeCatalog.Model model, Matrix4f[] matrixArr, int i, KnifeCatalog.Paint paint, int i2, Pose pose, VertexConsumer vertexConsumer
    ) {
        model.geometry.emit(matrixArr, new Matrix4f(), i, makeSink4(paint, vertexConsumer, pose, i2));
    }

    private static void lmb_submitKnife_1(
        KnifeCatalog.Paint paint,
        VertexConsumer vertexConsumer,
        Pose pose,
        int i,
        BedrockModel.Quad quad,
        int i2,
        float f,
        float f2,
        float f3,
        float f4,
        float f5,
        float f6,
        float f7,
        float f8
    ) {
        if (!paint.usesSkin(quad.quadId)) {
            emitVertex(vertexConsumer, pose, f, f2, f3, f4, f5, f6, f7, f8, -1, i);
        }
    }

    public static CustomGeometryRenderer makeCustomGeometryRenderer7(KnifeCatalog.Model model, Matrix4f[] matrixArr, int i, KnifeCatalog.Paint paint, int i2) {
        return (_p0, _p1) -> { KnifeCosmeticRenderer.writeValue316(model, matrixArr, i, paint, i2, _p0, _p1); };
    }

    public static CustomGeometryRenderer makeCustomGeometryRenderer8(KnifeCatalog.Model model, Matrix4f[] matrixArr, int i, KnifeCatalog.Paint paint, int i2) {
        return (_p0, _p1) -> { KnifeCosmeticRenderer.writeValue317(model, matrixArr, i, paint, i2, _p0, _p1); };
    }

    public static BedrockModel.Sink makeSink3(KnifeCatalog.Paint paint, VertexConsumer vertexConsumer, Pose pose, int i) {
        return (_p0, _p1, _p2, _p3, _p4, _p5, _p6, _p7, _p8, _p9) -> {
            KnifeCosmeticRenderer.writeValue318(
            paint, vertexConsumer, pose, i, _p0, _p1, _p2, _p3, _p4, _p5, _p6, _p7, _p8, _p9
            );
        };
    }

    public static BedrockModel.Sink makeSink4(KnifeCatalog.Paint paint, VertexConsumer vertexConsumer, Pose pose, int i) {
        return (_p0, _p1, _p2, _p3, _p4, _p5, _p6, _p7, _p8, _p9) -> {
            KnifeCosmeticRenderer.writeValue319(
            paint, vertexConsumer, pose, i, _p0, _p1, _p2, _p3, _p4, _p5, _p6, _p7, _p8, _p9
            );
        };
    }

    public static void writeValue316(KnifeCatalog.Model model, Matrix4f[] matrixArr, int i, KnifeCatalog.Paint paint, int i2, Pose pose, VertexConsumer vertexConsumer) {
        lmb_submitKnife_0(model, matrixArr, i, paint, i2, pose, vertexConsumer);
    }

    public static void writeValue317(KnifeCatalog.Model model, Matrix4f[] matrixArr, int i, KnifeCatalog.Paint paint, int i2, Pose pose, VertexConsumer vertexConsumer) {
        lmb_submitKnife_2(model, matrixArr, i, paint, i2, pose, vertexConsumer);
    }

    public static void writeValue318(
        KnifeCatalog.Paint paint,
        VertexConsumer vertexConsumer,
        Pose pose,
        int i,
        BedrockModel.Quad quad,
        int i2,
        float f,
        float f2,
        float f3,
        float f4,
        float f5,
        float f6,
        float f7,
        float f8
    ) {
        lmb_submitKnife_3(paint, vertexConsumer, pose, i, quad, i2, f, f2, f3, f4, f5, f6, f7, f8);
    }

    public static void writeValue319(
        KnifeCatalog.Paint paint,
        VertexConsumer vertexConsumer,
        Pose pose,
        int i,
        BedrockModel.Quad quad,
        int i2,
        float f,
        float f2,
        float f3,
        float f4,
        float f5,
        float f6,
        float f7,
        float f8
    ) {
        lmb_submitKnife_1(paint, vertexConsumer, pose, i, quad, i2, f, f2, f3, f4, f5, f6, f7, f8);
    }

    static {
        ItemStack empty = ItemStack.EMPTY;
        thirdPersonStack = empty;
    }

}
