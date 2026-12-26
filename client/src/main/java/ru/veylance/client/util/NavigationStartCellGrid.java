package ru.veylance.client.util;

public class NavigationStartCellGrid implements BlockPathfinder.Grid {
    public final int startX;
    public final int startY;
    public final int startZ;
    public final BlockPathfinder.Grid delegate;

    public NavigationStartCellGrid(int i, int i2, int i3, BlockPathfinder.Grid grid) {
        this.startX = i;
        this.startY = i2;
        this.startZ = i3;
        this.delegate = grid;
    }

    @Override
    public int kind(int x, int y, int z) {
        return kindImpl(this, x, y, z);
    }

    @Override
    public int digCost(int x, int y, int z) {
        Object instance = this;
        return ((NavigationStartCellGrid)instance).delegate.digCost(x, y, z);
        }

    public static int kindImpl(Object instance, int x, int y, int z) {
        int startX = ((NavigationStartCellGrid)instance).startX;
        if (x == startX) {
            int startY = ((NavigationStartCellGrid)instance).startY;
            if (y == startY) {
                int startZ = ((NavigationStartCellGrid)instance).startZ;
                if (z == startZ) {
                    return 3;
                }
            }
        }

        return ((NavigationStartCellGrid)instance).delegate.kind(x, y, z);
    }

}
