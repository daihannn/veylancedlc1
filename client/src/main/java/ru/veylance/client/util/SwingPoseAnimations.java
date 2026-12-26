package ru.veylance.client.util;
import ru.veylance.client.module.visuals.SwingAnimationModule;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import java.util.function.Predicate;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public final class SwingPoseAnimations {
    private static final float SWING_AMPLITUDE = 3.7F;
    private static final float DEGREES_TO_RADIANS = (float) (Math.PI / 180.0);
    private static final float EQUIP_DROP = 0.16F;

    private SwingPoseAnimations() {
    }

    private static String style() {
        return SwingAnimationModule.resolveLabel56();
    }

    public static boolean isVanilla() {
        return "Vanilla".equals(style());
    }

    public static void applyEquipTranslation(PoseStack poseStack, HumanoidArm arm, float loweringProgress) {
        int obj = arm == HumanoidArm.RIGHT ? 1 : -1;
        poseStack.translate(obj * 0.56F, -0.52F - 0.16F * Mth.clamp(loweringProgress, 0.0F, 1.0F), -0.72F);
    }

    public static void apply(PoseStack poseStack, HumanoidArm arm, int direction, float progress) {
        float obj = Mth.clamp(progress, 0.0F, 1.0F);
        if (!(obj <= 0.0F) && !(obj >= 1.0F)) {
            String obj2 = style();
            if (!"Vanilla".equals(obj2)) {
                if ("Compact".equals(obj2)) {
                    applyCompact(poseStack, arm, direction, obj);
                } else {
                    float obj3 = smooth(obj);
                    Matrix4f matrix = styleMatrix(obj2, arm, 0.0F, direction);
                    Matrix4f matrix2 = new Matrix4f(matrix).invert().mul(styleMatrix(obj2, arm, obj3, direction));
                    float f = TriggerSwingState.progress();
                    if (f > 0.01F) {
                        matrix2.rotateZ((arm == HumanoidArm.RIGHT ? 1 : -1) * -f * Mth.sin(obj3 * (float) Math.PI) * 38.0F * (float) (Math.PI / 180.0));
                    }

                    float obj4 = smoothRange(obj, 0.0F, 0.16F) * (1.0F - smoothRange(obj, 0.55F, 0.92F));
                    int i = arm == HumanoidArm.RIGHT ? 1 : -1;
                    Vector3f vector3f = matrix.getTranslation(new Vector3f()).sub(i * 0.56F, -0.52F, -0.72F).mul(obj4);
                    Quaternionf normalizedRotation = matrix.getNormalizedRotation(new Quaternionf());
                    Quaternionf quaternionf = new Quaternionf().slerp(normalizedRotation, obj4);
                    poseStack.mulPose(new Matrix4f().translate(vector3f).rotate(quaternionf).mul(matrix2));
                }
            }
        }
    }

    private static Matrix4f styleMatrix(String style, HumanoidArm arm, float progress, int direction) {
        int obj = arm == HumanoidArm.RIGHT ? 1 : -1;
        float f = Mth.sin(progress * Math.PI);
        float f2 = Mth.sin(Mth.sqrt(progress) * Math.PI);
        Matrix4f matrix4f = new Matrix4f();
        switch (style) {
            case "Swipe":
            case "SwipeBack":
                float obj2 = "SwipeBack".equals(style) ? 1.0F : -1.0F;
                matrix4f.translate(obj * 0.67F, -0.32F, -1.0F)
                    .rotateY(obj * 90 * (float) (Math.PI / 180.0))
                    .rotateZ(obj * -60 * (float) (Math.PI / 180.0))
                    .rotateX(obj2 * f * 3.7F * 10.0F * (float) (Math.PI / 180.0))
                    .rotateX((float) (-Math.PI / 2));
                break;
            case "SwipeD":
                matrix4f.translate(obj * 0.67F, -0.32F, -1.0F)
                    .translate(obj * -f2 * 3.7F / 35.0F, 0.0F, -f2 * 3.7F / 35.0F)
                    .rotateY(obj * 25 * (float) (Math.PI / 180.0))
                    .rotateX(-f2 * 3.7F * 5.0F * (float) (Math.PI / 180.0))
                    .rotateY(obj * 30 * (float) (Math.PI / 180.0))
                    .rotateX((float) (-Math.PI / 2))
                    .rotateY(obj * 50 * (float) (Math.PI / 180.0));
                break;
            case "Down":
                matrix4f.translate(obj * 0.67F, -0.32F, -1.0F)
                    .rotateY(obj * 80 * (float) (Math.PI / 180.0))
                    .rotateZ(obj * -30 * (float) (Math.PI / 180.0))
                    .rotateX(-f * 3.7F * 10.0F * (float) (Math.PI / 180.0))
                    .rotateX((float) (-Math.PI * 5.0 / 9.0));
                break;
            case "Spin":
                matrix4f.translate(obj * 0.56F, -0.42F, -0.72F).rotateX(progress * 360.0F * (float) (Math.PI / 180.0)).translate(0.0F, -0.1F, 0.0F);
                break;
            case "Slash":
                matrix4f.translate(obj * (0.56F - 0.1F * f), -0.42F + 0.05F * f, -0.72F - 0.08F * f)
                    .rotateZ(obj * (-70.0F * f) * (float) (Math.PI / 180.0))
                    .rotateX(-55.0F * f * (float) (Math.PI / 180.0))
                    .rotateY(obj * 25 * f * (float) (Math.PI / 180.0))
                    .translate(0.0F, -0.1F, 0.0F);
                break;
            case "Stab":
                matrix4f.translate(obj * 0.56F, -0.42F + 0.03F * f2, -0.72F - 0.32F * f2)
                    .rotateX(-14.0F * f2 * (float) (Math.PI / 180.0))
                    .rotateY(obj * -10 * f * (float) (Math.PI / 180.0))
                    .translate(0.0F, -0.1F, 0.0F);
                break;
            case "Heavy":
                matrix4f.translate(obj * 0.56F, -0.42F + 0.06F * Mth.sin(progress * (float) (Math.PI * 2)), -0.72F)
                    .rotateX((28.0F * Mth.sin(progress * (float) (Math.PI * 2)) - 75.0F * f) * (float) (Math.PI / 180.0))
                    .rotateZ(obj * -12 * f * (float) (Math.PI / 180.0))
                    .translate(0.0F, -0.1F, 0.0F);
                break;
            case "Combo":
                matrix4f.translate(obj * 0.56F + direction * obj * 0.06F * f, -0.42F, -0.72F - 0.05F * f)
                    .rotateY(obj * direction * 55 * f * (float) (Math.PI / 180.0))
                    .rotateZ(obj * direction * -25 * f * (float) (Math.PI / 180.0))
                    .rotateX(-35.0F * f * (float) (Math.PI / 180.0))
                    .translate(0.0F, -0.1F, 0.0F);
                break;
            default:
                matrix4f.translate(obj * 0.56F, -0.42F, -0.72F)
                    .rotateY(obj * (45.0F - f * 3.7F * 3.0F) * (float) (Math.PI / 180.0))
                    .rotateZ(obj * -f * 3.7F * 2.0F * (float) (Math.PI / 180.0))
                    .rotateX(-f * 3.7F * 10.0F * (float) (Math.PI / 180.0))
                    .rotateY(obj * -45 * (float) (Math.PI / 180.0))
                    .translate(0.0F, -0.1F, 0.0F);
        }

        return matrix4f;
    }

    private static void applyCompact(PoseStack poseStack, HumanoidArm arm, int direction, float progress) {
        int obj = arm == HumanoidArm.RIGHT ? 1 : -1;
        float f = smoothRange(progress, 0.0F, 0.15F) * (1.0F - smoothRange(progress, 0.15F, 0.3F));
        float f2 = smoothRange(progress, 0.1F, 0.46F) * (1.0F - smoothRange(progress, 0.56F, 1.0F));
        float f3 = direction * (f2 - 0.3F * f);
        poseStack.translate(obj * 0.035F * f3, -0.035F * f2, -0.055F * f2);
        poseStack.rotateDegrees(Axis.YP, obj * 14 * f3);
        poseStack.rotateDegrees(Axis.ZP, obj * -12 * f3);
        poseStack.rotateDegrees(Axis.XP, 5.0F * f - 28.0F * f2);
    }

    public static float swingProgress(float progress) {
        return smooth(Mth.clamp(progress, 0.0F, 1.0F));
    }

    private static float smoothRange(float value, float start, float end) {
        return smooth(Mth.clamp((value - start) / (end - start), 0.0F, 1.0F));
    }

    private static float smooth(float progress) {
        return progress * progress * progress * (progress * (progress * 6.0F - 15.0F) + 10.0F);
    }

    public static float readValue874(float f) {
        return smooth(f);
    }

    public static final class SwapMotion {
        private static final float LOWER_DURATION_SECONDS = 0.1F;
        private static final float RAISE_DURATION_SECONDS = 0.14F;
        private static final float MAX_LOWER_HOLD_SECONDS = 0.3F;
        private ItemStack itemSnapshot = ItemStack.EMPTY;
        private boolean initialized;
        private boolean lowering;
        private float transitionStartedSeconds;
        private float transitionStartProgress;
        private float lastTimeSeconds;
        private float progress;

        public float progress() {
            return this.progress;
        }

        public boolean lowering() {
            return this.lowering;
        }

        public void reset() {
            this.itemSnapshot = ItemStack.EMPTY;
            this.initialized = false;
            this.lowering = false;
            this.transitionStartedSeconds = this.transitionStartProgress = this.lastTimeSeconds = this.progress = 0.0F;
        }

        public void update(ItemStack heldItem, ItemStack renderedItem, float timeSeconds) {
            if (this.initialized && !(timeSeconds < this.lastTimeSeconds)) {
                this.lastTimeSeconds = timeSeconds;
                this.updateProgress(timeSeconds);
                if (!sameSwapItem(this.itemSnapshot, heldItem)) {
                    this.itemSnapshot = snapshotItem(heldItem);
                    this.transitionStartedSeconds = timeSeconds;
                    this.transitionStartProgress = this.progress;
                    this.lowering = !sameSwapItem(this.itemSnapshot, renderedItem);
                }

                if (this.lowering && (sameSwapItem(this.itemSnapshot, renderedItem) || timeSeconds - this.transitionStartedSeconds >= 0.3F)) {
                    this.lowering = false;
                    this.transitionStartedSeconds = timeSeconds;
                    this.transitionStartProgress = this.progress;
                }

                this.updateProgress(timeSeconds);
            } else {
                this.itemSnapshot = snapshotItem(heldItem);
                this.initialized = true;
                this.lowering = false;
                this.transitionStartedSeconds = this.lastTimeSeconds = timeSeconds;
                this.transitionStartProgress = this.progress = 0.0F;
            }
        }

        private void updateProgress(float timeSeconds) {
            this.progress = Mth.lerp(
                SwingPoseAnimations.readValue874(
                    Mth.clamp(Math.max(0.0F, timeSeconds - this.transitionStartedSeconds) / (this.lowering ? 0.1F : 0.14F), 0.0F, 1.0F)
                ),
                this.transitionStartProgress,
                this.lowering ? 1.0F : 0.0F
            );
        }

        private static ItemStack snapshotItem(ItemStack stack) {
            return stack != null && !stack.isEmpty() ? stack.copyWithCount(1) : ItemStack.EMPTY;
        }

        private static boolean sameSwapItem(ItemStack first, ItemStack second) {
            if (!first.isEmpty()) {
                if (second != null && !second.isEmpty()) {
                    ItemStack obj = second.getCount() == 1 ? second : second.copyWithCount(1);
                    return ItemStack.matchesIgnoringComponents(first, obj, (java.util.function.Predicate<net.minecraft.core.component.DataComponentType<?>>)(java.util.function.Predicate<?>)SwingPoseAnimations.SwapMotion.PredicateHandler20.INSTANCE);
                } else {
                    return false;
                }
            } else {
                return second == null || second.isEmpty();
            }
        }

        public static final class PredicateHandler20 implements Predicate {
            public static final SwingPoseAnimations.SwapMotion.PredicateHandler20 INSTANCE = new SwingPoseAnimations.SwapMotion.PredicateHandler20();

            @Override
            public boolean test(Object obj) {
                return ((DataComponentType)obj).ignoreSwapAnimation();
            }
        }
    }
}
