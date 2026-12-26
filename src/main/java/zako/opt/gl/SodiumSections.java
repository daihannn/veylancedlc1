package zako.opt.gl;

import lombok.Generated;
import net.caffeinemc.mods.sodium.client.render.chunk.data.SectionRenderDataUnsafe;

public final class SodiumSections {
    public static long count(long data, int facing) {
        return SectionRenderDataUnsafe.getVertexCount(data, facing);
    }

    @Generated
    private SodiumSections() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }
}
