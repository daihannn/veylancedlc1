package ru.veylance.client.module.visuals;
import ru.veylance.client.module.ActionSetting;
import ru.veylance.client.module.combat.AimAssistModule;
import ru.veylance.client.module.combat.killaura.AttackAuraModule;
import ru.veylance.client.module.BooleanSetting;
import ru.veylance.client.module.ChoiceSetting;
import ru.veylance.client.module.ClientModule;
import ru.veylance.client.module.ModuleCategory;
import ru.veylance.client.util.ModulePreviewSelection;
import ru.veylance.client.module.ModuleRegistry;
import ru.veylance.client.util.ModuleSuspension;
import ru.veylance.client.module.SliderSetting;
import ru.veylance.client.gui.TargetEffectRenderer;
import ru.veylance.client.util.TargetPictureTextures;
import ru.veylance.client.gui.TargetScanRenderer;

import com.mojang.blaze3d.Blaze3D;
import java.awt.Color;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import java.util.function.BooleanSupplier;
import java.util.function.Predicate;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelExtractionContext;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import org.joml.Vector3f;

public final class TargetESPModule extends ClientModule {
    private static final float ratio1612 = 0.12F;
    private static final float ratio1613 = 0.04F;
    private static final int count1186 = 16;
    private static final List entries145;
    private static final List entries146;
    private static final long stamp481 = 2000000000L;
    private final ChoiceSetting choiceSetting23 = (ChoiceSetting)this.addSetting(new ChoiceSetting("mode", "Mode", resolveList29(), "Squares"));
    private final ChoiceSetting targetSource=(ChoiceSetting)addSetting(new ChoiceSetting("targetSource","Показывать цель",
        ru.veylance.client.util.VisualTargetTracker.MODES,ru.veylance.client.util.VisualTargetTracker.BOTH));
    private final SliderSetting targetRetention=(SliderSetting)addSetting(new SliderSetting("targetRetention","Задержка исчезновения",100,5000,100,1000,"ms"));
    private final ru.veylance.client.util.VisualTargetTracker visualTargets=new ru.veylance.client.util.VisualTargetTracker();
    private final ActionSetting actionSetting2 = (ActionSetting)this.addSetting(
        new ActionSetting(
            "imageFolder",
            "Свои картинки",
            "Закинь PNG, JPG, BMP, GIF или WEBP в папку — каждая картинка станет режимом с именем файла",
            "folder",
            "Папка",
            makeRunnable306(this)
        )
    );
    private final BooleanSetting tintimageSetting = (BooleanSetting)this.addSetting(new BooleanSetting("tintImage", "Красить картинку", false));
    private final SliderSetting sliderSetting76 = (SliderSetting)this.addSetting(new SliderSetting("size", "Size", 50, 200, 5, 100, "", 100));
    private final SliderSetting sliderSetting77 = (SliderSetting)this.addSetting(new SliderSetting("speed", "Speed", 5, 40, 1, 15, "", 10));
    private final SliderSetting sliderSetting78 = (SliderSetting)this.addSetting(new SliderSetting("glow", "Glow", 0, 200, 5, 110, "", 100));
    private final SliderSetting bloomCount = (SliderSetting)this.addSetting(new SliderSetting("bloomCount", "Bloom particles", 1, 64, 1, 36, ""));
    private float importedTargetHealth = 20;
    private final SliderSetting squaresSetting = (SliderSetting)this.addSetting(new SliderSetting("squares", "Count", 3, 12, 1, 6, ""));
    private Object state554;
    private long stamp482;
    private float ratio1614;
    private float ratio1615;
    private float ratio1616;
    private float ratio1617;
    private boolean enabled478;
    private TargetESPModule.Anchor anchor5;
    private final List entries147 = new ArrayList();
    private TargetESPModule.Square[] squareArray = new TargetESPModule.Square[0];
    private long stamp483;
    private double coord358;
    private double coord359;
    private double coord360;
    private double coord361;
    private double coord362;
    private double coord363;
    private float ratio1618;
    private float ratio1619;
    private float ratio1620 = -1.0F;
    private TargetESPModule.Anchor anchor6;
    private static final float ratio1621 = 0.35F;
    private float ratio1622 = 0.6F;
    private float ratio1623 = 1.8F;
    private boolean enabled479;
    private static final int count1187 = 140;
    private final List entries148 = new ArrayList();
    private float ratio1624;
    private final Random random7 = new Random();

    public TargetESPModule() {
        super("targetesp", "TargetESP", ModuleCategory.VISUALS, "hud-eye", 0.0F, false);
        ChoiceSetting choiceSetting = this.addColorSettings(210, 260, "Rainbow");
        this.bloomCount.setVisibility(() -> "Bloom".equals(this.choiceSetting23.getValue()));
        this.squaresSetting.setVisibility(makeBooleanSupplier55(this));
        this.tintimageSetting.setVisibility(makeBooleanSupplier56(this));
        choiceSetting.setVisibility(makeBooleanSupplier57(this));
        this.sliderSetting78.setVisibility(makeBooleanSupplier58(this));
    }

    private static List resolveList29() {
        ArrayList obj = new ArrayList(entries145);
        obj.addAll(TargetPictureTextures.resolveList33(entries145));
        return obj;
    }

    private void process345() {
        this.stamp483 = System.nanoTime();
        this.choiceSetting23.setOptions(resolveList29());
        TargetPictureTextures.process395();
    }

    private void process342() {
        this.process345();
        Blaze3D.openPath(TargetPictureTextures.path13);
    }

    public ChoiceSetting resolveChoiceSetting13() {
        return this.choiceSetting23;
    }

    public SliderSetting resolveSliderSetting42() {
        return this.sliderSetting76;
    }

    public SliderSetting resolveSliderSetting43() {
        return this.sliderSetting77;
    }

    public SliderSetting resolveSliderSetting41() {
        return this.sliderSetting78;
    }

    public SliderSetting resolveSliderSetting44() {
        return this.squaresSetting;
    }

    private void reset40() {
        this.anchor5 = null;
        this.entries147.clear();
        this.squareArray = new TargetESPModule.Square[0];
        this.ratio1614 = 0.0F;
        this.enabled479 = false;
        this.anchor6 = null;
        this.ratio1620 = -1.0F;
        this.entries148.clear();
        this.ratio1624 = 0.0F;
    }

    private void process348(float f, boolean flag) {
        for (int i = this.entries148.size() - 1; i >= 0; i--) {
            TargetESPModule.Spark obj = (TargetESPModule.Spark)this.entries148.get(i);
            obj.ratio1605 += f;
            if (obj.ratio1605 >= obj.ratio1606) {
                this.entries148.remove(i);
            } else {
                double obj2 = Math.exp(-f * 2.2);
                obj.coord349 *= obj2;
                obj.coord350 *= obj2;
                obj.coord351 *= obj2;
                obj.coord346 = obj.coord346 + obj.coord349 * f;
                obj.coord347 = obj.coord347 + obj.coord350 * f;
                obj.coord348 = obj.coord348 + obj.coord351 * f;
            }
        }

        if (!flag) {
            this.ratio1624 = 0.0F;
        } else {
            float obj3 = TargetEffectRenderer.compute247(this.ratio1616);
            this.ratio1624 = this.ratio1624 + f * (14.0F + 30.0F * Math.abs(obj3));
            float f3 = this.sliderSetting76.getValue().intValue() / 100.0F;
            double d6 = TargetEffectRenderer.compute246(this.ratio1622, f3);
            double d = this.coord359 + TargetEffectRenderer.compute245(this.ratio1616, this.ratio1623);

            while (this.ratio1624 >= 1.0F && this.entries148.size() < 140) {
                this.ratio1624--;
                float f2 = this.random7.nextFloat();
                double d2 = f2 * Math.PI * 2.0;
                double d3 = Math.cos(d2);
                double d4 = Math.sin(d2);
                TargetESPModule.Spark spark = new TargetESPModule.Spark();
                spark.coord346 = this.coord358 + d3 * d6;
                spark.coord347 = d;
                spark.coord348 = this.coord360 + d4 * d6;
                double d5 = 0.12 + this.random7.nextDouble() * 0.18;
                spark.coord349 = d3 * d5;
                spark.coord351 = d4 * d5;
                spark.coord350 = -obj3 * (0.25 + this.random7.nextDouble() * 0.25) + 0.05;
                spark.ratio1606 = 0.6F + this.random7.nextFloat() * 0.6F;
                spark.ratio1607 = f2;
                this.entries148.add(spark);
            }

            if (this.ratio1624 > 1.0F) {
                this.ratio1624 = 1.0F;
            }
        }
    }

    public void process341(LevelExtractionContext levelExtractionContext) {
        this.enabled478 = false;
        ClientLevel level = Minecraft.getInstance().level;
        long l = System.nanoTime();
        if (level != this.state554) {
            this.state554 = level;
            this.reset40();
            this.stamp482 = l;
        }

        float obj = this.stamp482 == 0L ? 0.016666668F : Math.min(0.05F, (float)(l - this.stamp482) / 1.0E9F);
        this.stamp482 = l;
        if (level != null) {
            if ((this.isEnabled() || ModulePreviewSelection.isSelectedAndVisible(this)) && l - this.stamp483 > 2000000000L) {
                this.process345();
            }

            AttackAuraModule attackAuraModule = (AttackAuraModule)ModuleRegistry.INSTANCE.getByClass(AttackAuraModule.class);
            LivingEntity living = this.isEnabled() && attackAuraModule != null && attackAuraModule.isEnabled() ? attackAuraModule.resolveLivingEntity4() : null;
            if (living == null && this.isEnabled()) {
                living = AimAssistModule.resolveLivingEntity2();
            }

            if(this.isEnabled())living=this.visualTargets.resolve(Minecraft.getInstance(),this.targetSource.getValue(),
                this.targetRetention.getValue(),living);

            if (living == null && ModulePreviewSelection.isSelectedAndVisible(this)) {
                living = Minecraft.getInstance().player;
            }

            if (living != null && (!living.isAlive() || living.isRemoved())) {
                living = null;
            }

            if (living != null) this.importedTargetHealth = living.getHealth() + living.getAbsorptionAmount();
            float obj2 = living != null ? 1.0F : 0.0F;
            this.ratio1614 = this.ratio1614 + (obj2 - this.ratio1614) * (1.0F - (float)Math.exp(-obj * (obj2 > this.ratio1614 ? 9.0F : 4.5F)));
            if (obj2 == 0.0F && this.ratio1614 < 0.004F) {
                this.reset40();
            } else {
                this.ratio1616 = this.ratio1616 + obj * this.sliderSetting77.getValue().intValue() / 10.0F;
                this.ratio1617 += obj;
                float gameTimeDeltaPartialTick = levelExtractionContext.deltaTracker().getGameTimeDeltaPartialTick(true);
                Iterator it = this.entries147.iterator();

                while (it.hasNext()) {
                    this.follow((TargetESPModule.Anchor)it.next(), gameTimeDeltaPartialTick, obj);
                }

                if (living != null) {
                    this.ratio1615 = living.hurtTime / 10.0F;
                    if (this.anchor5 == null || this.anchor5.livingEntity5 != living) {
                        this.reset41(living, gameTimeDeltaPartialTick);
                    }
                }

                if (this.squareArray.length != this.squaresSetting.getValue()) {
                    this.process344(this.squaresSetting.getValue());
                }

                for (int i = 0; i < this.squareArray.length; i++) {
                    this.process346(this.squareArray[i], i);
                }

                if (this.anchor5 != null) {
                    if (!this.enabled479) {
                        this.anchor6 = this.anchor5;
                        this.ratio1620 = -1.0F;
                        this.enabled479 = true;
                    } else if (this.anchor6 != this.anchor5) {
                        this.coord361 = this.coord358;
                        this.coord362 = this.coord359;
                        this.coord363 = this.coord360;
                        this.ratio1618 = this.ratio1622;
                        this.ratio1619 = this.ratio1623;
                        this.anchor6 = this.anchor5;
                        this.ratio1620 = this.ratio1617;
                    }

                    float obj3 = this.ratio1620 < 0.0F ? 1.0F : Mth.clamp((this.ratio1617 - this.ratio1620) / 0.35F, 0.0F, 1.0F);
                    float f = obj3 * obj3 * (3.0F - 2.0F * obj3);
                    this.coord358 = Mth.lerp(f, this.coord361, this.anchor5.coord343);
                    this.coord359 = Mth.lerp(f, this.coord362, this.anchor5.coord344);
                    this.coord360 = Mth.lerp(f, this.coord363, this.anchor5.coord345);
                    this.ratio1622 = Mth.lerp(f, this.ratio1618, this.anchor5.ratio1603);
                    this.ratio1623 = Mth.lerp(f, this.ratio1619, this.anchor5.ratio1604);
                    if (obj3 >= 1.0F) {
                        this.ratio1620 = -1.0F;
                    }
                }

                this.process348(obj, this.enabled479 && living != null && "Ring".equals(this.choiceSetting23.getValue()));
                this.process343();
                this.enabled478 = !this.entries147.isEmpty();
            }
        }
    }

    private void follow(TargetESPModule.Anchor anchor, float f, float f2) {
        LivingEntity obj = anchor.livingEntity5;
        if (!obj.isRemoved() && obj.isAlive()) {
            double obj2 = Mth.lerp(f, obj.xOld, obj.getX());
            double d = Mth.lerp(f, obj.yOld, obj.getY());
            double d2 = Mth.lerp(f, obj.zOld, obj.getZ());
            anchor.coord343 = obj2;
            anchor.coord344 = d;
            anchor.coord345 = d2;
            if (!anchor.enabled477) {
                anchor.coord340 = obj2;
                anchor.coord341 = d;
                anchor.coord342 = d2;
                anchor.enabled477 = true;
            } else {
                double obj3 = 1.0 - Math.exp(-f2 * 28.0F);
                anchor.coord340 = anchor.coord340 + (obj2 - anchor.coord340) * obj3;
                anchor.coord341 = anchor.coord341 + (d - anchor.coord341) * obj3;
                anchor.coord342 = anchor.coord342 + (d2 - anchor.coord342) * obj3;
            }

            anchor.ratio1603 = obj.getBbWidth();
            anchor.ratio1604 = obj.getBbHeight();
        }
    }

    private void reset41(LivingEntity living, float f) {
        TargetESPModule.Anchor obj = null;

        for (TargetESPModule.Anchor anchor : (Iterable<TargetESPModule.Anchor>)(Object)(this.entries147)) {
            if (anchor.livingEntity5 == living) {
                obj = anchor;
            }
        }

        if (obj == null) {
            obj = new TargetESPModule.Anchor(living);
            this.follow(obj, f, 1.0F);
            this.entries147.add(obj);
        }

        this.anchor5 = obj;
        if (this.squareArray.length != 0) {
            boolean obj2 = true;

            for (TargetESPModule.Square square : this.squareArray) {
                if (square.anchor1 != null || square.anchor4 != null) {
                    obj2 = false;
                }
            }

            if (obj2) {
                for (TargetESPModule.Square square2 : this.squareArray) {
                    square2.anchor1 = obj;
                }
            } else {
                for (int i = 0; i < this.squareArray.length; i++) {
                    TargetESPModule.Square obj3 = this.squareArray[i];
                    if (obj3.anchor1 == obj && obj3.anchor4 == null) {
                        obj3.anchor3 = null;
                    } else {
                        obj3.anchor3 = obj;
                        obj3.ratio1608 = obj3.anchor4 != null ? this.ratio1617 : this.ratio1617 + i * 0.12F;
                    }
                }
            }
        }
    }

    private void process344(int i) {
        TargetESPModule.Square[] obj = new TargetESPModule.Square[i];

        for (int i2 = 0; i2 < i; i2++) {
            obj[i2] = i2 < this.squareArray.length ? this.squareArray[i2] : new TargetESPModule.Square();
            if (obj[i2].anchor1 == null && obj[i2].anchor4 == null) {
                obj[i2].anchor1 = this.anchor5;
                if (this.anchor5 != null) {
                    double[] obj2 = this.orbit(this.anchor5, i2, i);
                    obj[i2].coord355 = obj2[0];
                    obj[i2].coord356 = obj2[1];
                    obj[i2].coord357 = obj2[2];
                }
            }
        }

        this.squareArray = obj;
    }

    private double[] orbit(TargetESPModule.Anchor anchor, int i, int i2) {
        float obj = this.sliderSetting76.getValue().intValue() / 100.0F;
        float f = anchor.ratio1603;
        float f2 = anchor.ratio1604;
        float f3 = i * (float) (Math.PI * 2) / i2;
        String str = this.choiceSetting23.getValue();
        switch (str) {
            case "Ghosts":
                float obj4 = this.ratio1616 * 1.9F + f3;
                float f8 = (f * 0.5F + 0.4F) * obj * (1.0F + 0.15F * Mth.sin(this.ratio1616 * 1.7F + i * 2.0F));
                float f10 = 0.5F + 0.46F * Mth.sin(this.ratio1616 * 1.15F + i * 2.1F);
                return new double[]{anchor.coord340 + Mth.cos(obj4) * f8, anchor.coord341 + f2 * f10, anchor.coord342 + Mth.sin(obj4) * f8};
            case "Cubes":
                float obj3 = this.ratio1616 * 0.9F + f3;
                float f7 = (f * 0.5F + 0.95F) * obj;
                float f9 = 0.5F + 0.22F * Mth.sin(this.ratio1616 * 0.8F + i * 1.7F);
                return new double[]{anchor.coord340 + Mth.cos(obj3) * f7, anchor.coord341 + f2 * f9, anchor.coord342 + Mth.sin(obj3) * f7};
            default:
                float obj2 = (f * 0.5F + 0.55F) * obj;
                float f4 = this.ratio1616 * 1.5F + f3;
                float f5 = obj2 * (1.0F + 0.08F * Mth.sin(this.ratio1616 * 2.0F + i));
                float f6 = 0.5F + 0.38F * Mth.sin(this.ratio1616 * 1.25F + i * 2.4F);
                return new double[]{anchor.coord340 + Mth.cos(f4) * f5, anchor.coord341 + f2 * f6, anchor.coord342 + Mth.sin(f4) * f5};
        }
    }

    private void reset42(TargetESPModule.Square square, int i) {
        square.anchor4 = square.anchor3;
        square.anchor3 = null;
        square.coord352 = square.coord355;
        square.coord353 = square.coord356;
        square.coord354 = square.coord357;
        double[] doubles = this.orbit(square.anchor4, i, this.squareArray.length);
        double d = Math.sqrt(compute234(doubles[0] - square.coord355) + compute234(doubles[1] - square.coord356) + compute234(doubles[2] - square.coord357));
        square.ratio1609 = this.ratio1617;
        square.ratio1610 = Mth.clamp(0.3F + (float)d * 0.05F, 0.35F, 1.8F);
        square.ratio1611 = Math.min(3.0F, (float)d * 0.14F);
        square.anchor1 = null;
    }

    private void process346(TargetESPModule.Square square, int i) {
        if (square.anchor3 != null && this.ratio1617 >= square.ratio1608) {
            this.reset42(square, i);
        }

        if (square.anchor4 != null) {
            float obj = Mth.clamp((this.ratio1617 - square.ratio1609) / square.ratio1610, 0.0F, 1.0F);
            float f = obj * obj * (3.0F - 2.0F * obj);
            double[] doubles = this.orbit(square.anchor4, i, this.squareArray.length);
            square.coord355 = square.coord352 + (doubles[0] - square.coord352) * f;
            square.coord356 = square.coord353 + (doubles[1] - square.coord353) * f + Mth.sin(obj * (float) Math.PI) * square.ratio1611;
            square.coord357 = square.coord354 + (doubles[2] - square.coord354) * f;
            if (obj >= 1.0F) {
                square.anchor1 = square.anchor4;
                square.anchor4 = null;
            }
        } else if (square.anchor1 != null) {
            double[] obj2 = this.orbit(square.anchor1, i, this.squareArray.length);
            square.coord355 = obj2[0];
            square.coord356 = obj2[1];
            square.coord357 = obj2[2];
        }

        square.arrayDeque17.addLast(new double[]{this.ratio1617, square.coord355, square.coord356, square.coord357});

        while (square.arrayDeque17.size() > 2 && this.ratio1617 - ((double[])square.arrayDeque17.peekFirst())[0] > 0.8399999856948852) {
            square.arrayDeque17.removeFirst();
        }
    }

    private void process343() {
        this.entries147.removeIf(makePredicate48(this));
    }

    public void process347(LevelRenderContext levelRenderContext) {
        if (!ModuleSuspension.isSuspended() && this.enabled478 && !(this.ratio1614 <= 0.004F) && this.squareArray.length != 0 && this.enabled479) {
            String obj = this.choiceSetting23.getValue();
            if ("Scan".equals(obj)) {
                int[] obj5 = this.blendColor24();
                if (this.colorMode("Rainbow")) {
                    float obj6 = this.ratio1617 * 0.12F % 1.0F;
                    obj5 = new int[]{Color.HSBtoRGB(obj6, 0.75F, 1.0F), Color.HSBtoRGB((obj6 + 0.18F) % 1.0F, 0.75F, 1.0F)};
                }

                float obj7 = this.ratio1614 * this.ratio1614 * (3.0F - 2.0F * this.ratio1614);
                TargetScanRenderer.process409(
                    this.coord358,
                    this.coord359,
                    this.coord360,
                    this.ratio1622 * this.sliderSetting76.getValue().intValue() / 100.0F,
                    this.ratio1623,
                    this.ratio1616,
                    obj7,
                    this.sliderSetting78.getValue().intValue() / 100.0F,
                    obj5[0],
                    obj5[1],
                    this.ratio1615
                );
            } else {
                Identifier obj2 = null;
                if (!entries145.contains(obj)) {
                    obj2 = TargetPictureTextures.texture(obj);
                    if (obj2 == null) {
                        return;
                    }
                }

                CameraRenderState cameraRenderState = levelRenderContext.levelState().cameraRenderState;
                Vector3f vector3f = new Vector3f(1.0F, 0.0F, 0.0F).rotate(cameraRenderState.orientation);
                Vector3f vector3f2 = new Vector3f(0.0F, 1.0F, 0.0F).rotate(cameraRenderState.orientation);
                int[] ints = this.blendColor24();
                float f = this.ratio1614 * this.ratio1614 * (3.0F - 2.0F * this.ratio1614);
                TargetEffectRenderer.Cube[] cubeArr = new TargetEffectRenderer.Cube[this.squareArray.length];

                for (int i = 0; i < this.squareArray.length; i++) {
                    TargetESPModule.Square obj3 = this.squareArray[i];
                    float[] floats = new float[48];

                    for (int i2 = 0; i2 < 16; i2++) {
                        double[] obj4 = this.compute233(obj3, (i2 + 1) * 0.04F);
                        floats[i2 * 3] = (float)(obj4[0] - cameraRenderState.pos.x);
                        floats[i2 * 3 + 1] = (float)(obj4[1] - cameraRenderState.pos.y);
                        floats[i2 * 3 + 2] = (float)(obj4[2] - cameraRenderState.pos.z);
                    }

                    cubeArr[i] = new TargetEffectRenderer.Cube(
                        (float)(obj3.coord355 - cameraRenderState.pos.x),
                        (float)(obj3.coord356 - cameraRenderState.pos.y),
                        (float)(obj3.coord357 - cameraRenderState.pos.z),
                        floats
                    );
                }

                float[] obj8 = new float[this.entries148.size() * 5];

                for (int i3 = 0; i3 < this.entries148.size(); i3++) {
                    TargetESPModule.Spark obj9 = (TargetESPModule.Spark)this.entries148.get(i3);
                    obj8[i3 * 5] = (float)(obj9.coord346 - cameraRenderState.pos.x);
                    obj8[i3 * 5 + 1] = (float)(obj9.coord347 - cameraRenderState.pos.y);
                    obj8[i3 * 5 + 2] = (float)(obj9.coord348 - cameraRenderState.pos.z);
                    obj8[i3 * 5 + 3] = 1.0F - obj9.ratio1605 / obj9.ratio1606;
                    obj8[i3 * 5 + 4] = obj9.ratio1607;
                }

                TargetEffectRenderer.render182(
                    levelRenderContext.submitNodeCollector(),
                    levelRenderContext.poseStack(),
                    new TargetEffectRenderer.Params(
                        obj,
                        this.ratio1616,
                        f,
                        this.sliderSetting76.getValue().intValue() / 100.0F,
                        this.sliderSetting78.getValue().intValue() / 100.0F,
                        ints[0],
                        ints[1],
                        this.colorMode("Rainbow"),
                        this.ratio1615,
                        vector3f,
                        vector3f2,
                        cubeArr,
                        (float)(this.coord358 - cameraRenderState.pos.x),
                        (float)(this.coord359 - cameraRenderState.pos.y),
                        (float)(this.coord360 - cameraRenderState.pos.z),
                        this.ratio1622,
                        this.ratio1623,
                        obj2,
                        this.tintimageSetting.getValue(),
                        obj8,
                        this.importedTargetHealth,
                        this.bloomCount.getValue().intValue()
                    )
                );
            }
        }
    }

    private double[] compute233(TargetESPModule.Square square, float f) {
        double obj = this.ratio1617 - f;
        double[] doubles = (double[])square.arrayDeque17.peekFirst();
        if (doubles == null) {
            return new double[]{square.coord355, square.coord356, square.coord357};
        }

        for (double[] doubles2 : (Iterable<double[]>)(Object)(square.arrayDeque17)) {
            if (doubles2[0] >= obj) {
                double obj2 = doubles2[0] - doubles[0];
                double d = obj2 <= 1.0E-6 ? 1.0 : Mth.clamp((obj - doubles[0]) / obj2, 0.0, 1.0);
                return new double[]{doubles[1] + (doubles2[1] - doubles[1]) * d, doubles[2] + (doubles2[2] - doubles[2]) * d, doubles[3] + (doubles2[3] - doubles[3]) * d};
            }

            doubles = doubles2;
        }

        return new double[]{doubles[1], doubles[2], doubles[3]};
    }

    private static double compute234(double d) {
        return d * d;
    }

    public TargetEffectRenderer.Params previewParams(float seconds) {
        int[] colors=this.blendColor24();
        String mode=this.choiceSetting23.getValue();
        Identifier image=entries145.contains(mode)?null:TargetPictureTextures.texture(mode);
        float time=seconds*this.sliderSetting77.getValue()/10F;
        TargetEffectRenderer.Cube[] cubes=new TargetEffectRenderer.Cube[this.squaresSetting.getValue()];
        for(int index=0;index<cubes.length;index++) {
            double angle=time+index*Math.PI*2/cubes.length;
            cubes[index]=new TargetEffectRenderer.Cube((float)Math.cos(angle)*.7F,.9F+(float)Math.sin(angle)*.4F,
                (float)Math.sin(angle)*.7F,new float[48]);
        }
        return new TargetEffectRenderer.Params(mode,time,1,this.sliderSetting76.getValue()/100F,
            this.sliderSetting78.getValue()/100F,colors[0],colors[1],this.colorMode("Rainbow"),0,
            new Vector3f(1,0,0),new Vector3f(0,1,0),cubes,0,0,0,.6F,1.8F,image,
            this.tintimageSetting.getValue(),new float[0],20,this.bloomCount.getValue());
    }

    private int[] blendColor24() {
        return this.getColors();
    }

    private boolean lmb_pruneAnchors_0(TargetESPModule.Anchor anchor) {
        if (anchor == this.anchor5) {
            return false;
        }

        for (TargetESPModule.Square square : this.squareArray) {
            if (square.anchor1 == anchor || square.anchor4 == anchor || square.anchor3 == anchor) {
                return false;
            }
        }

        return true;
    }

    private boolean lmb_new_3() {
        return entries145.contains(this.choiceSetting23.getValue());
    }

    private boolean lmb_new_2() {
        return entries145.contains(this.choiceSetting23.getValue()) || this.tintimageSetting.getValue();
    }

    private boolean lmb_new_1() {
        return !entries145.contains(this.choiceSetting23.getValue());
    }

    private boolean lmb_new_0() {
        return entries146.contains(this.choiceSetting23.getValue());
    }

    public static Runnable makeRunnable306(TargetESPModule targetESPModule) {
        return () -> { TargetESPModule.writeValue874(targetESPModule); };
    }

    public static BooleanSupplier makeBooleanSupplier55(TargetESPModule targetESPModule) {
        return () -> TargetESPModule.readValue1148(targetESPModule);
    }

    public static BooleanSupplier makeBooleanSupplier56(TargetESPModule targetESPModule) {
        return () -> TargetESPModule.readValue1149(targetESPModule);
    }

    public static BooleanSupplier makeBooleanSupplier57(TargetESPModule targetESPModule) {
        return () -> TargetESPModule.readValue1150(targetESPModule);
    }

    public static BooleanSupplier makeBooleanSupplier58(TargetESPModule targetESPModule) {
        return () -> TargetESPModule.readValue1151(targetESPModule);
    }

    public static Predicate<TargetESPModule.Anchor> makePredicate48(TargetESPModule targetESPModule) {
        return (_p0) -> TargetESPModule.readValue1152(targetESPModule, (TargetESPModule.Anchor)_p0);
    }

    public static void writeValue874(TargetESPModule targetESPModule) {
        targetESPModule.process342();
    }

    public static boolean readValue1148(TargetESPModule targetESPModule) {
        return targetESPModule.lmb_new_0();
    }

    public static boolean readValue1149(TargetESPModule targetESPModule) {
        return targetESPModule.lmb_new_1();
    }

    public static boolean readValue1150(TargetESPModule targetESPModule) {
        return targetESPModule.lmb_new_2();
    }

    public static boolean readValue1151(TargetESPModule targetESPModule) {
        return targetESPModule.lmb_new_3();
    }

    public static boolean readValue1152(TargetESPModule targetESPModule, TargetESPModule.Anchor anchor) {
        return targetESPModule.lmb_pruneAnchors_0(anchor);
    }

    static {
        List obj = List.of("Squares", "Ghosts", "Cubes", "Ring", "Helix", "Scan", "Crystals", "Swords", "Bloom", "Skull", "Circle", "Sakura", "Roses", "Cube", "Lightning");
        entries145 = obj;
        List list = List.of("Squares", "Ghosts", "Cubes");
        entries146 = list;
    }

    public static final class Anchor {
        public final LivingEntity livingEntity5;
        public double coord340;
        public double coord341;
        public double coord342;
        public double coord343;
        public double coord344;
        public double coord345;
        public float ratio1603 = 0.6F;
        public float ratio1604 = 1.8F;
        public boolean enabled477;

        public Anchor(LivingEntity living) {
            this.livingEntity5 = living;
        }
    }

    public static final class Spark {
        public double coord346;
        public double coord347;
        public double coord348;
        public double coord349;
        public double coord350;
        public double coord351;
        public float ratio1605;
        public float ratio1606;
        public float ratio1607;
    }

    public static final class Square {
        public TargetESPModule.Anchor anchor1;
        public TargetESPModule.Anchor anchor3;
        public TargetESPModule.Anchor anchor4;
        public float ratio1608;
        public float ratio1609;
        public float ratio1610;
        public float ratio1611;
        public double coord352;
        public double coord353;
        public double coord354;
        public double coord355;
        public double coord356;
        public double coord357;
        public final ArrayDeque arrayDeque17 = new ArrayDeque();
    }
}
