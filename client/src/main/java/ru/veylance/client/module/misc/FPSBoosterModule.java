package ru.veylance.client.module.misc;
import ru.veylance.client.module.BooleanSetting;
import ru.veylance.client.module.ChoiceSetting;
import ru.veylance.client.module.ClientModule;
import ru.veylance.client.util.EntityOcclusionCuller;
import ru.veylance.client.module.ModuleCategory;
import ru.veylance.client.module.Setting;
import ru.veylance.client.module.SliderSetting;
import ru.veylance.client.util.WindowsCpuTuning;
import ru.veylance.client.util.WindowsGpuTuning;

import java.util.List;
import java.util.Objects;
import java.util.function.BooleanSupplier;
import net.minecraft.client.CloudStatus;
import net.minecraft.client.GraphicsPreset;
import net.minecraft.client.Minecraft;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.Options;
import net.minecraft.client.particle.Particle;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ParticleStatus;
import net.minecraft.world.entity.Avatar;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.Leashable;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import zako.opt.ZakoOptConfig;
import zako.opt.block.Terrain;
import zako.opt.feature.Features;

public final class FPSBoosterModule extends ClientModule {
    private static FPSBoosterModule fPSBoosterModule1;
    private final ChoiceSetting choiceSetting5 = (ChoiceSetting)this.resolveSetting(
        new ChoiceSetting("preset", "Boost preset", List.of("Balanced", "Ultra (2x)", "Max (Potato)", "Custom"), "Balanced")
    );
    private final BooleanSetting booleanSetting4 = (BooleanSetting)this.resolveSetting(new BooleanSetting("cullleaves", "Cull inner leaves", true));
    private final BooleanSetting booleanSetting5 = (BooleanSetting)this.resolveSetting(new BooleanSetting("skipshadows", "Skip entity shadows", true));
    private final ChoiceSetting choiceSetting6 = (ChoiceSetting)this.resolveSetting(new ChoiceSetting("smartanims", "Smart animations", List.of("Off", "Reduced", "Paused"), "Reduced"));
    private final ChoiceSetting choiceSetting7 = (ChoiceSetting)this.resolveSetting(new ChoiceSetting("uiblur", "UI blur", List.of("Full", "Reduced", "Off"), "Reduced"));
    private final BooleanSetting booleanSetting6 = (BooleanSetting)this.resolveSetting(new BooleanSetting("skipclouds", "Hide clouds", false));
    private final BooleanSetting booleanSetting7 = (BooleanSetting)this.resolveSetting(new BooleanSetting("skipweather", "Hide weather", false));
    private final BooleanSetting booleanSetting8 = (BooleanSetting)this.resolveSetting(new BooleanSetting("zakoboost", "Aggressive LODs", true));
    private final BooleanSetting booleanSetting9 = (BooleanSetting)this.resolveSetting(new BooleanSetting("occlusion", "Skip hidden entities", true));
    private final BooleanSetting booleanSetting10 = (BooleanSetting)this.resolveSetting(new BooleanSetting("distance", "Distance culling", true));
    private final SliderSetting sliderSetting5 = (SliderSetting)this.resolveSetting(new SliderSetting("entitydistance", "Entity distance", 16, 128, 4, 48, "blocks"));
    private final SliderSetting sliderSetting6 = (SliderSetting)this.resolveSetting(new SliderSetting("blockentitydistance", "Block entity distance", 8, 64, 4, 32, "blocks"));
    private final SliderSetting sliderSetting7 = (SliderSetting)this.resolveSetting(new SliderSetting("particledistance", "Particle distance", 8, 64, 4, 24, "blocks"));
    private final SliderSetting sliderSetting8 = (SliderSetting)this.resolveSetting(new SliderSetting("particlebudget", "Particles per tick", 20, 2000, 20, 180, ""));
    private final BooleanSetting booleanSetting11 = (BooleanSetting)this.resolveSetting(new BooleanSetting("nothrottle", "No power saving", true));
    private final ChoiceSetting choiceSetting8 = (ChoiceSetting)this.resolveSetting(
        new ChoiceSetting("priority", "Priority", List.of("Normal", "Above normal", "High priority"), "Above normal")
    );
    private final BooleanSetting booleanSetting12 = (BooleanSetting)this.resolveSetting(new BooleanSetting("gpupriority", "GPU priority", true));
    private final BooleanSetting booleanSetting13 = (BooleanSetting)this.resolveSetting(new BooleanSetting("fastcard", "High-performance GPU", true));
    private final BooleanSetting booleanSetting14 = (BooleanSetting)this.resolveSetting(new BooleanSetting("rendercore", "Own core for rendering", false));
    private final BooleanSetting booleanSetting15 = (BooleanSetting)this.resolveSetting(new BooleanSetting("strongcores", "Strong cores only", false));
    private final ChoiceSetting choiceSetting9 = (ChoiceSetting)this.resolveSetting(
        new ChoiceSetting("gametuning", "Minecraft settings", List.of("Preset", "Off", "Low", "Medium", "High", "Auto"), "Preset")
    );
    private final SliderSetting sliderSetting9 = (SliderSetting)this.resolveSetting(new SliderSetting("targetfps", "Target FPS", 30, 360, 10, 140, "fps"));
    private static volatile boolean enabled231;
    private static volatile boolean enabled232;
    private static volatile boolean enabled233;
    private static volatile boolean enabled234;
    private static volatile double coord186 = 2304.0;
    private static volatile double coord187 = 784.0;
    private static volatile double coord188 = 1024.0;
    private static volatile double coord189 = 576.0;
    private static volatile int count775 = 180;
    private static volatile boolean enabled235;
    private static volatile boolean enabled236;
    private static volatile boolean enabled237;
    private static volatile int count776;
    private static volatile int count777;
    private static int count778;
    private static int count779 = -1;
    private static int count780;
    private boolean enabled238;
    private boolean enabled239;
    private int count781;
    private boolean enabled240;
    private int count782;
    private int count783;
    private int count784;
    private boolean enabled241;
    private int count785;
    private static final int[] countArray34;
    private static final int[] countArray35;
    private static final int count786 = 1;
    private static final int count787 = 3;
    private static final int count788 = 5;
    private int count789 = -1;
    private int count790;
    private long stamp206;
    private long stamp207;
    private long stamp208;
    private long stamp209;
    private String label343 = "";
    private Object[] stateArray2;
    private boolean enabled242 = true;
    private boolean enabled243;

    public FPSBoosterModule() {
        super("fpsbooster", "FPSBooster", ModuleCategory.MISC, "hud-boot", 0.0F, true);
        BooleanSupplier booleanSupplier = makeBooleanSupplier69(this);
        this.booleanSetting4.setVisibility(booleanSupplier);
        this.booleanSetting5.setVisibility(booleanSupplier);
        this.choiceSetting6.setVisibility(booleanSupplier);
        this.choiceSetting7.setVisibility(booleanSupplier);
        this.booleanSetting6.setVisibility(booleanSupplier);
        this.booleanSetting7.setVisibility(booleanSupplier);
        this.booleanSetting8.setVisibility(booleanSupplier);
        this.booleanSetting9.setVisibility(booleanSupplier);
        this.booleanSetting10.setVisibility(booleanSupplier);
        this.sliderSetting5.setVisibility(makeBooleanSupplier70(this, booleanSupplier));
        this.sliderSetting6.setVisibility(makeBooleanSupplier71(this, booleanSupplier));
        this.sliderSetting7.setVisibility(makeBooleanSupplier72(this, booleanSupplier));
        this.sliderSetting8.setVisibility(makeBooleanSupplier73(this, booleanSupplier));
        this.booleanSetting11.setVisibility(booleanSupplier);
        this.choiceSetting8.setVisibility(booleanSupplier);
        this.booleanSetting12.setVisibility(booleanSupplier);
        this.booleanSetting13.setVisibility(booleanSupplier);
        this.booleanSetting14.setVisibility(booleanSupplier);
        this.booleanSetting15.setVisibility(booleanSupplier);
        this.sliderSetting9.setVisibility(makeBooleanSupplier74(this));
        fPSBoosterModule1 = this;
    }

    private Setting resolveSetting(Setting setting) {
        this.addSetting(setting);
        setting.setChangeListener(makeRunnable362(this));
        return setting;
    }

    @Override
    protected void onEnable() {
        this.enabled242 = true;
    }

    @Override
    protected void onDisable() {
        boolean obj = enabled232;
        process185();
        if (this.enabled243) {
            this.enabled243 = false;
            WindowsCpuTuning.reset();
            WindowsGpuTuning.reset();
            EntityOcclusionCuller.reset();
            this.process187();
            this.update93(Minecraft.getInstance());
            if (obj) {
                process186();
            }
        }
    }

    private static void process185() {
        enabled231 = false;
        enabled232 = false;
        enabled233 = false;
        enabled234 = false;
        enabled235 = false;
        enabled236 = false;
        enabled237 = false;
        count776 = 0;
        count777 = 0;
    }

    private static void process186() {
        try {
            if (Minecraft.getInstance().level != null) {
                Terrain.rebuild();
            }
        } catch (Throwable err) {
        }
    }

    private void process189() {
        if (!this.enabled238) {
            this.enabled238 = true;
            this.enabled239 = Features.ENTITY_ANIM_FREEZE.value;
            this.count781 = Features.ENTITY_ANIM_FREEZE.distance;
            this.enabled240 = Features.ITEM_SINGLE_COPY.value;
            this.count782 = Features.ENTITY_LOD.distance;
            this.count783 = Features.PLAYER_LOD.distance;
            this.count784 = Features.ITEM_LOD.distance;
            this.enabled241 = Features.ITEM_LOD.held;
            this.count785 = Features.SPAWNER_CULL.distance;
        }
    }

    private void process187() {
        if (this.enabled238) {
            Features.ENTITY_ANIM_FREEZE.value = this.enabled239;
            Features.ENTITY_ANIM_FREEZE.distance = this.count781;
            Features.ITEM_SINGLE_COPY.value = this.enabled240;
            Features.ENTITY_LOD.distance = this.count782;
            Features.PLAYER_LOD.distance = this.count783;
            Features.ITEM_LOD.distance = this.count784;
            Features.ITEM_LOD.held = this.enabled241;
            Features.SPAWNER_CULL.distance = this.count785;
            Features.RENDER_SCALE.value = false;
            ZakoOptConfig.refresh();
        }
    }

    private void update92(Minecraft mc) {
        this.process189();
        String str = this.choiceSetting5.getValue();
        boolean flag;
        boolean flag2;
        byte b;
        byte b2;
        boolean flag3;
        boolean flag4;
        boolean flag5;
        boolean flag6;
        double d;
        double d2;
        double d3;
        double d4;
        int i;
        int i2;
        switch (str) {
            case "Ultra (2x)":
                flag = true;
                flag2 = true;
                b = 2;
                b2 = 2;
                flag3 = true;
                flag4 = true;
                flag5 = true;
                flag6 = true;
                d = 32.0;
                d2 = 20.0;
                d3 = 20.0;
                d4 = 16.0;
                i = 60;
                i2 = 2;
                break;
            case "Max (Potato)":
                flag = true;
                flag2 = true;
                b = 2;
                b2 = 2;
                flag3 = true;
                flag4 = true;
                flag5 = true;
                flag6 = true;
                d = 24.0;
                d2 = 14.0;
                d3 = 14.0;
                d4 = 10.0;
                i = 20;
                i2 = 3;
                break;
            case "Custom":
                flag = this.booleanSetting4.getValue();
                flag2 = this.booleanSetting5.getValue();
                String str2 = this.choiceSetting6.getValue();

                b = switch (str2) {
                    case "Paused" -> 2;
                    case "Reduced" -> 1;
                    default -> 0;
                };
                str2 = this.choiceSetting7.getValue();

                b2 = switch (str2) {
                    case "Off" -> 2;
                    case "Reduced" -> 1;
                    default -> 0;
                };
                flag3 = this.booleanSetting6.getValue();
                flag4 = this.booleanSetting7.getValue();
                flag5 = this.booleanSetting9.getValue();
                flag6 = this.booleanSetting10.getValue();
                d = this.sliderSetting5.getValue().intValue();
                d2 = Math.min(d, 24.0);
                d3 = this.sliderSetting6.getValue().intValue();
                d4 = this.sliderSetting7.getValue().intValue();
                i = Math.round(this.sliderSetting8.getValue().intValue());
                i2 = this.booleanSetting8.getValue() ? 2 : 0;
                break;
            default:
                flag = true;
                flag2 = true;
                b = 1;
                b2 = 1;
                flag3 = false;
                flag4 = false;
                flag5 = true;
                flag6 = true;
                d = 48.0;
                d2 = 28.0;
                d3 = 32.0;
                d4 = 24.0;
                i = 180;
                i2 = 1;
        }

        boolean obj = this.enabled243 && enabled232 != flag;
        enabled231 = true;
        enabled232 = flag;
        enabled233 = flag5;
        enabled234 = flag6;
        coord186 = d * d;
        coord187 = d2 * d2;
        coord188 = d3 * d3;
        coord189 = d4 * d4;
        count775 = i;
        enabled235 = flag2;
        enabled236 = flag3;
        enabled237 = flag4;
        count776 = b;
        count777 = b2;
        if (!flag5) {
            EntityOcclusionCuller.reset();
        }

        if (i2 == 0) {
            Features.ENTITY_ANIM_FREEZE.value = this.enabled239;
            Features.ENTITY_ANIM_FREEZE.distance = this.count781;
            Features.ITEM_SINGLE_COPY.value = this.enabled240;
            Features.ENTITY_LOD.distance = this.count782;
            Features.PLAYER_LOD.distance = this.count783;
            Features.ITEM_LOD.distance = this.count784;
            Features.ITEM_LOD.held = this.enabled241;
            Features.SPAWNER_CULL.distance = this.count785;
        } else if (i2 == 1) {
            Features.ENTITY_ANIM_FREEZE.value = true;
            Features.ENTITY_ANIM_FREEZE.distance = 18;
            Features.ITEM_SINGLE_COPY.value = true;
            Features.ENTITY_LOD.distance = 22;
            Features.PLAYER_LOD.distance = 28;
            Features.ITEM_LOD.distance = 6;
            Features.ITEM_LOD.held = false;
            Features.SPAWNER_CULL.distance = 10;
        } else if (i2 == 2) {
            Features.ENTITY_ANIM_FREEZE.value = true;
            Features.ENTITY_ANIM_FREEZE.distance = 10;
            Features.ITEM_SINGLE_COPY.value = true;
            Features.ENTITY_LOD.distance = 16;
            Features.PLAYER_LOD.distance = 20;
            Features.ITEM_LOD.distance = 4;
            Features.ITEM_LOD.held = true;
            Features.SPAWNER_CULL.distance = 6;
        } else {
            Features.ENTITY_ANIM_FREEZE.value = true;
            Features.ENTITY_ANIM_FREEZE.distance = 6;
            Features.ITEM_SINGLE_COPY.value = true;
            Features.ENTITY_LOD.distance = 10;
            Features.PLAYER_LOD.distance = 14;
            Features.ITEM_LOD.distance = 4;
            Features.ITEM_LOD.held = true;
            Features.SPAWNER_CULL.distance = 4;
        }

        Features.RENDER_SCALE.value = false;
        ZakoOptConfig.refresh();
        if (obj) {
            process186();
        }

        boolean obj4 = "Custom".equals(str);
        boolean flag10 = !obj4 || this.booleanSetting11.getValue();
        boolean flag11 = !obj4 || this.booleanSetting12.getValue();
        boolean flag7 = !obj4 || this.booleanSetting13.getValue();
        boolean flag8 = obj4 && this.booleanSetting14.getValue();
        boolean flag9 = obj4 && this.booleanSetting15.getValue();
        byte b3;
        if (!obj4) {
            b3 = 1;
        } else {
            String obj3 = this.choiceSetting8.getValue();
            switch (obj3) {
                case "High priority":
                    b3 = 2;
                    break;
                case "Normal":
                    b3 = 0;
                    break;
                default:
                    b3 = 1;
            }
        }

        byte obj2 = b3;
        if (WindowsCpuTuning.isAvailable()) {
            WindowsCpuTuning.apply(flag9, flag8, flag10, obj2);
        }

        if (WindowsGpuTuning.isAvailable()) {
            WindowsGpuTuning.apply(flag11, flag7);
        }

        this.enabled243 = true;
        this.update95(mc);
    }

    @Override
    public void tick(Minecraft mc) {
        if (this.isEnabled()) {
            EntityOcclusionCuller.beginFrame();
            if (!this.enabled242 && this.enabled243) {
                this.update95(mc);
            } else {
                this.enabled242 = false;
                this.update92(mc);
            }
        } else if (enabled231 || this.enabled243) {
            this.onDisable();
        }
    }

    private void update94(Minecraft mc) {
        if (this.stateArray2 == null) {
            Options options = mc.options;
            this.stateArray2 = new Object[]{
                options.renderDistance().get(),
                options.simulationDistance().get(),
                options.graphicsPreset().get(),
                options.cloudStatus().get(),
                options.particles().get(),
                options.entityShadows().get(),
                options.biomeBlendRadius().get(),
                options.entityDistanceScaling().get(),
                options.ambientOcclusion().get(),
                options.mipmapLevels().get()
            };
        }
    }

    private void update91(Minecraft mc, String str) {
        if (str.equals("Custom")) {
            this.update93(mc);
        } else {
            String obj = "preset:" + str;
            if (!obj.equals(this.label343)) {
                this.update94(mc);
                this.label343 = obj;
                this.count789 = -1;
                Options options = mc.options;
                int i = (Integer)this.stateArray2[0];
                int i2 = (Integer)this.stateArray2[1];
                GraphicsPreset graphicsPreset2 = (GraphicsPreset)this.stateArray2[2];
                double d = (Double)this.stateArray2[7];
                boolean flag = (Boolean)this.stateArray2[8];
                int i3 = (Integer)this.stateArray2[9];
                switch (str) {
                    case "Ultra (2x)":
                        process188(options.renderDistance(), Math.min(i, 8));
                        process188(options.simulationDistance(), Math.min(i2, 5));
                        process188(options.graphicsPreset(), GraphicsPreset.FAST);
                        process188(options.cloudStatus(), CloudStatus.OFF);
                        process188(options.particles(), ParticleStatus.MINIMAL);
                        process188(options.entityShadows(), false);
                        process188(options.biomeBlendRadius(), 0);
                        process188(options.entityDistanceScaling(), Math.min(d, 0.5));
                        process188(options.ambientOcclusion(), flag);
                        process188(options.mipmapLevels(), Math.min(i3, 1));
                        break;
                    case "Max (Potato)":
                        process188(options.renderDistance(), Math.min(i, 6));
                        process188(options.simulationDistance(), Math.min(i2, 5));
                        process188(options.graphicsPreset(), GraphicsPreset.FAST);
                        process188(options.cloudStatus(), CloudStatus.OFF);
                        process188(options.particles(), ParticleStatus.MINIMAL);
                        process188(options.entityShadows(), false);
                        process188(options.biomeBlendRadius(), 0);
                        process188(options.entityDistanceScaling(), Math.min(d, 0.5));
                        process188(options.ambientOcclusion(), false);
                        process188(options.mipmapLevels(), 0);
                        break;
                    default:
                        process188(options.renderDistance(), i);
                        process188(options.simulationDistance(), Math.min(i2, 6));
                        process188(options.graphicsPreset(), graphicsPreset2);
                        process188(options.cloudStatus(), CloudStatus.FAST);
                        process188(options.particles(), ParticleStatus.DECREASED);
                        process188(options.entityShadows(), false);
                        process188(options.biomeBlendRadius(), 0);
                        process188(options.entityDistanceScaling(), Math.min(d, 0.75));
                        process188(options.ambientOcclusion(), flag);
                        process188(options.mipmapLevels(), i3);
                }

                options.save();
            }
        }
    }

    private void update90(Minecraft mc, int i) {
        this.update94(mc);
        int i2 = Math.max(0, Math.min(countArray34.length - 1, i));
        if (i2 != this.count789 || !"level".equals(this.label343)) {
            this.count789 = i2;
            this.label343 = "level";
            Options options = mc.options;
            process188(options.renderDistance(), countArray34[i2]);
            process188(options.simulationDistance(), countArray35[i2]);
            process188(options.graphicsPreset(), i2 <= 2 ? GraphicsPreset.FAST : GraphicsPreset.FANCY);
            process188(options.cloudStatus(), i2 <= 2 ? CloudStatus.OFF : (i2 <= 4 ? CloudStatus.FAST : CloudStatus.FANCY));
            process188(options.particles(), i2 <= 1 ? ParticleStatus.MINIMAL : (i2 <= 3 ? ParticleStatus.DECREASED : ParticleStatus.ALL));
            process188(options.entityShadows(), i2 > 2);
            process188(options.biomeBlendRadius(), i2 <= 1 ? 0 : (i2 <= 3 ? 1 : 2));
            process188(options.entityDistanceScaling(), i2 <= 1 ? 0.75 : 1.0);
            process188(options.ambientOcclusion(), i2 > 0);
            process188(options.mipmapLevels(), i2 <= 1 ? 0 : (i2 <= 2 ? 1 : (Integer)this.stateArray2[9]));
            options.save();
            this.stamp208 = System.currentTimeMillis() + 8000L;
            this.stamp206 = this.count790 = 0;
            this.stamp209 = 0L;
        }
    }

    private static void process188(OptionInstance optionInstance, Object obj) {
        if (!Objects.equals(optionInstance.get(), obj)) {
            optionInstance.set(obj);
        }
    }

    private void update93(Minecraft mc) {
        if (this.stateArray2 != null) {
            Options options = mc.options;
            process188(options.renderDistance(), (Integer)this.stateArray2[0]);
            process188(options.simulationDistance(), (Integer)this.stateArray2[1]);
            process188(options.graphicsPreset(), (GraphicsPreset)this.stateArray2[2]);
            process188(options.cloudStatus(), (CloudStatus)this.stateArray2[3]);
            process188(options.particles(), (ParticleStatus)this.stateArray2[4]);
            process188(options.entityShadows(), (Boolean)this.stateArray2[5]);
            process188(options.biomeBlendRadius(), (Integer)this.stateArray2[6]);
            process188(options.entityDistanceScaling(), (Double)this.stateArray2[7]);
            process188(options.ambientOcclusion(), (Boolean)this.stateArray2[8]);
            process188(options.mipmapLevels(), (Integer)this.stateArray2[9]);
            options.save();
            this.stateArray2 = null;
            this.count789 = -1;
            this.label343 = "";
        }
    }

    private void update95(Minecraft mc) {
        String obj = this.choiceSetting9.getValue();
        if (obj.equals("Off")) {
            this.update93(mc);
        } else if (obj.equals("Preset")) {
            this.update91(mc, this.choiceSetting5.getValue());
        } else if (!obj.equals("Auto")) {
            this.update90(mc, obj.equals("Low") ? 1 : (obj.equals("Medium") ? 3 : 5));
        } else {
            if (this.count789 < 0) {
                this.update90(mc, 3);
            }

            long obj2 = System.currentTimeMillis();
            if (mc.level != null && mc.gui.screen() == null && mc.isWindowActive() && obj2 >= this.stamp208) {
                if (obj2 - this.stamp207 >= 500L) {
                    this.stamp207 = obj2;
                    this.stamp206 = this.stamp206 + mc.getFps();
                    if (++this.count790 >= 8) {
                        float obj3 = (float)this.stamp206 / this.count790;
                        float f = this.sliderSetting9.getValue().intValue();
                        this.stamp206 = this.count790 = 0;
                        if (obj3 < f * 0.92F && this.count789 > 0) {
                            this.update90(mc, this.count789 - (obj3 < f * 0.6F ? 2 : 1));
                        } else if (!(obj3 > f * 1.35F) || this.count789 >= countArray34.length - 1) {
                            this.stamp209 = 0L;
                        } else if (this.stamp209 == 0L) {
                            this.stamp209 = obj2;
                        } else if (obj2 - this.stamp209 > 12000L) {
                            this.update90(mc, this.count789 + 1);
                        }
                    }
                }
            } else {
                this.stamp206 = this.count790 = 0;
            }
        }
    }

    public static boolean check126() {
        return enabled232;
    }

    public static boolean check134() {
        return enabled235;
    }

    public static boolean check133() {
        return enabled236;
    }

    public static boolean check135() {
        return enabled237;
    }

    public static int computeIndex96() {
        return count777;
    }

    public static boolean check127() {
        return count777 >= 2;
    }

    public static boolean check132() {
        int obj = count776;
        if (obj == 0) {
            return false;
        } else {
            return obj >= 2 ? true : (++count780 & 3) != 0;
        }
    }

    public static boolean check130(Entity entity, AABB box, double d, double d2, double d3) {
        if (!enabled231) {
            return true;
        }

        boolean obj = enabled234;
        boolean flag = enabled233;
        if (!obj && !flag) {
            return true;
        }

        if (check125(entity)) {
            return true;
        }

        if (obj) {
            double obj2 = entity.getX() - d;
            double d4 = entity.getY() - d2;
            double d5 = entity.getZ() - d3;
            double d6 = obj2 * obj2 + d4 * d4 + d5 * d5;
            if (d6 > coord186) {
                return false;
            }

            if (d6 > coord187 && check128(entity)) {
                return false;
            }
        }

        return !flag || EntityOcclusionCuller.isVisible(entity, box, d, d2, d3);
    }

    private static boolean check128(Entity entity) {
        return entity instanceof ExperienceOrb || entity instanceof ArmorStand || entity instanceof ItemFrame || entity instanceof FallingBlockEntity;
    }

    private static boolean check125(Entity entity) {
        if (entity instanceof Avatar || entity instanceof EndCrystal || entity instanceof Projectile || entity instanceof WitherBoss || entity instanceof Display) {
            return true;
        }

        if (entity.isCustomNameVisible()) {
            return true;
        }

        if (entity instanceof Leashable && ((Leashable)entity).isLeashed()) {
            return true;
        }

        Minecraft minecraft = Minecraft.getInstance();
        return minecraft.shouldEntityAppearGlowing(entity)
            ? true
            : entity == minecraft.getCameraEntity() || minecraft.player != null && minecraft.player.getRootVehicle() == entity.getRootVehicle();
    }

    public static boolean check129(BlockEntity blockEntity, Vec3 vec) {
        if (!enabled234) {
            return true;
        }

        BlockPos blockPos = blockEntity.getBlockPos();
        double d = blockPos.getX() + 0.5 - vec.x;
        double d2 = blockPos.getY() + 0.5 - vec.y;
        double d3 = blockPos.getZ() + 0.5 - vec.z;
        return d * d + d2 * d2 + d3 * d3 <= coord188;
    }

    public static boolean check131(Particle particle) {
        if (!enabled234) {
            return true;
        }

        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null) {
            return true;
        }

        int tickCount = minecraft.player.tickCount;
        if (tickCount != count779) {
            count779 = tickCount;
            count778 = 0;
        }

        if (++count778 > count775) {
            return false;
        }

        Vec3 obj = minecraft.gameRenderer.mainCamera().position();
        AABB boundingBox = particle.getBoundingBox();
        double d = (boundingBox.minX + boundingBox.maxX) * 0.5 - obj.x;
        double d2 = (boundingBox.minY + boundingBox.maxY) * 0.5 - obj.y;
        double d3 = (boundingBox.minZ + boundingBox.maxZ) * 0.5 - obj.z;
        return d * d + d2 * d2 + d3 * d3 <= coord189;
    }

    private void lmb_setting_0() {
        this.enabled242 = true;
        this.notifyStateChanged();
    }

    private boolean lmb_new_5() {
        return "Auto".equals(this.choiceSetting9.getValue());
    }

    private boolean lmb_new_4(BooleanSupplier booleanSupplier) {
        return booleanSupplier.getAsBoolean() && this.booleanSetting10.getValue();
    }

    private boolean lmb_new_3(BooleanSupplier booleanSupplier) {
        return booleanSupplier.getAsBoolean() && this.booleanSetting10.getValue();
    }

    private boolean lmb_new_2(BooleanSupplier booleanSupplier) {
        return booleanSupplier.getAsBoolean() && this.booleanSetting10.getValue();
    }

    private boolean lmb_new_1(BooleanSupplier booleanSupplier) {
        return booleanSupplier.getAsBoolean() && this.booleanSetting10.getValue();
    }

    private boolean lmb_new_0() {
        return "Custom".equals(this.choiceSetting5.getValue());
    }

    public static BooleanSupplier makeBooleanSupplier69(FPSBoosterModule fPSBoosterModule) {
        return () -> FPSBoosterModule.readValue157(fPSBoosterModule);
    }

    public static BooleanSupplier makeBooleanSupplier70(FPSBoosterModule fPSBoosterModule, BooleanSupplier booleanSupplier) {
        return () -> FPSBoosterModule.readValue158(fPSBoosterModule, booleanSupplier);
    }

    public static BooleanSupplier makeBooleanSupplier71(FPSBoosterModule fPSBoosterModule, BooleanSupplier booleanSupplier) {
        return () -> FPSBoosterModule.readValue159(fPSBoosterModule, booleanSupplier);
    }

    public static BooleanSupplier makeBooleanSupplier72(FPSBoosterModule fPSBoosterModule, BooleanSupplier booleanSupplier) {
        return () -> FPSBoosterModule.readValue160(fPSBoosterModule, booleanSupplier);
    }

    public static BooleanSupplier makeBooleanSupplier73(FPSBoosterModule fPSBoosterModule, BooleanSupplier booleanSupplier) {
        return () -> FPSBoosterModule.readValue161(fPSBoosterModule, booleanSupplier);
    }

    public static BooleanSupplier makeBooleanSupplier74(FPSBoosterModule fPSBoosterModule) {
        return () -> FPSBoosterModule.readValue162(fPSBoosterModule);
    }

    public static Runnable makeRunnable362(FPSBoosterModule fPSBoosterModule) {
        return () -> { FPSBoosterModule.writeValue108(fPSBoosterModule); };
    }

    public static boolean readValue157(FPSBoosterModule fPSBoosterModule) {
        return fPSBoosterModule.lmb_new_0();
    }

    public static boolean readValue158(FPSBoosterModule fPSBoosterModule, BooleanSupplier booleanSupplier) {
        return fPSBoosterModule.lmb_new_1(booleanSupplier);
    }

    public static boolean readValue159(FPSBoosterModule fPSBoosterModule, BooleanSupplier booleanSupplier) {
        return fPSBoosterModule.lmb_new_2(booleanSupplier);
    }

    public static boolean readValue160(FPSBoosterModule fPSBoosterModule, BooleanSupplier booleanSupplier) {
        return fPSBoosterModule.lmb_new_3(booleanSupplier);
    }

    public static boolean readValue161(FPSBoosterModule fPSBoosterModule, BooleanSupplier booleanSupplier) {
        return fPSBoosterModule.lmb_new_4(booleanSupplier);
    }

    public static boolean readValue162(FPSBoosterModule fPSBoosterModule) {
        return fPSBoosterModule.lmb_new_5();
    }

    public static void writeValue108(FPSBoosterModule fPSBoosterModule) {
        fPSBoosterModule.lmb_setting_0();
    }

    static {
        int[] obj = new int[]{4, 6, 8, 10, 12, 16, 20};
        countArray34 = obj;
        int[] ints = new int[]{5, 5, 6, 8, 10, 12, 12};
        countArray35 = ints;
    }

}
