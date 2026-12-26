package ru.veylance.client.gui;

import java.nio.file.Files;
import java.nio.file.Path;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.Identifier;
import org.slf4j.LoggerFactory;

/** Plays the supplied intro once, then dissolves into the menu heading. */
public final class MainMenuIntro {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath("veylance", "dynamic/veylance_intro");
    private static MenuBackgroundPlayback.Video video;
    private static DynamicTexture texture;
    private static long start;
    private static javax.sound.sampled.Clip audio;
    private static boolean finished;
    private static boolean verificationHold;
    public static void toggleVerificationHold() { if (Boolean.getBoolean("veylance.verifyIntro")) verificationHold = !verificationHold; }
    private MainMenuIntro() {}
    public static void replayForVerification() {
        if (!Boolean.getBoolean("veylance.verifyIntro")) return;
        if (video != null) video.close();
        closeAudio();
        if (texture != null) Minecraft.getInstance().getTextureManager().release(TEXTURE);
        video = null; texture = null; start = 0; finished = false;
    }
    private static void startAudio() {
        try (var input = MainMenuIntro.class.getResourceAsStream("/assets/veylance/video/veylance-intro.wav")) {
            if (input == null) throw new java.io.IOException("Missing intro audio");
            try (var stream = javax.sound.sampled.AudioSystem.getAudioInputStream(new java.io.BufferedInputStream(input))) {
                audio = javax.sound.sampled.AudioSystem.getClip();
                audio.open(stream);
                float volume = Minecraft.getInstance().options.getSoundSourceVolume(net.minecraft.sounds.SoundSource.MASTER);
                if (audio.isControlSupported(javax.sound.sampled.FloatControl.Type.MASTER_GAIN)) {
                    var gain = (javax.sound.sampled.FloatControl)audio.getControl(javax.sound.sampled.FloatControl.Type.MASTER_GAIN);
                    gain.setValue(Math.clamp(volume > 0 ? (float)(20 * Math.log10(volume)) : gain.getMinimum(), gain.getMinimum(), gain.getMaximum()));
                }
                if (volume > 0) audio.start();
                LoggerFactory.getLogger("VeylanceIntro").info("Intro PCM audio opened: {}, master={}, running={}", audio.getFormat(), volume, audio.isRunning());
            }
        } catch (Exception failure) { LoggerFactory.getLogger("VeylanceIntro").warn("Intro audio could not start", failure); }
    }
    private static void closeAudio() {
        if (audio != null) {
            LoggerFactory.getLogger("VeylanceIntro").info("Intro PCM output: {} frames played", audio.getLongFramePosition());
            audio.stop(); audio.close(); audio = null;
        }
    }
    public static float menuOpacity() {
        if (finished) return 1F;
        if (start == 0) return 0F;
        return Math.clamp(((System.nanoTime() - start) / 1E9F - 8.4F) / 0.35F, 0F, 1F);
    }
    public static boolean active() { return !finished; }
    public static void draw(GuiGraphicsExtractor g) {
        if (finished) return;
        if (start == 0) {
            try (var source = MainMenuIntro.class.getResourceAsStream("/assets/veylance/video/veylance-intro.mp4")) {
                if (source == null) throw new java.io.IOException("Missing intro resource");
                Path path = Files.createTempFile("veylance-intro-", ".mp4");
                Files.copy(source, path, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
                path.toFile().deleteOnExit();
                video = MenuBackgroundPlayback.Video.probe(path, 1920, true);
                video.setAudioEnabled(false);
                video.setExpandLimitedRange(true);
                if (Boolean.getBoolean("veylance.verifyIntro")) LoggerFactory.getLogger("VeylanceIntro").info("Decoded first pixel: {}", Integer.toHexString(video.posterImage().getRGB(0, 0)));
                texture = new DynamicTexture(() -> "Veylance intro", video.poster);
                Minecraft.getInstance().getTextureManager().register(TEXTURE, texture);
                video.attach(texture);
                startAudio();
                start = System.nanoTime();
                LoggerFactory.getLogger("VeylanceIntro").info("Playing bundled intro: 7.6 second cut, decoded {}x{}", video.width, video.height);
            } catch (Exception failure) {
                LoggerFactory.getLogger("VeylanceIntro").error("Could not start intro", failure);
                finished = true;
                return;
            }
        }
        float elapsed = (System.nanoTime() - start) / 1E9F;
        if (verificationHold) elapsed = Math.min(elapsed, 8.2F);
        // Keep the complete glass logo visible before the white-logo footage.
        long videoTime = start + (long)(Math.min(elapsed, 7.55F) * 1E9);
        video.tick(videoTime);
        var shape = GuiShapeRenderer.INSTANCE;
        float opacity = shape.opacity();
        float fade = Math.clamp((elapsed - 7.6F) / 0.25F, 0F, 1F);
        shape.draw41(1 - fade);
        shape.render190(g, TEXTURE, 0, 0, 1920, 1080, 0, 0, 1, 0, 1, -1, false);
        shape.draw41(opacity);
        if (elapsed >= 7.6F) {
            float morph = Math.clamp((elapsed - 7.75F) / 0.9F, 0F, 1F);
            float reveal = Math.clamp((elapsed - 7.6F) / 0.15F, 0F, 1F);
            float handoff = 1 - Math.clamp((elapsed - 8.55F) / 0.2F, 0F, 1F);
            IntroMorphRenderer.draw(g, morph, reveal * handoff);
        }
        if (elapsed >= 8.75F) {
            video.close();
            closeAudio();
            Minecraft.getInstance().getTextureManager().release(TEXTURE);
            video = null;
            texture = null;
            finished = true;
            LoggerFactory.getLogger("VeylanceIntro").info("Intro completed; main menu visible");
        }
    }
}
