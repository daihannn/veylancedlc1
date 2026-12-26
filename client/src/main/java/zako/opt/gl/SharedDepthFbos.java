package zako.opt.gl;

import com.mojang.renderpearl.backend.opengl.GlStateManager;
import it.unimi.dsi.fastutil.ints.Int2IntOpenHashMap;
import it.unimi.dsi.fastutil.ints.IntPredicate;
import lombok.Generated;
import org.lwjgl.opengl.ARBDirectStateAccess;
import org.lwjgl.opengl.GL;

public final class SharedDepthFbos {
    private static final Int2IntOpenHashMap FBO_BY_DEPTH = new Int2IntOpenHashMap();
    private static final float[] VALUE = new float[1];
    private static Boolean dsa;

    public static void remember(int depthId, int fbo) {
        FBO_BY_DEPTH.put(depthId, fbo);
    }

    public static void forget(int fbo) {
        FBO_BY_DEPTH.values().removeIf(makeIntPredicate2(fbo));
    }

    public static boolean clear(int depthId, double depth) {
        if (dsa == null) {
            dsa = GL.getCapabilities().OpenGL45 || GL.getCapabilities().GL_ARB_direct_state_access;
        }

        int fbo = FBO_BY_DEPTH.getOrDefault(depthId, 0);
        if (dsa && fbo != 0) {
            GlStateManager._depthMask(true);
            GlStateManager._disableScissorTest();
            VALUE[0] = (float)depth;
            ARBDirectStateAccess.glClearNamedFramebufferfv(fbo, 6145, 0, VALUE);
            return true;
        } else {
            return false;
        }
    }

    @Generated
    private SharedDepthFbos() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }

    private static boolean lmb_forget_0(int fbo, int f) {
        return f == fbo;
    }

    public static IntPredicate makeIntPredicate2(int i) {
        return new SharedDepthFbos.IntPredicateHandler(i);
    }

    public static final class IntPredicateHandler implements IntPredicate {
        private final int capture0;

        public IntPredicateHandler(int i) {
            this.capture0 = i;
        }

        @Override
        public boolean test(int i) {
            return SharedDepthFbos.lmb_forget_0(this.capture0, i);
        }
    }
}
