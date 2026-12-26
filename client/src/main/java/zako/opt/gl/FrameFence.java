package zako.opt.gl;

import com.mojang.renderpearl.api.commands.GpuFence;
import lombok.Generated;
import org.lwjgl.opengl.GL11C;

public final class FrameFence implements GpuFence {
    private static FrameFence.Shared pending;
    private final FrameFence.Shared shared;
    private boolean closed;

    public static GpuFence create() {
        if (pending == null) {
            pending = new FrameFence.Shared();
        }

        pending.refs++;
        return new FrameFence(pending);
    }

    public static void endFrame() {
        if (pending != null) {
            if (pending.refs > 0) {
                pending.real = RealFence.create();
            }

            pending = null;
        }
    }

    @Override
    public boolean awaitCompletion(long timeout) {
        if (this.shared.real == null) {
            this.shared.real = RealFence.create();
            GL11C.glFlush();
            if (pending == this.shared) {
                pending = null;
            }
        }

        return this.shared.real.awaitCompletion(timeout);
    }

    @Override
    public void close() {
        if (!this.closed) {
            this.closed = true;
            if (--this.shared.refs == 0 && this.shared.real != null) {
                this.shared.real.close();
            }
        }
    }

    @Generated
    private FrameFence(FrameFence.Shared shared) {
        this.shared = shared;
    }

    private static final class Shared {
        private GpuFence real;
        private int refs;
    }
}
