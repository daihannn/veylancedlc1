package ru.veylance.client.hud;
import ru.veylance.client.gui.FontRenderer;
import ru.veylance.client.gui.GuiShapeRenderer;
import ru.veylance.client.util.TextValueAnimator;

import java.util.Optional;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public final class HudDrawing {
    public static final int count396 = -1;
    public static int count397 = -8090625;
    public static final int count398 = 1090519039;
    public static final int count399 = 654311423;
    public static final int count400 = 452984831;
    public static final int count401 = -5898380;
    public static final int count402 = -26013;
    public static final int count403 = -44719;
    public static final float ratio854 = 13.0F;
    public static final float ratio855 = 15.0F;
    public static final float ratio856 = 14.0F;
    public static final float ratio857 = 32.0F;
    public static final float ratio858 = 3.0F;
    public static final float ratio859 = 21.0F;
    private static final float ratio860 = 38.0F;
    public static final FontRenderer.Face face22;
    private static final GuiShapeRenderer guiShapeRenderer24;
    private static final TextValueAnimator textValueAnimator1;
    private static final TextValueAnimator.Measure measure31;
    private static long stamp122;
    public static float ratio861;

    private HudDrawing() {
    }

    public static void reset21() {
        textValueAnimator1.clear();
    }

    public static void process133(String str) {
        textValueAnimator1.remove(str);
    }

    public static void process132(long l) {
        stamp122 = l;
    }

    private static long computeKey6() {
        return stamp122 == 0L ? System.nanoTime() : stamp122;
    }

    public static void render134(GuiGraphicsExtractor graphics, float f, float f2, float f3, float f4) {
        glass(graphics, f, f2, f3, f4);
        render135(graphics, f, f2, f3, f4);
    }

    public static void render135(GuiGraphicsExtractor graphics, float f, float f2, float f3, float f4) {
        render130(graphics, f + f3 - 14.0F, f2 + 6.0F, count397, false);
        render130(graphics, f + 6.0F, f2 + f4 - 14.0F, 654311423, true);
    }

    public static void glass(GuiGraphicsExtractor graphics, float f, float f2, float f3, float f4) {
        guiShapeRenderer24.box(graphics, f, f2, f3, f4, 12.0F, GuiShapeRenderer.Style.HUD_GLASS, 255, 0);
    }

    private static void render130(GuiGraphicsExtractor graphics, float f, float f2, int i, boolean flag) {
        guiShapeRenderer24.render186(graphics, f, f2, 8.0F, 8.0F, 0.0F, i, flag ? 4001 : 4000);
    }

    public static void grid(GuiGraphicsExtractor graphics, int i) {
        if (i > 0) {
            float obj = HudRenderer.scale(graphics.guiWidth(), graphics.guiHeight());
            float f = 1.0F / Math.max(obj, 0.001F);
            float f2 = graphics.guiWidth() / obj;
            float f3 = graphics.guiHeight() / obj;
            int i2 = Math.max(1, Math.round(f2 / 40.0F));
            int i3 = Math.max(1, Math.round(f3 / 40.0F));

            for (int i4 = 0; i4 <= i2; i4++) {
                float obj2 = i4 * f2 / i2;
                guiShapeRenderer24.box(graphics, obj2, 0.0F, f, f3, 0.0F, GuiShapeRenderer.Style.SLOT, i, 0);
            }

            for (int i5 = 0; i5 <= i3; i5++) {
                float obj3 = i5 * f3 / i3;
                guiShapeRenderer24.box(graphics, 0.0F, obj3, f2, f, 0.0F, GuiShapeRenderer.Style.SLOT, i, 0);
            }
        }
    }

    public static float approach(float f, float f2, float f3) {
        return approach(f, f2, f3, 12.0F);
    }

    public static float approach(float f, float f2, float f3, float f4) {
        float obj = f + (f2 - f) * (1.0F - (float)Math.exp(-f3 * f4));
        return Math.abs(f2 - obj) < 0.01F ? f2 : obj;
    }

    public static void ring(GuiGraphicsExtractor graphics, float f, float f2, float f3, float f4, int i) {
        float obj = 0.84F + 0.16F * (0.5F + 0.5F * (float)Math.sin(ratio861 * 2.8F + i));
        int i2 = Math.round(Math.max(0.0F, Math.min(1.0F, f4)) * 255.0F);
        guiShapeRenderer24.box(graphics, f, f2, f3, f3, f3 * 0.5F, GuiShapeRenderer.Style.RING, Math.round(255.0F * obj), i2);
    }

    public static float compute107(String str) {
        return 26.0F + measure22(str);
    }

    public static float compute108(String str, String str2) {
        return 26.0F + compute110(str, str2);
    }

    public static void render136(GuiGraphicsExtractor graphics, float f, float f2, String str) {
        float obj = compute107(str);
        guiShapeRenderer24.box(graphics, f, f2, obj, 21.0F, 4.0F, GuiShapeRenderer.Style.CHIP, 26, 0);
        text(graphics, str, f + 22.0F, f2 + 3.0F, -1);
    }

    public static void render137(GuiGraphicsExtractor graphics, float f, float f2, String str, String str2) {
        float obj = compute108(str, str2);
        guiShapeRenderer24.box(graphics, f, f2, obj, 21.0F, 4.0F, GuiShapeRenderer.Style.CHIP, 26, 0);
        compute109(graphics, str, str2, f + 22.0F, f2 + 3.0F, -1);
    }

    public static float compute100(int i) {
        return (float)Math.sin(ratio861 * 2.4F + i) * 0.7F;
    }

    public static float text(GuiGraphicsExtractor graphics, String str, float f, float f2, int i) {
        return text(graphics, str, f, f2, 13.0F, i);
    }

    public static float text(GuiGraphicsExtractor graphics, String str, float f, float f2, float f3, int i) {
        guiShapeRenderer24.text(graphics, face22, str, f, f2, f3, i);
        return invoke6(str, f3);
    }

    public static float measure22(String str) {
        return invoke6(str, 13.0F);
    }

    public static float invoke6(String str, float f) {
        return FontRenderer.INSTANCE.width(face22, str, f);
    }

    public static float compute110(String str, String str2) {
        return invoke8(str, str2, 13.0F);
    }

    public static float invoke8(String str, String str2, float f) {
        return TextValueAnimator.animatedWidth(textValueAnimator1.sample(str, str2, computeKey6()), textValueAnimator1.layout(str, f, measure31));
    }

    public static float compute109(GuiGraphicsExtractor graphics, String str, String str2, float f, float f2, int i) {
        return invoke7(graphics, str, str2, f, f2, 13.0F, i, false);
    }

    public static float invoke7(GuiGraphicsExtractor graphics, String str, String str2, float f, float f2, float f3, int i, boolean flag) {
        TextValueAnimator.Snapshot obj = textValueAnimator1.sample(str, str2, computeKey6());
        TextValueAnimator.TextLayout textLayout = textValueAnimator1.layout(str, f3, measure31);
        float f4 = textLayout.width();
        float f5 = flag ? f - textLayout.valueWidth() : f;
        if (!obj.transitioning()) {
            guiShapeRenderer24.text(graphics, face22, obj.value(), f5, f2, f3, i);
            return textLayout.valueWidth();
        }

        float obj2 = FontRenderer.INSTANCE.lineHeight(face22, f3);
        guiShapeRenderer24.render184(graphics, (flag ? f - f4 : f) - 2.0F, f2 - 1.0F, f4 + 4.0F, obj2 + 2.0F);
        float f6 = flag ? f - textLayout.previousWidth() : f;
        float f7 = f2 + obj.outgoingOffset(obj2);
        float f8 = f2 + obj.incomingOffset(obj2);
        if (!textLayout.runs().isEmpty()) {
            for (TextValueAnimator.Run run : textLayout.runs()) {
                if (!run.changed()) {
                    guiShapeRenderer24.text(graphics, face22, run.value(), f5 + run.offset(), f2, f3, i);
                } else {
                    guiShapeRenderer24.text(graphics, face22, run.previous(), f6 + run.previousOffset(), f7, f3, i);
                    guiShapeRenderer24.text(graphics, face22, run.value(), f5 + run.offset(), f8, f3, i);
                }
            }
        } else {
            guiShapeRenderer24.text(graphics, face22, obj.previous(), f6, f7, f3, i);
            guiShapeRenderer24.text(graphics, face22, obj.value(), f5, f8, f3, i);
        }

        guiShapeRenderer24.draw37();
        return TextValueAnimator.animatedWidth(obj, textLayout);
    }

    public static void icon(GuiGraphicsExtractor graphics, String str, float f, float f2, float f3, int i) {
        guiShapeRenderer24.icon(graphics, str, f, f2, f3, count397);
    }

    public static float compute102(GuiGraphicsExtractor graphics, String str, float f, float f2, String str2, int i, int i2) {
        icon(graphics, str, f, f2, 14.0F, i2);
        if (str2.isEmpty()) {
            return f + 18.0F;
        }

        text(graphics, str2, f + 18.0F, f2, i);
        return f + 18.0F + measure22(str2);
    }

    public static float compute103(GuiGraphicsExtractor graphics, String str, String str2, float f, float f2, String str3, int i, int i2) {
        icon(graphics, str2, f, f2, 14.0F, i2);
        return f + 18.0F + compute109(graphics, str, str3, f + 18.0F, f2, i);
    }

    public static void dot(GuiGraphicsExtractor graphics, float f, float f2, float f3, int i, int i2) {
        float obj = 0.7F + 0.3F * (0.5F + 0.5F * (float)Math.sin(ratio861 * 3.0F + i2));
        int i3 = Math.round((i >>> 24 & 0xFF) * obj) << 24 | i & 16777215;
        guiShapeRenderer24.dot(graphics, f, f2, f3, i3);
    }

    public static float compute106(GuiGraphicsExtractor graphics, float f, float f2) {
        guiShapeRenderer24.box(graphics, f, f2, 3.0F, 4.0F, 1.0F, GuiShapeRenderer.Style.SLOT, 38, 0);
        return f + 3.0F;
    }

    public static float compute98(GuiGraphicsExtractor graphics, float f, float f2, int i, String str, boolean flag) {
        String obj = Integer.toString(i);
        text(graphics, obj, f, f2, -1);
        float f3 = f + measure22(obj);
        text(graphics, str, f3, f2, count397);
        float f4 = f3 + measure22(str);
        if (!flag) {
            return f4;
        }

        text(graphics, " ; ", f4, f2, 654311423);
        return f4 + measure22(" ; ");
    }

    public static float compute99(GuiGraphicsExtractor graphics, String str, float f, float f2, int i, String str2, boolean flag) {
        String obj = Integer.toString(i);
        float f3 = f + compute109(graphics, str, obj, f, f2, -1);
        text(graphics, str2, f3, f2, count397);
        float f4 = f3 + measure22(str2);
        if (!flag) {
            return f4;
        }

        text(graphics, " ; ", f4, f2, 654311423);
        return f4 + measure22(" ; ");
    }

    public static void item(GuiGraphicsExtractor graphics, ItemStack stack, float f, float f2, float f3) {
        if (!stack.isEmpty() && !(f3 <= 0.0F)) {
            float[] obj = GuiShapeRenderer.compute249(graphics, f, f2, f3);
            f = obj[0];
            f2 = obj[1];
            f3 = obj[2];
            graphics.pose().pushMatrix();
            graphics.pose().translate(f, f2);
            graphics.pose().scale(f3 / 16.0F, f3 / 16.0F);
            graphics.item(stack, 0, 0);
            graphics.pose().popMatrix();
        }
    }

    public static void render133(GuiGraphicsExtractor graphics, Minecraft mc, Player player, float f, float f2, float f3) {
        PlayerInfo obj = mc.getConnection() == null ? null : mc.getConnection().getPlayerInfo(player.getUUID());
        if (obj == null) {
            icon(graphics, "hud-user", f, f2, f3, 0);
        } else {
            Identifier obj2 = obj.getSkin().body().texturePath();
            float[] floats = GuiShapeRenderer.compute249(graphics, f, f2, f3);
            f = floats[0];
            f2 = floats[1];
            f3 = floats[2];
            float f4 = f3 * 0.24F;
            guiShapeRenderer24.render190(graphics, obj2, f, f2, f3, f3, f4, 0.125F, 0.25F, 0.125F, 0.25F, -1, true);
            guiShapeRenderer24.render190(graphics, obj2, f, f2, f3, f3, f4, 0.625F, 0.75F, 0.125F, 0.25F, -1, true);
        }
    }

    public static void render132(GuiGraphicsExtractor graphics, LivingEntity living, float f, float f2, boolean flag) {
        EquipmentSlot[] obj = flag
            ? new EquipmentSlot[]{
                EquipmentSlot.MAINHAND, EquipmentSlot.OFFHAND, EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET
            }
            : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
        float f3 = flag ? 13.0F : 15.0F;
        guiShapeRenderer24.box(graphics, f - 3.0F, f2 - 3.0F, obj.length * f3 + 3.0F, 19.0F, 4.0F, GuiShapeRenderer.Style.CHIP, 26, 0);

        for (int i = 0; i < obj.length; i++) {
            ItemStack itemBySlot = living.getItemBySlot(obj[i]);
            float f4 = f + i * f3;
            if (itemBySlot.isEmpty()) {
                guiShapeRenderer24.icon(graphics, "hud-x", f4, f2 + 1.0F, 9.0F, 654311423);
            } else {
                item(graphics, itemBySlot, f4, f2, 11.0F);
            }
        }
    }

    public static String resolveLabel31(String str, float f) {
        if (measure22(str) <= f) {
            return str;
        }

        int obj = str.length();

        while (obj > 0) {
            obj = str.offsetByCodePoints(obj, -1);
            String str2 = str.substring(0, obj) + "…";
            if (measure22(str2) <= f) {
                return str2;
            }
        }

        return "";
    }

    public static void render131(GuiGraphicsExtractor graphics, MobEffectInstance mobEffectInstance, float f, float f2, float f3) {
        Optional obj = mobEffectInstance.getEffect().unwrapKey();
        if (!obj.isEmpty() && !(f3 <= 0.0F)) {
            float[] obj2 = GuiShapeRenderer.compute249(graphics, f, f2, f3);
            f = obj2[0];
            f2 = obj2[1];
            f3 = obj2[2];
            Identifier id = ((ResourceKey)obj.get()).identifier();
            Identifier id2 = Identifier.fromNamespaceAndPath(id.getNamespace(), "textures/mob_effect/" + id.getPath() + ".png");
            graphics.pose().pushMatrix();
            graphics.pose().translate(f + f3 * 0.5F, f2 + f3 * 0.5F);
            graphics.pose().scale(f3 / 18.0F, f3 / 18.0F);
            graphics.pose().translate(-9.0F, -9.0F);
            guiShapeRenderer24.render187(graphics, id2, 0.0F, 0.0F, 18.0F, 18.0F, 0.0F, 1.0F, 0.0F, 1.0F, -1);
            graphics.pose().popMatrix();
        }
    }

    public static float chip(GuiGraphicsExtractor graphics, float f, float f2, String str, String str2, boolean flag) {
        float obj = str == null ? 0.0F : 17.0F;
        float f3 = 8.0F + obj + measure22(str2);
        if (!flag) {
            return f3;
        }

        guiShapeRenderer24.box(graphics, f, f2, f3, 21.0F, 4.0F, GuiShapeRenderer.Style.CHIP, 26, 0);
        float f4 = f + 4.0F;
        if (str != null) {
            icon(graphics, str, f4, f2 + 4.5F, 12.0F, str2.hashCode());
            f4 += obj;
        }

        text(graphics, str2, f4, f2 + 3.0F, -1);
        return f3;
    }

    public static float compute101(GuiGraphicsExtractor graphics, float f, float f2, String str, String str2, String str3, boolean flag) {
        float obj = str == null ? 0.0F : 17.0F;
        float f3 = 8.0F + obj + compute110(str2, str3);
        if (!flag) {
            return f3;
        }

        guiShapeRenderer24.box(graphics, f, f2, f3, 21.0F, 4.0F, GuiShapeRenderer.Style.CHIP, 26, 0);
        if (str != null) {
            icon(graphics, str, f + 4.0F, f2 + 4.5F, 12.0F, str2.hashCode());
        }

        invoke7(graphics, str2, str3, f + f3 - 4.0F, f2 + 3.0F, 13.0F, -1, true);
        return f3;
    }

    public static float compute104(float f) {
        float obj = Math.max(0.0F, f);
        float f2 = Math.min(1.0F, obj);
        f2 = f2 * f2 * (3.0F - 2.0F * f2);
        return 38.0F + 23.0F * f2 + obj * 21.0F + Math.max(0.0F, obj - 1.0F) * 8.0F;
    }

    public static float compute105(float f, int i) {
        return f + 48.615F + i * 29.0F;
    }

    public static void list(GuiGraphicsExtractor graphics, float f, float f2, float f3, String str, String str2, float f4) {
        float obj = compute104(f4);
        guiShapeRenderer24.box(graphics, f, f2, f3, obj, 12.0F, GuiShapeRenderer.Style.HUD_GLASS, 255, Math.round(38.0F));
        text(graphics, str, f + 15.0F, f2 + 10.5F, 15.0F, -1);
        icon(graphics, str2, f + f3 - 30.0F, f2 + 11.0F, 16.0F, str.hashCode());
        if (!(f4 < 0.2F)) {
            float obj2 = Math.min(1.0F, (f4 - 0.2F) / 0.35F);
            int i = (int)(obj2 * 255.0F) << 24 | count397 & 16777215;
            int i2 = Math.round(obj2 * 38.0F) << 24 | 16777215;
            render130(graphics, f + f3 - 14.0F, f2 + 38.0F + 5.0F, i, false);
            render130(graphics, f + 6.0F, f2 + obj - 14.0F, i2, true);
            float guiScale = Minecraft.getInstance().getWindow().getGuiScale();
            float f5 = (float)Math.hypot(graphics.pose().m00(), graphics.pose().m01()) * guiScale;
            float f6 = (graphics.pose().m01() * f + graphics.pose().m11() * f2 + graphics.pose().m21()) * guiScale;
            float f7 = f6 + Math.round(38.0F * f5);
            float f8 = f2 + ((float)Math.ceil(f7 - 0.5F) - f6) / f5;
            guiShapeRenderer24.render191(graphics, f, f8, f3, 1.0F / f5, 0.0F, Math.round(obj2 * 26.0F) << 24 | 16777215);
        }
    }

    public static boolean check55(float f, float f2, float f3) {
        return f3 + 21.0F <= f + f2 - 6.0F;
    }

    public static String clock(int i) {
        if (i < 0) {
            return "**:**";
        }

        int obj = Math.max(0, i / 20);
        return obj / 60 + ":" + (obj % 60 < 10 ? "0" : "") + obj % 60;
    }

    public static String resolveLabel32(String str) {
        return str.length() <= 12 ? str : str.substring(0, 11) + "…";
    }

    private static TextValueAnimator.Measure resolveMeasure() {
        return ((TextValueAnimator.Measure)((_p0, _p1) -> HudDrawing.invoke6(_p0, _p1)));
    }

    static {
        FontRenderer.Face geistSemibold = FontRenderer.Face.GEIST_SEMIBOLD;
        face22 = geistSemibold;
        GuiShapeRenderer instance = GuiShapeRenderer.INSTANCE;
        guiShapeRenderer24 = instance;
        TextValueAnimator textValueAnimator = new TextValueAnimator();
        textValueAnimator1 = textValueAnimator;
        TextValueAnimator.Measure measure = resolveMeasure();
        measure31 = measure;
    }

}
