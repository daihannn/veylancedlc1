package ru.veylance.mixin;

import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(LocalPlayer.class)
public interface LocalPlayerAccessor2 {
    @Invoker("sendIsSprintingIfNeeded")
    void veylance$sendSprintingIfNeeded();

    @Accessor("lastOnGround")
    void veylance$setLastOnGround(boolean flag);

    @Accessor("lastHorizontalCollision")
    void veylance$setLastHorizontalCollision(boolean flag);
}
