package ru.veylance.mixin;

import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.util.FormattedCharSequence;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import ru.veylance.client.module.misc.NameProtectModule;

@Mixin(Font.class)
public abstract class FontMixin {
    @ModifyVariable(
        method = "prepareText(Ljava/lang/String;FFIZI)Lnet/minecraft/client/gui/Font$PreparedText;",
        at = @At("HEAD"),
        argsOnly = true,
        ordinal = 0
    )
    private String h3a0c4(String str) {
        return NameProtectModule.resolveLabel46(str);
    }

    @ModifyVariable(
        method = "prepareText(Lnet/minecraft/util/FormattedCharSequence;FFIZZI)Lnet/minecraft/client/gui/Font$PreparedText;",
        at = @At("HEAD"),
        argsOnly = true,
        ordinal = 0
    )
    private FormattedCharSequence h1afa2(FormattedCharSequence formattedCharSequence) {
        return NameProtectModule.resolveFormattedCharSequence(formattedCharSequence);
    }

    @ModifyVariable(
        method = "prepare8xTextOutline(Lnet/minecraft/util/FormattedCharSequence;FFI)Lnet/minecraft/client/gui/Font$PreparedText;",
        at = @At("HEAD"),
        argsOnly = true,
        ordinal = 0
    )
    private FormattedCharSequence hab090(FormattedCharSequence formattedCharSequence) {
        return NameProtectModule.resolveFormattedCharSequence(formattedCharSequence);
    }

    @ModifyVariable(method = "width(Ljava/lang/String;)I", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private String hbe3a2(String str) {
        return NameProtectModule.resolveLabel46(str);
    }

    @ModifyVariable(method = "width(Lnet/minecraft/network/chat/FormattedText;)I", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private FormattedText hac16c(FormattedText formattedText) {
        return NameProtectModule.resolveFormattedText(formattedText);
    }

    @ModifyVariable(method = "width(Lnet/minecraft/util/FormattedCharSequence;)I", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private FormattedCharSequence h216fc(FormattedCharSequence formattedCharSequence) {
        return NameProtectModule.resolveFormattedCharSequence(formattedCharSequence);
    }

    @ModifyVariable(method = "split(Lnet/minecraft/network/chat/FormattedText;I)Ljava/util/List;", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private FormattedText hb02a6(FormattedText formattedText) {
        return NameProtectModule.resolveFormattedText(formattedText);
    }

    @ModifyVariable(
        method = "splitIgnoringLanguage(Lnet/minecraft/network/chat/FormattedText;I)Ljava/util/List;",
        at = @At("HEAD"),
        argsOnly = true,
        ordinal = 0
    )
    private FormattedText heb602(FormattedText formattedText) {
        return NameProtectModule.resolveFormattedText(formattedText);
    }

    @ModifyVariable(method = "wordWrapHeight(Lnet/minecraft/network/chat/FormattedText;I)I", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private FormattedText h67c85(FormattedText formattedText) {
        return NameProtectModule.resolveFormattedText(formattedText);
    }

    @ModifyVariable(
        method = "substrByWidth(Lnet/minecraft/network/chat/FormattedText;I)Lnet/minecraft/network/chat/FormattedText;",
        at = @At("HEAD"),
        argsOnly = true,
        ordinal = 0
    )
    private FormattedText h05490(FormattedText formattedText) {
        return NameProtectModule.resolveFormattedText(formattedText);
    }
}
