package zako.opt.mixin.entity;

import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer.Submit;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(ModelFeatureRenderer.class)
public interface ModelFeatureRendererInvoker {
    @Invoker("prepareModel")
    <S> void zakoopt$prepareModel(Submit<S> submit);
}
