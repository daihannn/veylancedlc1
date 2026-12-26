package zako.opt.gl;

import com.mojang.renderpearl.backend.opengl.GlStateManager;
import com.mojang.renderpearl.backend.opengl.GlTexture;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import lombok.Generated;
import org.lwjgl.opengl.ARBDirectStateAccess;
import org.lwjgl.opengl.GL;
import ru.veylance.client.util.RecordSupport;

public final class DepthFbos {
    private static final Int2ObjectOpenHashMap<DepthFbos.Owner> OWNERS = new Int2ObjectOpenHashMap<>();
    private static final float[] VALUE = new float[1];
    private static Boolean dsa;

    public static void remember(GlTexture color, int depthId, int fbo) {
        OWNERS.put(depthId, new DepthFbos.Owner(color, fbo));
    }

    public static boolean clear(int depthId, double depth) {
        if (dsa == null) {
            dsa = GL.getCapabilities().OpenGL45 || GL.getCapabilities().GL_ARB_direct_state_access;
        }

        DepthFbos.Owner owner = OWNERS.get(depthId);
        if (dsa && owner != null && !owner.color.isClosed()) {
            GlStateManager._depthMask(true);
            GlStateManager._disableScissorTest();
            VALUE[0] = (float)depth;
            ARBDirectStateAccess.glClearNamedFramebufferfv(owner.fbo, 6145, 0, VALUE);
            return true;
        } else {
            return false;
        }
    }

    @Generated
    private DepthFbos() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }

    private record Owner(GlTexture color, int fbo) {
        @Override
        public final String toString() {
            return RecordSupport.toString(this, DepthFbos.Owner.class, "color;fbo", "1:color\n1:fbo");
        }

        @Override
        public final int hashCode() {
            return RecordSupport.hashCode(this, DepthFbos.Owner.class, "color;fbo", "1:color\n1:fbo");
        }

        @Override
        public final boolean equals(Object o) {
            return RecordSupport.equals(this, o, DepthFbos.Owner.class, "color;fbo", "1:color\n1:fbo");
        }
    }
}
