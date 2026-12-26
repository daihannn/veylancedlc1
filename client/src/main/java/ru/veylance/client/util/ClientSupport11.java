package ru.veylance.client.util;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.Vec3;

public final class ClientSupport11 {
    private Object state457;
    private Object state458;
    private Object state459;
    private double coord214;
    private boolean enabled331;
    private boolean enabled332;

    public boolean active() {
        return activeImpl(this);
    }

    public LocalPlayer player() {
        return (LocalPlayer)playerImpl(this);
    }

    public Vec3 position() {
        return (Vec3)positionImpl(this);
    }

    public Vec3 velocity() {
        Object instance = this;
        return (Vec3)(((ClientSupport11)instance).state459);
        }

    public void start(LocalPlayer player) {
        startImpl(this, player);
    }

    public void stop(boolean flag) {
        stopImpl(this, flag);
    }

    public boolean apply() {
        return applyImpl(this);
    }

    public void process235() {
        Object obj = this;
        ((ClientSupport11)obj).enabled332 = true;
        }

    public boolean check209() {
        Object obj = this;
        if (!activeImpl(obj)) {
            return false;
        } else if (((ClientSupport11)obj).enabled332) {
            ((ClientSupport11)obj).enabled332 = false;
            applyImpl(obj);
            return false;
        } else {
            return true;
        }
        }

    public void apply16(Vec3 var1_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        if (activeImpl(obj)) {
            ((ClientSupport11)obj).state459 = obj2;
        }
        }

    public void push(Vec3 var1_arg) {
        Object instance = this;
        Object obj = var1_arg;
        if (activeImpl(instance)) {
            Vec3 obj2 = ((Vec3)((ClientSupport11)instance).state459).add((Vec3)obj);
            ((ClientSupport11)instance).state459 = obj2;
        }
        }

    public static boolean activeImpl(Object instance) {
        if (((ClientSupport11)instance).state457 == null) {
            return false;
        }

        Object obj = ((ClientSupport11)instance).state457;
        LocalPlayer player = Minecraft.getInstance().player;
        return obj == player;
    }

    public static boolean applyImpl(Object instance) {
        if (!activeImpl(instance)) {
            return false;
        }

        if (!((LocalPlayer)((ClientSupport11)instance).state457).isAlive()) {
            return false;
        }

        Object obj = ((ClientSupport11)instance).state457;
        Object obj2 = ((ClientSupport11)instance).state458;
        ((LocalPlayer)obj).setPos((Vec3)obj2);
        Object obj3 = ((ClientSupport11)instance).state457;
        Object obj4 = ((ClientSupport11)instance).state457;
        double x = ((Vec3)((ClientSupport11)instance).state458).x;
        ((LocalPlayer)obj4).xOld = x;
        ((LocalPlayer)obj3).xo = x;
        Object obj5 = ((ClientSupport11)instance).state457;
        Object obj6 = ((ClientSupport11)instance).state457;
        double y = ((Vec3)((ClientSupport11)instance).state458).y;
        ((LocalPlayer)obj6).yOld = y;
        ((LocalPlayer)obj5).yo = y;
        Object obj7 = ((ClientSupport11)instance).state457;
        Object obj8 = ((ClientSupport11)instance).state457;
        double z = ((Vec3)((ClientSupport11)instance).state458).z;
        ((LocalPlayer)obj8).zOld = z;
        ((LocalPlayer)obj7).zo = z;
        Object obj9 = ((ClientSupport11)instance).state457;
        Vec3 zero = Vec3.ZERO;
        ((LocalPlayer)obj9).setDeltaMovement(zero);
        Object obj10 = ((ClientSupport11)instance).state457;
        double fallDistance = ((ClientSupport11)instance).coord214;
        ((LocalPlayer)obj10).fallDistance = fallDistance;
        Object obj11 = ((ClientSupport11)instance).state457;
        boolean flag = ((ClientSupport11)instance).enabled331;
        ((LocalPlayer)obj11).setOnGround(flag);
        return true;
    }

    public static Object playerImpl(Object instance) {
        return ((ClientSupport11)instance).state457;
    }

    public static Object positionImpl(Object instance) {
        return ((ClientSupport11)instance).state458;
    }

    public static void startImpl(Object instance, Object obj) {
        ((ClientSupport11)instance).state457 = obj;
        Vec3 vec = ((LocalPlayer)obj).position();
        ((ClientSupport11)instance).state458 = vec;
        Vec3 deltaMovement = ((LocalPlayer)obj).getDeltaMovement();
        ((ClientSupport11)instance).state459 = deltaMovement;
        double fallDistance = ((LocalPlayer)obj).fallDistance;
        ((ClientSupport11)instance).coord214 = fallDistance;
        boolean flag = ((LocalPlayer)obj).onGround();
        ((ClientSupport11)instance).enabled331 = flag;
        ((ClientSupport11)instance).enabled332 = false;
    }

    public static void stopImpl(Object instance, boolean flag) {
        boolean obj = flag;
        if (activeImpl(instance) && obj) {
            Object obj2 = ((ClientSupport11)instance).state457;
            Object obj3 = ((ClientSupport11)instance).state458;
            ((LocalPlayer)obj2).setPos((Vec3)obj3);
            Object obj4 = ((ClientSupport11)instance).state457;
            Object obj5 = ((ClientSupport11)instance).state459;
            ((LocalPlayer)obj4).setDeltaMovement((Vec3)obj5);
        }

        ((ClientSupport11)instance).state457 = null;
        ((ClientSupport11)instance).enabled332 = false;
    }

}
