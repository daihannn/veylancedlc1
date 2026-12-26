package ru.veylance.mixin;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.StringReader;
import net.minecraft.client.gui.components.CommandSuggestions;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.ClientSuggestionProvider;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.veylance.client.util.ClientCommandManager;
import ru.veylance.client.ClientRuntimeAdapters;

@Mixin(CommandSuggestions.class)
public abstract class CommandSuggestionsMixin {
    @Shadow
    @Final
    private EditBox input;
    @Shadow
    private boolean commandsAllowed;

    @Unique
    private boolean veylance$localSuggestions() {
        return ClientRuntimeAdapters.evalCheck491(this);
    }

    @Redirect(method = "updateCommandInfo", at = @At(value = "INVOKE", target = "Lcom/mojang/brigadier/StringReader;peek()C"))
    private char h96db4(StringReader stringReader) {
        return this.veylance$localSuggestions() && (stringReader.peek() == '.' || stringReader.peek() == '#') ? '/' : stringReader.peek();
    }

    @Redirect(
        method = {"updateCommandInfo", "fillNodeUsage"},
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/ClientPacketListener;getCommands()Lcom/mojang/brigadier/CommandDispatcher;")
    )
    private CommandDispatcher<ClientSuggestionProvider> hfef69(ClientPacketListener clientPacketListener) {
        return this.veylance$localSuggestions() ? ClientCommandManager.INSTANCE.dispatcher(this.input.getValue()) : clientPacketListener.getCommands();
    }

    @Redirect(method = "updateUsageInfo", at = @At(value = "FIELD", target = "Lnet/minecraft/client/gui/components/CommandSuggestions;commandsAllowed:Z"))
    private boolean h7fa29(CommandSuggestions commandSuggestions) {
        return this.veylance$localSuggestions() || this.commandsAllowed;
    }

    @Inject(method = "hasAllowedInput", at = @At("HEAD"), cancellable = true)
    private void h89563(CallbackInfoReturnable<Boolean> cir) {
        ClientRuntimeAdapters.execStep1022(this, cir);
    }
}
