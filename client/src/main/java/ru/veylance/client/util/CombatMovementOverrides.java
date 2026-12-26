package ru.veylance.client.util;
import ru.veylance.client.module.movement.AirStuckModule;
import ru.veylance.client.module.combat.MaceExploitModule;
import ru.veylance.client.module.ModuleRegistry;

import net.minecraft.client.player.LocalPlayer;

public final class CombatMovementOverrides {
    private CombatMovementOverrides() {
    }

    public static boolean isActive(LocalPlayer player) {
        return isActiveImpl(player);
    }

    public static boolean isActiveImpl(Object player) {
        ModuleRegistry instance = ModuleRegistry.INSTANCE;
        Class<AirStuckModule> clazz = AirStuckModule.class;
        AirStuckModule airStuckModule = (AirStuckModule)instance.getByClass(clazz);
        ModuleRegistry instance2 = ModuleRegistry.INSTANCE;
        Class<MaceExploitModule> clazz2 = MaceExploitModule.class;
        MaceExploitModule maceExploitModule = (MaceExploitModule)instance2.getByClass(clazz2);
        return airStuckModule != null && AirStuckModule.runStep56(airStuckModule)
            ? true
            : maceExploitModule != null && MaceExploitModule.runStep55(maceExploitModule, player);
    }
}
