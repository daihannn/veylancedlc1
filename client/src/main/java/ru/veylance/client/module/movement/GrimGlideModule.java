package ru.veylance.client.module.movement;
import ru.veylance.client.module.ClientModule;
import ru.veylance.client.module.ModuleCategory;
import ru.veylance.client.module.ModuleRegistry;

import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.Vec3;

public final class GrimGlideModule extends ClientModule {
    private static final double coord216 = 0.087;
    private static final double coord217 = 0.016;
    private static final double coord218 = 48.0;
    private static final long stamp319 = 50000000L;
    private Object state481;
    private long stamp320;
    private int count950 = Integer.MIN_VALUE;

    public GrimGlideModule() {
        super("grimglide", "GrimGlide", ModuleCategory.MOVEMENT, "hud-boot", 0.0F, false);
    }

    @Override
    protected void onDisable() {
        onDisableImpl(this);
    }

    public void update134(LocalPlayer var1_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        Minecraft minecraft = Minecraft.getInstance();
        if (((GrimGlideModule)obj).isEnabled()) {
            LocalPlayer player = minecraft.player;
            if (obj2 == player
                && minecraft.level != null
                && ((LocalPlayer)obj2).connection != null
                && ((LocalPlayer)obj2).isAlive()
                && !((LocalPlayer)obj2).isPassenger()
                && !((LocalPlayer)obj2).onGround()
                && ((LocalPlayer)obj2).isFallFlying()) {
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

                if (((GrimGlideModule)obj).state481 != obj2) {
                    ((GrimGlideModule)obj).state481 = obj2;
                    ((GrimGlideModule)obj).stamp320 = 0L;
                    int minValue = Integer.MIN_VALUE;
                    ((GrimGlideModule)obj).count950 = minValue;
                }

                int obj3 = ((GrimGlideModule)obj).count950;
                int tickCount = ((LocalPlayer)obj2).tickCount;
                if (obj3 == tickCount) {
                    return;
                }

                int tickCount2 = ((LocalPlayer)obj2).tickCount;
                ((GrimGlideModule)obj).count950 = tickCount2;
                double d = Math.toRadians(((LocalPlayer)obj2).getYRot());
                double d2 = ((LocalPlayer)obj2).getDeltaMovement().horizontalDistance() * 20.0;
                int i = d2 != 48.0 ? (!Double.isNaN(d2) && !Double.isNaN(48.0) ? Double.compare(d2, 48.0) : -1) : 0;
                double d3;
                if (i >= 0) {
                    d3 = 0.0;
                } else {
                    d3 = 0.087;
                }

                double obj4 = -Math.sin(d) * d3;
                double d4 = Math.cos(d) * d3;
                Vec3 deltaMovement = ((LocalPlayer)obj2).getDeltaMovement();
                ThreadLocalRandom threadLocalRandom = ThreadLocalRandom.current();
                double d5 = threadLocalRandom.nextDouble(1.1, 1.21);
                double d6 = obj4 * d5;
                double d7 = deltaMovement.y + 0.016;
                double d8 = threadLocalRandom.nextDouble(1.1, 1.21);
                double d9 = d4 * d8;
                ((LocalPlayer)obj2).setDeltaMovement(d6, d7, d9);
                long l = System.nanoTime();
                int i2 = d3 != 0.0 ? (!Double.isNaN(d3) && !Double.isNaN(0.0) ? Double.compare(d3, 0.0) : -1) : 0;
                if (i2 != 0) {
                    if (Long.compare(((GrimGlideModule)obj).stamp320, 0L) != 0) {
                        long obj5 = ((GrimGlideModule)obj).stamp320;
                        if (Long.compare(l - obj5, 50000000L) < 0) {
                            return;
                        }
                    }

                    double obj6 = ((LocalPlayer)obj2).getX() + obj4;
                    double y = ((LocalPlayer)obj2).getY();
                    double d10 = ((LocalPlayer)obj2).getZ() + d4;
                    ((LocalPlayer)obj2).setPos(obj6, y, d10);
                    ((GrimGlideModule)obj).stamp320 = l;
                }

                return;
            }
        }

        ((GrimGlideModule)obj).state481 = null;
        }

    public static void onDisableImpl(Object instance) {
        ((GrimGlideModule)instance).state481 = null;
        ((GrimGlideModule)instance).stamp320 = 0L;
        int minValue = Integer.MIN_VALUE;
        ((GrimGlideModule)instance).count950 = minValue;
    }

}
