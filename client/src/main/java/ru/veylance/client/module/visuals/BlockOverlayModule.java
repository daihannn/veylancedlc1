package ru.veylance.client.module.visuals;
import ru.veylance.client.module.misc.AppleFarmerModule;
import ru.veylance.client.util.BlockPreviewAnimation;
import ru.veylance.client.module.BooleanSetting;
import ru.veylance.client.module.ChoiceSetting;
import ru.veylance.client.module.ClientModule;
import ru.veylance.client.util.ClientRenderTypes;
import ru.veylance.client.module.ModuleCategory;
import ru.veylance.client.module.ModuleRegistry;
import ru.veylance.client.util.ModuleSuspension;
import ru.veylance.client.util.RenderColors;
import ru.veylance.client.gui.ScreenDistortionRenderer;
import ru.veylance.client.module.SliderSetting;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.function.BooleanSupplier;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class BlockOverlayModule extends ClientModule {
    private static final RenderType renderType9;
    private static final RenderType renderType10;
    private static final RenderType renderType11;
    private static final RenderType renderType12;
    private static final int[][] countArray55;
    private static final int[][] countArray56;
    private static final float ratio1395 = 0.12F;
    private final ChoiceSetting choiceSetting11 = (ChoiceSetting)this.addSetting(new ChoiceSetting("mode", "Mode", List.of("Box", "Tube", "Distortion"), "Box"));
    private final BooleanSetting booleanSetting22 = (BooleanSetting)this.addSetting(new BooleanSetting("fill", "Fill", true));
    private final BooleanSetting booleanSetting23 = (BooleanSetting)this.addSetting(new BooleanSetting("throughWalls", "Through walls", false));
    private final SliderSetting sliderSetting16 = (SliderSetting)this.addSetting(new SliderSetting("strength", "Distortion strength", 10, 300, 10, 100, "%"));
    private final SliderSetting blurSetting = (SliderSetting)this.addSetting(new SliderSetting("blur", "Blur", 0, 300, 10, 100, "%"));
    private final BooleanSetting booleanSetting24 = (BooleanSetting)this.addSetting(new BooleanSetting("outline", "Outline", true));
    private final SliderSetting outlinebrightnessSetting = (SliderSetting)this.addSetting(new SliderSetting("outlineBrightness", "Outline brightness", 5, 200, 5, 45, "%"));
    private final BooleanSetting outlinecoatSetting = (BooleanSetting)this.addSetting(new BooleanSetting("outlineCoat", "Outline fill", false));
    private final double[] coordArray13 = new double[6];
    private final double[] coordArray14 = new double[6];
    private final double[] coordArray15 = new double[6];
    private float ratio1396 = 1.0F;
    private final List entries123 = new ArrayList();
    private boolean enabled443;
    private float ratio1397;
    private long stamp415;

    public BlockOverlayModule() {
        super("blockoverlay", "BlockOverlay", ModuleCategory.VISUALS, "hud-eye", 0.0F, false);
        this.addColorSettings(210, 260);
        this.booleanSetting22.setVisibility(makeBooleanSupplier48(this));
        BooleanSupplier booleanSupplier = makeBooleanSupplier49(this);
        this.sliderSetting16.setVisibility(booleanSupplier);
        this.blurSetting.setVisibility(booleanSupplier);
        this.booleanSetting24.setVisibility(booleanSupplier);
        this.outlinebrightnessSetting.setVisibility(makeBooleanSupplier50(this, booleanSupplier));
        this.outlinecoatSetting.setVisibility(makeBooleanSupplier51(this, booleanSupplier));
    }

    public boolean isValid24() {
        return this.isEnabled();
    }

    public void reset33(LevelRenderContext levelRenderContext) {
        if (!ModuleSuspension.isSuspended()) {
            Minecraft minecraft = Minecraft.getInstance();
            long l = System.nanoTime();
            float f = this.stamp415 == 0L ? 0.016666668F : Math.min(0.05F, (float)(l - this.stamp415) / 1.0E9F);
            this.stamp415 = l;
            AABB box2 = null;
            AABB box3 = BlockPreviewAnimation.overlayBounds(this);
            AppleFarmerModule appleFarmerModule = (AppleFarmerModule)ModuleRegistry.INSTANCE.getByClass(AppleFarmerModule.class);
            AABB box4 = box3 == null && this.isEnabled() && minecraft.level != null && appleFarmerModule != null ? appleFarmerModule.resolveAABB2(minecraft.level) : null;
            if (box3 != null) {
                box2 = box3;
            } else if (box4 != null) {
                box2 = box4;
            } else if (this.isEnabled() && minecraft.level != null && minecraft.hitResult instanceof BlockHitResult blockHitResult && blockHitResult.getType() == Type.BLOCK) {
                VoxelShape shape = minecraft.level.getBlockState(blockHitResult.getBlockPos()).getShape(minecraft.level, blockHitResult.getBlockPos());
                if (!shape.isEmpty()) {
                    box2 = shape.bounds().move(blockHitResult.getBlockPos());
                }
            }

            this.ratio1397 = this.ratio1397 + ((box2 != null ? 1 : 0) - this.ratio1397) * (1.0F - (float)Math.exp(-f * 9.0F));
            if (box2 != null) {
                double[] obj = new double[]{box2.minX, box2.minY, box2.minZ, box2.maxX, box2.maxY, box2.maxZ};
                if (!this.enabled443 || this.ratio1397 < 0.05F || box3 != null) {
                    System.arraycopy(obj, 0, this.coordArray13, 0, 6);
                    System.arraycopy(obj, 0, this.coordArray15, 0, 6);
                    this.ratio1396 = 1.0F;
                    this.enabled443 = true;
                } else if (!Arrays.equals(obj, this.coordArray15)) {
                    System.arraycopy(this.coordArray13, 0, this.coordArray14, 0, 6);
                    System.arraycopy(obj, 0, this.coordArray15, 0, 6);
                    this.ratio1396 = 0.0F;
                }
            }

            if (this.ratio1396 < 1.0F) {
                this.ratio1396 = Math.min(1.0F, this.ratio1396 + f / 0.12F);
                double d = 1.0 - Math.pow(1.0F - this.ratio1396, 3.0);

                for (int i = 0; i < 6; i++) {
                    this.coordArray13[i] = this.coordArray14[i] + (this.coordArray15[i] - this.coordArray14[i]) * d;
                }
            }

            if ("Distortion".equals(this.choiceSetting11.getValue())) {
                this.warp(box2, f, box3 != null);
            } else {
                this.entries123.clear();
            }

            if (this.enabled443 && !(this.ratio1397 < 0.004F)) {
                Vec3 pos = levelRenderContext.levelState().cameraRenderState.pos;
                int i2 = RenderColors.withOpacity(this.ratio1397, this.getColors()[0]);
                String str = this.choiceSetting11.getValue();
                switch (str) {
                    case "Tube":
                        this.process283(levelRenderContext, pos, this.ratio1397);
                        break;
                    case "Distortion":
                        if (this.booleanSetting24.getValue()) {
                            this.box(
                                levelRenderContext,
                                pos,
                                RenderColors.withOpacity(Math.min(1.0F, this.ratio1397 * this.outlinebrightnessSetting.getValue().intValue() / 100.0F), this.getColors()[0]),
                                this.outlinecoatSetting.getValue()
                            );
                        }
                        break;
                    default:
                        this.box(levelRenderContext, pos, i2, this.booleanSetting22.getValue());
                }
            }
        }
    }

    private void warp(AABB box2, float f, boolean flag) {
        BlockOverlayModule.Warp obj = null;

        for (BlockOverlayModule.Warp warp2 : (Iterable<BlockOverlayModule.Warp>)(Object)(this.entries123)) {
            if (box2 != null && warp2.aABB2.equals(box2)) {
                obj = warp2;
            }
        }

        if (obj == null && box2 != null && flag && !this.entries123.isEmpty()) {
            obj = (BlockOverlayModule.Warp)this.entries123.getLast();
            obj.aABB2 = box2;
        }

        if (obj == null && box2 != null) {
            obj = new BlockOverlayModule.Warp(box2);
            this.entries123.add(obj);
        }

        float obj3 = 1.0F - (float)Math.exp(-f * 12.0F);
        float f2 = 1.0F - (float)Math.exp(-f * 7.0F);
        Iterator it = this.entries123.iterator();

        while (it.hasNext()) {
            BlockOverlayModule.Warp obj2 = (BlockOverlayModule.Warp)it.next();
            obj2.ratio1394 = obj2.ratio1394 + ((obj2 == obj ? 1 : 0) - obj2.ratio1394) * (obj2 == obj ? obj3 : f2);
            if (obj2 != obj && obj2.ratio1394 < 0.01F) {
                it.remove();
            } else {
                ScreenDistortionRenderer.box(
                    obj2.aABB2, obj2.ratio1394 * this.sliderSetting16.getValue().intValue() / 100.0F, obj2.ratio1394 * this.blurSetting.getValue().intValue() / 100.0F, this.booleanSetting23.getValue()
                );
            }
        }
    }

    private float[] compute199(Vec3 vec, double d) {
        float obj = Math.max(0.0F, Math.min(1.0F, this.ratio1397)) - 1.0F;
        float f = 0.55F + 0.45F * (1.0F + 2.6F * obj * obj * obj + 1.6F * obj * obj);
        double d2 = (this.coordArray13[0] + this.coordArray13[3]) / 2.0;
        double d3 = (this.coordArray13[1] + this.coordArray13[4]) / 2.0;
        double d4 = (this.coordArray13[2] + this.coordArray13[5]) / 2.0;
        float[] floats = new float[24];

        for (int i = 0; i < 8; i++) {
            double obj2 = (i & 4) == 0 ? this.coordArray13[0] - d : this.coordArray13[3] + d;
            double d5 = (i & 2) == 0 ? this.coordArray13[1] - d : this.coordArray13[4] + d;
            double d6 = (i & 1) == 0 ? this.coordArray13[2] - d : this.coordArray13[5] + d;
            floats[i * 3] = (float)(d2 + (obj2 - d2) * f - vec.x);
            floats[i * 3 + 1] = (float)(d3 + (d5 - d3) * f - vec.y);
            floats[i * 3 + 2] = (float)(d4 + (d6 - d4) * f - vec.z);
        }

        return floats;
    }

    private void box(LevelRenderContext levelRenderContext, Vec3 vec, int i, boolean flag) {
        float[] obj = this.compute199(vec, 0.003);
        float[] floats = new float[72];
        float[] floats2 = new float[48];
        int[] ints = new int[24];
        float f = flag ? 2.0F : 0.0F;
        int i2 = 0;

        for (int[] ints2 : countArray55) {
            for (int i3 = 0; i3 < 4; i3++) {
                int obj2 = ints2[i3];
                floats[i2 * 3] = obj[obj2 * 3];
                floats[i2 * 3 + 1] = obj[obj2 * 3 + 1];
                floats[i2 * 3 + 2] = obj[obj2 * 3 + 2];
                floats2[i2 * 2] = f + (i3 != 1 && i3 != 2 ? 0 : 1);
                floats2[i2 * 2 + 1] = i3 >= 2 ? 1.0F : 0.0F;
                ints[i2++] = i;
            }
        }

        ClientRenderTypes.submitQuads(levelRenderContext.submitNodeCollector(), levelRenderContext.poseStack(), this.booleanSetting23.getValue() ? renderType11 : renderType9, floats, floats2, ints, 0, i2);
    }

    private void process283(LevelRenderContext levelRenderContext, Vec3 vec, float f) {
        float[] obj = this.compute199(vec, 0.02);
        float f2 = (float)Math.min(Math.min(this.coordArray13[3] - this.coordArray13[0], this.coordArray13[4] - this.coordArray13[1]), this.coordArray13[5] - this.coordArray13[2]);
        float f3 = Math.max(0.012F, Math.min(0.04F, f2 * 0.04F));
        float f4 = f3 * 1.6F;
        int i = RenderColors.mix(this.getColors()[0], 16777215, 0.55F);
        int i2 = RenderColors.withOpacity(f, i);
        float[] floats = new float[144];
        float[] floats2 = new float[96];
        int[] ints = new int[48];
        int i3 = 0;

        for (int[] ints2 : countArray56) {
            float obj2 = obj[ints2[0] * 3];
            float f5 = obj[ints2[0] * 3 + 1];
            float f6 = obj[ints2[0] * 3 + 2];
            float f7 = obj[ints2[1] * 3];
            float f8 = obj[ints2[1] * 3 + 1];
            float f9 = obj[ints2[1] * 3 + 2];
            float f10 = f7 - obj2;
            float f11 = f8 - f5;
            float f12 = f9 - f6;
            float f13 = (float)Math.sqrt(f10 * f10 + f11 * f11 + f12 * f12);
            if (!(f13 < f4 * 2.0F + 0.001F)) {
                float obj5 = f10 / f13;
                float f28 = f11 / f13;
                float f29 = f12 / f13;
                float f14 = f13 - f4 * 2.0F;
                float f15 = obj2 + obj5 * (f4 - f3 * 3.0F);
                float f16 = f5 + f28 * (f4 - f3 * 3.0F);
                float f17 = f6 + f29 * (f4 - f3 * 3.0F);
                float f18 = f14 + f3 * 6.0F;
                float f19 = f15 + obj5 * f18 / 2.0F;
                float f20 = f16 + f28 * f18 / 2.0F;
                float f21 = f17 + f29 * f18 / 2.0F;
                float f22 = f28 * f21 - f29 * f20;
                float f23 = f29 * f19 - obj5 * f21;
                float f24 = obj5 * f20 - f28 * f19;
                float f25 = (float)Math.sqrt(f22 * f22 + f23 * f23 + f24 * f24);
                if (!(f25 < 1.0E-5F)) {
                    float obj3 = f3 * 3.0F / f25;
                    float f30 = f22 * obj3;
                    float f31 = f23 * obj3;
                    float f32 = f24 * obj3;
                    float f26 = 2 * Math.round(f14 / f3 * 8.0F);

                    for (int i4 = 0; i4 < 4; i4++) {
                        float obj4 = i4 != 1 && i4 != 2 ? 0.0F : f18;
                        float f27 = i4 >= 2 ? 1.0F : -1.0F;
                        floats[i3 * 3] = f15 + obj5 * obj4 + f30 * f27;
                        floats[i3 * 3 + 1] = f16 + f28 * obj4 + f31 * f27;
                        floats[i3 * 3 + 2] = f17 + f29 * obj4 + f32 * f27;
                        floats2[i3 * 2] = obj4 > 0.0F ? 1.0F : 0.0F;
                        floats2[i3 * 2 + 1] = f26 + (f27 > 0.0F ? 1 : 0);
                        ints[i3++] = i2;
                    }
                }
            }
        }

        ClientRenderTypes.submitQuads(levelRenderContext.submitNodeCollector(), levelRenderContext.poseStack(), this.booleanSetting23.getValue() ? renderType12 : renderType10, floats, floats2, ints, 0, i3);
    }

    private boolean lmb_new_3(BooleanSupplier booleanSupplier) {
        return booleanSupplier.getAsBoolean() && this.booleanSetting24.getValue();
    }

    private boolean lmb_new_2(BooleanSupplier booleanSupplier) {
        return booleanSupplier.getAsBoolean() && this.booleanSetting24.getValue();
    }

    private boolean lmb_new_1() {
        return "Distortion".equals(this.choiceSetting11.getValue());
    }

    private boolean lmb_new_0() {
        return "Box".equals(this.choiceSetting11.getValue());
    }

    public static BooleanSupplier makeBooleanSupplier48(BlockOverlayModule blockOverlayModule) {
        return () -> BlockOverlayModule.readValue901(blockOverlayModule);
    }

    public static BooleanSupplier makeBooleanSupplier49(BlockOverlayModule blockOverlayModule) {
        return () -> BlockOverlayModule.readValue902(blockOverlayModule);
    }

    public static BooleanSupplier makeBooleanSupplier50(BlockOverlayModule blockOverlayModule, BooleanSupplier booleanSupplier) {
        return () -> BlockOverlayModule.readValue903(blockOverlayModule, booleanSupplier);
    }

    public static BooleanSupplier makeBooleanSupplier51(BlockOverlayModule blockOverlayModule, BooleanSupplier booleanSupplier) {
        return () -> BlockOverlayModule.readValue904(blockOverlayModule, booleanSupplier);
    }

    public static boolean readValue901(BlockOverlayModule blockOverlayModule) {
        return blockOverlayModule.lmb_new_0();
    }

    public static boolean readValue902(BlockOverlayModule blockOverlayModule) {
        return blockOverlayModule.lmb_new_1();
    }

    public static boolean readValue903(BlockOverlayModule blockOverlayModule, BooleanSupplier booleanSupplier) {
        return blockOverlayModule.lmb_new_2(booleanSupplier);
    }

    public static boolean readValue904(BlockOverlayModule blockOverlayModule, BooleanSupplier booleanSupplier) {
        return blockOverlayModule.lmb_new_3(booleanSupplier);
    }

    static {
        RenderType obj = ClientRenderTypes.type("block_overlay", true, true);
        renderType9 = obj;
        RenderType renderType = ClientRenderTypes.type("block_tube", true, false);
        renderType10 = renderType;
        RenderType renderType2 = ClientRenderTypes.type("block_overlay", true, true, true);
        renderType11 = renderType2;
        RenderType renderType3 = ClientRenderTypes.type("block_tube", true, false, true);
        renderType12 = renderType3;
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
        countArray55 = ints;
        int[][] ints8 = new int[12][];
        int[] ints9 = new int[]{0, 1};
        ((Object[])ints8)[0] = ints9;
        int[] ints10 = new int[]{2, 3};
        ((Object[])ints8)[1] = ints10;
        int[] ints11 = new int[]{4, 5};
        ((Object[])ints8)[2] = ints11;
        int[] ints12 = new int[]{6, 7};
        ((Object[])ints8)[3] = ints12;
        int[] ints13 = new int[]{0, 2};
        ((Object[])ints8)[4] = ints13;
        int[] ints14 = new int[]{1, 3};
        ((Object[])ints8)[5] = ints14;
        int[] ints15 = new int[]{4, 6};
        ((Object[])ints8)[6] = ints15;
        int[] ints16 = new int[]{5, 7};
        ((Object[])ints8)[7] = ints16;
        int[] ints17 = new int[]{0, 4};
        ((Object[])ints8)[8] = ints17;
        int[] ints18 = new int[]{1, 5};
        ((Object[])ints8)[9] = ints18;
        int[] ints19 = new int[]{2, 6};
        ((Object[])ints8)[10] = ints19;
        int[] ints20 = new int[]{3, 7};
        ((Object[])ints8)[11] = ints20;
        countArray56 = ints8;
    }

    public static final class Warp {
        public AABB aABB2;
        public float ratio1394;

        public Warp(AABB box) {
            this.aABB2 = box;
        }
    }
}
