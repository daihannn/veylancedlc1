package ru.veylance.client.util;

public class MinimumDistanceGoal implements BlockPathfinder.Goal {
    public final double minimumDistance;
    public final double centerX;
    public final double centerY;
    public final double centerZ;

    public MinimumDistanceGoal(double d, double d2, double d3, double d4) {
        this.minimumDistance = d;
        this.centerX = d2;
        this.centerY = d3;
        this.centerZ = d4;
    }

    @Override
    public boolean isReached(int x, int y, int z) {
        Object instance = this;
        double d = calcScalar124(instance, x, y, z);
        double minimumDistance = ((MinimumDistanceGoal)instance).minimumDistance;
        int i = d != minimumDistance ? (!Double.isNaN(d) && !Double.isNaN(minimumDistance) ? Double.compare(d, minimumDistance) : -1) : 0;
        return i >= 0;
        }

    @Override
    public double estimateCost(int x, int y, int z) {
        Object instance = this;
        double minimumDistance = ((MinimumDistanceGoal)instance).minimumDistance;
        double d = calcScalar124(instance, x, y, z);
        double d2 = minimumDistance - d;
        return Math.max(0.0, d2);
        }

    public static double calcScalar124(Object obj, int i, int i2, int i3) {
        double obj2 = i + 0.5;
        double centerX = ((MinimumDistanceGoal)obj).centerX;
        double d = obj2 - centerX;
        double d2 = i2 + 0.5;
        double centerY = ((MinimumDistanceGoal)obj).centerY;
        double d3 = d2 - centerY;
        double d4 = i3 + 0.5;
        double centerZ = ((MinimumDistanceGoal)obj).centerZ;
        double d5 = d4 - centerZ;
        double d6 = d * d;
        double d7 = d3 * d3;
        double d8 = d6 + d7;
        double d9 = d5 * d5;
        return Math.sqrt(d8 + d9);
    }
}
