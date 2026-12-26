package ru.veylance.client.util;
import ru.veylance.client.cosmetic.CosmeticCatalog;
import ru.veylance.client.cosmetic.CosmeticManager;
import ru.veylance.client.cosmetic.CosmeticModel;
import ru.veylance.client.cosmetic.CosmeticPoseInputs;
import ru.veylance.client.cosmetic.RemoteCosmeticResolver;

import com.mojang.blaze3d.vertex.PoseStack;
import java.lang.ref.WeakReference;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class HandCosmeticReplacement {
    private static final int HAND_CACHE_SIZE = 4;
    private static final HandCosmeticReplacement.Hand[] hands;
    private static int nextHandIndex;
    private static final long CLOCK_ORIGIN_NANOS;
    private static final float[] poseScratch;
    private static final CosmeticPoseInputs poseInputs;
    private static CosmeticModel currentModel;
    private static boolean rendered;

    private HandCosmeticReplacement() {
    }

    public static void track(Object obj, ItemStack stack) {
        track(obj, stack, Minecraft.getInstance().player);
    }

    public static void track(Object obj, ItemStack stack, Player player) {
        HandCosmeticReplacement.Hand hand = new HandCosmeticReplacement.Hand(obj, stack, new WeakReference<>(player));

        for (int i = 0; i < 4; i++) {
            if (hands[i] != null && hands[i].state() == obj) {
                hands[i] = hand;
                return;
            }
        }

        hands[nextHandIndex] = hand;
        nextHandIndex = (nextHandIndex + 1) % 4;
    }

    public static void begin(Object renderState) {
        currentModel = null;
        rendered = false;

        for (HandCosmeticReplacement.Hand hand : hands) {
            if (hand != null && hand.state() == renderState) {
                CosmeticManager.Slot obj = slotFor(hand.stack());
                CosmeticManager.Item item = obj == null ? null : RemoteCosmeticResolver.wornCosmetic(hand.wearer().get(), obj);
                if (item != null) {
                    currentModel = CosmeticCatalog.model(item.id());
                }

                return;
            }
        }
    }

    public static void end() {
        currentModel = null;
        rendered = false;
    }

    public static boolean replaceLayer(PoseStack poseStack, SubmitNodeCollector collector, int packedLight) {
        if (currentModel == null) {
            return false;
        }

        if (rendered) {
            return true;
        }

        rendered = true;
        poseInputs.timeSeconds = (float)(System.nanoTime() - CLOCK_ORIGIN_NANOS) / 1.0E9F;
        poseStack.pushPose();
        poseStack.translate(0.5F, 0.5F, 0.5F);
        currentModel.submit(poseStack, collector, packedLight, 0, poseInputs, poseScratch, ((CosmeticModel.Space)((_p0, _p1) -> HandCosmeticReplacement.readValue916(_p0, _p1))), false);
        poseStack.popPose();
        return true;
    }

    private static CosmeticManager.Slot slotFor(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return null;
        } else if (stack.is(Items.TOTEM_OF_UNDYING)) {
            return CosmeticManager.Slot.TOTEM;
        } else if (stack.is(Items.ENCHANTED_GOLDEN_APPLE)) {
            return CosmeticManager.Slot.ENCHANTED_GAPPLE;
        } else if (stack.is(Items.GOLDEN_APPLE)) {
            return CosmeticManager.Slot.GAPPLE;
        } else if (stack.is(Items.RESPAWN_ANCHOR)) {
            return CosmeticManager.Slot.ANCHOR;
        } else {
            return stack.is(Items.END_CRYSTAL) ? CosmeticManager.Slot.CRYSTAL : null;
        }
    }

    private static boolean lmb_replaceLayer_0(PoseStack poseStack, CosmeticModel.Anchor anchor) {
        return true;
    }

    public static boolean readValue916(PoseStack poseStack, CosmeticModel.Anchor anchor) {
        return lmb_replaceLayer_0(poseStack, anchor);
    }

    static {
        HandCosmeticReplacement.Hand[] hands2 = new HandCosmeticReplacement.Hand[4];
        hands = hands2;
        long clockOriginNanos = System.nanoTime();
        CLOCK_ORIGIN_NANOS = clockOriginNanos;
        float[] poseScratch2 = new float[24];
        poseScratch = poseScratch2;
        CosmeticPoseInputs poseInputs2 = new CosmeticPoseInputs();
        poseInputs = poseInputs2;
    }

    public record Hand(Object state, ItemStack stack, WeakReference<Player> wearer) {
        @Override
        public final String toString() {
            return RecordSupport.toString(this, HandCosmeticReplacement.Hand.class, "state;stack;wearer", "1:state\n1:stack\n1:wearer");
        }

        @Override
        public final int hashCode() {
            return RecordSupport.hashCode(this, HandCosmeticReplacement.Hand.class, "state;stack;wearer", "1:state\n1:stack\n1:wearer");
        }

        @Override
        public final boolean equals(Object obj) {
            return RecordSupport.equals(this, obj, HandCosmeticReplacement.Hand.class, "state;stack;wearer", "1:state\n1:stack\n1:wearer");
        }
    }

}
