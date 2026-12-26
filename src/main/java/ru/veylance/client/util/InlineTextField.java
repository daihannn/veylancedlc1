package ru.veylance.client.util;
import ru.veylance.client.gui.FontRenderer;
import ru.veylance.client.gui.UiDrawing;

import java.util.Objects;
import java.util.function.IntConsumer;
import java.util.function.IntPredicate;
import java.util.stream.IntStream;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;

public final class InlineTextField {
    public String text = "";
    public String placeholder;
    public final int maxCodepoints;
    private final Runnable changeListener;
    private int cursor;
    private int selectionAnchor;
    public boolean focused;
    private float scrollX;
    private float animatedCursorX = Float.NaN;
    private float placeholderOpacity = 1.0F;
    private float left;
    private float width;
    private FontRenderer.Face fontFace = UiDrawing.face15;
    private float fontSize;

    public InlineTextField(String str, int i, Runnable task) {
        this.placeholder = str;
        this.maxCodepoints = i;
        this.changeListener = task;
    }

    private void clampSelection() {
        if (this.text == null) {
            this.text = "";
        }

        int obj = this.text.length();
        if (this.cursor < 0) {
            this.cursor = 0;
        } else if (this.cursor > obj) {
            this.cursor = obj;
        }

        if (this.selectionAnchor < 0) {
            this.selectionAnchor = 0;
        } else if (this.selectionAnchor > obj) {
            this.selectionAnchor = obj;
        }
    }

    public void draw(GuiGraphicsExtractor graphics, float f, float f2, float f3, float f4, int i, int i2, float f5, long l) {
        this.clampSelection();
        this.left = f;
        this.width = f3;
        this.fontSize = f4;
        float scrollX = this.textWidth(this.text.substring(0, Math.min(this.cursor, this.text.length())));
        if (scrollX - this.scrollX > f3 - 4.0F) {
            this.scrollX = scrollX - f3 + 4.0F;
        }

        if (scrollX - this.scrollX < 0.0F) {
            this.scrollX = scrollX;
        }

        this.scrollX = Math.max(0.0F, Math.min(this.scrollX, Math.max(0.0F, this.textWidth(this.text) - f3 + 4.0F)));
        UiDrawing.guiShapeRenderer20.render184(graphics, f - 1.0F, f2 - f4, f3 + 2.0F, f4 * 2.0F);
        this.placeholderOpacity = UiDrawing.approach(this.placeholderOpacity, this.text.isEmpty() ? 1.0F : 0.0F, f5, 14.0F);
        if (this.placeholderOpacity > 0.01F) {
            float obj = UiDrawing.guiShapeRenderer20.opacity();
            UiDrawing.guiShapeRenderer20.draw41(obj * this.placeholderOpacity);
            UiDrawing.text(graphics, this.fontFace, this.placeholder, f + (1.0F - this.placeholderOpacity) * 8.0F, f2, f4, i2);
            UiDrawing.guiShapeRenderer20.draw41(obj);
        }

        if (this.cursor != this.selectionAnchor && this.focused) {
            float obj2 = this.textWidth(this.text.substring(0, Math.min(this.cursor, this.selectionAnchor)));
            float f6 = this.textWidth(this.text.substring(0, Math.max(this.cursor, this.selectionAnchor)));
            UiDrawing.guiShapeRenderer20.render191(graphics, f + obj2 - this.scrollX, f2 - f4 * 0.7F, f6 - obj2, f4 * 1.4F, 2.0F, UiDrawing.accent(0.35F));
        }

        UiDrawing.text(graphics, this.fontFace, this.text, f - this.scrollX, f2, f4, i);
        float f7 = f + scrollX - this.scrollX;
        this.animatedCursorX = Float.isNaN(this.animatedCursorX) ? f7 : UiDrawing.approach(this.animatedCursorX, f7, f5, 28.0F);
        if (this.focused) {
            float obj3 = 0.55F + 0.45F * (float)Math.cos(l / 1.0E9 * Math.PI * 2.0 / 1.1);
            UiDrawing.guiShapeRenderer20.render191(graphics, this.animatedCursorX, f2 - f4 * 0.62F, 1.5F, f4 * 1.24F, 0.75F, UiDrawing.accent(Math.max(0.15F, obj3)));
        }

        UiDrawing.guiShapeRenderer20.draw37();
    }

    public void press(float f) {
        float obj = f - this.left + this.scrollX;
        int selectionAnchor = 0;

        while (selectionAnchor < this.text.length()) {
            int obj2 = this.text.offsetByCodePoints(selectionAnchor, 1);
            if (obj < (this.textWidth(this.text.substring(0, selectionAnchor)) + this.textWidth(this.text.substring(0, obj2))) * 0.5F) {
                break;
            }

            selectionAnchor = obj2;
        }

        this.cursor = this.selectionAnchor = selectionAnchor;
    }

    public boolean charTyped(CharacterEvent characterEvent) {
        if (this.focused && characterEvent.isAllowedChatCharacter()) {
            this.replaceSelection(characterEvent.codepointAsString());
            return true;
        } else {
            return false;
        }
    }

    public boolean keyPressed(KeyEvent keyEvent, Minecraft mc) {
        if (!this.focused) {
            return false;
        }

        this.clampSelection();
        if (keyEvent.isSelectAll()) {
            this.selectionAnchor = 0;
            this.cursor = this.text.length();
            return true;
        }

        if (!keyEvent.isCopy() && !keyEvent.isCut()) {
            if (keyEvent.isPaste()) {
                this.replaceSelection(mc.keyboardHandler.getClipboard());
                return true;
            }

            int obj = keyEvent.key();
            if (obj == 42) {
                if (this.cursor == this.selectionAnchor && this.cursor > 0) {
                    this.selectionAnchor = this.text.offsetByCodePoints(this.cursor, -1);
                }

                this.replaceSelection("");
                return true;
            } else if (obj == 76) {
                if (this.cursor == this.selectionAnchor && this.cursor < this.text.length()) {
                    this.selectionAnchor = this.text.offsetByCodePoints(this.cursor, 1);
                }

                this.replaceSelection("");
                return true;
            } else {
                if (obj != 80 && obj != 79 && obj != 74 && obj != 77) {
                    return false;
                }

                boolean shiftDown = keyEvent.hasShiftDown();
                if (obj == 74) {
                    this.cursor = 0;
                } else if (obj == 77) {
                    this.cursor = this.text.length();
                } else if (!shiftDown && this.cursor != this.selectionAnchor) {
                    this.cursor = obj == 80 ? Math.min(this.cursor, this.selectionAnchor) : Math.max(this.cursor, this.selectionAnchor);
                } else if (obj == 80 && this.cursor > 0) {
                    this.cursor = this.text.offsetByCodePoints(this.cursor, -1);
                } else if (obj == 79 && this.cursor < this.text.length()) {
                    this.cursor = this.text.offsetByCodePoints(this.cursor, 1);
                }

                if (!shiftDown) {
                    this.selectionAnchor = this.cursor;
                }

                return true;
            }
        } else {
            if (this.cursor != this.selectionAnchor) {
                mc.keyboardHandler
                    .setClipboard(this.text.substring(Math.min(this.cursor, this.selectionAnchor), Math.max(this.cursor, this.selectionAnchor)));
            }

            if (keyEvent.isCut()) {
                this.replaceSelection("");
            }

            return true;
        }
    }

    public void set(String str) {
        this.text = str == null ? "" : str;
        this.cursor = this.selectionAnchor = this.text.length();
        this.changeListener.run();
    }

    public void clear() {
        if (!this.text.isEmpty()) {
            this.set("");
        }
    }

    private void replaceSelection(String insertedText) {
        this.clampSelection();
        int i = Math.min(this.cursor, this.selectionAnchor);
        int i2 = Math.max(this.cursor, this.selectionAnchor);
        StringBuilder stringBuilder = new StringBuilder();
        IntStream intStream = insertedText.codePoints().filter(((IntPredicate)((_p0) -> InlineTextField.readValue1037(_p0))));
        Objects.requireNonNull(stringBuilder);
        intStream.forEach(makeIntConsumer18(stringBuilder));
        String str = stringBuilder.toString();
        int i3 = this.maxCodepoints - this.text.codePointCount(0, this.text.length()) + this.text.codePointCount(i, i2);
        if (str.codePointCount(0, str.length()) > i3) {
            str = str.substring(0, str.offsetByCodePoints(0, Math.max(0, i3)));
        }

        this.text = this.text.substring(0, i) + str + this.text.substring(i2);
        this.cursor = this.selectionAnchor = i + str.length();
        this.changeListener.run();
    }

    private float textWidth(String text) {
        return UiDrawing.width(this.fontFace, text, this.fontSize <= 0.0F ? 11.0F : this.fontSize);
    }

    private static boolean lmb_insert_0(int i) {
        return new CharacterEvent(i).isAllowedChatCharacter();
    }

    public static IntConsumer makeIntConsumer18(StringBuilder sb) {
        return (_p0) -> { sb.appendCodePoint(_p0); };
    }

    public static boolean readValue1037(int i) {
        return lmb_insert_0(i);
    }

}
