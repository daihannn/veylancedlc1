package ru.veylance.client.module.combat.killaura;
import ru.veylance.client.module.combat.BackTrackModule;

import java.util.Iterator;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;

public final class CustomAuraRotation {
    private final ThreadLocalRandom random;
    private int targetId;
    private Object target;
    private Object profile;
    private int pointSet;
    private Object aimPoint;
    private int count541;
    private double coord109;
    private double coord110;
    private float curveTime;
    private boolean enabled192;
    private boolean enabled193;
    private boolean paused;
    private float curveScale;
    private float ratio1078;
    private float ratio1079;
    private float ratio1080;
    private float ratio1081;
    private int delayTicks;
    private int targetTicks;
    private int count542;
    private int count543;
    private int count544;
    private long pointSelectedAtMillis;
    private boolean overshooting;
    private int count545;
    private CustomAuraRotation.Special special;
    private int specialTicks;
    private int specialDuration;
    private float specialDirection;
    private int jitterTicks;
    private float jitterYaw;
    private float jitterPitch;
    private float targetJitterYaw;
    private float targetJitterPitch;
    private float accelerationSpeed;
    private long ticks;

    public CustomAuraRotation() {
        this.random = ThreadLocalRandom.current();
        this.targetId = -1;
        this.pointSet = 0;
        this.curveScale = Float.intBitsToFloat(1065353216);
        this.special = CustomAuraRotation.Special.NONE;

    }

    public void reset() {
        resetImpl(this);
    }

    public boolean attackAllowed() {
        return attackAllowedImpl(this);
    }

    public void onAttack() {
        onAttackImpl(this);
    }

    public void apply(AuraRotationController controller, LocalPlayer player, Vec3 eyePosition, LivingEntity target, float playerYaw, float playerPitch) {
        applyImpl(this, controller, player, eyePosition, target, playerYaw, playerPitch);
    }

    public static void applyImpl(Object instance, Object controller, Object player, Object eyePosition, Object obj, float playerYaw, float playerPitch) {
        float obj2 = playerYaw;
        float f = playerPitch;
        long ticks = ((CustomAuraRotation)instance).ticks + 1L;
        ((CustomAuraRotation)instance).ticks = ticks;
        Object activeResult = CustomRotationProfiles.activeImpl(CustomRotationProfiles.INSTANCE);
        float rotationYawResult = AuraRotationController.rotationYawImpl(controller);
        float rotationPitchResult = AuraRotationController.rotationPitchImpl(controller);
        Object profile = ((CustomAuraRotation)instance).profile;
        if (activeResult != profile) {
            ((CustomAuraRotation)instance).profile = activeResult;
            ((CustomAuraRotation)instance).targetId = -1;
        }

        boolean paused = evalCheck244(instance, player);
        ((CustomAuraRotation)instance).paused = paused;
        if (((CustomAuraRotation)instance).paused) {
            AuraRotationController.setRotationAnglesImpl(controller, rotationYawResult, rotationPitchResult);
        } else {
            int id = ((LivingEntity)obj).getId();
            int targetId = ((CustomAuraRotation)instance).targetId;
            boolean flag = id != targetId;
            int pointSet = calcNum30(player, obj);
            if (flag) {
                boolean obj3;
                if (((CustomAuraRotation)instance).target != null && ((LivingEntity)((CustomAuraRotation)instance).target).isDeadOrDying()) {
                    obj3 = true;
                } else {
                    obj3 = false;
                }

                boolean obj5;
                label442: {
                    int id2 = ((LivingEntity)obj).getId();
                    ((CustomAuraRotation)instance).targetId = id2;
                    ((CustomAuraRotation)instance).target = obj;
                    ((CustomAuraRotation)instance).targetTicks = 0;
                    ((CustomAuraRotation)instance).count542 = 0;
                    ((CustomAuraRotation)instance).pointSet = pointSet;
                    CustomAuraRotation.Special none = CustomAuraRotation.Special.NONE;
                    ((CustomAuraRotation)instance).special = none;
                    ((CustomAuraRotation)instance).overshooting = false;
                    execStep496(instance, eyePosition, obj, rotationYawResult, rotationPitchResult);
                    float f2 = CustomRotationProfile.getImpl(((CustomAuraRotation)instance).profile, "keepClose");
                    int i = f2 != 0.0F ? (!Float.isNaN(f2) && !Float.isNaN(0.0F) ? Float.compare(f2, 0.0F) : -1) : 0;
                    if (i > 0) {
                        Object obj4 = resolveObject220(instance, eyePosition, obj, false);
                        float f3 = calcScalar58(eyePosition, obj4, rotationYawResult, rotationPitchResult);
                        int i2 = f3 != f2 ? (!Float.isNaN(f3) && !Float.isNaN(f2) ? Float.compare(f3, f2) : 1) : 0;
                        if (i2 <= 0) {
                            obj5 = true;
                            break label442;
                        }
                    }

                    obj5 = false;
                }

                int delayTicks;
                if (obj5) {
                    delayTicks = 0;
                } else {
                    float obj6 = CustomRotationProfile.getImpl(((CustomAuraRotation)instance).profile, "reaction");
                    float f4 = ((CustomAuraRotation)instance).random.nextFloat();
                    float f5 = CustomRotationProfile.getImpl(((CustomAuraRotation)instance).profile, "reactionRandom");
                    float f6 = f4 * f5;
                    float f7 = obj6 + f6;
                    float f8;
                    if (obj3) {
                        f8 = CustomRotationProfile.getImpl(((CustomAuraRotation)instance).profile, "killPause");
                    } else {
                        f8 = 0.0F;
                    }

                    delayTicks = Math.round(f7 + f8);
                }

                ((CustomAuraRotation)instance).delayTicks = delayTicks;
                if (CustomRotationProfile.enabledImpl(((CustomAuraRotation)instance).profile, "resetOnSwitch")
                    || Float.isNaN(((CustomAuraRotation)instance).curveTime)) {
                    ((CustomAuraRotation)instance).enabled192 = false;
                    ((CustomAuraRotation)instance).enabled193 = false;
                    float curveTime = Float.intBitsToFloat(2143289344);
                    ((CustomAuraRotation)instance).curveTime = curveTime;
                }
            }

            int targetTicks = ((CustomAuraRotation)instance).targetTicks + 1;
            ((CustomAuraRotation)instance).targetTicks = targetTicks;
            int pointSet2 = ((CustomAuraRotation)instance).pointSet;
            if (pointSet != pointSet2) {
                ((CustomAuraRotation)instance).pointSet = pointSet;
                Object profile2 = ((CustomAuraRotation)instance).profile;
                int pointSet3 = ((CustomAuraRotation)instance).pointSet;
                Object effectivePointsResult = CustomRotationProfile.effectivePointsImpl(profile2, pointSet3);
                Object aimPoint = ((CustomAuraRotation)instance).aimPoint;
                if (!((List)effectivePointsResult).contains(aimPoint)) {
                    execStep496(instance, eyePosition, obj, rotationYawResult, rotationPitchResult);
                    float curveTime2 = Float.intBitsToFloat(2143289344);
                    ((CustomAuraRotation)instance).curveTime = curveTime2;
                }
            }

            if (((CustomAuraRotation)instance).delayTicks > 0) {
                int delayTicks2 = ((CustomAuraRotation)instance).delayTicks - 1;
                ((CustomAuraRotation)instance).delayTicks = delayTicks2;
                AuraRotationController.setRotationAnglesImpl(controller, rotationYawResult, rotationPitchResult);
            } else {
                float obj7 = CustomRotationProfile.getImpl(((CustomAuraRotation)instance).profile, "switchMs");
                int i3 = obj7 != 0.0F ? (!Float.isNaN(obj7) && !Float.isNaN(0.0F) ? Float.compare(obj7, 0.0F) : -1) : 0;
                if (i3 > 0 && !((CustomAuraRotation)instance).enabled192) {
                    long obj8 = System.currentTimeMillis();
                    long pointSelectedAtMillis = ((CustomAuraRotation)instance).pointSelectedAtMillis;
                    float f9 = (float)(obj8 - pointSelectedAtMillis);
                    int i4 = f9 != obj7 ? (!Float.isNaN(f9) && !Float.isNaN(obj7) ? Float.compare(f9, obj7) : -1) : 0;
                    if (i4 >= 0) {
                        execStep496(instance, eyePosition, obj, rotationYawResult, rotationPitchResult);
                        float curveTime3 = Float.intBitsToFloat(2143289344);
                        ((CustomAuraRotation)instance).curveTime = curveTime3;
                    }
                }

                if (((CustomAuraRotation)instance).enabled192 && ((CustomAuraRotation)instance).enabled193) {
                    float curveTime4 = ((CustomAuraRotation)instance).curveTime;
                    int i5 = curveTime4 != 12.0F ? (!Float.isNaN(curveTime4) && !Float.isNaN(12.0F) ? Float.compare(curveTime4, 12.0F) : -1) : 0;
                    if (i5 >= 0) {
                        ((CustomAuraRotation)instance).enabled193 = false;
                        execStep496(instance, eyePosition, obj, rotationYawResult, rotationPitchResult);
                        float curveTime5 = Float.intBitsToFloat(2143289344);
                        ((CustomAuraRotation)instance).curveTime = curveTime5;
                    }
                }

                int obj9 = Math.round(CustomRotationProfile.getImpl(((CustomAuraRotation)instance).profile, "respread"));
                if (obj9 > 0) {
                    int obj10 = ((CustomAuraRotation)instance).count544 + 1;
                    ((CustomAuraRotation)instance).count544 = obj10;
                    if (obj10 >= obj9) {
                        ((CustomAuraRotation)instance).count544 = 0;
                        execStep116(instance);
                    }
                }

                Vec3 obj11 = ((Vec3)resolveObject220(instance, eyePosition, obj, true)).subtract((Vec3)eyePosition);
                double x = obj11.x;
                double x2 = obj11.x;
                double d = x * x2;
                double z = obj11.z;
                double z2 = obj11.z;
                double d2 = z * z2;
                double d3 = Math.sqrt(d + d2);
                int i6 = d3 != 1.0E-6 ? (!Double.isNaN(d3) && !Double.isNaN(1.0E-6) ? Double.compare(d3, 1.0E-6) : 1) : 0;
                if (i6 < 0) {
                    double obj12 = Math.abs(obj11.y);
                    int i7 = obj12 != 1.0E-6 ? (!Double.isNaN(obj12) && !Double.isNaN(1.0E-6) ? Double.compare(obj12, 1.0E-6) : 1) : 0;
                    if (i7 < 0) {
                        return;
                    }
                }

                double z3 = obj11.z;
                double x3 = obj11.x;
                float f10 = (float)Math.toDegrees(Math.atan2(z3, x3)) - 90.0F;
                float f11 = (float)(-Math.toDegrees(Math.atan2(obj11.y, d3)));
                float f12 = Mth.wrapDegrees(f10 - rotationYawResult);
                float f13 = f11 - rotationPitchResult;
                float f14 = rotationYawResult + f12;
                float f15 = f12 * f12;
                float f16 = f13 * f13;
                float f17 = (float)Math.sqrt(f15 + f16);
                if (Float.isNaN(((CustomAuraRotation)instance).curveTime)) {
                    float obj13 = CustomRotationProfile.getImpl(((CustomAuraRotation)instance).profile, "fov") / 2.0F;
                    int i8 = f17 != obj13 ? (!Float.isNaN(f17) && !Float.isNaN(obj13) ? Float.compare(f17, obj13) : -1) : 0;
                    if (i8 > 0) {
                        AuraRotationController.setRotationAnglesImpl(controller, rotationYawResult, rotationPitchResult);
                        return;
                    }

                    execStep188(instance, f12, f13, f17);
                }

                if (!((CustomAuraRotation)instance).enabled192) {
                    Object profile3 = ((CustomAuraRotation)instance).profile;
                    float curveTime6 = ((CustomAuraRotation)instance).curveTime;
                    float hitT = ((CustomRotationProfile)((CustomAuraRotation)instance).profile).hitT;
                    float f18 = Math.min(curveTime6, hitT);
                    float CustomRotationProfileValue = CustomRotationProfile.valueImpl(profile3, f18);
                    float curveScale = ((CustomAuraRotation)instance).curveScale;
                    float f19 = CustomRotationProfileValue * curveScale;
                    float f20 = ((CustomAuraRotation)instance).ratio1078 * f19;
                    float f21 = CustomRotationProfile.getImpl(((CustomAuraRotation)instance).profile, "yawFactor");
                    float f22 = f20 * f21 / 100.0F;
                    obj2 = f14 - f22;
                    float f23 = ((CustomAuraRotation)instance).ratio1079 * f19;
                    float f24 = CustomRotationProfile.getImpl(((CustomAuraRotation)instance).profile, "pitchFactor");
                    float f25 = f23 * f24 / 100.0F;
                    f = f11 - f25;
                    float curveTime7 = ((CustomAuraRotation)instance).curveTime;
                    float hitT2 = ((CustomRotationProfile)((CustomAuraRotation)instance).profile).hitT;
                    int i9 = curveTime7 != hitT2 ? (!Float.isNaN(curveTime7) && !Float.isNaN(hitT2) ? Float.compare(curveTime7, hitT2) : -1) : 0;
                    if (i9 >= 0) {
                        int obj14 = ((CustomAuraRotation)instance).count542 + 1;
                        ((CustomAuraRotation)instance).count542 = obj14;
                        if (((CustomAuraRotation)instance).count542 == 1 && CustomRotationProfile.enabledImpl(((CustomAuraRotation)instance).profile, "overshoot")) {
                            float obj15 = ((CustomAuraRotation)instance).random.nextFloat() * 100.0F;
                            float f26 = CustomRotationProfile.getImpl(((CustomAuraRotation)instance).profile, "overshootChance");
                            int i10 = obj15 != f26 ? (!Float.isNaN(obj15) && !Float.isNaN(f26) ? Float.compare(obj15, f26) : 1) : 0;
                            if (i10 < 0) {
                                ((CustomAuraRotation)instance).overshooting = true;
                                ((CustomAuraRotation)instance).count545 = 0;
                            }
                        }

                        float obj16 = CustomRotationProfile.getImpl(((CustomAuraRotation)instance).profile, "hitWindow");
                        int i11 = obj16 != 0.0F ? (!Float.isNaN(obj16) && !Float.isNaN(0.0F) ? Float.compare(obj16, 0.0F) : -1) : 0;
                        if (i11 > 0) {
                            float obj17 = ((CustomAuraRotation)instance).count542;
                            int i12 = obj17 != obj16 ? (!Float.isNaN(obj17) && !Float.isNaN(obj16) ? Float.compare(obj17, obj16) : -1) : 0;
                            if (i12 > 0) {
                                execStep496(instance, eyePosition, obj, rotationYawResult, rotationPitchResult);
                                float curveTime8 = Float.intBitsToFloat(2143289344);
                                ((CustomAuraRotation)instance).curveTime = curveTime8;
                            }
                        }
                    }

                    if (((CustomAuraRotation)instance).overshooting) {
                        float obj18 = calcScalar132(instance);
                        float f27 = ((CustomAuraRotation)instance).ratio1078 * obj18;
                        obj2 -= f27;
                        float f28 = ((CustomAuraRotation)instance).ratio1079 * obj18;
                        f -= f28;
                    }

                    if (!Float.isNaN(((CustomAuraRotation)instance).curveTime)) {
                        float curveTime9 = ((CustomAuraRotation)instance).curveTime;
                        float hitT3 = ((CustomRotationProfile)((CustomAuraRotation)instance).profile).hitT;
                        int i13 = curveTime9 != hitT3 ? (!Float.isNaN(curveTime9) && !Float.isNaN(hitT3) ? Float.compare(curveTime9, hitT3) : 1) : 0;
                        if (i13 < 0) {
                            float hitT4 = ((CustomRotationProfile)((CustomAuraRotation)instance).profile).hitT;
                            float curveTime10 = ((CustomAuraRotation)instance).curveTime;
                            float f29 = calcScalar72(instance, eyePosition, obj);
                            float f30 = curveTime10 + f29;
                            float curveTime11 = Math.min(hitT4, f30);
                            ((CustomAuraRotation)instance).curveTime = curveTime11;
                        }
                    }
                } else {
                    int obj19 = ((CustomAuraRotation)instance).count543;
                    float f31;
                    if (obj19 > 0) {
                        int obj20 = ((CustomAuraRotation)instance).count543 - 1;
                        ((CustomAuraRotation)instance).count543 = obj20;
                        f31 = 0.0F;
                    } else {
                        int choiceResult = CustomRotationProfile.choiceImpl(((CustomAuraRotation)instance).profile, "afterHit");

                        f31 = switch (choiceResult) {
                            case 1 -> 0.0F;
                            case 2 -> {
                                float obj21 = CustomRotationProfile.getImpl(((CustomAuraRotation)instance).profile, "awayFixed");
                                float curveTime12 = ((CustomAuraRotation)instance).curveTime;
                                float hitT5 = ((CustomRotationProfile)((CustomAuraRotation)instance).profile).hitT;
                                float f32 = curveTime12 - hitT5;
                                float hitT6 = ((CustomRotationProfile)((CustomAuraRotation)instance).profile).hitT;
                                float f33 = 12.0F - hitT6;
                                float f34 = Math.max(1.0F, f33);
                                float f35 = calcScalar127(f32 / f34);
                                yield obj21 * f35;
                            }
                            default -> {
                                Object profile4 = ((CustomAuraRotation)instance).profile;
                                float curveTime13 = ((CustomAuraRotation)instance).curveTime;
                                float CustomRotationProfileValue2 = CustomRotationProfile.valueImpl(profile4, curveTime13);
                                float f36 = CustomRotationProfile.getImpl(((CustomAuraRotation)instance).profile, "awayScale");
                                yield CustomRotationProfileValue2 * f36 / 100.0F;
                            }
                        };
                        float curveTime14 = ((CustomAuraRotation)instance).curveTime;
                        int i14 = curveTime14 != 12.0F ? (!Float.isNaN(curveTime14) && !Float.isNaN(12.0F) ? Float.compare(curveTime14, 12.0F) : 1) : 0;
                        if (i14 < 0) {
                            float curveTime15 = ((CustomAuraRotation)instance).curveTime;
                            float f37 = calcScalar72(instance, eyePosition, obj);
                            float f38 = curveTime15 + f37;
                            float curveTime16 = Math.min(12.0F, f38);
                            ((CustomAuraRotation)instance).curveTime = curveTime16;
                        }
                    }

                    label351: {
                        if (CustomRotationProfile.choiceImpl(((CustomAuraRotation)instance).profile, "afterHit") == 3 && ((CustomAuraRotation)instance).count543 == 0
                            )
                         {
                            float curveTime17 = ((CustomAuraRotation)instance).curveTime;
                            int i15 = curveTime17 != 12.0F ? (!Float.isNaN(curveTime17) && !Float.isNaN(12.0F) ? Float.compare(curveTime17, 12.0F) : 1) : 0;
                            if (i15 < 0) {
                                break label351;
                            }
                        }

                        float obj22 = ((CustomAuraRotation)instance).ratio1080 * f31;
                        obj2 = f14 + obj22;
                        float f39 = ((CustomAuraRotation)instance).ratio1081 * f31;
                        f = f11 + f39;
                    }

                    float curveTime18 = ((CustomAuraRotation)instance).curveTime;
                    int i16 = curveTime18 != 12.0F ? (!Float.isNaN(curveTime18) && !Float.isNaN(12.0F) ? Float.compare(curveTime18, 12.0F) : -1) : 0;
                    if (i16 >= 0 && CustomRotationProfile.enabledImpl(((CustomAuraRotation)instance).profile, "restartAfterHit")) {
                        ((CustomAuraRotation)instance).enabled192 = false;
                        float curveTime19 = Float.intBitsToFloat(2143289344);
                        ((CustomAuraRotation)instance).curveTime = curveTime19;
                    }
                }

                float obj23 = Mth.wrapDegrees(obj2 - rotationYawResult);
                float f40 = f - rotationPitchResult;
                CustomAuraRotation.Special special = ((CustomAuraRotation)instance).special;
                CustomAuraRotation.Special none2 = CustomAuraRotation.Special.NONE;
                if (special == none2) {
                    boolean overshooting = ((CustomAuraRotation)instance).overshooting;
                    label268:
                    if (!overshooting) {
                        if (!((CustomAuraRotation)instance).enabled192) {
                            float curveTime20 = ((CustomAuraRotation)instance).curveTime;
                            float hitT7 = ((CustomRotationProfile)((CustomAuraRotation)instance).profile).hitT;
                            int i17 = curveTime20 != hitT7 ? (!Float.isNaN(curveTime20) && !Float.isNaN(hitT7) ? Float.compare(curveTime20, hitT7) : -1) : 0;
                            if (i17 < 0) {
                                break label268;
                            }
                        }

                        float obj24 = obj23 * obj23;
                        float f41 = f40 * f40;
                        double d4 = Math.sqrt(obj24 + f41);
                        double d5 = CustomRotationProfile.getImpl(((CustomAuraRotation)instance).profile, "lostError");
                        int i18 = d4 != d5 ? (!Double.isNaN(d4) && !Double.isNaN(d5) ? Double.compare(d4, d5) : -1) : 0;
                        if (i18 > 0 && CustomRotationProfile.choiceImpl(((CustomAuraRotation)instance).profile, "afterHit") != 3) {
                            execStep188(instance, f12, f13, f17);
                            obj2 = rotationYawResult;
                            f = rotationPitchResult;
                        }
                    }
                }

                CustomAuraRotation.Special special2 = ((CustomAuraRotation)instance).special;
                CustomAuraRotation.Special none3 = CustomAuraRotation.Special.NONE;
                if (special2 != none3) {
                    float obj25 = ((CustomAuraRotation)instance).specialTicks + 1;
                    float specialDuration = ((CustomAuraRotation)instance).specialDuration;
                    float f42 = obj25 / specialDuration;
                    float f43 = Math.min(1.0F, f42);
                    int i19 = ((CustomAuraRotation)instance).special.ordinal();
                    switch (i19) {
                        case 1:
                            float obj26 = ((CustomAuraRotation)instance).specialDirection * 360.0F;
                            float f44 = calcScalar130(f43);
                            float f45 = obj26 * f44;
                            obj2 = f14 + f45;
                            break;
                        case 2:
                            float obj27 = calcScalar127(f43);
                            float f46 = CustomRotationProfile.getImpl(((CustomAuraRotation)instance).profile, "lookDownPitch");
                            f = Mth.lerp(obj27, f11, f46);
                            break;
                        case 3:
                            float specialDirection = ((CustomAuraRotation)instance).specialDirection;
                            float f47 = CustomRotationProfile.getImpl(((CustomAuraRotation)instance).profile, "lookAsideAngle");
                            float f48 = specialDirection * f47;
                            float f49 = calcScalar127(f43);
                            float f50 = f48 * f49;
                            obj2 = f14 + f50;
                    }

                    int specialTicks = ((CustomAuraRotation)instance).specialTicks + 1;
                    ((CustomAuraRotation)instance).specialTicks = specialTicks;
                    int specialDuration2 = ((CustomAuraRotation)instance).specialDuration;
                    if (specialTicks >= specialDuration2) {
                        CustomAuraRotation.Special none4 = CustomAuraRotation.Special.NONE;
                        ((CustomAuraRotation)instance).special = none4;
                    }
                }

                boolean obj28;
                label263: {
                    if (!((CustomAuraRotation)instance).enabled192) {
                        float curveTime21 = ((CustomAuraRotation)instance).curveTime;
                        float hitT8 = ((CustomRotationProfile)((CustomAuraRotation)instance).profile).hitT;
                        int i20 = curveTime21 != hitT8 ? (!Float.isNaN(curveTime21) && !Float.isNaN(hitT8) ? Float.compare(curveTime21, hitT8) : -1) : 0;
                        if (i20 >= 0) {
                            obj28 = true;
                            break label263;
                        }
                    }

                    obj28 = false;
                }

                Object obj29 = resolveObject516(instance, obj28);
                float f51 = ((float[])obj29)[0];
                float f52 = obj2 + f51;
                float f53 = ((float[])obj29)[1];
                float f54 = f + f53;
                CustomAuraRotation.Special special3 = ((CustomAuraRotation)instance).special;
                CustomAuraRotation.Special spin = CustomAuraRotation.Special.SPIN;
                boolean flag2 = special3 == spin;
                execStep149(instance, controller, rotationYawResult, rotationPitchResult, f52, f54, flag2);
            }
        }
    }

    public static boolean attackAllowedImpl(Object instance) {
        if (((CustomAuraRotation)instance).profile == null) {
            return true;
        }

        if (((CustomAuraRotation)instance).paused) {
            return false;
        }

        if (((CustomAuraRotation)instance).delayTicks > 0) {
            return false;
        }

        CustomAuraRotation.Special special = ((CustomAuraRotation)instance).special;
        CustomAuraRotation.Special none = CustomAuraRotation.Special.NONE;
        if (special != none) {
            return false;
        }

        if (((CustomAuraRotation)instance).overshooting) {
            return false;
        }

        float targetTicks = ((CustomAuraRotation)instance).targetTicks;
        float f = CustomRotationProfile.getImpl(((CustomAuraRotation)instance).profile, "firstHitDelay");
        int i = targetTicks != f ? (!Float.isNaN(targetTicks) && !Float.isNaN(f) ? Float.compare(targetTicks, f) : 1) : 0;
        if (i < 0) {
            return false;
        }

        if (CustomRotationProfile.enabledImpl(((CustomAuraRotation)instance).profile, "waitCurve") && !((CustomAuraRotation)instance).enabled192) {
            if (Float.isNaN(((CustomAuraRotation)instance).curveTime)) {
                return false;
            }

            float curveTime = ((CustomAuraRotation)instance).curveTime;
            float hitT = ((CustomRotationProfile)((CustomAuraRotation)instance).profile).hitT;
            int i2 = curveTime != hitT ? (!Float.isNaN(curveTime) && !Float.isNaN(hitT) ? Float.compare(curveTime, hitT) : 1) : 0;
            if (i2 < 0) {
                return false;
            }
        }

        float obj = CustomRotationProfile.getImpl(((CustomAuraRotation)instance).profile, "hitWindow");
        int i3 = obj != 0.0F ? (!Float.isNaN(obj) && !Float.isNaN(0.0F) ? Float.compare(obj, 0.0F) : 1) : 0;
        if (i3 <= 0) {
            return true;
        }

        if (((CustomAuraRotation)instance).enabled192) {
            return true;
        }

        float obj2 = ((CustomAuraRotation)instance).count542;
        int i4 = obj2 != obj ? (!Float.isNaN(obj2) && !Float.isNaN(obj) ? Float.compare(obj2, obj) : 1) : 0;
        return i4 <= 0;
    }

    public static void onAttackImpl(Object instance) {
        if (((CustomAuraRotation)instance).profile != null && ((CustomAuraRotation)instance).aimPoint != null) {
            ((CustomAuraRotation)instance).enabled192 = true;
            ((CustomAuraRotation)instance).overshooting = false;
            float hitT = ((CustomRotationProfile)((CustomAuraRotation)instance).profile).hitT;
            ((CustomAuraRotation)instance).curveTime = hitT;
            int i = Math.round(CustomRotationProfile.getImpl(((CustomAuraRotation)instance).profile, "afterHitDelay"));
            ((CustomAuraRotation)instance).count543 = i;
            int choiceResult = CustomRotationProfile.choiceImpl(((CustomAuraRotation)instance).profile, "awaySide");
            float f = (float)Math.toRadians(CustomRotationProfile.getImpl(((CustomAuraRotation)instance).profile, "awayTilt"));
            float f2 = (float)((CustomAuraRotation)instance).random.nextGaussian();
            float f3 = f * f2;
            switch (choiceResult) {
                case 1:
                    float obj = -1.0F;
                    ((CustomAuraRotation)instance).ratio1080 = obj;
                    ((CustomAuraRotation)instance).ratio1081 = 0.0F;
                    break;
                case 2:
                    ((CustomAuraRotation)instance).ratio1080 = 1.0F;
                    ((CustomAuraRotation)instance).ratio1081 = 0.0F;
                    break;
                case 3:
                    ((CustomAuraRotation)instance).ratio1080 = 0.0F;
                    float f4 = -1.0F;
                    ((CustomAuraRotation)instance).ratio1081 = f4;
                    break;
                case 4:
                    ((CustomAuraRotation)instance).ratio1080 = 0.0F;
                    ((CustomAuraRotation)instance).ratio1081 = 1.0F;
                    break;
                default:
                    boolean obj2 = ((CustomAuraRotation)instance).random.nextBoolean();
                    float f5;
                    if (obj2) {
                        f5 = 1.0F;
                    } else {
                        f5 = -1.0F;
                    }

                    float obj3 = (float)Math.cos(f3);
                    float f6 = f5 * obj3;
                    ((CustomAuraRotation)instance).ratio1080 = f6;
                    float f7 = (float)Math.sin(f3);
                    ((CustomAuraRotation)instance).ratio1081 = f7;
            }

            int choiceResult2 = CustomRotationProfile.choiceImpl(((CustomAuraRotation)instance).profile, "newPoint");
            boolean flag;
            if (choiceResult2 == 1 || choiceResult2 == 0 && !((CustomRotationProfile.AimPoint)((CustomAuraRotation)instance).aimPoint).holdAfterHit) {
                flag = true;
            } else {
                flag = false;
            }

            ((CustomAuraRotation)instance).enabled193 = flag;
            if (CustomRotationProfile.enabledImpl(((CustomAuraRotation)instance).profile, "spin")) {
                float obj4 = ((CustomAuraRotation)instance).random.nextFloat() * 100.0F;
                float f8 = CustomRotationProfile.getImpl(((CustomAuraRotation)instance).profile, "spinChance");
                int i2 = obj4 != f8 ? (!Float.isNaN(obj4) && !Float.isNaN(f8) ? Float.compare(obj4, f8) : 1) : 0;
                if (i2 < 0) {
                    CustomAuraRotation.Special spin = CustomAuraRotation.Special.SPIN;
                    int i3 = Math.round(CustomRotationProfile.getImpl(((CustomAuraRotation)instance).profile, "spinTicks"));
                    execStep800(instance, spin, i3);
                    return;
                }
            }

            if (CustomRotationProfile.enabledImpl(((CustomAuraRotation)instance).profile, "lookDown")) {
                float obj5 = ((CustomAuraRotation)instance).random.nextFloat() * 100.0F;
                float f9 = CustomRotationProfile.getImpl(((CustomAuraRotation)instance).profile, "lookDownChance");
                int i4 = obj5 != f9 ? (!Float.isNaN(obj5) && !Float.isNaN(f9) ? Float.compare(obj5, f9) : 1) : 0;
                if (i4 < 0) {
                    CustomAuraRotation.Special down = CustomAuraRotation.Special.DOWN;
                    int i5 = Math.round(CustomRotationProfile.getImpl(((CustomAuraRotation)instance).profile, "lookDownTicks"));
                    execStep800(instance, down, i5);
                    return;
                }
            }

            if (CustomRotationProfile.enabledImpl(((CustomAuraRotation)instance).profile, "lookAside")) {
                float obj6 = ((CustomAuraRotation)instance).random.nextFloat() * 100.0F;
                float f10 = CustomRotationProfile.getImpl(((CustomAuraRotation)instance).profile, "lookAsideChance");
                int i6 = obj6 != f10 ? (!Float.isNaN(obj6) && !Float.isNaN(f10) ? Float.compare(obj6, f10) : 1) : 0;
                if (i6 < 0) {
                    CustomAuraRotation.Special aside = CustomAuraRotation.Special.ASIDE;
                    int i7 = Math.round(CustomRotationProfile.getImpl(((CustomAuraRotation)instance).profile, "lookAsideTicks"));
                    execStep800(instance, aside, i7);
                }
            }
        }
    }

    public static void resetImpl(Object instance) {
        ((CustomAuraRotation)instance).targetId = -1;
        ((CustomAuraRotation)instance).target = null;
        ((CustomAuraRotation)instance).aimPoint = null;
        ((CustomAuraRotation)instance).enabled192 = false;
        ((CustomAuraRotation)instance).enabled193 = false;
        ((CustomAuraRotation)instance).overshooting = false;
        CustomAuraRotation.Special none = CustomAuraRotation.Special.NONE;
        ((CustomAuraRotation)instance).special = none;
        ((CustomAuraRotation)instance).curveTime = 0.0F;
        ((CustomAuraRotation)instance).accelerationSpeed = 0.0F;
    }

    public static void execStep116(Object obj) {
        if (((CustomAuraRotation)obj).aimPoint == null) {
            ((CustomAuraRotation)obj).coord110 = 0.0;
            ((CustomAuraRotation)obj).coord109 = 0.0;
        } else {
            double obj2 = Math.sqrt(((CustomAuraRotation)obj).random.nextDouble());
            double spread = ((CustomRotationProfile.AimPoint)((CustomAuraRotation)obj).aimPoint).spread;
            double d = obj2 * spread;
            double d2 = CustomRotationProfile.getImpl(((CustomAuraRotation)obj).profile, "spreadScale") / 100.0;
            double d3 = d * d2;
            double d4 = ((CustomAuraRotation)obj).random.nextDouble();
            double pi = Math.PI;
            double d5 = d4 * pi * 2.0;
            double d6 = Math.cos(d5) * d3;
            ((CustomAuraRotation)obj).coord109 = d6;
            double d7 = Math.sin(d5) * d3;
            ((CustomAuraRotation)obj).coord110 = d7;
        }
    }

    public static void execStep149(Object obj, Object obj2, float f, float f2, float f3, float f4, boolean flag) {
        boolean obj3 = flag;
        float f5;
        if (obj3) {
            f5 = f3 - f;
        } else {
            f5 = Mth.wrapDegrees(f3 - f);
        }

        float obj4;
        label161: {
            obj4 = f4 - f2;
            float f6 = f5 * f5;
            float f7 = obj4 * obj4;
            float f8 = (float)Math.sqrt(f6 + f7);
            float f9 = CustomRotationProfile.getImpl(((CustomAuraRotation)obj).profile, "snapClose");
            float f10 = CustomRotationProfile.getImpl(((CustomAuraRotation)obj).profile, "deadzone");
            int i = f9 != 0.0F ? (!Float.isNaN(f9) && !Float.isNaN(0.0F) ? Float.compare(f9, 0.0F) : -1) : 0;
            if (i > 0) {
                int obj5 = f8 != f9 ? (!Float.isNaN(f8) && !Float.isNaN(f9) ? Float.compare(f8, f9) : 1) : 0;
                if (obj5 <= 0) {
                    break label161;
                }
            }

            int obj6 = f10 != 0.0F ? (!Float.isNaN(f10) && !Float.isNaN(0.0F) ? Float.compare(f10, 0.0F) : -1) : 0;
            if (obj6 > 0) {
                int obj7 = f8 != f10 ? (!Float.isNaN(f8) && !Float.isNaN(f10) ? Float.compare(f8, f10) : 1) : 0;
                if (obj7 < 0) {
                    f5 = 0.0F;
                    obj4 = 0.0F;
                }
            }
        }

        float obj8 = CustomRotationProfile.getImpl(((CustomAuraRotation)obj).profile, "maxYaw");
        float f11 = CustomRotationProfile.getImpl(((CustomAuraRotation)obj).profile, "maxPitch");
        if (!obj3) {
            int obj9 = obj8 != 0.0F ? (!Float.isNaN(obj8) && !Float.isNaN(0.0F) ? Float.compare(obj8, 0.0F) : -1) : 0;
            if (obj9 > 0) {
                float obj10 = -obj8;
                f5 = Mth.clamp(f5, obj10, obj8);
            }
        }

        int obj11 = f11 != 0.0F ? (!Float.isNaN(f11) && !Float.isNaN(0.0F) ? Float.compare(f11, 0.0F) : -1) : 0;
        if (obj11 > 0) {
            float obj12 = -f11;
            obj4 = Mth.clamp(obj4, obj12, f11);
        }

        float obj13 = CustomRotationProfile.getImpl(((CustomAuraRotation)obj).profile, "accel");
        float f12 = f5 * f5;
        float f13 = obj4 * obj4;
        float accelerationSpeed = (float)Math.sqrt(f12 + f13);
        int i2 = obj13 != 0.0F ? (!Float.isNaN(obj13) && !Float.isNaN(0.0F) ? Float.compare(obj13, 0.0F) : -1) : 0;
        if (i2 > 0) {
            float obj14 = ((CustomAuraRotation)obj).accelerationSpeed + obj13;
            int i3 = accelerationSpeed != obj14
                ? (!Float.isNaN(accelerationSpeed) && !Float.isNaN(obj14) ? Float.compare(accelerationSpeed, obj14) : -1)
                : 0;
            if (i3 > 0) {
                int obj15 = accelerationSpeed != 1.0E-4F
                    ? (!Float.isNaN(accelerationSpeed) && !Float.isNaN(1.0E-4F) ? Float.compare(accelerationSpeed, 1.0E-4F) : -1)
                    : 0;
                if (obj15 > 0) {
                    float obj16 = (((CustomAuraRotation)obj).accelerationSpeed + obj13) / accelerationSpeed;
                    f5 *= obj16;
                    obj4 *= obj16;
                    accelerationSpeed = ((CustomAuraRotation)obj).accelerationSpeed + obj13;
                }
            }
        }

        ((CustomAuraRotation)obj).accelerationSpeed = accelerationSpeed;
        if (CustomRotationProfile.enabledImpl(((CustomAuraRotation)obj).profile, "gcd")) {
            f5 = MouseRotationQuantizer.quantizeDelta(f5);
            obj4 = MouseRotationQuantizer.quantizeDelta(obj4);
        }

        float obj17 = f2 + obj4;
        float f14 = CustomRotationProfile.getImpl(((CustomAuraRotation)obj).profile, "pitchUp");
        float f15 = CustomRotationProfile.getImpl(((CustomAuraRotation)obj).profile, "pitchDown");
        float f16 = Mth.clamp(obj17, f14, f15);
        float f17 = f + f5;
        AuraRotationController.setRotationAnglesImpl(obj2, f17, f16);
    }

    public static int calcNum30(Object obj, Object obj2) {
        double x = ((LocalPlayer)obj).getX();
        double x2 = ((LivingEntity)obj2).getX();
        double d = x - x2;
        double z = ((LocalPlayer)obj).getZ();
        double z2 = ((LivingEntity)obj2).getZ();
        float f = (float)Math.toDegrees(Math.atan2(z - z2, d)) - 90.0F;
        float yBodyRot = ((LivingEntity)obj2).yBodyRot;
        float f2 = Math.abs(Mth.wrapDegrees(f - yBodyRot));
        int i = f2 != 45.0F ? (!Float.isNaN(f2) && !Float.isNaN(45.0F) ? Float.compare(f2, 45.0F) : 1) : 0;
        byte b;
        if (i <= 0) {
            b = 0;
        } else {
            int obj3 = f2 != 135.0F ? (!Float.isNaN(f2) && !Float.isNaN(135.0F) ? Float.compare(f2, 135.0F) : -1) : 0;
            if (obj3 >= 0) {
                b = 2;
            } else {
                b = 1;
            }
        }

        return b;
    }

    public static void execStep188(Object obj, float f, float f2, float f3) {
        ((CustomAuraRotation)obj).enabled192 = false;
        ((CustomAuraRotation)obj).overshooting = false;
        ((CustomAuraRotation)obj).count542 = 0;
        ((CustomAuraRotation)obj).curveTime = 0.0F;
        float CustomRotationProfileValue = CustomRotationProfile.valueImpl(((CustomAuraRotation)obj).profile, 0.0F);
        float f4 = Math.abs(CustomRotationProfileValue);
        int i = f4 != 0.5F ? (!Float.isNaN(f4) && !Float.isNaN(0.5F) ? Float.compare(f4, 0.5F) : 1) : 0;
        float curveScale;
        if (i < 0) {
            curveScale = 1.0F;
        } else {
            curveScale = f3 / CustomRotationProfileValue;
        }

        ((CustomAuraRotation)obj).curveScale = curveScale;
        int i2 = f3 != 0.001F ? (!Float.isNaN(f3) && !Float.isNaN(0.001F) ? Float.compare(f3, 0.001F) : 1) : 0;
        if (i2 < 0) {
            ((CustomAuraRotation)obj).ratio1078 = 1.0F;
            ((CustomAuraRotation)obj).ratio1079 = 0.0F;
        } else {
            float obj2 = f / f3;
            ((CustomAuraRotation)obj).ratio1078 = obj2;
            float f5 = f2 / f3;
            ((CustomAuraRotation)obj).ratio1079 = f5;
        }
    }

    public static Object resolveObject220(Object obj, Object obj2, Object obj3, boolean flag) {
        boolean obj4 = flag;
        AABB box = BackTrackModule.resolveAABB((LivingEntity)obj3);
        if (CustomRotationProfile.enabledImpl(((CustomAuraRotation)obj).profile, "predict") && !BackTrackModule.isValid4((LivingEntity)obj3)) {
            double obj5 = CustomRotationProfile.getImpl(((CustomAuraRotation)obj).profile, "predictTicks");
            if (CustomRotationProfile.enabledImpl(((CustomAuraRotation)obj).profile, "pingPredict")) {
                ClientPacketListener connection = Minecraft.getInstance().getConnection();
                PlayerInfo playerInfo;
                if (connection == null) {
                    playerInfo = null;
                } else {
                    ClientPacketListener connection2 = Minecraft.getInstance().getConnection();
                    UUID uuid = Minecraft.getInstance().player.getUUID();
                    playerInfo = connection2.getPlayerInfo(uuid);
                }

                if (playerInfo != null) {
                    double obj6 = playerInfo.getLatency() / 50.0;
                    double d = Math.min(10.0, obj6);
                    obj5 += d;
                }
            }

            Vec3 obj7 = ((LivingEntity)obj3).position();
            double xo = ((LivingEntity)obj3).xo;
            double yo = ((LivingEntity)obj3).yo;
            double zo = ((LivingEntity)obj3).zo;
            Vec3 vec = obj7.subtract(xo, yo, zo).scale(obj5);
            box = box.move(vec);
        }

        Vec3 center = box.getCenter();
        double x = center.x;
        double x2 = ((Vec3)obj2).x;
        double d2 = x - x2;
        double z = center.z;
        double z2 = ((Vec3)obj2).z;
        double d3 = z - z2;
        double d4 = d2 * d2;
        double d5 = d3 * d3;
        double d6 = Math.sqrt(d4 + d5);
        int i = d6 != 1.0E-6 ? (!Double.isNaN(d6) && !Double.isNaN(1.0E-6) ? Double.compare(d6, 1.0E-6) : 1) : 0;
        double d7;
        if (i < 0) {
            d7 = 1.0;
        } else {
            d7 = -d3 / d6;
        }

        int obj8 = d6 != 1.0E-6 ? (!Double.isNaN(d6) && !Double.isNaN(1.0E-6) ? Double.compare(d6, 1.0E-6) : 1) : 0;
        double d8;
        if (obj8 < 0) {
            d8 = 0.0;
        } else {
            d8 = d2 / d6;
        }

        double xsize = box.getXsize();
        double zsize = box.getZsize();
        double d9 = Math.min(xsize, zsize);
        double d10 = CustomRotationProfile.getImpl(((CustomAuraRotation)obj).profile, "margin");
        Object aimPoint = ((CustomAuraRotation)obj).aimPoint;
        float f;
        if (aimPoint == null) {
            f = 0.0F;
        } else {
            f = ((CustomRotationProfile.AimPoint)((CustomAuraRotation)obj).aimPoint).u;
        }

        Object aimPoint2 = ((CustomAuraRotation)obj).aimPoint;
        float f2;
        if (aimPoint2 == null) {
            f2 = 0.6F;
        } else {
            f2 = ((CustomRotationProfile.AimPoint)((CustomAuraRotation)obj).aimPoint).v;
        }

        float obj9 = CustomRotationProfile.getImpl(((CustomAuraRotation)obj).profile, "sideBias");
        double d11 = (f + obj9) * d9;
        double d12 = -d9 / 2.0 + d10;
        double d13 = d9 / 2.0 - d10;
        double d14 = Mth.clamp(d11, d12, d13);
        double d15;
        if (obj4) {
            d15 = ((CustomAuraRotation)obj).coord109;
        } else {
            d15 = 0.0;
        }

        double obj10 = d14 + d15;
        double minY = box.minY;
        float f3 = CustomRotationProfile.getImpl(((CustomAuraRotation)obj).profile, "headBias");
        double d16 = Mth.clamp(f2 + f3, 0.0F, 1.0F);
        double ysize = box.getYsize();
        double d17 = d16 * ysize;
        double d18 = minY + d17;
        double d19;
        if (obj4) {
            d19 = ((CustomAuraRotation)obj).coord110;
        } else {
            d19 = 0.0;
        }

        double obj11 = d18 + d19;
        double x3 = center.x;
        double d20 = d7 * obj10;
        double d21 = x3 + d20;
        double d22 = box.minY + d10;
        double d23 = box.maxY - d10;
        double d24 = Mth.clamp(obj11, d22, d23);
        double z3 = center.z;
        double d25 = d8 * obj10;
        double d26 = z3 + d25;
        return new Vec3(d21, d24, d26);
    }

    public static float calcScalar58(Object obj, Object obj2, float f, float f2) {
        Vec3 obj3 = ((Vec3)obj2).subtract((Vec3)obj);
        double x = obj3.x;
        double x2 = obj3.x;
        double d = x * x2;
        double z = obj3.z;
        double z2 = obj3.z;
        double d2 = z * z2;
        double d3 = Math.sqrt(d + d2);
        double z3 = obj3.z;
        double x3 = obj3.x;
        float f3 = (float)Math.toDegrees(Math.atan2(z3, x3)) - 90.0F;
        float f4 = (float)(-Math.toDegrees(Math.atan2(obj3.y, d3)));
        float f5 = Mth.wrapDegrees(f3 - f);
        float f6 = f4 - f2;
        float f7 = f5 * f5;
        float f8 = f6 * f6;
        return (float)Math.sqrt(f7 + f8);
    }

    public static void execStep496(Object obj, Object obj2, Object obj3, float f, float f2) {
        Object obj4 = obj;
        Object obj5 = obj2;
        Object obj6 = obj3;
        float f3 = f;
        float f4 = f2;
        Object profile = ((CustomAuraRotation)obj).profile;
        Object obj7;
        if (profile == null) {
            obj7 = List.of();
        } else {
            Object profile2 = ((CustomAuraRotation)obj).profile;
            int pointSet = ((CustomAuraRotation)obj).pointSet;
            obj7 = CustomRotationProfile.effectivePointsImpl(profile2, pointSet);
        }

        long pointSelectedAtMillis = System.currentTimeMillis();
        ((CustomAuraRotation)obj).pointSelectedAtMillis = pointSelectedAtMillis;
        if (((List)obj7).isEmpty()) {
            ((CustomAuraRotation)obj).aimPoint = null;
        } else {
            CustomRotationProfile.AimPoint aimPoint;
            label100: {
                int choiceResult = CustomRotationProfile.choiceImpl(((CustomAuraRotation)obj).profile, "pick");
                float f6;
                Iterator it2;
                switch (choiceResult) {
                    case 1:
                        int obj8 = ((CustomAuraRotation)obj).count541 + 1;
                        int i = ((List)obj7).size();
                        int i2 = obj8 % i;
                        ((CustomAuraRotation)obj).count541 = i2;
                        int i3 = ((CustomAuraRotation)obj).count541;
                        Object obj9 = ((List)obj7).get(i3);
                        aimPoint = (CustomRotationProfile.AimPoint)obj9;
                        break label100;
                    case 2:
                        Object first = ((List)obj7).getFirst();
                        aimPoint = (CustomRotationProfile.AimPoint)first;
                        float maxValue = Float.MAX_VALUE;
                        Iterator it = ((List)obj7).iterator();

                        while (true) {
                            if (!it.hasNext()) {
                                break label100;
                            }

                            Object obj10 = it.next();
                            CustomRotationProfile.AimPoint aimPoint2 = (CustomRotationProfile.AimPoint)obj10;
                            ((CustomAuraRotation)obj4).aimPoint = aimPoint2;
                            Object obj11 = resolveObject220(obj4, obj5, obj6, false);
                            float f5 = calcScalar58(obj5, obj11, f3, f4);
                            int i4 = f5 != maxValue ? (!Float.isNaN(f5) && !Float.isNaN(maxValue) ? Float.compare(f5, maxValue) : 1) : 0;
                            if (i4 < 0) {
                                maxValue = f5;
                                aimPoint = aimPoint2;
                            }
                        }
                    case 3:
                        ThreadLocalRandom random = ((CustomAuraRotation)obj).random;
                        int i5 = ((List)obj7).size();
                        int i6 = random.nextInt(i5);
                        Object obj12 = ((List)obj7).get(i6);
                        aimPoint = (CustomRotationProfile.AimPoint)obj12;
                        break label100;
                    default:
                        f6 = 0.0F;
                        it2 = ((List)obj7).iterator();
                }

                while (it2.hasNext()) {
                    Object obj13 = it2.next();
                    float weight2 = ((CustomRotationProfile.AimPoint)obj13).weight;
                    f6 += weight2;
                }

                float obj14 = ((CustomAuraRotation)obj).random.nextFloat() * f6;
                Object last = ((List)obj7).getLast();
                aimPoint = (CustomRotationProfile.AimPoint)last;

                for (Object obj15 : (List)obj7) {
                    CustomRotationProfile.AimPoint obj16 = (CustomRotationProfile.AimPoint)obj15;
                    float weight = obj16.weight;
                    obj14 -= weight;
                    int i7 = obj14 != 0.0F ? (!Float.isNaN(obj14) && !Float.isNaN(0.0F) ? Float.compare(obj14, 0.0F) : 1) : 0;
                    if (i7 <= 0) {
                        aimPoint = obj16;
                        break;
                    }
                }
            }

            ((CustomAuraRotation)obj4).aimPoint = aimPoint;
            if (CustomRotationProfile.enabledImpl(((CustomAuraRotation)obj4).profile, "onlyVisible") && !evalCheck280(obj4, obj5, obj6)) {
                for (Object obj17 : (List)obj7) {
                    CustomRotationProfile.AimPoint aimPoint3 = (CustomRotationProfile.AimPoint)obj17;
                    ((CustomAuraRotation)obj4).aimPoint = aimPoint3;
                    if (evalCheck280(obj4, obj5, obj6)) {
                        return;
                    }
                }

                ((CustomAuraRotation)obj4).aimPoint = aimPoint;
            }

            execStep116(obj4);
        }
    }

    public static float calcScalar72(Object obj, Object obj2, Object obj3) {
        float obj4 = CustomRotationProfile.getImpl(((CustomAuraRotation)obj).profile, "timeScale") / 100.0F;
        float f = CustomRotationProfile.getImpl(((CustomAuraRotation)obj).profile, "timeRandom") / 100.0F;
        int i = f != 0.0F ? (!Float.isNaN(f) && !Float.isNaN(0.0F) ? Float.compare(f, 0.0F) : -1) : 0;
        if (i > 0) {
            float obj5 = (((CustomAuraRotation)obj).random.nextFloat() * 2.0F - 1.0F) * f;
            float f2 = 1.0F + obj5;
            obj4 *= f2;
        }

        if (CustomRotationProfile.enabledImpl(((CustomAuraRotation)obj).profile, "distanceSlow")) {
            Vec3 center = BackTrackModule.resolveAABB((LivingEntity)obj3).getCenter();
            double d = ((Vec3)obj2).distanceTo(center);
            int i2 = d != 3.0 ? (!Double.isNaN(d) && !Double.isNaN(3.0) ? Double.compare(d, 3.0) : -1) : 0;
            if (i2 > 0) {
                double obj6 = 3.0 / d;
                float f3 = (float)Math.max(0.35, obj6);
                obj4 *= f3;
            }
        }

        return Math.max(0.05F, obj4);
    }

    public static boolean evalCheck244(Object obj, Object obj2) {
        Minecraft minecraft = Minecraft.getInstance();
        if (CustomRotationProfile.enabledImpl(((CustomAuraRotation)obj).profile, "onlyLmb") && !minecraft.options.keyAttack.isDown()) {
            return true;
        }

        if (CustomRotationProfile.enabledImpl(((CustomAuraRotation)obj).profile, "onlyWeapon")) {
            ItemStack mainHandItem = ((LocalPlayer)obj2).getMainHandItem();
            DataComponentType weapon = DataComponents.WEAPON;
            if (!mainHandItem.has(weapon)) {
                DataComponentType piercingWeapon = DataComponents.PIERCING_WEAPON;
                if (!mainHandItem.has(piercingWeapon)) {
                    DataComponentType kineticWeapon = DataComponents.KINETIC_WEAPON;
                    if (!mainHandItem.has(kineticWeapon)) {
                        return true;
                    }
                }
            }
        }

        if (CustomRotationProfile.enabledImpl(((CustomAuraRotation)obj).profile, "pauseEating") && ((LocalPlayer)obj2).isUsingItem()) {
            return true;
        } else if (CustomRotationProfile.enabledImpl(((CustomAuraRotation)obj).profile, "pauseScreen") && minecraft.gui.screen() != null) {
            return true;
        } else {
            return CustomRotationProfile.enabledImpl(((CustomAuraRotation)obj).profile, "pauseWater") && ((LocalPlayer)obj2).isInWater()
                ? true
                : CustomRotationProfile.enabledImpl(((CustomAuraRotation)obj).profile, "pauseElytra") && ((LocalPlayer)obj2).isFallFlying();
        }
    }

    public static Object resolveObject516(Object obj, boolean flag) {
        boolean obj2 = flag;
        float f = 0.0F;
        float f2 = 0.0F;
        boolean enabledResult = CustomRotationProfile.enabledImpl(((CustomAuraRotation)obj).profile, "jitter");
        if (enabledResult
            && (!CustomRotationProfile.enabledImpl(((CustomAuraRotation)obj).profile, "jitterOnTarget") || obj2 || ((CustomAuraRotation)obj).enabled192)) {
            int obj3 = Math.round(CustomRotationProfile.getImpl(((CustomAuraRotation)obj).profile, "jitterTicks"));
            int i = Math.max(1, obj3);
            float f3 = CustomRotationProfile.getImpl(((CustomAuraRotation)obj).profile, "jitterYaw");
            float f4 = CustomRotationProfile.getImpl(((CustomAuraRotation)obj).profile, "jitterPitch");
            boolean flag2 = ((CustomAuraRotation)obj).enabled192;
            float f5;
            if (flag2) {
                f5 = CustomRotationProfile.getImpl(((CustomAuraRotation)obj).profile, "jitterHit") / 100.0F;
            } else {
                f5 = 1.0F;
            }

            int choiceResult = CustomRotationProfile.choiceImpl(((CustomAuraRotation)obj).profile, "jitterShape");
            if (choiceResult == 0) {
                double ticks = ((CustomAuraRotation)obj).ticks;
                double pi = Math.PI;
                double d = ticks * pi * 2.0;
                double d2 = i * 4.0;
                double d3 = d / d2;
                float f6 = (float)Math.sin(d3);
                float targetJitterYaw = f3 * f6;
                ((CustomAuraRotation)obj).targetJitterYaw = targetJitterYaw;
                float f7 = (float)Math.sin(d3 * 1.37 + 1.1);
                float targetJitterPitch = f4 * f7;
                ((CustomAuraRotation)obj).targetJitterPitch = targetJitterPitch;
            } else {
                int jitterTicks = ((CustomAuraRotation)obj).jitterTicks + 1;
                ((CustomAuraRotation)obj).jitterTicks = jitterTicks;
                if (jitterTicks >= i) {
                    ((CustomAuraRotation)obj).jitterTicks = 0;
                    float f8 = (float)((CustomAuraRotation)obj).random.nextGaussian();
                    float targetJitterYaw2 = f3 * f8 * 0.6F;
                    ((CustomAuraRotation)obj).targetJitterYaw = targetJitterYaw2;
                    float f9 = (float)((CustomAuraRotation)obj).random.nextGaussian();
                    float targetJitterPitch2 = f4 * f9 * 0.6F;
                    ((CustomAuraRotation)obj).targetJitterPitch = targetJitterPitch2;
                }
            }

            float obj4;
            if (choiceResult == 2) {
                obj4 = 1.0F;
            } else {
                float obj5 = CustomRotationProfile.getImpl(((CustomAuraRotation)obj).profile, "jitterSmooth") / 100.0F * 0.85F;
                obj4 = 1.0F - obj5;
            }

            float jitterYaw = ((CustomAuraRotation)obj).jitterYaw;
            float targetJitterYaw3 = ((CustomAuraRotation)obj).targetJitterYaw;
            float jitterYaw2 = Mth.lerp(obj4, jitterYaw, targetJitterYaw3);
            ((CustomAuraRotation)obj).jitterYaw = jitterYaw2;
            float jitterPitch = ((CustomAuraRotation)obj).jitterPitch;
            float targetJitterPitch3 = ((CustomAuraRotation)obj).targetJitterPitch;
            float jitterPitch2 = Mth.lerp(obj4, jitterPitch, targetJitterPitch3);
            ((CustomAuraRotation)obj).jitterPitch = jitterPitch2;
            float f10 = ((CustomAuraRotation)obj).jitterYaw * f5;
            f += f10;
            float f11 = ((CustomAuraRotation)obj).jitterPitch * f5;
            f2 += f11;
        } else {
            ((CustomAuraRotation)obj).jitterPitch = 0.0F;
            ((CustomAuraRotation)obj).jitterYaw = 0.0F;
        }

        if (CustomRotationProfile.enabledImpl(((CustomAuraRotation)obj).profile, "tremor")) {
            float obj6 = CustomRotationProfile.getImpl(((CustomAuraRotation)obj).profile, "tremorAmount");
            float f12 = (float)((CustomAuraRotation)obj).random.nextGaussian();
            float f13 = obj6 * f12 * 0.5F;
            f += f13;
            float f14 = (float)((CustomAuraRotation)obj).random.nextGaussian();
            float f15 = obj6 * f14 * 0.5F;
            f2 += f15;
        }

        if (CustomRotationProfile.enabledImpl(((CustomAuraRotation)obj).profile, "drift")) {
            float obj7 = CustomRotationProfile.getImpl(((CustomAuraRotation)obj).profile, "driftAmount");
            double d4 = ((CustomAuraRotation)obj).ticks * 0.05;
            double d5 = CustomRotationProfile.getImpl(((CustomAuraRotation)obj).profile, "driftSpeed");
            double d6 = d4 * d5 / 20.0;
            float f16 = (float)Math.sin(d6);
            float f17 = obj7 * f16;
            f += f17;
            float f18 = obj7 * 0.6F;
            float f19 = (float)Math.cos(d6 * 0.73);
            float f20 = f18 * f19;
            f2 += f20;
        }

        return new float[]{f, f2};
    }

    public static void execStep800(Object obj, Object obj2, int i) {
        ((CustomAuraRotation)obj).special = (CustomAuraRotation.Special)obj2;
        ((CustomAuraRotation)obj).specialTicks = 0;
        int specialDuration = Math.max(2, i);
        ((CustomAuraRotation)obj).specialDuration = specialDuration;
        CustomAuraRotation.Special spin = CustomAuraRotation.Special.SPIN;
        int i2;
        if (obj2 == spin) {
            i2 = CustomRotationProfile.choiceImpl(((CustomAuraRotation)obj).profile, "spinDir");
        } else {
            i2 = 0;
        }

        float specialDirection;
        if (i2 == 1) {
            specialDirection = -1.0F;
        } else if (i2 == 2) {
            specialDirection = 1.0F;
        } else if (((CustomAuraRotation)obj).random.nextBoolean()) {
            specialDirection = 1.0F;
        } else {
            specialDirection = -1.0F;
        }

        ((CustomAuraRotation)obj).specialDirection = specialDirection;
    }

    public static float calcScalar127(float f) {
        double pi = Math.PI;
        double d = Mth.clamp(f, 0.0F, 1.0F);
        return (float)Math.sin(pi * d);
    }

    public static float calcScalar130(float f) {
        float obj = Mth.clamp(f, 0.0F, 1.0F);
        float f2 = obj * obj;
        float f3 = 2.0F * obj;
        float f4 = 3.0F - f3;
        return f2 * f4;
    }

    public static float calcScalar132(Object obj) {
        float obj2 = CustomRotationProfile.getImpl(((CustomAuraRotation)obj).profile, "overshootAmount");
        int i = Math.round(CustomRotationProfile.getImpl(((CustomAuraRotation)obj).profile, "overshootTicks"));
        int i2 = Math.max(1, i);
        int i3 = ((CustomAuraRotation)obj).count545;
        int i4 = i3 + 1;
        ((CustomAuraRotation)obj).count545 = i4;
        float f;
        if (i3 < 2) {
            float obj3 = i3 + 1;
            f = obj2 * obj3 / 2.0F;
        } else if (CustomRotationProfile.choiceImpl(((CustomAuraRotation)obj).profile, "overshootReturn") == 1) {
            f = 0.0F;
        } else {
            float obj4 = i3 - 1;
            float f2 = i2;
            float f3 = obj4 / f2;
            float f4 = calcScalar130(Math.min(1.0F, f3));
            float f5 = 1.0F - f4;
            f = obj2 * f5;
        }

        int obj5 = f != 0.01F ? (!Float.isNaN(f) && !Float.isNaN(0.01F) ? Float.compare(f, 0.01F) : 1) : 0;
        if (obj5 <= 0 && i3 >= 2) {
            ((CustomAuraRotation)obj).overshooting = false;
        }

        return f;
    }

    public static boolean evalCheck280(Object obj, Object obj2, Object obj3) {
        Object obj4 = resolveObject220(obj, obj2, obj3, false);
        Level level2 = ((LivingEntity)obj3).level();
        Block collider = Block.COLLIDER;
        Fluid none = Fluid.NONE;
        ClipContext clipContext = new ClipContext((Vec3)obj2, (Vec3)obj4, collider, none, (Entity)obj3);
        Type type = level2.clip(clipContext).getType();
        Type miss = Type.MISS;
        return type == miss;
    }

    public enum Special {
        NONE,
        SPIN,
        DOWN,
        ASIDE;

        public static Object resolveObject483(Object obj) {
            Enum obj2 = Enum.valueOf(CustomAuraRotation.Special.class, (String)obj);
            return (CustomAuraRotation.Special)obj2;
        }

        public static Object resolveObject480() {
            return (CustomAuraRotation.Special[])values().clone();
        }

        public static Object resolveObject732() {
            CustomAuraRotation.Special[] obj = new CustomAuraRotation.Special[4];
            CustomAuraRotation.Special none = NONE;
            obj[0] = none;
            CustomAuraRotation.Special spin = SPIN;
            obj[1] = spin;
            CustomAuraRotation.Special down = DOWN;
            obj[2] = down;
            CustomAuraRotation.Special aside = ASIDE;
            obj[3] = aside;
            return obj;
        }
    }
}
