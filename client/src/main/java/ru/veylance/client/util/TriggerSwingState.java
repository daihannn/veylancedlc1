package ru.veylance.client.util;
import ru.veylance.client.module.visuals.SwingAnimationModule;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;

public final class TriggerSwingState {
    private static long lastFrameNanos;
    private static float progress;

    private TriggerSwingState() {
    }

    public static void tick(long timeNanos, LocalPlayer player) {
        float obj = lastFrameNanos == 0L ? 0.016F : Mth.clamp((float)(timeNanos - lastFrameNanos) / 1.0E9F, 0.0F, 0.05F);
        lastFrameNanos = timeNanos;
        progress = progress + (0.0F - progress) * (1.0F - (float)Math.exp(-obj * 5.0F));
    }

    public static void onAttack() {
        if (SwingAnimationModule.isValid35()) {
            progress = 1.0F;
        }
    }

    public static float progress() {
        return progress;
    }

    public static void apply(PoseStack poseStack, HumanoidArm humanoidArm, LocalPlayer player) {
    }
}
