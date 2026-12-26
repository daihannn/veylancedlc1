package ru.veylance.client.util;

public class NavigationWorldGrid implements NavigationCostField.Grid {
    public final NavigationWorldQueries world;

    public NavigationWorldGrid(NavigationWorldQueries navigationWorldQueries) {
        this.world = navigationWorldQueries;
    }

    @Override
    public boolean loaded(int x, int z) {
        return loadedImpl(this, x, z);
    }

    @Override
    public boolean free(int x, int y, int z) {
        return freeImpl(this, x, y, z);
    }

    @Override
    public boolean standable(int x, int y, int z) {
        return standableImpl(this, x, y, z);
    }

    public static boolean freeImpl(Object instance, int x, int y, int z) {
        return NavigationWorldQueries.freeImpl(((NavigationWorldGrid)instance).world, x, y, z);
    }

    public static boolean loadedImpl(Object instance, int x, int z) {
        return NavigationWorldQueries.loadedImpl(((NavigationWorldGrid)instance).world, x, z);
    }

    public static boolean standableImpl(Object instance, int x, int y, int z) {
        return NavigationWorldQueries.standableImpl(((NavigationWorldGrid)instance).world, x, y, z);
    }
}
