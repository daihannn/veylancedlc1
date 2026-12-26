package ru.veylance.client.module.combat.killaura;
import ru.veylance.client.module.combat.BackTrackModule;

import java.util.Random;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;

public final class FunTime2AuraRotation {
    private final FunTime2RotationSampler sampler;
    private Object player;
    private Object target;
    private int lastTick;

    public FunTime2AuraRotation() {
        Random random = new Random();
        this.sampler = new FunTime2RotationSampler(random);
        this.lastTick = -1;
    }

    public void reset() {
        resetImpl(this);
    }

    public void apply(
        AuraRotationController controller,
        LocalPlayer player,
        Vec3 eyePosition,
        LivingEntity target,
        boolean slowTracking,
        boolean constrainToView,
        boolean allowThroughWalls
    ) {
        applyImpl(this, controller, player, eyePosition, target, slowTracking, constrainToView, allowThroughWalls);
    }

    public void onAttack() {
        onAttackImpl(this);
    }

    public static void applyImpl(
        Object instance,
        Object controller,
        Object obj,
        Object eyePosition,
        Object obj2,
        boolean slowTracking,
        boolean constrainToView,
        boolean allowThroughWalls
    ) {
        boolean obj3;
        int lastTick;
        label28: {
            obj3 = allowThroughWalls;
            AuraRotationController.clearSmoothVisualStateImpl(controller);
            lastTick = ((LocalPlayer)obj).tickCount;
            if (((FunTime2AuraRotation)instance).player == obj && ((FunTime2AuraRotation)instance).target == obj2) {
                int lastTick2 = ((FunTime2AuraRotation)instance).lastTick;
                if (lastTick >= lastTick2) {
                    int lastTick3 = ((FunTime2AuraRotation)instance).lastTick;
                    if (lastTick - lastTick3 <= 2) {
                        break label28;
                    }
                }
            }

            resetImpl(instance);
            FunTime2RotationSampler.resetImpl(((FunTime2AuraRotation)instance).sampler);
            ((FunTime2AuraRotation)instance).player = obj;
            ((FunTime2AuraRotation)instance).target = obj2;
        }

        int lastTick4 = ((FunTime2AuraRotation)instance).lastTick;
        if (lastTick != lastTick4) {
            ((FunTime2AuraRotation)instance).lastTick = lastTick;
            AABB box = BackTrackModule.resolveAABB((LivingEntity)obj2);
            Vec3 center = box.getCenter();
            double x = center.x;
            double x2 = ((Vec3)eyePosition).x;
            double d = x - x2;
            double z = center.z;
            double z2 = ((Vec3)eyePosition).z;
            double d2 = z - z2;
            double d3 = Math.hypot(d, d2);
            double d4 = Math.max(0.1, d3);
            double xsize = box.getXsize();
            double zsize = box.getZsize();
            float f = (float)Math.toDegrees(Math.atan2((xsize + zsize) * 0.25, d4));
            double maxY = box.maxY;
            double y = ((Vec3)eyePosition).y;
            float f2 = (float)Math.toDegrees(-Math.atan2(maxY - y, d4));
            double minY = box.minY;
            double y2 = ((Vec3)eyePosition).y;
            float f3 = (float)Math.toDegrees(-Math.atan2(minY - y2, d4));
            double d5 = f2;
            double d6 = (f3 - f2) * 0.522;
            double d7 = Math.toRadians(d5 + d6);
            double x3 = center.x;
            double y3 = ((Vec3)eyePosition).y;
            double d8 = Math.tan(d7) * d4;
            double d9 = y3 - d8;
            double z3 = center.z;
            Vec3 vec3 = new Vec3(x3, d9, z3);
            var maceHelper = ru.veylance.client.module.combat.MaceHelperModule.instance();
            boolean maceTracking = ru.veylance.client.util.MacePhysics.canSmash((LocalPlayer)obj)
                || maceHelper != null && maceHelper.windSession() && !((LocalPlayer)obj).onGround();
            if (maceTracking) {
                LivingEntity targetEntity = (LivingEntity)obj2;
                boolean risingTarget = targetEntity.getY() >= ((LocalPlayer)obj).getY() - .3
                    || targetEntity.getDeltaMovement().y > .05;
                double height = risingTarget ? .25 : .9;
                vec3 = new Vec3(center.x, box.minY + box.getYsize() * height, center.z);
            }
            boolean flag = false;
            if (!obj3 && !hasLineOfSightImpl(obj, eyePosition, vec3)) {
                Vec3 obj4 = AuraWallChecks.visiblePoint((LocalPlayer)obj, box);
                if (obj4 != null) {
                    vec3 = obj4;
                    flag = true;
                }
            }

            Vec3 obj5 = vec3.subtract((Vec3)eyePosition);
            float vectorYawResult = vectorYawImpl(center.subtract((Vec3)eyePosition));
            float vectorYawResult2 = vectorYawImpl(obj5);
            double y4 = obj5.y;
            double d10 = obj5.horizontalDistance();
            float f4 = (float)Math.toDegrees(-Math.atan2(y4, d10));
            FunTime2RotationSampler.View view = new FunTime2RotationSampler.View(vectorYawResult, f, f2, f3, vectorYawResult2, f4, flag);
            FunTime2RotationSampler sampler = ((FunTime2AuraRotation)instance).sampler;
            float rotationYawResult = AuraRotationController.rotationYawImpl(controller);
            float rotationPitchResult = AuraRotationController.rotationPitchImpl(controller);
            float f5 = MouseRotationQuantizer.gcd();
            Object stepResult = FunTime2RotationSampler.stepImpl(sampler, rotationYawResult, rotationPitchResult, view, slowTracking, constrainToView, f5);
            float yawResult = FunTime2RotationSampler.Turn.yawImpl(stepResult);
            float pitchResult = FunTime2RotationSampler.Turn.pitchImpl(stepResult);
            AuraRotationController.setRotationAnglesImpl(controller, yawResult, pitchResult);
        }
    }

    public static void onAttackImpl(Object instance) {
        if (((FunTime2AuraRotation)instance).target != null) {
            int tickCount = ((LocalPlayer)((FunTime2AuraRotation)instance).player).tickCount;
            int lastTick = ((FunTime2AuraRotation)instance).lastTick;
            if (tickCount == lastTick) {
                FunTime2RotationSampler.onAttackImpl(((FunTime2AuraRotation)instance).sampler);
            }
        }
    }

    public static void resetImpl(Object instance) {
        ((FunTime2AuraRotation)instance).player = null;
        ((FunTime2AuraRotation)instance).target = null;
        ((FunTime2AuraRotation)instance).lastTick = -1;
    }

    public static boolean hasLineOfSightImpl(Object player, Object from, Object to) {
        Level obj = ((LocalPlayer)player).level();
        Block outline = Block.OUTLINE;
        Fluid none = Fluid.NONE;
        ClipContext clipContext = new ClipContext((Vec3)from, (Vec3)to, outline, none, (Entity)player);
        Type type = obj.clip(clipContext).getType();
        Type miss = Type.MISS;
        return type == miss;
    }

    public static float vectorYawImpl(Object direction) {
        double z = ((Vec3)direction).z;
        double x = ((Vec3)direction).x;
        return (float)Mth.wrapDegrees(Math.toDegrees(Math.atan2(z, x)) - 90.0);
    }
}
