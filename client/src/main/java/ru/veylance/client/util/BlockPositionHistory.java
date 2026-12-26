package ru.veylance.client.util;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;

public final class BlockPositionHistory {
    private static final int CAPACITY = 512;
    private static final int MAX_GAP = 4;
    private final List positions;

    public BlockPositionHistory() {
        this.positions = new ArrayList();
    }

    public void clear() {
        clearImpl(this);
    }

    public void record(BlockPos position) {
        recordImpl(this, position);
    }

    public List back() {
        return (List)backImpl(this);
    }

    public BlockPos last() {
        Object instance = this;
        boolean empty = ((BlockPositionHistory)instance).positions.isEmpty();
        BlockPos pos;
        if (empty) {
            pos = null;
        } else {
            Object last = ((BlockPositionHistory)instance).positions.getLast();
            pos = (BlockPos)last;
        }

        return (BlockPos)(pos);
        }

    public int size() {
        Object instance = this;
        return ((BlockPositionHistory)instance).positions.size();
        }

    public static Object backImpl(Object instance) {
        Object obj = instance;
        int i = ((BlockPositionHistory)instance).positions.size() - 1;
        int i2 = Math.max(0, i);
        ArrayList list = new ArrayList(i2);
        int i3 = ((BlockPositionHistory)instance).positions.size();

        for (int i4 = i3 - 2; i4 >= 0; i4--) {
            Object obj2 = ((BlockPositionHistory)obj).positions.get(i4);
            BlockPos pos = (BlockPos)obj2;
            list.add(pos);
        }

        return list;
    }

    public static void clearImpl(Object instance) {
        ((BlockPositionHistory)instance).positions.clear();
    }

    public static void recordImpl(Object instance, Object position) {
        if (!((BlockPositionHistory)instance).positions.isEmpty()) {
            Object last = ((BlockPositionHistory)instance).positions.getLast();
            BlockPos pos = (BlockPos)last;
            if (pos.equals(position)) {
                return;
            }

            int obj = ((BlockPositionHistory)instance).positions.lastIndexOf(position);
            if (obj >= 0) {
                List positions = ((BlockPositionHistory)instance).positions;
                int i = obj + 1;
                int i2 = ((BlockPositionHistory)instance).positions.size();
                positions.subList(i, i2).clear();
                return;
            }

            if (pos.distManhattan((Vec3i)position) > 4) {
                ((BlockPositionHistory)instance).positions.clear();
            }
        }

        List positions2 = ((BlockPositionHistory)instance).positions;
        BlockPos pos2 = ((BlockPos)position).immutable();
        positions2.add(pos2);
        if (((BlockPositionHistory)instance).positions.size() > 512) {
            ((BlockPositionHistory)instance).positions.removeFirst();
        }
    }

}
