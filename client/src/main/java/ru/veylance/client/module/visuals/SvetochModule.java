package ru.veylance.client.module.visuals;
import ru.veylance.client.module.ClientModule;
import ru.veylance.client.module.ModuleCategory;
import ru.veylance.client.util.ModuleSuspension;
import ru.veylance.client.util.RenderColors;
import ru.veylance.client.util.SurfaceHeightResolver;
import ru.veylance.client.util.SvetochMeshSubmitter;

import java.util.concurrent.ThreadLocalRandom;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public final class SvetochModule extends ClientModule {
    private static final int count1183 = 22;
    private static final int count1184 = 4;
    private static final int count1185 = 48;
    private static final double coord335 = 2.0;
    private static final double coord336 = 9.0;
    private static final double coord337 = 0.4;
    private static final double coord338 = 4.0;
    private static final double coord339 = 196.0;
    private static final Vector3f vector3f27;
    private static final int[][] countArray77;
    private static final Vector3f[] vector3fArray3;
    private final SvetochModule.Cube[] cubeArray = new SvetochModule.Cube[22];
    private float ratio1602;
    private long stamp480;
    private Object state553;

    public SvetochModule() {
        super("svetoch", "Svetoch", ModuleCategory.VISUALS, "hud-eye", 0.0F, false);
        this.addColorSettings(210, 260);

        for (int i = 0; i < 22; i++) {
            this.cubeArray[i] = new SvetochModule.Cube();
        }
    }

    public void process340(LevelRenderContext levelRenderContext) {
        if (!ModuleSuspension.isSuspended()) {
            Minecraft minecraft = Minecraft.getInstance();
            long l = System.nanoTime();
            float f = this.stamp480 == 0L ? 0.016666668F : Math.min(0.05F, (float)(l - this.stamp480) / 1.0E9F);
            this.stamp480 = l;
            this.ratio1602 = this.ratio1602 + ((this.isActive() ? 1 : 0) - this.ratio1602) * (1.0F - (float)Math.exp(-f * 3.0F));
            LocalPlayer player = minecraft.player;
            if (minecraft.level != this.state553) {
                this.state553 = minecraft.level;

                for (SvetochModule.Cube cube2 : this.cubeArray) {
                    cube2.enabled476 = false;
                }
            }

            if (player != null && minecraft.level != null && !(this.ratio1602 < 0.004F)) {
                Vec3 pos = levelRenderContext.levelState().cameraRenderState.pos;
                Quaternionf orientation = levelRenderContext.levelState().cameraRenderState.orientation;
                Vector3f vector3f3 = new Vector3f(1.0F, 0.0F, 0.0F).rotate(orientation);
                Vector3f vector3f4 = new Vector3f(0.0F, 1.0F, 0.0F).rotate(orientation);
                int[] colors = this.getColors();
                Vec3 vec = player.position();
                float[] floats = new float[3432];
                float[] floats2 = new float[2288];
                int[] ints = new int[1144];
                int i = 0;
                int i2 = 88;
                Quaternionf quaternionf = new Quaternionf();
                Vector3f vector3f = new Vector3f();
                Vector3f vector3f2 = new Vector3f();
                float[] floats3 = new float[24];

                for (SvetochModule.Cube cube3 : this.cubeArray) {
                    float obj = (float)(l - cube3.stamp479) / 1.0E9F;
                    if (!cube3.enabled476 || obj >= cube3.ratio1597 || interpolate37(cube3.coord332 - vec.x, 0.0, cube3.coord334 - vec.z) > 196.0) {
                        boolean obj2 = !cube3.enabled476;
                        cube3.enabled476 = false;
                        if (!this.isEnabled()) {
                            continue;
                        }

                        update199(cube3, minecraft, vec, obj2 ? l + (long)(ThreadLocalRandom.current().nextFloat() * 4.0E9) : l);
                        if (!cube3.enabled476) {
                            continue;
                        }

                        obj = (float)(l - cube3.stamp479) / 1.0E9F;
                    }

                    if (!(obj < 0.0F)) {
                        float obj5 = smooth(obj / 1.0F);
                        float f2 = smooth((cube3.ratio1597 - obj) / 1.5F);
                        float f3 = obj5 * f2 * this.ratio1602;
                        if (!(f3 < 0.004F)) {
                            float obj3 = cube3.ratio1598 * (0.5F + 0.5F * smooth(obj / 0.8F)) * (0.8F + 0.2F * f2);
                            float f4 = (float)(cube3.coord332 - pos.x);
                            float f5 = (float)(cube3.coord333 + obj * 0.05 + Mth.sin(obj * 1.3F + cube3.ratio1600) * 0.15 - pos.y);
                            float f6 = (float)(cube3.coord334 - pos.z);
                            int i3 = RenderColors.mix(colors[0], colors[1], cube3.ratio1601);
                            int i4 = RenderColors.mix(RenderColors.mix(colors[0], colors[1], 1.0F - cube3.ratio1601), 16777215, 0.2F);
                            float f7 = cube3.ratio1600 + obj * cube3.ratio1599;
                            quaternionf.fromAxisAngleRad(cube3.vector3f26, f7);
                            i2 = cube(
                                floats, floats2, ints, i2, floats3, vector3f, vector3f2, quaternionf, f4, f5, f6, obj3, i3, i4, f3 * 0.75F
                            );
                            quaternionf.fromAxisAngleRad(cube3.vector3f26, -f7 * 1.7F);
                            i2 = cube(
                                floats,
                                floats2,
                                ints,
                                i2,
                                floats3,
                                vector3f,
                                vector3f2,
                                quaternionf,
                                f4,
                                f5,
                                f6,
                                obj3 * 0.42F,
                                RenderColors.mix(i3, 16777215, 0.45F),
                                RenderColors.mix(i4, 16777215, 0.45F),
                                f3 * 0.6F
                            );
                            float f8 = 1.0F + 0.1F * Mth.sin(obj * 2.1F + cube3.ratio1600 * 3.0F);
                            i = computeIndex156(
                                floats,
                                floats2,
                                ints,
                                i,
                                f4,
                                f5,
                                f6,
                                vector3f3,
                                vector3f4,
                                obj3 * 4.5F * f8,
                                RenderColors.withOpacity(f3 * 0.32F * f8, RenderColors.mix(i3, i4, 0.5F))
                            );
                        }
                    }
                }

                int obj4 = i2 - 88;
                System.arraycopy(floats, 264, floats, i * 3, obj4 * 3);
                System.arraycopy(floats2, 176, floats2, i * 2, obj4 * 2);
                System.arraycopy(ints, 88, ints, i, obj4);
                SvetochMeshSubmitter.submit(levelRenderContext.submitNodeCollector(), levelRenderContext.poseStack(), floats, floats2, ints, i, i + obj4);
            }
        }
    }

    private static void update199(SvetochModule.Cube cube, Minecraft mc, Vec3 vec, long l) {
        ThreadLocalRandom obj = ThreadLocalRandom.current();

        for (int i = 0; i < 6; i++) {
            double obj2 = obj.nextDouble() * Math.PI * 2.0;
            double d = 2.0 + obj.nextDouble() * 7.0;
            double d2 = vec.x + Math.cos(obj2) * d;
            double d3 = vec.z + Math.sin(obj2) * d;
            double d4 = SurfaceHeightResolver.at(mc.level, d2, d3, vec.y) + 0.4 + obj.nextDouble() * 3.6;
            BlockPos pos = BlockPos.containing(d2, d4, d3);
            if (mc.level.getBlockState(pos).getCollisionShape(mc.level, pos).isEmpty()) {
                cube.coord332 = d2;
                cube.coord333 = d4;
                cube.coord334 = d3;
                cube.stamp479 = l;
                cube.ratio1597 = 5.0F + obj.nextFloat() * 4.0F;
                cube.ratio1598 = 0.1F + obj.nextFloat() * 0.1F;
                cube.ratio1599 = (0.4F + obj.nextFloat() * 0.8F) * (obj.nextBoolean() ? 1 : -1);
                cube.ratio1600 = obj.nextFloat() * (float) (Math.PI * 2);
                cube.ratio1601 = obj.nextFloat();
                cube.vector3f26.set((float)obj.nextGaussian(), (float)obj.nextGaussian(), (float)obj.nextGaussian()).normalize();
                cube.enabled476 = true;
                return;
            }
        }

        cube.enabled476 = false;
    }

    private static double interpolate37(double d, double d2, double d3) {
        return d * d + d2 * d2 + d3 * d3;
    }

    private static float smooth(float f) {
        f = Mth.clamp(f, 0.0F, 1.0F);
        return f * f * (3.0F - 2.0F * f);
    }

    private static int cube(
        float[] floats,
        float[] floats2,
        int[] ints,
        int i,
        float[] floats3,
        Vector3f vector3f,
        Vector3f vector3f2,
        Quaternionf quaternionf,
        float f,
        float f2,
        float f3,
        float f4,
        int i2,
        int i3,
        float f5
    ) {
        for (int i4 = 0; i4 < 8; i4++) {
            vector3f.set((i4 & 4) == 0 ? -f4 : f4, (i4 & 2) == 0 ? -f4 : f4, (i4 & 1) == 0 ? -f4 : f4).rotate(quaternionf);
            floats3[i4 * 3] = f + vector3f.x;
            floats3[i4 * 3 + 1] = f2 + vector3f.y;
            floats3[i4 * 3 + 2] = f3 + vector3f.z;
        }

        for (int i8 = 0; i8 < 6; i8++) {
            float obj = 0.55F + 0.45F * Math.max(0.0F, vector3f2.set(vector3fArray3[i8]).rotate(quaternionf).dot(vector3f27));
            int i5 = RenderColors.withOpacity(f5, RenderColors.mix(0, i2, obj));
            int i6 = RenderColors.withOpacity(f5, RenderColors.mix(0, i3, obj));

            for (int i7 = 0; i7 < 4; i7++) {
                int obj2 = countArray77[i8][i7];
                floats[i * 3] = floats3[obj2 * 3];
                floats[i * 3 + 1] = floats3[obj2 * 3 + 1];
                floats[i * 3 + 2] = floats3[obj2 * 3 + 2];
                floats2[i * 2] = i7 != 1 && i7 != 2 ? 0.0F : 1.0F;
                floats2[i * 2 + 1] = i7 >= 2 ? 1.0F : 0.0F;
                ints[i++] = (obj2 & 2) == 0 ? i5 : i6;
            }
        }

        return i;
    }

    private static int computeIndex156(
        float[] floats, float[] floats2, int[] ints, int i, float f, float f2, float f3, Vector3f vector3f, Vector3f vector3f2, float f4, int i2
    ) {
        for (int i3 = 0; i3 < 4; i3++) {
            int obj = i3 != 1 && i3 != 2 ? -1 : 1;
            int i4 = i3 >= 2 ? 1 : -1;
            floats[i * 3] = f + (vector3f.x * obj + vector3f2.x * i4) * f4;
            floats[i * 3 + 1] = f2 + (vector3f.y * obj + vector3f2.y * i4) * f4;
            floats[i * 3 + 2] = f3 + (vector3f.z * obj + vector3f2.z * i4) * f4;
            floats2[i * 2] = obj > 0 ? 1.0F : 0.0F;
            floats2[i * 2 + 1] = i4 > 0 ? 0.0F : 1.0F;
            ints[i++] = i2;
        }

        return i;
    }

    static {
        Vector3f obj = new Vector3f(0.35F, 1.0F, 0.25F).normalize();
        vector3f27 = obj;
        int[][] ints = new int[6][];
        int[] ints2 = new int[]{0, 1, 3, 2};
        ((Object[])ints)[0] = ints2;
        int[] ints3 = new int[]{4, 6, 7, 5};
        ((Object[])ints)[1] = ints3;
        int[] ints4 = new int[]{0, 4, 5, 1};
        ((Object[])ints)[2] = ints4;
        int[] ints5 = new int[]{2, 3, 7, 6};
        ((Object[])ints)[3] = ints5;
        int[] ints6 = new int[]{0, 2, 6, 4};
        ((Object[])ints)[4] = ints6;
        int[] ints7 = new int[]{1, 5, 7, 3};
        ((Object[])ints)[5] = ints7;
        countArray77 = ints;
        Vector3f[] vector3fArr = new Vector3f[6];
        float f = -1.0F;
        Vector3f vector3f = new Vector3f(f, 0.0F, 0.0F);
        vector3fArr[0] = vector3f;
        Vector3f vector3f2 = new Vector3f(1.0F, 0.0F, 0.0F);
        vector3fArr[1] = vector3f2;
        float f2 = -1.0F;
        Vector3f vector3f3 = new Vector3f(0.0F, f2, 0.0F);
        vector3fArr[2] = vector3f3;
        Vector3f vector3f4 = new Vector3f(0.0F, 1.0F, 0.0F);
        vector3fArr[3] = vector3f4;
        float f3 = -1.0F;
        Vector3f vector3f5 = new Vector3f(0.0F, 0.0F, f3);
        vector3fArr[4] = vector3f5;
        Vector3f vector3f6 = new Vector3f(0.0F, 0.0F, 1.0F);
        vector3fArr[5] = vector3f6;
        vector3fArray3 = vector3fArr;
    }

    public static final class Cube {
        public double coord332;
        public double coord333;
        public double coord334;
        public long stamp479;
        public float ratio1597;
        public float ratio1598;
        public float ratio1599;
        public float ratio1600;
        public float ratio1601;
        public final Vector3f vector3f26 = new Vector3f();
        public boolean enabled476;
    }
}
