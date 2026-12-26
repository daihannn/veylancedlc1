package ru.veylance.client.util;
import ru.veylance.client.module.misc.ChestTrackerModule;

import java.util.Objects;
import net.minecraft.world.item.ItemStack;

public final class ChestItemAccumulator {
    public final ChestTrackerModule.ItemKey key;
    public ItemStack representative;
    public int totalCount;
    public int chestCount;
    public Object nearestChest;
    public double nearestDistanceSqr;

    public ChestItemAccumulator(ChestTrackerModule chestTrackerModule, ChestTrackerModule.ItemKey itemKey, ItemStack stack) {
        Objects.requireNonNull(chestTrackerModule);
        super();
        this.nearestDistanceSqr = Double.MAX_VALUE;
        this.key = itemKey;
        this.representative = stack;
    }
}
