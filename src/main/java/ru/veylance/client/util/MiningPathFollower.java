package ru.veylance.client.util;

import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;

public final class MiningPathFollower {
    public static final double BASE_SPEED = 0.6;
    private static final double HORIZONTAL_ARRIVAL_TOLERANCE = 0.15;
    private static final double VERTICAL_ARRIVAL_TOLERANCE = 0.2;
    private static final long DIG_TIMEOUT_MILLIS = 12000L;
    private static final long MOVE_TIMEOUT_MILLIS = 6000L;
    private static final int LOOKAHEAD_CELLS = 10;
    private final MillisTimer progressTimer;
    private Object pathCells;
    private int pathIndex;
    private Object digTarget;
    private MiningPathFollower.State state;
    private String failureMessage;

    public MiningPathFollower() {
        this.progressTimer = new MillisTimer();
        this.state = MiningPathFollower.State.idle;
        this.failureMessage = "";
    }

    public static BlockPos feet(LocalPlayer player) {
        return (BlockPos)feetImpl(player);
    }

    public static Vec3 center(BlockPos position) {
        return (Vec3)centerImpl(position);
    }

    public static boolean at(Vec3 position, BlockPos cell) {
        return atCellImpl(position, cell);
    }

    public void follow(LocalPlayer player, List cells) {
        followImpl(this, player, cells);
    }

    public void stop(Minecraft minecraft, BlockMiningController miner) {
        stopImpl(this, minecraft, miner);
    }

    public boolean active() {
        return activeImpl(this);
    }

    public MiningPathFollower.State state() {
        return (MiningPathFollower.State)stateImpl(this);
    }

    public String failure() {
        return (String)failureImpl(this);
    }

    public List cells() {
        return (List)cellsImpl(this);
    }

    public BlockPos end() {
        return (BlockPos)endImpl(this);
    }

    public void resync(LocalPlayer player) {
        resyncImpl(this, player);
    }

    public MiningPathFollower.Step tick(Minecraft minecraft, ClientMiningGrid grid, BlockMiningController miner, double maxSpeed) {
        return (MiningPathFollower.Step)tickImpl(this, minecraft, grid, miner, maxSpeed);
    }

    public static boolean activeImpl(Object instance) {
        if (((MiningPathFollower)instance).pathCells == null) {
            return false;
        }

        MiningPathFollower.State state = ((MiningPathFollower)instance).state;
        MiningPathFollower.State moving = MiningPathFollower.State.moving;
        if (state == moving) {
            return true;
        }

        MiningPathFollower.State state2 = ((MiningPathFollower)instance).state;
        MiningPathFollower.State digging = MiningPathFollower.State.digging;
        return state2 == digging;
    }

    public static boolean atCellImpl(Object position, Object cell) {
        double x = ((Vec3)position).x;
        double d = ((BlockPos)cell).getX() + 0.5;
        double d2 = x - d;
        double z = ((Vec3)position).z;
        double d3 = ((BlockPos)cell).getZ() + 0.5;
        double d4 = z - d3;
        double d5 = Math.hypot(d2, d4);
        int i = d5 != 0.15 ? (!Double.isNaN(d5) && !Double.isNaN(0.15) ? Double.compare(d5, 0.15) : 1) : 0;
        if (i >= 0) {
            return false;
        }

        double y = ((Vec3)position).y;
        double y2 = ((BlockPos)cell).getY();
        double d6 = Math.abs(y - y2);
        int i2 = d6 != 0.2 ? (!Double.isNaN(d6) && !Double.isNaN(0.2) ? Double.compare(d6, 0.2) : 1) : 0;
        return i2 < 0;
    }

    public static Object cellsImpl(Object instance) {
        Object pathCells = ((MiningPathFollower)instance).pathCells;
        Object obj;
        if (pathCells == null) {
            obj = List.of();
        } else {
            obj = ((MiningPathFollower)instance).pathCells;
        }

        return obj;
    }

    public static Object centerImpl(Object position) {
        double obj = ((BlockPos)position).getX() + 0.5;
        double y = ((BlockPos)position).getY();
        double d = ((BlockPos)position).getZ() + 0.5;
        return new Vec3(obj, y, d);
    }

    public static Object endImpl(Object instance) {
        if (((MiningPathFollower)instance).pathCells != null && !((List)((MiningPathFollower)instance).pathCells).isEmpty()) {
            Object last = ((List)((MiningPathFollower)instance).pathCells).getLast();
            return (BlockPos)last;
        } else {
            return null;
        }
    }

    public static Object failureImpl(Object instance) {
        return ((MiningPathFollower)instance).failureMessage;
    }

    public static Object feetImpl(Object player) {
        Vec3 obj = ((LocalPlayer)player).position();
        double x = obj.x;
        double d = obj.y + 0.5;
        double z = obj.z;
        return BlockPos.containing(x, d, z);
    }

    public static void followImpl(Object instance, Object player, Object obj) {
        int obj2 = ((List)obj).size() + 1;
        ArrayList pathCells = new ArrayList(obj2);
        ((MiningPathFollower)instance).pathCells = pathCells;
        Object pathCells2 = ((MiningPathFollower)instance).pathCells;
        Object feetResult = feetImpl(player);
        ((List)pathCells2).add(feetResult);
        ((List)((MiningPathFollower)instance).pathCells).addAll((Collection)obj);
        ((MiningPathFollower)instance).pathIndex = 0;
        ((MiningPathFollower)instance).digTarget = null;
        MiningPathFollower.State moving = MiningPathFollower.State.moving;
        ((MiningPathFollower)instance).state = moving;
        ((MiningPathFollower)instance).failureMessage = "";
        MillisTimer.resetImpl(((MiningPathFollower)instance).progressTimer);
    }

    public static void resyncImpl(Object instance, Object player) {
        Object obj = instance;
        if (((MiningPathFollower)instance).pathCells != null) {
            Vec3 obj2 = ((LocalPlayer)player).position();
            double positiveInfinity = Double.POSITIVE_INFINITY;
            int pathIndex = 0;

            while (true) {
                int obj3 = ((List)((MiningPathFollower)obj).pathCells).size();
                if (pathIndex >= obj3) {
                    MillisTimer.resetImpl(((MiningPathFollower)obj).progressTimer);
                    return;
                }

                Object obj4 = ((List)((MiningPathFollower)obj).pathCells).get(pathIndex);
                double d = ((Vec3)centerImpl((BlockPos)obj4)).distanceToSqr(obj2);
                int i = d != positiveInfinity
                    ? (!Double.isNaN(d) && !Double.isNaN(positiveInfinity) ? Double.compare(d, positiveInfinity) : 1)
                    : 0;
                if (i < 0) {
                    positiveInfinity = d;
                    ((MiningPathFollower)obj).pathIndex = pathIndex;
                }

                pathIndex++;
            }
        }
    }

    public static Object stateImpl(Object instance) {
        return ((MiningPathFollower)instance).state;
    }

    public static void stopImpl(Object instance, Object minecraft, Object miner) {
        if (((MiningPathFollower)instance).digTarget != null) {
            Object digTarget = ((MiningPathFollower)instance).digTarget;
            Object breakingResult = BlockMiningController.breakingImpl(miner);
            if (((BlockPos)digTarget).equals(breakingResult)) {
                BlockMiningController.abortImpl(miner, minecraft);
            }
        }

        ((MiningPathFollower)instance).pathCells = null;
        ((MiningPathFollower)instance).digTarget = null;
        MiningPathFollower.State idle = MiningPathFollower.State.idle;
        ((MiningPathFollower)instance).state = idle;
    }

    public static Object tickImpl(Object instance, Object minecraft, Object grid, Object miner, double maxSpeed) {
        Object obj = instance;
        Object obj2 = minecraft;
        Object obj3 = grid;
        if (!activeImpl(instance)) {
            return null;
        }

        LocalPlayer player = ((Minecraft)minecraft).player;
        Vec3 vec = player.position();
        int i = ((List)((MiningPathFollower)instance).pathCells).size() - 1;
        int i2 = ((MiningPathFollower)instance).pathIndex + 10;
        int i3 = Math.min(i, i2);

        while (true) {
            int pathIndex = ((MiningPathFollower)obj).pathIndex;
            if (i3 < pathIndex) {
                break;
            }

            Object obj4 = ((List)((MiningPathFollower)obj).pathCells).get(i3);
            BlockPos pos = (BlockPos)obj4;
            if (atCellImpl(vec, pos)) {
                int pathIndex2 = i3 + 1;
                ((MiningPathFollower)obj).pathIndex = pathIndex2;
                MillisTimer.resetImpl(((MiningPathFollower)obj).progressTimer);
                break;
            }

            i3--;
        }

        int pathIndex3 = ((MiningPathFollower)obj).pathIndex;
        int i4 = ((List)((MiningPathFollower)obj).pathCells).size();
        if (pathIndex3 >= i4) {
            if (((MiningPathFollower)obj).digTarget != null) {
                Object digTarget = ((MiningPathFollower)obj).digTarget;
                Object breakingResult = BlockMiningController.breakingImpl(miner);
                if (((BlockPos)digTarget).equals(breakingResult)) {
                    BlockMiningController.abortImpl(miner, minecraft);
                }
            }

            MiningPathFollower.State arrived = MiningPathFollower.State.arrived;
            ((MiningPathFollower)obj).state = arrived;
            return null;
        } else if (((MiningPathFollower)obj).pathIndex == 0) {
            MiningPathFollower.State moving = MiningPathFollower.State.moving;
            ((MiningPathFollower)obj).state = moving;
            if (MillisTimer.hasElapsedImpl(((MiningPathFollower)obj).progressTimer, 6000L)) {
                return failImpl(obj, minecraft, miner, "Не могу встать в начало пути");
            }

            Object obj5 = ((List)((MiningPathFollower)obj).pathCells).get(0);
            Object centerResult = centerImpl((BlockPos)obj5);
            return new MiningPathFollower.Step((Vec3)centerResult, 0.6, false, (Vec3)null, "Встаю в туннель");
        } else {
            Object pathCells = ((MiningPathFollower)obj).pathCells;
            int i5 = ((MiningPathFollower)obj).pathIndex - 1;
            Object obj6 = ((List)pathCells).get(i5);
            BlockPos pos2 = (BlockPos)obj6;
            Object pathCells2 = ((MiningPathFollower)obj).pathCells;
            int pathIndex4 = ((MiningPathFollower)obj).pathIndex;
            Object obj7 = ((List)pathCells2).get(pathIndex4);
            BlockPos pos3 = (BlockPos)obj7;
            ArrayList list = new ArrayList(2);
            BlockPos[] pos4 = new BlockPos[2];
            BlockPos pos5 = pos3.above();
            pos4[0] = pos5;
            pos4[1] = pos3;
            int length = Array.getLength(pos4);
            int i6 = 0;

            int i7;
            while (true) {
                if (i6 >= length) {
                    if (list.isEmpty()) {
                        return movementStepImpl(obj, minecraft, obj3, miner, vec, maxSpeed);
                    }

                    MiningPathFollower.State digging = MiningPathFollower.State.digging;
                    ((MiningPathFollower)obj).state = digging;
                    boolean flag = atCellImpl(vec, pos2);
                    BlockPos pos6 = null;
                    Vec3 vec2 = null;

                    for (Object obj10 : list) {
                        BlockPos obj11 = (BlockPos)obj10;
                        vec2 = BlockMiningController.aim_point(((Minecraft)obj2).level, player, obj11);
                        if (vec2 != null) {
                            pos6 = obj11;
                            break;
                        }
                    }

                    label174: {
                        if (pos6 == null) {
                            ClientLevel level = ((Minecraft)obj2).level;
                            Object first = list.getFirst();
                            BlockPos pos7 = (BlockPos)first;
                            BlockPos pos8 = BlockMiningController.first_in_way(level, player, pos7);
                            if (ClientMiningGrid.kindAtImpl(obj3, pos8) != 1) {
                                break label174;
                            }

                            int x = pos8.getX();
                            int y = pos8.getY();
                            int z = pos8.getZ();
                            if (BlockPathfinder.opens_lava((BlockPathfinder.Grid)obj3, x, y, z)) {
                                break label174;
                            }

                            pos6 = pos8;
                            vec2 = Vec3.atCenterOf(pos8);
                        }

                        Object digTarget2 = ((MiningPathFollower)obj).digTarget;
                        if (!pos6.equals(digTarget2)) {
                            BlockPos digTarget3 = pos6.immutable();
                            ((MiningPathFollower)obj).digTarget = digTarget3;
                            MillisTimer.resetImpl(((MiningPathFollower)obj).progressTimer);
                        }

                        if (MillisTimer.hasElapsedImpl(((MiningPathFollower)obj).progressTimer, 12000L)) {
                            ClientMiningGrid.avoidImpl(obj3, pos6);
                            return failImpl(obj, obj2, miner, "Блок не ломается");
                        }

                        if (flag) {
                            Object tickResult = BlockMiningController.tickImpl(miner, obj2, pos6);
                            BlockMiningController.Result no_tool = BlockMiningController.Result.no_tool;
                            if (tickResult == no_tool) {
                                return failImpl(obj, obj2, miner, "Нечем ломать");
                            }
                        }

                        boolean obj15;
                        label118: {
                            BlockPos obj13 = pos2.below();
                            if (ClientMiningGrid.kindAtImpl(obj3, obj13) != 0) {
                                BlockPos obj14 = pos2.below();
                                if (ClientMiningGrid.kindAtImpl(obj3, obj14) != 2) {
                                    obj15 = true;
                                    break label118;
                                }
                            }

                            obj15 = false;
                        }

                        Object centerResult2 = centerImpl(pos2);
                        boolean flag2 = flag && obj15;
                        return new MiningPathFollower.Step((Vec3)centerResult2, 0.6, flag2, vec2, "Копаю");
                    }

                    Object obj12;
                    if (flag) {
                        obj12 = failImpl(obj, obj2, miner, "Не вижу, что копать");
                    } else {
                        Object centerResult3 = centerImpl(pos2);
                        obj12 = new MiningPathFollower.Step((Vec3)centerResult3, 0.6, false, (Vec3)null, "Встаю в туннель");
                    }

                    return obj12;
                }

                Object obj8 = pos4[i6];
                i7 = ClientMiningGrid.kindAtImpl(obj3, obj8);
                if (i7 != 0) {
                    if (i7 != 1) {
                        break;
                    }

                    int x2 = ((BlockPos)obj8).getX();
                    int y2 = ((BlockPos)obj8).getY();
                    int z2 = ((BlockPos)obj8).getZ();
                    if (BlockPathfinder.opens_lava((BlockPathfinder.Grid)obj3, x2, y2, z2)) {
                        break;
                    }

                    list.add(obj8);
                }

                i6++;
            }

            String obj9;
            if (i7 == 2) {
                obj9 = "В туннель натекла лава";
            } else {
                obj9 = "Путь перекрыт";
            }

            return failImpl(obj, minecraft, miner, obj9);
        }

    }

    public static Object movementStepImpl(Object instance, Object minecraft, Object grid, Object miner, Object position, double maxSpeed) {
        Object obj = instance;
        Object obj2 = grid;
        Object obj3 = position;
        LocalPlayer player = ((Minecraft)minecraft).player;
        if (((MiningPathFollower)instance).digTarget != null) {
            Object digTarget = ((MiningPathFollower)instance).digTarget;
            Object breakingResult = BlockMiningController.breakingImpl(miner);
            if (((BlockPos)digTarget).equals(breakingResult)) {
                BlockMiningController.abortImpl(miner, minecraft);
            }

            ((MiningPathFollower)instance).digTarget = null;
            MillisTimer.resetImpl(((MiningPathFollower)instance).progressTimer);
        }

        MiningPathFollower.State moving = MiningPathFollower.State.moving;
        ((MiningPathFollower)instance).state = moving;
        if (MillisTimer.hasElapsedImpl(((MiningPathFollower)instance).progressTimer, 6000L)) {
            return failImpl(instance, minecraft, miner, "Застрял в туннеле");
        }

        int pathIndex = ((MiningPathFollower)instance).pathIndex;
        int i = ((MiningPathFollower)instance).pathIndex + 1;

        while (true) {
            int obj4 = ((List)((MiningPathFollower)obj).pathCells).size();
            int i2 = ((MiningPathFollower)obj).pathIndex + 10;
            int i3 = Math.min(obj4, i2);
            if (i >= i3) {
                break;
            }

            Object obj5 = ((List)((MiningPathFollower)obj).pathCells).get(i);
            BlockPos pos = (BlockPos)obj5;
            if (!ClientMiningGrid.openImpl(obj2, pos)) {
                break;
            }

            Object obj6 = ((List)((MiningPathFollower)obj).pathCells).get(i);
            Object centerResult = centerImpl((BlockPos)obj6);
            if (!CollisionPathPlanner.clear(player, (Vec3)obj3, (Vec3)centerResult, true)) {
                break;
            }

            pathIndex = i++;
        }

        int obj7 = ((MiningPathFollower)obj).pathIndex + 1;
        double d4;
        if (pathIndex > obj7) {
            int pathIndex2 = ((MiningPathFollower)obj).pathIndex;
            double d = pathIndex - pathIndex2;
            double d2 = 0.4 * d;
            double d3 = Math.min(maxSpeed, d2);
            d4 = Math.max(0.6, d3);
        } else {
            d4 = 0.6;
        }

        Object obj8 = ((List)((MiningPathFollower)obj).pathCells).get(pathIndex);
        Object centerResult2 = centerImpl((BlockPos)obj8);
        return new MiningPathFollower.Step((Vec3)centerResult2, d4, false, (Vec3)null, "Иду по туннелю");
    }

    public static Object failImpl(Object instance, Object minecraft, Object miner, Object message) {
        if (((MiningPathFollower)instance).digTarget != null) {
            Object digTarget = ((MiningPathFollower)instance).digTarget;
            Object breakingResult = BlockMiningController.breakingImpl(miner);
            if (((BlockPos)digTarget).equals(breakingResult)) {
                BlockMiningController.abortImpl(miner, minecraft);
            }
        }

        ((MiningPathFollower)instance).failureMessage = (String)message;
        MiningPathFollower.State failed = MiningPathFollower.State.failed;
        ((MiningPathFollower)instance).state = failed;
        ((MiningPathFollower)instance).digTarget = null;
        return null;
    }

    public enum State {
        idle,
        moving,
        digging,
        arrived,
        failed;

        public static Object resolveObject133(Object obj) {
            Enum obj2 = Enum.valueOf(MiningPathFollower.State.class, (String)obj);
            return (MiningPathFollower.State)obj2;
        }

        public static Object resolveObject289() {
            return (MiningPathFollower.State[])values().clone();
        }

        public static Object resolveObject357() {
            MiningPathFollower.State[] obj = new MiningPathFollower.State[5];
            MiningPathFollower.State idle2 = idle;
            obj[0] = idle2;
            MiningPathFollower.State moving2 = moving;
            obj[1] = moving2;
            MiningPathFollower.State digging2 = digging;
            obj[2] = digging2;
            MiningPathFollower.State arrived2 = arrived;
            obj[3] = arrived2;
            MiningPathFollower.State failed2 = failed;
            obj[4] = failed2;
            return obj;
        }
    }

    public record Step(Vec3 destination, double speed, boolean standing, Vec3 look, String status) {
        public static MiningPathFollower.Step hold(LocalPlayer player_arg, String var1_arg) {
            Object player = player_arg;
            Object obj = var1_arg;
            Vec3 vec = ((LocalPlayer)player).position();
            return (MiningPathFollower.Step)(new MiningPathFollower.Step(vec, 0.6, false, (Vec3)null, (String)obj));
                }

        @Override
        public final String toString() {
            Object instance = this;
            return (String)(buildText69((MiningPathFollower.Step)instance));
                }

        @Override
        public final int hashCode() {
            Object instance = this;
            return calcNum226((MiningPathFollower.Step)instance);
                }

        @Override
        public final boolean equals(Object other) {
            return equalsImpl(this, other);
        }

        public Vec3 destination() {
            return (Vec3)destinationImpl(this);
        }

        public double speed() {
            return speedImpl(this);
        }

        public boolean standing() {
            return standingImpl(this);
        }

        public Vec3 look() {
            return (Vec3)lookImpl(this);
        }

        public String status() {
            return (String)statusImpl(this);
        }

        private static String buildText69(MiningPathFollower.Step step) {
            return RecordSupport.toString(
                step, MiningPathFollower.Step.class, "destination;speed;standing;look;status", "1:destination\n1:speed\n1:standing\n1:look\n1:status"
            );
        }

        private static int calcNum226(MiningPathFollower.Step step) {
            return RecordSupport.hashCode(
                step, MiningPathFollower.Step.class, "destination;speed;standing;look;status", "1:destination\n1:speed\n1:standing\n1:look\n1:status"
            );
        }

        private static boolean evalCheck480(MiningPathFollower.Step step, Object obj) {
            return RecordSupport.equals(
                step, obj, MiningPathFollower.Step.class, "destination;speed;standing;look;status", "1:destination\n1:speed\n1:standing\n1:look\n1:status"
            );
        }

        public static Object destinationImpl(Object instance) {
            return ((MiningPathFollower.Step)instance).destination;
        }

        public static boolean equalsImpl(Object instance, Object other) {
            return evalCheck480((MiningPathFollower.Step)instance, other);
        }

        public static Object lookImpl(Object instance) {
            return ((MiningPathFollower.Step)instance).look;
        }

        public static double speedImpl(Object instance) {
            return ((MiningPathFollower.Step)instance).speed;
        }

        public static boolean standingImpl(Object instance) {
            return ((MiningPathFollower.Step)instance).standing;
        }

        public static Object statusImpl(Object instance) {
            return ((MiningPathFollower.Step)instance).status;
        }

    }
}
