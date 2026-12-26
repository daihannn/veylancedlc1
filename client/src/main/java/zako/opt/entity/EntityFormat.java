package zako.opt.entity;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.renderpearl.api.vertex.VertexFormat;
import lombok.Generated;

public final class EntityFormat {
    public static final VertexFormat FORMAT = DefaultVertexFormat.ENTITY;

    @Generated
    private EntityFormat() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }
}
