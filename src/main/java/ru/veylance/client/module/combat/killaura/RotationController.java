package ru.veylance.client.module.combat.killaura;
import ru.veylance.client.util.PlayerInputOverride;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import ru.veylance.mixin.LocalPlayerAccessor1;
import ru.veylance.client.util.RecordSupport;

public final class RotationController {
    private static final Object state531;
    private static final int count1078 = 30;
    private static final float ratio1338 = 38.0F;
    private static Object owner;
    private static Object requester;
    private static float yaw;
    private static float pitch;
    private static float targetYaw;
    private static float targetPitch;
    private static boolean smooth;
    private static boolean returning;
    private static boolean neuro;
    private static boolean frameDriven;
    private static float prevYaw;
    private static float prevPitch;
    private static final Object state532;
    private static final float[] speedState;
    private static int turnTicks;
    private static int ticks;
    private static int synced;

    private RotationController() {
    }

    public static RotationController.State save() {
        return (RotationController.State)saveImpl();
    }

    public static void restore(RotationController.State state) {
        restoreImpl(state);
    }

    public static void setRotation(LocalPlayer player_arg, float f, float f2, int i) {
        Object player = player_arg;
        setOwnedRotationImpl(null, player, f, f2, i);
        }

    public static void setOwnedRotation(Object requester, LocalPlayer player, float yaw, float pitch, int ticks) {
        setOwnedRotationImpl(requester, player, yaw, pitch, ticks);
    }

    public static void setFrameDrivenRotation(Object obj, LocalPlayer player_arg, float f, float f2, int i) {
        Object player = player_arg;
        setOwnedRotationImpl(obj, player, f, f2, i);
        frameDriven = true;
        }

    public static boolean check281(Object obj, LocalPlayer var1_arg) {
        Object obj2 = var1_arg;
        return runStep97(obj2) && requester == obj;
        }

    public static void release(Object obj) {
        if (requester == obj) {
            execStep379();
        }
        }

    public static void process264(Object obj) {
        if (requester == obj && runStep97(owner) && !returning) {
            frameDriven = false;
            smooth = true;
            returning = true;
            neuro = false;
            turnTicks = 0;
            float[] speedState2 = speedState;
            speedState2[0] = 0.0F;
            float prevYaw2 = yaw;
            prevYaw = prevYaw2;
            float prevPitch2 = pitch;
            prevPitch = prevPitch2;
        }
        }

    public static void update174(LocalPlayer var0_arg, float f, float f2, int i) {
        Object obj = var0_arg;
        execStep547(obj, f, f2, i, false);
        }

    public static void update173(LocalPlayer var0_arg, float f, float f2, int i) {
        Object obj = var0_arg;
        execStep547(obj, f, f2, i, true);
        }

    public static boolean check280(LocalPlayer player) {
        return runStep97(player);
    }

    public static boolean check282(LocalPlayer var0_arg) {
        Object obj = var0_arg;
        return runStep97(obj) && synced > 0 && !returning;
        }

    public static void update175(LocalPlayer var0_arg) {
        Object obj = var0_arg;
        if (runStep97(obj)) {
            if (!smooth) {
                execStep379();
            } else if (!returning) {
                returning = true;
                turnTicks = 0;
                if (neuro) {
                    RotationStepController.resetModeImpl(state532, true);
                }
            }
        }
        }

    public static float yaw() {
        return yawImpl();
    }

    public static float interpolatedYaw(float partialTick) {
        boolean frameDriven2 = frameDriven;
        float f;
        if (frameDriven2) {
            f = yaw;
        } else {
            float prevYaw2 = prevYaw;
            float yaw2 = yaw;
            f = Mth.rotLerp(partialTick, prevYaw2, yaw2);
        }

        return f;
        }

    public static float interpolatedPitch(float partialTick) {
        boolean frameDriven2 = frameDriven;
        float f;
        if (frameDriven2) {
            f = pitch;
        } else {
            float prevPitch2 = prevPitch;
            float pitch2 = pitch;
            f = Mth.lerp(partialTick, prevPitch2, pitch2);
        }

        return f;
        }

    public static float pitch() {
        return pitchImpl();
    }

    public static void release() {
        execStep379();
    }

    public static void update170(LocalPlayer var0_arg) {
        Object obj = var0_arg;
        if (runStep97(obj)) {
            float prevYaw2 = yaw;
            prevYaw = prevYaw2;
            float prevPitch2 = pitch;
            prevPitch = prevPitch2;
            if (smooth) {
                boolean returning2 = returning;
                float f;
                if (returning2) {
                    f = ((LocalPlayer)obj).getYRot();
                } else {
                    f = targetYaw;
                }

                boolean returning3 = returning;
                float f2;
                if (returning3) {
                    f2 = ((LocalPlayer)obj).getXRot();
                } else {
                    f2 = targetPitch;
                }

                if (!evalCheck47(f, f2)) {
                    boolean neuro2 = neuro;
                    Object obj3;
                    if (neuro2) {
                        Object obj2 = state532;
                        float yaw2 = yaw;
                        float pitch2 = pitch;
                        obj3 = RotationStepController.stepImpl(obj2, yaw2, pitch2, f, f2);
                    } else {
                        float yaw3 = yaw;
                        float pitch3 = pitch;
                        float[] speedState2 = speedState;
                        obj3 = MouseRotationQuantizer.compute187(yaw3, pitch3, f, f2, speedState2, 38.0F);
                    }

                    float yaw4 = ((float[])obj3)[0];
                    yaw = yaw4;
                    float pitch4 = ((float[])obj3)[1];
                    pitch = pitch4;
                    int turnTicks2 = turnTicks + 1;
                    turnTicks = turnTicks2;
                }
            }

            Object obj4 = state531;
            float yaw5 = yaw;
            float pitch5 = pitch;
            PlayerInputOverride.execStep128(obj4, obj, yaw5, pitch5, true);
        }
        }

    public static void process263() {
        PlayerInputOverride.restoreRotationImpl(state531);
        }

    public static void update176(LocalPlayer var0_arg) {
        Object obj = var0_arg;
        PlayerInputOverride.execStep852(state531, obj);
        }

    public static void update172(LocalPlayer var0_arg) {
        Object obj = var0_arg;
        PlayerInputOverride.execStep702(state531, obj);
        }

    public static void update171(LocalPlayer var0_arg) {
        Object obj = var0_arg;
        if (runStep97(obj)) {
            float obj2 = ((LocalPlayerAccessor1)obj).veylance$lastSentYaw();
            float f = Mth.wrapDegrees(yaw - obj2);
            float yaw2 = obj2 + f;
            float targetYaw2 = targetYaw;
            float yaw3 = yaw;
            float f2 = yaw2 - yaw3;
            float targetYaw3 = targetYaw2 + f2;
            targetYaw = targetYaw3;
            float prevYaw2 = prevYaw;
            float yaw4 = yaw;
            float f3 = yaw2 - yaw4;
            float prevYaw3 = prevYaw2 + f3;
            prevYaw = prevYaw3;
            yaw = yaw2;
            Object obj3 = state531;
            float yaw5 = yaw;
            float pitch2 = pitch;
            PlayerInputOverride.execStep128(obj3, obj, yaw5, pitch2, false);
        }
        }

    public static void update169(LocalPlayer var0_arg) {
        Object obj = var0_arg;
        PlayerInputOverride.restoreRotationImpl(state531);
        PlayerInputOverride.restoreMovementImpl(state531);
        if (runStep97(obj)) {
            if (!smooth) {
                int synced2 = synced + 1;
                synced = synced2;
                int ticks2 = ticks - 1;
                ticks = ticks2;
                if (ticks2 <= 0) {
                    execStep379();
                }
            } else if (!returning) {
                float targetYaw2 = targetYaw;
                float targetPitch2 = targetPitch;
                if (evalCheck47(targetYaw2, targetPitch2)) {
                    int synced3 = synced + 1;
                    synced = synced3;
                    int ticks3 = ticks - 1;
                    ticks = ticks3;
                    if (ticks3 <= 0) {
                        returning = true;
                        turnTicks = 0;
                        if (neuro) {
                            RotationStepController.resetModeImpl(state532, true);
                        }
                    }
                } else if (turnTicks > 30) {
                    returning = true;
                    turnTicks = 0;
                    if (neuro) {
                        RotationStepController.resetModeImpl(state532, true);
                    }
                }
            } else {
                float yRot = ((LocalPlayer)obj).getYRot();
                float xRot = ((LocalPlayer)obj).getXRot();
                if (!evalCheck47(yRot, xRot) && turnTicks <= 30) {
                    return;
                }

                execStep379();
            }
        }
        }

    public static void execStep379() {
        PlayerInputOverride.resetImpl(state531);
        owner = null;
        requester = null;
        ticks = 0;
        synced = 0;
        smooth = false;
        returning = false;
        neuro = false;
        frameDriven = false;
        float[] speedState2 = speedState;
        speedState2[0] = 0.0F;
    }

    public static Object saveImpl() {
        Object owner2 = owner;
        Object requester2 = requester;
        float yaw2 = yaw;
        float pitch2 = pitch;
        float targetYaw2 = targetYaw;
        float targetPitch2 = targetPitch;
        boolean smooth2 = smooth;
        boolean returning2 = returning;
        boolean neuro2 = neuro;
        boolean frameDriven2 = frameDriven;
        float prevYaw2 = prevYaw;
        float prevPitch2 = prevPitch;
        float f = speedState[0];
        int turnTicks2 = turnTicks;
        int ticks2 = ticks;
        int synced2 = synced;
        return new RotationController.State(
            (LocalPlayer)owner2,
            requester2,
            yaw2,
            pitch2,
            targetYaw2,
            targetPitch2,
            smooth2,
            returning2,
            neuro2,
            frameDriven2,
            prevYaw2,
            prevPitch2,
            f,
            turnTicks2,
            ticks2,
            synced2
        );
    }

    public static boolean runStep97(Object obj) {
        if (owner != null) {
            Object owner2 = owner;
            LocalPlayer player = Minecraft.getInstance().player;
            if (owner2 != player) {
                execStep379();
            }
        }

        return obj != null && owner == obj && ticks > 0;
    }

    public static void setOwnedRotationImpl(Object obj, Object player, float f, float f2, int i) {
        boolean obj2;
        label63: {
            frameDriven = false;
            if (requester == obj && owner == player && ticks > 0 && !smooth) {
                float yaw2 = yaw;
                float f3 = Math.abs(Mth.wrapDegrees(f - yaw2));
                int i2 = f3 != 0.5F ? (!Float.isNaN(f3) && !Float.isNaN(0.5F) ? Float.compare(f3, 0.5F) : 1) : 0;
                if (i2 < 0) {
                    float pitch2 = pitch;
                    float f4 = Math.abs(f2 - pitch2);
                    int i3 = f4 != 0.5F ? (!Float.isNaN(f4) && !Float.isNaN(0.5F) ? Float.compare(f4, 0.5F) : 1) : 0;
                    if (i3 < 0) {
                        obj2 = true;
                        break label63;
                    }
                }
            }

            obj2 = false;
        }

        requester = obj;
        if (!obj2) {
            synced = 0;
        }

        if (smooth) {
            smooth = false;
            returning = false;
        }

        owner = player;
        float f5 = ((LocalPlayerAccessor1)player).veylance$lastSentYaw();
        float f6 = Mth.wrapDegrees(f - f5);
        float yaw3 = f5 + f6;
        yaw = yaw3;
        float f7 = -90.0F;
        float pitch3 = Mth.clamp(f2, f7, 90.0F);
        pitch = pitch3;
        if (!obj2) {
            float prevYaw2 = yaw;
            prevYaw = prevYaw2;
            float prevPitch2 = pitch;
            prevPitch = prevPitch2;
        }

        int obj3;
        if (obj2) {
            obj3 = ticks;
        } else {
            obj3 = 0;
        }

        int ticks2 = Math.max(obj3, i);
        ticks = ticks2;
    }

    public static float pitchImpl() {
        return pitch;
    }

    public static void restoreImpl(Object state) {
        if (state == null) {
            owner = null;
            requester = null;
            ticks = 0;
            synced = 0;
            smooth = false;
            returning = false;
            neuro = false;
            frameDriven = false;
            float[] speedState2 = speedState;
            speedState2[0] = 0.0F;
            turnTicks = 0;
        } else {
            Object owner2 = RotationController.State.ownerImpl(state);
            owner = owner2;
            Object requester2 = RotationController.State.requesterImpl(state);
            requester = requester2;
            float yaw2 = RotationController.State.yawImpl(state);
            yaw = yaw2;
            float pitch2 = RotationController.State.pitchImpl(state);
            pitch = pitch2;
            float targetYaw2 = RotationController.State.targetYawImpl(state);
            targetYaw = targetYaw2;
            float targetPitch2 = RotationController.State.targetPitchImpl(state);
            targetPitch = targetPitch2;
            boolean smooth2 = RotationController.State.smoothImpl(state);
            smooth = smooth2;
            boolean returning2 = RotationController.State.returningImpl(state);
            returning = returning2;
            boolean neuro2 = RotationController.State.neuroImpl(state);
            neuro = neuro2;
            boolean frameDriven2 = RotationController.State.frameDrivenImpl(state);
            frameDriven = frameDriven2;
            float prevYaw2 = RotationController.State.prevYawImpl(state);
            prevYaw = prevYaw2;
            float prevPitch2 = RotationController.State.prevPitchImpl(state);
            prevPitch = prevPitch2;
            float[] speedState3 = speedState;
            float speedResult = RotationController.State.speedImpl(state);
            speedState3[0] = speedResult;
            int turnTicks2 = RotationController.State.turnTicksImpl(state);
            turnTicks = turnTicks2;
            int ticks2 = RotationController.State.ticksImpl(state);
            ticks = ticks2;
            int synced2 = RotationController.State.syncedImpl(state);
            synced = synced2;
        }
    }

    public static float yawImpl() {
        return yaw;
    }

    public static boolean evalCheck47(float f, float f2) {
        float obj = MouseRotationQuantizer.gcd() * 1.5F;
        float f3 = Math.max(0.35F, obj);
        float yaw2 = yaw;
        float f4 = Math.abs(Mth.wrapDegrees(f - yaw2));
        int i = f4 != f3 ? (!Float.isNaN(f4) && !Float.isNaN(f3) ? Float.compare(f4, f3) : 1) : 0;
        if (i > 0) {
            return false;
        }

        float pitch2 = pitch;
        float f5 = Math.abs(f2 - pitch2);
        int i2 = f5 != f3 ? (!Float.isNaN(f5) && !Float.isNaN(f3) ? Float.compare(f5, f3) : 1) : 0;
        return i2 <= 0;
    }

    public static Object resolveObject174(Object obj) {
        boolean obj2 = check280((LocalPlayer)obj);
        float f;
        if (obj2) {
            f = pitch();
        } else {
            f = ((LocalPlayer)obj).getXRot();
        }

        float obj3;
        if (obj2) {
            obj3 = yaw();
        } else {
            obj3 = ((LocalPlayer)obj).getYRot();
        }

        return new LookRotation(f, obj3);
    }

    public static void execStep234(Object obj, Object obj2, Object obj3) {
        LocalPlayer player = ((Minecraft)obj2).player;
        boolean flag = check280(player);
        float f;
        if (flag) {
            f = pitch();
        } else {
            f = player.getXRot();
        }

        float obj4;
        if (flag) {
            obj4 = yaw();
        } else {
            obj4 = player.getYRot();
        }

        LookRotation lookRotation = new LookRotation(f, obj4);
        Object obj5 = ((Minecraft)obj2).options.sensitivity().get();
        double d = (Double)obj5;
        Object quantizedResult = LookRotation.quantizedImpl(obj3, lookRotation, d);
        float yawResult = LookRotation.yawImpl(quantizedResult);
        float pitchResult = LookRotation.pitchImpl(quantizedResult);
        setOwnedRotation(obj, player, yawResult, pitchResult, 2);
    }

    public static Object resolveObject413(Object obj, Object obj2) {
        boolean obj3 = check281(obj, (LocalPlayer)obj2);
        LookRotation lookRotation;
        if (obj3) {
            float obj4 = pitch();
            float f = yaw();
            lookRotation = new LookRotation(obj4, f);
        } else {
            float xRot = ((LocalPlayer)obj2).getXRot();
            float yRot = ((LocalPlayer)obj2).getYRot();
            lookRotation = new LookRotation(xRot, yRot);
        }

        return lookRotation;
    }

    public static void execStep547(Object obj, float f, float f2, int i, boolean flag) {
        boolean obj2 = flag;
        frameDriven = false;
        requester = null;
        LocalPlayerAccessor1 localPlayerAccessor1 = (LocalPlayerAccessor1)obj;
        boolean flag2;
        if (owner == obj && ticks > 0 && smooth) {
            flag2 = true;
        } else {
            flag2 = false;
        }

        boolean obj3;
        label77: {
            if (flag2 && !returning) {
                float targetYaw2 = targetYaw;
                float f3 = Math.abs(Mth.wrapDegrees(f - targetYaw2));
                int i2 = f3 != 0.5F ? (!Float.isNaN(f3) && !Float.isNaN(0.5F) ? Float.compare(f3, 0.5F) : 1) : 0;
                if (i2 < 0) {
                    float targetPitch2 = targetPitch;
                    float f4 = Math.abs(f2 - targetPitch2);
                    int i3 = f4 != 0.5F ? (!Float.isNaN(f4) && !Float.isNaN(0.5F) ? Float.compare(f4, 0.5F) : 1) : 0;
                    if (i3 < 0) {
                        obj3 = true;
                        break label77;
                    }
                }
            }

            obj3 = false;
        }

        if (!flag2) {
            float yaw2 = localPlayerAccessor1.veylance$lastSentYaw();
            yaw = yaw2;
            float pitch2 = localPlayerAccessor1.veylance$lastSentPitch();
            pitch = pitch2;
            float[] speedState2 = speedState;
            speedState2[0] = 0.0F;
        }

        if (!obj3) {
            synced = 0;
            turnTicks = 0;
        }

        if (!flag2) {
            float prevYaw2 = yaw;
            prevYaw = prevYaw2;
            float prevPitch2 = pitch;
            prevPitch = prevPitch2;
        }

        if (obj2 && (!flag2 || !neuro || !obj3)) {
            RotationStepController.resetModeImpl(state532, true);
        }

        neuro = flag;
        owner = obj;
        smooth = true;
        returning = false;
        float yaw3 = yaw;
        float yaw4 = yaw;
        float f5 = Mth.wrapDegrees(f - yaw4);
        float targetYaw3 = yaw3 + f5;
        targetYaw = targetYaw3;
        float f6 = -90.0F;
        float targetPitch3 = Mth.clamp(f2, f6, 90.0F);
        targetPitch = targetPitch3;
        int i4;
        if (obj3) {
            i4 = ticks;
        } else {
            i4 = 0;
        }

        int ticks2 = Math.max(i4, i);
        ticks = ticks2;
    }

    public static void execStep785(Object obj, Object obj2, Object obj3) {
        LocalPlayer player = ((Minecraft)obj2).player;
        boolean flag = check280(player);
        float f;
        if (flag) {
            f = pitch();
        } else {
            f = player.getXRot();
        }

        float obj4;
        if (flag) {
            obj4 = yaw();
        } else {
            obj4 = player.getYRot();
        }

        LookRotation lookRotation = new LookRotation(f, obj4);
        Object obj5 = ((Minecraft)obj2).options.sensitivity().get();
        double d = (Double)obj5;
        Object quantizedResult = LookRotation.quantizedImpl(obj3, lookRotation, d);
        float yawResult = LookRotation.yawImpl(quantizedResult);
        float pitchResult = LookRotation.pitchImpl(quantizedResult);
        setOwnedRotation(obj, player, yawResult, pitchResult, 2);
    }

    static {
        PlayerInputOverride playerInputOverride = new PlayerInputOverride();
        state531 = playerInputOverride;
        RotationStepController rotationStepController = new RotationStepController();
        state532 = rotationStepController;
        float[] speedState2 = new float[1];
        speedState = speedState2;
    }

    public record State(
        LocalPlayer owner,
        Object requester,
        float yaw,
        float pitch,
        float targetYaw,
        float targetPitch,
        boolean smooth,
        boolean returning,
        boolean neuro,
        boolean frameDriven,
        float prevYaw,
        float prevPitch,
        float speed,
        int turnTicks,
        int ticks,
        int synced
    ) {
        @Override
        public final String toString() {
            Object instance = this;
            return (String)(buildText96((RotationController.State)instance));
                }

        @Override
        public final int hashCode() {
            Object instance = this;
            return calcNum238((RotationController.State)instance);
                }

        @Override
        public final boolean equals(Object obj) {
            return equalsImpl(this, obj);
        }

        public LocalPlayer owner() {
            return (LocalPlayer)ownerImpl(this);
        }

        public Object requester() {
            return requesterImpl(this);
        }

        public float yaw() {
            return yawImpl(this);
        }

        public float pitch() {
            return pitchImpl(this);
        }

        public float targetYaw() {
            return targetYawImpl(this);
        }

        public float targetPitch() {
            return targetPitchImpl(this);
        }

        public boolean smooth() {
            return smoothImpl(this);
        }

        public boolean returning() {
            return returningImpl(this);
        }

        public boolean neuro() {
            return neuroImpl(this);
        }

        public boolean frameDriven() {
            return frameDrivenImpl(this);
        }

        public float prevYaw() {
            return prevYawImpl(this);
        }

        public float prevPitch() {
            return prevPitchImpl(this);
        }

        public float speed() {
            return speedImpl(this);
        }

        public int turnTicks() {
            return turnTicksImpl(this);
        }

        public int ticks() {
            return ticksImpl(this);
        }

        public int synced() {
            return syncedImpl(this);
        }

        private static String buildText96(RotationController.State state) {
            return RecordSupport.toString(
                state,
                RotationController.State.class,
                "owner;requester;yaw;pitch;targetYaw;targetPitch;smooth;returning;neuro;frameDriven;prevYaw;prevPitch;speed;turnTicks;ticks;synced",
                "1:owner\n1:requester\n1:yaw\n1:pitch\n1:targetYaw\n1:targetPitch\n1:smooth\n1:returning\n1:neuro\n1:frameDriven\n1:prevYaw\n1:prevPitch\n1:speed\n1:turnTicks\n1:ticks\n1:synced"
            );
        }

        private static int calcNum238(RotationController.State state) {
            return RecordSupport.hashCode(
                state,
                RotationController.State.class,
                "owner;requester;yaw;pitch;targetYaw;targetPitch;smooth;returning;neuro;frameDriven;prevYaw;prevPitch;speed;turnTicks;ticks;synced",
                "1:owner\n1:requester\n1:yaw\n1:pitch\n1:targetYaw\n1:targetPitch\n1:smooth\n1:returning\n1:neuro\n1:frameDriven\n1:prevYaw\n1:prevPitch\n1:speed\n1:turnTicks\n1:ticks\n1:synced"
            );
        }

        private static boolean evalCheck516(RotationController.State state, Object obj) {
            return RecordSupport.equals(
                state,
                obj,
                RotationController.State.class,
                "owner;requester;yaw;pitch;targetYaw;targetPitch;smooth;returning;neuro;frameDriven;prevYaw;prevPitch;speed;turnTicks;ticks;synced",
                "1:owner\n1:requester\n1:yaw\n1:pitch\n1:targetYaw\n1:targetPitch\n1:smooth\n1:returning\n1:neuro\n1:frameDriven\n1:prevYaw\n1:prevPitch\n1:speed\n1:turnTicks\n1:ticks\n1:synced"
            );
        }

        public static boolean equalsImpl(Object instance, Object obj) {
            return evalCheck516((RotationController.State)instance, obj);
        }

        public static boolean frameDrivenImpl(Object instance) {
            return ((RotationController.State)instance).frameDriven;
        }

        public static boolean neuroImpl(Object instance) {
            return ((RotationController.State)instance).neuro;
        }

        public static Object ownerImpl(Object instance) {
            return ((RotationController.State)instance).owner;
        }

        public static float pitchImpl(Object instance) {
            return ((RotationController.State)instance).pitch;
        }

        public static float prevPitchImpl(Object instance) {
            return ((RotationController.State)instance).prevPitch;
        }

        public static float prevYawImpl(Object instance) {
            return ((RotationController.State)instance).prevYaw;
        }

        public static Object requesterImpl(Object instance) {
            return ((RotationController.State)instance).requester;
        }

        public static boolean returningImpl(Object instance) {
            return ((RotationController.State)instance).returning;
        }

        public static boolean smoothImpl(Object instance) {
            return ((RotationController.State)instance).smooth;
        }

        public static float speedImpl(Object instance) {
            return ((RotationController.State)instance).speed;
        }

        public static int syncedImpl(Object instance) {
            return ((RotationController.State)instance).synced;
        }

        public static float targetPitchImpl(Object instance) {
            return ((RotationController.State)instance).targetPitch;
        }

        public static float targetYawImpl(Object instance) {
            return ((RotationController.State)instance).targetYaw;
        }

        public static int ticksImpl(Object instance) {
            return ((RotationController.State)instance).ticks;
        }

        public static int turnTicksImpl(Object instance) {
            return ((RotationController.State)instance).turnTicks;
        }

        public static float yawImpl(Object instance) {
            return ((RotationController.State)instance).yaw;
        }
    }
}
