package zako.opt.gl;

import com.mojang.renderpearl.api.vertex.VertexFormat;

public interface RawBuffer {
    boolean zakoopt$accepts(VertexFormat vertexFormat);

    void zakoopt$push(long l, int i);
}
