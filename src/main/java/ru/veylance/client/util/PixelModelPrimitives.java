package ru.veylance.client.util;
import ru.veylance.client.cosmetic.CosmeticMesh;


public final class PixelModelPrimitives {
    public static final int POSITIVE_Z = 0;
    public static final int NEGATIVE_Z = 1;
    public static final int POSITIVE_X = 2;
    public static final int NEGATIVE_X = 3;
    public static final int POSITIVE_Y = 4;
    public static final int NEGATIVE_Y = 5;

    private PixelModelPrimitives() {
    }

    public static PixelModelPrimitives.Art parseArt(String palette, String... rows) {
        int[] paletteColors = new int[128];

        for (String entry : palette.trim().split("\\s+")) {
            String hexColor = entry.substring(2);
            paletteColors[entry.charAt(0)] = hexColor.length() > 6 ? (int)Long.parseLong(hexColor, 16) : 0xFF000000 | Integer.parseInt(hexColor, 16);
        }

        int width = rows[0].length();
        int[] pixels = new int[width * rows.length];

        for (int rowIndex = 0; rowIndex < rows.length; rowIndex++) {
            if (rows[rowIndex].length() != width) {
                throw new IllegalArgumentException("Row " + rowIndex + " is " + rows[rowIndex].length() + " wide, not " + width + ": " + rows[rowIndex]);
            }

            for (int columnIndex = 0; columnIndex < width; columnIndex++) {
                char symbol = rows[rowIndex].charAt(columnIndex);
                if (symbol != '.') {
                    if (paletteColors[symbol] == 0) {
                        throw new IllegalArgumentException("No colour for '" + symbol + "' in row " + rowIndex);
                    }

                    pixels[rowIndex * width + columnIndex] = paletteColors[symbol];
                }
            }
        }

        return new PixelModelPrimitives.Art(width, rows.length, pixels);

    }

    public static PixelModelPrimitives.Art art(int width, int height, int[] pixels) {
        return new PixelModelPrimitives.Art(width, height, pixels);
    }

    public static int rgb(int color) {
        return 0xFF000000 | color;
    }

    public static PixelModelPrimitives.Skin flat(int color) {
        return makeReturn318(color);
    }

    private static float noise1D(int seed) {
        int mixedSeed = seed * 374761393;
        mixedSeed = (mixedSeed ^ mixedSeed >>> 13) * 1274126177;
        return ((mixedSeed ^ mixedSeed >>> 16) & 65535) / 65535.0F;
    }

    public static PixelModelPrimitives.Skin tones(int dark, int middle, int light) {
        return makeSkin8(new int[]{0xFF000000 | dark, 0xFF000000 | middle, 0xFF000000 | light});
    }

    public static PixelModelPrimitives.Skin on(PixelModelPrimitives.Skin base, int face, PixelModelPrimitives.Art art) {
        return makeReturn319(face, art, base);
    }

    public static void box(CosmeticMesh mesh, float x, float y, float z, int width, int height, int depth, PixelModelPrimitives.Skin skin) {
        boxInflated(mesh, x, y, z, width, height, depth, 0.0F, skin);
    }

    public static void boxInflated(CosmeticMesh mesh, float x, float y, float z, int width, int height, int depth, float padding, PixelModelPrimitives.Skin skin) {
        float minimumX = x - padding;
        float minimumY = y - padding;
        float minimumZ = z - padding;
        float maximumX = x + width + padding;
        float maximumY = y + height + padding;
        float maximumZ = z + depth + padding;
        float stepX = (maximumX - minimumX) / width;
        float stepY = (maximumY - minimumY) / height;
        float stepZ = (maximumZ - minimumZ) / depth;

        for (int rowIndex = 0; rowIndex < height; rowIndex++) {
            float rowTop = maximumY - rowIndex * stepY;
            float rowBottom = rowTop - stepY;
            int positiveZStart = 0;

            while (positiveZStart < width) {
                int positiveZColor = skin.at(0, positiveZStart, rowIndex, width, height);
                int positiveZEnd = run(skin, 0, positiveZStart, rowIndex, width, height, positiveZColor);
                emitQuad(
                    mesh,
                    minimumX + positiveZStart * stepX,
                    rowTop,
                    maximumZ,
                    minimumX + positiveZEnd * stepX,
                    rowTop,
                    maximumZ,
                    minimumX + positiveZEnd * stepX,
                    rowBottom,
                    maximumZ,
                    minimumX + positiveZStart * stepX,
                    rowBottom,
                    maximumZ,
                    0.0F,
                    0.0F,
                    1.0F,
                    positiveZColor
                );
                positiveZStart = positiveZEnd;
            }

            int negativeZStart = 0;

            while (negativeZStart < width) {
                int negativeZColor = skin.at(1, negativeZStart, rowIndex, width, height);
                int negativeZEnd = run(skin, 1, negativeZStart, rowIndex, width, height, negativeZColor);
                emitQuad(
                    mesh,
                    maximumX - negativeZStart * stepX,
                    rowTop,
                    minimumZ,
                    maximumX - negativeZEnd * stepX,
                    rowTop,
                    minimumZ,
                    maximumX - negativeZEnd * stepX,
                    rowBottom,
                    minimumZ,
                    maximumX - negativeZStart * stepX,
                    rowBottom,
                    minimumZ,
                    0.0F,
                    0.0F,
                    -1.0F,
                    negativeZColor
                );
                negativeZStart = negativeZEnd;
            }

            int positiveXStart = 0;

            while (positiveXStart < depth) {
                int positiveXColor = skin.at(2, positiveXStart, rowIndex, depth, height);
                int positiveXEnd = run(skin, 2, positiveXStart, rowIndex, depth, height, positiveXColor);
                emitQuad(
                    mesh,
                    maximumX,
                    rowTop,
                    maximumZ - positiveXStart * stepZ,
                    maximumX,
                    rowTop,
                    maximumZ - positiveXEnd * stepZ,
                    maximumX,
                    rowBottom,
                    maximumZ - positiveXEnd * stepZ,
                    maximumX,
                    rowBottom,
                    maximumZ - positiveXStart * stepZ,
                    1.0F,
                    0.0F,
                    0.0F,
                    positiveXColor
                );
                positiveXStart = positiveXEnd;
            }

            int negativeXStart = 0;

            while (negativeXStart < depth) {
                int negativeXColor = skin.at(3, negativeXStart, rowIndex, depth, height);
                int negativeXEnd = run(skin, 3, negativeXStart, rowIndex, depth, height, negativeXColor);
                emitQuad(
                    mesh,
                    minimumX,
                    rowTop,
                    minimumZ + negativeXStart * stepZ,
                    minimumX,
                    rowTop,
                    minimumZ + negativeXEnd * stepZ,
                    minimumX,
                    rowBottom,
                    minimumZ + negativeXEnd * stepZ,
                    minimumX,
                    rowBottom,
                    minimumZ + negativeXStart * stepZ,
                    -1.0F,
                    0.0F,
                    0.0F,
                    negativeXColor
                );
                negativeXStart = negativeXEnd;
            }
        }

        for (int depthRow = 0; depthRow < depth; depthRow++) {
            int positiveYStart = 0;

            while (positiveYStart < width) {
                int positiveYColor = skin.at(4, positiveYStart, depthRow, width, depth);
                int positiveYEnd = run(skin, 4, positiveYStart, depthRow, width, depth, positiveYColor);
                emitQuad(
                    mesh,
                    minimumX + positiveYStart * stepX,
                    maximumY,
                    minimumZ + depthRow * stepZ,
                    minimumX + positiveYEnd * stepX,
                    maximumY,
                    minimumZ + depthRow * stepZ,
                    minimumX + positiveYEnd * stepX,
                    maximumY,
                    minimumZ + (depthRow + 1) * stepZ,
                    minimumX + positiveYStart * stepX,
                    maximumY,
                    minimumZ + (depthRow + 1) * stepZ,
                    0.0F,
                    1.0F,
                    0.0F,
                    positiveYColor
                );
                positiveYStart = positiveYEnd;
            }

            int negativeYStart = 0;

            while (negativeYStart < width) {
                int negativeYColor = skin.at(5, negativeYStart, depthRow, width, depth);
                int negativeYEnd = run(skin, 5, negativeYStart, depthRow, width, depth, negativeYColor);
                emitQuad(
                    mesh,
                    minimumX + negativeYStart * stepX,
                    minimumY,
                    maximumZ - depthRow * stepZ,
                    minimumX + negativeYEnd * stepX,
                    minimumY,
                    maximumZ - depthRow * stepZ,
                    minimumX + negativeYEnd * stepX,
                    minimumY,
                    maximumZ - (depthRow + 1) * stepZ,
                    minimumX + negativeYStart * stepX,
                    minimumY,
                    maximumZ - (depthRow + 1) * stepZ,
                    0.0F,
                    -1.0F,
                    0.0F,
                    negativeYColor
                );
                negativeYStart = negativeYEnd;
            }
        }
    }

    private static int run(PixelModelPrimitives.Skin skin, int face, int startX, int row, int width, int height, int color) {
        int runEnd = startX + 1;

        while (runEnd < width && skin.at(face, runEnd, row, width, height) == color) {
            runEnd++;
        }

        return runEnd;
    }

    public static void sprite(CosmeticMesh mesh, PixelModelPrimitives.Art art, float x, float topY, float frontZ, float thickness) {
        float backZ = frontZ - thickness;

        for (int rowIndex = 0; rowIndex < art.height; rowIndex++) {
            float rowTop = topY - rowIndex;
            float rowBottom = rowTop - 1.0F;
            int runStart = 0;

            while (runStart < art.width) {
                int runColor = art.at(runStart, rowIndex);
                int runEnd = runStart + 1;

                while (runEnd < art.width && art.at(runEnd, rowIndex) == runColor) {
                    runEnd++;
                }

                if (runColor != 0) {
                    emitQuad(
                        mesh,
                        x + runStart,
                        rowTop,
                        frontZ,
                        x + runEnd,
                        rowTop,
                        frontZ,
                        x + runEnd,
                        rowBottom,
                        frontZ,
                        x + runStart,
                        rowBottom,
                        frontZ,
                        0.0F,
                        0.0F,
                        1.0F,
                        runColor
                    );
                    emitQuad(
                        mesh,
                        x + runEnd,
                        rowTop,
                        backZ,
                        x + runStart,
                        rowTop,
                        backZ,
                        x + runStart,
                        rowBottom,
                        backZ,
                        x + runEnd,
                        rowBottom,
                        backZ,
                        0.0F,
                        0.0F,
                        -1.0F,
                        runColor
                    );
                }

                runStart = runEnd;
            }

            for (int columnIndex = 0; columnIndex < art.width; columnIndex++) {
                int argb = art.at(columnIndex, rowIndex);
                if (argb != 0) {
                    float pixelLeft = x + columnIndex;
                    float pixelRight = pixelLeft + 1.0F;
                    if (art.at(columnIndex - 1, rowIndex) == 0) {
                        emitQuad(
                            mesh,
                            pixelLeft,
                            rowTop,
                            backZ,
                            pixelLeft,
                            rowTop,
                            frontZ,
                            pixelLeft,
                            rowBottom,
                            frontZ,
                            pixelLeft,
                            rowBottom,
                            backZ,
                            -1.0F,
                            0.0F,
                            0.0F,
                            argb
                        );
                    }

                    if (art.at(columnIndex + 1, rowIndex) == 0) {
                        emitQuad(
                            mesh,
                            pixelRight,
                            rowTop,
                            frontZ,
                            pixelRight,
                            rowTop,
                            backZ,
                            pixelRight,
                            rowBottom,
                            backZ,
                            pixelRight,
                            rowBottom,
                            frontZ,
                            1.0F,
                            0.0F,
                            0.0F,
                            argb
                        );
                    }

                    if (art.at(columnIndex, rowIndex - 1) == 0) {
                        emitQuad(
                            mesh,
                            pixelLeft,
                            rowTop,
                            backZ,
                            pixelRight,
                            rowTop,
                            backZ,
                            pixelRight,
                            rowTop,
                            frontZ,
                            pixelLeft,
                            rowTop,
                            frontZ,
                            0.0F,
                            1.0F,
                            0.0F,
                            argb
                        );
                    }

                    if (art.at(columnIndex, rowIndex + 1) == 0) {
                        emitQuad(
                            mesh,
                            pixelLeft,
                            rowBottom,
                            frontZ,
                            pixelRight,
                            rowBottom,
                            frontZ,
                            pixelRight,
                            rowBottom,
                            backZ,
                            pixelLeft,
                            rowBottom,
                            backZ,
                            0.0F,
                            -1.0F,
                            0.0F,
                            argb
                        );
                    }
                }
            }
        }
    }

    private static void emitQuad(
        CosmeticMesh mesh,
        float x0,
        float y0,
        float z0,
        float x1,
        float y1,
        float z1,
        float x2,
        float y2,
        float z2,
        float x3,
        float y3,
        float z3,
        float normalX,
        float normalY,
        float normalZ,
        int color
    ) {
        if (color >>> 24 != 0) {
            mesh.vertex(x0, y0, z0, normalX, normalY, normalZ, 0.0F, 0.0F, color);
            mesh.vertex(x1, y1, z1, normalX, normalY, normalZ, 0.0F, 0.0F, color);
            mesh.vertex(x2, y2, z2, normalX, normalY, normalZ, 0.0F, 0.0F, color);
            mesh.vertex(x0, y0, z0, normalX, normalY, normalZ, 0.0F, 0.0F, color);
            mesh.vertex(x2, y2, z2, normalX, normalY, normalZ, 0.0F, 0.0F, color);
            mesh.vertex(x3, y3, z3, normalX, normalY, normalZ, 0.0F, 0.0F, color);
        }
    }

    public static float rad(float degrees) {
        return (float)Math.toRadians(degrees);
    }

    public static float sin(float radians) {
        return (float)Math.sin(radians);
    }

    public static float cos(float radians) {
        return (float)Math.cos(radians);
    }

    public static float lerp(float from, float to, float fraction) {
        return from + (to - from) * fraction;
    }

    private static int overlayColor(
        int overlayFace, PixelModelPrimitives.Art art, PixelModelPrimitives.Skin base, int face, int x, int y, int width, int height
    ) {
        int overlayArgb = face == overlayFace ? art.at(x, y) : 0;
        return overlayArgb != 0 ? overlayArgb : base.at(face, x, y, width, height);
    }

    private static int toneColor(int[] colors, int face, int x, int y, int width, int height) {
        int toneIndex = face == 4 ? 2 : (face == 5 ? 0 : (height >= 3 && y == 0 ? 2 : (height >= 3 && y == height - 1 ? 0 : 1)));
        float jitter = noise1D(x * 31 + y * 57 + face * 131 + width * 7 + height * 3);
        if (jitter < 0.09F) {
            toneIndex--;
        } else if (jitter > 0.91F) {
            toneIndex++;
        }

        return colors[Math.max(0, Math.min(2, toneIndex))];
    }

    private static int flatColor(int color, int face, int x, int y, int width, int height) {
        return 0xFF000000 | color;
    }

    public static PixelModelPrimitives.Skin makeReturn318(int i) {
        return (_p0, _p1, _p2, _p3, _p4) -> PixelModelPrimitives.readValue587(i, _p0, _p1, _p2, _p3, _p4);
    }

    public static PixelModelPrimitives.Skin makeSkin8(int[] ints) {
        return (_p0, _p1, _p2, _p3, _p4) -> PixelModelPrimitives.readValue588(ints, _p0, _p1, _p2, _p3, _p4);
    }

    public static PixelModelPrimitives.Skin makeReturn319(int i, PixelModelPrimitives.Art art, PixelModelPrimitives.Skin skin) {
        return (_p0, _p1, _p2, _p3, _p4) -> PixelModelPrimitives.readValue589(i, art, skin, _p0, _p1, _p2, _p3, _p4);
    }

    public static int readValue587(int i, int i2, int i3, int i4, int i5, int i6) {
        return flatColor(i, i2, i3, i4, i5, i6);
    }

    public static int readValue588(int[] ints, int i, int i2, int i3, int i4, int i5) {
        return toneColor(ints, i, i2, i3, i4, i5);
    }

    public static int readValue589(int i, PixelModelPrimitives.Art art, PixelModelPrimitives.Skin skin, int i2, int i3, int i4, int i5, int i6) {
        return overlayColor(i, art, skin, i2, i3, i4, i5, i6);
    }

    public static final class Art {
        public final int width;
        public final int height;
        private final int[] pixels;

        public Art(int width, int height, int[] pixels) {
            this.width = width;
            this.height = height;
            this.pixels = pixels;
        }

        public int at(int x, int y) {
            return x >= 0 && y >= 0 && x < this.width && y < this.height ? this.pixels[y * this.width + x] : 0;
        }

        public PixelModelPrimitives.Art columns(int startInclusive, int endExclusive) {
            int[] croppedPixels = new int[(endExclusive - startInclusive) * this.height];

            for (int rowIndex = 0; rowIndex < this.height; rowIndex++) {
                for (int columnIndex = startInclusive; columnIndex < endExclusive; columnIndex++) {
                    croppedPixels[rowIndex * (endExclusive - startInclusive) + columnIndex - startInclusive] = this.pixels[rowIndex * this.width + columnIndex];
                }
            }

            return new PixelModelPrimitives.Art(endExclusive - startInclusive, this.height, croppedPixels);
        }
    }

    public interface Skin {
        public int at(int i, int i2, int i3, int i4, int i5);
    }
}
