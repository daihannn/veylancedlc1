package ru.veylance.client.module.combat.killaura;
import ru.veylance.client.module.combat.AutoCrystallModule;
import ru.veylance.client.util.BackTrackGeometry;
import ru.veylance.client.module.combat.BackTrackModule;
import ru.veylance.client.module.BooleanSetting;
import ru.veylance.client.module.ChoiceSetting;
import ru.veylance.client.util.CombatAttackRules;
import ru.veylance.client.util.CombatItemUseRules;
import ru.veylance.client.util.CombatMovementOverrides;
import ru.veylance.client.util.CombatTargetSelector;
import ru.veylance.client.util.CombatYawContinuity;
import ru.veylance.client.util.CriticalHitTiming;
import ru.veylance.client.module.combat.ElytraTargetModule;
import ru.veylance.client.module.ModuleRegistry;
import ru.veylance.client.module.SliderSetting;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.ClientInput;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import ru.veylance.mixin.ClientInputAccessor;
import ru.veylance.client.util.Exceptions;

public final class AuraCombatController {
    private static final int count531 = 4;
    private static final int count532 = 2;
    private static final double coord107 = 6.0;
    private final AttackAuraModule attackAuraModule1;
    private Object state223;
    private final AuraRotationController auraRotationController1;
    private final CombatYawContinuity combatYawContinuity1;
    private final AuraMovementCorrection auraMovementCorrection;
    private Object state224;
    private Object state225;
    private boolean enabled183;
    private boolean enabled184;
    private boolean enabled185;
    private long stamp159;
    private long stamp160;
    private boolean enabled186;
    private boolean enabled187;
    private long stamp161;
    private boolean enabled188;
    private long stamp162;
    private Object state226;
    private Object state227;

    public AuraCombatController(AttackAuraModule attackAuraModule) {
        this.auraRotationController1 = new AuraRotationController();
        this.combatYawContinuity1 = new CombatYawContinuity();
        this.auraMovementCorrection = new AuraMovementCorrection();
        this.stamp160 = -1L;
        this.stamp161 = -1L;
        this.stamp162 = -1L;
        this.attackAuraModule1 = attackAuraModule;
    }

    public LivingEntity resolveLivingEntity5() {
        return (LivingEntity)resolveObject671(this);
    }

    public boolean check98() {
        return runStep182(this);
    }

    public boolean check99() {
        return runStep365(this);
    }

    public float compute157() {
        return runStep26(this);
    }

    public float compute155() {
        return runStep173(this);
    }

    public float compute158(float f) {
        return runStep314(this, f);
    }

    public float compute156(float f) {
        return runStep9(this, f);
    }

    public LookRotation resolveLookRotation2(float f) {
        return (LookRotation)resolveObject134(this, f);
    }

    public float compute160(LocalPlayer player) {
        return runStep340(this, player);
    }

    public float compute159(LocalPlayer player) {
        return runStep145(this, player);
    }

    public void update63(Minecraft mc, LocalPlayer player, float f) {
        execStep246(this, mc, player, f);
    }

    public void process163() {
        execStep766(this);
    }

    public boolean check101(LocalPlayer player) {
        return runStep73(this, player);
    }

    public boolean check100(Minecraft mc) {
        return runStep152(this, mc);
    }

    public boolean check97(Minecraft mc, LivingEntity living) {
        return runStep113(this, mc, living);
    }

    public void update60(Minecraft mc, LocalPlayer player) {
        execStep122(this, mc, player);
    }

    public InteractionRotationState.Rotation resolveRotation2(Minecraft mc, LocalPlayer player, float f, float f2) {
        return (InteractionRotationState.Rotation)resolveObject132(this, mc, player, f, f2);
    }

    public void update59(Minecraft mc, LocalPlayer player) {
        execStep500(this, mc, player);
    }

    public void update62(Minecraft mc, LocalPlayer player) {
        execStep711(this, mc, player);
    }

    public float compute161(LocalPlayer player) {
        return runStep154(this, player);
    }

    public void update64(Minecraft mc, LocalPlayer player) {
        execStep746(this, mc, player);
    }

    public void update61(Minecraft mc, LocalPlayer player) {
        execStep4(this, mc, player);
    }

    public void update58(Minecraft mc, LocalPlayer player) {
        execStep301(this, mc, player);
    }

    public void update65(Minecraft mc) {
        execStep396(this, mc);
    }

    public void reset() {
        resetImpl(this);
    }

    public void onDisable() {
        onDisableImpl(this);
    }

    public static void onDisableImpl(Object instance) {
        Object obj;
        boolean flag;
        label55: {
            CombatYawContinuity.restoreImpl(((AuraCombatController)instance).combatYawContinuity1);
            AuraMovementCorrection.restoreImpl(((AuraCombatController)instance).auraMovementCorrection);
            AuraRotationController.execStep367(((AuraCombatController)instance).auraRotationController1);
            obj = ((AuraCombatController)instance).state224;
            Minecraft minecraft = Minecraft.getInstance();
            if (obj != null) {
                LocalPlayer player = minecraft.player;
                if (obj == player) {
                    Object obj2 = ((AuraCombatController)instance).state225;
                    ClientLevel level = minecraft.level;
                    if (obj2 == level && ((AuraCombatController)instance).state225 != null) {
                        flag = true;
                        break label55;
                    }
                }
            }

            flag = false;
        }

        boolean obj3;
        if (flag && !evalCheck285(instance) && AuraRotationController.runStep88(((AuraCombatController)instance).auraRotationController1, obj)) {
            obj3 = true;
        } else {
            obj3 = false;
        }

        boolean obj4;
        if (flag && evalCheck285(instance) && AuraRotationController.runStep298(((AuraCombatController)instance).auraRotationController1, obj)) {
            obj4 = true;
        } else {
            obj4 = false;
        }

        if (!obj3 && !obj4) {
            AuraRotationController.resetImpl(((AuraCombatController)instance).auraRotationController1);
            ((AuraCombatController)instance).state226 = null;
            ((AuraCombatController)instance).state227 = null;
        } else {
            if (obj4) {
                AuraRotationController.execStep297(((AuraCombatController)instance).auraRotationController1);
            }

            ((AuraCombatController)instance).state226 = obj;
            Object obj5 = ((AuraCombatController)instance).state225;
            ((AuraCombatController)instance).state227 = obj5;
        }

        CombatAttackRules.reset();
        ((AuraCombatController)instance).enabled183 = false;
        ((AuraCombatController)instance).enabled185 = false;
        ((AuraCombatController)instance).stamp162 = -1L;
        ((AuraCombatController)instance).stamp161 = -1L;
        ((AuraCombatController)instance).stamp160 = -1L;
        ((AuraCombatController)instance).state223 = null;
        if (!obj3) {
            ((AuraCombatController)instance).state224 = null;
            ((AuraCombatController)instance).state225 = null;
        }
    }

    public static void resetImpl(Object instance) {
        CombatYawContinuity.restoreImpl(((AuraCombatController)instance).combatYawContinuity1);
        AuraMovementCorrection.restoreImpl(((AuraCombatController)instance).auraMovementCorrection);
        AuraRotationController.resetImpl(((AuraCombatController)instance).auraRotationController1);
        CombatAttackRules.reset();
        ((AuraCombatController)instance).enabled183 = false;
        ((AuraCombatController)instance).enabled185 = false;
        ((AuraCombatController)instance).stamp162 = -1L;
        ((AuraCombatController)instance).stamp161 = -1L;
        ((AuraCombatController)instance).stamp160 = -1L;
        ((AuraCombatController)instance).state226 = null;
        ((AuraCombatController)instance).state227 = null;
        ((AuraCombatController)instance).state223 = null;
        ((AuraCombatController)instance).state224 = null;
        ((AuraCombatController)instance).state225 = null;
    }

    public static void execStep301(Object obj, Object obj2, Object obj3) {
        CombatYawContinuity.restoreImpl(((AuraCombatController)obj).combatYawContinuity1);
        AuraRotationController.execStep367(((AuraCombatController)obj).auraRotationController1);
        AuraMovementCorrection.restoreImpl(((AuraCombatController)obj).auraMovementCorrection);
        if (evalCheck285(obj)) {
            AuraRotationController.execStep297(((AuraCombatController)obj).auraRotationController1);
        }

        ((AuraCombatController)obj).enabled183 = false;
        ((AuraCombatController)obj).enabled185 = false;
        ((AuraCombatController)obj).stamp162 = -1L;
        ((AuraCombatController)obj).stamp161 = -1L;
        ((AuraCombatController)obj).stamp160 = -1L;
    }

    public static void execStep500(Object obj, Object obj2, Object obj3) {
        CombatYawContinuity.restoreImpl(((AuraCombatController)obj).combatYawContinuity1);
        AuraRotationController.execStep367(((AuraCombatController)obj).auraRotationController1);
    }

    public static void execStep122(Object obj, Object obj2, Object obj3) {
        CombatYawContinuity.restoreImpl(((AuraCombatController)obj).combatYawContinuity1);
        AuraMovementCorrection.restoreImpl(((AuraCombatController)obj).auraMovementCorrection);
        AuraRotationController.execStep367(((AuraCombatController)obj).auraRotationController1);
        if (!((AuraCombatController)obj).attackAuraModule1.isEnabled()) {
            execStep429(obj, obj2, obj3);
            if (runStep155(obj, obj2, obj3)) {
                execStep327(obj, obj2, obj3);
            }
        } else {
            label165: {
                if (((AuraCombatController)obj).state224 == obj3) {
                    Object obj4 = ((AuraCombatController)obj).state225;
                    ClientLevel level = ((Minecraft)obj2).level;
                    if (obj4 == level) {
                        break label165;
                    }
                }

                resetImpl(obj);
            }

            ((AuraCombatController)obj).state224 = obj3;
            ClientLevel level2 = ((Minecraft)obj2).level;
            ((AuraCombatController)obj).state225 = level2;
            ((AuraCombatController)obj).enabled183 = false;
            ((AuraCombatController)obj).enabled185 = false;
            CombatAttackRules.update57((LocalPlayer)obj3);
            if (((Minecraft)obj2).player == obj3 && runStep142(obj, obj2)) {
                boolean obj5 = evalCheck390(obj, obj2, obj3);
                ((AuraCombatController)obj).stamp160 = -1L;
                if (!obj5) {
                    execStep327(obj, obj2, obj3);
                    if (evalCheck285(obj) && ((AuraCombatController)obj).state223 != null) {
                        Object obj6 = ((AuraCombatController)obj).state223;
                        if (evalCheck271(obj, obj3, obj6) && !evalCheck149(obj, obj2)) {
                            if (evalCheck191(obj, obj2, obj3)) {
                                ((AuraCombatController)obj).enabled185 = true;
                                ((LocalPlayer)obj3).setSprinting(false);
                            }

                            execStep378(obj, obj2, obj3);
                        }
                    }

                    return;
                }

                boolean obj7 = ((AuraCombatController)obj).enabled187;
                if (evalCheck149(obj, obj2)) {
                    if (evalCheck285(obj)) {
                        AuraRotationController.execStep297(((AuraCombatController)obj).auraRotationController1);
                    }

                    return;
                }

                AuraRotationController.execStep750(((AuraCombatController)obj).auraRotationController1, obj3, false);
                AttackAuraModule attackAuraModule = ((AuraCombatController)obj).attackAuraModule1;
                Object obj8 = ((AuraCombatController)obj).state223;
                boolean flag = CombatAttackRules.check92(attackAuraModule, (LocalPlayer)obj3, (LivingEntity)obj8);
                boolean flag2;
                if (!obj7 && evalCheck191(obj, obj2, obj3)) {
                    flag2 = true;
                } else {
                    flag2 = false;
                }

                boolean obj9 = obj7 || flag2;
                ((AuraCombatController)obj).enabled185 = obj9;
                boolean flag3;
                if (((AuraCombatController)obj).enabled185 && (((LocalPlayer)obj3).isSprinting() || CombatAttackRules.check96((LocalPlayer)obj3))) {
                    flag3 = true;
                } else {
                    flag3 = false;
                }

                boolean obj10;
                if (flag && AuraRotationController.runStep193(((AuraCombatController)obj).auraRotationController1)) {
                    obj10 = true;
                } else {
                    obj10 = false;
                }

                boolean obj12;
                label130: {
                    boolean obj11 = obj7 & obj10;
                    obj12 = false;
                    if (!((AuraCombatController)obj).enabled184 && flag && AuraRotationController.runStep193(((AuraCombatController)obj).auraRotationController1)) {
                        AttackAuraModule obj13 = ((AuraCombatController)obj).attackAuraModule1;
                        Object obj14 = ((AuraCombatController)obj).state223;
                        if (CombatAttackRules.check90(obj13, (Minecraft)obj2, (LocalPlayer)obj3, (LivingEntity)obj14)) {
                            obj12 = true;
                            if (evalCheck285(obj)) {
                                AuraRotationController.execStep97(((AuraCombatController)obj).auraRotationController1, obj3);
                            }

                            AuraRotationController.execStep372(((AuraCombatController)obj).auraRotationController1);
                            break label130;
                        }
                    }

                    if (flag3) {
                        ((LocalPlayer)obj3).setSprinting(false);
                        if (obj11) {
                            Object obj15 = AttackAuraModule.resolveObject156(((AuraCombatController)obj).attackAuraModule1);
                            AttackAuraModule attackAuraModule2 = ((AuraCombatController)obj).attackAuraModule1;
                            AuraOffhandSwap.runStep98(obj15, attackAuraModule2, obj3);
                        }
                    } else {
                        label172: {
                            if (((AuraCombatController)obj).enabled187
                                && !flag
                                && !((AuraCombatController)obj).enabled184
                                && AuraRotationController.runStep193(((AuraCombatController)obj).auraRotationController1)
                                && AuraRotationController.runStep260(((AuraCombatController)obj).auraRotationController1)) {
                                AttackAuraModule obj16 = ((AuraCombatController)obj).attackAuraModule1;
                                Object obj17 = ((AuraCombatController)obj).state223;
                                if (CombatAttackRules.check94(obj16, (Minecraft)obj2, (LocalPlayer)obj3, (LivingEntity)obj17)) {
                                    AuraRotationController.execStep573(((AuraCombatController)obj).auraRotationController1);
                                    break label172;
                                }
                            }

                            if (obj11) {
                                AttackAuraModule obj18 = ((AuraCombatController)obj).attackAuraModule1;
                                Object obj19 = ((AuraCombatController)obj).state223;
                                if (CombatAttackRules.check95(obj18, (Minecraft)obj2, (LocalPlayer)obj3, (LivingEntity)obj19)) {
                                    AttackAuraModule obj20 = ((AuraCombatController)obj).attackAuraModule1;
                                    Object obj21 = ((AuraCombatController)obj).state223;
                                    obj12 = CombatAttackRules.check89(obj20, (Minecraft)obj2, (LocalPlayer)obj3, (LivingEntity)obj21);
                                    if (obj12 && evalCheck285(obj)) {
                                        AuraRotationController.execStep97(((AuraCombatController)obj).auraRotationController1, obj3);
                                    }

                                    if (obj12) {
                                        AuraRotationController.execStep372(((AuraCombatController)obj).auraRotationController1);
                                    }

                                    if (obj12) {
                                        ElytraTargetModule obj22 = ElytraTargetModule.active();
                                        if (obj22 != null) {
                                            Object obj23 = ((AuraCombatController)obj).state223;
                                            ElytraTargetModule.execStep594(obj22, obj23);
                                        }
                                    }
                                    break label172;
                                }
                            }

                            if (!((AuraCombatController)obj).enabled187 && flag && !((AuraCombatController)obj).enabled184) {
                                execStep378(obj, obj2, obj3);
                            }
                        }
                    }
                }

                AuraRotationController.execStep367(((AuraCombatController)obj).auraRotationController1);
                if (evalCheck285(obj) && !obj12 && !((AuraCombatController)obj).enabled184) {
                    AuraRotationController.execStep297(((AuraCombatController)obj).auraRotationController1);
                    return;
                }

                AuraRotationController.execStep750(((AuraCombatController)obj).auraRotationController1, obj3, true);
                boolean flag4 = AuraRotationController.runStep253(((AuraCombatController)obj).auraRotationController1, obj3);
                ((AuraCombatController)obj).enabled183 = flag4;
                return;
            }

            resetImpl(obj);
        }
    }

    public static void execStep4(Object obj, Object obj2, Object obj3) {
        CombatYawContinuity.restoreImpl(((AuraCombatController)obj).combatYawContinuity1);
        execStep540(obj, obj2, obj3);
        ModuleRegistry instance = ModuleRegistry.INSTANCE;
        Class<AutoCrystallModule> clazz = AutoCrystallModule.class;
        AutoCrystallModule autoCrystallModule = (AutoCrystallModule)instance.getByClass(clazz);
        CombatYawContinuity combatYawContinuity = ((AuraCombatController)obj).combatYawContinuity1;
        boolean flag = AuraRotationController.runStep337(((AuraCombatController)obj).auraRotationController1, obj3);
        boolean flag2;
        if (flag || autoCrystallModule != null && AutoCrystallModule.runStep42(autoCrystallModule, obj3)) {
            flag2 = true;
        } else {
            flag2 = false;
        }

        CombatYawContinuity.applyImpl(combatYawContinuity, obj2, obj3, flag2);
    }

    public static void execStep766(Object obj) {
        long obj2 = ((AuraCombatController)obj).stamp159 + 1L;
        ((AuraCombatController)obj).stamp159 = obj2;
    }

    public static boolean runStep113(Object obj, Object obj2, Object obj3) {
        return CombatTargetSelector.canAttack(((AuraCombatController)obj).attackAuraModule1, (Minecraft)obj2, (LivingEntity)obj3);
    }

    public static void execStep711(Object obj, Object obj2, Object obj3) {
        if (((AuraCombatController)obj).state224 == obj3
            && ((AuraCombatController)obj).enabled183
            && AuraRotationController.runStep303(((AuraCombatController)obj).auraRotationController1, obj3)) {
            AuraMovementCorrection obj4 = ((AuraCombatController)obj).auraMovementCorrection;
            AttackAuraModule attackAuraModule = ((AuraCombatController)obj).attackAuraModule1;
            Object obj5 = ((AuraCombatController)obj).state223;
            float f = AuraRotationController.runStep128(((AuraCombatController)obj).auraRotationController1, obj3);
            AuraMovementCorrection.correctImpulsesImpl(obj4, attackAuraModule, obj3, obj5, f);
        }
    }

    public static float runStep173(Object obj) {
        return AuraRotationController.runStep29(((AuraCombatController)obj).auraRotationController1);
    }

    public static float runStep9(Object obj, float f) {
        return AuraRotationController.runStep348(((AuraCombatController)obj).auraRotationController1, f);
    }

    public static float runStep26(Object obj) {
        return AuraRotationController.runStep229(((AuraCombatController)obj).auraRotationController1);
    }

    public static float runStep314(Object obj, float f) {
        return AuraRotationController.runStep3(((AuraCombatController)obj).auraRotationController1, f);
    }

    public static float runStep145(Object obj, Object obj2) {
        return AuraRotationController.runStep86(((AuraCombatController)obj).auraRotationController1, obj2);
    }

    public static float runStep340(Object obj, Object obj2) {
        return AuraRotationController.runStep128(((AuraCombatController)obj).auraRotationController1, obj2);
    }

    public static Object resolveObject671(Object obj) {
        return ((AuraCombatController)obj).state223;
    }

    public static boolean runStep182(Object obj) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null) {
            return false;
        }

        if (!((AuraCombatController)obj).attackAuraModule1.isEnabled()) {
            LocalPlayer player = minecraft.player;
            return runStep155(obj, minecraft, player);
        }

        if (!runStep142(obj, minecraft)) {
            return false;
        }

        AuraRotationController obj2 = ((AuraCombatController)obj).auraRotationController1;
        LocalPlayer player2 = minecraft.player;
        if (AuraRotationController.runStep104(obj2, player2)) {
            if (((AuraCombatController)obj).state223 == null) {
                return true;
            }

            Object obj3 = ((AuraCombatController)obj).state223;
            if (!runStep113(obj, minecraft, obj3)) {
                return true;
            }
        }

        if (((AuraCombatController)obj).state223 != null) {
            Object obj4 = ((AuraCombatController)obj).state223;
            if (runStep113(obj, minecraft, obj4)) {
                if (evalCheck285(obj)) {
                    AuraRotationController obj5 = ((AuraCombatController)obj).auraRotationController1;
                    LocalPlayer player3 = minecraft.player;
                    if (AuraRotationController.runStep298(obj5, player3)) {
                        return true;
                    }
                } else {
                    AuraRotationController obj6 = ((AuraCombatController)obj).auraRotationController1;
                    LocalPlayer player4 = minecraft.player;
                    if (AuraRotationController.runStep104(obj6, player4)) {
                        return true;
                    }
                }
            }
        }

        return false;
    }

    public static boolean runStep365(Object obj) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null) {
            return false;
        }

        if (!((AuraCombatController)obj).attackAuraModule1.isEnabled()) {
            return false;
        }

        if (!runStep142(obj, minecraft)) {
            return false;
        }

        if (((AuraCombatController)obj).state223 == null) {
            return false;
        }

        Object obj2 = ((AuraCombatController)obj).state223;
        if (!runStep113(obj, minecraft, obj2)) {
            return false;
        }

        AuraRotationController obj3 = ((AuraCombatController)obj).auraRotationController1;
        LocalPlayer player = minecraft.player;
        return AuraRotationController.runStep253(obj3, player);
    }

    public static Object resolveObject134(Object obj, float f) {
        return AuraRotationController.resolveObject299(((AuraCombatController)obj).auraRotationController1, f);
    }

    public static float runStep154(Object obj, Object obj2) {
        if (((AuraCombatController)obj).state224 == obj2 && ((AuraCombatController)obj).state223 != null) {
            Object obj3 = ((ChoiceSetting)AttackAuraModule.resolveObject635(((AuraCombatController)obj).attackAuraModule1)).getValue();
            String str = (String)obj3;
            if ("Target".equals(str)) {
                Minecraft minecraft = Minecraft.getInstance();
                if (!evalCheck149(obj, minecraft)) {
                    Object obj4 = ((AuraCombatController)obj).state223;
                    if (runStep113(obj, minecraft, obj4)) {
                        Object obj5 = ((AuraCombatController)obj).state223;
                        float f = AuraRotationController.runStep128(((AuraCombatController)obj).auraRotationController1, obj2);
                        return AuraMovementCorrection.targetYaw((LocalPlayer)obj2, (LivingEntity)obj5, f);
                    }
                }
            }

            return "Free".equals(str)
                    && ((AuraCombatController)obj).enabled183
                    && AuraRotationController.runStep303(((AuraCombatController)obj).auraRotationController1, obj2)
                ? AuraRotationController.runStep128(((AuraCombatController)obj).auraRotationController1, obj2)
                : ((LocalPlayer)obj2).getYRot();
        } else {
            return ((LocalPlayer)obj2).getYRot();
        }
    }

    public static boolean runStep152(Object obj, Object obj2) {
        return runStep142(obj, obj2) && !evalCheck149(obj, obj2);
    }

    public static void execStep246(Object obj, Object obj2, Object obj3, float f) {
        CombatYawContinuity.recordReferenceImpl(((AuraCombatController)obj).combatYawContinuity1, obj2, obj3, f);
    }

    public static void execStep746(Object obj, Object obj2, Object obj3) {
        if (((AuraCombatController)obj).state224 == obj3
            && ((AuraCombatController)obj).attackAuraModule1.isEnabled()
            && AuraOffhandSwap.runStep58(AttackAuraModule.resolveObject156(((AuraCombatController)obj).attackAuraModule1), obj3)) {
            ClientInput input = ((LocalPlayer)obj3).input;
            Input keyPresses = Input.EMPTY;
            input.keyPresses = keyPresses;
            ClientInputAccessor input2 = (ClientInputAccessor)((LocalPlayer)obj3).input;
            Vec2 zero = Vec2.ZERO;
            input2.veylance$setMoveVector(zero);
        }

        if (!evalCheck149(obj, obj2) && ((AuraCombatController)obj).state224 == obj3 && ((AuraCombatController)obj).state223 != null) {
            Object obj4 = ((AuraCombatController)obj).state223;
            if (runStep113(obj, obj2, obj4)) {
                if (((AuraCombatController)obj).enabled183 && AuraRotationController.runStep303(((AuraCombatController)obj).auraRotationController1, obj3)) {
                    AuraMovementCorrection obj5 = ((AuraCombatController)obj).auraMovementCorrection;
                    AttackAuraModule attackAuraModule = ((AuraCombatController)obj).attackAuraModule1;
                    Object obj6 = ((AuraCombatController)obj).state223;
                    float f = AuraRotationController.runStep128(((AuraCombatController)obj).auraRotationController1, obj3);
                    AuraMovementCorrection.correctInputImpl(obj5, attackAuraModule, obj3, obj6, f);
                } else {
                    Object obj7 = ((ChoiceSetting)AttackAuraModule.resolveObject635(((AuraCombatController)obj).attackAuraModule1)).getValue();
                    if ("Target".equals(obj7)) {
                        AuraMovementCorrection obj8 = ((AuraCombatController)obj).auraMovementCorrection;
                        AttackAuraModule attackAuraModule2 = ((AuraCombatController)obj).attackAuraModule1;
                        Object obj9 = ((AuraCombatController)obj).state223;
                        float yRot = ((LocalPlayer)obj3).getYRot();
                        AuraMovementCorrection.correctInputImpl(obj8, attackAuraModule2, obj3, obj9, yRot);
                    }
                }

                Object obj10 = ((SliderSetting)AttackAuraModule.resolveObject110(((AuraCombatController)obj).attackAuraModule1)).getValue();
                double d = ((Integer)obj10).intValue() / 10.0 + 1.0;
                if (!((AuraCombatController)obj).enabled184) {
                    Vec3 eyePosition = ((LocalPlayer)obj3).getEyePosition();
                    AABB box = BackTrackModule.resolveAABB((LivingEntity)((AuraCombatController)obj).state223);
                    double d2 = BackTrackGeometry.distanceToBoxSqr(eyePosition, box);
                    double d3 = d * d;
                    int i = d2 != d3 ? (!Double.isNaN(d2) && !Double.isNaN(d3) ? Double.compare(d2, d3) : 1) : 0;
                    if (i <= 0 && CriticalHitTiming.shouldDelayCeilingJump(((AuraCombatController)obj).attackAuraModule1, (LocalPlayer)obj3)) {
                        Input keyPresses2 = ((LocalPlayer)obj3).input.keyPresses;
                        ClientInput input3 = ((LocalPlayer)obj3).input;
                        boolean flag = keyPresses2.forward();
                        boolean flag2 = keyPresses2.backward();
                        boolean flag3 = keyPresses2.left();
                        boolean flag4 = keyPresses2.right();
                        boolean flag5 = keyPresses2.shift();
                        boolean flag6 = keyPresses2.sprint();
                        Input keyPresses3 = new Input(flag, flag2, flag3, flag4, false, flag5, flag6);
                        input3.keyPresses = keyPresses3;
                    }
                }

                return;
            }
        }
    }

    public static Object resolveObject132(Object obj, Object obj2, Object obj3, float f, float f2) {
        if (evalCheck146(obj, obj2, obj3)) {
            long obj4 = ((AuraCombatController)obj).stamp159;
            ((AuraCombatController)obj).stamp162 = obj4;
            CombatYawContinuity combatYawContinuity = ((AuraCombatController)obj).combatYawContinuity1;
            float f3 = AuraRotationController.runStep229(((AuraCombatController)obj).auraRotationController1);
            float f4 = CombatYawContinuity.unwrapImpl(combatYawContinuity, obj2, obj3, f3);
            float f5 = AuraRotationController.runStep29(((AuraCombatController)obj).auraRotationController1);
            return new InteractionRotationState.Rotation(f4, f5);
        } else {
            float obj5 = CombatYawContinuity.withOffsetImpl(((AuraCombatController)obj).combatYawContinuity1, obj2, obj3, f);
            return new InteractionRotationState.Rotation(obj5, f2);
        }
    }

    public static boolean runStep73(Object obj, Object obj2) {
        return ((AuraCombatController)obj).state224 == obj2 && ((AuraCombatController)obj).enabled185 && ((AuraCombatController)obj).attackAuraModule1.isEnabled();
    }

    public static void execStep396(Object obj, Object obj2) {
        if (!((AuraCombatController)obj).attackAuraModule1.isEnabled()) {
            LocalPlayer player = ((Minecraft)obj2).player;
            execStep429(obj, obj2, player);
        } else {
            Object obj3 = ((AuraCombatController)obj).state224;
            LocalPlayer player2 = ((Minecraft)obj2).player;
            if (obj3 == player2) {
                Object obj4 = ((AuraCombatController)obj).state225;
                ClientLevel level = ((Minecraft)obj2).level;
                if (obj4 == level && runStep142(obj, obj2)) {
                    if (((AuraCombatController)obj).state223 == null) {
                        return;
                    }

                    Object obj5 = ((AuraCombatController)obj).state223;
                    if (runStep113(obj, obj2, obj5)) {
                        return;
                    }

                    if (!evalCheck285(obj) && ((AuraCombatController)obj).state224 != null) {
                        AuraRotationController obj6 = ((AuraCombatController)obj).auraRotationController1;
                        Object obj7 = ((AuraCombatController)obj).state224;
                        AuraRotationController.runStep88(obj6, obj7);
                    }

                    label29: {
                        if (((AuraCombatController)obj).state224 != null) {
                            AuraRotationController obj8 = ((AuraCombatController)obj).auraRotationController1;
                            Object obj9 = ((AuraCombatController)obj).state224;
                            if (AuraRotationController.runStep138(obj8, obj9)) {
                                break label29;
                            }
                        }

                        AuraRotationController.execStep297(((AuraCombatController)obj).auraRotationController1);
                    }

                    ((AuraCombatController)obj).state223 = null;
                    return;
                }
            }

            resetImpl(obj);
        }
    }

    public static boolean evalCheck146(Object obj, Object obj2, Object obj3) {
        long obj4 = ((AuraCombatController)obj).stamp161;
        long l = ((AuraCombatController)obj).stamp159;
        if (Long.compare(obj4, l) == 0) {
            return ((AuraCombatController)obj).enabled188;
        }

        boolean obj5 = evalCheck201(obj, obj2, obj3);
        long l2 = ((AuraCombatController)obj).stamp159;
        ((AuraCombatController)obj).stamp161 = l2;
        ((AuraCombatController)obj).enabled188 = obj5;
        return obj5;
    }

    public static void execStep327(Object obj, Object obj2, Object obj3) {
        if (AuraRotationController.runStep138(((AuraCombatController)obj).auraRotationController1, obj3)) {
            if (evalCheck149(obj, obj2)) {
                AuraRotationController.execStep297(((AuraCombatController)obj).auraRotationController1);
            } else {
                AuraRotationController.execStep832(((AuraCombatController)obj).auraRotationController1, obj3);
                if (AuraRotationController.runStep253(((AuraCombatController)obj).auraRotationController1, obj3)) {
                    AuraRotationController.execStep750(((AuraCombatController)obj).auraRotationController1, obj3, true);
                    ((AuraCombatController)obj).enabled183 = true;
                }
            }
        }
    }

    public static boolean evalCheck149(Object obj, Object obj2) {
        LocalPlayer player = ((Minecraft)obj2).player;
        if (InteractionRotationState.hasMatch21()) {
            return true;
        } else if (((Minecraft)obj2).isPaused()) {
            return true;
        } else if (RotationController.check280(player)) {
            return true;
        } else if (player == null) {
            return false;
        } else if (evalCheck169(obj, obj2, player)) {
            return true;
        } else if (!CombatItemUseRules.canAttackWhileUsing(((AuraCombatController)obj).attackAuraModule1, player)) {
            return true;
        } else if (player.isHandsBusy()) {
            return true;
        } else {
            return ((Minecraft)obj2).gameMode == null ? false : ((Minecraft)obj2).gameMode.isDestroying();
        }
    }

    public static boolean runStep142(Object obj, Object obj2) {
        LocalPlayer player = ((Minecraft)obj2).player;
        ModuleRegistry instance = ModuleRegistry.INSTANCE;
        Class<AutoCrystallModule> clazz = AutoCrystallModule.class;
        AutoCrystallModule autoCrystallModule = (AutoCrystallModule)instance.getByClass(clazz);
        return autoCrystallModule != null && AutoCrystallModule.runStep329(autoCrystallModule, obj2)
            ? false
            : ((AuraCombatController)obj).attackAuraModule1.isEnabled()
                && player != null
                && ((Minecraft)obj2).level != null
                && ((Minecraft)obj2).gameMode != null
                && player.connection.hasClientLoaded()
                && player.isAlive()
                && !player.isSpectator()
                && !((Minecraft)obj2).gameMode.isSpectator()
                && ((Minecraft)obj2).getCameraEntity() == player;
    }

    public static void execStep378(Object obj, Object obj2, Object obj3) {
        Object obj4 = ((BooleanSetting)AttackAuraModule.resolveObject492(((AuraCombatController)obj).attackAuraModule1)).getValue();
        if ((Boolean)obj4) {
            boolean obj7;
            boolean flag;
            label55: {
                AttackAuraModule obj5 = ((AuraCombatController)obj).attackAuraModule1;
                Object obj6 = ((AuraCombatController)obj).state223;
                obj7 = CombatAttackRules.canPrepareAttack(obj5, (Minecraft)obj2, (LocalPlayer)obj3, (LivingEntity)obj6, 1);
                Object obj8 = ((BooleanSetting)AttackAuraModule.resolveObject495(((AuraCombatController)obj).attackAuraModule1)).getValue();
                if ((Boolean)obj8 && !((LocalPlayer)obj3).onGround()) {
                    double y = ((LocalPlayer)obj3).getDeltaMovement().y;
                    int i = y != 0.0 ? (!Double.isNaN(y) && !Double.isNaN(0.0) ? Double.compare(y, 0.0) : 1) : 0;
                    if (i < 0
                        && !((LocalPlayer)obj3).isInWater()
                        && !((LocalPlayer)obj3).onClimbable()
                        && !((LocalPlayer)obj3).isMobilityRestricted()
                        && !((LocalPlayer)obj3).isPassenger()
                        && !CriticalHitTiming.hasMatch11((LocalPlayer)obj3)) {
                        AttackAuraModule obj9 = ((AuraCombatController)obj).attackAuraModule1;
                        Object obj10 = ((AuraCombatController)obj).state223;
                        if (CombatAttackRules.canPrepareAim(obj9, (Minecraft)obj2, (LocalPlayer)obj3, (LivingEntity)obj10, 1)) {
                            flag = true;
                            break label55;
                        }
                    }
                }

                flag = false;
            }

            if (obj7 || flag) {
                ElytraTargetModule obj11 = ElytraTargetModule.active();
                if (obj11 != null) {
                    Object obj12 = ((AuraCombatController)obj).state223;
                    if (!ElytraTargetModule.runStep225(obj11, obj3, obj12)) {
                        return;
                    }
                }

                Object obj13 = AttackAuraModule.resolveObject156(((AuraCombatController)obj).attackAuraModule1);
                AttackAuraModule attackAuraModule = ((AuraCombatController)obj).attackAuraModule1;
                if (!AuraOffhandSwap.runStep98(obj13, attackAuraModule, obj3)) {
                    ((AuraCombatController)obj).enabled185 = true;
                    ((LocalPlayer)obj3).setSprinting(false);
                }
            }
        }
    }

    public static boolean runStep155(Object obj, Object obj2, Object obj3) {
        if (obj3 == null) {
            return false;
        } else if (((AuraCombatController)obj).state226 != obj3) {
            return false;
        } else if (((Minecraft)obj2).player != obj3) {
            return false;
        } else if (((AuraCombatController)obj).state227 == null) {
            return false;
        } else {
            Object obj4 = ((AuraCombatController)obj).state227;
            ClientLevel level = ((Minecraft)obj2).level;
            if (obj4 != level) {
                return false;
            } else {
                return AuraRotationController.runStep138(((AuraCombatController)obj).auraRotationController1, obj3)
                    ? true
                    : AuraRotationController.runStep298(((AuraCombatController)obj).auraRotationController1, obj3);
            }
        }
    }

    public static void execStep429(Object obj, Object obj2, Object obj3) {
        if (((AuraCombatController)obj).state226 != null && !runStep155(obj, obj2, obj3)) {
            resetImpl(obj);
        }
    }

    public static boolean evalCheck191(Object obj, Object obj2, Object obj3) {
        if (((AuraCombatController)obj).enabled184) {
            return false;
        }

        if (((AuraCombatController)obj).state223 == null) {
            return false;
        }

        Object obj4 = ((BooleanSetting)AttackAuraModule.resolveObject495(((AuraCombatController)obj).attackAuraModule1)).getValue();
        if (!(Boolean)obj4) {
            return false;
        }

        if (((LocalPlayer)obj3).onGround()) {
            return false;
        }

        double y = ((LocalPlayer)obj3).getDeltaMovement().y;
        int i = y != 0.0 ? (!Double.isNaN(y) && !Double.isNaN(0.0) ? Double.compare(y, 0.0) : 1) : 0;
        if (i >= 0 && !CombatMovementOverrides.isActive((LocalPlayer)obj3)) {
            return false;
        }

        if (((LocalPlayer)obj3).isInWater()) {
            return false;
        }

        if (((LocalPlayer)obj3).onClimbable()) {
            return false;
        }

        if (((LocalPlayer)obj3).isMobilityRestricted()) {
            return false;
        }

        if (((LocalPlayer)obj3).isPassenger()) {
            return false;
        }

        if (CriticalHitTiming.hasMatch11((LocalPlayer)obj3)) {
            return false;
        }

        AttackAuraModule obj5 = ((AuraCombatController)obj).attackAuraModule1;
        Object obj6 = ((AuraCombatController)obj).state223;
        return CombatAttackRules.canPrepareAim(obj5, (Minecraft)obj2, (LocalPlayer)obj3, (LivingEntity)obj6, 1);
    }

    public static void execStep540(Object obj, Object obj2, Object obj3) {
        AuraRotationController.execStep367(((AuraCombatController)obj).auraRotationController1);
        if (!((AuraCombatController)obj).attackAuraModule1.isEnabled()) {
            execStep429(obj, obj2, obj3);
            if (((AuraCombatController)obj).enabled183
                && runStep155(obj, obj2, obj3)
                && AuraRotationController.runStep253(((AuraCombatController)obj).auraRotationController1, obj3)) {
                AuraRotationController.execStep750(((AuraCombatController)obj).auraRotationController1, obj3, false);
            }
        } else {
            if (((Minecraft)obj2).player == obj3 && ((AuraCombatController)obj).state224 == obj3) {
                Object obj4 = ((AuraCombatController)obj).state225;
                ClientLevel level = ((Minecraft)obj2).level;
                if (obj4 == level) {
                    if (((AuraCombatController)obj).enabled183 && AuraRotationController.runStep253(((AuraCombatController)obj).auraRotationController1, obj3)) {
                        AuraRotationController.execStep750(((AuraCombatController)obj).auraRotationController1, obj3, false);
                        return;
                    }

                    if (!runStep142(obj, obj2)) {
                        ((AuraCombatController)obj).state223 = null;
                        ((AuraCombatController)obj).enabled185 = false;
                        CombatAttackRules.reset();
                        AuraRotationController.resetImpl(((AuraCombatController)obj).auraRotationController1);
                        return;
                    }

                    if (evalCheck149(obj, obj2)) {
                        return;
                    }

                    if (((AuraCombatController)obj).state223 != null) {
                        Object obj5 = ((AuraCombatController)obj).state223;
                        if (runStep113(obj, obj2, obj5)) {
                            return;
                        }
                    }

                    if (((AuraCombatController)obj).state223 != null && !evalCheck285(obj)) {
                        AuraRotationController.runStep88(((AuraCombatController)obj).auraRotationController1, obj3);
                    }

                    ((AuraCombatController)obj).state223 = null;
                    ((AuraCombatController)obj).enabled185 = false;
                    if (AuraRotationController.runStep138(((AuraCombatController)obj).auraRotationController1, obj3)) {
                        AuraRotationController.execStep750(((AuraCombatController)obj).auraRotationController1, obj3, false);
                    } else {
                        AuraRotationController.execStep297(((AuraCombatController)obj).auraRotationController1);
                    }

                    return;
                }
            }

            resetImpl(obj);
        }
    }

    public static boolean evalCheck271(Object obj, Object obj2, Object obj3) {
        Object obj4 = ((ChoiceSetting)AttackAuraModule.resolveObject255(((AuraCombatController)obj).attackAuraModule1)).getValue();
        if (!"Fov".equals(obj4)) {
            return true;
        }

        Vec3 eyePosition = ((LocalPlayer)obj2).getEyePosition();
        AABB box = BackTrackModule.resolveAABB((LivingEntity)obj3);
        float f = AuraRotationController.runStep128(((AuraCombatController)obj).auraRotationController1, obj2);
        float f2 = AuraRotationController.runStep86(((AuraCombatController)obj).auraRotationController1, obj2);
        Vec3 vec = AuraRotationController.resolveVec34(eyePosition, box, f, f2).subtract(eyePosition);
        double x = vec.x;
        double x2 = vec.x;
        double d = x * x2;
        double z = vec.z;
        double z2 = vec.z;
        double d2 = z * z2;
        double d3 = Math.sqrt(d + d2);
        double z3 = vec.z;
        double x3 = vec.x;
        float f3 = (float)Math.toDegrees(Math.atan2(z3, x3)) - 90.0F;
        float f4 = (float)(-Math.toDegrees(Math.atan2(vec.y, d3)));
        float f5 = AuraRotationController.runStep128(((AuraCombatController)obj).auraRotationController1, obj2);
        float f6 = Mth.wrapDegrees(f3 - f5);
        float f7 = AuraRotationController.runStep86(((AuraCombatController)obj).auraRotationController1, obj2);
        float f8 = f4 - f7;
        float f9 = f6 * f6;
        float f10 = f8 * f8;
        double d4 = Math.sqrt(f9 + f10);
        Object obj5 = ((SliderSetting)AttackAuraModule.resolveObject287(((AuraCombatController)obj).attackAuraModule1)).getValue();
        double d5 = ((Integer)obj5).intValue() / 2.0;
        int i = d4 != d5 ? (!Double.isNaN(d4) && !Double.isNaN(d5) ? Double.compare(d4, d5) : 1) : 0;
        return i <= 0;
    }

    public static boolean evalCheck285(Object obj) {
        Object obj2 = ((ChoiceSetting)AttackAuraModule.resolveObject426(((AuraCombatController)obj).attackAuraModule1)).getValue();
        return "Snap".equals(obj2);
    }

    public static boolean evalCheck390(Object obj, Object obj2, Object obj3) {
        long obj5 = ((AuraCombatController)obj).stamp160;
        long l = ((AuraCombatController)obj).stamp159;
        if (Long.compare(obj5, l) == 0) {
            return ((AuraCombatController)obj).enabled186;
        }

        long obj6 = ((AuraCombatController)obj).stamp159;
        ((AuraCombatController)obj).stamp160 = obj6;
        ((AuraCombatController)obj).enabled186 = false;
        ((AuraCombatController)obj).enabled187 = false;
        Object obj7 = ((AuraCombatController)obj).state223;
        ((AuraCombatController)obj).state223 = null;
        Object obj8;
        if (obj7 != null && CombatTargetSelector.canAttackFrom(((AuraCombatController)obj).attackAuraModule1, (Minecraft)obj2, (LocalPlayer)obj3, (LivingEntity)obj7)) {
            obj8 = obj7;
        } else {
            obj8 = CombatTargetSelector.findByFov(((AuraCombatController)obj).attackAuraModule1, (Minecraft)obj2, (LocalPlayer)obj3);
        }

        ((AuraCombatController)obj).state223 = obj8;
        if (((AuraCombatController)obj).state223 == null && evalCheck69(obj) && evalCheck180(obj, obj2, obj3, obj7)) {
            ((AuraCombatController)obj).state223 = obj7;
        }

        BackTrackModule.process151((LivingEntity)((AuraCombatController)obj).state223);
        if (((AuraCombatController)obj).state223 == null) {
            if (obj7 != null && !evalCheck285(obj)) {
                AuraRotationController.runStep88(((AuraCombatController)obj).auraRotationController1, obj3);
            }

            if (!AuraRotationController.runStep138(((AuraCombatController)obj).auraRotationController1, obj3)) {
                AuraRotationController.execStep297(((AuraCombatController)obj).auraRotationController1);
            }

            return false;
        } else {
            ((AuraCombatController)obj).enabled184 = false;
            ElytraTargetModule elytraTargetModule = ElytraTargetModule.active();
            if (elytraTargetModule != null) {
                Object obj9 = ((AuraCombatController)obj).state223;
                boolean flag = AuraRotationController.runStep253(((AuraCombatController)obj).auraRotationController1, obj3);
                float f;
                if (flag) {
                    f = AuraRotationController.runStep229(((AuraCombatController)obj).auraRotationController1);
                } else {
                    f = ((LocalPlayer)obj3).getYRot();
                }

                boolean obj10 = AuraRotationController.runStep253(((AuraCombatController)obj).auraRotationController1, obj3);
                float f2;
                if (obj10) {
                    f2 = AuraRotationController.runStep29(((AuraCombatController)obj).auraRotationController1);
                } else {
                    f2 = ((LocalPlayer)obj3).getXRot();
                }

                Object obj11 = ((SliderSetting)AttackAuraModule.resolveObject110(((AuraCombatController)obj).attackAuraModule1)).getValue();
                double d = ((Integer)obj11).intValue() / 10.0;
                Object obj12 = ElytraTargetModule.resolveObject731(elytraTargetModule, obj3, obj9, f, f2, d);
                if (obj12 != null) {
                    ((AuraCombatController)obj).enabled184 = true;
                    AuraRotationController.execStep605(((AuraCombatController)obj).auraRotationController1, false);
                    AuraRotationController auraRotationController = ((AuraCombatController)obj).auraRotationController1;
                    AttackAuraModule attackAuraModule = ((AuraCombatController)obj).attackAuraModule1;
                    float f3 = ((float[])obj12)[0];
                    float f4 = ((float[])obj12)[1];
                    AuraRotationController.execStep270(auraRotationController, attackAuraModule, obj3, f3, f4);
                    ((AuraCombatController)obj).enabled186 = true;
                    return true;
                }
            }

            boolean obj4;
            boolean flag2;
            boolean flag3;
            boolean flag4;
            boolean flag5;
            label145: {
                label166: {
                    AttackAuraModule obj13 = ((AuraCombatController)obj).attackAuraModule1;
                    Object obj14 = ((AuraCombatController)obj).state223;
                    obj4 = CombatAttackRules.check91(obj13, (Minecraft)obj2, (LocalPlayer)obj3, (LivingEntity)obj14);
                    flag2 = obj4;
                    Object obj15 = ((ChoiceSetting)AttackAuraModule.resolveObject426(((AuraCombatController)obj).attackAuraModule1)).getValue();
                    flag3 = "FunTime 2".equals(obj15);
                    Object obj16 = ((ChoiceSetting)AttackAuraModule.resolveObject426(((AuraCombatController)obj).attackAuraModule1)).getValue();
                    flag4 = "Neuro".equals(obj16);
                    label142:
                    if (!flag2) {
                        if (flag3) {
                            AttackAuraModule obj17 = ((AuraCombatController)obj).attackAuraModule1;
                            Object obj18 = ((AuraCombatController)obj).state223;
                            if (CombatAttackRules.canPrepareAim(obj17, (Minecraft)obj2, (LocalPlayer)obj3, (LivingEntity)obj18, 4)) {
                                break label142;
                            }
                        }

                        if (!flag4) {
                            break label166;
                        }

                        AttackAuraModule obj19 = ((AuraCombatController)obj).attackAuraModule1;
                        Object obj20 = ((AuraCombatController)obj).state223;
                        if (!CombatAttackRules.canPrepareAttack(obj19, (Minecraft)obj2, (LocalPlayer)obj3, (LivingEntity)obj20, 2)) {
                            break label166;
                        }
                    }

                    flag5 = true;
                    break label145;
                }

                flag5 = false;
            }

            boolean obj22;
            label167: {
                label129:
                if (flag5) {
                    if (elytraTargetModule != null) {
                        Object obj21 = ((AuraCombatController)obj).state223;
                        if (!ElytraTargetModule.runStep225(elytraTargetModule, obj3, obj21)) {
                            break label129;
                        }
                    }

                    obj22 = true;
                    break label167;
                }

                obj22 = false;
            }

            boolean obj23 = flag2 && obj22;
            ((AuraCombatController)obj).enabled187 = obj23;
            if (evalCheck285(obj)) {
                AuraRotationController.execStep297(((AuraCombatController)obj).auraRotationController1);
                if (!((AuraCombatController)obj).enabled187) {
                    return false;
                }

                Object obj24 = ((AuraCombatController)obj).state223;
                if (!evalCheck271(obj, obj3, obj24)) {
                    return false;
                }
            }

            boolean obj25;
            if (!flag2 && elytraTargetModule == null && CriticalHitTiming.hasLowCeiling((LocalPlayer)obj3) && evalCheck191(obj, obj2, obj3)) {
                obj25 = true;
            } else {
                obj25 = false;
            }

            AuraRotationController obj26 = ((AuraCombatController)obj).auraRotationController1;
            boolean flag6 = ((AuraCombatController)obj).enabled187;
            boolean flag7 = flag6 || obj25;
            AuraRotationController.execStep605(obj26, flag7);
            if (evalCheck69(obj)) {
                AuraRotationController obj27 = ((AuraCombatController)obj).auraRotationController1;
                int i = calcNum107(obj, obj2, obj3, obj4);
                AuraRotationController.execStep114(obj27, i);
            }

            AuraRotationController obj28 = ((AuraCombatController)obj).auraRotationController1;
            boolean miss = CombatAttackRules.canMiss((Minecraft)obj2, (LocalPlayer)obj3);
            AuraRotationController.execStep855(obj28, miss);
            AuraRotationController auraRotationController2 = ((AuraCombatController)obj).auraRotationController1;
            Object obj29 = ((ChoiceSetting)AttackAuraModule.resolveObject255(((AuraCombatController)obj).attackAuraModule1)).getValue();
            String str = (String)obj29;
            AuraRotationController.execStep279(auraRotationController2, str);
            AuraRotationController auraRotationController3 = ((AuraCombatController)obj).auraRotationController1;
            AttackAuraModule attackAuraModule2 = ((AuraCombatController)obj).attackAuraModule1;
            Object obj30 = ((AuraCombatController)obj).state223;
            boolean flag8 = (flag3 || flag4) && obj22 || obj25;
            boolean flag9 = ((AuraCombatController)obj).enabled187;
            AuraRotationController.aimImpl(auraRotationController3, attackAuraModule2, obj3, obj30, flag8, flag9);
            ((AuraCombatController)obj).enabled186 = true;
            return true;
        }
    }

    public static boolean evalCheck69(Object obj) {
        Object obj2 = ((ChoiceSetting)AttackAuraModule.resolveObject426(((AuraCombatController)obj).attackAuraModule1)).getValue();
        String str = (String)obj2;
        return runStep380(obj) || "FunTime 1".equals(str) || "Sloth".equals(str);
    }

    public static boolean evalCheck169(Object obj, Object obj2, Object obj3) {
        if (!InteractionRotationState.hasCachedRotation((Minecraft)obj2, (LocalPlayer)obj3)) {
            return false;
        }

        long obj4 = ((AuraCombatController)obj).stamp162;
        long l = ((AuraCombatController)obj).stamp159;
        return Long.compare(obj4, l) != 0;
    }

    public static boolean evalCheck180(Object obj, Object obj2, Object obj3, Object obj4) {
        if (obj4 == null) {
            return false;
        }

        if (!CombatTargetSelector.canAttack(((AuraCombatController)obj).attackAuraModule1, (Minecraft)obj2, (LivingEntity)obj4)) {
            return false;
        }

        Vec3 eyePosition = ((LocalPlayer)obj3).getEyePosition();
        AABB box = BackTrackModule.resolveAABB((LivingEntity)obj4);
        double d = BackTrackGeometry.distanceToBoxSqr(eyePosition, box);
        int i = d != 36.0 ? (!Double.isNaN(d) && !Double.isNaN(36.0) ? Double.compare(d, 36.0) : 1) : 0;
        return i > 0 ? false : AuraWallChecks.canAttack(((AuraCombatController)obj).attackAuraModule1, (LocalPlayer)obj3, (LivingEntity)obj4);
    }

    public static boolean evalCheck201(Object obj, Object obj2, Object obj3) {
        if (!((AuraCombatController)obj).attackAuraModule1.isEnabled()) {
            return false;
        }

        if (((Minecraft)obj2).player != obj3) {
            return false;
        }

        if (!runStep142(obj, obj2)) {
            return false;
        }

        if (evalCheck149(obj, obj2)) {
            return false;
        }

        if (CombatItemUseRules.holdsUsePriorityItemImpl(obj3)) {
            return false;
        }

        label37: {
            if (((AuraCombatController)obj).state224 == obj3) {
                Object obj4 = ((AuraCombatController)obj).state225;
                ClientLevel level = ((Minecraft)obj2).level;
                if (obj4 == level) {
                    break label37;
                }
            }

            resetImpl(obj);
        }

        ((AuraCombatController)obj).state224 = obj3;
        ClientLevel level2 = ((Minecraft)obj2).level;
        ((AuraCombatController)obj).state225 = level2;
        CombatAttackRules.update57((LocalPlayer)obj3);
        if (!evalCheck390(obj, obj2, obj3)) {
            return false;
        }

        if (!evalCheck285(obj)) {
            return true;
        }

        if (evalCheck401(obj, obj2, obj3)) {
            return true;
        }

        AuraRotationController.execStep297(((AuraCombatController)obj).auraRotationController1);
        ((AuraCombatController)obj).enabled186 = false;
        return false;
    }

    public static int calcNum107(Object obj, Object obj2, Object obj3, boolean flag) {
        Object obj4 = obj;
        Object obj5 = obj2;
        Object obj6 = obj3;
        if (flag) {
            return 0;
        }

        AttackAuraModule obj7 = ((AuraCombatController)obj).attackAuraModule1;
        Object obj8 = ((AuraCombatController)obj).state223;
        if (!CombatAttackRules.canPrepareAim(obj7, (Minecraft)obj2, (LocalPlayer)obj3, (LivingEntity)obj8, 20)) {
            return 20;
        }

        int obj9 = 0;
        int i = 20;

        while (obj9 < i) {
            int obj10 = obj9 + i >>> 1;
            AttackAuraModule attackAuraModule = ((AuraCombatController)obj4).attackAuraModule1;
            Object obj11 = ((AuraCombatController)obj4).state223;
            if (CombatAttackRules.canPrepareAim(attackAuraModule, (Minecraft)obj5, (LocalPlayer)obj6, (LivingEntity)obj11, obj10)) {
                i = obj10;
            } else {
                obj9 = obj10 + 1;
            }
        }

        int obj12 = CriticalHitTiming.ticksUntilCritical(((AuraCombatController)obj4).attackAuraModule1, (Minecraft)obj5, (LocalPlayer)obj6, 20);
        int i2 = Math.max(obj9, obj12);
        int i3 = Math.max(1, i2);
        return Math.min(20, i3);
    }

    public static boolean runStep380(Object obj) {
        Object obj2 = ((ChoiceSetting)AttackAuraModule.resolveObject426(((AuraCombatController)obj).attackAuraModule1)).getValue();
        return "Shard".equals(obj2);
    }

    public static boolean evalCheck401(Object obj, Object obj2, Object obj3) {
        Object obj4 = obj;
        Object obj5 = obj2;
        Object obj6 = obj3;
        if (!((AuraCombatController)obj).enabled187) {
            return false;
        }

        AuraRotationController.execStep750(((AuraCombatController)obj).auraRotationController1, obj3, false);

        boolean flag;
        try {
            label28: {
                AttackAuraModule obj7 = ((AuraCombatController)obj4).attackAuraModule1;
                Object obj8 = ((AuraCombatController)obj4).state223;
                if (CombatAttackRules.check92(obj7, (LocalPlayer)obj6, (LivingEntity)obj8)) {
                    AttackAuraModule obj9 = ((AuraCombatController)obj4).attackAuraModule1;
                    Object obj10 = ((AuraCombatController)obj4).state223;
                    if (CombatAttackRules.check95(obj9, (Minecraft)obj5, (LocalPlayer)obj6, (LivingEntity)obj10)) {
                        flag = true;
                        break label28;
                    }
                }

                flag = false;
            }
        } catch (Throwable failure) {
            AuraRotationController.execStep367(((AuraCombatController)obj).auraRotationController1);
            throw Exceptions.rethrow(failure);
        }

        AuraRotationController.execStep367(((AuraCombatController)obj).auraRotationController1);
        return flag;


    }
}
