package dev.veylance.mixin;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;
@Mixin(Minecraft.class)
public interface DoubleJoinerActionAccessor {
    @Invoker("startAttack") boolean veylance$startAttack();
    @Invoker("continueAttack") void veylance$continueAttack(boolean down);
    @Invoker("startUseItem") void veylance$startUseItem();
    @Invoker("pick") void veylance$pick(float partialTick);
}
