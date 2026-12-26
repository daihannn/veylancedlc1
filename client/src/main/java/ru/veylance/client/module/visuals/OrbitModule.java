package ru.veylance.client.module.visuals;
import ru.veylance.client.module.ClientModule;
import ru.veylance.client.module.ModuleCategory;
import ru.veylance.client.util.ModuleSuspension;
import ru.veylance.client.util.ParticleMeshSubmitter;
import ru.veylance.client.util.RenderColors;
import ru.veylance.client.module.SliderSetting;
import ru.veylance.client.util.TrailMeshBuilder;

import java.util.Arrays;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public final class OrbitModule extends ClientModule {
    private static final int count1159 = 48;
    private static final int count1160 = 6;
    private static final float ratio1537 = 0.7F;
    private static final long stamp460 = 16000000L;
    private final SliderSetting sliderSetting61 = (SliderSetting)this.addSetting(new SliderSetting("count", "Count", 1, 6, 1, 3, ""));
    private final SliderSetting sliderSetting62 = (SliderSetting)this.addSetting(new SliderSetting("speed", "Speed", 2, 30, 1, 10, "", 10));
    private float ratio1538;
    private float ratio1539;
    private float ratio1540;
    private long stamp461;
    private final float[] ratioArray142 = new float[144];
    private final float[] ratioArray143 = new float[48];
    private final float[] ratioArray144 = new float[48];
    private final int[] countArray71 = new int[48];
    private final int[] countArray72 = new int[48];
    private final double[] coordArray18 = new double[18];
    private final double[] coordArray19 = new double[864];
    private final long[][] stampArray12 = new long[6][48];
    private final long[] stampArray13 = new long[6];
    private final int[] countArray73 = new int[6];
    private final int[] countArray74 = new int[6];
    private final boolean[] enabledArray10 = new boolean[6];

    public OrbitModule() {
        super("orbit", "Orbit", ModuleCategory.VISUALS, "hud-eye", 0.0F, false);
        this.addColorSettings(210, 260);
    }

    public void process316(LevelRenderContext levelRenderContext) {
        if (!ModuleSuspension.isSuspended()) {
            Minecraft minecraft = Minecraft.getInstance();
            long l = System.nanoTime();
            float f = this.stamp461 == 0L ? 0.016666668F : Math.min(0.05F, (float)(l - this.stamp461) / 1.0E9F);
            this.stamp461 = l;
            this.ratio1540 = this.ratio1540 + ((this.isActive() ? 1 : 0) - this.ratio1540) * (1.0F - (float)Math.exp(-f * 4.0F));
            LocalPlayer player = minecraft.player;
            if (player != null && !(this.ratio1540 < 0.004F)) {
                this.ratio1539 = this.ratio1539 + ((player.isSprinting() ? 1 : 0) - this.ratio1539) * (1.0F - (float)Math.exp(-f * 3.0F));
                this.ratio1538 = this.ratio1538 + f * this.sliderSetting62.getValue().intValue() / 10.0F * 2.6F * (1.0F + this.ratio1539);
                float gameTimeDeltaPartialTick = minecraft.getDeltaTracker().getGameTimeDeltaPartialTick(true);
                Vec3 pos = levelRenderContext.levelState().cameraRenderState.pos;
                double d = Mth.lerp(gameTimeDeltaPartialTick, player.xOld, player.getX());
                double d2 = Mth.lerp(gameTimeDeltaPartialTick, player.yOld, player.getY()) + player.getBbHeight() * 0.55F;
                double d3 = Mth.lerp(gameTimeDeltaPartialTick, player.zOld, player.getZ());
                Quaternionf orientation = levelRenderContext.levelState().cameraRenderState.orientation;
                Vector3f vector3f = new Vector3f(1.0F, 0.0F, 0.0F).rotate(orientation);
                Vector3f vector3f2 = new Vector3f(0.0F, 1.0F, 0.0F).rotate(orientation);
                int i = this.getColors()[0];
                int i2 = this.sliderSetting61.getValue();
                int i3 = i2 * 98;
                float[] floats = new float[i3 * 12];
                float[] floats2 = new float[i3 * 8];
                int[] ints = new int[i3 * 4];
                int i4 = 0;
                int i5 = i2 * 48 * 4;
                int i6 = i5;
                int i7 = i5 * 2;
                int i8 = i7;
                float f2 = (float)(l / 1.0E9 % 10000.0);
                float[] floats3 = new float[3];
                float[] floats4 = new float[3];
                float f3 = 1.0F - (float)Math.exp(-f * 7.0F);

                for (int i9 = 0; i9 < i2; i9++) {
                    float obj = 0.55F + 0.5F * (i9 % 3) / 2.0F;
                    float f4 = i9 * (float) (Math.PI * 2) / i2 + f2 * 0.25F;
                    float f5 = 0.85F + 0.12F * (i9 % 2);
                    float f6 = this.ratio1538 * (1.0F + 0.15F * i9) + i9 * 2.1F;
                    process315(floats3, 0, f6, obj, f4, f5, 0.0F, 0.0F, 0.0F);
                    double d4 = d + floats3[0];
                    double d5 = d2 + floats3[1];
                    double d6 = d3 + floats3[2];
                    int i10 = i9 * 3;
                    if (this.enabledArray10[i9]
                        && !(Math.abs(this.coordArray18[i10] - d4) + Math.abs(this.coordArray18[i10 + 1] - d5) + Math.abs(this.coordArray18[i10 + 2] - d6) > 16.0)) {
                        this.coordArray18[i10] = this.coordArray18[i10] + (d4 - this.coordArray18[i10]) * f3;
                        this.coordArray18[i10 + 1] = this.coordArray18[i10 + 1] + (d5 - this.coordArray18[i10 + 1]) * f3;
                        this.coordArray18[i10 + 2] = this.coordArray18[i10 + 2] + (d6 - this.coordArray18[i10 + 2]) * f3;
                    } else {
                        this.coordArray18[i10] = d4;
                        this.coordArray18[i10 + 1] = d5;
                        this.coordArray18[i10 + 2] = d6;
                        this.enabledArray10[i9] = true;
                        this.countArray74[i9] = 0;
                    }

                    this.record(i9, l);
                    int i11 = 0;

                    for (int i12 = 0; i12 < this.countArray74[i9]; i12++) {
                        int obj2 = Math.floorMod(this.countArray73[i9] - i12, 48);
                        float f7 = (float)(l - this.stampArray12[i9][obj2]) / 1.0E9F / 0.7F;
                        if (f7 >= 1.0F) {
                            break;
                        }

                        int obj3 = (i9 * 48 + obj2) * 3;
                        this.ratioArray142[i11 * 3] = (float)(this.coordArray19[obj3] - pos.x);
                        this.ratioArray142[i11 * 3 + 1] = (float)(this.coordArray19[obj3 + 1] - pos.y);
                        this.ratioArray142[i11 * 3 + 2] = (float)(this.coordArray19[obj3 + 2] - pos.z);
                        float f8 = 1.0F - f7;
                        float f9 = f8 * f8 * (3.0F - 2.0F * f8);
                        this.ratioArray143[i11] = 0.022F * (0.3F + 0.7F * f9);
                        this.countArray71[i11] = RenderColors.withOpacity(this.ratio1540 * f9, RenderColors.mix(i, 16777215, 0.45F * f9));
                        this.ratioArray144[i11] = 0.11F * (0.4F + 0.6F * f9);
                        this.countArray72[i11] = RenderColors.withOpacity(this.ratio1540 * f9 * 0.35F, i);
                        i11++;
                    }

                    i4 = TrailMeshBuilder.appendRibbon(floats, floats2, ints, i4, this.ratioArray142, i11, this.ratioArray144, this.countArray72);
                    i6 = TrailMeshBuilder.appendRibbon(floats, floats2, ints, i6, this.ratioArray142, i11, this.ratioArray143, this.countArray71);
                    floats4[0] = (float)(this.coordArray18[i10] - pos.x);
                    floats4[1] = (float)(this.coordArray18[i10 + 1] - pos.y);
                    floats4[2] = (float)(this.coordArray18[i10 + 2] - pos.z);
                    i8 = computeIndex153(floats, floats2, ints, i8, floats4, vector3f, vector3f2, 0.28F, RenderColors.withOpacity(this.ratio1540 * 0.5F, i));
                    i8 = computeIndex153(
                        floats, floats2, ints, i8, floats4, vector3f, vector3f2, 0.09F, RenderColors.withOpacity(this.ratio1540, RenderColors.mix(i, 16777215, 0.6F))
                    );
                }

                int obj4 = i6 - i5;
                int i13 = i8 - i7;
                System.arraycopy(floats, i5 * 3, floats, i4 * 3, obj4 * 3);
                System.arraycopy(floats2, i5 * 2, floats2, i4 * 2, obj4 * 2);
                System.arraycopy(ints, i5, ints, i4, obj4);
                int i14 = i4 + obj4;
                System.arraycopy(floats, i7 * 3, floats, i14 * 3, i13 * 3);
                System.arraycopy(floats2, i7 * 2, floats2, i14 * 2, i13 * 2);
                System.arraycopy(ints, i7, ints, i14, i13);
                ParticleMeshSubmitter.submitSharedBuffer(levelRenderContext.submitNodeCollector(), levelRenderContext.poseStack(), floats, floats2, ints, i4, i14, i14 + i13);
            } else {
                Arrays.fill(this.enabledArray10, false);
            }
        }
    }

    private void record(int i, long l) {
        if (this.countArray74[i] == 0 || l - this.stampArray13[i] >= 16000000L) {
            this.countArray73[i] = this.countArray74[i] == 0 ? 0 : (this.countArray73[i] + 1) % 48;
            this.countArray74[i] = Math.min(48, this.countArray74[i] + 1);
            this.stampArray13[i] = l;
        }

        int obj = (i * 48 + this.countArray73[i]) * 3;
        this.coordArray19[obj] = this.coordArray18[i * 3];
        this.coordArray19[obj + 1] = this.coordArray18[i * 3 + 1];
        this.coordArray19[obj + 2] = this.coordArray18[i * 3 + 2];
        this.stampArray12[i][this.countArray73[i]] = l;
    }

    private static void process315(float[] floats, int i, float f, float f2, float f3, float f4, float f5, float f6, float f7) {
        float obj = Mth.cos(f) * f4;
        float f8 = Mth.sin(f) * f4;
        float f9 = f8 * Mth.sin(f2);
        f8 *= Mth.cos(f2);
        float f10 = obj * Mth.cos(f3) - f8 * Mth.sin(f3);
        float f11 = obj * Mth.sin(f3) + f8 * Mth.cos(f3);
        floats[i * 3] = f5 + f10;
        floats[i * 3 + 1] = f6 + f9;
        floats[i * 3 + 2] = f7 + f11;
    }

    private static int computeIndex153(float[] floats, float[] floats2, int[] ints, int i, float[] floats3, Vector3f vector3f, Vector3f vector3f2, float f, int i2) {
        for (int i3 = 0; i3 < 4; i3++) {
            int obj = i3 != 1 && i3 != 2 ? -1 : 1;
            int i4 = i3 >= 2 ? 1 : -1;
            floats[i * 3] = floats3[0] + (vector3f.x * obj + vector3f2.x * i4) * f;
            floats[i * 3 + 1] = floats3[1] + (vector3f.y * obj + vector3f2.y * i4) * f;
            floats[i * 3 + 2] = floats3[2] + (vector3f.z * obj + vector3f2.z * i4) * f;
            floats2[i * 2] = obj > 0 ? 1.0F : 0.0F;
            floats2[i * 2 + 1] = i4 > 0 ? 0.0F : 1.0F;
            ints[i++] = i2;
        }

        return i;
    }
}
