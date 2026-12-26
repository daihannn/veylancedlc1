package ru.veylance.client.module.movement;
import ru.veylance.client.module.ClientModule;
import ru.veylance.client.module.player.GodModeModule;
import ru.veylance.client.module.combat.MaceExploitModule;
import ru.veylance.client.module.ModuleCategory;
import ru.veylance.client.module.ModuleRegistry;
import ru.veylance.client.util.MovementFreezeController;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.Packet;

public final class AirStuckModule extends ClientModule {
    private final MovementFreezeController movementFreezeController2;

    public AirStuckModule() {
        super("airstuck", "AirStuck", ModuleCategory.MOVEMENT, "hud-boot", 0.0F, false);
        this.movementFreezeController2 = new MovementFreezeController();
    }

    public boolean check211() {
        return runStep56(this);
    }

    @Override
    protected void onEnable() {
        Object instance = this;
        if (Minecraft.getInstance().player == null) {
            ((AirStuckModule)instance).setEnabled(false);
        } else {
            ModuleRegistry instance2 = ModuleRegistry.INSTANCE;
            Class<GodModeModule> clazz = GodModeModule.class;
            GodModeModule godModeModule = (GodModeModule)instance2.getByClass(clazz);
            if (godModeModule != null && godModeModule.isEnabled()) {
                godModeModule.setEnabled(false);
            }
        }
        }

    @Override
    protected void onDisable() {
        onDisableImpl(this);
    }

    public void update129(Minecraft mc) {
        execStep77(this, mc);
    }

    @Override
    public void tick(Minecraft mc) {
        tickImpl(this, mc);
    }

    public boolean check210(Connection connection, Packet packet) {
        return runStep299(this, connection, packet);
    }

    public void process236(Packet packet) {
        execStep885(this, packet);
    }

    public void correction() {
        correctionImpl(this);
    }

    public void process237() {
        Object obj = this;
        MovementFreezeController.execStep599(((AirStuckModule)obj).movementFreezeController2);
        }

    public static void correctionImpl(Object instance) {
        if (((AirStuckModule)instance).isEnabled()) {
            MovementFreezeController.correctionImpl(((AirStuckModule)instance).movementFreezeController2);
        }
    }

    public static void onDisableImpl(Object instance) {
        MovementFreezeController.stopImpl(((AirStuckModule)instance).movementFreezeController2);
    }

    public static void tickImpl(Object instance, Object obj) {
        LocalPlayer player = ((Minecraft)obj).player;
        if (player != null && player.isAlive()) {
            MovementFreezeController.execStep243(((AirStuckModule)instance).movementFreezeController2);
        } else {
            ((AirStuckModule)instance).setEnabled(false);
        }
    }

    public static void execStep885(Object obj, Object obj2) {
        if (((AirStuckModule)obj).isEnabled()) {
            MovementFreezeController.execStep347(((AirStuckModule)obj).movementFreezeController2, obj2);
        }
    }

    public static void execStep77(Object obj, Object obj2) {
        if (((AirStuckModule)obj).isEnabled() && !((Minecraft)obj2).isPaused()) {
            ModuleRegistry instance = ModuleRegistry.INSTANCE;
            Class<MaceExploitModule> clazz = MaceExploitModule.class;
            MaceExploitModule maceExploitModule = (MaceExploitModule)instance.getByClass(clazz);
            if (maceExploitModule != null) {
                LocalPlayer player = ((Minecraft)obj2).player;
                if (MaceExploitModule.runStep55(maceExploitModule, player)) {
                    return;
                }
            }

            MovementFreezeController.execStep355(((AirStuckModule)obj).movementFreezeController2, true);
        }
    }

    public static boolean runStep299(Object obj, Object obj2, Object obj3) {
        return ((AirStuckModule)obj).isEnabled() && MovementFreezeController.runStep158(((AirStuckModule)obj).movementFreezeController2, obj2, obj3);
    }

    public static boolean runStep56(Object obj) {
        return ((AirStuckModule)obj).isEnabled() && MovementFreezeController.activeImpl(((AirStuckModule)obj).movementFreezeController2);
    }
}
