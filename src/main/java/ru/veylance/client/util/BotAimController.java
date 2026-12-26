package ru.veylance.client.util;
import ru.veylance.client.module.combat.killaura.AimMotionEngine;
import ru.veylance.client.module.combat.killaura.LookRotation;
import ru.veylance.client.module.combat.killaura.MouseRotationQuantizer;
import ru.veylance.client.module.combat.killaura.RotationController;

import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

public final class BotAimController {
    private static final float TICK_NANOS = 5.0E7F;
    private final AimMotionEngine motion;
    private int lastTick;
    private final Object rotationOwner;
    private Object player;
    private Object targetPosition;
    private float currentYaw;
    private float currentPitch;
    private float frameStartYaw;
    private float frameStartPitch;
    private float frameEndYaw;
    private float frameEndPitch;
    private long frameStartNanos;

    public BotAimController(Object obj) {
        Random random = new Random();
        this.motion = new AimMotionEngine(random);
        this.lastTick = Integer.MIN_VALUE;
        this.rotationOwner = obj;
    }

    public void reset() {
        resetImpl(this);
    }

    public void pause() {
        pauseImpl(this);
    }

    public void target(Minecraft minecraft, Vec3 position) {
        targetImpl(this, minecraft, position);
    }

    public void interpolateFrame(Minecraft minecraft) {
        interpolateFrameImpl(this, minecraft);
    }

    public static void pauseImpl(Object instance) {
        RotationController.process264(((BotAimController)instance).rotationOwner);
        ((BotAimController)instance).targetPosition = null;
        ((BotAimController)instance).frameStartNanos = 0L;
    }

    public static void resetImpl(Object instance) {
        RotationController.release(((BotAimController)instance).rotationOwner);
        ((BotAimController)instance).player = null;
        ((BotAimController)instance).targetPosition = null;
        ((BotAimController)instance).frameStartNanos = 0L;
        int minValue = Integer.MIN_VALUE;
        ((BotAimController)instance).lastTick = minValue;
        AimMotionEngine.resetImpl(((BotAimController)instance).motion);
    }

    public static void targetImpl(Object instance, Object minecraft, Object position) {
        LookRotation obj = LookRotation.between(((Minecraft)minecraft).player.getEyePosition(), (Vec3)position);
        Object player3 = ((BotAimController)instance).player;
        LocalPlayer player = ((Minecraft)minecraft).player;
        if (player3 != player || ((BotAimController)instance).targetPosition == null) {
            AimMotionEngine.resetImpl(((BotAimController)instance).motion);
            int minValue = Integer.MIN_VALUE;
            ((BotAimController)instance).lastTick = minValue;
            LocalPlayer player2 = ((Minecraft)minecraft).player;
            ((BotAimController)instance).player = player2;
            Object rotationOwner = ((BotAimController)instance).rotationOwner;
            Object player4 = ((BotAimController)instance).player;
            boolean flag = RotationController.check281(rotationOwner, (LocalPlayer)player4);
            float currentYaw;
            if (flag) {
                currentYaw = RotationController.yaw();
            } else {
                currentYaw = ((LocalPlayer)((BotAimController)instance).player).getYRot();
            }

            ((BotAimController)instance).currentYaw = currentYaw;
            float currentPitch;
            if (flag) {
                currentPitch = RotationController.pitch();
            } else {
                currentPitch = ((LocalPlayer)((BotAimController)instance).player).getXRot();
            }

            ((BotAimController)instance).currentPitch = currentPitch;
        }

        ((BotAimController)instance).targetPosition = position;
        int lastTickVal = ((BotAimController)instance).lastTick;
        int tickCount = ((LocalPlayer)((BotAimController)instance).player).tickCount;
        if (lastTickVal != tickCount) {
            int tickCount2 = ((LocalPlayer)((BotAimController)instance).player).tickCount;
            ((BotAimController)instance).lastTick = tickCount2;
            if (Long.compare(((BotAimController)instance).frameStartNanos, 0L) != 0) {
                float currentYaw2 = ((BotAimController)instance).frameEndYaw;
                ((BotAimController)instance).currentYaw = currentYaw2;
                float currentPitch2 = ((BotAimController)instance).frameEndPitch;
                ((BotAimController)instance).currentPitch = currentPitch2;
            }

            float frameStartYaw = ((BotAimController)instance).currentYaw;
            ((BotAimController)instance).frameStartYaw = frameStartYaw;
            float frameStartPitch = ((BotAimController)instance).currentPitch;
            ((BotAimController)instance).frameStartPitch = frameStartPitch;
            Vec3 deltaMovement = ((LocalPlayer)((BotAimController)instance).player).getDeltaMovement();
            Vec3 eyePosition = ((LocalPlayer)((BotAimController)instance).player).getEyePosition();
            Vec3 vec = ((Vec3)position).subtract(eyePosition);
            double d = vec.length();
            double d2 = deltaMovement.horizontalDistance();
            double fallDistance = ((LocalPlayer)((BotAimController)instance).player).fallDistance;
            double swingAnimation = ((LocalPlayer)((BotAimController)instance).player).getSwingAnimation(1.0F);
            double d3 = -deltaMovement.y;
            Vec3 vec2 = vec.normalize();
            double d4 = -deltaMovement.dot(vec2);
            AimMotionEngine.Context context = new AimMotionEngine.Context(d, d2, fallDistance, swingAnimation, 0.0, d3, d4);
            AimMotionEngine motion = ((BotAimController)instance).motion;
            int lastTick2 = ((BotAimController)instance).lastTick;
            float currentYaw3 = ((BotAimController)instance).currentYaw;
            float currentPitch3 = ((BotAimController)instance).currentPitch;
            float yawResult = LookRotation.yawImpl(obj);
            float pitchResult = LookRotation.pitchImpl(obj);
            float f = MouseRotationQuantizer.gcd();
            Object stepResult = AimMotionEngine.stepImpl(motion, lastTick2, currentYaw3, currentPitch3, yawResult, pitchResult, f, context);
            float currentYaw4 = ((BotAimController)instance).currentYaw;
            float yawResult2 = AimMotionEngine.Turn.yawImpl(stepResult);
            float currentYaw5 = ((BotAimController)instance).currentYaw;
            float f2 = Mth.wrapDegrees(yawResult2 - currentYaw5);
            float frameEndYaw = currentYaw4 + f2;
            ((BotAimController)instance).frameEndYaw = frameEndYaw;
            float pitchResult2 = AimMotionEngine.Turn.pitchImpl(stepResult);
            float f3 = -90.0F;
            float frameEndPitch = Mth.clamp(pitchResult2, f3, 90.0F);
            ((BotAimController)instance).frameEndPitch = frameEndPitch;
            long frameStartNanos = System.nanoTime();
            ((BotAimController)instance).frameStartNanos = frameStartNanos;
            publishRotationImpl(instance, minecraft);
        }
    }

    public static void interpolateFrameImpl(Object instance, Object minecraft) {
        if (((BotAimController)instance).targetPosition != null && ((BotAimController)instance).player != null) {
            Object player2 = ((BotAimController)instance).player;
            LocalPlayer player = ((Minecraft)minecraft).player;
            if (player2 == player && Long.compare(((BotAimController)instance).frameStartNanos, 0L) != 0) {
                long obj = System.nanoTime();
                long frameStartNanos = ((BotAimController)instance).frameStartNanos;
                float f = Mth.clamp((float)(obj - frameStartNanos) / 5.0E7F, 0.0F, 1.0F);
                float frameStartYaw = ((BotAimController)instance).frameStartYaw;
                float frameEndYaw = ((BotAimController)instance).frameEndYaw;
                float frameStartYaw2 = ((BotAimController)instance).frameStartYaw;
                float f2 = (frameEndYaw - frameStartYaw2) * f;
                float currentYaw = frameStartYaw + f2;
                ((BotAimController)instance).currentYaw = currentYaw;
                float frameStartPitch = ((BotAimController)instance).frameStartPitch;
                float frameEndPitch = ((BotAimController)instance).frameEndPitch;
                float frameStartPitch2 = ((BotAimController)instance).frameStartPitch;
                float f3 = (frameEndPitch - frameStartPitch2) * f;
                float currentPitch = frameStartPitch + f3;
                ((BotAimController)instance).currentPitch = currentPitch;
                publishRotationImpl(instance, minecraft);
                return;
            }
        }
    }

    public static void publishRotationImpl(Object instance, Object minecraft) {
        Object rotationOwner = ((BotAimController)instance).rotationOwner;
        Object player = ((BotAimController)instance).player;
        boolean flag = RotationController.check281(rotationOwner, (LocalPlayer)player);
        if (RotationController.check280((LocalPlayer)((BotAimController)instance).player) && !flag) {
            float obj = RotationController.yaw();
            ((BotAimController)instance).frameEndYaw = obj;
            ((BotAimController)instance).frameStartYaw = obj;
            ((BotAimController)instance).currentYaw = obj;
            float f = RotationController.pitch();
            ((BotAimController)instance).frameEndPitch = f;
            ((BotAimController)instance).frameStartPitch = f;
            ((BotAimController)instance).currentPitch = f;
        } else {
            LookRotation obj3;
            if (flag) {
                float obj2 = RotationController.pitch();
                float f2 = RotationController.yaw();
                obj3 = new LookRotation(obj2, f2);
            } else {
                float xRot = ((LocalPlayer)((BotAimController)instance).player).getXRot();
                float yRot = ((LocalPlayer)((BotAimController)instance).player).getYRot();
                obj3 = new LookRotation(xRot, yRot);
            }

            float currentPitch = ((BotAimController)instance).currentPitch;
            float currentYaw = ((BotAimController)instance).currentYaw;
            LookRotation lookRotation = new LookRotation(currentPitch, currentYaw);
            Object obj4 = ((Minecraft)minecraft).options.sensitivity().get();
            double d = (Double)obj4;
            Object quantizedResult = LookRotation.quantizedImpl(lookRotation, obj3, d);
            Object rotationOwner2 = ((BotAimController)instance).rotationOwner;
            Object player2 = ((BotAimController)instance).player;
            float yawResult = LookRotation.yawImpl(quantizedResult);
            float pitchResult = LookRotation.pitchImpl(quantizedResult);
            RotationController.setFrameDrivenRotation(rotationOwner2, (LocalPlayer)player2, yawResult, pitchResult, 2);
        }
    }
}
