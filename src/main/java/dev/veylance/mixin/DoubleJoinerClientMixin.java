package dev.veylance.mixin;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(Minecraft.class) public class DoubleJoinerClientMixin {
 @Inject(method="tick",at=@At("TAIL")) private void doublejoin$tick(CallbackInfo ci){dev.veylance.misc.DoubleJoiner.DoubleJoiner.tick((Minecraft)(Object)this);}
 @Inject(method="handleKeybinds",at=@At("HEAD"),cancellable=true)
 private void doublejoin$lockKeybinds(CallbackInfo ci){
  if(dev.veylance.misc.DoubleJoiner.DoubleJoiner.controlActive() && ((Minecraft)(Object)this).gui.screen()==null) ci.cancel();
 }
 @Inject(method="stop",at=@At("HEAD"),cancellable=true)
 private void doublejoin$handoffBeforeStop(CallbackInfo ci){
  if(dev.veylance.misc.DoubleJoiner.RemoteBridge.hasConnectedGuest()&&!dev.veylance.misc.DoubleJoiner.RemoteBridge.allowExit()){
   if(dev.veylance.misc.DoubleJoiner.RemoteBridge.requestExitHandoff()) ci.cancel();
  }
 }
}
