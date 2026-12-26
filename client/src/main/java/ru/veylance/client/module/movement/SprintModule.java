package ru.veylance.client.module.movement;
import ru.veylance.client.module.ClientModule;
import ru.veylance.client.module.ModuleCategory;
import ru.veylance.client.module.ModuleRegistry;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;

public final class SprintModule extends ClientModule {
    private Object state496;

    public SprintModule() {
        super("sprint", "Sprint", ModuleCategory.MOVEMENT, "hud-boot", 0.0F, false);
    }

    public boolean isValid19(Minecraft var1_arg, LocalPlayer var2_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        Object obj3 = var2_arg;
        ModuleRegistry instance = ModuleRegistry.INSTANCE;
        Class<InventoryMoveModule> clazz = InventoryMoveModule.class;
        InventoryMoveModule inventoryMoveModule = (InventoryMoveModule)instance.getByClass(clazz);
        if (!((SprintModule)obj).isEnabled()) {
            return false;
        }

        if (((Minecraft)obj2).player != obj3) {
            return false;
        }

        if (((Minecraft)obj2).level == null) {
            return false;
        }

        if (((Minecraft)obj2).gui.screen() != null) {
            if (inventoryMoveModule == null) {
                return false;
            }

            if (!InventoryMoveModule.runStep264(inventoryMoveModule, obj2)) {
                return false;
            }
        }

        if (inventoryMoveModule != null && InventoryMoveModule.runStep33(inventoryMoveModule, obj3)) {
            return false;
        }

        if (((Minecraft)obj2).isPaused()) {
            return false;
        }

        if (!((Minecraft)obj2).isWindowActive()) {
            return false;
        }

        if (!((LocalPlayer)obj3).isSprinting()) {
            ((SprintModule)obj).state496 = obj3;
        }

        return true;
        }

    @Override
    public void tick(Minecraft mc) {
        tickImpl(this, mc);
    }

    @Override
    protected void onDisable() {
        onDisableImpl(this);
    }

    public static void onDisableImpl(Object instance) {
        Minecraft minecraft = Minecraft.getInstance();
        Object obj = ((SprintModule)instance).state496;
        ((SprintModule)instance).state496 = null;
        if (obj != null && minecraft.player == obj && minecraft.level != null && !minecraft.options.keySprint.isDown()) {
            ((LocalPlayer)obj).setSprinting(false);
        }
    }

    public static void tickImpl(Object instance, Object obj) {
        if (((SprintModule)instance).state496 != null) {
            LocalPlayer player = ((Minecraft)obj).player;
            Object obj2 = ((SprintModule)instance).state496;
            if (player == obj2
                && ((Minecraft)obj).level != null
                && ((LocalPlayer)((SprintModule)instance).state496).isSprinting()
                && !((Minecraft)obj).options.keySprint.isDown()) {
                return;
            }

            ((SprintModule)instance).state496 = null;
        }
    }

}
