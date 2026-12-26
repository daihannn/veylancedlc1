package ru.veylance.client.module.movement;
import ru.veylance.client.module.ClientModule;
import ru.veylance.client.module.ModuleCategory;
import ru.veylance.client.module.ModuleRegistry;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.Vec3;

public final class ElytraAccelerationModule extends ClientModule {
    private Object state475;
    private int count949 = Integer.MIN_VALUE;

    public ElytraAccelerationModule() {
        super("elytraacceleration", "ElytraAcceleration", ModuleCategory.MOVEMENT, "hud-boot", 0.0F, false);
    }

    @Override
    protected void onDisable() {
        onDisableImpl(this);
    }

    public void update130(LocalPlayer var1_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        Minecraft minecraft = Minecraft.getInstance();
        if (((ElytraAccelerationModule)obj).isEnabled()) {
            LocalPlayer player = minecraft.player;
            if (obj2 == player
                && minecraft.level != null
                && ((LocalPlayer)obj2).connection != null
                && ((LocalPlayer)obj2).isAlive()
                && !((LocalPlayer)obj2).isPassenger()
                && !((LocalPlayer)obj2).onGround()
                && ((LocalPlayer)obj2).isFallFlying()
                && !((LocalPlayer)obj2).getAbilities().flying) {
                ModuleRegistry instance = ModuleRegistry.INSTANCE;
                Class<AirStuckModule> clazz = AirStuckModule.class;
                AirStuckModule airStuckModule = (AirStuckModule)instance.getByClass(clazz);
                ModuleRegistry instance2 = ModuleRegistry.INSTANCE;
                Class<ElytraMotionModule> clazz2 = ElytraMotionModule.class;
                ElytraMotionModule elytraMotionModule = (ElytraMotionModule)instance2.getByClass(clazz2);
                if (airStuckModule != null && AirStuckModule.runStep56(airStuckModule)) {
                    return;
                }

                if (elytraMotionModule != null && ElytraMotionModule.runStep338(elytraMotionModule)) {
                    return;
                }

                if (((ElytraAccelerationModule)obj).state475 != obj2) {
                    ((ElytraAccelerationModule)obj).state475 = obj2;
                    int minValue = Integer.MIN_VALUE;
                    ((ElytraAccelerationModule)obj).count949 = minValue;
                }

                int obj3 = ((ElytraAccelerationModule)obj).count949;
                int tickCount = ((LocalPlayer)obj2).tickCount;
                if (obj3 == tickCount) {
                    return;
                }

                int tickCount2 = ((LocalPlayer)obj2).tickCount;
                ((ElytraAccelerationModule)obj).count949 = tickCount2;
                Object obj4 = ModuleRegistry.resolveObject575(obj2);
                Vec3 deltaMovement = ((LocalPlayer)obj2).getDeltaMovement();
                Vec3 vec = ((Vec3)obj4).scale(0.1);
                Vec3 vec2 = deltaMovement.add(vec);
                Vec3 vec3 = ((Vec3)obj4).scale(1.5).subtract(deltaMovement).scale(0.5);
                Vec3 vec4 = vec2.add(vec3);
                ((LocalPlayer)obj2).setDeltaMovement(vec4);
                return;
            }
        }

        ((ElytraAccelerationModule)obj).state475 = null;
        }

    public static void onDisableImpl(Object instance) {
        ((ElytraAccelerationModule)instance).state475 = null;
        int minValue = Integer.MIN_VALUE;
        ((ElytraAccelerationModule)instance).count949 = minValue;
    }

}
