package ru.veylance.client.util;

public class BlockPositionGoal implements BlockPathfinder.Goal {
    public final int x;
    public final int y;
    public final int z;

    public BlockPositionGoal(int i, int i2, int i3) {
        this.x = i;
        this.y = i2;
        this.z = i3;
    }

    @Override
    public boolean isReached(int i, int i2, int i3) {
        Object instance = this;
        int x = ((BlockPositionGoal)instance).x;
        if (i != x) {
            return false;
        }

        int y = ((BlockPositionGoal)instance).y;
        if (i2 != y) {
            return false;
        }

        int z = ((BlockPositionGoal)instance).z;
        return i3 == z;
        }

    @Override
    public double estimateCost(int i, int i2, int i3) {
        Object instance = this;
        int i4 = Math.abs(((BlockPositionGoal)instance).x - i);
        int i5 = Math.abs(((BlockPositionGoal)instance).y - i2);
        int i6 = i4 + i5;
        int i7 = Math.abs(((BlockPositionGoal)instance).z - i3);
        return i6 + i7;
        }

}
