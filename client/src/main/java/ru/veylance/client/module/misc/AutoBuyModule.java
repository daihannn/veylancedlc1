package ru.veylance.client.module.misc;
import ru.veylance.client.module.ActionSetting;
import ru.veylance.client.util.AutoBuyManager;
import ru.veylance.client.gui.AutoBuyScreen;
import ru.veylance.client.module.ClientModule;
import ru.veylance.client.module.KeyBindSetting;
import ru.veylance.client.gui.KeybindNames;
import ru.veylance.client.module.ModuleCategory;
import ru.veylance.client.module.ModuleRegistry;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.screens.Screen;

public final class AutoBuyModule extends ClientModule {
    private final KeyBindSetting guiBindSetting;
    private final ActionSetting openGuiSetting;

    public AutoBuyModule() {
        super("autobuy", "AutoBuy", ModuleCategory.MISC, "cart", 0.0F, false);
        this.guiBindSetting = (KeyBindSetting)this.addSetting(new KeyBindSetting("guiBind", "Открыть автобай"));
        Runnable task = resolveRunnable150(this);
        this.openGuiSetting = (ActionSetting)this.addSetting(new ActionSetting("openGui", "Список покупок", "Каталог предметов и цены", "cart", task));
    }

    @Override
    protected void onEnable() {
        Object instance = this;
        AutoBuyManager.startImpl(AutoBuyManager.INSTANCE);
        }

    @Override
    protected void onDisable() {
        onDisableImpl(this);
    }

    private void openFromMenu() {
        Object instance = this;
        Minecraft minecraft = Minecraft.getInstance();
        Runnable task = resolveRunnable155(minecraft);
        minecraft.execute(task);
        }

    public void update85(Minecraft var1_arg, int i, int i2) {
        Object obj = this;
        Object obj2 = var1_arg;
        if (!UnhookModule.check149() && i2 == 1 && KeybindNames.isValidBind(i)) {
            if (((AutoBuyModule)obj).guiBindSetting.getKeyCode() >= 0) {
                int keyCode = ((AutoBuyModule)obj).guiBindSetting.getKeyCode();
                if (i == keyCode) {
                    if (((Minecraft)obj2).player != null
                        && ((Minecraft)obj2).level != null
                        && !((Minecraft)obj2).isPaused()
                        && ((Minecraft)obj2).isWindowActive()) {
                        Screen obj3 = ((Minecraft)obj2).gui.screen();
                        boolean flag = obj3 instanceof AutoBuyScreen;
                        if (flag) {
                            AutoBuyScreen obj4 = (AutoBuyScreen)obj3;
                            if (!AutoBuyScreen.runStep240(obj4)) {
                                AutoBuyScreen.onCloseImpl(obj4);
                            }

                            return;
                        }

                        if (((Minecraft)obj2).gui.screen() == null && ((Minecraft)obj2).gui.overlay() == null) {
                            Gui gui = ((Minecraft)obj2).gui;
                            AutoBuyScreen autoBuyScreen = new AutoBuyScreen();
                            gui.setScreen(autoBuyScreen);
                        }

                        return;
                    }

                    return;
                }
            }
        }
        }

    private static void lmb_openFromMenu_0(Minecraft var0_arg) {
        Object obj = var0_arg;
        Gui gui = ((Minecraft)obj).gui;
        AutoBuyScreen autoBuyScreen = new AutoBuyScreen();
        gui.setScreen(autoBuyScreen);
        }

    private static Runnable resolveRunnable150(AutoBuyModule autoBuyModule) {
        return makeReturn359(autoBuyModule);
    }

    private static Runnable resolveRunnable155(Minecraft mc) {
        return makeReturn360(mc);
    }

    public static void onDisableImpl(Object instance) {
        AutoBuyManager.stopImpl(AutoBuyManager.INSTANCE);
        AutoBuyManager.execStep689(AutoBuyManager.INSTANCE);
    }

    public static void execStep271(Object obj) {
        ModuleRegistry instance = ModuleRegistry.INSTANCE;
        Class<AutoBuyModule> clazz = AutoBuyModule.class;
        AutoBuyModule autoBuyModule = (AutoBuyModule)instance.getByClass(clazz);
        if (autoBuyModule == null) {
            AutoBuyManager.execStep467(obj);
        } else {
            if (autoBuyModule.isEnabled() && !AutoBuyManager.runningImpl(obj)) {
                AutoBuyManager.startImpl(obj);
                return;
            }

            autoBuyModule.toggle();
        }
    }

    public static Runnable makeReturn359(AutoBuyModule autoBuyModule) {
        return () -> { AutoBuyModule.writeValue471(autoBuyModule); };
    }

    public static Runnable makeReturn360(Minecraft mc) {
        return () -> { AutoBuyModule.writeValue472(mc); };
    }

    public static void writeValue471(AutoBuyModule autoBuyModule) {
        autoBuyModule.openFromMenu();
    }

    public static void writeValue472(Minecraft mc) {
        lmb_openFromMenu_0(mc);
    }

}
