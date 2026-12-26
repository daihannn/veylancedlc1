package ru.veylance.client.gui;
import ru.veylance.client.config.AtomicProperties;
import ru.veylance.client.config.ClientPaths;

import com.mojang.blaze3d.Blaze3D;
import com.mojang.blaze3d.platform.NativeImage;
import com.sun.jna.platform.FileUtils;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.stream.Stream;
import javax.imageio.ImageIO;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.veylance.client.util.RecordSupport;
import ru.veylance.client.util.Exceptions;

public final class MenuBackgrounds {
    private static final Logger LOGGER;
    private static final Path SETTINGS_FILE;
    public static final Path CUSTOM_DIRECTORY;
    private static final float TRANSITION_SECONDS = 0.6F;
    private static final int MAX_CUSTOM_BACKGROUNDS = 8;
    private static final List BUILTIN_BACKGROUNDS;
    private static final List customBackgrounds;
    private static final Map pathsById;
    private static final Map playbackById;
    private static final Map secondaryTextureIds;
    private static final Set pendingIds;
    private static final Map brightnessById;
    private static List backgrounds;
    private static String selectedId;
    private static String previousId;
    private static long transitionStartedNanos;

    private MenuBackgrounds() {
    }

    public static List all() {
        return backgrounds;
    }

    public static int index() {
        for (int i = 0; i < backgrounds.size(); i++) {
            if (((MenuBackgrounds.Background)backgrounds.get(i)).id().equals(selectedId)) {
                return i;
            }
        }

        return 0;
    }

    public static MenuBackgrounds.Background current() {
        return (MenuBackgrounds.Background)backgrounds.get(index());
    }

    public static MenuBackgrounds.Background previous() {
        if (previousId != null && !(transition() >= 1.0F)) {
            for (MenuBackgrounds.Background background : (Iterable<MenuBackgrounds.Background>)(Object)(backgrounds)) {
                if (background.id().equals(previousId)) {
                    return background;
                }
            }

            return null;
        } else {
            return null;
        }
    }

    public static float transition() {
        if (previousId == null) {
            return 1.0F;
        }

        float obj = Math.min(1.0F, (float)(System.nanoTime() - transitionStartedNanos) / 1.0E9F / 0.6F);
        if (obj >= 1.0F) {
            previousId = null;
        }

        return obj;
    }

    public static void animate() {
        long obj = System.nanoTime();
        MenuBackgrounds.Background background = current();
        MenuBackgrounds.Background background2 = previous();
        MenuBackgroundPlayback menuBackgroundPlayback = (MenuBackgroundPlayback)playbackById.get(background.id());
        if (menuBackgroundPlayback != null) {
            Minecraft.getInstance().getFramerateLimitTracker().onInputReceived();
            menuBackgroundPlayback.tick(obj);
        }

        if (background2 != null && (menuBackgroundPlayback = (MenuBackgroundPlayback)playbackById.get(background2.id())) != null) {
            menuBackgroundPlayback.tick(obj);
        }
    }

    public static float wordmarkBrightness(MenuBackgrounds.Background background) {
        Float obj = (Float)brightnessById.get(background.id());
        if (obj != null) {
            return obj;
        }

        float obj2 = 0.2F;

        try (
            InputStream inputStream = Minecraft.getInstance().getResourceManager().open(background.blurred());
            NativeImage nativeImage = NativeImage.read(inputStream);
        ) {
            obj2 = sampleWordmarkBrightness(nativeImage) * (1.0F - 0.42F * background.dim());
        } catch (Throwable failure) {
            if (!(failure instanceof RuntimeException) && !(failure instanceof IOException)) {
                throw Exceptions.rethrow(failure);
            }

            Exception obj3 = (Exception)failure;
            LOGGER.debug("No brightness for {}", background.id(), obj3);
        }

        brightnessById.put(background.id(), obj2);
        return obj2;

    }

    private static float sampleWordmarkBrightness(NativeImage image) {
        int obj = Math.round(image.getWidth() * 0.41F);
        int i = Math.round(image.getWidth() * 0.59F);
        int i2 = Math.round(image.getHeight() * 0.31F);
        int i3 = Math.round(image.getHeight() * 0.43F);
        double d = 0.0;
        int i4 = 0;

        for (int i5 = i2; i5 < i3; i5 += 2) {
            for (int i6 = obj; i6 < i; i6 += 2) {
                int pixel = image.getPixel(i6, i5);
                d += (0.2126 * (pixel >> 16 & 0xFF) + 0.7152 * (pixel >> 8 & 0xFF) + 0.0722 * (pixel & 0xFF)) / 255.0;
                i4++;
            }
        }

        return i4 == 0 ? 0.2F : (float)(d / i4);
    }

    public static Identifier sceneOf(MenuBackgrounds.Background background) {
        MenuBackgroundPlayback obj = (MenuBackgroundPlayback)playbackById.get(background.id());
        Identifier id2 = obj == null ? null : obj.base();
        return id2 != null ? id2 : background.scene();
    }

    public static Identifier blendOf(MenuBackgrounds.Background background) {
        MenuBackgroundPlayback obj = (MenuBackgroundPlayback)playbackById.get(background.id());
        return obj == null ? null : obj.blend();
    }

    public static float blendAmountOf(MenuBackgrounds.Background background) {
        MenuBackgroundPlayback obj = (MenuBackgroundPlayback)playbackById.get(background.id());
        return obj == null ? 0.0F : obj.blendAmount();
    }

    public static void select(int index) {
        if (index >= 0 && index < backgrounds.size()) {
            String selectedId2 = ((MenuBackgrounds.Background)backgrounds.get(index)).id();
            if (!selectedId2.equals(current().id())) {
                previousId = current().id();
                selectedId = selectedId2;
                transitionStartedNanos = System.nanoTime();
                save();
            }
        }
    }

    private static void save() {
        Properties properties = new Properties();
        properties.setProperty("background", selectedId);

        try {
            AtomicProperties.store(SETTINGS_FILE, properties, "Veylance main menu");
        } catch (Throwable failure) {
            if (!(failure instanceof IOException ioEx)) {
                throw Exceptions.rethrow(failure);
            }

            LOGGER.warn("Unable to save the menu background", ioEx);
        }

    }

    public static void openFolder() {
        try {
            Files.createDirectories(CUSTOM_DIRECTORY);
        } catch (Throwable failure) {
            if (!(failure instanceof IOException ioEx)) {
                throw Exceptions.rethrow(failure);
            }

            LOGGER.warn("Unable to create {}", CUSTOM_DIRECTORY, ioEx);
        }

        Blaze3D.openPath(CUSTOM_DIRECTORY);

    }

    public static boolean delete(int index) {
        if (index >= 0 && index < backgrounds.size() && ((MenuBackgrounds.Background)backgrounds.get(index)).custom()) {
            MenuBackgrounds.Background obj = (MenuBackgrounds.Background)backgrounds.get(index);
            Path path = (Path)pathsById.get(obj.id());

            try {
                FileUtils fileUtils = FileUtils.getInstance();
                if (path != null && Files.exists(path)) {
                    if (fileUtils.hasTrash()) {
                        fileUtils.moveToTrash(path.toFile());
                    } else {
                        Files.delete(path);
                    }
                }
            } catch (Throwable err) {
                if (!(err instanceof RuntimeException) && !(err instanceof LinkageError) && !(err instanceof IOException)) {
                    throw Exceptions.rethrow(err);
                }

                LOGGER.warn("Unable to remove menu background {}", path, err);
                return false;
            }

            releaseBackground(obj);
            rebuildList();
            if (obj.id().equals(previousId)) {
                previousId = null;
            }

            if (obj.id().equals(selectedId)) {
                previousId = null;
                selectedId = ((MenuBackgrounds.Background)BUILTIN_BACKGROUNDS.get(0)).id();
                save();
            }

            return true;
        } else {
            return false;
        }

    }

    public static void refresh() {
        List obj;
        try {
            Files.createDirectories(CUSTOM_DIRECTORY);

            try (Stream stream2 = Files.list(CUSTOM_DIRECTORY)) {
                obj = stream2.filter(((Predicate)((_p0) -> MenuBackgrounds.readValue699((Path)_p0)))).sorted().limit(8L).toList();
            }
        } catch (Throwable failure) {
            if (failure instanceof IOException ioEx) {
                LOGGER.warn("Unable to list menu backgrounds", ioEx);
                return;
            }

            throw Exceptions.rethrow(failure);
        }

        HashSet obj3 = new HashSet();

        for (Path path : (Iterable<Path>)(Object)(obj)) {
            String obj2 = customId(path);
            obj3.add(obj2);
            if (!pendingIds.contains(obj2) && !customBackgrounds.stream().anyMatch(makePredicate29(obj2))) {
                pendingIds.add(obj2);
                CompletableFuture.supplyAsync(makeSupplier7(path), Util.ioPool())
                    .thenAcceptAsync(makeConsumer5(obj2, path), Minecraft.getInstance());
            }
        }

        boolean obj4 = false;

        for (MenuBackgrounds.Background background : (Iterable<MenuBackgrounds.Background>)(Object)(List.copyOf(customBackgrounds))) {
            if (!obj3.contains(background.id())) {
                releaseBackground(background);
                obj4 = true;
            }
        }

        if (obj4) {
            rebuildList();
        }

    }

    private static void releaseBackground(MenuBackgrounds.Background background) {
        customBackgrounds.remove(background);
        pathsById.remove(background.id());
        MenuBackgroundPlayback menuBackgroundPlayback = (MenuBackgroundPlayback)playbackById.remove(background.id());
        if (menuBackgroundPlayback != null) {
            menuBackgroundPlayback.close();
        }

        TextureManager textureManager = Minecraft.getInstance().getTextureManager();
        Identifier id2 = (Identifier)secondaryTextureIds.remove(background.id());
        if (id2 != null) {
            textureManager.release(id2);
        }

        textureManager.release(background.scene());
        textureManager.release(background.blurred());
        textureManager.release(background.thumbnail());
    }

    private static String customId(Path path) {
        long obj;
        try {
            obj = Files.getLastModifiedTime(path).toMillis();
        } catch (Throwable failure) {
            if (!(failure instanceof IOException ioEx)) {
                throw Exceptions.rethrow(failure);
            }

            obj = 0L;
        }

        return "custom:" + path.getFileName() + "@" + obj;

    }

    private static MenuBackgrounds.Decoded decode(Path path) {
        String obj = path.getFileName().toString().toLowerCase(Locale.ROOT);

        try {
            if (obj.endsWith(".mp4")) {
                MenuBackgroundPlayback.Video obj5 = MenuBackgroundPlayback.Video.probe(path);
                BufferedImage bufferedImage3 = obj5.posterImage();
                return new MenuBackgrounds.Decoded(obj5.poster, toNativeImage(blur(cover(bufferedImage3, 240, 135), 4)), toNativeImage(cover(bufferedImage3, 192, 108)), obj5);
            }

            if (obj.endsWith(".gif")) {
                MenuBackgroundPlayback.Gif obj2 = MenuBackgroundPlayback.Gif.decode(path);
                if (obj2 != null) {
                    NativeImage obj6 = (NativeImage)obj2.frames.get(0);
                    NativeImage nativeImage = new NativeImage(obj6.getWidth(), obj6.getHeight(), false);
                    nativeImage.copyFrom(obj6);
                    BufferedImage bufferedImage2 = cover(obj2.poster, 480, 270);
                    return new MenuBackgrounds.Decoded(
                        nativeImage, toNativeImage(blur(cover(bufferedImage2, 240, 135), 4)), toNativeImage(cover(bufferedImage2, 192, 108)), obj2
                    );
                }
            }

            BufferedImage obj4 = ImageIO.read(path.toFile());
            if (obj4 == null) {
                return null;
            }

            int[] obj3 = MenuBackgroundPlayback.frameSize(obj4.getWidth(), obj4.getHeight(), MenuBackgroundPlayback.targetWidth());
            BufferedImage bufferedImage = cover(obj4, obj3[0], obj3[1]);
            return new MenuBackgrounds.Decoded(
                toNativeImage(bufferedImage), toNativeImage(blur(cover(bufferedImage, 240, 135), 4)), toNativeImage(cover(bufferedImage, 192, 108)), null
            );
        } catch (Throwable err) {
            if (!(err instanceof RuntimeException) && !(err instanceof OutOfMemoryError) && !(err instanceof IOException)) {
                throw Exceptions.rethrow(err);
            }

            LOGGER.warn("Unable to read menu background {}", path, err);
            return null;
        }

    }

    private static BufferedImage cover(BufferedImage image, int width, int height) {
        double obj = Math.max((double)width / image.getWidth(), (double)height / image.getHeight());
        int i = (int)Math.ceil(image.getWidth() * obj);
        int i2 = (int)Math.ceil(image.getHeight() * obj);
        BufferedImage bufferedImage = new BufferedImage(width, height, 1);
        Graphics2D graphics2D = bufferedImage.createGraphics();
        graphics2D.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        graphics2D.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        graphics2D.drawImage(image, (width - i) / 2, (height - i2) / 2, i, i2, null);
        graphics2D.dispose();
        return bufferedImage;
    }

    private static BufferedImage blur(BufferedImage image, int radius) {
        int width = image.getWidth();
        int height = image.getHeight();
        int[] rgb = image.getRGB(0, 0, width, height, null, 0, width);
        int[] ints = new int[rgb.length];

        for (int i = 0; i < 3; i++) {
            blurPass(rgb, ints, width, height, radius, true);
            blurPass(ints, rgb, width, height, radius, false);
        }

        image.setRGB(0, 0, width, height, rgb, 0, width);
        return image;
    }

    private static void blurPass(int[] source, int[] destination, int width, int height, int radius, boolean horizontal) {
        int obj = horizontal ? height : width;
        int i = horizontal ? width : height;

        for (int i2 = 0; i2 < obj; i2++) {
            for (int i3 = 0; i3 < i; i3++) {
                int obj2 = 0;
                int i4 = 0;
                int i5 = 0;
                int i6 = 0;

                for (int i7 = -radius; i7 <= radius; i7++) {
                    int obj3 = Math.max(0, Math.min(i - 1, i3 + i7));
                    int i8 = horizontal ? source[i2 * width + obj3] : source[obj3 * width + i2];
                    obj2 += i8 >> 16 & 0xFF;
                    i4 += i8 >> 8 & 0xFF;
                    i5 += i8 & 0xFF;
                    i6++;
                }

                int obj4 = horizontal ? i2 * width + i3 : i3 * width + i2;
                destination[obj4] = 0xFF000000 | obj2 / i6 << 16 | i4 / i6 << 8 | i5 / i6;
            }
        }
    }

    private static NativeImage toNativeImage(BufferedImage image) {
        NativeImage nativeImage = new NativeImage(image.getWidth(), image.getHeight(), false);
        MenuBackgroundPlayback.fill(
            image.getRGB(0, 0, image.getWidth(), image.getHeight(), null, 0, image.getWidth()), image.getWidth(), image.getHeight(), nativeImage
        );
        return nativeImage;
    }

    private static void register(String id, Path path, MenuBackgrounds.Decoded decoded) {
        TextureManager textureManager = Minecraft.getInstance().getTextureManager();
        String str = "custom_background/" + Integer.toHexString(id.hashCode());
        Identifier id2 = Identifier.fromNamespaceAndPath("veylance", str);
        Identifier id3 = Identifier.fromNamespaceAndPath("veylance", str + "_blur");
        Identifier id4 = Identifier.fromNamespaceAndPath("veylance", str + "_thumb");
        DynamicTexture dynamicTexture = new DynamicTexture(makeSupplier8(path), decoded.scene());
        textureManager.register(id2, dynamicTexture);
        textureManager.register(id3, new DynamicTexture(((Supplier)(() -> MenuBackgrounds.readValue703())), decoded.blurred()));
        textureManager.register(id4, new DynamicTexture(((Supplier)(() -> MenuBackgrounds.readValue705())), decoded.thumbnail()));
        brightnessById.put(id, sampleWordmarkBrightness(decoded.blurred()) * 0.811F);
        if (decoded.animation() instanceof MenuBackgroundPlayback.Video) {
            NativeImage nativeImage = new NativeImage(decoded.scene().getWidth(), decoded.scene().getHeight(), false);
            nativeImage.copyFrom(decoded.scene());
            Identifier id5 = Identifier.fromNamespaceAndPath("veylance", str + "_next");
            DynamicTexture dynamicTexture2 = new DynamicTexture(((Supplier)(() -> MenuBackgrounds.readValue706())), nativeImage);
            textureManager.register(id5, dynamicTexture2);
            decoded.animation().attachOverlay(dynamicTexture2, id2, id5);
            secondaryTextureIds.put(id, id5);
        }

        if (decoded.animation() != null) {
            decoded.animation().attach(dynamicTexture);
            playbackById.put(id, decoded.animation());
        }

        String obj = path.getFileName().toString();
        String str2 = obj.contains(".") ? obj.substring(0, obj.lastIndexOf(46)) : obj;
        String str3 = obj.toLowerCase(Locale.ROOT).endsWith(".mp4") ? "Видео" : (decoded.animation() != null ? "Гифка" : "Свой фон");
        customBackgrounds.add(
            new MenuBackgrounds.Background(
                id, str2.length() > 18 ? str2.substring(0, 17) + "…" : str2, str3, 0.45F, -1, id2, id3, id4, decoded.animation() != null
            )
        );
        customBackgrounds.sort(((Comparator)((_p0, _p1) -> MenuBackgrounds.readValue707((MenuBackgrounds.Background)_p0, (MenuBackgrounds.Background)_p1))));
        pathsById.put(id, path);
        rebuildList();
    }

    private static void rebuildList() {
        ArrayList obj = new ArrayList(BUILTIN_BACKGROUNDS);
        obj.addAll(customBackgrounds);
        backgrounds = List.copyOf(obj);
    }

    private static String load() {
        if (!Files.isRegularFile(SETTINGS_FILE)) {
            return ((MenuBackgrounds.Background)BUILTIN_BACKGROUNDS.get(0)).id();
        }

        try {
            return AtomicProperties.load(SETTINGS_FILE).getProperty("background", ((MenuBackgrounds.Background)BUILTIN_BACKGROUNDS.get(0)).id());
        } catch (Throwable failure) {
            if (!(failure instanceof IllegalArgumentException) && !(failure instanceof IOException)) {
                throw Exceptions.rethrow(failure);
            }

            Exception obj = (Exception)failure;
            LOGGER.warn("Unable to load the menu background", obj);
            return ((MenuBackgrounds.Background)BUILTIN_BACKGROUNDS.get(0)).id();
        }

    }

    private static int lmb_register_4(MenuBackgrounds.Background background, MenuBackgrounds.Background background2) {
        return background.id().compareTo(background2.id());
    }

    private static String lmb_register_3() {
        return "Veylance background next frame";
    }

    private static String lmb_register_2() {
        return "Veylance background thumbnail";
    }

    private static String lmb_register_1() {
        return "Veylance background blur";
    }

    private static String lmb_register_0(Path path) {
        return "Veylance background " + path.getFileName();
    }

    private static void lmb_refresh_3(String str, Path path, MenuBackgrounds.Decoded decoded) {
        pendingIds.remove(str);
        if (decoded != null) {
            register(str, path, decoded);
        }
    }

    private static MenuBackgrounds.Decoded lmb_refresh_2(Path path) {
        return decode(path);
    }

    private static boolean lmb_refresh_1(String str, MenuBackgrounds.Background background) {
        return background.id().equals(str);
    }

    private static boolean lmb_refresh_0(Path path) {
        String obj = path.getFileName().toString().toLowerCase(Locale.ROOT);
        return Files.isRegularFile(path)
            && (obj.endsWith(".png") || obj.endsWith(".jpg") || obj.endsWith(".jpeg") || obj.endsWith(".gif") || obj.endsWith(".mp4"));
    }

    public static Predicate<MenuBackgrounds.Background> makePredicate29(String str) {
        return (_p0) -> MenuBackgrounds.readValue700(str, (MenuBackgrounds.Background)_p0);
    }

    public static Supplier<MenuBackgrounds.Decoded> makeSupplier7(Path path) {
        return () -> MenuBackgrounds.readValue701(path);
    }

    public static Consumer<MenuBackgrounds.Decoded> makeConsumer5(String str, Path path) {
        return (_p0) -> { MenuBackgrounds.writeValue478(str, path, (MenuBackgrounds.Decoded)_p0); };
    }

    public static Supplier<String> makeSupplier8(Path path) {
        return () -> MenuBackgrounds.readValue702(path);
    }

    public static boolean readValue699(Path path) {
        return lmb_refresh_0(path);
    }

    public static boolean readValue700(String str, MenuBackgrounds.Background background) {
        return lmb_refresh_1(str, background);
    }

    public static MenuBackgrounds.Decoded readValue701(Path path) {
        return lmb_refresh_2(path);
    }

    public static void writeValue478(String str, Path path, MenuBackgrounds.Decoded decoded) {
        lmb_refresh_3(str, path, decoded);
    }

    public static String readValue702(Path path) {
        return lmb_register_0(path);
    }

    public static String readValue703() {
        return lmb_register_1();
    }

    public static String readValue705() {
        return lmb_register_2();
    }

    public static String readValue706() {
        return lmb_register_3();
    }

    public static int readValue707(MenuBackgrounds.Background background, MenuBackgrounds.Background background2) {
        return lmb_register_4(background, background2);
    }

    static {
        Logger logger = LoggerFactory.getLogger("veylance/menu");
        LOGGER = logger;
        String[] strings = new String[0];
        Path settingsFile = ClientPaths.resolvePath("veylance-menu.properties", strings);
        SETTINGS_FILE = settingsFile;
        String[] strings2 = new String[0];
        Path customDirectory = ClientPaths.resolvePath("veylance", strings2).resolve("backgrounds");
        CUSTOM_DIRECTORY = customDirectory;
        Identifier menuScene = Identifier.fromNamespaceAndPath("veylance", "textures/menu/mainmenu_figma_pink.png");
        Identifier menuBlur = Identifier.fromNamespaceAndPath("veylance", "textures/menu/mainmenu_figma_pink_blur.png");
        MenuBackgrounds.Background background = new MenuBackgrounds.Background(
            "mainmenu_figma_pink", "Veylance", "Main Menu", 0F, -1,
            menuScene, menuBlur, menuBlur, false);
        List builtinBackgrounds = List.of(background);
        BUILTIN_BACKGROUNDS = builtinBackgrounds;
        ArrayList customBackgrounds2 = new ArrayList();
        customBackgrounds = customBackgrounds2;
        HashMap pathsById2 = new HashMap();
        pathsById = pathsById2;
        HashMap playbackById2 = new HashMap();
        playbackById = playbackById2;
        HashMap secondaryTextureIds2 = new HashMap();
        secondaryTextureIds = secondaryTextureIds2;
        HashSet pendingIds2 = new HashSet();
        pendingIds = pendingIds2;
        HashMap brightnessById2 = new HashMap();
        brightnessById = brightnessById2;
        List backgrounds2 = BUILTIN_BACKGROUNDS;
        backgrounds = backgrounds2;
        String selectedId2 = load();
        selectedId = selectedId2;
    }

    public record Background(
        String id, String name, String hint, float dim, int particles, Identifier scene, Identifier blurred, Identifier thumbnail, boolean animated
    ) {
        public static MenuBackgrounds.Background bundled(String id, String name, String hint, float dim, int particles) {
            return new MenuBackgrounds.Background(id, name, hint, dim, particles, texture(id, ""), texture(id, "_blur"), texture(id, "_thumb"), false);
        }

        public boolean custom() {
            return this.id.startsWith("custom:");
        }

        private static Identifier texture(String id, String suffix) {
            return Identifier.fromNamespaceAndPath("veylance", "textures/menu/" + id + suffix + ".png");
        }

        @Override
        public final String toString() {
            return RecordSupport.toString(
                this,
                MenuBackgrounds.Background.class,
                "id;name;hint;dim;particles;scene;blurred;thumbnail;animated",
                "1:id\n1:name\n1:hint\n1:dim\n1:particles\n1:scene\n1:blurred\n1:thumbnail\n1:animated"
            );
        }

        @Override
        public final int hashCode() {
            return RecordSupport.hashCode(
                this,
                MenuBackgrounds.Background.class,
                "id;name;hint;dim;particles;scene;blurred;thumbnail;animated",
                "1:id\n1:name\n1:hint\n1:dim\n1:particles\n1:scene\n1:blurred\n1:thumbnail\n1:animated"
            );
        }

        @Override
        public final boolean equals(Object obj) {
            return RecordSupport.equals(
                this,
                obj,
                MenuBackgrounds.Background.class,
                "id;name;hint;dim;particles;scene;blurred;thumbnail;animated",
                "1:id\n1:name\n1:hint\n1:dim\n1:particles\n1:scene\n1:blurred\n1:thumbnail\n1:animated"
            );
        }
    }

    public record Decoded(NativeImage scene, NativeImage blurred, NativeImage thumbnail, MenuBackgroundPlayback animation) {
        @Override
        public final String toString() {
            return RecordSupport.toString(
                this, MenuBackgrounds.Decoded.class, "scene;blurred;thumbnail;animation", "1:scene\n1:blurred\n1:thumbnail\n1:animation"
            );
        }

        @Override
        public final int hashCode() {
            return RecordSupport.hashCode(
                this, MenuBackgrounds.Decoded.class, "scene;blurred;thumbnail;animation", "1:scene\n1:blurred\n1:thumbnail\n1:animation"
            );
        }

        @Override
        public final boolean equals(Object obj) {
            return RecordSupport.equals(
                this, obj, MenuBackgrounds.Decoded.class, "scene;blurred;thumbnail;animation", "1:scene\n1:blurred\n1:thumbnail\n1:animation"
            );
        }
    }

}
