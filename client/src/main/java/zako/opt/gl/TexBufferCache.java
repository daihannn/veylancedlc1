package zako.opt.gl;

import it.unimi.dsi.fastutil.ints.Int2LongOpenHashMap;
import lombok.Generated;

public final class TexBufferCache {
    private static final Int2LongOpenHashMap ATTACHED = new Int2LongOpenHashMap();
    public static int boundTexture;

    public static boolean attached(int format, int buffer) {
        return ATTACHED.getOrDefault(boundTexture, -1L) == key(format, buffer);
    }

    public static void attach(int format, int buffer) {
        ATTACHED.put(boundTexture, key(format, buffer));
    }

    public static void forget() {
        ATTACHED.clear();
    }

    private static long key(int format, int buffer) {
        return (long)format << 32 | buffer & 4294967295L;
    }

    @Generated
    private TexBufferCache() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }
}
