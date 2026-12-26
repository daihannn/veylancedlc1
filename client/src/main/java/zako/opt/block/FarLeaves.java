package zako.opt.block;

import java.util.Iterator;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import lombok.Generated;
import net.caffeinemc.mods.sodium.client.render.SodiumWorldRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.VegetationBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import zako.opt.feature.Features;
import zako.opt.gl.MainView;

public final class FarLeaves {
    private static final int SLACK = 8;
    private static final double RECHECK = 4.0;
    private static final Map<Long, Boolean> sections = new ConcurrentHashMap<>();
    private static volatile double camX;
    private static volatile double camY;
    private static volatile double camZ;
    private static double checkedX = Double.NaN;
    private static double checkedY;
    private static double checkedZ;
    private static int checkedDistance;
    private static volatile int epoch;
    private static final boolean PLANTS = Boolean.getBoolean("zakoopt.far_plants");

    private static boolean far(FarLeaves.Section last, BlockPos pos) {
        int sx = pos.getX() >> 4;
        int sy = pos.getY() >> 4;
        int sz = pos.getZ() >> 4;
        long key = SectionPos.asLong(sx, sy, sz);
        int e = epoch;
        if (key != last.key || e != last.epoch) {
            int limit = Features.FAR_LEAVES.distance;
            last.far = distanceSqr(sx, sy, sz) > (double)limit * limit;
            last.key = key;
            last.epoch = e;
            sections.put(key, last.far);
        }

        return last.far;
    }

    public static ChunkSectionLayer type(FarLeaves.Section last, BlockState state, BlockPos pos, ChunkSectionLayer original) {
        if (Features.FAR_LEAVES.on && state != null && state.getBlock() instanceof LeavesBlock) {
            return far(last, pos) ? ChunkSectionLayer.SOLID : original;
        } else {
            return original;
        }
    }

    public static boolean hidePlant(FarLeaves.Section last, BlockState state, BlockPos pos) {
        return PLANTS && Features.FAR_LEAVES.on && state != null && state.getBlock() instanceof VegetationBlock ? far(last, pos) : false;
    }

    public static void frame() {
        if (!Features.FAR_LEAVES.on) {
            if (!sections.isEmpty()) {
                sections.clear();
                epoch++;
            }
        } else {
            Minecraft mc = Minecraft.getInstance();
            if (mc.level != null) {
                Vec3 cam = MainView.camera();
                camX = cam.x;
                camY = cam.y;
                camZ = cam.z;
                double dx = camX - checkedX;
                double dy = camY - checkedY;
                double dz = camZ - checkedZ;
                int limit = Features.FAR_LEAVES.distance;
                if (dx * dx + dy * dy + dz * dz >= 16.0 || limit != checkedDistance) {
                    checkedX = camX;
                    checkedY = camY;
                    checkedZ = camZ;
                    checkedDistance = limit;
                    epoch++;
                    SodiumWorldRenderer renderer = SodiumWorldRenderer.instanceNullable();
                    double keep = (mc.options.getEffectiveRenderDistance() + 2) * 16;
                    Iterator<Entry<Long, Boolean>> it = sections.entrySet().iterator();

                    while (it.hasNext()) {
                        Entry<Long, Boolean> e = it.next();
                        long key = e.getKey();
                        int sx = SectionPos.x(key);
                        int sy = SectionPos.y(key);
                        int sz = SectionPos.z(key);
                        double d = distance(sx, sy, sz);
                        if (d > keep) {
                            it.remove();
                        } else if (renderer != null && (e.getValue() ? d < limit - 8 : d > limit + 8)) {
                            e.setValue(!e.getValue());
                            renderer.scheduleRebuildForChunk(sx, sy, sz, false);
                        }
                    }
                }
            }
        }
    }

    private static double distance(int sx, int sy, int sz) {
        return Math.sqrt(distanceSqr(sx, sy, sz));
    }

    private static double distanceSqr(int sx, int sy, int sz) {
        double dx = (sx << 4) + 8 - camX;
        double dy = (sy << 4) + 8 - camY;
        double dz = (sz << 4) + 8 - camZ;
        return dx * dx + dy * dy + dz * dz;
    }

    @Generated
    private FarLeaves() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }

    public static final class Section {
        private long key = Long.MIN_VALUE;
        private int epoch = -1;
        private boolean far;
    }
}
