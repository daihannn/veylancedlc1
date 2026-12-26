package ru.veylance.client.util;
import ru.veylance.client.gui.ClickGuiSettings;
import ru.veylance.client.api.SoundCloudPlayer;
import ru.veylance.client.api.SoundCloudWave;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.PauseScreen;

public final class MusicHotkeys {
    private static boolean toggleWasDown;
    private static boolean nextWasDown;
    private static boolean previousWasDown;
    private static boolean pausedByMenu;

    private MusicHotkeys() {
    }

    public static void tick(Minecraft minecraft) {
        tickImpl(minecraft);
    }

    public static void tickImpl(Object minecraft) {
        if (((Minecraft)minecraft).getWindow() != null) {
            SoundCloudPlayer obj = SoundCloudPlayer.INSTANCE;
            boolean flag = ClickGuiSettings.INSTANCE.musicHotkeys();
            boolean flag2;
            if (!flag || ((Minecraft)minecraft).gui.screen() != null && ((Minecraft)minecraft).gui.screen().isInputCaptured()) {
                flag2 = true;
            } else {
                flag2 = false;
            }

            if (!InputConstants.isKeyDown(226) && !InputConstants.isKeyDown(230)) {
                flag = false;
            } else {
                flag = true;
            }

            boolean toggleWasDown2;
            boolean flag3;
            if (flag && !flag2 && InputConstants.isKeyDown(19)) {
                toggleWasDown2 = true;
                flag3 = true;
            } else {
                toggleWasDown2 = false;
                flag3 = false;
            }

            boolean nextWasDown2;
            boolean flag4;
            if (flag && !flag2 && InputConstants.isKeyDown(79)) {
                nextWasDown2 = true;
                flag4 = true;
            } else {
                nextWasDown2 = false;
                flag4 = false;
            }

            boolean previousWasDown2;
            boolean flag5;
            if (flag && !flag2 && InputConstants.isKeyDown(80)) {
                previousWasDown2 = true;
                flag5 = true;
            } else {
                previousWasDown2 = false;
                flag5 = false;
            }

            if (flag3 && !toggleWasDown) {
                if (SoundCloudPlayer.activeImpl(obj)) {
                    SoundCloudPlayer.toggleImpl(obj);
                } else {
                    SoundCloudWave.INSTANCE.start();
                }
            }

            if (flag4 && !nextWasDown && SoundCloudPlayer.activeImpl(obj)) {
                SoundCloudPlayer.nextImpl(obj);
            }

            if (flag5 && !previousWasDown && SoundCloudPlayer.activeImpl(obj)) {
                SoundCloudPlayer.previousImpl(obj);
            }

            toggleWasDown = toggleWasDown2;
            nextWasDown = nextWasDown2;
            previousWasDown = previousWasDown2;
            boolean flag6 = ((Minecraft)minecraft).gui.screen() instanceof PauseScreen;
            Object trackResult = SoundCloudPlayer.trackImpl(obj);
            boolean flag7;
            if (trackResult != null && ((MediaPlaybackService.Track)trackResult).playing()) {
                flag7 = true;
            } else {
                flag7 = false;
            }

            if (flag6 && flag7 && ClickGuiSettings.INSTANCE.musicPause() && !pausedByMenu) {
                SoundCloudPlayer.toggleImpl(obj);
                pausedByMenu = true;
                return;
            }

            if (!flag6 && pausedByMenu) {
                pausedByMenu = false;
                if (SoundCloudPlayer.activeImpl(obj) && !flag7) {
                    SoundCloudPlayer.toggleImpl(obj);
                }
            }
        }
    }
}
