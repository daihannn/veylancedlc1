package zako.opt.text;

import java.util.Map;
import lombok.Generated;
import net.minecraft.client.gui.Font.GlyphVisitor;
import net.minecraft.client.gui.Font.PreparedText;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.network.chat.Style;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.FormattedCharSink;
import ru.veylance.client.util.RecordSupport;

public final class PreparedTextCache {
    private static final PreparedText UNCACHEABLE = new PreparedText() {
        @Override
        public void visit(GlyphVisitor visitor) {
        }

        @Override
        public ScreenRectangle bounds() {
            return null;
        }
    };
    private static final HitRate RATE = new HitRate();
    private static final Map<PreparedTextCache.Key, PreparedText> CACHE = new LruMap<>(2048);
    private static volatile int generation;

    public static PreparedText get(PreparedTextCache.Key key) {
        FormattedCharSequence text = key.text;
        if (text instanceof StableText) {
            Object slot = ((StableText)text).getPrepared();
            if (slot instanceof PreparedTextCache.Pinned pinned && pinned.matches(key)) {
                return pinned.prepared == UNCACHEABLE ? null : pinned.prepared;
            }
        }

        if (RATE.resting()) {
            return null;
        }

        synchronized (CACHE) {
            PreparedText cached = CACHE.get(key);
            RATE.count(cached != null);
            return cached == UNCACHEABLE ? null : cached;
        }
    }

    public static boolean known(PreparedTextCache.Key key) {
        Object slot = key.text;
        if (slot instanceof StableText) {
            slot = ((StableText)slot).getPrepared();
            if (slot == null) {
                return false;
            }

            if (slot instanceof PreparedTextCache.Pinned && ((PreparedTextCache.Pinned)slot).generation != generation) {
                return false;
            }

            if (slot instanceof PreparedTextCache.Pinned && ((PreparedTextCache.Pinned)slot).key.equals(key)) {
                return true;
            }
        }

        if (RATE.resting()) {
            return true;
        }

        synchronized (CACHE) {
            return CACHE.containsKey(key);
        }
    }

    public static void put(PreparedTextCache.Key key, PreparedText prepared) {
        boolean plain = key.text.accept(((FormattedCharSink)((_p0, _p1, _p2) -> PreparedTextCache.lmb_put_0(_p0, _p1, _p2))));
        if (key.text instanceof StableText stable) {
            Object obj = stable.getPrepared();
            if (!(obj instanceof PreparedTextCache.Pinned) || ((PreparedTextCache.Pinned)obj).generation != generation) {
                stable.setPrepared(new PreparedTextCache.Pinned(key, plain ? prepared : UNCACHEABLE, generation));
                return;
            }
        }

        synchronized (CACHE) {
            CACHE.put(key, plain ? prepared : UNCACHEABLE);
        }
    }

    public static int generation() {
        return generation;
    }

    public static void clear() {
        synchronized (CACHE) {
            CACHE.clear();
            generation++;
        }
    }

    @Generated
    private PreparedTextCache() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }

    private static boolean lmb_put_0(int index, Style style, int codePoint) {
        return !style.isObfuscated();
    }

    public record Key(FormattedCharSequence text, float x, float y, int color, boolean shadow, boolean includeEmpty, int background) {
        @Override
        public boolean equals(Object o) {
            return !(o instanceof PreparedTextCache.Key k)
                ? false
                : k.text == this.text
                    && k.x == this.x
                    && k.y == this.y
                    && k.color == this.color
                    && k.shadow == this.shadow
                    && k.includeEmpty == this.includeEmpty
                    && k.background == this.background;
        }

        @Override
        public int hashCode() {
            int h = System.identityHashCode(this.text);
            h = 31 * h + Float.floatToIntBits(this.x);
            h = 31 * h + Float.floatToIntBits(this.y);
            h = 31 * h + this.color;
            h = 31 * h + this.background;
            return 31 * h + (this.shadow ? 1 : 0) + (this.includeEmpty ? 2 : 0);
        }

        @Override
        public final String toString() {
            return RecordSupport.toString(
                this,
                PreparedTextCache.Key.class,
                "text;x;y;color;shadow;includeEmpty;background",
                "1:text\n1:x\n1:y\n1:color\n1:shadow\n1:includeEmpty\n1:background"
            );
        }
    }

    private record Pinned(PreparedTextCache.Key key, PreparedText prepared, int generation) {
        boolean matches(PreparedTextCache.Key k) {
            return this.generation == PreparedTextCache.generation && this.key.equals(k);
        }

        @Override
        public final String toString() {
            return RecordSupport.toString(this, PreparedTextCache.Pinned.class, "key;prepared;generation", "1:key\n1:prepared\n1:generation");
        }

        @Override
        public final int hashCode() {
            return RecordSupport.hashCode(this, PreparedTextCache.Pinned.class, "key;prepared;generation", "1:key\n1:prepared\n1:generation");
        }

        @Override
        public final boolean equals(Object o) {
            return RecordSupport.equals(this, o, PreparedTextCache.Pinned.class, "key;prepared;generation", "1:key\n1:prepared\n1:generation");
        }
    }

}
