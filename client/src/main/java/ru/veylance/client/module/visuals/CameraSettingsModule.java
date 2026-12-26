package ru.veylance.client.module.visuals;
import ru.veylance.client.util.BikeRideController;
import ru.veylance.client.module.BooleanSetting;
import ru.veylance.client.module.ChoiceSetting;
import ru.veylance.client.module.ClientModule;
import ru.veylance.client.module.KeyBindSetting;
import ru.veylance.client.module.ModuleCategory;
import ru.veylance.client.module.ModuleRegistry;
import ru.veylance.client.util.ModuleSuspension;
import ru.veylance.client.module.SliderSetting;

import java.util.List;
import java.util.Objects;
import java.util.function.BooleanSupplier;
import net.minecraft.client.Minecraft;

public final class CameraSettingsModule extends ClientModule {
    private final ChoiceSetting aspectratioSetting = (ChoiceSetting)this.addSetting(
        new ChoiceSetting("aspectratio", "Aspect Ratio", List.of("Off", "4:3", "5:4", "16:10", "3:2", "21:9", "Custom"), "Off")
    );
    private final SliderSetting customwidthSetting = (SliderSetting)this.addSetting(new SliderSetting("customwidth", "Ratio width", 1, 32, 1, 4, ""));
    private final SliderSetting customheightSetting = (SliderSetting)this.addSetting(new SliderSetting("customheight", "Ratio height", 1, 32, 1, 3, ""));
    private final BooleanSetting stretchhandSetting = (BooleanSetting)this.addSetting(new BooleanSetting("stretchhand", "Stretch hand", false));
    private final SliderSetting sliderSetting17 = (SliderSetting)this.addSetting(new SliderSetting("distance", "Camera distance", 10, 160, 5, 40, "blocks", 10));
    private final KeyBindSetting keyBindSetting3 = (KeyBindSetting)this.addSetting(new KeyBindSetting("zoomBind", "Zoom bind", 6));
    private final SliderSetting zoomstrengthSetting = (SliderSetting)this.addSetting(new SliderSetting("zoomStrength", "Zoom strength", 15, 120, 5, 40, "x", 10));
    private final BooleanSetting smoothSetting = (BooleanSetting)this.addSetting(new BooleanSetting("smooth", "Smooth camera (F5)", false));
    private final SliderSetting smoothnessSetting = (SliderSetting)this.addSetting(new SliderSetting("smoothness", "Smoothness", 5, 100, 5, 40, "%"));
    private final BooleanSetting smoothjumpSetting = (BooleanSetting)this.addSetting(new BooleanSetting("smoothjump", "Smooth jump (F5)", true));
    private final SliderSetting jumpsmoothnessSetting = (SliderSetting)this.addSetting(new SliderSetting("jumpsmoothness", "Jump smoothness", 10, 100, 5, 50, "%"));
    private static double coord262;
    private static double coord263;
    private static long stamp416;
    private boolean enabled444;
    private int count1106 = -1;
    private double coord264;
    private static float ratio1398 = 1.0F;
    private static long stamp417;
    private static float ratio1399;
    private static long stamp418;
    private static boolean enabled445;
    private static double coord265;
    private static long stamp419;

    public CameraSettingsModule() {
        super("camerasettings", "CameraSettings", ModuleCategory.VISUALS, "hud-eye", 0.0F, false);
        SliderSetting sliderSetting = this.smoothnessSetting;
        BooleanSetting booleanSetting = this.smoothSetting;
        Objects.requireNonNull(this.smoothSetting);
        sliderSetting.setVisibility(makeBooleanSupplier38(booleanSetting));
        this.customwidthSetting.setVisibility(makeBooleanSupplier39(this));
        this.customheightSetting.setVisibility(makeBooleanSupplier40(this));
        this.stretchhandSetting.setVisibility(makeBooleanSupplier41(this));
        sliderSetting = this.jumpsmoothnessSetting;
        booleanSetting = this.smoothjumpSetting;
        Objects.requireNonNull(this.smoothjumpSetting);
        sliderSetting.setVisibility(makeBooleanSupplier42(booleanSetting));
    }

    private static CameraSettingsModule active() {
        CameraSettingsModule obj = ModuleRegistry.INSTANCE == null
            ? null
            : (CameraSettingsModule)ModuleRegistry.INSTANCE.getByClass(CameraSettingsModule.class);
        return obj != null && obj.isEnabled() && !ModuleSuspension.isSuspended() ? obj : null;
    }

    @Override
    protected void onDisable() {
        this.enabled444 = false;
        this.count1106 = -1;
        this.coord264 = 0.0;
        ratio1398 = 1.0F;
    }

    public void update189(Minecraft mc, int i, int i2) {
        if (i2 == 0 && i == this.count1106) {
            this.enabled444 = false;
            this.count1106 = -1;
        } else if (i == this.keyBindSetting3.getKeyCode() && i2 == 1) {
            this.enabled444 = this.check303(mc);
            this.count1106 = this.enabled444 ? i : -1;
        }
    }

    private boolean check303(Minecraft mc) {
        return active() == this
            && mc.player != null
            && mc.level != null
            && mc.gui.screen() == null
            && mc.gui.overlay() == null
            && !mc.isPaused()
            && mc.isWindowActive()
            && !BikeRideController.INSTANCE.check50()
            && !BikeRideController.INSTANCE.check51();
    }

    public static boolean check304(Minecraft mc, double d) {
        CameraSettingsModule obj = active();
        if (obj != null && obj.enabled444 && obj.check303(mc) && Double.isFinite(d) && d != 0.0) {
            obj.coord264 = Math.clamp(obj.coord264 + d, -8.0, 8.0);
            int i = (int)Math.clamp(obj.coord264, -8.0, 8.0);
            if (i != 0) {
                obj.coord264 -= i;
                obj.zoomstrengthSetting.setValue((int)Math.round(obj.zoomstrengthSetting.getValue().intValue() * Math.pow(1.5, i)));
            }

            return true;
        } else {
            return false;
        }
    }

    public static float compute203() {
        CameraSettingsModule obj = active();
        if (obj == null) {
            ratio1398 = 1.0F;
            stamp417 = 0L;
            return 1.0F;
        }

        Minecraft minecraft = Minecraft.getInstance();
        if (obj.enabled444 && (obj.count1106 != obj.keyBindSetting3.getKeyCode() || !obj.check303(minecraft))) {
            obj.enabled444 = false;
            obj.count1106 = -1;
        }

        long obj2 = System.nanoTime();
        float f = stamp417 == 0L ? 0.016666668F : Math.min(0.1F, (float)(obj2 - stamp417) / 1.0E9F);
        stamp417 = obj2;
        float f2 = obj.enabled444 ? obj.zoomstrengthSetting.getValue().intValue() / 10.0F : 1.0F;
        ratio1398 = ratio1398 + (f2 - ratio1398) * (1.0F - (float)Math.exp(-f * 20.0F));
        return 1.0F / ratio1398;
    }

    public static void resetAspectOverride() {
        ratio1399=Float.NaN;
        stamp418=0;
        enabled445=false;
    }

    public static float compute202(float f, float f2) {
        float standalone=AspectRatioModule.activeRatio();
        if(standalone>0 && f2>0) {
            ratio1399=standalone;
            enabled445=true;
            return f2*standalone;
        }
        CameraSettingsModule obj = active();
        float f3 = f2 > 0.0F ? f / f2 : 1.0F;
        float f6;
        if (obj == null) {
            f6 = 0.0F;
        } else {
            String obj3 = obj.aspectratioSetting.getValue();
            switch (obj3) {
                case "4:3":
                    f6 = 1.3333334F;
                    break;
                case "5:4":
                    f6 = 1.25F;
                    break;
                case "16:10":
                    f6 = 1.6F;
                    break;
                case "3:2":
                    f6 = 1.5F;
                    break;
                case "21:9":
                    f6 = 2.3333333F;
                    break;
                case "Custom":
                    f6 = (float)obj.customwidthSetting.getValue().intValue() / obj.customheightSetting.getValue().intValue();
                    break;
                default:
                    f6 = 0.0F;
            }
        }

        float obj2 = f6;
        float f5 = obj2 > 0.0F ? obj2 : f3;
        enabled445 = obj != null && obj.stretchhandSetting.getValue();
        long l = System.nanoTime();
        float f4 = stamp418 == 0L ? 1.0F : Math.min(0.1F, (float)(l - stamp418) / 1.0E9F);
        stamp418 = l;
        if (!Float.isNaN(ratio1399) && !(f4 >= 1.0F)) {
            ratio1399 = ratio1399 + (f5 - ratio1399) * (1.0F - (float)Math.exp(-f4 * 9.0F));
        } else {
            ratio1399 = f5;
        }

        if (Math.abs(ratio1399 - f5) < 5.0E-4F) {
            ratio1399 = f5;
        }

        return ratio1399 == f3 ? f : f2 * ratio1399;
    }

    public static float compute201(float f, float f2) {
        float standalone=AspectRatioModule.activeRatio();
        if(standalone>0 && f2>0)return f2*standalone;
        return enabled445 && !Float.isNaN(ratio1399) && f2 > 0.0F ? f2 * ratio1399 : f;
    }

    public static float compute200(float f) {
        CameraSettingsModule obj = active();
        return obj == null ? f : f * obj.sliderSetting17.getValue().intValue() / 40.0F;
    }

    public static double interpolate24(double d, boolean flag) {
        CameraSettingsModule obj = active();
        long l = System.nanoTime();
        float f = stamp419 == 0L ? 0.016666668F : Math.min(0.1F, (float)(l - stamp419) / 1.0E9F);
        stamp419 = l;
        if (obj != null && obj.smoothjumpSetting.getValue() && flag && !Double.isNaN(coord265) && !(Math.abs(d - coord265) > 4.0)) {
            double obj2 = 3.0 + 22.0 * (1.0 - obj.jumpsmoothnessSetting.getValue().intValue() / 100.0);
            coord265 = coord265 + (d - coord265) * (1.0 - Math.exp(-f * obj2));
            return coord265;
        } else {
            coord265 = d;
            return d;
        }
    }

    public static double[] interpolate25(double d, double d2) {
        CameraSettingsModule obj = active();
        long l = System.nanoTime();
        float f = stamp416 == 0L ? 0.016666668F : Math.min(0.1F, (float)(l - stamp416) / 1.0E9F);
        stamp416 = l;
        boolean flag = !Minecraft.getInstance().options.getCameraType().isFirstPerson();
        if (obj != null && obj.smoothSetting.getValue() && flag) {
            coord262 += d;
            coord263 += d2;
            double d3 = 4.0 + 36.0 * (1.0 - obj.smoothnessSetting.getValue().intValue() / 100.0);
            double d4 = 1.0 - Math.exp(-f * d3);
            double d5 = coord262 * d4;
            double d6 = coord263 * d4;
            coord262 -= d5;
            coord263 -= d6;
            return new double[]{d5, d6};
        } else {
            coord263 = 0.0;
            coord262 = 0.0;
            return new double[]{d, d2};
        }
    }

    private boolean lmb_new_2() {
        return !"Off".equals(this.aspectratioSetting.getValue());
    }

    private boolean lmb_new_1() {
        return "Custom".equals(this.aspectratioSetting.getValue());
    }

    private boolean lmb_new_0() {
        return "Custom".equals(this.aspectratioSetting.getValue());
    }

    public static BooleanSupplier makeBooleanSupplier38(BooleanSetting booleanSetting) {
        return () -> (Boolean)booleanSetting.getValue();
    }

    public static BooleanSupplier makeBooleanSupplier39(CameraSettingsModule cameraSettingsModule) {
        return () -> CameraSettingsModule.readValue751(cameraSettingsModule);
    }

    public static BooleanSupplier makeBooleanSupplier40(CameraSettingsModule cameraSettingsModule) {
        return () -> CameraSettingsModule.readValue752(cameraSettingsModule);
    }

    public static BooleanSupplier makeBooleanSupplier41(CameraSettingsModule cameraSettingsModule) {
        return () -> CameraSettingsModule.readValue753(cameraSettingsModule);
    }

    public static BooleanSupplier makeBooleanSupplier42(BooleanSetting booleanSetting) {
        return () -> (Boolean)booleanSetting.getValue();
    }

    public static boolean readValue751(CameraSettingsModule cameraSettingsModule) {
        return cameraSettingsModule.lmb_new_0();
    }

    public static boolean readValue752(CameraSettingsModule cameraSettingsModule) {
        return cameraSettingsModule.lmb_new_1();
    }

    public static boolean readValue753(CameraSettingsModule cameraSettingsModule) {
        return cameraSettingsModule.lmb_new_2();
    }

    static {
        float obj = Float.intBitsToFloat(2143289344);
        ratio1399 = obj;
        double d = Double.longBitsToDouble(9221120237041090560L);
        coord265 = d;
    }

}
