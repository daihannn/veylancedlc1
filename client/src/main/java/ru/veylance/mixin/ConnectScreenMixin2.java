package ru.veylance.mixin;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.TransferState;
import net.minecraft.client.multiplayer.resolver.ServerAddress;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.util.ClientSessionStats;
import ru.veylance.client.util.UiComponent2;
@Mixin(ConnectScreen.class)
public abstract class ConnectScreenMixin2 {
 @Inject(method="startConnecting",at=@At("HEAD"))
 private static void veylance$track(Screen screen,Minecraft mc,ServerAddress address,ServerData data,boolean quick,TransferState transfer,CallbackInfo ci){
  UiComponent2.serverData4=data;
  ClientSessionStats.beginConnection(address,data);
 }
 // Vanilla owns status text, cancel button, focus, layout and connection lifecycle.
 // Existing Options widget/font skin and backdrop hooks remain shared.
}
