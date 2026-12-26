package ru.veylance.mixin;

import net.minecraft.client.gui.screens.FaviconTexture;
import net.minecraft.client.gui.screens.worldselection.WorldSelectionList.WorldListEntry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(WorldListEntry.class)
public interface WorldSelectionListWorldListEntryAccessor {
    @Accessor("icon")
    FaviconTexture veylance$icon();
}
