package ru.veylance.client.util;

public class LayerAreaGoal implements BlockPathfinder.Goal {
    public final int layerY;
    public final int centerX;
    public final int radius;
    public final int centerZ;

    public LayerAreaGoal(int i, int i2, int i3, int i4) {
        this.layerY = i;
        this.centerX = i2;
        this.radius = i3;
        this.centerZ = i4;
    }

    @Override
    public boolean isReached(int x, int y, int z) {
        Object instance = this;
        int layerY = ((LayerAreaGoal)instance).layerY;
        if (Math.abs(y - layerY) > 1) {
            return false;
        }

        int centerX = ((LayerAreaGoal)instance).centerX;
        int i = Math.abs(x - centerX);
        int radius = ((LayerAreaGoal)instance).radius;
        if (i > radius) {
            return false;
        }

        int centerZ = ((LayerAreaGoal)instance).centerZ;
        int i2 = Math.abs(z - centerZ);
        int radius2 = ((LayerAreaGoal)instance).radius;
        return i2 <= radius2;
        }

    @Override
    public double estimateCost(int x, int y, int z) {
        Object instance = this;
        int centerX = ((LayerAreaGoal)instance).centerX;
        int i = Math.abs(x - centerX);
        int radius = ((LayerAreaGoal)instance).radius;
        int i2 = i - radius;
        int i3 = Math.max(0, i2);
        int centerZ = ((LayerAreaGoal)instance).centerZ;
        int i4 = Math.abs(z - centerZ);
        int radius2 = ((LayerAreaGoal)instance).radius;
        int i5 = i4 - radius2;
        int i6 = Math.max(0, i5);
        int i7 = i3 + i6;
        int layerY = ((LayerAreaGoal)instance).layerY;
        int i8 = Math.abs(y - layerY) - 1;
        int i9 = Math.max(0, i8);
        return i7 + i9;
        }

}
