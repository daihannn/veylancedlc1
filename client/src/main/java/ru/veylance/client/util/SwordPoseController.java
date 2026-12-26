package ru.veylance.client.util;
import ru.veylance.client.module.ModuleRegistry;
import ru.veylance.client.module.visuals.SwingAnimationModule;
import ru.veylance.client.module.visuals.ViewModelModule;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.function.Predicate;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState.LayerRenderState;
import net.minecraft.client.resources.model.cuboid.ItemTransform;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import ru.veylance.mixin.ItemStackRenderStateAccessor;
import ru.veylance.mixin.ItemStackRenderStateLayerRenderStateAccessor;

public final class SwordPoseController {
    private static final float DEGREES_TO_RADIANS = (float) (Math.PI / 180.0);
    private static final Vector3f GRIP_ANCHOR;
    private static final SwordPoseController.State[] handStates;
    private static long frameNanos;
    private static Object playerIdentity;
    private static Object levelIdentity;

    private SwordPoseController() {
    }

    public static Quaternionf gripRotation(HumanoidArm arm) {
        return arm == HumanoidArm.RIGHT
            ? new Quaternionf().rotationY((float) (-Math.PI / 12)).rotateZ(2.0071287F)
            : new Quaternionf().rotationY((float) (Math.PI / 12)).rotateZ(-0.43633232F);
    }

    public static boolean isSword(ItemStack stack) {
        return stack != null && !stack.isEmpty() && stack.is(ItemTags.SWORDS);
    }

    private static boolean check345() {
        ViewModelModule viewModelModule = (ViewModelModule)ModuleRegistry.INSTANCE.getByClass(ViewModelModule.class);
        return viewModelModule != null && viewModelModule.isValid41();
    }

    public static void beginFrame(long nowNanos, Object player, Object level) {
        if (playerIdentity != player || levelIdentity != level || nowNanos < frameNanos) {
            for (SwordPoseController.State state : handStates) {
                state.reset();
            }

            playerIdentity = player;
            levelIdentity = level;
        }

        frameNanos = nowNanos;
        if (player instanceof LocalPlayer player2) {
            for (InteractionHand interactionHand : InteractionHand.values()) {
                ItemStack itemInHand = player2.getItemInHand(interactionHand);
                if (!isSword(itemInHand)) {
                    SwordPoseController.State obj = handStates[interactionHand.ordinal()];
                    obj.poseBlend.follow(nowNanos, 0.0F);
                    obj.itemSnapshot = itemInHand.isEmpty() ? ItemStack.EMPTY : itemInHand.copyWithCount(1);
                    obj.poseKey = "";
                    obj.transitionStartedNanos = Long.MIN_VALUE;
                    obj.suppressed = false;
                }
            }
        }
    }

    public static float poseBlend(InteractionHand hand) {
        return handStates[hand.ordinal()].poseBlend.get();
    }

    public static Quaternionf rotationDelta(InteractionHand hand) {
        return new Quaternionf(handStates[hand.ordinal()].appliedRotationDelta);
    }

    public static Matrix4f modelViewMatrix() {
        return new Matrix4f(RenderSystem.getModelViewStack());
    }

    public static Matrix4f itemTransform(ItemStackRenderState renderState, HumanoidArm arm) {
        PoseStack poseStack = new PoseStack();
        if (renderState instanceof ItemStackRenderStateAccessor itemStackRenderStateAccessor) {
            LayerRenderState[] obj = itemStackRenderStateAccessor.veylance$getLayers();

            for (int i = 0; i < itemStackRenderStateAccessor.veylance$getActiveLayerCount() && i < obj.length; i++) {
                if (obj[i] instanceof ItemStackRenderStateLayerRenderStateAccessor itemStackRenderStateLayerRenderStateAccessor) {
                    ItemTransform obj2 = itemStackRenderStateLayerRenderStateAccessor.veylance$getItemTransform();
                    if (obj2 != null) {
                        obj2.apply(arm == HumanoidArm.LEFT, poseStack.last());
                    }

                    poseStack.mulPose(new Matrix4f(itemStackRenderStateLayerRenderStateAccessor.veylance$getLocalTransform()));
                    return new Matrix4f(poseStack.last().pose());
                }
            }
        }

        return new Matrix4f().translate(-0.5F, -0.5F, -0.5F);
    }

    public static void render195(PoseStack poseStack, LocalPlayer player, ItemStack stack, HumanoidArm arm, float f, Matrix4f itemTransform) {
        apply(poseStack, player, stack, arm, f, itemTransform, true);
    }

    public static void applySwordPose(PoseStack poseStack, LocalPlayer player, ItemStack stack, HumanoidArm arm, float f, Matrix4f itemTransform) {
        apply(poseStack, player, stack, arm, f, itemTransform, false);
    }

    private static void apply(PoseStack poseStack, LocalPlayer player, ItemStack stack, HumanoidArm arm, float f, Matrix4f itemTransform, boolean flag) {
        if (player != null && itemTransform != null && isSword(stack) && frameNanos != Long.MIN_VALUE) {
            InteractionHand obj = arm == player.getMainArm() ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
            boolean suppressed = !check345()
                || player.isUsingItem()
                || player.isAutoSpinAttack()
                || player.getCurrentSwing() != null && player.getCurrentSwing().hand() == obj;
            Matrix4f matrix = modelViewMatrix().mul(poseStack.last().pose());
            Matrix4f matrix2 = new Matrix4f(matrix).mul(itemTransform);
            if (matrix2.isFinite() && !(Math.abs(matrix2.determinant3x3()) < 1.0E-8F)) {
                boolean obj2 = matrix2.determinant3x3() < 0.0F;
                Matrix4f matrix4f = new Matrix4f(matrix2);
                if (obj2) {
                    matrix4f.scale(-1.0F, 1.0F, 1.0F);
                }

                Quaternionf obj3 = matrix4f.getUnnormalizedRotation(new Quaternionf()).normalize();
                Quaternionf quaternionf = gripRotation(arm);
                if (obj2) {
                    quaternionf.rotateZ((float) (-Math.PI / 2));
                }

                Vector3f obj4 = matrix2.transformPosition(new Vector3f(GRIP_ANCHOR));
                SwordPoseController.State state = handStates[obj.ordinal()];
                if (state.lastUpdatedNanos != frameNanos) {
                    float obj5 = suppressed ? 0.0F : 1.0F;
                    if (!state.initialized) {
                        state.poseBlend.reset(obj5);
                    }

                    float obj6;
                    if (suppressed) {
                        if (!state.suppressed) {
                            state.suppressionStartedNanos = frameNanos;
                            state.suppressionStartBlend = state.poseBlend.get();
                        }

                        obj6 = state.suppressionStartBlend * (1.0F - smooth((float)(frameNanos - state.suppressionStartedNanos) / 9.0E7F));
                        state.poseBlend.reset(obj6);
                        state.poseBlend.follow(frameNanos, obj6);
                    } else {
                        obj6 = state.poseBlend.follow(frameNanos, obj5);
                    }

                    state.suppressed = suppressed;
                    Quaternionf quaternionf2 = new Quaternionf(obj3).slerp(quaternionf, obj6);
                    String poseKey = arm + ":" + SwingAnimationModule.resolveLabel56();
                    if (state.initialized && (!poseKey.equals(state.poseKey) || !samePoseItem(state.itemSnapshot, stack)) && !suppressed) {
                        state.transitionStartPosition.set(state.displayedPosition);
                        state.transitionStartRotation.set(state.displayedRotation);
                        state.transitionStartedNanos = frameNanos;
                    }

                    float obj7 = state.transitionStartedNanos != Long.MIN_VALUE && !suppressed
                        ? smooth(Math.min(1.0F, (float)(frameNanos - state.transitionStartedNanos) / 1.8E8F))
                        : 1.0F;
                    state.displayedPosition.set(state.transitionStartPosition).lerp(obj4, obj7);
                    state.displayedRotation.set(state.transitionStartRotation).slerp(quaternionf2, obj7).normalize();
                    state.poseKey = poseKey;
                    state.itemSnapshot = stack.copyWithCount(1);
                    state.initialized = true;
                    state.lastUpdatedNanos = frameNanos;
                }

                if (suppressed && state.poseBlend.get() == 0.0F) {
                    state.appliedRotationDelta.identity();
                } else {
                    Quaternionf obj8 = new Quaternionf(state.displayedRotation).mul(new Quaternionf(obj3).invert()).normalize();
                    state.appliedRotationDelta.set(obj8);
                    Matrix4f matrix3 = new Matrix4f().translate(state.displayedPosition).rotate(obj8).translate(-obj4.x, -obj4.y, -obj4.z);
                    Matrix4f matrix4 = new Matrix4f(matrix).invert().mul(matrix3).mul(matrix);
                    if (matrix4.isFinite()) {
                        poseStack.mulPose(matrix4);
                    }
                }
            }
        }
    }

    private static boolean samePoseItem(ItemStack first, ItemStack second) {
        return ItemStack.matchesIgnoringComponents(first, second.getCount() == 1 ? second : second.copyWithCount(1), (java.util.function.Predicate<net.minecraft.core.component.DataComponentType<?>>)(java.util.function.Predicate<?>)((Predicate)((_p0) -> ((DataComponentType)_p0).ignoreSwapAnimation())));
    }

    private static float smooth(float progress) {
        progress = Math.max(0.0F, Math.min(1.0F, progress));
        return progress * progress * progress * (progress * (progress * 6.0F - 15.0F) + 10.0F);
    }

    static {
        Vector3f vector3f = new Vector3f(0.21875F, 0.21875F, 0.5F);
        GRIP_ANCHOR = vector3f;
        SwordPoseController.State[] handStates2 = new SwordPoseController.State[2];
        SwordPoseController.State state = new SwordPoseController.State();
        handStates2[0] = state;
        SwordPoseController.State state2 = new SwordPoseController.State();
        handStates2[1] = state2;
        handStates = handStates2;
        long minValue = Long.MIN_VALUE;
        frameNanos = minValue;
    }

    public static final class Blend {
        private float value;
        private boolean initialized;
        private long lastNanos = Long.MIN_VALUE;

        public float get() {
            return this.value;
        }

        public void reset(float value) {
            this.value = Math.max(0.0F, Math.min(1.0F, value));
            this.initialized = true;
            this.lastNanos = Long.MIN_VALUE;
        }

        public float follow(long nowNanos, float target) {
            float obj = Math.max(0.0F, Math.min(1.0F, target));
            if (!this.initialized) {
                this.value = obj;
                this.initialized = true;
            } else if (this.lastNanos != Long.MIN_VALUE && nowNanos > this.lastNanos) {
                float obj2 = (float)(-Math.expm1(-16L * (nowNanos - this.lastNanos) / 1.0E9));
                this.value = this.value + (obj - this.value) * obj2;
                if (Math.abs(obj - this.value) < 1.0E-4F) {
                    this.value = obj;
                }
            }

            if (this.lastNanos == Long.MIN_VALUE || nowNanos > this.lastNanos) {
                this.lastNanos = nowNanos;
            }

            return this.value;
        }
    }

    public static final class State {
        public final SwordPoseController.Blend poseBlend = new SwordPoseController.Blend();
        public final Quaternionf displayedRotation = new Quaternionf();
        public final Quaternionf transitionStartRotation = new Quaternionf();
        public final Quaternionf appliedRotationDelta = new Quaternionf();
        public final Vector3f displayedPosition = new Vector3f();
        public final Vector3f transitionStartPosition = new Vector3f();
        public ItemStack itemSnapshot = ItemStack.EMPTY;
        public String poseKey = "";
        public long lastUpdatedNanos = Long.MIN_VALUE;
        public long transitionStartedNanos = Long.MIN_VALUE;
        public long suppressionStartedNanos;
        public float suppressionStartBlend;
        public boolean suppressed;
        public boolean initialized;

        public void reset() {
            this.poseBlend.reset(0.0F);
            this.displayedRotation.identity();
            this.transitionStartRotation.identity();
            this.appliedRotationDelta.identity();
            this.displayedPosition.zero();
            this.transitionStartPosition.zero();
            this.itemSnapshot = ItemStack.EMPTY;
            this.poseKey = "";
            this.lastUpdatedNanos = this.transitionStartedNanos = Long.MIN_VALUE;
            this.suppressionStartedNanos = 0L;
            this.suppressionStartBlend = 0.0F;
            this.suppressed = false;
            this.initialized = false;
        }
    }
}
