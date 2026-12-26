package ru.veylance.client.module.visuals;
import ru.veylance.client.util.AtmosphereLightning;
import ru.veylance.client.module.BooleanSetting;
import ru.veylance.client.module.ChoiceSetting;
import ru.veylance.client.module.ClientModule;
import ru.veylance.client.util.ClientRenderTypes;
import ru.veylance.client.module.ColorSetting;
import ru.veylance.client.module.ModuleCategory;
import ru.veylance.client.util.RenderColors;
import ru.veylance.client.module.Setting;
import ru.veylance.client.module.SliderSetting;
import ru.veylance.client.util.TrailMeshBuilder;

import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.BooleanSupplier;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraft.world.phys.shapes.CollisionContext;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public final class AtmosphereModule extends ClientModule {
    private static final int count1082 = 2400;
    private static final int count1083 = 260;
    private static final int count1084 = 700;
    private static final int count1085 = 14;
    private static final float ratio1351 = 22.0F;
    private static final float ratio1352 = 26.0F;
    private static final float ratio1353 = 0.42F;
    private static final float ratio1354 = 14.0F;
    private static final float ratio1355 = 3.5F;
    private static final RenderType renderType1;
    private static final RenderType renderType5;
    private static final List entries117;
    private final ChoiceSetting atmosphereBackend;
    private final ru.veylance.client.gui.imported.atmosphere.AtmosphereD importedSettings;
    private ru.veylance.client.gui.imported.atmosphere.AtmospherePipeline importedPipeline;
    private Object importedWorld;
    private final ChoiceSetting weatherSetting;
    private final SliderSetting intensitySetting;
    private final SliderSetting windSetting;
    private final BooleanSetting splashesSetting;
    private final BooleanSetting settleSetting;
    private final BooleanSetting lightningSetting;
    private final BooleanSetting lightningallweatherSetting;
    private final ColorSetting lightningcolorSetting;
    private final SliderSetting lightningrateSetting;
    private final SliderSetting lightningrangeSetting;
    private final SliderSetting lightningforksSetting;
    private final SliderSetting lightningbrightnessSetting;
    private final SliderSetting thundervolumeSetting;
    private final BooleanSetting lightningskyflashSetting;
    private static AtmosphereModule atmosphereModule1;
    private static volatile float ratio1356;
    private static volatile float ratio1357;
    private float ratio1358;
    private float ratio1359;
    private final double[] coordArray10;
    private final float[] ratioArray95;
    private final float[] ratioArray96;
    private final float[] ratioArray97;
    private final float[] ratioArray98;
    private final float[] ratioArray99;
    private final float[] ratioArray100;
    private final float[] ratioArray101;
    private int count1086;
    private final double[] coordArray11;
    private final float[] ratioArray102;
    private final float[] ratioArray103;
    private int count1087;
    private final double[] coordArray12;
    private final float[] ratioArray104;
    private final float[] ratioArray105;
    private int count1088;
    private final MutableBlockPos mutableBlockPos3;
    private boolean enabled438;
    private float ratio1360;
    private float ratio1361;
    private float ratio1362;
    private float ratio1363;
    private float ratio1364;
    private long stamp406;
    private Object state537;
    private final AtmosphereLightning atmosphereLightning;
    private long stamp407;

    public AtmosphereModule() {
        super("atmosphere", "Atmosphere", ModuleCategory.VISUALS, "hud-eye", 0.0F, false);
        this.atmosphereBackend=new ChoiceSetting("renderer","Рендер атмосферы",List.of("SystemDLC","Legacy"),"SystemDLC");
        this.importedSettings=null;
        this.weatherSetting = (ChoiceSetting)this.addSetting(new ChoiceSetting("weather", "Weather", entries117, "Storm"));
        this.intensitySetting = (SliderSetting)this.addSetting(new SliderSetting("intensity", "Intensity", 100, 2400, 50, 1100, ""));
        this.windSetting = (SliderSetting)this.addSetting(new SliderSetting("wind", "Wind", 0, 100, 5, 40, "%"));
        this.splashesSetting = (BooleanSetting)this.addSetting(new BooleanSetting("splashes", "Splashes", true));
        this.settleSetting = (BooleanSetting)this.addSetting(new BooleanSetting("settle", "Snow cover", true));
        this.lightningSetting = (BooleanSetting)this.addSetting(new BooleanSetting("lightning", "Lightning", true));
        this.lightningallweatherSetting = (BooleanSetting)this.addSetting(new BooleanSetting("lightningallweather", "Lightning in all weather", false));
        this.lightningcolorSetting = (ColorSetting)this.addSetting(new ColorSetting("lightningcolor", "Lightning color", 8629503));
        this.lightningrateSetting = (SliderSetting)this.addSetting(new SliderSetting("lightningrate", "Strike frequency", 4, 90, 2, 26, "strikes/min"));
        this.lightningrangeSetting = (SliderSetting)this.addSetting(new SliderSetting("lightningrange", "Strike range", 32, 240, 8, 120, "blocks"));
        this.lightningforksSetting = (SliderSetting)this.addSetting(new SliderSetting("lightningforks", "Lightning forks", 0, 9, 1, 5, ""));
        this.lightningbrightnessSetting = (SliderSetting)this.addSetting(new SliderSetting("lightningbrightness", "Lightning brightness", 20, 200, 5, 100, "%"));
        this.thundervolumeSetting = (SliderSetting)this.addSetting(new SliderSetting("thundervolume", "Thunder volume", 0, 100, 5, 80, "%"));
        this.lightningskyflashSetting = (BooleanSetting)this.addSetting(new BooleanSetting("lightningskyflash", "Sky flash", true));
        this.coordArray10 = new double[7200];
        this.ratioArray95 = new float[2400];
        this.ratioArray96 = new float[2400];
        this.ratioArray97 = new float[2400];
        this.ratioArray98 = new float[2400];
        this.ratioArray99 = new float[2400];
        this.ratioArray100 = new float[2400];
        this.ratioArray101 = new float[2400];
        this.coordArray11 = new double[780];
        this.ratioArray102 = new float[260];
        this.ratioArray103 = new float[260];
        this.coordArray12 = new double[2100];
        this.ratioArray104 = new float[2100];
        this.ratioArray105 = new float[700];
        this.mutableBlockPos3 = new MutableBlockPos();
        this.ratio1364 = 1.0F;
        this.atmosphereLightning = new AtmosphereLightning();
        atmosphereModule1 = this;
        this.settleSetting.setVisibility(makeBooleanSupplier59(this));
        this.splashesSetting.setVisibility(makeBooleanSupplier60(this));
        BooleanSetting lightningallweatherSetting = this.lightningallweatherSetting;
        BooleanSetting lightningSetting = this.lightningSetting;
        Objects.requireNonNull(this.lightningSetting);
        lightningallweatherSetting.setVisibility(makeBooleanSupplier61(lightningSetting));
        Iterator it = List.of(
                this.lightningcolorSetting,
                this.lightningrateSetting,
                this.lightningrangeSetting,
                this.lightningforksSetting,
                this.lightningbrightnessSetting,
                this.thundervolumeSetting,
                this.lightningskyflashSetting
            )
            .iterator();

        while (it.hasNext()) {
            ((Setting)it.next()).setVisibility(makeBooleanSupplier62(this));
        }
        for(Setting<?> setting:List.copyOf(this.getSettings()))if(setting!=this.atmosphereBackend)
            setting.requireVisibility(()->!this.usesImportedAtmosphere());

    }

    private boolean usesImportedAtmosphere() { return false; }
    private static boolean atmosphereRouteReported;
    public static void renderImported() {

        AtmosphereModule module=ru.veylance.client.module.ModuleRegistry.INSTANCE==null?null:(AtmosphereModule)ru.veylance.client.module.ModuleRegistry.INSTANCE.getByClass(AtmosphereModule.class);
        if(module==null||!module.isEnabled()||!module.usesImportedAtmosphere())return;
        Minecraft mc=Minecraft.getInstance();
        if(mc.level==null)return;
        if(module.importedPipeline==null)module.importedPipeline=new ru.veylance.client.gui.imported.atmosphere.AtmospherePipeline();
        if(module.importedWorld!=mc.level) { module.importedPipeline.b();module.importedWorld=mc.level; }
        var camera=mc.gameRenderer.gameRenderState().levelRenderState.cameraRenderState;
        if(camera.initialized) {
            module.importedPipeline.a();
            module.importedPipeline.a(module.importedSettings,new org.joml.Matrix4f(camera.projectionMatrix));
        }
    }

    public static float compute197() {
        return active() ? ratio1356 : -1.0F;
    }

    public static float compute198() {
        return active() ? ratio1357 : -1.0F;
    }

    private static boolean active() {
        return atmosphereModule1 != null && atmosphereModule1.isEnabled() && !atmosphereModule1.usesImportedAtmosphere();
    }

    public boolean check296() {
        return this.isActive();
    }

    public boolean check299() {
        return this.isActive() && !this.usesImportedAtmosphere() && "Snow".equals(this.weatherSetting.getValue()) && this.settleSetting.getValue();
    }

    private boolean check298() {
        return this.lightningSetting.getValue() && ("Storm".equals(this.weatherSetting.getValue()) || this.lightningallweatherSetting.getValue());
    }

    public static boolean check297() {
        return active();
    }

    @Override
    protected void onDisable() {
        if(this.importedPipeline!=null) { this.importedPipeline.close();this.importedPipeline=null; }
        this.importedWorld=null;
        ratio1356 = -1.0F;
        ratio1357 = -1.0F;
        this.atmosphereLightning.clear();
    }

    @Override
    public void tick(Minecraft mc) {
        if(this.usesImportedAtmosphere()) { ratio1356=ratio1357=-1;return; }
        if (mc.level == null) {
            ratio1357 = -1.0F;
            ratio1356 = -1.0F;
        } else {
            String weatherValue = this.weatherSetting.getValue();
            float f = "Snow".equals(weatherValue) ? 0.6F : 1.0F;
            float f2 = "Storm".equals(weatherValue) ? 1.0F : 0.0F;
            float f3 = 1.0F - (float)Math.exp(-0.175F);
            this.ratio1358 = this.ratio1358 + (f - this.ratio1358) * f3;
            this.ratio1359 = this.ratio1359 + (f2 - this.ratio1359) * f3;
            if (Math.abs(this.ratio1358 - f) < 0.002F) {
                this.ratio1358 = f;
            }

            if (Math.abs(this.ratio1359 - f2) < 0.002F) {
                this.ratio1359 = f2;
            }

            ratio1356 = this.ratio1358;
            ratio1357 = this.ratio1359 * this.ratio1358;
        }
    }

    public void process273(LevelRenderContext levelRenderContext) {
        if(this.usesImportedAtmosphere())return;
        Minecraft minecraft = Minecraft.getInstance();
        long l = System.nanoTime();
        float f = this.stamp406 == 0L ? 0.016666668F : Math.min(0.05F, (float)(l - this.stamp406) / 1.0E9F);
        this.stamp406 = l;
        if (minecraft.level != this.state537) {
            this.state537 = minecraft.level;
            this.count1086 = this.count1087 = this.count1088 = 0;
            this.atmosphereLightning.clear();
        }

        if (minecraft.level != null) {
            Vec3 pos = levelRenderContext.levelState().cameraRenderState.pos;
            String weatherValue = this.weatherSetting.getValue();
            BlockPos pos2 = BlockPos.containing(pos);
            boolean flag = "Snow".equals(weatherValue);
            float f2 = this.isEnabled() ? Math.min(1.0F, this.ratio1358 / ("Snow".equals(weatherValue) ? 0.6F : 1.0F)) : 1.0F;
            boolean active = this.isActive();
            this.ratio1360 = this.ratio1360 + ((active ? f2 : 0.0F) - this.ratio1360) * (1.0F - (float)Math.exp(-f * 3.5F));
            if (flag != this.enabled438) {
                this.enabled438 = flag;
                this.count1086 = 0;
            }

            this.ratio1363 += f;
            float f3 = minecraft.level.getSkyDarken() / 11.0F;
            float f4 = minecraft.level.getBrightness(LightLayer.SKY, pos2) / 15.0F;
            float f5 = Mth.clamp(0.22F + 0.78F * (1.0F - f3) * (0.35F + 0.65F * f4), 0.15F, 1.0F);
            this.ratio1364 = this.ratio1364 + (f5 - this.ratio1364) * (1.0F - (float)Math.exp(-f * 4.0F));
            float f6 = this.isEnabled() ? this.ratio1359 : ("Storm".equals(weatherValue) ? 1.0F : 0.0F);
            float f7 = this.windSetting.getValue().intValue() / 100.0F;
            float f8 = f7 * (this.enabled438 ? 1.2F : 4.5F) * (1.0F + 0.8F * f6);
            float f9 = this.ratio1363 * 0.045F + Mth.sin(this.ratio1363 * 0.013F) * 2.0F;
            float f10 = 0.6F + 0.4F * Mth.sin(this.ratio1363 * 0.31F) * Mth.sin(this.ratio1363 * 0.17F + 1.3F);
            this.ratio1361 = Mth.cos(f9) * f8 * f10;
            this.ratio1362 = Mth.sin(f9) * f8 * f10;
            ThreadLocalRandom threadLocalRandom = ThreadLocalRandom.current();
            int i = Math.min(2400, Math.round(this.intensitySetting.getValue().intValue() * this.ratio1360 * (this.enabled438 ? 0.7F : 1.0F) * (1.0F + 0.3F * f6)));

            while (this.count1086 < i) {
                this.spawn(minecraft, this.count1086++, pos, threadLocalRandom, true);
            }

            if (this.count1086 > i) {
                this.count1086 = i;
            }

            this.update180(minecraft, pos, f, f7, threadLocalRandom);
            if (active && this.check298()) {
                AtmosphereLightning.Settings settings = new AtmosphereLightning.Settings(
                    this.lightningrateSetting.getValue(),
                    this.lightningrangeSetting.getValue(),
                    this.lightningforksSetting.getValue(),
                    this.lightningcolorSetting.getValue(),
                    this.lightningbrightnessSetting.getValue().intValue() / 100.0F,
                    this.thundervolumeSetting.getValue().intValue() / 100.0F,
                    this.lightningskyflashSetting.getValue()
                );
                this.atmosphereLightning.submit(levelRenderContext, minecraft.level, l, this.isEnabled(), settings, threadLocalRandom);
            } else {
                this.atmosphereLightning.clear();
            }

            this.update179(minecraft, pos, l, f6, threadLocalRandom);
            if (this.count1086 != 0 || this.count1087 != 0 || this.count1088 != 0) {
                Quaternionf orientation = levelRenderContext.levelState().cameraRenderState.orientation;
                Vector3f vector3f = new Vector3f(1.0F, 0.0F, 0.0F).rotate(orientation);
                Vector3f vector3f2 = new Vector3f(0.0F, 1.0F, 0.0F).rotate(orientation);
                if (this.enabled438) {
                    this.process269(levelRenderContext, pos, vector3f, vector3f2);
                } else {
                    this.process270(levelRenderContext, pos);
                    this.process271(levelRenderContext, pos, vector3f, vector3f2);
                }
            }
        }
    }

    private void update179(Minecraft mc, Vec3 vec, long l, float f, ThreadLocalRandom threadLocalRandom) {
        if (!this.isEnabled() || this.enabled438 || this.ratio1360 < 0.05F) {
            this.stamp407 = 0L;
        } else if (l >= this.stamp407) {
            this.stamp407 = l + (long)((0.08 + threadLocalRandom.nextFloat() * 0.22) * 1.0E9);
            double d = vec.x + (threadLocalRandom.nextDouble() - 0.5) * 16.0;
            double d2 = vec.z + (threadLocalRandom.nextDouble() - 0.5) * 16.0;
            int height = mc.level.getHeight(Types.MOTION_BLOCKING, Mth.floor(d), Mth.floor(d2));
            if (height > vec.y + 1.0) {
                mc.level
                    .playLocalSound(d, height, d2, SoundEvents.WEATHER_RAIN_ABOVE, SoundSource.WEATHER, 0.1F * this.ratio1360 * (1.0F + 0.5F * f), 0.5F, false);
            } else {
                mc.level
                    .playLocalSound(d, height, d2, SoundEvents.WEATHER_RAIN, SoundSource.WEATHER, 0.2F * this.ratio1360 * (1.0F + 0.5F * f), 1.0F, false);
            }
        }
    }

    private void spawn(Minecraft mc, int i, Vec3 vec, ThreadLocalRandom threadLocalRandom, boolean flag) {
        float obj = threadLocalRandom.nextFloat() * (float) (Math.PI * 2);
        float f = (float)Math.pow(threadLocalRandom.nextFloat(), 0.7) * 22.0F;
        double d = vec.x + Mth.cos(obj) * f;
        double d2 = vec.z + Mth.sin(obj) * f;
        float height = mc.level.getHeight(this.enabled438 ? Types.WORLD_SURFACE : Types.MOTION_BLOCKING, Mth.floor(d), Mth.floor(d2));
        double d3 = this.enabled438 ? Math.max(height, vec.y - 13.0) : height;
        double d4 = Math.max(vec.y + 15.6, height + 2.0F);
        this.coordArray10[i * 3] = d;
        this.coordArray10[i * 3 + 1] = flag ? d3 + threadLocalRandom.nextDouble() * (d4 + 10.4 - d3) : d4 + threadLocalRandom.nextDouble() * 26.0 * 0.4;
        this.coordArray10[i * 3 + 2] = d2;
        this.ratioArray97[i] = f / 22.0F;
        if (this.enabled438) {
            float obj2 = threadLocalRandom.nextFloat();
            this.ratioArray100[i] = obj2 * obj2;
            this.ratioArray101[i] = 0.0F;
            this.ratioArray95[i] = 0.64F + this.ratioArray100[i] * 1.05F + threadLocalRandom.nextFloat() * 0.48F;
        } else {
            this.ratioArray95[i] = 15.0F + threadLocalRandom.nextFloat() * 8.0F;
        }

        this.ratioArray96[i] = threadLocalRandom.nextFloat() * (float) (Math.PI * 2);
        this.ratioArray99[i] = (threadLocalRandom.nextFloat() * 2.0F - 1.0F) * 2.2F;
        this.ratioArray98[i] = height;
    }

    private void update180(Minecraft mc, Vec3 vec, float f, float f2, ThreadLocalRandom threadLocalRandom) {
        float obj = (float)((vec.x * 0.19 + vec.z * 0.13 + vec.y * 0.08) % (float) (Math.PI * 2)) - this.ratio1363 * 0.92F;
        float f3 = (float)((vec.z * 0.22 - vec.x * 0.09) % (float) (Math.PI * 2)) - this.ratio1363 * 0.61F;

        for (int i = 0; i < this.count1086; i++) {
            int obj2 = i * 3;
            double d = this.coordArray10[obj2];
            double d2 = this.coordArray10[obj2 + 1];
            double d3 = this.coordArray10[obj2 + 2];
            float f4 = this.ratio1361;
            float f5 = this.ratio1362;
            float f6 = this.ratioArray95[i];
            if (this.enabled438) {
                float obj3 = (float)(d - vec.x);
                float f7 = (float)(d2 - vec.y);
                float f8 = (float)(d3 - vec.z);
                float f9 = this.compute196(i);
                float f10 = 0.17F + 0.31F * this.ratioArray100[i];
                f4 += f2 * 0.8F * Mth.sin(obj + obj3 * 0.19F + f8 * 0.13F + f7 * 0.08F) + f10 * Mth.sin(f9);
                f5 += f2 * 0.6F * Mth.sin(f3 + f8 * 0.22F - obj3 * 0.09F) + f10 * 0.8F * Mth.cos(f9 + this.ratioArray99[i]);
                f6 *= 1.0F + 0.18F * Mth.sin(f9 * 1.27F + this.ratioArray96[i]);
                this.ratioArray101[i] = this.ratioArray101[i] + f;
            }

            this.coordArray10[obj2] = this.coordArray10[obj2] + f4 * f;
            this.coordArray10[obj2 + 1] = this.coordArray10[obj2 + 1] - f6 * f;
            this.coordArray10[obj2 + 2] = this.coordArray10[obj2 + 2] + f5 * f;
            double d4 = this.coordArray10[obj2] - vec.x;
            double d5 = this.coordArray10[obj2 + 2] - vec.z;
            boolean flag = d4 * d4 + d5 * d5 > 774.4000000000001;
            if (this.enabled438) {
                if (!flag
                    && this.coordArray10[obj2 + 1] >= vec.y - 26.0
                    && !this.check295(mc.level, d, d2, d3, this.coordArray10[obj2], this.coordArray10[obj2 + 1], this.coordArray10[obj2 + 2])) {
                    continue;
                }
            } else if (!flag) {
                if (this.coordArray10[obj2 + 1] > this.ratioArray98[i]) {
                    continue;
                }

                this.process272(i, threadLocalRandom);
            }

            this.spawn(mc, i, vec, threadLocalRandom, this.enabled438 && flag);
        }

        int obj4 = 0;

        for (int i3 = 0; i3 < this.count1087; i3++) {
            this.ratioArray102[i3] = this.ratioArray102[i3] + f;
            if (!(this.ratioArray102[i3] >= 0.42F)) {
                if (obj4 != i3) {
                    System.arraycopy(this.coordArray11, i3 * 3, this.coordArray11, obj4 * 3, 3);
                    this.ratioArray102[obj4] = this.ratioArray102[i3];
                    this.ratioArray103[obj4] = this.ratioArray103[i3];
                }

                obj4++;
            }
        }

        this.count1087 = obj4;
        int i2 = 0;

        for (int i4 = 0; i4 < this.count1088; i4++) {
            int obj5 = i4 * 3;
            this.ratioArray104[obj5 + 1] = this.ratioArray104[obj5 + 1] - 14.0F * f;
            this.coordArray12[obj5] = this.coordArray12[obj5] + this.ratioArray104[obj5] * f;
            this.coordArray12[obj5 + 1] = this.coordArray12[obj5 + 1] + this.ratioArray104[obj5 + 1] * f;
            this.coordArray12[obj5 + 2] = this.coordArray12[obj5 + 2] + this.ratioArray104[obj5 + 2] * f;
            if (!(this.coordArray12[obj5 + 1] < this.ratioArray105[i4])) {
                if (i2 != i4) {
                    System.arraycopy(this.coordArray12, obj5, this.coordArray12, i2 * 3, 3);
                    System.arraycopy(this.ratioArray104, obj5, this.ratioArray104, i2 * 3, 3);
                    this.ratioArray105[i2] = this.ratioArray105[i4];
                }

                i2++;
            }
        }

        this.count1088 = i2;
    }

    private boolean check295(ClientLevel level, double d, double d2, double d3, double d4, double d5, double d6) {
        int obj = Mth.floor(d4);
        int i = Mth.floor(d5);
        int i2 = Mth.floor(d6);
        return obj == Mth.floor(d) && i == Mth.floor(d2) && i2 == Mth.floor(d3) && level.getBlockState(this.mutableBlockPos3.set(obj, i, i2)).isAir()
            ? false
            : level.clip(new ClipContext(new Vec3(d, d2, d3), new Vec3(d4, d5, d6), Block.OUTLINE, Fluid.ANY, CollisionContext.empty()))
                    .getType()
                != Type.MISS;
    }

    private float compute196(int i) {
        return this.ratio1363 * (2.75F - this.ratioArray100[i] * 1.35F) + this.ratioArray96[i];
    }

    private void process272(int i, ThreadLocalRandom threadLocalRandom) {
        if (this.splashesSetting.getValue() && !(this.ratioArray97[i] > 0.75F)) {
            int obj = i * 3;
            double d = this.coordArray10[obj];
            double d2 = this.ratioArray98[i] + 0.02;
            double d3 = this.coordArray10[obj + 2];
            if (this.count1087 < 260) {
                this.coordArray11[this.count1087 * 3] = d;
                this.coordArray11[this.count1087 * 3 + 1] = d2;
                this.coordArray11[this.count1087 * 3 + 2] = d3;
                this.ratioArray103[this.count1087] = 0.7F + threadLocalRandom.nextFloat() * 0.6F;
                this.ratioArray102[this.count1087++] = 0.0F;
            }

            int obj2 = 2 + threadLocalRandom.nextInt(3);

            for (int i2 = 0; i2 < obj2 && this.count1088 < 700; i2++) {
                float obj3 = threadLocalRandom.nextFloat() * (float) (Math.PI * 2);
                float f = 0.6F + threadLocalRandom.nextFloat() * 1.2F;
                int i3 = this.count1088 * 3;
                this.coordArray12[i3] = d;
                this.coordArray12[i3 + 1] = d2 + 0.01;
                this.coordArray12[i3 + 2] = d3;
                this.ratioArray104[i3] = Mth.cos(obj3) * f;
                this.ratioArray104[i3 + 1] = 1.4F + threadLocalRandom.nextFloat() * 1.6F;
                this.ratioArray104[i3 + 2] = Mth.sin(obj3) * f;
                this.ratioArray105[this.count1088++] = (float)d2 - 0.01F;
            }
        }
    }

    private int blendColor18(int i) {
        return RenderColors.mix(1712688, i, this.ratio1364);
    }

    private void process270(LevelRenderContext levelRenderContext, Vec3 vec) {
        float[] obj = new float[this.count1086 * 12];
        float[] floats = new float[this.count1086 * 8];
        int[] ints = new int[this.count1086 * 4];
        int i = 0;
        int i2 = this.blendColor18(14083322);

        for (int i3 = 0; i3 < this.count1086; i3++) {
            int obj2 = i3 * 3;
            float f = (float)(this.coordArray10[obj2] - vec.x);
            float f2 = (float)(this.coordArray10[obj2 + 1] - vec.y);
            float f3 = (float)(this.coordArray10[obj2 + 2] - vec.z);
            float f4 = 1.0F - this.ratioArray97[i3];
            float f5 = this.ratioArray95[i3] * (0.035F + 0.03F * f4);
            float f6 = -this.ratio1361;
            float f7 = this.ratioArray95[i3];
            float f8 = -this.ratio1362;
            float f9 = (float)Math.sqrt(f6 * f6 + f7 * f7 + f8 * f8);
            float f10 = f6 / f9 * f5;
            float f11 = f7 / f9 * f5;
            float f12 = f8 / f9 * f5;
            float f13 = f11 * f3 - f12 * f2;
            float f14 = f12 * f - f10 * f3;
            float f15 = f10 * f2 - f11 * f;
            float f16 = (float)Math.sqrt(f13 * f13 + f14 * f14 + f15 * f15);
            if (!(f16 < 1.0E-6F)) {
                float obj3 = 0.006F + 0.01F * f4;
                float f18 = f13 * (obj3 / f16);
                float f19 = f14 * (obj3 / f16);
                float f20 = f15 * (obj3 / f16);
                int i4 = RenderColors.withOpacity(this.ratio1360 * (0.22F + 0.45F * f4) * (0.6F + 0.4F * this.ratio1364), i2);

                for (int i5 = 0; i5 < 4; i5++) {
                    float obj4 = i5 != 1 && i5 != 2 ? 0.0F : 1.0F;
                    float f17 = i5 >= 2 ? 1.0F : -1.0F;
                    obj[i * 3] = f + f10 * obj4 + f18 * f17;
                    obj[i * 3 + 1] = f2 + f11 * obj4 + f19 * f17;
                    obj[i * 3 + 2] = f3 + f12 * obj4 + f20 * f17;
                    floats[i * 2] = obj4;
                    floats[i * 2 + 1] = f17 > 0.0F ? 1.0F : 0.0F;
                    ints[i++] = i4;
                }
            }
        }

        ClientRenderTypes.submitQuads(levelRenderContext.submitNodeCollector(), levelRenderContext.poseStack(), renderType1, obj, floats, ints, 0, i);
    }

    private void process271(LevelRenderContext levelRenderContext, Vec3 vec, Vector3f vector3f, Vector3f vector3f2) {
        if (this.count1087 != 0 || this.count1088 != 0) {
            int obj = this.count1087 * 14 * 4 * 2;
            float[] floats = new float[obj * 3];
            float[] floats2 = new float[obj * 2];
            int[] ints = new int[obj];
            float[] floats3 = new float[42];
            int i = 0;
            int i2 = this.blendColor18(15134975);

            for (int i3 = 0; i3 < this.count1087; i3++) {
                float obj2 = this.ratioArray102[i3] / 0.42F;
                float f = 1.0F - (1.0F - obj2) * (1.0F - obj2);

                for (int i4 = 0; i4 < 2; i4++) {
                    float obj3 = (0.03F + (i4 == 0 ? 0.2F : 0.11F) * f) * this.ratioArray103[i3];
                    float f2 = this.ratio1360 * (1.0F - obj2) * (i4 == 0 ? 0.5F : 0.28F) * (0.5F + 0.5F * this.ratio1364);
                    if (!(f2 < 0.01F)) {
                        for (int i5 = 0; i5 < 14; i5++) {
                            float obj4 = i5 * (float) (Math.PI * 2) / 14.0F;
                            floats3[i5 * 3] = (float)(this.coordArray11[i3 * 3] - vec.x) + Mth.cos(obj4) * obj3;
                            floats3[i5 * 3 + 1] = (float)(this.coordArray11[i3 * 3 + 1] - vec.y) + (i4 == 0 ? 0.0F : 0.01F);
                            floats3[i5 * 3 + 2] = (float)(this.coordArray11[i3 * 3 + 2] - vec.z) + Mth.sin(obj4) * obj3;
                        }

                        i = TrailMeshBuilder.loop(floats, floats2, ints, i, floats3, 14, 0.007F, RenderColors.withOpacity(f2, i2));
                    }
                }
            }

            ClientRenderTypes.submitQuads(levelRenderContext.submitNodeCollector(), levelRenderContext.poseStack(), ClientRenderTypes.line(), floats, floats2, ints, 0, i);
            if (this.count1088 != 0) {
                float[] obj6 = new float[this.count1088 * 12];
                float[] floats4 = new float[this.count1088 * 8];
                int[] ints2 = new int[this.count1088 * 4];
                int i8 = 0;
                int i9 = RenderColors.withOpacity(this.ratio1360 * 0.65F * (0.5F + 0.5F * this.ratio1364), this.blendColor18(15397631));

                for (int i10 = 0; i10 < this.count1088; i10++) {
                    float obj7 = (float)(this.coordArray12[i10 * 3] - vec.x);
                    float f4 = (float)(this.coordArray12[i10 * 3 + 1] - vec.y);
                    float f3 = (float)(this.coordArray12[i10 * 3 + 2] - vec.z);

                    for (int i6 = 0; i6 < 4; i6++) {
                        int obj5 = i6 != 1 && i6 != 2 ? -1 : 1;
                        int i7 = i6 >= 2 ? 1 : -1;
                        obj6[i8 * 3] = obj7 + (vector3f.x * obj5 + vector3f2.x * i7) * 0.018F;
                        obj6[i8 * 3 + 1] = f4 + (vector3f.y * obj5 + vector3f2.y * i7) * 0.018F;
                        obj6[i8 * 3 + 2] = f3 + (vector3f.z * obj5 + vector3f2.z * i7) * 0.018F;
                        floats4[i8 * 2] = obj5 > 0 ? 1.0F : 0.0F;
                        floats4[i8 * 2 + 1] = i7 > 0 ? 0.0F : 1.0F;
                        ints2[i8++] = i9;
                    }
                }

                ClientRenderTypes.submitQuads(levelRenderContext.submitNodeCollector(), levelRenderContext.poseStack(), renderType5, obj6, floats4, ints2, 0, i8);
            }
        }
    }

    private void process269(LevelRenderContext levelRenderContext, Vec3 vec, Vector3f vector3f, Vector3f vector3f2) {
        float[] obj = new float[this.count1086 * 12];
        float[] floats = new float[this.count1086 * 8];
        int[] ints = new int[this.count1086 * 4];
        int i = 0;
        int i2 = this.blendColor18(15856887);

        for (int i3 = 0; i3 < this.count1086; i3++) {
            int obj2 = i3 * 3;
            float f = (float)(this.coordArray10[obj2] - vec.x);
            float f2 = (float)(this.coordArray10[obj2 + 1] - vec.y);
            float f3 = (float)(this.coordArray10[obj2 + 2] - vec.z);
            float f4 = (float)Math.sqrt(f * f + f2 * f2 + f3 * f3);
            float f5 = Mth.clamp((f4 - 0.42F) / 1.25F, 0.0F, 1.0F)
                * Mth.clamp((31.0F - f4) / 9.0F, 0.0F, 1.0F)
                * Mth.clamp(this.ratioArray101[i3] / 0.36F, 0.0F, 1.0F);
            if (!(f5 < 0.01F)) {
                float obj3 = 0.024F + 0.065F * this.ratioArray100[i3];
                float f6 = this.compute196(i3);
                float f7 = 0.36F + 0.64F * Math.abs(Mth.cos(f6));
                int i4 = RenderColors.withOpacity(this.ratio1360 * f5 * (0.64F + 0.3F * this.ratioArray100[i3]) * (0.55F + 0.45F * this.ratio1364), i2);
                float f8 = this.ratio1363 * this.ratioArray99[i3] * 0.68F + this.ratioArray96[i3] + 0.32F * Mth.sin(f6);
                float f9 = Mth.cos(f8);
                float f10 = Mth.sin(f8);
                int i5 = 2 + 2 * (int)(4.0F * this.ratioArray96[i3] / (float) (Math.PI * 2));

                for (int i6 = 0; i6 < 4; i6++) {
                    float obj4 = i6 != 1 && i6 != 2 ? -1.0F : 1.0F;
                    float f11 = i6 >= 2 ? 1.0F : -1.0F;
                    float f12 = obj4 * f9 - f11 * f7 * f10;
                    float f13 = obj4 * f10 + f11 * f7 * f9;
                    obj[i * 3] = f + (vector3f.x * f12 + vector3f2.x * f13) * obj3;
                    obj[i * 3 + 1] = f2 + (vector3f.y * f12 + vector3f2.y * f13) * obj3;
                    obj[i * 3 + 2] = f3 + (vector3f.z * f12 + vector3f2.z * f13) * obj3;
                    floats[i * 2] = i5 + (obj4 > 0.0F ? 1 : 0);
                    floats[i * 2 + 1] = f11 > 0.0F ? 0.0F : 1.0F;
                    ints[i++] = i4;
                }
            }
        }

        ClientRenderTypes.submitQuads(levelRenderContext.submitNodeCollector(), levelRenderContext.poseStack(), renderType5, obj, floats, ints, 0, i);
    }

    private boolean lmb_new_1() {
        return !"Snow".equals(this.weatherSetting.getValue());
    }

    private boolean lmb_new_0() {
        return "Snow".equals(this.weatherSetting.getValue());
    }

    public static BooleanSupplier makeBooleanSupplier59(AtmosphereModule atmosphereModule) {
        return () -> AtmosphereModule.readValue26(atmosphereModule);
    }

    public static BooleanSupplier makeBooleanSupplier60(AtmosphereModule atmosphereModule) {
        return () -> AtmosphereModule.readValue27(atmosphereModule);
    }

    public static BooleanSupplier makeBooleanSupplier61(BooleanSetting booleanSetting) {
        return () -> (Boolean)booleanSetting.getValue();
    }

    public static BooleanSupplier makeBooleanSupplier62(AtmosphereModule atmosphereModule) {
        return () -> AtmosphereModule.readValue28(atmosphereModule);
    }

    public static boolean readValue26(AtmosphereModule atmosphereModule) {
        return atmosphereModule.lmb_new_0();
    }

    public static boolean readValue27(AtmosphereModule atmosphereModule) {
        return atmosphereModule.lmb_new_1();
    }

    public static boolean readValue28(AtmosphereModule atmosphereModule) {
        return atmosphereModule.check298();
    }

    static {
        RenderType obj = ClientRenderTypes.type("rain_drop", false, false);
        renderType1 = obj;
        RenderType renderType = ClientRenderTypes.type("snow_crystal", false, false);
        renderType5 = renderType;
        List list = List.of("Storm", "Rain", "Snow");
        entries117 = list;
        float f = -1.0F;
        ratio1356 = f;
        float f2 = -1.0F;
        ratio1357 = f2;
    }

}
