package ru.veylance.client.module.combat.killaura;
import ru.veylance.client.util.BackTrackGeometry;
import ru.veylance.client.module.combat.BackTrackModule;
import ru.veylance.client.module.BooleanSetting;
import ru.veylance.client.module.ChoiceSetting;
import ru.veylance.client.util.CombatAttackRules;
import ru.veylance.client.util.ConnectionLookState;
import ru.veylance.client.neuro.ShardRotationSampler;
import ru.veylance.client.module.SliderSetting;
import ru.veylance.client.util.WeakResetCallbacks;

import java.util.Optional;
import java.util.Random;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import ru.veylance.mixin.LocalPlayerAccessor1;

public final class AuraRotationController {
    private static final long stamp163 = 250000000L;
    private final JitteredAuraRotation jitteredAuraRotation;
    private final QuantizedAuraRotation quantizedAuraRotation;
    private final SpookyTimeAuraRotation spookyTimeAuraRotation1;
    private final BacktrackAuraRotation backtrackAuraRotation;
    private final FunTime2AuraRotation funTime2AuraRotation1;
    public static final String label312 = "FunTime 2";
    private final CustomAuraRotation customAuraRotation1;
    private final NeuroAuraRotation neuroAuraRotation1;
    private final ShardAuraRotation shardAuraRotation1;
    public static final String label313 = "FunTime 1";
    private final FunTimeAuraRotation funTimeAuraRotation1;
    public static final String label314 = "Sloth";
    private final SlothAuraRotation slothAuraRotation1;
    private String label315;
    private String label316;
    public static final int count537 = 20;
    private int count538;
    private Object state231;
    private boolean enabled189;
    private float ratio1056;
    private float ratio1057;
    private float ratio1058;
    private float ratio1059;
    private Object state232;
    private float ratio1060;
    private float ratio1061;
    private float ratio1062;
    private float ratio1063;
    private float ratio1064;
    private float ratio1065;
    private float ratio1066;
    private float ratio1067;
    private float ratio1068;
    private float ratio1069;
    private boolean enabled190;
    private Object state233;
    private long stamp164;
    private float ratio1070;
    private float ratio1071;
    private long stamp165;
    private long stamp166;
    private Object state234;
    private Object state235;
    private long stamp167;
    private float ratio1072;
    private float ratio1073;
    private boolean enabled191;
    private int count539;
    private int count540;
    private float ratio1074;
    private float ratio1075;
    private float ratio1076;
    private final Random random6;
    private static final float ratio1077 = 40.0F;
    private final Runnable runnable4;

    public AuraRotationController() {
        this.jitteredAuraRotation = new JitteredAuraRotation();
        this.quantizedAuraRotation = new QuantizedAuraRotation();
        this.spookyTimeAuraRotation1 = new SpookyTimeAuraRotation();
        this.backtrackAuraRotation = new BacktrackAuraRotation();
        this.funTime2AuraRotation1 = new FunTime2AuraRotation();
        this.customAuraRotation1 = new CustomAuraRotation();
        this.neuroAuraRotation1 = new NeuroAuraRotation();
        this.shardAuraRotation1 = new ShardAuraRotation();
        this.funTimeAuraRotation1 = new FunTimeAuraRotation();
        this.slothAuraRotation1 = new SlothAuraRotation();
        this.label315 = "Normal";
        this.label316 = "";
        this.count538 = 20;
        this.random6 = new Random();
        this.runnable4 = resolveRunnable194(this);
        WeakResetCallbacks.register(this.runnable4);
    }

    public boolean check108(LocalPlayer player) {
        return runStep253(this, player);
    }

    public boolean check113(LocalPlayer player) {
        return runStep138(this, player);
    }

    public boolean check112(LocalPlayer player) {
        return runStep104(this, player);
    }

    public boolean check111(LocalPlayer player) {
        return runStep298(this, player);
    }

    public boolean check110(LocalPlayer player) {
        return runStep303(this, player);
    }

    public boolean check109(LocalPlayer player) {
        return runStep337(this, player);
    }

    public float compute163(LocalPlayer player) {
        return runStep128(this, player);
    }

    public float compute162(LocalPlayer player) {
        return runStep86(this, player);
    }

    public float compute166() {
        return runStep229(this);
    }

    public float compute164() {
        return runStep29(this);
    }

    public float compute167(float f) {
        return runStep3(this, f);
    }

    public float compute165(float f) {
        return runStep348(this, f);
    }

    public LookRotation resolveLookRotation3(float f) {
        return (LookRotation)resolveObject299(this, f);
    }

    public void update73(LocalPlayer var1_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        execStep129(obj, obj2, 1.0F);
        }

    public void update74(LocalPlayer player, float f) {
        execStep129(this, player, f);
    }

    public void process168() {
        execStep162(this);
    }

    public static Vec3 resolveVec34(Vec3 vec, AABB box, float f, float f2) {
        return (Vec3)resolveObject182(vec, box, f, f2);
    }

    public void process172(String str) {
        execStep279(this, str);
    }

    public void process171(int i) {
        execStep114(this, i);
    }

    public void process169(boolean flag) {
        execStep605(this, flag);
    }

    public void aim(AttackAuraModule attackAuraModule, LocalPlayer player, LivingEntity living, boolean flag, boolean flag2) {
        aimImpl(this, attackAuraModule, player, living, flag, flag2);
    }

    public void update71(AttackAuraModule attackAuraModule, LocalPlayer player, float f, float f2) {
        execStep270(this, attackAuraModule, player, f, f2);
    }

    public void update70(LocalPlayer var1_arg, float f, float f2) {
        Object obj = this;
        Object obj2 = var1_arg;
        execStep162(obj);
        execStep367(obj);
        ((AuraRotationController)obj).enabled191 = false;
        String str = ((AuraRotationController)obj).label316;
        if (resolveObject306(obj, str) != null) {
            execStep817(obj);
        }

        if (!runStep253(obj, obj2)) {
            ((AuraRotationController)obj).state231 = obj2;
            execStep53(obj, obj2);
        }

        float obj3 = ((AuraRotationController)obj).ratio1056;
        ((AuraRotationController)obj).ratio1058 = obj3;
        float f3 = ((AuraRotationController)obj).ratio1057;
        ((AuraRotationController)obj).ratio1059 = f3;
        float f4 = ((AuraRotationController)obj).ratio1056;
        float f5 = ((AuraRotationController)obj).ratio1056;
        float f6 = Mth.wrapDegrees(f - f5);
        float f7 = f4 + f6;
        ((AuraRotationController)obj).ratio1056 = f7;
        ((AuraRotationController)obj).ratio1057 = f2;
        ((AuraRotationController)obj).label316 = "Elytra";
        ((AuraRotationController)obj).enabled189 = true;
        }

    public void process165() {
        execStep372(this);
    }

    public boolean check106() {
        return runStep193(this);
    }

    public boolean check114() {
        return runStep260(this);
    }

    public void process166() {
        execStep573(this);
    }

    public void process170(boolean flag) {
        execStep855(this, flag);
    }

    public float rotationYaw() {
        return rotationYawImpl(this);
    }

    public float rotationPitch() {
        return rotationPitchImpl(this);
    }

    public void setRotationAngles(float f, float f2) {
        setRotationAnglesImpl(this, f, f2);
    }

    public void clearSmoothVisualState() {
        clearSmoothVisualStateImpl(this);
    }

    public void update72(LocalPlayer player, boolean flag) {
        execStep750(this, player, flag);
    }

    public void process167() {
        execStep367(this);
    }

    public void reset() {
        resetImpl(this);
    }

    public void update75(LocalPlayer player) {
        execStep97(this, player);
    }

    public boolean check107(LocalPlayer player) {
        return runStep88(this, player);
    }

    public void update76(LocalPlayer player) {
        execStep832(this, player);
    }

    public static int returnTicks(float f, double d) {
        return returnTicksImpl(f, d);
    }

    public static float[] returnStep(float f, float f2, float f3, float f4, float f5, float f6, int i, int i2, float f7, float f8) {
        return (float[])returnStepImpl(f, f2, f3, f4, f5, f6, i, i2, f7, f8);
    }

    public void process164() {
        execStep297(this);
    }

    private static Runnable resolveRunnable194(AuraRotationController auraRotationController) {
        return makeReturn338(auraRotationController);
    }

    public static void aimImpl(Object instance, Object obj, Object obj2, Object obj3, boolean flag, boolean flag2) {
        boolean obj4 = flag2;
        Object obj5 = ((ChoiceSetting)AttackAuraModule.resolveObject426(obj)).getValue();
        String str = (String)obj5;
        execStep162(instance);
        execStep367(instance);
        String str2 = ((AuraRotationController)instance).label316;
        if (!str.equals(str2)) {
            String obj6 = ((AuraRotationController)instance).label316;
            if (resolveObject306(instance, obj6) != null) {
                String obj7 = ((AuraRotationController)instance).label316;
                FunTime2AuraRotation.resetImpl(resolveObject306(instance, obj7));
            }
        }

        boolean obj8;
        if (((AuraRotationController)instance).enabled191 && runStep253(instance, obj2)) {
            obj8 = true;
        } else {
            obj8 = false;
        }

        ((AuraRotationController)instance).enabled191 = false;
        boolean flag3 = runStep253(instance, obj2);
        boolean flag4;
        boolean flag5;
        if (!flag3) {
            flag4 = true;
            flag5 = true;
        } else {
            flag4 = false;
            flag5 = false;
        }

        if (flag5 || obj8) {
            ((AuraRotationController)instance).state231 = obj2;
            SpookyTimeAuraRotation.resetImpl(((AuraRotationController)instance).spookyTimeAuraRotation1);
            JitteredAuraRotation.resetImpl(((AuraRotationController)instance).jitteredAuraRotation);
            CustomAuraRotation.resetImpl(((AuraRotationController)instance).customAuraRotation1);
            NeuroAuraRotation.resetImpl(((AuraRotationController)instance).neuroAuraRotation1);
            execStep817(instance);
            if (flag5) {
                execStep53(instance, obj2);
            }
        }

        boolean obj9;
        obj9 = flag5 || obj8;
        boolean flag6 = "Shard".equals(str);
        label157:
        if (flag6) {
            if (!obj9) {
                String obj10 = ((AuraRotationController)instance).label316;
                if ("Shard".equals(obj10)) {
                    break label157;
                }
            }

            execStep732(instance, obj2, flag4);
        }

        boolean obj11 = "FunTime 1".equals(str);
        label151:
        if (obj11) {
            if (!obj9) {
                String obj12 = ((AuraRotationController)instance).label316;
                if ("FunTime 1".equals(obj12)) {
                    break label151;
                }
            }

            execStep745(instance, obj2, flag4);
        }

        boolean obj13 = "Sloth".equals(str);
        label145:
        if (obj13) {
            if (!obj9) {
                String obj14 = ((AuraRotationController)instance).label316;
                if ("Sloth".equals(obj14)) {
                    break label145;
                }
            }

            execStep482(instance, obj2, flag4);
        }

        float obj15 = ((AuraRotationController)instance).ratio1056;
        ((AuraRotationController)instance).ratio1058 = obj15;
        float f = ((AuraRotationController)instance).ratio1057;
        ((AuraRotationController)instance).ratio1059 = f;
        Vec3 eyePosition = ((LocalPlayer)obj2).getEyePosition();
        if ("Neuro".equals(str)) {
            String obj16 = ((AuraRotationController)instance).label316;
            if (!"Neuro".equals(obj16)) {
                NeuroAuraRotation.resetImpl(((AuraRotationController)instance).neuroAuraRotation1);
            }

            ((AuraRotationController)instance).label316 = str;
            NeuroAuraRotation neuroAuraRotation = ((AuraRotationController)instance).neuroAuraRotation1;
            Object obj17 = ((SliderSetting)AttackAuraModule.resolveObject110(obj)).getValue();
            double d = ((Integer)obj17).intValue() / 10.0;
            NeuroAuraRotation.applyImpl(neuroAuraRotation, instance, obj2, eyePosition, obj3, flag, d);
            ((AuraRotationController)instance).enabled189 = true;
        } else {
            Object obj18 = resolveObject306(instance, str);
            if (obj18 != null) {
                ((AuraRotationController)instance).label316 = str;
                Object obj19 = ((BooleanSetting)AttackAuraModule.resolveObject519(obj)).getValue();
                boolean flag7 = (Boolean)obj19;
                FunTime2AuraRotation.applyImpl(obj18, instance, obj2, eyePosition, obj3, flag, flag2, flag7);
                if (obj4) {
                    float obj20 = ((AuraRotationController)instance).ratio1056;
                    float f2 = ((AuraRotationController)instance).ratio1057;
                    if (!CombatAttackRules.check93((AttackAuraModule)obj, (LocalPlayer)obj2, (LivingEntity)obj3, obj20, f2)) {
                        float obj21 = ((AuraRotationController)instance).ratio1058;
                        float f3 = ((AuraRotationController)instance).ratio1059;
                        if (CombatAttackRules.check93((AttackAuraModule)obj, (LocalPlayer)obj2, (LivingEntity)obj3, obj21, f3)) {
                            float obj22 = ((AuraRotationController)instance).ratio1058;
                            float f4 = ((AuraRotationController)instance).ratio1059;
                            setRotationAnglesImpl(instance, obj22, f4);
                        }
                    }
                }

                ((AuraRotationController)instance).enabled189 = true;
            } else if ("HVH".equals(str)) {
                ((AuraRotationController)instance).label316 = str;
                BacktrackAuraRotation.applyImpl(((AuraRotationController)instance).backtrackAuraRotation, instance, obj2, eyePosition, obj3);
                ((AuraRotationController)instance).enabled189 = true;
            } else if ("Custom".equals(str)) {
                String obj23 = ((AuraRotationController)instance).label316;
                if (!"Custom".equals(obj23)) {
                    CustomAuraRotation.resetImpl(((AuraRotationController)instance).customAuraRotation1);
                }

                ((AuraRotationController)instance).label316 = str;
                CustomAuraRotation customAuraRotation = ((AuraRotationController)instance).customAuraRotation1;
                float yRot = ((LocalPlayer)obj2).getYRot();
                float xRot = ((LocalPlayer)obj2).getXRot();
                CustomAuraRotation.applyImpl(customAuraRotation, instance, obj2, eyePosition, obj3, yRot, xRot);
                ((AuraRotationController)instance).enabled189 = true;
            } else {
                AABB obj24 = BackTrackModule.resolveAABB((LivingEntity)obj3);
                boolean flag8 = "SpookyTime".equals(str);
                Object obj25;
                if (flag8) {
                    obj25 = SpookyTimeAuraRotation.aimPointImpl(((AuraRotationController)instance).spookyTimeAuraRotation1, obj24);
                } else if ("Snap".equals(str)) {
                    obj25 = resolveObject171(instance, eyePosition, obj24, obj2);
                } else {
                    obj25 = BackTrackGeometry.aimPoint(eyePosition, obj24);
                }

                Vec3 obj26 = ((Vec3)obj25).subtract(eyePosition);
                double x = obj26.x;
                double x2 = obj26.x;
                double d2 = x * x2;
                double z = obj26.z;
                double z2 = obj26.z;
                double d3 = z * z2;
                double d4 = Math.sqrt(d2 + d3);
                int i = d4 != 1.0E-6 ? (!Double.isNaN(d4) && !Double.isNaN(1.0E-6) ? Double.compare(d4, 1.0E-6) : 1) : 0;
                if (i < 0) {
                    double obj27 = Math.abs(obj26.y);
                    int i2 = obj27 != 1.0E-6 ? (!Double.isNaN(obj27) && !Double.isNaN(1.0E-6) ? Double.compare(obj27, 1.0E-6) : 1) : 0;
                    if (i2 < 0) {
                        return;
                    }
                }

                double z3 = obj26.z;
                double x3 = obj26.x;
                float f5 = (float)Math.toDegrees(Math.atan2(z3, x3)) - 90.0F;
                float f6 = (float)(-Math.toDegrees(Math.atan2(obj26.y, d4)));
                ((AuraRotationController)instance).label316 = str;
                byte b = -1;
                int i3 = str.hashCode();
                switch (i3) {
                    case -912404296:
                        if (str.equals("SpookyTime")) {
                            b = 4;
                        }
                        break;
                    case 2581482:
                        if (str.equals("Snap")) {
                            b = 0;
                        }
                        break;
                    case 79847358:
                        if (str.equals("Shard")) {
                            b = 1;
                        }
                        break;
                    case 79980042:
                        if (str.equals("Sloth")) {
                            b = 3;
                        }
                        break;
                    case 1423906269:
                        if (str.equals("FunTime 1")) {
                            b = 2;
                        }
                }

                switch (b) {
                    case 0:
                        QuantizedAuraRotation obj28 = ((AuraRotationController)instance).quantizedAuraRotation;
                        String str3 = ((AuraRotationController)instance).label315;
                        QuantizedAuraRotation.applyImpl(obj28, instance, str3, f5, f6);
                        break;
                    case 1:
                        ShardAuraRotation obj29 = ((AuraRotationController)instance).shardAuraRotation1;
                        int id = ((LivingEntity)obj3).getId();
                        boolean flag9 = ((LocalPlayer)obj2).onGround();
                        int i4 = ((AuraRotationController)instance).count538;
                        Object obj30 = ((SliderSetting)AttackAuraModule.resolveObject110(obj)).getValue();
                        double d5 = ((Integer)obj30).intValue() / 10.0;
                        ShardAuraRotation.applyImpl(obj29, instance, eyePosition, obj24, id, flag9, i4, d5);
                        break;
                    case 2:
                        FunTimeAuraRotation obj31 = ((AuraRotationController)instance).funTimeAuraRotation1;
                        int id2 = ((LivingEntity)obj3).getId();
                        int i5 = ((AuraRotationController)instance).count538;
                        Object obj32 = ((SliderSetting)AttackAuraModule.resolveObject110(obj)).getValue();
                        double d6 = ((Integer)obj32).intValue() / 10.0;
                        FunTimeAuraRotation.applyImpl(obj31, instance, eyePosition, obj24, id2, i5, d6);
                        break;
                    case 3:
                        SlothAuraRotation obj33 = ((AuraRotationController)instance).slothAuraRotation1;
                        int id3 = ((LivingEntity)obj3).getId();
                        int i6 = ((AuraRotationController)instance).count538;
                        Object obj34 = ((SliderSetting)AttackAuraModule.resolveObject110(obj)).getValue();
                        double d7 = ((Integer)obj34).intValue() / 10.0;
                        SlothAuraRotation.applyImpl(obj33, instance, eyePosition, obj24, id3, i6, d7);
                        break;
                    case 4:
                        SpookyTimeAuraRotation obj35 = ((AuraRotationController)instance).spookyTimeAuraRotation1;
                        Object obj36 = resolveObject89(eyePosition, obj24);
                        SpookyTimeAuraRotation.setPitchRangeImpl(obj35, obj36);
                        SpookyTimeAuraRotation spookyTimeAuraRotation = ((AuraRotationController)instance).spookyTimeAuraRotation1;
                        double d8 = ((LocalPlayer)obj2).getDeltaMovement().horizontalDistance();
                        SpookyTimeAuraRotation.applyImpl(spookyTimeAuraRotation, instance, f5, f6, d8);
                        break;
                    default:
                        JitteredAuraRotation.applyImpl(((AuraRotationController)instance).jitteredAuraRotation, instance, f5, f6);
                }

                ((AuraRotationController)instance).enabled189 = true;
            }
        }
    }

    public static void clearSmoothVisualStateImpl(Object instance) {
        ((AuraRotationController)instance).stamp164 = 0L;
        ((AuraRotationController)instance).state233 = null;
    }

    public static void resetImpl(Object instance) {
        execStep297(instance);
        ((AuraRotationController)instance).state233 = null;
        ((AuraRotationController)instance).stamp164 = 0L;
        ((AuraRotationController)instance).stamp165 = 0L;
        ((AuraRotationController)instance).stamp166 = 0L;
    }

    public static Object returnStepImpl(float f, float f2, float f3, float f4, float f5, float f6, int i, int i2, float f7, float f8) {
        if (i >= i2) {
            float[] obj = new float[2];
            float f9 = Mth.wrapDegrees(f5 - f);
            float f10 = f + f9;
            obj[0] = f10;
            float f11 = -90.0F;
            float f12 = Mth.clamp(f6, f11, 90.0F);
            obj[1] = f12;
            return obj;
        } else {
            float obj2 = Mth.wrapDegrees(f5 - f3);
            float f13 = f6 - f4;
            float f14 = i;
            float f15 = i2;
            float f16 = FunTimeRotationDriver.minimumJerk(f14 / f15);
            float f17 = 4.0F * f16;
            float f18 = 1.0F - f16;
            float f19 = f17 * f18 * f7;
            float f20 = obj2 * f16;
            float f21 = f3 + f20;
            float f22 = f13 * f19;
            float f23 = f21 - f22;
            float f24 = f13 * f16;
            float f25 = f4 + f24;
            float f26 = obj2 * f19;
            float f27 = f25 + f26;
            float[] floats = new float[2];
            float f28 = ShardRotationSampler.quantize(Mth.wrapDegrees(f23 - f), f8);
            float f29 = f + f28;
            floats[0] = f29;
            float f30 = ShardRotationSampler.quantize(f27 - f2, f8);
            float f31 = f2 + f30;
            float f32 = -90.0F;
            float f33 = Mth.clamp(f31, f32, 90.0F);
            floats[1] = f33;
            return floats;
        }
    }

    public static int returnTicksImpl(float f, double d) {
        int obj = f != 0.5F ? (!Float.isNaN(f) && !Float.isNaN(0.5F) ? Float.compare(f, 0.5F) : -1) : 0;
        if (obj < 0) {
            return 1;
        }

        float obj2 = f / 8.0F;
        double d2 = Math.log(1.0F + obj2);
        double d3 = 2.2 * d2;
        double d4 = Math.log(2.0);
        double d5 = d3 / d4;
        double d6 = 3.0 + d5;
        double d7 = Math.exp(d * 0.15);
        return Mth.clamp((int)Math.round(d6 * d7), 3, 14);
    }

    public static float rotationPitchImpl(Object instance) {
        return ((AuraRotationController)instance).ratio1057;
    }

    public static float rotationYawImpl(Object instance) {
        return ((AuraRotationController)instance).ratio1056;
    }

    public static void setRotationAnglesImpl(Object instance, float f, float f2) {
        ((AuraRotationController)instance).ratio1056 = f;
        ((AuraRotationController)instance).ratio1057 = f2;
    }

    public static void execStep270(Object obj, Object obj2, Object obj3, float f, float f2) {
        Object obj4 = ((ChoiceSetting)AttackAuraModule.resolveObject426(obj2)).getValue();
        String str = (String)obj4;
        execStep162(obj);
        execStep367(obj);
        ((AuraRotationController)obj).enabled191 = false;
        if (!runStep253(obj, obj3)) {
            ((AuraRotationController)obj).state231 = obj3;
            SpookyTimeAuraRotation.resetImpl(((AuraRotationController)obj).spookyTimeAuraRotation1);
            JitteredAuraRotation.resetImpl(((AuraRotationController)obj).jitteredAuraRotation);
            execStep817(obj);
            execStep53(obj, obj3);
        }

        float obj5 = ((AuraRotationController)obj).ratio1056;
        ((AuraRotationController)obj).ratio1058 = obj5;
        float f3 = ((AuraRotationController)obj).ratio1057;
        ((AuraRotationController)obj).ratio1059 = f3;
        byte b = -1;
        int i = str.hashCode();
        switch (i) {
            case -912404296:
                if (str.equals("SpookyTime")) {
                    b = 1;
                }
                break;
            case 2581482:
                if (str.equals("Snap")) {
                    b = 0;
                }
        }

        switch (b) {
            case 0:
                QuantizedAuraRotation obj6 = ((AuraRotationController)obj).quantizedAuraRotation;
                String str2 = ((AuraRotationController)obj).label315;
                QuantizedAuraRotation.applyImpl(obj6, obj, str2, f, f2);
                break;
            case 1:
                SpookyTimeAuraRotation obj7 = ((AuraRotationController)obj).spookyTimeAuraRotation1;
                double d = ((LocalPlayer)obj3).getDeltaMovement().horizontalDistance();
                SpookyTimeAuraRotation.applyImpl(obj7, obj, f, f2, d);
                break;
            default:
                JitteredAuraRotation.applyImpl(((AuraRotationController)obj).jitteredAuraRotation, obj, f, f2);
        }

        if (!"Snap".equals(str) && !"SpookyTime".equals(str)) {
            str = "ReallyWorld";
        }

        ((AuraRotationController)obj).label316 = str;
        ((AuraRotationController)obj).enabled189 = true;
    }

    public static boolean runStep193(Object obj) {
        String obj2 = ((AuraRotationController)obj).label316;
        return !"Custom".equals(obj2) || CustomAuraRotation.attackAllowedImpl(((AuraRotationController)obj).customAuraRotation1);
    }

    public static boolean runStep88(Object obj, Object obj2) {
        execStep367(obj);
        execStep162(obj);
        if (!runStep253(obj, obj2)) {
            return false;
        }

        if (((AuraRotationController)obj).enabled191) {
            return true;
        }

        float yRot = ((LocalPlayer)obj2).getYRot();
        float f = ((AuraRotationController)obj).ratio1056;
        float f2 = Mth.wrapDegrees(yRot - f);
        float xRot = ((LocalPlayer)obj2).getXRot();
        float f3 = ((AuraRotationController)obj).ratio1057;
        float f4 = xRot - f3;
        float f5 = f2 * f2;
        float f6 = f4 * f4;
        float f7 = (float)Math.sqrt(f5 + f6);
        double d = ((AuraRotationController)obj).random6.nextGaussian();
        int returnTicksResult = returnTicksImpl(f7, d);
        ((AuraRotationController)obj).count539 = returnTicksResult;
        String str = ((AuraRotationController)obj).label316;
        boolean flag = "Shard".equals(str);
        boolean flag2 = ((AuraRotationController)obj).random6.nextBoolean();
        byte b;
        if (flag2) {
            b = 1;
        } else {
            b = -1;
        }

        float obj3 = b;
        float f8;
        if (flag) {
            float obj4 = ((AuraRotationController)obj).random6.nextFloat() * 0.1F;
            f8 = 0.1F + obj4;
        } else {
            float obj5 = ((AuraRotationController)obj).random6.nextFloat() * 0.08F;
            f8 = 0.04F + obj5;
        }

        float obj6 = obj3 * f8;
        ((AuraRotationController)obj).ratio1076 = obj6;
        float f9 = ((AuraRotationController)obj).ratio1056;
        ((AuraRotationController)obj).ratio1074 = f9;
        float f10 = ((AuraRotationController)obj).ratio1057;
        ((AuraRotationController)obj).ratio1075 = f10;
        ((AuraRotationController)obj).count540 = 0;
        ((AuraRotationController)obj).enabled191 = true;
        ((AuraRotationController)obj).state233 = null;
        ((AuraRotationController)obj).stamp164 = 0L;
        return true;
    }

    public static void execStep750(Object obj, Object obj2, boolean flag) {
        execStep367(obj);
        if (runStep253(obj, obj2)) {
            ((AuraRotationController)obj).state232 = obj2;
            ((AuraRotationController)obj).enabled190 = flag;
            float yRot = ((LocalPlayer)obj2).getYRot();
            ((AuraRotationController)obj).ratio1060 = yRot;
            float xRot = ((LocalPlayer)obj2).getXRot();
            ((AuraRotationController)obj).ratio1061 = xRot;
            float yRotO = ((LocalPlayer)obj2).yRotO;
            ((AuraRotationController)obj).ratio1062 = yRotO;
            float xRotO = ((LocalPlayer)obj2).xRotO;
            ((AuraRotationController)obj).ratio1063 = xRotO;
            float yHeadRot = ((LocalPlayer)obj2).yHeadRot;
            ((AuraRotationController)obj).ratio1064 = yHeadRot;
            float yHeadRotO = ((LocalPlayer)obj2).yHeadRotO;
            ((AuraRotationController)obj).ratio1065 = yHeadRotO;
            float yBodyRot = ((LocalPlayer)obj2).yBodyRot;
            ((AuraRotationController)obj).ratio1066 = yBodyRot;
            float yBodyRotO = ((LocalPlayer)obj2).yBodyRotO;
            ((AuraRotationController)obj).ratio1067 = yBodyRotO;
            float yBob = ((LocalPlayer)obj2).yBob;
            ((AuraRotationController)obj).ratio1068 = yBob;
            float xBob = ((LocalPlayer)obj2).xBob;
            ((AuraRotationController)obj).ratio1069 = xBob;
            float f = ((AuraRotationController)obj).ratio1056;
            ((LocalPlayer)obj2).setYRot(f);
            float f2 = ((AuraRotationController)obj).ratio1057;
            ((LocalPlayer)obj2).setXRot(f2);
        }
    }

    public static void execStep297(Object obj) {
        execStep162(obj);
        execStep367(obj);
        if (((AuraRotationController)obj).enabled189) {
            String obj2 = ((AuraRotationController)obj).label316;
            if (resolveObject306(obj, obj2) != null) {
                execStep817(obj);
            }
        }

        ((AuraRotationController)obj).enabled191 = false;
        ((AuraRotationController)obj).state231 = null;
        ((AuraRotationController)obj).enabled189 = false;
    }

    public static float runStep86(Object obj, Object obj2) {
        Object obj3 = ((AuraRotationController)obj).state232;
        float f;
        if (obj3 == obj2) {
            f = ((AuraRotationController)obj).ratio1061;
        } else {
            f = ((LocalPlayer)obj2).getXRot();
        }

        return f;
    }

    public static float runStep128(Object obj, Object obj2) {
        Object obj3 = ((AuraRotationController)obj).state232;
        float f;
        if (obj3 == obj2) {
            f = ((AuraRotationController)obj).ratio1060;
        } else {
            f = ((LocalPlayer)obj2).getYRot();
        }

        return f;
    }

    public static float runStep29(Object obj) {
        Object obj2 = ((AuraRotationController)obj).state234;
        float f;
        if (obj2 != null) {
            f = ((AuraRotationController)obj).ratio1073;
        } else if (((AuraRotationController)obj).enabled189) {
            f = ((AuraRotationController)obj).ratio1057;
        } else {
            f = calcScalar87(obj);
        }

        return f;
    }

    public static float runStep348(Object obj, float f) {
        Object obj2 = ((AuraRotationController)obj).state234;
        float f2;
        if (obj2 != null) {
            f2 = ((AuraRotationController)obj).ratio1073;
        } else if (((AuraRotationController)obj).enabled189) {
            float obj3 = ((AuraRotationController)obj).ratio1059;
            float f3 = ((AuraRotationController)obj).ratio1057;
            f2 = Mth.lerp(f, obj3, f3);
        } else {
            f2 = calcScalar87(obj);
        }

        return f2;
    }

    public static float runStep229(Object obj) {
        Object obj2 = ((AuraRotationController)obj).state234;
        float f;
        if (obj2 != null) {
            f = ((AuraRotationController)obj).ratio1072;
        } else if (((AuraRotationController)obj).enabled189) {
            f = ((AuraRotationController)obj).ratio1056;
        } else {
            f = calcScalar73(obj);
        }

        return f;
    }

    public static float runStep3(Object obj, float f) {
        Object obj2 = ((AuraRotationController)obj).state234;
        float f2;
        if (obj2 != null) {
            f2 = ((AuraRotationController)obj).ratio1072;
        } else if (((AuraRotationController)obj).enabled189) {
            float obj3 = ((AuraRotationController)obj).ratio1058;
            float f3 = ((AuraRotationController)obj).ratio1056;
            f2 = Mth.rotLerp(f, obj3, f3);
        } else {
            f2 = calcScalar73(obj);
        }

        return f2;
    }

    public static boolean runStep253(Object obj, Object obj2) {
        return ((AuraRotationController)obj).enabled189 && ((AuraRotationController)obj).state231 == obj2;
    }

    public static boolean runStep337(Object obj, Object obj2) {
        return ((AuraRotationController)obj).state232 == obj2 && !((AuraRotationController)obj).enabled190;
    }

    public static boolean runStep303(Object obj, Object obj2) {
        return ((AuraRotationController)obj).state232 == obj2 && ((AuraRotationController)obj).enabled190;
    }

    public static boolean runStep298(Object obj, Object obj2) {
        if (((AuraRotationController)obj).state233 != obj2) {
            return false;
        }

        if (Long.compare(((AuraRotationController)obj).stamp164, 0L) == 0) {
            return false;
        }

        Object obj3 = ((AuraRotationController)obj).state234;
        long l;
        if (obj3 == obj2) {
            l = ((AuraRotationController)obj).stamp167;
        } else {
            l = System.nanoTime();
        }

        long obj4 = ((AuraRotationController)obj).stamp164;
        long l2 = l - obj4;
        long l3 = ((AuraRotationController)obj).stamp165;
        long l4 = ((AuraRotationController)obj).stamp166;
        long l5 = l3 + l4;
        return Long.compare(l2, l5) < 0;
    }

    public static boolean runStep104(Object obj, Object obj2) {
        return runStep253(obj, obj2) || runStep298(obj, obj2);
    }

    public static Object resolveObject299(Object obj, float f) {
        String obj2 = ((AuraRotationController)obj).label316;
        if (resolveObject306(obj, obj2) != null) {
            boolean obj3 = ((AuraRotationController)obj).enabled189;
            Object obj4;
            if (obj3) {
                obj4 = ((AuraRotationController)obj).state231;
            } else {
                obj4 = ((AuraRotationController)obj).state233;
            }

            if (obj4 != null) {
                ConnectionLookState connection = (ConnectionLookState)((LocalPlayer)obj4).connection.getConnection();
                long l = System.nanoTime();
                LookRotation lookRotation = connection.veylance$renderedLook(l);
                if (lookRotation == null) {
                    float obj5 = runStep86(obj, obj4);
                    float yHeadRot = ((LocalPlayer)obj4).yHeadRot;
                    lookRotation = new LookRotation(obj5, yHeadRot);
                }

                return lookRotation;
            }
        }

        if (((AuraRotationController)obj).state235 != null) {
            return ((AuraRotationController)obj).state235;
        }

        float obj6 = runStep348(obj, f);
        float f2 = runStep3(obj, f);
        return new LookRotation(obj6, f2);
    }

    public static boolean runStep138(Object obj, Object obj2) {
        return ((AuraRotationController)obj).enabled191 && runStep253(obj, obj2);
    }

    public static Object resolveObject182(Object obj, Object obj2, float f, float f2) {
        double obj3 = ((AABB)obj2).getXsize() * 0.2;
        double d = Math.min(0.08, obj3);
        double d2 = ((AABB)obj2).getZsize() * 0.2;
        double d3 = Math.min(0.08, d2);
        AABB box = ((AABB)obj2).deflate(d, 0.08, d3);
        Vec3 vec = Vec3.directionFromRotation(f2, f);
        Vec3 vec2 = vec.scale(8.0);
        Vec3 vec3 = ((Vec3)obj).add(vec2);
        Optional opt = box.clip((Vec3)obj, vec3);
        if (opt.isPresent()) {
            Object obj4 = opt.get();
            return (Vec3)obj4;
        } else {
            Vec3 center = ((AABB)obj2).getCenter();
            double d4 = ((Vec3)obj).distanceTo(center);
            double d5 = Math.max(0.5, d4);
            Vec3 vec4 = vec.scale(d5);
            Vec3 vec5 = ((Vec3)obj).add(vec4);
            double x = vec5.x;
            double minX = box.minX;
            double maxX = box.maxX;
            double d6 = Mth.clamp(x, minX, maxX);
            double y = vec5.y;
            double minY = box.minY;
            double maxY = box.maxY;
            double d7 = Mth.clamp(y, minY, maxY);
            double z = vec5.z;
            double minZ = box.minZ;
            double maxZ = box.maxZ;
            double d8 = Mth.clamp(z, minZ, maxZ);
            return new Vec3(d6, d7, d8);
        }
    }

    public static void execStep372(Object obj) {
        String obj2 = ((AuraRotationController)obj).label316;
        if ("Custom".equals(obj2)) {
            CustomAuraRotation.onAttackImpl(((AuraRotationController)obj).customAuraRotation1);
        }

        String obj3 = ((AuraRotationController)obj).label316;
        if ("Neuro".equals(obj3)) {
            NeuroAuraRotation.onAttackImpl(((AuraRotationController)obj).neuroAuraRotation1);
        }

        String obj4 = ((AuraRotationController)obj).label316;
        if (resolveObject306(obj, obj4) != null) {
            String obj5 = ((AuraRotationController)obj).label316;
            FunTime2AuraRotation.onAttackImpl(resolveObject306(obj, obj5));
        }

        String obj6 = ((AuraRotationController)obj).label316;
        if ("Shard".equals(obj6)) {
            ShardAuraRotation.onAttackImpl(((AuraRotationController)obj).shardAuraRotation1);
        }

        String obj7 = ((AuraRotationController)obj).label316;
        if ("FunTime 1".equals(obj7)) {
            FunTimeAuraRotation.onAttackImpl(((AuraRotationController)obj).funTimeAuraRotation1);
        }

        String obj8 = ((AuraRotationController)obj).label316;
        if ("Sloth".equals(obj8)) {
            SlothAuraRotation.onAttackImpl(((AuraRotationController)obj).slothAuraRotation1);
        }
    }

    public static void execStep573(Object obj) {
        String obj2 = ((AuraRotationController)obj).label316;
        if ("FunTime 1".equals(obj2)) {
            FunTimeAuraRotation.onMissImpl(((AuraRotationController)obj).funTimeAuraRotation1);
        }
    }

    public static void execStep129(Object obj, Object obj2, float f) {
        if (((AuraRotationController)obj).state234 != obj2 && runStep104(obj, obj2)) {
            execStep162(obj);
            Object obj3 = resolveObject299(obj, f);
            ((AuraRotationController)obj).state235 = obj3;
            float f2 = runStep3(obj, f);
            ((AuraRotationController)obj).ratio1072 = f2;
            float f3 = runStep348(obj, f);
            ((AuraRotationController)obj).ratio1073 = f3;
            if (runStep253(obj, obj2)) {
                float obj4 = ((AuraRotationController)obj).ratio1072;
                ((AuraRotationController)obj).ratio1058 = obj4;
                ((AuraRotationController)obj).ratio1056 = obj4;
                float f4 = ((AuraRotationController)obj).ratio1073;
                ((AuraRotationController)obj).ratio1059 = f4;
                ((AuraRotationController)obj).ratio1057 = f4;
            }

            long obj5 = System.nanoTime();
            ((AuraRotationController)obj).stamp167 = obj5;
            ((AuraRotationController)obj).state234 = obj2;
        }
    }

    public static void execStep97(Object obj, Object obj2) {
        if (runStep253(obj, obj2)) {
            ((AuraRotationController)obj).state233 = obj2;
            float f = ((AuraRotationController)obj).ratio1056;
            ((AuraRotationController)obj).ratio1070 = f;
            float f2 = ((AuraRotationController)obj).ratio1057;
            ((AuraRotationController)obj).ratio1071 = f2;
            long l = System.nanoTime();
            ((AuraRotationController)obj).stamp164 = l;
            ((AuraRotationController)obj).stamp165 = 80000000L;
            String str = ((AuraRotationController)obj).label315;
            boolean flag = "Random".equals(str);
            long l2;
            if (flag) {
                int obj3 = ((AuraRotationController)obj).random6.nextInt(200);
                l2 = (110 + obj3) * 1000000L;
            } else {
                l2 = 170000000L;
            }

            ((AuraRotationController)obj).stamp166 = l2;
        }
    }

    public static void execStep367(Object obj) {
        Object obj2 = ((AuraRotationController)obj).state232;
        if (obj2 != null) {
            ((AuraRotationController)obj).state232 = null;
            float f = ((AuraRotationController)obj).ratio1060;
            ((LocalPlayer)obj2).setYRot(f);
            float f2 = ((AuraRotationController)obj).ratio1061;
            ((LocalPlayer)obj2).setXRot(f2);
            float yRotO = ((AuraRotationController)obj).ratio1062;
            ((LocalPlayer)obj2).yRotO = yRotO;
            float xRotO = ((AuraRotationController)obj).ratio1063;
            ((LocalPlayer)obj2).xRotO = xRotO;
            float yHeadRot = ((AuraRotationController)obj).ratio1064;
            ((LocalPlayer)obj2).yHeadRot = yHeadRot;
            float yHeadRotO = ((AuraRotationController)obj).ratio1065;
            ((LocalPlayer)obj2).yHeadRotO = yHeadRotO;
            float yBodyRot = ((AuraRotationController)obj).ratio1066;
            ((LocalPlayer)obj2).yBodyRot = yBodyRot;
            float yBodyRotO = ((AuraRotationController)obj).ratio1067;
            ((LocalPlayer)obj2).yBodyRotO = yBodyRotO;
            if (((AuraRotationController)obj).enabled190) {
                float yBobO = ((AuraRotationController)obj).ratio1068;
                ((LocalPlayer)obj2).yBobO = yBobO;
                float xBobO = ((AuraRotationController)obj).ratio1069;
                ((LocalPlayer)obj2).xBobO = xBobO;
                float f3 = ((AuraRotationController)obj).ratio1068;
                float f4 = ((AuraRotationController)obj).ratio1060;
                float f5 = ((AuraRotationController)obj).ratio1068;
                float f6 = (f4 - f5) * 0.5F;
                float yBob = f3 + f6;
                ((LocalPlayer)obj2).yBob = yBob;
                float f7 = ((AuraRotationController)obj).ratio1069;
                float f8 = ((AuraRotationController)obj).ratio1061;
                float f9 = ((AuraRotationController)obj).ratio1069;
                float f10 = (f8 - f9) * 0.5F;
                float xBob = f7 + f10;
                ((LocalPlayer)obj2).xBob = xBob;
            }

            ((AuraRotationController)obj).enabled190 = false;
        }
    }

    public static void execStep162(Object obj) {
        if (((AuraRotationController)obj).state234 != null) {
            Object obj2 = ((AuraRotationController)obj).state233;
            Object obj3 = ((AuraRotationController)obj).state234;
            if (obj2 == obj3 && Long.compare(((AuraRotationController)obj).stamp164, 0L) != 0) {
                long obj4 = ((AuraRotationController)obj).stamp164;
                long l = System.nanoTime();
                long l2 = ((AuraRotationController)obj).stamp167;
                long l3 = l - l2;
                long l4 = obj4 + l3;
                ((AuraRotationController)obj).stamp164 = l4;
            }

            ((AuraRotationController)obj).state234 = null;
            ((AuraRotationController)obj).state235 = null;
            ((AuraRotationController)obj).stamp167 = 0L;
        }
    }

    public static void execStep605(Object obj, boolean flag) {
        JitteredAuraRotation.setAttackReadyImpl(((AuraRotationController)obj).jitteredAuraRotation, flag);
        NeuroAuraRotation.setAttackReadyImpl(((AuraRotationController)obj).neuroAuraRotation1, flag);
    }

    public static void execStep855(Object obj, boolean flag) {
        FunTimeAuraRotation.allowMissImpl(((AuraRotationController)obj).funTimeAuraRotation1, flag);
    }

    public static void execStep114(Object obj, int i) {
        ((AuraRotationController)obj).count538 = i;
    }

    public static void execStep279(Object obj, Object obj2) {
        ((AuraRotationController)obj).label315 = (String)obj2;
    }

    public static void execStep832(Object obj, Object obj2) {
        if (runStep138(obj, obj2)) {
            execStep367(obj);
            int i = ((AuraRotationController)obj).count540;
            int i2 = ((AuraRotationController)obj).count539;
            if (i >= i2) {
                execStep297(obj);
            } else {
                float obj3 = ((AuraRotationController)obj).ratio1056;
                ((AuraRotationController)obj).ratio1058 = obj3;
                float f = ((AuraRotationController)obj).ratio1057;
                ((AuraRotationController)obj).ratio1059 = f;
                int i3 = ((AuraRotationController)obj).count540 + 1;
                ((AuraRotationController)obj).count540 = i3;
                float f2 = ((AuraRotationController)obj).ratio1056;
                float f3 = ((AuraRotationController)obj).ratio1057;
                float f4 = ((AuraRotationController)obj).ratio1074;
                float f5 = ((AuraRotationController)obj).ratio1075;
                float yRot = ((LocalPlayer)obj2).getYRot();
                float xRot = ((LocalPlayer)obj2).getXRot();
                int i4 = ((AuraRotationController)obj).count540;
                int i5 = ((AuraRotationController)obj).count539;
                float f6 = ((AuraRotationController)obj).ratio1076;
                float f7 = MouseRotationQuantizer.gcd();
                Object returnStepResult = returnStepImpl(f2, f3, f4, f5, yRot, xRot, i4, i5, f6, f7);
                float f8 = ((float[])returnStepResult)[0];
                ((AuraRotationController)obj).ratio1056 = f8;
                float f9 = ((float[])returnStepResult)[1];
                ((AuraRotationController)obj).ratio1057 = f9;
            }
        }
    }

    public static boolean runStep260(Object obj) {
        String obj2 = ((AuraRotationController)obj).label316;
        return "FunTime 1".equals(obj2) && FunTimeAuraRotation.missCycleImpl(((AuraRotationController)obj).funTimeAuraRotation1);
    }

    public static void execStep53(Object obj, Object obj2) {
        LocalPlayerAccessor1 obj3 = (LocalPlayerAccessor1)obj2;
        float f = obj3.veylance$lastSentYaw();
        float f2 = obj3.veylance$lastSentPitch();
        if (Float.isFinite(f) && Float.isFinite(f2)) {
            float yRot = ((LocalPlayer)obj2).getYRot();
            float f3 = Mth.wrapDegrees(((LocalPlayer)obj2).getYRot() - f);
            float f4 = yRot - f3;
            ((AuraRotationController)obj).ratio1056 = f4;
            float f5 = -90.0F;
            float f6 = Mth.clamp(f2, f5, 90.0F);
            ((AuraRotationController)obj).ratio1057 = f6;
        } else {
            float yRot2 = ((LocalPlayer)obj2).getYRot();
            ((AuraRotationController)obj).ratio1056 = yRot2;
            float xRot = ((LocalPlayer)obj2).getXRot();
            ((AuraRotationController)obj).ratio1057 = xRot;
        }
    }

    public static Object resolveObject89(Object obj, Object obj2) {
        double x = ((AABB)obj2).getCenter().x;
        double x2 = ((Vec3)obj).x;
        double d = x - x2;
        double z = ((AABB)obj2).getCenter().z;
        double z2 = ((Vec3)obj).z;
        double d2 = z - z2;
        double d3 = d * d;
        double d4 = d2 * d2;
        double d5 = Math.sqrt(d3 + d4);
        double d6 = Math.max(0.3, d5);
        double maxY = ((AABB)obj2).maxY;
        double y = ((Vec3)obj).y;
        float f = (float)(-Math.toDegrees(Math.atan((maxY - y) / d6)));
        double minY = ((AABB)obj2).minY;
        double y2 = ((Vec3)obj).y;
        float f2 = (float)(-Math.toDegrees(Math.atan((minY - y2) / d6)));
        float f3 = (f2 - f) * 0.15F;
        float[] floats = new float[2];
        float f4 = f + f3;
        floats[0] = f4;
        float f5 = f2 - f3;
        floats[1] = f5;
        return floats;
    }

    public static Object resolveObject171(Object obj, Object obj2, Object obj3, Object obj4) {
        String obj5 = ((AuraRotationController)obj).label315;
        if ("Random".equals(obj5)) {
            double obj6 = ((AuraRotationController)obj).random6.nextDouble() * 0.6;
            double d = 0.2 + obj6;
            double minX = ((AABB)obj3).minX;
            double maxX = ((AABB)obj3).maxX;
            double d2 = Mth.lerp(d, minX, maxX);
            double d3 = ((AuraRotationController)obj).random6.nextDouble() * 0.75;
            double d4 = 0.15 + d3;
            double minY = ((AABB)obj3).minY;
            double maxY = ((AABB)obj3).maxY;
            double d5 = Mth.lerp(d4, minY, maxY);
            double d6 = ((AuraRotationController)obj).random6.nextDouble() * 0.6;
            double d7 = 0.2 + d6;
            double minZ = ((AABB)obj3).minZ;
            double maxZ = ((AABB)obj3).maxZ;
            double d8 = Mth.lerp(d7, minZ, maxZ);
            return new Vec3(d2, d5, d8);
        } else {
            float yRot = ((LocalPlayer)obj4).getYRot();
            float xRot = ((LocalPlayer)obj4).getXRot();
            return resolveObject182(obj2, obj3, yRot, xRot);
        }
    }

    public static Object resolveObject306(Object obj, Object obj2) {
        boolean obj3 = "FunTime 2".equals(obj2);
        FunTime2AuraRotation funTime2AuraRotation;
        if (obj3) {
            funTime2AuraRotation = ((AuraRotationController)obj).funTime2AuraRotation1;
        } else {
            funTime2AuraRotation = null;
        }

        return funTime2AuraRotation;
    }

    public static void execStep482(Object obj, Object obj2, boolean flag) {
        Object obj3 = resolveObject296(obj, obj2, flag);
        SlothAuraRotation slothAuraRotation = ((AuraRotationController)obj).slothAuraRotation1;
        float f = ((float[])obj3)[0];
        float f2 = ((float[])obj3)[1];
        SlothAuraRotation.resetImpl(slothAuraRotation, f, f2);
    }

    public static float calcScalar73(Object obj) {
        if (((AuraRotationController)obj).state233 == null) {
            return ((AuraRotationController)obj).ratio1056;
        }

        float obj2 = calcScalar144(obj);
        float f = ((AuraRotationController)obj).ratio1070;
        float yRot = ((LocalPlayer)((AuraRotationController)obj).state233).getYRot();
        return Mth.rotLerp(obj2, f, yRot);
    }

    public static float calcScalar87(Object obj) {
        if (((AuraRotationController)obj).state233 == null) {
            return ((AuraRotationController)obj).ratio1057;
        }

        float obj2 = calcScalar144(obj);
        float f = ((AuraRotationController)obj).ratio1071;
        float xRot = ((LocalPlayer)((AuraRotationController)obj).state233).getXRot();
        float f2 = Mth.lerp(obj2, f, xRot);
        float f3 = -90.0F;
        return Mth.clamp(f2, f3, 90.0F);
    }

    public static void execStep732(Object obj, Object obj2, boolean flag) {
        Object obj3 = resolveObject296(obj, obj2, flag);
        ShardAuraRotation shardAuraRotation = ((AuraRotationController)obj).shardAuraRotation1;
        float f = ((float[])obj3)[0];
        float f2 = ((float[])obj3)[1];
        ShardAuraRotation.resetImpl(shardAuraRotation, f, f2);
    }

    public static void execStep745(Object obj, Object obj2, boolean flag) {
        Object obj3 = resolveObject296(obj, obj2, flag);
        FunTimeAuraRotation funTimeAuraRotation = ((AuraRotationController)obj).funTimeAuraRotation1;
        float f = ((float[])obj3)[0];
        float f2 = ((float[])obj3)[1];
        FunTimeAuraRotation.resetImpl(funTimeAuraRotation, f, f2);
    }

    public static void execStep817(Object obj) {
        FunTime2AuraRotation.resetImpl(((AuraRotationController)obj).funTime2AuraRotation1);
    }

    public static Object resolveObject296(Object obj, Object obj2, boolean flag) {
        boolean obj3 = flag;
        float f2;
        float f4;
        if (obj3) {
            LocalPlayerAccessor1 obj4 = (LocalPlayerAccessor1)obj2;
            float yRot = ((LocalPlayer)obj2).getYRot();
            float f = obj4.veylance$lastSentYaw();
            f2 = Mth.wrapDegrees(yRot - f);
            float xRot = ((LocalPlayer)obj2).getXRot();
            float f3 = obj4.veylance$lastSentPitch();
            f4 = xRot - f3;
            if (Float.isFinite(f2) && Float.isFinite(f4)) {
                float obj5 = Math.abs(f2);
                int i = obj5 != 40.0F ? (!Float.isNaN(obj5) && !Float.isNaN(40.0F) ? Float.compare(obj5, 40.0F) : -1) : 0;
                if (i <= 0) {
                    float obj6 = Math.abs(f4);
                    int i2 = obj6 != 40.0F ? (!Float.isNaN(obj6) && !Float.isNaN(40.0F) ? Float.compare(obj6, 40.0F) : -1) : 0;
                    if (i2 <= 0) {
                        return new float[]{f2, f4};
                    }
                }
            }

            f2 = 0.0F;
            f4 = f2;
        } else {
            float obj7 = ((AuraRotationController)obj).ratio1056;
            float f5 = ((AuraRotationController)obj).ratio1058;
            float f6 = obj7 - f5;
            float f7 = -40.0F;
            f2 = Mth.clamp(f6, f7, 40.0F);
            float f8 = ((AuraRotationController)obj).ratio1057;
            float f9 = ((AuraRotationController)obj).ratio1059;
            float f10 = f8 - f9;
            float f11 = -40.0F;
            f4 = Mth.clamp(f10, f11, 40.0F);
        }

        return new float[]{f2, f4};
    }

    public static float calcScalar144(Object obj) {
        long obj2 = System.nanoTime();
        long l = ((AuraRotationController)obj).stamp164;
        long l2 = obj2 - l;
        long l3 = ((AuraRotationController)obj).stamp165;
        float f = (float)(l2 - l3);
        int i = Long.compare(((AuraRotationController)obj).stamp166, 0L);
        long l4;
        if (i == 0) {
            l4 = 250000000L;
        } else {
            l4 = ((AuraRotationController)obj).stamp166;
        }

        float obj3 = (float)l4;
        float f2 = Mth.clamp(f / obj3, 0.0F, 1.0F);
        float f3 = f2 * f2;
        float f4 = 2.0F * f2;
        float f5 = 3.0F - f4;
        return f3 * f5;
    }

    public static Runnable makeReturn338(AuraRotationController auraRotationController) {
        return () -> { auraRotationController.process167(); };
    }

}
