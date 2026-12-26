package ru.veylance.client.module.visuals;
import ru.veylance.client.module.ClientModule;
import ru.veylance.client.hud.HudSettings;
import ru.veylance.client.module.ModuleCategory;

public final class HUDModule extends ClientModule {
    private final ru.veylance.client.module.ChoiceSetting targetSource=(ru.veylance.client.module.ChoiceSetting)addSetting(
        new ru.veylance.client.module.ChoiceSetting("targetSource","Target HUD: выбор цели",ru.veylance.client.util.VisualTargetTracker.MODES,
            ru.veylance.client.util.VisualTargetTracker.BOTH));
    private final ru.veylance.client.module.SliderSetting targetRetention=(ru.veylance.client.module.SliderSetting)addSetting(
        new ru.veylance.client.module.SliderSetting("targetRetention","Target HUD: задержка исчезновения",100,5000,100,1000,"ms"));
    private final ru.veylance.client.module.ChoiceSetting hudTheme = (ru.veylance.client.module.ChoiceSetting)addSetting(
        new ru.veylance.client.module.ChoiceSetting("hudTheme","Тема HUD",java.util.List.of("Classic","Dark","Light","Blur"),"Classic"));
    public int hudTheme() { return hudTheme.getSelectedIndex(); }
    public String targetSource() { return targetSource.getValue(); }
    public int targetRetentionMillis() { return targetRetention.getValue(); }
    public HUDModule() {
        super("hud", "HUD", ModuleCategory.VISUALS, "hud-eye", 188.0F, true);
        hudTheme.setChangeListener(() -> {
            for(HudSettings.Widget widget:HudSettings.Widget.values()) HudSettings.INSTANCE.style(widget).mode=-1;
            HudSettings.INSTANCE.save();
        });
    }

    @Override
    public boolean isEnabled() {
        return HudSettings.INSTANCE.isActive();
    }

    @Override
    public boolean isConfiguredEnabled() {
        return HudSettings.INSTANCE.isConfiguredEnabled();
    }

    @Override
    public void setEnabled(boolean flag) {
        HudSettings.INSTANCE.setEnabled(flag);
    }

    @Override
    public boolean isStatePersistent() {
        return false;
    }
}
