package ru.veylance.mixin;

import net.minecraft.client.renderer.chunk.SectionRenderDispatcher.RenderSection;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(RenderSection.class)
public interface SectionRenderDispatcherRenderSectionAccessor {
    @Accessor("uploadedTime")
    long veylance$uploadedTime();
}
