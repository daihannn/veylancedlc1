package ru.veylance.mixin;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.commands.RenderPass;
import java.util.Optional;
import java.util.OptionalDouble;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.chunk.ChunkSectionsToRender;
import net.minecraft.client.renderer.feature.FeatureRenderDispatcher.PreparedFrame;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.util.ClientSupport13;
import ru.veylance.client.gui.LightningImpactRenderer;

@Mixin(LevelRenderer.class)
public abstract class LevelRendererMixin3 {
    @Shadow
    protected abstract void executeClassicTransparency(ChunkSectionsToRender chunkSectionsToRender, PreparedFrame preparedFrame, RenderPass renderPass);

    @Redirect(
        method = "lambda$addMainPass$0",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/LevelRenderer;executeClassicTransparency(Lnet/minecraft/client/renderer/chunk/ChunkSectionsToRender;Lnet/minecraft/client/renderer/feature/FeatureRenderDispatcher$PreparedFrame;Lcom/mojang/renderpearl/api/commands/RenderPass;)V"
        )
    )
    private void hef838(LevelRenderer levelRenderer, ChunkSectionsToRender chunkSectionsToRender, PreparedFrame preparedFrame, RenderPass renderPass) {
        RenderTarget obj = Minecraft.getInstance().gameRenderer.mainRenderTarget();
        boolean flag = ClientSupport13.check344();
        if ((flag || LightningImpactRenderer.check338()) && obj != null && obj.getColorTextureView() != null && obj.getDepthTextureView() != null) {
            renderPass.close();
            if (flag) {
                ClientSupport13.process416();
            }

            LightningImpactRenderer.reset51();

            try (RenderPass renderPass2 = RenderSystem.getDevice()
                    .createCommandEncoder()
                    .createRenderPass(
                        () -> "Main (translucent)", obj.getColorTextureView(), Optional.empty(), obj.getDepthTextureView(), OptionalDouble.empty()
                    )) {
                RenderSystem.bindDefaultUniforms(renderPass2);
                this.executeClassicTransparency(chunkSectionsToRender, preparedFrame, renderPass2);
            }
        } else {
            this.executeClassicTransparency(chunkSectionsToRender, preparedFrame, renderPass);
        }
    }

    @Inject(
        method = "lambda$addMainPass$0",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/LevelRenderer;executeOit(Lnet/minecraft/client/renderer/chunk/ChunkSectionsToRender;Lnet/minecraft/client/renderer/feature/FeatureRenderDispatcher$PreparedFrame;)V"
        )
    )
    private void h4f434(CallbackInfo ci) {
        if (ClientSupport13.check344()) {
            ClientSupport13.process416();
        }

        LightningImpactRenderer.reset51();
    }
}
