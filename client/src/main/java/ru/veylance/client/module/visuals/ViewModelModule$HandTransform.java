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


public final class ViewModelModule$HandTransform {
    public final ViewModelModule this$0;
    private final SliderSetting scaleSetting;
    private final SliderSetting xSetting;
    private final SliderSetting ySetting;
    private final SliderSetting zSetting;
    private final SliderSetting rotationXSetting;
    private final SliderSetting rotationYSetting;
    private final SliderSetting rotationZSetting;

    public ViewModelModule$HandTransform(ViewModelModule viewModelModule, String str, String str2) {
        Objects.requireNonNull(viewModelModule);
        this.this$0 = viewModelModule;
        super();
        BooleanSupplier booleanSupplier = makeBooleanSupplier22(viewModelModule, str2);
        this.scaleSetting = this.slider(str + "Scale", "Scale", 10, 200, 5, 100, "%", 1, booleanSupplier);
        this.xSetting = this.slider(str + "X", "X", -100, 100, 1, 0, "", 100, booleanSupplier);
        this.ySetting = this.slider(str + "Y", "Y", -100, 100, 1, 0, "", 100, booleanSupplier);
        this.zSetting = this.slider(str + "Z", "Z", -100, 100, 1, 0, "", 100, booleanSupplier);
        this.rotationXSetting = this.slider(str + "RotationX", "Rotation X", -180, 180, 1, 0, "°", 1, booleanSupplier);
        this.rotationYSetting = this.slider(str + "RotationY", "Rotation Y", -180, 180, 1, 0, "°", 1, booleanSupplier);
        this.rotationZSetting = this.slider(str + "RotationZ", "Rotation Z", -180, 180, 1, 0, "°", 1, booleanSupplier);
    }

    private SliderSetting slider(String str, String str2, int i, int i2, int i3, int i4, String str3, int i5, BooleanSupplier booleanSupplier) {
        SliderSetting obj = (SliderSetting)ViewModelModule.access$000(this.this$0, new SliderSetting(str, str2, i, i2, i3, i4, str3, i5));
        obj.setVisibility(booleanSupplier);
        return obj;
    }

    public SliderSetting scale() {
        return this.scaleSetting;
    }

    public SliderSetting x() {
        return this.xSetting;
    }

    public SliderSetting y() {
        return this.ySetting;
    }

    public SliderSetting z() {
        return this.zSetting;
    }

    public SliderSetting rotationX() {
        return this.rotationXSetting;
    }

    public SliderSetting rotationY() {
        return this.rotationYSetting;
    }

    public SliderSetting rotationZ() {
        return this.rotationZSetting;
    }

    private ViewModelModule.RenderedPose target() {
        return new ViewModelModule.RenderedPose(
            this.xSetting.getValue().intValue() / 100.0F,
            this.ySetting.getValue().intValue() / 100.0F,
            this.zSetting.getValue().intValue() / 100.0F,
            this.scaleSetting.getValue().intValue() / 100.0F,
            this.rotationXSetting.getValue().intValue(),
            this.rotationYSetting.getValue().intValue(),
            this.rotationZSetting.getValue().intValue()
        );
    }

    private static boolean lmb_new_0(ViewModelModule viewModelModule, String str) {
        return ViewModelModule.readHandSetting(viewModelModule).getValue().equals(str);
    }

    public static BooleanSupplier makeBooleanSupplier22(ViewModelModule viewModelModule, String str) {
        return () -> ViewModelModule$HandTransform.readValue537(viewModelModule, str);
    }

    public static ViewModelModule.RenderedPose readValue956(ViewModelModule$HandTransform handTransform) {
        return handTransform.target();
    }

    public static boolean readValue537(ViewModelModule viewModelModule, String str) {
        return lmb_new_0(viewModelModule, str);
    }

}
