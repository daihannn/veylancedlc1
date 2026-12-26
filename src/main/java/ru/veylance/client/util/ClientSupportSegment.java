package ru.veylance.client.util;

import net.minecraft.network.chat.Style;

public record ClientSupportSegment(String text, int color, Style style, boolean vanilla, float width) {
    @Override
    public final String toString() {
        return RecordSupport.toString(this, ClientSupportSegment.class, "text;color;style;vanilla;width", "1:text\n1:color\n1:style\n1:vanilla\n1:width");
    }

    @Override
    public final int hashCode() {
        return RecordSupport.hashCode(this, ClientSupportSegment.class, "text;color;style;vanilla;width", "1:text\n1:color\n1:style\n1:vanilla\n1:width");
    }

    @Override
    public final boolean equals(Object obj) {
        return RecordSupport.equals(this, obj, ClientSupportSegment.class, "text;color;style;vanilla;width", "1:text\n1:color\n1:style\n1:vanilla\n1:width");
    }
}
