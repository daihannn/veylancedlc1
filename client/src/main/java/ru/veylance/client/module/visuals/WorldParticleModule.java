package ru.veylance.client.module.visuals;
import ru.veylance.client.module.ActionSetting;
import ru.veylance.client.module.ChoiceSetting;
import ru.veylance.client.module.ClientModule;
import ru.veylance.client.util.ClientRenderTypes;
import ru.veylance.client.util.EditableSprite;
import ru.veylance.client.module.ModuleCategory;
import ru.veylance.client.gui.ParticleEditorScreen;
import ru.veylance.client.util.RenderColors;
import ru.veylance.client.module.SliderSetting;
import ru.veylance.client.module.StringSetting;
import ru.veylance.client.util.SurfaceHeightResolver;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import ru.veylance.client.util.Exceptions;

public final class WorldParticleModule extends ClientModule implements EditableSprite {
    public static final int count1211 = 16;
    private static final int count1212 = 200;
    private static final List entries151;
    private static final RenderType renderType16;
    private static final RenderType renderType17;
    private final ChoiceSetting shapeSetting;
    private final ActionSetting drawSetting;
    private final SliderSetting countSetting;
    private final SliderSetting sizeSetting;
    private final SliderSetting speedSetting;
    private final SliderSetting rangeSetting;
    private final StringSetting spriteSetting;
    private final StringSetting spriteColorsSetting;
    private final double[] coordArray26;
    private final float[] ratioArray168;
    private final float[] ratioArray169;
    private final float[] ratioArray170;
    private final float[] ratioArray171;
    private final float[] ratioArray172;
    private int count1213;
    private float ratio1647;
    private long stamp488;
    private Object state557;
    private String label404;
    private boolean[] enabledArray12;
    private String label405;
    private int[] countArray84;

    public WorldParticleModule() {
        super("worldparticle", "WorldParticle", ModuleCategory.VISUALS, "hud-eye", 0.0F, false);
        this.shapeSetting = (ChoiceSetting)this.addSetting(new ChoiceSetting("shape", "Shape", entries151, "Star"));
        this.drawSetting = (ActionSetting)this.addSetting(
            new ActionSetting("draw", "Particle editor", "Нарисовать свою частицу 16×16", "edit", "Рисовать", makeRunnable22(this))
        );
        this.countSetting = (SliderSetting)this.addSetting(new SliderSetting("count", "Count", 10, 200, 5, 60, ""));
        this.sizeSetting = (SliderSetting)this.addSetting(new SliderSetting("size", "Size", 5, 60, 1, 18, "", 100));
        this.speedSetting = (SliderSetting)this.addSetting(new SliderSetting("speed", "Speed", 1, 30, 1, 8, "", 10));
        this.rangeSetting = (SliderSetting)this.addSetting(new SliderSetting("range", "Distance", 4, 24, 1, 12, "blocks"));
        this.spriteSetting = (StringSetting)this.addSetting(new StringSetting("sprite", "Sprite", resolveLabel57()));
        this.spriteColorsSetting = (StringSetting)this.addSetting(new StringSetting("spriteColors", "Sprite colours", ""));
        this.coordArray26 = new double[600];
        this.ratioArray168 = new float[200];
        this.ratioArray169 = new float[200];
        this.ratioArray170 = new float[200];
        this.ratioArray171 = new float[200];
        this.ratioArray172 = new float[200];
        this.label404 = "";
        this.enabledArray12 = new boolean[256];
        this.label405 = null;
        this.countArray84 = new int[256];
        this.addColorSettings(210, 260);
    }

    public boolean[] pixels() {
        String spriteValue = this.spriteSetting.getValue();
        if (!spriteValue.equals(this.label404)) {
            this.label404 = spriteValue;
            this.enabledArray12 = check331(spriteValue);
        }

        return (boolean[])this.enabledArray12.clone();
    }

    @Override
    public int[] getArgbPixels() {
        try {
            String spriteColorsValue = this.spriteColorsSetting.getValue();
            if (!spriteColorsValue.equals(this.label405)) {
                this.label405 = spriteColorsValue;
                int[] ints = new int[256];
                if (spriteColorsValue.length() >= 2048) {
                    for (int i3 = 0; i3 < 256; i3++) {
                        try {
                            ints[i3] = (int)Long.parseLong(spriteColorsValue.substring(i3 * 8, i3 * 8 + 8), 16);
                        } catch (NumberFormatException numberFormatException) {
                        }
                    }
                } else {
                    boolean[] obj = this.pixels();
                    int i = this.getColors()[0] | 0xFF000000;

                    for (int i2 = 0; i2 < ints.length; i2++) {
                        ints[i2] = obj[i2] ? i : 0;
                    }
                }

                this.countArray84 = ints;
            }

            return (int[])this.countArray84.clone();
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    @Override
    public void setArgbPixels(int[] pixels) {
        StringBuilder stringBuilder = new StringBuilder(2048);
        boolean[] flags = new boolean[256];

        for (int i = 0; i < 256; i++) {
            stringBuilder.append(String.format("%08X", pixels[i]));
            flags[i] = pixels[i] >>> 24 != 0;
        }

        this.process364(flags);
        this.spriteColorsSetting.setValue(stringBuilder.toString());
        this.shapeSetting.setValue("Custom");
    }

    public void process364(boolean[] flags) {
        StringBuilder stringBuilder = new StringBuilder();

        for (int i = 0; i < 256; i += 4) {
            int obj = (flags[i] ? 8 : 0) | (flags[i + 1] ? 4 : 0) | (flags[i + 2] ? 2 : 0) | (flags[i + 3] ? 1 : 0);
            stringBuilder.append(Character.forDigit(obj, 16));
        }

        this.spriteSetting.setValue(stringBuilder.toString());
    }

    private static boolean[] check331(String str) {
        boolean[] obj = new boolean[256];

        for (int i = 0; i < Math.min(str.length(), 64); i++) {
            int obj2 = Character.digit(str.charAt(i), 16);
            if (obj2 >= 0) {
                for (int i2 = 0; i2 < 4; i2++) {
                    obj[i * 4 + i2] = (obj2 >> 3 - i2 & 1) != 0;
                }
            }
        }

        return obj;
    }

    private static String resolveLabel57() {
        String[] obj = new String[]{
            "0000000000000000",
            "0000000000000000",
            "0001110001110000",
            "0011111011111000",
            "0111111111111100",
            "0111111111111100",
            "0111111111111100",
            "0011111111111000",
            "0001111111110000",
            "0000111111100000",
            "0000011111000000",
            "0000001110000000",
            "0000000100000000",
            "0000000000000000",
            "0000000000000000",
            "0000000000000000"
        };
        boolean[] flags = new boolean[256];

        for (int i = 0; i < 16; i++) {
            for (int i2 = 0; i2 < 16; i2++) {
                flags[i * 16 + i2] = obj[i].charAt(i2) == '1';
            }
        }

        StringBuilder stringBuilder = new StringBuilder();

        for (int i3 = 0; i3 < 256; i3 += 4) {
            int obj2 = (flags[i3] ? 8 : 0) | (flags[i3 + 1] ? 4 : 0) | (flags[i3 + 2] ? 2 : 0) | (flags[i3 + 3] ? 1 : 0);
            stringBuilder.append(Character.forDigit(obj2, 16));
        }

        return stringBuilder.toString();
    }

    public void process365(LevelRenderContext levelRenderContext) {
        Minecraft minecraft = Minecraft.getInstance();
        long l = System.nanoTime();
        float f = this.stamp488 == 0L ? 0.016666668F : Math.min(0.05F, (float)(l - this.stamp488) / 1.0E9F);
        this.stamp488 = l;
        this.ratio1647 = this.ratio1647 + ((this.isActive() ? 1 : 0) - this.ratio1647) * (1.0F - (float)Math.exp(-f * 3.0F));
        if (minecraft.level != this.state557) {
            this.state557 = minecraft.level;
            this.count1213 = 0;
        }

        LocalPlayer player = minecraft.player;
        if (player != null && minecraft.level != null && !(this.ratio1647 < 0.004F)) {
            ThreadLocalRandom obj = ThreadLocalRandom.current();
            int i = Math.min(200, this.countSetting.getValue());
            Vec3 vec = player.position();
            float f2 = this.rangeSetting.getValue().intValue();
            float f3 = this.speedSetting.getValue().intValue() / 10.0F;

            while (this.count1213 < i) {
                this.spawn(minecraft, this.count1213++, vec, f2, obj, true);
            }

            if (this.count1213 > i) {
                this.count1213 = i;
            }

            float obj2 = (float)(l / 1.0E9 % 10000.0);

            for (int i2 = 0; i2 < this.count1213; i2++) {
                this.ratioArray168[i2] = this.ratioArray168[i2] + f;
                int i3 = i2 * 3;
                this.coordArray26[i3] = this.coordArray26[i3] + Mth.sin(obj2 * 0.7F + this.ratioArray170[i2]) * 0.25F * f3 * f;
                this.coordArray26[i3 + 1] = this.coordArray26[i3 + 1] + 0.35F * f3 * f;
                this.coordArray26[i3 + 2] = this.coordArray26[i3 + 2] + Mth.cos(obj2 * 0.6F + this.ratioArray170[i2] * 1.3F) * 0.25F * f3 * f;
                double d = this.coordArray26[i3] - vec.x;
                double d2 = this.coordArray26[i3 + 2] - vec.z;
                if (this.ratioArray168[i2] >= this.ratioArray169[i2] || d * d + d2 * d2 > (f2 + 4.0F) * (f2 + 4.0F)) {
                    this.spawn(minecraft, i2, vec, f2, obj, false);
                }
            }

            this.draw(levelRenderContext, obj2);
        }
    }

    private void spawn(Minecraft mc, int i, Vec3 vec, float f, ThreadLocalRandom threadLocalRandom, boolean flag) {
        float obj = threadLocalRandom.nextFloat() * (float) (Math.PI * 2);
        float f2 = 1.5F + (float)Math.sqrt(threadLocalRandom.nextFloat()) * (f - 1.5F);
        double d = vec.x + Mth.cos(obj) * f2;
        double d2 = vec.z + Mth.sin(obj) * f2;
        this.coordArray26[i * 3] = d;
        this.coordArray26[i * 3 + 1] = SurfaceHeightResolver.at(mc.level, d, d2, vec.y) + 0.2 + threadLocalRandom.nextDouble() * 3.5;
        this.coordArray26[i * 3 + 2] = d2;
        this.ratioArray169[i] = 4.0F + threadLocalRandom.nextFloat() * 4.0F;
        this.ratioArray168[i] = flag ? threadLocalRandom.nextFloat() * this.ratioArray169[i] * 0.8F : 0.0F;
        this.ratioArray170[i] = threadLocalRandom.nextFloat() * (float) (Math.PI * 2);
        this.ratioArray171[i] = (0.3F + threadLocalRandom.nextFloat() * 0.8F) * (threadLocalRandom.nextBoolean() ? 1 : -1);
        this.ratioArray172[i] = 0.7F + threadLocalRandom.nextFloat() * 0.6F;
    }

    private void draw(LevelRenderContext levelRenderContext, float f) {
        Vec3 pos = levelRenderContext.levelState().cameraRenderState.pos;
        Quaternionf orientation = levelRenderContext.levelState().cameraRenderState.orientation;
        Vector3f vector3f3 = new Vector3f(1.0F, 0.0F, 0.0F).rotate(orientation);
        Vector3f vector3f4 = new Vector3f(0.0F, 1.0F, 0.0F).rotate(orientation);
        int i = this.getColors()[0];
        int i2 = Math.max(0, entries151.indexOf(this.shapeSetting.getValue()));
        boolean flag = i2 == entries151.size() - 1;
        int[] ints = flag ? this.getArgbPixels() : null;
        int i3 = 0;
        if (flag) {
            for (int i4 : ints) {
                if (i4 >>> 24 != 0) {
                    i3++;
                }
            }
        }

        int obj6 = flag ? Math.max(1, i3) : 1;
        float[] floats = new float[this.count1213 * obj6 * 12];
        float[] floats2 = new float[this.count1213 * obj6 * 8];
        int[] ints2 = new int[this.count1213 * obj6 * 4];
        int i5 = 0;
        float f2 = this.sizeSetting.getValue().intValue() / 100.0F;
        Vector3f vector3f = new Vector3f();
        Vector3f vector3f2 = new Vector3f();

        for (int i6 = 0; i6 < this.count1213; i6++) {
            float obj = this.ratioArray168[i6] / this.ratioArray169[i6];
            float f3 = this.ratio1647 * Math.min(1.0F, obj / 0.15F) * Math.min(1.0F, (1.0F - obj) / 0.25F);
            if (!(f3 < 0.004F)) {
                int obj2 = RenderColors.withOpacity(f3, i);
                float f4 = (float)(this.coordArray26[i6 * 3] - pos.x);
                float f5 = (float)(this.coordArray26[i6 * 3 + 1] - pos.y);
                float f6 = (float)(this.coordArray26[i6 * 3 + 2] - pos.z);
                float f7 = f2 * this.ratioArray172[i6] * (0.85F + 0.15F * Mth.sin(f * 2.0F + this.ratioArray170[i6]));
                float f8 = this.ratioArray170[i6] + f * this.ratioArray171[i6];
                float f9 = Mth.cos(f8);
                float f10 = Mth.sin(f8);
                vector3f.set(vector3f3).mul(f9).add(vector3f4.x * f10, vector3f4.y * f10, vector3f4.z * f10);
                vector3f2.set(vector3f4).mul(f9).sub(vector3f3.x * f10, vector3f3.y * f10, vector3f3.z * f10);
                if (!flag) {
                    i5 = computeIndex161(floats, floats2, ints2, i5, f4, f5, f6, vector3f, vector3f2, f7, f7, 0.0F, 0.0F, i2, obj2);
                } else {
                    float obj3 = f7 * 2.0F / 16.0F;

                    for (int i7 = 0; i7 < 16; i7++) {
                        for (int i8 = 0; i8 < 16; i8++) {
                            int obj4 = ints[i7 * 16 + i8];
                            if (obj4 >>> 24 != 0) {
                                float obj5 = (i8 + 0.5F - 8.0F) * obj3;
                                float f11 = (8.0F - i7 - 0.5F) * obj3;
                                i5 = computeIndex161(
                                    floats,
                                    floats2,
                                    ints2,
                                    i5,
                                    f4,
                                    f5,
                                    f6,
                                    vector3f,
                                    vector3f2,
                                    obj3 * 0.5F,
                                    obj3 * 0.5F,
                                    obj5,
                                    f11,
                                    5,
                                    RenderColors.withOpacity(f3 * ((obj4 >>> 24) / 255.0F), obj4 & 16777215)
                                );
                            }
                        }
                    }
                }
            }
        }

        RenderType obj7 = !flag && i2 > 0 ? renderType17 : renderType16;
        ClientRenderTypes.submitQuads(levelRenderContext.submitNodeCollector(), levelRenderContext.poseStack(), obj7, floats, floats2, ints2, 0, i5);
    }

    private static int computeIndex161(
        float[] floats,
        float[] floats2,
        int[] ints,
        int i,
        float f,
        float f2,
        float f3,
        Vector3f vector3f,
        Vector3f vector3f2,
        float f4,
        float f5,
        float f6,
        float f7,
        int i2,
        int i3
    ) {
        float obj = f + vector3f.x * f6 + vector3f2.x * f7;
        float f8 = f2 + vector3f.y * f6 + vector3f2.y * f7;
        float f9 = f3 + vector3f.z * f6 + vector3f2.z * f7;

        for (int i4 = 0; i4 < 4; i4++) {
            int obj2 = i4 != 1 && i4 != 2 ? -1 : 1;
            int i5 = i4 >= 2 ? 1 : -1;
            floats[i * 3] = obj + vector3f.x * obj2 * f4 + vector3f2.x * i5 * f5;
            floats[i * 3 + 1] = f8 + vector3f.y * obj2 * f4 + vector3f2.y * i5 * f5;
            floats[i * 3 + 2] = f9 + vector3f.z * obj2 * f4 + vector3f2.z * i5 * f5;
            floats2[i * 2] = i2 + (obj2 > 0 ? 0.999F : 0.001F);
            floats2[i * 2 + 1] = i5 > 0 ? 0.001F : 0.999F;
            ints[i++] = i3;
        }

        return i;
    }

    private void lmb_new_0() {
        Minecraft minecraft = Minecraft.getInstance();
        minecraft.execute(makeRunnable23(this, minecraft));
    }

    private void lmb_new_1(Minecraft mc) {
        mc.gui.setScreen(new ParticleEditorScreen(mc.gui.screen(), this));
    }

    public static Runnable makeRunnable22(WorldParticleModule worldParticleModule) {
        return () -> { WorldParticleModule.writeValue244(worldParticleModule); };
    }

    public static Runnable makeRunnable23(WorldParticleModule worldParticleModule, Minecraft mc) {
        return () -> { WorldParticleModule.writeValue245(worldParticleModule, mc); };
    }

    public static void writeValue244(WorldParticleModule worldParticleModule) {
        worldParticleModule.lmb_new_0();
    }

    public static void writeValue245(WorldParticleModule worldParticleModule, Minecraft mc) {
        worldParticleModule.lmb_new_1(mc);
    }

    static {
        String[] obj = new String[]{
            "Glow", "Star", "Sparkle", "Heart", "Snowflake", "Dollar", "Crown", "Pumpkin", "Moon", "Ghost", "Rhombus", "Ring", "Custom"
        };
        List list = List.of(obj);
        entries151 = list;
        RenderType renderType = ClientRenderTypes.particleShape();
        renderType16 = renderType;
        Identifier id = Identifier.fromNamespaceAndPath("veylance", "textures/particle/atlas.png");
        RenderType renderType2 = ClientRenderTypes.additiveTextureType("particle_sprite", id);
        renderType17 = renderType2;
    }

}
