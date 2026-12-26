package zako.opt;

import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.Item;

public interface Canvas {
    void fill(int i, int i2, int i3, int i4, int i5);

    default void fills(int[] rects, int count) {
        for (int i = 0; i < count * 5; i += 5) {
            this.fill(rects[i], rects[i + 1], rects[i + 2], rects[i + 3], rects[i + 4]);
        }
    }

    static int rect(int[] rects, int at, int x0, int y0, int x1, int y1, int argb) {
        rects[at] = x0;
        rects[at + 1] = y0;
        rects[at + 2] = x1;
        rects[at + 3] = y1;
        rects[at + 4] = argb;
        return at + 5;
    }

    void text(Component component, int i, int i2, int i3);

    void text(FormattedCharSequence formattedCharSequence, int i, int i2, int i3);

    void text(Component component, int i, int i2, int i3, float f);

    void item(Item item2, int i, int i2, float f);

    void clip(int i, int i2, int i3, int i4);

    void unclip();
}
