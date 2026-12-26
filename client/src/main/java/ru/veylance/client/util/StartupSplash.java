package ru.veylance.client.util;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.Random;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;

public final class StartupSplash {
    public static final float DURATION = 3.95F;
    private static final float MOON_LEFT = 794.0F;
    private static final float MOON_TOP = 502.0F;
    private static final float MOON_SIZE = 76.0F;
    private static final float MOON_CENTER_X = 832.0F;
    private static final float MOON_CENTER_Y = 540.0F;
    private static final float LETTERS_LEFT = 888.0F;
    private static final float LETTERS_TOP = 493.0F;
    private static final float PROGRESS_TOP = 593.0F;
    public static final int SECTOR_COUNT = 28;
    private static final float SECTOR_START_TIME = 1.0F;
    private static final float SECTOR_END_TIME = 2.25F;
    public static final float LETTER_START_TIME = 2.45F;
    public static final float LETTER_INTERVAL = 0.11F;
    public static final float UNDERLINE_START_TIME = 3.2F;
    private static final Identifier particleTexture;
    private static final Identifier glowTexture;
    private static final Identifier underlineTexture;
    public static final Identifier versionTexture;
    private static final Identifier[] moonTextures;
    private static final Identifier[] sectorAtlasTextures;
    public static final Identifier[] letterTextures;
    public static final Identifier[] letterBlurTextures;
    public static final float[] letterOffsetsX;
    public static final float[] letterWidths;
    public static int[][] letterTextureSizes;
    public static float letterPadding;
    public static float moonPadding;
    public static float versionPadding;
    public static float versionWidth;
    public static float versionHeight;
    public static int moonTextureSize;
    public static int versionTextureWidth;
    public static int versionTextureHeight;
    private static final int PARTICLE_COUNT = 200;
    private static final float[] particleStartTimes;
    private static final float[] particleArrivalTimes;
    private static final float[] particleStartRadii;
    private static final float[] particleEndRadii;
    private static final float[] particleAngles;
    private static final float[] particleSwirlAngles;
    private static final float[] particleSizes;
    private static final float[] particleAlphas;
    private static long startedAtNanos;
    private static boolean animationEnabled;
    public static final float TIME_SCALE = 0.6F;
    private static final float START_DELAY = 0.45F;
    private static final float MAX_DELTA = 0.025F;
    private static long previousFrameNanos;
    private static float elapsedAnimationTime;

    private StartupSplash() {
    }

    private static Identifier id(String name) {
        return Identifier.fromNamespaceAndPath("veylance", "textures/gui/splash/" + name + ".png");
    }

    public static Identifier[] textures() {
        Identifier[] result = new Identifier[22];
        int textureIndex = 0;
        result[textureIndex++] = particleTexture;
        result[textureIndex++] = glowTexture;
        result[textureIndex++] = underlineTexture;
        result[textureIndex++] = versionTexture;
        result[textureIndex++] = moonTextures[0];
        result[textureIndex++] = moonTextures[1];
        result[textureIndex++] = sectorAtlasTextures[0];
        result[textureIndex++] = sectorAtlasTextures[1];

        for (int letterIndex = 0; letterIndex < 7; letterIndex++) {
            result[textureIndex++] = letterTextures[letterIndex];
            result[textureIndex++] = letterBlurTextures[letterIndex];
        }

        return result;
    }

    private static boolean insideCrescent(float x, float y) {
        return Math.hypot(x - 38.0F, y - 38.0F) <= 38.0 && Math.hypot(x - 54.0F, y - 28.0F) > 31.0;
    }

    public static float sectorTime(int sector) {
        return 1.0F + 1.25F * sector / 27.0F;
    }

    public static boolean light() {
        try {
            return ThemeManager.INSTANCE.light();
        } catch (LinkageError | RuntimeException failure) {
            return false;
        }
    }

    public static void update(boolean enabled) {
        long nowNanos = System.nanoTime();
        if (startedAtNanos < 0L) {
            startedAtNanos = nowNanos;
            previousFrameNanos = nowNanos;
            elapsedAnimationTime = 0.0F;
            animationEnabled = enabled;
        } else {
            float deltaSeconds = (float)(nowNanos - previousFrameNanos) / 1.0E9F;
            previousFrameNanos = nowNanos;
            if (!((float)(nowNanos - startedAtNanos) / 1.0E9F < 0.45F)) {
                float previousTime = elapsedAnimationTime;
                elapsedAnimationTime = elapsedAnimationTime + Math.min(deltaSeconds, 0.025F) * 0.6F;
                if (animationEnabled) {
                    // The supplied intro provides its own audio.
                }
            }
        }
    }

    public static float time() {
        if (!animationEnabled) {
            return 10.0F;
        } else {
            return startedAtNanos < 0L ? 0.0F : elapsedAnimationTime;
        }
    }

    public static boolean hasFinished() {
        return true;
    }

    public static void reset() {
        startedAtNanos = -1L;
    }

    public static int backdrop() {
        return light() ? -1973786 : -16447734;
    }

    public static void drawBackdrop(GuiGraphicsExtractor graphics, float width, float height, float opacity) {
        float glowWidth = width * 1.15F;
        float glowHeight = height * 1.25F;
        blitTexture(
            graphics,
            glowTexture,
            (width - glowWidth) * 0.5F,
            (height - glowHeight) * 0.5F,
            glowWidth,
            glowHeight,
            256,
            256,
            color(16777215, (light() ? 1.0F : 0.11F) * opacity)
        );
    }

    public static void draw(GuiGraphicsExtractor graphics, float width, float height, float opacity, float progress) {
        float scale = Math.min(width / 1920.0F, height / 1080.0F);
        float originX = (width - 1920.0F * scale) * 0.5F;
        float originY = (height - 1080.0F * scale) * 0.5F;
        float animationTime = time();
        int foregroundRgb = light() ? 657931 : 16777215;
        int themeIndex = light() ? 1 : 0;
        float glowOpacity = easeInOutCubic((animationTime - 2.3F) / 0.7F) * (light() ? 0.05F : 0.09F) * opacity;
        if (glowOpacity > 0.002F) {
            float glowSize = 260.0F * scale;
            blitTexture(
                graphics,
                glowTexture,
                originX + 832.0F * scale - glowSize / 2.0F,
                originY + 540.0F * scale - glowSize / 2.0F,
                glowSize,
                glowSize,
                256,
                256,
                color(foregroundRgb, glowOpacity)
            );
        }

        float moonSize = (76.0F + moonPadding * 2.0F) * scale;
        float moonX = originX + (794.0F - moonPadding) * scale;
        float moonY = originY + (502.0F - moonPadding) * scale;
        if (animationTime >= sectorTime(27) + 0.14F) {
            blitTexture(graphics, moonTextures[themeIndex], moonX, moonY, moonSize, moonSize, moonTextureSize, moonTextureSize, color(16777215, opacity));
        } else {
            for (int sectorIndex = 0; sectorIndex < 28; sectorIndex++) {
                float sectorOpacity = out((animationTime - (sectorTime(sectorIndex) - 0.02F)) / 0.14F);
                if (!(sectorOpacity <= 0.002F)) {
                    blitRegion(
                        graphics,
                        sectorAtlasTextures[themeIndex],
                        moonX,
                        moonY,
                        moonSize,
                        moonSize,
                        sectorIndex % 7 * moonTextureSize,
                        sectorIndex / 7 * moonTextureSize,
                        moonTextureSize,
                        moonTextureSize,
                        moonTextureSize * 7,
                        moonTextureSize * 4,
                        color(16777215, sectorOpacity * opacity)
                    );
                }
            }
        }

        for (int particleIndex = 0; particleIndex < 200; particleIndex++) {
            float particleAlpha = particleOpacity(particleIndex, animationTime);
            if (!(particleAlpha <= 0.003F)) {
                float particleX;
                float particleY;
                if (animationTime >= particleArrivalTimes[particleIndex]) {
                    particleX = 832.0F + particleEndRadii[particleIndex] * (float)Math.cos(particleAngles[particleIndex]);
                    particleY = 540.0F + particleEndRadii[particleIndex] * (float)Math.sin(particleAngles[particleIndex]);
                } else {
                    float rawProgress = Math.max(
                        0.0F, (animationTime - particleStartTimes[particleIndex]) / (particleArrivalTimes[particleIndex] - particleStartTimes[particleIndex])
                    );
                    float easedProgress = 1.0F - (float)Math.pow(1.0F - rawProgress, 2.2);
                    float radius = particleEndRadii[particleIndex]
                        + (particleStartRadii[particleIndex] - particleEndRadii[particleIndex]) * (float)Math.pow(1.0F - easedProgress, 1.15);
                    float angle = particleAngles[particleIndex] - particleSwirlAngles[particleIndex] * (1.0F - easedProgress);
                    float verticalScale = 0.62F + 0.38F * easedProgress;
                    particleX = 832.0F + radius * (float)Math.cos(angle);
                    particleY = 540.0F + radius * (float)Math.sin(angle) * verticalScale;
                }

                float particleSize = particleSizes[particleIndex] * scale * 1.25F;
                blitTexture(
                    graphics,
                    particleTexture,
                    originX + particleX * scale - particleSize / 2.0F,
                    originY + particleY * scale - particleSize / 2.0F,
                    particleSize,
                    particleSize,
                    32,
                    32,
                    color(foregroundRgb, particleAlpha * opacity)
                );
            }
        }

        for (int letterIndex = 0; letterIndex < 7; letterIndex++) {
            float letterStart = 2.45F + letterIndex * 0.11F;
            float letterOpacity = out((animationTime - letterStart) / 0.18F);
            if (!(letterOpacity <= 0.002F)) {
                float letterOffsetY = 8.0F * (1.0F - out((animationTime - letterStart) / 0.22F));
                float blurProgress = 1.0F - out((animationTime - letterStart) / 0.2F);
                float letterX = originX + (888.0F + letterOffsetsX[letterIndex] - letterPadding) * scale;
                float letterY = originY + (493.0F - letterPadding + letterOffsetY) * scale;
                float letterWidth = (letterWidths[letterIndex] + letterPadding * 2.0F) * scale;
                float letterHeight = (94.0F + letterPadding * 2.0F) * scale;
                if (blurProgress > 0.01F) {
                    blitTexture(
                        graphics,
                        letterBlurTextures[letterIndex],
                        letterX,
                        letterY,
                        letterWidth,
                        letterHeight,
                        letterTextureSizes[letterIndex][0],
                        letterTextureSizes[letterIndex][1],
                        color(foregroundRgb, letterOpacity * blurProgress * opacity)
                    );
                }

                blitTexture(
                    graphics,
                    letterTextures[letterIndex],
                    letterX,
                    letterY,
                    letterWidth,
                    letterHeight,
                    letterTextureSizes[letterIndex][0],
                    letterTextureSizes[letterIndex][1],
                    color(foregroundRgb, letterOpacity * (1.0F - blurProgress) * opacity)
                );
            }
        }

        float cursorOpacity = caretOpacity(animationTime);
        if (cursorOpacity > 0.002F) {
            float caretX = 890.0F + caretOffsetX(animationTime);
            fill(graphics, originX + caretX * scale, originY + 508.0F * scale, 4.0F * scale, 68.0F * scale, color(foregroundRgb, cursorOpacity * opacity));
        }

        float underlineOpacity = out((animationTime - 3.2F) / 0.4F);
        if (underlineOpacity > 0.002F) {
            float underlineExpansion = 0.05F + 0.95F * out((animationTime - 3.2F) / 0.45F);
            float underlineWidth = 239.0F * scale * underlineExpansion;
            float underlineCenterX = originX + 1007.5F * scale;
            float underlineY = originY + 593.0F * scale;
            float underlineHeight = Math.max(1.0F, 2.0F * scale);
            blitTexture(
                graphics,
                underlineTexture,
                underlineCenterX - underlineWidth / 2.0F,
                underlineY,
                underlineWidth,
                underlineHeight,
                512,
                4,
                color(foregroundRgb, 0.22F * underlineOpacity * opacity)
            );
            float filledWidth = underlineWidth * Math.max(0.0F, Math.min(1.0F, progress));
            blitTexture(
                graphics,
                underlineTexture,
                underlineCenterX - filledWidth / 2.0F,
                underlineY,
                filledWidth,
                underlineHeight,
                512,
                4,
                color(foregroundRgb, underlineOpacity * opacity)
            );
        }

        float versionOpacity = out((animationTime - 3.45F) / 0.35F);
        if (versionOpacity > 0.002F) {
            float versionX = 1007.5F - versionWidth / 2.0F - versionPadding;
            float versionY = 605.0F + 6.0F * (1.0F - versionOpacity) - versionPadding;
            blitTexture(
                graphics,
                versionTexture,
                originX + versionX * scale,
                originY + versionY * scale,
                (versionWidth + versionPadding * 2.0F) * scale,
                (versionHeight + versionPadding * 2.0F) * scale,
                versionTextureWidth,
                versionTextureHeight,
                color(foregroundRgb, 0.45F * versionOpacity * opacity)
            );
        }
    }

    private static float particleOpacity(int index, float time) {
        float baseAlpha = particleAlphas[index];
        float startTime = particleStartTimes[index];
        float arrivalTime = particleArrivalTimes[index];
        if (time < startTime) {
            return 0.0F;
        } else if (time < startTime + 0.5F) {
            return baseAlpha * 0.55F * out((time - startTime) / 0.5F);
        } else if (time < arrivalTime - 0.25F) {
            return baseAlpha * (0.55F + 0.45F * (time - startTime - 0.5F) / Math.max(0.01F, arrivalTime - 0.25F - startTime - 0.5F));
        } else {
            return time < arrivalTime ? baseAlpha : baseAlpha * (1.0F - out((time - arrivalTime) / 0.16F));
        }
    }

    private static float caretOffsetX(float time) {
        float previousTime = 2.3500001F;
        float previousOffset = 0.0F;

        for (int letterIndex = 0; letterIndex < 7; letterIndex++) {
            float nextTime = 2.45F + letterIndex * 0.11F + 0.04F;
            float nextOffset = letterOffsetsX[letterIndex + 1] + 4.0F;
            if (time < nextTime) {
                return time <= previousTime
                    ? previousOffset
                    : previousOffset + (nextOffset - previousOffset) * out((time - previousTime) / (nextTime - previousTime));
            }

            previousTime = nextTime;
            previousOffset = nextOffset;
        }

        return previousOffset;
    }

    private static float caretOpacity(float time) {
        if (time < 2.3F) {
            return 0.0F;
        } else if (time < 2.4F) {
            return out((time - 2.3F) / 0.1F);
        } else if (time < 3.6100001F) {
            return 1.0F;
        } else if (time < 3.8600001F) {
            return 0.0F;
        } else {
            return time < 4.11F ? 1.0F - out((time - 3.8600001F) / 0.25F) : 0.0F;
        }
    }

    private static float out(float fraction) {
        fraction = Math.max(0.0F, Math.min(1.0F, fraction));
        float remaining = 1.0F - fraction;
        return 1.0F - remaining * remaining * remaining;
    }

    private static float easeInOutCubic(float fraction) {
        fraction = Math.max(0.0F, Math.min(1.0F, fraction));
        return fraction < 0.5F ? 4.0F * fraction * fraction * fraction : 1.0F - (float)Math.pow(-2.0F * fraction + 2.0F, 3.0) / 2.0F;
    }

    private static int color(int rgb, float opacity) {
        return Math.max(0, Math.min(255, Math.round(opacity * 255.0F))) << 24 | rgb & 16777215;
    }

    private static void blitTexture(
        GuiGraphicsExtractor graphics, Identifier texture, float x, float y, float width, float height, int textureWidth, int textureHeight, int argb
    ) {
        blitRegion(graphics, texture, x, y, width, height, 0, 0, textureWidth, textureHeight, textureWidth, textureHeight, argb);
    }

    private static void blitRegion(
        GuiGraphicsExtractor graphics,
        Identifier texture,
        float x,
        float y,
        float width,
        float height,
        int u,
        int v,
        int regionWidth,
        int regionHeight,
        int textureWidth,
        int textureHeight,
        int argb
    ) {
        if (!(width <= 0.0F) && !(height <= 0.0F)) {
            graphics.pose().pushMatrix();
            graphics.pose().translate(x, y);
            graphics.pose().scale(width / regionWidth, height / regionHeight);
            graphics.blit(
                RenderPipelines.GUI_TEXTURED, texture, 0, 0, u, v, regionWidth, regionHeight, regionWidth, regionHeight, textureWidth, textureHeight, argb
            );
            graphics.pose().popMatrix();
        }
    }

    private static void fill(GuiGraphicsExtractor graphics, float x, float y, float width, float height, int argb) {
        graphics.pose().pushMatrix();
        graphics.pose().translate(x, y);
        graphics.pose().scale(width / 64.0F, height / 64.0F);
        graphics.fill(0, 0, 64, 64, argb);
        graphics.pose().popMatrix();
    }

    static {
        Identifier obj = id("particle");
        particleTexture = obj;
        Identifier id2 = id("glow");
        glowTexture = id2;
        Identifier id3 = id("underline");
        underlineTexture = id3;
        Identifier id4 = id("version");
        versionTexture = id4;
        Identifier[] idArr = new Identifier[2];
        Identifier id5 = id("moon_w");
        idArr[0] = id5;
        Identifier id6 = id("moon_k");
        idArr[1] = id6;
        moonTextures = idArr;
        Identifier[] idArr2 = new Identifier[2];
        Identifier id7 = id("moon_sectors_w");
        idArr2[0] = id7;
        Identifier id8 = id("moon_sectors_k");
        idArr2[1] = id8;
        sectorAtlasTextures = idArr2;
        Identifier[] idArr3 = new Identifier[7];
        letterTextures = idArr3;
        Identifier[] idArr4 = new Identifier[7];
        letterBlurTextures = idArr4;
        float[] floats = new float[]{0.0F, 54.0F, 71.0F, 114.0F, 155.0F, 181.0F, 199.0F, 239.0F};
        letterOffsetsX = floats;
        float[] floats2 = new float[]{54.0F, 20.0F, 45.0F, 44.0F, 31.0F, 20.0F, 46.0F};
        letterWidths = floats2;
        int[][] ints = new int[7][2];
        letterTextureSizes = ints;
        letterPadding = 12.0F;
        moonPadding = 4.0F;
        versionPadding = 2.0F;
        versionWidth = 47.0F;
        versionHeight = 17.0F;
        moonTextureSize = 168;
        versionTextureWidth = 204;
        versionTextureHeight = 84;
        float[] floats3 = new float[200];
        particleStartTimes = floats3;
        float[] floats4 = new float[200];
        particleArrivalTimes = floats4;
        float[] floats5 = new float[200];
        particleStartRadii = floats5;
        float[] floats6 = new float[200];
        particleEndRadii = floats6;
        float[] floats7 = new float[200];
        particleAngles = floats7;
        float[] floats8 = new float[200];
        particleSwirlAngles = floats8;
        float[] floats9 = new float[200];
        particleSizes = floats9;
        float[] floats10 = new float[200];
        particleAlphas = floats10;
        startedAtNanos = -1L;
        animationEnabled = true;

        for (int i = 0; i < 7; i++) {
            Identifier[] obj2 = letterTextures;
            Identifier id9 = id(("letter_" + i));
            obj2[i] = id9;
            Identifier[] idArr5 = letterBlurTextures;
            Identifier id10 = id(("letter_" + i + "_blur"));
            idArr5[i] = id10;
        }

        try (InputStream resourceAsStream = StartupSplash.class.getResourceAsStream("/assets/veylance/textures/gui/splash/layout.json")) {
            if (resourceAsStream != null) {
                Charset utf8 = StandardCharsets.UTF_8;
                JsonObject asJsonObject = JsonParser.parseReader(new InputStreamReader(resourceAsStream, utf8)).getAsJsonObject();
                JsonArray asJsonArray = asJsonObject.getAsJsonArray("letters");

                for (int i2 = 0; i2 < 7; i2++) {
                    int obj3 = asJsonArray.size();
                    if (i2 >= obj3) {
                        break;
                    }

                    JsonObject asJsonObject2 = asJsonArray.get(i2).getAsJsonObject();
                    Object obj4 = ((Object[])letterTextureSizes)[i2];
                    int asInt = asJsonObject2.getAsJsonArray("px").get(0).getAsInt();
                    ((int[])obj4)[0] = asInt;
                    Object obj5 = ((Object[])letterTextureSizes)[i2];
                    int asInt2 = asJsonObject2.getAsJsonArray("px").get(1).getAsInt();
                    ((int[])obj5)[1] = asInt2;
                    float asFloat = asJsonObject2.get("pad").getAsFloat();
                    letterPadding = asFloat;
                }

                JsonObject asJsonObject3 = asJsonObject.getAsJsonObject("moon");
                int asInt3 = asJsonObject3.get("px").getAsInt();
                moonTextureSize = asInt3;
                float asFloat2 = asJsonObject3.get("pad").getAsFloat();
                moonPadding = asFloat2;
                JsonObject asJsonObject4 = asJsonObject.getAsJsonObject("version");
                float asFloat3 = asJsonObject4.get("pad").getAsFloat();
                versionPadding = asFloat3;
                float asFloat4 = asJsonObject4.get("w").getAsFloat();
                versionWidth = asFloat4;
                float asFloat5 = asJsonObject4.get("h").getAsFloat();
                versionHeight = asFloat5;
                int asInt4 = asJsonObject4.getAsJsonArray("px").get(0).getAsInt();
                versionTextureWidth = asInt4;
                int asInt5 = asJsonObject4.getAsJsonArray("px").get(1).getAsInt();
                versionTextureHeight = asInt5;
            }
        } catch (Throwable failure3) {
            if (!(failure3 instanceof Exception exception)) {
                throw Exceptions.rethrow(failure3);
            }
        }

        Random random = new Random(11L);

        for (int i3 = 0; i3 < 200; i3++) {
            while (true) {
                float obj6 = random.nextFloat() * 76.0F;
                float f = random.nextFloat() * 76.0F;
                double d = f - 38.0F;
                double d2 = obj6 - 38.0F;
                float f2 = (float)((Math.toDegrees(Math.atan2(d, d2)) + 360.0) % 360.0);
                if (insideCrescent(obj6, f)) {
                    int obj7 = f2 != 18.0F ? (!Float.isNaN(f2) && !Float.isNaN(18.0F) ? Float.compare(f2, 18.0F) : 1) : 0;
                    if (obj7 >= 0) {
                        int obj8 = f2 != 292.0F ? (!Float.isNaN(f2) && !Float.isNaN(292.0F) ? Float.compare(f2, 292.0F) : -1) : 0;
                        if (obj8 < 0) {
                            int obj9 = (int)((f2 - 18.0F) / 9.785714F);
                            int i4 = Math.min(27, obj9);
                            float[] floats11 = particleAngles;
                            float f3 = (float)Math.toRadians(f2);
                            floats11[i3] = f3;
                            float[] floats12 = particleEndRadii;
                            double d3 = obj6 - 38.0F;
                            double d4 = f - 38.0F;
                            float f4 = (float)Math.hypot(d3, d4);
                            floats12[i3] = f4;
                            float[] floats13 = particleArrivalTimes;
                            float f5 = sectorTime(i4) - 0.03F;
                            float f6 = random.nextFloat() * 0.06F;
                            float f7 = f5 + f6;
                            floats13[i3] = f7;
                            float[] floats14 = particleStartTimes;
                            float f8 = random.nextFloat() * 0.4F;
                            float f9 = 0.1F + f8;
                            floats14[i3] = f9;
                            float[] floats15 = particleSwirlAngles;
                            double pi = Math.PI;
                            double d5 = random.nextFloat() * 0.6;
                            double d6 = 2.2 + d5;
                            float f10 = (float)(pi * d6);
                            floats15[i3] = f10;
                            float[] floats16 = particleStartRadii;
                            float f11 = random.nextFloat() * 480.0F;
                            float f12 = 420.0F + f11;
                            floats16[i3] = f12;
                            float[] floats17 = particleSizes;
                            float f13 = random.nextFloat() * 1.8F;
                            float f14 = 1.3F + f13;
                            floats17[i3] = f14;
                            float[] floats18 = particleAlphas;
                            float f15 = random.nextFloat() * 0.35F;
                            float f16 = 0.65F + f15;
                            floats18[i3] = f16;
                            break;
                        }
                    }
                }
            }
        }


    }
}
