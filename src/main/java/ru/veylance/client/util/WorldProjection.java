package ru.veylance.client.util;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.state.GameRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;
import ru.veylance.mixin.GameRendererAccessor;

public final class WorldProjection {
    private final Matrix4f viewProjection = new Matrix4f();
    private final Vector4f clipScratch = new Vector4f();
    private double cameraX;
    private double cameraY;
    private double cameraZ;
    private float viewportWidth;
    private float viewportHeight;

    public boolean capture(Minecraft minecraft, int width, int height) {
        GameRenderState obj = minecraft.gameRenderer.gameRenderState();
        CameraRenderState cameraRenderState = obj.levelRenderState.cameraRenderState;
        if (cameraRenderState.initialized && width > 0 && height > 0) {
            PoseStack poseStack = new PoseStack();
            GameRendererAccessor gameRenderer = (GameRendererAccessor)minecraft.gameRenderer;
            gameRenderer.veylance$bobHurt(cameraRenderState, poseStack);
            if (obj.optionsRenderState.bobView) {
                gameRenderer.veylance$bobView(cameraRenderState, poseStack);
            }

            this.viewProjection.set(cameraRenderState.projectionMatrix).mul(poseStack.last().pose()).mul(cameraRenderState.viewRotationMatrix);
            this.cameraX = cameraRenderState.pos.x;
            this.cameraY = cameraRenderState.pos.y;
            this.cameraZ = cameraRenderState.pos.z;
            this.viewportWidth = width;
            this.viewportHeight = height;
            return true;
        } else {
            return false;
        }
    }

    public boolean project(double worldX, double worldY, double worldZ, Vector3f output) {
        this.clipScratch.set((float)(worldX - this.cameraX), (float)(worldY - this.cameraY), (float)(worldZ - this.cameraZ), 1.0F).mul(this.viewProjection);
        if (this.clipScratch.w <= 0.05F) {
            return false;
        }

        output.set(
            (this.clipScratch.x / this.clipScratch.w * 0.5F + 0.5F) * this.viewportWidth,
            (0.5F - this.clipScratch.y / this.clipScratch.w * 0.5F) * this.viewportHeight,
            this.clipScratch.w
        );
        return true;
    }

    public double distanceSquared(double worldX, double worldY, double worldZ) {
        double obj = worldX - this.cameraX;
        double d = worldY - this.cameraY;
        double d2 = worldZ - this.cameraZ;
        return obj * obj + d * d + d2 * d2;
    }
}
