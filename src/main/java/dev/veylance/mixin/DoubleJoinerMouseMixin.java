package dev.veylance.mixin;
import net.minecraft.client.*;
import net.minecraft.client.input.MouseButtonInfo;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(MouseHandler.class) public class DoubleJoinerMouseMixin {
 @Shadow private double accumulatedDX;
 @Shadow private double accumulatedDY;
 @Inject(method="onMove",at=@At("HEAD")) private void doublejoin$move(long window,double x,double y,double dx,double dy,CallbackInfo ci){
  var c=Minecraft.getInstance();if(window==c.getWindow().handle()&&(x!=c.mouseHandler.xpos()||y!=c.mouseHandler.ypos()))dev.veylance.misc.DoubleJoiner.RemoteBridge.ownerMouseInput();
 }
 @Inject(method="turnPlayer",at=@At("HEAD"),cancellable=true)
 private void doublejoin$lockLook(double delta,CallbackInfo ci){
  if(dev.veylance.misc.DoubleJoiner.DoubleJoiner.controlActive()){
   accumulatedDX=0; accumulatedDY=0; ci.cancel();
  }
 }
 @Inject(method="onScroll",at=@At("HEAD"),cancellable=true)
 private void doublejoin$lockScroll(long window,double x,double y,CallbackInfo ci){
  if(window==Minecraft.getInstance().getWindow().handle() && Minecraft.getInstance().gui.screen()==null
      && dev.veylance.misc.DoubleJoiner.DoubleJoiner.controlActive()) ci.cancel();
 }
 @Inject(method="onButton",at=@At("HEAD"),cancellable=true) private void doublejoin$button(long window,MouseButtonInfo button,int action,CallbackInfo ci){
  if(window==Minecraft.getInstance().getWindow().handle()&&action==1){
   dev.veylance.misc.DoubleJoiner.RemoteBridge.ownerMouseInput();
   if(Minecraft.getInstance().gui.screen()==null && dev.veylance.misc.DoubleJoiner.DoubleJoiner.controlActive()) ci.cancel();
  }
 }
}

