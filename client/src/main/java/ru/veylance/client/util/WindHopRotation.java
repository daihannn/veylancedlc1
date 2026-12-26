package ru.veylance.client.util;

import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.util.Mth;

/** Recoin ClickactionC turn profile. One integration step per player tick. */
public final class WindHopRotation {
    private final float maxStep, gain, acceleration;
    private float velocity;
    private int lastTick = Integer.MIN_VALUE;
    private final float[] result = new float[2];

    public WindHopRotation() {
        ThreadLocalRandom random = ThreadLocalRandom.current();
        maxStep = random.nextFloat(38, 68);
        gain = random.nextFloat(.48F, .7F);
        acceleration = random.nextFloat(14, 24);
    }

    public float[] step(int tick, float yaw, float pitch, float targetYaw, float targetPitch) {
        if (tick == lastTick) return result;
        lastTick = tick;
        float dyaw = Mth.wrapDegrees(targetYaw - yaw), dpitch = targetPitch - pitch;
        float distance = (float)Math.hypot(dyaw, dpitch);
        if (distance < .001F) {
            velocity = 0;
            result[0] = targetYaw;
            result[1] = targetPitch;
        } else {
            ThreadLocalRandom random = ThreadLocalRandom.current();
            float cap = Math.min(maxStep, distance * (gain + random.nextFloat(0, .14F)) + 1.2F);
            velocity = Math.min(distance, Math.min(cap, velocity * random.nextFloat(1.45F, 1.8F) + acceleration));
            float fraction = velocity / distance;
            result[0] = yaw + dyaw * fraction;
            result[1] = pitch + dpitch * fraction;
        }
        return result;
    }
}
