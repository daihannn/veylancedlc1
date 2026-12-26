package ru.veylance.client.gui;

import java.util.LinkedHashMap;
import java.util.Objects;
import java.util.Map.Entry;

public class FontWidthCache extends LinkedHashMap {
    public final ru.veylance.client.gui.FontRenderer this$0;
    public FontWidthCache(FontRenderer fontRenderer, int i, float f, boolean flag) {
        Objects.requireNonNull(fontRenderer);
        this.this$0 = fontRenderer;
        super(i, f, flag);
    }

    @Override
    protected boolean removeEldestEntry(Entry entry) {
        return this.size() > 1024;
    }
}
