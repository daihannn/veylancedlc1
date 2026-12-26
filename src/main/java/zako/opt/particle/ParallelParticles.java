package zako.opt.particle;

import java.util.ArrayList;
import java.util.List;
import java.util.Queue;
import java.util.Map.Entry;
import java.util.function.IntConsumer;
import lombok.Generated;
import net.minecraft.CrashReport;
import net.minecraft.ReportedException;
import net.minecraft.client.Camera;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.particle.SingleQuadParticle.Layer;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.state.level.QuadParticleRenderState;
import net.minecraft.world.phys.Vec3;
import zako.opt.feature.Features;
import zako.opt.mixin.particle.ParticleAccessor;
import zako.opt.mixin.particle.QuadParticleRenderStateAccessor;
import zako.opt.mixin.particle.QuadParticleStorageInvoker;

public final class ParallelParticles {
    private static final int MIN_PARTICLES = 1024;
    private static final int BLOCK = 256;
    private static final List<QuadParticleRenderState> LOCAL = new ArrayList<>();
    private static SingleQuadParticle[] scratch = new SingleQuadParticle[0];

    public static boolean extract(Queue<SingleQuadParticle> particles, QuadParticleRenderState dest, Frustum frustum, Camera camera, float partialTick) {
        int n = particles.size();
        if (n >= 1024 && Features.PARALLEL_PARTICLES.on) {
            SingleQuadParticle[] arr = particles.toArray(scratch);
            scratch = arr;
            int blocks = (n + 256 - 1) / 256;

            while (LOCAL.size() < blocks) {
                LOCAL.add(new QuadParticleRenderState());
            }

            Vec3 cam = camera.position();
            Throwable error = Workers.run(blocks, makeIntConsumer8(arr, n, frustum, camera, cam, partialTick));
            if (error != null) {
                throw new ReportedException(CrashReport.forThrowable(error, "Rendering Particle (zakoopt parallel)"));
            }

            for (int b = 0; b < blocks; b++) {
                QuadParticleRenderState local = LOCAL.get(b);
                merge(local, dest);
                local.clear();
            }

            return true;
        } else {
            return false;
        }
    }

    private static void extractRange(
        SingleQuadParticle[] arr, int from, int to, QuadParticleRenderState out, Frustum frustum, Camera camera, Vec3 cam, float partialTick
    ) {
        for (int i = from; i < to; i++) {
            SingleQuadParticle p = arr[i];
            ParticleAccessor pos = (ParticleAccessor)p;
            double x = pos.zakoopt$x();
            double y = pos.zakoopt$y();
            double z = pos.zakoopt$z();
            if (frustum.pointInFrustum(x, y, z) && ParticleLod.keep(p, x, y, z, cam)) {
                p.extract(out, camera, partialTick);
            }
        }
    }

    private static void merge(QuadParticleRenderState from, QuadParticleRenderState to) {
        QuadParticleRenderStateAccessor toAcc = (QuadParticleRenderStateAccessor)to;

        for (Entry<Layer, Object> e : ((QuadParticleRenderStateAccessor)from).zakoopt$particles().entrySet()) {
            QuadParticleStorageInvoker src = (QuadParticleStorageInvoker)e.getValue();
            int n = src.zakoopt$count();
            if (n != 0) {
                Object existing = toAcc.zakoopt$particles().get(e.getKey());
                if (existing == null) {
                    float[] f = src.zakoopt$floats();
                    int[] in = src.zakoopt$ints();
                    to.add(e.getKey(), f[0], f[1], f[2], f[3], f[4], f[5], f[6], f[7], f[8], f[9], f[10], f[11], in[0], in[1]);
                    copy(src, 1, n - 1, (QuadParticleStorageInvoker)toAcc.zakoopt$particles().get(e.getKey()));
                } else {
                    copy(src, 0, n, (QuadParticleStorageInvoker)existing);
                }

                toAcc.zakoopt$setParticleCount(toAcc.zakoopt$particleCount() + n - (existing == null ? 1 : 0));
            }
        }
    }

    private static void copy(QuadParticleStorageInvoker src, int from, int n, QuadParticleStorageInvoker dst) {
        if (n > 0) {
            int at = dst.zakoopt$count();

            while (dst.zakoopt$capacity() < at + n) {
                dst.zakoopt$grow();
            }

            System.arraycopy(src.zakoopt$floats(), from * 12, dst.zakoopt$floats(), at * 12, n * 12);
            System.arraycopy(src.zakoopt$ints(), from * 2, dst.zakoopt$ints(), at * 2, n * 2);
            dst.zakoopt$setCount(at + n);
        }
    }

    @Generated
    private ParallelParticles() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }

    private static void lmb_extract_0(SingleQuadParticle[] arr, int n, Frustum frustum, Camera camera, Vec3 cam, float partialTick, int b) {
        extractRange(arr, b * 256, Math.min(n, (b + 1) * 256), LOCAL.get(b), frustum, camera, cam, partialTick);
    }

    public static IntConsumer makeIntConsumer8(SingleQuadParticle[] singleQuadParticleArr, int i, Frustum frustum, Camera camera, Vec3 vec, float f) {
        return new ParallelParticles.IntConsumerHandler2(singleQuadParticleArr, i, frustum, camera, vec, f);
    }

    public static final class IntConsumerHandler2 implements IntConsumer {
        private final SingleQuadParticle[] capture0;
        private final int capture1;
        private final Frustum capture2;
        private final Camera capture3;
        private final Vec3 capture4;
        private final float capture5;

        public IntConsumerHandler2(SingleQuadParticle[] singleQuadParticleArr, int i, Frustum frustum, Camera camera, Vec3 vec, float f) {
            this.capture0 = singleQuadParticleArr;
            this.capture1 = i;
            this.capture2 = frustum;
            this.capture3 = camera;
            this.capture4 = vec;
            this.capture5 = f;
        }

        @Override
        public void accept(int i) {
            ParallelParticles.lmb_extract_0(this.capture0, this.capture1, this.capture2, this.capture3, this.capture4, this.capture5, i);
        }
    }
}
