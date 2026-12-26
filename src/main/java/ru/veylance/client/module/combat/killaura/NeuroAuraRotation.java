package ru.veylance.client.module.combat.killaura;
import ru.veylance.client.module.combat.BackTrackModule;
import ru.veylance.client.neuro.NeuroRotationDriver;
import ru.veylance.client.neuro.NeuroRotationService;

import java.util.Random;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class NeuroAuraRotation {
    private final NeuroRotationDriver driver;
    private final float[] rotationDelta;
    private int targetId;
    private boolean attackReady;

    public NeuroAuraRotation() {
        Random random = new Random();
        this.driver = new NeuroRotationDriver(random);
        this.rotationDelta = new float[2];
        this.targetId = -1;
    }

    public void reset() {
        resetImpl(this);
    }

    public void setAttackReady(boolean ready) {
        setAttackReadyImpl(this, ready);
    }

    public void onAttack() {
        onAttackImpl(this);
    }

    public void apply(AuraRotationController controller, LocalPlayer player, Vec3 eyePosition, LivingEntity target, boolean flag, double attackRange) {
        applyImpl(this, controller, player, eyePosition, target, flag, attackRange);
    }

    public static void applyImpl(Object instance, Object controller, Object player, Object eyePosition, Object target, boolean flag, double attackRange) {
        boolean obj = flag;
        AuraRotationController.clearSmoothVisualStateImpl(controller);
        NeuroRotationService neuroRotationService = NeuroRotationService.get();
        if (NeuroRotationService.isRecordingImpl(neuroRotationService)) {
            float yRot = ((LocalPlayer)player).getYRot();
            float xRot = ((LocalPlayer)player).getXRot();
            AuraRotationController.setRotationAnglesImpl(controller, yRot, xRot);
            resetImpl(instance);
        } else {
            AABB obj2;
            float[] floats;
            float f3;
            float f4;
            boolean flag2;
            boolean flag3;
            float f;
            float f2;
            label101: {
                label100: {
                    f = AuraRotationController.rotationYawImpl(controller);
                    f2 = AuraRotationController.rotationPitchImpl(controller);
                    obj2 = BackTrackModule.resolveAABB((LivingEntity)target);
                    double x = ((Vec3)eyePosition).x;
                    double y = ((Vec3)eyePosition).y;
                    double z = ((Vec3)eyePosition).z;
                    double minX = obj2.minX;
                    double minY = obj2.minY;
                    double minZ = obj2.minZ;
                    double maxX = obj2.maxX;
                    double maxY = obj2.maxY;
                    double maxZ = obj2.maxZ;
                    floats = AimMath.compute168(x, y, z, minX, minY, minZ, maxX, maxY, maxZ);
                    f3 = MouseRotationQuantizer.gcd();
                    f4 = ((LocalPlayer)player).getAttackStrengthScale(0.0F);
                    boolean attackReady = ((NeuroAuraRotation)instance).attackReady;
                    if (!attackReady && !obj) {
                        double obj3 = floats[4];
                        double d = attackRange + 0.5;
                        int i = obj3 != d ? (!Double.isNaN(obj3) && !Double.isNaN(d) ? Double.compare(obj3, d) : 1) : 0;
                        if (i > 0) {
                            break label100;
                        }

                        int obj4 = f4 != 0.72F ? (!Float.isNaN(f4) && !Float.isNaN(0.72F) ? Float.compare(f4, 0.72F) : -1) : 0;
                        if (obj4 < 0) {
                            break label100;
                        }
                    }

                    flag2 = true;
                    flag3 = true;
                    break label101;
                }

                flag2 = false;
                flag3 = false;
            }

            Object currentResult = NeuroRotationService.currentImpl(neuroRotationService);
            if (currentResult == null) {
                boolean attackReady2 = ((NeuroAuraRotation)instance).attackReady;
                float f5;
                if (attackReady2) {
                    f5 = 0.85F;
                } else if (flag3) {
                    f5 = 0.55F;
                } else {
                    f5 = 0.35F;
                }

                boolean attackReady3 = ((NeuroAuraRotation)instance).attackReady;
                float f6;
                if (attackReady3) {
                    f6 = 0.85F;
                } else if (flag3) {
                    f6 = 0.5F;
                } else {
                    f6 = 0.3F;
                }

                float obj5 = AimMath.wrapDegrees(floats[0] - f) * f5;
                float f7 = -54.0F;
                float f8 = Mth.clamp(obj5, f7, 54.0F);
                float f9 = (floats[1] - f2) * f6;
                float f10 = -38.0F;
                float f11 = Mth.clamp(f9, f10, 38.0F);
                int i2 = f3 != 0.0F ? (!Float.isNaN(f3) && !Float.isNaN(0.0F) ? Float.compare(f3, 0.0F) : -1) : 0;
                if (i2 > 0) {
                    f8 = Math.round(f8 / f3) * f3;
                    f11 = Math.round(f11 / f3) * f3;
                }

                float obj6 = f + f8;
                float f12 = f2 + f11;
                float f13 = -90.0F;
                float f14 = Mth.clamp(f12, f13, 90.0F);
                if (((NeuroAuraRotation)instance).attackReady) {
                    float pickRadius = ((LivingEntity)target).getPickRadius();
                    Object obj7 = AimMath.resolveObject381(eyePosition, obj2, pickRadius, attackRange, f, f2, obj6, f14, f3);
                    if (obj7 != null) {
                        obj6 = ((float[])obj7)[0];
                        f14 = ((float[])obj7)[1];
                    }
                }

                AuraRotationController.setRotationAnglesImpl(controller, obj6, f14);
            } else {
                int id = ((LivingEntity)target).getId();
                int targetId = ((NeuroAuraRotation)instance).targetId;
                if (id != targetId) {
                    resetImpl(instance);
                    int id2 = ((LivingEntity)target).getId();
                    ((NeuroAuraRotation)instance).targetId = id2;
                }

                NeuroRotationDriver driver = ((NeuroAuraRotation)instance).driver;
                boolean flag4 = ((LocalPlayer)player).onGround();
                boolean attackReady4 = ((NeuroAuraRotation)instance).attackReady;
                float[] rotationDelta = ((NeuroAuraRotation)instance).rotationDelta;
                NeuroRotationDriver.stepWithAttackStateImpl(
                    driver, currentResult, f, f2, floats, f4, flag4, attackReady4, flag2, f3, rotationDelta
                );
                float f15 = ((NeuroAuraRotation)instance).rotationDelta[0];
                float f16 = f + f15;
                float f17 = ((NeuroAuraRotation)instance).rotationDelta[1];
                float f18 = f2 + f17;
                float f19 = -90.0F;
                float f20 = Mth.clamp(f18, f19, 90.0F);
                if (((NeuroAuraRotation)instance).attackReady) {
                    float pickRadius2 = ((LivingEntity)target).getPickRadius();
                    Object obj8 = AimMath.resolveObject381(eyePosition, obj2, pickRadius2, attackRange, f, f2, f16, f20, f3);
                    if (obj8 != null) {
                        f16 = ((float[])obj8)[0];
                        f20 = ((float[])obj8)[1];
                        NeuroRotationDriver driver2 = ((NeuroAuraRotation)instance).driver;
                        float f21 = f16 - f;
                        float f22 = f20 - f2;
                        NeuroRotationDriver.recordCorrectionImpl(driver2, f21, f22);
                    }
                }

                AuraRotationController.setRotationAnglesImpl(controller, f16, f20);
            }
        }
    }

    public static void onAttackImpl(Object instance) {
        NeuroRotationDriver.onAttackImpl(((NeuroAuraRotation)instance).driver);
    }

    public static void resetImpl(Object instance) {
        NeuroRotationDriver.resetImpl(((NeuroAuraRotation)instance).driver);
        ((NeuroAuraRotation)instance).targetId = -1;
    }

    public static void setAttackReadyImpl(Object instance, boolean ready) {
        ((NeuroAuraRotation)instance).attackReady = ready;
    }
}
