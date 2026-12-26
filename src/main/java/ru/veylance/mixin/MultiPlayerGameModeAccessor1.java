package ru.veylance.mixin;

import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(MultiPlayerGameMode.class)
public interface MultiPlayerGameModeAccessor1 {
    @Invoker("ensureHasSentCarriedItem")
    void veylance$syncSelectedSlot();
}
