package ru.veylance.mixin;

import net.minecraft.client.multiplayer.ClientSuggestionProvider;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(ClientSuggestionProvider.class)
public interface ClientSuggestionProviderAccessor {
    @Accessor("pendingSuggestionsId")
    int sequence();

    @Accessor("pendingSuggestionsId")
    void sequence(int i);
}
