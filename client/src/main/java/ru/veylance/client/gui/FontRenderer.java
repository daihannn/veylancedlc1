package ru.veylance.client.gui;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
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
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.function.Function;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.client.renderer.state.gui.GuiElementRenderState;
import net.minecraft.client.renderer.state.gui.GuiRenderState;
import net.minecraft.resources.Identifier;
import org.joml.Matrix3x2f;
import org.joml.Matrix3x2fStack;
import ru.veylance.mixin.GuiGraphicsExtractorAccessor;
import ru.veylance.client.util.RecordSupport;
import ru.veylance.client.util.Exceptions;

public final class FontRenderer {
    public static final FontRenderer INSTANCE;
    private static final RenderPipeline textPipeline;
    private final FontRenderer.FontData[] fontsByFace = new FontRenderer.FontData[FontRenderer.Face.values().length];
    private final Map widthCacheByFace = new EnumMap<>(FontRenderer.Face.class);
    private final int[] clippedBoundsScratch = new int[4];
    private ScreenRectangle scissorArea;
    private static final float vanillaFontScale = 9.6F;
    private static final Map iconFallbacks;
    private static final float fallbackIconSizeScale = 0.92F;
    private static final float fallbackIconAdvanceScale = 0.9F;
    private static final float fallbackIconBaselineOffset = 0.355F;
    private static final FontRenderer.Face[][] fallbackFacesByWeight;
    private final Map fallbackFaceCache = new HashMap();
    private final Map[] glyphMetadataByFace = new Map[FontRenderer.Face.values().length];

    private FontRenderer() {
    }

    public float draw(GuiGraphicsExtractor graphics, FontRenderer.Face face, String text, float x, float y, float fontSize, int argb) {
        return this.drawText(graphics, face, text, x, y, fontSize, argb, Float.NaN, Float.NaN, Float.NaN, Float.NaN, 1.0F);
    }

    public float drawFading(
        GuiGraphicsExtractor graphics, FontRenderer.Face face, String text, float x, float y, float fontSize, int argb, float fadeStart, float fadeEnd
    ) {
        return this.drawText(graphics, face, text, x, y, fontSize, argb, fadeStart, fadeEnd, Float.NaN, Float.NaN, 1.0F);
    }

    public float drawStyled(
        GuiGraphicsExtractor graphics,
        FontRenderer.Face face,
        String text,
        float x,
        float y,
        float fontSize,
        int argb,
        float fadeStart,
        float fadeEnd,
        float dimStart,
        float dimEnd,
        float dimOpacity
    ) {
        return this.drawText(graphics, face, text, x, y, fontSize, argb, fadeStart, fadeEnd, dimStart, dimEnd, dimOpacity);
    }

    private static float snapBaselineToPixel(Matrix3x2f pose, float baseline, float guiScale) {
        if (pose.m01() == 0.0F && pose.m10() == 0.0F && pose.m11() > 0.0F && guiScale > 0.0F) {
            float obj = (pose.m11() * baseline + pose.m21()) * guiScale;
            return Float.isFinite(obj) && !(Math.abs(obj) > 1.0E7F) ? baseline + (Math.round(obj) - obj) / (pose.m11() * guiScale) : baseline;
        } else {
            return baseline;
        }
    }

    private float drawText(
        GuiGraphicsExtractor graphics,
        FontRenderer.Face face,
        String text,
        float x,
        float y,
        float fontSize,
        int argb,
        float fadeStart,
        float fadeEnd,
        float dimStart,
        float dimEnd,
        float dimOpacity
    ) {
        if (!text.isEmpty() && !(fontSize <= 0.0F) && argb >>> 24 != 0) {
            if (isEmptyScissor(this.scissorArea)) {
                return this.width(face, text, fontSize);
            }

            FontRenderer.FontData fontData = this.getFontData(face);
            boolean flag = Float.isFinite(fadeStart) && Float.isFinite(fadeEnd) && fadeEnd > fadeStart;
            boolean flag2 = Float.isFinite(dimStart) && Float.isFinite(dimEnd) && dimEnd > dimStart && Float.isFinite(dimOpacity) && dimOpacity < 1.0F;
            Matrix3x2f matrix = new Matrix3x2f(graphics.pose()).scale(0.015625F, 0.015625F);
            GuiRenderState guiRenderState = ((GuiGraphicsExtractorAccessor)graphics).veylance$getGuiRenderState();
            float f = x;
            float f2 = y;
            float guiScale = Minecraft.getInstance().getWindow().getGuiScale();
            float f3 = snapBaselineToPixel(graphics.pose(), y + (float)(FontRenderer.FontData.readAscender(fontData) * fontSize), guiScale);
            float f4 = 0.0F;
            int i = -1;
            FontRenderer.GlyphRun glyphRun = null;
            int i2 = 0;

            while (i2 < text.length()) {
                int obj = text.codePointAt(i2);
                i2 += Character.charCount(obj);
                if (obj == 10) {
                    f4 = Math.max(f4, f - x);
                    f = x;
                    f2 += (float)(FontRenderer.FontData.readLineHeight(fontData) * fontSize);
                    f3 = snapBaselineToPixel(graphics.pose(), f2 + (float)(FontRenderer.FontData.readAscender(fontData) * fontSize), guiScale);
                    i = -1;
                } else {
                    FontRenderer.Glyph obj2 = (FontRenderer.Glyph)FontRenderer.FontData.readGlyphs(fontData).get(obj);
                    FontRenderer.FontData fontData2 = fontData;
                    if (obj2 == null && obj > 127) {
                        FontRenderer.Face obj3 = this.findFallbackFace(face, obj);
                        if (obj3 != null) {
                            fontData2 = this.getFontData(obj3);
                            obj2 = (FontRenderer.Glyph)FontRenderer.FontData.readGlyphs(fontData2).get(obj);
                        }
                    }

                    String obj5 = obj2 == null ? (String)iconFallbacks.get(obj) : null;
                    if (obj5 != null) {
                        float obj7 = 0.92F * fontSize;
                        float f14 = 0.9F * fontSize;
                        float f16 = f + f14 / 2.0F;
                        float f18 = flag ? Math.max(0.0F, Math.min(1.0F, (fadeEnd - f16) / (fadeEnd - fadeStart))) : 1.0F;
                        if (flag2) {
                            float obj8 = f16 < dimStart ? (dimStart - f16) / 4.0F : (f16 > dimEnd ? (f16 - dimEnd) / 4.0F : 0.0F);
                            float f19 = Math.max(0.0F, Math.min(1.0F, dimOpacity));
                            f18 *= f19 + (1.0F - f19) * Math.min(1.0F, obj8);
                        }

                        int obj9 = Math.round((argb >>> 24) * f18) << 24 | argb & 16777215;
                        glyphRun = flushGlyphRun(guiRenderState, glyphRun);
                        GuiShapeRenderer.INSTANCE
                            .render194(graphics, obj5, f16 - obj7 / 2.0F, f3 - 0.355F * fontSize - obj7 / 2.0F, obj7, obj9, this.scissorArea);
                        f += f14;
                        i = -1;
                    } else if (obj2 == null && obj > 127) {
                        String obj6 = new String(Character.toChars(obj));
                        Font font = Minecraft.getInstance().font;
                        float f15 = fontSize / 9.6F;
                        float f17 = font.width(obj6) * f15;
                        int i10 = Math.round(f * 64.0F);
                        int i11 = Math.round((f3 - 7.0F * f15) * 64.0F);
                        int i12 = Math.round((f + f17) * 64.0F);
                        int i13 = Math.round((f3 + f15) * 64.0F);
                        if (f17 > 0.0F
                            && clipTransformedBounds(matrix, i10, i11, i12, i13, this.scissorArea, this.clippedBoundsScratch)
                            && (!flag || f < fadeEnd)) {
                            float obj10 = f15;
                            float f20 = f;
                            float f21 = f3 - 7.0F * f15;
                            Matrix3x2fStack matrix3x2fStack = graphics.pose();
                            if (matrix3x2fStack.m01() == 0.0F && matrix3x2fStack.m10() == 0.0F && matrix3x2fStack.m00() > 0.0F && matrix3x2fStack.m00() == matrix3x2fStack.m11()) {
                                float obj11 = matrix3x2fStack.m00() * guiScale;
                                obj10 = Math.max(1, Math.round(f15 * obj11)) / obj11;
                                f20 = f + (f17 - font.width(obj6) * obj10) / 2.0F;
                                f21 = f3 - 7.0F * obj10;
                                f20 = (Math.round((matrix3x2fStack.m00() * f20 + matrix3x2fStack.m20()) * guiScale) / guiScale - matrix3x2fStack.m20()) / matrix3x2fStack.m00();
                                f21 = (Math.round((matrix3x2fStack.m11() * f21 + matrix3x2fStack.m21()) * guiScale) / guiScale - matrix3x2fStack.m21()) / matrix3x2fStack.m11();
                            }

                            glyphRun = flushGlyphRun(guiRenderState, glyphRun);
                            graphics.pose().pushMatrix();
                            graphics.pose().translate(f20, f21);
                            graphics.pose().scale(obj10, obj10);
                            graphics.text(font, obj6, 0, 0, argb, false);
                            graphics.pose().popMatrix();
                        }

                        f += f17;
                        i = -1;
                    } else {
                        if (obj2 == null) {
                            obj2 = (FontRenderer.Glyph)FontRenderer.FontData.readGlyphs(fontData).get(63);
                        }

                        if (obj2 != null) {
                            if (fontData2 == fontData) {
                                f += (Float)FontRenderer.FontData.readKerning(fontData).getOrDefault(pairKey(i, obj), 0.0F) * fontSize;
                            }

                            if (FontRenderer.Glyph.readHasImage(obj2)) {
                                int obj4 = Math.round((f + (float)(FontRenderer.Glyph.readLeft(obj2) * fontSize)) * 64.0F);
                                int i3 = Math.round((f3 - (float)(FontRenderer.Glyph.readTop(obj2) * fontSize)) * 64.0F);
                                int i4 = Math.round((f + (float)(FontRenderer.Glyph.readRight(obj2) * fontSize)) * 64.0F);
                                int i5 = Math.round((f3 - (float)(FontRenderer.Glyph.readBottom(obj2) * fontSize)) * 64.0F);
                                float f5 = FontRenderer.Glyph.readAtlasRight(obj2) - FontRenderer.Glyph.readAtlasLeft(obj2);
                                float f6 = FontRenderer.Glyph.readAtlasTop(obj2) - FontRenderer.Glyph.readAtlasBottom(obj2);
                                float f7 = f5 > 8.0F && f6 > 8.0F ? 2.0F : 0.0F;
                                float f8 = f7 * (i4 - obj4) / Math.max(1.0F, f5);
                                float f9 = f7 * (i5 - i3) / Math.max(1.0F, f6);
                                int i6 = Math.round(obj4 + f8);
                                int i8 = Math.round(i4 - f8);
                                int i7 = Math.round(i3 + f9);
                                int i9 = Math.round(i5 - f9);
                                float f10 = (FontRenderer.Glyph.readAtlasLeft(obj2) + f7) / FontRenderer.FontData.readWidth2(fontData2);
                                float f11 = (FontRenderer.Glyph.readAtlasRight(obj2) - f7) / FontRenderer.FontData.readWidth2(fontData2);
                                float f12 = (FontRenderer.FontData.readHeight(fontData2) - FontRenderer.Glyph.readAtlasTop(obj2) + f7)
                                    / FontRenderer.FontData.readHeight(fontData2);
                                float f13 = (FontRenderer.FontData.readHeight(fontData2) - FontRenderer.Glyph.readAtlasBottom(obj2) - f7)
                                    / FontRenderer.FontData.readHeight(fontData2);
                                if (clipTransformedBounds(matrix, i6, i7, i8, i9, this.scissorArea, this.clippedBoundsScratch)
                                    && (!flag || i6 < fadeEnd * 64.0F)) {
                                    if (glyphRun != null && FontRenderer.GlyphRun.readTextureSetup(glyphRun) != FontRenderer.FontData.readSetup(fontData2)) {
                                        glyphRun = flushGlyphRun(guiRenderState, glyphRun);
                                    }

                                    if (glyphRun == null) {
                                        glyphRun = new FontRenderer.GlyphRun(
                                            FontRenderer.FontData.readSetup(fontData2),
                                            matrix,
                                            argb,
                                            flag || flag2,
                                            flag ? fadeStart * 64.0F : Float.NaN,
                                            flag ? fadeEnd * 64.0F : Float.NaN,
                                            flag2 ? dimStart * 64.0F : Float.NaN,
                                            flag2 ? dimEnd * 64.0F : Float.NaN,
                                            Math.max(0.0F, Math.min(1.0F, dimOpacity)),
                                            this.scissorArea,
                                            text.length()
                                        );
                                    }

                                    glyphRun.add(i6, i7, i8, i9, f10, f11, f12, f13, this.clippedBoundsScratch);
                                }
                            }

                            f += (float)(FontRenderer.Glyph.readAdvance(obj2) * fontSize);
                            i = fontData2 == fontData ? obj : -1;
                        }
                    }
                }
            }

            flushGlyphRun(guiRenderState, glyphRun);
            return Math.max(f4, f - x);
        } else {
            return 0.0F;
        }
    }

    private static FontRenderer.GlyphRun flushGlyphRun(GuiRenderState renderState, FontRenderer.GlyphRun glyphRun) {
        if (glyphRun != null) {
            renderState.addGuiElement(glyphRun.seal());
        }

        return null;
    }

    public float width(FontRenderer.Face face, String text, float fontSize) {
        Map obj = (Map)this.widthCacheByFace.computeIfAbsent(face, makeFunction16(this));
        Float f = (Float)obj.get(text);
        if (f != null) {
            return f * fontSize;
        }

        FontRenderer.FontData fontData = this.getFontData(face);
        float f2 = 0.0F;
        float f3 = 0.0F;
        int i = -1;
        int i2 = 0;

        while (i2 < text.length()) {
            int obj2 = text.codePointAt(i2);
            i2 += Character.charCount(obj2);
            if (obj2 == 10) {
                f3 = Math.max(f3, f2);
                f2 = 0.0F;
                i = -1;
            } else {
                FontRenderer.Glyph obj3 = (FontRenderer.Glyph)FontRenderer.FontData.readGlyphs(fontData).get(obj2);
                boolean flag = false;
                if (obj3 == null && obj2 > 127) {
                    FontRenderer.Face obj4 = this.findFallbackFace(face, obj2);
                    if (obj4 != null) {
                        obj3 = (FontRenderer.Glyph)this.getGlyphMetadata(obj4).get(obj2);
                        flag = obj3 != null;
                    }
                }

                if (obj3 == null && iconFallbacks.containsKey(obj2)) {
                    f2 += 0.9F;
                    i = -1;
                } else if (obj3 == null && obj2 > 127) {
                    f2 += Minecraft.getInstance().font.width(new String(Character.toChars(obj2))) / 9.6F;
                    i = -1;
                } else {
                    if (obj3 == null) {
                        obj3 = (FontRenderer.Glyph)FontRenderer.FontData.readGlyphs(fontData).get(63);
                    }

                    if (obj3 != null) {
                        if (!flag) {
                            f2 += (Float)FontRenderer.FontData.readKerning(fontData).getOrDefault(pairKey(i, obj2), 0.0F);
                        }

                        f2 += (float)FontRenderer.Glyph.readAdvance(obj3);
                        i = flag ? -1 : obj2;
                    }
                }
            }
        }

        float obj5 = Math.max(f3, f2);
        obj.put(text, obj5);
        return obj5 * fontSize;
    }

    public void closeFontTextures() {
        this.widthCacheByFace.clear();

        for (int i = 0; i < this.fontsByFace.length; i++) {
            FontRenderer.FontData obj = this.fontsByFace[i];
            if (obj != null) {
                FontRenderer.FontData.readView2(obj).close();
                FontRenderer.FontData.readTexture(obj).close();
                this.fontsByFace[i] = null;
            }
        }
    }

    public float ascender(FontRenderer.Face face, float fontSize) {
        return (float)FontRenderer.FontData.readAscender(this.getFontData(face)) * fontSize;
    }

    public boolean hasGlyph(FontRenderer.Face face, int codepoint) {
        return FontRenderer.FontData.readGlyphs(this.getFontData(face)).containsKey(codepoint);
    }

    public float lineHeight(FontRenderer.Face face, float f) {
        return (float)FontRenderer.FontData.readLineHeight(this.getFontData(face)) * f;
    }

    public void setScissorArea(ScreenRectangle scissorArea) {
        this.scissorArea = scissorArea;
    }

    private static boolean clipTransformedBounds(Matrix3x2f pose, int left, int top, int right, int bottom, ScreenRectangle scissor, int[] outputBounds) {
        if (!isEmptyScissor(scissor) && right > left && bottom > top && pose.isFinite()) {
            float obj = pose.m00() * left + pose.m10() * top + pose.m20();
            float f = pose.m01() * left + pose.m11() * top + pose.m21();
            float f2 = pose.m00() * (right - left);
            float f3 = pose.m01() * (right - left);
            float f4 = pose.m10() * (bottom - top);
            float f5 = pose.m11() * (bottom - top);
            int i = (int)Math.floor(obj + Math.min(0.0F, f2) + Math.min(0.0F, f4));
            int i2 = (int)Math.floor(f + Math.min(0.0F, f3) + Math.min(0.0F, f5));
            int i3 = (int)Math.ceil(obj + Math.max(0.0F, f2) + Math.max(0.0F, f4));
            int i4 = (int)Math.ceil(f + Math.max(0.0F, f3) + Math.max(0.0F, f5));
            if (scissor != null) {
                i = Math.max(i, scissor.left());
                i2 = Math.max(i2, scissor.top());
                i3 = Math.min(i3, scissor.right());
                i4 = Math.min(i4, scissor.bottom());
            }

            if (i < i3 && i2 < i4) {
                outputBounds[0] = i;
                outputBounds[1] = i2;
                outputBounds[2] = i3;
                outputBounds[3] = i4;
                return true;
            } else {
                return false;
            }
        } else {
            return false;
        }
    }

    private static boolean isEmptyScissor(ScreenRectangle scissor) {
        return scissor != null && (scissor.width() <= 0 || scissor.height() <= 0);
    }

    private static long pairKey(int first, int second) {
        return (long)first << 32 | second & 4294967295L;
    }

    private FontRenderer.FontData getFontData(FontRenderer.Face face) {
        FontRenderer.FontData obj = this.fontsByFace[face.ordinal()];
        if (obj == null) {
            obj = load(face);
            this.fontsByFace[face.ordinal()] = obj;
        }

        return obj;
    }

    private static int fontWeightIndex(FontRenderer.Face face) {
        return switch (face) {
            case SF_REGULAR, GEIST_REGULAR, GEIST_MONO_REGULAR, CUSTOM_REGULAR, SUISSE_REGULAR, GOOGLE_SANS_FLEX_REGULAR -> 0;
            case SF_MEDIUM, GEIST_MEDIUM, GEIST_MONO_MEDIUM, CUSTOM_MEDIUM, SUISSE_MEDIUM, GOOGLE_SANS_FLEX_MEDIUM -> 1;
            case SF_BOLD, GEIST_BOLD, GEIST_SEMIBOLD, GEIST_MONO_SEMIBOLD, CUSTOM_SEMIBOLD, SUISSE_SEMIBOLD, ROBOTO_FLEX_SEMIBOLD, GOOGLE_SANS_FLEX_SEMIBOLD, GOOGLE_SANS_FLEX_EXTRABOLD, UNBOUNDED_SEMIBOLD -> 2;
            default -> -1;
        };
    }

    private FontRenderer.Face findFallbackFace(FontRenderer.Face face, int codepoint) {
        int obj = fontWeightIndex(face);
        if (obj < 0) {
            return null;
        }

        long obj2 = pairKey(obj, codepoint);
        if (this.fallbackFaceCache.containsKey(obj2)) {
            return (FontRenderer.Face)this.fallbackFaceCache.get(obj2);
        }

        FontRenderer.Face obj3 = null;

        for (FontRenderer.Face face2 : fallbackFacesByWeight[obj]) {
            if (face2 != face && this.getGlyphMetadata(face2).containsKey(codepoint)) {
                obj3 = face2;
                break;
            }
        }

        this.fallbackFaceCache.put(obj2, obj3);
        return obj3;
    }

    private Map getGlyphMetadata(FontRenderer.Face face) {
        FontRenderer.FontData obj = this.fontsByFace[face.ordinal()];
        if (obj != null) {
            return FontRenderer.FontData.readGlyphs(obj);
        }

        Map obj2 = this.glyphMetadataByFace[face.ordinal()];
        if (obj2 == null) {
            try (InputStream inputStream = resolveInputStream(face, ".json")) {
                obj2 = resolveMap3(JsonParser.parseReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8)).getAsJsonObject().getAsJsonArray("glyphs"));
            } catch (Throwable failure) {
                if (!(failure instanceof RuntimeException) && !(failure instanceof IOException)) {
                    throw Exceptions.rethrow(failure);
                }

                Exception obj3 = (Exception)failure;
                obj2 = Map.of();
            }

            this.glyphMetadataByFace[face.ordinal()] = obj2;
        }

        return obj2;

    }

    private static int computeIndex72(FontRenderer.Face face) {
        return face == FontRenderer.Face.CUSTOM_REGULAR
            ? 0
            : (face == FontRenderer.Face.CUSTOM_MEDIUM ? 1 : (face == FontRenderer.Face.CUSTOM_SEMIBOLD ? 2 : -1));
    }

    public void draw35() {
        Minecraft.getInstance().execute(makeRunnable118(this));
    }

    private static InputStream resolveInputStream(FontRenderer.Face face, String str) throws IOException {
        int obj = computeIndex72(face);
        if (obj >= 0) {
            Path obj2 = CustomFontAtlasCache.atlas(obj, str);
            if (obj2 != null && Files.exists(obj2)) {
                return Files.newInputStream(obj2);
            }
        }

        return resolveInputStream2("/assets/veylance/fonts/" + FontRenderer.Face.readValue1002(face) + str);

    }

    private static FontRenderer.FontData load(FontRenderer.Face face) {
        try (
            InputStream inputStream = resolveInputStream(face, ".json");
            InputStream inputStream2 = resolveInputStream(face, ".png");
            NativeImage nativeImage = NativeImage.read(inputStream2);
        ) {
            JsonObject asJsonObject = JsonParser.parseReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8)).getAsJsonObject();
            JsonObject asJsonObject2 = asJsonObject.getAsJsonObject("atlas");
            JsonObject asJsonObject3 = asJsonObject.getAsJsonObject("metrics");
            int asInt = asJsonObject2.get("width").getAsInt();
            int asInt2 = asJsonObject2.get("height").getAsInt();
            if (nativeImage.getWidth() != asInt || nativeImage.getHeight() != asInt2 || asJsonObject2.get("distanceRange").getAsInt() != 12) {
                throw Exceptions.rethrow(new IOException("Unexpected Veylance font atlas format: " + FontRenderer.Face.readValue1002(face)));
            }

            Map obj = resolveMap3(asJsonObject.getAsJsonArray("glyphs"));
            HashMap map = new HashMap();
            JsonArray asJsonArray = asJsonObject.getAsJsonArray("kerning");
            if (asJsonArray != null) {
                Iterator obj2 = asJsonArray.iterator();

                while (obj2.hasNext()) {
                    JsonObject asJsonObject4 = ((JsonElement)obj2.next()).getAsJsonObject();
                    map.put(
                        pairKey(asJsonObject4.get("unicode1").getAsInt(), asJsonObject4.get("unicode2").getAsInt()),
                        asJsonObject4.get("advance").getAsFloat()
                    );
                }
            }

            draw34(asJsonObject, obj, map);
            GpuTexture gpuTexture = RenderSystem.getDevice()
                .createTexture("Veylance font " + FontRenderer.Face.readValue1002(face), 5, GpuFormat.RGBA8_UNORM, asInt, asInt2, 1, 1);
            RenderSystem.getDevice().createCommandEncoder().writeToTexture(gpuTexture, nativeImage);
            GpuTextureView gpuTextureView = RenderSystem.getDevice().createTextureView(gpuTexture);
            TextureSetup textureSetup2 = TextureSetup.singleTexture(gpuTextureView, RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR));
            return new FontRenderer.FontData(
                gpuTexture, gpuTextureView, textureSetup2, asInt, asInt2, asJsonObject3.get("ascender").getAsDouble(), asJsonObject3.get("lineHeight").getAsDouble(), obj, map
            );
        } catch (Throwable failure) {
            if (failure instanceof IOException ioEx) {
                throw new IllegalStateException("Failed to load Veylance font " + FontRenderer.Face.readValue1002(face), ioEx);
            } else {
                throw Exceptions.rethrow(failure);
            }
        }

    }

    private static Map resolveMap3(JsonArray jsonArray) {
        HashMap obj = new HashMap();

        for (int i = 0; i < jsonArray.size(); i++) {
            JsonObject asJsonObject = jsonArray.get(i).getAsJsonObject();
            JsonObject asJsonObject2 = asJsonObject.getAsJsonObject("planeBounds");
            JsonObject asJsonObject3 = asJsonObject.getAsJsonObject("atlasBounds");
            FontRenderer.Glyph glyph = new FontRenderer.Glyph(
                asJsonObject.get("advance").getAsDouble(),
                asJsonObject2 == null ? 0.0 : asJsonObject2.get("left").getAsDouble(),
                asJsonObject2 == null ? 0.0 : asJsonObject2.get("bottom").getAsDouble(),
                asJsonObject2 == null ? 0.0 : asJsonObject2.get("right").getAsDouble(),
                asJsonObject2 == null ? 0.0 : asJsonObject2.get("top").getAsDouble(),
                asJsonObject3 == null ? 0.0F : asJsonObject3.get("left").getAsFloat(),
                asJsonObject3 == null ? 0.0F : asJsonObject3.get("bottom").getAsFloat(),
                asJsonObject3 == null ? 0.0F : asJsonObject3.get("right").getAsFloat(),
                asJsonObject3 == null ? 0.0F : asJsonObject3.get("top").getAsFloat(),
                asJsonObject2 != null && asJsonObject3 != null
            );
            obj.put(asJsonObject.get("unicode").getAsInt(), glyph);
        }

        return obj;
    }

    private static InputStream resolveInputStream2(String str) throws IOException {
        InputStream resourceAsStream = FontRenderer.class.getResourceAsStream(str);
        if (resourceAsStream == null) {
            throw Exceptions.rethrow(new IOException("Missing resource " + str));
        } else {
            return resourceAsStream;
        }

    }

    private static void draw34(JsonObject jsonObject, Map map, Map map2) {
        JsonObject asJsonObject = jsonObject.getAsJsonObject("atlas");
        double d = asJsonObject == null ? 0.0 : asJsonObject.get("distanceRange").getAsDouble() / 2.0 / asJsonObject.get("size").getAsDouble();

        for (int i : new int[]{116, 102, 114, 1090, 1075}) {
            FontRenderer.Glyph obj = (FontRenderer.Glyph)map.get(i);
            if (obj != null && obj.hasImage()) {
                for (int i2 : new int[]{105, 108, 106, 305, 237, 239, 1110}) {
                    FontRenderer.Glyph obj2 = (FontRenderer.Glyph)map.get(i2);
                    if (obj2 != null && obj2.hasImage()) {
                        long obj3 = pairKey(i, i2);
                        double d2 = obj.advance() - (obj.right() - d) + (obj2.left() + d) + ((Float)map2.getOrDefault(obj3, 0.0F)).floatValue();
                        if (d2 < 0.075) {
                            map2.put(obj3, (float)(((Float)map2.getOrDefault(obj3, 0.0F)).floatValue() + 0.075 - d2));
                        }
                    }
                }
            }
        }
    }

    private void lmb_reloadCustom_0() {
        for (FontRenderer.Face face : new FontRenderer.Face[]{
            FontRenderer.Face.CUSTOM_REGULAR, FontRenderer.Face.CUSTOM_MEDIUM, FontRenderer.Face.CUSTOM_SEMIBOLD
        }) {
            FontRenderer.FontData obj = this.fontsByFace[face.ordinal()];
            this.fontsByFace[face.ordinal()] = null;
            this.widthCacheByFace.remove(face);
            if (obj != null) {
                obj.view().close();
                obj.texture().close();
            }
        }
    }

    private Map lmb_measure_0(FontRenderer.Face face) {
        return new FontWidthCache(this, 128, 0.75F, true);
    }

    public static Function<FontRenderer.Face, Map> makeFunction16(FontRenderer fontRenderer) {
        return (_p0) -> FontRenderer.readValue675(fontRenderer, (FontRenderer.Face)_p0);
    }

    public static Runnable makeRunnable118(FontRenderer fontRenderer) {
        return () -> { FontRenderer.writeValue460(fontRenderer); };
    }

    public static RenderPipeline readValue676() {
        return textPipeline;
    }

    public static Map readValue675(FontRenderer fontRenderer, FontRenderer.Face face) {
        return fontRenderer.lmb_measure_0(face);
    }

    public static void writeValue460(FontRenderer fontRenderer) {
        fontRenderer.lmb_reloadCustom_0();
    }

    static {
        FontRenderer instance = new FontRenderer();
        INSTANCE = instance;
        Builder builder2 = RenderPipeline.builder();
        Identifier id = Identifier.fromNamespaceAndPath("veylance", "pipeline/font_mtsdf");
        Builder builder3 = builder2.withLocation(id);
        Identifier id2 = Identifier.fromNamespaceAndPath("veylance", "core/font_mtsdf");
        Builder builder4 = builder3.withVertexShader(id2);
        Identifier id3 = Identifier.fromNamespaceAndPath("veylance", "core/font_mtsdf");
        Builder builder5 = builder4.withFragmentShader(id3);
        BindGroupLayout projection = BindGroupLayouts.PROJECTION;
        Builder builder6 = builder5.withBindGroupLayout(projection);
        BindGroupLayout dynamicTransforms = BindGroupLayouts.DYNAMIC_TRANSFORMS;
        Builder builder7 = builder6.withBindGroupLayout(dynamicTransforms);
        BindGroupLayout sampleR0 = BindGroupLayouts.SAMPLER0;
        Builder builder8 = builder7.withBindGroupLayout(sampleR0);
        BlendFunction translucent = BlendFunction.TRANSLUCENT;
        ColorTargetState colorTargetState = new ColorTargetState(translucent);
        Builder builder9 = builder8.withColorTargetState(colorTargetState);
        CompareOp alwaysPass = CompareOp.ALWAYS_PASS;
        DepthStencilState depthStencilState = new DepthStencilState(alwaysPass, false);
        Builder builder10 = builder9.withDepthStencilState(depthStencilState);
        VertexFormat positionTexColor = DefaultVertexFormat.POSITION_TEX_COLOR;
        Builder builder11 = builder10.withVertexBinding(0, positionTexColor);
        PrimitiveTopology quads = PrimitiveTopology.QUADS;
        RenderPipeline textPipeline2 = builder11.withPrimitiveTopology(quads).build();
        textPipeline = textPipeline2;
        Integer i = 9834;
        Integer i2 = 9835;
        Integer i3 = 10084;
        Integer i4 = 9829;
        Integer i5 = 9825;
        Integer i6 = 10003;
        Integer i7 = 10004;
        Integer i8 = 10005;
        Integer i9 = 10006;
        Integer i10 = 9734;
        Map iconFallbacks2 = Map.of(
            i,
            "nx-f-music",
            i2,
            "nx-f-music",
            i3,
            "nx-f-heart",
            i4,
            "nx-f-heart",
            i5,
            "nx-heart",
            i6,
            "nx-f-check",
            i7,
            "nx-f-check",
            i8,
            "nx-f-x",
            i9,
            "nx-f-x",
            i10,
            "nx-staro"
        );
        iconFallbacks = iconFallbacks2;
        FontRenderer.Face[][] fallbackFacesByWeight2 = new FontRenderer.Face[3][];
        FontRenderer.Face[] faceArr = new FontRenderer.Face[3];
        FontRenderer.Face geistRegular = FontRenderer.Face.GEIST_REGULAR;
        faceArr[0] = geistRegular;
        FontRenderer.Face sfRegular = FontRenderer.Face.SF_REGULAR;
        faceArr[1] = sfRegular;
        FontRenderer.Face suisseRegular = FontRenderer.Face.SUISSE_REGULAR;
        faceArr[2] = suisseRegular;
        ((Object[])fallbackFacesByWeight2)[0] = faceArr;
        FontRenderer.Face[] faceArr2 = new FontRenderer.Face[3];
        FontRenderer.Face geistMedium = FontRenderer.Face.GEIST_MEDIUM;
        faceArr2[0] = geistMedium;
        FontRenderer.Face sfMedium = FontRenderer.Face.SF_MEDIUM;
        faceArr2[1] = sfMedium;
        FontRenderer.Face suisseMedium = FontRenderer.Face.SUISSE_MEDIUM;
        faceArr2[2] = suisseMedium;
        ((Object[])fallbackFacesByWeight2)[1] = faceArr2;
        FontRenderer.Face[] faceArr3 = new FontRenderer.Face[3];
        FontRenderer.Face geistSemibold = FontRenderer.Face.GEIST_SEMIBOLD;
        faceArr3[0] = geistSemibold;
        FontRenderer.Face sfBold = FontRenderer.Face.SF_BOLD;
        faceArr3[1] = sfBold;
        FontRenderer.Face suisseSemibold = FontRenderer.Face.SUISSE_SEMIBOLD;
        faceArr3[2] = suisseSemibold;
        ((Object[])fallbackFacesByWeight2)[2] = faceArr3;
        fallbackFacesByWeight = fallbackFacesByWeight2;
    }

    public enum Face {
        SF_REGULAR("sf_regular"),
        SF_MEDIUM("sf_medium"),
        SF_BOLD("sf_bold"),
        GEIST_REGULAR("geist_regular"),
        GEIST_MEDIUM("geist_medium"),
        GEIST_SEMIBOLD("geist_semibold"),
        GEIST_BOLD("geist_bold"),
        GEIST_MONO_REGULAR("geistmono_regular"),
        GEIST_MONO_MEDIUM("geistmono_medium"),
        GEIST_MONO_SEMIBOLD("geistmono_semibold"),
        CUSTOM_REGULAR("geist_regular"),
        CUSTOM_MEDIUM("geist_medium"),
        CUSTOM_SEMIBOLD("geist_semibold"),
        SUISSE_REGULAR("suisse_regular"),
        SUISSE_MEDIUM("suisse_medium"),
        SUISSE_SEMIBOLD("suisse_semibold"),
        ROBOTO_FLEX_SEMIBOLD("roboto_flex_semibold"),
        GOOGLE_SANS_FLEX_REGULAR("google_sans_flex_regular"),
        GOOGLE_SANS_FLEX_MEDIUM("google_sans_flex_medium"),
        GOOGLE_SANS_FLEX_SEMIBOLD("google_sans_flex_semibold"),
        GOOGLE_SANS_FLEX_EXTRABOLD("google_sans_flex_extrabold"),
        UNBOUNDED_SEMIBOLD("unbounded_semibold"),
        DESIGN_ICONS("design_icons"),
        ICON_GUI("icongui"),
        ICON_CATEGORY("category"),
        ICON_CLIENT("client"),
        ICON_CLIENT_2("client_2");

        private final String label290;

        Face(String str) {
            this.label290 = str;
        }

        private static FontRenderer.Face[] $values() {
            return new FontRenderer.Face[]{
                SF_REGULAR,
                SF_MEDIUM,
                SF_BOLD,
                GEIST_REGULAR,
                GEIST_MEDIUM,
                GEIST_SEMIBOLD,
                GEIST_MONO_REGULAR,
                GEIST_MONO_MEDIUM,
                GEIST_MONO_SEMIBOLD,
                CUSTOM_REGULAR,
                CUSTOM_MEDIUM,
                CUSTOM_SEMIBOLD,
                SUISSE_REGULAR,
                SUISSE_MEDIUM,
                SUISSE_SEMIBOLD,
                ROBOTO_FLEX_SEMIBOLD,
                GOOGLE_SANS_FLEX_REGULAR,
                GOOGLE_SANS_FLEX_MEDIUM,
                GOOGLE_SANS_FLEX_SEMIBOLD,
                GOOGLE_SANS_FLEX_EXTRABOLD,
                UNBOUNDED_SEMIBOLD,
                DESIGN_ICONS,
                ICON_GUI,
                ICON_CATEGORY,
                ICON_CLIENT,
                ICON_CLIENT_2
            };
        }

        public static String readValue1002(FontRenderer.Face face) {
            return face.label290;
        }
    }

    public record FontData(
        GpuTexture texture,
        GpuTextureView view,
        TextureSetup setup,
        int width,
        int height,
        double ascender,
        double lineHeight,
        Map<Integer, FontRenderer.Glyph> glyphs,
        Map<Long, Float> kerning
    ) {
        @Override
        public final String toString() {
            return RecordSupport.toString(
                this,
                FontRenderer.FontData.class,
                "texture;view;setup;width;height;ascender;lineHeight;glyphs;kerning",
                "1:texture\n1:view\n1:setup\n1:width\n1:height\n1:ascender\n1:lineHeight\n1:glyphs\n1:kerning"
            );
        }

        @Override
        public final int hashCode() {
            return RecordSupport.hashCode(
                this,
                FontRenderer.FontData.class,
                "texture;view;setup;width;height;ascender;lineHeight;glyphs;kerning",
                "1:texture\n1:view\n1:setup\n1:width\n1:height\n1:ascender\n1:lineHeight\n1:glyphs\n1:kerning"
            );
        }

        @Override
        public final boolean equals(Object obj) {
            return RecordSupport.equals(
                this,
                obj,
                FontRenderer.FontData.class,
                "texture;view;setup;width;height;ascender;lineHeight;glyphs;kerning",
                "1:texture\n1:view\n1:setup\n1:width\n1:height\n1:ascender\n1:lineHeight\n1:glyphs\n1:kerning"
            );
        }

        public static double readAscender(FontRenderer.FontData fontData) {
            return fontData.ascender;
        }

        public static double readLineHeight(FontRenderer.FontData fontData) {
            return fontData.lineHeight;
        }

        public static Map readGlyphs(FontRenderer.FontData fontData) {
            return fontData.glyphs;
        }

        public static Map readKerning(FontRenderer.FontData fontData) {
            return fontData.kerning;
        }

        public static int readWidth2(FontRenderer.FontData fontData) {
            return fontData.width;
        }

        public static int readHeight(FontRenderer.FontData fontData) {
            return fontData.height;
        }

        public static TextureSetup readSetup(FontRenderer.FontData fontData) {
            return fontData.setup;
        }

        public static GpuTextureView readView2(FontRenderer.FontData fontData) {
            return fontData.view;
        }

        public static GpuTexture readTexture(FontRenderer.FontData fontData) {
            return fontData.texture;
        }
    }

    public record Glyph(
        double advance,
        double left,
        double bottom,
        double right,
        double top,
        float atlasLeft,
        float atlasBottom,
        float atlasRight,
        float atlasTop,
        boolean hasImage
    ) {
        @Override
        public final String toString() {
            return RecordSupport.toString(
                this,
                FontRenderer.Glyph.class,
                "advance;left;bottom;right;top;atlasLeft;atlasBottom;atlasRight;atlasTop;hasImage",
                "1:advance\n1:left\n1:bottom\n1:right\n1:top\n1:atlasLeft\n1:atlasBottom\n1:atlasRight\n1:atlasTop\n1:hasImage"
            );
        }

        @Override
        public final int hashCode() {
            return RecordSupport.hashCode(
                this,
                FontRenderer.Glyph.class,
                "advance;left;bottom;right;top;atlasLeft;atlasBottom;atlasRight;atlasTop;hasImage",
                "1:advance\n1:left\n1:bottom\n1:right\n1:top\n1:atlasLeft\n1:atlasBottom\n1:atlasRight\n1:atlasTop\n1:hasImage"
            );
        }

        @Override
        public final boolean equals(Object obj) {
            return RecordSupport.equals(
                this,
                obj,
                FontRenderer.Glyph.class,
                "advance;left;bottom;right;top;atlasLeft;atlasBottom;atlasRight;atlasTop;hasImage",
                "1:advance\n1:left\n1:bottom\n1:right\n1:top\n1:atlasLeft\n1:atlasBottom\n1:atlasRight\n1:atlasTop\n1:hasImage"
            );
        }

        public static boolean readHasImage(FontRenderer.Glyph glyph) {
            return glyph.hasImage;
        }

        public static double readLeft(FontRenderer.Glyph glyph) {
            return glyph.left;
        }

        public static double readTop(FontRenderer.Glyph glyph) {
            return glyph.top;
        }

        public static double readRight(FontRenderer.Glyph glyph) {
            return glyph.right;
        }

        public static double readBottom(FontRenderer.Glyph glyph) {
            return glyph.bottom;
        }

        public static float readAtlasRight(FontRenderer.Glyph glyph) {
            return glyph.atlasRight;
        }

        public static float readAtlasLeft(FontRenderer.Glyph glyph) {
            return glyph.atlasLeft;
        }

        public static float readAtlasTop(FontRenderer.Glyph glyph) {
            return glyph.atlasTop;
        }

        public static float readAtlasBottom(FontRenderer.Glyph glyph) {
            return glyph.atlasBottom;
        }

        public static double readAdvance(FontRenderer.Glyph glyph) {
            return glyph.advance;
        }
    }

    public static final class GlyphRun implements GuiElementRenderState {
        private static final float ratio848 = 256.0F;
        private final TextureSetup textureSetup;
        private final Matrix3x2f pose;
        private final int argb;
        private final boolean usesAlphaFade;
        private final float ratio849;
        private final float ratio850;
        private final float ratio851;
        private final float ratio852;
        private final float ratio853;
        private final ScreenRectangle scissorArea;
        private int[] quadBounds;
        private float[] quadUvs;
        private int quadCount;
        private int minX = Integer.MAX_VALUE;
        private int minY = Integer.MAX_VALUE;
        private int maxX = Integer.MIN_VALUE;
        private int maxY = Integer.MIN_VALUE;
        private ScreenRectangle bounds;

        public GlyphRun(
            TextureSetup textureSetup2,
            Matrix3x2f matrix,
            int i,
            boolean flag,
            float f,
            float f2,
            float f3,
            float f4,
            float f5,
            ScreenRectangle screenRectangle,
            int i2
        ) {
            this.textureSetup = textureSetup2;
            this.pose = matrix;
            this.argb = i;
            this.usesAlphaFade = flag;
            this.ratio849 = f;
            this.ratio850 = f2;
            this.ratio851 = f3;
            this.ratio852 = f4;
            this.ratio853 = f5;
            this.scissorArea = screenRectangle;
            int i3 = Math.max(4, Math.min(64, i2));
            this.quadBounds = new int[i3 * 4];
            this.quadUvs = new float[i3 * 4];
        }

        public void add(int i, int i2, int i3, int i4, float f, float f2, float f3, float f4, int[] ints) {
            int obj = this.quadCount * 4;
            if (obj == this.quadBounds.length) {
                this.quadBounds = Arrays.copyOf(this.quadBounds, obj * 2);
                this.quadUvs = Arrays.copyOf(this.quadUvs, obj * 2);
            }

            this.quadBounds[obj] = i;
            this.quadBounds[obj + 1] = i2;
            this.quadBounds[obj + 2] = i3;
            this.quadBounds[obj + 3] = i4;
            this.quadUvs[obj] = f;
            this.quadUvs[obj + 1] = f2;
            this.quadUvs[obj + 2] = f3;
            this.quadUvs[obj + 3] = f4;
            this.quadCount++;
            this.minX = Math.min(this.minX, ints[0]);
            this.minY = Math.min(this.minY, ints[1]);
            this.maxX = Math.max(this.maxX, ints[2]);
            this.maxY = Math.max(this.maxY, ints[3]);
        }

        public FontRenderer.GlyphRun seal() {
            this.bounds = new ScreenRectangle(this.minX, this.minY, this.maxX - this.minX, this.maxY - this.minY);
            return this;
        }

        @Override
        public RenderPipeline pipeline() {
            return FontRenderer.readValue676();
        }

        @Override
        public TextureSetup textureSetup() {
            return this.textureSetup;
        }

        @Override
        public ScreenRectangle scissorArea() {
            return this.scissorArea;
        }

        @Override
        public ScreenRectangle bounds() {
            return this.bounds;
        }

        @Override
        public void buildVertices(VertexConsumer vertexConsumer) {
            int obj = 0;

            for (int i = this.quadCount * 4; obj < i; obj += 4) {
                int obj2 = this.quadBounds[obj];
                int i2 = this.quadBounds[obj + 1];
                int i3 = this.quadBounds[obj + 2];
                int i4 = this.quadBounds[obj + 3];
                float f = this.quadUvs[obj];
                float f2 = this.quadUvs[obj + 1];
                float f3 = this.quadUvs[obj + 2];
                float f4 = this.quadUvs[obj + 3];
                if (!this.usesAlphaFade) {
                    vertexConsumer.addVertexWith2DPose(this.pose, obj2, i2).setUv(f, f3).setColor(this.argb);
                    vertexConsumer.addVertexWith2DPose(this.pose, obj2, i4).setUv(f, f4).setColor(this.argb);
                    vertexConsumer.addVertexWith2DPose(this.pose, i3, i4).setUv(f2, f4).setColor(this.argb);
                    vertexConsumer.addVertexWith2DPose(this.pose, i3, i2).setUv(f2, f3).setColor(this.argb);
                } else {
                    float obj3 = obj2;
                    float f5 = Float.isFinite(this.ratio850) ? Math.min(i3, this.ratio850) : i3;

                    while (obj3 < f5) {
                        float obj4 = compute97(obj3, f5, this.ratio849);
                        if (Float.isFinite(this.ratio851)) {
                            obj4 = compute97(obj3, obj4, this.ratio851 - 256.0F);
                            obj4 = compute97(obj3, obj4, this.ratio851);
                            obj4 = compute97(obj3, obj4, this.ratio852);
                            obj4 = compute97(obj3, obj4, this.ratio852 + 256.0F);
                        }

                        this.render128(vertexConsumer, obj2, i2, i3, i4, f, f2, f3, f4, obj3, obj4);
                        obj3 = obj4;
                    }
                }
            }
        }

        private static float compute97(float f, float f2, float f3) {
            return f3 > f && f3 < f2 ? f3 : f2;
        }

        private void render128(VertexConsumer vertexConsumer, int i, int i2, int i3, int i4, float f, float f2, float f3, float f4, float f5, float f6) {
            float obj = f + (f2 - f) * ((f5 - i) / (i3 - i));
            float f7 = f + (f2 - f) * ((f6 - i) / (i3 - i));
            int i5 = this.computeIndex73(f5);
            int i6 = this.computeIndex73(f6);
            this.render129(vertexConsumer, f5, i2, obj, f3, i5);
            this.render129(vertexConsumer, f5, i4, obj, f4, i5);
            this.render129(vertexConsumer, f6, i4, f7, f4, i6);
            this.render129(vertexConsumer, f6, i2, f7, f3, i6);
        }

        private int computeIndex73(float f) {
            float obj = Float.isFinite(this.ratio849) ? Math.max(0.0F, Math.min(1.0F, (this.ratio850 - f) / (this.ratio850 - this.ratio849))) : 1.0F;
            if (Float.isFinite(this.ratio851)) {
                float obj2 = f < this.ratio851 ? (this.ratio851 - f) / 256.0F : (f > this.ratio852 ? (f - this.ratio852) / 256.0F : 0.0F);
                obj *= this.ratio853 + (1.0F - this.ratio853) * Math.min(1.0F, obj2);
            }

            return Math.round((this.argb >>> 24) * obj) << 24 | this.argb & 16777215;
        }

        private void render129(VertexConsumer vertexConsumer, float f, float f2, float f3, float f4, int i) {
            vertexConsumer.addVertexWith2DPose(this.pose, f, f2).setUv(f3, f4).setColor(i);
        }

        public static TextureSetup readTextureSetup(FontRenderer.GlyphRun glyphRun) {
            return glyphRun.textureSetup;
        }
    }

}
