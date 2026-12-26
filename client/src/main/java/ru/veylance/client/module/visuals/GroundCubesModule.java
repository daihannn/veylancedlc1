package ru.veylance.client.module.visuals;
import ru.veylance.client.module.ClientModule;
import ru.veylance.client.util.ClientRenderTypes;
import ru.veylance.client.module.ModuleCategory;
import ru.veylance.client.util.ModuleSuspension;
import ru.veylance.client.util.RenderColors;
import ru.veylance.client.module.SliderSetting;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Predicate;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.Direction.Axis;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public final class GroundCubesModule extends ClientModule {
    private static final int count1131 = 400;
    private static final float ratio1492 = 16.0F;
    private static final double coord295 = 2.0;
    private static final Vector3f vector3f22;
    private static final Vector3f vector3f23;
    private static final Vector3f vector3f24;
    private static final int[][] countArray62;
    private static final Vector3f[] vector3fArray2;
    private final SliderSetting amountSetting = (SliderSetting)this.addSetting(new SliderSetting("amount", "Count", 2, 60, 1, 14, ""));
    private final SliderSetting sliderSetting37 = (SliderSetting)this.addSetting(new SliderSetting("size", "Size", 8, 50, 1, 24, "", 100));
    private final List entries133 = new ArrayList();
    private final MutableBlockPos mutableBlockPos7 = new MutableBlockPos();
    private long stamp441;
    private float ratio1493;
    private boolean enabled458 = true;
    private Object state544;

    public GroundCubesModule() {
        super("groundcubes", "GroundCubes", ModuleCategory.VISUALS, "hud-eye", 0.0F, false);
        this.addColorSettings(210, 260);
    }

    @Override
    public void tick(Minecraft mc) {
        LocalPlayer player = mc.player;
        if (player != null) {
            boolean obj = player.onGround();
            if (this.enabled458 && !obj && player.getDeltaMovement().y > 0.05) {
                this.jump(player);
            }

            this.enabled458 = obj;
        }
    }

    private void jump(LocalPlayer player) {
        ThreadLocalRandom obj = ThreadLocalRandom.current();
        Vec3 deltaMovement = player.getDeltaMovement();

        for (GroundCubesModule.Cube cube : (Iterable<GroundCubesModule.Cube>)(Object)(this.entries133)) {
            double obj2 = cube.coord292 - player.getX();
            double d = cube.coord294 - player.getZ();
            double d2 = Math.sqrt(obj2 * obj2 + d * d);
            if (!(d2 > 1.6) && !cube.enabled457) {
                float obj3 = (float)(1.0 - d2 / 1.6);
                cube.enabled457 = true;
                cube.ratio1484 = (float)(deltaMovement.y * 20.0 * (0.75 + 0.35 * obj.nextFloat()) * (0.6 + 0.4 * obj3));
                cube.ratio1483 = (float)(deltaMovement.x * 20.0 * 0.8 + obj2 / Math.max(d2, 0.1) * obj.nextFloat() * 1.2);
                cube.ratio1485 = (float)(deltaMovement.z * 20.0 * 0.8 + d / Math.max(d2, 0.1) * obj.nextFloat() * 1.2);
                cube.ratio1490 = (obj.nextFloat() * 2.0F - 1.0F) * 14.0F;
                cube.vector3f21.set(obj.nextFloat() - 0.5F, obj.nextFloat() - 0.5F, obj.nextFloat() - 0.5F).normalize();
                cube.ratio1488 = Math.max(cube.ratio1488, cube.ratio1487 + 1.1F + obj.nextFloat() * 0.4F);
            }
        }
    }

    public void process296(LevelRenderContext levelRenderContext) {
        if (!ModuleSuspension.isSuspended()) {
            Minecraft minecraft = Minecraft.getInstance();
            long l = System.nanoTime();
            float f = this.stamp441 == 0L ? 0.016666668F : Math.min(0.05F, (float)(l - this.stamp441) / 1.0E9F);
            this.stamp441 = l;
            if (minecraft.level != this.state544) {
                this.state544 = minecraft.level;
                this.entries133.clear();
            }

            if (minecraft.level != null) {
                if (this.isEnabled() && minecraft.player != null && !minecraft.player.isSpectator()) {
                    this.spawn(minecraft, f);
                }

                this.update195(minecraft, f);
                if (!this.entries133.isEmpty()) {
                    Vec3 pos = levelRenderContext.levelState().cameraRenderState.pos;
                    Quaternionf orientation = levelRenderContext.levelState().cameraRenderState.orientation;
                    Vector3f vector3f3 = new Vector3f(1.0F, 0.0F, 0.0F).rotate(orientation);
                    Vector3f vector3f4 = new Vector3f(0.0F, 1.0F, 0.0F).rotate(orientation);
                    int[] colors = this.getColors();
                    int i = this.entries133.size();
                    float[] floats = new float[i * 24 * 3];
                    float[] floats2 = new float[i * 24 * 2];
                    int[] ints = new int[i * 24];
                    float[] floats3 = new float[i * 4 * 3];
                    float[] floats4 = new float[i * 4 * 2];
                    int[] ints2 = new int[i * 4];
                    int i2 = 0;
                    int i3 = 0;
                    Quaternionf quaternionf = new Quaternionf();
                    float[] floats5 = new float[24];
                    Vector3f vector3f = new Vector3f();
                    Vector3f vector3f2 = new Vector3f();

                    for (GroundCubesModule.Cube cube : (Iterable<GroundCubesModule.Cube>)(Object)(this.entries133)) {
                        float obj = cube.ratio1487 / cube.ratio1488;
                        float f2 = interpolate33(cube.ratio1487 / 0.2F);
                        float f3 = 1.0F - smooth((obj - 0.65F) / 0.35F);
                        float f4 = cube.ratio1486 * f2 * (0.35F + 0.65F * f3);
                        float f5 = Math.min(1.0F, cube.ratio1487 / 0.06F) * f3;
                        if (!(f5 < 0.004F)) {
                            float obj2 = (float)(cube.coord292 - pos.x);
                            float f6 = (float)(cube.coord293 - pos.y);
                            float f7 = (float)(cube.coord294 - pos.z);
                            quaternionf.fromAxisAngleRad(cube.vector3f21, cube.ratio1489);
                            process295(floats5, vector3f, quaternionf, obj2, f6 + f4, f7, f4);
                            int i4 = RenderColors.mix(colors[0], colors[1], cube.ratio1491);
                            int i5 = RenderColors.mix(RenderColors.mix(colors[0], colors[1], 1.0F - cube.ratio1491), 16777215, 0.25F);
                            i2 = faces(floats, floats2, ints, i2, floats5, quaternionf, vector3f2, i4, i5, f5);
                            if (cube.enabled457) {
                                i3 = computeIndex151(
                                    floats3,
                                    floats4,
                                    ints2,
                                    i3,
                                    obj2,
                                    f6 + f4,
                                    f7,
                                    vector3f3,
                                    vector3f4,
                                    f4 * 3.6F,
                                    RenderColors.withOpacity(f5 * 0.3F, i4)
                                );
                            } else {
                                i3 = computeIndex151(
                                    floats3,
                                    floats4,
                                    ints2,
                                    i3,
                                    obj2,
                                    f6 + 0.02F,
                                    f7,
                                    vector3f22,
                                    vector3f23,
                                    f4 * 3.8F,
                                    RenderColors.withOpacity(f5 * 0.42F, i4)
                                );
                            }
                        }
                    }

                    ClientRenderTypes.submitQuads(levelRenderContext.submitNodeCollector(), levelRenderContext.poseStack(), ClientRenderTypes.softDot(), floats3, floats4, ints2, 0, i3);
                    ClientRenderTypes.submitQuads(levelRenderContext.submitNodeCollector(), levelRenderContext.poseStack(), ClientRenderTypes.gemCube(), floats, floats2, ints, 0, i2);
                }
            }
        }
    }

    private void spawn(Minecraft mc, float f) {
        ThreadLocalRandom obj = ThreadLocalRandom.current();
        int i = this.amountSetting.getValue();
        int i2 = 0;
        Iterator it = this.entries133.iterator();

        while (it.hasNext()) {
            if (!((GroundCubesModule.Cube)it.next()).enabled457) {
                i2++;
            }
        }

        this.ratio1493 = Math.min(i, this.ratio1493 + i / 0.7F * f);
        LocalPlayer player = mc.player;

        while (i2 < i && this.ratio1493 >= 1.0F && this.entries133.size() < 400) {
            this.ratio1493--;
            i2++;
            double d5 = obj.nextDouble() * Math.PI * 2.0;
            double d = Math.sqrt(obj.nextDouble()) * 2.0;
            double d2 = player.getX() + Math.cos(d5) * d;
            double d3 = player.getZ() + Math.sin(d5) * d;
            double d4 = this.compute221(mc, d2, player.getY() + 0.5, d3);
            if (!Double.isNaN(d4)) {
                GroundCubesModule.Cube cube = new GroundCubesModule.Cube();
                cube.coord292 = d2;
                cube.coord293 = d4;
                cube.coord294 = d3;
                cube.ratio1486 = this.sliderSetting37.getValue().intValue() / 100.0F * (0.6F + 0.6F * obj.nextFloat()) / 2.0F;
                cube.ratio1488 = 0.45F + obj.nextFloat() * 0.45F;
                cube.ratio1491 = obj.nextFloat();
                cube.ratio1489 = 0.0F;
                cube.ratio1490 = 0.0F;
                cube.vector3f21.set(0.0F, 1.0F, 0.0F);
                this.entries133.add(cube);
            }
        }
    }

    private double compute221(Minecraft mc, double d, double d2, double d3) {
        for (int i = 0; i < 5; i++) {
            this.mutableBlockPos7.set(Mth.floor(d), Mth.floor(d2) - i, Mth.floor(d3));
            VoxelShape collisionShape = mc.level.getBlockState(this.mutableBlockPos7).getCollisionShape(mc.level, this.mutableBlockPos7);
            if (!collisionShape.isEmpty()) {
                return this.mutableBlockPos7.getY() + collisionShape.max(Axis.Y);
            }
        }

        return Double.NaN;
    }

    private void update195(Minecraft mc, float f) {
        this.entries133.removeIf(makePredicate32(f));
        float f2 = (float)Math.exp(-f * 0.6);

        for (GroundCubesModule.Cube cube : (Iterable<GroundCubesModule.Cube>)(Object)(this.entries133)) {
            if (cube.enabled457) {
                cube.ratio1489 = cube.ratio1489 + cube.ratio1490 * f;
                cube.ratio1483 *= f2;
                cube.ratio1485 *= f2;
                cube.ratio1484 -= 16.0F * f;
                boolean flag = false;

                for (int i = 0; i < 3; i++) {
                    double obj = i == 0 ? cube.coord292 : (i == 1 ? cube.coord293 : cube.coord294);
                    float f3 = i == 0 ? cube.ratio1483 : (i == 1 ? cube.ratio1484 : cube.ratio1485);
                    double d = obj + f3 * f;
                    if (i == 0) {
                        cube.coord292 = d;
                    } else if (i == 1) {
                        cube.coord293 = d;
                    } else {
                        cube.coord294 = d;
                    }

                    if (this.check310(mc, cube.coord292, cube.coord293, cube.coord294)) {
                        if (i == 0) {
                            cube.coord292 = obj;
                            cube.ratio1483 *= -0.4F;
                        } else if (i == 1) {
                            cube.coord293 = obj;
                            flag = cube.ratio1484 < 0.0F;
                            cube.ratio1484 *= -0.38F;
                            if (Math.abs(cube.ratio1484) < 0.7F) {
                                cube.ratio1484 = 0.0F;
                            }
                        } else {
                            cube.coord294 = obj;
                            cube.ratio1485 *= -0.4F;
                        }
                    }
                }

                if (flag) {
                    float obj2 = (float)Math.exp(-f * 3.5);
                    cube.ratio1483 *= obj2;
                    cube.ratio1485 *= obj2;
                    cube.ratio1490 = cube.ratio1490 * (float)Math.exp(-f * 3.0F);
                    if (cube.ratio1484 == 0.0F && Math.abs(cube.ratio1483) + Math.abs(cube.ratio1485) < 0.2F) {
                        cube.enabled457 = false;
                        cube.ratio1490 = 0.0F;
                    }
                }
            }
        }
    }

    private boolean check310(Minecraft mc, double d, double d2, double d3) {
        this.mutableBlockPos7.set(Mth.floor(d), Mth.floor(d2), Mth.floor(d3));
        VoxelShape collisionShape = mc.level.getBlockState(this.mutableBlockPos7).getCollisionShape(mc.level, this.mutableBlockPos7);
        if (collisionShape.isEmpty()) {
            return false;
        }

        AABB obj = collisionShape.bounds();
        double d4 = d - this.mutableBlockPos7.getX();
        double d5 = d2 - this.mutableBlockPos7.getY();
        double d6 = d3 - this.mutableBlockPos7.getZ();
        return d4 >= obj.minX && d4 <= obj.maxX && d5 >= obj.minY && d5 < obj.maxY && d6 >= obj.minZ && d6 <= obj.maxZ;
    }

    private static void process295(float[] floats, Vector3f vector3f, Quaternionf quaternionf, float f, float f2, float f3, float f4) {
        for (int i = 0; i < 8; i++) {
            vector3f.set((i & 4) == 0 ? -f4 : f4, (i & 2) == 0 ? -f4 : f4, (i & 1) == 0 ? -f4 : f4).rotate(quaternionf);
            floats[i * 3] = f + vector3f.x;
            floats[i * 3 + 1] = f2 + vector3f.y;
            floats[i * 3 + 2] = f3 + vector3f.z;
        }
    }

    private static int faces(float[] floats, float[] floats2, int[] ints, int i, float[] floats3, Quaternionf quaternionf, Vector3f vector3f, int i2, int i3, float f) {
        for (int i4 = 0; i4 < 6; i4++) {
            float obj = 0.55F + 0.45F * Math.max(0.0F, vector3f.set(vector3fArray2[i4]).rotate(quaternionf).dot(vector3f24));
            int i5 = RenderColors.withOpacity(f, RenderColors.mix(0, i2, obj));
            int i6 = RenderColors.withOpacity(f, RenderColors.mix(0, i3, obj));

            for (int i7 = 0; i7 < 4; i7++) {
                int obj2 = countArray62[i4][i7];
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

    private static int computeIndex151(
        float[] floats, float[] floats2, int[] ints, int i, float f, float f2, float f3, Vector3f vector3f, Vector3f vector3f2, float f4, int i2
    ) {
        for (int i3 = 0; i3 < 4; i3++) {
            int obj = i3 != 1 && i3 != 2 ? -1 : 1;
            int i4 = i3 >= 2 ? 1 : -1;
            floats[i * 3] = f + (vector3f.x * obj + vector3f2.x * i4) * f4;
            floats[i * 3 + 1] = f2 + (vector3f.y * obj + vector3f2.y * i4) * f4;
            floats[i * 3 + 2] = f3 + (vector3f.z * obj + vector3f2.z * i4) * f4;
            floats2[i * 2] = obj > 0 ? 1.0F : 0.0F;
            floats2[i * 2 + 1] = i4 > 0 ? 1.0F : 0.0F;
            ints[i++] = i2;
        }

        return i;
    }

    private static float interpolate33(float f) {
        float obj = Mth.clamp(f, 0.0F, 1.0F) - 1.0F;
        return 1.0F + 2.4F * obj * obj * obj + 1.4F * obj * obj;
    }

    private static float smooth(float f) {
        f = Mth.clamp(f, 0.0F, 1.0F);
        return f * f * (3.0F - 2.0F * f);
    }

    private static boolean lmb_step_0(float f, GroundCubesModule.Cube cube) {
        return (cube.ratio1487 += f) >= cube.ratio1488;
    }

    public static Predicate<GroundCubesModule.Cube> makePredicate32(float f) {
        return (_p0) -> GroundCubesModule.readValue761(f, (GroundCubesModule.Cube)_p0);
    }

    public static boolean readValue761(float f, GroundCubesModule.Cube cube) {
        return lmb_step_0(f, cube);
    }

    static {
        Vector3f vector3f = new Vector3f(1.0F, 0.0F, 0.0F);
        vector3f22 = vector3f;
        Vector3f vector3f2 = new Vector3f(0.0F, 0.0F, 1.0F);
        vector3f23 = vector3f2;
        Vector3f vector3f9 = new Vector3f(0.35F, 1.0F, 0.25F).normalize();
        vector3f24 = vector3f9;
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
        countArray62 = ints;
        Vector3f[] vector3fArr = new Vector3f[6];
        float f = -1.0F;
        Vector3f vector3f3 = new Vector3f(f, 0.0F, 0.0F);
        vector3fArr[0] = vector3f3;
        Vector3f vector3f4 = new Vector3f(1.0F, 0.0F, 0.0F);
        vector3fArr[1] = vector3f4;
        float f2 = -1.0F;
        Vector3f vector3f5 = new Vector3f(0.0F, f2, 0.0F);
        vector3fArr[2] = vector3f5;
        Vector3f vector3f6 = new Vector3f(0.0F, 1.0F, 0.0F);
        vector3fArr[3] = vector3f6;
        float f3 = -1.0F;
        Vector3f vector3f7 = new Vector3f(0.0F, 0.0F, f3);
        vector3fArr[4] = vector3f7;
        Vector3f vector3f8 = new Vector3f(0.0F, 0.0F, 1.0F);
        vector3fArr[5] = vector3f8;
        vector3fArray2 = vector3fArr;
    }

    public static final class Cube {
        public double coord292;
        public double coord293;
        public double coord294;
        public float ratio1483;
        public float ratio1484;
        public float ratio1485;
        public float ratio1486;
        public float ratio1487;
        public float ratio1488;
        public float ratio1489;
        public float ratio1490;
        public float ratio1491;
        public boolean enabled457;
        public final Vector3f vector3f21 = new Vector3f();
    }

}
