package ru.veylance.client.module.visuals;
import ru.veylance.client.module.BooleanSetting;
import ru.veylance.client.module.ClientModule;
import ru.veylance.client.util.LineGlyphMeshSubmitter;
import ru.veylance.client.module.ModuleCategory;
import ru.veylance.client.util.ModuleSuspension;
import ru.veylance.client.util.RenderColors;
import ru.veylance.client.module.SliderSetting;
import ru.veylance.client.util.SurfaceHeightResolver;
import ru.veylance.client.util.TrailMeshBuilder;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Predicate;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public final class LineGlyphsModule extends ClientModule {
    private static final int count1152 = 18;
    private static final float ratio1514 = 0.6F;
    private static final float ratio1515 = 0.45F;
    private static final float ratio1516 = 0.014F;
    private static final float ratio1517 = 0.075F;
    private static final float ratio1518 = 0.05F;
    private static final int[][] countArray64;
    private final SliderSetting sliderSetting44 = (SliderSetting)this.addSetting(new SliderSetting("count", "Count", 10, 200, 5, 70, ""));
    private final SliderSetting sliderSetting45 = (SliderSetting)this.addSetting(new SliderSetting("distance", "Distance", 8, 32, 1, 24, "blocks"));
    private final SliderSetting sliderSetting46 = (SliderSetting)this.addSetting(new SliderSetting("length", "Length", 4, 17, 1, 12, ""));
    private final BooleanSetting slowSetting = (BooleanSetting)this.addSetting(new BooleanSetting("slow", "Slow Speed", false));
    private final List entries137 = new ArrayList();
    private final float[] ratioArray123 = new float[54];
    private final float[] ratioArray124 = new float[18];
    private final float[] ratioArray125 = new float[18];
    private final int[] countArray65 = new int[18];
    private final int[] countArray66 = new int[18];
    private float[] ratioArray126 = new float[0];
    private float[] ratioArray127 = new float[0];
    private int[] countArray67 = new int[0];
    private float ratio1519;
    private long stamp457;
    private Object state547;

    public LineGlyphsModule() {
        super("lineglyphs", "LineGlyphs", ModuleCategory.VISUALS, "hud-eye", 0.0F, false);
        this.addColorSettings(210, 260);
    }

    public void process305(LevelRenderContext levelRenderContext) {
        if (!ModuleSuspension.isSuspended()) {
            Minecraft minecraft = Minecraft.getInstance();
            long l = System.nanoTime();
            float f = this.stamp457 == 0L ? 0.016666668F : Math.min(0.05F, (float)(l - this.stamp457) / 1.0E9F);
            this.stamp457 = l;
            this.ratio1519 = this.ratio1519 + ((this.isActive() ? 1 : 0) - this.ratio1519) * (1.0F - (float)Math.exp(-f * 3.0F));
            LocalPlayer player = minecraft.player;
            if (minecraft.level != this.state547) {
                this.state547 = minecraft.level;
                this.entries137.clear();
            }

            if (player != null && minecraft.level != null && !(this.ratio1519 < 0.004F)) {
                Vec3 pos = levelRenderContext.levelState().cameraRenderState.pos;
                Vec3 eyePosition = player.getEyePosition();
                double d = this.sliderSetting45.getValue().intValue();
                float yRot = levelRenderContext.levelState().cameraRenderState.yRot;

                for (int i = 0; this.isEnabled() && i < 3 && this.entries137.size() < this.sliderSetting44.getValue(); i++) {
                    LineGlyphsModule.Glyph obj = this.spawn(minecraft, pos, yRot, d);
                    if (obj != null) {
                        this.entries137.add(obj);
                    }
                }

                float obj6 = this.slowSetting.getValue() ? 9.0F : 18.0F;
                this.entries137.removeIf(makePredicate16(minecraft, pos, eyePosition, d, f, obj6, l));
                Quaternionf orientation = levelRenderContext.levelState().cameraRenderState.orientation;
                Vector3f vector3f = new Vector3f(1.0F, 0.0F, 0.0F).rotate(orientation);
                Vector3f vector3f2 = new Vector3f(0.0F, 1.0F, 0.0F).rotate(orientation);
                int i2 = this.getColors()[0];
                int i3 = RenderColors.mix(i2, 16777215, 0.35F);
                int i4 = this.entries137.size();
                int i5 = i4 * 54;
                if (this.countArray67.length < i5 * 4) {
                    this.ratioArray126 = new float[i5 * 12];
                    this.ratioArray127 = new float[i5 * 8];
                    this.countArray67 = new int[i5 * 4];
                }

                float[] obj2 = this.ratioArray126;
                float[] floats = this.ratioArray127;
                int[] ints = this.countArray67;
                int i6 = i4 * 18 * 4;
                int i7 = i6 * 2;
                int i8 = 0;
                int i9 = i6;
                int i10 = i7;

                for (LineGlyphsModule.Glyph glyph : (Iterable<LineGlyphsModule.Glyph>)(Object)(this.entries137)) {
                    int obj3 = glyph.count1149;
                    if (obj3 >= 2) {
                        int[] obj4 = glyph.countArray63;
                        double d2 = obj4[0] - pos.x;
                        double d3 = obj4[1] - pos.y;
                        double d4 = obj4[2] - pos.z;
                        float f2 = Mth.clamp((float)(d + 4.0 - Math.sqrt(d2 * d2 + d3 * d3 + d4 * d4)) / 8.0F, 0.0F, 1.0F);
                        float f3 = glyph.ratio1511 * glyph.ratio1512 * this.ratio1519 * f2;
                        if (!(f3 < 0.004F)) {
                            for (int i11 = 0; i11 < obj3; i11++) {
                                float obj5 = obj4[i11 * 3];
                                float f4 = obj4[i11 * 3 + 1];
                                float f5 = obj4[i11 * 3 + 2];
                                if (i11 == obj3 - 1) {
                                    obj5 = Mth.lerp(glyph.ratio1509, obj4[i11 * 3 - 3], obj5);
                                    f4 = Mth.lerp(glyph.ratio1509, obj4[i11 * 3 - 2], f4);
                                    f5 = Mth.lerp(glyph.ratio1509, obj4[i11 * 3 - 1], f5);
                                }

                                this.ratioArray123[i11 * 3] = (float)(obj5 - pos.x);
                                this.ratioArray123[i11 * 3 + 1] = (float)(f4 - pos.y);
                                this.ratioArray123[i11 * 3 + 2] = (float)(f5 - pos.z);
                                float f6 = 0.3F + 0.7F * i11 / (obj3 - 1);
                                this.ratioArray124[i11] = 0.014F;
                                this.countArray65[i11] = RenderColors.withOpacity(f3 * f6, i3);
                                this.ratioArray125[i11] = 0.075F;
                                this.countArray66[i11] = RenderColors.withOpacity(f3 * f6 * 0.3F, i2);
                                if (i11 < obj3 - 1 || glyph.ratio1509 > 0.99F) {
                                    i10 = computeIndex152(
                                        obj2,
                                        floats,
                                        ints,
                                        i10,
                                        this.ratioArray123[i11 * 3],
                                        this.ratioArray123[i11 * 3 + 1],
                                        this.ratioArray123[i11 * 3 + 2],
                                        vector3f,
                                        vector3f2,
                                        0.05F,
                                        RenderColors.withOpacity(f3 * f6, RenderColors.mix(i2, 16777215, 0.5F))
                                    );
                                }
                            }

                            i8 = TrailMeshBuilder.appendRibbon(obj2, floats, ints, i8, this.ratioArray123, obj3, this.ratioArray125, this.countArray66);
                            i9 = TrailMeshBuilder.appendRibbon(obj2, floats, ints, i9, this.ratioArray123, obj3, this.ratioArray124, this.countArray65);
                        }
                    }
                }

                int obj7 = i9 - i6;
                int i12 = i10 - i7;
                System.arraycopy(obj2, i6 * 3, obj2, i8 * 3, obj7 * 3);
                System.arraycopy(floats, i6 * 2, floats, i8 * 2, obj7 * 2);
                System.arraycopy(ints, i6, ints, i8, obj7);
                int i13 = i8 + obj7;
                System.arraycopy(obj2, i7 * 3, obj2, i13 * 3, i12 * 3);
                System.arraycopy(floats, i7 * 2, floats, i13 * 2, i12 * 2);
                System.arraycopy(ints, i7, ints, i13, i12);
                LineGlyphMeshSubmitter.submit(levelRenderContext.submitNodeCollector(), levelRenderContext.poseStack(), obj2, floats, ints, i8, i13, i13 + i12);
            } else {
                this.entries137.clear();
            }
        }
    }

    private static boolean check316(LineGlyphsModule.Glyph glyph, Minecraft mc, Vec3 vec, Vec3 vec2, double d, float f, float f2, long l) {
        int[] obj = glyph.countArray63;
        if (compute223(obj[0] - vec2.x, 0.0, obj[2] - vec2.z) > (d + 6.0) * (d + 6.0)) {
            return true;
        }

        if (!glyph.enabled463) {
            glyph.ratio1509 = Math.min(1.0F, glyph.ratio1509 + f * f2 / glyph.ratio1510);
            glyph.ratio1511 = Math.min(1.0F, glyph.ratio1511 + f / 0.6F);
            if (glyph.ratio1509 >= 1.0F && (glyph.count1150 <= 0 || glyph.count1149 >= 18 || !check315(glyph, mc))) {
                glyph.enabled463 = true;
            }
        } else {
            glyph.ratio1513 += f;
            glyph.ratio1511 = Math.min(glyph.ratio1511, 1.0F - glyph.ratio1513 / 0.45F);
            if (glyph.ratio1511 <= 0.0F) {
                return true;
            }
        }

        if (l >= glyph.stamp456) {
            int obj2 = (glyph.count1149 - 1) * 3;
            glyph.enabled462 = check317(mc, vec, obj[obj2], obj[obj2 + 1], obj[obj2 + 2]);
            glyph.stamp456 = l + 200000000L + ThreadLocalRandom.current().nextLong(100000000L);
        }

        glyph.ratio1512 = glyph.ratio1512 + ((glyph.enabled462 ? 1 : 0) - glyph.ratio1512) * (1.0F - (float)Math.exp(-f * 10.0F));
        return false;
    }

    private static boolean check315(LineGlyphsModule.Glyph glyph, Minecraft mc) {
        ThreadLocalRandom obj = ThreadLocalRandom.current();
        int i = (glyph.count1149 - 1) * 3;

        for (int i2 = 0; i2 < 6; i2++) {
            int obj2 = obj.nextInt(6);
            if (glyph.count1149 <= 1 || obj2 / 2 != glyph.count1151 / 2) {
                int obj3 = obj.nextFloat() < 0.35F ? 2 : 1;
                int[] ints = countArray64[obj2];
                int i3 = glyph.countArray63[i] + ints[0] * obj3;
                int i4 = glyph.countArray63[i + 1] + ints[1] * obj3;
                int i5 = glyph.countArray63[i + 2] + ints[2] * obj3;
                if (!check314(mc, (glyph.countArray63[i] + i3) / 2.0, (glyph.countArray63[i + 1] + i4) / 2.0, (glyph.countArray63[i + 2] + i5) / 2.0)) {
                    int obj4 = glyph.count1149++ * 3;
                    glyph.countArray63[obj4] = i3;
                    glyph.countArray63[obj4 + 1] = i4;
                    glyph.countArray63[obj4 + 2] = i5;
                    glyph.count1151 = obj2;
                    glyph.ratio1510 = obj3;
                    glyph.ratio1509 = 0.0F;
                    glyph.count1150--;
                    return true;
                }
            }
        }

        return false;
    }

    private LineGlyphsModule.Glyph spawn(Minecraft mc, Vec3 vec, float f, double d) {
        ThreadLocalRandom obj = ThreadLocalRandom.current();
        float f2 = mc.options.fov().get().intValue();
        double d2 = Math.toRadians(f + (obj.nextFloat() * 2.0F - 1.0F) * f2 * 0.75F);
        double d3 = 6.0 + obj.nextDouble() * Math.max(1.0, d - 6.0);
        double d4 = vec.x - Math.sin(d2) * d3;
        double d5 = vec.z + Math.cos(d2) * d3;
        double d6 = SurfaceHeightResolver.at(mc.level, d4, d5, vec.y) + 0.5 + obj.nextDouble() * 6.0;
        int i = Mth.floor(d4);
        int i2 = Mth.floor(d6);
        int i3 = Mth.floor(d5);
        if (!mc.level
            .getBlockState(BlockPos.containing(i + 0.5, i2 + 0.5, i3 + 0.5))
            .getCollisionShape(mc.level, BlockPos.containing(i + 0.5, i2 + 0.5, i3 + 0.5))
            .isEmpty()) {
            return null;
        }

        if (!check317(mc, vec, i, i2, i3)) {
            return null;
        }

        LineGlyphsModule.Glyph glyph = new LineGlyphsModule.Glyph();
        glyph.countArray63[0] = i;
        glyph.countArray63[1] = i2;
        glyph.countArray63[2] = i3;
        glyph.count1149 = 1;
        int i4 = this.sliderSetting46.getValue();
        glyph.count1150 = i4 / 2 + obj.nextInt(i4 - i4 / 2 + 1);
        glyph.enabled462 = true;
        glyph.ratio1512 = 1.0F;
        return !check315(glyph, mc) ? null : glyph;
    }

    private static boolean check314(Minecraft mc, double d, double d2, double d3) {
        for (int i = 0; i < 8; i++) {
            BlockPos obj = BlockPos.containing(
                d + ((i & 1) == 0 ? -0.01 : 0.01), d2 + ((i & 2) == 0 ? -0.01 : 0.01), d3 + ((i & 4) == 0 ? -0.01 : 0.01)
            );
            if (mc.level.getBlockState(obj).getCollisionShape(mc.level, obj).isEmpty()) {
                return false;
            }
        }

        return true;
    }

    private static boolean check317(Minecraft mc, Vec3 vec, double d, double d2, double d3) {
        Vec3 vec3 = new Vec3(d, d2, d3);
        Vec3 vec2 = vec.subtract(vec3);
        double d4 = vec2.length();
        if (d4 < 0.3) {
            return true;
        }

        vec3 = vec3.add(vec2.scale(0.15 / d4));
        return mc.level.clip(new ClipContext(vec, vec3, Block.VISUAL, Fluid.NONE, mc.player)).getType() == Type.MISS;
    }

    private static double compute223(double d, double d2, double d3) {
        return d * d + d2 * d2 + d3 * d3;
    }

    private static int computeIndex152(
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

    private static boolean lmb_submit_0(Minecraft mc, Vec3 vec, Vec3 vec2, double d, float f, float f2, long l, LineGlyphsModule.Glyph glyph) {
        return check316(glyph, mc, vec, vec2, d, f, f2, l);
    }

    public static Predicate<LineGlyphsModule.Glyph> makePredicate16(Minecraft mc, Vec3 vec, Vec3 vec2, double d, float f, float f2, long l) {
        return (_p0) -> {
            return LineGlyphsModule.readValue453(
            mc, vec, vec2, d, f, f2, l, (LineGlyphsModule.Glyph)_p0
            );
        };
    }

    public static boolean readValue453(Minecraft mc, Vec3 vec, Vec3 vec2, double d, float f, float f2, long l, LineGlyphsModule.Glyph glyph) {
        return lmb_submit_0(mc, vec, vec2, d, f, f2, l, glyph);
    }

    static {
        int[][] obj = new int[6][];
        int[] ints = new int[]{1, 0, 0};
        ((Object[])obj)[0] = ints;
        int[] ints2 = new int[]{-1, 0, 0};
        ((Object[])obj)[1] = ints2;
        int[] ints3 = new int[]{0, 1, 0};
        ((Object[])obj)[2] = ints3;
        int[] ints4 = new int[]{0, -1, 0};
        ((Object[])obj)[3] = ints4;
        int[] ints5 = new int[]{0, 0, 1};
        ((Object[])obj)[4] = ints5;
        int[] ints6 = new int[]{0, 0, -1};
        ((Object[])obj)[5] = ints6;
        countArray64 = obj;
    }

    public static final class Glyph {
        public final int[] countArray63 = new int[54];
        public int count1149;
        public int count1150;
        public int count1151;
        public float ratio1509;
        public float ratio1510;
        public float ratio1511;
        public float ratio1512;
        public float ratio1513;
        public long stamp456;
        public boolean enabled462;
        public boolean enabled463;
    }

}
