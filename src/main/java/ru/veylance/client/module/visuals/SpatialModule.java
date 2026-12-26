package ru.veylance.client.module.visuals;
import ru.veylance.client.module.ClientModule;
import ru.veylance.client.module.ModuleCategory;
import ru.veylance.client.module.ModuleRegistry;
import ru.veylance.client.util.ModuleSuspension;

import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3f;

public final class SpatialModule extends ClientModule {
    private static final float ratio1591 = 22.0F;
    private static final float ratio1592 = 4.0F;
    private static final float ratio1593 = 0.84F;
    private static final float ratio1594 = 0.17F;
    private static final float ratio1595 = 4.5F;
    private static float ratio1596;
    private static long stamp478;
    private static final Matrix3f matrix3f1;
    private static final Matrix3f matrix3f3;
    private static boolean enabled475;
    private static CameraType cameraType5;

    public SpatialModule() {
        super("spatial", "Spatial", ModuleCategory.VISUALS, "hud-user", 0.0F, false);
    }

    private static SpatialModule resolveSpatialModule() {
        return ModuleRegistry.INSTANCE == null ? null : (SpatialModule)ModuleRegistry.INSTANCE.getByClass(SpatialModule.class);
    }

    @Override
    protected void onDisable() {
        update198(Minecraft.getInstance());
        ratio1596 = 0.0F;
        enabled475 = false;
    }

    private static boolean isValid34(Minecraft mc) {
        SpatialModule obj = resolveSpatialModule();
        return obj != null
            && obj.isEnabled()
            && mc.player != null
            && mc.gui.screen() instanceof AbstractContainerScreen
            && !ModuleSuspension.isSuspended();
    }

    private static void update198(Minecraft mc) {
        if (cameraType5 != null) {
            if (mc.options.getCameraType() == CameraType.THIRD_PERSON_FRONT) {
                mc.options.setCameraType(cameraType5);
            }

            cameraType5 = null;
        }
    }

    public static void process339(float f, float f2) {
        Minecraft minecraft = Minecraft.getInstance();
        long l = System.nanoTime();
        float f3 = stamp478 == 0L ? 0.0F : Math.min(0.1F, (float)(l - stamp478) / 1.0E9F);
        stamp478 = l;
        if (isValid34(minecraft)) {
            if (cameraType5 == null) {
                cameraType5 = minecraft.options.getCameraType();
                minecraft.options.setCameraType(CameraType.THIRD_PERSON_FRONT);
            }

            ratio1596 = ratio1596 + (1.0F - ratio1596) * (1.0F - (float)Math.exp(-f3 * 4.5F));
            if (ratio1596 > 0.998F) {
                ratio1596 = 1.0F;
            }
        } else {
            update198(minecraft);
            ratio1596 = 0.0F;
        }

        enabled475 = ratio1596 > 0.0F && f > 0.0F && f2 > 0.0F;
        if (!enabled475) {
            matrix3f1.identity();
            matrix3f3.identity();
        } else {
            float obj = compute230();
            double d = Math.toRadians(22.0);
            double d2 = Math.toRadians(4.0);
            float f4 = f / 2.0F;
            float f5 = f2 / 2.0F;
            float f6 = f2 * 1.25F;
            float f7 = (float)Math.cos(d);
            float f8 = (float)Math.sin(d);
            float f9 = (float)Math.cos(d2);
            float f10 = (float)Math.sin(d2);
            float f11 = (Math.abs(f8) * f4 + Math.abs(f10 * f7) * f5 + Math.abs(f10 * f8) * f4) / f6;
            float f12 = 1.0F + f11;
            float f13 = 0.84F * f12;
            float f14 = f4 + 0.17F * f + (1.0F - obj) * f * 0.75F;
            float f15 = f8 / f6;
            float f16 = f10 * f7 / f6;
            float f17 = f12 - f15 * f4 - f16 * f5;
            float f18 = f13 * f7;
            float f19 = -f13 * f10 * f8;
            float f20 = -f18 * f4 - f19 * f5;
            float f21 = f13 * f9;
            float f22 = -f21 * f5;
            matrix3f1.set(
                f18 + f14 * f15,
                0.0F + f5 * f15,
                f15,
                f19 + f14 * f16,
                f21 + f5 * f16,
                f16,
                f20 + f14 * f17,
                f22 + f5 * f17,
                f17
            );
            matrix3f3.set(matrix3f1).invert();
        }
    }

    public static float compute230() {
        float obj = ratio1596;
        return obj * obj * (3.0F - 2.0F * obj);
    }

    public static boolean check327() {
        return ratio1596 > 0.0F && cameraType5 != null;
    }

    public static boolean active() {
        return enabled475;
    }

    public static Matrix4f apply(Matrix4f matrix) {
        Matrix3f obj = matrix3f1;
        Matrix4f matrix4f = new Matrix4f(
            obj.m00, obj.m01, 0.0F, obj.m02, obj.m10, obj.m11, 0.0F, obj.m12, 0.0F, 0.0F, 1.0F, 0.0F, obj.m20, obj.m21, 0.0F, obj.m22
        );
        return new Matrix4f(matrix).mul(matrix4f);
    }

    public static Vector3f resolveVector3f7(float f, float f2) {
        Vector3f obj = matrix3f1.transform(new Vector3f(f, f2, 1.0F));
        return obj.set(obj.x / obj.z, obj.y / obj.z, 1.0F);
    }

    public static Vector3f resolveVector3f6(double d, double d2) {
        Vector3f obj = matrix3f3.transform(new Vector3f((float)d, (float)d2, 1.0F));
        return obj.set(obj.x / obj.z, obj.y / obj.z, 1.0F);
    }

    static {
        Matrix3f matrix3f = new Matrix3f();
        matrix3f1 = matrix3f;
        Matrix3f matrix3f2 = new Matrix3f();
        matrix3f3 = matrix3f2;
    }
}
