package ru.veylance.client.util;

import com.mojang.logging.LogUtils;
import java.io.BufferedInputStream;
import java.io.InputStream;
import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.function.IntFunction;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.FloatControl;
import javax.sound.sampled.FloatControl.Type;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.sounds.SoundSource;
import org.slf4j.Logger;

public final class StartupSounds {
    private static final Object LOGGER;
    private static final float ARRIVAL_SENTINEL = -1.0F;
    private static final long PRELOAD_WAIT_NANOS = 1200000000L;
    private static final float BASE_VOLUME = 0.75F;
    private static final StartupSounds.Cue[] cues;
    private static final Clip[] clips;
    private static final boolean[] played;
    private static volatile boolean preloaded;
    private static volatile boolean released;
    private static boolean preloadStarted;
    private static boolean arrivalHandled;
    private static long arrivalWaitStartedAtNanos;

    private StartupSounds() {
    }

    public static void preload() {
        preloadImpl();
    }

    public static void onProgress(float previousTime, float currentTime) {
        float animationTime = currentTime;
        preloadImpl();
        if (preloaded && !released) {
            int cueIndex = 0;

            while (true) {
                int length = Array.getLength(cues);
                if (cueIndex >= length) {
                    return;
                }

                Object cue = cues[cueIndex];
                if (!played[cueIndex]) {
                    float cueTime = StartupSounds.Cue.readAt((StartupSounds.Cue)cue);
                    float arrivalSentinel = -1.0F;
                    int sentinelComparison = cueTime != arrivalSentinel
                        ? (!Float.isNaN(cueTime) && !Float.isNaN(arrivalSentinel) ? Float.compare(cueTime, arrivalSentinel) : -1)
                        : 0;
                    if (sentinelComparison != 0) {
                        float scheduledTime = StartupSounds.Cue.readAt((StartupSounds.Cue)cue);
                        int timeComparison = scheduledTime != animationTime
                            ? (!Float.isNaN(scheduledTime) && !Float.isNaN(animationTime) ? Float.compare(scheduledTime, animationTime) : -1)
                            : 0;
                        if (timeComparison <= 0) {
                            boolean[] playedFlags = played;
                            playedFlags[cueIndex] = true;
                            float scheduledAt = StartupSounds.Cue.readAt((StartupSounds.Cue)cue);
                            float offsetSeconds = (animationTime - scheduledAt) / 0.6F;
                            float maximumLateness = StartupSounds.Cue.readLate((StartupSounds.Cue)cue);
                            int latenessComparison = offsetSeconds != maximumLateness
                                ? (!Float.isNaN(offsetSeconds) && !Float.isNaN(maximumLateness) ? Float.compare(offsetSeconds, maximumLateness) : 1)
                                : 0;
                            if (latenessComparison <= 0) {
                                playCue(cueIndex, offsetSeconds);
                            }
                        }
                    }
                }

                cueIndex++;
            }
        }

        }

    public static void onArrival() {
        if (!arrivalHandled) {
            preloadImpl();
            long nowNanos = System.nanoTime();
            if (Long.compare(arrivalWaitStartedAtNanos, 0L) == 0) {
                arrivalWaitStartedAtNanos = nowNanos;
            }

            if (!preloaded) {
                long waitStartedAt = arrivalWaitStartedAtNanos;
                if (Long.compare(nowNanos - waitStartedAt, 1200000000L) > 0) {
                    arrivalHandled = true;
                    releaseLater();
                }
            } else {
                arrivalHandled = true;
                int arrivalIndex = Array.getLength(cues) - 1;
                if (!released && !played[arrivalIndex]) {
                    boolean[] playedFlags = played;
                    playedFlags[arrivalIndex] = true;
                    playCue(arrivalIndex, 0.0F);
                }

                releaseLater();
            }
        }

        }

    private static void releaseWorker() {
        try {
            Thread.sleep(9000L);
        } catch (Throwable failure) {
            if (!(failure instanceof InterruptedException length)) {
                throw Exceptions.rethrow(failure);
            }
        }

        released = true;
        Clip[] clipArray = clips;
        int length = Array.getLength(clipArray);

        for (int clipIndex = 0; clipIndex < length; clipIndex++) {
            Object clip = clipArray[clipIndex];
            if (clip != null) {
                try {
                    ((Clip)clip).close();
                } catch (RuntimeException runtimeException) {
                }
            }
        }

        }

    private static void preloadWorker() {
        int cueIndex = 0;

        while (true) {
            int length = Array.getLength(cues);
            if (cueIndex >= length) {
                preloaded = true;
                return;
            }

            try {
                Class<StartupSounds> resourceOwner = StartupSounds.class;
                String fileName = StartupSounds.Cue.readFile(cues[cueIndex]);
                String resourcePath = ("/assets/veylance/sounds/ui/" + fileName + ".wav");

                try (InputStream resourceAsStream = resourceOwner.getResourceAsStream(resourcePath)) {
                    if (resourceAsStream == null) {
                        String missingFile = StartupSounds.Cue.readFile(cues[cueIndex]);
                        String missingMessage = ("missing " + missingFile);
                        throw Exceptions.rethrow(new IllegalStateException(missingMessage));
                    }

                    Clip clip = AudioSystem.getClip();
                    AudioInputStream audioInputStream = AudioSystem.getAudioInputStream(new BufferedInputStream(resourceAsStream));
                    clip.open(audioInputStream);
                    Clip[] clipArray = clips;
                    clipArray[cueIndex] = clip;
                }
            } catch (Throwable unavailableFailure) {
                if (!(unavailableFailure instanceof LinkageError) && !(unavailableFailure instanceof Exception)) {
                    throw Exceptions.rethrow(unavailableFailure);
                }

                Object logger = LOGGER;
                String unavailableFile = StartupSounds.Cue.readFile(cues[cueIndex]);
                String reason = unavailableFailure.toString();
                ((Logger)logger).debug("Veylance launch sound {} unavailable: {}", unavailableFile, reason);
            }

            cueIndex++;
        }


        }

    private static StartupSounds.Cue[] newCueArray(int length) {
        return (StartupSounds.Cue[])(new StartupSounds.Cue[length]);
        }

    private static IntFunction cueArrayFactory() {
        return ((IntFunction)((_p0) -> StartupSounds.readValue463(_p0)));
    }

    private static Runnable preloadTask() {
        return ((Runnable)(() -> { StartupSounds.writeValue323(); }));
    }

    private static Runnable releaseTask() {
        return ((Runnable)(() -> { StartupSounds.writeValue324(); }));
    }

    public static void preloadImpl() {
        if (!preloadStarted) {
            preloadStarted = true;
            Runnable preloadRunnable = preloadTask();
            Thread thread = new Thread(preloadRunnable, "Veylance launch sound");
            thread.setDaemon(true);
            thread.start();
        }
    }

    public static void releaseLater() {
        Runnable releaseRunnable = releaseTask();
        Thread thread = new Thread(releaseRunnable, "Veylance launch sound release");
        thread.setDaemon(true);
        thread.start();
    }

    public static IntFunction readValue140() {
        return cueArrayFactory();
    }

    public static void playCue(int index, float offsetSeconds) {
        float seekSeconds = offsetSeconds;
        Object clip = clips[index];
        if (clip != null) {
            float volume = 0.75F;
            Minecraft minecraft = Minecraft.getInstance();
            if (minecraft != null && minecraft.options != null) {
                Options options = minecraft.options;
                SoundSource ui = SoundSource.UI;
                float finalSoundSourceVolume = options.getFinalSoundSourceVolume(ui);
                volume *= finalSoundSourceVolume;
            }

            int volumeComparison = volume != 0.001F ? (!Float.isNaN(volume) && !Float.isNaN(0.001F) ? Float.compare(volume, 0.001F) : 1) : 0;
            if (volumeComparison > 0) {
                try {
                    Type masterGain = Type.MASTER_GAIN;
                    if (((Clip)clip).isControlSupported(masterGain)) {
                        Type masterGain2 = Type.MASTER_GAIN;
                        FloatControl control = (FloatControl)((Clip)clip).getControl(masterGain2);
                        float minimum = control.getMinimum();
                        float maximum = control.getMaximum();
                        double logVolume = Math.log10(volume);
                        float gainDb = (float)(20.0 * logVolume);
                        float cappedGain = Math.min(maximum, gainDb);
                        float clampedGain = Math.max(minimum, cappedGain);
                        control.setValue(clampedGain);
                    }

                    int lastFrame = ((Clip)clip).getFrameLength() - 1;
                    float frameRate = ((Clip)clip).getFormat().getFrameRate();
                    int targetFrame = Math.round(seekSeconds * frameRate);
                    int seekFrame = Math.min(lastFrame, targetFrame);
                    ((Clip)clip).setFramePosition(seekFrame);
                    ((Clip)clip).start();
                } catch (RuntimeException failure) {
                    Object logger = LOGGER;
                    String fileName = StartupSounds.Cue.readFile(cues[index]);
                    String reason = failure.toString();
                    ((Logger)logger).debug("Veylance launch sound {} failed: {}", fileName, reason);
                }
            }
        }
    }

    public static StartupSounds.Cue[] readValue463(int i) {
        return newCueArray(i);
    }

    public static void writeValue323() {
        preloadWorker();
    }

    public static void writeValue324() {
        releaseWorker();
    }

    static {
        Logger logger = LogUtils.getLogger();
        LOGGER = logger;
        Object obj = StartupSounds.Cue.createCues();
        cues = (StartupSounds.Cue[])obj;
        int length = Array.getLength(cues);
        Clip[] clipArr = new Clip[length];
        clips = clipArr;
        int length2 = Array.getLength(cues);
        boolean[] flags = new boolean[length2];
        played = flags;

    }

    public record Cue(float at, String file, float late) {
        @Override
        public final String toString() {
            Object instance = this;
            return (String)(recordString((StartupSounds.Cue)instance));
                }

        @Override
        public final int hashCode() {
            Object instance = this;
            return recordHash((StartupSounds.Cue)instance);
                }

        @Override
        public final boolean equals(Object other) {
            return equalsImpl(this, other);
        }

        public float at() {
            Object instance = this;
            return ((StartupSounds.Cue)instance).at;
                }

        public String file() {
            return (String)fileImpl(this);
        }

        public float late() {
            Object instance = this;
            return ((StartupSounds.Cue)instance).late;
                }

        private static String recordString(StartupSounds.Cue record) {
            return RecordSupport.toString(record, StartupSounds.Cue.class, "at;file;late", "1:at\n1:file\n1:late");
        }

        private static int recordHash(StartupSounds.Cue record) {
            return RecordSupport.hashCode(record, StartupSounds.Cue.class, "at;file;late", "1:at\n1:file\n1:late");
        }

        private static boolean recordEquals(StartupSounds.Cue record, Object other) {
            return RecordSupport.equals(record, other, StartupSounds.Cue.class, "at;file;late", "1:at\n1:file\n1:late");
        }

        public static boolean equalsImpl(Object instance, Object other) {
            return recordEquals((StartupSounds.Cue)instance, other);
        }

        public static Object fileImpl(Object instance) {
            return ((StartupSounds.Cue)instance).file;
        }

        public static String readFile(StartupSounds.Cue cue) {
            return cue.file;
        }

        public static float readAt(StartupSounds.Cue cue) {
            return cue.at;
        }

        public static float readLate(StartupSounds.Cue cue) {
            return cue.late;
        }

        public static Object createCues() {
            ArrayList result = new ArrayList();
            StartupSounds.Cue cue = new StartupSounds.Cue(0.1F, "launch_gather", 1.0F);
            result.add(cue);

            for (int glissIndex = 0; glissIndex < 4; glissIndex++) {
                float glissTime = StartupSplash.sectorTime(glissIndex * 7);
                String glissFile = ("launch_gliss" + glissIndex);
                StartupSounds.Cue cue6 = new StartupSounds.Cue(glissTime, glissFile, 0.25F);
                result.add(cue6);
            }

            float bloomTime = StartupSplash.sectorTime(27);
            StartupSounds.Cue cue2 = new StartupSounds.Cue(bloomTime, "launch_bloom", 0.6F);
            result.add(cue2);

            for (int letterIndex = 0; letterIndex < 7; letterIndex++) {
                float letterOffset = letterIndex * 0.11F;
                float letterTime = 2.45F + letterOffset;
                String letterFile = ("launch_key" + letterIndex);
                StartupSounds.Cue cue5 = new StartupSounds.Cue(letterTime, letterFile, 0.12F);
                result.add(cue5);
            }

            StartupSounds.Cue cue3 = new StartupSounds.Cue(3.2F, "launch_line", 0.3F);
            result.add(cue3);
            float arrivalTime = -1.0F;
            StartupSounds.Cue cue4 = new StartupSounds.Cue(arrivalTime, "launch_arrive", 0.0F);
            result.add(cue4);
            IntFunction arrayFactory = StartupSounds.readValue140();
            Object[] entries = result.toArray(arrayFactory);
            return (StartupSounds.Cue[])entries;
        }
    }

}
