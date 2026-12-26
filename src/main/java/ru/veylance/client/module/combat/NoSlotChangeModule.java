package ru.veylance.client.module.combat;
import ru.veylance.client.module.ClientModule;
import ru.veylance.client.module.ModuleCategory;
import ru.veylance.client.module.ModuleRegistry;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ServerboundSetCarriedItemPacket;

public final class NoSlotChangeModule extends ClientModule {
    public NoSlotChangeModule() {
        super("noslotchange", "NoSlotChange", ModuleCategory.COMBAT, "hud-sword", 0.0F, false);
    }

    public static boolean blocks(int i) {
        return blocksImpl(i);
    }

    public static boolean blocksImpl(int i) {
        ModuleRegistry instance = ModuleRegistry.INSTANCE;
        NoSlotChangeModule noSlotChangeModule;
        if (instance == null) {
            noSlotChangeModule = null;
        } else {
            ModuleRegistry instance2 = ModuleRegistry.INSTANCE;
            Class<NoSlotChangeModule> clazz = NoSlotChangeModule.class;
            noSlotChangeModule = (NoSlotChangeModule)instance2.getByClass(clazz);
        }

        Minecraft minecraft = Minecraft.getInstance();
        if (noSlotChangeModule == null) {
            return false;
        }

        if (!noSlotChangeModule.isEnabled()) {
            return false;
        }

        if (minecraft.player == null) {
            return false;
        }

        if (minecraft.getConnection() == null) {
            return false;
        }

        int selectedSlot = minecraft.player.getInventory().getSelectedSlot();
        if (i != selectedSlot) {
            ClientPacketListener connection = minecraft.getConnection();
            ServerboundSetCarriedItemPacket serverboundSetCarriedItemPacket = new ServerboundSetCarriedItemPacket(selectedSlot);
            connection.send(serverboundSetCarriedItemPacket);
        }

        return true;
    }
}
