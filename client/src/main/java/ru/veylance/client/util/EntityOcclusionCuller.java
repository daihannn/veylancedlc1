package ru.veylance.client.util;

import java.util.Iterator;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.LockSupport;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.phys.AABB;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class EntityOcclusionCuller {
    private static final Logger LOGGER;
    private static final long PASS_INTERVAL_NANOS = 25000000L;
    private static final long OCCLUSION_GRACE_NANOS = 180000000L;
    private static final long IDLE_TIMEOUT_NANOS = 5000000000L;
    private static final int MAX_STALE_FRAMES = 60;
    private static final int MIN_OCCLUDED_PASSES = 3;
    private static final int INITIAL_CAPACITY = 256;
    private static final double MIN_DISTANCE_SQUARED = 64.0;
    private static final double MAX_ENTITY_EXTENT = 4.5;
    private static final double MAX_DISTANCE_SQUARED = 36864.0;
    private static final double PREDICTION_SECONDS = 0.12;
    private static final double MAX_PREDICTION_DISTANCE = 4.0;
    private static final ConcurrentHashMap targets;
    private static volatile double cameraX;
    private static volatile double cameraY;
    private static volatile double cameraZ;
    private static volatile boolean hasCamera;
    private static volatile int frameIndex;
    private static volatile long lastFrameNanos;
    private static volatile Thread worker;
    private static boolean failureLogged;

    private EntityOcclusionCuller() {
    }

    public static void beginFrame() {
        frameIndex++;
        lastFrameNanos = System.nanoTime();
    }

    public static boolean isVisible(Entity entity, AABB bounds, double cameraX, double cameraY, double cameraZ) {
        double obj = (bounds.minX + bounds.maxX) * 0.5 - cameraX;
        double d = (bounds.minY + bounds.maxY) * 0.5 - cameraY;
        double d2 = (bounds.minZ + bounds.maxZ) * 0.5 - cameraZ;
        double d3 = obj * obj + d * d + d2 * d2;
        if (!(d3 <= 64.0) && !(d3 > 36864.0)) {
            if (!(bounds.maxX - bounds.minX > 4.5) && !(bounds.maxY - bounds.minY > 4.5) && !(bounds.maxZ - bounds.minZ > 4.5)) {
                hasCamera = true;
                Integer id = entity.getId();
                EntityOcclusionCuller.Target target2 = (EntityOcclusionCuller.Target)targets.get(id);
                if (target2 == null) {
                    EntityOcclusionCuller.Target target = new EntityOcclusionCuller.Target();
                    target.minX = bounds.minX;
                    target.minY = bounds.minY;
                    target.minZ = bounds.minZ;
                    target.maxX = bounds.maxX;
                    target.maxY = bounds.maxY;
                    target.maxZ = bounds.maxZ;
                    target.lastSeenFrame = frameIndex;
                    target.lastVisibleNanos = System.nanoTime();
                    EntityOcclusionCuller.Target target3 = (Target)(targets.putIfAbsent(id, target));
                    target2 = target3 != null ? target3 : target;
                    if (worker == null) {
                        start();
                    }

                    return !target2.occluded;
                } else {
                    target2.minX = bounds.minX;
                    target2.minY = bounds.minY;
                    target2.minZ = bounds.minZ;
                    target2.maxX = bounds.maxX;
                    target2.maxY = bounds.maxY;
                    target2.maxZ = bounds.maxZ;
                    target2.lastSeenFrame = frameIndex;
                    if (worker == null) {
                        start();
                    }

                    return !target2.occluded;
                }
            } else {
                return true;
            }
        } else {
            return true;
        }
    }

    public static void reset() {
        targets.clear();
        hasCamera = false;
    }

    private static synchronized void start() {
        if (worker == null) {
            lastFrameNanos = System.nanoTime();
            Thread worker2 = new Thread(((Runnable)(() -> { EntityOcclusionCuller.writeValue461(); })), "Veylance Culling");
            worker2.setDaemon(true);
            worker2.setPriority(4);
            worker = worker2;
            worker2.start();
        }
    }

    private static void run() {
        Minecraft minecraft = Minecraft.getInstance();
        EntityOcclusionCuller.Tracer tracer = new EntityOcclusionCuller.Tracer();
        ClientLevel level2 = null;
        double d = 0.0;
        double d2 = 0.0;
        double d3 = 0.0;
        boolean flag = false;
        long l = System.nanoTime();

        while (true) {
            long lastVisibleNanos = System.nanoTime();
            if (targets.isEmpty() && lastVisibleNanos - lastFrameNanos > 5000000000L) {
                worker = null;
                return;
            }

            try {
                ClientLevel level = minecraft.level;
                if (level != level2) {
                    targets.clear();
                    level2 = level;
                    flag = false;
                }

                if (level != null && hasCamera && !targets.isEmpty()) {
                    double cameraX2 = cameraX;
                    double cameraY2 = cameraY;
                    double cameraZ2 = cameraZ;
                    double d4 = Math.max(0.001, (lastVisibleNanos - l) * 1.0E-9);
                    boolean flag2 = false;
                    double d5 = cameraX2;
                    double d6 = cameraY2;
                    double d7 = cameraZ2;
                    if (flag) {
                        double obj = (cameraX2 - d) / d4 * 0.12;
                        double d8 = (cameraY2 - d2) / d4 * 0.12;
                        double d9 = (cameraZ2 - d3) / d4 * 0.12;
                        double d10 = obj * obj + d8 * d8 + d9 * d9;
                        if (d10 > 0.0025) {
                            double obj2 = Math.sqrt(d10);
                            double d11 = obj2 > 4.0 ? 4.0 / obj2 : 1.0;
                            d5 = cameraX2 + obj * d11;
                            d6 = cameraY2 + d8 * d11;
                            d7 = cameraZ2 + d9 * d11;
                            flag2 = true;
                        }
                    }

                    boolean obj3 = !tracer.begin(level, cameraX2, cameraY2, cameraZ2, flag2, d5, d6, d7);
                    int frameIndex2 = frameIndex;
                    Iterator it = targets.entrySet().iterator();

                    while (it.hasNext()) {
                        EntityOcclusionCuller.Target nextValue = (EntityOcclusionCuller.Target)((Entry)it.next()).getValue();
                        if (frameIndex2 - nextValue.lastSeenFrame > 60) {
                            it.remove();
                        } else if (!obj3 && !tracer.sees(nextValue.minX, nextValue.minY, nextValue.minZ, nextValue.maxX, nextValue.maxY, nextValue.maxZ)) {
                            if (++nextValue.occludedPasses >= 3 && lastVisibleNanos - nextValue.lastVisibleNanos >= 180000000L) {
                                nextValue.occluded = true;
                            }
                        } else {
                            nextValue.occludedPasses = 0;
                            nextValue.lastVisibleNanos = lastVisibleNanos;
                            nextValue.occluded = false;
                        }
                    }

                    tracer.end();
                    d = cameraX2;
                    d2 = cameraY2;
                    d3 = cameraZ2;
                    flag = true;
                }
            } catch (Throwable failure) {
                for (EntityOcclusionCuller.Target target : (Iterable<EntityOcclusionCuller.Target>)(Object)(targets.values())) {
                    target.occludedPasses = 0;
                    target.occluded = false;
                }

                if (!failureLogged) {
                    failureLogged = true;
                    LOGGER.warn("Occlusion pass failed; keeping entities visible", failure);
                }
            }

            l = lastVisibleNanos;
            long l2 = System.nanoTime() - lastVisibleNanos;
            LockSupport.parkNanos(Math.max(4000000L, 25000000L - l2));
        }
    }

    public static void writeValue461() {
        run();
    }

    static {
        Logger logger = LoggerFactory.getLogger("veylance/culling");
        LOGGER = logger;
        ConcurrentHashMap targets2 = new ConcurrentHashMap(256);
        targets = targets2;
    }

    public static final class Target {
        public volatile double minX;
        public volatile double minY;
        public volatile double minZ;
        public volatile double maxX;
        public volatile double maxY;
        public volatile double maxZ;
        public volatile int lastSeenFrame;
        public volatile boolean occluded;
        public int occludedPasses;
        public long lastVisibleNanos;
    }

    public static final class Tracer {
        private ClientLevel level;
        private int minY;
        private int maxY;
        private int cachedChunkX;
        private int cachedChunkZ;
        private boolean hasCachedChunk;
        private LevelChunk cachedChunk;
        private double cameraX;
        private double cameraY;
        private double cameraZ;
        private double predictedX;
        private double predictedY;
        private double predictedZ;
        private boolean usePrediction;

        public boolean begin(
            ClientLevel level, double cameraX, double cameraY, double cameraZ, boolean predict, double predictedX, double predictedY, double predictedZ
        ) {
            this.level = level;
            this.minY = level.getMinY();
            this.maxY = level.getMaxY();
            this.hasCachedChunk = false;
            this.cameraX = cameraX;
            this.cameraY = cameraY;
            this.cameraZ = cameraZ;
            if (this.isSolid(Mth.floor(cameraX), Mth.floor(cameraY), Mth.floor(cameraZ))) {
                return false;
            }

            this.usePrediction = predict && !this.isSolid(Mth.floor(predictedX), Mth.floor(predictedY), Mth.floor(predictedZ));
            if (this.usePrediction) {
                this.predictedX = predictedX;
                this.predictedY = predictedY;
                this.predictedZ = predictedZ;
            }

            return true;
        }

        public void end() {
            this.level = null;
            this.cachedChunk = null;
            this.hasCachedChunk = false;
        }

        private boolean isSolid(int x, int y, int z) {
            if (y >= this.minY && y <= this.maxY) {
                int cachedChunkX = x >> 4;
                int cachedChunkZ = z >> 4;
                if (!this.hasCachedChunk || cachedChunkX != this.cachedChunkX || cachedChunkZ != this.cachedChunkZ) {
                    this.cachedChunk = this.level.getChunkSource().getChunk(cachedChunkX, cachedChunkZ, ChunkStatus.FULL, false);
                    this.cachedChunkX = cachedChunkX;
                    this.cachedChunkZ = cachedChunkZ;
                    this.hasCachedChunk = true;
                }

                if (this.cachedChunk == null) {
                    return false;
                } else {
                    int sectionIndex = this.cachedChunk.getSectionIndex(y);
                    if (sectionIndex >= 0 && sectionIndex < this.cachedChunk.getSectionsCount()) {
                        LevelChunkSection section = this.cachedChunk.getSection(sectionIndex);
                        return !section.hasOnlyAir() && section.getBlockState(x & 15, y & 15, z & 15).isSolidRender();
                    } else {
                        return false;
                    }
                }
            } else {
                return false;
            }
        }

        public boolean sees(double minX, double minY, double minZ, double maxX, double maxY, double maxZ) {
            double obj = (minX + maxX) * 0.5;
            double d = (minY + maxY) * 0.5;
            double d2 = (minZ + maxZ) * 0.5;
            if (this.seesPoint(obj, d, d2)) {
                return true;
            }

            double obj2 = minX - 0.1;
            double d3 = maxX + 0.1;
            double d4 = maxY + 0.15;
            double d5 = minZ - 0.1;
            double d6 = maxZ + 0.1;
            return this.seesPoint(obj2, d4, d5)
                || this.seesPoint(d3, d4, d6)
                || this.seesPoint(obj2, d4, d6)
                || this.seesPoint(d3, d4, d5)
                || this.seesPoint(obj2, minY, d5)
                || this.seesPoint(d3, minY, d6)
                || this.seesPoint(obj2, minY, d6)
                || this.seesPoint(d3, minY, d5);
        }

        private boolean seesPoint(double x, double y, double z) {
            if (this.isSolid(Mth.floor(x), Mth.floor(y), Mth.floor(z))) {
                return false;
            } else {
                return this.clear(this.cameraX, this.cameraY, this.cameraZ, x, y, z)
                    ? true
                    : this.usePrediction && this.clear(this.predictedX, this.predictedY, this.predictedZ, x, y, z);
            }
        }

        private boolean clear(double fromX, double fromY, double fromZ, double toX, double toY, double toZ) {
            int obj = Mth.floor(fromX);
            int i = Mth.floor(fromY);
            int i2 = Mth.floor(fromZ);
            int i3 = Mth.floor(toX);
            int i4 = Mth.floor(toY);
            int i5 = Mth.floor(toZ);
            int i6 = Math.abs(i3 - obj) + Math.abs(i4 - i) + Math.abs(i5 - i2);
            if (i6 > 1 && i6 <= 256) {
                double obj2 = toX - fromX;
                double d = toY - fromY;
                double d2 = toZ - fromZ;
                int i7 = obj2 > 0.0 ? 1 : -1;
                int i8 = d > 0.0 ? 1 : -1;
                int i9 = d2 > 0.0 ? 1 : -1;
                double d3 = obj2 == 0.0 ? Double.POSITIVE_INFINITY : Math.abs(1.0 / obj2);
                double d4 = d == 0.0 ? Double.POSITIVE_INFINITY : Math.abs(1.0 / d);
                double d5 = d2 == 0.0 ? Double.POSITIVE_INFINITY : Math.abs(1.0 / d2);
                double d6 = obj2 == 0.0 ? Double.POSITIVE_INFINITY : (obj2 > 0.0 ? obj + 1 - fromX : fromX - obj) * d3;
                double d7 = d == 0.0 ? Double.POSITIVE_INFINITY : (d > 0.0 ? i + 1 - fromY : fromY - i) * d4;
                double d8 = d2 == 0.0 ? Double.POSITIVE_INFINITY : (d2 > 0.0 ? i2 + 1 - fromZ : fromZ - i2) * d5;

                for (int i10 = i6 - 1; i10 > 0; i10--) {
                    if (d6 <= d7 && d6 <= d8) {
                        obj += i7;
                        d6 += d3;
                    } else if (d7 <= d8) {
                        i += i8;
                        d7 += d4;
                    } else {
                        i2 += i9;
                        d8 += d5;
                    }

                    if (this.isSolid(obj, i, i2)) {
                        return false;
                    }
                }

                return true;
            } else {
                return true;
            }
        }
    }
}
