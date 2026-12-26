package ru.veylance.mixin;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.Vec2;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(LocalPlayer.class)
public interface LocalPlayerAccessor1 {
    @Accessor("wasSprinting")
    boolean veylance$lastSentSprinting();

    @Accessor("yRotLast")
    float veylance$lastSentYaw();

    @Accessor("xRotLast")
    float veylance$lastSentPitch();

    @Accessor("yRotLast")
    void veylance$setLastSentYaw(float f);

    @Accessor("xRotLast")
    void veylance$setLastSentPitch(float f);

    @Accessor("xLast")
    void veylance$setLastSentX(double d);

    @Accessor("yLast")
    void veylance$setLastSentY(double d);

    @Accessor("zLast")
    void veylance$setLastSentZ(double d);

    @Accessor("positionReminder")
    void veylance$setPositionReminder(int i);

    @Invoker("modifyInput")
    Vec2 veylance$modifyInput(Vec2 vec2);
}
