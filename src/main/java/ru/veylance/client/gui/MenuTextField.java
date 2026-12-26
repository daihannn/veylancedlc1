package ru.veylance.client.gui;

import java.util.Objects;
import java.util.function.IntConsumer;
import java.util.function.IntPredicate;
import java.util.stream.IntStream;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;

public final class MenuTextField {
    private static final GuiShapeRenderer guiShapeRenderer19;
    private static final FontRenderer fontRenderer3;
    private final String label143;
    private final int count137;
    private final Runnable runnable1;
    public String label146 = "";
    public boolean enabled43;
    public int count138 = 97;
    public boolean enabled44;
    public String label148 = "search";
    public boolean enabled45;
    public int count139;
    public int count140;
    public int count141;
    public float ratio182;
    public IntPredicate intPredicate1;
    private int count142;
    private int count143;
    private boolean enabled46;
    private boolean enabled47;
    private float ratio183;
    private float ratio184;
    private float ratio185;
    private float ratio186;
    private float ratio187;
    private float ratio188 = 1.0F;
    private float ratio189 = Float.NaN;
    private float ratio190;

    public MenuTextField(String str, int i, Runnable task) {
        this.label143 = str;
        this.count137 = i;
        this.runnable1 = task;
    }

    public boolean focused() {
        return this.enabled46;
    }

    public void hide() {
        this.ratio185 = 0.0F;
        this.ratio186 = 0.0F;
    }

    public void setFocused(boolean flag) {
        this.enabled46 = flag;
        if (!flag) {
            this.enabled47 = false;
        }
    }

    private void process37() {
        if (this.label146 == null) {
            this.label146 = "";
        }

        int obj = this.label146.length();
        if (this.count142 < 0) {
            this.count142 = 0;
        } else if (this.count142 > obj) {
            this.count142 = obj;
        }

        if (this.count143 < 0) {
            this.count143 = 0;
        } else if (this.count143 > obj) {
            this.count143 = obj;
        }
    }

    public void draw(GuiGraphicsExtractor graphics, float f, float f2, float f3, float f4, float f5, long l) {
        this.process37();
        this.ratio183 = f;
        this.ratio184 = f2;
        this.ratio185 = f3;
        this.ratio186 = f4;
        int i = MenuTheme.accent();
        this.ratio187 = MenuTheme.approach(this.ratio187, this.enabled46 ? 1.0F : 0.0F, f5, 16.0F);
        float f6 = this.size();
        if (!this.enabled45) {
            if (this.enabled44) {
                MenuTheme.frostedGlass(graphics, f, f2, f3, f4, 8.0F, MenuTheme.mix(-1727329004, -1207235308, this.ratio187), -1, false);
                guiShapeRenderer19.outline(graphics, f, f2, f3, f4, 8.0F, MenuTheme.mix(318767103, MenuTheme.computeIndex11(i, 0.7F), this.ratio187), 1.0F);
                if (this.label148 != null) {
                    UiDrawing.icon(graphics, this.label148, f + 12.0F, f2 + f4 * 0.5F - 6.5F, 13.0F, MenuTheme.mix(1946157055, i, this.ratio187));
                }
            } else {
                guiShapeRenderer19.render191(graphics, f, f2, f3, f4, 14.0F, MenuTheme.mix(234881023, 352321535, this.ratio187));
                guiShapeRenderer19.outline(graphics, f, f2, f3, f4, 14.0F, MenuTheme.mix(352321535, MenuTheme.computeIndex11(i, 0.8F), this.ratio187), 1.0F);
                guiShapeRenderer19.icon(graphics, IconRenderer.Set.CLIENT, this.count138, f + 16.0F, f2 + f4 * 0.5F - 9.0F, 18.0F, MenuTheme.mix(-7432797, i, this.ratio187));
            }
        }

        float obj = this.measure4();
        float f7 = f + obj;
        float f8 = f3 - obj - (this.enabled44 ? 10 : 16);
        float f9 = f2 + f4 * 0.5F + f6 * 0.36F;
        float f10 = guiShapeRenderer19.opacity();
        String str = this.view();
        int i2 = Math.min(this.count142, str.length());
        int i3 = Math.min(this.count143, str.length());
        float f11 = this.measure5(str.substring(0, i2));
        if (f11 - this.ratio190 > f8 - 4.0F) {
            this.ratio190 = f11 - f8 + 4.0F;
        }

        if (f11 - this.ratio190 < 0.0F) {
            this.ratio190 = f11;
        }

        this.ratio190 = Math.max(0.0F, Math.min(this.ratio190, Math.max(0.0F, this.measure5(str) - f8 + 4.0F)));
        guiShapeRenderer19.render184(graphics, f7 - 2.0F, f2 + 4.0F, f8 + 4.0F, f4 - 8.0F);
        this.ratio188 = MenuTheme.approach(this.ratio188, this.label146.isEmpty() ? 1.0F : 0.0F, f5, 12.0F);
        if (this.ratio188 > 0.01F) {
            guiShapeRenderer19.draw41(f10 * this.ratio188);
            MenuTheme.text(
                graphics,
                this.enabled44 ? UiDrawing.face15 : MenuTheme.face13,
                this.label143,
                f7 + (1.0F - this.ratio188) * 12.0F,
                f9,
                f6,
                this.count140 != 0 ? this.count140 : (this.enabled44 ? 1728053247 : -9472380)
            );
            guiShapeRenderer19.draw41(f10);
        }

        if (i2 != i3 && this.enabled46) {
            float obj2 = this.measure5(str.substring(0, Math.min(i2, i3)));
            float f12 = this.measure5(str.substring(0, Math.max(i2, i3)));
            guiShapeRenderer19.render191(
                graphics,
                f7 + obj2 - this.ratio190,
                f2 + f4 * 0.5F - f6 * 0.8F,
                f12 - obj2,
                f6 * 1.6F,
                3.0F,
                MenuTheme.computeIndex11(this.count141 != 0 ? this.count141 : i, 0.25F)
            );
        }

        MenuTheme.text(
            graphics, this.enabled44 ? UiDrawing.face15 : MenuTheme.face13, str, f7 - this.ratio190, f9, f6, this.count139 != 0 ? this.count139 : (this.enabled44 ? -218103809 : -657672)
        );
        float f13 = f7 + f11 - this.ratio190;
        this.ratio189 = Float.isNaN(this.ratio189) ? f13 : MenuTheme.approach(this.ratio189, f13, f5, 28.0F);
        if (this.enabled46) {
            float obj3 = 0.55F + 0.45F * (float)Math.cos(l / 1.0E9 * Math.PI * 2.0 / 1.1);
            guiShapeRenderer19.render191(
                graphics,
                this.ratio189,
                f2 + f4 * 0.5F - f6 * 0.73F,
                this.enabled44 ? 1.3F : 1.6F,
                f6 * 1.46F,
                0.8F,
                MenuTheme.computeIndex11(this.count141 != 0 ? this.count141 : i, Math.max(0.15F, obj3))
            );
        }

        guiShapeRenderer19.draw37();
    }

    public boolean contains(float f, float f2) {
        return MenuTheme.inside(f, f2, this.ratio183, this.ratio184, this.ratio185, this.ratio186);
    }

    public void press(float f, boolean flag) {
        this.count142 = this.computeIndex14(f);
        this.count143 = this.count142;
        this.enabled47 = true;
        if (flag) {
            this.count143 = 0;
            this.count142 = this.label146.length();
        }
    }

    public boolean drag(float f) {
        if (this.enabled47 && this.enabled46) {
            this.count142 = this.computeIndex14(f);
            return true;
        } else {
            return false;
        }
    }

    public boolean release() {
        boolean obj = this.enabled47;
        this.enabled47 = false;
        return obj;
    }

    public boolean charTyped(CharacterEvent characterEvent) {
        if (this.enabled46 && characterEvent.isAllowedChatCharacter()) {
            this.process38(characterEvent.codepointAsString());
            return true;
        } else {
            return false;
        }
    }

    public boolean keyPressed(KeyEvent keyEvent, Minecraft mc) {
        if (!this.enabled46) {
            return false;
        }

        this.process37();
        if (keyEvent.isSelectAll()) {
            this.count143 = 0;
            this.count142 = this.label146.length();
            return true;
        }

        if ((keyEvent.isCopy() || keyEvent.isCut()) && this.enabled43) {
            return true;
        }

        if (!keyEvent.isCopy() && !keyEvent.isCut()) {
            if (keyEvent.isPaste()) {
                this.process38(mc.keyboardHandler.getClipboard());
                return true;
            }

            int obj = keyEvent.key();
            if (obj == 42) {
                if (this.count142 == this.count143 && this.count142 > 0) {
                    this.count143 = this.label146.offsetByCodePoints(this.count142, -1);
                }

                this.process38("");
                return true;
            } else if (obj == 76) {
                if (this.count142 == this.count143 && this.count142 < this.label146.length()) {
                    this.count143 = this.label146.offsetByCodePoints(this.count142, 1);
                }

                this.process38("");
                return true;
            } else {
                if (obj != 80 && obj != 79 && obj != 74 && obj != 77) {
                    return false;
                }

                boolean shiftDown = keyEvent.hasShiftDown();
                if (obj == 74) {
                    this.count142 = 0;
                } else if (obj == 77) {
                    this.count142 = this.label146.length();
                } else if (!shiftDown && this.count142 != this.count143) {
                    this.count142 = obj == 80 ? Math.min(this.count142, this.count143) : Math.max(this.count142, this.count143);
                } else if (obj == 80 && this.count142 > 0) {
                    this.count142 = this.label146.offsetByCodePoints(this.count142, -1);
                } else if (obj == 79 && this.count142 < this.label146.length()) {
                    this.count142 = this.label146.offsetByCodePoints(this.count142, 1);
                }

                if (!shiftDown) {
                    this.count143 = this.count142;
                }

                return true;
            }
        } else {
            if (this.count142 != this.count143) {
                mc.keyboardHandler.setClipboard(this.label146.substring(Math.min(this.count142, this.count143), Math.max(this.count142, this.count143)));
            }

            if (keyEvent.isCut()) {
                this.process38("");
            }

            return true;
        }
    }

    public void set(String str) {
        this.label146 = str == null ? "" : str;
        this.count142 = this.count143 = this.label146.length();
        this.runnable1.run();
    }

    public void setQuiet(String str) {
        this.label146 = str == null ? "" : str;
        this.count142 = this.count143 = this.label146.length();
    }

    public void clear() {
        this.count142 = this.count143 = 0;
        this.ratio190 = 0.0F;
        if (!this.label146.isEmpty()) {
            this.label146 = "";
            this.runnable1.run();
        }
    }

    private void process38(String str) {
        this.process37();
        int i = Math.min(this.count142, this.count143);
        int i2 = Math.max(this.count142, this.count143);
        StringBuilder stringBuilder = new StringBuilder();
        IntStream intStream = str.codePoints().filter(makeIntPredicate(this));
        Objects.requireNonNull(stringBuilder);
        intStream.forEach(makeIntConsumer5(stringBuilder));
        String str2 = stringBuilder.toString();
        int i3 = this.count137 - this.label146.codePointCount(0, this.label146.length()) + this.label146.codePointCount(i, i2);
        if (str2.codePointCount(0, str2.length()) > i3) {
            str2 = str2.substring(0, str2.offsetByCodePoints(0, Math.max(0, i3)));
        }

        this.label146 = this.label146.substring(0, i) + str2 + this.label146.substring(i2);
        this.count142 = this.count143 = i + str2.length();
        this.runnable1.run();
    }

    private int computeIndex14(float f) {
        float obj = f - (this.ratio183 + this.measure4()) + this.ratio190;
        int i = 0;

        while (i < this.label146.length()) {
            int obj2 = this.label146.offsetByCodePoints(i, 1);
            if (obj < (this.measure5(this.view().substring(0, i)) + this.measure5(this.view().substring(0, obj2))) * 0.5F) {
                break;
            }

            i = obj2;
        }

        return i;
    }

    private String view() {
        return this.enabled43 ? "•".repeat(this.label146.length()) : this.label146;
    }

    private float size() {
        return this.ratio182 > 0.0F ? this.ratio182 : (this.enabled44 ? 12.0F : 15.0F);
    }

    private float measure4() {
        return this.enabled45 ? 0.0F : (this.enabled44 ? (this.label148 == null ? 10 : 33) : 44.0F);
    }

    private float measure5(String str) {
        return fontRenderer3.width(this.enabled44 ? UiDrawing.face15 : MenuTheme.face13, str, this.size());
    }

    private boolean lmb_insert_0(int i) {
        return new CharacterEvent(i).isAllowedChatCharacter() && (this.intPredicate1 == null || this.intPredicate1.test(i));
    }

    public static void execStep409(Object obj, Object obj2, Object obj3, float f, float f2, float f3, float f4, long l) {
        int obj4 = System.identityHashCode(obj3);
        String str = ("pf." + obj4);
        boolean flag = ((MenuTextField)obj3).focused();
        float f5;
        if (flag) {
            f5 = 1.0F;
        } else {
            f5 = 0.0F;
        }

        float obj5 = ((ProxyScreen)obj).animate(str, f5, f4, 16.0F);
        GuiShapeRenderer guiShapeRenderer = ProxyScreen.guiShapeRenderer16;
        int i = ProxyScreen.tint(0.04F);
        guiShapeRenderer.render191((GuiGraphicsExtractor)obj2, f, f2, f3, 40.0F, 10.0F, i);
        int i2 = obj5 != 0.01F ? (!Float.isNaN(obj5) && !Float.isNaN(0.01F) ? Float.compare(obj5, 0.01F) : -1) : 0;
        if (i2 > 0) {
            GuiShapeRenderer obj6 = ProxyScreen.guiShapeRenderer16;
            int i3 = UiDrawing.accent();
            float f6 = 0.5F * obj5;
            int i4 = MenuTheme.computeIndex11(i3, f6);
            obj6.outline((GuiGraphicsExtractor)obj2, f, f2, f3, 40.0F, 10.0F, i4, 1.0F);
        }

        ((MenuTextField)obj3).enabled45 = true;
        ((MenuTextField)obj3).enabled44 = true;
        ((MenuTextField)obj3).label148 = (String)null;
        ((MenuTextField)obj3).ratio182 = 12.5F;
        int i5 = UiDrawing.computeIndex47();
        ((MenuTextField)obj3).count139 = i5;
        int i6 = MenuTheme.mute();
        ((MenuTextField)obj3).count140 = i6;
        int i7 = UiDrawing.accent();
        ((MenuTextField)obj3).count141 = i7;
        float f7 = f + 14.0F;
        float f8 = f3 - 24.0F;
        ((MenuTextField)obj3).draw((GuiGraphicsExtractor)obj2, f7, f2, f8, 40.0F, f4, l);
    }

    public static IntPredicate makeIntPredicate(MenuTextField menuTextField) {
        return (_p0) -> MenuTextField.readINSTANCE10(menuTextField, _p0);
    }

    public static IntConsumer makeIntConsumer5(StringBuilder sb) {
        return (_p0) -> { sb.appendCodePoint(_p0); };
    }

    public static boolean readINSTANCE10(MenuTextField menuTextField, int i) {
        return menuTextField.lmb_insert_0(i);
    }

    static {
        GuiShapeRenderer instance = GuiShapeRenderer.INSTANCE;
        guiShapeRenderer19 = instance;
        FontRenderer instance2 = FontRenderer.INSTANCE;
        fontRenderer3 = instance2;
    }

}
