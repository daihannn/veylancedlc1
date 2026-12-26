package ru.veylance.client.gui;
import ru.veylance.client.account.AccountManager;
import ru.veylance.client.util.ThemeManager;

import com.mojang.authlib.GameProfile;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.PlayerModelType;
import net.minecraft.world.entity.player.PlayerSkin;
import org.joml.Vector2f;
import ru.veylance.client.util.RecordSupport;

public final class MenuTheme {
    public static final float ratio167 = 1920.0F;
    public static final float ratio168 = 1080.0F;
    public static final int count127 = -657672;
    public static final int count128 = -7432797;
    public static final int count129 = -9518598;
    public static final int count130 = -368045545;
    public static final int count131 = -536080620;
    public static final int count132 = 318767103;
    public static final int count133 = -653521132;
    public static final FontRenderer.Face face13;
    private static final GuiShapeRenderer guiShapeRenderer17;
    private static float ratio169;
    private static float ratio170;
    private static float ratio171;
    private static float ratio172;
    private static int count134;
    private static int count135;
    private static MenuTheme.Layout layout1;
    private static final Map table12;
    private static boolean enabled40;
    public static float ratio173;
    public static float ratio174;
    public static float ratio175;
    public static final float ratio176 = 1.25F;
    private static float ratio177;
    private static float ratio178;
    private static float ratio179;

    private MenuTheme() {
    }

    public static MenuTheme.Layout layout(int i, int i2) {
        float obj = Math.min(i / 1920.0F, i2 / 1080.0F);
        return new MenuTheme.Layout((i - 1920.0F * obj) / 2.0F, (i2 - 1080.0F * obj) / 2.0F, obj);
    }

    public static void background(GuiGraphicsExtractor graphics) {
        background(graphics, 0.0F);
    }

    public static void background(GuiGraphicsExtractor graphics, float f) {
        background(graphics, f, ratio174 * 0.5F, ratio175 * 0.5F, 1.04F);
    }

    public static void background(GuiGraphicsExtractor graphics, float f, float f2, float f3, float f4) {
        guiShapeRenderer17.draw37();
        ratio179 = 0.0F;
        ratio178 = 0.0F;
        ratio177 = 0.0F;
        MenuBackgrounds.animate();
        int i = graphics.guiWidth();
        int i2 = graphics.guiHeight();
        float f5 = Math.max(i / 1920.0F, i2 / 1080.0F);
        float f6 = i / (1920.0F * f5) / f4;
        float f7 = i2 / (1080.0F * f5) / f4;
        float f8 = (1.0F - f6) * (0.5F + 0.5F * f2);
        float f9 = (1.0F - f7) * (0.5F + 0.5F * f3);
        ratio169 = f8;
        ratio170 = f9;
        ratio171 = f6;
        ratio172 = f7;
        count134 = i;
        count135 = i2;
        MenuBackgrounds.Background background2 = MenuBackgrounds.current();
        MenuBackgrounds.Background background3 = MenuBackgrounds.previous();
        float f10 = smooth(MenuBackgrounds.transition());
        float f11 = background2.dim();
        float f12 = guiShapeRenderer17.opacity();
        guiShapeRenderer17.draw41(1.0F);
        if (background3 == null) {
            scene(graphics, background2, i, i2, f8, f8 + f6, f9, f9 + f7, 1.0F);
        } else {
            scene(graphics, background3, i, i2, f8, f8 + f6, f9, f9 + f7, 1.0F);
            scene(graphics, background2, i, i2, f8, f8 + f6, f9, f9 + f7, f10);
            f11 = background3.dim() + (background2.dim() - background3.dim()) * f10;
        }

        if (f > 0.001F) {
            guiShapeRenderer17.render187(graphics, background2.blurred(), 0.0F, 0.0F, i, i2, f8, f8 + f6, f9, f9 + f7, computeIndex11(16777215, Math.min(1.0F, f)));
        }

        guiShapeRenderer17.draw41(f12);
        int i3 = Math.round(i2 * 0.43F);
        graphics.fillGradient(0, 0, i, i3, computeIndex11(0, 0.5F * f11), computeIndex11(0, 0.4F * f11));
        graphics.fillGradient(0, i3, i, i2, computeIndex11(0, 0.4F * f11), computeIndex11(0, 0.75F * f11));
    }

    private static void scene(
        GuiGraphicsExtractor graphics, MenuBackgrounds.Background background, int i, int i2, float f, float f2, float f3, float f4, float f5
    ) {
        guiShapeRenderer17.render187(graphics, MenuBackgrounds.sceneOf(background), 0.0F, 0.0F, i, i2, f, f2, f3, f4, computeIndex11(16777215, f5));
        Identifier id = MenuBackgrounds.blendOf(background);
        float f6 = MenuBackgrounds.blendAmountOf(background);
        if (id != null && f6 > 0.002F) {
            guiShapeRenderer17.render187(graphics, id, 0.0F, 0.0F, i, i2, f, f2, f3, f4, computeIndex11(16777215, f5 * f6));
        }
    }

    public static void begin(GuiGraphicsExtractor graphics, MenuTheme.Layout layout) {
        layout1 = layout;
        guiShapeRenderer17.draw37();
        graphics.pose().pushMatrix();
        graphics.pose().translate(layout.left(), layout.top());
        graphics.pose().scale(layout.scale(), layout.scale());
    }

    public static void end(GuiGraphicsExtractor graphics) {
        guiShapeRenderer17.draw37();
        graphics.pose().popMatrix();
    }

    public static void text(GuiGraphicsExtractor graphics, String str, float f, float f2, float f3, int i) {
        text(graphics, face13, str, f, f2, f3, i);
    }

    public static void text(GuiGraphicsExtractor graphics, FontRenderer.Face face, String str, float f, float f2, float f3, int i) {
        guiShapeRenderer17.text(graphics, face, str, f, f2 - FontRenderer.INSTANCE.ascender(face, f3), f3, i);
    }

    public static void centeredText(GuiGraphicsExtractor graphics, String str, float f, float f2, float f3, int i) {
        text(graphics, str, f - FontRenderer.INSTANCE.width(face13, str, f3) * 0.5F, f2, f3, i);
    }

    public static float measure(FontRenderer.Face face, String str, float f) {
        return FontRenderer.INSTANCE.width(face, str, f);
    }

    public static void panel(GuiGraphicsExtractor graphics, float f, float f2, float f3, float f4, float f5, int i) {
        guiShapeRenderer17.render191(graphics, f, f2, f3, f4, f5, i);
    }

    public static void glass(GuiGraphicsExtractor graphics, float f, float f2, float f3, float f4, float f5) {
        glass(graphics, f, f2, f3, f4, f5, -536080620);
    }

    public static void frostedGlass(GuiGraphicsExtractor graphics, float f, float f2, float f3, float f4, float f5, int i) {
        frostedGlass(graphics, f, f2, f3, f4, f5, i, -1, true);
    }

    public static void frostedGlass(GuiGraphicsExtractor graphics, float f, float f2, float f3, float f4, float f5, int i, int i2, boolean flag) {
        MenuTheme.Layout obj = layout1;
        if (Minecraft.getInstance().level != null) {
            WorldBlurRenderer.request();
            if (WorldBlurRenderer.ready()) {
                Vector2f obj6 = graphics.pose().transformPosition(f, f2, new Vector2f());
                Vector2f vector2f2 = graphics.pose().transformPosition(f + f3, f2 + f4, new Vector2f());
                float f14 = graphics.guiWidth();
                float f15 = graphics.guiHeight();
                float f16 = (vector2f2.x - obj6.x) / Math.max(1.0F, f3) / f14;
                float f17 = (vector2f2.y - obj6.y) / Math.max(1.0F, f4) / f15;
                guiShapeRenderer17.render190(
                    graphics,
                    WorldBlurRenderer.TEXTURE_ID,
                    f,
                    f2,
                    f3,
                    f4,
                    f5,
                    obj6.x / f14,
                    vector2f2.x / f14,
                    1.0F - obj6.y / f15,
                    1.0F - vector2f2.y / f15,
                    i2,
                    false
                );
            }

            guiShapeRenderer17.render191(graphics, f, f2, f3, f4, f5, i);
        } else {
            if (obj != null && count134 > 0) {
                Vector2f obj2 = graphics.pose().transformPosition(f, f2, new Vector2f());
                Vector2f vector2f = graphics.pose().transformPosition(f + f3, f2 + f4, new Vector2f());
                float f6 = ratio169 + obj2.x / count134 * ratio171;
                float f7 = ratio169 + vector2f.x / count134 * ratio171;
                float f8 = ratio170 + obj2.y / count135 * ratio172;
                float f9 = ratio170 + vector2f.y / count135 * ratio172;
                MenuBackgrounds.Background background = MenuBackgrounds.current();
                int i10 = blendColor(i2, (obj2.y + vector2f.y) * 0.5F, graphics.guiHeight());
                int i3 = i >>> 24;
                enabled40 = !flag && i3 > 0 && (i >> 16 & 0xFF) + (i >> 8 & 0xFF) + (i & 0xFF) < 192;
                if (enabled40) {
                    float obj3 = i3 / 255.0F;
                    int i4 = Math.round((i10 >> 16 & 0xFF) * (1.0F - obj3) + (i >> 16 & 0xFF) * obj3);
                    int i5 = Math.round((i10 >> 8 & 0xFF) * (1.0F - obj3) + (i >> 8 & 0xFF) * obj3);
                    int i6 = Math.round((i10 & 0xFF) * (1.0F - obj3) + (i & 0xFF) * obj3);
                    i10 = i10 & 0xFF000000 | i4 << 16 | i5 << 8 | i6;
                }

                float obj7 = guiShapeRenderer17.opacity();
                float f18 = (f7 - f6) / Math.max(1.0F, f3);
                float f19 = (f9 - f8) / Math.max(1.0F, f4);
                if (!background.animated()) {
                    guiShapeRenderer17.render190(graphics, background.blurred(), f, f2, f3, f4, f5, f6, f7, f8, f9, i10, false);
                } else {
                    float obj8 = 18.0F * obj.scale() / count134 * ratio171;
                    float f10 = 18.0F * obj.scale() / count135 * ratio172;
                    int i7 = 0;

                    for (int i8 = 0; i8 <= 2; i8++) {
                        int obj4 = i8 == 0 ? 1 : 8;
                        float f11 = i8 * 0.5F;

                        for (int i9 = 0; i9 < obj4; i9++) {
                            double obj5 = (i9 + i8 * 0.5) * Math.PI * 2.0 / obj4;
                            float f12 = (float)Math.cos(obj5) * obj8 * f11;
                            float f13 = (float)Math.sin(obj5) * f10 * f11;
                            i7++;
                            guiShapeRenderer17.draw41(obj7 * (1.0F / i7));
                            guiShapeRenderer17.render190(
                                graphics,
                                MenuBackgrounds.sceneOf(background),
                                f,
                                f2,
                                f3,
                                f4,
                                f5,
                                f6 + f12,
                                f7 + f12,
                                f8 + f13,
                                f9 + f13,
                                i10,
                                false
                            );
                        }
                    }

                    guiShapeRenderer17.draw41(obj7);
                }
            }

            if (flag) {
                glass(graphics, f, f2, f3, f4, f5, i);
            } else if (!enabled40) {
                guiShapeRenderer17.render191(graphics, f, f2, f3, f4, f5, i);
            }

            enabled40 = false;
        }
    }

    public static void glass(GuiGraphicsExtractor graphics, float f, float f2, float f3, float f4, float f5, int i) {
        guiShapeRenderer17.render191(graphics, f, f2, f3, f4, f5, i);
        guiShapeRenderer17.outline(graphics, f, f2, f3, f4, f5, 318767103, 1.0F);
    }

    public static void updateParallax(GuiGraphicsExtractor graphics, int i, int i2, float f) {
        boolean parallax = MenuBackdropSettings.INSTANCE.parallax;
        ratio174 = approach(ratio174, parallax ? Math.max(-1.0F, Math.min(1.0F, (float)i / Math.max(1, graphics.guiWidth()) * 2.0F - 1.0F)) : 0.0F, f, 3.0F);
        ratio175 = approach(ratio175, parallax ? Math.max(-1.0F, Math.min(1.0F, (float)i2 / Math.max(1, graphics.guiHeight()) * 2.0F - 1.0F)) : 0.0F, f, 3.0F);
    }

    public static void updateGlassBoost(float f) {
        float obj = ThemeManager.INSTANCE.mode() == 2 ? smooth((MenuBackgrounds.wordmarkBrightness(MenuBackgrounds.current()) - 0.18F) / 0.35F) : 0.0F;
        ratio173 = approach(ratio173, obj, f, 6.0F);
    }

    public static int sub() {
        return UiDrawing.mix(UiDrawing.computeIndex43(), UiDrawing.computeIndex47(), 0.45F * ratio173);
    }

    public static int mute() {
        return UiDrawing.mix(UiDrawing.mute(), UiDrawing.computeIndex43(), ratio173);
    }

    public static int glassFill(float f, float f2) {
        return ThemeManager.INSTANCE.mode() == 2 ? computeIndex11(1842208, f + 0.3F * ratio173) : computeIndex11(UiDrawing.computeIndex50(), f2);
    }

    public static void shade(GuiGraphicsExtractor graphics, float f, float f2, float f3) {
        ratio177 = f;
        ratio178 = f2;
        ratio179 = f3;
        int i = graphics.guiHeight() * 3 / 5;
        graphics.fillGradient(0, 0, graphics.guiWidth(), i, computeIndex11(329743, f), computeIndex11(329743, f2));
        graphics.fillGradient(0, i, graphics.guiWidth(), graphics.guiHeight(), computeIndex11(329743, f2), computeIndex11(329743, f3));
    }

    private static int blendColor(int i, float f, float f2) {
        float obj = Math.max(0.0F, Math.min(1.0F, f / Math.max(1.0F, f2)));
        float f3 = obj < 0.6F ? ratio177 + (ratio178 - ratio177) * obj / 0.6F : ratio178 + (ratio179 - ratio178) * (obj - 0.6F) / 0.4F;
        return mix(i, i & 0xFF000000 | 329743, f3);
    }

    public static int accent() {
        return 0xFF000000 | ThemeManager.INSTANCE.primaryColor() & 16777215;
    }

    public static int second() {
        return 0xFF000000 | ThemeManager.INSTANCE.secondColor() & 16777215;
    }

    public static int computeIndex12(float f) {
        return mix(accent(), second(), 0.35F * Math.max(0.0F, Math.min(1.0F, f)));
    }

    public static int computeIndex11(int i, float f) {
        return Math.max(0, Math.min(255, Math.round(f * 255.0F))) << 24 | i & 16777215;
    }

    public static UUID offlineId(String str) {
        return UUID.nameUUIDFromBytes(("OfflinePlayer:" + str).getBytes(StandardCharsets.UTF_8));
    }

    public static void avatar(GuiGraphicsExtractor graphics, String str, float f, float f2, float f3, float f4) {
        Minecraft minecraft = Minecraft.getInstance();
        UUID uuid = minecraft.getUser() != null && str.equals(minecraft.getUser().getName()) ? minecraft.getUser().getProfileId() : offlineId(str);
        avatar(graphics, uuid, str, f, f2, f3, f4);
    }

    public static void avatar(GuiGraphicsExtractor graphics, AccountManager.Account account, float f, float f2, float f3) {
        avatar(graphics, account.id(), account.name(), f, f2, f3, f3 * 0.22F);
    }

    public static void avatar(GuiGraphicsExtractor graphics, AccountManager.Account account, float f, float f2, float f3, float f4) {
        avatar(graphics, account.id(), account.name(), f, f2, f3, f4);
    }

    private static void avatar(GuiGraphicsExtractor graphics, UUID uuid, String str, float f, float f2, float f3, float f4) {
        Identifier obj = skin(uuid, str).body().texturePath();
        guiShapeRenderer17.render190(graphics, obj, f, f2, f3, f3, f4, 0.125F, 0.25F, 0.125F, 0.25F, -1, true);
        guiShapeRenderer17.render190(graphics, obj, f, f2, f3, f3, f4, 0.625F, 0.75F, 0.125F, 0.25F, -1, true);
    }

    public static void figure(GuiGraphicsExtractor graphics, AccountManager.Account account, float f, float f2, float f3) {
        PlayerSkin obj = skin(account.id(), account.name());
        Identifier id2 = obj.body().texturePath();
        float f4 = obj.model() == PlayerModelType.SLIM ? 3.0F : 4.0F;
        float f5 = f + 4.0F * f3;
        float f6 = f2 + 8.0F * f3;
        float f7 = f2 + 20.0F * f3;
        render29(graphics, id2, f + (4.0F - f4) * f3, f6, f4 * f3, 12.0F * f3, 44, 20, f4, 12.0F, 0.0F);
        render29(graphics, id2, f + 12.0F * f3, f6, f4 * f3, 12.0F * f3, 36, 52, f4, 12.0F, 0.0F);
        render29(graphics, id2, f5, f7, 4.0F * f3, 12.0F * f3, 4, 20, 4.0F, 12.0F, 0.0F);
        render29(graphics, id2, f5 + 4.0F * f3, f7, 4.0F * f3, 12.0F * f3, 20, 52, 4.0F, 12.0F, 0.0F);
        render29(graphics, id2, f5, f6, 8.0F * f3, 12.0F * f3, 20, 20, 8.0F, 12.0F, 0.0F);
        render29(graphics, id2, f5, f2, 8.0F * f3, 8.0F * f3, 8, 8, 8.0F, 8.0F, 0.0F);
        float f8 = 0.25F * f3;
        render29(graphics, id2, f5, f7, 4.0F * f3, 12.0F * f3, 4, 36, 4.0F, 12.0F, f8);
        render29(graphics, id2, f5 + 4.0F * f3, f7, 4.0F * f3, 12.0F * f3, 4, 52, 4.0F, 12.0F, f8);
        render29(graphics, id2, f5, f6, 8.0F * f3, 12.0F * f3, 20, 36, 8.0F, 12.0F, f8);
        render29(graphics, id2, f + (4.0F - f4) * f3, f6, f4 * f3, 12.0F * f3, 44, 36, f4, 12.0F, f8);
        render29(graphics, id2, f + 12.0F * f3, f6, f4 * f3, 12.0F * f3, 52, 52, f4, 12.0F, f8);
        render29(graphics, id2, f5, f2, 8.0F * f3, 8.0F * f3, 40, 8, 8.0F, 8.0F, 0.5F * f3);
    }

    private static void render29(
        GuiGraphicsExtractor graphics, Identifier id, float f, float f2, float f3, float f4, int i, int i2, float f5, float f6, float f7
    ) {
        guiShapeRenderer17.render190(
            graphics,
            id,
            f - f7,
            f2 - f7,
            f3 + f7 * 2.0F,
            f4 + f7 * 2.0F,
            0.0F,
            i / 64.0F,
            (i + f5) / 64.0F,
            i2 / 64.0F,
            (i2 + f6) / 64.0F,
            -1,
            true
        );
    }

    public static PlayerSkin skin(UUID uuid, String str) {
        Minecraft minecraft = Minecraft.getInstance();
        PlayerSkin playerSkin = DefaultPlayerSkin.get(uuid);
        if (minecraft.getSkinManager() != null) {
            PlayerSkin obj = (PlayerSkin)((java.util.function.Supplier<?>)table12.computeIfAbsent(uuid, makeFunction10(minecraft, uuid, str))).get();
            if (obj != null) {
                playerSkin = obj;
            }
        }

        return playerSkin;
    }

    public static boolean inside(float f, float f2, float f3, float f4, float f5, float f6) {
        return f >= f3 && f < f3 + f5 && f2 >= f4 && f2 < f4 + f6;
    }

    public static float approach(float f, float f2, float f3, float f4) {
        return f + (f2 - f) * (1.0F - (float)Math.exp(-Math.max(0.0F, f3) * f4));
    }

    public static float smooth(float f) {
        f = Math.max(0.0F, Math.min(1.0F, f));
        return f * f * (3.0F - 2.0F * f);
    }

    public static int mix(int i, int i2, float f) {
        int obj = 0;

        for (int i3 = 0; i3 <= 24; i3 += 8) {
            obj |= Math.round((i >>> i3 & 0xFF) + ((i2 >>> i3 & 0xFF) - (i >>> i3 & 0xFF)) * f) << i3;
        }

        return obj;
    }

    private static Supplier lmb_skin_0(Minecraft mc, UUID uuid, String str, UUID uuid2) {
        return mc.getSkinManager().createLookup(new GameProfile(uuid, str), false);
    }

    public static int calcNum141() {
        boolean obj = ThemeManager.evalCheck72();
        float f;
        if (obj) {
            f = 0.94F;
        } else {
            f = 0.88F;
        }

        return glassFill(0.6F, f);
    }

    public static Function<UUID, Supplier> makeFunction10(Minecraft mc, UUID uuid, String str) {
        return (_p0) -> MenuTheme.readSF_REGULAR(mc, uuid, str, (UUID)_p0);
    }

    public static Supplier readSF_REGULAR(Minecraft mc, UUID uuid, String str, UUID uuid2) {
        return lmb_skin_0(mc, uuid, str, uuid2);
    }

    static {
        FontRenderer.Face sfRegular = FontRenderer.Face.SF_REGULAR;
        face13 = sfRegular;
        GuiShapeRenderer instance = GuiShapeRenderer.INSTANCE;
        guiShapeRenderer17 = instance;
        MenuThemeCacheMap menuThemeCacheMap = new MenuThemeCacheMap(32, 0.75F, true);
        table12 = menuThemeCacheMap;
    }

    public record Layout(float left, float top, float scale) {
        public float x(double d) {
            return (float)((d - this.left) / this.scale);
        }

        public float y(double d) {
            return (float)((d - this.top) / this.scale);
        }

        @Override
        public final String toString() {
            return RecordSupport.toString(this, MenuTheme.Layout.class, "left;top;scale", "1:left\n1:top\n1:scale");
        }

        @Override
        public final int hashCode() {
            return RecordSupport.hashCode(this, MenuTheme.Layout.class, "left;top;scale", "1:left\n1:top\n1:scale");
        }

        @Override
        public final boolean equals(Object obj) {
            return RecordSupport.equals(this, obj, MenuTheme.Layout.class, "left;top;scale", "1:left\n1:top\n1:scale");
        }
    }

}
