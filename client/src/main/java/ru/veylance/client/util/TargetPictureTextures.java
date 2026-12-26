package ru.veylance.client.util;
import ru.veylance.client.config.ClientPaths;
import ru.veylance.client.gui.TargetEffectRenderer;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.textures.FilterMode;
import com.twelvemonkeys.imageio.plugins.webp.WebPImageReaderSpi;
import java.awt.AlphaComposite;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.stream.Stream;
import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.w3c.dom.NamedNodeMap;
import org.w3c.dom.Node;

public final class TargetPictureTextures {
    private static final Logger logger8;
    public static final Path path13;
    private static final Set tracked35;
    private static final int count1260 = 64;
    private static final int count1261 = 4096;
    private static final int count1262 = 200;
    private static final long stamp501 = 33554432L;
    private static final long stamp502 = 10000000L;
    private static Map table111;
    private static final Map table112;
    private static int count1263;

    private TargetPictureTextures() {
    }

    public static synchronized List resolveList33(List list) {
        HashMap obj = new HashMap();
        ArrayList list2 = new ArrayList();

        try {
            Files.createDirectories(path13);
            ArrayList list3 = new ArrayList();

            try (DirectoryStream directoryStream = Files.newDirectoryStream(path13)) {
                for (Path path : (Iterable<Path>)(Object)(directoryStream)) {
                    list3.add(path);
                }
            }

            list3.sort(null);

            for (Path path2 : (Iterable<Path>)(Object)(list3)) {
                String obj5 = path2.getFileName().toString();
                int i = obj5.lastIndexOf(46);
                if (i > 0 && tracked35.contains(obj5.substring(i + 1).toLowerCase(Locale.ROOT)) && Files.isRegularFile(path2)) {
                    String obj2 = obj5.substring(0, i).strip();
                    if (!obj2.isEmpty()) {
                        Stream obj6 = list.stream();
                        Objects.requireNonNull(obj2);
                        if (!obj6.anyMatch(makePredicate36(obj2))) {
                            obj6 = list2.stream();
                            Objects.requireNonNull(obj2);
                            if (!obj6.anyMatch(makePredicate37(obj2))) {
                                list2.add(obj2);
                                obj.put(obj2, new TargetPictureTextures.Entry(path2, Files.getLastModifiedTime(path2).toMillis()));
                            }
                        }
                    }
                }
            }
        } catch (Throwable failure) {
            if (!(failure instanceof RuntimeException) && !(failure instanceof IOException)) {
                throw Exceptions.rethrow(failure);
            }

            Exception obj3 = (Exception)failure;
            logger8.debug("Unable to list {}", path13, obj3);
        }

        list2.sort(String.CASE_INSENSITIVE_ORDER);
        if (list2.size() > 64) {
            list2 = new ArrayList(list2.subList(0, 64));
        }

        HashMap obj4 = new HashMap();

        for (String str : (Iterable<String>)(Object)(list2)) {
            obj4.put(str, (TargetPictureTextures.Entry)obj.get(str));
        }

        table111 = obj4;
        return list2;

    }

    public static synchronized Identifier texture(String str) {
        TargetPictureTextures.Entry obj = (TargetPictureTextures.Entry)table111.get(str);
        TargetPictureTextures.Loaded loaded = (TargetPictureTextures.Loaded)table112.get(str);
        if (obj == null) {
            if (loaded != null) {
                release(str);
            }

            return null;
        } else {
            if (loaded != null && loaded.stamp499 != obj.modified()) {
                release(str);
                loaded = null;
            }

            if (loaded == null) {
                loaded = new TargetPictureTextures.Loaded(obj.modified());
                Path path2 = obj.path();
                loaded.completableFuture3 = CompletableFuture.supplyAsync(makeSupplier11(path2), Util.backgroundExecutor());
                table112.put(str, loaded);
            }

            if (loaded.enabled491) {
                return null;
            }

            if (loaded.completableFuture3 != null) {
                if (!loaded.completableFuture3.isDone()) {
                    return null;
                }

                TargetPictureTextures.Decoded now = (TargetPictureTextures.Decoded)loaded.completableFuture3.getNow(null);
                loaded.completableFuture3 = null;
                if (now == null || !upload(str, loaded, now)) {
                    loaded.enabled491 = true;
                    return null;
                }
            }

            advance(loaded);
            return loaded.resourceId12;
        }
    }

    public static synchronized void process395() {
        for (String str : (Iterable<String>)(Object)(List.copyOf(table112.keySet()))) {
            if (!table111.containsKey(str)) {
                release(str);
            }
        }
    }

    private static void release(String str) {
        TargetPictureTextures.Loaded obj = (TargetPictureTextures.Loaded)table112.remove(str);
        if (obj != null) {
            if (obj.completableFuture3 != null) {
                obj.completableFuture3.cancel(false);
            }

            obj.entries159.forEach(((Consumer)((_p0) -> { ((NativeImage)_p0).close(); })));
            if (obj.resourceId12 != null) {
                TargetEffectRenderer.forgetImage(obj.resourceId12);
                Minecraft.getInstance().getTextureManager().release(obj.resourceId12);
            }
        }
    }

    private static boolean upload(String str, TargetPictureTextures.Loaded loaded, TargetPictureTextures.Decoded decoded) {
        ArrayList obj = new ArrayList(decoded.frames().size());

        try {
            for (int[] ints : decoded.frames()) {
                NativeImage nativeImage = new NativeImage(decoded.width(), decoded.height(), false);
                obj.add(nativeImage);

                for (int i = 0; i < decoded.height(); i++) {
                    for (int i2 = 0; i2 < decoded.width(); i2++) {
                        nativeImage.setPixel(i2, i, ints[i * decoded.width() + i2]);
                    }
                }
            }

            NativeImage nativeImage2 = new NativeImage(decoded.width(), decoded.height(), false);
            nativeImage2.copyFrom((NativeImage)obj.get(0));
            Identifier id = Identifier.fromNamespaceAndPath("veylance", "targetesp/custom_" + count1263++);
            TargetPictureTextures.SmoothTexture smoothTexture = new TargetPictureTextures.SmoothTexture(str, nativeImage2);
            Minecraft.getInstance().getTextureManager().register(id, smoothTexture);
            loaded.resourceId12 = id;
            loaded.dynamicTexture3 = smoothTexture;
            if (obj.size() > 1) {
                loaded.entries159 = obj;
                loaded.countArray90 = decoded.ends();
            } else {
                obj.forEach(((Consumer)((_p0) -> { ((NativeImage)_p0).close(); })));
            }

            loaded.count1259 = 0;
            return true;
        } catch (RuntimeException failure) {
            obj.forEach(((Consumer)((_p0) -> { ((NativeImage)_p0).close(); })));
            logger8.warn("TargetESP picture {} not uploaded: {}", str, failure.toString());
            return false;
        }
    }

    private static void advance(TargetPictureTextures.Loaded loaded) {
        if (loaded.entries159.size() >= 2 && loaded.dynamicTexture3 != null) {
            long obj = System.nanoTime();
            if (loaded.stamp500 == 0L) {
                loaded.stamp500 = obj;
            }

            int obj2 = loaded.countArray90[loaded.countArray90.length - 1];
            int i = (int)((obj - loaded.stamp500) / 1000000L % obj2);
            int i2 = 0;

            while (i2 < loaded.countArray90.length - 1 && i >= loaded.countArray90[i2]) {
                i2++;
            }

            if (i2 != loaded.count1259) {
                loaded.count1259 = i2;
                loaded.dynamicTexture3.getPixels().copyFrom((NativeImage)loaded.entries159.get(i2));
                loaded.dynamicTexture3.upload();
            }
        }
    }

    private static TargetPictureTextures.Decoded resolveDecoded(Path path) {
        try {
            if (Files.size(path) > 33554432L) {
                throw Exceptions.rethrow(new IOException("file over 32 MB"));
            } else {
                String obj = path.getFileName().toString().toLowerCase(Locale.ROOT);
                if (obj.endsWith(".gif")) {
                    return invoke13(path);
                } else {
                    return obj.endsWith(".webp") ? resolveDecoded3(path) : resolveDecoded2(path);
                }
            }
        } catch (Throwable err) {
            if (!(err instanceof RuntimeException) && !(err instanceof OutOfMemoryError) && !(err instanceof IOException)) {
                throw Exceptions.rethrow(err);
            }

            logger8.warn("TargetESP picture {} not loaded: {}", path.getFileName(), err.toString());
            return null;
        }

    }

    private static TargetPictureTextures.Decoded resolveDecoded2(Path path) throws IOException {
        BufferedImage obj = ImageIO.read(path.toFile());
        if (obj == null) {
            throw Exceptions.rethrow(new IOException("unknown image format"));
        }

        process394(obj.getWidth(), obj.getHeight());
        int width = obj.getWidth();
        int height = obj.getHeight();
        int[] rgb = obj.getRGB(0, 0, width, height, null, 0, width);
        int[] ints = fit(width, height, 1);
        return new TargetPictureTextures.Decoded(ints[0], ints[1], List.of(shrink(rgb, width, height, ints[0], ints[1])), new int[]{1});

    }

    private static TargetPictureTextures.Decoded invoke13(Path path) throws IOException {
        try (ImageInputStream imageInputStream = ImageIO.createImageInputStream(path.toFile())) {
            Iterator imageReadersByFormatName = ImageIO.getImageReadersByFormatName("gif");
            if (!imageReadersByFormatName.hasNext()) {
                throw Exceptions.rethrow(new IOException("no GIF reader"));
            }

            ImageReader obj = (ImageReader)imageReadersByFormatName.next();

            try {
                obj.setInput(imageInputStream, false);
                int i = Math.min(obj.getNumImages(true), 200);
                if (i < 1) {
                    throw Exceptions.rethrow(new IOException("no frames"));
                }

                int obj2 = 0;
                int i2 = 0;
                Node node = resolveNode(
                    obj.getStreamMetadata() == null ? null : obj.getStreamMetadata().getAsTree("javax_imageio_gif_stream_1.0"), "LogicalScreenDescriptor"
                );
                if (node != null) {
                    obj2 = computeIndex174(node, "logicalScreenWidth", 0);
                    i2 = computeIndex174(node, "logicalScreenHeight", 0);
                }

                if (obj2 <= 0 || i2 <= 0) {
                    obj2 = obj.getWidth(0);
                    i2 = obj.getHeight(0);
                }

                process394(obj2, i2);
                int[] ints = fit(obj2, i2, i);
                BufferedImage bufferedImage = new BufferedImage(obj2, i2, 2);
                Graphics2D graphics2D = bufferedImage.createGraphics();
                ArrayList list = new ArrayList(i);
                int[] ints2 = new int[i];
                int i3 = 0;
                int[] ints3 = new int[obj2 * i2];

                try {
                    for (int i4 = 0; i4 < i; i4++) {
                        BufferedImage obj3 = obj.read(i4);
                        Node asTree = obj.getImageMetadata(i4).getAsTree("javax_imageio_gif_image_1.0");
                        Node node2 = resolveNode(asTree, "ImageDescriptor");
                        Node node3 = resolveNode(asTree, "GraphicControlExtension");
                        int i5 = computeIndex174(node2, "imageLeftPosition", 0);
                        int i6 = computeIndex174(node2, "imageTopPosition", 0);
                        String str = node3 == null ? "none" : text(node3, "disposalMethod");
                        int i7 = node3 == null ? 10 : computeIndex174(node3, "delayTime", 10);
                        BufferedImage bufferedImage2 = str.equals("restoreToPrevious") ? copy(bufferedImage) : null;
                        graphics2D.drawImage(obj3, i5, i6, null);
                        bufferedImage.getRGB(0, 0, obj2, i2, ints3, 0, obj2);
                        list.add(shrink(ints3, obj2, i2, ints[0], ints[1]));
                        i3 += (i7 <= 1 ? 10 : i7) * 10;
                        ints2[i4] = i3;
                        if (str.equals("restoreToBackgroundColor")) {
                            graphics2D.setComposite(AlphaComposite.Clear);
                            graphics2D.fillRect(i5, i6, obj3.getWidth(), obj3.getHeight());
                            graphics2D.setComposite(AlphaComposite.SrcOver);
                        } else if (bufferedImage2 != null) {
                            graphics2D.setComposite(AlphaComposite.Src);
                            graphics2D.drawImage(bufferedImage2, 0, 0, null);
                            graphics2D.setComposite(AlphaComposite.SrcOver);
                        }
                    }
                } finally {
                    graphics2D.dispose();
                }

                return new TargetPictureTextures.Decoded(ints[0], ints[1], list, ints2);
            } finally {
                obj.dispose();
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    private static TargetPictureTextures.Decoded resolveDecoded3(Path path) throws IOException {
        byte[] obj = Files.readAllBytes(path);
        int[] ints = new int[2];
        List list = webpLayout(obj, ints);
        ImageReader imageReader = new WebPImageReaderSpi().createReaderInstance();

        try (ImageInputStream imageInputStream = ImageIO.createImageInputStream(new ByteArrayInputStream(obj))) {
            imageReader.setInput(imageInputStream);
            int i = Math.min(imageReader.getNumImages(true), 200);
            if (i < 1) {
                throw Exceptions.rethrow(new IOException("no frames"));
            }

            if (i != 1 && list.size() >= i) {
                int obj4 = ints[0];
                int i4 = ints[1];
                process394(obj4, i4);
                int[] ints5 = fit(obj4, i4, i);
                BufferedImage bufferedImage = new BufferedImage(obj4, i4, 2);
                Graphics2D graphics2D = bufferedImage.createGraphics();
                ArrayList list2 = new ArrayList(i);
                int[] ints3 = new int[i];
                int i2 = 0;
                int[] ints4 = new int[obj4 * i4];

                try {
                    for (int i3 = 0; i3 < i; i3++) {
                        TargetPictureTextures.WebpFrame obj3 = (TargetPictureTextures.WebpFrame)list.get(i3);
                        BufferedImage bufferedImage2 = imageReader.read(i3);
                        graphics2D.setComposite(obj3.blend() ? AlphaComposite.SrcOver : AlphaComposite.Src);
                        graphics2D.drawImage(bufferedImage2, obj3.x(), obj3.y(), null);
                        graphics2D.setComposite(AlphaComposite.SrcOver);
                        bufferedImage.getRGB(0, 0, obj4, i4, ints4, 0, obj4);
                        list2.add(shrink(ints4, obj4, i4, ints5[0], ints5[1]));
                        i2 += obj3.durationMs() <= 10 ? 100 : obj3.durationMs();
                        ints3[i3] = i2;
                        if (obj3.dispose()) {
                            graphics2D.setComposite(AlphaComposite.Clear);
                            graphics2D.fillRect(obj3.x(), obj3.y(), obj3.width(), obj3.height());
                            graphics2D.setComposite(AlphaComposite.SrcOver);
                        }
                    }
                } finally {
                    graphics2D.dispose();
                }

                return new TargetPictureTextures.Decoded(ints5[0], ints5[1], list2, ints3);
            } else {
                BufferedImage obj2 = imageReader.read(0);
                int width = obj2.getWidth();
                int height = obj2.getHeight();
                process394(width, height);
                int[] ints2 = fit(width, height, 1);
                return new TargetPictureTextures.Decoded(
                    ints2[0], ints2[1], List.of(shrink(obj2.getRGB(0, 0, width, height, null, 0, width), width, height, ints2[0], ints2[1])), new int[]{1}
                );
            }
        } finally {
            imageReader.dispose();
        }

    }

    public static List webpLayout(byte[] bytes, int[] ints) throws IOException {
        if (bytes.length >= 12 && check339(bytes, 0, "RIFF") && check339(bytes, 8, "WEBP")) {
            ArrayList obj = new ArrayList();
            int i = 12;

            while (i + 8 <= bytes.length) {
                String obj2 = new String(bytes, i, 4, StandardCharsets.US_ASCII);
                long l = computeKey27(bytes, i + 4);
                int i2 = i + 8;
                if (l > bytes.length - i2) {
                    break;
                }

                if (obj2.equals("VP8X") && l >= 10L) {
                    ints[0] = computeIndex175(bytes, i2 + 4) + 1;
                    ints[1] = computeIndex175(bytes, i2 + 7) + 1;
                } else if (obj2.equals("ANMF") && l >= 16L) {
                    int obj3 = bytes[i2 + 15] & 255;
                    obj.add(
                        new TargetPictureTextures.WebpFrame(
                            computeIndex175(bytes, i2) * 2,
                            computeIndex175(bytes, i2 + 3) * 2,
                            computeIndex175(bytes, i2 + 6) + 1,
                            computeIndex175(bytes, i2 + 9) + 1,
                            computeIndex175(bytes, i2 + 12),
                            (obj3 & 2) == 0,
                            (obj3 & 1) != 0
                        )
                    );
                }

                i = i2 + (int)l + (int)(l & 1L);
            }

            return obj;
        } else {
            throw Exceptions.rethrow(new IOException("not a WebP file"));
        }

    }

    private static boolean check339(byte[] bytes, int i, String str) {
        for (int i2 = 0; i2 < str.length(); i2++) {
            if (bytes[i + i2] != str.charAt(i2)) {
                return false;
            }
        }

        return true;
    }

    private static int computeIndex175(byte[] bytes, int i) {
        return bytes[i] & 0xFF | (bytes[i + 1] & 0xFF) << 8 | (bytes[i + 2] & 0xFF) << 16;
    }

    private static long computeKey27(byte[] bytes, int i) {
        return computeIndex175(bytes, i) | (long)(bytes[i + 3] & 0xFF) << 24;
    }

    private static void process394(int i, int i2) throws IOException {
        if (i <= 0 || i2 <= 0 || i > 4096 || i2 > 4096) {
            throw Exceptions.rethrow(new IOException("size " + i + "x" + i2 + " outside 1..4096"));
        }

    }

    public static int[] fit(int i, int i2, int i3) {
        double obj = Math.min(256.0, Math.sqrt(1.0E7 / Math.max(1, i3)));
        double d = Math.min(1.0, obj / Math.max(i, i2));
        return new int[]{Math.max(1, (int)Math.round(i * d)), Math.max(1, (int)Math.round(i2 * d))};
    }

    public static int[] shrink(int[] ints, int i, int i2, int i3, int i4) {
        if (i3 == i && i4 == i2) {
            return (int[])ints.clone();
        }

        int[] obj = new int[i3 * i4];

        for (int i5 = 0; i5 < i4; i5++) {
            int obj2 = i5 * i2 / i4;
            int i6 = Math.max(obj2 + 1, (i5 + 1) * i2 / i4);

            for (int i7 = 0; i7 < i3; i7++) {
                int obj3 = i7 * i / i3;
                int i8 = Math.max(obj3 + 1, (i7 + 1) * i / i3);
                long l = 0L;
                long l2 = 0L;
                long l3 = 0L;
                long l4 = 0L;
                int i9 = 0;

                for (int i10 = obj2; i10 < i6; i10++) {
                    for (int i11 = obj3; i11 < i8; i11++) {
                        int obj4 = ints[i10 * i + i11];
                        int i12 = obj4 >>> 24;
                        l += i12;
                        l2 += (long)(obj4 >> 16 & 0xFF) * i12;
                        l3 += (long)(obj4 >> 8 & 0xFF) * i12;
                        l4 += (long)(obj4 & 0xFF) * i12;
                        i9++;
                    }
                }

                obj[i5 * i3 + i7] = l == 0L
                    ? 0
                    : (int)(l / i9) << 24 | (int)(l2 / l) << 16 | (int)(l3 / l) << 8 | (int)(l4 / l);
            }
        }

        return obj;
    }

    private static BufferedImage copy(BufferedImage bufferedImage2) {
        BufferedImage bufferedImage = new BufferedImage(bufferedImage2.getWidth(), bufferedImage2.getHeight(), 2);
        Graphics2D graphics2D = bufferedImage.createGraphics();
        graphics2D.drawImage(bufferedImage2, 0, 0, null);
        graphics2D.dispose();
        return bufferedImage;
    }

    private static Node resolveNode(Node node, String str) {
        if (node == null) {
            return null;
        }

        for (Node firstChild = node.getFirstChild(); firstChild != null; firstChild = firstChild.getNextSibling()) {
            if (firstChild.getNodeName().equals(str)) {
                return firstChild;
            }
        }

        return null;
    }

    private static String text(Node node, String str) {
        NamedNodeMap obj = node == null ? null : node.getAttributes();
        Node node2 = obj == null ? null : obj.getNamedItem(str);
        return node2 == null ? "" : node2.getNodeValue();

    }

    private static int computeIndex174(Node node, String str, int i) {
        try {
            return Integer.parseInt(text(node, str));
        } catch (NumberFormatException failure) {
            return i;
        }

    }

    private static TargetPictureTextures.Decoded lmb_texture_0(Path path) {
        return resolveDecoded(path);
    }

    public static Predicate<String> makePredicate36(String str) {
        return (_p0) -> str.equalsIgnoreCase((String)_p0);
    }

    public static Predicate<String> makePredicate37(String str) {
        return (_p0) -> str.equalsIgnoreCase((String)_p0);
    }

    public static Supplier<TargetPictureTextures.Decoded> makeSupplier11(Path path) {
        return () -> TargetPictureTextures.readValue846(path);
    }

    public static TargetPictureTextures.Decoded readValue846(Path path) {
        return lmb_texture_0(path);
    }

    static {
        Logger logger = LoggerFactory.getLogger("veylance/targetesp");
        logger8 = logger;
        String[] strings = new String[0];
        Path path = ClientPaths.resolvePath("veylance", strings).resolve("targetesp");
        path13 = path;
        Set set = Set.of("png", "jpg", "jpeg", "bmp", "gif", "webp");
        tracked35 = set;
        Map map = Map.of();
        table111 = map;
        HashMap hashMap = new HashMap();
        table112 = hashMap;
    }

    public record Decoded(int width, int height, List<int[]> frames, int[] ends) {
        @Override
        public final String toString() {
            return RecordSupport.toString(this, TargetPictureTextures.Decoded.class, "width;height;frames;ends", "1:width\n1:height\n1:frames\n1:ends");
        }

        @Override
        public final int hashCode() {
            return RecordSupport.hashCode(this, TargetPictureTextures.Decoded.class, "width;height;frames;ends", "1:width\n1:height\n1:frames\n1:ends");
        }

        @Override
        public final boolean equals(Object obj) {
            return RecordSupport.equals(this, obj, TargetPictureTextures.Decoded.class, "width;height;frames;ends", "1:width\n1:height\n1:frames\n1:ends");
        }
    }

    public record Entry(Path path, long modified) {
        @Override
        public final String toString() {
            return RecordSupport.toString(this, TargetPictureTextures.Entry.class, "path;modified", "1:path\n1:modified");
        }

        @Override
        public final int hashCode() {
            return RecordSupport.hashCode(this, TargetPictureTextures.Entry.class, "path;modified", "1:path\n1:modified");
        }

        @Override
        public final boolean equals(Object obj) {
            return RecordSupport.equals(this, obj, TargetPictureTextures.Entry.class, "path;modified", "1:path\n1:modified");
        }
    }

    public static final class Loaded {
        public final long stamp499;
        public CompletableFuture completableFuture3;
        public Identifier resourceId12;
        public DynamicTexture dynamicTexture3;
        public List entries159 = List.of();
        public int[] countArray90;
        public long stamp500;
        public int count1259;
        public boolean enabled491;

        public Loaded(long l) {
            this.stamp499 = l;
        }
    }

    public static final class SmoothTexture extends DynamicTexture {
        public SmoothTexture(String str, NativeImage nativeImage) {
            super(makeSupplier32(str), nativeImage);
            this.sampler = RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR);
        }

        private static String lmb_new_0(String str) {
            return "Veylance TargetESP " + str;
        }

        public static Supplier<String> makeSupplier32(String str) {
            return new TargetPictureTextures.SmoothTexture.SupplierHandler10(str);
        }

        public static String readValue1207(String str) {
            return lmb_new_0(str);
        }

        public static final class SupplierHandler10 implements Supplier {
            private final String capture0;

            public SupplierHandler10(String str) {
                this.capture0 = str;
            }

            @Override
            public Object get() {
                return TargetPictureTextures.SmoothTexture.readValue1207(this.capture0);
            }
        }
    }

    public record WebpFrame(int x, int y, int width, int height, int durationMs, boolean blend, boolean dispose) {
        @Override
        public final String toString() {
            return RecordSupport.toString(
                this,
                TargetPictureTextures.WebpFrame.class,
                "x;y;width;height;durationMs;blend;dispose",
                "1:x\n1:y\n1:width\n1:height\n1:durationMs\n1:blend\n1:dispose"
            );
        }

        @Override
        public final int hashCode() {
            return RecordSupport.hashCode(
                this,
                TargetPictureTextures.WebpFrame.class,
                "x;y;width;height;durationMs;blend;dispose",
                "1:x\n1:y\n1:width\n1:height\n1:durationMs\n1:blend\n1:dispose"
            );
        }

        @Override
        public final boolean equals(Object obj) {
            return RecordSupport.equals(
                this,
                obj,
                TargetPictureTextures.WebpFrame.class,
                "x;y;width;height;durationMs;blend;dispose",
                "1:x\n1:y\n1:width\n1:height\n1:durationMs\n1:blend\n1:dispose"
            );
        }
    }
}
