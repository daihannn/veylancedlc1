package ru.veylance.client.util;

import com.mojang.blaze3d.platform.NativeImage;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Random;
import java.util.function.Consumer;
import java.util.function.Supplier;
import java.util.function.ToIntFunction;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.Identifier;

public final class ServerCardBanners {
    public static final int WIDTH = 300;
    public static final int HEIGHT = 116;
    public static final float FADE_START = 0.4F;
    public static final float FADE_END = 0.86F;
    private static final int CACHE_LIMIT = 64;
    private static final Map texturesByKey;
    private static int textureSequence;

    private ServerCardBanners() {
    }

    public static Identifier get(String serverKey, byte[] iconBytes, int fallbackTint) {
        String cacheKey = serverKey + "#" + (iconBytes == null ? 0 : Arrays.hashCode(iconBytes));
        Identifier cachedTexture = (Identifier)texturesByKey.get(cacheKey);
        if (cachedTexture != null) {
            return cachedTexture;
        }

        if (texturesByKey.size() >= 64) {
            releaseAll();
        }

        int[] colors = iconBytes == null ? null : iconPalette(iconBytes);
        if (colors == null) {
            colors = harmony(fallbackTint);
        }

        int[] pixels = render(colors, cacheKey.hashCode(), 300, 116);
        NativeImage nativeImage = new NativeImage(300, 116, true);

        for (int rowIndex = 0; rowIndex < 116; rowIndex++) {
            for (int columnIndex = 0; columnIndex < 300; columnIndex++) {
                nativeImage.setPixel(columnIndex, rowIndex, pixels[rowIndex * 300 + columnIndex]);
            }
        }

        Identifier textureId = Identifier.fromNamespaceAndPath(
            "veylance", "servers/banner_" + Integer.toHexString(cacheKey.hashCode()) + "_" + textureSequence++
        );
        Minecraft.getInstance().getTextureManager().register(textureId, new DynamicTexture(((Supplier)(() -> ServerCardBanners.readValue1196())), nativeImage));
        texturesByKey.put(cacheKey, textureId);
        return textureId;
    }

    public static void releaseAll() {
        TextureManager textureManager = Minecraft.getInstance().getTextureManager();
        Collection col = texturesByKey.values();
        Objects.requireNonNull(textureManager);
        col.forEach(makeConsumer41(textureManager));
        texturesByKey.clear();
    }

    private static int[] iconPalette(byte[] iconBytes) {
        try (NativeImage nativeImage = NativeImage.read(iconBytes)) {
            int width = nativeImage.getWidth();
            int height = nativeImage.getHeight();
            if (width > 0 && height > 0 && width <= 1024 && height <= 1024) {
                int[] result = new int[width * height];

                for (int rowIndex = 0; rowIndex < height; rowIndex++) {
                    for (int columnIndex = 0; columnIndex < width; columnIndex++) {
                        result[rowIndex * width + columnIndex] = nativeImage.getPixel(columnIndex, rowIndex);
                    }
                }

                return palette(result);
            } else {
                return null;
            }
        } catch (Throwable failure) {
            if (!(failure instanceof RuntimeException) && !(failure instanceof IOException)) {
                throw Exceptions.rethrow(failure);
            }

            Exception obj = (Exception)failure;
            return null;
        }

    }

    public static int[] palette(int[] pixels) {
        float[] hueWeights = new float[12];
        float[][] weightedRgb = new float[12][3];

        for (int argb : pixels) {
            if (argb >>> 24 >= 128) {
                int red = argb >> 16 & 0xFF;
                int green = argb >> 8 & 0xFF;
                int blue = argb & 0xFF;
                float[] colorHsv = hsv(red, green, blue);
                if (!(colorHsv[1] < 0.22F) && !(colorHsv[2] < 0.18F)) {
                    int hueBin = Math.min(11, (int)(colorHsv[0] * 12.0F));
                    float weight = colorHsv[1] * colorHsv[2] * colorHsv[2];
                    hueWeights[hueBin] += weight;
                    weightedRgb[hueBin][0] = weightedRgb[hueBin][0] + red * weight;
                    weightedRgb[hueBin][1] = weightedRgb[hueBin][1] + green * weight;
                    weightedRgb[hueBin][2] = weightedRgb[hueBin][2] + blue * weight;
                }
            }
        }

        ArrayList occupiedBins = new ArrayList();

        for (int hueIndex = 0; hueIndex < 12; hueIndex++) {
            if (hueWeights[hueIndex] > 0.0F) {
                occupiedBins.add(hueIndex);
            }
        }

        occupiedBins.sort(makeComparator2(hueWeights));
        if (occupiedBins.isEmpty()) {
            return null;
        }

        float dominantWeight = hueWeights[(Integer)occupiedBins.getFirst()];
        ArrayList colors = new ArrayList();

        for (int selectedBin : (Iterable<Integer>)(Object)(occupiedBins)) {
            if (colors.size() == 3 || hueWeights[selectedBin] < dominantWeight * 0.12F) {
                break;
            }

            float selectedWeight = hueWeights[selectedBin];
            colors.add(
                normalizeColor(
                    rgb(
                        Math.round(weightedRgb[selectedBin][0] / selectedWeight),
                        Math.round(weightedRgb[selectedBin][1] / selectedWeight),
                        Math.round(weightedRgb[selectedBin][2] / selectedWeight)
                    )
                )
            );
        }

        if (colors.size() == 1) {
            return harmony((Integer)colors.getFirst());
        }

        if (colors.size() == 2) {
            colors.add(shiftHue((Integer)colors.getFirst(), 0.09F));
        }

        return colors.stream().mapToInt(((ToIntFunction)((_p0) -> (Integer)_p0))).toArray();
    }

    public static int[] harmony(int color) {
        int baseColor = normalizeColor(color);
        return new int[]{baseColor, shiftHue(baseColor, -0.08F), shiftHue(baseColor, 0.1F)};
    }

    public static int[] render(int[] colors, long seed, int width, int height) {
        Random random = new Random(seed);
        byte blobCount = 5;
        float[] blobX = new float[blobCount];
        float[] blobY = new float[blobCount];
        float[] blobRadius = new float[blobCount];
        float[] blobStrength = new float[blobCount];
        int[] blobColors = new int[blobCount];

        for (int blobIndex = 0; blobIndex < blobCount; blobIndex++) {
            blobX[blobIndex] = 0.08F + 0.84F * random.nextFloat();
            blobY[blobIndex] = -0.15F + 0.65F * random.nextFloat();
            blobRadius[blobIndex] = 0.28F + 0.3F * random.nextFloat();
            blobStrength[blobIndex] = 0.55F + 0.35F * random.nextFloat();
            blobColors[blobIndex] = colors[blobIndex % colors.length];
        }

        int backgroundColor = mix(colors[0], -16052972, 0.84F);
        float aspectRatio = (float)height / width;
        float diagonalOffset = 0.15F + 0.4F * random.nextFloat();
        int[] pixels = new int[width * height];

        for (int rowIndex = 0; rowIndex < height; rowIndex++) {
            float v = (rowIndex + 0.5F) / height;
            float opacity = 1.0F - smooth(0.4F, 0.86F, v);

            for (int columnIndex = 0; columnIndex < width; columnIndex++) {
                float u = (columnIndex + 0.5F) / width;
                float red = backgroundColor >> 16 & 0xFF;
                float green = backgroundColor >> 8 & 0xFF;
                float blue = backgroundColor & 0xFF;

                for (int activeBlob = 0; activeBlob < blobCount; activeBlob++) {
                    float deltaX = u - blobX[activeBlob];
                    float deltaY = (v - blobY[activeBlob]) * aspectRatio;
                    float influence = (float)Math.exp(-(deltaX * deltaX + deltaY * deltaY) / (blobRadius[activeBlob] * blobRadius[activeBlob]) * 2.4F)
                        * blobStrength[activeBlob];
                    red += ((blobColors[activeBlob] >> 16 & 0xFF) - red) * influence;
                    green += ((blobColors[activeBlob] >> 8 & 0xFF) - green) * influence;
                    blue += ((blobColors[activeBlob] & 0xFF) - blue) * influence;
                }

                float diagonalDistance = (u * 0.9F - v * aspectRatio * 1.6F - diagonalOffset) / 0.07F;
                float highlight = (float)Math.exp(-diagonalDistance * diagonalDistance) * 18.0F;
                float verticalShade = 1.0F - 0.3F * v;
                float grain = (random.nextFloat() - 0.5F) * 7.0F;
                red = red * verticalShade + highlight + grain;
                green = green * verticalShade + highlight + grain;
                blue = blue * verticalShade + highlight + grain;
                int alpha = Math.round(255.0F * opacity);
                pixels[rowIndex * width + columnIndex] = alpha << 24 | roundChannel(red) << 16 | roundChannel(green) << 8 | roundChannel(blue);
            }
        }

        return pixels;
    }

    private static int normalizeColor(int color) {
        float[] colorHsv = hsv(color >> 16 & 0xFF, color >> 8 & 0xFF, color & 0xFF);
        return fromHsv(colorHsv[0], Math.clamp(colorHsv[1] * 1.1F, 0.45F, 0.95F), Math.clamp(colorHsv[2], 0.62F, 0.95F));
    }

    private static int shiftHue(int color, float offset) {
        float[] colorHsv = hsv(color >> 16 & 0xFF, color >> 8 & 0xFF, color & 0xFF);
        float shiftedHue = colorHsv[0] + offset;
        return fromHsv(shiftedHue - (float)Math.floor(shiftedHue), colorHsv[1], colorHsv[2]);
    }

    public static float[] hsv(int red, int green, int blue) {
        float redUnit = red / 255.0F;
        float greenUnit = green / 255.0F;
        float blueUnit = blue / 255.0F;
        float maximum = Math.max(redUnit, Math.max(greenUnit, blueUnit));
        float minimum = Math.min(redUnit, Math.min(greenUnit, blueUnit));
        float chroma = maximum - minimum;
        float hue = 0.0F;
        if (chroma > 0.0F) {
            if (maximum == redUnit) {
                hue = (greenUnit - blueUnit) / chroma % 6.0F;
            } else if (maximum == greenUnit) {
                hue = (blueUnit - redUnit) / chroma + 2.0F;
            } else {
                hue = (redUnit - greenUnit) / chroma + 4.0F;
            }

            hue /= 6.0F;
            if (hue < 0.0F) {
                hue++;
            }
        }

        return new float[]{hue, maximum == 0.0F ? 0.0F : chroma / maximum, maximum};
    }

    private static int fromHsv(float hue, float saturation, float value) {
        float sector = hue * 6.0F;
        float chroma = value * saturation;
        float secondary = chroma * (1.0F - Math.abs(sector % 2.0F - 1.0F));
        float offset = value - chroma;
        float red;
        float green;
        float blue;
        switch ((int)sector % 6) {
            case 0:
                red = chroma;
                green = secondary;
                blue = 0.0F;
                break;
            case 1:
                red = secondary;
                green = chroma;
                blue = 0.0F;
                break;
            case 2:
                red = 0.0F;
                green = chroma;
                blue = secondary;
                break;
            case 3:
                red = 0.0F;
                green = secondary;
                blue = chroma;
                break;
            case 4:
                red = secondary;
                green = 0.0F;
                blue = chroma;
                break;
            default:
                red = chroma;
                green = 0.0F;
                blue = secondary;
        }

        return rgb(Math.round((red + offset) * 255.0F), Math.round((green + offset) * 255.0F), Math.round((blue + offset) * 255.0F));
    }

    private static int rgb(int red, int green, int blue) {
        return 0xFF000000 | clampChannel(red) << 16 | clampChannel(green) << 8 | clampChannel(blue);
    }

    private static int roundChannel(float value) {
        return Math.max(0, Math.min(255, Math.round(value)));
    }

    private static int clampChannel(int value) {
        return Math.max(0, Math.min(255, value));
    }

    private static int mix(int fromColor, int toColor, float fraction) {
        int red = Math.round((fromColor >> 16 & 0xFF) * (1.0F - fraction) + (toColor >> 16 & 0xFF) * fraction);
        int green = Math.round((fromColor >> 8 & 0xFF) * (1.0F - fraction) + (toColor >> 8 & 0xFF) * fraction);
        int blue = Math.round((fromColor & 0xFF) * (1.0F - fraction) + (toColor & 0xFF) * fraction);
        return 0xFF000000 | red << 16 | green << 8 | blue;
    }

    private static float smooth(float edge0, float edge1, float value) {
        float fraction = Math.clamp((value - edge0) / (edge1 - edge0), 0.0F, 1.0F);
        return fraction * fraction * (3.0F - 2.0F * fraction);
    }

    private static int compareHueWeights(float[] weights, Integer first, Integer second) {
        return Float.compare(weights[second], weights[first]);
    }

    private static String textureLabel() {
        return "Veylance server banner";
    }

    public static Consumer<Identifier> makeConsumer41(TextureManager textureManager) {
        return (_p0) -> { textureManager.release((Identifier)_p0); };
    }

    public static Comparator<Integer> makeComparator2(float[] floats) {
        return (_p0, _p1) -> ServerCardBanners.readValue1197(floats, (Integer)_p0, (Integer)_p1);
    }

    public static String readValue1196() {
        return textureLabel();
    }

    public static int readValue1197(float[] floats, Integer i, Integer i2) {
        return compareHueWeights(floats, i, i2);
    }

    static {
        HashMap obj = new HashMap();
        texturesByKey = obj;
    }

}
