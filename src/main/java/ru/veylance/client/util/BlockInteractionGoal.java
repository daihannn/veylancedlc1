package ru.veylance.client.util;

public class BlockInteractionGoal implements BlockPathfinder.Goal {
    public final int x;
    public final int z;
    public final int y;

    public BlockInteractionGoal(int i, int i2, int i3) {
        this.x = i;
        this.z = i2;
        this.y = i3;
    }

    @Override
    public boolean isReached(int i, int i2, int i3) {
        Object instance = this;
        int i4 = Math.abs(((BlockInteractionGoal)instance).x - i);
        int i5 = Math.abs(((BlockInteractionGoal)instance).z - i3);
        int i6 = ((BlockInteractionGoal)instance).y - i2;
        if (i4 + i5 != 1) {
            if (i4 != 0 || i5 != 0) {
                return false;
            } else {
                return i6 == -1 ? true : i6 == 2;
            }
        } else {
            return i6 == 0 || i6 == 1;
        }
        }

    @Override
    public double estimateCost(int i, int i2, int i3) {
        Object instance = this;
        int y = ((BlockInteractionGoal)instance).y;
        int i4;
        if (y < i2) {
            int y2 = ((BlockInteractionGoal)instance).y;
            i4 = i2 - y2;
        } else {
            int y3 = ((BlockInteractionGoal)instance).y;
            int i5 = i2 + 1;
            if (y3 > i5) {
                i4 = ((BlockInteractionGoal)instance).y - i2 - 1;
            } else {
                i4 = 0;
            }
        }

        int obj = Math.abs(((BlockInteractionGoal)instance).x - i);
        int i6 = Math.abs(((BlockInteractionGoal)instance).z - i3);
        int i7 = obj + i6 + i4 - 1;
        return Math.max(0, i7);
        }

}
