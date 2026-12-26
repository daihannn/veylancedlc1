package ru.veylance.mixin;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import net.minecraft.client.gui.screens.worldselection.WorldSelectionList;
import net.minecraft.world.level.storage.LevelSummary;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(WorldSelectionList.class)
public interface WorldSelectionListAccessor {
    @Accessor("pendingLevels")
    CompletableFuture<List<LevelSummary>> veylance$pendingLevels();
}
