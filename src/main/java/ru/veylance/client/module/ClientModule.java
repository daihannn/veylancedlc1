package ru.veylance.client.module;
import ru.veylance.client.api.BackgroundClientManager$Parked;
import ru.veylance.client.gui.KeybindNames;
import ru.veylance.client.util.ModulePreviewSelection;
import ru.veylance.client.util.ModuleSuspension;
import ru.veylance.client.hud.NotificationsHudWidget;
import ru.veylance.client.util.RenderColors;
import ru.veylance.client.util.UiSounds;
import ru.veylance.client.module.misc.UnhookModule;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.function.BooleanSupplier;
import java.util.function.Predicate;
import java.util.function.ToDoubleFunction;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;

public abstract class ClientModule {
    private final String id;
    private final String displayName;
    private final ModuleCategory category;
    private final String icon;
    private final float baseSettingsHeight;
    private final boolean enabledByDefault;
    private boolean enabled;
    private int keyBind = -1;
    private Runnable stateListener = ((Runnable)(() -> { ClientModule.writeValue447(); }));
    private final List<Setting<?>> settings = new ArrayList<>();
    private final List<Setting<?>> settingsView = Collections.unmodifiableList(this.settings);
    private ChoiceSetting colorModeSetting;
    private ColorSetting firstColorSetting;
    private ColorSetting secondColorSetting;

    protected ClientModule(String id, String displayName, ModuleCategory category, String icon, float baseSettingsHeight, boolean enabledByDefault) {
        this.id = Objects.requireNonNull(id);
        this.displayName = Objects.requireNonNull(displayName);
        this.category = Objects.requireNonNull(category);
        this.icon = Objects.requireNonNull(icon);
        this.baseSettingsHeight = baseSettingsHeight;
        this.enabledByDefault = enabledByDefault;
        this.enabled = enabledByDefault;
    }

    public final String getId() {
        return this.id;
    }

    public final String getName() {
        return this.displayName;
    }

    public final String getDisplayName() {
        return this.displayName;
    }

    public final ModuleCategory getCategory() {
        return this.category;
    }

    public final String getIcon() {
        return this.icon;
    }

    public final float getSettingsHeight() {
        return this.settings.isEmpty()
            ? this.baseSettingsHeight
            : 24.0F + (float)this.settings.stream().filter(((Predicate)((_p0) -> ((Setting)_p0).isVisible()))).mapToDouble(((ToDoubleFunction)((_p0) -> ClientModule.readValue600((Setting)_p0)))).sum();
    }

    public final List<Setting<?>> getSettings() {
        return this.settingsView;
    }

    public final boolean isEnabledByDefault() {
        return this.enabledByDefault;
    }

    public boolean isEnabled() {
        return !this.performanceParticlesDisabled() && this.enabled && !ModuleSuspension.isSuspended();
    }

    public boolean isActive() {
        return !this.performanceParticlesDisabled() && (this.isEnabled() || !ModuleSuspension.isSuspended() && ModulePreviewSelection.isSelectedAndVisible(this));
    }

    private boolean performanceParticlesDisabled() {
        return Boolean.getBoolean("veylance.disableParticles") && ("worldparticle".equals(this.id) || "particles".equals(this.id));
    }

    public boolean isConfiguredEnabled() {
        return this.enabled;
    }

    public final int getKeyBind() {
        return this.keyBind;
    }

    public final void setKeyBind(int i) {
        if (!UnhookModule.check149()) {
            int keyBind = KeybindNames.normalizeBind(i);
            if (this.keyBind != keyBind) {
                this.keyBind = keyBind;
                this.stateListener.run();
            }
        }
    }

    public final void toggle() {
        if (!UnhookModule.check149()) {
            this.setEnabled(!this.isEnabled());
            if (Minecraft.getInstance().player != null) {
                NotificationsHudWidget.module(this.getName(), this.isEnabled());
            }

            UiSounds.play(this.isEnabled() ? UiSounds.Sound.MODULE_ON : UiSounds.Sound.MODULE_OFF);
        }
    }

    public void setEnabled(boolean flag) {
        if (!UnhookModule.check149() && this.enabled != flag) {
            this.enabled = flag;
            if (flag) {
                this.onEnable();
            } else {
                this.onDisable();
            }

            this.stateListener.run();
        }
    }

    public boolean isStatePersistent() {
        return true;
    }

    public boolean isListed() {
        return true;
    }

    protected void onEnable() {
    }

    protected void onDisable() {
    }

    public void process144() {
    }

    public final void suspend() {
        this.onSuspend();
    }

    public final void resume() {
        this.onResume();
    }

    protected void onSuspend() {
        this.onDisable();
    }

    protected void onResume() {
        this.onEnable();
    }

    public void tick(Minecraft mc) {
    }

    protected final Setting addSetting(Setting setting) {
        Objects.requireNonNull(setting);
        if (this.settings.stream().anyMatch(makePredicate20(setting))) {
            throw new IllegalArgumentException("Duplicate setting id: " + setting.getId());
        }

        this.settings.add(setting);
        setting.setChangeListener(makeRunnable117(this));
        return setting;
    }

    protected final void notifyStateChanged() {
        this.stateListener.run();
    }

    protected final ChoiceSetting addColorSettings(int i, int i2, String... strings) {
        ArrayList obj = new ArrayList<>(List.of("Theme", "Custom"));
        obj.addAll(List.of(strings));
        this.colorModeSetting = (ChoiceSetting)this.addSetting(new ChoiceSetting("colorMode", "Color", obj, "Theme"));
        this.firstColorSetting = (ColorSetting)this.addSetting(new ColorSetting("color1", "First color", Mth.hsvToRgb(i / 360.0F, 0.6F, 1.0F)));
        this.secondColorSetting = (ColorSetting)this.addSetting(new ColorSetting("color2", "Second color", Mth.hsvToRgb(i2 / 360.0F, 0.6F, 1.0F)));
        this.firstColorSetting.setVisibility(makeBooleanSupplier25(this));
        this.secondColorSetting.setVisibility(makeBooleanSupplier26(this));
        return this.colorModeSetting;
    }

    protected final boolean colorMode(String str) {
        return this.colorModeSetting != null && str.equals(this.colorModeSetting.getValue());
    }

    public final int[] getColors() {
        return this.colorModeSetting != null && "Custom".equals(this.colorModeSetting.getValue())
            ? new int[]{this.firstColorSetting.getValue() & 16777215, this.secondColorSetting.getValue() & 16777215}
            : RenderColors.themeRgbPair();
    }

    public final void setStateListener(Runnable task) {
        this.stateListener = Objects.requireNonNull(task);
    }

    private boolean lmb_addColorSettings_1() {
        return this.colorModeSetting.isVisible() && "Custom".equals(this.colorModeSetting.getValue());
    }

    private boolean lmb_addColorSettings_0() {
        return this.colorModeSetting.isVisible() && "Custom".equals(this.colorModeSetting.getValue());
    }

    private static boolean lmb_addSetting_0(Setting setting, Setting setting2) {
        return setting2.getId().equals(setting.getId());
    }

    private static double lmb_getSettingsHeight_0(Setting setting) {
        return setting instanceof BooleanSetting ? 40.0 : 56.0;
    }

    private static void lmb_new_0() {
    }

    public static void execStep609(Object obj) {
        ModuleRegistry instance = ModuleRegistry.INSTANCE;

        for (Object obj2 : ((BackgroundClientManager$Parked)obj).entries1) {
            ClientModule obj3 = (ClientModule)obj2;
            if (obj3.isConfiguredEnabled()) {
                String id = obj3.getId();
                ClientModule byId = instance.getById(id);
                if (byId != obj3) {
                    if (byId != null) {
                        int keyBind = byId.getKeyBind();
                        obj3.setKeyBind(keyBind);
                        if (byId.isConfiguredEnabled()) {
                            try {
                                byId.setEnabled(false);
                            } catch (Throwable err) {
                            }
                        }
                    }

                    instance.replace(obj3);
                }
            }
        }

        ((BackgroundClientManager$Parked)obj).entries1.clear();
    }

    public static Predicate<Setting> makePredicate20(Setting setting) {
        return (_p0) -> ClientModule.readValue601(setting, (Setting)_p0);
    }

    public static Runnable makeRunnable117(ClientModule clientModule) {
        return () -> { clientModule.notifyStateChanged(); };
    }

    public static BooleanSupplier makeBooleanSupplier25(ClientModule clientModule) {
        return () -> ClientModule.readValue602(clientModule);
    }

    public static BooleanSupplier makeBooleanSupplier26(ClientModule clientModule) {
        return () -> ClientModule.readValue603(clientModule);
    }

    public static void writeValue447() {
        lmb_new_0();
    }

    public static double readValue600(Setting setting) {
        return lmb_getSettingsHeight_0(setting);
    }

    public static boolean readValue601(Setting setting, Setting setting2) {
        return lmb_addSetting_0(setting, setting2);
    }

    public static boolean readValue602(ClientModule clientModule) {
        return clientModule.lmb_addColorSettings_0();
    }

    public static boolean readValue603(ClientModule clientModule) {
        return clientModule.lmb_addColorSettings_1();
    }

}
