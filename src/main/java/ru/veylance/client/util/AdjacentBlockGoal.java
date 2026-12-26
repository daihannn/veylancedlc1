package ru.veylance.client.util;

public class AdjacentBlockGoal implements BlockPathfinder.Goal {
    public final int y;
    public final int x;
    public final int z;

    public AdjacentBlockGoal(int i, int i2, int i3) {
        this.y = i;
        this.x = i2;
        this.z = i3;
    }

    @Override
    public boolean isReached(int i, int i2, int i3) {
        Object instance = this;
        int y = ((AdjacentBlockGoal)instance).y;
        if (i2 != y) {
            return false;
        }

        int obj = Math.abs(((AdjacentBlockGoal)instance).x - i);
        int i4 = Math.abs(((AdjacentBlockGoal)instance).z - i3);
        return obj + i4 == 1;
        }

    @Override
    public double estimateCost(int i, int i2, int i3) {
        Object instance = this;
        int i4 = Math.abs(((AdjacentBlockGoal)instance).x - i);
        int i5 = Math.abs(((AdjacentBlockGoal)instance).z - i3);
        int i6 = i4 + i5 - 1;
        int i7 = Math.max(0, i6);
        int i8 = Math.abs(((AdjacentBlockGoal)instance).y - i2);
        return i7 + i8;
        }

}
