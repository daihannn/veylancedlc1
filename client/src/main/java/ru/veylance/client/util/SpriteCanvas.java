package ru.veylance.client.util;

import java.util.function.IntPredicate;
import java.util.function.IntUnaryOperator;

public final class SpriteCanvas {
    public final int width;
    public final int height;
    private final int originX;
    private final int originY;
    private final int[] pixels;

    public SpriteCanvas(int width, int height, int originX, int originY) {
        this.width = width;
        this.height = height;
        this.originX = originX;
        this.originY = originY;
        this.pixels = new int[width * height];
    }

    public int originX() {
        return this.originX;
    }

    public int originY() {
        return this.originY;
    }

    public static float noise(int x, int y) {
        int mixedCoordinates = x * 374761393 + y * 668265263;
        mixedCoordinates = (mixedCoordinates ^ mixedCoordinates >>> 13) * 1274126177;
        return ((mixedCoordinates ^ mixedCoordinates >>> 16) & 65535) / 65535.0F;
    }

    public int get(int x, int y) {
        return x >= 0 && y >= 0 && x < this.width && y < this.height ? this.pixels[y * this.width + x] : 0;
    }

    public void set(int x, int y, int argb) {
        if (x >= 0 && y >= 0 && x < this.width && y < this.height) {
            this.pixels[y * this.width + x] = argb;
        }
    }

    public PixelModelPrimitives.Art art() {
        return PixelModelPrimitives.art(this.width, this.height, (int[])this.pixels.clone());
    }

    public SpriteCanvas blank() {
        return new SpriteCanvas(this.width, this.height, this.originX, this.originY);
    }

    public void stamp(SpriteCanvas source) {
        for (int pixelIndex = 0; pixelIndex < this.pixels.length; pixelIndex++) {
            if (source.pixels[pixelIndex] != 0) {
                this.pixels[pixelIndex] = source.pixels[pixelIndex];
            }
        }
    }

    public static int mix(int fromColor, int toColor, float fraction) {
        int red = Math.round(lerp(fromColor >> 16 & 0xFF, toColor >> 16 & 0xFF, fraction));
        int green = Math.round(lerp(fromColor >> 8 & 0xFF, toColor >> 8 & 0xFF, fraction));
        int blue = Math.round(lerp(fromColor & 0xFF, toColor & 0xFF, fraction));
        return fromColor & 0xFF000000 | red << 16 | green << 8 | blue;
    }

    private static float lerp(float from, float to, float fraction) {
        return from + (to - from) * fraction;
    }

    public SpriteCanvas take(IntPredicate predicate) {
        SpriteCanvas extracted = new SpriteCanvas(this.width, this.height, this.originX, this.originY);

        for (int pixelIndex = 0; pixelIndex < this.pixels.length; pixelIndex++) {
            if (this.pixels[pixelIndex] != 0 && predicate.test(this.pixels[pixelIndex])) {
                extracted.pixels[pixelIndex] = this.pixels[pixelIndex];
                this.pixels[pixelIndex] = 0;
            }
        }

        return extracted;
    }

    public void feather(float x0, float y0, float x1, float y1, float halfWidth, SpriteCanvas.Ink ink) {
        this.blade(x0, y0, x1, y1, halfWidth, 0.7F, 0.65F, ink);
    }

    public void stroke(float x0, float y0, float x1, float y1, float halfWidth, SpriteCanvas.Ink ink) {
        this.blade(x0, y0, x1, y1, halfWidth, 1.0F, 1.0F, ink);
    }

    public void blade(float x0, float y0, float x1, float y1, float halfWidth, float rootScale, float taperStart, SpriteCanvas.Ink ink) {
        this.drawProfiledStroke(x0, y0, x1, y1, halfWidth, makeProfile(taperStart, rootScale), ink);
    }

    public void shard(float x0, float y0, float x1, float y1, float halfWidth, float peakFraction, SpriteCanvas.Ink ink) {
        this.drawProfiledStroke(x0, y0, x1, y1, halfWidth, makeProfile2(halfWidth, peakFraction), ink);
    }

    private void drawProfiledStroke(float x0, float y0, float x1, float y1, float halfWidth, SpriteCanvas.Profile profile, SpriteCanvas.Ink ink) {
        float deltaX = x1 - x0;
        float deltaY = y1 - y0;
        float length = (float)Math.sqrt(deltaX * deltaX + deltaY * deltaY);
        if (!(length < 1.0E-4F)) {
            int minimumX = (int)Math.floor(this.originX + Math.min(x0, x1) - halfWidth - 1.0F);
            int maximumX = (int)Math.ceil(this.originX + Math.max(x0, x1) + halfWidth + 1.0F);
            int minimumY = (int)Math.floor(this.originY - Math.max(y0, y1) - halfWidth - 1.0F);
            int maximumY = (int)Math.ceil(this.originY - Math.min(y0, y1) + halfWidth + 1.0F);

            for (int pixelY = Math.max(0, minimumY); pixelY <= Math.min(this.height - 1, maximumY); pixelY++) {
                for (int pixelX = Math.max(0, minimumX); pixelX <= Math.min(this.width - 1, maximumX); pixelX++) {
                    float relativeX = pixelX + 0.5F - this.originX - x0;
                    float relativeY = this.originY - (pixelY + 0.5F) - y0;
                    float lengthFraction = (relativeX * deltaX + relativeY * deltaY) / (length * length);
                    float signedDistance = (relativeX * -deltaY + relativeY * deltaX) / length;
                    if (!(lengthFraction < 0.0F) && !(lengthFraction > 1.0F)) {
                        float profileHalfWidth = halfWidth * profile.at(lengthFraction);
                        if (!(Math.abs(signedDistance) > profileHalfWidth)) {
                            int argb = ink.at(pixelX, pixelY, lengthFraction, profileHalfWidth < 1.0E-4F ? 0.0F : signedDistance / profileHalfWidth);
                            if (argb != 0) {
                                this.pixels[pixelY * this.width + pixelX] = argb;
                            }
                        }
                    }
                }
            }
        }
    }

    public void web(float[] anglesDegrees, float[] radii, float indent, SpriteCanvas.Ink ink) {
        float maximumRadius = 0.0F;

        for (float radius : radii) {
            maximumRadius = Math.max(maximumRadius, radius);
        }

        for (int pixelY = 0; pixelY < this.height; pixelY++) {
            for (int pixelX = 0; pixelX < this.width; pixelX++) {
                float relativeX = pixelX + 0.5F - this.originX;
                float relativeY = this.originY - (pixelY + 0.5F);
                float distance = (float)Math.sqrt(relativeX * relativeX + relativeY * relativeY);
                if (!(distance > maximumRadius)) {
                    float angleDegrees = (float)Math.toDegrees(Math.atan2(relativeY, relativeX));

                    while (angleDegrees < anglesDegrees[0] - 0.001F) {
                        angleDegrees += 360.0F;
                    }

                    while (angleDegrees > anglesDegrees[0] + 360.0F) {
                        angleDegrees -= 360.0F;
                    }

                    for (int sectorIndex = 0; sectorIndex + 1 < anglesDegrees.length; sectorIndex++) {
                        if (!(angleDegrees < anglesDegrees[sectorIndex]) && !(angleDegrees > anglesDegrees[sectorIndex + 1])) {
                            float sectorFraction = (angleDegrees - anglesDegrees[sectorIndex]) / (anglesDegrees[sectorIndex + 1] - anglesDegrees[sectorIndex]);
                            float boundaryRadius = radii[sectorIndex]
                                + (radii[sectorIndex + 1] - radii[sectorIndex]) * sectorFraction
                                - indent * (float)Math.sin(Math.PI * sectorFraction);
                            if (!(distance > boundaryRadius)) {
                                int argb = ink.at(pixelX, pixelY, distance / boundaryRadius, sectorIndex + sectorFraction);
                                if (argb != 0) {
                                    this.pixels[pixelY * this.width + pixelX] = argb;
                                }
                            }
                            break;
                        }
                    }
                }
            }
        }
    }

    public void rim(IntUnaryOperator colorOperator) {
        int[] outlinedPixels = (int[])this.pixels.clone();

        for (int pixelY = 0; pixelY < this.height; pixelY++) {
            for (int pixelX = 0; pixelX < this.width; pixelX++) {
                int argb = this.pixels[pixelY * this.width + pixelX];
                if (argb != 0
                    && (
                        this.get(pixelX - 1, pixelY) == 0
                            || this.get(pixelX + 1, pixelY) == 0
                            || this.get(pixelX, pixelY - 1) == 0
                            || this.get(pixelX, pixelY + 1) == 0
                    )) {
                    outlinedPixels[pixelY * this.width + pixelX] = colorOperator.applyAsInt(argb);
                }
            }
        }

        System.arraycopy(outlinedPixels, 0, this.pixels, 0, outlinedPixels.length);
    }

    private static float shardWidth(float halfWidth, float peakFraction, float fraction) {
        return Math.max(0.55F / halfWidth, fraction < peakFraction ? fraction / peakFraction : (1.0F - fraction) / (1.0F - peakFraction));
    }

    private static float bladeWidth(float taperStart, float rootScale, float fraction) {
        float taperScale = !(taperStart >= 1.0F) && !(fraction <= taperStart)
            ? (float)Math.sqrt(Math.max(0.0, 1.0 - Math.pow((fraction - taperStart) / (1.0F - taperStart), 2.0)))
            : 1.0F;
        return taperScale * (rootScale + (1.0F - rootScale) * Math.min(1.0F, fraction / 0.3F));
    }

    public static SpriteCanvas.Profile makeProfile(float f, float f2) {
        return (_p0) -> SpriteCanvas.readValue1190(f, f2, _p0);
    }

    public static SpriteCanvas.Profile makeProfile2(float f, float f2) {
        return (_p0) -> SpriteCanvas.readValue1191(f, f2, _p0);
    }

    public static float readValue1190(float f, float f2, float f3) {
        return bladeWidth(f, f2, f3);
    }

    public static float readValue1191(float f, float f2, float f3) {
        return shardWidth(f, f2, f3);
    }

    public interface Ink {
        public int at(int i, int i2, float f, float f2);
    }

    public interface Profile {
        public float at(float f);
    }

    public record Ramp(int... tones) {
        public int at(float fraction, int x, int y) {
            return this.at(fraction, x, y, 0.8F);
        }

        public int at(float fraction, int x, int y, float ditherStrength) {
            float obj = Math.max(0.0F, Math.min(1.0F, fraction)) * (this.tones.length - 1);
            int i = Math.min(this.tones.length - 1, (int)obj);
            float f = 0.5F + (SpriteCanvas.noise(x, y) - 0.5F) * ditherStrength;
            return 0xFF000000 | this.tones[Math.min(this.tones.length - 1, i + (obj - i > f ? 1 : 0))];
        }

        public int flat(float fraction) {
            return 0xFF000000 | this.tones[Math.round(Math.max(0.0F, Math.min(1.0F, fraction)) * (this.tones.length - 1))];
        }

        public int top() {
            return 0xFF000000 | this.tones[this.tones.length - 1];
        }

        @Override
        public final String toString() {
            return RecordSupport.toString(this, SpriteCanvas.Ramp.class, "tones", "1:tones");
        }

        @Override
        public final int hashCode() {
            return RecordSupport.hashCode(this, SpriteCanvas.Ramp.class, "tones", "1:tones");
        }

        @Override
        public final boolean equals(Object other) {
            return RecordSupport.equals(this, other, SpriteCanvas.Ramp.class, "tones", "1:tones");
        }
    }

}
