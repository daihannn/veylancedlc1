package ru.veylance.client.gui;
import ru.veylance.client.util.AudioPlaybackActivity;
import ru.veylance.client.util.WindowsMediaFoundation;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.platform.Window;
import com.mojang.blaze3d.systems.RenderSystem;
import java.awt.AlphaComposite;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.IntBuffer;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;
import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.SourceDataLine;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundSource;
import org.lwjgl.system.MemoryUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.w3c.dom.NamedNodeMap;
import org.w3c.dom.Node;
import ru.veylance.client.util.RecordSupport;
import ru.veylance.client.util.Exceptions;

public abstract class MenuBackgroundPlayback implements AutoCloseable {
    private static final Logger LOGGER;
    protected DynamicTexture primaryTexture;
    protected DynamicTexture secondaryTexture;
    protected Identifier primaryTextureId;
    protected Identifier secondaryTextureId;

    public static int targetWidth() {
        Window window = Minecraft.getInstance().getWindow();
        return Math.max(1280, Math.min(3840, window == null ? 1920 : window.getWidth()));
    }

    public void attach(DynamicTexture texture) {
        this.primaryTexture = texture;
    }

    public void attachOverlay(DynamicTexture texture, Identifier primaryId, Identifier secondaryId) {
        this.secondaryTexture = texture;
        this.primaryTextureId = primaryId;
        this.secondaryTextureId = secondaryId;
    }

    public Identifier base() {
        return null;
    }

    public Identifier blend() {
        return null;
    }

    public float blendAmount() {
        return 0.0F;
    }

    public abstract void tick(long l);

    @Override
    public abstract void close();

    public static int[] frameSize(int sourceWidth, int sourceHeight, int targetWidth) {
        int obj = Math.min(sourceWidth, Math.round(sourceHeight * 16.0F / 9.0F));
        int i = Math.max(16, Math.min(targetWidth, obj));
        return new int[]{i, Math.max(9, Math.round(i * 9.0F / 16.0F))};
    }

    public static void fill(int[] argb, int sourceWidth, int sourceHeight, NativeImage destination) {
        int width = destination.getWidth();
        int height = destination.getHeight();
        float f = Math.min(sourceWidth, sourceHeight * 1.7777778F);
        float f2 = f / 1.7777778F;
        float f3 = (sourceWidth - f) * 0.5F;
        float f4 = (sourceHeight - f2) * 0.5F;
        float f5 = f / width;
        float f6 = f2 / height;
        IntBuffer intBuffer = MemoryUtil.memIntBuffer(destination.getPointer(), width * height);
        int[] ints = new int[width];
        int[] ints2 = new int[width];

        for (int i = 0; i < width; i++) {
            ints2[i] = Math.min(sourceWidth - 1, (int)(f3 + (i + 0.5F) * f5));
        }

        for (int i3 = 0; i3 < height; i3++) {
            int obj = Math.min(sourceHeight - 1, (int)(f4 + (i3 + 0.5F) * f6)) * sourceWidth;

            for (int i2 = 0; i2 < width; i2++) {
                int obj2 = argb[obj + ints2[i2]];
                ints[i2] = 0xFF000000 | (obj2 & 0xFF) << 16 | obj2 & 0xFF00 | obj2 >> 16 & 0xFF;
            }

            intBuffer.put(i3 * width, ints);
        }
    }

    public static BufferedImage toImage(int[] argb, int width, int height) {
        BufferedImage bufferedImage = new BufferedImage(width, height, 1);
        bufferedImage.setRGB(0, 0, width, height, argb, 0, width);
        return bufferedImage;
    }

    private static Node childNode(Node parent, String name) {
        if (parent == null) {
            return null;
        }

        for (Node firstChild = parent.getFirstChild(); firstChild != null; firstChild = firstChild.getNextSibling()) {
            if (firstChild.getNodeName().equals(name)) {
                return firstChild;
            }
        }

        return null;
    }

    private static String text(Node node, String attribute) {
        NamedNodeMap obj = node == null ? null : node.getAttributes();
        Node node2 = obj == null ? null : obj.getNamedItem(attribute);
        return node2 == null ? "" : node2.getNodeValue();

    }

    private static int intAttribute(Node node, String attribute, int fallback) {
        try {
            return Integer.parseInt(text(node, attribute));
        } catch (NumberFormatException failure) {
            return fallback;
        }

    }

    public static Logger readValue953() {
        return LOGGER;
    }

    public static Node readValue1013(Node node, String str) {
        return childNode(node, str);
    }

    public static int readValue1014(Node node, String str, int i) {
        return intAttribute(node, str, i);
    }

    public static String readValue1015(Node node, String str) {
        return text(node, str);
    }

    static {
        Logger logger = LoggerFactory.getLogger("veylance/menu");
        LOGGER = logger;
    }

    public static final class Gif extends MenuBackgroundPlayback {
        private static final long MAX_DECODED_BYTES = 335544320L;
        public final List frames;
        public final int[] frameEndMillis;
        public final BufferedImage poster;
        private long startedNanos;
        private int frameIndex = -1;

        private Gif(List list, int[] ints, BufferedImage bufferedImage) {
            this.frames = list;
            this.frameEndMillis = ints;
            this.poster = bufferedImage;
        }

        public static MenuBackgroundPlayback.Gif decode(Path path) throws IOException {
            try (ImageInputStream imageInputStream = ImageIO.createImageInputStream(path.toFile())) {
                ImageReader obj = ImageIO.getImageReadersByFormatName("gif").next();
                obj.setInput(imageInputStream, false);
                int i = Math.min(obj.getNumImages(true), 600);
                if (i <= 1) {
                    return null;
                }

                int obj2 = 0;
                int i2 = 0;
                Node node = MenuBackgroundPlayback.readValue1013(
                    obj.getStreamMetadata() == null ? null : obj.getStreamMetadata().getAsTree("javax_imageio_gif_stream_1.0"), "LogicalScreenDescriptor"
                );
                if (node != null) {
                    obj2 = MenuBackgroundPlayback.readValue1014(node, "logicalScreenWidth", 0);
                    i2 = MenuBackgroundPlayback.readValue1014(node, "logicalScreenHeight", 0);
                }

                if (obj2 <= 0 || i2 <= 0) {
                    obj2 = obj.getWidth(0);
                    i2 = obj.getHeight(0);
                }

                int[] obj3 = frameSize(obj2, i2, targetWidth());
                double d = Math.sqrt(3.3554432E8 / ((double)i * obj3[0] * obj3[1] * 4.0));
                if (d < 1.0) {
                    obj3 = frameSize(obj2, i2, Math.max(320, (int)(obj3[0] * d)));
                }

                BufferedImage bufferedImage = new BufferedImage(obj2, i2, 2);
                Graphics2D graphics2D = bufferedImage.createGraphics();
                ArrayList list = new ArrayList(i);
                int[] ints = new int[i];
                int i3 = 0;
                BufferedImage bufferedImage2 = null;
                int[] ints2 = new int[obj2 * i2];

                try {
                    for (int i4 = 0; i4 < i; i4++) {
                        BufferedImage obj4 = obj.read(i4);
                        Node asTree = obj.getImageMetadata(i4).getAsTree("javax_imageio_gif_image_1.0");
                        Node node2 = MenuBackgroundPlayback.readValue1013(asTree, "ImageDescriptor");
                        Node node3 = MenuBackgroundPlayback.readValue1013(asTree, "GraphicControlExtension");
                        int i5 = MenuBackgroundPlayback.readValue1014(node2, "imageLeftPosition", 0);
                        int i6 = MenuBackgroundPlayback.readValue1014(node2, "imageTopPosition", 0);
                        String str = node3 == null ? "none" : MenuBackgroundPlayback.readValue1015(node3, "disposalMethod");
                        int i7 = node3 == null ? 10 : MenuBackgroundPlayback.readValue1014(node3, "delayTime", 10);
                        BufferedImage bufferedImage3 = str.equals("restoreToPrevious") ? copy(bufferedImage) : null;
                        graphics2D.drawImage(obj4, i5, i6, null);
                        bufferedImage.getRGB(0, 0, obj2, i2, ints2, 0, obj2);
                        if (bufferedImage2 == null) {
                            bufferedImage2 = toImage(ints2, obj2, i2);
                        }

                        NativeImage nativeImage = new NativeImage(obj3[0], obj3[1], false);
                        fill(ints2, obj2, i2, nativeImage);
                        list.add(nativeImage);
                        i3 += (i7 <= 1 ? 10 : i7) * 10;
                        ints[i4] = i3;
                        if (str.equals("restoreToBackgroundColor")) {
                            graphics2D.setComposite(AlphaComposite.Clear);
                            graphics2D.fillRect(i5, i6, obj4.getWidth(), obj4.getHeight());
                            graphics2D.setComposite(AlphaComposite.SrcOver);
                        } else if (bufferedImage3 != null) {
                            graphics2D.setComposite(AlphaComposite.Src);
                            graphics2D.drawImage(bufferedImage3, 0, 0, null);
                            graphics2D.setComposite(AlphaComposite.SrcOver);
                        }
                    }
                } catch (Throwable err) {
                    if (!(err instanceof RuntimeException) && !(err instanceof OutOfMemoryError) && !(err instanceof IOException)) {
                        throw Exceptions.rethrow(err);
                    }

                    list.forEach(MenuBackgroundPlayback.Gif.ConsumerHandler2.INSTANCE);
                    IOException ioEx = err instanceof IOException io ? io : new IOException("GIF не прочитан", err);
                    throw Exceptions.rethrow(ioEx);
                } finally {
                    graphics2D.dispose();
                    obj.dispose();
                }

                return new MenuBackgroundPlayback.Gif(list, ints, bufferedImage2);
            } catch (Throwable recoveredFailure) {
                throw Exceptions.rethrow(recoveredFailure);
            }
        }

        @Override
        public void tick(long nowNanos) {
            if (this.primaryTexture != null && !this.frames.isEmpty()) {
                if (this.startedNanos == 0L) {
                    this.startedNanos = nowNanos;
                }

                int obj = (int)((nowNanos - this.startedNanos) / 1000000L % this.frameEndMillis[this.frameEndMillis.length - 1]);
                int frameIndex = 0;

                while (frameIndex < this.frameEndMillis.length - 1 && obj >= this.frameEndMillis[frameIndex]) {
                    frameIndex++;
                }

                if (frameIndex != this.frameIndex) {
                    this.frameIndex = frameIndex;
                    this.primaryTexture.getPixels().copyFrom((NativeImage)this.frames.get(frameIndex));
                    this.primaryTexture.upload();
                }
            }
        }

        @Override
        public void close() {
            this.frames.forEach(MenuBackgroundPlayback.Gif.ConsumerHandler3.INSTANCE);
            this.frames.clear();
        }

        private static BufferedImage copy(BufferedImage image) {
            BufferedImage bufferedImage = new BufferedImage(image.getWidth(), image.getHeight(), 2);
            Graphics2D graphics2D = bufferedImage.createGraphics();
            graphics2D.drawImage(image, 0, 0, null);
            graphics2D.dispose();
            return bufferedImage;
        }

        public static final class ConsumerHandler2 implements Consumer {
            public static final MenuBackgroundPlayback.Gif.ConsumerHandler2 INSTANCE = new MenuBackgroundPlayback.Gif.ConsumerHandler2();

            @Override
            public void accept(Object obj) {
                ((NativeImage)obj).close();
            }
        }

        public static final class ConsumerHandler3 implements Consumer {
            public static final MenuBackgroundPlayback.Gif.ConsumerHandler3 INSTANCE = new MenuBackgroundPlayback.Gif.ConsumerHandler3();

            @Override
            public void accept(Object obj) {
                ((NativeImage)obj).close();
            }
        }
    }

    public static final class Video extends MenuBackgroundPlayback {
        private final Path path;
        public final int width;
        public final int height;
        public final NativeImage poster;
        private final List framePool = new ArrayList();
        private final ArrayBlockingQueue freeFrames = new ArrayBlockingQueue(4);
        private final ArrayBlockingQueue readyFrames = new ArrayBlockingQueue(4);
        private volatile long lastTickNanos;
        private volatile boolean closed;
        private Thread videoThread;
        private Thread audioThread;
        private long playbackOriginNanos;
        private long currentFrameNanos;
        private long nextFrameNanos = -1L;
        private boolean frontIsPrimary = true;
        private float frameBlend;
        private final ConcurrentLinkedQueue loopBoundariesNanos = new ConcurrentLinkedQueue();
        private final AtomicInteger playedLoops = new AtomicInteger();
        private final int targetWidth;
        private boolean audioEnabled = true;
        private boolean preferHardware = true;
        public void setAudioEnabled(boolean value) { audioEnabled = value; }
        private boolean expandLimitedRange;
        public void setExpandLimitedRange(boolean value) {
            if (value && !expandLimitedRange) expandRgbRange(this.poster);
            expandLimitedRange = value;
        }
        private static int expandChannel(int value) { return Math.clamp(((value - 16) * 255 + 109) / 219, 0, 255); }
        private static void expandRgbRange(NativeImage image) {
            IntBuffer pixels = MemoryUtil.memIntBuffer(image.getPointer(), image.getWidth() * image.getHeight());
            for (int index = 0; index < pixels.capacity(); index++) {
                int pixel = pixels.get(index);
                pixels.put(index, 0xFF000000 | expandChannel(pixel & 255) | (expandChannel((pixel >>> 8) & 255) << 8) | (expandChannel((pixel >>> 16) & 255) << 16));
            }
        }


        private Video(Path path2, int i, int i2, NativeImage nativeImage, int i3) {
            this.path = path2;
            this.width = i;
            this.height = i2;
            this.poster = nativeImage;
            this.targetWidth = i3;
        }

        public static MenuBackgroundPlayback.Video probe(Path path) throws IOException {
            return probe(path, targetWidth());
        }

        public static MenuBackgroundPlayback.Video probe(Path path, int decodeWidth) throws IOException {
            return probe(path, decodeWidth, true);
        }

        public static MenuBackgroundPlayback.Video probe(Path path, int decodeWidth, boolean preferHardware) throws IOException {
            int obj = Math.max(16, decodeWidth);
            try (WindowsMediaFoundation.Reader reader = new WindowsMediaFoundation.Reader(path, obj, preferHardware)) {
                NativeImage nativeImage = new NativeImage(reader.frameWidth(), reader.frameHeight(), false);

                try {
                    if (reader.read(nativeImage.getPointer()) < 0L) {
                        throw Exceptions.rethrow(new IOException("в видео нет кадров"));
                    }
                } catch (Throwable failure) {
                    if (!(failure instanceof RuntimeException) && !(failure instanceof IOException)) {
                        throw Exceptions.rethrow(failure);
                    }

                    Exception obj2 = (Exception)failure;
                    nativeImage.close();
                    throw Exceptions.rethrow(obj2);
                }

                MenuBackgroundPlayback.Video result = new MenuBackgroundPlayback.Video(path, reader.frameWidth(), reader.frameHeight(), nativeImage, obj);
                result.preferHardware = preferHardware;
                return result;
            }

        }

        public BufferedImage posterImage() {
            int[] obj = new int[this.width * this.height];
            IntBuffer intBuffer = MemoryUtil.memIntBuffer(this.poster.getPointer(), this.width * this.height);

            for (int i = 0; i < obj.length; i++) {
                int obj2 = intBuffer.get(i);
                obj[i] = 0xFF000000 | (obj2 & 0xFF) << 16 | obj2 & 0xFF00 | obj2 >> 16 & 0xFF;
            }

            return toImage(obj, this.width, this.height);
        }

        @Override
        public void tick(long nowNanos) {
            if (this.primaryTexture != null && !this.closed) {
                if (this.videoThread == null) {
                    this.start();
                }

                long obj = nowNanos - this.lastTickNanos;
                this.lastTickNanos = nowNanos;
                if (this.playbackOriginNanos == 0L || obj > 250000000L) {
                    this.playbackOriginNanos = nowNanos - this.currentFrameNanos;
                }

                long obj2 = nowNanos - this.playbackOriginNanos;
                if (this.secondaryTexture == null) {
                    this.uploadDueFrame(obj2);
                } else {
                    if (this.nextFrameNanos < 0L) {
                        this.uploadNextFrame();
                    }

                    for (; this.nextFrameNanos >= 0L && obj2 >= this.nextFrameNanos; this.uploadNextFrame()) {
                        this.currentFrameNanos = this.nextFrameNanos;
                        this.frontIsPrimary = !this.frontIsPrimary;
                        this.nextFrameNanos = -1L;
                        Long l = (Long)this.loopBoundariesNanos.peek();
                        if (l != null && this.currentFrameNanos >= l) {
                            this.loopBoundariesNanos.poll();
                            this.playedLoops.incrementAndGet();
                        }
                    }

                    this.frameBlend = this.nextFrameNanos > this.currentFrameNanos
                        ? Math.max(0.0F, Math.min(1.0F, (float)(obj2 - this.currentFrameNanos) / (float)(this.nextFrameNanos - this.currentFrameNanos)))
                        : 0.0F;
                }
            }
        }

        private void uploadNextFrame() {
            MenuBackgroundPlayback.Video.Frame obj = (MenuBackgroundPlayback.Video.Frame)this.readyFrames.poll();
            if (obj != null) {
                DynamicTexture obj2 = this.frontIsPrimary ? this.secondaryTexture : this.primaryTexture;
                RenderSystem.getDevice().createCommandEncoder().writeToTexture(obj2.getTexture(), obj.image());
                this.nextFrameNanos = obj.time();
                this.freeFrames.offer(obj.image());
            }
        }

        private void uploadDueFrame(long playbackNanos) {
            MenuBackgroundPlayback.Video.Frame obj = null;

            while (this.readyFrames.peek() != null && ((MenuBackgroundPlayback.Video.Frame)this.readyFrames.peek()).time() <= playbackNanos) {
                MenuBackgroundPlayback.Video.Frame obj2 = (MenuBackgroundPlayback.Video.Frame)this.readyFrames.poll();
                if (obj != null) {
                    this.freeFrames.offer(obj.image());
                }

                obj = obj2;
            }

            if (obj != null) {
                RenderSystem.getDevice().createCommandEncoder().writeToTexture(this.primaryTexture.getTexture(), obj.image());
                this.currentFrameNanos = obj.time();
                this.freeFrames.offer(obj.image());
                Long l = (Long)this.loopBoundariesNanos.peek();
                if (l != null && this.currentFrameNanos >= l) {
                    this.loopBoundariesNanos.poll();
                    this.playedLoops.incrementAndGet();
                }
            }
        }

        @Override
        public Identifier base() {
            return this.secondaryTexture != null && !this.frontIsPrimary ? this.secondaryTextureId : null;
        }

        @Override
        public Identifier blend() {
            return this.secondaryTexture != null && this.nextFrameNanos >= 0L ? (this.frontIsPrimary ? this.secondaryTextureId : this.primaryTextureId) : null;
        }

        @Override
        public float blendAmount() {
            return this.blend() == null ? 0.0F : this.frameBlend;
        }

        private void start() {
            for (int i = 0; i < 4; i++) {
                NativeImage nativeImage = new NativeImage(this.width, this.height, false);
                this.framePool.add(nativeImage);
                this.freeFrames.offer(nativeImage);
            }

            this.lastTickNanos = System.nanoTime();
            this.videoThread = new Thread(makeRunnable20(this), "Veylance menu video");
            this.videoThread.setDaemon(true);
            this.videoThread.start();
            if (this.audioEnabled) {
                this.audioThread = new Thread(makeRunnable21(this), "Veylance menu video sound");
                this.audioThread.setDaemon(true);
                this.audioThread.start();
            }
        }

        private void runAudio() {
            WindowsMediaFoundation.AudioReader obj = null;
            SourceDataLine sourceDataLine = null;

            try {
                obj = new WindowsMediaFoundation.AudioReader(this.path);
                int i = Math.min(2, obj.channels);
                AudioFormat audioFormat = new AudioFormat(obj.sampleRate, 16, i, true, false);
                sourceDataLine = AudioSystem.getSourceDataLine(audioFormat);
                sourceDataLine.open(audioFormat, obj.sampleRate * i * 2 / 5);
                sourceDataLine.start();
                if (Boolean.getBoolean("veylance.verifyIntro")) LOGGER.info("Video audio opened: {} Hz, {} channels, master={}, device={}", obj.sampleRate, i, Minecraft.getInstance().options.getSoundSourceVolume(SoundSource.MASTER), sourceDataLine.getLineInfo());
                int i2 = this.playedLoops.get();
                boolean flag = false;

                while (!this.closed) {
                    if (System.nanoTime() - this.lastTickNanos <= 300000000L && Minecraft.getInstance().gui.overlay() == null) {
                        if (!sourceDataLine.isRunning()) {
                            sourceDataLine.start();
                        }

                        int obj2 = this.playedLoops.get();
                        if (obj2 != i2) {
                            i2 = obj2;
                            flag = false;
                            obj.close();
                            obj = new WindowsMediaFoundation.AudioReader(this.path);
                            sourceDataLine.flush();
                        }

                        if (flag) {
                            Thread.sleep(10L);
                        } else {
                            byte[] obj3 = obj.read();
                            if (obj3 == null) {
                                flag = true;
                            } else {
                                float soundSourceVolume = Minecraft.getInstance().options.getSoundSourceVolume(SoundSource.MASTER);
                                obj3 = mix(obj3, obj.channels, i, soundSourceVolume);
                                sourceDataLine.write(obj3, 0, obj3.length);
                                AudioPlaybackActivity.playing();
                            }
                        }
                    } else {
                        if (sourceDataLine.isRunning()) {
                            sourceDataLine.stop();
                        }

                        Thread.sleep(30L);
                    }
                }
            } catch (Throwable failure) {
                if (failure instanceof InterruptedException interruptedException) {
                    Thread.currentThread().interrupt();
                } else {
                    if (!(failure instanceof LineUnavailableException) && !(failure instanceof RuntimeException) && !(failure instanceof IOException)) {
                        throw Exceptions.rethrow(failure);
                    }

                    Exception obj4 = (Exception)failure;
                    MenuBackgroundPlayback.readValue953().debug("Menu video {} plays without sound: {}", this.path.getFileName(), obj4.getMessage());
                }
            } finally {
                if (sourceDataLine != null) {
                    if (Boolean.getBoolean("veylance.verifyIntro")) LOGGER.info("Video audio output: {} frames played", sourceDataLine.getLongFramePosition());
                    sourceDataLine.close();
                }

                if (obj != null) {
                    obj.close();
                }
            }

        }

        private static byte[] mix(byte[] pcm, int sourceChannels, int outputChannels, float volume) {
            if (sourceChannels == outputChannels && volume >= 0.999F) {
                return pcm;
            }

            int obj = pcm.length / (sourceChannels * 2);
            byte[] bytes = new byte[obj * outputChannels * 2];

            for (int i = 0; i < obj; i++) {
                for (int i2 = 0; i2 < outputChannels; i2++) {
                    int obj2 = (i * sourceChannels + i2) * 2;
                    int i3 = (i * outputChannels + i2) * 2;
                    int i4 = Math.round((short)(pcm[obj2] & 0xFF | pcm[obj2 + 1] << 8) * volume);
                    bytes[i3] = (byte)i4;
                    bytes[i3 + 1] = (byte)(i4 >> 8);
                }
            }

            return bytes;
        }

        private void runVideo() {
            long obj = 0L;
            long l = 0L;
            long l2 = 33000000L;

            while (!this.closed) {
                try (WindowsMediaFoundation.Reader reader = new WindowsMediaFoundation.Reader(this.path, this.targetWidth, this.preferHardware)) {
                    if (reader.frameWidth() != this.width || reader.frameHeight() != this.height) {
                        throw Exceptions.rethrow(new IOException("размер видео изменился"));
                    }

                    long obj2 = -1L;
                    long l3 = -1L;

                    while (!this.closed) {
                        if (System.nanoTime() - this.lastTickNanos > 1000000000L) {
                            Thread.sleep(50L);
                        } else {
                            NativeImage obj3 = (NativeImage)this.freeFrames.poll(100L, TimeUnit.MILLISECONDS);
                            if (obj3 != null) {
                                long obj4 = reader.read(obj3.getPointer());
                                if (obj4 < 0L) {
                                    this.freeFrames.offer(obj3);
                                    break;
                                }

                                if (this.expandLimitedRange) expandRgbRange(obj3);
                                if (l3 < 0L) {
                                    l3 = obj4;
                                }

                                if (obj2 >= 0L && obj4 > obj2) {
                                    l2 = obj4 - obj2;
                                }

                                obj2 = obj4;
                                l = obj + obj4 - l3;

                                while (
                                    !this.closed
                                        && !this.readyFrames.offer(new MenuBackgroundPlayback.Video.Frame(obj3, l), 100L, TimeUnit.MILLISECONDS)
                                ) {
                                }
                            }
                        }
                    }

                    obj = l + l2;
                    this.loopBoundariesNanos.add(obj);
                } catch (Throwable failure) {
                    if (failure instanceof InterruptedException interruptedException) {
                        return;
                    }

                    if (!(failure instanceof RuntimeException) && !(failure instanceof IOException)) {
                        throw Exceptions.rethrow(failure);
                    }

                    Exception obj5 = (Exception)failure;
                    MenuBackgroundPlayback.readValue953().warn("Menu video {} stopped", this.path.getFileName(), obj5);
                    return;
                }
            }

        }

        @Override
        public void close() {
            this.closed = true;
            if (this.audioThread != null) {
                this.audioThread.interrupt();
            }

            if (this.videoThread != null) {
                this.videoThread.interrupt();

                try {
                    this.videoThread.join(1000L);
                } catch (Throwable failure) {
                    if (!(failure instanceof InterruptedException interruptedException)) {
                        throw Exceptions.rethrow(failure);
                    }

                    Thread.currentThread().interrupt();
                }

                if (this.videoThread.isAlive()) {
                    return;
                }
            }

            this.framePool.forEach(MenuBackgroundPlayback.Video.ConsumerHandler.INSTANCE);
            this.framePool.clear();

        }

        public static Runnable makeRunnable20(MenuBackgroundPlayback.Video video) {
            return new MenuBackgroundPlayback.Video.RunnableHandler(video);
        }

        public static Runnable makeRunnable21(MenuBackgroundPlayback.Video video) {
            return new MenuBackgroundPlayback.Video.RunnableHandler2(video);
        }

        public static void writeValue189(MenuBackgroundPlayback.Video video) {
            video.runVideo();
        }

        public static void writeValue190(MenuBackgroundPlayback.Video video) {
            video.runAudio();
        }

        public record Frame(NativeImage image, long time) {
            @Override
            public final String toString() {
                return RecordSupport.toString(this, MenuBackgroundPlayback.Video.Frame.class, "image;time", "1:image\n1:time");
            }

            @Override
            public final int hashCode() {
                return RecordSupport.hashCode(this, MenuBackgroundPlayback.Video.Frame.class, "image;time", "1:image\n1:time");
            }

            @Override
            public final boolean equals(Object obj) {
                return RecordSupport.equals(this, obj, MenuBackgroundPlayback.Video.Frame.class, "image;time", "1:image\n1:time");
            }
        }

        public static final class RunnableHandler implements Runnable {
            private final MenuBackgroundPlayback.Video capture0;

            public RunnableHandler(MenuBackgroundPlayback.Video video) {
                this.capture0 = video;
            }

            @Override
            public void run() {
                MenuBackgroundPlayback.Video.writeValue189(this.capture0);
            }
        }

        public static final class RunnableHandler2 implements Runnable {
            private final MenuBackgroundPlayback.Video capture0;

            public RunnableHandler2(MenuBackgroundPlayback.Video video) {
                this.capture0 = video;
            }

            @Override
            public void run() {
                MenuBackgroundPlayback.Video.writeValue190(this.capture0);
            }
        }

        public static final class ConsumerHandler implements Consumer {
            public static final MenuBackgroundPlayback.Video.ConsumerHandler INSTANCE = new MenuBackgroundPlayback.Video.ConsumerHandler();

            @Override
            public void accept(Object obj) {
                ((NativeImage)obj).close();
            }
        }
    }
}
