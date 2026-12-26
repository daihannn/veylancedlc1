package ru.veylance.client.module.visuals;
import ru.veylance.client.module.BooleanSetting;
import ru.veylance.client.module.ClientModule;
import ru.veylance.client.util.ClientRenderTypes;
import ru.veylance.client.module.ModuleCategory;
import ru.veylance.client.util.ModuleSuspension;
import ru.veylance.client.util.RenderColors;
import ru.veylance.client.module.SliderSetting;
import ru.veylance.client.util.SurfaceHeightResolver;
import ru.veylance.client.util.TrailMeshBuilder;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public final class NightGardenModule extends ClientModule {
    private final SliderSetting sliderSetting57 = (SliderSetting)this.addSetting(new SliderSetting("count", "Count", 5, 50, 1, 16, ""));
    private final SliderSetting sliderSetting58 = (SliderSetting)this.addSetting(new SliderSetting("radius", "Radius", 3, 16, 1, 8, "blocks"));
    private final SliderSetting sliderSetting59 = (SliderSetting)this.addSetting(new SliderSetting("size", "Size", 50, 200, 5, 100, "%"));
    private final SliderSetting sliderSetting60 = (SliderSetting)this.addSetting(new SliderSetting("brightness", "Brightness", 20, 200, 5, 100, "%"));
    private final SliderSetting flowersSetting = (SliderSetting)this.addSetting(new SliderSetting("flowers", "Flowers", 0, 100, 5, 35, "%"));
    private final BooleanSetting booleanSetting33 = (BooleanSetting)this.addSetting(new BooleanSetting("sparks", "Sparks", true));
    private final BooleanSetting booleanSetting34 = (BooleanSetting)this.addSetting(new BooleanSetting("groundLight", "Ground light", true));
    private static final float ratio1534 = 1.8F;
    private static final float ratio1535 = 1.3F;
    private static final int count1156 = 10;
    private static final int count1157 = 9;
    private static final int count1158 = 9;
    private static final RenderType renderType14;
    private final List entries138 = new ArrayList();
    private final NightGardenModule.Batch batch8 = new NightGardenModule.Batch();
    private final NightGardenModule.Batch batch9 = new NightGardenModule.Batch();
    private final NightGardenModule.Batch batch10 = new NightGardenModule.Batch();
    private final NightGardenModule.Batch batch11 = new NightGardenModule.Batch();
    private final float[] ratioArray136 = new float[27];
    private final float[] ratioArray137 = new float[27];
    private final float[] ratioArray138 = new float[27];
    private final float[] ratioArray139 = new float[63];
    private final float[] ratioArray140 = new float[21];
    private final float[] ratioArray141 = new float[21];
    private final int[] countArray69 = new int[21];
    private final int[] countArray70 = new int[21];
    private float ratio1536;
    private long stamp459;
    private Object state548;

    public NightGardenModule() {
        super("nightgarden", "Night Garden", ModuleCategory.VISUALS, "hud-eye", 0.0F, false);
        this.addColorSettings(250, 200);
    }

    public void process314(LevelRenderContext levelRenderContext) {
        if (!ModuleSuspension.isSuspended()) {
            Minecraft minecraft = Minecraft.getInstance();
            long l = System.nanoTime();
            float f = this.stamp459 == 0L ? 0.016666668F : Math.min(0.05F, (float)(l - this.stamp459) / 1.0E9F);
            this.stamp459 = l;
            this.ratio1536 = this.ratio1536 + ((this.isActive() ? 1 : 0) - this.ratio1536) * (1.0F - (float)Math.exp(-f * 3.0F));
            LocalPlayer player = minecraft.player;
            if (minecraft.level != this.state548) {
                this.state548 = minecraft.level;
                this.entries138.clear();
            }

            if (player != null && minecraft.level != null && !(this.ratio1536 < 0.004F)) {
                double obj = this.sliderSetting58.getValue().intValue();
                int i = this.sliderSetting57.getValue();
                int i2 = 0;
                Iterator it = this.entries138.iterator();

                while (it.hasNext()) {
                    if (((NightGardenModule.Plant)it.next()).ratio1533 < 0.0F) {
                        i2++;
                    }
                }

                for (int i3 = 0; i2 < i && i3 < 6; i3++) {
                    NightGardenModule.Plant obj2 = this.spawn(minecraft, player.position(), obj);
                    if (obj2 != null) {
                        this.entries138.add(obj2);
                        i2++;
                    }
                }

                it = this.entries138.iterator();

                while (it.hasNext()) {
                    NightGardenModule.Plant obj3 = (NightGardenModule.Plant)it.next();
                    obj3.ratio1531 += f;
                    double d = obj3.coord305 - player.getX();
                    double d2 = obj3.coord307 - player.getZ();
                    boolean flag = d * d + d2 * d2 > (obj + 3.0) * (obj + 3.0);
                    if (obj3.ratio1533 < 0.0F && (obj3.ratio1531 > obj3.ratio1532 || flag || i2 > i)) {
                        obj3.ratio1533 = 0.0F;
                        i2--;
                    }

                    if (obj3.ratio1533 >= 0.0F) {
                        obj3.ratio1533 += f * (flag ? 1.6F : 1.0F);
                        if (obj3.ratio1533 > 1.3F) {
                            it.remove();
                        }
                    }
                }

                Vec3 pos = levelRenderContext.levelState().cameraRenderState.pos;
                Quaternionf orientation = levelRenderContext.levelState().cameraRenderState.orientation;
                Vector3f vector3f2 = new Vector3f(1.0F, 0.0F, 0.0F).rotate(orientation);
                Vector3f vector3f = new Vector3f(0.0F, 1.0F, 0.0F).rotate(orientation);
                int[] colors = this.getColors();
                float f2 = this.sliderSetting60.getValue().intValue() / 100.0F * this.ratio1536;
                float f4 = this.sliderSetting59.getValue().intValue() / 100.0F;
                float f3 = (float)(l % 3600000000000L) / 1.0E9F;
                this.batch8.count1153 = this.batch9.count1153 = this.batch10.count1153 = this.batch11.count1153 = 0;
                Iterator it2 = this.entries138.iterator();

                while (it2.hasNext()) {
                    this.draw((NightGardenModule.Plant)it2.next(), pos, vector3f2, vector3f, colors, f2, f4, f3);
                }

                SubmitNodeCollector obj4 = levelRenderContext.submitNodeCollector();
                PoseStack poseStack2 = levelRenderContext.poseStack();
                ClientRenderTypes.submitQuads(obj4, poseStack2, ClientRenderTypes.softLine(), this.batch9.ratioArray132, this.batch9.ratioArray133, this.batch9.countArray68, 0, this.batch9.count1153);
                ClientRenderTypes.submitQuads(obj4, poseStack2, ClientRenderTypes.softDot(), this.batch10.ratioArray132, this.batch10.ratioArray133, this.batch10.countArray68, 0, this.batch10.count1153);
                ClientRenderTypes.submitQuads(obj4, poseStack2, renderType14, this.batch11.ratioArray132, this.batch11.ratioArray133, this.batch11.countArray68, 0, this.batch11.count1153);
                ClientRenderTypes.submitQuads(obj4, poseStack2, ClientRenderTypes.line(), this.batch8.ratioArray132, this.batch8.ratioArray133, this.batch8.countArray68, 0, this.batch8.count1153);
            } else if (this.ratio1536 < 0.004F) {
                this.entries138.clear();
            }
        }
    }

    private NightGardenModule.Plant spawn(Minecraft mc, Vec3 vec, double d) {
        ThreadLocalRandom obj = ThreadLocalRandom.current();
        double d2 = obj.nextDouble(Math.PI * 2);
        double d3 = 1.2 + Math.sqrt(obj.nextDouble()) * (d - 1.2);
        double d4 = vec.x + Math.cos(d2) * d3;
        double d5 = vec.z + Math.sin(d2) * d3;
        double d6 = SurfaceHeightResolver.at(mc.level, d4, d5, vec.y + 1.0);
        if (Math.abs(d6 - vec.y) > 5.0) {
            return null;
        }

        BlockPos obj2 = BlockPos.containing(d4, d6, d5);
        if (mc.level.getFluidState(obj2).isEmpty() && mc.level.getFluidState(obj2.below()).isEmpty()) {
            for (NightGardenModule.Plant plant2 : (Iterable<NightGardenModule.Plant>)(Object)(this.entries138)) {
                if (Math.abs(plant2.coord305 - d4) < 0.6 && Math.abs(plant2.coord307 - d5) < 0.6) {
                    return null;
                }
            }

            NightGardenModule.Plant plant = new NightGardenModule.Plant();
            plant.coord305 = d4;
            plant.coord306 = d6 + 0.01;
            plant.coord307 = d5;
            boolean flag = obj.nextFloat() * 100.0F < this.flowersSetting.getValue().intValue();
            plant.count1154 = flag ? (obj.nextFloat() < 0.4F ? 3 : 2) : (obj.nextFloat() < 0.5F ? 1 : 0);

            plant.ratio1527 = switch (plant.count1154) {
                case 0 -> 0.25F + obj.nextFloat() * 0.25F;
                case 3 -> 1.1F + obj.nextFloat() * 0.5F;
                default -> 0.55F + obj.nextFloat() * 0.6F;
            };
            float f = 0.08F + obj.nextFloat() * 0.22F;
            float f2 = obj.nextFloat() * (float) Math.PI * 2.0F;
            plant.ratio1528 = (float)Math.cos(f2) * f;
            plant.ratio1529 = (float)Math.sin(f2) * f;
            plant.ratio1530 = obj.nextFloat() * 100.0F;
            plant.ratio1532 = 14.0F + obj.nextFloat() * 18.0F;

            plant.count1155 = switch (plant.count1154) {
                case 0 -> 2;
                case 3 -> 3 + obj.nextInt(2);
                default -> obj.nextInt(3);
            };

            for (int i = 0; i < plant.count1155; i++) {
                plant.ratioArray134[i] = plant.count1154 == 0 ? 0.85F + obj.nextFloat() * 0.15F : 0.2F + obj.nextFloat() * 0.55F;
                plant.ratioArray135[i] = (i % 2 == 0 ? 1 : -1) * (0.6F + obj.nextFloat() * 0.4F);
            }

            return plant;
        } else {
            return null;
        }
    }

    private static float compute229(float f) {
        f = Math.max(0.0F, Math.min(1.0F, f));
        return 1.0F - (1.0F - f) * (1.0F - f) * (1.0F - f);
    }

    private void draw(NightGardenModule.Plant plant, Vec3 vec, Vector3f vector3f, Vector3f vector3f2, int[] ints, float f, float f2, float f3) {
        float obj = compute229(plant.ratio1531 / 1.8F);
        float f4 = plant.ratio1533 < 0.0F ? 1.0F : 1.0F - compute229(plant.ratio1533 / 1.3F);
        float f5 = obj * (plant.ratio1533 < 0.0F ? 1.0F : 1.0F - compute229(plant.ratio1533 / 1.3F) * 0.85F);
        float f6 = f * f4;
        if (!(f6 < 0.01F) && !(f5 < 0.01F)) {
            float obj2 = plant.ratio1527 * f2;
            float f7 = (float)(plant.coord305 - vec.x);
            float f8 = (float)(plant.coord306 - vec.y);
            float f9 = (float)(plant.coord307 - vec.z);
            float f10 = (float)Math.sin(f3 * 0.9F + plant.ratio1530) * 0.05F * f2;
            float f11 = (float)Math.cos(f3 * 0.7F + plant.ratio1530 * 1.3F) * 0.04F * f2;
            float f12 = plant.ratio1528 * obj2 + f10;
            float f13 = plant.ratio1529 * obj2 + f11;
            int i = RenderColors.mix(16777215, ints[0], 0.18F);
            int i2 = RenderColors.mix(ints[0], ints[1], 0.3F);
            if (this.booleanSetting34.getValue()) {
                this.process312(f7, f8 + 0.02F, f9, 0.55F * f2 + 0.25F * obj2, RenderColors.withOpacity(0.32F * f6 * obj, i2));
            }

            int obj3 = 0;

            for (int i3 = 0; i3 <= 10; i3++) {
                float obj4 = i3 / 10.0F * f5;
                float f14 = obj4 * obj4;
                this.ratioArray139[obj3 * 3] = f7 + f12 * f14;
                this.ratioArray139[obj3 * 3 + 1] = f8 + obj2 * obj4;
                this.ratioArray139[obj3 * 3 + 2] = f9 + f13 * f14;
                float f15 = 1.0F - 0.55F * obj4;
                this.ratioArray140[obj3] = 0.011F * f2 * f15;
                this.ratioArray141[obj3] = 0.045F * f2 * f15;
                this.countArray69[obj3] = RenderColors.withOpacity(f6 * (0.55F + 0.45F * obj4), i);
                this.countArray70[obj3] = RenderColors.withOpacity(f6 * 0.42F, i2);
                obj3++;
            }

            float obj6 = this.ratioArray139[(obj3 - 1) * 3];
            float f24 = this.ratioArray139[(obj3 - 1) * 3 + 1];
            float f25 = this.ratioArray139[(obj3 - 1) * 3 + 2];
            if (plant.count1154 == 1 && f5 > 0.85F) {
                float obj7 = compute229((f5 - 0.85F) / 0.15F);
                float f16 = plant.ratio1528;
                float f17 = plant.ratio1529;
                float f18 = (float)Math.sqrt(f16 * f16 + f17 * f17);
                if (f18 < 1.0E-4F) {
                    f16 = 1.0F;
                    f18 = 1.0F;
                }

                float obj9 = f16 / f18;
                float f26 = f17 / f18;
                float f19 = 0.07F * f2;

                for (int i4 = 1; i4 <= 9; i4++) {
                    float obj5 = i4 / 9.0F * 4.2F * obj7;
                    float f20 = f19 * (1.0F - i4 / 9.0F * 0.75F);
                    float f21 = (float)Math.sin(obj5) * f20;
                    float f22 = (1.0F - (float)Math.cos(obj5)) * f20;
                    this.ratioArray139[obj3 * 3] = obj6 + obj9 * f21;
                    this.ratioArray139[obj3 * 3 + 1] = f24 + f19 - (float)Math.cos(obj5) * f20 - (f19 - f20) * 0.2F + f22 * 0.0F;
                    this.ratioArray139[obj3 * 3 + 2] = f25 + f26 * f21;
                    this.ratioArray140[obj3] = 0.007F * f2;
                    this.ratioArray141[obj3] = 0.03F * f2;
                    this.countArray69[obj3] = RenderColors.withOpacity(f6, i);
                    this.countArray70[obj3] = RenderColors.withOpacity(f6 * 0.4F, i2);
                    obj3++;
                }
            }

            this.batch9.need(obj3);
            this.batch9.count1153 = TrailMeshBuilder.appendRibbon(this.batch9.ratioArray132, this.batch9.ratioArray133, this.batch9.countArray68, this.batch9.count1153, this.ratioArray139, obj3, this.ratioArray141, this.countArray70);
            this.batch8.need(obj3);
            this.batch8.count1153 = TrailMeshBuilder.appendRibbon(this.batch8.ratioArray132, this.batch8.ratioArray133, this.batch8.countArray68, this.batch8.count1153, this.ratioArray139, obj3, this.ratioArray140, this.countArray69);

            for (int i5 = 0; i5 < plant.count1155; i5++) {
                float obj10 = plant.ratioArray134[i5];
                float f27 = compute229((f5 - obj10) / 0.25F);
                if (!(f27 <= 0.01F)) {
                    float obj13 = obj10 * obj10;
                    float f30 = f7 + f12 * obj13;
                    float f33 = f8 + obj2 * obj10;
                    float f36 = f9 + f13 * obj13;
                    float f37 = plant.ratioArray135[i5];
                    float f38 = plant.ratio1530 + i5 * 2.1F;
                    float f39 = (float)Math.cos(f38) * f37;
                    float f23 = (float)Math.sin(f38) * f37;
                    this.process313(f30, f33, f36, f39 * 0.85F, 0.5F, f23 * 0.85F, 0.22F * f2 * f27, 0.085F * f2 * f27, 0.35F, i2, f6 * f27);
                }
            }

            if ((plant.count1154 == 2 || plant.count1154 == 3) && f5 > 0.8F) {
                float obj8 = compute229((f5 - 0.8F) / 0.2F);
                byte b = 5;

                for (int i7 = 0; i7 < b; i7++) {
                    float obj14 = plant.ratio1530 + i7 * (float) Math.PI * 2.0F / b;
                    float f31 = (float)Math.cos(obj14);
                    float f34 = (float)Math.sin(obj14);
                    this.process313(
                        obj6,
                        f24,
                        f25,
                        f31 * (0.35F + 0.65F * obj8),
                        1.1F - 0.6F * obj8,
                        f34 * (0.35F + 0.65F * obj8),
                        0.16F * f2 * obj8,
                        0.085F * f2 * obj8,
                        -0.55F,
                        i2,
                        f6 * obj8
                    );
                }

                float obj12 = 0.85F + 0.15F * (float)Math.sin(f3 * 2.3F + plant.ratio1530);
                this.dot(obj6, f24 + 0.01F, f25, vector3f, vector3f2, 0.07F * f2 * obj8, RenderColors.withOpacity(f6 * obj8 * obj12, 16777215));
                this.dot(obj6, f24, f25, vector3f, vector3f2, 0.38F * f2 * obj8, RenderColors.withOpacity(f6 * obj8 * 0.22F * obj12, i2));
            } else if (plant.count1154 == 0 || plant.count1154 == 1) {
                this.dot(obj6, f24, f25, vector3f, vector3f2, 0.05F * f2, RenderColors.withOpacity(f6 * 0.8F, 16777215));
            }

            if (this.booleanSetting33.getValue() && obj > 0.5F) {
                for (int i6 = 0; i6 < 3; i6++) {
                    float obj11 = (f3 * 0.35F + plant.ratio1530 * 0.37F + i6 * 0.333F) % 1.0F;
                    float f28 = f7 + f12 * 0.5F + (float)Math.sin(plant.ratio1530 * 7.0F + i6 * 2.4F + f3 * 0.6F) * 0.25F * f2;
                    float f29 = f9 + f13 * 0.5F + (float)Math.cos(plant.ratio1530 * 5.0F + i6 * 1.7F + f3 * 0.5F) * 0.25F * f2;
                    float f32 = f8 + obj2 * (0.3F + obj11 * 1.1F);
                    float f35 = (float)Math.sin(obj11 * Math.PI) * (0.6F + 0.4F * (float)Math.sin(f3 * 9.0F + i6 + plant.ratio1530));
                    if (!(f35 <= 0.02F)) {
                        this.dot(f28, f32, f29, vector3f, vector3f2, 0.035F * f2, RenderColors.withOpacity(f6 * f35, 16777215));
                        this.dot(f28, f32, f29, vector3f, vector3f2, 0.12F * f2, RenderColors.withOpacity(f6 * f35 * 0.35F, i2));
                    }
                }
            }
        }
    }

    private void process313(float f, float f2, float f3, float f4, float f5, float f6, float f7, float f8, float f9, int i, float f10) {
        if (!(f7 < 0.004F) && !(f10 < 0.01F)) {
            float obj = (float)Math.sqrt(f4 * f4 + f5 * f5 + f6 * f6);
            float f23 = f4 / obj;
            float f24 = f5 / obj;
            float f25 = f6 / obj;
            float f11 = -f25;
            float f12 = f23;
            float f13 = (float)Math.sqrt(f11 * f11 + f23 * f23);
            if (f13 < 1.0E-4F) {
                f11 = 1.0F;
                f12 = 0.0F;
                f13 = 1.0F;
            }

            float obj3 = f11 / f13;
            float f26 = f12 / f13;
            float f14 = f24 * f26;
            float f15 = f25 * obj3 - f23 * f26;
            float f16 = -f24 * obj3;

            for (int i2 = 0; i2 < 9; i2++) {
                float obj2 = i2 / 8.0F;
                float f17 = -obj2 * obj2 * f7 * 0.22F;
                float f18 = (float)Math.sin(Math.PI * Math.pow(obj2, 0.8)) * f8 * (1.0F - obj2 * 0.25F);
                float f19 = f18 * f9;
                float f20 = f + f23 * f7 * obj2 + f14 * f17 * 0.2F;
                float f21 = f2 + f24 * f7 * obj2 + f17;
                float f22 = f3 + f25 * f7 * obj2 + f16 * f17 * 0.2F;
                this.ratioArray136[i2 * 3] = f20;
                this.ratioArray136[i2 * 3 + 1] = f21;
                this.ratioArray136[i2 * 3 + 2] = f22;
                this.ratioArray137[i2 * 3] = f20 + obj3 * f18 + f14 * f19;
                this.ratioArray137[i2 * 3 + 1] = f21 + f15 * f19;
                this.ratioArray137[i2 * 3 + 2] = f22 + f26 * f18 + f16 * f19;
                this.ratioArray138[i2 * 3] = f20 - obj3 * f18 + f14 * f19;
                this.ratioArray138[i2 * 3 + 1] = f21 + f15 * f19;
                this.ratioArray138[i2 * 3 + 2] = f22 - f26 * f18 + f16 * f19;
            }

            int obj4 = RenderColors.withOpacity(Math.min(1.0F, f10), i);
            this.batch11.need(16);

            for (int i3 = 0; i3 < 2; i3++) {
                float[] obj5 = i3 == 0 ? this.ratioArray137 : this.ratioArray138;

                for (int i4 = 0; i4 + 1 < 9; i4++) {
                    float obj6 = i4 / 8.0F;
                    float f27 = (i4 + 1) / 8.0F;
                    this.process311(this.ratioArray136, i4, obj6, 0.0F, obj4);
                    this.process311(this.ratioArray136, i4 + 1, f27, 0.0F, obj4);
                    this.process311(obj5, i4 + 1, f27, 1.0F, obj4);
                    this.process311(obj5, i4, obj6, 1.0F, obj4);
                }
            }
        }
    }

    private void process311(float[] floats, int i, float f, float f2, int i2) {
        int obj = this.batch11.count1153++;
        this.batch11.ratioArray132[obj * 3] = floats[i * 3];
        this.batch11.ratioArray132[obj * 3 + 1] = floats[i * 3 + 1];
        this.batch11.ratioArray132[obj * 3 + 2] = floats[i * 3 + 2];
        this.batch11.ratioArray133[obj * 2] = f;
        this.batch11.ratioArray133[obj * 2 + 1] = f2;
        this.batch11.countArray68[obj] = i2;
    }

    private void dot(float f, float f2, float f3, Vector3f vector3f, Vector3f vector3f2, float f4, int i) {
        this.batch10.need(1);
        float[] floats = new float[]{-1.0F, -1.0F, 1.0F, -1.0F, 1.0F, 1.0F, -1.0F, 1.0F};

        for (int i2 = 0; i2 < 4; i2++) {
            int obj = this.batch10.count1153++;
            this.batch10.ratioArray132[obj * 3] = f + (vector3f.x * floats[i2 * 2] + vector3f2.x * floats[i2 * 2 + 1]) * f4;
            this.batch10.ratioArray132[obj * 3 + 1] = f2 + (vector3f.y * floats[i2 * 2] + vector3f2.y * floats[i2 * 2 + 1]) * f4;
            this.batch10.ratioArray132[obj * 3 + 2] = f3 + (vector3f.z * floats[i2 * 2] + vector3f2.z * floats[i2 * 2 + 1]) * f4;
            this.batch10.ratioArray133[obj * 2] = (floats[i2 * 2] + 1.0F) / 2.0F;
            this.batch10.ratioArray133[obj * 2 + 1] = (floats[i2 * 2 + 1] + 1.0F) / 2.0F;
            this.batch10.countArray68[obj] = i;
        }
    }

    private void process312(float f, float f2, float f3, float f4, int i) {
        this.batch10.need(1);
        float[] floats = new float[]{-1.0F, -1.0F, 1.0F, -1.0F, 1.0F, 1.0F, -1.0F, 1.0F};

        for (int i2 = 0; i2 < 4; i2++) {
            int obj = this.batch10.count1153++;
            this.batch10.ratioArray132[obj * 3] = f + floats[i2 * 2] * f4;
            this.batch10.ratioArray132[obj * 3 + 1] = f2;
            this.batch10.ratioArray132[obj * 3 + 2] = f3 + floats[i2 * 2 + 1] * f4;
            this.batch10.ratioArray133[obj * 2] = (floats[i2 * 2] + 1.0F) / 2.0F;
            this.batch10.ratioArray133[obj * 2 + 1] = (floats[i2 * 2 + 1] + 1.0F) / 2.0F;
            this.batch10.countArray68[obj] = i;
        }
    }

    static {
        RenderType obj = ClientRenderTypes.type("garden_leaf", true, false);
        renderType14 = obj;
    }

    public static final class Batch {
        public float[] ratioArray132 = new float[0];
        public float[] ratioArray133 = new float[0];
        public int[] countArray68 = new int[0];
        public int count1153;

        public void need(int i) {
            int obj = this.count1153 + i * 4;
            if (this.countArray68.length < obj) {
                int obj2 = Math.max(obj, this.countArray68.length * 2);
                this.ratioArray132 = Arrays.copyOf(this.ratioArray132, obj2 * 3);
                this.ratioArray133 = Arrays.copyOf(this.ratioArray133, obj2 * 2);
                this.countArray68 = Arrays.copyOf(this.countArray68, obj2);
            }
        }
    }

    public static final class Plant {
        public double coord305;
        public double coord306;
        public double coord307;
        public int count1154;
        public float ratio1527;
        public float ratio1528;
        public float ratio1529;
        public float ratio1530;
        public float ratio1531;
        public float ratio1532;
        public float ratio1533 = -1.0F;
        public int count1155;
        public float[] ratioArray134 = new float[4];
        public float[] ratioArray135 = new float[4];
    }
}
