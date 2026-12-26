package ru.veylance.client.gui;

import net.minecraft.client.gui.GuiGraphicsExtractor;

public class TextWrapAccumulator {
    public final int val$fallback;
    public final float val$x;
    public final float val$baseline;
    public final net.minecraft.client.gui.GuiGraphicsExtractor val$g;
    public final float val$maxWidth;
    public final float val$size;
    public final StringBuilder stringBuilder1;
    public int count120;
    public boolean enabled38;
    public float ratio141;

    public TextWrapAccumulator(int i, float f, float f2, GuiGraphicsExtractor graphics, float f3, float f4) {
        this.val$fallback = i;
        this.val$x = f;
        this.val$maxWidth = f2;
        this.val$g = graphics;
        this.val$baseline = f3;
        this.val$size = f4;
        this.stringBuilder1 = new StringBuilder();
        this.count120 = this.val$fallback;
        this.ratio141 = this.val$x;
    }

    public void flush() {
        if (!this.stringBuilder1.isEmpty()) {
            String obj = this.stringBuilder1.toString();
            FontRenderer.Face face = this.enabled38 ? BaseMenuScreen.face1 : MenuTheme.face13;
            if (this.ratio141 < this.val$x + this.val$maxWidth) {
                MenuTheme.text(this.val$g, face, obj, this.ratio141, this.val$baseline, this.val$size, this.count120);
            }

            this.ratio141 = this.ratio141 + BaseMenuScreen.fontRenderer1.width(face, obj, this.val$size);
            this.stringBuilder1.setLength(0);
        }
    }
}
