package ru.veylance.client.module.combat.killaura;
import ru.veylance.client.module.combat.BackTrackModule;
import ru.veylance.client.module.ChoiceSetting;

import java.lang.reflect.Method;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.player.ClientInput;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import ru.veylance.mixin.ClientInputAccessor;
import ru.veylance.mixin.LocalPlayerAccessor1;
import ru.veylance.client.util.RecordSupport;
import ru.veylance.client.util.Exceptions;

public final class AuraMovementCorrection {
    private static volatile Object viaInputMode;
    private static volatile boolean viaReflectionUnavailable;
    private Object player;
    private Object savedInput;
    private Object savedKeyPresses;
    private Object savedMoveVector;
    private float savedStrafeImpulse;
    private float savedForwardImpulse;
    private boolean hasSavedImpulses;

    public void correctInput(AttackAuraModule aura, LocalPlayer player, LivingEntity target, float yaw) {
        correctInputImpl(this, aura, player, target, yaw);
    }

    public void correctImpulses(AttackAuraModule aura, LocalPlayer player, LivingEntity target, float yaw) {
        correctImpulsesImpl(this, aura, player, target, yaw);
    }

    public void restore() {
        restoreImpl(this);
    }

    public static float targetYaw(LocalPlayer player, LivingEntity target, float fallbackYaw) {
        return targetYawImpl(player, target, fallbackYaw);
    }

    public static float targetYawImpl(Object obj, Object target, float fallbackYaw) {
        if (target == null) {
            return fallbackYaw;
        }

        Vec3 center = BackTrackModule.resolveAABB((LivingEntity)target).getCenter();
        double x = center.x;
        double x2 = ((LocalPlayer)obj).getX();
        double d = x - x2;
        double z = center.z;
        double z2 = ((LocalPlayer)obj).getZ();
        double d2 = z - z2;
        double d3 = d * d;
        double d4 = d2 * d2;
        double d5 = d3 + d4;
        int i = d5 != 1.0E-8 ? (!Double.isNaN(d5) && !Double.isNaN(1.0E-8) ? Double.compare(d5, 1.0E-8) : 1) : 0;
        return i < 0 ? fallbackYaw : (float)Math.toDegrees(Math.atan2(-d, d2));
    }

    public static void correctImpulsesImpl(Object instance, Object aura, Object obj, Object target, float yaw) {
        if (((AuraMovementCorrection)instance).player != obj || ((AuraMovementCorrection)instance).savedKeyPresses == null) {
            float xxa = ((LocalPlayer)obj).xxa;
            float zza = ((LocalPlayer)obj).zza;
            correctMovementImpl(instance, aura, obj, target, yaw, xxa, zza);
            if (((AuraMovementCorrection)instance).player == obj && ((AuraMovementCorrection)instance).savedKeyPresses != null) {
                ((AuraMovementCorrection)instance).hasSavedImpulses = true;
                ((AuraMovementCorrection)instance).savedStrafeImpulse = xxa;
                ((AuraMovementCorrection)instance).savedForwardImpulse = zza;
                LocalPlayerAccessor1 localPlayerAccessor1 = (LocalPlayerAccessor1)obj;
                Vec2 moveVector = ((ClientInput)((AuraMovementCorrection)instance).savedInput).getMoveVector();
                Vec2 vec2 = localPlayerAccessor1.veylance$modifyInput(moveVector);
                float xxa2 = vec2.x;
                ((LocalPlayer)obj).xxa = xxa2;
                float zza2 = vec2.y;
                ((LocalPlayer)obj).zza = zza2;
            }
        }
    }

    public static void correctInputImpl(Object instance, Object aura, Object obj, Object target, float yaw) {
        Vec2 moveVector = ((LocalPlayer)obj).input.getMoveVector();
        float x = moveVector.x;
        float y = moveVector.y;
        correctMovementImpl(instance, aura, obj, target, yaw, x, y);
    }

    public static void restoreImpl(Object instance) {
        if (((AuraMovementCorrection)instance).player != null
            && ((AuraMovementCorrection)instance).savedInput != null
            && ((AuraMovementCorrection)instance).savedKeyPresses != null) {
            Input keyPresses = ((ClientInput)((AuraMovementCorrection)instance).savedInput).keyPresses;
            Object savedInput = ((AuraMovementCorrection)instance).savedInput;
            boolean flag = ((Input)((AuraMovementCorrection)instance).savedKeyPresses).forward();
            boolean flag2 = ((Input)((AuraMovementCorrection)instance).savedKeyPresses).backward();
            boolean flag3 = ((Input)((AuraMovementCorrection)instance).savedKeyPresses).left();
            boolean flag4 = ((Input)((AuraMovementCorrection)instance).savedKeyPresses).right();
            boolean flag5 = keyPresses.jump();
            boolean flag6 = keyPresses.shift();
            boolean flag7 = keyPresses.sprint();
            Input keyPresses2 = new Input(flag, flag2, flag3, flag4, flag5, flag6, flag7);
            ((ClientInput)savedInput).keyPresses = keyPresses2;
            ClientInputAccessor savedInput2 = (ClientInputAccessor)((AuraMovementCorrection)instance).savedInput;
            Object savedMoveVector = ((AuraMovementCorrection)instance).savedMoveVector;
            savedInput2.veylance$setMoveVector((Vec2)savedMoveVector);
            if (((AuraMovementCorrection)instance).hasSavedImpulses) {
                Object player = ((AuraMovementCorrection)instance).player;
                float xxa = ((AuraMovementCorrection)instance).savedStrafeImpulse;
                ((LocalPlayer)player).xxa = xxa;
                Object player2 = ((AuraMovementCorrection)instance).player;
                float zza = ((AuraMovementCorrection)instance).savedForwardImpulse;
                ((LocalPlayer)player2).zza = zza;
            }
        }

        ((AuraMovementCorrection)instance).player = null;
        ((AuraMovementCorrection)instance).savedInput = null;
        ((AuraMovementCorrection)instance).savedKeyPresses = null;
        ((AuraMovementCorrection)instance).savedMoveVector = null;
        ((AuraMovementCorrection)instance).hasSavedImpulses = false;
    }

    public static void correctMovementImpl(Object instance, Object aura, Object player, Object target, float yaw, float strafe, float forward) {
        float obj = yaw;
        Object obj2 = ((ChoiceSetting)AttackAuraModule.resolveObject635(aura)).getValue();
        String str = (String)obj2;
        if (!"Focus".equals(str)) {
            if (((AuraMovementCorrection)instance).player == player && ((AuraMovementCorrection)instance).savedKeyPresses != null) {
                return;
            }

            float obj3 = strafe * strafe;
            float f = forward * forward;
            float f2 = obj3 + f;
            int i = f2 != 1.0E-8F ? (!Float.isNaN(f2) && !Float.isNaN(1.0E-8F) ? Float.compare(f2, 1.0E-8F) : 1) : 0;
            if (i >= 0) {
                restoreImpl(instance);
                Input keyPresses = ((LocalPlayer)player).input.keyPresses;
                ((AuraMovementCorrection)instance).savedKeyPresses = keyPresses;
                Vec2 moveVector = ((LocalPlayer)player).input.getMoveVector();
                ((AuraMovementCorrection)instance).savedMoveVector = moveVector;
                ClientInput input = ((LocalPlayer)player).input;
                ((AuraMovementCorrection)instance).savedInput = input;
                ((AuraMovementCorrection)instance).player = player;
                if ("Target".equals(str)) {
                    obj = targetYawImpl(player, target, yaw);
                }

                float yRot = ((LocalPlayer)player).getYRot();
                float f3 = Mth.wrapDegrees(obj - yRot);
                float f4 = (float) (Math.PI / 180.0);
                float f5 = f3 * f4;
                float f6 = Mth.sin(f5);
                float f7 = Mth.cos(f5);
                float f8 = strafe * f7;
                float f9 = forward * f6;
                float f10 = f8 - f9;
                float f11 = forward * f7;
                float f12 = strafe * f6;
                float f13 = f11 + f12;
                Object closestDirectionResult = closestDirectionImpl(new Vec2(f10, f13));
                boolean usesLegacyDiagonalInputResult = usesLegacyDiagonalInputImpl();
                Object obj4;
                if (usesLegacyDiagonalInputResult) {
                    obj4 = closestDirectionResult;
                } else {
                    obj4 = ((Vec2)closestDirectionResult).normalized();
                }

                ((ClientInputAccessor)((AuraMovementCorrection)instance).savedInput).veylance$setMoveVector((Vec2)obj4);
                Object savedKeyPresses = ((AuraMovementCorrection)instance).savedKeyPresses;
                ClientInput input2 = ((LocalPlayer)player).input;
                float y = ((Vec2)closestDirectionResult).y;
                int i2 = y != 0.0F ? (!Float.isNaN(y) && !Float.isNaN(0.0F) ? Float.compare(y, 0.0F) : -1) : 0;
                boolean flag = i2 > 0;
                float y2 = ((Vec2)closestDirectionResult).y;
                int i3 = y2 != 0.0F ? (!Float.isNaN(y2) && !Float.isNaN(0.0F) ? Float.compare(y2, 0.0F) : 1) : 0;
                boolean flag2 = i3 < 0;
                float x = ((Vec2)closestDirectionResult).x;
                int i4 = x != 0.0F ? (!Float.isNaN(x) && !Float.isNaN(0.0F) ? Float.compare(x, 0.0F) : -1) : 0;
                boolean flag3 = i4 > 0;
                float x2 = ((Vec2)closestDirectionResult).x;
                int i5 = x2 != 0.0F ? (!Float.isNaN(x2) && !Float.isNaN(0.0F) ? Float.compare(x2, 0.0F) : 1) : 0;
                boolean flag4 = i5 < 0;
                boolean flag5 = ((Input)savedKeyPresses).jump();
                boolean flag6 = ((Input)savedKeyPresses).shift();
                boolean flag7 = ((Input)savedKeyPresses).sprint();
                Input keyPresses2 = new Input(flag, flag2, flag3, flag4, flag5, flag6, flag7);
                input2.keyPresses = keyPresses2;
            }
        }
    }

    public static boolean usesLegacyDiagonalInputImpl() {
        if (!viaReflectionUnavailable && FabricLoader.getInstance().isModLoaded("viafabricplus")) {
            try {
                Object viaInputMode2 = viaInputMode;
                if (viaInputMode2 == null) {
                    Class obj = Class.forName("com.viaversion.viafabricplus.ViaFabricPlus");
                    Class clazz = Class.forName("com.viaversion.viafabricplus.api.ViaFabricPlusAPI");
                    Class clazz2 = Class.forName("com.viaversion.viaversion.api.protocol.version.ProtocolVersion");
                    Class[] clazzArr = new Class[0];
                    Method method = obj.getMethod("api", clazzArr);
                    Class[] clazzArr2 = new Class[0];
                    Method method2 = clazz.getMethod("targetVersion", clazzArr2);
                    Class[] clazzArr3 = new Class[]{clazz2};
                    Method method3 = clazz2.getMethod("olderThanOrEqualTo", clazzArr3);
                    Object obj2 = clazz2.getField("v1_21_4").get(null);
                    viaInputMode2 = new AuraMovementCorrection.ViaInputMode(method, method2, method3, obj2);
                    viaInputMode = viaInputMode2;
                }

                Object apiResult = AuraMovementCorrection.ViaInputMode.apiImpl(viaInputMode2);
                Object[] args = new Object[0];
                Object obj3 = ((Method)apiResult).invoke(null, args);
                if (obj3 == null) {
                    return false;
                }

                Object targetVersionResult = AuraMovementCorrection.ViaInputMode.targetVersionImpl(viaInputMode2);
                Object[] args2 = new Object[0];
                Object obj4 = ((Method)targetVersionResult).invoke(obj3, args2);
                if (obj4 == null) {
                    return false;
                }

                Object olderThanOrEqualToResult = AuraMovementCorrection.ViaInputMode.olderThanOrEqualToImpl(viaInputMode2);
                Object[] args3 = new Object[1];
                Object v1_21_4Result = AuraMovementCorrection.ViaInputMode.v1_21_4Impl(viaInputMode2);
                args3[0] = v1_21_4Result;
                return (Boolean)((Method)olderThanOrEqualToResult).invoke(obj4, args3);
            } catch (Throwable err) {
                if (!(err instanceof LinkageError) && !(err instanceof ReflectiveOperationException)) {
                    if (err instanceof RuntimeException runtimeException) {
                        return false;
                    } else {
                        throw Exceptions.rethrow(err);
                    }
                } else {
                    viaReflectionUnavailable = true;
                    return false;
                }
            }
        } else {
            return false;
        }

    }

    public static Object closestDirectionImpl(Object movement) {
        Object obj = movement;
        Vec2 zero = Vec2.ZERO;
        float f = -Float.MAX_VALUE;

        for (int i = -1; i <= 1; i++) {
            for (int i2 = -1; i2 <= 1; i2++) {
                if (i != 0 || i2 != 0) {
                    float obj2 = i;
                    float f2 = i2;
                    float f3 = new Vec2(obj2, f2).normalized().dot((Vec2)obj);
                    int i3 = f3 != f ? (!Float.isNaN(f3) && !Float.isNaN(f) ? Float.compare(f3, f) : -1) : 0;
                    if (i3 > 0) {
                        f = f3;
                        float f4 = i;
                        float f5 = i2;
                        zero = new Vec2(f4, f5);
                    }
                }
            }
        }

        return zero;
    }

    public record ViaInputMode(Method api, Method targetVersion, Method olderThanOrEqualTo, Object v1_21_4) {
        @Override
        public final String toString() {
            Object instance = this;
            return (String)(buildText68((AuraMovementCorrection.ViaInputMode)instance));
                }

        @Override
        public final int hashCode() {
            Object instance = this;
            return calcNum303((AuraMovementCorrection.ViaInputMode)instance);
                }

        @Override
        public final boolean equals(Object other) {
            return equalsImpl(this, other);
        }

        public Method api() {
            return (Method)apiImpl(this);
        }

        public Method targetVersion() {
            return (Method)targetVersionImpl(this);
        }

        public Method olderThanOrEqualTo() {
            return (Method)olderThanOrEqualToImpl(this);
        }

        public Object v1_21_4() {
            return v1_21_4Impl(this);
        }

        private static String buildText68(AuraMovementCorrection.ViaInputMode viaInputMode2) {
            return RecordSupport.toString(
                viaInputMode2,
                AuraMovementCorrection.ViaInputMode.class,
                "api;targetVersion;olderThanOrEqualTo;v1_21_4",
                "1:api\n1:targetVersion\n1:olderThanOrEqualTo\n1:v1_21_4"
            );
        }

        private static int calcNum303(AuraMovementCorrection.ViaInputMode viaInputMode2) {
            return RecordSupport.hashCode(
                viaInputMode2,
                AuraMovementCorrection.ViaInputMode.class,
                "api;targetVersion;olderThanOrEqualTo;v1_21_4",
                "1:api\n1:targetVersion\n1:olderThanOrEqualTo\n1:v1_21_4"
            );
        }

        private static boolean evalCheck576(AuraMovementCorrection.ViaInputMode viaInputMode2, Object obj) {
            return RecordSupport.equals(
                viaInputMode2,
                obj,
                AuraMovementCorrection.ViaInputMode.class,
                "api;targetVersion;olderThanOrEqualTo;v1_21_4",
                "1:api\n1:targetVersion\n1:olderThanOrEqualTo\n1:v1_21_4"
            );
        }

        public static Object apiImpl(Object instance) {
            return ((AuraMovementCorrection.ViaInputMode)instance).api;
        }

        public static boolean equalsImpl(Object instance, Object other) {
            return evalCheck576((AuraMovementCorrection.ViaInputMode)instance, other);
        }

        public static Object olderThanOrEqualToImpl(Object instance) {
            return ((AuraMovementCorrection.ViaInputMode)instance).olderThanOrEqualTo;
        }

        public static Object targetVersionImpl(Object instance) {
            return ((AuraMovementCorrection.ViaInputMode)instance).targetVersion;
        }

        public static Object v1_21_4Impl(Object instance) {
            return ((AuraMovementCorrection.ViaInputMode)instance).v1_21_4;
        }
    }
}
