package ru.veylance.client.util;
import ru.veylance.client.module.visuals.FogBlurModule;
import ru.veylance.client.module.ModuleRegistry;

import com.mojang.blaze3d.ProjectionType;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.renderpearl.api.buffers.GpuBufferSlice;
import com.mojang.renderpearl.api.commands.RenderPass;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.function.Supplier;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents.CollectSubmits;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.SubmitNodeStorage;
import net.minecraft.client.renderer.chunk.ChunkSectionsToRender;
import net.minecraft.client.renderer.feature.FeatureRenderDispatcher;
import net.minecraft.client.renderer.feature.FeatureRenderDispatcher.PreparedFrame;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import org.joml.Matrix4f;
import org.joml.Matrix4fStack;

public final class PostFogVisuals {
    private static final SubmitNodeStorage deferredSubmits;
    private static GpuBufferSlice projectionBuffer;
    private static GpuBufferSlice fogBuffer;
    private static ProjectionType projectionType;
    private static final Matrix4f modelViewMatrix;
    private static boolean hasDeferredSubmits;

    private PostFogVisuals() {
    }

    private static boolean active() {
        FogBlurModule fogBlurModule = (FogBlurModule)ModuleRegistry.INSTANCE.getByClass(FogBlurModule.class);
        return fogBlurModule != null && fogBlurModule.isActiveOrFading();
    }

    public static CollectSubmits deferSubmits(CollectSubmits collector) {
        return makeReturn41(collector);
    }

    public static void draw() {
        if (hasDeferredSubmits) {
            hasDeferredSubmits = false;
            Minecraft minecraft = Minecraft.getInstance();
            RenderTarget renderTarget = minecraft.gameRenderer.mainRenderTarget();
            GpuBufferSlice shaderFog = RenderSystem.getShaderFog();
            RenderSystem.backupProjectionMatrix();
            RenderSystem.setProjectionMatrix(projectionBuffer, projectionType);
            if (fogBuffer != null) {
                RenderSystem.setShaderFog(fogBuffer);
            }

            Matrix4fStack modelViewStack = RenderSystem.getModelViewStack();
            modelViewStack.pushMatrix();
            modelViewStack.set(modelViewMatrix);

            try (PreparedFrame preparedFrame = minecraft.gameRenderer.featureRenderDispatcher().prepareFrame(deferredSubmits)) {
                if (!preparedFrame.isEmpty() && projectionBuffer != null && renderTarget.getDepthTextureView() != null) {
                    try (RenderPass renderPass = RenderSystem.getDevice()
                            .createCommandEncoder()
                            .createRenderPass(
                                ((Supplier)(() -> PostFogVisuals.readValue236())), renderTarget.getColorTextureView(), Optional.empty(), renderTarget.getDepthTextureView(), OptionalDouble.empty()
                            )) {
                        RenderSystem.bindDefaultUniforms(renderPass);
                        FeatureRenderDispatcher.renderAllFeatures(renderPass, preparedFrame);
                    }
                }
            } finally {
                modelViewStack.popMatrix();
                RenderSystem.restoreProjectionMatrix();
                if (shaderFog != null) {
                    RenderSystem.setShaderFog(shaderFog);
                }
            }
        }
    }

    private static String lmb_draw_0() {
        return "Veylance visuals after FogBlur";
    }

    private static void lmb_late_0(CollectSubmits collectSubmits2, LevelRenderContext levelRenderContext) {
        if (!active()) {
            collectSubmits2.collectSubmits(levelRenderContext);
        } else {
            if (!hasDeferredSubmits) {
                projectionBuffer = RenderSystem.getProjectionMatrixBuffer();
                projectionType = RenderSystem.getProjectionType();
                fogBuffer = RenderSystem.getShaderFog();
                modelViewMatrix.set(RenderSystem.getModelViewMatrixCopy());
                hasDeferredSubmits = true;
            }

            collectSubmits2.collectSubmits(new PostFogVisuals.Late(levelRenderContext));
        }
    }

    public static CollectSubmits makeReturn41(CollectSubmits collectSubmits) {
        return (_p0) -> { PostFogVisuals.writeValue154(collectSubmits, _p0); };
    }

    public static SubmitNodeStorage readValue906() {
        return deferredSubmits;
    }

    public static void writeValue154(CollectSubmits collectSubmits, LevelRenderContext levelRenderContext) {
        lmb_late_0(collectSubmits, levelRenderContext);
    }

    public static String readValue236() {
        return lmb_draw_0();
    }

    static {
        SubmitNodeStorage submitNodeStorage = new SubmitNodeStorage();
        deferredSubmits = submitNodeStorage;
        Matrix4f matrix4f = new Matrix4f();
        modelViewMatrix = matrix4f;
    }

    public record Late(LevelRenderContext inner) implements LevelRenderContext {
        @Override
        public SubmitNodeCollector submitNodeCollector() {
            return PostFogVisuals.readValue906();
        }

        @Override
        public PoseStack poseStack() {
            return this.inner.poseStack();
        }

        @Override
        public ChunkSectionsToRender sectionsToRender() {
            return this.inner.sectionsToRender();
        }

        @Override
        public GameRenderer gameRenderer() {
            return this.inner.gameRenderer();
        }

        @Override
        public LevelRenderer levelRenderer() {
            return this.inner.levelRenderer();
        }

        @Override
        public LevelRenderState levelState() {
            return this.inner.levelState();
        }

        @Override
        public final String toString() {
            return RecordSupport.toString(this, PostFogVisuals.Late.class, "inner", "1:inner");
        }

        @Override
        public final int hashCode() {
            return RecordSupport.hashCode(this, PostFogVisuals.Late.class, "inner", "1:inner");
        }

        @Override
        public final boolean equals(Object obj) {
            return RecordSupport.equals(this, obj, PostFogVisuals.Late.class, "inner", "1:inner");
        }
    }

}
