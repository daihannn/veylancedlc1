package ru.veylance.mixin;

import net.minecraft.client.gui.components.ComponentRenderUtils;
import net.minecraft.network.chat.FormattedText;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import ru.veylance.client.module.misc.NameProtectModule;

@Mixin(ComponentRenderUtils.class)
public abstract class ComponentRenderUtilsMixin {
    @ModifyVariable(
        method = "wrapComponents(Lnet/minecraft/network/chat/FormattedText;ILnet/minecraft/client/gui/Font;)Ljava/util/List;",
        at = @At("HEAD"),
        argsOnly = true,
        ordinal = 0
    )
    private static FormattedText hffd06(FormattedText formattedText) {
        return NameProtectModule.resolveFormattedText(formattedText);
    }
}
