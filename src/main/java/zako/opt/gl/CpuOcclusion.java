package zako.opt.gl;

import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import java.util.Arrays;
import lombok.Generated;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import org.joml.Matrix4f;
import ru.veylance.client.util.RecordSupport;

public final class CpuOcclusion {
    private static final int GROUP = 4;
    private static final int RADIUS = 96;
    private static final int SCAN = 64;
    private static final long STALE_NS = 4000000000L;
    private static final int REFRESH_PER_FRAME = 8;
    private static final Long2ObjectOpenHashMap<CpuOcclusion.Columns> chunks = new Long2ObjectOpenHashMap<>();
    private static final MutableBlockPos pos = new MutableBlockPos();
    private static final float[] clip = new float[32];
    private static final float[] poly = new float[32];
    private static final float[] screen = new float[24];
    public static int width;
    public static int height;
    public static float[] depth = new float[0];
    private static float far;
    private static boolean reversed;
    private static boolean zeroToOne;
    private static int refreshed;
    public static int groups;
    public static int planes;
    public static int covered;
    public static int missing;
    private static float[] scratch = new float[0];

    public static void build(Matrix4f m, double camX, double camY, double camZ, boolean reversed, boolean zeroToOne, float aspect) {
        ClientLevel level = Minecraft.getInstance().level;
        CpuOcclusion.reversed = reversed;
        CpuOcclusion.zeroToOne = zeroToOne;
        width = 256;
        height = Math.max(16, Math.round(256.0F / aspect));
        if (depth.length != width * height) {
            depth = new float[width * height];
        }

        far = reversed ? 0.0F : 1.0F;
        Arrays.fill(depth, far);
        if (level != null) {
            refreshed = 0;
            missing = 0;
            covered = 0;
            planes = 0;
            groups = 0;
            int bx = (int)Math.floor(camX) & -4;
            int bz = (int)Math.floor(camZ) & -4;

            for (int gx = bx - 96; gx < bx + 96; gx += 4) {
                for (int gz = bz - 96; gz < bz + 96; gz += 4) {
                    int plane = plane(level, gx, gz);
                    groups++;
                    if (plane != Integer.MIN_VALUE) {
                        planes++;
                        quad(m, (float)(gx - camX), (float)(plane - camY), (float)(gz - camZ), 4.0F);
                    }
                }
            }

            erode();
        }
    }

    private static void erode() {
        if (scratch.length != depth.length) {
            scratch = new float[depth.length];
        }

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                float v = depth[y * width + x];

                for (int dy = -1; dy <= 1; dy++) {
                    int yy = y + dy;

                    for (int dx = -1; dx <= 1; dx++) {
                        int xx = x + dx;
                        float n = xx >= 0 && yy >= 0 && xx < width && yy < height ? depth[yy * width + xx] : far;
                        v = reversed ? Math.min(v, n) : Math.max(v, n);
                    }
                }

                scratch[y * width + x] = v;
            }
        }

        float[] t = depth;
        depth = scratch;
        scratch = t;
    }

    private static int plane(ClientLevel level, int gx, int gz) {
        CpuOcclusion.Columns c = columns(level, gx >> 4, gz >> 4);
        if (c == null) {
            missing++;
            return Integer.MIN_VALUE;
        }

        int lx = gx & 15;
        int lz = gz & 15;
        int low = Integer.MAX_VALUE;
        int deepest = Integer.MIN_VALUE;

        for (int x = lx; x < lx + 4; x++) {
            for (int z = lz; z < lz + 4; z++) {
                int i = z << 4 | x;
                int top = c.top[i];
                if (top == -32768) {
                    return Integer.MIN_VALUE;
                }

                low = Math.min(low, top);
                deepest = Math.max(deepest, top - c.solid[i] + 1);
            }
        }

        return deepest <= low ? low + 1 : Integer.MIN_VALUE;
    }

    private static CpuOcclusion.Columns columns(ClientLevel level, int cx, int cz) {
        long key = cx & 4294967295L | (cz & 4294967295L) << 32;
        CpuOcclusion.Columns c = chunks.get(key);
        long now = System.nanoTime();
        if (c == null || now - c.builtNs >= 4000000000L && refreshed < 8) {
            if (!(level.getChunkSource().getChunk(cx, cz, false) instanceof LevelChunk chunk)) {
                return null;
            } else {
                refreshed++;
                short[] s = new short[256];
                byte[] solid = new byte[256];
                int minY = level.getMinY();

                for (int z = 0; z < 16; z++) {
                    for (int x = 0; x < 16; x++) {
                        int y = chunk.getHeight(Types.WORLD_SURFACE, x, z);
                        int found = -32768;

                        for (int stop = Math.max(minY, y - 64); y >= stop; y--) {
                            if (chunk.getBlockState(pos.set(x, y, z)).isSolidRender()) {
                                found = y;
                                break;
                            }
                        }

                        int run = 0;
                        if (found != -32768) {
                            for (int d = found; d > found - 16 && d >= minY && chunk.getBlockState(pos.set(x, d, z)).isSolidRender(); d--) {
                                run++;
                            }
                        }

                        s[z << 4 | x] = (short)found;
                        solid[z << 4 | x] = (byte)run;
                    }
                }

                c = new CpuOcclusion.Columns(s, solid, now);
                chunks.put(key, c);
                if (chunks.size() > 4096) {
                    chunks.clear();
                }

                return c;
            }
        } else {
            return c;
        }
    }

    private static void quad(Matrix4f m, float x, float y, float z, float size) {
        float[] corners = new float[]{x, z, x + size, z, x + size, z + size, x, z + size};

        for (int i = 0; i < 4; i++) {
            float px = corners[i * 2];
            float pz = corners[i * 2 + 1];
            clip[i * 4] = m.m00() * px + m.m10() * y + m.m20() * pz + m.m30();
            clip[i * 4 + 1] = m.m01() * px + m.m11() * y + m.m21() * pz + m.m31();
            clip[i * 4 + 2] = m.m02() * px + m.m12() * y + m.m22() * pz + m.m32();
            clip[i * 4 + 3] = m.m03() * px + m.m13() * y + m.m23() * pz + m.m33();
        }

        int n = clipNear(4);
        if (n >= 3) {
            for (int i = 0; i < n; i++) {
                float w = poly[i * 4 + 3];
                float nz = poly[i * 4 + 2] / w;
                screen[i * 3] = (poly[i * 4] / w * 0.5F + 0.5F) * width;
                screen[i * 3 + 1] = (poly[i * 4 + 1] / w * 0.5F + 0.5F) * height;
                screen[i * 3 + 2] = zeroToOne ? nz : nz * 0.5F + 0.5F;
            }

            for (int i = 1; i + 1 < n; i++) {
                triangle(0, i, i + 1);
            }
        }
    }

    private static int clipNear(int n) {
        int out = 0;

        for (int i = 0; i < n; i++) {
            int a = i * 4;
            int b = (i + 1) % n * 4;
            float wa = clip[a + 3];
            float wb = clip[b + 3];
            boolean ina = wa > 0.05F;
            boolean inb = wb > 0.05F;
            if (ina) {
                System.arraycopy(clip, a, poly, out++ * 4, 4);
            }

            if (ina != inb) {
                float t = (0.05F - wa) / (wb - wa);

                for (int k = 0; k < 4; k++) {
                    poly[out * 4 + k] = clip[a + k] + (clip[b + k] - clip[a + k]) * t;
                }

                out++;
            }
        }

        return out;
    }

    private static void triangle(int a, int b, int c) {
        float x0 = screen[a * 3];
        float y0 = screen[a * 3 + 1];
        float z0 = screen[a * 3 + 2];
        float x1 = screen[b * 3];
        float y1 = screen[b * 3 + 1];
        float z1 = screen[b * 3 + 2];
        float x2 = screen[c * 3];
        float y2 = screen[c * 3 + 1];
        float z2 = screen[c * 3 + 2];
        float area = (x1 - x0) * (y2 - y0) - (x2 - x0) * (y1 - y0);
        if (!(Math.abs(area) < 1.0E-4F)) {
            if (area < 0.0F) {
                float t = x1;
                x1 = x2;
                x2 = t;
                t = y1;
                y1 = y2;
                y2 = t;
                t = z1;
                z1 = z2;
                z2 = t;
                area = -area;
            }

            float dzdx = ((z1 - z0) * (y2 - y0) - (z2 - z0) * (y1 - y0)) / area;
            float dzdy = ((z2 - z0) * (x1 - x0) - (z1 - z0) * (x2 - x0)) / area;
            float slack = (Math.abs(dzdx) + Math.abs(dzdy)) * 0.5F;
            int minX = Math.max(0, (int)Math.floor(Math.min(x0, Math.min(x1, x2))));
            int maxX = Math.min(width - 1, (int)Math.ceil(Math.max(x0, Math.max(x1, x2))));
            int minY = Math.max(0, (int)Math.floor(Math.min(y0, Math.min(y1, y2))));
            int maxY = Math.min(height - 1, (int)Math.ceil(Math.max(y0, Math.max(y1, y2))));
            float a0 = y1 - y2;
            float b0 = x2 - x1;
            float c0 = x1 * y2 - x2 * y1;
            float a1 = y2 - y0;
            float b1 = x0 - x2;
            float c1 = x2 * y0 - x0 * y2;
            float a2 = y0 - y1;
            float b2 = x1 - x0;
            float c2 = x0 * y1 - x1 * y0;

            for (int py = minY; py <= maxY; py++) {
                float cy = py + 0.5F;
                int row = py * width;

                for (int px = minX; px <= maxX; px++) {
                    float cx = px + 0.5F;
                    if (!(a0 * cx + b0 * cy + c0 < 0.0F) && !(a1 * cx + b1 * cy + c1 < 0.0F) && !(a2 * cx + b2 * cy + c2 < 0.0F)) {
                        float zc = z0 + dzdx * (cx - x0) + dzdy * (cy - y0);
                        float d = reversed ? zc - slack : zc + slack;
                        int i = row + px;
                        covered++;
                        if (reversed ? d > depth[i] : d < depth[i]) {
                            depth[i] = d;
                        }
                    }
                }
            }
        }
    }

    @Generated
    private CpuOcclusion() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }

    private record Columns(short[] top, byte[] solid, long builtNs) {
        @Override
        public final String toString() {
            return RecordSupport.toString(this, CpuOcclusion.Columns.class, "top;solid;builtNs", "1:top\n1:solid\n1:builtNs");
        }

        @Override
        public final int hashCode() {
            return RecordSupport.hashCode(this, CpuOcclusion.Columns.class, "top;solid;builtNs", "1:top\n1:solid\n1:builtNs");
        }

        @Override
        public final boolean equals(Object o) {
            return RecordSupport.equals(this, o, CpuOcclusion.Columns.class, "top;solid;builtNs", "1:top\n1:solid\n1:builtNs");
        }
    }
}
