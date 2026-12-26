package zako.opt.gl;

import com.mojang.blaze3d.pipeline.RenderTarget;
import it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.Arrays;
import java.util.List;
import java.util.function.LongPredicate;
import java.util.function.Supplier;
import lombok.Generated;
import net.caffeinemc.mods.sodium.client.model.quad.properties.ModelQuadFacing;
import net.caffeinemc.mods.sodium.client.render.chunk.ChunkRenderMatrices;
import net.caffeinemc.mods.sodium.client.render.chunk.LocalSectionIndex;
import net.caffeinemc.mods.sodium.client.render.chunk.data.SectionRenderDataStorage;
import net.caffeinemc.mods.sodium.client.render.chunk.lists.ChunkRenderList;
import net.caffeinemc.mods.sodium.client.render.chunk.lists.ChunkRenderListIterable;
import net.caffeinemc.mods.sodium.client.render.chunk.region.RenderRegion;
import net.caffeinemc.mods.sodium.client.render.chunk.terrain.DefaultTerrainRenderPasses;
import net.caffeinemc.mods.sodium.client.render.chunk.terrain.TerrainRenderPass;
import net.caffeinemc.mods.sodium.client.render.viewport.CameraTransform;
import net.caffeinemc.mods.sodium.client.util.iterator.ByteIterator;
import net.minecraft.core.SectionPos;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.lwjgl.opengl.GL;
import org.lwjgl.opengl.GL11C;
import org.lwjgl.opengl.GL13C;
import org.lwjgl.opengl.GL15C;
import org.lwjgl.opengl.GL20C;
import org.lwjgl.opengl.GL30C;
import org.lwjgl.opengl.GL32C;
import org.lwjgl.opengl.GL33C;
import org.lwjgl.opengl.GLCapabilities;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import zako.opt.DebugInfo;
import zako.opt.DebugToggle;
import zako.opt.feature.Features;

public final class OcclusionCull {
    @Generated
    private static final Logger log = LoggerFactory.getLogger("zakoopt");
    private static final int SLOTS = 3;
    private static final int BLOCK = 8;
    private static final double NEAR = 24.0;
    private static final double MOVE = 0.5;
    private static final int EXPIRE = 6;
    private static final int MAX_TEXELS = 4096;
    private static final int TRIAL = 40;
    private static final long RETRIAL_NS = 20000000000L;
    private static final double MARGIN = 0.98;
    private static final boolean FORCED = Boolean.getBoolean("zakoopt.occlusion_cull.force");
    private static final TerrainRenderPass[] PASSES = new TerrainRenderPass[]{
        DefaultTerrainRenderPasses.SOLID, DefaultTerrainRenderPasses.CUTOUT, DefaultTerrainRenderPasses.TRANSLUCENT
    };
    private static int program;
    private static int vao;
    private static int fbo;
    private static int texture;
    private static int uDepth;
    private static int uBlock;
    private static int uSize;
    private static int uReversed;
    private static int texWidth;
    private static int texHeight;
    private static boolean ready;
    private static boolean failed;
    private static boolean armed;
    private static int frame;
    private static long lastPassNs;
    private static double camX;
    private static double camY;
    private static double camZ;
    private static boolean worth = true;
    private static int trialFrame = -1;
    private static long trialEndNs;
    private static long lastFrameNs;
    private static final long[][] trialTimes = new long[2][80];
    private static final int[] pbos = new int[3];
    private static final long[] fences = new long[3];
    private static final int[] slotFrame = new int[3];
    private static final int[] slotWidth = new int[3];
    private static final int[] slotHeight = new int[3];
    private static final Matrix4f[] slotMatrix = new Matrix4f[]{new Matrix4f(), new Matrix4f(), new Matrix4f()};
    private static final boolean[] slotReversed = new boolean[3];
    private static final boolean[] slotZeroToOne = new boolean[3];
    private static final double[][] slotCamera = new double[3][3];
    private static float[] depth = new float[0];
    private static int depthWidth;
    private static int depthHeight;
    private static int depthFrame = -1073741824;
    private static final Matrix4f depthMatrix = new Matrix4f();
    private static boolean depthReversed;
    private static boolean depthZeroToOne;
    private static double depthX;
    private static double depthY;
    private static double depthZ;
    private static final Long2IntOpenHashMap verdicts = new Long2IntOpenHashMap();
    private static final OcclusionCull.Filter filter = new OcclusionCull.Filter();
    private static final SectionRenderDataStorage[] storages = new SectionRenderDataStorage[PASSES.length];
    private static final float[] corner = new float[4];
    private static long sections;
    private static long culled;
    private static long weightAll;
    private static long weightCulled;
    private static long cpuNs;
    private static long statFrames;
    private static long windowStart;
    private static String line = "Occlusion: collecting";
    private static boolean cpu;

    public static void beginPass(TerrainRenderPass pass, CameraTransform camera, ChunkRenderMatrices matrices) {
        if (pass == DefaultTerrainRenderPasses.SOLID && !failed) {
            cpu = Boolean.getBoolean("zakoopt.occlusion_cull.cpu");
            long now = System.nanoTime();
            if (now - lastPassNs > 1000000000L) {
                depthFrame = -1073741824;
            }

            trial(now);
            lastPassNs = now;
            frame++;
            camX = camera.x;
            camY = camera.y;
            camZ = camera.z;
            armed = true;
            if (cpu) {
                long start = System.nanoTime();
                if (culling()) {
                    RenderTarget target = MainView.target();
                    boolean rev = reversed(matrices);
                    boolean z01 = zeroToOne();
                    depthMatrix.set(matrices.projection()).mul(matrices.modelView());
                    CpuOcclusion.build(depthMatrix, camX, camY, camZ, rev, z01, (float)target.width / target.height);
                    depth = CpuOcclusion.depth;
                    depthWidth = CpuOcclusion.width;
                    depthHeight = CpuOcclusion.height;
                    depthReversed = rev;
                    depthZeroToOne = z01;
                    depthX = camX;
                    depthY = camY;
                    depthZ = camZ;
                    depthFrame = frame;
                }

                cpuNs = cpuNs + (System.nanoTime() - start);
            } else if (ready) {
                long start = System.nanoTime();
                collect();
                cpuNs = cpuNs + (System.nanoTime() - start);
            }
        }
    }

    public static void endPass(ChunkRenderMatrices matrices, ChunkRenderListIterable lists, TerrainRenderPass pass, CameraTransform camera) {
        if (pass == DefaultTerrainRenderPasses.CUTOUT && armed && !failed) {
            armed = false;
            if (cpu) {
                if (DebugToggle.visible()) {
                    count(lists);
                }

                statFrames++;
                window();
            } else if (GlTargets.depth(MainView.target()) >= 0 && (ready || init())) {
                long start = System.nanoTime();
                if (culling()) {
                    capture(frame % 3, matrices, camera);
                }

                if (DebugToggle.visible()) {
                    count(lists);
                }

                cpuNs = cpuNs + (System.nanoTime() - start);
                statFrames++;
                window();
            }
        }
    }

    public static ByteIterator filter(ByteIterator sections, RenderRegion region) {
        if (sections == null || !ready && !cpu) {
            return sections;
        }

        filter.in = sections;
        filter.region = region;
        filter.advance();
        return filter;
    }

    private static boolean hidden(RenderRegion region, int local) {
        int cx = region.getChunkX() + LocalSectionIndex.unpackX(local);
        int cy = region.getChunkY() + LocalSectionIndex.unpackY(local);
        int cz = region.getChunkZ() + LocalSectionIndex.unpackZ(local);
        return hidden(SectionPos.asLong(cx, cy, cz), cx, cy, cz);
    }

    private static boolean hidden(long key, int cx, int cy, int cz) {
        int v = verdicts.get(key);
        if (v >= 0 && v >>> 1 == frame) {
            return (v & 1) != 0;
        }

        boolean hidden = test(cx, cy, cz);
        verdicts.put(key, frame << 1 | (hidden ? 1 : 0));
        return hidden;
    }

    private static boolean culling() {
        if (FORCED) {
            return true;
        } else {
            return trialFrame < 0 ? worth : trialFrame / 40 % 2 == 0;
        }
    }

    private static void trial(long now) {
        long dt = now - lastFrameNs;
        lastFrameNs = now;
        if (trialFrame < 0) {
            if (now > trialEndNs + 20000000000L) {
                trialFrame = 0;
            }
        } else {
            if (trialFrame % 40 != 0 && dt > 0L && dt < 200000000L) {
                int run = trialFrame / 40;
                trialTimes[run % 2][run / 2 * 40 + trialFrame % 40] = dt;
            }

            if (++trialFrame == 160) {
                long on = median(trialTimes[0]);
                long off = median(trialTimes[1]);
                worth = on < off * 0.98;
                log.info("Occlusion culling {}: {} us a frame with it, {} us without", worth ? "on" : "off", on / 1000L, off / 1000L);
                trialFrame = -1;
                trialEndNs = now;
            }
        }
    }

    private static long median(long[] times) {
        long[] sorted = Arrays.stream(times).filter(((LongPredicate)((_p0) -> OcclusionCull.lmb_median_0(_p0)))).sorted().toArray();
        Arrays.fill(times, 0L);
        return sorted.length == 0 ? Long.MAX_VALUE : sorted[sorted.length / 2];
    }

    private static boolean usable() {
        double mx = camX - depthX;
        double my = camY - depthY;
        double mz = camZ - depthZ;
        return frame - depthFrame <= 6 && mx * mx + my * my + mz * mz <= 0.25;
    }

    private static boolean test(int cx, int cy, int cz) {
        if (cpu && Boolean.getBoolean("zakoopt.occlusion_cull.ceiling")) {
            return (cy << 4) + 16 < camY - 24.0;
        }

        if (!usable()) {
            return false;
        }

        int x = cx << 4;
        int y = cy << 4;
        int z = cz << 4;
        double dx = Math.max(Math.max(x - camX, camX - x - 16.0), 0.0);
        double dy = Math.max(Math.max(y - camY, camY - y - 16.0), 0.0);
        double dz = Math.max(Math.max(z - camZ, camZ - z - 16.0), 0.0);
        if (dx * dx + dy * dy + dz * dz < 576.0) {
            return false;
        }

        float minX = Float.MAX_VALUE;
        float minY = Float.MAX_VALUE;
        float maxX = -Float.MAX_VALUE;
        float maxY = -Float.MAX_VALUE;
        float nearest = depthReversed ? -Float.MAX_VALUE : Float.MAX_VALUE;

        for (int i = 0; i < 8; i++) {
            float px = (float)(x - 1 + ((i & 1) == 0 ? 0 : 18) - depthX);
            float py = (float)(y - 1 + ((i & 2) == 0 ? 0 : 18) - depthY);
            float pz = (float)(z - 1 + ((i & 4) == 0 ? 0 : 18) - depthZ);
            Matrix4f m = depthMatrix;
            float w = m.m03() * px + m.m13() * py + m.m23() * pz + m.m33();
            if (w < 0.05F) {
                return false;
            }

            float nx = (m.m00() * px + m.m10() * py + m.m20() * pz + m.m30()) / w;
            float ny = (m.m01() * px + m.m11() * py + m.m21() * pz + m.m31()) / w;
            float nz = (m.m02() * px + m.m12() * py + m.m22() * pz + m.m32()) / w;
            minX = Math.min(minX, nx);
            maxX = Math.max(maxX, nx);
            minY = Math.min(minY, ny);
            maxY = Math.max(maxY, ny);
            nearest = depthReversed ? Math.max(nearest, nz) : Math.min(nearest, nz);
        }

        if (!(maxX < -1.0F) && !(minX > 1.0F) && !(maxY < -1.0F) && !(minY > 1.0F)) {
            minX = Math.max(minX, -1.0F);
            maxX = Math.min(maxX, 1.0F);
            minY = Math.max(minY, -1.0F);
            maxY = Math.min(maxY, 1.0F);
            int x0 = (int)((minX * 0.5F + 0.5F) * depthWidth);
            int x1 = Math.min(depthWidth - 1, (int)((maxX * 0.5F + 0.5F) * depthWidth));
            int y0 = (int)((minY * 0.5F + 0.5F) * depthHeight);
            int y1 = Math.min(depthHeight - 1, (int)((maxY * 0.5F + 0.5F) * depthHeight));
            if ((x1 - x0 + 1) * (y1 - y0 + 1) > (cpu ? depthWidth * depthHeight : 4096)) {
                return false;
            }

            float boxDepth = depthZeroToOne ? nearest : nearest * 0.5F + 0.5F;

            for (int ty = y0; ty <= y1; ty++) {
                int row = ty * depthWidth;

                for (int tx = x0; tx <= x1; tx++) {
                    if (depthReversed ? depth[row + tx] <= boxDepth : depth[row + tx] >= boxDepth) {
                        return false;
                    }
                }
            }

            return true;
        } else {
            return false;
        }
    }

    private static void collect() {
        int newest = -1;

        for (int s = 0; s < 3; s++) {
            if (fences[s] != 0L && GL32C.glClientWaitSync(fences[s], 0, 0L) != 37147 && (newest < 0 || slotFrame[s] > slotFrame[newest])) {
                newest = s;
            }
        }

        if (newest >= 0) {
            for (int sx = 0; sx < 3; sx++) {
                if (fences[sx] != 0L && slotFrame[sx] <= slotFrame[newest]) {
                    GL32C.glDeleteSync(fences[sx]);
                    fences[sx] = 0L;
                }
            }

            int w = slotWidth[newest];
            int h = slotHeight[newest];
            if (depth.length < w * h) {
                depth = new float[w * h];
            }

            int prev = GL11C.glGetInteger(35053);
            GL15C.glBindBuffer(35051, pbos[newest]);
            ByteBuffer mapped = GL30C.glMapBufferRange(35051, 0L, (long)w * h * 4L, 1);
            if (mapped != null) {
                mapped.order(ByteOrder.nativeOrder()).asFloatBuffer().get(depth, 0, w * h);
                GL15C.glUnmapBuffer(35051);
                depthWidth = w;
                depthHeight = h;
                depthFrame = slotFrame[newest];
                depthMatrix.set(slotMatrix[newest]);
                depthReversed = slotReversed[newest];
                depthZeroToOne = slotZeroToOne[newest];
                depthX = slotCamera[newest][0];
                depthY = slotCamera[newest][1];
                depthZ = slotCamera[newest][2];
            }

            GL15C.glBindBuffer(35051, prev);
        }
    }

    private static void capture(int s, ChunkRenderMatrices matrices, CameraTransform camera) {
        if (fences[s] == 0L) {
            GpuTimers.mark("occlusion depth");
            RenderTarget target = MainView.target();
            int srcW = target.width;
            int srcH = target.height;
            int w = (srcW + 8 - 1) / 8;
            int h = (srcH + 8 - 1) / 8;
            int prevDraw = GL11C.glGetInteger(36006);
            int prevRead = GL11C.glGetInteger(36010);
            int prevProgram = GL11C.glGetInteger(35725);
            int prevVao = GL11C.glGetInteger(34229);
            int prevUnit = GL11C.glGetInteger(34016);
            GL13C.glActiveTexture(33984);
            int prevTexture = GL11C.glGetInteger(32873);
            int prevPack = GL11C.glGetInteger(35053);
            int[] viewport = new int[4];
            GL11C.glGetIntegerv(2978, viewport);
            boolean depthTest = GL11C.glIsEnabled(2929);
            boolean blend = GL11C.glIsEnabled(3042);
            boolean cull = GL11C.glIsEnabled(2884);
            boolean scissor = GL11C.glIsEnabled(3089);
            boolean depthMask = GL11C.glGetBoolean(2930);
            if (w != texWidth || h != texHeight) {
                texWidth = w;
                texHeight = h;
                GL11C.glBindTexture(3553, texture);
                GL11C.glTexImage2D(3553, 0, 33326, w, h, 0, 6403, 5126, (ByteBuffer)null);

                for (int p = 0; p < 3; p++) {
                    GL15C.glBindBuffer(35051, pbos[p]);
                    GL15C.glBufferData(35051, (long)w * h * 4L, 35041);
                }
            }

            GL30C.glBindFramebuffer(36160, fbo);
            GL11C.glViewport(0, 0, w, h);
            GL11C.glDisable(2929);
            GL11C.glDisable(3042);
            GL11C.glDisable(2884);
            GL11C.glDisable(3089);
            GL11C.glDepthMask(false);
            GL20C.glUseProgram(program);
            GL30C.glBindVertexArray(vao);
            int prevSampler = GL11C.glGetInteger(35097);
            GL33C.glBindSampler(0, 0);
            GL11C.glBindTexture(3553, GlTargets.depth(target));
            GL20C.glUniform1i(uDepth, 0);
            GL20C.glUniform2i(uBlock, 8, 8);
            GL20C.glUniform2i(uSize, srcW, srcH);
            boolean reversed = reversed(matrices);
            GL20C.glUniform1i(uReversed, reversed ? 1 : 0);
            GL11C.glDrawArrays(4, 0, 3);
            GL15C.glBindBuffer(35051, pbos[s]);
            int rowLength = GL11C.glGetInteger(3330);
            int skipRows = GL11C.glGetInteger(3331);
            int skipPixels = GL11C.glGetInteger(3332);
            int alignment = GL11C.glGetInteger(3333);
            GL11C.glPixelStorei(3330, 0);
            GL11C.glPixelStorei(3331, 0);
            GL11C.glPixelStorei(3332, 0);
            GL11C.glPixelStorei(3333, 4);
            GL30C.glBindFramebuffer(36008, fbo);
            GL11C.glReadBuffer(36064);
            GL11C.glReadPixels(0, 0, w, h, 6403, 5126, 0L);
            GL11C.glPixelStorei(3330, rowLength);
            GL11C.glPixelStorei(3331, skipRows);
            GL11C.glPixelStorei(3332, skipPixels);
            GL11C.glPixelStorei(3333, alignment);
            fences[s] = GL32C.glFenceSync(37143, 0);
            slotFrame[s] = frame;
            slotWidth[s] = w;
            slotHeight[s] = h;
            slotMatrix[s].set(matrices.projection()).mul(matrices.modelView());
            slotReversed[s] = reversed;
            slotZeroToOne[s] = zeroToOne();
            slotCamera[s][0] = camera.x;
            slotCamera[s][1] = camera.y;
            slotCamera[s][2] = camera.z;
            GL15C.glBindBuffer(35051, prevPack);
            GL30C.glBindFramebuffer(36009, prevDraw);
            GL30C.glBindFramebuffer(36008, prevRead);
            GL11C.glViewport(viewport[0], viewport[1], viewport[2], viewport[3]);
            GL11C.glBindTexture(3553, prevTexture);
            GL33C.glBindSampler(0, prevSampler);
            GL13C.glActiveTexture(prevUnit);
            GL30C.glBindVertexArray(prevVao);
            GL20C.glUseProgram(prevProgram);
            GL11C.glDepthMask(depthMask);
            if (depthTest) {
                GL11C.glEnable(2929);
            }

            if (blend) {
                GL11C.glEnable(3042);
            }

            if (cull) {
                GL11C.glEnable(2884);
            }

            if (scissor) {
                GL11C.glEnable(3089);
            }

            GpuTimers.mark("entities, block entities");
        }
    }

    private static void count(ChunkRenderListIterable lists) {
        for (java.util.Iterator<ChunkRenderList> it = lists.iterator(); it.hasNext(); ) {
            ChunkRenderList list = it.next();
            RenderRegion region = list.getRegion();
            ByteIterator iterator = list.sectionsWithGeometryIterator(false);
            if (iterator != null) {
                for (int p = 0; p < PASSES.length; p++) {
                    storages[p] = region.getStorage(PASSES[p]);
                }

                while (iterator.hasNext()) {
                    int local = iterator.nextByteAsInt();
                    long weight = weight(local);
                    sections++;
                    weightAll += weight;
                    if (hidden(region, local)) {
                        culled++;
                        weightCulled += weight;
                    }
                }
            }
        }
    }

    private static long weight(int local) {
        long elements = 0L;

        for (SectionRenderDataStorage storage : storages) {
            if (storage != null) {
                long data = storage.getDataPointer(local);

                for (int facing = 0; facing < ModelQuadFacing.COUNT; facing++) {
                    elements += SodiumSections.count(data, facing);
                }
            }
        }

        return elements;
    }

    private static void window() {
        long now = System.nanoTime();
        if (windowStart == 0L) {
            windowStart = now;
        } else if (now - windowStart >= 1000000000L && statFrames != 0L) {
            line = "Occlusion%s%s: %d%% of triangles culled (%d of %d sections); %.2f ms CPU; depth %d frames old"
                .formatted(
                    cpu
                        ? " CPU[groups %d planes %d missing %d covered %d]"
                            .formatted(CpuOcclusion.groups, CpuOcclusion.planes, CpuOcclusion.missing, CpuOcclusion.covered)
                        : "",
                    FORCED ? " (forced)" : (trialFrame >= 0 ? " (measuring)" : (worth ? "" : " (off: slower here)")),
                    weightAll == 0L ? 0L : weightCulled * 100L / weightAll,
                    culled / statFrames,
                    sections / statFrames,
                    cpuNs / 1000000.0 / statFrames,
                    frame - depthFrame
                );
            statFrames = 0L;
            cpuNs = 0L;
            weightCulled = 0L;
            weightAll = 0L;
            culled = 0L;
            sections = 0L;
            windowStart = now;
            if (verdicts.size() > 65536) {
                verdicts.clear();
            }
        }
    }

    private static boolean reversed(ChunkRenderMatrices matrices) {
        Matrix4fc p = matrices.projection();
        float near = (p.m22() * -1.0F + p.m32()) / (p.m23() * -1.0F + p.m33());
        return (p.m22() * -1000.0F + p.m32()) / (p.m23() * -1000.0F + p.m33()) < near;
    }

    private static boolean zeroToOne() {
        GLCapabilities caps;
        try {
            caps = GL.getCapabilities();
        } catch (IllegalStateException failure) {
            return true;
        }

        return (caps.OpenGL45 || caps.GL_ARB_clip_control) && GL11C.glGetInteger(37725) == 37727;
    }

    private static boolean init() {
        try {
            int vs = shader(
                35633,
                "#version 150 core\nvoid main() {\n\tvec2 p = vec2((gl_VertexID << 1) & 2, gl_VertexID & 2);\n\tgl_Position = vec4(p * 2.0 - 1.0, 0.0, 1.0);\n}\n"
            );
            int fs = shader(
                35632,
                "#version 150 core\nuniform sampler2D depth;\nuniform ivec2 block;\nuniform ivec2 size;\nuniform bool reversed;\nout vec4 color;\nvoid main() {\n\tivec2 origin = ivec2(gl_FragCoord.xy) * block;\n\tfloat far = reversed ? 1.0 : 0.0;\n\tfor (int y = 0; y < block.y; y++) {\n\t\tfor (int x = 0; x < block.x; x++) {\n\t\t\tfloat d = texelFetch(depth, min(origin + ivec2(x, y), size - 1), 0).r;\n\t\t\tfar = reversed ? min(far, d) : max(far, d);\n\t\t}\n\t}\n\tcolor = vec4(far);\n}\n"
            );
            program = GL20C.glCreateProgram();
            GL20C.glAttachShader(program, vs);
            GL20C.glAttachShader(program, fs);
            GL20C.glLinkProgram(program);
            GL20C.glDeleteShader(vs);
            GL20C.glDeleteShader(fs);
            if (GL20C.glGetProgrami(program, 35714) == 0) {
                throw new IllegalStateException(GL20C.glGetProgramInfoLog(program));
            }

            uDepth = GL20C.glGetUniformLocation(program, "depth");
            uBlock = GL20C.glGetUniformLocation(program, "block");
            uSize = GL20C.glGetUniformLocation(program, "size");
            uReversed = GL20C.glGetUniformLocation(program, "reversed");
            vao = GL30C.glGenVertexArrays();
            int prevTexture = GL11C.glGetInteger(32873);
            int prevFbo = GL11C.glGetInteger(36006);
            texture = GL11C.glGenTextures();
            GL11C.glBindTexture(3553, texture);
            GL11C.glTexParameteri(3553, 10241, 9728);
            GL11C.glTexParameteri(3553, 10240, 9728);
            GL11C.glTexImage2D(3553, 0, 33326, 1, 1, 0, 6403, 5126, (ByteBuffer)null);
            fbo = GL30C.glGenFramebuffers();
            GL30C.glBindFramebuffer(36160, fbo);
            GL30C.glFramebufferTexture2D(36160, 36064, 3553, texture, 0);
            GL30C.glBindFramebuffer(36160, prevFbo);
            GL11C.glBindTexture(3553, prevTexture);
            GL15C.glGenBuffers(pbos);
            texHeight = -1;
            texWidth = -1;
            ready = true;
            log.info("Occlusion culling ready");
            return true;
        } catch (RuntimeException failure) {
            failed = true;
            log.error("Occlusion culling could not start", failure);
            return false;
        }
    }

    private static int shader(int type, String source) {
        int shader = GL20C.glCreateShader(type);
        GL20C.glShaderSource(shader, source);
        GL20C.glCompileShader(shader);
        if (GL20C.glGetShaderi(shader, 35713) == 0) {
            throw new IllegalStateException(GL20C.glGetShaderInfoLog(shader));
        } else {
            return shader;
        }
    }

    @Generated
    private OcclusionCull() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }

    private static boolean lmb_median_0(long t) {
        return t > 0L;
    }

    private static List lmb_static_0() {
        return Features.OCCLUSION_CULL.on ? List.of(line) : List.of();
    }

    static {
        verdicts.defaultReturnValue(-1);
        DebugInfo.EXTRA.add((java.util.function.Supplier<java.util.List<String>>)(java.util.function.Supplier<?>)((Supplier)(() -> OcclusionCull.lmb_static_0())));
    }

    private static final class Filter implements ByteIterator {
        ByteIterator in;
        RenderRegion region;
        int next = -1;

        void advance() {
            this.next = -1;

            while (this.in.hasNext()) {
                int local = this.in.nextByteAsInt();
                if (!OcclusionCull.hidden(this.region, local)) {
                    this.next = local;
                    return;
                }
            }
        }

        @Override
        public boolean hasNext() {
            return this.next >= 0;
        }

        @Override
        public int nextByteAsInt() {
            int local = this.next;
            this.advance();
            return local;
        }
    }

}
