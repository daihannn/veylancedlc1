package ru.veylance.client.gui;
import ru.veylance.client.config.ClientPaths;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.font.FontRenderContext;
import java.awt.font.GlyphVector;
import java.awt.font.LineMetrics;
import java.awt.geom.AffineTransform;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;
import java.awt.image.WritableRaster;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.function.Function;
import java.util.stream.Stream;
import javax.imageio.ImageIO;
import org.slf4j.LoggerFactory;
import ru.veylance.client.util.RecordSupport;
import ru.veylance.client.util.Exceptions;

public final class CustomFontAtlasCache {
    private static final int ATLAS_FONT_SIZE = 64;
    private static final int DISTANCE_RANGE = 12;
    private static final int SUPERSAMPLE_FACTOR = 4;
    private static final int GLYPH_PADDING = 6;
    private static final Path FONT_DIRECTORY;
    private static volatile String activeFamily = "";
    private static String pendingFamily = "";
    private static Map familyFilesByName;
    private static long scannedAtNanos;

    private CustomFontAtlasCache() {
    }

    public static Path ensureFontDirectory() {
        try {
            Files.createDirectories(FONT_DIRECTORY);
        } catch (Throwable failure) {
            if (!(failure instanceof IOException ioEx)) {
                throw Exceptions.rethrow(failure);
            }
        }

        return FONT_DIRECTORY;

    }

    public static synchronized Map listFamilies() {
        long scannedAtNanos2 = System.nanoTime();
        if (scannedAtNanos2 - scannedAtNanos < 1000000000L && scannedAtNanos != 0L) {
            return familyFilesByName;
        }

        scannedAtNanos = scannedAtNanos2;
        return familyFilesByName = scanFamilies();
    }

    private static Map scanFamilies() {
        LinkedHashMap linkedHashMap = new LinkedHashMap();

        try (Stream stream = Files.list(ensureFontDirectory())) {
            for (Path path : (Iterable<Path>)(Object)(stream.sorted()).toList()) {
                String obj = path.getFileName().toString();
                String str = obj.toLowerCase(Locale.ROOT);
                if (str.endsWith(".ttf") || str.endsWith(".otf")) {
                    String obj2 = obj.substring(0, obj.length() - 4);
                    int i = obj2.lastIndexOf(45);
                    String str2 = i > 0 ? obj2.substring(0, i) : obj2;
                    String str3 = i > 0 ? obj2.substring(i + 1).toLowerCase(Locale.ROOT) : "regular";
                    int i2 = str3.contains("semibold") || str3.contains("demibold") || str3.equals("bold")
                        ? 2
                        : (str3.contains("medium") ? 1 : (!str3.contains("regular") && !str3.equals("book") && !str3.equals("normal") ? -1 : 0));
                    if (i2 >= 0 || i <= 0) {
                        Path[] obj3 = (Path[])(linkedHashMap.computeIfAbsent(str2, ((Function)((_p0) -> CustomFontAtlasCache.readValue763((String)_p0)))));
                        obj3[Math.max(0, i2)] = path;
                    }
                }
            }
        } catch (Throwable failure) {
            if (!(failure instanceof IOException ioEx)) {
                throw Exceptions.rethrow(failure);
            }
        }

        for (Path[] ioEx : (Iterable<Path[]>)(Object)(linkedHashMap.values())) {
            Path obj4 = ioEx[0] != null ? ioEx[0] : (ioEx[1] != null ? ioEx[1] : ioEx[2]);

            for (int i3 = 0; i3 < 3; i3++) {
                if (ioEx[i3] == null) {
                    ioEx[i3] = obj4;
                }
            }
        }

        return linkedHashMap;

    }

    public static boolean ready(String family) {
        return !family.isEmpty() && family.equals(activeFamily);
    }

    public static synchronized void requestFamilyAtlas(String family) {
        if (!family.isEmpty() && !family.equals(activeFamily) && !family.equals(pendingFamily)) {
            Path[] obj = (Path[])listFamilies().get(family);
            if (obj != null) {
                pendingFamily = family;
                CompletableFuture.runAsync(makeRunnable123(family, obj));
            }
        }
    }

    public static Path cache(String family, int weight, String suffix) {
        Path obj = ensureFontDirectory().resolve(".cache");

        try {
            Files.createDirectories(obj);
        } catch (Throwable failure) {
            if (!(failure instanceof IOException ioEx)) {
                throw Exceptions.rethrow(failure);
            }
        }

        return obj.resolve(family.replaceAll("[^A-Za-z0-9_-]", "_") + "_" + weight + suffix);

    }

    public static Path atlas(int weight, String suffix) {
        String activeFamily2 = activeFamily;
        return activeFamily2.isEmpty() ? null : cache(activeFamily2, weight, suffix);
    }

    private static int[] readCharset() throws IOException {
        try (InputStream inputStream = CustomFontAtlasCache.class.getResourceAsStream("/assets/veylance/fonts/geist_regular.json")) {
            if (inputStream == null) {
                throw Exceptions.rethrow(new IOException("charset"));
            }

            JsonArray asJsonArray = JsonParser.parseReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8)).getAsJsonObject().getAsJsonArray("glyphs");
            int[] ints = new int[asJsonArray.size()];

            for (int i = 0; i < ints.length; i++) {
                ints[i] = asJsonArray.get(i).getAsJsonObject().get("unicode").getAsInt();
            }

            return ints;
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    private static void build(Path fontFile, boolean syntheticBold, Path metadataPath, Path texturePath) throws Exception {
        Font obj = Font.createFont(fontFile.toString().toLowerCase(Locale.ROOT).endsWith(".otf") ? 0 : 0, fontFile.toFile()).deriveFont(256.0F);
        FontRenderContext fontRenderContext = new FontRenderContext(new AffineTransform(), true, true);
        LineMetrics lineMetrics = obj.getLineMetrics("Hg", fontRenderContext);
        double d = lineMetrics.getAscent() / 256.0F;
        double d2 = -lineMetrics.getDescent() / 256.0F;
        double d3 = (lineMetrics.getAscent() + lineMetrics.getDescent() + lineMetrics.getLeading()) / 256.0F;
        ArrayList list = new ArrayList();

        for (int i : readCharset()) {
            if (obj.canDisplay(i)) {
                GlyphVector obj2 = obj.createGlyphVector(fontRenderContext, new String(Character.toChars(i)));
                double d4 = obj2.getGlyphMetrics(0).getAdvance() / 256.0F;
                Shape outline = obj2.getOutline();
                Rectangle2D bounds2D = outline.getBounds2D();
                if (bounds2D.isEmpty()) {
                    list.add(new CustomFontAtlasCache.Cell(i, d4, 0.0, 0.0, 0.0, 0.0, null, 0, 0));
                } else {
                    float obj3 = syntheticBold ? 8.96F : 0.0F;
                    int i3 = 24 + Math.round(obj3);
                    int i4 = (int)Math.floor(bounds2D.getMinX()) - i3;
                    int i5 = (int)Math.floor(bounds2D.getMinY()) - i3;
                    int i6 = (int)Math.ceil(bounds2D.getMaxX()) + i3 - i4;
                    int i7 = (int)Math.ceil(bounds2D.getMaxY()) + i3 - i5;
                    int i14 = (i6 + 4 - 1) / 4 * 4;
                    int i15 = (i7 + 4 - 1) / 4 * 4;
                    BufferedImage bufferedImage = new BufferedImage(i14, i15, 10);
                    Graphics2D graphics2D = bufferedImage.createGraphics();
                    graphics2D.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
                    graphics2D.translate(-i4, -i5);
                    graphics2D.setColor(Color.WHITE);
                    graphics2D.fill(outline);
                    if (obj3 > 0.0F) {
                        graphics2D.setStroke(new BasicStroke(obj3 * 2.0F));
                        graphics2D.draw(outline);
                    }

                    graphics2D.dispose();
                    float[] floats = buildSignedDistanceField(bufferedImage, i14, i15);
                    int i8 = i14 / 4;
                    int i9 = i15 / 4;
                    double d5 = i4 / 256.0;
                    double d6 = (i4 + i14) / 256.0;
                    double d7 = -i5 / 256.0;
                    double d8 = -(i5 + i15) / 256.0;
                    list.add(new CustomFontAtlasCache.Cell(i, d4, d5, d8, d6, d7, floats, i8, i9));
                }
            }
        }

        int obj4 = 0;

        for (CustomFontAtlasCache.Cell cell : (Iterable<CustomFontAtlasCache.Cell>)(Object)(list)) {
            obj4 += (CustomFontAtlasCache.Cell.readW2(cell) + 1) * (CustomFontAtlasCache.Cell.readH(cell) + 1);
        }

        int obj5 = 256;

        while (obj5 * obj5 < obj4 * 1.25) {
            obj5 *= 2;
        }

        BufferedImage bufferedImage2 = new BufferedImage(obj5, obj5, 2);
        JsonArray jsonArray = new JsonArray();
        int i10 = 0;
        int i11 = 0;
        int i2 = 0;

        for (CustomFontAtlasCache.Cell cell2 : (Iterable<CustomFontAtlasCache.Cell>)(Object)(list)) {
            JsonObject jsonObject = new JsonObject();
            jsonObject.addProperty("unicode", CustomFontAtlasCache.Cell.readUnicode(cell2));
            jsonObject.addProperty("advance", CustomFontAtlasCache.Cell.readAdvance2(cell2));
            if (CustomFontAtlasCache.Cell.readField(cell2) != null) {
                if (i10 + CustomFontAtlasCache.Cell.readW2(cell2) > obj5) {
                    i10 = 0;
                    i11 += i2 + 1;
                    i2 = 0;
                }

                for (int i12 = 0; i12 < CustomFontAtlasCache.Cell.readH(cell2); i12++) {
                    for (int i13 = 0; i13 < CustomFontAtlasCache.Cell.readW2(cell2); i13++) {
                        int obj6 = Math.max(
                            0,
                            Math.min(
                                255,
                                Math.round(
                                    (
                                            0.5F
                                                + CustomFontAtlasCache.Cell.readField(cell2)[i12 * CustomFontAtlasCache.Cell.readW2(cell2)
                                                        + i13]
                                                    / 12.0F
                                        )
                                        * 255.0F
                                )
                            )
                        );
                        bufferedImage2.setRGB(i10 + i13, i11 + i12, 0xFF000000 | obj6 << 16 | obj6 << 8 | obj6);
                    }
                }

                JsonObject jsonObject2 = new JsonObject();
                jsonObject2.addProperty("left", CustomFontAtlasCache.Cell.readLeft2(cell2));
                jsonObject2.addProperty("bottom", CustomFontAtlasCache.Cell.readBottom2(cell2));
                jsonObject2.addProperty("right", CustomFontAtlasCache.Cell.readRight2(cell2));
                jsonObject2.addProperty("top", CustomFontAtlasCache.Cell.readTop2(cell2));
                jsonObject.add("planeBounds", jsonObject2);
                JsonObject jsonObject3 = new JsonObject();
                jsonObject3.addProperty("left", i10);
                jsonObject3.addProperty("right", i10 + CustomFontAtlasCache.Cell.readW2(cell2));
                jsonObject3.addProperty("top", obj5 - i11);
                jsonObject3.addProperty("bottom", obj5 - i11 - CustomFontAtlasCache.Cell.readH(cell2));
                jsonObject.add("atlasBounds", jsonObject3);
                i10 += CustomFontAtlasCache.Cell.readW2(cell2) + 1;
                i2 = Math.max(i2, CustomFontAtlasCache.Cell.readH(cell2));
            }

            jsonArray.add(jsonObject);
        }

        JsonObject jsonObject4 = new JsonObject();
        JsonObject jsonObject5 = new JsonObject();
        jsonObject5.addProperty("type", "mtsdf");
        jsonObject5.addProperty("distanceRange", 12);
        jsonObject5.addProperty("size", 64);
        jsonObject5.addProperty("width", obj5);
        jsonObject5.addProperty("height", obj5);
        jsonObject5.addProperty("yOrigin", "bottom");
        jsonObject4.add("atlas", jsonObject5);
        JsonObject jsonObject6 = new JsonObject();
        jsonObject6.addProperty("emSize", 1);
        jsonObject6.addProperty("lineHeight", d3);
        jsonObject6.addProperty("ascender", d);
        jsonObject6.addProperty("descender", d2);
        jsonObject4.add("metrics", jsonObject6);
        jsonObject4.add("glyphs", jsonArray);
        jsonObject4.add("kerning", new JsonArray());
        ImageIO.write(bufferedImage2, "png", texturePath.toFile());
        Files.writeString(metadataPath, jsonObject4.toString());

    }

    private static float[] buildSignedDistanceField(BufferedImage image, int width, int height) {
        float[] obj = new float[width * height];
        float[] floats = new float[width * height];
        WritableRaster raster = image.getRaster();

        for (int i = 0; i < height; i++) {
            for (int i2 = 0; i2 < width; i2++) {
                boolean obj2 = raster.getSample(i2, i, 0) > 127;
                obj[i * width + i2] = obj2 ? 0.0F : 1.0E20F;
                floats[i * width + i2] = obj2 ? 1.0E20F : 0.0F;
            }
        }

        distanceTransform2d(obj, width, height);
        distanceTransform2d(floats, width, height);
        int i6 = width / 4;
        int i7 = height / 4;
        float[] floats2 = new float[i6 * i7];

        for (int i3 = 0; i3 < i7; i3++) {
            for (int i4 = 0; i4 < i6; i4++) {
                int obj3 = i4 * 4 + 2;
                int i5 = i3 * 4 + 2;
                float f = (float)Math.sqrt(obj[i5 * width + obj3]);
                float f2 = (float)Math.sqrt(floats[i5 * width + obj3]);
                floats2[i3 * i6 + i4] = (f2 - f) / 4.0F;
            }
        }

        return floats2;
    }

    private static void distanceTransform2d(float[] field, int width, int height) {
        int obj = Math.max(width, height);
        float[] floats = new float[obj];
        float[] floats2 = new float[obj];
        float[] floats3 = new float[obj + 1];
        int[] ints = new int[obj];

        for (int i = 0; i < width; i++) {
            for (int i2 = 0; i2 < height; i2++) {
                floats[i2] = field[i2 * width + i];
            }

            distanceTransform1d(floats, height, floats2, ints, floats3);

            for (int i4 = 0; i4 < height; i4++) {
                field[i4 * width + i] = floats2[i4];
            }
        }

        for (int i3 = 0; i3 < height; i3++) {
            System.arraycopy(field, i3 * width, floats, 0, width);
            distanceTransform1d(floats, width, floats2, ints, floats3);
            System.arraycopy(floats2, 0, field, i3 * width, width);
        }
    }

    private static void distanceTransform1d(float[] input, int length, float[] output, int[] sites, float[] breakpoints) {
        int obj = 0;
        sites[0] = 0;
        breakpoints[0] = Float.NEGATIVE_INFINITY;
        breakpoints[1] = Float.POSITIVE_INFINITY;

        for (int i = 1; i < length; i++) {
            float obj2;
            for (obj2 = (input[i] + (float)i * i - (input[sites[obj]] + (float)sites[obj] * sites[obj])) / (2.0F * i - 2.0F * sites[obj]);
                obj2 <= breakpoints[obj];
                obj2 = (input[i] + (float)i * i - (input[sites[obj]] + (float)sites[obj] * sites[obj])) / (2.0F * i - 2.0F * sites[obj])
            ) {
                obj--;
            }

            sites[++obj] = i;
            breakpoints[obj] = obj2;
            breakpoints[obj + 1] = Float.POSITIVE_INFINITY;
        }

        int obj3 = 0;

        for (int i2 = 0; i2 < length; i2++) {
            while (breakpoints[obj3 + 1] < i2) {
                obj3++;
            }

            int obj4 = sites[obj3];
            output[i2] = (float)(i2 - obj4) * (i2 - obj4) + input[obj4];
        }
    }

    private static void lmb_request_0(String str, Path[] pathArr) {
        try {
            for (int i = 0; i < 3; i++) {
                Path obj = cache(str, i, ".json");
                if (!Files.exists(obj) || Files.getLastModifiedTime(obj).compareTo(Files.getLastModifiedTime(pathArr[i])) < 0) {
                    build(pathArr[i], i == 2 && pathArr[2] == pathArr[0], obj, cache(str, i, ".png"));
                }
            }

            activeFamily = str;
            FontRenderer.INSTANCE.draw35();
        } catch (Throwable failure) {
            if (!(failure instanceof Exception ex)) {
                throw Exceptions.rethrow(failure);
            }

            LoggerFactory.getLogger("Veylance").warn("Unable to build font {}", str, ex);
        } finally {
            synchronized (CustomFontAtlasCache.class) {
                pendingFamily = "";
            }
        }

    }

    private static Path[] lmb_scan_0(String str) {
        return new Path[3];
    }

    public static Runnable makeRunnable123(String str, Path[] pathArr) {
        return () -> { CustomFontAtlasCache.writeValue497(str, pathArr); };
    }

    public static Path[] readValue763(String str) {
        return lmb_scan_0(str);
    }

    public static void writeValue497(String str, Path[] pathArr) {
        lmb_request_0(str, pathArr);
    }

    static {
        Path fontDirectory;
        try {
            fontDirectory = ClientPaths.resolvePath("veylance-fonts", new String[0]);
        } catch (ExceptionInInitializerError | IllegalStateException unavailableOutsideGame) {
            fontDirectory = Path.of("veylance-fonts");
        }
        FONT_DIRECTORY = fontDirectory;
        Map familyFilesByName2 = Map.of();
        familyFilesByName = familyFilesByName2;
    }

    public record Cell(int unicode, double advance, double left, double bottom, double right, double top, float[] field, int w, int h) {
        @Override
        public final String toString() {
            return RecordSupport.toString(
                this,
                CustomFontAtlasCache.Cell.class,
                "unicode;advance;left;bottom;right;top;field;w;h",
                "1:unicode\n1:advance\n1:left\n1:bottom\n1:right\n1:top\n1:field\n1:w\n1:h"
            );
        }

        @Override
        public final int hashCode() {
            return RecordSupport.hashCode(
                this,
                CustomFontAtlasCache.Cell.class,
                "unicode;advance;left;bottom;right;top;field;w;h",
                "1:unicode\n1:advance\n1:left\n1:bottom\n1:right\n1:top\n1:field\n1:w\n1:h"
            );
        }

        @Override
        public final boolean equals(Object obj) {
            return RecordSupport.equals(
                this,
                obj,
                CustomFontAtlasCache.Cell.class,
                "unicode;advance;left;bottom;right;top;field;w;h",
                "1:unicode\n1:advance\n1:left\n1:bottom\n1:right\n1:top\n1:field\n1:w\n1:h"
            );
        }

        public static int readW2(CustomFontAtlasCache.Cell cell) {
            return cell.w;
        }

        public static int readH(CustomFontAtlasCache.Cell cell) {
            return cell.h;
        }

        public static int readUnicode(CustomFontAtlasCache.Cell cell) {
            return cell.unicode;
        }

        public static double readAdvance2(CustomFontAtlasCache.Cell cell) {
            return cell.advance;
        }

        public static float[] readField(CustomFontAtlasCache.Cell cell) {
            return cell.field;
        }

        public static double readLeft2(CustomFontAtlasCache.Cell cell) {
            return cell.left;
        }

        public static double readBottom2(CustomFontAtlasCache.Cell cell) {
            return cell.bottom;
        }

        public static double readRight2(CustomFontAtlasCache.Cell cell) {
            return cell.right;
        }

        public static double readTop2(CustomFontAtlasCache.Cell cell) {
            return cell.top;
        }
    }

}
