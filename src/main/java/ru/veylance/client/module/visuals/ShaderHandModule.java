package ru.veylance.client.module.visuals;
import ru.veylance.client.module.BooleanSetting;
import ru.veylance.client.module.ChoiceSetting;
import ru.veylance.client.module.ClientModule;
import ru.veylance.client.module.ModuleCategory;
import ru.veylance.client.module.SliderSetting;

import java.util.List;
import java.util.function.BooleanSupplier;

public final class ShaderHandModule extends ClientModule {
    public static final int count1177 = 0;
    public static final int count1178 = 1;
    public static final int count1179 = 2;
    private static final List entries142;
    private final ChoiceSetting modeSetting;
    private final SliderSetting intensitySetting;
    private final SliderSetting speedSetting;
    private final BooleanSetting itemColorSetting;
    private final SliderSetting densitySetting;
    private final SliderSetting lengthSetting;
    private final SliderSetting swirlSetting;
    private final SliderSetting widthSetting;
    private final SliderSetting glowSetting;
    private final SliderSetting flowSetting;
    private final SliderSetting trailSetting;
    private final BooleanSetting fillSetting;
    private final SliderSetting fillOpacitySetting;
    private final SliderSetting heightSetting;
    private final SliderSetting turbulenceSetting;

    public ShaderHandModule() {
        super("shaderhand", "ShaderHand", ModuleCategory.VISUALS, "hud-flame", 0.0F, false);
        this.modeSetting = (ChoiceSetting)this.addSetting(new ChoiceSetting("mode", "Mode", entries142, "Smoke"));
        this.intensitySetting = (SliderSetting)this.addSetting(new SliderSetting("intensity", "Intensity", 1, 30, 1, 12, "", 10));
        this.speedSetting = (SliderSetting)this.addSetting(new SliderSetting("speed", "Speed", 0, 30, 1, 10, "", 10));
        this.itemColorSetting = (BooleanSetting)this.addSetting(new BooleanSetting("itemColor", "Item Color", false));
        this.densitySetting = (SliderSetting)this.addSetting(new SliderSetting("density", "Density", 2, 20, 1, 7, "", 10));
        this.lengthSetting = (SliderSetting)this.addSetting(new SliderSetting("length", "Length", 2, 30, 1, 6, "", 10));
        this.swirlSetting = (SliderSetting)this.addSetting(new SliderSetting("swirl", "Swirl", 0, 20, 1, 10, "", 10));
        this.widthSetting = (SliderSetting)this.addSetting(new SliderSetting("width", "Width", 1, 8, 1, 3, "px"));
        this.glowSetting = (SliderSetting)this.addSetting(new SliderSetting("glow", "Glow", 0, 30, 1, 12, "", 10));
        this.flowSetting = (SliderSetting)this.addSetting(new SliderSetting("flow", "Flow", 0, 30, 1, 8, "", 10));
        this.trailSetting = (SliderSetting)this.addSetting(new SliderSetting("trail", "Trail", 0, 20, 1, 8, "", 10));
        this.fillSetting = (BooleanSetting)this.addSetting(new BooleanSetting("fill", "Fill", false));
        this.fillOpacitySetting = (SliderSetting)this.addSetting(new SliderSetting("fillOpacity", "Fill opacity", 10, 100, 5, 45, "%"));
        this.heightSetting = (SliderSetting)this.addSetting(new SliderSetting("height", "Height", 2, 20, 1, 10, "", 10));
        this.turbulenceSetting = (SliderSetting)this.addSetting(new SliderSetting("turbulence", "Turbulence", 0, 20, 1, 10, "", 10));
        this.addColorSettings(210, 260);
        this.densitySetting.setVisibility(makeBooleanSupplier7(this));
        this.lengthSetting.setVisibility(makeBooleanSupplier8(this));
        this.swirlSetting.setVisibility(makeBooleanSupplier9(this));
        this.widthSetting.setVisibility(makeBooleanSupplier10(this));
        this.glowSetting.setVisibility(makeBooleanSupplier11(this));
        this.flowSetting.setVisibility(makeBooleanSupplier12(this));
        this.trailSetting.setVisibility(makeBooleanSupplier13(this));
        this.fillSetting.setVisibility(makeBooleanSupplier14(this));
        this.fillOpacitySetting.setVisibility(makeBooleanSupplier15(this));
        this.heightSetting.setVisibility(makeBooleanSupplier16(this));
        this.turbulenceSetting.setVisibility(makeBooleanSupplier17(this));
    }

    public int mode() {
        return Math.max(0, entries142.indexOf(this.modeSetting.getValue()));
    }

    public float intensity() {
        return this.intensitySetting.getValue().intValue() / 10.0F;
    }

    public float speed() {
        return this.speedSetting.getValue().intValue() / 10.0F;
    }

    public boolean itemColor() {
        return this.itemColorSetting.getValue();
    }

    public float density() {
        return this.densitySetting.getValue().intValue() / 10.0F;
    }

    public float length() {
        return this.lengthSetting.getValue().intValue() / 10.0F;
    }

    public float swirl() {
        return this.swirlSetting.getValue().intValue() / 10.0F;
    }

    public float width() {
        return this.widthSetting.getValue().intValue();
    }

    public float glow() {
        return this.glowSetting.getValue().intValue() / 10.0F;
    }

    public float flow() {
        return this.flowSetting.getValue().intValue() / 10.0F;
    }

    public float trail() {
        return this.trailSetting.getValue().intValue() / 10.0F;
    }

    public boolean fill() {
        return this.fillSetting.getValue();
    }

    public float fillOpacity() {
        return this.fillOpacitySetting.getValue().intValue() / 100.0F;
    }

    public float height() {
        return this.heightSetting.getValue().intValue() / 10.0F;
    }

    public float turbulence() {
        return this.turbulenceSetting.getValue().intValue() / 10.0F;
    }

    private boolean lmb_new_10() {
        return this.mode() == 2;
    }

    private boolean lmb_new_9() {
        return this.mode() == 2;
    }

    private boolean lmb_new_8() {
        return this.mode() == 1 && this.fillSetting.getValue();
    }

    private boolean lmb_new_7() {
        return this.mode() == 1;
    }

    private boolean lmb_new_6() {
        return this.mode() == 1;
    }

    private boolean lmb_new_5() {
        return this.mode() == 1;
    }

    private boolean lmb_new_4() {
        return this.mode() == 1;
    }

    private boolean lmb_new_3() {
        return this.mode() == 1;
    }

    private boolean lmb_new_2() {
        return this.mode() == 0;
    }

    private boolean lmb_new_1() {
        return this.mode() == 0;
    }

    private boolean lmb_new_0() {
        return this.mode() == 0;
    }

    public static BooleanSupplier makeBooleanSupplier7(ShaderHandModule shaderHandModule) {
        return () -> ShaderHandModule.readValue310(shaderHandModule);
    }

    public static BooleanSupplier makeBooleanSupplier8(ShaderHandModule shaderHandModule) {
        return () -> ShaderHandModule.readValue311(shaderHandModule);
    }

    public static BooleanSupplier makeBooleanSupplier9(ShaderHandModule shaderHandModule) {
        return () -> ShaderHandModule.readValue312(shaderHandModule);
    }

    public static BooleanSupplier makeBooleanSupplier10(ShaderHandModule shaderHandModule) {
        return () -> ShaderHandModule.readValue313(shaderHandModule);
    }

    public static BooleanSupplier makeBooleanSupplier11(ShaderHandModule shaderHandModule) {
        return () -> ShaderHandModule.readValue314(shaderHandModule);
    }

    public static BooleanSupplier makeBooleanSupplier12(ShaderHandModule shaderHandModule) {
        return () -> ShaderHandModule.readValue315(shaderHandModule);
    }

    public static BooleanSupplier makeBooleanSupplier13(ShaderHandModule shaderHandModule) {
        return () -> ShaderHandModule.readValue316(shaderHandModule);
    }

    public static BooleanSupplier makeBooleanSupplier14(ShaderHandModule shaderHandModule) {
        return () -> ShaderHandModule.readValue318(shaderHandModule);
    }

    public static BooleanSupplier makeBooleanSupplier15(ShaderHandModule shaderHandModule) {
        return () -> ShaderHandModule.readValue319(shaderHandModule);
    }

    public static BooleanSupplier makeBooleanSupplier16(ShaderHandModule shaderHandModule) {
        return () -> ShaderHandModule.readValue320(shaderHandModule);
    }

    public static BooleanSupplier makeBooleanSupplier17(ShaderHandModule shaderHandModule) {
        return () -> ShaderHandModule.readValue321(shaderHandModule);
    }

    public static boolean readValue310(ShaderHandModule shaderHandModule) {
        return shaderHandModule.lmb_new_0();
    }

    public static boolean readValue311(ShaderHandModule shaderHandModule) {
        return shaderHandModule.lmb_new_1();
    }

    public static boolean readValue312(ShaderHandModule shaderHandModule) {
        return shaderHandModule.lmb_new_2();
    }

    public static boolean readValue313(ShaderHandModule shaderHandModule) {
        return shaderHandModule.lmb_new_3();
    }

    public static boolean readValue314(ShaderHandModule shaderHandModule) {
        return shaderHandModule.lmb_new_4();
    }

    public static boolean readValue315(ShaderHandModule shaderHandModule) {
        return shaderHandModule.lmb_new_5();
    }

    public static boolean readValue316(ShaderHandModule shaderHandModule) {
        return shaderHandModule.lmb_new_6();
    }

    public static boolean readValue318(ShaderHandModule shaderHandModule) {
        return shaderHandModule.lmb_new_7();
    }

    public static boolean readValue319(ShaderHandModule shaderHandModule) {
        return shaderHandModule.lmb_new_8();
    }

    public static boolean readValue320(ShaderHandModule shaderHandModule) {
        return shaderHandModule.lmb_new_9();
    }

    public static boolean readValue321(ShaderHandModule shaderHandModule) {
        return shaderHandModule.lmb_new_10();
    }

    static {
        List obj = List.of("Smoke", "Neon", "Flame");
        entries142 = obj;
    }

}
