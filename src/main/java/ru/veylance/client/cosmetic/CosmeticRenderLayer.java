package ru.veylance.client.cosmetic;
import ru.veylance.client.util.BikeRideController;
import ru.veylance.client.util.ModuleSuspension;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.HashMap;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.Function;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.PlayerModelType;
import net.minecraft.world.item.Items;

public final class CosmeticRenderLayer extends RenderLayer {
    private static final CosmeticManager.Slot[] slotArray;
    private static final long stamp120;
    private final Map table54 = new WeakHashMap();
    private static final float[] ratioArray49;
    private static final float[] ratioArray50;

    public CosmeticRenderLayer(RenderLayerParent renderLayerParent, EntityModelSet entityModelSet) {
        super(renderLayerParent);
    }

    @Override
    public void submit(PoseStack poseStack, SubmitNodeCollector collector, int light, EntityRenderState state, float yaw, float pitch) {
        this.render116(poseStack, collector, light, (AvatarRenderState)state, yaw, pitch);
    }

    public void render116(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int i, AvatarRenderState avatarRenderState, float f, float f2) {
        Player obj = RemoteCosmeticResolver.playerFromRenderState(avatarRenderState);
        if (obj != null && !avatarRenderState.isInvisible && !avatarRenderState.isSpectator && !ModuleSuspension.isSuspended()) {
            PlayerModel parentModel = (PlayerModel)this.getParentModel();
            float f3 = (float)(System.nanoTime() - stamp120) / 1.0E9F;
            CosmeticModel.Space space = makeSpace(parentModel);
            boolean flag = avatarRenderState.chestEquipment.is(Items.ELYTRA);
            CosmeticRenderLayer.Wearer wearer = null;

            for (CosmeticManager.Slot slot : slotArray) {
                if (!flag || slot != CosmeticManager.Slot.BACK && slot != CosmeticManager.Slot.WINGS) {
                    CosmeticManager.Item obj2 = RemoteCosmeticResolver.wornCosmetic(obj, slot);
                    CosmeticModel cosmeticModel = obj2 == null ? null : CosmeticCatalog.model(obj2.id());
                    if (cosmeticModel != null) {
                        if (wearer == null) {
                            wearer = (Wearer)(this.table54.computeIfAbsent(obj, CosmeticRenderLayer.FunctionHandler4.INSTANCE));
                            process112(avatarRenderState, obj, wearer, f3);
                        }

                        cosmeticModel.submit(poseStack, submitNodeCollector, i, avatarRenderState.outlineColor, wearer.cosmeticPoseInputs1, wearer.memory(obj2.id()), space, true);
                    }
                }
            }

            if (obj == Minecraft.getInstance().player && BikeRideController.check48()) {
                pet(poseStack, submitNodeCollector, i, f3);
            }

            BikeRideController.render121(poseStack, submitNodeCollector, i, avatarRenderState);
        }
    }

    private static void pet(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int i, float f) {
        CosmeticManager.Item obj = CosmeticManager.INSTANCE.resolveItem(CosmeticManager.Slot.PET);
        CosmeticModel cosmeticModel = obj == null ? null : CosmeticCatalog.model(obj.id());
        if (cosmeticModel != null) {
            poseStack.pushPose();
            poseStack.translate(0.95F, 0.35000002F, 0.35F);
            poseStack.scale(1.25F, 1.25F, 1.25F);
            cosmeticModel.submit(poseStack, submitNodeCollector, i, 0, CosmeticPoseInputs.atTime(f), ratioArray50, CosmeticRenderLayer.SpaceHandler3.INSTANCE, true);
            poseStack.popPose();
        }
    }

    private static void process112(AvatarRenderState avatarRenderState, Player player, CosmeticRenderLayer.Wearer wearer, float f) {
        float deltaSeconds = Float.isNaN(wearer.ratio719) ? 0.0F : Math.max(0.0F, Math.min(0.1F, f - wearer.ratio719));
        wearer.ratio719 = f;
        CosmeticPoseInputs cosmeticPoseInputs = wearer.cosmeticPoseInputs1;
        cosmeticPoseInputs.timeSeconds = f + wearer.ratio718;
        cosmeticPoseInputs.deltaSeconds = deltaSeconds;
        cosmeticPoseInputs.walkAnimationSpeed = avatarRenderState.walkAnimationSpeed;
        cosmeticPoseInputs.slimModel = avatarRenderState.skin.model() == PlayerModelType.SLIM;
        boolean flag = avatarRenderState.isFallFlying || !player.onGround() && !player.isPassenger() && !player.isInWater();
        cosmeticPoseInputs.airborneBlend = cosmeticPoseInputs.airborneBlend + ((flag ? 1 : 0) - cosmeticPoseInputs.airborneBlend) * (1.0F - (float)Math.exp(-deltaSeconds * 7.0F));
    }

    private static ModelPart resolveModelPart(PlayerModel playerModel, CosmeticModel.Anchor anchor) {
        return switch (CosmeticAnchorSwitch.CASE_BY_ANCHOR[anchor.ordinal()]) {
            case 1 -> playerModel.head;
            case 2 -> playerModel.body;
            case 3 -> playerModel.rightArm;
            case 4 -> playerModel.leftArm;
            case 5 -> playerModel.rightLeg;
            case 6 -> playerModel.leftLeg;
            case 7 -> null;
            default -> throw new MatchException(null, null);
        };
    }

    public static void render115(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int i, ModelPart modelPart, boolean flag) {
        Minecraft minecraft = Minecraft.getInstance();
        if (!ModuleSuspension.isSuspended() && minecraft.player != null) {
            CosmeticManager.Item obj = CosmeticManager.INSTANCE.resolveItem(CosmeticManager.Slot.WATCH);
            CosmeticModel cosmeticModel = obj == null ? null : CosmeticCatalog.model(obj.id());
            CosmeticModel.Anchor anchor = flag ? CosmeticModel.Anchor.RIGHT_ARM : CosmeticModel.Anchor.LEFT_ARM;
            if (cosmeticModel != null && cosmeticModel.hasAnchor(anchor)) {
                CosmeticPoseInputs obj2 = CosmeticPoseInputs.atTime((float)(System.nanoTime() - stamp120) / 1.0E9F);
                obj2.slimModel = minecraft.player.getSkin().model() == PlayerModelType.SLIM;
                cosmeticModel.submit(poseStack, submitNodeCollector, i, 0, obj2, ratioArray49, makeSpace2(anchor, modelPart), true);
            }
        }
    }

    public static int computeIndex68(Player player) {
        int obj = 0;
        boolean flag = player.getItemBySlot(EquipmentSlot.CHEST).is(Items.ELYTRA);

        for (CosmeticManager.Slot slot : slotArray) {
            if (!flag || slot != CosmeticManager.Slot.BACK && slot != CosmeticManager.Slot.WINGS) {
                CosmeticManager.Item obj2 = RemoteCosmeticResolver.wornCosmetic(player, slot);
                CosmeticModel cosmeticModel = obj2 == null ? null : CosmeticCatalog.model(obj2.id());
                if (cosmeticModel != null) {
                    obj |= cosmeticModel.hides();
                }
            }
        }

        return obj;
    }

    private static boolean lmb_firstPersonArm_0(CosmeticModel.Anchor anchor, ModelPart modelPart, PoseStack poseStack, CosmeticModel.Anchor anchor2) {
        if (anchor2 != anchor) {
            return false;
        }

        modelPart.translateAndRotate(poseStack);
        return true;
    }

    private static boolean lmb_pet_0(PoseStack poseStack, CosmeticModel.Anchor anchor) {
        return true;
    }

    private static CosmeticRenderLayer.Wearer lmb_submit_1(Player player) {
        return new CosmeticRenderLayer.Wearer();
    }

    private static boolean lmb_submit_0(PlayerModel playerModel, PoseStack poseStack, CosmeticModel.Anchor anchor) {
        playerModel.root().translateAndRotate(poseStack);
        ModelPart modelPart = resolveModelPart(playerModel, anchor);
        if (modelPart != null) {
            modelPart.translateAndRotate(poseStack);
        }

        return true;
    }

    public static CosmeticModel.Space makeSpace(PlayerModel playerModel) {
        return new CosmeticRenderLayer.SpaceHandler2(playerModel);
    }

    public static CosmeticModel.Space makeSpace2(CosmeticModel.Anchor anchor, ModelPart modelPart) {
        return new CosmeticRenderLayer.SpaceHandler4(anchor, modelPart);
    }

    public static boolean readValue566(PlayerModel playerModel, PoseStack poseStack, CosmeticModel.Anchor anchor) {
        return lmb_submit_0(playerModel, poseStack, anchor);
    }

    public static CosmeticRenderLayer.Wearer readValue567(Player player) {
        return lmb_submit_1(player);
    }

    public static boolean readValue568(PoseStack poseStack, CosmeticModel.Anchor anchor) {
        return lmb_pet_0(poseStack, anchor);
    }

    public static boolean readValue570(CosmeticModel.Anchor anchor, ModelPart modelPart, PoseStack poseStack, CosmeticModel.Anchor anchor2) {
        return lmb_firstPersonArm_0(anchor, modelPart, poseStack, anchor2);
    }

    static {
        CosmeticManager.Slot[] obj = new CosmeticManager.Slot[6];
        CosmeticManager.Slot head = CosmeticManager.Slot.HEAD;
        obj[0] = head;
        CosmeticManager.Slot face = CosmeticManager.Slot.FACE;
        obj[1] = face;
        CosmeticManager.Slot neck = CosmeticManager.Slot.NECK;
        obj[2] = neck;
        CosmeticManager.Slot back = CosmeticManager.Slot.BACK;
        obj[3] = back;
        CosmeticManager.Slot wings = CosmeticManager.Slot.WINGS;
        obj[4] = wings;
        CosmeticManager.Slot watch = CosmeticManager.Slot.WATCH;
        obj[5] = watch;
        slotArray = obj;
        long l = System.nanoTime();
        stamp120 = l;
        float[] floats = new float[24];
        ratioArray49 = floats;
        float[] floats2 = new float[24];
        ratioArray50 = floats2;
    }

    public static final class SpaceHandler2 implements CosmeticModel.Space {
        private final PlayerModel capture0;

        public SpaceHandler2(PlayerModel playerModel) {
            this.capture0 = playerModel;
        }

        @Override
        public boolean applyAnchor(PoseStack poseStack, CosmeticModel.Anchor anchor) {
            return CosmeticRenderLayer.readValue566(this.capture0, poseStack, anchor);
        }
    }

    public static final class FunctionHandler4 implements Function {
        public static final CosmeticRenderLayer.FunctionHandler4 INSTANCE = new CosmeticRenderLayer.FunctionHandler4();

        @Override
        public Object apply(Object obj) {
            return CosmeticRenderLayer.readValue567((Player)obj);
        }
    }

    public static final class SpaceHandler3 implements CosmeticModel.Space {
        public static final CosmeticRenderLayer.SpaceHandler3 INSTANCE = new CosmeticRenderLayer.SpaceHandler3();

        @Override
        public boolean applyAnchor(PoseStack poseStack, CosmeticModel.Anchor anchor) {
            return CosmeticRenderLayer.readValue568(poseStack, anchor);
        }
    }

    public static final class SpaceHandler4 implements CosmeticModel.Space {
        private final CosmeticModel.Anchor capture0;
        private final ModelPart capture1;

        public SpaceHandler4(CosmeticModel.Anchor anchor, ModelPart modelPart) {
            this.capture0 = anchor;
            this.capture1 = modelPart;
        }

        @Override
        public boolean applyAnchor(PoseStack poseStack, CosmeticModel.Anchor anchor) {
            return CosmeticRenderLayer.readValue570(this.capture0, this.capture1, poseStack, anchor);
        }
    }

    public static final class Wearer {
        public final CosmeticPoseInputs cosmeticPoseInputs1 = new CosmeticPoseInputs();
        public final Map table53 = new HashMap();
        public final float ratio718 = (float)(Math.random() * 60.0);
        public float ratio719 = Float.NaN;

        public float[] memory(String str) {
            return (float[])(this.table53.computeIfAbsent(str, CosmeticRenderLayer.Wearer.FunctionHandler3.INSTANCE));
        }

        private static float[] lmb_memory_0(String str) {
            return new float[24];
        }

        public static float[] readValue545(String str) {
            return lmb_memory_0(str);
        }

        public static final class FunctionHandler3 implements Function {
            public static final CosmeticRenderLayer.Wearer.FunctionHandler3 INSTANCE = new CosmeticRenderLayer.Wearer.FunctionHandler3();

            @Override
            public Object apply(Object obj) {
                return CosmeticRenderLayer.Wearer.readValue545((String)obj);
            }
        }
    }
}
