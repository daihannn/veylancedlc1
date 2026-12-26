package ru.veylance.client.util;

import com.mojang.logging.LogUtils;
import java.io.BufferedInputStream;
import java.io.InputStream;
import java.lang.reflect.Array;
import java.util.EnumMap;
import java.util.Map;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.FloatControl;
import javax.sound.sampled.FloatControl.Type;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.sounds.SoundSource;
import org.slf4j.Logger;

public final class UiSounds {
    private static final Object LOGGER;
    private static final Object clipPools;
    private static final Object nextClipIndices;
    private static volatile boolean loaded;
    private static volatile boolean loadRequested;

    private UiSounds() {
    }

    public static void preload() {
        preloadImpl();
    }

    private static synchronized void load() {
        loadImpl();
    }

    public static boolean play(UiSounds.Sound sound) {
        return playImpl(sound);
    }

    public static boolean click() {
        return playImpl(UiSounds.Sound.CLICK);
        }

    private static Runnable loadTask() {
        return ((Runnable)(() -> { UiSounds.writeValue146(); }));
    }

    public static void loadImpl() {
        if (!loaded) {
            UiSounds.Sound[] obj = UiSounds.Sound.values();
            int length = Array.getLength(obj);

            for (int i = 0; i < length; i++) {
                Object obj2 = obj[i];
                int poolSize = ((UiSounds.Sound)obj2).poolSize;
                Clip[] clipArr = new Clip[poolSize];

                try {
                    int obj3 = 0;

                    while (true) {
                        int length2 = Array.getLength(clipArr);
                        if (obj3 >= length2) {
                            synchronized (UiSounds.clipPools) {
                                ((Map)UiSounds.clipPools).put(obj2, clipArr);
                                Object nextClipIndices = UiSounds.nextClipIndices;
                                Integer i2 = 0;
                                ((Map)nextClipIndices).put(obj2, i2);
                                break;
                            }
                        }

                        Class<UiSounds> obj4 = UiSounds.class;
                        String resourceName = ((UiSounds.Sound)obj2).resourceName;
                        String str = ("/assets/veylance/sounds/ui/" + resourceName + ".wav");

                        try (InputStream resourceAsStream = obj4.getResourceAsStream(str)) {
                            if (resourceAsStream == null) {
                                String resourceName2 = ((UiSounds.Sound)obj2).resourceName;
                                String str2 = ("missing " + resourceName2);
                                throw Exceptions.rethrow(new IllegalStateException(str2));
                            }

                            AudioInputStream audioInputStream = AudioSystem.getAudioInputStream(new BufferedInputStream(resourceAsStream));
                            Clip clip = AudioSystem.getClip();
                            clip.open(audioInputStream);
                            clipArr[obj3] = clip;
                        }

                        obj3++;
                    }
                } catch (Throwable err) {
                    if (!(err instanceof LinkageError) && !(err instanceof Exception)) {
                        throw Exceptions.rethrow(err);
                    }

                    Object logger = LOGGER;
                    String resourceName3 = ((UiSounds.Sound)obj2).resourceName;
                    ((Logger)logger).warn("Veylance UI sound {} unavailable", resourceName3, err);
                }
            }

            loaded = true;
        }

    }

    public static boolean playImpl(Object sound) {
        Object obj = sound;
        if (!loaded) {
            preloadImpl();
            return false;
        }

        Object obj4;
        synchronized (UiSounds.clipPools) {
            Object obj2 = ((Map)UiSounds.clipPools).get(obj);
            Clip[] clipArr = (Clip[])obj2;
            if (clipArr == null) {
                return false;
            }

            Object obj3 = ((Map)UiSounds.nextClipIndices).get(obj);
            int i = (Integer)obj3;
            Object nextClipIndices = UiSounds.nextClipIndices;
            int i2 = i + 1;
            int length = Array.getLength(clipArr);
            Integer i3 = i2 % length;
            ((Map)nextClipIndices).put(obj, i3);
            obj4 = clipArr[i];
        }

        float obj5 = 1.0F;
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft != null && minecraft.options != null) {
            Options options = minecraft.options;
            SoundSource ui = SoundSource.UI;
            obj5 = options.getFinalSoundSourceVolume(ui);
        }

        float gain = ((UiSounds.Sound)sound).gain;
        float f = obj5 * gain;
        int i4 = f != 0.001F ? (!Float.isNaN(f) && !Float.isNaN(0.001F) ? Float.compare(f, 0.001F) : 1) : 0;
        if (i4 <= 0) {
            return true;
        }

        try {
            ((Clip)obj4).stop();
            ((Clip)obj4).setFramePosition(0);
            Type masterGain = Type.MASTER_GAIN;
            if (((Clip)obj4).isControlSupported(masterGain)) {
                Type masterGain2 = Type.MASTER_GAIN;
                FloatControl control = (FloatControl)((Clip)obj4).getControl(masterGain2);
                float minimum = control.getMinimum();
                float maximum = control.getMaximum();
                double d = Math.log10(f);
                float f2 = (float)(20.0 * d);
                float f3 = Math.min(maximum, f2);
                float f4 = Math.max(minimum, f3);
                control.setValue(f4);
            }

            ((Clip)obj4).start();
            return true;
        } catch (RuntimeException failure) {
            return false;
        }

    }

    public static void preloadImpl() {
        if (!loaded && !loadRequested) {
            loadRequested = true;
            Runnable task = loadTask();
            Thread thread = new Thread(task, "Veylance UI sounds");
            thread.setDaemon(true);
            thread.start();
        }
    }

    public static void writeValue146() {
        load();
    }

    static {
        Logger logger = LogUtils.getLogger();
        LOGGER = logger;
        Class<UiSounds.Sound> clazz = UiSounds.Sound.class;
        EnumMap enumMap = new EnumMap<>(clazz);
        clipPools = enumMap;
        Class<UiSounds.Sound> clazz2 = UiSounds.Sound.class;
        EnumMap enumMap2 = new EnumMap<>(clazz2);
        nextClipIndices = enumMap2;
    }

    public enum Sound {
        CLICK("click", 1.0F, 3),
        MODULE_ON("module_on", 1.0F, 2),
        MODULE_OFF("module_off", 1.0F, 2),
        GUI_OPEN("gui_open", 1.0F, 1);

        public final String resourceName;
        public final float gain;
        public final int poolSize;

        Sound(String str, float f, int i) {
            this.resourceName = str;
            this.gain = f;
            this.poolSize = i;
        }

        public static Object resolveObject573(Object obj) {
            Enum obj2 = Enum.valueOf(UiSounds.Sound.class, (String)obj);
            return (UiSounds.Sound)obj2;
        }

        public static Object resolveObject656() {
            return (UiSounds.Sound[])values().clone();
        }

        public static Object resolveObject326() {
            UiSounds.Sound[] obj = new UiSounds.Sound[4];
            UiSounds.Sound click = CLICK;
            obj[0] = click;
            UiSounds.Sound moduleOn = MODULE_ON;
            obj[1] = moduleOn;
            UiSounds.Sound moduleOff = MODULE_OFF;
            obj[2] = moduleOff;
            UiSounds.Sound guiOpen = GUI_OPEN;
            obj[3] = guiOpen;
            return obj;
        }
    }
}
