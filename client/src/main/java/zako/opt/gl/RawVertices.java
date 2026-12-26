package zako.opt.gl;

import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.renderpearl.api.vertex.VertexFormat;
import lombok.Generated;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.system.MemoryUtil;
import zako.opt.Platform;

public final class RawVertices {
    private static final boolean SODIUM = Platform.isModLoaded("sodium");
    private static long scratch;
    private static long scratchSize;

    public static boolean accepts(VertexConsumer consumer, VertexFormat format) {
        if (consumer instanceof RawBuffer && !((RawBuffer)consumer).zakoopt$accepts(format)) {
            return false;
        } else {
            return SODIUM ? SodiumVertices.accepts(consumer) : consumer instanceof RawBuffer;
        }
    }

    public static long scratch(long size) {
        if (size > scratchSize) {
            scratchSize = Math.max(size, scratchSize * 2L);
            scratch = MemoryUtil.nmemRealloc(scratch, scratchSize);
        }

        return scratch;
    }

    public static void push(VertexConsumer consumer, MemoryStack stack, long src, int count, VertexFormat format) {
        if (SODIUM) {
            SodiumVertices.push(consumer, stack, src, count, format);
        } else {
            ((RawBuffer)consumer).zakoopt$push(src, count);
        }
    }

    @Generated
    private RawVertices() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }
}
