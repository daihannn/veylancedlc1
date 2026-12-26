package ru.veylance.client.module.visuals;
import ru.veylance.client.module.ClientModule;
import ru.veylance.client.util.ClientRenderTypes;
import ru.veylance.client.module.ModuleCategory;
import ru.veylance.client.util.ModuleSuspension;
import ru.veylance.client.util.RenderColors;
import ru.veylance.client.module.SliderSetting;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Predicate;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import ru.veylance.client.util.RecordSupport;

public final class BlockBreakModule extends ClientModule {
    private static final int count1091 = 900;
    private static final float ratio1376 = 0.35F;
    private static final float ratio1377 = 14.0F;
    private static final Vector3f vector3f15;
    private static final int[][] countArray52;
    private static final Vector3f[] vector3fArray;
    private final SliderSetting sliderSetting13 = (SliderSetting)this.addSetting(new SliderSetting("count", "Count", 10, 80, 5, 35, ""));
    private final List entries120 = new ArrayList();
    private final List entries121 = new ArrayList();
    private final MutableBlockPos mutableBlockPos4 = new MutableBlockPos();
    private long stamp411;
    private Object state538;

    public BlockBreakModule() {
        super("blockbreak", "BlockBreak", ModuleCategory.VISUALS, "hud-eye", 0.0F, false);
        this.addColorSettings(210, 260);
    }

    public void process276(BlockPos pos, BlockState state) {
        Minecraft minecraft = Minecraft.getInstance();
        if (this.isEnabled() && minecraft.level != null && !state.isAir()) {
            VoxelShape shape = state.getShape(minecraft.level, pos);
            this.apply20(shape.isEmpty() ? new AABB(pos) : shape.bounds().move(pos));
        }
    }

    public void apply21(AABB box) {
        this.apply20(box);
    }

    private void apply20(AABB box) {
        long obj = BlockPos.asLong(Mth.floor(box.getCenter().x), Mth.floor(box.getCenter().y), Mth.floor(box.getCenter().z));
        this.entries120.add(new BlockBreakModule.Flash(box, System.nanoTime()));
        if (this.entries120.size() > 16) {
            this.entries120.removeFirst();
        }

        ThreadLocalRandom obj2 = ThreadLocalRandom.current();
        Vec3 center = box.getCenter();
        double d = Math.max(0.15, box.getXsize() * box.getYsize() * box.getZsize());
        int i = (int)Math.round(this.sliderSetting13.getValue().intValue() * Math.cbrt(d));

        for (int i2 = 0; i2 < i && this.entries121.size() < 900; i2++) {
            BlockBreakModule.Cube cube = new BlockBreakModule.Cube();
            cube.coord256 = box.minX + obj2.nextDouble() * box.getXsize();
            cube.coord257 = box.minY + obj2.nextDouble() * box.getYsize();
            cube.coord258 = box.minZ + obj2.nextDouble() * box.getZsize();
            float f = (float)(cube.coord256 - center.x);
            float f2 = (float)(cube.coord257 - center.y);
            float f3 = (float)(cube.coord258 - center.z);
            float f4 = Math.max(0.05F, (float)Math.sqrt(f * f + f2 * f2 + f3 * f3));
            float f5 = 1.2F + obj2.nextFloat() * 2.4F;
            cube.ratio1368 = f / f4 * f5 + (obj2.nextFloat() - 0.5F);
            cube.ratio1369 = f2 / f4 * f5 + 2.5F + obj2.nextFloat() * 2.5F;
            cube.ratio1370 = f3 / f4 * f5 + (obj2.nextFloat() - 0.5F);
            cube.ratio1371 = 0.035F + obj2.nextFloat() * 0.055F;
            cube.ratio1373 = 1.4F + obj2.nextFloat() * 1.2F;
            cube.ratio1374 = obj2.nextFloat() * (float) (Math.PI * 2);
            cube.ratio1375 = (4.0F + obj2.nextFloat() * 8.0F) * (obj2.nextBoolean() ? 1 : -1);
            cube.vector3f14.set((float)obj2.nextGaussian(), (float)obj2.nextGaussian(), (float)obj2.nextGaussian()).normalize();
            cube.stamp410 = obj;
            this.entries121.add(cube);
        }
    }

    public void process277(double d, double d2, double d3, float f, float f2, float f3, float f4, float f5) {
        if (this.entries121.size() < 900) {
            ThreadLocalRandom obj = ThreadLocalRandom.current();
            BlockBreakModule.Cube cube = new BlockBreakModule.Cube();
            cube.coord256 = d;
            cube.coord257 = d2;
            cube.coord258 = d3;
            cube.ratio1368 = f;
            cube.ratio1369 = f2;
            cube.ratio1370 = f3;
            cube.ratio1371 = f4;
            cube.ratio1373 = f5;
            cube.ratio1374 = obj.nextFloat() * (float) (Math.PI * 2);
            cube.ratio1375 = (4.0F + obj.nextFloat() * 8.0F) * (obj.nextBoolean() ? 1 : -1);
            cube.vector3f14.set((float)obj.nextGaussian(), (float)obj.nextGaussian(), (float)obj.nextGaussian()).normalize();
            this.entries121.add(cube);
        }
    }

    public void process278(LevelRenderContext levelRenderContext) {
        if (!ModuleSuspension.isSuspended()) {
            Minecraft minecraft = Minecraft.getInstance();
            long l = System.nanoTime();
            float f = this.stamp411 == 0L ? 0.016666668F : Math.min(0.05F, (float)(l - this.stamp411) / 1.0E9F);
            this.stamp411 = l;
            if (minecraft.level != this.state538) {
                this.state538 = minecraft.level;
                this.entries120.clear();
                this.entries121.clear();
            }

            if (minecraft.level != null) {
                this.entries120.removeIf(makePredicate68(l));
                this.update182(minecraft, f);
                if (!this.entries120.isEmpty() || !this.entries121.isEmpty()) {
                    Vec3 pos = levelRenderContext.levelState().cameraRenderState.pos;
                    int i = this.getColors()[0];
                    int i2 = (this.entries120.size() + this.entries121.size()) * 24;
                    float[] floats = new float[i2 * 3];
                    float[] floats2 = new float[i2 * 2];
                    int[] ints = new int[i2];
                    int i3 = 0;
                    Quaternionf quaternionf = new Quaternionf();
                    float[] floats3 = new float[24];
                    Vector3f vector3f = new Vector3f();
                    Vector3f vector3f2 = new Vector3f();

                    for (BlockBreakModule.Flash flash : (Iterable<BlockBreakModule.Flash>)(Object)(this.entries120)) {
                        float obj = (float)(l - flash.start()) / 1.0E9F / 0.35F;
                        float f2 = 1.0F - obj * obj;
                        AABB box2 = flash.box();
                        Vec3 center = box2.getCenter();
                        float f3 = (float)(box2.getXsize() / 2.0 * f2);
                        float f4 = (float)(box2.getYsize() / 2.0 * f2);
                        float f5 = (float)(box2.getZsize() / 2.0 * f2);
                        quaternionf.identity();
                        process275(floats3, vector3f, quaternionf, (float)(center.x - pos.x), (float)(center.y - pos.y), (float)(center.z - pos.z), f3, f4, f5);
                        i3 = faces(floats, floats2, ints, i3, floats3, quaternionf, vector3f2, i, (1.0F - obj) * 0.9F, 0.4F);
                    }

                    for (BlockBreakModule.Cube cube : (Iterable<BlockBreakModule.Cube>)(Object)(this.entries121)) {
                        float obj2 = cube.ratio1372 / cube.ratio1373;
                        float f6 = Math.min(1.0F, cube.ratio1372 / 0.08F) * (1.0F - smooth((obj2 - 0.7F) / 0.3F));
                        float f7 = cube.ratio1371 * (1.0F - 0.5F * smooth((obj2 - 0.6F) / 0.4F));
                        quaternionf.fromAxisAngleRad(cube.vector3f14, cube.ratio1374);
                        process275(floats3, vector3f, quaternionf, (float)(cube.coord256 - pos.x), (float)(cube.coord257 - pos.y), (float)(cube.coord258 - pos.z), f7, f7, f7);
                        i3 = faces(floats, floats2, ints, i3, floats3, quaternionf, vector3f2, i, f6, 0.15F);
                    }

                    ClientRenderTypes.submitQuads(levelRenderContext.submitNodeCollector(), levelRenderContext.poseStack(), ClientRenderTypes.glowCube(), floats, floats2, ints, 0, i3);
                }
            }
        }
    }

    private void update182(Minecraft mc, float f) {
        float obj = (float)Math.exp(-f * 0.5);
        this.entries121.removeIf(makePredicate69(f));

        for (BlockBreakModule.Cube cube : (Iterable<BlockBreakModule.Cube>)(Object)(this.entries121)) {
            cube.ratio1368 *= obj;
            cube.ratio1370 *= obj;
            cube.ratio1369 = cube.ratio1369 * obj - 14.0F * f;
            boolean flag = false;

            for (int i = 0; i < 3; i++) {
                double obj2 = i == 0 ? cube.coord256 : (i == 1 ? cube.coord257 : cube.coord258);
                float f2 = i == 0 ? cube.ratio1368 : (i == 1 ? cube.ratio1369 : cube.ratio1370);
                double d = obj2 + f2 * f;
                if (i == 0) {
                    cube.coord256 = d;
                } else if (i == 1) {
                    cube.coord257 = d;
                } else {
                    cube.coord258 = d;
                }

                if (this.check300(mc, cube, cube.coord256, cube.coord257 - (i == 1 ? cube.ratio1371 : 0.0F), cube.coord258)) {
                    if (i == 0) {
                        cube.coord256 = obj2;
                        cube.ratio1368 *= -0.45F;
                    } else if (i == 1) {
                        cube.coord257 = obj2;
                        flag = cube.ratio1369 < 0.0F;
                        cube.ratio1369 *= -0.4F;
                        if (Math.abs(cube.ratio1369) < 0.5F) {
                            cube.ratio1369 = 0.0F;
                        }
                    } else {
                        cube.coord258 = obj2;
                        cube.ratio1370 *= -0.45F;
                    }
                }
            }

            if (flag) {
                float obj3 = (float)Math.exp(-f * 3.2);
                float f3 = (float)Math.exp(-f * 2.4);
                cube.ratio1368 *= obj3;
                cube.ratio1370 *= obj3;
                cube.ratio1375 *= f3;
            }

            cube.ratio1374 = cube.ratio1374 + cube.ratio1375 * f;
        }
    }

    private boolean check300(Minecraft mc, BlockBreakModule.Cube cube, double d, double d2, double d3) {
        this.mutableBlockPos4.set(Mth.floor(d), Mth.floor(d2), Mth.floor(d3));
        if (this.mutableBlockPos4.asLong() == cube.stamp410) {
            return false;
        }

        VoxelShape collisionShape = mc.level.getBlockState(this.mutableBlockPos4).getCollisionShape(mc.level, this.mutableBlockPos4);
        if (collisionShape.isEmpty()) {
            return false;
        }

        AABB obj = collisionShape.bounds();
        double d4 = d - this.mutableBlockPos4.getX();
        double d5 = d2 - this.mutableBlockPos4.getY();
        double d6 = d3 - this.mutableBlockPos4.getZ();
        return d4 >= obj.minX && d4 <= obj.maxX && d5 >= obj.minY && d5 <= obj.maxY && d6 >= obj.minZ && d6 <= obj.maxZ;
    }

    private static void process275(float[] floats, Vector3f vector3f, Quaternionf quaternionf, float f, float f2, float f3, float f4, float f5, float f6) {
        for (int i = 0; i < 8; i++) {
            vector3f.set((i & 4) == 0 ? -f4 : f4, (i & 2) == 0 ? -f5 : f5, (i & 1) == 0 ? -f6 : f6).rotate(quaternionf);
            floats[i * 3] = f + vector3f.x;
            floats[i * 3 + 1] = f2 + vector3f.y;
            floats[i * 3 + 2] = f3 + vector3f.z;
        }
    }

    private static int faces(float[] floats, float[] floats2, int[] ints, int i, float[] floats3, Quaternionf quaternionf, Vector3f vector3f, int i2, float f, float f2) {
        if (f < 0.004F) {
            return i;
        }

        for (int i3 = 0; i3 < 6; i3++) {
            float obj = 0.55F + 0.45F * Math.max(0.0F, vector3f.set(vector3fArray[i3]).rotate(quaternionf).dot(vector3f15));
            int i4 = RenderColors.withOpacity(f, RenderColors.mix(0, RenderColors.mix(i2, 16777215, f2), obj));

            for (int i5 = 0; i5 < 4; i5++) {
                int obj2 = countArray52[i3][i5];
                floats[i * 3] = floats3[obj2 * 3];
                floats[i * 3 + 1] = floats3[obj2 * 3 + 1];
                floats[i * 3 + 2] = floats3[obj2 * 3 + 2];
                floats2[i * 2] = i5 != 1 && i5 != 2 ? 0.0F : 1.0F;
                floats2[i * 2 + 1] = i5 >= 2 ? 1.0F : 0.0F;
                ints[i++] = i4;
            }
        }

        return i;
    }

    private static float smooth(float f) {
        f = Mth.clamp(f, 0.0F, 1.0F);
        return f * f * (3.0F - 2.0F * f);
    }

    private static boolean lmb_step_0(float f, BlockBreakModule.Cube cube) {
        return (cube.ratio1372 += f) >= cube.ratio1373;
    }

    private static boolean lmb_submit_0(long l, BlockBreakModule.Flash flash) {
        return (float)(l - flash.start()) / 1.0E9F >= 0.35F;
    }

    public static Predicate<BlockBreakModule.Flash> makePredicate68(long l) {
        return (_p0) -> BlockBreakModule.readValue189(l, (BlockBreakModule.Flash)_p0);
    }

    public static Predicate<BlockBreakModule.Cube> makePredicate69(float f) {
        return (_p0) -> BlockBreakModule.readValue190(f, (BlockBreakModule.Cube)_p0);
    }

    public static boolean readValue189(long l, BlockBreakModule.Flash flash) {
        return lmb_submit_0(l, flash);
    }

    public static boolean readValue190(float f, BlockBreakModule.Cube cube) {
        return lmb_step_0(f, cube);
    }

    static {
        Vector3f obj = new Vector3f(0.35F, 1.0F, 0.25F).normalize();
        vector3f15 = obj;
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
        countArray52 = ints;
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
        vector3fArray = vector3fArr;
    }

    public static final class Cube {
        public double coord256;
        public double coord257;
        public double coord258;
        public float ratio1368;
        public float ratio1369;
        public float ratio1370;
        public float ratio1371;
        public float ratio1372;
        public float ratio1373;
        public float ratio1374;
        public float ratio1375;
        public long stamp410 = Long.MIN_VALUE;
        public final Vector3f vector3f14 = new Vector3f();
    }

    public record Flash(AABB box, long start) {
        @Override
        public final String toString() {
            return RecordSupport.toString(this, BlockBreakModule.Flash.class, "box;start", "1:box\n1:start");
        }

        @Override
        public final int hashCode() {
            return RecordSupport.hashCode(this, BlockBreakModule.Flash.class, "box;start", "1:box\n1:start");
        }

        @Override
        public final boolean equals(Object obj) {
            return RecordSupport.equals(this, obj, BlockBreakModule.Flash.class, "box;start", "1:box\n1:start");
        }
    }

}
