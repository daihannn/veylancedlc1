package ru.veylance.client.util;

import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;

public final class NavigationLookController {
    private final Random random;
    private float responseGain;
    private float noiseAmplitude;
    private float lastObservedYaw;
    private float observedTurnAngle;
    private float observedPeakYawStep;
    private int observedTurnDirection;
    private int observedTurnTicks;
    private float yawVelocity;
    private float pitchVelocity;
    private float yawResidual;
    private float pitchResidual;
    private float delayedTargetYaw;
    private float lastOvershootTargetYaw;
    private float yawOvershoot;
    private float yawErrorEnvelope;
    private float previousTargetYaw;
    private float targetYawVelocity;
    private float heldTargetPitch;
    private int reactionTicks;
    private int handsOffTicks;
    private float lastAppliedYaw;
    private float lastAppliedPitch;
    private float noisePhaseA;
    private float noisePhaseB;

    public NavigationLookController() {
        this.random = new Random();
        this.responseGain = 0.34F;
        this.noiseAmplitude = 0.1F;
        this.lastObservedYaw = Float.intBitsToFloat(2143289344);
        this.delayedTargetYaw = Float.intBitsToFloat(2143289344);
        this.lastOvershootTargetYaw = Float.intBitsToFloat(2143289344);
        this.previousTargetYaw = Float.intBitsToFloat(2143289344);
        this.heldTargetPitch = Float.intBitsToFloat(2143289344);
        this.lastAppliedYaw = Float.intBitsToFloat(2143289344);
        this.lastAppliedPitch = Float.intBitsToFloat(2143289344);
        this.noisePhaseA = this.random.nextFloat() * 6.28F;
        this.noisePhaseB = this.random.nextFloat() * 6.28F;
    }

    public void reset() {
        resetImpl(this);
    }

    public boolean handsOff() {
        Object instance = this;
        int handsOffTicks = ((NavigationLookController)instance).handsOffTicks;
        return handsOffTicks > 0;
        }

    public void turn(LocalPlayer player, float targetYaw, float targetPitch) {
        turnImpl(this, player, targetYaw, targetPitch);
    }

    public void watch(LocalPlayer player) {
        watchImpl(this, player);
    }

    public static void resetImpl(Object instance) {
        ((NavigationLookController)instance).pitchResidual = 0.0F;
        ((NavigationLookController)instance).yawResidual = 0.0F;
        ((NavigationLookController)instance).pitchVelocity = 0.0F;
        ((NavigationLookController)instance).yawVelocity = 0.0F;
        float f = Float.intBitsToFloat(2143289344);
        ((NavigationLookController)instance).previousTargetYaw = f;
        ((NavigationLookController)instance).lastAppliedPitch = f;
        ((NavigationLookController)instance).lastAppliedYaw = f;
        ((NavigationLookController)instance).heldTargetPitch = f;
        ((NavigationLookController)instance).lastOvershootTargetYaw = f;
        ((NavigationLookController)instance).delayedTargetYaw = f;
        ((NavigationLookController)instance).targetYawVelocity = 0.0F;
        ((NavigationLookController)instance).yawErrorEnvelope = 0.0F;
        ((NavigationLookController)instance).yawOvershoot = 0.0F;
        ((NavigationLookController)instance).handsOffTicks = 0;
        ((NavigationLookController)instance).reactionTicks = 0;
    }

    public static void turnImpl(Object instance, Object player, float targetYaw, float targetPitch) {
        float lastAppliedYaw;
        float lastAppliedPitch;
        lastAppliedYaw = ((LocalPlayer)player).getYRot();
        lastAppliedPitch = ((LocalPlayer)player).getXRot();
        boolean naN = Float.isNaN(((NavigationLookController)instance).lastAppliedYaw);
        label291:
        if (!naN) {
            float lastAppliedYaw2 = ((NavigationLookController)instance).lastAppliedYaw;
            float f = Math.abs(lastAppliedYaw - lastAppliedYaw2);
            int i = f != 0.01F ? (!Float.isNaN(f) && !Float.isNaN(0.01F) ? Float.compare(f, 0.01F) : -1) : 0;
            if (i <= 0) {
                float lastAppliedPitch2 = ((NavigationLookController)instance).lastAppliedPitch;
                float f2 = Math.abs(lastAppliedPitch - lastAppliedPitch2);
                int i2 = f2 != 0.01F ? (!Float.isNaN(f2) && !Float.isNaN(0.01F) ? Float.compare(f2, 0.01F) : -1) : 0;
                if (i2 <= 0) {
                    break label291;
                }
            }

            ((NavigationLookController)instance).handsOffTicks = 30;
            ((NavigationLookController)instance).pitchVelocity = 0.0F;
            ((NavigationLookController)instance).yawVelocity = 0.0F;
            float f3 = Float.intBitsToFloat(2143289344);
            ((NavigationLookController)instance).heldTargetPitch = f3;
            ((NavigationLookController)instance).lastOvershootTargetYaw = f3;
            ((NavigationLookController)instance).delayedTargetYaw = f3;
        }

        if (((NavigationLookController)instance).handsOffTicks > 0) {
            int handsOffTicks = ((NavigationLookController)instance).handsOffTicks - 1;
            ((NavigationLookController)instance).handsOffTicks = handsOffTicks;
            ((NavigationLookController)instance).lastAppliedYaw = lastAppliedYaw;
            ((NavigationLookController)instance).lastAppliedPitch = lastAppliedPitch;
        } else {
            double mouseStepResult = mouseStepImpl();
            if (Float.isNaN(((NavigationLookController)instance).delayedTargetYaw)) {
                ((NavigationLookController)instance).delayedTargetYaw = targetYaw;
            }

            float delayedTargetYaw = ((NavigationLookController)instance).delayedTargetYaw;
            float f4 = Math.abs(Mth.wrapDegrees(targetYaw - delayedTargetYaw));
            if (((NavigationLookController)instance).reactionTicks > 0) {
                int reactionTicks = ((NavigationLookController)instance).reactionTicks - 1;
                ((NavigationLookController)instance).reactionTicks = reactionTicks;
                if (reactionTicks == 0) {
                    ((NavigationLookController)instance).delayedTargetYaw = targetYaw;
                }
            } else {
                int obj = f4 != 25.0F ? (!Float.isNaN(f4) && !Float.isNaN(25.0F) ? Float.compare(f4, 25.0F) : -1) : 0;
                if (obj > 0) {
                    int obj2 = ((NavigationLookController)instance).random.nextInt(3);
                    int reactionTicks2 = 2 + obj2;
                    ((NavigationLookController)instance).reactionTicks = reactionTicks2;
                } else {
                    ((NavigationLookController)instance).delayedTargetYaw = targetYaw;
                }
            }

            boolean naN2 = Float.isNaN(((NavigationLookController)instance).previousTargetYaw);
            float f5;
            if (naN2) {
                f5 = 0.0F;
            } else {
                float delayedTargetYaw2 = ((NavigationLookController)instance).delayedTargetYaw;
                float previousTargetYaw = ((NavigationLookController)instance).previousTargetYaw;
                f5 = Mth.wrapDegrees(delayedTargetYaw2 - previousTargetYaw);
            }

            float previousTargetYaw2 = ((NavigationLookController)instance).delayedTargetYaw;
            ((NavigationLookController)instance).previousTargetYaw = previousTargetYaw2;
            float f6 = Math.abs(f5);
            int i3 = f6 != 20.0F ? (!Float.isNaN(f6) && !Float.isNaN(20.0F) ? Float.compare(f6, 20.0F) : -1) : 0;
            if (i3 > 0) {
                f5 = 0.0F;
            }

            float obj4;
            label297: {
                float obj3 = ((NavigationLookController)instance).targetYawVelocity * 0.4F;
                float f7 = f5 * 0.6F;
                float targetYawVelocity = obj3 + f7;
                ((NavigationLookController)instance).targetYawVelocity = targetYawVelocity;
                obj4 = Mth.wrapDegrees(((NavigationLookController)instance).delayedTargetYaw - lastAppliedYaw);
                if (!Float.isNaN(((NavigationLookController)instance).lastOvershootTargetYaw)) {
                    float delayedTargetYaw3 = ((NavigationLookController)instance).delayedTargetYaw;
                    float lastOvershootTargetYaw = ((NavigationLookController)instance).lastOvershootTargetYaw;
                    float f8 = Math.abs(Mth.wrapDegrees(delayedTargetYaw3 - lastOvershootTargetYaw));
                    int i4 = f8 != 8.0F ? (!Float.isNaN(f8) && !Float.isNaN(8.0F) ? Float.compare(f8, 8.0F) : -1) : 0;
                    if (i4 <= 0) {
                        break label297;
                    }
                }

                float yawErrorEnvelope = Math.abs(obj4);
                ((NavigationLookController)instance).yawErrorEnvelope = yawErrorEnvelope;
                float yawErrorEnvelope2 = ((NavigationLookController)instance).yawErrorEnvelope;
                int i5 = yawErrorEnvelope2 != 30.0F
                    ? (!Float.isNaN(yawErrorEnvelope2) && !Float.isNaN(30.0F) ? Float.compare(yawErrorEnvelope2, 30.0F) : -1)
                    : 0;
                float yawOvershoot;
                if (i5 > 0) {
                    float obj5 = Math.signum(obj4);
                    float yawErrorEnvelope3 = ((NavigationLookController)instance).yawErrorEnvelope;
                    float f9 = obj5 * yawErrorEnvelope3;
                    float f10 = ((NavigationLookController)instance).random.nextFloat() * 0.05F;
                    float f11 = 0.02F + f10;
                    yawOvershoot = f9 * f11;
                } else {
                    yawOvershoot = 0.0F;
                }

                ((NavigationLookController)instance).yawOvershoot = yawOvershoot;
            }

            float lastOvershootTargetYaw2 = ((NavigationLookController)instance).delayedTargetYaw;
            ((NavigationLookController)instance).lastOvershootTargetYaw = lastOvershootTargetYaw2;
            float yawOvershoot2 = ((NavigationLookController)instance).yawOvershoot;
            float f12 = obj4 + yawOvershoot2;
            float yawOvershoot3 = ((NavigationLookController)instance).yawOvershoot;
            int i6 = yawOvershoot3 != 0.0F ? (!Float.isNaN(yawOvershoot3) && !Float.isNaN(0.0F) ? Float.compare(yawOvershoot3, 0.0F) : -1) : 0;
            if (i6 != 0) {
                float obj6 = Math.abs(f12);
                int i7 = obj6 != 1.0F ? (!Float.isNaN(obj6) && !Float.isNaN(1.0F) ? Float.compare(obj6, 1.0F) : 1) : 0;
                if (i7 < 0) {
                    ((NavigationLookController)instance).yawOvershoot = 0.0F;
                    f12 = obj4;
                    float yawErrorEnvelope4 = Math.abs(obj4);
                    ((NavigationLookController)instance).yawErrorEnvelope = yawErrorEnvelope4;
                }
            }

            float obj7 = Math.abs(f12);
            float f13 = ((NavigationLookController)instance).yawErrorEnvelope * 0.85F;
            float yawErrorEnvelope5 = Math.max(obj7, f13);
            ((NavigationLookController)instance).yawErrorEnvelope = yawErrorEnvelope5;
            float responseGain = ((NavigationLookController)instance).responseGain;
            float yawErrorEnvelope6 = ((NavigationLookController)instance).yawErrorEnvelope;
            float f14 = Math.abs(f12);
            float f15 = Math.max(yawErrorEnvelope6, f14);
            float f16 = Mth.clamp(responseGain * f15, 1.0F, 42.0F);
            float f17 = f16 * 0.55F + 0.8F;
            float f18 = Math.signum(f12);
            float f19 = 2.0F * f17;
            float f20 = Math.abs(f12);
            float f21 = (float)Math.sqrt(f19 * f20) * 0.85F;
            float f22 = Math.min(f16, f21);
            float f23 = f18 * f22;
            float f24 = Math.abs(f12);
            int i8 = f24 != 0.7F ? (!Float.isNaN(f24) && !Float.isNaN(0.7F) ? Float.compare(f24, 0.7F) : 1) : 0;
            if (i8 < 0) {
                f23 = 0.0F;
            }

            float targetYawVelocity2 = ((NavigationLookController)instance).targetYawVelocity;
            float f25 = f23 + targetYawVelocity2;
            float yawVelocity = ((NavigationLookController)instance).yawVelocity;
            float yawVelocity2 = ((NavigationLookController)instance).yawVelocity;
            float f26 = f25 - yawVelocity2;
            float f27 = -f17;
            float f28 = Math.abs(((NavigationLookController)instance).targetYawVelocity);
            float f29 = f27 - f28;
            float f30 = Math.abs(((NavigationLookController)instance).targetYawVelocity);
            float f31 = f17 + f30;
            float f32 = Mth.clamp(f26, f29, f31);
            float yawVelocity3 = yawVelocity + f32;
            ((NavigationLookController)instance).yawVelocity = yawVelocity3;
            float targetYawVelocity3 = ((NavigationLookController)instance).targetYawVelocity;
            float yawVelocity4 = f12 + targetYawVelocity3;
            float f33 = Math.signum(((NavigationLookController)instance).yawVelocity);
            float f34 = Math.signum(yawVelocity4);
            int i9 = f33 != f34 ? (!Float.isNaN(f33) && !Float.isNaN(f34) ? Float.compare(f33, f34) : -1) : 0;
            if (i9 == 0) {
                float obj8 = Math.abs(((NavigationLookController)instance).yawVelocity);
                float f35 = Math.abs(yawVelocity4);
                int i10 = obj8 != f35 ? (!Float.isNaN(obj8) && !Float.isNaN(f35) ? Float.compare(obj8, f35) : -1) : 0;
                if (i10 > 0) {
                    ((NavigationLookController)instance).yawVelocity = yawVelocity4;
                }
            }

            label189: {
                if (!Float.isNaN(((NavigationLookController)instance).heldTargetPitch)) {
                    float heldTargetPitch = ((NavigationLookController)instance).heldTargetPitch;
                    float f36 = Math.abs(targetPitch - heldTargetPitch);
                    int i11 = f36 != 3.5F ? (!Float.isNaN(f36) && !Float.isNaN(3.5F) ? Float.compare(f36, 3.5F) : -1) : 0;
                    if (i11 <= 0) {
                        break label189;
                    }
                }

                ((NavigationLookController)instance).heldTargetPitch = targetPitch;
            }

            float pitchVelocity = ((NavigationLookController)instance).heldTargetPitch - lastAppliedPitch;
            float f37 = Mth.clamp(Math.abs(pitchVelocity) * 0.28F, 0.4F, 14.0F);
            float f38 = Math.abs(pitchVelocity);
            int i12 = f38 != 0.8F ? (!Float.isNaN(f38) && !Float.isNaN(0.8F) ? Float.compare(f38, 0.8F) : 1) : 0;
            float f39;
            if (i12 < 0) {
                f39 = 0.0F;
            } else {
                float obj9 = Math.signum(pitchVelocity);
                float f40 = f37 * 0.5F + 0.4F;
                float f41 = 2.0F * f40;
                float f42 = Math.abs(pitchVelocity);
                float f43 = (float)Math.sqrt(f41 * f42) * 0.85F;
                float f44 = Math.min(f37, f43);
                f39 = obj9 * f44;
            }

            float pitchVelocity2 = ((NavigationLookController)instance).pitchVelocity;
            float pitchVelocity3 = ((NavigationLookController)instance).pitchVelocity;
            float f45 = f39 - pitchVelocity3;
            float f46 = -(f37 * 0.5F + 0.4F);
            float f47 = f37 * 0.5F + 0.4F;
            float f48 = Mth.clamp(f45, f46, f47);
            float pitchVelocity4 = pitchVelocity2 + f48;
            ((NavigationLookController)instance).pitchVelocity = pitchVelocity4;
            float f49 = Math.signum(((NavigationLookController)instance).pitchVelocity);
            float f50 = Math.signum(pitchVelocity);
            int i13 = f49 != f50 ? (!Float.isNaN(f49) && !Float.isNaN(f50) ? Float.compare(f49, f50) : -1) : 0;
            if (i13 == 0) {
                float obj10 = Math.abs(((NavigationLookController)instance).pitchVelocity);
                float f51 = Math.abs(pitchVelocity);
                int i14 = obj10 != f51 ? (!Float.isNaN(obj10) && !Float.isNaN(f51) ? Float.compare(obj10, f51) : -1) : 0;
                if (i14 > 0) {
                    ((NavigationLookController)instance).pitchVelocity = pitchVelocity;
                }
            }

            float noisePhaseA = ((NavigationLookController)instance).noisePhaseA;
            float f52 = ((NavigationLookController)instance).random.nextFloat() * 0.06F;
            float f53 = 0.29F + f52;
            float noisePhaseA2 = noisePhaseA + f53;
            ((NavigationLookController)instance).noisePhaseA = noisePhaseA2;
            float noisePhaseB = ((NavigationLookController)instance).noisePhaseB;
            float f54 = ((NavigationLookController)instance).random.nextFloat() * 0.05F;
            float f55 = 0.13F + f54;
            float noisePhaseB2 = noisePhaseB + f55;
            ((NavigationLookController)instance).noisePhaseB = noisePhaseB2;
            float noiseAmplitude = ((NavigationLookController)instance).noiseAmplitude;
            float f56 = Mth.sin(((NavigationLookController)instance).noisePhaseA) * 0.6F;
            float f57 = Mth.sin(((NavigationLookController)instance).noisePhaseB * 1.7F) * 0.4F;
            float f58 = f56 + f57;
            float f59 = noiseAmplitude * f58;
            float f60 = ((NavigationLookController)instance).noiseAmplitude * 0.6F;
            float f61 = Mth.sin(((NavigationLookController)instance).noisePhaseB + 1.3F);
            float f62 = f60 * f61;
            float yawResidual = ((NavigationLookController)instance).yawResidual;
            float f63 = ((NavigationLookController)instance).yawVelocity + f59;
            float yawResidual2 = yawResidual + f63;
            ((NavigationLookController)instance).yawResidual = yawResidual2;
            float pitchResidual = ((NavigationLookController)instance).pitchResidual;
            float f64 = ((NavigationLookController)instance).pitchVelocity + f62;
            float pitchResidual2 = pitchResidual + f64;
            ((NavigationLookController)instance).pitchResidual = pitchResidual2;
            float f65 = (float)(Math.round(((NavigationLookController)instance).yawResidual / mouseStepResult) * mouseStepResult);
            float f66 = (float)(Math.round(((NavigationLookController)instance).pitchResidual / mouseStepResult) * mouseStepResult);
            float yawResidual3 = ((NavigationLookController)instance).yawResidual - f65;
            ((NavigationLookController)instance).yawResidual = yawResidual3;
            float pitchResidual3 = ((NavigationLookController)instance).pitchResidual - f66;
            ((NavigationLookController)instance).pitchResidual = pitchResidual3;
            float f67 = lastAppliedPitch + f66;
            float f68 = -90.0F;
            float f69 = Mth.clamp(f67, f68, 90.0F);
            float f70 = lastAppliedYaw + f65;
            ((LocalPlayer)player).setYRot(f70);
            ((LocalPlayer)player).setXRot(f69);
            float yRot = ((LocalPlayer)player).getYRot();
            ((NavigationLookController)instance).lastAppliedYaw = yRot;
            float xRot = ((LocalPlayer)player).getXRot();
            ((NavigationLookController)instance).lastAppliedPitch = xRot;
        }
    }

    public static void watchImpl(Object instance, Object player) {
        float lastObservedYaw;
        boolean flag;
        label161: {
            Minecraft minecraft = Minecraft.getInstance();
            lastObservedYaw = ((LocalPlayer)player).getYRot();
            if (minecraft.gui.screen() == null && ((LocalPlayer)player).onGround()) {
                double obj = ((LocalPlayer)player).getDeltaMovement().horizontalDistanceSqr();
                int i = obj != 0.004 ? (!Double.isNaN(obj) && !Double.isNaN(0.004) ? Double.compare(obj, 0.004) : -1) : 0;
                if (i > 0) {
                    flag = true;
                    break label161;
                }
            }

            flag = false;
        }

        if (!Float.isNaN(((NavigationLookController)instance).lastObservedYaw) && flag) {
            float obj2;
            int observedTurnDirection;
            label169: {
                float lastObservedYaw2 = ((NavigationLookController)instance).lastObservedYaw;
                float f = lastObservedYaw - lastObservedYaw2;
                ((NavigationLookController)instance).lastObservedYaw = lastObservedYaw;
                obj2 = Math.abs(f);
                observedTurnDirection = (int)Math.signum(f);
                int i2 = obj2 != 0.4F ? (!Float.isNaN(obj2) && !Float.isNaN(0.4F) ? Float.compare(obj2, 0.4F) : -1) : 0;
                if (i2 > 0) {
                    int obj3 = obj2 != 90.0F ? (!Float.isNaN(obj2) && !Float.isNaN(90.0F) ? Float.compare(obj2, 90.0F) : 1) : 0;
                    if (obj3 < 0) {
                        if (((NavigationLookController)instance).observedTurnTicks == 0) {
                            break label169;
                        }

                        int observedTurnDirection2 = ((NavigationLookController)instance).observedTurnDirection;
                        if (observedTurnDirection == observedTurnDirection2) {
                            break label169;
                        }
                    }
                }

                if (((NavigationLookController)instance).observedTurnTicks >= 2) {
                    float observedTurnAngle = ((NavigationLookController)instance).observedTurnAngle;
                    int i3 = observedTurnAngle != 6.0F
                        ? (!Float.isNaN(observedTurnAngle) && !Float.isNaN(6.0F) ? Float.compare(observedTurnAngle, 6.0F) : -1)
                        : 0;
                    if (i3 > 0) {
                        float obj4 = ((NavigationLookController)instance).responseGain * 0.9F;
                        float observedPeakYawStep = ((NavigationLookController)instance).observedPeakYawStep;
                        float observedTurnAngle2 = ((NavigationLookController)instance).observedTurnAngle;
                        float f2 = observedPeakYawStep / observedTurnAngle2 * 0.1F;
                        float responseGain = Mth.clamp(obj4 + f2, 0.18F, 0.6F);
                        ((NavigationLookController)instance).responseGain = responseGain;
                    }
                }

                int obj5 = obj2 != 0.0F ? (!Float.isNaN(obj2) && !Float.isNaN(0.0F) ? Float.compare(obj2, 0.0F) : -1) : 0;
                if (obj5 > 0) {
                    int obj6 = obj2 != 0.4F ? (!Float.isNaN(obj2) && !Float.isNaN(0.4F) ? Float.compare(obj2, 0.4F) : 1) : 0;
                    if (obj6 <= 0) {
                        float obj7 = ((NavigationLookController)instance).noiseAmplitude * 0.97F;
                        float f3 = obj2 * 0.5F * 0.03F;
                        float noiseAmplitude = Mth.clamp(obj7 + f3, 0.03F, 0.25F);
                        ((NavigationLookController)instance).noiseAmplitude = noiseAmplitude;
                    }
                }

                ((NavigationLookController)instance).observedTurnTicks = 0;
                ((NavigationLookController)instance).observedPeakYawStep = 0.0F;
                ((NavigationLookController)instance).observedTurnAngle = 0.0F;
                int i4 = obj2 != 0.4F ? (!Float.isNaN(obj2) && !Float.isNaN(0.4F) ? Float.compare(obj2, 0.4F) : -1) : 0;
                if (i4 > 0) {
                    int obj8 = obj2 != 90.0F ? (!Float.isNaN(obj2) && !Float.isNaN(90.0F) ? Float.compare(obj2, 90.0F) : 1) : 0;
                    if (obj8 < 0) {
                        ((NavigationLookController)instance).observedTurnDirection = observedTurnDirection;
                        ((NavigationLookController)instance).observedTurnTicks = 1;
                        ((NavigationLookController)instance).observedPeakYawStep = obj2;
                        ((NavigationLookController)instance).observedTurnAngle = obj2;
                    }
                }

                return;
            }

            ((NavigationLookController)instance).observedTurnDirection = observedTurnDirection;
            int observedTurnTicks = ((NavigationLookController)instance).observedTurnTicks + 1;
            ((NavigationLookController)instance).observedTurnTicks = observedTurnTicks;
            float observedTurnAngle3 = ((NavigationLookController)instance).observedTurnAngle + obj2;
            ((NavigationLookController)instance).observedTurnAngle = observedTurnAngle3;
            float observedPeakYawStep2 = Math.max(((NavigationLookController)instance).observedPeakYawStep, obj2);
            ((NavigationLookController)instance).observedPeakYawStep = observedPeakYawStep2;
        } else {
            ((NavigationLookController)instance).lastObservedYaw = lastObservedYaw;
            ((NavigationLookController)instance).observedTurnTicks = 0;
            ((NavigationLookController)instance).observedPeakYawStep = 0.0F;
            ((NavigationLookController)instance).observedTurnAngle = 0.0F;
        }
    }

    public static double mouseStepImpl() {
        Object obj = Minecraft.getInstance().options.sensitivity().get();
        double d = Mth.clamp((Double)obj, 0.0, 1.0) * 0.6 + 0.2;
        return d * d * d * 8.0 * 0.15;
    }
}
