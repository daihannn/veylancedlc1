package ru.veylance.mixin;

import java.util.function.BiFunction;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(RenderTypes.class)
public interface RenderTypesAccessor {
    @Accessor("OUTLINE")
    static BiFunction<Identifier, Boolean, RenderType> veylance$outline() {
        throw new AssertionError();
    }
}
