package ru.veylance.mixin;

import com.llamalad7.mixinextras.injector.WrapWithCondition;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.framegraph.FrameGraphBuilder;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.renderpearl.api.commands.CommandEncoder;
import com.mojang.renderpearl.api.commands.RenderPass;
import com.mojang.renderpearl.api.textures.GpuTextureView;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.function.Supplier;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.PostChain;
import net.minecraft.client.renderer.PostChain.TargetBundle;
import org.joml.Vector4fc;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.gui.EspOutlineRenderer;
import ru.veylance.client.module.visuals.ItemESPModule;
import ru.veylance.client.module.visuals.ShaderESPModule;

@Mixin(LevelRenderer.class)
public abstract class LevelRendererMixin1 {
    @Shadow
    @Final
    private RenderTarget entityOutlineTarget;
    @Shadow
    private boolean currentFrameRendersEntityOutline;

    @WrapWithCondition(
        method = "render",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/PostChain;addToFrame(Lcom/mojang/blaze3d/framegraph/FrameGraphBuilder;IILnet/minecraft/client/renderer/PostChain$TargetBundle;)V"
        )
    )
    private boolean hd1618(PostChain postChain, FrameGraphBuilder frameGraphBuilder, int i, int i2, TargetBundle targetBundle) {
        return ShaderESPModule.active() == null && ItemESPModule.active() == null;
    }

    @WrapOperation(
        method = "executeOutline",
        at = @At(
            value = "INVOKE",
            target = "Lcom/mojang/renderpearl/api/commands/CommandEncoder;createRenderPass(Ljava/util/function/Supplier;Lcom/mojang/renderpearl/api/textures/GpuTextureView;Ljava/util/Optional;Lcom/mojang/renderpearl/api/textures/GpuTextureView;Ljava/util/OptionalDouble;)Lcom/mojang/renderpearl/api/commands/RenderPass;"
        )
    )
    private RenderPass h4bef1(
        CommandEncoder commandEncoder,
        Supplier<String> supplier,
        GpuTextureView gpuTextureView,
        Optional<Vector4fc> opt,
        GpuTextureView gpuTextureView2,
        OptionalDouble optionalDouble,
        Operation<RenderPass> operation
    ) {
        GpuTextureView obj = gpuTextureView2 == null ? EspOutlineRenderer.resolveGpuTextureView(gpuTextureView) : null;
        return obj == null ? operation.call(commandEncoder, supplier, gpuTextureView, opt, gpuTextureView2, optionalDouble) : operation.call(commandEncoder, supplier, gpuTextureView, opt, obj, OptionalDouble.of(0.0));
    }

    @Inject(method = "executeOutline", at = @At("RETURN"))
    private void hc04ff(CallbackInfo ci) {
        EspOutlineRenderer.process381();
    }

    @Inject(method = "render", at = @At("RETURN"))
    private void haa1e2(CallbackInfo ci) {
        EspOutlineRenderer.reset47(this.currentFrameRendersEntityOutline && EspOutlineRenderer.check337() ? this.entityOutlineTarget : null);
    }

    @Inject(method = "blitEntityOutline", at = @At("HEAD"), cancellable = true)
    private void h8c77f(CallbackInfo ci) {
        if (EspOutlineRenderer.check336()) {
            ci.cancel();
        } else if (this.currentFrameRendersEntityOutline && EspOutlineRenderer.check337() && EspOutlineRenderer.check335(this.entityOutlineTarget)) {
            ci.cancel();
        }

    }
}
