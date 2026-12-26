package ru.veylance.client.util;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.util.Mth;

public final class SurfaceHeightResolver {
    private static final int SEARCH_ABOVE = 4;
    private static final int SEARCH_BELOW = 32;

    private SurfaceHeightResolver() {
    }

    public static double at(ClientLevel level, double d, double d2, double d3) {
        MutableBlockPos mutableBlockPos = new MutableBlockPos();
        int i = Mth.floor(d);
        int i2 = Mth.floor(d2);
        int i3 = Mth.floor(d3) + 4;
        boolean empty = level.getBlockState(mutableBlockPos.set(i, i3 + 1, i2)).getCollisionShape(level, mutableBlockPos).isEmpty();

        for (int i4 = i3; i4 >= i3 - 4 - 32; i4--) {
            boolean empty2 = level.getBlockState(mutableBlockPos.set(i, i4, i2)).getCollisionShape(level, mutableBlockPos).isEmpty();
            if (!empty2 && empty) {
                return i4 + 1;
            }

            empty = empty2;
        }

        return d3;
    }
}
