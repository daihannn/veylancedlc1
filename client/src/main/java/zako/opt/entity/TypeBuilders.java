package zako.opt.entity;

import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.renderpearl.api.vertex.VertexFormat;
import lombok.Generated;
import net.minecraft.client.renderer.rendertype.RenderType;

public final class TypeBuilders {
    public static BufferBuilder create(ByteBufferBuilder buffer, RenderType type) {
        return new BufferBuilder(buffer, type.primitiveTopology(), type.format());
    }

    public static int positionOffset(VertexFormat format) {
        return format.getElement("Position").offset();
    }

    @Generated
    private TypeBuilders() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }
}
