package ru.veylance.client.gui;
import ru.veylance.client.module.misc.FPSBoosterModule;
import ru.veylance.client.util.ThemeManager;
import ru.veylance.client.util.UiBackdropBlur;
import ru.veylance.client.util.UiFrameCopy;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.renderpearl.api.GpuFormat;
import com.mojang.renderpearl.api.pipeline.BindGroupLayout;
import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.CompareOp;
import com.mojang.renderpearl.api.pipeline.DepthStencilState;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import com.mojang.renderpearl.api.pipeline.RenderPipeline.Builder;
import com.mojang.renderpearl.api.textures.FilterMode;
import com.mojang.renderpearl.api.textures.GpuTexture;
import com.mojang.renderpearl.api.textures.GpuTextureView;
import com.mojang.renderpearl.api.vertex.VertexFormat;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.client.renderer.state.gui.BlitRenderState;
import net.minecraft.client.renderer.state.gui.GuiElementRenderState;
import net.minecraft.client.renderer.state.gui.GuiRenderState;
import net.minecraft.resources.Identifier;
import org.joml.Matrix3x2f;
import org.joml.Matrix3x2fStack;
import ru.veylance.mixin.GuiGraphicsExtractorAccessor;
import ru.veylance.client.util.RecordSupport;
import ru.veylance.client.util.Exceptions;

public final class GuiShapeRenderer {
    public static final GuiShapeRenderer INSTANCE;
    private static final RenderPipeline renderPipeline24;
    private static final RenderPipeline renderPipeline25;
    private static final RenderPipeline renderPipeline26;
    private static final RenderPipeline renderPipeline27;
    private static final RenderPipeline renderPipeline28;
    private GpuTexture gpuTexture18;
    private GpuTextureView gpuTextureView20;
    private TextureSetup textureSetup1;
    private GpuTexture gpuTexture19;
    private GpuTextureView gpuTextureView21;
    private TextureSetup textureSetup3;
    private float ratio1717 = 1024.0F;
    private float ratio1718 = 1024.0F;
    private final Map table114 = new HashMap();
    private final UiBackdropBlur uiBackdropBlur = new UiBackdropBlur();
    private TextureSetup textureSetup4;
    private boolean enabled492;
    private boolean enabled493;
    private int count1267;
    private final UiFrameCopy uiFrameCopy = new UiFrameCopy();
    private boolean enabled494;
    private float ratio1719 = 1.0F;
    private ScreenRectangle screenRectangle1;

    private GuiShapeRenderer() {
    }

    public float opacity() {
        return this.ratio1719;
    }

    public void draw41(float f) {
        this.ratio1719 = Math.max(0.0F, Math.min(1.0F, f));
    }

    public void box(GuiGraphicsExtractor graphics, float f, float f2, float f3, float f4, float f5, GuiShapeRenderer.Style style) {
        this.box(graphics, f, f2, f3, f4, f5, style, 255, 0);
    }

    public void box(GuiGraphicsExtractor graphics, float f, float f2, float f3, float f4, float f5, GuiShapeRenderer.Style style, int i, int i2) {
        if (!(f3 <= 0.0F) && !(f4 <= 0.0F) && i > 0 && !check340(this.screenRectangle1)) {
            float obj = (float)Math.hypot(graphics.pose().m00(), graphics.pose().m01()) * Minecraft.getInstance().getWindow().getGuiScale();
            if (style != GuiShapeRenderer.Style.ACCENT && style != GuiShapeRenderer.Style.OUTLINE && style != GuiShapeRenderer.Style.RING) {
                int obj4 = style == GuiShapeRenderer.Style.RING ? i2 : (i2 == 0 ? 0 : Math.max(1, Math.round(i2 * obj)));
                int i4 = blendColor25(Math.round(i * this.ratio1719)) << 24
                    | GuiShapeRenderer.Style.readValue972(style) << 16
                    | blendColor25(Math.round(f5 * obj)) << 8
                    | blendColor25(obj4);
                Matrix3x2f matrix = new Matrix3x2f(graphics.pose()).translate(f, f2).scale(f3, f4);
                ScreenRectangle screenRectangle = resolveScreenRectangle3(matrix, this.screenRectangle1);
                if (screenRectangle != null) {
                    float obj3 = compute248(matrix.m00(), matrix.m01());
                    float f6 = compute248(matrix.m10(), matrix.m11());
                    Matrix3x2f matrix2 = new Matrix3x2f(matrix).translate(-obj3, -f6).scale(1.0F + 2.0F * obj3, 1.0F + 2.0F * f6);
                    GuiRenderState guiRenderState = ((GuiGraphicsExtractorAccessor)graphics).veylance$getGuiRenderState();
                    boolean flag = !FPSBoosterModule.check127() && check343(style) && this.check341();
                    if (flag) {
                        this.enabled492 = true;
                    }

                    guiRenderState.addGuiElement(
                        new BlitRenderState(
                            flag ? renderPipeline27 : renderPipeline24,
                            flag ? this.textureSetup4 : TextureSetup.noTexture(),
                            matrix2,
                            0,
                            0,
                            1,
                            1,
                            -obj3,
                            1.0F + obj3,
                            -f6,
                            1.0F + f6,
                            i4,
                            this.screenRectangle1,
                            screenRectangle
                        )
                    );
                }
            } else {
                int obj2 = blendColor25(i) << 24 | ThemeManager.INSTANCE.primaryColor() & 16777215;
                int i3 = style == GuiShapeRenderer.Style.OUTLINE
                    ? 700 + Math.max(1, Math.round(i2 * obj * 16.0F))
                    : (style == GuiShapeRenderer.Style.RING ? 1000 + Math.round(Math.max(0, Math.min(255, i2)) / 255.0F * 1000.0F) : 0);
                this.render186(graphics, f, f2, f3, f4, f5, obj2, i3);
            }
        }
    }

    public void process410() {
        if (this.enabled494) {
            this.enabled494 = false;
            this.uiFrameCopy.capture(Minecraft.getInstance().gameRenderer.mainRenderTarget());
        }

        if (this.enabled492) {
            this.enabled492 = false;
            int i = FPSBoosterModule.computeIndex96();
            if (i < 2 && (i != 1 || !this.enabled493 || (++this.count1267 & 3) == 0)) {
                this.enabled493 = true;
                this.uiBackdropBlur.capture(Minecraft.getInstance().gameRenderer.mainRenderTarget());
            }
        }
    }

    public void render191(GuiGraphicsExtractor graphics, float f, float f2, float f3, float f4, float f5, int i) {
        this.render186(graphics, f, f2, f3, f4, f5, i, 0);
    }

    public void render189(GuiGraphicsExtractor graphics, float f, float f2, float f3, float f4, int i, int i2, float f5, int i3, boolean flag) {
        if (!(f3 <= 0.0F) && i3 >>> 24 != 0 && !check340(this.screenRectangle1)) {
            Matrix3x2f obj = new Matrix3x2f(graphics.pose()).translate(f - f3, f2 - f3).scale(f3 * 2.0F, f3 * 2.0F);
            ScreenRectangle screenRectangle = resolveScreenRectangle3(obj, this.screenRectangle1);
            if (screenRectangle != null) {
                int obj2 = Math.round(Math.max(0.0F, Math.min(0.999F, f4)) * 1000.0F);
                int i4 = Math.round(Math.max(0.0F, Math.min(0.031F, f5)) * 1000.0F);
                int i5 = Math.floorMod(i2, 16) + 16 * Math.max(1, Math.min(31, i)) + (flag ? 512 : 0);
                GuiRenderState guiRenderState = ((GuiGraphicsExtractorAccessor)graphics).veylance$getGuiRenderState();
                int i6 = this.blendColor26(i3);
                guiRenderState.addGuiElement(
                    new GuiShapeRenderer.ColorQuad(
                        obj, i6, i6, obj2 + i4 * 1000, -(i5 + 1), compute248(obj.m00(), obj.m01()), compute248(obj.m10(), obj.m11()), this.screenRectangle1, screenRectangle
                    )
                );
            }
        }
    }

    public void render186(GuiGraphicsExtractor graphics, float f, float f2, float f3, float f4, float f5, int i, int i2) {
        GuiShapeRenderer.ColorQuad obj = this.resolveColorQuad(graphics, f, f2, f3, f4, f5, i, i2);
        if (obj != null) {
            ((GuiGraphicsExtractorAccessor)graphics).veylance$getGuiRenderState().addGuiElement(obj);
        }
    }

    public void render192(GuiGraphicsExtractor graphics, float[] floats, int i, float f, int i2) {
        GuiShapeRenderer.ColorQuad[] obj = null;
        int i3 = 0;
        int maxValue = Integer.MAX_VALUE;
        int maxValue2 = Integer.MAX_VALUE;
        int minValue = Integer.MIN_VALUE;
        int minValue2 = Integer.MIN_VALUE;

        for (int i4 = 0; i4 < i; i4++) {
            GuiShapeRenderer.ColorQuad obj2 = this.resolveColorQuad(graphics, floats[i4 * 4], floats[i4 * 4 + 1], floats[i4 * 4 + 2], floats[i4 * 4 + 3], f, i2, 0);
            if (obj2 != null) {
                if (obj == null) {
                    obj = new GuiShapeRenderer.ColorQuad[i - i4];
                }

                obj[i3++] = obj2;
                ScreenRectangle screenRectangle = obj2.bounds();
                maxValue = Math.min(maxValue, screenRectangle.left());
                maxValue2 = Math.min(maxValue2, screenRectangle.top());
                minValue = Math.max(minValue, screenRectangle.right());
                minValue2 = Math.max(minValue2, screenRectangle.bottom());
            }
        }

        if (i3 != 0) {
            ((GuiGraphicsExtractorAccessor)graphics)
                .veylance$getGuiRenderState()
                .addGuiElement(
                    (GuiElementRenderState)(
                        i3 == 1
                            ? obj[0]
                            : new GuiShapeRenderer.ColorQuadRun(
                                obj, i3, this.screenRectangle1, new ScreenRectangle(maxValue, maxValue2, minValue - maxValue, minValue2 - maxValue2)
                            )
                    )
                );
        }
    }

    private GuiShapeRenderer.ColorQuad resolveColorQuad(GuiGraphicsExtractor graphics, float f, float f2, float f3, float f4, float f5, int i, int i2) {
        if (!(f3 <= 0.0F) && !(f4 <= 0.0F) && i >>> 24 != 0 && !check340(this.screenRectangle1)) {
            float obj = (float)Math.hypot(graphics.pose().m00(), graphics.pose().m01()) * Minecraft.getInstance().getWindow().getGuiScale();
            Matrix3x2fStack matrix3x2fStack = graphics.pose();
            if (i2 == 0 && f5 == 0.0F && matrix3x2fStack.m01() == 0.0F && matrix3x2fStack.m10() == 0.0F && matrix3x2fStack.m00() > 0.0F && matrix3x2fStack.m11() > 0.0F) {
                float guiScale = Minecraft.getInstance().getWindow().getGuiScale();
                if (f3 * matrix3x2fStack.m00() * guiScale < 1.5F) {
                    f = ((float)Math.floor((matrix3x2fStack.m00() * f + matrix3x2fStack.m20()) * guiScale + 0.5F) / guiScale - matrix3x2fStack.m20()) / matrix3x2fStack.m00();
                    f3 = 1.0F / guiScale / matrix3x2fStack.m00();
                }

                if (f4 * matrix3x2fStack.m11() * guiScale < 1.5F) {
                    f2 = ((float)Math.floor((matrix3x2fStack.m11() * f2 + matrix3x2fStack.m21()) * guiScale + 0.5F) / guiScale - matrix3x2fStack.m21()) / matrix3x2fStack.m11();
                    f4 = 1.0F / guiScale / matrix3x2fStack.m11();
                }
            }

            Matrix3x2f obj3 = new Matrix3x2f(graphics.pose()).translate(f, f2).scale(f3, f4);
            ScreenRectangle screenRectangle = resolveScreenRectangle3(obj3, this.screenRectangle1);
            if (screenRectangle == null) {
                return null;
            }

            int obj2 = this.blendColor26(i);
            return new GuiShapeRenderer.ColorQuad(
                obj3, obj2, invoke14(obj2), Math.round(f5 * obj * 16.0F), i2, compute248(obj3.m00(), obj3.m01()), compute248(obj3.m10(), obj3.m11()), this.screenRectangle1, screenRectangle
            );
        } else {
            return null;
        }
    }

    public void render193(GuiGraphicsExtractor graphics, float f, float f2, float f3, float f4, float f5, float f6, int i, boolean flag) {
        if (!(f3 <= 0.0F) && !(f4 <= 0.0F) && i >>> 24 != 0 && !check340(this.screenRectangle1)) {
            float obj = (float)Math.hypot(graphics.pose().m00(), graphics.pose().m01()) * Minecraft.getInstance().getWindow().getGuiScale();
            Matrix3x2f matrix = new Matrix3x2f(graphics.pose()).translate(f, f2).scale(f3, f4);
            ScreenRectangle screenRectangle = resolveScreenRectangle3(matrix, this.screenRectangle1);
            if (screenRectangle != null) {
                int obj2 = this.blendColor26(i);
                int i2 = Math.min(32000, Math.round(f5 * obj * 8.0F));
                int i3 = 20000 + Math.min(1270, Math.round(f6 * obj)) * 10 + (flag ? 1 : 0);
                ((GuiGraphicsExtractorAccessor)graphics)
                    .veylance$getGuiRenderState()
                    .addGuiElement(
                        new GuiShapeRenderer.ColorQuad(
                            matrix, obj2, obj2, i2, i3, compute248(matrix.m00(), matrix.m01()), compute248(matrix.m10(), matrix.m11()), this.screenRectangle1, screenRectangle
                        )
                    );
            }
        }
    }

    public void render184(GuiGraphicsExtractor graphics, float f, float f2, float f3, float f4) {
        Matrix3x2f obj = new Matrix3x2f(graphics.pose()).translate(f, f2).scale(f3, f4);
        this.screenRectangle1 = f3 > 0.0F && f4 > 0.0F && Float.isFinite(f3) && Float.isFinite(f4)
            ? resolveScreenRectangle4(obj, graphics.guiWidth(), graphics.guiHeight())
            : new ScreenRectangle(0, 0, 0, 0);
        FontRenderer.INSTANCE.setScissorArea(this.screenRectangle1);
    }

    public void render185(GuiGraphicsExtractor graphics, float f, float f2, float f3, float f4) {
        ScreenRectangle obj = this.screenRectangle1;
        this.render184(graphics, f, f2, f3, f4);
        if (obj != null && this.screenRectangle1 != null) {
            int obj2 = Math.max(obj.left(), this.screenRectangle1.left());
            int i = Math.max(obj.top(), this.screenRectangle1.top());
            int i2 = Math.min(obj.right(), this.screenRectangle1.right());
            int i3 = Math.min(obj.bottom(), this.screenRectangle1.bottom());
            this.screenRectangle1 = i2 > obj2 && i3 > i ? new ScreenRectangle(obj2, i, i2 - obj2, i3 - i) : new ScreenRectangle(0, 0, 0, 0);
            FontRenderer.INSTANCE.setScissorArea(this.screenRectangle1);
        }
    }

    public ScreenRectangle resolveScreenRectangle2() {
        return this.screenRectangle1;
    }

    public void draw40(ScreenRectangle screenRectangle) {
        this.screenRectangle1 = screenRectangle;
        FontRenderer.INSTANCE.setScissorArea(screenRectangle);
    }

    public void draw37() {
        this.screenRectangle1 = null;
        FontRenderer.INSTANCE.setScissorArea(null);
    }

    private static int invoke14(int i) {
        try {
            int obj = ThemeManager.INSTANCE.primaryColor() & 16777215;
            return (i & 16777215) != obj ? i : i & 0xFF000000 | ThemeManager.INSTANCE.secondColor() & 16777215;
        } catch (RuntimeException failure) {
            return i;
        }
    }

    private static float compute248(float f, float f2) {
        float obj = (float)Math.hypot(f, f2) * Minecraft.getInstance().getWindow().getGuiScale();
        return obj > 1.0E-4F && Float.isFinite(obj) ? 1.0F / obj : 0.0F;
    }

    private static ScreenRectangle resolveScreenRectangle3(Matrix3x2f matrix, ScreenRectangle screenRectangle2) {
        if (!check340(screenRectangle2) && matrix.isFinite()) {
            int obj = (int)Math.floor(matrix.m20() + Math.min(0.0F, matrix.m00()) + Math.min(0.0F, matrix.m10()));
            int i = (int)Math.floor(matrix.m21() + Math.min(0.0F, matrix.m01()) + Math.min(0.0F, matrix.m11()));
            int i2 = (int)Math.ceil(matrix.m20() + Math.max(0.0F, matrix.m00()) + Math.max(0.0F, matrix.m10()));
            int i3 = (int)Math.ceil(matrix.m21() + Math.max(0.0F, matrix.m01()) + Math.max(0.0F, matrix.m11()));
            ScreenRectangle screenRectangle = new ScreenRectangle(obj, i, i2 - obj, i3 - i);
            ScreenRectangle screenRectangle3 = screenRectangle2 == null ? screenRectangle : screenRectangle.intersection(screenRectangle2);
            return screenRectangle3 != null && !check340(screenRectangle3) ? screenRectangle3 : null;
        } else {
            return null;
        }
    }

    private static ScreenRectangle resolveScreenRectangle4(Matrix3x2f matrix, int i, int i2) {
        ScreenRectangle obj = i > 0 && i2 > 0 ? resolveScreenRectangle3(matrix, new ScreenRectangle(0, 0, i, i2)) : null;
        return obj == null ? new ScreenRectangle(0, 0, 0, 0) : obj;
    }

    private static boolean check340(ScreenRectangle screenRectangle) {
        return screenRectangle != null && (screenRectangle.width() <= 0 || screenRectangle.height() <= 0);
    }

    public void logo(GuiGraphicsExtractor graphics, float f, float f2, float f3, int i) {
        if (!(f3 <= 0.0F) && i > 0) {
            this.render188(graphics, f, f2, f3, blendColor25(i) << 24 | ThemeManager.INSTANCE.primaryColor() & 16777215);
        }
    }

    private void render188(GuiGraphicsExtractor graphics, float f, float f2, float f3, int i) {
        IconRenderer.INSTANCE.draw(graphics, IconRenderer.Set.CLIENT_2, 71, f, f2, f3, this.blendColor26(i));
    }

    public void render187(
        GuiGraphicsExtractor graphics, Identifier id, float f, float f2, float f3, float f4, float f5, float f6, float f7, float f8, int i
    ) {
        if (!(f3 <= 0.0F) && !(f4 <= 0.0F) && i >>> 24 != 0 && !check340(this.screenRectangle1)) {
            Matrix3x2f obj = new Matrix3x2f(graphics.pose()).translate(f, f2).scale(f3, f4);
            ScreenRectangle screenRectangle = resolveScreenRectangle3(obj, this.screenRectangle1);
            if (screenRectangle != null) {
                TextureSetup obj2 = TextureSetup.singleTexture(
                    Minecraft.getInstance().getTextureManager().getTexture(id).getTextureView(),
                    RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR)
                );
                ((GuiGraphicsExtractorAccessor)graphics)
                    .veylance$getGuiRenderState()
                    .addGuiElement(new BlitRenderState(renderPipeline25, obj2, obj, 0, 0, 1, 1, f5, f6, f7, f8, this.blendColor26(i), this.screenRectangle1, screenRectangle));
            }
        }
    }

    private static boolean isMusicArtwork(Identifier id) {
        String path = id.getPath();
        return path.startsWith("music/") || path.startsWith("hud/media_cover");
    }

    public void render190(
        GuiGraphicsExtractor graphics,
        Identifier id,
        float f,
        float f2,
        float f3,
        float f4,
        float f5,
        float f6,
        float f7,
        float f8,
        float f9,
        int i,
        boolean flag
    ) {
        if (!(f3 <= 0.0F) && !(f4 <= 0.0F) && i >>> 24 != 0 && !check340(this.screenRectangle1)) {
            float obj = (float)Math.hypot(graphics.pose().m00(), graphics.pose().m01()) * Minecraft.getInstance().getWindow().getGuiScale();
            Matrix3x2f matrix = new Matrix3x2f(graphics.pose()).translate(f, f2).scale(f3, f4);
            ScreenRectangle screenRectangle = resolveScreenRectangle3(matrix, this.screenRectangle1);
            if (screenRectangle != null) {
                TextureSetup obj2 = TextureSetup.singleTexture(
                    Minecraft.getInstance().getTextureManager().getTexture(id).getTextureView(),
                    RenderSystem.getSamplerCache().getClampToEdge(flag ? FilterMode.NEAREST : FilterMode.LINEAR)
                );
                ((GuiGraphicsExtractorAccessor)graphics)
                    .veylance$getGuiRenderState()
                    .addGuiElement(
                        new GuiShapeRenderer.ImageQuad(
                            obj2,
                            matrix,
                            f6,
                            f7,
                            f8,
                            f9,
                            this.blendColor26(i),
                            (isMusicArtwork(id) && !flag ? -1 : 1)
                                * Math.max(1, Math.min(32000, Math.round(Math.max(0.0F, f5) * obj * 16.0F))),
                            this.screenRectangle1,
                            screenRectangle
                        )
                    );
            }
        }
    }

    public boolean check342(GuiGraphicsExtractor graphics, float f, float f2, float f3, float f4, float f5, int i) {
        if (!(f3 <= 0.0F) && !(f4 <= 0.0F) && i >>> 24 != 0 && !check340(this.screenRectangle1)) {
            RenderTarget obj = Minecraft.getInstance().gameRenderer.mainRenderTarget();
            TextureSetup textureSetup = this.uiFrameCopy.prepare(obj);
            if (textureSetup == null) {
                return false;
            }

            float obj2 = (float)Math.hypot(graphics.pose().m00(), graphics.pose().m01()) * Minecraft.getInstance().getWindow().getGuiScale();
            Matrix3x2f matrix = new Matrix3x2f(graphics.pose()).translate(f, f2).scale(f3, f4);
            ScreenRectangle screenRectangle = resolveScreenRectangle3(matrix, this.screenRectangle1);
            if (screenRectangle == null) {
                return false;
            }

            float obj3 = (float)obj.width / obj.height;
            float f6 = f3 / f4;
            float f7 = 0.0F;
            float f8 = 1.0F;
            float f9 = 0.0F;
            float f10 = 1.0F;
            if (obj3 > f6) {
                f7 = (1.0F - f6 / obj3) / 2.0F;
                f8 = 1.0F - f7;
            } else {
                f9 = (1.0F - obj3 / f6) / 2.0F;
                f10 = 1.0F - f9;
            }

            this.enabled494 = true;
            ((GuiGraphicsExtractorAccessor)graphics)
                .veylance$getGuiRenderState()
                .addGuiElement(
                    new GuiShapeRenderer.ImageQuad(
                        textureSetup,
                        matrix,
                        f7,
                        f8,
                        1.0F - f9,
                        1.0F - f10,
                        this.blendColor26(i),
                        Math.min(32000, Math.round(Math.max(0.0F, f5) * obj2 * 16.0F)),
                        this.screenRectangle1,
                        screenRectangle
                    )
                );
            return true;
        } else {
            return false;
        }
    }

    public void outline(GuiGraphicsExtractor graphics, float f, float f2, float f3, float f4, float f5, int i, float f6) {
        float obj = (float)Math.hypot(graphics.pose().m00(), graphics.pose().m01()) * Minecraft.getInstance().getWindow().getGuiScale();
        this.render186(graphics, f, f2, f3, f4, f5, i, 700 + Math.max(1, Math.min(299, Math.round(Math.max(1.25F, f6 * obj) * 16.0F))));
    }

    public void dot(GuiGraphicsExtractor graphics, float f, float f2, float f3, int i) {
        if (!(f3 <= 0.0F) && i >>> 24 != 0 && !check340(this.screenRectangle1)) {
            Matrix3x2f obj = new Matrix3x2f(graphics.pose()).translate(f, f2).scale(f3, f3);
            ScreenRectangle screenRectangle = resolveScreenRectangle3(obj, this.screenRectangle1);
            if (screenRectangle != null) {
                this.draw38();
                ((GuiGraphicsExtractorAccessor)graphics)
                    .veylance$getGuiRenderState()
                    .addGuiElement(new BlitRenderState(renderPipeline25, this.textureSetup1, obj, 0, 0, 1, 1, 0.0F, 1.0F, 0.0F, 1.0F, this.blendColor26(i), this.screenRectangle1, screenRectangle));
            }
        }
    }

    public void icon(GuiGraphicsExtractor graphics, String str, float f, float f2, float f3, int i) {
        if (!(f3 <= 0.0F) && i >>> 24 != 0 && !check340(this.screenRectangle1)) {
            if (!"hud-logo".equals(str) && !"gui-logo".equals(str) && !"logo".equals(str)) {
                if (!IconRenderer.INSTANCE.draw(graphics, str, f, f2, f3, this.blendColor26(i))) {
                    this.render183(graphics, str, f, f2, f3, this.blendColor26(i), this.screenRectangle1);
                }
            } else {
                this.render188(graphics, f, f2, f3, i);
            }
        }
    }

    public void render194(GuiGraphicsExtractor graphics, String str, float f, float f2, float f3, int i, ScreenRectangle screenRectangle) {
        if (!(f3 <= 0.0F) && i >>> 24 != 0 && !check340(screenRectangle)) {
            this.render183(graphics, str, f, f2, f3, i, screenRectangle);
        }
    }

    private void render183(GuiGraphicsExtractor graphics, String str, float f, float f2, float f3, int i, ScreenRectangle screenRectangle) {
        float[] obj = invoke15(graphics, f, f2, f3, true);
        f = obj[0];
        f2 = obj[1];
        f3 = obj[2];
        Matrix3x2f matrix = new Matrix3x2f(graphics.pose()).translate(f, f2).scale(f3, f3);
        ScreenRectangle screenRectangle2 = resolveScreenRectangle3(matrix, screenRectangle);
        if (screenRectangle2 != null) {
            this.draw39();
            GuiShapeRenderer.IconRegion[] iconRegionArr = (GuiShapeRenderer.IconRegion[])this.table114.get(str);
            if (iconRegionArr != null) {
                GuiShapeRenderer.IconRegion obj2 = iconRegionArr[0];
                float f4 = f3 * (float)Math.hypot(graphics.pose().m00(), graphics.pose().m01()) * Minecraft.getInstance().getWindow().getGuiScale();
                GuiShapeRenderer.IconRegion iconRegion = iconRegionArr[0];
                GuiShapeRenderer.IconRegion iconRegion3 = null;

                for (GuiShapeRenderer.IconRegion iconRegion2 : iconRegionArr) {
                    if (GuiShapeRenderer.IconRegion.readSize(iconRegion2) > GuiShapeRenderer.IconRegion.readSize(iconRegion)) {
                        iconRegion = iconRegion2;
                    }

                    if (GuiShapeRenderer.IconRegion.readSize(iconRegion2) + 0.01F >= f4
                        && (iconRegion3 == null || GuiShapeRenderer.IconRegion.readSize(iconRegion2) < GuiShapeRenderer.IconRegion.readSize(iconRegion3))) {
                        iconRegion3 = iconRegion2;
                    }
                }

                if (iconRegion3 == null) {
                    iconRegion3 = iconRegion;
                }

                ((GuiGraphicsExtractorAccessor)graphics)
                    .veylance$getGuiRenderState()
                    .addGuiElement(
                        new BlitRenderState(
                            renderPipeline25,
                            this.textureSetup3,
                            matrix,
                            0,
                            0,
                            1,
                            1,
                            GuiShapeRenderer.IconRegion.readX4(iconRegion3) / this.ratio1717,
                            (GuiShapeRenderer.IconRegion.readX4(iconRegion3) + GuiShapeRenderer.IconRegion.readSize(iconRegion3)) / this.ratio1717,
                            GuiShapeRenderer.IconRegion.readY5(iconRegion3) / this.ratio1718,
                            (GuiShapeRenderer.IconRegion.readY5(iconRegion3) + GuiShapeRenderer.IconRegion.readSize(iconRegion3)) / this.ratio1718,
                            i,
                            screenRectangle,
                            screenRectangle2
                        )
                    );
            }
        }
    }

    public void text(GuiGraphicsExtractor graphics, FontRenderer.Face face, String str, float f, float f2, float f3, int i) {
        FontRenderer.INSTANCE.draw(graphics, face, str, f, f2, f3, this.blendColor26(i));
    }

    public void icon(GuiGraphicsExtractor graphics, IconRenderer.Set set, int i, float f, float f2, float f3, int i2) {
        IconRenderer.INSTANCE.draw(graphics, set, i, f, f2, f3, this.blendColor26(i2));
    }

    public void reset52() {
        if (this.gpuTextureView21 != null) {
            this.gpuTextureView21.close();
            this.gpuTextureView21 = null;
        }

        if (this.gpuTexture19 != null) {
            this.gpuTexture19.close();
            this.gpuTexture19 = null;
        }

        this.textureSetup3 = null;
        this.table114.clear();
        this.uiBackdropBlur.close();
        this.textureSetup4 = null;
        this.enabled492 = false;
        this.uiFrameCopy.close();
        this.enabled494 = false;
        if (this.gpuTextureView20 != null) {
            this.gpuTextureView20.close();
            this.gpuTextureView20 = null;
        }

        if (this.gpuTexture18 != null) {
            this.gpuTexture18.close();
            this.gpuTexture18 = null;
        }

        this.textureSetup1 = null;
    }

    private void draw38() {
        if (this.gpuTexture18 == null || this.gpuTexture18.isClosed()) {
            try (InputStream inputStream = GuiShapeRenderer.class.getResourceAsStream("/assets/veylance/textures/gui/dot.png")) {
                if (inputStream == null) {
                    throw Exceptions.rethrow(new IOException("Missing Veylance dot texture"));
                }

                try (NativeImage nativeImage = NativeImage.read(inputStream)) {
                    this.gpuTexture18 = RenderSystem.getDevice().createTexture("Veylance dot", 5, GpuFormat.RGBA8_UNORM, nativeImage.getWidth(), nativeImage.getHeight(), 1, 1);
                    RenderSystem.getDevice().createCommandEncoder().writeToTexture(this.gpuTexture18, nativeImage);
                    this.gpuTextureView20 = RenderSystem.getDevice().createTextureView(this.gpuTexture18);
                    this.textureSetup1 = TextureSetup.singleTexture(this.gpuTextureView20, RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR));
                }
            } catch (Throwable failure) {
                if (failure instanceof IOException ioEx) {
                    throw new IllegalStateException("Failed to load Veylance dot", ioEx);
                }

                throw Exceptions.rethrow(failure);
            }
        }

    }

    private void draw39() {
        if (this.gpuTexture19 == null || this.gpuTexture19.isClosed()) {
            try (
                InputStream inputStream = GuiShapeRenderer.class.getResourceAsStream("/assets/veylance/textures/gui/atlas.json");
                InputStream inputStream2 = GuiShapeRenderer.class.getResourceAsStream("/assets/veylance/textures/gui/atlas.png");
            ) {
                if (inputStream == null || inputStream2 == null) {
                    throw Exceptions.rethrow(new IOException("Missing icon atlas"));
                }

                JsonObject asJsonObject = JsonParser.parseReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8))
                    .getAsJsonObject()
                    .getAsJsonObject("icons");

                for (String str : asJsonObject.keySet()) {
                    JsonArray asJsonArray = asJsonObject.getAsJsonArray(str);
                    GuiShapeRenderer.IconRegion[] iconRegionArr = new GuiShapeRenderer.IconRegion[asJsonArray.size()];

                    for (int i = 0; i < asJsonArray.size(); i++) {
                        JsonArray asJsonArray2 = asJsonArray.get(i).getAsJsonArray();
                        iconRegionArr[i] = new GuiShapeRenderer.IconRegion(
                            asJsonArray2.get(0).getAsInt(), asJsonArray2.get(1).getAsInt(), asJsonArray2.get(2).getAsInt()
                        );
                    }

                    this.table114.put(str, iconRegionArr);
                }

                try (NativeImage nativeImage = NativeImage.read(inputStream2)) {
                    this.ratio1717 = nativeImage.getWidth();
                    this.ratio1718 = nativeImage.getHeight();
                    this.gpuTexture19 = RenderSystem.getDevice().createTexture("UI icons", 5, GpuFormat.RGBA8_UNORM, nativeImage.getWidth(), nativeImage.getHeight(), 1, 1);
                    RenderSystem.getDevice().createCommandEncoder().writeToTexture(this.gpuTexture19, nativeImage);
                    this.gpuTextureView21 = RenderSystem.getDevice().createTextureView(this.gpuTexture19);
                    this.textureSetup3 = TextureSetup.singleTexture(this.gpuTextureView21, RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR));
                }
            } catch (Throwable failure) {
                if (failure instanceof IOException ioEx) {
                    throw new IllegalStateException("Failed to load UI icons", ioEx);
                }

                throw Exceptions.rethrow(failure);
            }
        }

    }

    public static float[] compute249(GuiGraphicsExtractor graphics, float f, float f2, float f3) {
        return invoke15(graphics, f, f2, f3, false);
    }

    public static float[] invoke15(GuiGraphicsExtractor graphics, float f, float f2, float f3, boolean flag) {
        Matrix3x2fStack obj = graphics.pose();
        if (!(Math.abs(obj.m01()) > 1.0E-4F) && !(Math.abs(obj.m10()) > 1.0E-4F)) {
            float guiScale = Minecraft.getInstance().getWindow().getGuiScale();
            float f4 = obj.m00() * guiScale;
            float f5 = obj.m11() * guiScale;
            if (!(f4 <= 0.0F) && !(f5 <= 0.0F)) {
                float obj2 = Math.max(1, Math.round(f3 * f4));
                float f6 = (obj.m00() * (f + f3 * 0.5F) + obj.m20()) * guiScale;
                float f7 = (obj.m11() * (f2 + f3 * 0.5F) + obj.m21()) * guiScale;
                float f8 = f6 - obj2 * 0.5F;
                float f9 = f7 - obj2 * 0.5F;
                if (flag) {
                    f8 = Math.round(f8);
                    f9 = Math.round(f9);
                }

                return new float[]{(f8 / guiScale - obj.m20()) / obj.m00(), (f9 / guiScale - obj.m21()) / obj.m11(), obj2 / f4};
            } else {
                return new float[]{f, f2, f3};
            }
        } else {
            return new float[]{f, f2, f3};
        }
    }

    private static boolean check343(GuiShapeRenderer.Style style) {
        return switch (style) {
            case BACKGROUND, GUI_GLASS, SLOT_GLASS, HOTBAR_GLASS, KEY_GLASS -> true;
            default -> false;
        };
    }

    private boolean check341() {
        this.textureSetup4 = this.uiBackdropBlur.prepare(Minecraft.getInstance().gameRenderer.mainRenderTarget());
        return this.textureSetup4 != null;
    }

    private static int blendColor25(int i) {
        return Math.max(0, Math.min(255, i));
    }

    private int blendColor26(int i) {
        return blendColor25(Math.round((i >>> 24) * this.ratio1719)) << 24 | i & 16777215;
    }

    public static RenderPipeline readValue962() {
        return renderPipeline28;
    }

    public static RenderPipeline readValue1006() {
        return renderPipeline26;
    }

    static {
        GuiShapeRenderer instance = new GuiShapeRenderer();
        INSTANCE = instance;
        Builder builder2 = RenderPipeline.builder();
        Identifier id = Identifier.fromNamespaceAndPath("veylance", "pipeline/ui_shape");
        Builder builder3 = builder2.withLocation(id);
        Identifier id2 = Identifier.fromNamespaceAndPath("veylance", "core/ui_shape");
        Builder builder4 = builder3.withVertexShader(id2);
        Identifier id3 = Identifier.fromNamespaceAndPath("veylance", "core/ui_shape");
        Builder builder5 = builder4.withFragmentShader(id3);
        BindGroupLayout projection = BindGroupLayouts.PROJECTION;
        Builder builder6 = builder5.withBindGroupLayout(projection);
        BindGroupLayout dynamicTransforms = BindGroupLayouts.DYNAMIC_TRANSFORMS;
        Builder builder7 = builder6.withBindGroupLayout(dynamicTransforms);
        BlendFunction translucent = BlendFunction.TRANSLUCENT;
        ColorTargetState colorTargetState = new ColorTargetState(translucent);
        Builder builder8 = builder7.withColorTargetState(colorTargetState);
        CompareOp alwaysPass = CompareOp.ALWAYS_PASS;
        DepthStencilState depthStencilState = new DepthStencilState(alwaysPass, false);
        Builder builder9 = builder8.withDepthStencilState(depthStencilState);
        VertexFormat positionTexColor = DefaultVertexFormat.POSITION_TEX_COLOR;
        Builder builder10 = builder9.withVertexBinding(0, positionTexColor);
        PrimitiveTopology quads = PrimitiveTopology.QUADS;
        RenderPipeline renderPipeline = builder10.withPrimitiveTopology(quads).build();
        renderPipeline24 = renderPipeline;
        Builder builder11 = RenderPipeline.builder();
        Identifier id4 = Identifier.fromNamespaceAndPath("veylance", "pipeline/ui_image");
        Builder builder12 = builder11.withLocation(id4);
        Identifier id5 = Identifier.fromNamespaceAndPath("veylance", "core/ui_image");
        Builder builder13 = builder12.withVertexShader(id5);
        Identifier id6 = Identifier.fromNamespaceAndPath("veylance", "core/ui_image");
        Builder builder14 = builder13.withFragmentShader(id6);
        BindGroupLayout projection2 = BindGroupLayouts.PROJECTION;
        Builder builder15 = builder14.withBindGroupLayout(projection2);
        BindGroupLayout dynamicTransforms2 = BindGroupLayouts.DYNAMIC_TRANSFORMS;
        Builder builder16 = builder15.withBindGroupLayout(dynamicTransforms2);
        BindGroupLayout sampleR0 = BindGroupLayouts.SAMPLER0;
        Builder builder17 = builder16.withBindGroupLayout(sampleR0);
        BlendFunction translucent2 = BlendFunction.TRANSLUCENT;
        ColorTargetState colorTargetState2 = new ColorTargetState(translucent2);
        Builder builder18 = builder17.withColorTargetState(colorTargetState2);
        CompareOp alwaysPass2 = CompareOp.ALWAYS_PASS;
        DepthStencilState depthStencilState2 = new DepthStencilState(alwaysPass2, false);
        Builder builder19 = builder18.withDepthStencilState(depthStencilState2);
        VertexFormat positionTexColor2 = DefaultVertexFormat.POSITION_TEX_COLOR;
        Builder builder20 = builder19.withVertexBinding(0, positionTexColor2);
        PrimitiveTopology quads2 = PrimitiveTopology.QUADS;
        RenderPipeline renderPipeline2 = builder20.withPrimitiveTopology(quads2).build();
        renderPipeline25 = renderPipeline2;
        Builder builder21 = RenderPipeline.builder();
        Identifier id7 = Identifier.fromNamespaceAndPath("veylance", "pipeline/ui_image_rounded");
        Builder builder22 = builder21.withLocation(id7);
        Identifier id8 = Identifier.fromNamespaceAndPath("veylance", "core/ui_image_rounded");
        Builder builder23 = builder22.withVertexShader(id8);
        Identifier id9 = Identifier.fromNamespaceAndPath("veylance", "core/ui_image_rounded");
        Builder builder24 = builder23.withFragmentShader(id9);
        BindGroupLayout projection3 = BindGroupLayouts.PROJECTION;
        Builder builder25 = builder24.withBindGroupLayout(projection3);
        BindGroupLayout dynamicTransforms3 = BindGroupLayouts.DYNAMIC_TRANSFORMS;
        Builder builder26 = builder25.withBindGroupLayout(dynamicTransforms3);
        BindGroupLayout sampleR02 = BindGroupLayouts.SAMPLER0;
        Builder builder27 = builder26.withBindGroupLayout(sampleR02);
        BlendFunction translucent3 = BlendFunction.TRANSLUCENT;
        ColorTargetState colorTargetState3 = new ColorTargetState(translucent3);
        Builder builder28 = builder27.withColorTargetState(colorTargetState3);
        CompareOp alwaysPass3 = CompareOp.ALWAYS_PASS;
        DepthStencilState depthStencilState3 = new DepthStencilState(alwaysPass3, false);
        Builder builder29 = builder28.withDepthStencilState(depthStencilState3);
        VertexFormat positionColorTexLightmap = DefaultVertexFormat.POSITION_COLOR_TEX_LIGHTMAP;
        Builder builder30 = builder29.withVertexBinding(0, positionColorTexLightmap);
        PrimitiveTopology quads3 = PrimitiveTopology.QUADS;
        RenderPipeline renderPipeline3 = builder30.withPrimitiveTopology(quads3).build();
        renderPipeline26 = renderPipeline3;
        Builder builder31 = RenderPipeline.builder();
        Identifier id10 = Identifier.fromNamespaceAndPath("veylance", "pipeline/ui_glass");
        Builder builder32 = builder31.withLocation(id10);
        Identifier id11 = Identifier.fromNamespaceAndPath("veylance", "core/ui_shape");
        Builder builder33 = builder32.withVertexShader(id11);
        Identifier id12 = Identifier.fromNamespaceAndPath("veylance", "core/ui_glass");
        Builder builder34 = builder33.withFragmentShader(id12);
        BindGroupLayout projection4 = BindGroupLayouts.PROJECTION;
        Builder builder35 = builder34.withBindGroupLayout(projection4);
        BindGroupLayout dynamicTransforms4 = BindGroupLayouts.DYNAMIC_TRANSFORMS;
        Builder builder36 = builder35.withBindGroupLayout(dynamicTransforms4);
        BindGroupLayout sampleR03 = BindGroupLayouts.SAMPLER0;
        Builder builder37 = builder36.withBindGroupLayout(sampleR03);
        BlendFunction translucent4 = BlendFunction.TRANSLUCENT;
        ColorTargetState colorTargetState4 = new ColorTargetState(translucent4);
        Builder builder38 = builder37.withColorTargetState(colorTargetState4);
        CompareOp alwaysPass4 = CompareOp.ALWAYS_PASS;
        DepthStencilState depthStencilState4 = new DepthStencilState(alwaysPass4, false);
        Builder builder39 = builder38.withDepthStencilState(depthStencilState4);
        VertexFormat positionTexColor3 = DefaultVertexFormat.POSITION_TEX_COLOR;
        Builder builder40 = builder39.withVertexBinding(0, positionTexColor3);
        PrimitiveTopology quads4 = PrimitiveTopology.QUADS;
        RenderPipeline renderPipeline4 = builder40.withPrimitiveTopology(quads4).build();
        renderPipeline27 = renderPipeline4;
        Builder builder41 = RenderPipeline.builder();
        Identifier id13 = Identifier.fromNamespaceAndPath("veylance", "pipeline/ui_color");
        Builder builder42 = builder41.withLocation(id13);
        Identifier id14 = Identifier.fromNamespaceAndPath("veylance", "core/ui_color");
        Builder builder43 = builder42.withVertexShader(id14);
        Identifier id15 = Identifier.fromNamespaceAndPath("veylance", "core/ui_color");
        Builder builder44 = builder43.withFragmentShader(id15);
        BindGroupLayout projection5 = BindGroupLayouts.PROJECTION;
        Builder builder45 = builder44.withBindGroupLayout(projection5);
        BindGroupLayout dynamicTransforms5 = BindGroupLayouts.DYNAMIC_TRANSFORMS;
        Builder builder46 = builder45.withBindGroupLayout(dynamicTransforms5);
        BlendFunction translucent5 = BlendFunction.TRANSLUCENT;
        ColorTargetState colorTargetState5 = new ColorTargetState(translucent5);
        Builder builder47 = builder46.withColorTargetState(colorTargetState5);
        CompareOp alwaysPass5 = CompareOp.ALWAYS_PASS;
        DepthStencilState depthStencilState5 = new DepthStencilState(alwaysPass5, false);
        Builder builder48 = builder47.withDepthStencilState(depthStencilState5);
        VertexFormat positionColorTexLightmap2 = DefaultVertexFormat.POSITION_COLOR_TEX_LIGHTMAP;
        Builder builder49 = builder48.withVertexBinding(0, positionColorTexLightmap2);
        PrimitiveTopology quads5 = PrimitiveTopology.QUADS;
        RenderPipeline renderPipeline5 = builder49.withPrimitiveTopology(quads5).build();
        renderPipeline28 = renderPipeline5;
    }

    public record ColorQuad(
        Matrix3x2f pose, int color, int right, int radius, int mode, float ex, float ey, ScreenRectangle scissorArea, ScreenRectangle bounds
    ) implements GuiElementRenderState {
        @Override
        public RenderPipeline pipeline() {
            return GuiShapeRenderer.readValue962();
        }

        @Override
        public TextureSetup textureSetup() {
            return TextureSetup.noTexture();
        }

        @Override
        public void buildVertices(VertexConsumer vertexConsumer) {
            this.vertex(vertexConsumer, -this.ex, -this.ey);
            this.vertex(vertexConsumer, -this.ex, 1.0F + this.ey);
            this.vertex(vertexConsumer, 1.0F + this.ex, 1.0F + this.ey);
            this.vertex(vertexConsumer, 1.0F + this.ex, -this.ey);
        }

        private void vertex(VertexConsumer vertexConsumer, float f, float f2) {
            vertexConsumer.addVertexWith2DPose(this.pose, f, f2).setColor(f > 0.5F ? this.right : this.color).setUv(f, f2).setUv2(this.radius, this.mode);
        }

        @Override
        public final String toString() {
            return RecordSupport.toString(
                this,
                GuiShapeRenderer.ColorQuad.class,
                "pose;color;right;radius;mode;ex;ey;scissorArea;bounds",
                "1:pose\n1:color\n1:right\n1:radius\n1:mode\n1:ex\n1:ey\n1:scissorArea\n1:bounds"
            );
        }

        @Override
        public final int hashCode() {
            return RecordSupport.hashCode(
                this,
                GuiShapeRenderer.ColorQuad.class,
                "pose;color;right;radius;mode;ex;ey;scissorArea;bounds",
                "1:pose\n1:color\n1:right\n1:radius\n1:mode\n1:ex\n1:ey\n1:scissorArea\n1:bounds"
            );
        }

        @Override
        public final boolean equals(Object obj) {
            return RecordSupport.equals(
                this,
                obj,
                GuiShapeRenderer.ColorQuad.class,
                "pose;color;right;radius;mode;ex;ey;scissorArea;bounds",
                "1:pose\n1:color\n1:right\n1:radius\n1:mode\n1:ex\n1:ey\n1:scissorArea\n1:bounds"
            );
        }
    }

    public record ColorQuadRun(GuiShapeRenderer.ColorQuad[] quads, int count, ScreenRectangle scissorArea, ScreenRectangle bounds)
        implements GuiElementRenderState {
        @Override
        public RenderPipeline pipeline() {
            return GuiShapeRenderer.readValue962();
        }

        @Override
        public TextureSetup textureSetup() {
            return TextureSetup.noTexture();
        }

        @Override
        public void buildVertices(VertexConsumer vertexConsumer) {
            for (int i = 0; i < this.count; i++) {
                this.quads[i].buildVertices(vertexConsumer);
            }
        }

        @Override
        public final String toString() {
            return RecordSupport.toString(
                this, GuiShapeRenderer.ColorQuadRun.class, "quads;count;scissorArea;bounds", "1:quads\n1:count\n1:scissorArea\n1:bounds"
            );
        }

        @Override
        public final int hashCode() {
            return RecordSupport.hashCode(
                this, GuiShapeRenderer.ColorQuadRun.class, "quads;count;scissorArea;bounds", "1:quads\n1:count\n1:scissorArea\n1:bounds"
            );
        }

        @Override
        public final boolean equals(Object obj) {
            return RecordSupport.equals(
                this, obj, GuiShapeRenderer.ColorQuadRun.class, "quads;count;scissorArea;bounds", "1:quads\n1:count\n1:scissorArea\n1:bounds"
            );
        }
    }

    public record IconRegion(int x, int y, int size) {
        @Override
        public final String toString() {
            return RecordSupport.toString(this, GuiShapeRenderer.IconRegion.class, "x;y;size", "1:x\n1:y\n1:size");
        }

        @Override
        public final int hashCode() {
            return RecordSupport.hashCode(this, GuiShapeRenderer.IconRegion.class, "x;y;size", "1:x\n1:y\n1:size");
        }

        @Override
        public final boolean equals(Object obj) {
            return RecordSupport.equals(this, obj, GuiShapeRenderer.IconRegion.class, "x;y;size", "1:x\n1:y\n1:size");
        }

        public static int readSize(GuiShapeRenderer.IconRegion iconRegion) {
            return iconRegion.size;
        }

        public static int readX4(GuiShapeRenderer.IconRegion iconRegion) {
            return iconRegion.x;
        }

        public static int readY5(GuiShapeRenderer.IconRegion iconRegion) {
            return iconRegion.y;
        }
    }

    public record ImageQuad(
        TextureSetup textureSetup,
        Matrix3x2f pose,
        float u0,
        float u1,
        float v0,
        float v1,
        int color,
        int radius,
        ScreenRectangle scissorArea,
        ScreenRectangle bounds
    ) implements GuiElementRenderState {
        @Override
        public RenderPipeline pipeline() {
            return GuiShapeRenderer.readValue1006();
        }

        @Override
        public void buildVertices(VertexConsumer vertexConsumer) {
            this.vertex(vertexConsumer, 0.0F, 0.0F, this.u0, this.v0, 0);
            this.vertex(vertexConsumer, 0.0F, 1.0F, this.u0, this.v1, 2);
            this.vertex(vertexConsumer, 1.0F, 1.0F, this.u1, this.v1, 3);
            this.vertex(vertexConsumer, 1.0F, 0.0F, this.u1, this.v0, 1);
        }

        private void vertex(VertexConsumer vertexConsumer, float f, float f2, float f3, float f4, int i) {
            vertexConsumer.addVertexWith2DPose(this.pose, f, f2).setColor(this.color).setUv(f3, f4).setUv2(Math.abs(this.radius), i | (this.radius < 0 ? 4 : 0));
        }

        @Override
        public final String toString() {
            return RecordSupport.toString(
                this,
                GuiShapeRenderer.ImageQuad.class,
                "textureSetup;pose;u0;u1;v0;v1;color;radius;scissorArea;bounds",
                "1:textureSetup\n1:pose\n1:u0\n1:u1\n1:v0\n1:v1\n1:color\n1:radius\n1:scissorArea\n1:bounds"
            );
        }

        @Override
        public final int hashCode() {
            return RecordSupport.hashCode(
                this,
                GuiShapeRenderer.ImageQuad.class,
                "textureSetup;pose;u0;u1;v0;v1;color;radius;scissorArea;bounds",
                "1:textureSetup\n1:pose\n1:u0\n1:u1\n1:v0\n1:v1\n1:color\n1:radius\n1:scissorArea\n1:bounds"
            );
        }

        @Override
        public final boolean equals(Object obj) {
            return RecordSupport.equals(
                this,
                obj,
                GuiShapeRenderer.ImageQuad.class,
                "textureSetup;pose;u0;u1;v0;v1;color;radius;scissorArea;bounds",
                "1:textureSetup\n1:pose\n1:u0\n1:u1\n1:v0\n1:v1\n1:color\n1:radius\n1:scissorArea\n1:bounds"
            );
        }
    }

    public enum Style {
        BACKGROUND(0),
        SIDEBAR(1),
        PANEL(2),
        ROW(3),
        ROW_HOVER(4),
        ACCENT(5),
        ACCENT_DIM(6),
        MENU_BACKGROUND(7),
        BLUE_PANEL(8),
        ACCENT_DARK(9),
        HUD_BACKGROUND(10),
        HUD_ROW(11),
        TEXT_FIELD(12),
        SHADOW(13),
        HUD_GLASS(14),
        SLOT(15),
        CHIP(16),
        RING(17),
        OUTLINE(18),
        GUI_GLASS(19),
        SLOT_GLASS(20),
        HOTBAR_GLASS(21),
        KEY_GLASS(22);

        private final int count1266;

        Style(int i) {
            this.count1266 = i;
        }

        private static GuiShapeRenderer.Style[] $values() {
            return new GuiShapeRenderer.Style[]{
                BACKGROUND,
                SIDEBAR,
                PANEL,
                ROW,
                ROW_HOVER,
                ACCENT,
                ACCENT_DIM,
                MENU_BACKGROUND,
                BLUE_PANEL,
                ACCENT_DARK,
                HUD_BACKGROUND,
                HUD_ROW,
                TEXT_FIELD,
                SHADOW,
                HUD_GLASS,
                SLOT,
                CHIP,
                RING,
                OUTLINE,
                GUI_GLASS,
                SLOT_GLASS,
                HOTBAR_GLASS,
                KEY_GLASS
            };
        }

        public static int readValue972(GuiShapeRenderer.Style style) {
            return style.count1266;
        }
    }
}
