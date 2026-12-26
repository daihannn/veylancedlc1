package ru.veylance.client.module.visuals;
import ru.veylance.client.module.BooleanSetting;
import ru.veylance.client.module.ClientModule;
import ru.veylance.client.module.ModuleCategory;
import ru.veylance.client.util.ModuleSuspension;
import ru.veylance.client.util.ParticleMeshSubmitter;
import ru.veylance.client.util.RenderColors;
import ru.veylance.client.module.SliderSetting;
import ru.veylance.client.util.SurfaceHeightResolver;
import ru.veylance.client.util.TrailMeshBuilder;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public final class FirefliesModule extends ClientModule {
    private static final int count1128 = 24;
    private static final long stamp435 = 24000000L;
    private static final float ratio1458 = 0.55F;
    private static final int count1129 = 6;
    private static final int count1130 = 6;
    private static final double coord288 = 1.5;
    private static final double coord289 = 0.3;
    private static final double coord290 = 3.2;
    private final SliderSetting sliderSetting28 = (SliderSetting)this.addSetting(new SliderSetting("count", "Count", 5, 120, 5, 30, ""));
    private final SliderSetting sliderSetting29 = (SliderSetting)this.addSetting(new SliderSetting("speed", "Speed", 2, 40, 1, 12, "", 10));
    private final SliderSetting sliderSetting30 = (SliderSetting)this.addSetting(new SliderSetting("distance", "Distance", 3, 25, 1, 7, "blocks"));
    private final BooleanSetting groundlightSetting = (BooleanSetting)this.addSetting(new BooleanSetting("groundLight", "Ground light", true));
    private final BooleanSetting sparksSetting = (BooleanSetting)this.addSetting(new BooleanSetting("sparks", "Sparks", true));
    private final List entries132 = new ArrayList();
    private final FirefliesModule.Batch batch1 = new FirefliesModule.Batch();
    private final FirefliesModule.Batch batch5 = new FirefliesModule.Batch();
    private final FirefliesModule.Batch batch6 = new FirefliesModule.Batch();
    private final FirefliesModule.Batch batch7 = new FirefliesModule.Batch();
    private final float[] ratioArray112 = new float[72];
    private final float[] ratioArray113 = new float[24];
    private final float[] ratioArray114 = new float[24];
    private final int[] countArray60 = new int[24];
    private final int[] countArray61 = new int[24];
    private final MutableBlockPos mutableBlockPos6 = new MutableBlockPos();
    private float ratio1459;
    private long stamp436;
    private Object state543;

    public FirefliesModule() {
        super("fireflies", "Fireflies", ModuleCategory.VISUALS, "hud-eye", 0.0F, false);
        this.addColorSettings(210, 260);
    }

    public void process293(LevelRenderContext levelRenderContext) {
        if (!ModuleSuspension.isSuspended()) {
            Minecraft minecraft = Minecraft.getInstance();
            long l = System.nanoTime();
            float f = this.stamp436 == 0L ? 0.016666668F : Math.min(0.05F, (float)(l - this.stamp436) / 1.0E9F);
            this.stamp436 = l;
            this.ratio1459 = this.ratio1459 + ((this.isActive() ? 1 : 0) - this.ratio1459) * (1.0F - (float)Math.exp(-f * 3.0F));
            LocalPlayer player = minecraft.player;
            if (minecraft.level != this.state543) {
                this.state543 = minecraft.level;
                this.entries132.clear();
            }

            if (player != null && minecraft.level != null && !(this.ratio1459 < 0.004F)) {
                while (this.entries132.size() < this.sliderSetting28.getValue()) {
                    this.entries132.add(new FirefliesModule.Fly());
                }

                while (this.entries132.size() > this.sliderSetting28.getValue()) {
                    this.entries132.removeLast();
                }

                Vec3 pos = levelRenderContext.levelState().cameraRenderState.pos;
                Quaternionf orientation = levelRenderContext.levelState().cameraRenderState.orientation;
                Vector3f vector3f = new Vector3f(1.0F, 0.0F, 0.0F).rotate(orientation);
                Vector3f vector3f2 = new Vector3f(0.0F, 1.0F, 0.0F).rotate(orientation);
                int[] colors = this.getColors();
                Vec3 vec = player.position();
                float f2 = this.sliderSetting29.getValue().intValue() / 10.0F;
                double d = Math.max(2.5, this.sliderSetting30.getValue().intValue());
                double d2 = (d + 5.0) * (d + 5.0);
                boolean flag = this.groundlightSetting.getValue();
                boolean flag2 = this.sparksSetting.getValue();
                this.batch1.reset(this.entries132.size() * 24);
                this.batch5.reset(this.entries132.size() * 24);
                this.batch6.reset(this.entries132.size() * 7);
                this.batch7.reset(this.entries132.size());
                float[] floats = this.ratioArray112;
                float[] floats2 = this.ratioArray113;
                float[] floats3 = this.ratioArray114;
                int[] ints = this.countArray60;
                int[] ints2 = this.countArray61;
                Iterator it = this.entries132.iterator();

                while (true) {
                    FirefliesModule.Fly obj;
                    float f3;
                    while (true) {
                        if (!it.hasNext()) {
                            ParticleMeshSubmitter.submitSeparateBuffers(
                                levelRenderContext.submitNodeCollector(),
                                levelRenderContext.poseStack(),
                                this.batch1.ratioArray109,
                                this.batch1.ratioArray110,
                                this.batch1.countArray59,
                                this.batch1.count1121,
                                this.batch5.ratioArray109,
                                this.batch5.ratioArray110,
                                this.batch5.countArray59,
                                this.batch5.count1121,
                                this.batch6.ratioArray109,
                                this.batch6.ratioArray110,
                                this.batch6.countArray59,
                                this.batch6.count1121,
                                this.batch7.ratioArray109,
                                this.batch7.ratioArray110,
                                this.batch7.countArray59,
                                this.batch7.count1121
                            );
                            return;
                        }

                        obj = (FirefliesModule.Fly)it.next();
                        f3 = (float)(l - obj.stamp432) / 1.0E9F;
                        if (obj.enabled451 && !(f3 >= obj.ratio1450) && !(compute215(obj.coord272 - vec.x, 0.0, obj.coord274 - vec.z) > d2)) {
                            break;
                        }

                        boolean obj2 = !obj.enabled451;
                        obj.enabled451 = false;
                        if (this.isEnabled()) {
                            update190(obj, minecraft, vec, d, obj2 ? l + (long)(ThreadLocalRandom.current().nextFloat() * 3.0E9) : l);
                            if (obj.enabled451) {
                                f3 = (float)(l - obj.stamp432) / 1.0E9F;
                                break;
                            }
                        }
                    }

                    if (!(f3 < 0.0F)) {
                        fly(obj, minecraft, vec, d, f3, f, f2, l);
                        float f12 = Mth.clamp(f3 / 0.9F, 0.0F, 1.0F) * Mth.clamp((obj.ratio1450 - f3) / 1.3F, 0.0F, 1.0F) * this.ratio1459;
                        if (!(f12 < 0.004F)) {
                            float obj3 = 0.5F + 0.5F * Mth.sin(f3 * obj.ratio1454 + obj.ratio1453);
                            float f4 = 0.4F + 0.6F * obj3 * obj3;
                            float f5 = f12 * f4;
                            int i = RenderColors.mix(colors[0], colors[1], obj.ratio1452);
                            float f6 = (float)(obj.coord284 - pos.x);
                            float f7 = (float)(obj.coord285 - pos.y);
                            float f8 = (float)(obj.coord286 - pos.z);
                            int i2 = 0;

                            for (int i3 = 0; i3 < obj.count1123; i3++) {
                                int obj4 = Math.floorMod(obj.count1122 - i3, 24);
                                float f9 = (float)(l - obj.stampArray10[obj4]) / 1.0E9F / 0.55F;
                                if (f9 >= 1.0F) {
                                    break;
                                }

                                floats[i2 * 3] = (float)(obj.coordArray16[obj4 * 3] - pos.x);
                                floats[i2 * 3 + 1] = (float)(obj.coordArray16[obj4 * 3 + 1] - pos.y);
                                floats[i2 * 3 + 2] = (float)(obj.coordArray16[obj4 * 3 + 2] - pos.z);
                                float f10 = 1.0F - f9;
                                float f11 = f10 * f10 * (3.0F - 2.0F * f10);
                                int i4 = f9 < 0.15F
                                    ? RenderColors.mix(16777215, i, f9 / 0.15F * 0.7F + 0.3F)
                                    : RenderColors.mix(i, colors[1], (f9 - 0.15F) / 0.85F * 0.5F);
                                floats2[i2] = obj.ratio1451 * 0.22F * (0.3F + 0.7F * f11);
                                ints[i2] = RenderColors.withOpacity(f5 * f11 * f11 * 0.85F, i4);
                                floats3[i2] = obj.ratio1451 * 1.3F * (0.35F + 0.65F * f11);
                                ints2[i2] = RenderColors.withOpacity(f5 * f11 * 0.4F, i);
                                i2++;
                            }

                            this.batch1.count1121 = TrailMeshBuilder.appendRibbon(this.batch1.ratioArray109, this.batch1.ratioArray110, this.batch1.countArray59, this.batch1.count1121, floats, i2, floats3, ints2);
                            this.batch5.count1121 = TrailMeshBuilder.appendRibbon(this.batch5.ratioArray109, this.batch5.ratioArray110, this.batch5.countArray59, this.batch5.count1121, floats, i2, floats2, ints);
                            if (flag2) {
                                if (l >= obj.stamp434) {
                                    process292(obj, l);
                                }

                                for (int i5 = 0; i5 < 6; i5++) {
                                    float obj6 = (float)(l - obj.stampArray11[i5]) / 1.0E9F;
                                    float f13 = obj6 / obj.ratioArray111[i5];
                                    if (!(obj.ratioArray111[i5] <= 0.0F) && !(f13 >= 1.0F)) {
                                        int obj8 = i5 * 6;
                                        float f15 = (1.0F - (float)Math.exp(-obj6 * 2.2F)) / 2.2F;
                                        float f16 = 0.65F + 0.35F * Mth.sin(obj6 * 23.0F + i5 * 2.4F + obj.ratio1453);
                                        process291(
                                            this.batch6,
                                            (float)(obj.coordArray17[obj8] + obj.coordArray17[obj8 + 3] * f15 - pos.x),
                                            (float)(obj.coordArray17[obj8 + 1] + obj.coordArray17[obj8 + 4] * f15 - 0.45 * obj6 * obj6 - pos.y),
                                            (float)(obj.coordArray17[obj8 + 2] + obj.coordArray17[obj8 + 5] * f15 - pos.z),
                                            vector3f,
                                            vector3f2,
                                            obj.ratio1451 * (0.95F - 0.45F * f13),
                                            RenderColors.withOpacity(
                                                f12 * (1.0F - f13) * (1.0F - f13) * f16, RenderColors.mix(i, 16777215, 0.35F * (1.0F - f13))
                                            )
                                        );
                                    }
                                }
                            }

                            if (flag) {
                                double obj5 = this.compute213(obj, minecraft);
                                if (!Double.isNaN(obj5)) {
                                    float obj7 = (float)Math.max(0.0, obj.coord285 - obj5);
                                    float f14 = f5 * 0.8F / (1.0F + 0.7F * obj7 * obj7);
                                    if (f14 >= 0.01F) {
                                        process290(this.batch6, f6, (float)(obj5 + 0.02 - pos.y), f8, 0.5F + 0.45F * obj7, RenderColors.withOpacity(f14, i));
                                    }
                                }
                            }

                            process291(
                                this.batch7,
                                f6,
                                f7,
                                f8,
                                vector3f,
                                vector3f2,
                                obj.ratio1451 * 6.5F * (0.8F + 0.2F * f4),
                                RenderColors.withOpacity(f12 * (0.45F + 0.55F * f4), i)
                            );
                        }
                    }
                }
            }
        }
    }

    private static void fly(FirefliesModule.Fly fly2, Minecraft mc, Vec3 vec, double d, float f, float f2, float f3, long l) {
        double obj = fly2.coord278 - fly2.coord272;
        double d2 = fly2.coord279 - fly2.coord273;
        double d3 = fly2.coord280 - fly2.coord274;
        double d4 = Math.sqrt(obj * obj + d2 * d2 + d3 * d3);
        if (!(d4 < 0.6) && !(f >= fly2.ratio1455)) {
            double obj2 = Math.sin(f * 2.3 + fly2.ratio1453) * 0.45;
            double d5 = obj / d4 - d3 / d4 * obj2;
            double d6 = d3 / d4 + obj / d4 * obj2;
            double d7 = d2 / d4 + Math.cos(f * 1.7 + fly2.ratio1453) * 0.25;
            double d8 = f3 * (0.4 + 0.6 * (0.5 + 0.5 * Math.sin(f * 0.8 + fly2.ratio1453 * 1.7)));
            double d9 = Math.min(1.0, f2 * 1.6);
            fly2.coord275 = fly2.coord275 + (d5 * d8 - fly2.coord275) * d9;
            fly2.coord276 = fly2.coord276 + (d7 * d8 * 0.6 - fly2.coord276) * d9;
            fly2.coord277 = fly2.coord277 + (d6 * d8 - fly2.coord277) * d9;
        } else {
            update191(fly2, mc, vec, d, f);
        }

        double obj6 = fly2.coord272 + fly2.coord275 * f2;
        double d22 = fly2.coord273 + fly2.coord276 * f2;
        double d23 = fly2.coord274 + fly2.coord277 * f2;
        BlockPos pos = BlockPos.containing(obj6, d22, d23);
        if (!mc.level.getBlockState(pos).getCollisionShape(mc.level, pos).isEmpty()) {
            fly2.coord275 *= -0.5;
            fly2.coord276 *= -0.5;
            fly2.coord277 *= -0.5;
            update191(fly2, mc, vec, d, f);
        } else {
            fly2.coord272 = obj6;
            fly2.coord273 = d22;
            fly2.coord274 = d23;
        }

        double obj3 = Math.sqrt(fly2.coord275 * fly2.coord275 + fly2.coord276 * fly2.coord276 + fly2.coord277 * fly2.coord277);
        if (obj3 > 0.05) {
            double obj4 = Math.min(1.0F, f2 * 3.0F);
            fly2.coord281 = fly2.coord281 + (fly2.coord275 / obj3 - fly2.coord281) * obj4;
            fly2.coord282 = fly2.coord282 + (fly2.coord276 / obj3 - fly2.coord282) * obj4;
            fly2.coord283 = fly2.coord283 + (fly2.coord277 / obj3 - fly2.coord283) * obj4;
        }

        double obj7 = Math.sqrt(fly2.coord281 * fly2.coord281 + fly2.coord282 * fly2.coord282 + fly2.coord283 * fly2.coord283);
        if (obj7 < 0.001) {
            fly2.coord281 = 1.0;
            fly2.coord282 = fly2.coord283 = 0.0;
            obj7 = 1.0;
        }

        double obj5 = fly2.coord281 / obj7;
        double d10 = fly2.coord282 / obj7;
        double d11 = fly2.coord283 / obj7;
        double d12 = -d11;
        double d13 = obj5;
        double d14 = Math.sqrt(d12 * d12 + obj5 * obj5);
        if (d14 < 0.001) {
            d12 = 1.0;
            d13 = 0.0;
            d14 = 1.0;
        }

        d12 /= d14;
        d13 /= d14;
        double d15 = -d13 * d10;
        double d16 = d13 * obj5 - d12 * d11;
        double d17 = d12 * d10;
        double d18 = f * fly2.ratio1457 + fly2.ratio1453;
        double d19 = fly2.ratio1456 * Math.min(1.0, f / 0.8);
        double d20 = Math.cos(d18) * d19;
        double d21 = Math.sin(d18) * d19;
        fly2.coord284 = fly2.coord272 + d12 * d20 + d15 * d21;
        fly2.coord285 = fly2.coord273 + d16 * d21;
        fly2.coord286 = fly2.coord274 + d13 * d20 + d17 * d21;
        if (fly2.count1123 == 0 || l - fly2.stamp433 >= 24000000L) {
            fly2.count1122 = fly2.count1123 == 0 ? 0 : (fly2.count1122 + 1) % 24;
            fly2.count1123 = Math.min(24, fly2.count1123 + 1);
            fly2.stamp433 = l;
        }

        fly2.coordArray16[fly2.count1122 * 3] = fly2.coord284;
        fly2.coordArray16[fly2.count1122 * 3 + 1] = fly2.coord285;
        fly2.coordArray16[fly2.count1122 * 3 + 2] = fly2.coord286;
        fly2.stampArray10[fly2.count1122] = l;
    }

    private static void process292(FirefliesModule.Fly fly, long l) {
        ThreadLocalRandom obj = ThreadLocalRandom.current();
        int i = fly.count1124;
        int i2 = i * 6;
        fly.count1124 = (i + 1) % 6;
        fly.coordArray17[i2] = fly.coord284;
        fly.coordArray17[i2 + 1] = fly.coord285;
        fly.coordArray17[i2 + 2] = fly.coord286;
        fly.coordArray17[i2 + 3] = fly.coord275 * 0.25 + (obj.nextDouble() - 0.5) * 0.7;
        fly.coordArray17[i2 + 4] = fly.coord276 * 0.25 + obj.nextDouble() * 0.45 - 0.1;
        fly.coordArray17[i2 + 5] = fly.coord277 * 0.25 + (obj.nextDouble() - 0.5) * 0.7;
        fly.stampArray11[i] = l;
        fly.ratioArray111[i] = 0.6F + obj.nextFloat() * 0.5F;
        fly.stamp434 = l + 110000000L + (long)(obj.nextFloat() * 1.6E8F);
    }

    private double compute213(FirefliesModule.Fly fly, Minecraft mc) {
        int obj = Mth.floor(fly.coord284);
        int i = Mth.floor(fly.coord285);
        int i2 = Mth.floor(fly.coord286);
        if (obj == fly.count1125 && i == fly.count1126 && i2 == fly.count1127) {
            return fly.coord287;
        }

        fly.count1125 = obj;
        fly.count1126 = i;
        fly.count1127 = i2;
        fly.coord287 = Double.NaN;

        for (int i3 = i; i3 >= i - 6; i3--) {
            VoxelShape collisionShape = mc.level.getBlockState(this.mutableBlockPos6.set(obj, i3, i2)).getCollisionShape(mc.level, this.mutableBlockPos6);
            if (!collisionShape.isEmpty()) {
                double obj2 = i3 + collisionShape.bounds().maxY;
                if (!(obj2 > i + 1)) {
                    fly.coord287 = obj2;
                    break;
                }
            }
        }

        return fly.coord287;
    }

    private static void update190(FirefliesModule.Fly fly, Minecraft mc, Vec3 vec, double d, long l) {
        ThreadLocalRandom obj = ThreadLocalRandom.current();
        double[] doubles = compute214(mc, vec, d);
        if (doubles == null) {
            fly.enabled451 = false;
        } else {
            fly.coord272 = fly.coord284 = doubles[0];
            fly.coord273 = fly.coord285 = doubles[1];
            fly.coord274 = fly.coord286 = doubles[2];
            fly.coord275 = fly.coord276 = fly.coord277 = 0.0;
            fly.stamp432 = l;
            fly.ratio1450 = 4.5F + obj.nextFloat() * 4.0F;
            fly.ratio1451 = 0.06F + obj.nextFloat() * 0.05F;
            fly.ratio1452 = obj.nextFloat();
            fly.ratio1453 = obj.nextFloat() * (float) (Math.PI * 2);
            fly.ratio1454 = 2.0F + obj.nextFloat() * 2.5F;
            fly.ratio1456 = 0.1F + obj.nextFloat() * 0.16F;
            fly.ratio1457 = (3.0F + obj.nextFloat() * 2.5F) * (obj.nextBoolean() ? 1 : -1);
            fly.count1123 = 0;
            Arrays.fill(fly.ratioArray111, 0.0F);
            fly.stamp434 = 0L;
            fly.count1126 = Integer.MIN_VALUE;
            fly.enabled451 = true;
            update191(fly, mc, vec, d, 0.0F);
        }
    }

    private static void update191(FirefliesModule.Fly fly, Minecraft mc, Vec3 vec, double d, float f) {
        double[] obj = compute214(mc, vec, d);
        if (obj != null) {
            fly.coord278 = obj[0];
            fly.coord279 = obj[1];
            fly.coord280 = obj[2];
        }

        fly.ratio1455 = f + 1.5F + ThreadLocalRandom.current().nextFloat() * 2.0F;
    }

    private static double[] compute214(Minecraft mc, Vec3 vec, double d) {
        ThreadLocalRandom obj = ThreadLocalRandom.current();

        for (int i = 0; i < 6; i++) {
            double obj2 = obj.nextDouble() * Math.PI * 2.0;
            double d2 = 1.5 + obj.nextDouble() * (d - 1.5);
            double d3 = vec.x + Math.cos(obj2) * d2;
            double d4 = vec.z + Math.sin(obj2) * d2;
            double d5 = SurfaceHeightResolver.at(mc.level, d3, d4, vec.y) + 0.3 + obj.nextDouble() * 2.9000000000000004;
            BlockPos pos = BlockPos.containing(d3, d5, d4);
            if (mc.level.getBlockState(pos).getCollisionShape(mc.level, pos).isEmpty()) {
                return new double[]{d3, d5, d4};
            }
        }

        return null;
    }

    private static double compute215(double d, double d2, double d3) {
        return d * d + d2 * d2 + d3 * d3;
    }

    private static void process291(FirefliesModule.Batch batch, float f, float f2, float f3, Vector3f vector3f, Vector3f vector3f2, float f4, int i) {
        if (i >>> 24 != 0 && batch.count1121 + 4 <= batch.countArray59.length) {
            int obj = batch.count1121;

            for (int i2 = 0; i2 < 4; i2++) {
                int obj2 = i2 != 1 && i2 != 2 ? -1 : 1;
                int i3 = i2 >= 2 ? 1 : -1;
                batch.ratioArray109[obj * 3] = f + (vector3f.x * obj2 + vector3f2.x * i3) * f4;
                batch.ratioArray109[obj * 3 + 1] = f2 + (vector3f.y * obj2 + vector3f2.y * i3) * f4;
                batch.ratioArray109[obj * 3 + 2] = f3 + (vector3f.z * obj2 + vector3f2.z * i3) * f4;
                batch.ratioArray110[obj * 2] = obj2 > 0 ? 1.0F : 0.0F;
                batch.ratioArray110[obj * 2 + 1] = i3 > 0 ? 0.0F : 1.0F;
                batch.countArray59[obj++] = i;
            }

            batch.count1121 = obj;
        }
    }

    private static void process290(FirefliesModule.Batch batch, float f, float f2, float f3, float f4, int i) {
        if (i >>> 24 != 0 && batch.count1121 + 4 <= batch.countArray59.length) {
            int obj = batch.count1121;

            for (int i2 = 0; i2 < 4; i2++) {
                int obj2 = i2 != 1 && i2 != 2 ? -1 : 1;
                int i3 = i2 >= 2 ? 1 : -1;
                batch.ratioArray109[obj * 3] = f + obj2 * f4;
                batch.ratioArray109[obj * 3 + 1] = f2;
                batch.ratioArray109[obj * 3 + 2] = f3 + i3 * f4;
                batch.ratioArray110[obj * 2] = obj2 > 0 ? 1.0F : 0.0F;
                batch.ratioArray110[obj * 2 + 1] = i3 > 0 ? 1.0F : 0.0F;
                batch.countArray59[obj++] = i;
            }

            batch.count1121 = obj;
        }
    }

    public static final class Batch {
        public float[] ratioArray109 = new float[0];
        public float[] ratioArray110 = new float[0];
        public int[] countArray59 = new int[0];
        public int count1121;

        public void reset(int i) {
            this.count1121 = 0;
            if (this.countArray59.length < i * 4) {
                this.ratioArray109 = new float[i * 12];
                this.ratioArray110 = new float[i * 8];
                this.countArray59 = new int[i * 4];
            }
        }
    }

    public static final class Fly {
        public double coord272;
        public double coord273;
        public double coord274;
        public double coord275;
        public double coord276;
        public double coord277;
        public double coord278;
        public double coord279;
        public double coord280;
        public double coord281 = 1.0;
        public double coord282;
        public double coord283;
        public double coord284;
        public double coord285;
        public double coord286;
        public long stamp432;
        public float ratio1450;
        public float ratio1451;
        public float ratio1452;
        public float ratio1453;
        public float ratio1454;
        public float ratio1455;
        public float ratio1456;
        public float ratio1457;
        public boolean enabled451;
        public final double[] coordArray16 = new double[72];
        public final long[] stampArray10 = new long[24];
        public int count1122;
        public int count1123;
        public long stamp433;
        public final double[] coordArray17 = new double[36];
        public final long[] stampArray11 = new long[6];
        public final float[] ratioArray111 = new float[6];
        public int count1124;
        public long stamp434;
        public double coord287 = Double.NaN;
        public int count1125;
        public int count1126 = Integer.MIN_VALUE;
        public int count1127;
    }
}
