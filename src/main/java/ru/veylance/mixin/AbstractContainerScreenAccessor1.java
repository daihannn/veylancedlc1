package ru.veylance.mixin;

import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(AbstractContainerScreen.class)
public interface AbstractContainerScreenAccessor1 {
    @Accessor("leftPos")
    int veylance$leftPos();

    @Accessor("topPos")
    int veylance$topPos();

    @Accessor("imageWidth")
    int veylance$imageWidth();

    @Accessor("imageHeight")
    int veylance$imageHeight();

    @Invoker("getHoveredSlot")
    Slot veylance$getHoveredSlot(double d, double d2);

    @Invoker("slotClicked")
    void veylance$slotClicked(Slot slot, int i, int i2, ContainerInput containerInput);
}
