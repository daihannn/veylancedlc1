package ru.veylance.client.util;
import ru.veylance.client.cosmetic.CosmeticMesh;

import com.mojang.blaze3d.platform.NativeImage;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.Identifier;

public final class VehicleMaterialAtlas implements CosmeticMesh.Tex {
    public static final VehicleMaterialAtlas INSTANCE;
    public static final int SIZE = 1024;
    public static final float[] PAINT_UV;
    public static final float[] CARBON_UV;
    public static final float[] GRILLE_UV;
    public static final float[] TIRE_UV;
    public static final float[] GLASS_UV;
    public static final float[] METAL_UV;
    public static final float[] PERFORATED_UV;
    public static final float[] WHITE_UV;
    private volatile int[] cachedPixels;
    private volatile Identifier textureId;
    private static final int PAINT_STRIP_OFFSET = 4;
    private static final int PAINT_STRIP_STRIDE = 42;
    private static final int PAINT_STRIP_WIDTH = 36;
    private static final float[] UPPER_SKY_RGB;
    private static final float[] HORIZON_SKY_RGB;
    private static final float[] HORIZON_GROUND_RGB;
    private static final float[] GROUND_EDGE_RGB;
    private static final float[] LOWER_GROUND_RGB;
    private static final float[] GLASS_BASE_RGB;

    private VehicleMaterialAtlas() {
    }

    @Override
    public int width() {
        return 1024;
    }

    @Override
    public int height() {
        return 1024;
    }

    @Override
    public int[] pixels() {
        int[] pixelsSnapshot = this.cachedPixels;
        if (pixelsSnapshot != null) {
            return pixelsSnapshot;
        }

        synchronized (this) {
            if (this.cachedPixels != null) {
                return this.cachedPixels;
            }

            int[] generatedPixels = new int[1048576];
            fillPaint(generatedPixels, 0, 0, 256, 512);
            fillCarbon(generatedPixels, 256, 0, 256, 512);
            fillGrille(generatedPixels, 512, 0, 256, 512);
            fillTire(generatedPixels, 768, 0, 256, 512);
            fillGlass(generatedPixels, 0, 512, 256, 512);
            fillMetal(generatedPixels, 256, 512, 256, 512);
            fillPerforated(generatedPixels, 512, 512, 256, 512);
            fillWhite(generatedPixels, 768, 512, 256, 512);
            this.cachedPixels = generatedPixels;
            return generatedPixels;
        }
    }

    @Override
    public synchronized Identifier id() {
        if (this.textureId == null) {
            Identifier atlasId = Identifier.fromNamespaceAndPath("veylance", "cosmetics/vehicle_atlas_hd");
            int[] pixelsSnapshot = this.pixels();
            NativeImage nativeImage = new NativeImage(1024, 1024, true);

            for (int rowIndex = 0; rowIndex < 1024; rowIndex++) {
                for (int columnIndex = 0; columnIndex < 1024; columnIndex++) {
                    nativeImage.setPixel(columnIndex, rowIndex, pixelsSnapshot[rowIndex * 1024 + columnIndex]);
                }
            }

            Minecraft.getInstance().getTextureManager().register(atlasId, new DynamicTexture(((Supplier)(() -> VehicleMaterialAtlas.readValue548())), nativeImage));
            this.textureId = atlasId;
        }

        return this.textureId;
    }

    public static float paintRow(float normalUp) {
        return PAINT_UV[1] + (PAINT_UV[3] - PAINT_UV[1]) * (1.0F - clamp(normalUp, -1.0F, 1.0F)) * 0.5F;
    }

    public static float[] surroundings(float normalUp) {
        float elevationDegrees = (float)Math.toDegrees(Math.asin(clamp(normalUp, -1.0F, 1.0F)));
        float[] environmentRgb = new float[3];

        for (int channelIndex = 0; channelIndex < 3; channelIndex++) {
            if (elevationDegrees >= 0.0F) {
                float skyChannel = HORIZON_SKY_RGB[channelIndex]
                    + (UPPER_SKY_RGB[channelIndex] - HORIZON_SKY_RGB[channelIndex]) * smooth(8.0F, 50.0F, elevationDegrees);
                environmentRgb[channelIndex] = HORIZON_GROUND_RGB[channelIndex]
                    + (skyChannel - HORIZON_GROUND_RGB[channelIndex]) * smooth(5.5F, 8.5F, elevationDegrees);
            } else {
                float groundChannel = GROUND_EDGE_RGB[channelIndex]
                    + (LOWER_GROUND_RGB[channelIndex] - GROUND_EDGE_RGB[channelIndex]) * smooth(0.0F, 14.0F, -elevationDegrees);
                environmentRgb[channelIndex] = groundChannel * (1.0F - 0.75F * smooth(35.0F, 80.0F, -elevationDegrees));
            }
        }

        return environmentRgb;
    }

    public static int glass(float normalUp) {
        float[] environmentRgb = surroundings(normalUp);
        float reflectionAmount = 0.18F + 0.1F * smooth(0.25F, 0.6F, normalUp);
        return rgb(
            GLASS_BASE_RGB[0] * (1.0F - reflectionAmount) + environmentRgb[0] * reflectionAmount,
            GLASS_BASE_RGB[1] * (1.0F - reflectionAmount) + environmentRgb[1] * reflectionAmount,
            GLASS_BASE_RGB[2] * (1.0F - reflectionAmount) + environmentRgb[2] * reflectionAmount
        );
    }

    private static void fillPaint(int[] pixels, int originX, int originY, int width, int height) {
        for (VehicleMaterialAtlas.Paint paint : VehicleMaterialAtlas.Paint.values()) {
            for (int rowIndex = 0; rowIndex < height; rowIndex++) {
                float atlasV = (originY + rowIndex + 0.5F) / 1024.0F;
                float normalUp = 1.0F - 2.0F * (atlasV - PAINT_UV[1]) / (PAINT_UV[3] - PAINT_UV[1]);
                float elevationDegrees = (float)Math.toDegrees(Math.asin(clamp(normalUp, -1.0F, 1.0F)));
                float[] environmentRgb = surroundings(normalUp);
                float specularHighlight = (float)Math.exp(-Math.pow((elevationDegrees - 25.0F) / 4.0F, 2.0)) * 0.5F;
                float groundShade = 1.0F - 0.22F * smooth(0.0F, 60.0F, -elevationDegrees);
                int paintColor;
                if (paint == VehicleMaterialAtlas.Paint.PLAIN) {
                    float plainBrightness = 0.76F + 0.24F * smooth(-20.0F, 30.0F, elevationDegrees);
                    paintColor = rgb(plainBrightness, plainBrightness, plainBrightness);
                } else {
                    float baseRed = (paint.baseColor >> 16 & 0xFF) / 255.0F;
                    float baseGreen = (paint.baseColor >> 8 & 0xFF) / 255.0F;
                    float baseBlue = (paint.baseColor & 0xFF) / 255.0F;
                    float reflectionAmount = paint.reflectionMix;
                    paintColor = rgb(
                        baseRed * groundShade * (1.0F - reflectionAmount) + (environmentRgb[0] + specularHighlight) * reflectionAmount,
                        baseGreen * groundShade * (1.0F - reflectionAmount) + (environmentRgb[1] + specularHighlight * 0.96F) * reflectionAmount,
                        baseBlue * groundShade * (1.0F - reflectionAmount) + (environmentRgb[2] + specularHighlight * 0.88F) * reflectionAmount
                    );
                }

                int stripStart = originX + 4 + 42 * paint.ordinal();

                for (int columnIndex = stripStart - 3; columnIndex < stripStart + 36 + 3 && columnIndex < originX + width; columnIndex++) {
                    pixels[(originY + rowIndex) * 1024 + columnIndex] = paintColor;
                }
            }
        }
    }

    private static void fillCarbon(int[] pixels, int originX, int originY, int width, int height) {
        for (int rowIndex = 0; rowIndex < height; rowIndex++) {
            for (int columnIndex = 0; columnIndex < width; columnIndex++) {
                float weaveBrightness = (columnIndex / 3 + rowIndex / 3 & 3) < 2
                    ? 0.52F + 0.36F * (float)Math.sin(columnIndex % 6 / 6.0 * Math.PI)
                    : 0.34F + 0.28F * (float)Math.sin(rowIndex % 6 / 6.0 * Math.PI);
                int red = Math.round(weaveBrightness * 222.0F);
                int green = Math.round(weaveBrightness * 230.0F);
                int blue = Math.round(weaveBrightness * 244.0F);
                pixels[(originY + rowIndex) * 1024 + originX + columnIndex] = 0xFF000000 | red << 16 | green << 8 | blue;
            }
        }
    }

    private static void fillGrille(int[] pixels, int originX, int originY, int width, int height) {
        for (int rowIndex = 0; rowIndex < height; rowIndex++) {
            for (int columnIndex = 0; columnIndex < width; columnIndex++) {
                int cellRow = rowIndex % 12;
                int staggerOffset = (rowIndex / 12 & 1) * 6;
                float cellXDistance = Math.abs((columnIndex + staggerOffset) % 12 - 5.5F) / 5.5F;
                float cellYDistance = Math.abs(cellRow - 5.5F) / 5.5F;
                int brightness = Math.max(cellXDistance, cellYDistance * 0.866F + cellXDistance * 0.5F) > 0.74F ? 185 : 22;
                pixels[(originY + rowIndex) * 1024 + originX + columnIndex] = 0xFF000000 | brightness << 16 | brightness + 4 << 8 | brightness + 10;
            }
        }
    }

    private static void fillTire(int[] pixels, int originX, int originY, int width, int height) {
        for (int rowIndex = 0; rowIndex < height; rowIndex++) {
            for (int columnIndex = 0; columnIndex < width; columnIndex++) {
                float centerDistance = Math.abs((float)columnIndex / (width - 1) - 0.5F);
                boolean longitudinalGroove = Math.abs(centerDistance - 0.13F) < 0.028F || Math.abs(centerDistance - 0.28F) < 0.024F;
                boolean crossGroove = (int)(rowIndex + centerDistance * 76.0F) % 18 < 3 && centerDistance > 0.04F && centerDistance < 0.45F;
                float surfaceNoise = (pixelNoise(columnIndex * 3, rowIndex * 3) - 0.5F) * 0.055F;
                float brightness = (!longitudinalGroove && !crossGroove ? 0.88F : 0.34F) + surfaceNoise;
                int channelValue = Math.round(clampUnit(brightness) * 228.0F);
                pixels[(originY + rowIndex) * 1024 + originX + columnIndex] = 0xFF000000
                    | channelValue << 16
                    | channelValue << 8
                    | Math.min(255, channelValue + 6);
            }
        }
    }

    private static void fillGlass(int[] pixels, int originX, int originY, int width, int height) {
        for (int rowIndex = 0; rowIndex < height; rowIndex++) {
            float verticalFraction = (float)rowIndex / (height - 1);

            for (int columnIndex = 0; columnIndex < width; columnIndex++) {
                float horizontalFraction = (float)columnIndex / (width - 1);
                if (Math.min(Math.min(horizontalFraction, 1.0F - horizontalFraction), Math.min(verticalFraction, 1.0F - verticalFraction)) < 0.032F) {
                    pixels[(originY + rowIndex) * 1024 + originX + columnIndex] = -15065822;
                } else {
                    float upperBrightness = 1.0F - 0.16F * smooth(0.0F, 0.52F, verticalFraction);
                    float horizonDip = (float)Math.exp(-Math.pow((verticalFraction - 0.66F) / 0.07F, 2.0));
                    float lowerBrightness = 0.66F + 0.08F * smooth(0.7F, 1.0F, verticalFraction);
                    float brightness = upperBrightness + (lowerBrightness - upperBrightness) * smooth(0.56F, 0.64F, verticalFraction) - 0.14F * horizonDip;
                    float reflectionHighlight = (float)Math.exp(-Math.pow((horizontalFraction * 0.5F + verticalFraction * 0.85F - 0.42F) / 0.2F, 2.0));
                    brightness = Math.min(1.0F, brightness + 0.1F * reflectionHighlight * (1.0F - smooth(0.5F, 0.7F, verticalFraction)));
                    pixels[(originY + rowIndex) * 1024 + originX + columnIndex] = rgb(
                        brightness, brightness, brightness * (1.0F + 0.03F * (1.0F - verticalFraction))
                    );
                }
            }
        }
    }

    private static void fillMetal(int[] pixels, int originX, int originY, int width, int height) {
        for (int rowIndex = 0; rowIndex < height; rowIndex++) {
            float rowNoise = (pixelNoise(0, rowIndex) - 0.5F) * 0.1F;
            float rowBrightness = 0.8F + 0.14F * (float)Math.sin(rowIndex * 0.05F) + rowNoise;

            for (int columnIndex = 0; columnIndex < width; columnIndex++) {
                float brightness = clampUnit(rowBrightness + (pixelNoise(columnIndex, rowIndex) - 0.5F) * 0.025F);
                int red = Math.round(brightness * 234.0F);
                int green = Math.round(brightness * 240.0F);
                int blue = Math.round(brightness * 254.0F);
                pixels[(originY + rowIndex) * 1024 + originX + columnIndex] = 0xFF000000 | red << 16 | green << 8 | blue;
            }
        }
    }

    private static void fillPerforated(int[] pixels, int originX, int originY, int width, int height) {
        for (int rowIndex = 0; rowIndex < height; rowIndex++) {
            for (int columnIndex = 0; columnIndex < width; columnIndex++) {
                float brightness = (columnIndex % 8 == 3 && rowIndex % 8 == 3 ? 0.48F : 0.86F) + (pixelNoise(columnIndex, rowIndex) - 0.5F) * 0.07F;
                int channelValue = Math.round(clampUnit(brightness) * 212.0F);
                pixels[(originY + rowIndex) * 1024 + originX + columnIndex] = 0xFF000000 | channelValue << 16 | channelValue << 8 | channelValue + 4;
            }
        }
    }

    private static void fillWhite(int[] pixels, int originX, int originY, int width, int height) {
        for (int rowIndex = 0; rowIndex < height; rowIndex++) {
            for (int columnIndex = 0; columnIndex < width; columnIndex++) {
                pixels[(originY + rowIndex) * 1024 + originX + columnIndex] = -1;
            }
        }
    }

    private static float pixelNoise(int x, int y) {
        int mixedCoordinates = x * 374761393 + y * 668265263;
        mixedCoordinates = (mixedCoordinates ^ mixedCoordinates >>> 13) * 1274126177;
        return ((mixedCoordinates ^ mixedCoordinates >>> 16) & 65535) / 65535.0F;
    }

    private static float clampUnit(float value) {
        return Math.max(0.0F, Math.min(1.0F, value));
    }

    private static float clamp(float value, float minimum, float maximum) {
        return Math.max(minimum, Math.min(maximum, value));
    }

    private static float smooth(float edge0, float edge1, float value) {
        float fraction = clampUnit((value - edge0) / (edge1 - edge0));
        return fraction * fraction * (3.0F - 2.0F * fraction);
    }

    private static int rgb(float red, float green, float blue) {
        return 0xFF000000 | Math.round(clampUnit(red) * 255.0F) << 16 | Math.round(clampUnit(green) * 255.0F) << 8 | Math.round(clampUnit(blue) * 255.0F);
    }

    private static String textureLabel() {
        return "Veylance vehicle atlas HD";
    }

    public static String readValue548() {
        return textureLabel();
    }

    static {
        VehicleMaterialAtlas instance = new VehicleMaterialAtlas();
        INSTANCE = instance;
        float[] paintUv = new float[]{0.012F, 0.012F, 0.238F, 0.488F};
        PAINT_UV = paintUv;
        float[] carbonUv = new float[]{0.262F, 0.012F, 0.488F, 0.488F};
        CARBON_UV = carbonUv;
        float[] grilleUv = new float[]{0.512F, 0.012F, 0.738F, 0.488F};
        GRILLE_UV = grilleUv;
        float[] tireUv = new float[]{0.762F, 0.012F, 0.988F, 0.488F};
        TIRE_UV = tireUv;
        float[] glassUv = new float[]{0.012F, 0.512F, 0.238F, 0.988F};
        GLASS_UV = glassUv;
        float[] metalUv = new float[]{0.262F, 0.512F, 0.488F, 0.988F};
        METAL_UV = metalUv;
        float[] perforatedUv = new float[]{0.512F, 0.512F, 0.738F, 0.988F};
        PERFORATED_UV = perforatedUv;
        float[] whiteUv = new float[]{0.762F, 0.512F, 0.988F, 0.988F};
        WHITE_UV = whiteUv;
        float[] upperSkyRgb = new float[]{0.46F, 0.63F, 0.95F};
        UPPER_SKY_RGB = upperSkyRgb;
        float[] horizonSkyRgb = new float[]{0.84F, 0.9F, 0.98F};
        HORIZON_SKY_RGB = horizonSkyRgb;
        float[] horizonGroundRgb = new float[]{0.2F, 0.25F, 0.21F};
        HORIZON_GROUND_RGB = horizonGroundRgb;
        float[] groundEdgeRgb = new float[]{0.13F, 0.16F, 0.12F};
        GROUND_EDGE_RGB = groundEdgeRgb;
        float[] lowerGroundRgb = new float[]{0.33F, 0.34F, 0.3F};
        LOWER_GROUND_RGB = lowerGroundRgb;
        float[] glassBaseRgb = new float[]{0.03F, 0.04F, 0.055F};
        GLASS_BASE_RGB = glassBaseRgb;
    }

    public enum Paint {
        PLAIN(-1, 0.0F),
        OBSIDIAN(-15855596, 0.36F),
        BLUE(-15052876, 0.28F),
        SILVER(-3551530, 0.3F),
        ORANGE(-34294, 0.22F),
        RED(-2613720, 0.14F);

        public final int baseColor;
        public final float reflectionMix;

        Paint(int baseColor, float reflectionMix) {
            this.baseColor = baseColor;
            this.reflectionMix = reflectionMix;
        }

        public float u() {
            return (4 + 42 * this.ordinal() + 18.0F) / 1024.0F;
        }

        private static VehicleMaterialAtlas.Paint[] $values() {
            return new VehicleMaterialAtlas.Paint[]{PLAIN, OBSIDIAN, BLUE, SILVER, ORANGE, RED};
        }
    }

}
