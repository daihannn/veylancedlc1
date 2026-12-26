package ru.veylance.client.util;

import net.minecraft.client.player.ClientInput;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.phys.Vec2;
import ru.veylance.mixin.ClientInputAccessor;

public final class PlayerInputOverride {
    private Object rotationPlayer;
    private boolean enabled205;
    private float savedYaw;
    private float savedPitch;
    private float savedPreviousYaw;
    private float savedPreviousPitch;
    private float savedHeadYaw;
    private float savedPreviousHeadYaw;
    private float savedBodyYaw;
    private float savedPreviousBodyYaw;
    private float savedBobYaw;
    private float savedBobPitch;
    private Object movementPlayer;
    private Object savedClientInput;
    private Object savedKeyPresses;
    private Object savedMoveVector;
    private float savedStrafeImpulse;
    private float savedForwardImpulse;
    private boolean hasSavedMovementImpulses;
    private final Runnable resetCallback;

    public PlayerInputOverride() {
        this.resetCallback = resolveRunnable2(this);
        WeakResetCallbacks.register(this.resetCallback);

    }

    public boolean check117(LocalPlayer player) {
        return runStep189(this, player);
    }

    public boolean check118(LocalPlayer player) {
        return runStep359(this, player);
    }

    public float originalYaw(LocalPlayer player) {
        return originalYawImpl(this, player);
    }

    public float originalPitch(LocalPlayer player) {
        return originalPitchImpl(this, player);
    }

    public void update77(LocalPlayer player, float f, float f2, boolean flag) {
        execStep128(this, player, f, f2, flag);
    }

    public void restoreRotation() {
        restoreRotationImpl(this);
    }

    public void update79(LocalPlayer player) {
        execStep852(this, player);
    }

    public void update78(LocalPlayer player) {
        execStep702(this, player);
    }

    public void restoreMovement() {
        restoreMovementImpl(this);
    }

    public void reset() {
        resetImpl(this);
    }

    private static Runnable resolveRunnable2(PlayerInputOverride playerInputOverride) {
        return makeReturn168(playerInputOverride);
    }

    public static void resetImpl(Object instance) {
        restoreRotationImpl(instance);
        restoreMovementImpl(instance);
    }

    public static void execStep128(Object obj, Object obj2, float f, float f2, boolean flag) {
        restoreRotationImpl(obj);
        ((PlayerInputOverride)obj).rotationPlayer = obj2;
        ((PlayerInputOverride)obj).enabled205 = flag;
        float savedYaw = ((LocalPlayer)obj2).getYRot();
        ((PlayerInputOverride)obj).savedYaw = savedYaw;
        float savedPitch = ((LocalPlayer)obj2).getXRot();
        ((PlayerInputOverride)obj).savedPitch = savedPitch;
        float savedPreviousYaw = ((LocalPlayer)obj2).yRotO;
        ((PlayerInputOverride)obj).savedPreviousYaw = savedPreviousYaw;
        float savedPreviousPitch = ((LocalPlayer)obj2).xRotO;
        ((PlayerInputOverride)obj).savedPreviousPitch = savedPreviousPitch;
        float savedHeadYaw = ((LocalPlayer)obj2).yHeadRot;
        ((PlayerInputOverride)obj).savedHeadYaw = savedHeadYaw;
        float savedPreviousHeadYaw = ((LocalPlayer)obj2).yHeadRotO;
        ((PlayerInputOverride)obj).savedPreviousHeadYaw = savedPreviousHeadYaw;
        float savedBodyYaw = ((LocalPlayer)obj2).yBodyRot;
        ((PlayerInputOverride)obj).savedBodyYaw = savedBodyYaw;
        float savedPreviousBodyYaw = ((LocalPlayer)obj2).yBodyRotO;
        ((PlayerInputOverride)obj).savedPreviousBodyYaw = savedPreviousBodyYaw;
        float savedBobYaw = ((LocalPlayer)obj2).yBob;
        ((PlayerInputOverride)obj).savedBobYaw = savedBobYaw;
        float savedBobPitch = ((LocalPlayer)obj2).xBob;
        ((PlayerInputOverride)obj).savedBobPitch = savedBobPitch;
        ((LocalPlayer)obj2).setYRot(f);
        ((LocalPlayer)obj2).setXRot(f2);
    }

    public static float originalPitchImpl(Object instance, Object player) {
        Object rotationPlayer = ((PlayerInputOverride)instance).rotationPlayer;
        float f;
        if (rotationPlayer == player) {
            f = ((PlayerInputOverride)instance).savedPitch;
        } else {
            f = ((LocalPlayer)player).getXRot();
        }

        return f;
    }

    public static float originalYawImpl(Object instance, Object player) {
        Object rotationPlayer = ((PlayerInputOverride)instance).rotationPlayer;
        float f;
        if (rotationPlayer == player) {
            f = ((PlayerInputOverride)instance).savedYaw;
        } else {
            f = ((LocalPlayer)player).getYRot();
        }

        return f;
    }

    public static void execStep702(Object obj, Object obj2) {
        if (runStep359(obj, obj2)) {
            if (((PlayerInputOverride)obj).movementPlayer == obj2 && ((PlayerInputOverride)obj).savedKeyPresses != null) {
                return;
            }

            float savedStrafeImpulse = ((LocalPlayer)obj2).xxa;
            float savedForwardImpulse = ((LocalPlayer)obj2).zza;
            execStep192(obj, obj2, savedStrafeImpulse, savedForwardImpulse);
            if (((PlayerInputOverride)obj).movementPlayer == obj2 && ((PlayerInputOverride)obj).savedKeyPresses != null) {
                ((PlayerInputOverride)obj).savedStrafeImpulse = savedStrafeImpulse;
                ((PlayerInputOverride)obj).savedForwardImpulse = savedForwardImpulse;
                ((PlayerInputOverride)obj).hasSavedMovementImpulses = true;
                float f = savedStrafeImpulse * savedStrafeImpulse;
                float f2 = savedForwardImpulse * savedForwardImpulse;
                float f3 = (float)Math.sqrt(f + f2);
                Vec2 moveVector = ((ClientInput)((PlayerInputOverride)obj).savedClientInput).getMoveVector();
                float xxa = moveVector.x * f3;
                ((LocalPlayer)obj2).xxa = xxa;
                float zza = moveVector.y * f3;
                ((LocalPlayer)obj2).zza = zza;
                return;
            }
        }
    }

    public static boolean runStep189(Object obj, Object obj2) {
        return ((PlayerInputOverride)obj).rotationPlayer == obj2 && !((PlayerInputOverride)obj).enabled205;
    }

    public static boolean runStep359(Object obj, Object obj2) {
        return ((PlayerInputOverride)obj).rotationPlayer == obj2 && ((PlayerInputOverride)obj).enabled205;
    }

    public static void execStep852(Object obj, Object obj2) {
        if (runStep359(obj, obj2)) {
            Vec2 moveVector = ((LocalPlayer)obj2).input.getMoveVector();
            float x = moveVector.x;
            float y = moveVector.y;
            execStep192(obj, obj2, x, y);
        }
    }

    public static void restoreRotationImpl(Object instance) {
        if (((PlayerInputOverride)instance).rotationPlayer != null) {
            Object rotationPlayer = ((PlayerInputOverride)instance).rotationPlayer;
            ((PlayerInputOverride)instance).rotationPlayer = null;
            float savedYaw = ((PlayerInputOverride)instance).savedYaw;
            ((LocalPlayer)rotationPlayer).setYRot(savedYaw);
            float savedPitch = ((PlayerInputOverride)instance).savedPitch;
            ((LocalPlayer)rotationPlayer).setXRot(savedPitch);
            float yRotO = ((PlayerInputOverride)instance).savedPreviousYaw;
            ((LocalPlayer)rotationPlayer).yRotO = yRotO;
            float xRotO = ((PlayerInputOverride)instance).savedPreviousPitch;
            ((LocalPlayer)rotationPlayer).xRotO = xRotO;
            float yHeadRot = ((PlayerInputOverride)instance).savedHeadYaw;
            ((LocalPlayer)rotationPlayer).yHeadRot = yHeadRot;
            float yHeadRotO = ((PlayerInputOverride)instance).savedPreviousHeadYaw;
            ((LocalPlayer)rotationPlayer).yHeadRotO = yHeadRotO;
            float yBodyRot = ((PlayerInputOverride)instance).savedBodyYaw;
            ((LocalPlayer)rotationPlayer).yBodyRot = yBodyRot;
            float yBodyRotO = ((PlayerInputOverride)instance).savedPreviousBodyYaw;
            ((LocalPlayer)rotationPlayer).yBodyRotO = yBodyRotO;
            if (((PlayerInputOverride)instance).enabled205) {
                float yBobO = ((PlayerInputOverride)instance).savedBobYaw;
                ((LocalPlayer)rotationPlayer).yBobO = yBobO;
                float xBobO = ((PlayerInputOverride)instance).savedBobPitch;
                ((LocalPlayer)rotationPlayer).xBobO = xBobO;
                float savedBobYaw = ((PlayerInputOverride)instance).savedBobYaw;
                float savedYaw2 = ((PlayerInputOverride)instance).savedYaw;
                float savedBobYaw2 = ((PlayerInputOverride)instance).savedBobYaw;
                float f = (savedYaw2 - savedBobYaw2) * 0.5F;
                float yBob = savedBobYaw + f;
                ((LocalPlayer)rotationPlayer).yBob = yBob;
                float savedBobPitch = ((PlayerInputOverride)instance).savedBobPitch;
                float savedPitch2 = ((PlayerInputOverride)instance).savedPitch;
                float savedBobPitch2 = ((PlayerInputOverride)instance).savedBobPitch;
                float f2 = (savedPitch2 - savedBobPitch2) * 0.5F;
                float xBob = savedBobPitch + f2;
                ((LocalPlayer)rotationPlayer).xBob = xBob;
            }

            ((PlayerInputOverride)instance).enabled205 = false;
        }
    }

    public static void restoreMovementImpl(Object instance) {
        if (((PlayerInputOverride)instance).movementPlayer != null
            && ((PlayerInputOverride)instance).savedClientInput != null
            && ((PlayerInputOverride)instance).savedKeyPresses != null) {
            Input keyPresses = ((ClientInput)((PlayerInputOverride)instance).savedClientInput).keyPresses;
            Object savedClientInput = ((PlayerInputOverride)instance).savedClientInput;
            boolean flag = ((Input)((PlayerInputOverride)instance).savedKeyPresses).forward();
            boolean flag2 = ((Input)((PlayerInputOverride)instance).savedKeyPresses).backward();
            boolean flag3 = ((Input)((PlayerInputOverride)instance).savedKeyPresses).left();
            boolean flag4 = ((Input)((PlayerInputOverride)instance).savedKeyPresses).right();
            boolean flag5 = keyPresses.jump();
            boolean flag6 = keyPresses.shift();
            boolean flag7 = keyPresses.sprint();
            Input keyPresses2 = new Input(flag, flag2, flag3, flag4, flag5, flag6, flag7);
            ((ClientInput)savedClientInput).keyPresses = keyPresses2;
            ClientInputAccessor savedClientInput2 = (ClientInputAccessor)((PlayerInputOverride)instance).savedClientInput;
            Object savedMoveVector = ((PlayerInputOverride)instance).savedMoveVector;
            savedClientInput2.veylance$setMoveVector((Vec2)savedMoveVector);
            if (((PlayerInputOverride)instance).hasSavedMovementImpulses) {
                Object movementPlayer = ((PlayerInputOverride)instance).movementPlayer;
                float xxa = ((PlayerInputOverride)instance).savedStrafeImpulse;
                ((LocalPlayer)movementPlayer).xxa = xxa;
                Object movementPlayer2 = ((PlayerInputOverride)instance).movementPlayer;
                float zza = ((PlayerInputOverride)instance).savedForwardImpulse;
                ((LocalPlayer)movementPlayer2).zza = zza;
            }
        }

        ((PlayerInputOverride)instance).movementPlayer = null;
        ((PlayerInputOverride)instance).savedClientInput = null;
        ((PlayerInputOverride)instance).savedKeyPresses = null;
        ((PlayerInputOverride)instance).savedMoveVector = null;
        ((PlayerInputOverride)instance).hasSavedMovementImpulses = false;
    }

    public static void execStep192(Object obj, Object obj2, float f, float f2) {
        if (((PlayerInputOverride)obj).movementPlayer != obj2 || ((PlayerInputOverride)obj).savedKeyPresses == null) {
            float obj3 = f * f;
            float f3 = f2 * f2;
            float f4 = obj3 + f3;
            int i = f4 != 1.0E-8F ? (!Float.isNaN(f4) && !Float.isNaN(1.0E-8F) ? Float.compare(f4, 1.0E-8F) : 1) : 0;
            if (i >= 0) {
                restoreMovementImpl(obj);
                ((PlayerInputOverride)obj).movementPlayer = obj2;
                ClientInput savedClientInput = ((LocalPlayer)obj2).input;
                ((PlayerInputOverride)obj).savedClientInput = savedClientInput;
                Input savedKeyPresses = ((ClientInput)((PlayerInputOverride)obj).savedClientInput).keyPresses;
                ((PlayerInputOverride)obj).savedKeyPresses = savedKeyPresses;
                Vec2 savedMoveVector = ((ClientInput)((PlayerInputOverride)obj).savedClientInput).getMoveVector();
                ((PlayerInputOverride)obj).savedMoveVector = savedMoveVector;
                float savedYaw = ((PlayerInputOverride)obj).savedYaw;
                float yRot = ((LocalPlayer)obj2).getYRot();
                float f5 = Mth.wrapDegrees(savedYaw - yRot);
                float f6 = (float) (Math.PI / 180.0);
                float f7 = f5 * f6;
                float f8 = Mth.sin(f7);
                float f9 = Mth.cos(f7);
                float f10 = f * f9;
                float f11 = f2 * f8;
                float f12 = f10 - f11;
                float f13 = f2 * f9;
                float f14 = f * f8;
                float f15 = f13 + f14;
                Vec2 zero = Vec2.ZERO;
                float f16 = -Float.MAX_VALUE;

                for (int i2 = -1; i2 <= 1; i2++) {
                    for (int i3 = -1; i3 <= 1; i3++) {
                        if (i2 != 0 || i3 != 0) {
                            float obj4 = i2;
                            float f17 = i3;
                            Vec2 vec2 = new Vec2(obj4, f17).normalized();
                            float f18 = vec2.x * f12;
                            float f19 = vec2.y * f15;
                            float f20 = f18 + f19;
                            int i4 = f20 != f16 ? (!Float.isNaN(f20) && !Float.isNaN(f16) ? Float.compare(f20, f16) : -1) : 0;
                            if (i4 > 0) {
                                f16 = f20;
                                zero = vec2;
                            }
                        }
                    }
                }

                ((ClientInputAccessor)((PlayerInputOverride)obj).savedClientInput).veylance$setMoveVector(zero);
                Object savedClientInput2 = ((PlayerInputOverride)obj).savedClientInput;
                float y = zero.y;
                int i5 = y != 1.0E-4F ? (!Float.isNaN(y) && !Float.isNaN(1.0E-4F) ? Float.compare(y, 1.0E-4F) : -1) : 0;
                boolean flag = i5 > 0;
                float y2 = zero.y;
                float f21 = -1.0E-4F;
                int i6 = y2 != f21 ? (!Float.isNaN(y2) && !Float.isNaN(f21) ? Float.compare(y2, f21) : 1) : 0;
                boolean flag2 = i6 < 0;
                float x = zero.x;
                int i7 = x != 1.0E-4F ? (!Float.isNaN(x) && !Float.isNaN(1.0E-4F) ? Float.compare(x, 1.0E-4F) : -1) : 0;
                boolean flag3 = i7 > 0;
                float x2 = zero.x;
                float f22 = -1.0E-4F;
                int i8 = x2 != f22 ? (!Float.isNaN(x2) && !Float.isNaN(f22) ? Float.compare(x2, f22) : 1) : 0;
                boolean flag4 = i8 < 0;
                boolean flag5 = ((Input)((PlayerInputOverride)obj).savedKeyPresses).jump();
                boolean flag6 = ((Input)((PlayerInputOverride)obj).savedKeyPresses).shift();
                boolean flag7 = ((Input)((PlayerInputOverride)obj).savedKeyPresses).sprint();
                Input keyPresses = new Input(flag, flag2, flag3, flag4, flag5, flag6, flag7);
                ((ClientInput)savedClientInput2).keyPresses = keyPresses;
            }
        }
    }

    public static Runnable makeReturn168(PlayerInputOverride playerInputOverride) {
        return () -> { playerInputOverride.reset(); };
    }

}
