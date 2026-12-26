package dev.veylance.mixin;
import net.minecraft.client.player.KeyboardInput;
import net.minecraft.client.player.ClientInput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(KeyboardInput.class) public class DoubleJoinerMovementMixin {
 @Inject(method="tick",at=@At("TAIL")) private void doublejoin$input(CallbackInfo ci){dev.veylance.misc.DoubleJoiner.DoubleJoiner.applyInput((ClientInput)(Object)this);}
}
