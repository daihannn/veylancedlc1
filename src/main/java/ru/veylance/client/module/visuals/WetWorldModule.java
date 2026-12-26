package ru.veylance.client.module.visuals;
import ru.veylance.client.module.BooleanSetting;
import ru.veylance.client.module.ChoiceSetting;
import ru.veylance.client.module.ClientModule;
import ru.veylance.client.util.ClientRenderTypes;
import ru.veylance.client.module.ModuleCategory;
import ru.veylance.client.util.RenderColors;
import ru.veylance.client.module.SliderSetting;
import ru.veylance.client.util.TrailMeshBuilder;

import java.util.List;
import java.util.Objects;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.BooleanSupplier;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.world.phys.Vec3;

public final class WetWorldModule extends ClientModule {
    private static final int count1205 = 140;
    private static final int count1206 = 60;
    private static final int count1207 = 8;
    private static final int count1208 = 2480;
    private static final float ratio1644 = 9.0F;
    private static final float ratio1645 = 0.3F;
    private static final Direction[] directionArray;
    private static final List entries150;
    private final ChoiceSetting qualitySetting;
    private final SliderSetting reflectionsSetting;
    private final SliderSetting darkeningSetting;
    private final BooleanSetting ripplesSetting;
    private final SliderSetting ripplespeedSetting;
    private final BooleanSetting rainonlySetting;
    private final BooleanSetting dripsSetting;
    private final double[] coordArray24;
    private final float[] ratioArray159;
    private final float[] ratioArray160;
    private final float[] ratioArray161;
    private final boolean[] enabledArray11;
    private int count1209;
    private final double[] coordArray25;
    private final float[] ratioArray162;
    private int count1210;
    private float ratio1646;
    private long stamp487;
    private Object state556;
    private final float[] ratioArray163;
    private final float[] ratioArray164;
    private final int[] countArray82;
    private final float[] ratioArray165;
    private final float[] ratioArray166;
    private final float[] ratioArray167;
    private final int[] countArray83;

    public WetWorldModule() {
        super("wetworld", "WetWorld", ModuleCategory.VISUALS, "hud-eye", 0.0F, false);
        this.qualitySetting = (ChoiceSetting)this.addSetting(new ChoiceSetting("quality", "Quality", entries150, "High"));
        this.reflectionsSetting = (SliderSetting)this.addSetting(new SliderSetting("reflections", "Reflections", 10, 150, 5, 75, "%"));
        this.darkeningSetting = (SliderSetting)this.addSetting(new SliderSetting("darkening", "Darkening", 0, 80, 5, 30, "%"));
        this.ripplesSetting = (BooleanSetting)this.addSetting(new BooleanSetting("ripples", "Ripples", true));
        this.ripplespeedSetting = (SliderSetting)this.addSetting(new SliderSetting("ripplespeed", "Ripple speed", 1, 30, 1, 10, "", 10));
        this.rainonlySetting = (BooleanSetting)this.addSetting(new BooleanSetting("rainonly", "Rain only", false));
        this.dripsSetting = (BooleanSetting)this.addSetting(new BooleanSetting("drips", "Drips", true));
        this.coordArray24 = new double[420];
        this.ratioArray159 = new float[140];
        this.ratioArray160 = new float[140];
        this.ratioArray161 = new float[140];
        this.enabledArray11 = new boolean[140];
        this.coordArray25 = new double[180];
        this.ratioArray162 = new float[60];
        this.ratioArray163 = new float[7440];
        this.ratioArray164 = new float[4960];
        this.countArray82 = new int[2480];
        this.ratioArray165 = new float[6];
        this.ratioArray166 = new float[]{0.014F, 0.006F};
        this.ratioArray167 = new float[24];
        this.countArray83 = new int[]{RenderColors.withOpacity(0.75F, 14543871), RenderColors.withOpacity(0.1F, 12572415)};
        SliderSetting ripplespeedSetting = this.ripplespeedSetting;
        BooleanSetting ripplesSetting = this.ripplesSetting;
        Objects.requireNonNull(this.ripplesSetting);
        ripplespeedSetting.setVisibility(makeBooleanSupplier75(ripplesSetting));
    }

    public float strength() {
        return this.reflectionsSetting.getValue().intValue() / 100.0F;
    }

    public float darkening() {
        return this.darkeningSetting.getValue().intValue() / 100.0F;
    }

    public int quality() {
        return Math.max(0, entries150.indexOf(this.qualitySetting.getValue()));
    }

    public boolean ripples() {
        return this.ripplesSetting.getValue();
    }

    public float compute242() {
        return this.ripplespeedSetting.getValue().intValue() / 10.0F;
    }

    public boolean check330() {
        return this.rainonlySetting.getValue();
    }

    public void process363(LevelRenderContext levelRenderContext) {
        Minecraft minecraft = Minecraft.getInstance();
        long l = System.nanoTime();
        float f = this.stamp487 == 0L ? 0.016666668F : Math.min(0.05F, (float)(l - this.stamp487) / 1.0E9F);
        this.stamp487 = l;
        if (minecraft.level != this.state556) {
            this.state556 = minecraft.level;
            this.count1209 = 0;
            this.count1210 = 0;
        }

        LocalPlayer player = minecraft.player;
        if (player != null && minecraft.level != null) {
            ThreadLocalRandom obj = ThreadLocalRandom.current();
            if (this.isEnabled() && this.dripsSetting.getValue()) {
                this.ratio1646 = this.ratio1646 + f * (25.0F + 60.0F * minecraft.level.getRainLevel(1.0F));

                for (int i = 0; this.ratio1646 >= 1.0F && i < 40; i++) {
                    if (this.count1209 >= 140 || this.spawn(minecraft, player.position(), obj)) {
                        this.ratio1646--;
                    }
                }
            }

            this.update201(minecraft, f);
            if (this.count1209 != 0 || this.count1210 != 0) {
                this.draw(levelRenderContext);
            }
        }
    }

    private boolean spawn(Minecraft mc, Vec3 vec, ThreadLocalRandom threadLocalRandom) {
        int obj = Mth.floor(vec.x + (threadLocalRandom.nextFloat() * 2.0F - 1.0F) * 9.0F);
        int i = Mth.floor(vec.z + (threadLocalRandom.nextFloat() * 2.0F - 1.0F) * 9.0F);
        int i2 = Mth.floor(vec.y + (threadLocalRandom.nextFloat() * 2.0F - 1.0F) * 4.0F);
        BlockPos blockPos = new BlockPos(obj, i2, i);
        ClientLevel level = mc.level;
        if (!level.getBlockState(blockPos).isCollisionShapeFullBlock(level, blockPos)) {
            return false;
        }

        Direction obj2 = directionArray[threadLocalRandom.nextInt(4)];
        BlockPos pos = blockPos.relative(obj2);
        if (!level.getBlockState(pos).getCollisionShape(level, pos).isEmpty()) {
            return false;
        }

        if (!level.getBlockState(blockPos.above()).getCollisionShape(level, blockPos.above()).isEmpty()) {
            return false;
        }

        int obj3 = this.count1209++;
        double d = 0.1 + threadLocalRandom.nextDouble() * 0.8;
        this.coordArray24[obj3 * 3] = obj + 0.5 + obj2.getStepX() * 0.51 + (obj2.getStepX() == 0 ? d - 0.5 : 0.0);
        this.coordArray24[obj3 * 3 + 1] = i2 + 1 - 0.02;
        this.coordArray24[obj3 * 3 + 2] = i + 0.5 + obj2.getStepZ() * 0.51 + (obj2.getStepZ() == 0 ? d - 0.5 : 0.0);
        this.ratioArray159[obj3] = 0.05F;
        int i3 = i2;

        while (
            i3 > i2 - 6
                && level.getBlockState(new BlockPos(obj, i3 - 1, i)).isCollisionShapeFullBlock(level, new BlockPos(obj, i3 - 1, i))
                && level.getBlockState(new BlockPos(obj, i3 - 1, i).relative(obj2))
                    .getCollisionShape(level, new BlockPos(obj, i3 - 1, i).relative(obj2))
                    .isEmpty()
        ) {
            i3--;
        }

        this.ratioArray160[obj3] = i3;
        this.ratioArray161[obj3] = level.getHeight(Types.MOTION_BLOCKING, Mth.floor(this.coordArray24[obj3 * 3]), Mth.floor(this.coordArray24[obj3 * 3 + 2]));
        if (this.ratioArray161[obj3] > i3) {
            this.ratioArray161[obj3] = i3;
        }

        this.enabledArray11[obj3] = true;
        return true;
    }

    private void update201(Minecraft mc, float f) {
        int obj = 0;

        for (int i = 0; i < this.count1209; i++) {
            if (this.enabledArray11[i]) {
                this.ratioArray159[i] = Math.min(0.9F, this.ratioArray159[i] + f * 0.6F);
                this.coordArray24[i * 3 + 1] = this.coordArray24[i * 3 + 1] - this.ratioArray159[i] * f;
                if (this.coordArray24[i * 3 + 1] <= this.ratioArray160[i]) {
                    this.enabledArray11[i] = false;
                }
            } else {
                this.ratioArray159[i] = this.ratioArray159[i] + 18.0F * f;
                this.coordArray24[i * 3 + 1] = this.coordArray24[i * 3 + 1] - this.ratioArray159[i] * f;
            }

            if (!this.enabledArray11[i] && this.coordArray24[i * 3 + 1] <= this.ratioArray161[i]) {
                if (this.count1210 < 60) {
                    this.coordArray25[this.count1210 * 3] = this.coordArray24[i * 3];
                    this.coordArray25[this.count1210 * 3 + 1] = this.ratioArray161[i] + 0.02;
                    this.coordArray25[this.count1210 * 3 + 2] = this.coordArray24[i * 3 + 2];
                    this.ratioArray162[this.count1210++] = 0.0F;
                }
            } else {
                if (obj != i) {
                    System.arraycopy(this.coordArray24, i * 3, this.coordArray24, obj * 3, 3);
                    this.ratioArray159[obj] = this.ratioArray159[i];
                    this.ratioArray160[obj] = this.ratioArray160[i];
                    this.ratioArray161[obj] = this.ratioArray161[i];
                    this.enabledArray11[obj] = this.enabledArray11[i];
                }

                obj++;
            }
        }

        this.count1209 = obj;
        int i2 = 0;

        for (int i3 = 0; i3 < this.count1210; i3++) {
            this.ratioArray162[i3] = this.ratioArray162[i3] + f;
            if (!(this.ratioArray162[i3] >= 0.3F)) {
                if (i2 != i3) {
                    System.arraycopy(this.coordArray25, i3 * 3, this.coordArray25, i2 * 3, 3);
                    this.ratioArray162[i2] = this.ratioArray162[i3];
                }

                i2++;
            }
        }

        this.count1210 = i2;
    }

    private void draw(LevelRenderContext levelRenderContext) {
        Vec3 pos = levelRenderContext.levelState().cameraRenderState.pos;
        int i = 0;

        for (int i2 = 0; i2 < this.count1209; i2++) {
            float obj = (float)(this.coordArray24[i2 * 3] - pos.x);
            float f = (float)(this.coordArray24[i2 * 3 + 1] - pos.y);
            float f2 = (float)(this.coordArray24[i2 * 3 + 2] - pos.z);
            float f3 = 0.04F + this.ratioArray159[i2] * 0.05F;
            this.ratioArray165[0] = obj;
            this.ratioArray165[1] = f;
            this.ratioArray165[2] = f2;
            this.ratioArray165[3] = obj;
            this.ratioArray165[4] = f + f3;
            this.ratioArray165[5] = f2;
            i = TrailMeshBuilder.appendRibbon(this.ratioArray163, this.ratioArray164, this.countArray82, i, this.ratioArray165, 2, this.ratioArray166, this.countArray83);
        }

        for (int i3 = 0; i3 < this.count1210; i3++) {
            float obj2 = this.ratioArray162[i3] / 0.3F;
            float f4 = 0.03F + 0.12F * (1.0F - (1.0F - obj2) * (1.0F - obj2));

            for (int i4 = 0; i4 < 8; i4++) {
                float obj3 = i4 * (float) (Math.PI * 2) / 8.0F;
                this.ratioArray167[i4 * 3] = (float)(this.coordArray25[i3 * 3] - pos.x) + Mth.cos(obj3) * f4;
                this.ratioArray167[i4 * 3 + 1] = (float)(this.coordArray25[i3 * 3 + 1] - pos.y);
                this.ratioArray167[i4 * 3 + 2] = (float)(this.coordArray25[i3 * 3 + 2] - pos.z) + Mth.sin(obj3) * f4;
            }

            i = TrailMeshBuilder.loop(this.ratioArray163, this.ratioArray164, this.countArray82, i, this.ratioArray167, 8, 0.006F, RenderColors.withOpacity((1.0F - obj2) * 0.6F, 15003391));
        }

        ClientRenderTypes.submitQuads(levelRenderContext.submitNodeCollector(), levelRenderContext.poseStack(), ClientRenderTypes.line(), this.ratioArray163, this.ratioArray164, this.countArray82, 0, i);
    }

    public static BooleanSupplier makeBooleanSupplier75(BooleanSetting booleanSetting) {
        return () -> (Boolean)booleanSetting.getValue();
    }

    static {
        Direction[] obj = new Direction[4];
        Direction north = Direction.NORTH;
        obj[0] = north;
        Direction south = Direction.SOUTH;
        obj[1] = south;
        Direction east = Direction.EAST;
        obj[2] = east;
        Direction west = Direction.WEST;
        obj[3] = west;
        directionArray = obj;
        List list = List.of("Low", "Medium", "High", "Ultra");
        entries150 = list;
    }

}
