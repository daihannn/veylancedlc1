package ru.veylance.client.util;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import ru.veylance.mixin.LocalPlayerAccessor1;

public final class CombatYawContinuity {
    private Object player;
    private Object level;
    private boolean needsRealignment;
    private float yawOffset;
    private boolean hasReferenceYaw;
    private float referenceYaw;
    private Object lastAppliedPlayer;
    private Object restorePlayer;
    private float savedYaw;

    public float withOffset(Minecraft minecraft, LocalPlayer player, float yaw) {
        return withOffsetImpl(this, minecraft, player, yaw);
    }

    public float unwrap(Minecraft minecraft, LocalPlayer player, float yaw) {
        return unwrapImpl(this, minecraft, player, yaw);
    }

    public void apply(Minecraft minecraft, LocalPlayer player, boolean realignEveryCall) {
        applyImpl(this, minecraft, player, realignEveryCall);
    }

    public void restore() {
        restoreImpl(this);
    }

    public void recordReference(Minecraft minecraft, LocalPlayer player, float yaw) {
        recordReferenceImpl(this, minecraft, player, yaw);
    }

    public static void recordReferenceImpl(Object instance, Object minecraft, Object obj, float yaw) {
        if (((Minecraft)minecraft).player == obj && ((Minecraft)minecraft).level != null) {
            label19: {
                if (((CombatYawContinuity)instance).player == obj) {
                    Object level3 = ((CombatYawContinuity)instance).level;
                    ClientLevel level = ((Minecraft)minecraft).level;
                    if (level3 == level) {
                        break label19;
                    }
                }

                ((CombatYawContinuity)instance).player = obj;
                ClientLevel level2 = ((Minecraft)minecraft).level;
                ((CombatYawContinuity)instance).level = level2;
                ((CombatYawContinuity)instance).yawOffset = 0.0F;
                ((CombatYawContinuity)instance).needsRealignment = false;
            }

            ((CombatYawContinuity)instance).referenceYaw = yaw;
            ((CombatYawContinuity)instance).hasReferenceYaw = true;
            if (((CombatYawContinuity)instance).lastAppliedPlayer != obj) {
                ((CombatYawContinuity)instance).needsRealignment = true;
            }
        }
    }

    public static void applyImpl(Object instance, Object minecraft, Object obj, boolean realignEveryCall) {
        boolean obj2 = realignEveryCall;
        restoreImpl(instance);
        if (((Minecraft)minecraft).player == null || ((Minecraft)minecraft).level == null) {
            ((CombatYawContinuity)instance).player = null;
            ((CombatYawContinuity)instance).level = null;
            ((CombatYawContinuity)instance).needsRealignment = false;
            ((CombatYawContinuity)instance).yawOffset = 0.0F;
            ((CombatYawContinuity)instance).hasReferenceYaw = false;
        } else if (((Minecraft)minecraft).player == obj) {
            label85: {
                if (((CombatYawContinuity)instance).player == obj) {
                    Object level3 = ((CombatYawContinuity)instance).level;
                    ClientLevel level = ((Minecraft)minecraft).level;
                    if (level3 == level) {
                        break label85;
                    }
                }

                ((CombatYawContinuity)instance).player = obj;
                ClientLevel level2 = ((Minecraft)minecraft).level;
                ((CombatYawContinuity)instance).level = level2;
                ((CombatYawContinuity)instance).needsRealignment = false;
                ((CombatYawContinuity)instance).yawOffset = 0.0F;
                ((CombatYawContinuity)instance).hasReferenceYaw = false;
            }

            float savedYaw = ((LocalPlayer)obj).getYRot();
            float f4;
            if (!obj2 && !((CombatYawContinuity)instance).needsRealignment) {
                float yawOffset = ((CombatYawContinuity)instance).yawOffset;
                f4 = savedYaw + yawOffset;
            } else {
                boolean hasReferenceYaw = ((CombatYawContinuity)instance).hasReferenceYaw;
                float f;
                if (hasReferenceYaw) {
                    f = ((CombatYawContinuity)instance).referenceYaw;
                } else {
                    f = ((LocalPlayerAccessor1)obj).veylance$lastSentYaw();
                }

                float obj3 = savedYaw - f;
                float f2 = Mth.wrapDegrees(obj3);
                float f3 = -180.0F;
                int i = f2 != f3 ? (!Float.isNaN(f2) && !Float.isNaN(f3) ? Float.compare(f2, f3) : -1) : 0;
                if (i == 0) {
                    int obj4 = obj3 != 0.0F ? (!Float.isNaN(obj3) && !Float.isNaN(0.0F) ? Float.compare(obj3, 0.0F) : -1) : 0;
                    if (obj4 > 0) {
                        f2 = 180.0F;
                    }
                }

                f4 = f + f2;
                if (!obj2) {
                    float yawOffset2 = f4 - savedYaw;
                    ((CombatYawContinuity)instance).yawOffset = yawOffset2;
                }

                ((CombatYawContinuity)instance).needsRealignment = realignEveryCall;
            }

            ((CombatYawContinuity)instance).lastAppliedPlayer = obj;
            int i2 = f4 != savedYaw ? (!Float.isNaN(f4) && !Float.isNaN(savedYaw) ? Float.compare(f4, savedYaw) : -1) : 0;
            if (i2 != 0) {
                ((CombatYawContinuity)instance).restorePlayer = obj;
                ((CombatYawContinuity)instance).savedYaw = savedYaw;
                ((LocalPlayer)obj).setYRot(f4);
            }
        }
    }

    public static float withOffsetImpl(Object instance, Object minecraft, Object obj, float yaw) {
        if (((CombatYawContinuity)instance).player == obj) {
            Object level2 = ((CombatYawContinuity)instance).level;
            ClientLevel level = ((Minecraft)minecraft).level;
            if (level2 == level) {
                if (!((CombatYawContinuity)instance).needsRealignment) {
                    float yawOffset = ((CombatYawContinuity)instance).yawOffset;
                    return yaw + yawOffset;
                }

                return unwrapImpl(instance, minecraft, obj, yaw);
            }
        }

        return yaw;
    }

    public static float unwrapImpl(Object instance, Object minecraft, Object obj, float yaw) {
        boolean obj2;
        label50: {
            if (((CombatYawContinuity)instance).player == obj) {
                Object level2 = ((CombatYawContinuity)instance).level;
                ClientLevel level = ((Minecraft)minecraft).level;
                if (level2 == level && ((CombatYawContinuity)instance).hasReferenceYaw) {
                    obj2 = true;
                    break label50;
                }
            }

            obj2 = false;
        }

        float obj3;
        if (obj2) {
            obj3 = ((CombatYawContinuity)instance).referenceYaw;
        } else {
            obj3 = ((LocalPlayerAccessor1)obj).veylance$lastSentYaw();
        }

        float obj4 = yaw - obj3;
        float f = Mth.wrapDegrees(obj4);
        float f2 = -180.0F;
        int i = f != f2 ? (!Float.isNaN(f) && !Float.isNaN(f2) ? Float.compare(f, f2) : -1) : 0;
        if (i == 0) {
            int obj5 = obj4 != 0.0F ? (!Float.isNaN(obj4) && !Float.isNaN(0.0F) ? Float.compare(obj4, 0.0F) : -1) : 0;
            if (obj5 > 0) {
                f = 180.0F;
            }
        }

        return obj3 + f;
    }

    public static void restoreImpl(Object instance) {
        ((CombatYawContinuity)instance).lastAppliedPlayer = null;
        if (((CombatYawContinuity)instance).restorePlayer != null) {
            Object restorePlayer = ((CombatYawContinuity)instance).restorePlayer;
            ((CombatYawContinuity)instance).restorePlayer = null;
            float savedYaw = ((CombatYawContinuity)instance).savedYaw;
            ((LocalPlayer)restorePlayer).setYRot(savedYaw);
        }
    }
}
