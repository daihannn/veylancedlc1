package ru.veylance.client.module.movement;
import ru.veylance.client.module.ClientModule;
import ru.veylance.client.module.ModuleCategory;
import ru.veylance.client.module.ModuleRegistry;
import ru.veylance.client.util.ModuleSuspension;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

public final class WaterSpeedModule extends ClientModule {
    public WaterSpeedModule() {
        super("waterspeed", "WaterSpeed", ModuleCategory.MOVEMENT, "hud-boot", 0.0F, false);
    }

    public static WaterSpeedModule active() {
        return (WaterSpeedModule)activeImpl();
    }

    public boolean hasMatch16(LocalPlayer player) {
        return runStep76(this, player);
    }

    public boolean hasMatch17(LocalPlayer var1_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        return runStep76(obj, obj2) && ((LocalPlayer)obj2).input.hasForwardImpulse();
        }

    public Vec3 resolveVec313(Vec3 var1_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        if (player == null) {
            return (Vec3)(obj2);
        }

        double y = ((Vec3)obj2).y;
        if (minecraft.options.keyJump.isDown()) {
            float xRot = player.getXRot();
            int i = xRot != 0.0F ? (!Float.isNaN(xRot) && !Float.isNaN(0.0F) ? Float.compare(xRot, 0.0F) : -1) : 0;
            float f;
            if (i >= 0) {
                f = Mth.clamp(xRot / 45.0F, 1.0F, 1.98F);
            } else {
                f = 1.0F;
            }

            double obj3 = f;
            y = 0.8 * obj3;
        } else if (minecraft.options.keyShift.isDown()) {
            y = -0.8;
        }

        double x = ((Vec3)obj2).x;
        double z = ((Vec3)obj2).z;
        return (Vec3)(new Vec3(x, y, z));
        }

    public static Object activeImpl() {
        ModuleRegistry instance = ModuleRegistry.INSTANCE;
        WaterSpeedModule waterSpeedModule;
        if (instance == null) {
            waterSpeedModule = null;
        } else {
            ModuleRegistry instance2 = ModuleRegistry.INSTANCE;
            Class<WaterSpeedModule> clazz = WaterSpeedModule.class;
            waterSpeedModule = (WaterSpeedModule)instance2.getByClass(clazz);
        }

        return waterSpeedModule != null && waterSpeedModule.isEnabled() && !ModuleSuspension.isSuspended() ? waterSpeedModule : null;
    }

    public static boolean runStep76(Object obj, Object obj2) {
        return obj2 != null && ((LocalPlayer)obj2).isInWater();
    }

}
