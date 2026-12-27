package ru.veylance.client.module.visuals;
import ru.veylance.client.module.BooleanSetting;
import ru.veylance.client.module.ChoiceSetting;
import ru.veylance.client.gui.ClickGuiModuleScreen;
import ru.veylance.client.gui.ClickGuiScreen;
import ru.veylance.client.gui.ClickGuiSettings;
import ru.veylance.client.module.ClientModule;
import ru.veylance.client.module.ModuleCategory;
import ru.veylance.client.module.SliderSetting;
import ru.veylance.client.util.ThemeManager;
import ru.veylance.client.util.ThemePresets;

import java.util.List;
import net.minecraft.client.Minecraft;

public final class ClickGuiModule extends ClientModule {
    public static final List entries91;
    private final ChoiceSetting presetSetting = (ChoiceSetting)this.addSetting(
        new ChoiceSetting("preset", "Оформление", ThemePresets.NAMES, "Dark")
    );
    private final SliderSetting sliderSetting4 = (SliderSetting)this.addSetting(new SliderSetting("size", "Размер интерфейса", 70, 130, 5, 100, "%"));
    private final SliderSetting opacitySetting = (SliderSetting)this.addSetting(new SliderSetting("opacity", "Прозрачность окна", 40, 100, 1, 96, "%"));
    private final SliderSetting blurSetting = (SliderSetting)this.addSetting(new SliderSetting("blur_strength", "Сила размытия", 0, 100, 1, 100, "%"));
    private final SliderSetting roundSetting = (SliderSetting)this.addSetting(new SliderSetting("round", "Скругление", 0, 20, 1, 14, "px"));
    private final ChoiceSetting fontSetting;
    private final BooleanSetting animationsSetting;
    private final BooleanSetting soundsSetting;
    private boolean enabled230;

    public ClickGuiModule() {
        super("clickgui", "ClickGui", ModuleCategory.VISUALS, "hud-command", 0.0F, false);
        this.fontSetting = (ChoiceSetting)this.addSetting(new ChoiceSetting("font", "Шрифт", entries91, "Geist"));
        this.animationsSetting = (BooleanSetting)this.addSetting(new BooleanSetting("animations", "Анимации", true));
        this.soundsSetting = (BooleanSetting)this.addSetting(new BooleanSetting("sounds", "Звуки интерфейса", true));
        this.presetSetting.setChangeListener(makeRunnable136(this));
        this.sliderSetting4.setChangeListener(makeRunnable137(this));
        this.opacitySetting.setChangeListener(makeRunnable138(this));
        this.blurSetting.setChangeListener(() -> this.push(() -> ThemeManager.INSTANCE.setBlurStrength(this.blurSetting.getValue())));
        this.roundSetting.setChangeListener(makeRunnable139(this));
        this.fontSetting.setChangeListener(makeRunnable140(this));
        this.animationsSetting.setChangeListener(makeRunnable141(this));
        this.soundsSetting.setChangeListener(makeRunnable142(this));
    }

    private void push(Runnable task) {
        if (!this.enabled230 && Minecraft.getInstance().gui != null && Minecraft.getInstance().gui.screen() instanceof ClickGuiScreen) {
            task.run();
        }
    }

    public void process184() {
        this.enabled230 = true;

        try {
            ThemeManager instance = ThemeManager.INSTANCE;
            this.presetSetting.setSelectedIndex(ThemePresets.index(instance.preset()));
            this.sliderSetting4.setValue(Math.round(ClickGuiSettings.INSTANCE.scale() / 0.84F * 20.0F) * 5);
            this.opacitySetting.setValue(instance.windowOpacity());
            this.roundSetting.setValue(instance.round());
            this.blurSetting.setValue(instance.blurStrength());
            this.fontSetting.setSelectedIndex(Math.min(entries91.size() - 1, instance.font()));
            this.animationsSetting.setValue(instance.animations());
            this.soundsSetting.setValue(instance.sounds());
        } finally {
            this.enabled230 = false;
        }
    }

    @Override
    public boolean isStatePersistent() {
        return false;
    }

    @Override
    protected void onEnable() {
        Minecraft minecraft = Minecraft.getInstance();
        minecraft.execute(makeRunnable143(this, minecraft));
    }

    private void lmb_onEnable_0(Minecraft mc) {
        this.setEnabled(false);
        if (mc.gui.screen() == null && mc.player != null) {
            mc.gui.setScreen(new ClickGuiModuleScreen());
        }
    }

    private void lmb_new_12() {
        this.push(makeRunnable144(this));
    }

    private void lmb_new_13() {
        ThemeManager.INSTANCE.setSounds(this.soundsSetting.getValue());
    }

    private void lmb_new_10() {
        this.push(makeRunnable145(this));
    }

    private void lmb_new_11() {
        ThemeManager.INSTANCE.setAnimations(this.animationsSetting.getValue());
    }

    private void lmb_new_8() {
        this.push(makeRunnable146(this));
    }

    private void lmb_new_9() {
        ThemeManager.INSTANCE.setFont(this.fontSetting.getSelectedIndex());
    }

    private void lmb_new_6() {
        this.push(makeRunnable147(this));
    }

    private void lmb_new_7() {
        ThemeManager.INSTANCE.setRound(this.roundSetting.getValue());
    }

    private void lmb_new_4() {
        this.push(makeRunnable148(this));
    }

    private void lmb_new_5() {
        ThemeManager.INSTANCE.setWindowOpacity(this.opacitySetting.getValue());
    }

    private void lmb_new_2() {
        this.push(makeRunnable150(this));
    }

    private void lmb_new_3() {
        ClickGuiSettings.INSTANCE.setScale(0.84F * this.sliderSetting4.getValue().intValue() / 100.0F);
    }

    private void lmb_new_0() {
        this.push(makeRunnable151(this));
    }

    private void lmb_new_1() {
        ThemeManager.INSTANCE.setPreset(ThemePresets.id(this.presetSetting.getSelectedIndex()));
    }

    public static Runnable makeRunnable136(ClickGuiModule clickGuiModule) {
        return () -> { ClickGuiModule.writeValue564(clickGuiModule); };
    }

    public static Runnable makeRunnable137(ClickGuiModule clickGuiModule) {
        return () -> { ClickGuiModule.writeValue565(clickGuiModule); };
    }

    public static Runnable makeRunnable138(ClickGuiModule clickGuiModule) {
        return () -> { ClickGuiModule.writeValue566(clickGuiModule); };
    }

    public static Runnable makeRunnable139(ClickGuiModule clickGuiModule) {
        return () -> { ClickGuiModule.writeValue567(clickGuiModule); };
    }

    public static Runnable makeRunnable140(ClickGuiModule clickGuiModule) {
        return () -> { ClickGuiModule.writeValue568(clickGuiModule); };
    }

    public static Runnable makeRunnable141(ClickGuiModule clickGuiModule) {
        return () -> { ClickGuiModule.writeValue569(clickGuiModule); };
    }

    public static Runnable makeRunnable142(ClickGuiModule clickGuiModule) {
        return () -> { ClickGuiModule.writeValue570(clickGuiModule); };
    }

    public static Runnable makeRunnable143(ClickGuiModule clickGuiModule, Minecraft mc) {
        return () -> { ClickGuiModule.writeValue571(clickGuiModule, mc); };
    }

    public static Runnable makeRunnable144(ClickGuiModule clickGuiModule) {
        return () -> { ClickGuiModule.writeValue572(clickGuiModule); };
    }

    public static Runnable makeRunnable145(ClickGuiModule clickGuiModule) {
        return () -> { ClickGuiModule.writeValue573(clickGuiModule); };
    }

    public static Runnable makeRunnable146(ClickGuiModule clickGuiModule) {
        return () -> { ClickGuiModule.writeValue574(clickGuiModule); };
    }

    public static Runnable makeRunnable147(ClickGuiModule clickGuiModule) {
        return () -> { ClickGuiModule.writeValue575(clickGuiModule); };
    }

    public static Runnable makeRunnable148(ClickGuiModule clickGuiModule) {
        return () -> { ClickGuiModule.writeValue576(clickGuiModule); };
    }

    public static Runnable makeRunnable150(ClickGuiModule clickGuiModule) {
        return () -> { ClickGuiModule.writeValue577(clickGuiModule); };
    }

    public static Runnable makeRunnable151(ClickGuiModule clickGuiModule) {
        return () -> { ClickGuiModule.writeValue578(clickGuiModule); };
    }

    public static void writeValue564(ClickGuiModule clickGuiModule) {
        clickGuiModule.lmb_new_0();
    }

    public static void writeValue565(ClickGuiModule clickGuiModule) {
        clickGuiModule.lmb_new_2();
    }

    public static void writeValue566(ClickGuiModule clickGuiModule) {
        clickGuiModule.lmb_new_4();
    }

    public static void writeValue567(ClickGuiModule clickGuiModule) {
        clickGuiModule.lmb_new_6();
    }

    public static void writeValue568(ClickGuiModule clickGuiModule) {
        clickGuiModule.lmb_new_8();
    }

    public static void writeValue569(ClickGuiModule clickGuiModule) {
        clickGuiModule.lmb_new_10();
    }

    public static void writeValue570(ClickGuiModule clickGuiModule) {
        clickGuiModule.lmb_new_12();
    }

    public static void writeValue571(ClickGuiModule clickGuiModule, Minecraft mc) {
        clickGuiModule.lmb_onEnable_0(mc);
    }

    public static void writeValue572(ClickGuiModule clickGuiModule) {
        clickGuiModule.lmb_new_13();
    }

    public static void writeValue573(ClickGuiModule clickGuiModule) {
        clickGuiModule.lmb_new_11();
    }

    public static void writeValue574(ClickGuiModule clickGuiModule) {
        clickGuiModule.lmb_new_9();
    }

    public static void writeValue575(ClickGuiModule clickGuiModule) {
        clickGuiModule.lmb_new_7();
    }

    public static void writeValue576(ClickGuiModule clickGuiModule) {
        clickGuiModule.lmb_new_5();
    }

    public static void writeValue577(ClickGuiModule clickGuiModule) {
        clickGuiModule.lmb_new_3();
    }

    public static void writeValue578(ClickGuiModule clickGuiModule) {
        clickGuiModule.lmb_new_1();
    }

    static {
        List obj = List.of("Geist", "SF Pro", "Suisse", "Свой");
        entries91 = obj;
    }

}
