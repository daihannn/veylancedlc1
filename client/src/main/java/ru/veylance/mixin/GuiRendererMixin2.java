package ru.veylance.mixin;

import com.mojang.renderpearl.api.buffers.GpuBufferSlice;
import com.mojang.renderpearl.api.commands.RenderPass;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.GuiRenderer;
import net.minecraft.client.renderer.Projection;
import net.minecraft.client.renderer.ProjectionMatrixBuffer;
import net.minecraft.client.renderer.state.WindowRenderState;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.module.visuals.SpatialModule;

@Mixin(GuiRenderer.class)
public abstract class GuiRendererMixin2 {
    @Redirect(
        method = "draw",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/ProjectionMatrixBuffer;getBuffer(Lnet/minecraft/client/renderer/Projection;)Lcom/mojang/renderpearl/api/buffers/GpuBufferSlice;"
        )
    )
    private GpuBufferSlice h77e41(ProjectionMatrixBuffer projectionMatrixBuffer, Projection projection) {
        SpatialModule.process339(projection.width(), projection.height());
        return !SpatialModule.active() ? projectionMatrixBuffer.getBuffer(projection) : projectionMatrixBuffer.getBuffer(SpatialModule.apply(projection.getMatrix(new Matrix4f())));
    }

    @Inject(method = "enableScissor", at = @At("HEAD"), cancellable = true)
    private void hb2610(ScreenRectangle screenRectangle, RenderPass renderPass, CallbackInfo ci) {
        if (SpatialModule.active()) {
            WindowRenderState windowRenderState = Minecraft.getInstance().gameRenderer.gameRenderState().windowRenderState;
            int guiScale = windowRenderState.guiScale;
            float maxValue = Float.MAX_VALUE;
            float maxValue2 = Float.MAX_VALUE;
            float f = -Float.MAX_VALUE;
            float f2 = -Float.MAX_VALUE;

            for (int i = 0; i < 4; i++) {
                Vector3f obj = SpatialModule.resolveVector3f7(i % 2 == 0 ? screenRectangle.left() : screenRectangle.right(), i < 2 ? screenRectangle.top() : screenRectangle.bottom());
                maxValue = Math.min(maxValue, obj.x);
                f = Math.max(f, obj.x);
                maxValue2 = Math.min(maxValue2, obj.y);
                f2 = Math.max(f2, obj.y);
            }

            int obj2 = Math.max(0, (int)Math.floor(maxValue * guiScale));
            int i4 = Math.max(0, (int)Math.floor(maxValue2 * guiScale));
            int i2 = Math.min(windowRenderState.width, (int)Math.ceil(f * guiScale));
            int i3 = Math.min(windowRenderState.height, (int)Math.ceil(f2 * guiScale));
            if (i2 <= obj2 || i3 <= i4) {
                obj2 = Math.min(Math.max(0, obj2), windowRenderState.width - 1);
                i4 = Math.min(Math.max(0, i4), windowRenderState.height - 1);
                i2 = obj2 + 1;
                i3 = i4 + 1;
            }

            renderPass.enableScissor(obj2, windowRenderState.height - i3, i2 - obj2, i3 - i4);
            ci.cancel();
        }

    }
}
