package ru.veylance.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.object.crystal.EndCrystalModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EndCrystalRenderer;
import net.minecraft.client.renderer.entity.state.EndCrystalRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.module.visuals.CrystalGlowModule;
import ru.veylance.client.gui.CrystalGlowRenderer;
import ru.veylance.client.module.ModuleRegistry;

@Mixin(EndCrystalRenderer.class)
public abstract class EndCrystalRendererMixin {
    @Shadow
    @Final
    private EndCrystalModel model;

    @Inject(
        method = "submit(Lnet/minecraft/client/renderer/entity/state/EndCrystalRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V",
        at = @At("HEAD")
    )
    private void heb150(EndCrystalRenderState endCrystalRenderState, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState cameraRenderState, CallbackInfo ci) {
        CrystalGlowModule crystalGlowModule = (CrystalGlowModule)ModuleRegistry.INSTANCE.getByClass(CrystalGlowModule.class);
        if (crystalGlowModule != null && crystalGlowModule.compute207() > 0.002F) {
            CrystalGlowRenderer.render180(this.model, endCrystalRenderState, poseStack, submitNodeCollector, cameraRenderState, crystalGlowModule);
        }
    }
}
