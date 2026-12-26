package ru.veylance.client.module.visuals;
import ru.veylance.client.module.ActionSetting;
import ru.veylance.client.module.combat.killaura.AttackAuraModule;
import ru.veylance.client.module.BooleanSetting;
import ru.veylance.client.module.ChoiceSetting;
import ru.veylance.client.module.ClientModule;
import ru.veylance.client.util.EditableSprite;
import ru.veylance.client.gui.GuiShapeRenderer;
import ru.veylance.client.module.ModuleCategory;
import ru.veylance.client.module.ModuleRegistry;
import ru.veylance.client.util.ModuleSuspension;
import ru.veylance.client.gui.ParticleEditorScreen;
import ru.veylance.client.util.RenderColors;
import ru.veylance.client.module.SliderSetting;
import ru.veylance.client.module.StringSetting;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BooleanSupplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import ru.veylance.client.util.Exceptions;

public final class CrosshairModule extends ClientModule implements EditableSprite {
    private static final int count1108 = 16;
    private static final List entries124;
    private final ChoiceSetting modeSetting;
    private final ActionSetting editorSetting;
    private final SliderSetting sizeSetting;
    private final SliderSetting gapSetting;
    private final SliderSetting thicknessSetting;
    private final SliderSetting spinSetting;
    private final BooleanSetting dynamicSetting;
    private final BooleanSetting cooldownSetting;
    private final BooleanSetting targettintSetting;
    private final BooleanSetting hitmarkerSetting;
    private final StringSetting pixelsSetting;
    private static long stamp422;
    private static long stamp423;
    private static long stamp424;
    private static long stamp425;
    private static float ratio1411;
    private static float ratio1412;
    private static float ratio1413;
    private static float ratio1414;
    private static float ratio1415;
    private static float ratio1416;
    private static float ratio1417;
    private static float ratio1418;
    private static float ratio1419;
    private static float ratio1420;
    private static final Map table96;
    private static int count1109 = -1;
    private String label398;
    private int[] countArray57;

    public CrosshairModule() {
        super("crosshair", "Crosshair", ModuleCategory.VISUALS, "hud-eye", 0.0F, false);
        this.modeSetting = (ChoiceSetting)this.addSetting(new ChoiceSetting("mode", "Mode", entries124, "Cross + Dot"));
        this.editorSetting = (ActionSetting)this.addSetting(
            new ActionSetting("editor", "Crosshair editor", "Нарисовать свой прицел 16×16", "edit", "Рисовать", makeRunnable92(this))
        );
        this.sizeSetting = (SliderSetting)this.addSetting(new SliderSetting("size", "Size", 2, 14, 1, 5, "px"));
        this.gapSetting = (SliderSetting)this.addSetting(new SliderSetting("gap", "Gap", 0, 10, 1, 3, "px"));
        this.thicknessSetting = (SliderSetting)this.addSetting(new SliderSetting("thickness", "Thickness", 5, 30, 1, 10, "px", 10));
        this.spinSetting = (SliderSetting)this.addSetting(new SliderSetting("spin", "Spin speed", 0, 60, 1, 18, "", 10));
        this.dynamicSetting = (BooleanSetting)this.addSetting(new BooleanSetting("dynamic", "Dynamic spread", true));
        this.cooldownSetting = (BooleanSetting)this.addSetting(new BooleanSetting("cooldown", "Cooldown ring", true));
        this.targettintSetting = (BooleanSetting)this.addSetting(new BooleanSetting("targettint", "Target tint", true));
        this.hitmarkerSetting = (BooleanSetting)this.addSetting(new BooleanSetting("hitmarker", "Hit marker", true));
        this.pixelsSetting = (StringSetting)this.addSetting(new StringSetting("pixels", "Pixels", formatText15()));
        this.countArray57 = new int[256];
        this.addColorSettings(210, 260, "White");
        this.editorSetting.setVisibility(makeBooleanSupplier24(this));
        this.spinSetting.setVisibility(makeBooleanSupplier33(this));
    }

    public static CrosshairModule active() {
        CrosshairModule obj = ModuleRegistry.INSTANCE == null ? null : (CrosshairModule)ModuleRegistry.INSTANCE.getByClass(CrosshairModule.class);
        return obj != null && obj.isEnabled() && !ModuleSuspension.isSuspended() ? obj : null;
    }

    public static void process286(Entity entity) {
        stamp423 = System.nanoTime();
        count1109 = entity.getId();
    }

    @Override
    public String editorTitle() {
        return "Crosshair Editor";
    }

    @Override
    public int[] getArgbPixels() {
        try {
            String pixelsValue = this.pixelsSetting.getValue();
            if (!pixelsValue.equals(this.label398)) {
                this.label398 = pixelsValue;
                int[] ints = new int[256];

                for (int i = 0; i < 256 && pixelsValue.length() >= (i + 1) * 8; i++) {
                    try {
                        ints[i] = (int)Long.parseLong(pixelsValue.substring(i * 8, i * 8 + 8), 16);
                    } catch (NumberFormatException numberFormatException) {
                    }
                }

                this.countArray57 = ints;
            }

            return (int[])this.countArray57.clone();
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    @Override
    public void setArgbPixels(int[] pixels) {
        StringBuilder stringBuilder = new StringBuilder(2048);

        for (int i = 0; i < 256; i++) {
            stringBuilder.append(String.format("%08X", pixels[i]));
        }

        this.pixelsSetting.setValue(stringBuilder.toString());
        this.modeSetting.setValue("Custom");
    }

    private static String formatText15() {
        StringBuilder stringBuilder = new StringBuilder(2048);

        for (int i = 0; i < 16; i++) {
            for (int i2 = 0; i2 < 16; i2++) {
                boolean obj = (i2 == 7 || i2 == 8) && (i < 5 || i > 10) || (i == 7 || i == 8) && (i2 < 5 || i2 > 10);
                stringBuilder.append(obj ? "FFFFFFFF" : "00000000");
            }
        }

        return stringBuilder.toString();
    }

    private static float compute206(float f, float f2, float f3, float f4) {
        return f + (f2 - f) * (1.0F - (float)Math.exp(-f3 * f4));
    }

    public void draw(GuiGraphicsExtractor graphics) {
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        if (player != null) {
            long obj = System.nanoTime();
            if (stamp422 == 0L || obj - stamp422 > 250000000L) {
                stamp425 = obj;
                ratio1417 = 0.0F;
            }

            float obj2 = stamp422 == 0L ? 0.016666668F : Math.min(0.05F, (float)(obj - stamp422) / 1.0E9F);
            stamp422 = obj;
            ratio1417 = compute206(ratio1417, 1.0F, obj2, 10.0F);
            if (count1109 >= 0 && minecraft.level != null && obj - stamp423 < 1000000000L) {
                Entity entity = minecraft.level.getEntity(count1109);
                if (entity instanceof LivingEntity && ((LivingEntity)entity).isDeadOrDying() && stamp424 < stamp423) {
                    stamp424 = obj;
                }
            }

            float obj4 = (float)player.getDeltaMovement().horizontalDistance();
            float f8 = this.dynamicSetting.getValue() ? Math.min(7.0F, obj4 * 18.0F + (player.onGround() ? 0 : 3) + (player.isCrouching() ? -1 : 0)) : 0.0F;
            ratio1411 = compute206(ratio1411, Math.max(0.0F, f8), obj2, 12.0F);
            Entity crosshairPickEntity = minecraft.crosshairPickEntity;
            boolean flag;
            if (crosshairPickEntity instanceof LivingEntity && ((LivingEntity)crosshairPickEntity).isAlive()) {
                flag = true;
            } else {
                flag = false;
            }

            boolean obj3 = flag;
            AttackAuraModule attackAuraModule = (AttackAuraModule)ModuleRegistry.INSTANCE.getByClass(AttackAuraModule.class);
            if (attackAuraModule != null && attackAuraModule.isEnabled() && attackAuraModule.resolveLivingEntity4() != null) {
                obj3 = true;
            }

            ratio1412 = compute206(ratio1412, this.targettintSetting.getValue() && obj3 ? 1.0F : 0.0F, obj2, 14.0F);
            ratio1413 = compute206(ratio1413, player.getAttackStrengthScale(0.0F), obj2, 20.0F);
            ratio1414 = compute206(ratio1414, this.cooldownSetting.getValue() && ratio1413 < 0.985F ? 1.0F : 0.0F, obj2, ratio1413 < 0.985F ? 18.0F : 7.0F);
            ratio1415 = compute206(ratio1415, this.colorMode("White") ? 1.0F : 0.0F, obj2, 10.0F);
            if (ratio1418 < 0.0F) {
                ratio1418 = this.sizeSetting.getValue().intValue();
                ratio1419 = this.gapSetting.getValue().intValue();
                ratio1420 = this.thicknessSetting.getValue().intValue() / 10.0F;
            }

            ratio1418 = compute206(ratio1418, this.sizeSetting.getValue().intValue(), obj2, 12.0F);
            ratio1419 = compute206(ratio1419, this.gapSetting.getValue().intValue(), obj2, 12.0F);
            ratio1420 = compute206(ratio1420, this.thicknessSetting.getValue().intValue() / 10.0F, obj2, 12.0F);

            for (String str : (Iterable<String>)(Object)(entries124)) {
                table96.put(str, ((Float)compute206((Float)table96.getOrDefault(str, 0.0F), str.equals(this.modeSetting.getValue()) ? 1.0F : 0.0F, obj2, 11.0F)));
            }

            float obj5 = (float)(obj - stamp423) / 1.0E9F;
            float f9 = Math.max(0.0F, 1.0F - obj5 / 0.5F);
            ratio1416 = (ratio1416 + obj2 * (this.spinSetting.getValue().intValue() / 10.0F * 120.0F + f9 * f9 * 720.0F)) % 360.0F;
            int[] colors = this.getColors();
            int i = RenderColors.mix(RenderColors.mix(0xFF000000 | colors[0], -1, ratio1415), -42386, ratio1412 * 0.85F) & 16777215;
            GuiShapeRenderer instance = GuiShapeRenderer.INSTANCE;
            float f = graphics.guiWidth() / 2.0F;
            float f2 = graphics.guiHeight() / 2.0F;
            float f3 = 1.0F - Math.min(1.0F, obj5 / 0.18F);
            float f4 = ratio1419 + ratio1411 + f3 * f3 * 2.5F;
            float f5 = instance.opacity();
            instance.draw41(f5 * ratio1417);

            for (String str2 : (Iterable<String>)(Object)(entries124)) {
                float orDefault = (Float)(table96.getOrDefault(str2, 0.0F));
                if (!(orDefault < 0.01F)) {
                    graphics.pose().pushMatrix();
                    graphics.pose().translate(f, f2);
                    float f6 = 0.6F + 0.4F * orDefault;
                    graphics.pose().scale(f6, f6);
                    this.render175(graphics, instance, str2, orDefault, i, f4);
                    graphics.pose().popMatrix();
                }
            }

            if (ratio1414 > 0.01F) {
                float obj6 = Math.max(4.0F, ratio1418 + f4) + 3.5F;
                float f10 = (obj6 - 1.6F) / obj6;
                instance.render189(graphics, f, f2, obj6, f10, 1, 0, 0.0F, computeIndex150(16777215, 0.25F * ratio1414), false);
                float f12 = ratio1413 * 16.0F;
                int i5 = (int)f12;

                for (int i2 = 0; i2 < i5; i2++) {
                    instance.render189(graphics, f, f2, obj6, f10, 16, i2, 0.0F, computeIndex150(i, ratio1414), false);
                }

                if (i5 < 16) {
                    instance.render189(graphics, f, f2, obj6, f10, 16, i5, 0.0F, computeIndex150(i, ratio1414 * (f12 - i5)), false);
                }
            }

            if (this.hitmarkerSetting.getValue() && obj5 < 0.45F) {
                boolean obj7 = stamp424 >= stamp423 && obj - stamp424 < 700000000L;
                float f11 = obj5 / 0.45F;
                float f13 = f11 < 0.25F ? compute205(f11 / 0.25F) : 1.0F;
                float f14 = f11 < 0.4F ? 1.0F : 1.0F - (f11 - 0.4F) / 0.6F;
                float f15 = f4 + ratio1418 * 0.6F + 2.0F + f11 * 3.0F;
                float f7 = (4.0F + (obj7 ? 2.5F : 0.0F)) * f13;
                int i3 = computeIndex150(obj7 ? 16731486 : 16777215, f14);
                graphics.pose().pushMatrix();
                graphics.pose().translate(f, f2);
                graphics.pose().rotate((float)Math.toRadians(obj7 ? f11 * 25.0F : 0.0));

                for (int i4 = 0; i4 < 4; i4++) {
                    graphics.pose().pushMatrix();
                    graphics.pose().rotate((float)Math.toRadians(45 + 90 * i4));
                    instance.render191(graphics, f15, -ratio1420 / 2.0F, f7, ratio1420, ratio1420 / 2.0F, i3);
                    graphics.pose().popMatrix();
                }

                graphics.pose().popMatrix();
            }

            instance.draw41(f5);
        }
    }

    private void render175(GuiGraphicsExtractor graphics, GuiShapeRenderer guiShapeRenderer, String str, float f, int i, float f2) {
        int obj = computeIndex150(i, f);
        int i2 = computeIndex150(0, 0.6F * f);
        float f3 = ratio1420;
        switch (str) {
            case "Cross":
            case "Cross + Dot":
                render174(graphics, guiShapeRenderer, -f2 - ratio1418, -f3 / 2.0F, ratio1418, f3, obj, i2);
                render174(graphics, guiShapeRenderer, f2, -f3 / 2.0F, ratio1418, f3, obj, i2);
                render174(graphics, guiShapeRenderer, -f3 / 2.0F, -f2 - ratio1418, f3, ratio1418, obj, i2);
                render174(graphics, guiShapeRenderer, -f3 / 2.0F, f2, f3, ratio1418, obj, i2);
                if (str.equals("Cross + Dot")) {
                    dot(guiShapeRenderer, graphics, Math.max(1.5F, f3 * 1.4F), obj, i2);
                }
                break;
            case "Dot":
                dot(guiShapeRenderer, graphics, Math.max(2.0F, f3 * 2.2F) * (1.0F + ratio1411 * 0.08F), obj, i2);
                break;
            case "Circle":
                float obj4 = ratio1418 + f2;
                guiShapeRenderer.render189(graphics, 0.0F, 0.0F, obj4 + 0.6F, Math.max(0.0F, (obj4 - f3 - 0.6F) / (obj4 + 0.6F)), 1, 0, 0.0F, i2, false);
                guiShapeRenderer.render189(graphics, 0.0F, 0.0F, obj4, Math.max(0.0F, (obj4 - f3) / obj4), 1, 0, 0.0F, obj, false);
                dot(guiShapeRenderer, graphics, 1.5F, obj, i2);
                break;
            case "Shuriken":
                graphics.pose().pushMatrix();
                graphics.pose().rotate((float)Math.toRadians(ratio1416));

                for (int i5 = 0; i5 < 4; i5++) {
                    for (int i6 = 0; i6 < 4; i6++) {
                        graphics.pose().pushMatrix();
                        graphics.pose().rotate((float)Math.toRadians(i5 * 90 + i6 * 11));
                        float f7 = (ratio1418 + 1.5F) * (1.0F - i6 * 0.22F);
                        render174(graphics, guiShapeRenderer, f2 * 0.6F, -f3 / 2.0F, f7, f3, obj, i6 == 0 ? i2 : 0);
                        graphics.pose().popMatrix();
                    }
                }

                graphics.pose().popMatrix();
                dot(guiShapeRenderer, graphics, Math.max(1.5F, f3 * 1.3F), obj, i2);
                break;
            case "Custom":
                int[] argbPixels = this.getArgbPixels();
                float f4 = Math.max(0.5F, ratio1418 * 0.17F);
                float f5 = 16.0F * f4 / 2.0F;

                for (int i3 = 0; i3 < argbPixels.length; i3++) {
                    int obj2 = argbPixels[i3];
                    if (obj2 >>> 24 != 0) {
                        float obj3 = i3 % 16 * f4 - f5;
                        float f6 = i3 / 16 * f4 - f5;
                        int i4 = RenderColors.mix(0xFF000000 | obj2, -42386, ratio1412 * 0.6F) & 16777215;
                        guiShapeRenderer.render191(graphics, obj3, f6, f4, f4, 0.0F, computeIndex150(i4, f * (obj2 >>> 24) / 255.0F));
                    }
                }
        }
    }

    private static void render174(GuiGraphicsExtractor graphics, GuiShapeRenderer guiShapeRenderer, float f, float f2, float f3, float f4, int i, int i2) {
        if (i2 >>> 24 != 0) {
            guiShapeRenderer.render191(graphics, f - 0.6F, f2 - 0.6F, f3 + 1.2F, f4 + 1.2F, 0.8F, i2);
        }

        guiShapeRenderer.render191(graphics, f, f2, f3, f4, Math.min(f3, f4) / 2.0F, i);
    }

    private static void dot(GuiShapeRenderer guiShapeRenderer, GuiGraphicsExtractor graphics, float f, int i, int i2) {
        guiShapeRenderer.render191(graphics, -f / 2.0F - 0.6F, -f / 2.0F - 0.6F, f + 1.2F, f + 1.2F, (f + 1.2F) / 2.0F, i2);
        guiShapeRenderer.render191(graphics, -f / 2.0F, -f / 2.0F, f, f, f / 2.0F, i);
    }

    private static int computeIndex150(int i, float f) {
        return Math.round(Math.max(0.0F, Math.min(1.0F, f)) * 255.0F) << 24 | i & 16777215;
    }

    private static float compute205(float f) {
        float obj = f - 1.0F;
        return 1.0F + 3.2F * obj * obj * obj + 2.2F * obj * obj;
    }

    private boolean lmb_new_3() {
        return "Shuriken".equals(this.modeSetting.getValue());
    }

    private boolean lmb_new_2() {
        return "Custom".equals(this.modeSetting.getValue());
    }

    private void lmb_new_0() {
        Minecraft minecraft = Minecraft.getInstance();
        minecraft.execute(makeRunnable119(this, minecraft));
    }

    private void lmb_new_1(Minecraft mc) {
        mc.gui.setScreen(new ParticleEditorScreen(mc.gui.screen(), this));
    }

    public static Runnable makeRunnable92(CrosshairModule crosshairModule) {
        return () -> { CrosshairModule.writeValue636(crosshairModule); };
    }

    public static BooleanSupplier makeBooleanSupplier24(CrosshairModule crosshairModule) {
        return () -> CrosshairModule.readValue1023(crosshairModule);
    }

    public static BooleanSupplier makeBooleanSupplier33(CrosshairModule crosshairModule) {
        return () -> CrosshairModule.readValue1024(crosshairModule);
    }

    public static Runnable makeRunnable119(CrosshairModule crosshairModule, Minecraft mc) {
        return () -> { CrosshairModule.writeValue637(crosshairModule, mc); };
    }

    public static void writeValue636(CrosshairModule crosshairModule) {
        crosshairModule.lmb_new_0();
    }

    public static boolean readValue1023(CrosshairModule crosshairModule) {
        return crosshairModule.lmb_new_2();
    }

    public static boolean readValue1024(CrosshairModule crosshairModule) {
        return crosshairModule.lmb_new_3();
    }

    public static void writeValue637(CrosshairModule crosshairModule, Minecraft mc) {
        crosshairModule.lmb_new_1(mc);
    }

    static {
        List obj = List.of("Cross", "Dot", "Circle", "Cross + Dot", "Shuriken", "Custom");
        entries124 = obj;
        float f = -1.0F;
        ratio1418 = f;
        HashMap hashMap = new HashMap();
        table96 = hashMap;
    }

}
