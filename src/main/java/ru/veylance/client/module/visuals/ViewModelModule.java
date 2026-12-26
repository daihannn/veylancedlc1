package ru.veylance.client.module.visuals;
import ru.veylance.client.module.ChoiceSetting;
import ru.veylance.client.module.ClientModule;
import ru.veylance.client.module.ModuleCategory;
import ru.veylance.client.module.Setting;
import ru.veylance.client.module.SliderSetting;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import java.util.List;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import ru.veylance.client.util.RecordSupport;
import java.util.Objects;
import java.util.function.BooleanSupplier;

public final class ViewModelModule extends ClientModule {
    private static final float ratio1643 = 14.0F;
    private static final ViewModelModule.RenderedPose renderedPose1;
    private final ChoiceSetting handSetting = (ChoiceSetting)this.addSetting(new ChoiceSetting("hand", "Hand", List.of("Right", "Left"), "Right"));
    private final ViewModelModule$HandTransform handTransform1 = new ViewModelModule$HandTransform(this, "right", "Right");
    private final ViewModelModule$HandTransform handTransform2 = new ViewModelModule$HandTransform(this, "left", "Left");
    private ViewModelModule.RenderedPose renderedPose3;
    private ViewModelModule.RenderedPose renderedPose4;
    private long stamp486;

    public ViewModelModule() {
        super("viewmodel", "ViewModel", ModuleCategory.VISUALS, "hud-search", 0.0F, false);
        this.renderedPose3 = renderedPose1;
        this.renderedPose4 = renderedPose1;
        this.stamp486 = Long.MIN_VALUE;
    }

    public ChoiceSetting resolveChoiceSetting16() {
        return this.handSetting;
    }

    public ViewModelModule$HandTransform resolveHandTransform2() {
        return this.handTransform1;
    }

    public ViewModelModule$HandTransform resolveHandTransform() {
        return this.handTransform2;
    }

    public ViewModelModule$HandTransform get(HumanoidArm humanoidArm) {
        return humanoidArm == HumanoidArm.RIGHT ? this.handTransform1 : this.handTransform2;
    }

    public boolean isValid41() {
        return false;
    }

    public void process362(long l) {
        ViewModelModule.RenderedPose obj = this.isEnabled() ? ViewModelModule$HandTransform.readValue956(this.handTransform1) : renderedPose1;
        ViewModelModule.RenderedPose renderedPose = this.isEnabled() ? ViewModelModule$HandTransform.readValue956(this.handTransform2) : renderedPose1;
        if (this.stamp486 == Long.MIN_VALUE) {
            this.renderedPose3 = obj;
            this.renderedPose4 = renderedPose;
        } else {
            double obj2 = Math.max(0.0, (l - this.stamp486) / 1.0E9);
            float f = (float)(-Math.expm1(-14.0 * obj2));
            this.renderedPose3 = follow(this.renderedPose3, obj, f);
            this.renderedPose4 = follow(this.renderedPose4, renderedPose, f);
        }

        this.stamp486 = l;
    }

    public ViewModelModule.RenderedPose resolveRenderedPose(HumanoidArm humanoidArm) {
        return humanoidArm == HumanoidArm.RIGHT ? this.renderedPose3 : this.renderedPose4;
    }

    private static ViewModelModule.RenderedPose follow(ViewModelModule.RenderedPose renderedPose, ViewModelModule.RenderedPose renderedPose2, float f) {
        return new ViewModelModule.RenderedPose(
            approach(ViewModelModule.RenderedPose.readX2(renderedPose), ViewModelModule.RenderedPose.readX2(renderedPose2), f),
            approach(ViewModelModule.RenderedPose.readY3(renderedPose), ViewModelModule.RenderedPose.readY3(renderedPose2), f),
            approach(ViewModelModule.RenderedPose.readZ3(renderedPose), ViewModelModule.RenderedPose.readZ3(renderedPose2), f),
            approach(ViewModelModule.RenderedPose.readScale3(renderedPose), ViewModelModule.RenderedPose.readScale3(renderedPose2), f),
            compute241(ViewModelModule.RenderedPose.readRotationX(renderedPose), ViewModelModule.RenderedPose.readRotationX(renderedPose2), f),
            compute241(ViewModelModule.RenderedPose.readRotationY(renderedPose), ViewModelModule.RenderedPose.readRotationY(renderedPose2), f),
            compute241(ViewModelModule.RenderedPose.readRotationZ(renderedPose), ViewModelModule.RenderedPose.readRotationZ(renderedPose2), f)
        );
    }

    private static float approach(float f, float f2, float f3) {
        return Math.abs(f2 - f) < 1.0E-5F ? f2 : f + (f2 - f) * f3;
    }

    private static float compute241(float f, float f2, float f3) {
        float obj = Mth.wrapDegrees(f2 - f);
        return Math.abs(obj) < 0.001F ? f2 : Mth.wrapDegrees(f + obj * f3);
    }

    public void render178(PoseStack poseStack, HumanoidArm humanoidArm) {
        ViewModelModule.RenderedPose obj = this.resolveRenderedPose(humanoidArm);
        int i = humanoidArm == HumanoidArm.RIGHT ? 1 : -1;
        poseStack.translate(
            i * ViewModelModule.RenderedPose.readX2(obj),
            ViewModelModule.RenderedPose.readY3(obj),
            ViewModelModule.RenderedPose.readZ3(obj)
        );
    }

    public void render177(PoseStack poseStack, HumanoidArm humanoidArm) {
        ViewModelModule.RenderedPose obj = this.resolveRenderedPose(humanoidArm);
        int i = humanoidArm == HumanoidArm.RIGHT ? 1 : -1;
        if (ViewModelModule.RenderedPose.readRotationX(obj) != 0.0F) {
            poseStack.rotateDegrees(Axis.XP, ViewModelModule.RenderedPose.readRotationX(obj));
        }

        if (ViewModelModule.RenderedPose.readRotationY(obj) != 0.0F) {
            poseStack.rotateDegrees(Axis.YP, i * ViewModelModule.RenderedPose.readRotationY(obj));
        }

        if (ViewModelModule.RenderedPose.readRotationZ(obj) != 0.0F) {
            poseStack.rotateDegrees(Axis.ZP, i * ViewModelModule.RenderedPose.readRotationZ(obj));
        }

        float obj2 = ViewModelModule.RenderedPose.readScale3(obj);
        if (obj2 != 1.0F) {
            poseStack.scale(obj2, obj2, obj2);
        }
    }

    public static Setting access$000(ViewModelModule viewModelModule, Setting setting) {
        return viewModelModule.addSetting(setting);
    }

    public static ChoiceSetting readHandSetting(ViewModelModule viewModelModule) {
        return viewModelModule.handSetting;
    }

    static {
        ViewModelModule.RenderedPose renderedPose = new ViewModelModule.RenderedPose(0.0F, 0.0F, 0.0F, 1.0F, 0.0F, 0.0F, 0.0F);
        renderedPose1 = renderedPose;
    }

    public record RenderedPose(float x, float y, float z, float scale, float rotationX, float rotationY, float rotationZ) {
        @Override
        public final String toString() {
            return RecordSupport.toString(
                this,
                ViewModelModule.RenderedPose.class,
                "x;y;z;scale;rotationX;rotationY;rotationZ",
                "1:x\n1:y\n1:z\n1:scale\n1:rotationX\n1:rotationY\n1:rotationZ"
            );
        }

        @Override
        public final int hashCode() {
            return RecordSupport.hashCode(
                this,
                ViewModelModule.RenderedPose.class,
                "x;y;z;scale;rotationX;rotationY;rotationZ",
                "1:x\n1:y\n1:z\n1:scale\n1:rotationX\n1:rotationY\n1:rotationZ"
            );
        }

        @Override
        public final boolean equals(Object obj) {
            return RecordSupport.equals(
                this,
                obj,
                ViewModelModule.RenderedPose.class,
                "x;y;z;scale;rotationX;rotationY;rotationZ",
                "1:x\n1:y\n1:z\n1:scale\n1:rotationX\n1:rotationY\n1:rotationZ"
            );
        }

        public static float readX2(ViewModelModule.RenderedPose renderedPose) {
            return renderedPose.x;
        }

        public static float readY3(ViewModelModule.RenderedPose renderedPose) {
            return renderedPose.y;
        }

        public static float readZ3(ViewModelModule.RenderedPose renderedPose) {
            return renderedPose.z;
        }

        public static float readScale3(ViewModelModule.RenderedPose renderedPose) {
            return renderedPose.scale;
        }

        public static float readRotationX(ViewModelModule.RenderedPose renderedPose) {
            return renderedPose.rotationX;
        }

        public static float readRotationY(ViewModelModule.RenderedPose renderedPose) {
            return renderedPose.rotationY;
        }

        public static float readRotationZ(ViewModelModule.RenderedPose renderedPose) {
            return renderedPose.rotationZ;
        }
    }
}
