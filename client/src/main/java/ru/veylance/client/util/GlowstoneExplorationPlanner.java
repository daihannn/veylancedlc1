package ru.veylance.client.util;

import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;
import java.util.function.DoublePredicate;
import java.util.function.Predicate;
import java.util.function.ToDoubleFunction;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class GlowstoneExplorationPlanner {
    private static final int HEADING_COUNT = 16;
    private static final double[] SLOPES;
    private static final double MAX_HOP_DISTANCE = 80.0;
    private static final double MIN_HOP_DISTANCE = 12.0;
    private static final double coord206 = 1.5;
    private static final double COLLISION_STEP = 0.5;
    private static final double coord207 = 1.5;
    private static final long GOAL_TIMEOUT_MS = 30000L;
    private static final long FAILED_HEADING_COOLDOWN_MS = 45000L;
    private static final int MAX_FLIGHT_Y = 118;
    private final Map blockedHeadingUntil;
    private final MillisTimer goalTimer;
    private Object goal;
    private long targetChunk;
    private int lastHeading;
    private double lastAngle;

    public GlowstoneExplorationPlanner() {
        this.blockedHeadingUntil = new HashMap();
        this.goalTimer = new MillisTimer();
        this.targetChunk = GlowstoneChunkMemory.INVALID_CHUNK_POS;
        this.lastHeading = -1;
        this.lastAngle = Double.longBitsToDouble(9221120237041090560L);
    }

    public void reset() {
        resetImpl(this);
    }

    public void drop_goal() {
        drop_goalImpl(this);
    }

    public Vec3 tick(ClientLevel level, LocalPlayer player, GlowstoneChunkMemory memory, boolean forceReplan) {
        return (Vec3)tickImpl(this, level, player, memory, forceReplan);
    }

    public static GlowstoneExplorationPlanner.Hop hop(ClientLevel level, LocalPlayer player, double preferredAngle, Map blockedHeadings) {
        return (GlowstoneExplorationPlanner.Hop)hopImpl(level, player, preferredAngle, blockedHeadings);
    }

    public static double free_length(ClientLevel level, LocalPlayer player, AABB bounds, Vec3 start, Vec3 direction) {
        return free_lengthImpl(level, player, bounds, start, direction);
    }

    private static double lmb_hop_0(double[] doubles) {
        return candidateScore(doubles);
    }

    private boolean lmb_tick_1(double angle) {
        Object planner = this;
        Map map = ((GlowstoneExplorationPlanner)planner).blockedHeadingUntil;
        Integer i = GlowstoneInventory.computeIndex125(angle, 16);
        return map.containsKey(i);
        }

    private static boolean lmb_tick_0(long l, Long l2) {
        return headingExpired(l, l2);
    }

    private static Predicate<Long> expiredHeadingPredicate(long now) {
        return makeReturn130(now);
    }

    private static DoublePredicate blockedHeadingPredicate(GlowstoneExplorationPlanner planner) {
        return makeReturn131(planner);
    }

    private static ToDoubleFunction candidateScoreFunction() {
        return ((ToDoubleFunction)((_p0) -> GlowstoneExplorationPlanner.readValue377((double[])_p0)));
    }

    public static void drop_goalImpl(Object instance) {
        ((GlowstoneExplorationPlanner)instance).goal = null;
    }

    public static double free_lengthImpl(Object level, Object player, Object bounds, Object start, Object direction) {
        Object levelView = level;
        Object playerView = player;
        Object originalBounds = bounds;
        Object startPosition = start;
        Object travelDirection = direction;
        AABB inflatedBounds = ((AABB)bounds).inflate(0.3, 0.2, 0.3);
        double lastClearDistance = 0.0;
        double distance = 0.5;

        while (true) {
            int rangeComparison = distance != 81.5 ? (!Double.isNaN(distance) && !Double.isNaN(81.5) ? Double.compare(distance, 81.5) : 1) : 0;
            if (rangeComparison > 0) {
                break;
            }

            Vec3 offset = ((Vec3)travelDirection).scale(distance);
            Vec3 point = ((Vec3)startPosition).add(offset);
            double y = point.y;
            double minFlightY = ((ClientLevel)levelView).getMinY() + 6;
            int lowerLimitComparison = y != minFlightY ? (!Double.isNaN(y) && !Double.isNaN(minFlightY) ? Double.compare(y, minFlightY) : 1) : 0;
            if (lowerLimitComparison < 0) {
                break;
            }

            double y2 = point.y;
            int upperLimitComparison = y2 != 118.0 ? (!Double.isNaN(y2) && !Double.isNaN(118.0) ? Double.compare(y2, 118.0) : -1) : 0;
            if (upperLimitComparison > 0) {
                break;
            }

            BlockPos blockPosition = BlockPos.containing(point);
            if (!((ClientLevel)levelView).hasChunkAt(blockPosition)) {
                break;
            }

            int inflationComparison = distance != 1.5 ? (!Double.isNaN(distance) && !Double.isNaN(1.5) ? Double.compare(distance, 1.5) : 1) : 0;
            Object collisionBounds;
            if (inflationComparison < 0) {
                collisionBounds = originalBounds;
            } else {
                collisionBounds = inflatedBounds;
            }

            AABB movedBounds = ((AABB)collisionBounds).move(offset);
            if (!((ClientLevel)levelView).noCollision((Entity)playerView, movedBounds) || CollisionPathPlanner.containsHazard((Level)levelView, movedBounds)) {
                break;
            }

            lastClearDistance = distance;
            distance += 0.5;
        }

        double clearanceAdjusted = lastClearDistance - 1.5;
        double nonnegativeDistance = Math.max(0.0, clearanceAdjusted);
        return Math.min(80.0, nonnegativeDistance);
    }

    public static Object hopImpl(Object level, Object player, double preferredAngle, Object blockedHeadings) {
        Object levelView = level;
        Object playerView = player;
        double preferredHeading = preferredAngle;
        Object blockedHeadingsView = blockedHeadings;
        Vec3 startPosition = ((LocalPlayer)player).position();
        AABB boundingBox = ((LocalPlayer)player).getBoundingBox();
        int slopeCount = Array.getLength(SLOPES);
        int candidateCapacity = 16 * slopeCount;
        ArrayList candidates = new ArrayList(candidateCapacity);

        for (int headingIndex = 0; headingIndex < 16; headingIndex++) {
            double headingValue = headingIndex;
            double fullPi = Math.PI;
            double headingAngle = headingValue * fullPi * 2.0 / 16.0;
            double angleDifference = GlowstoneInventory.compute176(headingAngle, preferredHeading);
            Integer headingKey = headingIndex;
            boolean blockedHeading = ((Map)blockedHeadingsView).containsKey(headingKey);
            double blockedPenalty;
            if (blockedHeading) {
                blockedPenalty = 360.0;
            } else {
                blockedPenalty = 0.0;
            }

            double baseCost = angleDifference + blockedPenalty;
            double[] slopeOptions = SLOPES;
            int slopeOptionCount = Array.getLength(slopeOptions);

            for (int slopeIndex = 0; slopeIndex < slopeOptionCount; slopeIndex++) {
                double candidateSlope = slopeOptions[slopeIndex];
                double[] tuple = new double[4];
                double slopePenalty = Math.abs(candidateSlope) * 15.0;
                double candidateCost = baseCost + slopePenalty;
                tuple[0] = candidateCost;
                double tupleHeading = headingIndex;
                tuple[1] = tupleHeading;
                tuple[2] = headingAngle;
                tuple[3] = candidateSlope;
                candidates.add(tuple);
            }
        }

        Comparator scoreComparator = Comparator.comparingDouble(candidateScoreFunction());
        candidates.sort(scoreComparator);
        GlowstoneExplorationPlanner.Hop bestHop = null;
        double bestCost = Double.POSITIVE_INFINITY;

        for (Object candidateValue : candidates) {
            double[] candidate = (double[])candidateValue;
            double costLowerBound = candidate[0] - 60.0;
            int boundComparison = costLowerBound != bestCost
                ? (!Double.isNaN(costLowerBound) && !Double.isNaN(bestCost) ? Double.compare(costLowerBound, bestCost) : -1)
                : 0;
            if (boundComparison >= 0) {
                break;
            }

            double directionX = Math.cos(candidate[2]);
            double slope = candidate[3];
            double directionZ = Math.sin(candidate[2]);
            Vec3 direction = new Vec3(directionX, slope, directionZ).normalize();
            double clearDistance = free_lengthImpl(levelView, playerView, boundingBox, startPosition, direction);
            int distanceComparison = clearDistance != 12.0
                ? (!Double.isNaN(clearDistance) && !Double.isNaN(12.0) ? Double.compare(clearDistance, 12.0) : 1)
                : 0;
            if (distanceComparison >= 0) {
                double headingCost = candidate[0];
                double distanceBonus = clearDistance * 0.75;
                double cost = headingCost - distanceBonus;
                int costComparison = cost != bestCost ? (!Double.isNaN(cost) && !Double.isNaN(bestCost) ? Double.compare(cost, bestCost) : 1) : 0;
                if (costComparison < 0) {
                    bestCost = cost;
                    Vec3 travel = direction.scale(clearDistance);
                    Vec3 point = startPosition.add(travel);
                    int heading = (int)candidate[1];
                    double angle = candidate[2];
                    bestHop = new GlowstoneExplorationPlanner.Hop(point, heading, angle, clearDistance);
                }
            }
        }

        return bestHop;

    }

    public static double candidateScore(Object candidate) {
        return ((double[])candidate)[0];
    }

    public static boolean headingExpired(long now, Object expiresAt) {
        int obj = Long.compare((Long)expiresAt, now);
        return obj <= 0;
    }

    public static void resetImpl(Object instance) {
        ((GlowstoneExplorationPlanner)instance).blockedHeadingUntil.clear();
        ((GlowstoneExplorationPlanner)instance).goal = null;
        long l = GlowstoneChunkMemory.INVALID_CHUNK_POS;
        ((GlowstoneExplorationPlanner)instance).targetChunk = l;
        ((GlowstoneExplorationPlanner)instance).lastHeading = -1;
        double d = Double.longBitsToDouble(9221120237041090560L);
        ((GlowstoneExplorationPlanner)instance).lastAngle = d;
    }

    public static Object tickImpl(Object instance, Object level, Object player, Object memory, boolean forceReplan) {
        boolean obj = forceReplan;
        long l = System.currentTimeMillis();
        Collection col = ((GlowstoneExplorationPlanner)instance).blockedHeadingUntil.values();
        Predicate pred = expiredHeadingPredicate(l);
        col.removeIf(pred);
        Object obj2 = ((GlowstoneExplorationPlanner)instance).goal;
        if (obj2 != null) {
            label62:
            if (!obj && !MillisTimer.hasElapsedImpl(((GlowstoneExplorationPlanner)instance).goalTimer, 30000L)) {
                Vec3 obj4 = ((LocalPlayer)player).position();
                Object obj5 = ((GlowstoneExplorationPlanner)instance).goal;
                double d = obj4.distanceToSqr((Vec3)obj5);
                int i2 = d != 9.0 ? (!Double.isNaN(d) && !Double.isNaN(9.0) ? Double.compare(d, 9.0) : 1) : 0;
                if (i2 >= 0) {
                    Vec3 obj6 = ((LocalPlayer)player).position();
                    Object obj7 = ((GlowstoneExplorationPlanner)instance).goal;
                    if (CollisionPathPlanner.clear((LocalPlayer)player, obj6, (Vec3)obj7, true)) {
                        break label62;
                    }
                }

                ((GlowstoneExplorationPlanner)instance).goal = null;
            } else {
                if (((GlowstoneExplorationPlanner)instance).lastHeading >= 0) {
                    Map obj3 = ((GlowstoneExplorationPlanner)instance).blockedHeadingUntil;
                    Integer i = ((GlowstoneExplorationPlanner)instance).lastHeading;
                    Long l2 = l + 45000L;
                    obj3.put(i, l2);
                }

                ((GlowstoneExplorationPlanner)instance).goal = null;
                long l3 = GlowstoneChunkMemory.INVALID_CHUNK_POS;
                ((GlowstoneExplorationPlanner)instance).targetChunk = l3;
            }
        }

        long obj8 = ((GlowstoneExplorationPlanner)instance).targetChunk;
        long l4 = GlowstoneChunkMemory.INVALID_CHUNK_POS;
        if (Long.compare(obj8, l4) != 0) {
            long obj9 = ((GlowstoneExplorationPlanner)instance).targetChunk;
            if (!GlowstoneChunkMemory.candidateImpl(memory, obj9)) {
                long obj10 = GlowstoneChunkMemory.INVALID_CHUNK_POS;
                ((GlowstoneExplorationPlanner)instance).targetChunk = obj10;
                ((GlowstoneExplorationPlanner)instance).goal = null;
            }
        }

        long obj11 = ((GlowstoneExplorationPlanner)instance).targetChunk;
        long l5 = GlowstoneChunkMemory.INVALID_CHUNK_POS;
        if (Long.compare(obj11, l5) == 0) {
            double x = ((LocalPlayer)player).getX();
            double z = ((LocalPlayer)player).getZ();
            double d2 = ((GlowstoneExplorationPlanner)instance).lastAngle;
            DoublePredicate doublePredicate = blockedHeadingPredicate((GlowstoneExplorationPlanner)instance);
            long chooseResult = GlowstoneChunkMemory.chooseImpl(memory, x, z, d2, doublePredicate);
            ((GlowstoneExplorationPlanner)instance).targetChunk = chooseResult;
        }

        if (((GlowstoneExplorationPlanner)instance).goal == null) {
            long obj12 = ((GlowstoneExplorationPlanner)instance).targetChunk;
            long l6 = GlowstoneChunkMemory.INVALID_CHUNK_POS;
            int i3 = Long.compare(obj12, l6);
            double d6;
            if (i3 != 0) {
                double obj13 = ChunkPos.getZ(((GlowstoneExplorationPlanner)instance).targetChunk) * 16 + 8;
                double z2 = ((LocalPlayer)player).getZ();
                double d3 = obj13 - z2;
                double d4 = ChunkPos.getX(((GlowstoneExplorationPlanner)instance).targetChunk) * 16 + 8;
                double x2 = ((LocalPlayer)player).getX();
                double d5 = d4 - x2;
                d6 = Math.atan2(d3, d5);
            } else if (!Double.isNaN(((GlowstoneExplorationPlanner)instance).lastAngle)) {
                d6 = ((GlowstoneExplorationPlanner)instance).lastAngle;
            } else {
                d6 = Math.toRadians(((LocalPlayer)player).getYRot() + 90.0);
            }

            Map obj14 = ((GlowstoneExplorationPlanner)instance).blockedHeadingUntil;
            Object hopResult = hopImpl(level, player, d6, obj14);
            if (hopResult == null) {
                return null;
            }

            Object pointResult = GlowstoneExplorationPlanner.Hop.pointImpl(hopResult);
            ((GlowstoneExplorationPlanner)instance).goal = pointResult;
            int headingResult = GlowstoneExplorationPlanner.Hop.headingImpl(hopResult);
            ((GlowstoneExplorationPlanner)instance).lastHeading = headingResult;
            double angleResult = GlowstoneExplorationPlanner.Hop.angleImpl(hopResult);
            ((GlowstoneExplorationPlanner)instance).lastAngle = angleResult;
            MillisTimer.resetImpl(((GlowstoneExplorationPlanner)instance).goalTimer);
        }

        return ((GlowstoneExplorationPlanner)instance).goal;
    }

    public static Predicate<Long> makeReturn130(long l) {
        return (_p0) -> GlowstoneExplorationPlanner.readValue375(l, (Long)_p0);
    }

    public static DoublePredicate makeReturn131(GlowstoneExplorationPlanner glowstoneExplorationPlanner) {
        return (_p0) -> GlowstoneExplorationPlanner.readValue376(glowstoneExplorationPlanner, _p0);
    }

    public static boolean readValue375(long l, Long l2) {
        return lmb_tick_0(l, l2);
    }

    public static boolean readValue376(GlowstoneExplorationPlanner glowstoneExplorationPlanner, double d) {
        return glowstoneExplorationPlanner.lmb_tick_1(d);
    }

    public static double readValue377(double[] doubles) {
        return lmb_hop_0(doubles);
    }

    static {
        double[] obj = new double[]{0.0, 0.2, 0.0, 0.0, 0.0};
        double d = -0.2;
        obj[2] = d;
        obj[3] = 0.45;
        double d2 = -0.45;
        obj[4] = d2;
        SLOPES = obj;
    }

    public record Hop(Vec3 point, int heading, double angle, double length) {
        @Override
        public final String toString() {
            Object instance = this;
            return (String)(recordString((GlowstoneExplorationPlanner.Hop)instance));
                }

        @Override
        public final int hashCode() {
            Object instance = this;
            return recordHash((GlowstoneExplorationPlanner.Hop)instance);
                }

        @Override
        public final boolean equals(Object other) {
            return equalsImpl(this, other);
        }

        public Vec3 point() {
            return (Vec3)pointImpl(this);
        }

        public int heading() {
            return headingImpl(this);
        }

        public double angle() {
            return angleImpl(this);
        }

        public double length() {
            return lengthImpl(this);
        }

        private static String recordString(GlowstoneExplorationPlanner.Hop record) {
            return RecordSupport.toString(record, GlowstoneExplorationPlanner.Hop.class, "point;heading;angle;length", "1:point\n1:heading\n1:angle\n1:length");
        }

        private static int recordHash(GlowstoneExplorationPlanner.Hop record) {
            return RecordSupport.hashCode(record, GlowstoneExplorationPlanner.Hop.class, "point;heading;angle;length", "1:point\n1:heading\n1:angle\n1:length");
        }

        private static boolean recordEquals(GlowstoneExplorationPlanner.Hop record, Object other) {
            return RecordSupport.equals(
                record, other, GlowstoneExplorationPlanner.Hop.class, "point;heading;angle;length", "1:point\n1:heading\n1:angle\n1:length"
            );
        }

        public static double angleImpl(Object instance) {
            return ((GlowstoneExplorationPlanner.Hop)instance).angle;
        }

        public static boolean equalsImpl(Object instance, Object other) {
            return recordEquals((GlowstoneExplorationPlanner.Hop)instance, other);
        }

        public static int headingImpl(Object instance) {
            return ((GlowstoneExplorationPlanner.Hop)instance).heading;
        }

        public static double lengthImpl(Object instance) {
            return ((GlowstoneExplorationPlanner.Hop)instance).length;
        }

        public static Object pointImpl(Object instance) {
            return ((GlowstoneExplorationPlanner.Hop)instance).point;
        }

    }

}
