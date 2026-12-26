package ru.veylance.client.module.player;
import ru.veylance.client.module.ClientModule;
import ru.veylance.client.config.InventoryPresetApplier;
import ru.veylance.client.config.InventoryPresetStore;
import ru.veylance.client.module.ModuleCategory;
import ru.veylance.client.module.ModuleRegistry;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.world.inventory.AbstractContainerMenu;

public final class InventoryPresetsModule extends ClientModule {
    private static final int count1042 = 0;
    private static final boolean enabled422 = true;

    public InventoryPresetsModule() {
        super("inventorypresets", "InventoryPresets", ModuleCategory.PLAYER, "hud-box", 0.0F, true);
    }

    public static InventoryPresetsModule active() {
        return (InventoryPresetsModule)activeImpl();
    }

    @Override
    public boolean isListed() {
        Object instance = this;
        return false;
        }

    @Override
    public boolean isStatePersistent() {
        Object instance = this;
        return false;
        }

    @Override
    public void setEnabled(boolean flag) {
        setEnabledImpl(this, flag);
    }

    public boolean check256() {
        return runStep64(this);
    }

    public String resolveLabel54(Minecraft mc, Screen screen, AbstractContainerMenu abstractContainerMenu) {
        return (String)resolveObject406(this, mc, screen, abstractContainerMenu);
    }

    @Override
    public void tick(Minecraft mc) {
        tickImpl(this, mc);
    }

    @Override
    protected void onDisable() {
        onDisableImpl(this);
    }

    public static Object activeImpl() {
        ModuleRegistry instance = ModuleRegistry.INSTANCE;
        InventoryPresetsModule inventoryPresetsModule;
        if (instance == null) {
            inventoryPresetsModule = null;
        } else {
            ModuleRegistry instance2 = ModuleRegistry.INSTANCE;
            Class<InventoryPresetsModule> clazz = InventoryPresetsModule.class;
            inventoryPresetsModule = (InventoryPresetsModule)instance2.getByClass(clazz);
        }

        return inventoryPresetsModule != null && inventoryPresetsModule.isEnabled() ? inventoryPresetsModule : null;
    }

    public static void onDisableImpl(Object instance) {
        InventoryPresetApplier.stopImpl(InventoryPresetApplier.INSTANCE);
    }

    public static void tickImpl(Object instance, Object obj) {
        InventoryPresetApplier.tickImpl(InventoryPresetApplier.INSTANCE, obj);
    }

    public static Object resolveObject406(Object obj, Object obj2, Object obj3, Object obj4) {
        Object activePresetResult = InventoryPresetStore.activePresetImpl(InventoryPresetStore.INSTANCE);
        if (activePresetResult == null) {
            return "Пресет не загружен";
        }

        InventoryPresetApplier instance = InventoryPresetApplier.INSTANCE;
        InventoryPresetApplier.Match item = InventoryPresetApplier.Match.ITEM;
        return InventoryPresetApplier.startImpl(instance, obj2, obj3, obj4, activePresetResult, item, 0, true);
    }

    public static boolean runStep64(Object obj) {
        return true;
    }

    public void execStep956(boolean flag) {
        super.setEnabled(flag);
    }

    public static void setEnabledImpl(Object instance, boolean flag) {
        if (flag) {
            ((InventoryPresetsModule)instance).execStep956(true);
        }
    }
}
