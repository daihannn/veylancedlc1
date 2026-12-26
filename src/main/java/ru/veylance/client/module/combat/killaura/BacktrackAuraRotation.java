package ru.veylance.client.module.combat.killaura;
import ru.veylance.client.util.BackTrackGeometry;
import ru.veylance.client.module.combat.BackTrackModule;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class BacktrackAuraRotation {
    public void apply(AuraRotationController controller, LocalPlayer player, Vec3 origin, LivingEntity target) {
        applyImpl(this, controller, player, origin, target);
    }

    public static void applyImpl(Object instance, Object controller, Object player, Object origin, Object target) {
        AuraRotationController.clearSmoothVisualStateImpl(controller);
        AABB box = BackTrackModule.resolveAABB((LivingEntity)target);
        Vec3 vec = BackTrackGeometry.aimPoint((Vec3)origin, box);
        boolean flag = BackTrackModule.isValid4((LivingEntity)target);
        boolean flag2;
        if (flag) {
            flag2 = AuraWallChecks.visiblePoint((LocalPlayer)player, box) != null;
        } else {
            flag2 = ((LocalPlayer)player).hasLineOfSight((Entity)target);
        }

        if (!flag2) {
            Vec3 obj = AuraWallChecks.visiblePoint((LocalPlayer)player, box);
            if (obj != null) {
                vec = obj;
            }
        }

        Vec3 obj2 = vec.subtract((Vec3)origin);
        double x = obj2.x;
        double x2 = obj2.x;
        double d = x * x2;
        double z = obj2.z;
        double z2 = obj2.z;
        double d2 = z * z2;
        double d3 = Math.sqrt(d + d2);
        int i = d3 != 1.0E-6 ? (!Double.isNaN(d3) && !Double.isNaN(1.0E-6) ? Double.compare(d3, 1.0E-6) : 1) : 0;
        if (i < 0) {
            double obj3 = Math.abs(obj2.y);
            int i2 = obj3 != 1.0E-6 ? (!Double.isNaN(obj3) && !Double.isNaN(1.0E-6) ? Double.compare(obj3, 1.0E-6) : 1) : 0;
            if (i2 < 0) {
                return;
            }
        }

        double z3 = obj2.z;
        double x3 = obj2.x;
        float f = (float)Math.toDegrees(Math.atan2(z3, x3)) - 90.0F;
        float f2 = (float)(-Math.toDegrees(Math.atan2(obj2.y, d3)));
        float rotationYawResult = AuraRotationController.rotationYawImpl(controller);
        float rotationPitchResult = AuraRotationController.rotationPitchImpl(controller);
        float f3 = MouseRotationQuantizer.quantizeDelta(Mth.wrapDegrees(f - rotationYawResult));
        float f4 = rotationYawResult + f3;
        float f5 = MouseRotationQuantizer.quantizeDelta(f2 - rotationPitchResult);
        float f6 = rotationPitchResult + f5;
        float f7 = -90.0F;
        float f8 = Mth.clamp(f6, f7, 90.0F);
        AuraRotationController.setRotationAnglesImpl(controller, f4, f8);
    }
}
