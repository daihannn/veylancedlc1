package ru.veylance.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.FirstPersonHandsAndItemsRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.state.level.FirstPersonHandsAndItemsRenderState;
import net.minecraft.client.renderer.state.level.PlayerRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.TorchBlock;
import net.minecraft.world.level.block.WallTorchBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.cosmetic.KnifeCosmeticRenderer;
import ru.veylance.client.module.ModuleRegistry;
import ru.veylance.client.module.visuals.SwingAnimationModule;
import ru.veylance.client.util.TriggerSwingState;
import ru.veylance.client.module.visuals.ViewModelModule;

@Mixin(FirstPersonHandsAndItemsRenderer.class)
public abstract class FirstPersonHandsAndItemsRendererMixin5 {
    @Shadow
    @Final
    private Minecraft minecraft;
    @Unique
    private float hmi$previousSwing;
    @Unique
    private boolean hmi$leftSwing;

    @Inject(method = "submitArmWithItem", at = @At("HEAD"), cancellable = true)
    private void h187f4(
        PlayerRenderState playerRenderState,
        FirstPersonHandsAndItemsRenderState firstPersonHandsAndItemsRenderState,
        float f,
        float f2,
        InteractionHand interactionHand,
        float f3,
        ItemStack stack,
        float f4,
        PoseStack poseStack,
        SubmitNodeCollector submitNodeCollector,
        int i,
        CallbackInfo ci
    ) {
        AvatarRenderState avatarRenderState = playerRenderState.avatarRenderState;
        if (SwingAnimationModule.isValid39()
            && !firstPersonHandsAndItemsRenderState.isScoping
            && avatarRenderState != null
            && !stack.isEmpty()
            && !stack.has(DataComponents.MAP_ID)
            && !stack.is(Items.CROSSBOW)
            && !KnifeCosmeticRenderer.isLocalKnifeActive()) {
            boolean obj = avatarRenderState.isUsingItem && firstPersonHandsAndItemsRenderState.useItemRemainingTicks > 0 && avatarRenderState.useItemHand == interactionHand;
            ItemUseAnimation useAnimation = stack.getUseAnimation();
            boolean flag = obj && (useAnimation == ItemUseAnimation.EAT || useAnimation == ItemUseAnimation.DRINK);
            if (!obj || flag) {
                boolean obj2 = interactionHand == InteractionHand.MAIN_HAND;
                HumanoidArm humanoidArm = obj2 ? avatarRenderState.mainArm : avatarRenderState.mainArm.getOpposite();
                int i2 = humanoidArm == HumanoidArm.RIGHT ? 1 : -1;
                float f5 = (float)Math.pow(Mth.clamp(f3, 0.0F, 1.0F), Mth.clamp(SwingAnimationModule.compute231(), 0.35F, 2.5F));
                float f6 = f5 < 0.6F ? Mth.sin(Mth.clamp(f5, 0.0F, 0.12506F) * 12.56F) : Mth.sin(Mth.clamp(f5, 0.62532F, 0.75038F) * 12.56F);
                float f7 = easeInOutBack(Mth.sin(f5 * 3.14F));
                if (obj2 && f3 > 0.0F && (this.hmi$previousSwing <= 0.0F || f3 < this.hmi$previousSwing - 0.01F)) {
                    this.hmi$leftSwing = !this.hmi$leftSwing;
                }

                if (obj2) {
                    this.hmi$previousSwing = f3;
                }

                String obj3 = SwingAnimationModule.hmiMode();
                boolean flag2 = stack.is(ItemTags.AXES);
                boolean flag3 = stack.is(ItemTags.SHOVELS);
                boolean flag4 = stack.is(ItemTags.SWORDS) || stack.is(Items.MACE);
                boolean flag5 = flag4 && obj3.equals("Sharp");
                boolean flag6 = obj3.equals("Pouch");
                boolean flag7 = flag4 || flag2 || flag3 || stack.is(ItemTags.PICKAXES);
                boolean flag8 = SwingAnimationModule.isValid37() && this.hmi$leftSwing;
                poseStack.pushPose();
                ViewModelModule viewModelModule = (ViewModelModule)ModuleRegistry.INSTANCE.getByClass(ViewModelModule.class);
                if (viewModelModule != null) {
                    viewModelModule.render178(poseStack, humanoidArm);
                }

                if (Minecraft.getInstance().player != null) {
                    TriggerSwingState.apply(poseStack, humanoidArm, Minecraft.getInstance().player);
                }

                if (flag) {
                    int obj4 = obj2 ? firstPersonHandsAndItemsRenderState.mainHandUseDuration : firstPersonHandsAndItemsRenderState.offHandUseDuration;
                    eat(poseStack, i2, firstPersonHandsAndItemsRenderState.useItemRemainingTicks - f + 1.0F, Math.max(1, obj4));
                } else if (flag6) {
                    pouchHandSwing(poseStack, i2, f5, flag7, flag8, SwingAnimationModule.compute232(), f4);
                } else {
                    swing(poseStack, i2, f6, f7, flag4, flag2, flag3, flag5, flag8);
                }

                poseStack.translate(i2, -f4 * 0.3F, 0.3F);
                poseStack.rotateDegrees(Axis.YP, 45 * i2);
                poseStack.rotateDegrees(Axis.ZP, -40 * i2);
                poseStack.rotateDegrees(Axis.XP, 30.0F);
                poseStack.scale(0.9F, 0.9F, 0.9F);
                poseStack.translate(i2 * 0.64000005F, -0.6F, -0.71999997F);
                poseStack.rotateDegrees(Axis.YP, i2 * 45);
                poseStack.translate(i2 * -1.0F, 3.6F, 3.5F);
                poseStack.rotateDegrees(Axis.ZP, i2 * 120);
                poseStack.rotateDegrees(Axis.XP, 200.0F);
                poseStack.rotateDegrees(Axis.YP, i2 * -135);
                poseStack.translate(i2 * 5.6F, 0.0F, 0.0F);
                if (!avatarRenderState.isInvisible) {
                    AvatarRenderer renderer = this.minecraft.getEntityRenderDispatcher().getRenderer(avatarRenderState);
                    Identifier id = avatarRenderState.skin.body().texturePath();
                    if (humanoidArm == HumanoidArm.RIGHT) {
                        renderer.renderRightHand(poseStack, submitNodeCollector, i, id, avatarRenderState.showRightSleeve);
                    } else {
                        renderer.renderLeftHand(poseStack, submitNodeCollector, i, id, avatarRenderState.showLeftSleeve);
                    }
                }

                poseStack.translate(-0.3F * i2, 0.65F, -0.1F);
                poseStack.rotateDegrees(Axis.YP, -65 * i2);
                poseStack.rotateDegrees(Axis.XP, 10.0F);
                itemPose(poseStack, stack, i2, f7, f6, flag4, flag5, flag6, flag3);
                (obj2 ? firstPersonHandsAndItemsRenderState.mainHandRenderState : firstPersonHandsAndItemsRenderState.offHandRenderState).submit(poseStack, submitNodeCollector, i, OverlayTexture.NO_OVERLAY, 0);
                poseStack.popPose();
                ci.cancel();
            }
        }

    }

    @Unique
    private static void eat(PoseStack poseStack, int i, float f, float f2) {
        float obj = f / f2;
        if (obj < 0.8F) {
            poseStack.translate(0.0F, Mth.abs(Mth.cos(f / 4.0F * (float) Math.PI) * 0.1F), 0.0F);
        }

        float obj2 = 1.0F - (float)Math.pow(obj, 27.0);
        poseStack.translate(obj2 * 0.6F * i, obj2 * -0.5F, 0.0F);
        poseStack.rotateDegrees(Axis.YP, obj2 * 90.0F * i);
        poseStack.rotateDegrees(Axis.XP, obj2 * 10.0F);
        poseStack.rotateDegrees(Axis.ZP, obj2 * 30.0F * i);
    }

    @Unique
    private static void itemPose(PoseStack poseStack, ItemStack stack, int i, float f, float f2, boolean flag, boolean flag2, boolean flag3, boolean flag4) {
        ItemUseAnimation useAnimation = stack.getUseAnimation();
        boolean flag5 = useAnimation == ItemUseAnimation.BLOCK;
        boolean flag6 = useAnimation == ItemUseAnimation.SPEAR || useAnimation == ItemUseAnimation.TRIDENT;
        boolean flag7 = useAnimation == ItemUseAnimation.BOW;
        boolean flag8 = flag
            || stack.is(ItemTags.AXES)
            || stack.is(ItemTags.PICKAXES)
            || stack.is(ItemTags.SHOVELS)
            || stack.is(ItemTags.HOES)
            || stack.is(Items.SHEARS)
            || stack.is(Items.FISHING_ROD)
            || stack.is(Items.CARROT_ON_A_STICK)
            || stack.is(Items.WARPED_FUNGUS_ON_A_STICK)
            || flag5
            || flag6
            || flag7
            || useAnimation == ItemUseAnimation.SPYGLASS;
        boolean flag9 = stack.getItem() instanceof BlockItem && useAnimation != ItemUseAnimation.EAT && useAnimation != ItemUseAnimation.DRINK;
        if (flag9) {
            Block obj = Block.byItem(stack.getItem());
            BlockState state = obj.defaultBlockState();
            boolean flag10 = stack.is(ItemTags.CANDLES)
                || obj instanceof TorchBlock
                || obj instanceof WallTorchBlock
                || stack.is(Items.LANTERN)
                || stack.is(Items.SOUL_LANTERN)
                || stack.is(ItemTags.HANGING_SIGNS)
                || state.is(BlockTags.DOORS)
                || state.is(BlockTags.TRAPDOORS)
                || stack.is(Items.STRING)
                || stack.is(Items.REDSTONE)
                || stack.is(Items.LEVER)
                || stack.is(Items.TRIPWIRE_HOOK)
                || state.is(BlockTags.RAILS)
                || state.is(BlockTags.CLIMBABLE);
            if (flag10) {
                loose(poseStack, i);
            } else {
                poseStack.rotateDegrees(Axis.YN, 25 * i);
                poseStack.rotateDegrees(Axis.XP, 5.0F);
                poseStack.rotateDegrees(Axis.ZP, 75 * i);
                poseStack.translate(0.2F * i, 0.2F, 0.05F);
            }
        } else if (!flag8) {
            loose(poseStack, i);
        } else if (flag5) {
            poseStack.rotateDegrees(Axis.ZP, 160 * i);
            poseStack.rotateDegrees(Axis.YN, -60 * i);
            poseStack.rotateDegrees(Axis.XN, -70.0F);
            poseStack.scale(0.75F, 0.75F, 0.75F);
            poseStack.translate(0.32F * i, 0.45F, 0.2F);
            poseStack.rotateDegrees(Axis.YN, -90 * i);
        } else {
            poseStack.rotateDegrees(Axis.YN, 75 * i);
            poseStack.rotateDegrees(Axis.XP, flag6 ? 90.0F : 70.0F);
            poseStack.rotateDegrees(Axis.ZP, 45 * i);
            if (flag6) {
                poseStack.translate(-0.3F * i, 0.0F, 0.0F);
            }

            poseStack.scale(1.2F, 1.2F, 1.2F);
            if (flag3 && flag) {
                poseStack.translate(0.04F * i, -0.025F, -0.035F);
                poseStack.rotateDegrees(Axis.YN, -7 * i);
                poseStack.rotateDegrees(Axis.ZP, 5 * i);
            }

            if (flag && !flag2 && !flag3) {
                poseStack.rotateDegrees(Axis.XP, -60.0F * f);
                poseStack.translate(0.0F, 0.1F * f, -0.1F * f);
            }

            if (flag4 && !flag3) {
                poseStack.rotateDegrees(Axis.XP, -80.0F * f2);
                poseStack.rotateDegrees(Axis.XP, 30.0F * f);
            } else if (flag6 && !flag3) {
                poseStack.rotateDegrees(Axis.XP, -40.0F * f2);
            }

            if (flag7) {
                poseStack.translate(-0.1F * i, -0.2F, 0.0F);
            }
        }
    }

    @Unique
    private static void loose(PoseStack poseStack, int i) {
        poseStack.rotateDegrees(Axis.YN, 5 * i);
        poseStack.rotateDegrees(Axis.XP, 15.0F);
        poseStack.rotateDegrees(Axis.ZP, 75 * i);
        poseStack.translate(0.0F, -0.05F, -0.1F);
        poseStack.scale(0.7F, 0.7F, 0.7F);
    }

    @Unique
    private static void swing(PoseStack poseStack, int i, float f, float f2, boolean flag, boolean flag2, boolean flag3, boolean flag4, boolean flag5) {
        if (flag3) {
            poseStack.translate(0.0F, 0.15F * f, -0.25F * f - 0.2F * f2);
            poseStack.rotateDegrees(Axis.YP, 15.0F * f);
            poseStack.rotateDegrees(Axis.XP, -35.0F * f);
            poseStack.rotateDegrees(Axis.XP, 30.0F * f2);
        } else if (flag4) {
            poseStack.translate(0.1F * i * f, 0.1F * f, -0.5F * f2);
            poseStack.rotateDegrees(Axis.XN, -30.0F * f);
            poseStack.rotateDegrees(Axis.ZP, -20.0F * f * i);
            poseStack.rotateDegrees(Axis.XN, 40.0F * f2);
        } else if ((!flag || !flag5) && !flag2) {
            if (flag) {
                poseStack.translate(-0.55F * i * f, -0.8F * f, -0.77F * f2);
                poseStack.rotateDegrees(Axis.YP, 5.0F * f * i);
                poseStack.rotateDegrees(Axis.XN, -30.0F * f);
                poseStack.rotateDegrees(Axis.ZP, 70.0F * f * i);
                poseStack.rotateDegrees(Axis.XN, 50.0F * f2);
            } else {
                poseStack.translate(0.1F * i * f, 0.1F * f, -0.1F * f2);
                poseStack.rotateDegrees(Axis.XN, -30.0F * f);
                poseStack.rotateDegrees(Axis.ZP, -10.0F * f * i);
                poseStack.rotateDegrees(Axis.XN, 40.0F * f2);
                poseStack.rotateDegrees(Axis.YP, 10.0F * f2 * i);
            }
        } else {
            poseStack.translate(0.8F * i * f, 0.3F * f, -0.5F * f2);
            poseStack.rotateDegrees(Axis.YP, 15.0F * f * i);
            poseStack.rotateDegrees(Axis.XN, -20.0F * f);
            poseStack.rotateDegrees(Axis.ZP, -70.0F * f * i);
            poseStack.rotateDegrees(Axis.XN, (flag ? 40 : 30) * f2);
        }
    }

    @Unique
    private static void pouchHandSwing(PoseStack poseStack, int i, float f, boolean flag, boolean flag2, float f2, float f3) {
        if (!(f <= 0.0F) && !(f >= 1.0F)) {
            float obj = i * 0.545234F;
            float f4 = -0.276085F - f3 * 0.3F;
            float f5 = -0.803617F;
            poseStack.translate(obj, f4, f5);
            float f6 = Mth.clamp(f2, 0.55F, 1.55F) * (flag ? 1.0F : 0.65F);
            float f7 = flag2 ? -1.0F : 1.0F;
            float f8 = smoothStep(0.0F, 0.3F, f) * (1.0F - smoothStep(0.48F, 1.0F, f));
            float f9 = smoothStep(0.04F, 0.36F, f) * (1.0F - smoothStep(0.5F, 1.0F, f));
            poseStack.translate(-i * 0.1F * f8 * f6, -0.035F * f8 * f6, -0.055F * f9 * f6);
            poseStack.rotateDegrees(Axis.ZP, -i * f7 * 72.0F * f8 * f6);
            poseStack.rotateDegrees(Axis.YP, i * f7 * 12.0F * f9 * f6);
            poseStack.rotateDegrees(Axis.XP, -18.0F * f9 * f6);
            poseStack.translate(-obj, -f4, -f5);
        }
    }

    @Unique
    private static float smoothStep(float f, float f2, float f3) {
        float obj = Mth.clamp((f3 - f) / (f2 - f), 0.0F, 1.0F);
        return obj * obj * (3.0F - 2.0F * obj);
    }

    @Unique
    private static float easeInOutBack(float f) {
        return f < 0.5F
            ? (float)(Math.pow(2.0F * f, 2.0) * (7.189819F * f - 2.5949094F) / 2.0)
            : (float)((Math.pow(2.0F * f - 2.0F, 2.0) * (3.5949094F * (f * 2.0F - 2.0F) + 2.5949094F) + 2.0) / 2.0);
    }
}
