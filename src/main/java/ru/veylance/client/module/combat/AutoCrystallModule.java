package ru.veylance.client.module.combat;
import ru.veylance.client.module.combat.killaura.AttackAuraModule;
import ru.veylance.client.util.BlockingDisableAttack;
import ru.veylance.client.module.BooleanSetting;
import ru.veylance.client.module.player.ClickActionModule;
import ru.veylance.client.module.ClientModule;
import ru.veylance.client.util.CrystalCalculationSwitches;
import ru.veylance.client.util.FriendsManager;
import ru.veylance.client.module.combat.killaura.InteractionRotationState;
import ru.veylance.client.module.movement.InventoryMoveModule;
import ru.veylance.client.module.ModuleCategory;
import ru.veylance.client.module.ModuleRegistry;
import ru.veylance.client.module.combat.killaura.MouseRotationQuantizer;
import ru.veylance.client.util.PlayerInputOverride;
import ru.veylance.client.util.RemovedBlockClipContext;
import ru.veylance.client.module.SliderSetting;

import java.lang.reflect.Array;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.ToDoubleFunction;
import java.util.function.ToIntFunction;
import java.util.stream.Stream;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientChunkCache;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Position;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.Vec3i;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.Direction.Plane;
import net.minecraft.core.Holder.Reference;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.protocol.game.ServerboundPunchPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.attribute.EnvironmentAttribute;
import net.minecraft.world.attribute.EnvironmentAttributeSystem;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.damagesource.CombatRules;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.InterpolationHandler;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.component.BlocksAttacks;
import net.minecraft.world.item.component.SwingAnimation;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.RespawnAnchorBlock;
import net.minecraft.world.level.block.ShulkerBoxBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraft.world.phys.shapes.VoxelShape;
import ru.veylance.mixin.ClientLevelAccessor;
import ru.veylance.mixin.LocalPlayerAccessor1;
import ru.veylance.client.util.RecordSupport;
import ru.veylance.client.util.Exceptions;

public final class AutoCrystallModule extends ClientModule {
    private static final EquipmentSlot[] equipmentSlotArray4;
    private static final int count437 = 30;
    private static final int count438 = 4;
    private static final int count439 = 4;
    private static final int count440 = 12;
    private static final int count441 = 12;
    private static final int count442 = 3;
    private static final int count443 = 40;
    private static final double coord39 = 1.2;
    private static final double coord40 = 12.0;
    private static final double coord41 = 10.0;
    private static final double coord42 = 1.1;
    private static final double coord43 = 0.5;
    private static final double coord44 = 6.0;
    private static final double coord45 = 0.75;
    private static final double coord46 = 2.0;
    private static final double coord47 = 16.0;
    private static final double coord48 = 1.5;
    private static final int count444 = 40;
    private static final int count445 = 100;
    private static final float ratio1026 = 600.0F;
    private static final int count446 = 5;
    private final SliderSetting targetDistanceSetting;
    private final SliderSetting placeDistanceSetting;
    private final SliderSetting breakDistanceSetting;
    private final BooleanSetting throughWallsSetting;
    private final BooleanSetting autoAnchorSetting;
    private final SliderSetting minimumTargetDamageSetting;
    private final SliderSetting maxSelfDamageSetting;
    private final SliderSetting facePlaceHealthSetting;
    private final BooleanSetting movementPredictionSetting;
    private final BooleanSetting hurtTimeSyncSetting;
    private final BooleanSetting auraComboSetting;
    private final BooleanSetting protectLootSetting;
    private final BooleanSetting selfDigSetting;
    private final SliderSetting placeDelaySetting;
    private final SliderSetting breakDelaySetting;
    private final SliderSetting rotationSpeedSetting;
    private final SliderSetting rotationInertiaSetting;
    private final SliderSetting rotationShakeSetting;
    private Object state197;
    private Object state198;
    private Object state199;
    private Object state200;
    private Object state201;
    private Object state202;
    private Object state203;
    private Object state204;
    private boolean enabled160;
    private Object state205;
    private int count447;
    private int count448;
    private Object state206;
    private int count449;
    private int count450;
    private Object state207;
    private int count451;
    private int count452;
    private int count453;
    private int count454;
    private final Map table67;
    private Object state208;
    private int count455;
    private long stamp139;
    private long stamp140;
    private int count456;
    private int count457;
    private double coord49;
    private int count458;
    private int count459;
    private int count460;
    private int count461;
    private double coord50;
    private double coord51;
    private int count462;
    private int count463;
    private final Map table68;
    private int count464;
    private int count465;
    private int count466;
    private int count467;
    private int count468;
    private boolean enabled161;
    private boolean enabled162;
    private int count469;
    private int count470;
    private int count471;
    private int count472;
    private int count473;
    private int count474;
    private int count475;
    private int count476;
    private final List entries73;
    private final Map table69;
    private List entries74;
    private int count477;
    private boolean enabled163;
    private float ratio1027;
    private float ratio1028;
    private float ratio1029;
    private float ratio1030;
    private float ratio1031;
    private float ratio1032;
    private float ratio1033;
    private float ratio1034;
    private boolean enabled164;
    private float ratio1035;
    private float ratio1036;
    private final PlayerInputOverride playerInputOverride1;
    private boolean enabled165;
    private final List entries75;
    private Object state209;
    private Object state210;
    private final ArrayDeque arrayDeque7;
    private final Map table70;
    private double coord52;
    private int count478;
    private int count479;
    private int count480;
    private int count481;
    private static final int count482 = 20;

    public AutoCrystallModule() {
        super("autocrystal", "AutoCrystall", ModuleCategory.COMBAT, "hud-sword", 600.0F, false);
        this.targetDistanceSetting = (SliderSetting)this.addSetting(new SliderSetting("targetRange", "Target distance", 10, 120, 1, 60, "blocks", 10));
        this.placeDistanceSetting = (SliderSetting)this.addSetting(new SliderSetting("placeRange", "Place distance", 10, 60, 1, 45, "blocks", 10));
        this.breakDistanceSetting = (SliderSetting)this.addSetting(new SliderSetting("breakRange", "Break distance", 10, 60, 1, 30, "blocks", 10));
        this.throughWallsSetting = (BooleanSetting)this.addSetting(new BooleanSetting("throughWalls", "Through walls", false));
        this.autoAnchorSetting = (BooleanSetting)this.addSetting(new BooleanSetting("autoAnchor", "Auto anchor", false));
        this.minimumTargetDamageSetting = (SliderSetting)this.addSetting(new SliderSetting("minDamage", "Minimum target damage", 0, 200, 1, 25, "HP", 10));
        this.maxSelfDamageSetting = (SliderSetting)this.addSetting(new SliderSetting("maxSelfDamage", "Max self damage", 0, 200, 5, 60, "HP", 10));
        this.facePlaceHealthSetting = (SliderSetting)this.addSetting(new SliderSetting("facePlace", "Face place health", 0, 200, 5, 80, "HP", 10));
        this.movementPredictionSetting = (BooleanSetting)this.addSetting(new BooleanSetting("prediction", "Movement prediction", true));
        this.hurtTimeSyncSetting = (BooleanSetting)this.addSetting(new BooleanSetting("hurtSyncWait", "Hurt time sync", false));
        this.auraComboSetting = (BooleanSetting)this.addSetting(new BooleanSetting("auraCombo", "Aura combo", true));
        this.protectLootSetting = (BooleanSetting)this.addSetting(new BooleanSetting("protectLoot", "Protect loot", true));
        this.selfDigSetting = (BooleanSetting)this.addSetting(new BooleanSetting("selfDig", "Self dig", true));
        this.placeDelaySetting = (SliderSetting)this.addSetting(new SliderSetting("placeDelay", "Place delay", 0, 500, 1, 0, "ms"));
        this.breakDelaySetting = (SliderSetting)this.addSetting(new SliderSetting("breakDelay", "Break delay", 0, 500, 1, 0, "ms"));
        this.rotationSpeedSetting = (SliderSetting)this.addSetting(new SliderSetting("rotationSpeed", "Rotation speed", 1, 100, 1, 85, "%"));
        this.rotationInertiaSetting = (SliderSetting)this.addSetting(new SliderSetting("rotationInertia", "Rotation inertia", 0, 100, 1, 30, "%"));
        this.rotationShakeSetting = (SliderSetting)this.addSetting(new SliderSetting("rotationShake", "Rotation shake", 0, 100, 1, 8, "%"));
        this.count447 = -1;
        this.count448 = -1;
        this.count449 = -1;
        this.count451 = -1;
        this.count452 = -1;
        this.table67 = new HashMap();
        this.count456 = -1;
        this.coord49 = 16.0;
        this.count458 = -1;
        this.count460 = -1;
        this.count462 = Integer.MIN_VALUE;
        this.table68 = new HashMap();
        this.count464 = -1;
        this.count466 = -1;
        this.count469 = -1;
        this.count470 = -1;
        this.count471 = -1;
        this.count472 = -1;
        this.entries73 = new ArrayList();
        this.table69 = new HashMap();
        List list = List.of();
        this.entries74 = list;
        this.count477 = Integer.MIN_VALUE;
        this.playerInputOverride1 = new PlayerInputOverride();
        this.entries75 = new ArrayList();
        this.arrayDeque7 = new ArrayDeque();
        this.table70 = new HashMap();
        this.count480 = -1;
        this.count481 = -1;
    }

    public SliderSetting resolveSliderSetting13() {
        Object obj = this;
        return (SliderSetting)(((AutoCrystallModule)obj).targetDistanceSetting);
        }

    public SliderSetting resolveSliderSetting9() {
        Object obj = this;
        return (SliderSetting)(((AutoCrystallModule)obj).placeDistanceSetting);
        }

    public SliderSetting resolveSliderSetting5() {
        Object obj = this;
        return (SliderSetting)(((AutoCrystallModule)obj).breakDistanceSetting);
        }

    public BooleanSetting resolveBooleanSetting18() {
        Object obj = this;
        return (BooleanSetting)(((AutoCrystallModule)obj).throughWallsSetting);
        }

    public BooleanSetting resolveBooleanSetting14() {
        Object obj = this;
        return (BooleanSetting)(((AutoCrystallModule)obj).autoAnchorSetting);
        }

    public SliderSetting resolveSliderSetting7() {
        Object obj = this;
        return (SliderSetting)(((AutoCrystallModule)obj).minimumTargetDamageSetting);
        }

    public SliderSetting resolveSliderSetting6() {
        Object obj = this;
        return (SliderSetting)(((AutoCrystallModule)obj).facePlaceHealthSetting);
        }

    public BooleanSetting resolveBooleanSetting16() {
        Object obj = this;
        return (BooleanSetting)(((AutoCrystallModule)obj).movementPredictionSetting);
        }

    public BooleanSetting resolveBooleanSetting15() {
        Object obj = this;
        return (BooleanSetting)(((AutoCrystallModule)obj).hurtTimeSyncSetting);
        }

    public BooleanSetting resolveBooleanSetting17() {
        Object obj = this;
        return (BooleanSetting)(((AutoCrystallModule)obj).protectLootSetting);
        }

    public SliderSetting resolveSliderSetting8() {
        Object obj = this;
        return (SliderSetting)(((AutoCrystallModule)obj).placeDelaySetting);
        }

    public SliderSetting resolveSliderSetting4() {
        Object obj = this;
        return (SliderSetting)(((AutoCrystallModule)obj).breakDelaySetting);
        }

    public SliderSetting resolveSliderSetting12() {
        Object obj = this;
        return (SliderSetting)(((AutoCrystallModule)obj).rotationSpeedSetting);
        }

    public SliderSetting resolveSliderSetting10() {
        Object obj = this;
        return (SliderSetting)(((AutoCrystallModule)obj).rotationInertiaSetting);
        }

    public SliderSetting resolveSliderSetting11() {
        Object obj = this;
        return (SliderSetting)(((AutoCrystallModule)obj).rotationShakeSetting);
        }

    public Player resolvePlayer() {
        Object obj = this;
        return (Player)(((AutoCrystallModule)obj).state199);
        }

    public boolean check73() {
        return runStep83(this);
    }

    public float interpolate22(float f) {
        Object obj = this;
        float f2 = ((AutoCrystallModule)obj).ratio1029;
        float f3 = ((AutoCrystallModule)obj).ratio1027;
        return Mth.rotLerp(f, f2, f3);
        }

    public float interpolate21(float f) {
        Object obj = this;
        float f2 = ((AutoCrystallModule)obj).ratio1030;
        float f3 = ((AutoCrystallModule)obj).ratio1028;
        return Mth.lerp(f, f2, f3);
        }

    public boolean check72(Minecraft mc) {
        return runStep329(this, mc);
    }

    public boolean check74(LocalPlayer player) {
        return runStep42(this, player);
    }

    public float compute144(LocalPlayer player) {
        return runStep135(this, player);
    }

    public float compute143(LocalPlayer player) {
        return runStep357(this, player);
    }

    public void update41(Minecraft var1_arg, LocalPlayer var2_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        Object obj3 = var2_arg;
        label100: {
            PlayerInputOverride.resetImpl(((AutoCrystallModule)obj).playerInputOverride1);
            ((AutoCrystallModule)obj).enabled165 = false;
            if (((AutoCrystallModule)obj).state197 == obj3) {
                Object obj4 = ((AutoCrystallModule)obj).state198;
                ClientLevel level = ((Minecraft)obj2).level;
                if (obj4 == level) {
                    break label100;
                }
            }

            execStep183(obj);
        }

        ((AutoCrystallModule)obj).state197 = obj3;
        ClientLevel level2 = ((Minecraft)obj2).level;
        ((AutoCrystallModule)obj).state198 = level2;
        if (!((AutoCrystallModule)obj).isEnabled()) {
            execStep11(obj);
        } else if (!evalCheck360(obj, obj2, obj3)) {
            if (!runStep323(obj, obj2, obj3)) {
                execStep11(obj);
            } else {
                execStep364(obj, obj3);
                Object obj5 = resolveObject421(obj, obj2, obj3);
                ((AutoCrystallModule)obj).state199 = obj5;
                Object obj6;
                if (obj5 != null && evalCheck260(obj, obj3, obj5)) {
                    obj6 = obj5;
                } else {
                    obj6 = null;
                }

                ((AutoCrystallModule)obj).state200 = obj6;
                if (((AutoCrystallModule)obj).state200 != null) {
                    Object obj7 = resolveObject128(obj3, obj5);
                    execStep838(obj, obj3, obj7);
                    execStep3(obj, obj3);
                } else {
                    if (obj5 == null && !evalCheck153(obj)) {
                        execStep11(obj);
                        ((AutoCrystallModule)obj).count455 = 0;
                        return;
                    }

                    Object obj8 = resolveObject470(obj, obj2, obj3, obj5);
                    if (obj8 != null) {
                        ((AutoCrystallModule)obj).count455 = 0;
                        ((AutoCrystallModule)obj).state201 = obj8;
                        Vec3 vec3 = AutoCrystallModule.ActionPlan.readAim((AutoCrystallModule.ActionPlan)obj8);
                        execStep838(obj, obj3, vec3);
                        execStep3(obj, obj3);
                    } else {
                        boolean obj12;
                        label112: {
                            if (((AutoCrystallModule)obj).count452 >= 0) {
                                int tickCount = ((LocalPlayer)obj3).tickCount;
                                int i = ((AutoCrystallModule)obj).count453;
                                if (tickCount - i < 30) {
                                    Object obj9 = ((AutoCrystallModule)obj).state198;
                                    int i2 = ((AutoCrystallModule)obj).count452;
                                    Entity entity = ((ClientLevel)obj9).getEntity(i2);
                                    boolean flag = entity instanceof EndCrystal;
                                    if (flag && !((EndCrystal)entity).isRemoved() && ((AutoCrystallModule)obj).state201 != null) {
                                        AutoCrystallModule.Action obj10 = AutoCrystallModule.ActionPlan.readAction(
                                            (AutoCrystallModule.ActionPlan)((AutoCrystallModule)obj).state201
                                        );
                                        AutoCrystallModule.Action action = AutoCrystallModule.Action.BREAK;
                                        if (obj10 == action) {
                                            Vec3 eyePosition = ((LocalPlayer)obj3).getEyePosition();
                                            Vec3 vec = AutoCrystallModule.ActionPlan.readAim(
                                                (AutoCrystallModule.ActionPlan)((AutoCrystallModule)obj).state201
                                            );
                                            double d = eyePosition.distanceToSqr(vec);
                                            Object breakDistanceValue = ((AutoCrystallModule)obj).breakDistanceSetting.getValue();
                                            double d2 = Math.pow(((Integer)breakDistanceValue).intValue() / 10.0, 2.0);
                                            int i3 = d != d2 ? (!Double.isNaN(d) && !Double.isNaN(d2) ? Double.compare(d, d2) : 1) : 0;
                                            label63:
                                            if (i3 <= 0) {
                                                Object throughWallsValue = ((AutoCrystallModule)obj).throughWallsSetting.getValue();
                                                if (!(Boolean)throughWallsValue) {
                                                    Object obj11 = ((AutoCrystallModule)obj).state198;
                                                    Vec3 vec2 = AutoCrystallModule.ActionPlan.readAim(
                                                        (AutoCrystallModule.ActionPlan)((AutoCrystallModule)obj).state201
                                                    );
                                                    if (!evalCheck168(obj, obj11, obj3, vec2)) {
                                                        break label63;
                                                    }
                                                }

                                                obj12 = true;
                                                break label112;
                                            }
                                        }
                                    }
                                }
                            }

                            obj12 = false;
                        }

                        if (((AutoCrystallModule)obj).state202 == null && !obj12) {
                            execStep11(obj);
                        } else if (((AutoCrystallModule)obj).state201 != null) {
                            Vec3 obj13 = AutoCrystallModule.ActionPlan.readAim((AutoCrystallModule.ActionPlan)((AutoCrystallModule)obj).state201);
                            execStep838(obj, obj3, obj13);
                            execStep3(obj, obj3);
                        }

                        execStep654(obj, obj2, obj3, obj5);
                    }
                }
            }
        }
        }

    public void update38(Minecraft var1_arg, LocalPlayer var2_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        Object obj3 = var2_arg;
        PlayerInputOverride.restoreRotationImpl(((AutoCrystallModule)obj).playerInputOverride1);
        }

    public void update48(Minecraft var1_arg, LocalPlayer var2_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        Object obj3 = var2_arg;
        PlayerInputOverride.execStep852(((AutoCrystallModule)obj).playerInputOverride1, obj3);
        }

    public void update43(Minecraft var1_arg, LocalPlayer var2_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        Object obj3 = var2_arg;
        PlayerInputOverride.execStep702(((AutoCrystallModule)obj).playerInputOverride1, obj3);
        }

    public void update40(Minecraft var1_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        Object obj3 = obj;
        Object obj4 = obj2;
        LocalPlayer player = ((Minecraft)obj2).player;
        if (((AutoCrystallModule)obj).state197 == player) {
            Object obj5 = ((AutoCrystallModule)obj).state198;
            ClientLevel level = ((Minecraft)obj2).level;
            if (obj5 == level && player != null) {
                ModuleRegistry instance = ModuleRegistry.INSTANCE;
                Class<ClickActionModule> clazz = ClickActionModule.class;
                ClickActionModule clickActionModule = (ClickActionModule)instance.getByClass(clazz);
                if (clickActionModule != null && ClickActionModule.runStep208(clickActionModule)) {
                    return;
                }

                if (!((AutoCrystallModule)obj).isEnabled()) {
                    execStep863(obj, obj2);
                    return;
                }

                if (((AutoCrystallModule)obj).state209 != null) {
                    execStep2(obj, obj2, player);
                    return;
                }

                if (!ModuleRegistry.evalCheck242(obj, obj2, player)) {
                    return;
                }

                execStep364(obj, player);
                Object obj6 = resolveObject421(obj, obj2, player);
                ((AutoCrystallModule)obj).state199 = obj6;
                if (((AutoCrystallModule)obj).state200 != null
                    && ((AutoCrystallModule)obj).state200 == obj6
                    && BlockingDisableAttack.check87(player, (LivingEntity)obj6)) {
                    if (((AutoCrystallModule)obj).enabled164) {
                        float obj7 = ((AutoCrystallModule)obj).ratio1033;
                        float f = ((AutoCrystallModule)obj).ratio1034;
                        if (evalCheck339(obj, player, obj6, obj7, f)) {
                            PlayerInputOverride obj8 = ((AutoCrystallModule)obj).playerInputOverride1;
                            float f2 = ((AutoCrystallModule)obj).ratio1033;
                            float f3 = ((AutoCrystallModule)obj).ratio1034;
                            PlayerInputOverride.execStep128(obj8, player, f2, f3, false);

                            try {
                                BlockingDisableAttack.hit((Minecraft)obj4, player, (LivingEntity)obj6);
                            } catch (Throwable failure) {
                                PlayerInputOverride.restoreRotationImpl(((AutoCrystallModule)obj).playerInputOverride1);
                                throw Exceptions.rethrow(failure);
                            }

                            PlayerInputOverride.restoreRotationImpl(((AutoCrystallModule)obj).playerInputOverride1);
                        }
                    }

                    return;
                }

                if (obj6 == null && !evalCheck153(obj)) {
                    execStep863(obj, obj2);
                    execStep11(obj);
                    return;
                }

                Object obj9 = resolveObject470(obj, obj2, player, obj6);
                if (obj9 == null) {
                    return;
                }

                ((AutoCrystallModule)obj).state201 = obj9;
                if (AutoCrystallModule.ActionPlan.readHold2((AutoCrystallModule.ActionPlan)obj9)) {
                    return;
                }

                AutoCrystallModule.Action obj10 = AutoCrystallModule.ActionPlan.readAction((AutoCrystallModule.ActionPlan)obj9);
                AutoCrystallModule.Action action = AutoCrystallModule.Action.BREAK;
                if (obj10 != action) {
                    int tickCount = player.tickCount;
                    int i = ((AutoCrystallModule)obj).count468;
                    if (tickCount < i) {
                        return;
                    }
                }

                AutoCrystallModule.Action obj11 = AutoCrystallModule.ActionPlan.readAction((AutoCrystallModule.ActionPlan)obj9);
                AutoCrystallModule.Action action2 = AutoCrystallModule.Action.BREAK;
                if (obj11 != action2) {
                    if (((AutoCrystallModule)obj).state202 != null) {
                        return;
                    }

                    long obj12 = ((AutoCrystallModule)obj).stamp139;
                    Object placeDelayValue = ((AutoCrystallModule)obj).placeDelaySetting.getValue();
                    int i2 = (Integer)placeDelayValue;
                    long l = System.nanoTime();
                    if (!evalCheck199(obj, obj12, i2, l)) {
                        return;
                    }
                }

                AutoCrystallModule.Action obj13 = AutoCrystallModule.ActionPlan.readAction((AutoCrystallModule.ActionPlan)obj9);
                AutoCrystallModule.Action action3 = AutoCrystallModule.Action.BREAK;
                if (obj13 != action3) {
                    AutoCrystallModule.Action obj14 = AutoCrystallModule.ActionPlan.readAction((AutoCrystallModule.ActionPlan)obj9);
                    if (!evalCheck406(obj, obj2, player, obj14)) {
                        return;
                    }
                }

                AutoCrystallModule.Action obj15 = AutoCrystallModule.ActionPlan.readAction((AutoCrystallModule.ActionPlan)obj9);
                AutoCrystallModule.Action detonate = AutoCrystallModule.Action.DETONATE;
                if (obj15 == detonate) {
                    if (!evalCheck198(obj, obj2, player)) {
                        return;
                    }
                } else {
                    AutoCrystallModule.Action obj16 = AutoCrystallModule.ActionPlan.readAction((AutoCrystallModule.ActionPlan)obj9);
                    AutoCrystallModule.Action action4 = AutoCrystallModule.Action.BREAK;
                    if (obj16 != action4) {
                        Object obj17 = resolveObject647(AutoCrystallModule.ActionPlan.readAction((AutoCrystallModule.ActionPlan)obj9));
                        if (!evalCheck299(obj, obj2, player, obj17)) {
                            return;
                        }
                    }
                }

                if (((AutoCrystallModule)obj).enabled164) {
                    float obj18 = ((AutoCrystallModule)obj).ratio1033;
                    float f4 = ((AutoCrystallModule)obj).ratio1034;
                    if (evalCheck78(obj, player, obj9, obj18, f4)) {
                        AutoCrystallModule.Action obj19 = AutoCrystallModule.ActionPlan.readAction((AutoCrystallModule.ActionPlan)obj9);
                        AutoCrystallModule.Action crystal = AutoCrystallModule.Action.CRYSTAL;
                        EndCrystal endCrystal;
                        if (obj19 == crystal) {
                            endCrystal = AutoCrystallModule.ActionPlan.readCrystal2((AutoCrystallModule.ActionPlan)obj9);
                        } else {
                            endCrystal = null;
                        }

                        ((AutoCrystallModule)obj).state208 = endCrystal;

                        try {
                            execStep248(obj3, obj4, player, obj9);
                        } catch (Throwable failure2) {
                            ((AutoCrystallModule)obj).state208 = null;
                            throw Exceptions.rethrow(failure2);
                        }

                        ((AutoCrystallModule)obj).state208 = null;
                        return;
                    }
                }

                return;
            }
        }


        }

    public void update42(Minecraft var1_arg, LocalPlayer var2_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        Object obj3 = var2_arg;
        if (((AutoCrystallModule)obj).state197 == obj3) {
            if (!((AutoCrystallModule)obj).enabled165 && !runStep329(obj, obj2)) {
                return;
            }

            boolean obj4 = ((AutoCrystallModule)obj).enabled164;
            float f;
            if (obj4) {
                f = ((AutoCrystallModule)obj).ratio1033;
            } else {
                f = ((LocalPlayerAccessor1)obj3).veylance$lastSentYaw();
            }

            float obj5 = Mth.wrapDegrees(((AutoCrystallModule)obj).ratio1027 - f);
            float f2 = f + obj5;
            float f3 = ((AutoCrystallModule)obj).ratio1029;
            float f4 = ((AutoCrystallModule)obj).ratio1027;
            float f5 = f2 - f4;
            float f6 = f3 + f5;
            ((AutoCrystallModule)obj).ratio1029 = f6;
            ((AutoCrystallModule)obj).ratio1027 = f2;
            PlayerInputOverride playerInputOverride = ((AutoCrystallModule)obj).playerInputOverride1;
            float f7 = ((AutoCrystallModule)obj).ratio1027;
            float f8 = ((AutoCrystallModule)obj).ratio1028;
            PlayerInputOverride.execStep128(playerInputOverride, obj3, f7, f8, false);
        }
        }

    public void update39(Minecraft var1_arg, LocalPlayer var2_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        Object obj3 = var2_arg;
        PlayerInputOverride.restoreRotationImpl(((AutoCrystallModule)obj).playerInputOverride1);
        PlayerInputOverride.restoreMovementImpl(((AutoCrystallModule)obj).playerInputOverride1);
        ((AutoCrystallModule)obj).enabled165 = false;
        }

    public void update47(Minecraft mc, LocalPlayer player, float f, float f2) {
        execStep567(this, mc, player, f, f2);
    }

    public void update46(ClientLevel var1_arg, int i) {
        Object obj = this;
        Object obj2 = var1_arg;
        Object obj3 = ((AutoCrystallModule)obj).state198;
        if (obj2 == obj3 && !((AutoCrystallModule)obj).enabled161) {
            ((AutoCrystallModule)obj).enabled162 = true;
            int i2 = ((AutoCrystallModule)obj).count466;
            if (i > i2) {
                ((AutoCrystallModule)obj).count466 = i;
            }

            int obj4 = ((AutoCrystallModule)obj).count464;
            if (i >= obj4) {
                ((AutoCrystallModule)obj).count467 = 0;
            }
        }

        Object obj5 = ((AutoCrystallModule)obj).state198;
        if (obj2 == obj5 && ((AutoCrystallModule)obj).state203 != null) {
            int obj6 = ((AutoCrystallModule.CrystalChain)((AutoCrystallModule)obj).state203).count424;
            if (i >= obj6 && !((AutoCrystallModule.CrystalChain)((AutoCrystallModule)obj).state203).enabled157) {
                Object obj7 = ((AutoCrystallModule)obj).state203;
                ((AutoCrystallModule.CrystalChain)obj7).enabled157 = true;
                Object obj8 = ((AutoCrystallModule)obj).state203;
                Object obj9 = ((AutoCrystallModule)obj).state197;
                int i3;
                if (obj9 == null) {
                    i3 = ((AutoCrystallModule.CrystalChain)((AutoCrystallModule)obj).state203).count425;
                } else {
                    i3 = ((LocalPlayer)((AutoCrystallModule)obj).state197).tickCount;
                }

                ((AutoCrystallModule.CrystalChain)obj8).count426 = i3;
            }
        }

        Object obj10 = ((AutoCrystallModule)obj).state198;
        if (obj2 == obj10 && ((AutoCrystallModule)obj).state202 != null) {
            int obj11 = ((AutoCrystallModule.PendingPlacement)((AutoCrystallModule)obj).state202).count433;
            if (i >= obj11 && !((AutoCrystallModule.PendingPlacement)((AutoCrystallModule)obj).state202).enabled159) {
                Object obj12 = ((AutoCrystallModule)obj).state202;
                ((AutoCrystallModule.PendingPlacement)obj12).enabled159 = true;
                Object obj13 = ((AutoCrystallModule)obj).state202;
                Object obj14 = ((AutoCrystallModule)obj).state197;
                int i4;
                if (obj14 == null) {
                    i4 = ((AutoCrystallModule.PendingPlacement)((AutoCrystallModule)obj).state202).count434;
                } else {
                    i4 = ((LocalPlayer)((AutoCrystallModule)obj).state197).tickCount;
                }

                ((AutoCrystallModule.PendingPlacement)obj13).count435 = i4;
            }
        }
        }

    public void onExplosion(ClientLevel var1_arg, Vec3 var2_arg, float f) {
        Object instance = this;
        Object obj = var1_arg;
        Object obj2 = var2_arg;
        Object obj3 = instance;
        Object obj4 = obj2;
        Object obj5 = ((AutoCrystallModule)instance).state198;
        if (obj == obj5 && ((AutoCrystallModule)instance).state197 != null) {
            for (Object obj6 : ((AutoCrystallModule)instance).entries73) {
                AutoCrystallModule.PendingBlast obj7 = (AutoCrystallModule.PendingBlast)obj6;
                if (obj7.count432 < 0) {
                    double obj8 = obj7.position1.distanceToSqr((Vec3)obj4);
                    int i = obj8 != 2.25 ? (!Double.isNaN(obj8) && !Double.isNaN(2.25) ? Double.compare(obj8, 2.25) : 1) : 0;
                    if (i < 0) {
                        int obj9 = ((LocalPlayer)((AutoCrystallModule)obj3).state197).tickCount + 2;
                        obj7.count432 = obj9;
                    }
                }
            }

            double obj10 = f * 2.0;
            int i2 = obj10 != 1.0E-5 ? (!Double.isNaN(obj10) && !Double.isNaN(1.0E-5) ? Double.compare(obj10, 1.0E-5) : 1) : 0;
            if (i2 >= 0) {
                DamageSource obj11 = ((ClientLevel)obj).damageSources().explosion((Entity)null, (Entity)null);
                BlockPos pos = BlockPos.containing((Position)obj4);
                Class<ItemEntity> clazz = ItemEntity.class;
                AABB aabb = new AABB((Vec3)obj4, (Vec3)obj4);
                double d = obj10 + 1.0;
                AABB box = aabb.inflate(d);
                Predicate pred = resolvePredicate163(obj11);

                for (Object obj12 : ((ClientLevel)obj).getEntitiesOfClass(clazz, box, pred)) {
                    ItemEntity obj13 = (ItemEntity)obj12;
                    float f2 = calcScalar119(obj4, obj10, obj13, null, pos);
                    int i3 = f2 != 0.0F ? (!Float.isNaN(f2) && !Float.isNaN(0.0F) ? Float.compare(f2, 0.0F) : -1) : 0;
                    if (i3 > 0) {
                        Map obj14 = ((AutoCrystallModule)obj3).table69;
                        Integer id = obj13.getId();
                        Map map = ((AutoCrystallModule)obj3).table69;
                        Integer id2 = obj13.getId();
                        Integer i4 = 5;
                        Object orDefault = map.getOrDefault(id2, i4);
                        Integer i5 = (int)(((Integer)orDefault).intValue() - f2);
                        obj14.put(id, i5);
                    }
                }

                if (((AutoCrystallModule)obj3).table69.size() > 256) {
                    Set obj15 = ((AutoCrystallModule)obj3).table69.keySet();
                    Predicate pred2 = resolvePredicate14((ClientLevel)obj);
                    obj15.removeIf(pred2);
                }
            }
        }
        }

    public void update44(ClientLevel var1_arg, Entity var2_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        Object obj3 = var2_arg;
        Object obj4 = ((AutoCrystallModule)obj).state198;
        if (obj2 == obj4 && ((AutoCrystallModule)obj).state203 != null) {
            boolean obj5 = obj3 instanceof EndCrystal;
            if (obj5) {
                EndCrystal obj6 = (EndCrystal)obj3;
                BlockPos pos = ((AutoCrystallModule.CrystalChain)((AutoCrystallModule)obj).state203).blockPos1;
                if (evalCheck232(obj6, pos)) {
                    if (((AutoCrystallModule.CrystalChain)((AutoCrystallModule)obj).state203).state196 != null) {
                        if (!((EndCrystal)((AutoCrystallModule.CrystalChain)((AutoCrystallModule)obj).state203).state196).isRemoved()) {
                            return;
                        }

                        UUID uuid = ((EndCrystal)((AutoCrystallModule.CrystalChain)((AutoCrystallModule)obj).state203).state196).getUUID();
                        UUID uuid2 = obj6.getUUID();
                        if (!uuid.equals(uuid2)) {
                            return;
                        }
                    }

                    Object obj7 = ((AutoCrystallModule)obj).state203;
                    ((AutoCrystallModule.CrystalChain)obj7).state196 = obj6;
                    Object obj8 = ((AutoCrystallModule)obj).state203;
                    ((AutoCrystallModule.CrystalChain)obj8).enabled158 = false;
                    Object obj9 = ((AutoCrystallModule)obj).state203;
                    ((AutoCrystallModule.CrystalChain)obj9).count428 = -1;
                }
            }
        }
        }

    @Override
    public void tick(Minecraft mc) {
        tickImpl(this, mc);
    }

    @Override
    protected void onEnable() {
        Object instance = this;
        execStep11(instance);
        execStep492(instance);
        ((AutoCrystallModule)instance).stamp140 = 0L;
        ((AutoCrystallModule)instance).stamp139 = 0L;
        }

    @Override
    protected void onDisable() {
        onDisableImpl(this);
    }

    public static void update45(LocalPlayer var0_arg, Entity var1_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        ModuleRegistry instance = ModuleRegistry.INSTANCE;
        Class<AutoCrystallModule> clazz = AutoCrystallModule.class;
        AutoCrystallModule autoCrystallModule = (AutoCrystallModule)instance.getByClass(clazz);
        if (autoCrystallModule != null && autoCrystallModule.isEnabled()) {
            boolean obj3 = obj2 instanceof Player;
            if (obj3) {
                Player obj4 = (Player)obj2;
                Object obj5 = autoCrystallModule.state197;
                if (obj == obj5) {
                    Holder attackDamage = Attributes.ATTACK_DAMAGE;
                    double attributeValue = ((LocalPlayer)obj).getAttributeValue(attackDamage);
                    double attackStrengthScale = ((LocalPlayer)obj).getAttackStrengthScale(0.5F);
                    double d = Math.max(0.2, attackStrengthScale);
                    double d2 = attributeValue * d;
                    double fallDistance = ((LocalPlayer)obj).fallDistance;
                    int i = fallDistance != 0.0 ? (!Double.isNaN(fallDistance) && !Double.isNaN(0.0) ? Double.compare(fallDistance, 0.0) : -1) : 0;
                    if (i > 0 && !((LocalPlayer)obj).onGround()) {
                        d2 *= 1.5;
                    }

                    int id = obj4.getId();
                    autoCrystallModule.count460 = id;
                    int tickCount = ((LocalPlayer)obj).tickCount;
                    autoCrystallModule.count461 = tickCount;
                    autoCrystallModule.coord50 = d2;
                    int id2 = obj4.getId();
                    autoCrystallModule.count458 = id2;
                    int tickCount2 = ((LocalPlayer)obj).tickCount;
                    autoCrystallModule.count459 = tickCount2;
                    autoCrystallModule.coord51 = d2;
                    return;
                }
            }
        }
        }

    public static boolean isValid3(ItemEntity itemEntity) {
        return runStep347(itemEntity);
    }

    public boolean isValid2() {
        Object obj = this;
        return ((AutoCrystallModule)obj).isEnabled() && ((AutoCrystallModule)obj).state209 != null;
        }

    private static boolean lmb_updatePending_1(int i, EndCrystal var1_arg) {
        Object obj = var1_arg;
        return !((EndCrystal)obj).isRemoved() && ((EndCrystal)obj).getId() != i;
        }

    private static boolean lmb_updatePending_0(LocalPlayer var0_arg, int i, AutoCrystallModule.PendingBlast var2_arg) {
        Object obj = var0_arg;
        Object obj2 = var2_arg;
        int i2 = ((AutoCrystallModule.PendingBlast)obj2).count432;
        boolean flag;
        if (i2 >= 0) {
            int tickCount = ((LocalPlayer)obj).tickCount;
            int i3 = ((AutoCrystallModule.PendingBlast)obj2).count432;
            flag = tickCount >= i3;
        } else {
            int tickCount2 = ((LocalPlayer)obj).tickCount;
            int i4 = ((AutoCrystallModule.PendingBlast)obj2).count431;
            flag = tickCount2 - i4 > i;
        }

        return flag;
        }

    private static boolean lmb_rejectBase_0(int i, Integer var1_arg) {
        Object obj = var1_arg;
        int i2 = (Integer)obj;
        return i2 <= i;
        }

    private static boolean lmb_updateCommittedCrystal_0(EndCrystal var0_arg) {
        Object obj = var0_arg;
        boolean removed = ((EndCrystal)obj).isRemoved();
        return !removed;
        }

    private void lmb_restoreSupplies_0(Minecraft var1_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        Object obj3 = obj;
        Object obj4 = obj2;
        int i = ((AutoCrystallModule)obj).entries75.size();

        for (int i2 = i - 1; i2 >= 0; i2--) {
            Object obj5 = ((AutoCrystallModule)obj3).entries75.get(i2);
            AutoCrystallModule.BorrowedSlot borrowedSlot = (AutoCrystallModule.BorrowedSlot)obj5;
            Inventory inventory = ((LocalPlayer)((AutoCrystallModule)obj3).state197).getInventory();
            int i3 = AutoCrystallModule.BorrowedSlot.readSource(borrowedSlot);
            ItemStack item = inventory.getItem(i3);
            Inventory inventory2 = ((LocalPlayer)((AutoCrystallModule)obj3).state197).getInventory();
            int i4 = AutoCrystallModule.BorrowedSlot.readHotbar(borrowedSlot);
            ItemStack item2 = inventory2.getItem(i4);
            ItemStack stack = AutoCrystallModule.BorrowedSlot.readDisplaced(borrowedSlot);
            boolean flag = ItemStack.matches(item, stack);
            if (!flag) {
                boolean obj6 = evalCheck15(AutoCrystallModule.BorrowedSlot.readDisplaced(borrowedSlot));
                label36:
                if (obj6) {
                    if (!item.isEmpty()) {
                        ItemStack obj7 = AutoCrystallModule.BorrowedSlot.readDisplaced(borrowedSlot);
                        if (!ItemStack.isSameItemSameComponents(item, obj7)) {
                            flag = false;
                            break label36;
                        }
                    }

                    flag = true;
                }
            }

            if (flag) {
                if (!item2.isEmpty()) {
                    ItemStack obj8 = AutoCrystallModule.BorrowedSlot.readMaterial(borrowedSlot);
                    if (!ItemStack.isSameItemSameComponents(item2, obj8)) {
                        continue;
                    }
                }

                MultiPlayerGameMode gameMode = ((Minecraft)obj4).gameMode;
                int i5 = AutoCrystallModule.BorrowedSlot.readSource(borrowedSlot);
                int i6;
                if (i5 == 40) {
                    i6 = 45;
                } else {
                    i6 = AutoCrystallModule.BorrowedSlot.readSource(borrowedSlot);
                }

                int obj9 = AutoCrystallModule.BorrowedSlot.readHotbar(borrowedSlot);
                ContainerInput swap = ContainerInput.SWAP;
                Object obj10 = ((AutoCrystallModule)obj3).state197;
                gameMode.handleContainerInput(0, i6, obj9, swap, (Player)obj10);
            }
        }
        }

    private static boolean lmb_borrowedHotbar_0(int i, AutoCrystallModule.BorrowedSlot var1_arg) {
        Object obj = var1_arg;
        int i2 = AutoCrystallModule.BorrowedSlot.readHotbar((AutoCrystallModule.BorrowedSlot)obj);
        return i2 == i;
        }

    private void lmb_prepareMaterials_1(List var1_arg, LocalPlayer var2_arg, Minecraft var3_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        Object obj3 = var2_arg;
        Object obj4 = var3_arg;
        Object obj5 = obj;
        Object obj6 = obj3;
        Object obj7 = obj4;

        for (Object obj8 : (List)obj2) {
            Item obj9 = (Item)obj8;
            int i = calcNum119(obj5, obj6, obj9);
            if (!((LocalPlayer)obj6).getOffhandItem().is(obj9) && i >= 9) {
                int obj10 = calcNum4(obj5, obj6);
                if (obj10 >= 0) {
                    ItemStack obj11 = ((LocalPlayer)obj6).getInventory().getItem(obj10).copy();
                    ItemStack stack = ((LocalPlayer)obj6).getInventory().getItem(i).copy();
                    AutoCrystallModule.BorrowedSlot borrowedSlot = new AutoCrystallModule.BorrowedSlot(i, obj10, obj11, stack);
                    MultiPlayerGameMode gameMode = ((Minecraft)obj7).gameMode;
                    ContainerInput swap = ContainerInput.SWAP;
                    gameMode.handleContainerInput(0, i, obj10, swap, (Player)obj6);
                    ((AutoCrystallModule)obj5).entries75.add(borrowedSlot);
                }
            }
        }
        }

    private boolean lmb_prepareMaterials_0(LocalPlayer var1_arg, Item var2_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        Object obj3 = var2_arg;
        return !((LocalPlayer)obj2).getOffhandItem().is((Item)obj3) && calcNum119(obj, obj2, obj3) >= 9;
        }

    private static void lmb_prepareDetonation_1(Minecraft var0_arg, int i, int i2, LocalPlayer var3_arg) {
        Object obj = var0_arg;
        Object obj2 = var3_arg;
        MultiPlayerGameMode gameMode = ((Minecraft)obj).gameMode;
        ContainerInput swap = ContainerInput.SWAP;
        gameMode.handleContainerInput(0, i, i2, swap, (Player)obj2);
        }

    private static void lmb_prepareDetonation_0(Minecraft var0_arg, int i, LocalPlayer var2_arg) {
        Object obj = var0_arg;
        Object obj2 = var2_arg;
        MultiPlayerGameMode gameMode = ((Minecraft)obj).gameMode;
        ContainerInput swap = ContainerInput.SWAP;
        gameMode.handleContainerInput(0, 45, i, swap, (Player)obj2);
        }

    private static void lmb_prepareItem_0(Minecraft var0_arg, int i, int i2, LocalPlayer var3_arg) {
        Object obj = var0_arg;
        Object obj2 = var3_arg;
        MultiPlayerGameMode gameMode = ((Minecraft)obj).gameMode;
        ContainerInput swap = ContainerInput.SWAP;
        gameMode.handleContainerInput(0, i, i2, swap, (Player)obj2);
        }

    private static boolean lmb_aimsAtPlan_0(AutoCrystallModule.ActionPlan var0_arg, Entity var1_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        EndCrystal endCrystal = AutoCrystallModule.ActionPlan.readCrystal2((AutoCrystallModule.ActionPlan)obj);
        return obj2 != endCrystal && ((Entity)obj2).isPickable() && !((Entity)obj2).isSpectator();
        }

    private static boolean lmb_nearbyLoot_0(DamageSource var0_arg, ItemEntity var1_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        return runStep347(obj2) && ((ItemEntity)obj2).getItem().canBeHurtBy((DamageSource)obj);
        }

    private static Boolean lmb_shieldBlock_0(DamageSource var0_arg, HolderSet var1_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        Holder holder = ((DamageSource)obj).typeHolder();
        return (Boolean)(((HolderSet)obj2).contains(holder));
        }

    private static boolean lmb_canPlaceObsidian_0(Entity var0_arg) {
        Object obj = var0_arg;
        return !((Entity)obj).isRemoved() && !((Entity)obj).isSpectator() && ((Entity)obj).blocksBuilding;
        }

    private static boolean lmb_canOccupyCrystal_0(Entity var0_arg, Entity var1_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        return obj2 != obj && !((Entity)obj2).isRemoved() && !((Entity)obj2).isSpectator();
        }

    private static boolean lmb_findBreakPlan_0(EndCrystal var0_arg) {
        Object obj = var0_arg;
        return ((EndCrystal)obj).isAlive() && !((EndCrystal)obj).isRemoved();
        }

    private static double lmb_findTarget_1(LocalPlayer var0_arg, Player var1_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        return runStep325(obj, obj2);
        }

    private boolean lmb_findTarget_0(Minecraft var1_arg, LocalPlayer var2_arg, double d, AbstractClientPlayer var5_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        Object obj3 = var2_arg;
        Object obj4 = var5_arg;
        return FriendsManager.evalCheck114(obj, obj2, obj3, obj4, d);
        }

    private static boolean lmb_onExplosion_1(ClientLevel var0_arg, Integer var1_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        int i = (Integer)obj2;
        boolean flag = ((ClientLevel)obj).getEntity(i) instanceof ItemEntity;
        return !flag;
        }

    private static boolean lmb_onExplosion_0(DamageSource var0_arg, ItemEntity var1_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        return !((ItemEntity)obj2).isRemoved() && ((ItemEntity)obj2).getItem().canBeHurtBy((DamageSource)obj);
        }

    private static double lmb_growImpatient_1(LocalPlayer var0_arg, Player var1_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        return runStep325(obj, obj2);
        }

    private boolean lmb_growImpatient_0(Player var1_arg, Minecraft var2_arg, LocalPlayer var3_arg, double d, AbstractClientPlayer var6_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        Object obj3 = var2_arg;
        Object obj4 = var3_arg;
        Object obj5 = var6_arg;
        return obj5 != obj2 && FriendsManager.evalCheck114(obj, obj3, obj4, obj5, d);
        }

    private static Predicate<AbstractClientPlayer> resolvePredicate41(AutoCrystallModule autoCrystallModule, Player player, Minecraft mc, LocalPlayer player2, double d) {
        return makeReturn110(autoCrystallModule, player, mc, player2, d);
    }

    private static ToDoubleFunction resolveToDoubleFunction11(LocalPlayer player) {
        return makeReturn111(player);
    }

    private static ToIntFunction resolveToIntFunction5() {
        return ((ToIntFunction)((_p0) -> ((Player)_p0).getId()));
    }

    private static Predicate<ItemEntity> resolvePredicate163(DamageSource damageSource) {
        return makeReturn112(damageSource);
    }

    private static Predicate<Integer> resolvePredicate14(ClientLevel level) {
        return makeReturn113(level);
    }

    private static Predicate<AbstractClientPlayer> resolvePredicate110(AutoCrystallModule autoCrystallModule, Minecraft mc, LocalPlayer player, double d) {
        return makeReturn114(autoCrystallModule, mc, player, d);
    }

    private static ToDoubleFunction resolveToDoubleFunction33(LocalPlayer player) {
        return makeReturn115(player);
    }

    private static ToIntFunction resolveToIntFunction14() {
        return ((ToIntFunction)((_p0) -> ((Player)_p0).getId()));
    }

    private static Predicate<EndCrystal> resolvePredicate5() {
        return ((Predicate)((_p0) -> AutoCrystallModule.readValue360((EndCrystal)_p0)));
    }

    private static ToDoubleFunction resolveToDoubleFunction29() {
        return ((ToDoubleFunction)((_p0) -> ((AutoCrystallModule.Candidate)_p0).bound()));
    }

    private static ToDoubleFunction resolveToDoubleFunction31() {
        return ((ToDoubleFunction)((_p0) -> ((AutoCrystallModule.Candidate)_p0).bound()));
    }

    private static Predicate<Entity> resolvePredicate21(Entity entity) {
        return makeReturn116(entity);
    }

    private static Predicate<Entity> resolvePredicate115() {
        return ((Predicate)((_p0) -> AutoCrystallModule.readValue362((Entity)_p0)));
    }

    private static Function<HolderSet, Boolean> resolveFunction59(DamageSource damageSource) {
        return makeReturn117(damageSource);
    }

    private static Predicate<ItemEntity> resolvePredicate173(DamageSource damageSource) {
        return makeReturn118(damageSource);
    }

    private static Predicate<Entity> resolvePredicate54(AutoCrystallModule.ActionPlan actionPlan) {
        return makeReturn119(actionPlan);
    }

    private static Runnable resolveRunnable74(Minecraft mc, int i, int i2, LocalPlayer player) {
        return makeReturn120(mc, i, i2, player);
    }

    private static Runnable resolveRunnable83(Minecraft mc, int i, LocalPlayer player) {
        return makeReturn121(mc, i, player);
    }

    private static Runnable resolveRunnable224(Minecraft mc, int i, int i2, LocalPlayer player) {
        return makeReturn122(mc, i, i2, player);
    }

    private static Predicate<Item> resolvePredicate152(AutoCrystallModule autoCrystallModule, LocalPlayer player) {
        return makeReturn123(autoCrystallModule, player);
    }

    private static Runnable resolveRunnable257(AutoCrystallModule autoCrystallModule, List list, LocalPlayer player, Minecraft mc) {
        return makeReturn124(autoCrystallModule, list, player, mc);
    }

    private static Predicate<AutoCrystallModule.BorrowedSlot> resolvePredicate68(int i) {
        return makeReturn125(i);
    }

    private static Runnable resolveRunnable210(AutoCrystallModule autoCrystallModule, Minecraft mc) {
        return makeReturn126(autoCrystallModule, mc);
    }

    private static Predicate<EndCrystal> resolvePredicate229() {
        return ((Predicate)((_p0) -> AutoCrystallModule.readValue368((EndCrystal)_p0)));
    }

    private static Predicate<Integer> resolvePredicate76(int i) {
        return makeReturn127(i);
    }

    private static BiFunction<Integer, Integer, Integer> resolveBiFunction8() {
        return ((BiFunction)((_p0, _p1) -> new Integer(Math.max(((Integer)_p0).intValue(), ((Integer)_p1).intValue()))));
    }

    private static Predicate<AutoCrystallModule.PendingBlast> resolvePredicate108(LocalPlayer player, int i) {
        return makeReturn128(player, i);
    }

    private static Predicate<EndCrystal> resolvePredicate139(int i) {
        return makeReturn129(i);
    }

    public static void onDisableImpl(Object instance) {
        execStep11(instance);
        execStep492(instance);
    }

    public static void tickImpl(Object instance, Object obj) {
        Object obj2 = ((AutoCrystallModule)instance).state197;
        LocalPlayer player = ((Minecraft)obj).player;
        if (obj2 == player) {
            Object obj3 = ((AutoCrystallModule)instance).state198;
            ClientLevel level = ((Minecraft)obj).level;
            if (obj3 == level) {
                Object obj4 = ((AutoCrystallModule)instance).state197;
                if (!runStep323(instance, obj, obj4)) {
                    execStep11(instance);
                }

                return;
            }
        }

        execStep183(instance);
    }

    public static boolean runStep329(Object obj, Object obj2) {
        if (!runStep83(obj)) {
            return false;
        }

        Object obj3 = ((AutoCrystallModule)obj).state197;
        LocalPlayer player = ((Minecraft)obj2).player;
        if (obj3 != player) {
            return false;
        }

        Object obj4 = ((AutoCrystallModule)obj).state198;
        ClientLevel level = ((Minecraft)obj2).level;
        if (obj4 != level) {
            return false;
        }

        Object obj5 = ((AutoCrystallModule)obj).state197;
        return runStep323(obj, obj2, obj5);
    }

    public static float runStep357(Object obj, Object obj2) {
        return PlayerInputOverride.originalPitchImpl(((AutoCrystallModule)obj).playerInputOverride1, obj2);
    }

    public static float runStep135(Object obj, Object obj2) {
        return PlayerInputOverride.originalYawImpl(((AutoCrystallModule)obj).playerInputOverride1, obj2);
    }

    public static boolean runStep83(Object obj) {
        if (!((AutoCrystallModule)obj).isEnabled()) {
            return false;
        } else if (!((AutoCrystallModule)obj).enabled163) {
            return false;
        } else {
            return ((AutoCrystallModule)obj).state201 != null ? true : ((AutoCrystallModule)obj).state200 != null;
        }
    }

    public static boolean runStep42(Object obj, Object obj2) {
        return PlayerInputOverride.runStep189(((AutoCrystallModule)obj).playerInputOverride1, obj2);
    }

    public static boolean runStep347(Object obj) {
        ItemStack item = ((ItemEntity)obj).getItem();
        if (((ItemEntity)obj).isRemoved()) {
            return false;
        }

        if (item.isEmpty()) {
            return false;
        }

        if (item.isDamageableItem()) {
            return true;
        }

        Item totemOfUndying = Items.TOTEM_OF_UNDYING;
        if (item.is(totemOfUndying)) {
            return true;
        }

        Item enchantedGoldenApple = Items.ENCHANTED_GOLDEN_APPLE;
        if (item.is(enchantedGoldenApple)) {
            return true;
        }

        if (item.isEnchanted()) {
            return true;
        }

        DataComponentType customName = DataComponents.CUSTOM_NAME;
        if (item.has(customName)) {
            return true;
        }

        Rarity rarity = item.getRarity();
        Rarity common = Rarity.COMMON;
        if (rarity != common) {
            return true;
        }

        Item item2 = item.getItem();
        boolean flag = item2 instanceof BlockItem;
        return !flag ? false : ((BlockItem)item2).getBlock() instanceof ShulkerBoxBlock;
    }

    public static void execStep567(Object obj, Object obj2, Object obj3, float f, float f2) {
        if (((Minecraft)obj2).player == obj3 && ((Minecraft)obj2).level != null) {
            label15: {
                if (((AutoCrystallModule)obj).state197 == obj3) {
                    Object obj4 = ((AutoCrystallModule)obj).state198;
                    ClientLevel level = ((Minecraft)obj2).level;
                    if (obj4 == level) {
                        break label15;
                    }
                }

                execStep183(obj);
                ((AutoCrystallModule)obj).state197 = obj3;
                ClientLevel level2 = ((Minecraft)obj2).level;
                ((AutoCrystallModule)obj).state198 = level2;
            }

            ((AutoCrystallModule)obj).ratio1033 = f;
            ((AutoCrystallModule)obj).ratio1034 = f2;
            ((AutoCrystallModule)obj).enabled164 = true;
        }
    }

    public static void execStep2(Object obj, Object obj2, Object obj3) {
        Object obj4 = obj;
        Object obj5 = obj2;
        Object obj6 = obj3;
        if (((Minecraft)obj2).gameMode != null && ((AutoCrystallModule)obj).state210 != null && ((AutoCrystallModule)obj).state209 != null) {
            Object obj7 = ((AutoCrystallModule)obj).state198;
            Object obj8 = ((AutoCrystallModule)obj).state209;
            if (!((ClientLevel)obj7).getBlockState((BlockPos)obj8).isAir()) {
                Object obj9 = ((AutoCrystallModule)obj).state210;
                if (evalCheck299(obj, obj2, obj3, obj9) && ((AutoCrystallModule)obj).enabled164) {
                    Vec3 eyePosition = ((LocalPlayer)obj3).getEyePosition();
                    float f = ((AutoCrystallModule)obj).ratio1034;
                    float f2 = ((AutoCrystallModule)obj).ratio1033;
                    Vec3 vec = Entity.calculateViewVector(f, f2);
                    double d = ((LocalPlayer)obj3).blockInteractionRange();
                    Vec3 vec2 = vec.scale(d);
                    Vec3 vec3 = eyePosition.add(vec2);
                    Object obj10 = ((AutoCrystallModule)obj).state198;
                    Block outline = Block.OUTLINE;
                    Fluid none = Fluid.NONE;
                    ClipContext clipContext = new ClipContext(eyePosition, vec3, outline, none, (Entity)obj3);
                    BlockHitResult blockHitResult = ((ClientLevel)obj10).clip(clipContext);
                    Type type = blockHitResult.getType();
                    Type block = Type.BLOCK;
                    if (type == block) {
                        BlockPos blockPos = blockHitResult.getBlockPos();
                        Object obj11 = ((AutoCrystallModule)obj).state209;
                        if (blockPos.equals(obj11)) {
                            PlayerInputOverride obj12 = ((AutoCrystallModule)obj).playerInputOverride1;
                            float f3 = ((AutoCrystallModule)obj).ratio1033;
                            float f4 = ((AutoCrystallModule)obj).ratio1034;
                            PlayerInputOverride.execStep128(obj12, obj3, f3, f4, false);

                            try {
                                MultiPlayerGameMode gameMode = ((Minecraft)obj5).gameMode;
                                Object obj13 = ((AutoCrystallModule)obj4).state209;
                                Direction direction = blockHitResult.getDirection();
                                if (gameMode.continueDestroyBlock((BlockPos)obj13, direction)) {
                                    InteractionHand mainHand = InteractionHand.MAIN_HAND;
                                    SwingAnimation attackAnimation = ((LocalPlayer)obj6).getMainHandItem().getAttackAnimation();
                                    ((LocalPlayer)obj6).swing(mainHand, attackAnimation, false);
                                    ClientPacketListener connection = ((LocalPlayer)obj6).connection;
                                    ServerboundPunchPacket instance = ServerboundPunchPacket.INSTANCE;
                                    connection.send(instance);
                                }
                            } catch (Throwable failure) {
                                PlayerInputOverride.restoreRotationImpl(((AutoCrystallModule)obj).playerInputOverride1);
                                throw Exceptions.rethrow(failure);
                            }

                            PlayerInputOverride.restoreRotationImpl(((AutoCrystallModule)obj).playerInputOverride1);
                            return;
                        }
                    }

                    return;
                }

                return;
            }
        }


    }

    public static void execStep3(Object obj, Object obj2) {
        PlayerInputOverride obj3 = ((AutoCrystallModule)obj).playerInputOverride1;
        float f = ((AutoCrystallModule)obj).ratio1027;
        float f2 = ((AutoCrystallModule)obj).ratio1028;
        PlayerInputOverride.execStep128(obj3, obj2, f, f2, true);
        ((AutoCrystallModule)obj).enabled165 = true;
    }

    public static void execStep11(Object obj) {
        PlayerInputOverride.restoreRotationImpl(((AutoCrystallModule)obj).playerInputOverride1);
        ((AutoCrystallModule)obj).state200 = null;
        ((AutoCrystallModule)obj).state201 = null;
        ((AutoCrystallModule)obj).enabled163 = false;
        ((AutoCrystallModule)obj).ratio1032 = 0.0F;
        ((AutoCrystallModule)obj).ratio1031 = 0.0F;
    }

    public static int calcNum4(Object obj, Object obj2) {
        Object obj3 = obj;
        Object obj4 = obj2;

        for (int i = 0; i < 9; i++) {
            if (((LocalPlayer)obj4).getInventory().getItem(i).isEmpty()) {
                return i;
            }
        }

        for (int i2 = 0; i2 < 9; i2++) {
            if (!evalCheck302(obj3, i2) && !evalCheck15(((LocalPlayer)obj4).getInventory().getItem(i2))) {
                return i2;
            }
        }

        for (int i3 = 0; i3 < 9; i3++) {
            if (!evalCheck302(obj3, i3)) {
                return i3;
            }
        }

        return -1;
    }

    public static boolean evalCheck15(Object obj) {
        Item endCrystal = Items.END_CRYSTAL;
        if (((ItemStack)obj).is(endCrystal)) {
            return true;
        }

        Item obsidian = Items.OBSIDIAN;
        if (((ItemStack)obj).is(obsidian)) {
            return true;
        }

        Item respawnAnchor = Items.RESPAWN_ANCHOR;
        if (((ItemStack)obj).is(respawnAnchor)) {
            return true;
        }

        Item glowstone = Items.GLOWSTONE;
        return ((ItemStack)obj).is(glowstone);
    }

    public static Object resolveObject128(Object obj, Object obj2) {
        AABB boundingBox = ((Player)obj2).getBoundingBox();
        Object obj3 = resolveObject523(((LocalPlayer)obj).getEyePosition(), boundingBox);
        Vec3 center = boundingBox.getCenter();
        return ((Vec3)obj3).lerp(center, 0.5);
    }

    public static boolean evalCheck78(Object obj, Object obj2, Object obj3, float f, float f2) {
        AutoCrystallModule.Action obj4 = AutoCrystallModule.ActionPlan.readAction((AutoCrystallModule.ActionPlan)obj3);
        AutoCrystallModule.Action action = AutoCrystallModule.Action.BREAK;
        if (obj4 != action) {
            Object obj5 = AutoCrystallModule.ActionPlan.resolveObject730(obj, obj2, obj3, f, f2);
            return obj5 != null;
        }

        Vec3 eyePosition = ((LocalPlayer)obj2).getEyePosition();
        Object breakDistanceValue = ((AutoCrystallModule)obj).breakDistanceSetting.getValue();
        double d = ((Integer)breakDistanceValue).intValue() / 10.0;
        double d2 = ((LocalPlayer)obj2).entityInteractionRange();
        double d3 = Math.min(d, d2);
        Vec3 vec = Entity.calculateViewVector(f2, f).scale(d3);
        Vec3 vec2 = eyePosition.add(vec);
        Object obj6 = ((AutoCrystallModule)obj).state198;
        Block outline = Block.OUTLINE;
        Fluid none = Fluid.NONE;
        ClipContext clipContext = new ClipContext(eyePosition, vec2, outline, none, (Entity)obj2);
        BlockHitResult blockHitResult = ((ClientLevel)obj6).clip(clipContext);
        boolean flag = AutoCrystallModule.ActionPlan.readCrystal2((AutoCrystallModule.ActionPlan)obj3).getBoundingBox().contains(eyePosition);
        Optional opt;
        if (flag) {
            opt = Optional.of(eyePosition);
        } else {
            opt = AutoCrystallModule.ActionPlan.readCrystal2((AutoCrystallModule.ActionPlan)obj3).getBoundingBox().clip(eyePosition, vec2);
        }

        if (opt.isEmpty()) {
            return false;
        }

        Object throughWallsValue = ((AutoCrystallModule)obj).throughWallsSetting.getValue();
        if ((Boolean)throughWallsValue) {
            return true;
        }

        Object obj7 = opt.get();
        Vec3 vec3 = (Vec3)obj7;
        double d4 = eyePosition.distanceToSqr(vec3);
        Type type = blockHitResult.getType();
        Type block = Type.BLOCK;
        if (type == block) {
            Vec3 location = blockHitResult.getLocation();
            double d5 = eyePosition.distanceToSqr(location);
            int i = d5 != d4 ? (!Double.isNaN(d5) && !Double.isNaN(d4) ? Double.compare(d5, d4) : 1) : 0;
            if (i < 0) {
                return false;
            }
        }

        Object obj8 = ((AutoCrystallModule)obj).state198;
        AABB boundingBox = ((LocalPlayer)obj2).getBoundingBox();
        Vec3 vec4 = vec2.subtract(eyePosition);
        AABB box = boundingBox.expandTowards(vec4).inflate(1.0);
        Predicate pred = resolvePredicate54((AutoCrystallModule.ActionPlan)obj3);

        for (Object obj9 : ((ClientLevel)obj8).getEntities((Entity)obj2, box, pred)) {
            Entity obj10 = (Entity)obj9;
            boolean flag2 = obj10.getBoundingBox().contains(eyePosition);
            Optional opt2;
            if (flag2) {
                opt2 = Optional.of(eyePosition);
            } else {
                opt2 = obj10.getBoundingBox().clip(eyePosition, vec2);
            }

            if (opt2.isPresent()) {
                Object obj11 = opt2.get();
                Vec3 vec5 = (Vec3)obj11;
                double d6 = eyePosition.distanceToSqr(vec5);
                int i2 = d6 != d4 ? (!Double.isNaN(d6) && !Double.isNaN(d4) ? Double.compare(d6, d4) : 1) : 0;
                if (i2 < 0) {
                    return false;
                }
            }
        }

        return true;
    }

    public static void execStep183(Object obj) {
        PlayerInputOverride.resetImpl(((AutoCrystallModule)obj).playerInputOverride1);
        ((AutoCrystallModule)obj).enabled165 = false;
        execStep11(obj);
        ((AutoCrystallModule)obj).enabled164 = false;
        ((AutoCrystallModule)obj).entries75.clear();
        ((AutoCrystallModule)obj).count481 = -1;
        ((AutoCrystallModule)obj).count480 = -1;
        ((AutoCrystallModule)obj).state209 = null;
        ((AutoCrystallModule)obj).state210 = null;
        ((AutoCrystallModule)obj).arrayDeque7.clear();
        ((AutoCrystallModule)obj).table70.clear();
        execStep492(obj);
        ((AutoCrystallModule)obj).state204 = null;
        ((AutoCrystallModule)obj).state208 = null;
        ((AutoCrystallModule)obj).count455 = 0;
        ((AutoCrystallModule)obj).count452 = -1;
        ((AutoCrystallModule)obj).count454 = 0;
        ((AutoCrystallModule)obj).stamp140 = 0L;
        ((AutoCrystallModule)obj).stamp139 = 0L;
        ((AutoCrystallModule)obj).count466 = -1;
        ((AutoCrystallModule)obj).count464 = -1;
        ((AutoCrystallModule)obj).enabled162 = false;
        ((AutoCrystallModule)obj).entries73.clear();
        ((AutoCrystallModule)obj).table69.clear();
        ((AutoCrystallModule)obj).state197 = null;
        ((AutoCrystallModule)obj).state198 = null;
    }

    public static void execStep248(Object obj, Object obj2, Object obj3, Object obj4) {
        Object obj5 = obj2;
        Object obj6 = obj3;
        Object obj7 = obj4;
        long l = System.nanoTime();
        AutoCrystallModule.Action action = AutoCrystallModule.ActionPlan.readAction((AutoCrystallModule.ActionPlan)obj4);
        AutoCrystallModule.Action action2 = AutoCrystallModule.Action.BREAK;
        if (action == action2) {
            long obj8 = ((AutoCrystallModule)obj).stamp140;
            Object breakDelayValue = ((AutoCrystallModule)obj).breakDelaySetting.getValue();
            int i = (Integer)breakDelayValue;
            if (evalCheck199(obj, obj8, i, l)) {
                PlayerInputOverride obj9 = ((AutoCrystallModule)obj).playerInputOverride1;
                float f = ((AutoCrystallModule)obj).ratio1033;
                float f2 = ((AutoCrystallModule)obj).ratio1034;
                PlayerInputOverride.execStep128(obj9, obj3, f, f2, false);

                try {
                    MultiPlayerGameMode gameMode = ((Minecraft)obj5).gameMode;
                    EndCrystal endCrystal = AutoCrystallModule.ActionPlan.readCrystal2((AutoCrystallModule.ActionPlan)obj7);
                    gameMode.attack((Player)obj6, endCrystal);
                    InteractionHand mainHand = InteractionHand.MAIN_HAND;
                    SwingAnimation attackAnimation = ((LocalPlayer)obj6).getMainHandItem().getAttackAnimation();
                    ((LocalPlayer)obj6).swing(mainHand, attackAnimation, false);
                    ClientPacketListener connection = ((LocalPlayer)obj6).connection;
                    ServerboundPunchPacket instance = ServerboundPunchPacket.INSTANCE;
                    connection.send(instance);
                } catch (Throwable failure) {
                    PlayerInputOverride.restoreRotationImpl(((AutoCrystallModule)obj).playerInputOverride1);
                    throw Exceptions.rethrow(failure);
                }

                PlayerInputOverride.restoreRotationImpl(((AutoCrystallModule)obj).playerInputOverride1);
                ((AutoCrystallModule)obj).stamp140 = l;
                int id = AutoCrystallModule.ActionPlan.readCrystal2((AutoCrystallModule.ActionPlan)obj4).getId();
                ((AutoCrystallModule)obj).count452 = id;
                int tickCount = ((LocalPlayer)obj3).tickCount;
                ((AutoCrystallModule)obj).count453 = tickCount;
                if (((AutoCrystallModule)obj).state203 != null) {
                    Object obj10 = ((AutoCrystallModule.CrystalChain)((AutoCrystallModule)obj).state203).state196;
                    EndCrystal endCrystal2 = AutoCrystallModule.ActionPlan.readCrystal2((AutoCrystallModule.ActionPlan)obj4);
                    if (obj10 == endCrystal2) {
                        Object obj11 = ((AutoCrystallModule)obj).state203;
                        int i2 = ((LocalPlayer)obj3).tickCount + 3;
                        ((AutoCrystallModule.CrystalChain)obj11).count427 = i2;
                    }
                }

                execStep830(obj, obj3, obj4);
                List list = ((AutoCrystallModule)obj).entries73;
                Vec3 vec = AutoCrystallModule.ActionPlan.readCrystal2((AutoCrystallModule.ActionPlan)obj4).position();
                int tickCount2 = ((LocalPlayer)obj3).tickCount;
                AutoCrystallModule.PendingBlast pendingBlast = new AutoCrystallModule.PendingBlast(vec, 6.0, tickCount2);
                list.add(pendingBlast);
            }
        } else {
            long obj12 = ((AutoCrystallModule)obj).stamp139;
            Object placeDelayValue = ((AutoCrystallModule)obj).placeDelaySetting.getValue();
            int i3 = (Integer)placeDelayValue;
            if (evalCheck199(obj, obj12, i3, l) && ((AutoCrystallModule)obj).state202 == null) {
                float obj13 = ((AutoCrystallModule)obj).ratio1033;
                float f3 = ((AutoCrystallModule)obj).ratio1034;
                Object obj14 = AutoCrystallModule.ActionPlan.resolveObject730(obj, obj3, obj4, obj13, f3);
                if (obj14 == null) {
                    return;
                }

                AutoCrystallModule.Action obj15 = AutoCrystallModule.ActionPlan.readAction((AutoCrystallModule.ActionPlan)obj4);
                AutoCrystallModule.Action detonate = AutoCrystallModule.Action.DETONATE;
                boolean flag;
                if (obj15 == detonate) {
                    flag = evalCheck303(obj, obj2, obj3, obj14);
                } else {
                    Object obj16 = resolveObject647(AutoCrystallModule.ActionPlan.readAction((AutoCrystallModule.ActionPlan)obj4));
                    flag = evalCheck23(obj, obj2, obj3, obj16, obj14);
                }

                execStep485(obj, obj3);
                if (!flag) {
                    return;
                }

                int obj17 = calcNum139(obj);
                Object obj18 = ((AutoCrystallModule)obj).state208;
                int i4;
                if (obj18 == null) {
                    i4 = -1;
                } else {
                    i4 = ((EndCrystal)((AutoCrystallModule)obj).state208).getId();
                }

                BlockPos obj19 = AutoCrystallModule.ActionPlan.readBase((AutoCrystallModule.ActionPlan)obj4);
                AutoCrystallModule.Action action3 = AutoCrystallModule.ActionPlan.readAction((AutoCrystallModule.ActionPlan)obj4);
                int tickCount3 = ((LocalPlayer)obj3).tickCount;
                AutoCrystallModule.PendingPlacement pendingPlacement = new AutoCrystallModule.PendingPlacement(obj19, action3, obj17, tickCount3);
                ((AutoCrystallModule)obj).state202 = pendingPlacement;
                Object obj20 = ((AutoCrystallModule)obj).state202;
                ((AutoCrystallModule.PendingPlacement)obj20).count436 = i4;
                int i5 = AutoCrystallModule.ActionPlan.readAction((AutoCrystallModule.ActionPlan)obj4).ordinal();
                switch (i5) {
                    case 0:
                        BlockPos obj23 = AutoCrystallModule.ActionPlan.readBase((AutoCrystallModule.ActionPlan)obj4);
                        ((AutoCrystallModule)obj).state204 = obj23;
                        ((AutoCrystallModule)obj).enabled160 = true;
                        ((AutoCrystallModule)obj).count470 = obj17;
                        break;
                    case 1:
                        BlockPos obj24 = AutoCrystallModule.ActionPlan.readBase((AutoCrystallModule.ActionPlan)obj4);
                        ((AutoCrystallModule)obj).state204 = obj24;
                        ((AutoCrystallModule)obj).enabled160 = false;
                        BlockPos pos = AutoCrystallModule.ActionPlan.readBase((AutoCrystallModule.ActionPlan)obj4);
                        int tickCount4 = ((LocalPlayer)obj3).tickCount;
                        AutoCrystallModule.CrystalChain crystalChain = new AutoCrystallModule.CrystalChain(pos, obj17, tickCount4);
                        ((AutoCrystallModule)obj).state203 = crystalChain;
                        Object obj25 = ((AutoCrystallModule)obj).state203;
                        ((AutoCrystallModule.CrystalChain)obj25).count430 = i4;
                    case 2:
                    default:
                        break;
                    case 3:
                        BlockPos obj21 = AutoCrystallModule.ActionPlan.readBase((AutoCrystallModule.ActionPlan)obj4);
                        ((AutoCrystallModule)obj).state205 = obj21;
                        Object obj22 = ((AutoCrystallModule)obj).state199;
                        int i6;
                        if (obj22 == null) {
                            i6 = -1;
                        } else {
                            i6 = ((Player)((AutoCrystallModule)obj).state199).getId();
                        }

                        ((AutoCrystallModule)obj).count447 = i6;
                        ((AutoCrystallModule)obj).count448 = -1;
                        ((AutoCrystallModule)obj).count474 = 0;
                        ((AutoCrystallModule)obj).count469 = obj17;
                        ((AutoCrystallModule)obj).count472 = -1;
                        ((AutoCrystallModule)obj).count471 = -1;
                        break;
                    case 4:
                        ((AutoCrystallModule)obj).count471 = obj17;
                        break;
                    case 5:
                        execStep830(obj, obj3, obj4);
                        ((AutoCrystallModule)obj).count472 = obj17;
                        int tickCount5 = ((LocalPlayer)obj3).tickCount;
                        ((AutoCrystallModule)obj).count473 = tickCount5;
                        List list2 = ((AutoCrystallModule)obj).entries73;
                        Vec3 vec2 = Vec3.atCenterOf(AutoCrystallModule.ActionPlan.readBase((AutoCrystallModule.ActionPlan)obj4));
                        int tickCount6 = ((LocalPlayer)obj3).tickCount;
                        AutoCrystallModule.PendingBlast pendingBlast2 = new AutoCrystallModule.PendingBlast(vec2, 5.0, tickCount6);
                        list2.add(pendingBlast2);
                }

                ((AutoCrystallModule)obj).stamp139 = l;
                return;
            }
        }


    }

    public static boolean evalCheck153(Object obj) {
        return ((AutoCrystallModule)obj).state203 != null || ((AutoCrystallModule)obj).state205 != null;
    }

    public static void execStep364(Object obj, Object obj2) {
        execStep105(obj, obj2);
        int i = calcNum79(obj);
        int i2 = 2 * i + 10;
        List list = ((AutoCrystallModule)obj).entries73;
        Predicate pred = resolvePredicate108((LocalPlayer)obj2, i2);
        list.removeIf(pred);
        execStep375(obj, obj2);
        if (((AutoCrystallModule)obj).count452 >= 0) {
            Object obj3 = ((AutoCrystallModule)obj).state198;
            int i3 = ((AutoCrystallModule)obj).count452;
            if (((ClientLevel)obj3).getEntity(i3) == null) {
                ((AutoCrystallModule)obj).count452 = -1;
            }
        }

        if (((AutoCrystallModule)obj).state202 != null) {
            int tickCount = ((LocalPlayer)obj2).tickCount;
            int i4 = ((AutoCrystallModule.PendingPlacement)((AutoCrystallModule)obj).state202).count434;
            int i5 = tickCount - i4;
            int i6 = ModuleRegistry.calcNum103(obj) + 2;
            int i7 = Math.min(30, i6);
            boolean flag = i5 >= i7;
            AutoCrystallModule.Action action = ((AutoCrystallModule.PendingPlacement)((AutoCrystallModule)obj).state202).action1;
            AutoCrystallModule.Action obsidian = AutoCrystallModule.Action.OBSIDIAN;
            if (action == obsidian) {
                if (flag) {
                    Object obj4 = ((AutoCrystallModule)obj).state198;
                    BlockPos pos = ((AutoCrystallModule.PendingPlacement)((AutoCrystallModule)obj).state202).blockPos6;
                    if (!evalCheck399(((ClientLevel)obj4).getBlockState(pos))) {
                        BlockPos obj5 = ((AutoCrystallModule.PendingPlacement)((AutoCrystallModule)obj).state202).blockPos6;
                        int tickCount2 = ((LocalPlayer)obj2).tickCount;
                        execStep52(obj, obj5, tickCount2);
                    }
                }

                Object obj6 = ((AutoCrystallModule)obj).state198;
                BlockPos pos2 = ((AutoCrystallModule.PendingPlacement)((AutoCrystallModule)obj).state202).blockPos6;
                if (!evalCheck399(((ClientLevel)obj6).getBlockState(pos2))
                    && !((AutoCrystallModule.PendingPlacement)((AutoCrystallModule)obj).state202).enabled159
                    && !flag) {
                    return;
                }

                ((AutoCrystallModule)obj).state202 = null;
            } else if (AutoCrystallModule.Action.evalCheck228(((AutoCrystallModule.PendingPlacement)((AutoCrystallModule)obj).state202).action1)) {
                Object obj7 = ((AutoCrystallModule)obj).state198;
                BlockPos pos3 = ((AutoCrystallModule.PendingPlacement)((AutoCrystallModule)obj).state202).blockPos6;
                BlockState blockState = ((ClientLevel)obj7).getBlockState(pos3);
                net.minecraft.world.level.block.Block respawnAnchor = Blocks.RESPAWN_ANCHOR;
                boolean flag2 = blockState.is(respawnAnchor);
                int i8 = ((AutoCrystallModule.PendingPlacement)((AutoCrystallModule)obj).state202).action1.ordinal();

                if (!(switch (i8) {
                    case 3 -> flag2;
                    case 4 -> {
                        if (flag2) {
                            IntegerProperty charge = RespawnAnchorBlock.CHARGE;
                            Comparable comparable = blockState.getValue(charge);
                            if ((Integer)comparable > 0) {
                                yield true;
                            }
                        }

                        yield false;
                    }
                    case 5 -> !flag2;
                    default -> false;
                }) && !flag) {
                    if (!((AutoCrystallModule.PendingPlacement)((AutoCrystallModule)obj).state202).enabled159) {
                        return;
                    }

                    int tickCount3 = ((LocalPlayer)obj2).tickCount;
                    int i9 = ((AutoCrystallModule.PendingPlacement)((AutoCrystallModule)obj).state202).count435;
                    if (tickCount3 - i9 < 2) {
                        return;
                    }
                }

                ((AutoCrystallModule)obj).state202 = null;
            } else {
                BlockPos obj8 = ((AutoCrystallModule.PendingPlacement)((AutoCrystallModule)obj).state202).blockPos6;
                AABB box = new AABB(obj8).move(0.0, 1.0, 0.0).inflate(0.1, 1.0, 0.1);
                int i10 = ((AutoCrystallModule.PendingPlacement)((AutoCrystallModule)obj).state202).count436;
                Object obj9 = ((AutoCrystallModule)obj).state198;
                Class<EndCrystal> clazz = EndCrystal.class;
                Predicate pred2 = resolvePredicate139(i10);
                List entitiesOfClass = ((ClientLevel)obj9).getEntitiesOfClass(clazz, box, pred2);
                boolean empty = entitiesOfClass.isEmpty();
                boolean flag3 = !empty;
                if (flag && !flag3) {
                    BlockPos obj10 = ((AutoCrystallModule.PendingPlacement)((AutoCrystallModule)obj).state202).blockPos6;
                    int tickCount4 = ((LocalPlayer)obj2).tickCount;
                    execStep52(obj, obj10, tickCount4);
                }

                if (!flag3 && !flag) {
                    Object obj11 = ((AutoCrystallModule)obj).state198;
                    BlockPos pos4 = ((AutoCrystallModule.PendingPlacement)((AutoCrystallModule)obj).state202).blockPos6;
                    if (evalCheck399(((ClientLevel)obj11).getBlockState(pos4))) {
                        if (!((AutoCrystallModule.PendingPlacement)((AutoCrystallModule)obj).state202).enabled159) {
                            return;
                        }

                        int tickCount5 = ((LocalPlayer)obj2).tickCount;
                        int i11 = ((AutoCrystallModule.PendingPlacement)((AutoCrystallModule)obj).state202).count435;
                        if (tickCount5 - i11 < 2) {
                            return;
                        }
                    }
                }

                ((AutoCrystallModule)obj).state202 = null;
            }
        }
    }

    public static boolean evalCheck168(Object obj, Object obj2, Object obj3, Object obj4) {
        Vec3 eyePosition = ((LocalPlayer)obj3).getEyePosition();
        Block collider = Block.COLLIDER;
        Fluid none = Fluid.NONE;
        ClipContext clipContext = new ClipContext(eyePosition, (Vec3)obj4, collider, none, (Entity)obj3);
        Type type = ((ClientLevel)obj2).clip(clipContext).getType();
        Type miss = Type.MISS;
        return type == miss;
    }

    public static boolean evalCheck198(Object obj, Object obj2, Object obj3) {
        Object obj4 = obj3;
        Object obj5 = ((AutoCrystallModule)obj).state205;
        BlockState state;
        if (obj5 == null) {
            state = Blocks.AIR.defaultBlockState();
        } else {
            Object obj6 = ((AutoCrystallModule)obj).state198;
            Object obj7 = ((AutoCrystallModule)obj).state205;
            state = ((ClientLevel)obj6).getBlockState((BlockPos)obj7);
        }

        net.minecraft.world.level.block.Block respawnAnchor = Blocks.RESPAWN_ANCHOR;
        if (state.is(respawnAnchor)) {
            IntegerProperty charge = RespawnAnchorBlock.CHARGE;
            Comparable comparable = state.getValue(charge);
            if ((Integer)comparable == 4) {
                return true;
            }
        }

        ItemStack offhandItem = ((LocalPlayer)obj3).getOffhandItem();
        Item glowstone = Items.GLOWSTONE;
        if (offhandItem.is(glowstone)) {
            int obj8 = -1;

            for (int i = 0; i < 9; i++) {
                ItemStack item = ((LocalPlayer)obj4).getInventory().getItem(i);
                Item glowstone2 = Items.GLOWSTONE;
                if (!item.is(glowstone2)) {
                    obj8 = i;
                    break;
                }
            }

            if (obj8 < 0) {
                for (int i2 = 9; i2 < 36; i2++) {
                    ItemStack item2 = ((LocalPlayer)obj4).getInventory().getItem(i2);
                    Item glowstone3 = Items.GLOWSTONE;
                    if (!item2.is(glowstone3)) {
                        Item item3 = item2.getItem();
                        evalCheck299(obj, obj2, obj4, item3);
                        return false;
                    }
                }

                return false;
            }

            if (((AutoCrystallModule)obj).count480 < 0) {
                int selectedSlot = ((LocalPlayer)obj4).getInventory().getSelectedSlot();
                ((AutoCrystallModule)obj).count480 = selectedSlot;
            }

            ItemStack obj9 = ((LocalPlayer)obj4).getInventory().getItem(obj8).copy();
            ItemStack stack = ((LocalPlayer)obj4).getOffhandItem().copy();
            AutoCrystallModule.BorrowedSlot borrowedSlot = new AutoCrystallModule.BorrowedSlot(40, obj8, obj9, stack);
            Runnable task = resolveRunnable83((Minecraft)obj2, obj8, (LocalPlayer)obj4);
            if (!evalCheck298(obj, obj2, task)) {
                return false;
            }

            ((AutoCrystallModule)obj).entries75.add(borrowedSlot);
        }

        ModuleRegistry instance = ModuleRegistry.INSTANCE;
        Class<InventoryMoveModule> clazz = InventoryMoveModule.class;
        InventoryMoveModule inventoryMoveModule = (InventoryMoveModule)instance.getByClass(clazz);
        if (inventoryMoveModule != null && InventoryMoveModule.runStep384(inventoryMoveModule)) {
            return false;
        }

        ItemStack mainHandItem = ((LocalPlayer)obj4).getMainHandItem();
        Item glowstone4 = Items.GLOWSTONE;
        if (!mainHandItem.is(glowstone4)) {
            return true;
        }

        int obj10 = -1;

        for (int i3 = 0; i3 < 9; i3++) {
            ItemStack item4 = ((LocalPlayer)obj4).getInventory().getItem(i3);
            Item glowstone5 = Items.GLOWSTONE;
            if (!item4.is(glowstone5)) {
                obj10 = i3;
                break;
            }
        }

        if (obj10 < 0) {
            int obj11 = -1;
            int i4 = 9;

            while (true) {
                if (i4 < 36) {
                    ItemStack item5 = ((LocalPlayer)obj4).getInventory().getItem(i4);
                    Item glowstone6 = Items.GLOWSTONE;
                    if (item5.is(glowstone6)) {
                        i4++;
                        continue;
                    }

                    obj11 = i4;
                }

                obj10 = calcNum4(obj, obj4);
                if (obj11 < 0 || obj10 < 0) {
                    return false;
                }

                ItemStack obj12 = ((LocalPlayer)obj4).getInventory().getItem(obj10).copy();
                ItemStack stack2 = ((LocalPlayer)obj4).getInventory().getItem(obj11).copy();
                AutoCrystallModule.BorrowedSlot borrowedSlot2 = new AutoCrystallModule.BorrowedSlot(obj11, obj10, obj12, stack2);
                Runnable task2 = resolveRunnable224((Minecraft)obj2, obj11, obj10, (LocalPlayer)obj4);
                if (!evalCheck298(obj, obj2, task2)) {
                    return false;
                }

                ((AutoCrystallModule)obj).entries75.add(borrowedSlot2);
                if (inventoryMoveModule != null && InventoryMoveModule.runStep384(inventoryMoveModule)) {
                    return false;
                }
                break;
            }
        }

        if (((AutoCrystallModule)obj).count480 < 0) {
            int selectedSlot2 = ((LocalPlayer)obj4).getInventory().getSelectedSlot();
            ((AutoCrystallModule)obj).count480 = selectedSlot2;
        }

        ((LocalPlayer)obj4).getInventory().setSelectedSlot(obj10);
        ((AutoCrystallModule)obj).count481 = obj10;
        return true;
    }

    public static boolean evalCheck199(Object obj, long l, int i, long l2) {
        if (Long.compare(l, 0L) == 0) {
            return true;
        }

        long obj2 = l2 - l;
        long l3 = i * 1000000L;
        return Long.compare(obj2, l3) >= 0;
    }

    public static void execStep492(Object obj) {
        ((AutoCrystallModule)obj).state202 = null;
        ((AutoCrystallModule)obj).state203 = null;
        ((AutoCrystallModule)obj).state205 = null;
        ((AutoCrystallModule)obj).count447 = -1;
        ((AutoCrystallModule)obj).count448 = -1;
        ((AutoCrystallModule)obj).state206 = null;
        ((AutoCrystallModule)obj).count449 = -1;
        ((AutoCrystallModule)obj).count450 = 0;
        ((AutoCrystallModule)obj).state207 = null;
        ((AutoCrystallModule)obj).count451 = -1;
        ((AutoCrystallModule)obj).table67.clear();
        ((AutoCrystallModule)obj).enabled160 = false;
        ((AutoCrystallModule)obj).count456 = -1;
        ((AutoCrystallModule)obj).coord49 = 16.0;
        ((AutoCrystallModule)obj).count458 = -1;
        int minValue = Integer.MIN_VALUE;
        ((AutoCrystallModule)obj).count462 = minValue;
        ((AutoCrystallModule)obj).table68.clear();
        ((AutoCrystallModule)obj).count470 = -1;
        ((AutoCrystallModule)obj).count469 = -1;
        ((AutoCrystallModule)obj).count472 = -1;
        ((AutoCrystallModule)obj).count471 = -1;
        ((AutoCrystallModule)obj).count475 = 0;
        ((AutoCrystallModule)obj).count474 = 0;
        ((AutoCrystallModule)obj).count476 = 0;
        ((AutoCrystallModule)obj).count467 = 0;
        ((AutoCrystallModule)obj).count468 = 0;
        int minValue2 = Integer.MIN_VALUE;
        ((AutoCrystallModule)obj).count477 = minValue2;
        List list = List.of();
        ((AutoCrystallModule)obj).entries74 = list;
        ((AutoCrystallModule)obj).state199 = null;
    }

    public static boolean evalCheck232(Object obj, Object obj2) {
        Vec3 obj3 = ((EndCrystal)obj).position();
        Object obj4 = resolveObject695(obj2);
        double d = obj3.distanceToSqr((Vec3)obj4);
        int i = d != 1.0E-6 ? (!Double.isNaN(d) && !Double.isNaN(1.0E-6) ? Double.compare(d, 1.0E-6) : 1) : 0;
        return i < 0;
    }

    public static Object resolveObject421(Object obj, Object obj2, Object obj3) {
        Object targetDistanceValue = ((AutoCrystallModule)obj).targetDistanceSetting.getValue();
        double d = ((Integer)targetDistanceValue).intValue() / 10.0;
        Object obj4 = ((AutoCrystallModule)obj).state199;
        if (FriendsManager.evalCheck114(obj, obj2, obj3, obj4, d)) {
            return ((AutoCrystallModule)obj).state199;
        }

        Stream obj5 = ((Minecraft)obj2).level.players().stream();
        Predicate pred = resolvePredicate110((AutoCrystallModule)obj, (Minecraft)obj2, (LocalPlayer)obj3, d);
        Stream stream2 = obj5.filter(pred);
        Comparator comparator = Comparator.comparingDouble(resolveToDoubleFunction33((LocalPlayer)obj3));
        ToIntFunction toIntFunction = resolveToIntFunction14();
        Comparator comparator2 = comparator.thenComparingInt(toIntFunction);
        Object obj6 = stream2.min(comparator2).orElse(null);
        return (Player)obj6;
    }

    public static boolean evalCheck260(Object obj, Object obj2, Object obj3) {
        if (!BlockingDisableAttack.check87((LocalPlayer)obj2, (LivingEntity)obj3)) {
            return false;
        }

        ModuleRegistry instance = ModuleRegistry.INSTANCE;
        Class<AttackAuraModule> clazz = AttackAuraModule.class;
        AttackAuraModule attackAuraModule = (AttackAuraModule)instance.getByClass(clazz);
        if (attackAuraModule != null && attackAuraModule.isEnabled()) {
            Object obj4 = ((BooleanSetting)AttackAuraModule.resolveObject342(attackAuraModule)).getValue();
            if ((Boolean)obj4 && AttackAuraModule.resolveObject236(attackAuraModule) == obj3) {
                return false;
            }
        }

        double obj5 = ((LocalPlayer)obj2).entityInteractionRange();
        Vec3 eyePosition = ((LocalPlayer)obj2).getEyePosition();
        AABB boundingBox = ((Player)obj3).getBoundingBox();
        Object obj6 = resolveObject523(eyePosition, boundingBox);
        double d = eyePosition.distanceToSqr((Vec3)obj6);
        double d2 = obj5 * obj5;
        int i = d != d2 ? (!Double.isNaN(d) && !Double.isNaN(d2) ? Double.compare(d, d2) : 1) : 0;
        if (i > 0) {
            return false;
        }

        Object throughWallsValue = ((AutoCrystallModule)obj).throughWallsSetting.getValue();
        if ((Boolean)throughWallsValue) {
            return true;
        }

        Object obj7 = ((AutoCrystallModule)obj).state198;
        Object obj8 = resolveObject128(obj2, obj3);
        return evalCheck168(obj, obj7, obj2, obj8);
    }

    public static Object resolveObject470(Object obj, Object obj2, Object obj3, Object obj4) {
        execStep691(obj, obj3, obj4);
        if (((AutoCrystallModule)obj).state203 != null) {
            Object obj5 = resolveObject479(obj, obj3, obj4);
            if (obj5 != null) {
                return obj5;
            }

            Object obj6 = AutoCrystallModule.Hit.resolveObject583(obj, obj3, obj4);
            Object obj7 = ((AutoCrystallModule)obj).state203;
            if (obj6 == null && ((AutoCrystallModule.CrystalChain)obj7).state196 != null) {
                int tickCount = ((LocalPlayer)obj3).tickCount;
                int i = ((AutoCrystallModule.CrystalChain)obj7).count427;
                if (tickCount >= i) {
                    if (((AutoCrystallModule.CrystalChain)obj7).count429 < 0) {
                        int tickCount2 = ((LocalPlayer)obj3).tickCount;
                        ((AutoCrystallModule.CrystalChain)obj7).count429 = tickCount2;
                    } else {
                        int tickCount3 = ((LocalPlayer)obj3).tickCount;
                        int i2 = ((AutoCrystallModule.CrystalChain)obj7).count429;
                        if (tickCount3 - i2 >= 8) {
                            ((AutoCrystallModule)obj).state203 = null;
                            ((AutoCrystallModule)obj).count452 = -1;
                            return obj6;
                        }
                    }

                    return obj6;
                }
            }

            ((AutoCrystallModule.CrystalChain)obj7).count429 = -1;
            return obj6;
        } else {
            if (((AutoCrystallModule)obj).state205 != null) {
                Object autoAnchorValue = ((AutoCrystallModule)obj).autoAnchorSetting.getValue();
                if (!(Boolean)autoAnchorValue) {
                    ((AutoCrystallModule)obj).state205 = null;
                    ((AutoCrystallModule)obj).count447 = -1;
                    if (((AutoCrystallModule)obj).state202 != null
                        && AutoCrystallModule.Action.evalCheck228(((AutoCrystallModule.PendingPlacement)((AutoCrystallModule)obj).state202).action1)) {
                        ((AutoCrystallModule)obj).state202 = null;
                    }
                } else {
                    Object obj8 = ((AutoCrystallModule)obj).state205;
                    if (!evalCheck352(obj, obj8)) {
                        return null;
                    }

                    Object obj9 = ((AutoCrystallModule)obj).state198;
                    Object obj10 = ((AutoCrystallModule)obj).state205;
                    BlockState blockState = ((ClientLevel)obj9).getBlockState((BlockPos)obj10);
                    net.minecraft.world.level.block.Block respawnAnchor = Blocks.RESPAWN_ANCHOR;
                    if (blockState.is(respawnAnchor)) {
                        if (((AutoCrystallModule)obj).state202 != null) {
                            return null;
                        }

                        if (evalCheck389(obj, obj3)) {
                            return null;
                        }

                        Object obj11 = ((AutoCrystallModule)obj).state198;
                        Object obj12 = ((AutoCrystallModule)obj).state205;
                        Object obj13 = AutoCrystallModule.Hit.resolveObject478(obj, obj11, obj3, obj4, obj12, false);
                        if (obj13 != null && ((AutoCrystallModule)obj).enabled162) {
                            int obj14 = ((AutoCrystallModule)obj).count469;
                            int i3 = ((AutoCrystallModule)obj).count466;
                            if (obj14 > i3) {
                                return AutoCrystallModule.ActionPlan.resolveObject347(obj13);
                            }

                            int obj15 = ((AutoCrystallModule)obj).count471;
                            int i4 = ((AutoCrystallModule)obj).count466;
                            if (obj15 > i4) {
                                return AutoCrystallModule.ActionPlan.resolveObject347(obj13);
                            }
                        }

                        if (obj13 != null) {
                            AutoCrystallModule.Action obj16 = AutoCrystallModule.ActionPlan.readAction((AutoCrystallModule.ActionPlan)obj13);
                            AutoCrystallModule.Action detonate = AutoCrystallModule.Action.DETONATE;
                            if (obj16 == detonate && evalCheck44(obj, obj4, obj13)) {
                                Object obj17 = AutoCrystallModule.BreakPlan.resolveObject364(obj, obj3, obj4);
                                if (obj17 != null) {
                                    return obj17;
                                }
                            }
                        }

                        if (obj13 == null && ((AutoCrystallModule)obj).count448 >= 0) {
                            int tickCount4 = ((LocalPlayer)obj3).tickCount;
                            int i5 = ((AutoCrystallModule)obj).count448;
                            if (tickCount4 - i5 >= 40) {
                                ((AutoCrystallModule)obj).state205 = null;
                                ((AutoCrystallModule)obj).count447 = -1;
                                ((AutoCrystallModule)obj).count448 = -1;
                            }

                            return obj13;
                        }

                        int obj18;
                        if (obj13 != null) {
                            obj18 = -1;
                        } else {
                            obj18 = ((LocalPlayer)obj3).tickCount;
                        }

                        ((AutoCrystallModule)obj).count448 = obj18;
                        return obj13;
                    }

                    if (((AutoCrystallModule)obj).count472 >= 0) {
                        ((AutoCrystallModule)obj).count475 = 0;
                    }

                    ((AutoCrystallModule)obj).state205 = null;
                    ((AutoCrystallModule)obj).count447 = -1;
                    ((AutoCrystallModule)obj).count472 = -1;
                    ((AutoCrystallModule)obj).count471 = -1;
                }
            }

            if (obj4 == null) {
                return null;
            }

            Object obj19 = ((AutoCrystallModule)obj).state198;
            Object obj20 = AutoCrystallModule.BreakPlan.resolveObject265(obj, obj19, obj3, obj4);
            Object obj21;
            if (obj20 == null) {
                obj21 = null;
            } else {
                AutoCrystallModule.Action obj22 = AutoCrystallModule.Action.BREAK;
                EndCrystal endCrystal = AutoCrystallModule.BreakPlan.readCrystal((AutoCrystallModule.BreakPlan)obj20);
                Vec3 vec = AutoCrystallModule.BreakPlan.readPosition((AutoCrystallModule.BreakPlan)obj20);
                double d = AutoCrystallModule.BreakPlan.readScore((AutoCrystallModule.BreakPlan)obj20);
                double d2 = AutoCrystallModule.BreakPlan.readEnemyDamage((AutoCrystallModule.BreakPlan)obj20);
                double d3 = AutoCrystallModule.BreakPlan.readRawDamage((AutoCrystallModule.BreakPlan)obj20);
                boolean flag = AutoCrystallModule.BreakPlan.readHold((AutoCrystallModule.BreakPlan)obj20);
                obj21 = new AutoCrystallModule.ActionPlan(obj22, (BlockPos)null, (BlockHitResult)null, endCrystal, vec, d, d2, d3, flag);
            }

            if (((AutoCrystallModule)obj).state202 != null) {
                return obj21;
            }

            if (obj21 != null && AutoCrystallModule.ActionPlan.readHold2((AutoCrystallModule.ActionPlan)obj21)) {
                return obj21;
            }

            if (obj21 == null) {
                obj21 = resolveObject665(obj, obj3, obj4);
            }

            Object obj23 = resolveObject484(obj, obj3, obj4);
            if (!AutoCrystallModule.ActionPlan.evalCheck219(obj4, obj23, obj21) || obj21 != null && evalCheck44(obj, obj4, obj23)) {
                obj23 = obj21;
            }

            if (obj23 != null) {
                AutoCrystallModule.Action obj24 = AutoCrystallModule.ActionPlan.readAction((AutoCrystallModule.ActionPlan)obj23);
                AutoCrystallModule.Action action = AutoCrystallModule.Action.BREAK;
                if (obj24 != action && ((AutoCrystallModule)obj).enabled162) {
                    int obj25 = ((AutoCrystallModule)obj).count470;
                    int i6 = ((AutoCrystallModule)obj).count466;
                    if (obj25 > i6) {
                        return AutoCrystallModule.ActionPlan.resolveObject347(obj23);
                    }
                }
            }

            return obj23;
        }
    }

    public static int calcNum119(Object obj, Object obj2, Object obj3) {
        Object obj4 = obj2;
        Object obj5 = obj3;
        int selectedSlot = ((LocalPlayer)obj2).getInventory().getSelectedSlot();
        if (((LocalPlayer)obj2).getMainHandItem().is((Item)obj3)) {
            return selectedSlot;
        }

        for (int i = 0; i < 36; i++) {
            if (((LocalPlayer)obj4).getInventory().getItem(i).is((Item)obj5)) {
                return i;
            }
        }

        return -1;
    }

    public static void execStep654(Object obj, Object obj2, Object obj3, Object obj4) {
        if (obj4 != null && !evalCheck153(obj) && ((AutoCrystallModule)obj).state202 == null) {
            Item endCrystal = Items.END_CRYSTAL;
            if (evalCheck79(obj, obj3, endCrystal)) {
                int obj5 = ((AutoCrystallModule)obj).count455 + 1;
                ((AutoCrystallModule)obj).count455 = obj5;
                if (obj5 < 12) {
                    return;
                }

                ((AutoCrystallModule)obj).count455 = 0;
                Object targetDistanceValue = ((AutoCrystallModule)obj).targetDistanceSetting.getValue();
                double d = ((Integer)targetDistanceValue).intValue() / 10.0;
                Stream stream2 = ((Minecraft)obj2).level.players().stream();
                Predicate pred = resolvePredicate41((AutoCrystallModule)obj, (Player)obj4, (Minecraft)obj2, (LocalPlayer)obj3, d);
                Stream stream3 = stream2.filter(pred);
                Comparator comparator = Comparator.comparingDouble(resolveToDoubleFunction11((LocalPlayer)obj3));
                ToIntFunction toIntFunction = resolveToIntFunction5();
                Comparator comparator2 = comparator.thenComparingInt(toIntFunction);
                Object obj6 = stream3.min(comparator2).orElse(null);
                Player player = (Player)obj6;
                if (player == null) {
                    return;
                }

                ((AutoCrystallModule)obj).state199 = player;
                ((AutoCrystallModule)obj).count454 = 0;
                return;
            }
        }

        ((AutoCrystallModule)obj).count455 = 0;
    }

    public static boolean evalCheck299(Object obj, Object obj2, Object obj3, Object obj4) {
        if (((LocalPlayer)obj3).getMainHandItem().is((Item)obj4)) {
            return true;
        }

        if (((LocalPlayer)obj3).getOffhandItem().is((Item)obj4)) {
            return true;
        }

        int obj5 = calcNum119(obj, obj3, obj4);
        if (obj5 < 0) {
            return false;
        }

        if (((AutoCrystallModule)obj).count480 < 0) {
            int selectedSlot = ((LocalPlayer)obj3).getInventory().getSelectedSlot();
            ((AutoCrystallModule)obj).count480 = selectedSlot;
        }

        int obj6 = obj5;
        if (obj5 >= 9) {
            obj6 = calcNum4(obj, obj3);
            if (obj6 < 0) {
                return false;
            }

            ItemStack obj7 = ((LocalPlayer)obj3).getInventory().getItem(obj6).copy();
            ItemStack stack = ((LocalPlayer)obj3).getInventory().getItem(obj5).copy();
            AutoCrystallModule.BorrowedSlot borrowedSlot = new AutoCrystallModule.BorrowedSlot(obj5, obj6, obj7, stack);
            Runnable task = resolveRunnable74((Minecraft)obj2, obj5, obj6, (LocalPlayer)obj3);
            if (!evalCheck298(obj, obj2, task)) {
                return false;
            }

            ((AutoCrystallModule)obj).entries75.add(borrowedSlot);
        }

        ((LocalPlayer)obj3).getInventory().setSelectedSlot(obj6);
        ((AutoCrystallModule)obj).count481 = obj6;
        ModuleRegistry instance = ModuleRegistry.INSTANCE;
        Class<InventoryMoveModule> clazz = InventoryMoveModule.class;
        InventoryMoveModule inventoryMoveModule = (InventoryMoveModule)instance.getByClass(clazz);
        return inventoryMoveModule == null || !InventoryMoveModule.runStep384(inventoryMoveModule);
    }

    public static boolean evalCheck339(Object obj, Object obj2, Object obj3, float f, float f2) {
        Vec3 eyePosition = ((LocalPlayer)obj2).getEyePosition();
        Vec3 vec = Entity.calculateViewVector(f2, f);
        double d = ((LocalPlayer)obj2).entityInteractionRange();
        Vec3 vec2 = vec.scale(d);
        Vec3 vec3 = eyePosition.add(vec2);
        AABB boundingBox = ((Player)obj3).getBoundingBox();
        double pickRadius = ((Player)obj3).getPickRadius();
        AABB box = boundingBox.inflate(pickRadius);
        boolean flag = box.contains(eyePosition);
        Optional opt;
        if (flag) {
            opt = Optional.of(eyePosition);
        } else {
            opt = box.clip(eyePosition, vec3);
        }

        if (opt.isEmpty()) {
            return false;
        }

        Object throughWallsValue = ((AutoCrystallModule)obj).throughWallsSetting.getValue();
        if ((Boolean)throughWallsValue) {
            return true;
        }

        Object obj4 = ((AutoCrystallModule)obj).state198;
        Block outline = Block.OUTLINE;
        Fluid none = Fluid.NONE;
        ClipContext clipContext = new ClipContext(eyePosition, vec3, outline, none, (Entity)obj2);
        BlockHitResult blockHitResult = ((ClientLevel)obj4).clip(clipContext);
        Type type = blockHitResult.getType();
        Type miss = Type.MISS;
        if (type == miss) {
            return true;
        }

        Vec3 location = blockHitResult.getLocation();
        double d2 = eyePosition.distanceToSqr(location);
        Object obj5 = opt.get();
        Vec3 vec4 = (Vec3)obj5;
        double d3 = eyePosition.distanceToSqr(vec4);
        int i = d2 != d3 ? (!Double.isNaN(d2) && !Double.isNaN(d3) ? Double.compare(d2, d3) : -1) : 0;
        return i >= 0;
    }

    public static boolean runStep323(Object obj, Object obj2, Object obj3) {
        if (InteractionRotationState.hasInteractionRotation((Minecraft)obj2, (LocalPlayer)obj3)) {
            return false;
        } else if (!((AutoCrystallModule)obj).isEnabled() || obj3 == null) {
            return false;
        } else if (((Minecraft)obj2).level == null) {
            return false;
        } else if (((Minecraft)obj2).gameMode == null) {
            return false;
        } else {
            LocalPlayer player = ((Minecraft)obj2).player;
            if (obj3 != player) {
                return false;
            } else if (!((LocalPlayer)obj3).isAlive()) {
                return false;
            } else if (((LocalPlayer)obj3).isSpectator()) {
                return false;
            } else if (!((LocalPlayer)obj3).connection.hasClientLoaded()) {
                return false;
            } else if (!((LocalPlayer)obj3).connection.getConnection().isConnected()) {
                return false;
            } else if (((Minecraft)obj2).gameMode.isSpectator()) {
                return false;
            } else if (((Minecraft)obj2).gameMode.isDestroying()) {
                return false;
            } else if (((Minecraft)obj2).options.keyAttack.isDown()) {
                return false;
            } else if (((Minecraft)obj2).options.keyUse.isDown()) {
                return false;
            } else if (((LocalPlayer)obj3).isUsingItem()) {
                return false;
            } else if (((LocalPlayer)obj3).isHandsBusy()) {
                return false;
            } else {
                AbstractContainerMenu containerMenu = ((LocalPlayer)obj3).containerMenu;
                InventoryMenu inventoryMenu = ((LocalPlayer)obj3).inventoryMenu;
                if (containerMenu != inventoryMenu) {
                    return false;
                } else if (!((LocalPlayer)obj3).inventoryMenu.getCarried().isEmpty()) {
                    return false;
                } else if (((Minecraft)obj2).gui.screen() != null) {
                    return false;
                } else if (((Minecraft)obj2).gui.overlay() != null) {
                    return false;
                } else if (((Minecraft)obj2).getCameraEntity() != obj3) {
                    return false;
                } else {
                    return ((Minecraft)obj2).isPaused() ? false : ((Minecraft)obj2).isWindowActive();
                }
            }
        }
    }

    public static double runStep325(Object obj, Object obj2) {
        double obj3 = Math.sqrt(((LocalPlayer)obj).distanceToSqr((Entity)obj2));
        float health = ((Player)obj2).getHealth();
        float absorptionAmount = ((Player)obj2).getAbsorptionAmount();
        double d = (health + absorptionAmount) * 0.1;
        return obj3 + d;
    }

    public static float calcScalar119(Object obj, double d, Object obj2, Object obj3, Object obj4) {
        double obj5 = Math.sqrt(((ItemEntity)obj2).distanceToSqr((Vec3)obj)) / d;
        int i = obj5 != 1.0 ? (!Double.isNaN(obj5) && !Double.isNaN(1.0) ? Double.compare(obj5, 1.0) : -1) : 0;
        if (i > 0) {
            return 0.0F;
        }

        double obj6 = 1.0 - obj5;
        AABB boundingBox = ((ItemEntity)obj2).getBoundingBox();
        double d2 = calcScalar85(obj, obj2, boundingBox, obj3, obj4);
        double d3 = obj6 * d2;
        return (float)((d3 * d3 + d3) / 2.0 * 7.0 * d + 1.0);
    }

    public static boolean evalCheck360(Object obj, Object obj2, Object obj3) {
        Object obj4 = obj;
        Object obj5 = obj3;
        if (((AutoCrystallModule)obj).state209 == null) {
            Object selfDigValue = ((AutoCrystallModule)obj).selfDigSetting.getValue();
            if ((Boolean)selfDigValue) {
                int tickCount = ((LocalPlayer)obj3).tickCount;
                int i5 = ((AutoCrystallModule)obj).count479;
                if (tickCount >= i5
                    && ((Minecraft)obj2).gameMode != null
                    && ((Minecraft)obj2).gui.screen() == null
                    && ((LocalPlayer)obj3).onGround()
                    && !((LocalPlayer)obj3).isInWater()
                    && !((LocalPlayer)obj3).isInLava()
                    && !((LocalPlayer)obj3).isUsingItem()
                    && !((LocalPlayer)obj3).isSpectator()
                    && !((Minecraft)obj2).options.keyAttack.isDown()
                    && !((Minecraft)obj2).options.keyUse.isDown()) {
                    AbstractContainerMenu containerMenu = ((LocalPlayer)obj3).containerMenu;
                    InventoryMenu inventoryMenu = ((LocalPlayer)obj3).inventoryMenu;
                    if (containerMenu == inventoryMenu && !InteractionRotationState.hasInteractionRotation((Minecraft)obj2, (LocalPlayer)obj3)) {
                        Object obj12 = resolveObject421(obj, obj2, obj3);
                        if (obj12 != null && !evalCheck153(obj) && ((AutoCrystallModule)obj).state202 == null) {
                            Object obj13 = resolveObject507(obj, obj3);
                            if (!((List)obj13).isEmpty() && evalCheck155(obj, obj13)) {
                                HashMap obj14 = new HashMap();
                                int i6 = 0;

                                for (Object obj15 : (List)obj13) {
                                    BlockPos obj16 = (BlockPos)obj15;
                                    if (!((ClientLevel)((AutoCrystallModule)obj4).state198).getBlockState(obj16).isAir()) {
                                        Object obj17 = resolveObject651(obj4, obj5, obj16);
                                        if (obj17 == null) {
                                            return false;
                                        }

                                        Item obj18 = (Item)((Object[])obj17)[0];
                                        obj14.put(obj16, obj18);
                                        int i7 = (Integer)((Object[])obj17)[1];
                                        i6 += i7;
                                    }
                                }

                                if (!obj14.isEmpty() && i6 <= 40 && evalCheck326(obj4, obj5, obj12)) {
                                    ((AutoCrystallModule)obj4).arrayDeque7.clear();
                                    ((AutoCrystallModule)obj4).table70.clear();
                                    ((AutoCrystallModule)obj4).table70.putAll(obj14);

                                    for (Object obj19 : (List)obj13) {
                                        BlockPos obj20 = (BlockPos)obj19;
                                        if (obj14.containsKey(obj20)) {
                                            ((AutoCrystallModule)obj4).arrayDeque7.addLast(obj20);
                                        }
                                    }

                                    double y = ((LocalPlayer)obj5).getY();
                                    ((AutoCrystallModule)obj4).coord52 = y;
                                    int i8 = ((LocalPlayer)obj5).tickCount + i6 + 12;
                                    int i9 = ((List)obj13).size() * 2;
                                    int i10 = i8 + i9;
                                    ((AutoCrystallModule)obj4).count478 = i10;
                                    execStep678(obj4);
                                    Object obj21 = ((AutoCrystallModule)obj4).state209;
                                    Object obj22 = resolveObject430(obj5, obj21);
                                    execStep96(obj4, obj5, obj22);
                                    execStep3(obj4, obj5);
                                    return true;
                                }

                                return false;
                            }

                            return false;
                        }

                        return false;
                    }
                }
            }

            return false;
        } else {
            while (((AutoCrystallModule)obj4).state209 != null) {
                Object obj6 = ((AutoCrystallModule)obj4).state198;
                Object obj7 = ((AutoCrystallModule)obj4).state209;
                if (!((ClientLevel)obj6).getBlockState((BlockPos)obj7).isAir()) {
                    break;
                }

                execStep678(obj4);
            }

            boolean obj9;
            label144: {
                double y2 = ((LocalPlayer)obj3).getY();
                double d = ((AutoCrystallModule)obj4).coord52 - 0.6;
                int i = y2 != d ? (!Double.isNaN(y2) && !Double.isNaN(d) ? Double.compare(y2, d) : 1) : 0;
                boolean flag = i < 0;
                if (((AutoCrystallModule)obj4).state209 != null && !flag) {
                    int tickCount2 = ((LocalPlayer)obj3).tickCount;
                    int i2 = ((AutoCrystallModule)obj4).count478;
                    if (tickCount2 <= i2 && ((LocalPlayer)obj3).isAlive() && ((Minecraft)obj2).gui.screen() == null) {
                        double y3 = ((LocalPlayer)obj3).getY();
                        double d2 = ((AutoCrystallModule)obj4).coord52;
                        double d3 = Math.abs(y3 - d2);
                        int i3 = d3 != 1.2 ? (!Double.isNaN(d3) && !Double.isNaN(1.2) ? Double.compare(d3, 1.2) : -1) : 0;
                        if (i3 <= 0) {
                            Vec3 obj8 = ((LocalPlayer)obj3).position();
                            double d4 = ((BlockPos)((AutoCrystallModule)obj4).state209).getX() + 0.5;
                            double y4 = ((LocalPlayer)obj3).getY();
                            double d5 = ((BlockPos)((AutoCrystallModule)obj4).state209).getZ() + 0.5;
                            double d6 = obj8.distanceToSqr(d4, y4, d5);
                            int i4 = d6 != 2.0 ? (!Double.isNaN(d6) && !Double.isNaN(2.0) ? Double.compare(d6, 2.0) : -1) : 0;
                            if (i4 <= 0) {
                                obj9 = false;
                                break label144;
                            }
                        }
                    }
                }

                obj9 = true;
            }

            if (obj9) {
                execStep748(obj4, obj2, obj3);
                return false;
            } else {
                Object obj10 = ((AutoCrystallModule)obj4).state209;
                Object obj11 = resolveObject430(obj3, obj10);
                execStep96(obj4, obj3, obj11);
                execStep3(obj4, obj3);
                return true;
            }
        }
    }

    public static Object resolveObject647(Object obj) {
        int obj2 = ((AutoCrystallModule.Action)obj).ordinal();

        return switch (obj2) {
            case 0 -> Items.OBSIDIAN;
            case 1 -> Items.END_CRYSTAL;
            default -> {
                String obj3 = String.valueOf(obj);
                String str = ("No placement item for " + obj3);
                throw Exceptions.rethrow(new IllegalArgumentException(str));
            }
            case 3 -> Items.RESPAWN_ANCHOR;
            case 4 -> Items.GLOWSTONE;
        };


    }

    public static void execStep838(Object obj, Object obj2, Object obj3) {
        Vec3 deltaMovement = ((LocalPlayer)obj2).getDeltaMovement();
        Vec3 vec;
        if (!((LocalPlayer)obj2).onGround() && !((LocalPlayer)obj2).isInWater() && !((LocalPlayer)obj2).isInLava() && !((LocalPlayer)obj2).onClimbable()) {
            Vec3 eyePosition = ((LocalPlayer)obj2).getEyePosition();
            double d = deltaMovement.x * 0.91;
            double d2 = (deltaMovement.y - 0.08) * 0.98;
            double d3 = deltaMovement.z * 0.91;
            vec = eyePosition.add(d, d2, d3);
        } else {
            vec = ((LocalPlayer)obj2).getEyePosition();
        }

        deltaMovement = ((Vec3)obj3).subtract(vec);
        double z = deltaMovement.z;
        double x = deltaMovement.x;
        float f = (float)Math.toDegrees(Math.atan2(z, x)) - 90.0F;
        double y = deltaMovement.y;
        double x2 = deltaMovement.x;
        double x3 = deltaMovement.x;
        double d4 = x2 * x3;
        double z2 = deltaMovement.z;
        double z3 = deltaMovement.z;
        double d5 = z2 * z3;
        double d6 = Math.sqrt(d4 + d5);
        float f2 = (float)(-Math.toDegrees(Math.atan2(y, d6)));
        ((AutoCrystallModule)obj).ratio1035 = f;
        ((AutoCrystallModule)obj).ratio1036 = f2;
        if (!((AutoCrystallModule)obj).enabled163) {
            boolean obj4 = ((AutoCrystallModule)obj).enabled164;
            float f3;
            if (obj4) {
                f3 = ((AutoCrystallModule)obj).ratio1033;
            } else {
                f3 = ((LocalPlayerAccessor1)obj2).veylance$lastSentYaw();
            }

            ((AutoCrystallModule)obj).ratio1027 = f3;
            boolean flag = ((AutoCrystallModule)obj).enabled164;
            float f4;
            if (flag) {
                f4 = ((AutoCrystallModule)obj).ratio1034;
            } else {
                f4 = ((LocalPlayerAccessor1)obj2).veylance$lastSentPitch();
            }

            ((AutoCrystallModule)obj).ratio1028 = f4;
            ((AutoCrystallModule)obj).enabled163 = true;
        }

        float obj5 = ((AutoCrystallModule)obj).ratio1027;
        ((AutoCrystallModule)obj).ratio1029 = obj5;
        float f5 = ((AutoCrystallModule)obj).ratio1028;
        ((AutoCrystallModule)obj).ratio1030 = f5;
        Object rotationSpeedValue = ((AutoCrystallModule)obj).rotationSpeedSetting.getValue();
        float f6 = ((Integer)rotationSpeedValue).intValue() / 100.0F * 0.6F;
        float f7 = 0.4F + f6;
        Object rotationInertiaValue = ((AutoCrystallModule)obj).rotationInertiaSetting.getValue();
        float f8 = ((Integer)rotationInertiaValue).intValue() / 100.0F * 0.25F;
        float f9 = ((AutoCrystallModule)obj).ratio1031 * f8;
        float f10 = ((AutoCrystallModule)obj).ratio1027;
        float f11 = Mth.wrapDegrees(f - f10) * f7;
        float f12 = f9 + f11;
        ((AutoCrystallModule)obj).ratio1031 = f12;
        float f13 = ((AutoCrystallModule)obj).ratio1032 * f8;
        float f14 = ((AutoCrystallModule)obj).ratio1028;
        float f15 = (f2 - f14) * f7;
        float f16 = f13 + f15;
        ((AutoCrystallModule)obj).ratio1032 = f16;
        ThreadLocalRandom threadLocalRandom = ThreadLocalRandom.current();
        Object rotationShakeValue = ((AutoCrystallModule)obj).rotationShakeSetting.getValue();
        float f17 = ((Integer)rotationShakeValue).intValue() * 0.003F;
        float f18 = ((AutoCrystallModule)obj).ratio1031;
        float f19 = -140.0F;
        float f20 = Mth.clamp(f18, f19, 140.0F);
        float f21 = (float)threadLocalRandom.nextGaussian() * f17 * 0.6F;
        float f22 = f20 + f21;
        float f23 = ((AutoCrystallModule)obj).ratio1032;
        float f24 = -90.0F;
        float f25 = Mth.clamp(f23, f24, 90.0F);
        float f26 = (float)threadLocalRandom.nextGaussian() * f17 * 0.4F;
        float f27 = f25 + f26;
        float f28 = ((AutoCrystallModule)obj).ratio1027;
        float f29 = MouseRotationQuantizer.quantizeDelta(f22);
        float f30 = f28 + f29;
        ((AutoCrystallModule)obj).ratio1027 = f30;
        float f31 = ((AutoCrystallModule)obj).ratio1028;
        float f32 = MouseRotationQuantizer.quantizeDelta(f27);
        float f33 = f31 + f32;
        float f34 = -90.0F;
        float f35 = Mth.clamp(f33, f34, 90.0F);
        ((AutoCrystallModule)obj).ratio1028 = f35;
    }

    public static void execStep863(Object obj, Object obj2) {
        if (((AutoCrystallModule)obj).state197 != null) {
            Object obj3 = ((AutoCrystallModule)obj).state197;
            LocalPlayer player = ((Minecraft)obj2).player;
            if (obj3 == player) {
                Object obj4 = ((AutoCrystallModule)obj).state198;
                ClientLevel level = ((Minecraft)obj2).level;
                if (obj4 == level && ((Minecraft)obj2).gameMode != null && ((Minecraft)obj2).gui.screen() == null) {
                    AbstractContainerMenu containerMenu = ((LocalPlayer)((AutoCrystallModule)obj).state197).containerMenu;
                    InventoryMenu inventoryMenu = ((LocalPlayer)((AutoCrystallModule)obj).state197).inventoryMenu;
                    if (containerMenu == inventoryMenu
                        && ((LocalPlayer)((AutoCrystallModule)obj).state197).inventoryMenu.getCarried().isEmpty()
                        && !((LocalPlayer)((AutoCrystallModule)obj).state197).isDeadOrDying()) {
                        ModuleRegistry instance = ModuleRegistry.INSTANCE;
                        Class<InventoryMoveModule> clazz = InventoryMoveModule.class;
                        InventoryMoveModule inventoryMoveModule = (InventoryMoveModule)instance.getByClass(clazz);
                        if (inventoryMoveModule != null && InventoryMoveModule.runStep384(inventoryMoveModule)) {
                            return;
                        }

                        if (!((AutoCrystallModule)obj).entries75.isEmpty()) {
                            Runnable obj5 = resolveRunnable210((AutoCrystallModule)obj, (Minecraft)obj2);
                            if (!evalCheck298(obj, obj2, obj5)) {
                                return;
                            }

                            ((AutoCrystallModule)obj).entries75.clear();
                        }

                        if (((AutoCrystallModule)obj).count480 >= 0) {
                            int selectedSlot = ((LocalPlayer)((AutoCrystallModule)obj).state197).getInventory().getSelectedSlot();
                            int i = ((AutoCrystallModule)obj).count481;
                            if (selectedSlot == i) {
                                Inventory inventory = ((LocalPlayer)((AutoCrystallModule)obj).state197).getInventory();
                                int i2 = ((AutoCrystallModule)obj).count480;
                                inventory.setSelectedSlot(i2);
                            }
                        }

                        ((AutoCrystallModule)obj).count481 = -1;
                        ((AutoCrystallModule)obj).count480 = -1;
                        return;
                    }
                }
            }
        }
    }

    public static boolean evalCheck406(Object obj, Object obj2, Object obj3, Object obj4) {
        int obj5 = ((AutoCrystallModule.Action)obj4).ordinal();

        List list = switch (obj5) {
            case 0 -> {
                Item obsidian = Items.OBSIDIAN;
                Item endCrystal = Items.END_CRYSTAL;
                yield List.of(obsidian, endCrystal);
            }
            case 1 -> List.of(Items.END_CRYSTAL);
            default -> List.of();
            case 3 -> {
                Item respawnAnchor = Items.RESPAWN_ANCHOR;
                Item glowstone = Items.GLOWSTONE;
                yield List.of(respawnAnchor, glowstone);
            }
            case 4 -> List.of(Items.GLOWSTONE);
        };
        Stream stream2 = list.stream();
        Predicate pred = resolvePredicate152((AutoCrystallModule)obj, (LocalPlayer)obj3);
        if (!stream2.anyMatch(pred)) {
            return true;
        }

        if (((AutoCrystallModule)obj).count480 < 0) {
            int selectedSlot = ((LocalPlayer)obj3).getInventory().getSelectedSlot();
            ((AutoCrystallModule)obj).count480 = selectedSlot;
        }

        Runnable obj6 = resolveRunnable257((AutoCrystallModule)obj, list, (LocalPlayer)obj3, (Minecraft)obj2);
        if (!evalCheck298(obj, obj2, obj6)) {
            return false;
        }

        ModuleRegistry instance = ModuleRegistry.INSTANCE;
        Class<InventoryMoveModule> clazz = InventoryMoveModule.class;
        InventoryMoveModule inventoryMoveModule = (InventoryMoveModule)instance.getByClass(clazz);
        return inventoryMoveModule == null || !InventoryMoveModule.runStep384(inventoryMoveModule);
    }

    public static void execStep52(Object obj, Object obj2, int i) {
        execStep737(obj, obj2, i, 12);
    }

    public static boolean evalCheck23(Object obj, Object obj2, Object obj3, Object obj4, Object obj5) {
        Object obj6 = obj;
        Object obj7 = obj2;
        Object obj8 = obj3;
        Object obj9 = obj4;
        Object obj10 = obj5;
        boolean flag = ((LocalPlayer)obj3).getMainHandItem().is((Item)obj4);
        InteractionHand interactionHand;
        if (flag) {
            interactionHand = InteractionHand.MAIN_HAND;
        } else {
            interactionHand = InteractionHand.OFF_HAND;
        }

        if (!((LocalPlayer)obj3).getItemInHand(interactionHand).is((Item)obj4)) {
            return false;
        }

        PlayerInputOverride obj11 = ((AutoCrystallModule)obj).playerInputOverride1;
        float f = ((AutoCrystallModule)obj).ratio1033;
        float f2 = ((AutoCrystallModule)obj).ratio1034;
        PlayerInputOverride.execStep128(obj11, obj3, f, f2, false);

        boolean flag3;
        label60: {
            boolean obj12;
            try {
                if (((LocalPlayer)obj8).getItemInHand(interactionHand).is((Item)obj9)) {
                    int obj13 = calcNum139(obj6);
                    boolean flag2 = ((Minecraft)obj7).gameMode.useItemOn((LocalPlayer)obj8, interactionHand, (BlockHitResult)obj10).consumesAction();
                    boolean flag4;
                    if (flag2 || ((AutoCrystallModule)obj6).state208 != null && calcNum139(obj6) != obj13) {
                        flag3 = true;
                        flag4 = true;
                    } else {
                        flag3 = false;
                        flag4 = false;
                    }

                    if (flag4) {
                        SwingAnimation attackAnimation = ((LocalPlayer)obj8).getItemInHand(interactionHand).getAttackAnimation();
                        ((LocalPlayer)obj8).swing(interactionHand, attackAnimation, true);
                    }
                    break label60;
                }

                obj12 = false;
            } catch (Throwable failure) {
                PlayerInputOverride.restoreRotationImpl(((AutoCrystallModule)obj).playerInputOverride1);
                throw Exceptions.rethrow(failure);
            }

            PlayerInputOverride.restoreRotationImpl(((AutoCrystallModule)obj).playerInputOverride1);
            return obj12;
        }

        PlayerInputOverride.restoreRotationImpl(((AutoCrystallModule)obj).playerInputOverride1);
        return flag3;


    }

    public static void execStep96(Object obj, Object obj2, Object obj3) {
        Vec3 eyePosition = ((LocalPlayer)obj2).getEyePosition();
        Vec3 vec = ((Vec3)obj3).subtract(eyePosition);
        double x = vec.x;
        double x2 = vec.x;
        double d = x * x2;
        double z = vec.z;
        double z2 = vec.z;
        double d2 = z * z2;
        double d3 = Math.sqrt(d + d2);
        boolean flag = ((AutoCrystallModule)obj).enabled163;
        float f;
        if (flag) {
            f = ((AutoCrystallModule)obj).ratio1027;
        } else if (((AutoCrystallModule)obj).enabled164) {
            f = ((AutoCrystallModule)obj).ratio1033;
        } else {
            f = ((LocalPlayer)obj2).getYRot();
        }

        int obj4 = d3 != 0.05 ? (!Double.isNaN(d3) && !Double.isNaN(0.05) ? Double.compare(d3, 0.05) : 1) : 0;
        float f2;
        if (obj4 < 0) {
            f2 = f;
        } else {
            double z3 = vec.z;
            double x3 = vec.x;
            f2 = (float)Math.toDegrees(Math.atan2(z3, x3)) - 90.0F;
        }

        float obj5 = (float)(-Math.toDegrees(Math.atan2(vec.y, d3)));
        boolean flag2 = ((AutoCrystallModule)obj).enabled163;
        float f3;
        if (flag2) {
            f3 = ((AutoCrystallModule)obj).ratio1027;
        } else {
            f3 = f;
        }

        ((AutoCrystallModule)obj).ratio1029 = f3;
        boolean flag3 = ((AutoCrystallModule)obj).enabled163;
        float f4;
        if (flag3) {
            f4 = ((AutoCrystallModule)obj).ratio1028;
        } else {
            f4 = ((LocalPlayer)obj2).getXRot();
        }

        ((AutoCrystallModule)obj).ratio1030 = f4;
        float f5 = Mth.wrapDegrees(f2 - f);
        float f6 = f + f5;
        ((AutoCrystallModule)obj).ratio1027 = f6;
        float f7 = -90.0F;
        float f8 = Mth.clamp(obj5, f7, 90.0F);
        ((AutoCrystallModule)obj).ratio1028 = f8;
        float f9 = ((AutoCrystallModule)obj).ratio1027;
        ((AutoCrystallModule)obj).ratio1035 = f9;
        float f10 = ((AutoCrystallModule)obj).ratio1028;
        ((AutoCrystallModule)obj).ratio1036 = f10;
        ((AutoCrystallModule)obj).ratio1032 = 0.0F;
        ((AutoCrystallModule)obj).ratio1031 = 0.0F;
        ((AutoCrystallModule)obj).enabled163 = true;
    }

    public static boolean evalCheck44(Object obj, Object obj2, Object obj3) {
        Object protectLootValue = ((AutoCrystallModule)obj).protectLootSetting.getValue();
        if ((Boolean)protectLootValue && obj3 != null && obj2 != null) {
            double obj4 = AutoCrystallModule.ActionPlan.readEnemyDamage2((AutoCrystallModule.ActionPlan)obj3);
            return runStep387(obj2, obj4);
        } else {
            return false;
        }
    }

    public static void execStep105(Object obj, Object obj2) {
        Object obj3 = obj;
        execStep485(obj, obj2);
        int i = ((AutoCrystallModule)obj).count464;
        int i2 = ((AutoCrystallModule)obj).count466;
        if (i > i2) {
            int tickCount = ((LocalPlayer)obj2).tickCount;
            int i3 = ((AutoCrystallModule)obj).count465;
            int i4 = tickCount - i3;
            int i5 = ModuleRegistry.calcNum103(obj);
            if (i4 > i5) {
                ((AutoCrystallModule)obj).enabled161 = true;

                try {
                    Object obj4 = ((AutoCrystallModule)obj3).state198;
                    int i6 = ((AutoCrystallModule)obj3).count464;
                    ((ClientLevel)obj4).handleBlockChangedAck(i6);
                } catch (Throwable failure) {
                    ((AutoCrystallModule)obj).enabled161 = false;
                    throw Exceptions.rethrow(failure);
                }

                ((AutoCrystallModule)obj).enabled161 = false;
                int i7 = ((AutoCrystallModule)obj).count464;
                ((AutoCrystallModule)obj).count466 = i7;
                if (((AutoCrystallModule)obj).state202 != null) {
                    int obj5 = ((AutoCrystallModule.PendingPlacement)((AutoCrystallModule)obj).state202).count433;
                    int i8 = ((AutoCrystallModule)obj).count464;
                    if (obj5 <= i8) {
                        BlockPos obj6 = ((AutoCrystallModule.PendingPlacement)((AutoCrystallModule)obj).state202).blockPos6;
                        int tickCount2 = ((LocalPlayer)obj2).tickCount;
                        execStep737(obj, obj6, tickCount2, 40);
                        ((AutoCrystallModule)obj).state202 = null;
                    }
                }

                if (((AutoCrystallModule)obj).state203 != null && ((AutoCrystallModule.CrystalChain)((AutoCrystallModule)obj).state203).state196 == null) {
                    int obj7 = ((AutoCrystallModule.CrystalChain)((AutoCrystallModule)obj).state203).count424;
                    int i9 = ((AutoCrystallModule)obj).count464;
                    if (obj7 <= i9) {
                        BlockPos obj8 = ((AutoCrystallModule.CrystalChain)((AutoCrystallModule)obj).state203).blockPos1;
                        int tickCount3 = ((LocalPlayer)obj2).tickCount;
                        execStep737(obj, obj8, tickCount3, 40);
                        ((AutoCrystallModule)obj).state203 = null;
                    }
                }

                if (((AutoCrystallModule)obj).state205 != null) {
                    Object obj9 = ((AutoCrystallModule)obj).state198;
                    Object obj10 = ((AutoCrystallModule)obj).state205;
                    BlockState blockState = ((ClientLevel)obj9).getBlockState((BlockPos)obj10);
                    net.minecraft.world.level.block.Block respawnAnchor = Blocks.RESPAWN_ANCHOR;
                    if (!blockState.is(respawnAnchor)) {
                        Object obj11 = ((AutoCrystallModule)obj).state205;
                        int tickCount4 = ((LocalPlayer)obj2).tickCount;
                        execStep737(obj, obj11, tickCount4, 40);
                        ((AutoCrystallModule)obj).state205 = null;
                        ((AutoCrystallModule)obj).count447 = -1;
                        ((AutoCrystallModule)obj).count448 = -1;
                        ((AutoCrystallModule)obj).count472 = -1;
                        ((AutoCrystallModule)obj).count471 = -1;
                        int i10 = ((AutoCrystallModule)obj).count475 + 1;
                        ((AutoCrystallModule)obj).count475 = i10;
                        if (i10 >= 2) {
                            execStep60(obj, obj2);
                            ((AutoCrystallModule)obj).count475 = 0;
                        }
                    }
                }

                int obj12 = ((AutoCrystallModule)obj).count467 + 1;
                ((AutoCrystallModule)obj).count467 = obj12;
                if (obj12 >= 2 && ((AutoCrystallModule)obj).enabled162) {
                    int obj13 = ((LocalPlayer)obj2).tickCount + 20;
                    ((AutoCrystallModule)obj).count468 = obj13;
                }

                return;
            }
        }


    }

    public static boolean evalCheck79(Object obj, Object obj2, Object obj3) {
        return ((LocalPlayer)obj2).getOffhandItem().is((Item)obj3) || calcNum119(obj, obj2, obj3) >= 0;
    }

    public static SliderSetting readBreakDistanceSetting(AutoCrystallModule autoCrystallModule) {
        return autoCrystallModule.breakDistanceSetting;
    }

    public static Predicate readValue401() {
        return resolvePredicate5();
    }

    public static int readValue410(AutoCrystallModule autoCrystallModule) {
        return autoCrystallModule.count452;
    }

    public static int readValue414(AutoCrystallModule autoCrystallModule) {
        return autoCrystallModule.count453;
    }

    public static BooleanSetting readThroughWallsSetting(AutoCrystallModule autoCrystallModule) {
        return autoCrystallModule.throughWallsSetting;
    }

    public static boolean evalCheck155(Object obj, Object obj2) {
        Object obj3 = obj;
        Object obj4 = obj2;
        Iterator it = ((List)obj2).iterator();

        while (true) {
            if (!it.hasNext()) {
                return true;
            }

            Object obj5 = it.next();
            BlockPos pos = (BlockPos)obj5;
            BlockState blockState = ((ClientLevel)((AutoCrystallModule)obj3).state198).getBlockState(pos);
            if (!blockState.getFluidState().isEmpty()) {
                break;
            }

            if (!blockState.isAir()) {
                Object obj6 = ((AutoCrystallModule)obj3).state198;
                float destroySpeed = blockState.getDestroySpeed((BlockGetter)obj6, pos);
                int i = destroySpeed != 0.0F ? (!Float.isNaN(destroySpeed) && !Float.isNaN(0.0F) ? Float.compare(destroySpeed, 0.0F) : 1) : 0;
                if (i < 0) {
                    break;
                }
            }

            BlockPos obj7 = pos.below();
            BlockState blockState2 = ((ClientLevel)((AutoCrystallModule)obj3).state198).getBlockState(obj7);
            Object obj8 = ((AutoCrystallModule)obj3).state198;
            Direction up = Direction.UP;
            if (!blockState2.isFaceSturdy((BlockGetter)obj8, obj7, up)) {
                return false;
            }

            for (Object obj9 : Plane.HORIZONTAL) {
                Direction obj10 = (Direction)obj9;
                BlockPos pos2 = pos.relative(obj10);
                if (!((List)obj4).contains(pos2)) {
                    BlockState blockState3 = ((ClientLevel)((AutoCrystallModule)obj3).state198).getBlockState(pos2);
                    Object obj11 = ((AutoCrystallModule)obj3).state198;
                    if (!blockState3.isCollisionShapeFullBlock((BlockGetter)obj11, pos2)) {
                        return false;
                    }
                }
            }
        }

        return false;
    }

    public static void execStep375(Object obj, Object obj2) {
        Object obj3 = ((AutoCrystallModule)obj).state203;
        if (obj3 != null) {
            if (((AutoCrystallModule.CrystalChain)obj3).state196 != null && !((EndCrystal)((AutoCrystallModule.CrystalChain)obj3).state196).isRemoved()) {
                Object obj4 = ((AutoCrystallModule)obj).state198;
                int id = ((EndCrystal)((AutoCrystallModule.CrystalChain)obj3).state196).getId();
                Entity entity = ((ClientLevel)obj4).getEntity(id);
                Object obj5 = ((AutoCrystallModule.CrystalChain)obj3).state196;
                if (entity == obj5) {
                    ((AutoCrystallModule.CrystalChain)obj3).count428 = -1;
                    return;
                }
            }

            Object breakDistanceValue = ((AutoCrystallModule)obj).breakDistanceSetting.getValue();
            double d = ((Integer)breakDistanceValue).intValue() / 10.0 + 2.0;
            double d2 = Math.max(8.0, d);
            BlockPos pos = ((AutoCrystallModule.CrystalChain)obj3).blockPos1;
            if (evalCheck352(obj, pos)) {
                Vec3 eyePosition = ((LocalPlayer)obj2).getEyePosition();
                Object obj6 = resolveObject695(((AutoCrystallModule.CrystalChain)obj3).blockPos1);
                double d3 = eyePosition.distanceToSqr((Vec3)obj6);
                double d4 = d2 * d2;
                int i = d3 != d4 ? (!Double.isNaN(d3) && !Double.isNaN(d4) ? Double.compare(d3, d4) : -1) : 0;
                if (i <= 0) {
                    if (((AutoCrystallModule.CrystalChain)obj3).state196 != null
                        && ((EndCrystal)((AutoCrystallModule.CrystalChain)obj3).state196).isRemoved()
                        && !((AutoCrystallModule.CrystalChain)obj3).enabled158) {
                        ((AutoCrystallModule)obj).state203 = null;
                        return;
                    }

                    Object obj7 = ((AutoCrystallModule)obj).state198;
                    Class<EndCrystal> clazz = EndCrystal.class;
                    BlockPos pos2 = ((AutoCrystallModule.CrystalChain)obj3).blockPos1;
                    AABB box = new AABB(pos2).move(0.0, 1.0, 0.0).inflate(1.0);
                    Predicate pred = resolvePredicate229();
                    List entitiesOfClass = ((ClientLevel)obj7).getEntitiesOfClass(clazz, box, pred);
                    Iterator it = entitiesOfClass.iterator();

                    EndCrystal endCrystal;
                    while (true) {
                        if (!it.hasNext()) {
                            if (((AutoCrystallModule.CrystalChain)obj3).state196 == null
                                && ((AutoCrystallModule.CrystalChain)obj3).enabled157
                                && evalCheck13(obj, obj3, obj2)) {
                                return;
                            }

                            if (((AutoCrystallModule.CrystalChain)obj3).count428 < 0) {
                                int tickCount = ((LocalPlayer)obj2).tickCount;
                                ((AutoCrystallModule.CrystalChain)obj3).count428 = tickCount;
                            }

                            int tickCount2 = ((LocalPlayer)obj2).tickCount;
                            int i3 = ((AutoCrystallModule.CrystalChain)obj3).count428;
                            if (tickCount2 - i3 >= 10) {
                                if (((AutoCrystallModule.CrystalChain)obj3).state196 == null) {
                                    if (!((AutoCrystallModule.CrystalChain)obj3).enabled157) {
                                        return;
                                    }

                                    int tickCount3 = ((LocalPlayer)obj2).tickCount;
                                    int i4 = ((AutoCrystallModule.CrystalChain)obj3).count426;
                                    if (tickCount3 - i4 < 10) {
                                        return;
                                    }
                                }

                                ((AutoCrystallModule)obj).state203 = null;
                            }

                            return;
                        }

                        Object obj8 = it.next();
                        endCrystal = (EndCrystal)obj8;
                        int id2 = endCrystal.getId();
                        int i2 = ((AutoCrystallModule.CrystalChain)obj3).count430;
                        if (id2 != i2) {
                            BlockPos obj9 = ((AutoCrystallModule.CrystalChain)obj3).blockPos1;
                            if (evalCheck232(endCrystal, obj9)) {
                                if (((AutoCrystallModule.CrystalChain)obj3).state196 == null) {
                                    break;
                                }

                                UUID uuid = endCrystal.getUUID();
                                UUID uuid2 = ((EndCrystal)((AutoCrystallModule.CrystalChain)obj3).state196).getUUID();
                                if (uuid.equals(uuid2)) {
                                    break;
                                }
                            }
                        }
                    }

                    ((AutoCrystallModule.CrystalChain)obj3).state196 = endCrystal;
                    ((AutoCrystallModule.CrystalChain)obj3).enabled158 = false;
                    ((AutoCrystallModule.CrystalChain)obj3).count428 = -1;
                    return;
                }
            }

            ((AutoCrystallModule.CrystalChain)obj3).count428 = -1;
            if (((AutoCrystallModule.CrystalChain)obj3).state196 != null) {
                ((AutoCrystallModule.CrystalChain)obj3).enabled158 = true;
            }
        }
    }

    public static int calcNum79(Object obj) {
        Object obj2 = ((AutoCrystallModule)obj).state197;
        int i;
        if (obj2 == null) {
            i = 0;
        } else {
            i = ((LocalPlayer)((AutoCrystallModule)obj).state197).tickCount;
        }

        int obj3 = ((AutoCrystallModule)obj).count462;
        if (i == obj3) {
            return ((AutoCrystallModule)obj).count463;
        }

        ((AutoCrystallModule)obj).count462 = i;
        ClientPacketListener connection = Minecraft.getInstance().getConnection();
        PlayerInfo playerInfo;
        if (connection != null && ((AutoCrystallModule)obj).state197 != null) {
            UUID uuid = ((LocalPlayer)((AutoCrystallModule)obj).state197).getUUID();
            playerInfo = connection.getPlayerInfo(uuid);
        } else {
            playerInfo = null;
        }

        int obj4;
        if (playerInfo == null) {
            obj4 = 0;
        } else {
            obj4 = Mth.clamp(playerInfo.getLatency() / 50, 0, 10);
        }

        ((AutoCrystallModule)obj).count463 = obj4;
        return ((AutoCrystallModule)obj).count463;
    }

    public static Object readValue438(AutoCrystallModule autoCrystallModule) {
        return autoCrystallModule.state202;
    }

    public static Object readValue442(AutoCrystallModule autoCrystallModule) {
        return autoCrystallModule.state198;
    }

    public static void execStep485(Object obj, Object obj2) {
        int obj3 = calcNum139(obj);
        if (((AutoCrystallModule)obj).count464 < 0) {
            int obj4 = Math.max(((AutoCrystallModule)obj).count466, obj3);
            ((AutoCrystallModule)obj).count466 = obj4;
        }

        int obj5 = ((AutoCrystallModule)obj).count464;
        if (obj3 != obj5) {
            ((AutoCrystallModule)obj).count464 = obj3;
            int tickCount = ((LocalPlayer)obj2).tickCount;
            ((AutoCrystallModule)obj).count465 = tickCount;
        }
    }

    public static Object resolveObject430(Object obj, Object obj2) {
        double x = ((LocalPlayer)obj).getX();
        double d = ((BlockPos)obj2).getX() + 0.15;
        double d2 = ((BlockPos)obj2).getX() + 0.85;
        double d3 = Mth.clamp(x, d, d2);
        double z = ((LocalPlayer)obj).getZ();
        double d4 = ((BlockPos)obj2).getZ() + 0.15;
        double d5 = ((BlockPos)obj2).getZ() + 0.85;
        double d6 = Mth.clamp(z, d4, d5);
        double d7 = ((BlockPos)obj2).getY() + 1;
        return new Vec3(d3, d7, d6);
    }

    public static float calcScalar85(Object obj, Object obj2, Object obj3, Object obj4, Object obj5) {
        Object obj6 = obj;
        Object obj7 = obj2;
        Object obj8 = obj3;
        Object obj9 = obj5;
        double maxX = ((AABB)obj3).maxX;
        double minX = ((AABB)obj3).minX;
        double d = (maxX - minX) * 2.0 + 1.0;
        double d2 = 1.0 / d;
        double maxY = ((AABB)obj3).maxY;
        double minY = ((AABB)obj3).minY;
        double d3 = (maxY - minY) * 2.0 + 1.0;
        double d4 = 1.0 / d3;
        double maxZ = ((AABB)obj3).maxZ;
        double minZ = ((AABB)obj3).minZ;
        double d5 = (maxZ - minZ) * 2.0 + 1.0;
        double d6 = 1.0 / d5;
        int i = d2 != 0.0 ? (!Double.isNaN(d2) && !Double.isNaN(0.0) ? Double.compare(d2, 0.0) : 1) : 0;
        if (i >= 0) {
            int obj10 = d4 != 0.0 ? (!Double.isNaN(d4) && !Double.isNaN(0.0) ? Double.compare(d4, 0.0) : 1) : 0;
            if (obj10 >= 0) {
                int obj11 = d6 != 0.0 ? (!Double.isNaN(d6) && !Double.isNaN(0.0) ? Double.compare(d6, 0.0) : 1) : 0;
                if (obj11 >= 0) {
                    double obj12 = Math.floor(1.0 / d2) * d2;
                    double d7 = (1.0 - obj12) / 2.0;
                    double d8 = Math.floor(1.0 / d6) * d6;
                    double d9 = (1.0 - d8) / 2.0;
                    AABB box;
                    if (obj4 == null) {
                        box = null;
                    } else {
                        box = new AABB((BlockPos)obj4);
                    }

                    int obj13 = 0;
                    int i2 = 0;
                    double d10 = 0.0;

                    while (true) {
                        int obj14 = d10 != 1.0 ? (!Double.isNaN(d10) && !Double.isNaN(1.0) ? Double.compare(d10, 1.0) : 1) : 0;
                        if (obj14 > 0) {
                            float obj23;
                            if (i2 == 0) {
                                obj23 = 0.0F;
                            } else {
                                float obj24 = obj13;
                                float f = i2;
                                obj23 = obj24 / f;
                            }

                            return obj23;
                        }

                        double obj15 = 0.0;

                        while (true) {
                            int obj16 = obj15 != 1.0 ? (!Double.isNaN(obj15) && !Double.isNaN(1.0) ? Double.compare(obj15, 1.0) : 1) : 0;
                            if (obj16 > 0) {
                                d10 += d2;
                                break;
                            }

                            double obj17 = 0.0;

                            while (true) {
                                int obj18 = obj17 != 1.0 ? (!Double.isNaN(obj17) && !Double.isNaN(1.0) ? Double.compare(obj17, 1.0) : 1) : 0;
                                if (obj18 > 0) {
                                    obj15 += d4;
                                    break;
                                }

                                double minX2 = ((AABB)obj8).minX;
                                double maxX2 = ((AABB)obj8).maxX;
                                double d11 = Mth.lerp(d10, minX2, maxX2) + d7;
                                double minY2 = ((AABB)obj8).minY;
                                double maxY2 = ((AABB)obj8).maxY;
                                double d12 = Mth.lerp(obj15, minY2, maxY2);
                                double minZ2 = ((AABB)obj8).minZ;
                                double maxZ2 = ((AABB)obj8).maxZ;
                                double d13 = Mth.lerp(obj17, minZ2, maxZ2) + d9;
                                Vec3 vec3 = new Vec3(d11, d12, d13);
                                Object obj19;
                                if (obj9 == null) {
                                    Block collider = Block.COLLIDER;
                                    Fluid none = Fluid.NONE;
                                    obj19 = new ClipContext(vec3, (Vec3)obj6, collider, none, (Entity)obj7);
                                } else {
                                    Block collider2 = Block.COLLIDER;
                                    Fluid none2 = Fluid.NONE;
                                    obj19 = new RemovedBlockClipContext(vec3, (Vec3)obj6, collider2, none2, (Entity)obj7, (BlockPos)obj9);
                                }

                                boolean obj20;
                                Type type = ((Entity)obj7).level().clip((ClipContext)obj19).getType();
                                Type miss = Type.MISS;
                                obj20 = type == miss;
                                label133:
                                if (obj20 && box != null) {
                                    Optional obj21 = box.clip(vec3, (Vec3)obj6);
                                    if (!obj21.isEmpty()) {
                                        Object obj22 = obj21.get();
                                        double d14 = ((Vec3)obj22).distanceToSqr((Vec3)obj6);
                                        int i3 = d14 != 1.0E-8
                                            ? (!Double.isNaN(d14) && !Double.isNaN(1.0E-8) ? Double.compare(d14, 1.0E-8) : 1)
                                            : 0;
                                        if (i3 > 0) {
                                            obj20 = false;
                                            break label133;
                                        }
                                    }

                                    obj20 = true;
                                }

                                if (obj20) {
                                    obj13++;
                                }

                                i2++;
                                obj17 += d6;
                            }
                        }
                    }
                }
            }
        }

        return 0.0F;
    }

    public static BooleanSetting readAutoAnchorSetting(AutoCrystallModule autoCrystallModule) {
        return autoCrystallModule.autoAnchorSetting;
    }

    public static SliderSetting readPlaceDistanceSetting(AutoCrystallModule autoCrystallModule) {
        return autoCrystallModule.placeDistanceSetting;
    }

    public static Object resolveObject479(Object obj, Object obj2, Object obj3) {
        Object obj4 = ((AutoCrystallModule)obj).state203;
        Object obj5 = ((AutoCrystallModule.CrystalChain)obj4).state196;
        if (obj3 != null && obj5 != null && !((EndCrystal)obj5).isRemoved() && ((AutoCrystallModule)obj).state202 == null) {
            int obj6 = ((AutoCrystallModule)obj).count452;
            int id = ((EndCrystal)obj5).getId();
            if (obj6 == id) {
                int tickCount = ((LocalPlayer)obj2).tickCount;
                int i = ((AutoCrystallModule)obj).count453;
                if (tickCount - i < 3) {
                    Item endCrystal = Items.END_CRYSTAL;
                    if (evalCheck79(obj, obj2, endCrystal)) {
                        BlockPos obj7 = ((AutoCrystallModule.CrystalChain)obj4).blockPos1;
                        int tickCount2 = ((LocalPlayer)obj2).tickCount;
                        if (!evalCheck128(obj, obj7, tickCount2)) {
                            Object obj8 = ((AutoCrystallModule)obj).state198;
                            BlockPos pos = ((AutoCrystallModule.CrystalChain)obj4).blockPos1;
                            Object obj9 = AutoCrystallModule.Hit.resolveObject705(obj, obj8, obj2, obj3, pos, obj5);
                            if (obj9 == null) {
                                return null;
                            }

                            AutoCrystallModule.Action crystal = AutoCrystallModule.Action.CRYSTAL;
                            BlockPos pos2 = AutoCrystallModule.PlacePlan.readBase2((AutoCrystallModule.PlacePlan)obj9);
                            BlockHitResult blockHitResult = AutoCrystallModule.PlacePlan.readHit((AutoCrystallModule.PlacePlan)obj9);
                            Vec3 location = AutoCrystallModule.PlacePlan.readHit((AutoCrystallModule.PlacePlan)obj9).getLocation();
                            double d = AutoCrystallModule.PlacePlan.readScore2((AutoCrystallModule.PlacePlan)obj9);
                            double d2 = AutoCrystallModule.PlacePlan.readEnemyDamage3((AutoCrystallModule.PlacePlan)obj9);
                            double d3 = AutoCrystallModule.PlacePlan.readRawDamage2((AutoCrystallModule.PlacePlan)obj9);
                            AutoCrystallModule.ActionPlan actionPlan = new AutoCrystallModule.ActionPlan(
                                crystal, pos2, blockHitResult, (EndCrystal)obj5, location, d, d2, d3, false
                            );
                            Object obj10 = ((AutoCrystallModule)obj).state206;
                            Object obj11;
                            if (obj10 == null) {
                                obj11 = null;
                            } else {
                                Object obj12 = ((AutoCrystallModule)obj).state198;
                                Object obj13 = ((AutoCrystallModule)obj).state206;
                                obj11 = AutoCrystallModule.Hit.resolveObject478(obj, obj12, obj2, obj3, obj13, true);
                            }

                            if (AutoCrystallModule.ActionPlan.evalCheck219(obj3, obj11, actionPlan) && !evalCheck44(obj, obj3, obj11)) {
                                actionPlan = null;
                            }

                            return actionPlan;
                        }
                    }
                }
            }
        }

        return null;
    }

    public static Object resolveObject484(Object obj, Object obj2, Object obj3) {
        Object autoAnchorValue = ((AutoCrystallModule)obj).autoAnchorSetting.getValue();
        boolean flag = (Boolean)autoAnchorValue;
        label72:
        if (flag) {
            int tickCount = ((LocalPlayer)obj2).tickCount;
            int i = ((AutoCrystallModule)obj).count476;
            if (tickCount < i) {
                Item endCrystal = Items.END_CRYSTAL;
                if (evalCheck79(obj, obj2, endCrystal)) {
                    break label72;
                }
            }

            Item respawnAnchor = Items.RESPAWN_ANCHOR;
            if (evalCheck79(obj, obj2, respawnAnchor)) {
                Item glowstone = Items.GLOWSTONE;
                if (evalCheck79(obj, obj2, glowstone)) {
                    int obj4 = ((AutoCrystallModule)obj).count449;
                    int id = ((Player)obj3).getId();
                    if (obj4 != id) {
                        int id2 = ((Player)obj3).getId();
                        ((AutoCrystallModule)obj).count449 = id2;
                        ((AutoCrystallModule)obj).state206 = null;
                        ((AutoCrystallModule)obj).count450 = 0;
                    }

                    Object obj6;
                    label63: {
                        if (((AutoCrystallModule)obj).state206 != null) {
                            Object obj5 = ((AutoCrystallModule)obj).state206;
                            int tickCount2 = ((LocalPlayer)obj2).tickCount;
                            if (!evalCheck128(obj, obj5, tickCount2)) {
                                Object obj7 = ((AutoCrystallModule)obj).state198;
                                Object obj8 = ((AutoCrystallModule)obj).state206;
                                obj6 = AutoCrystallModule.Hit.resolveObject478(obj, obj7, obj2, obj3, obj8, true);
                                break label63;
                            }
                        }

                        obj6 = null;
                    }

                    int tickCount3 = ((LocalPlayer)obj2).tickCount;
                    int i2 = ((AutoCrystallModule)obj).count450;
                    if (tickCount3 >= i2 || ((AutoCrystallModule)obj).state206 != null && obj6 == null) {
                        long obj9;
                        obj9 = System.nanoTime();
                        Object obj10 = ((AutoCrystallModule)obj).state198;
                        Object obj11 = resolveObject650(obj, obj10, obj2, obj3);
                        label50:
                        if (obj11 != null) {
                            if (obj6 != null) {
                                double obj12 = AutoCrystallModule.ActionPlan.readScore3((AutoCrystallModule.ActionPlan)obj11);
                                double d = AutoCrystallModule.ActionPlan.readScore3((AutoCrystallModule.ActionPlan)obj6) + 0.75;
                                int i3 = obj12 != d ? (!Double.isNaN(obj12) && !Double.isNaN(d) ? Double.compare(obj12, d) : -1) : 0;
                                if (i3 <= 0) {
                                    break label50;
                                }
                            }

                            obj6 = obj11;
                        }

                        BlockPos obj13;
                        if (obj6 == null) {
                            obj13 = null;
                        } else {
                            obj13 = AutoCrystallModule.ActionPlan.readBase((AutoCrystallModule.ActionPlan)obj6);
                        }

                        ((AutoCrystallModule)obj).state206 = obj13;
                        int tickCount4 = ((LocalPlayer)obj2).tickCount;
                        int i4 = calcNum130(System.nanoTime() - obj9);
                        int i5 = tickCount4 + i4;
                        ((AutoCrystallModule)obj).count450 = i5;
                        return obj6;
                    }

                    return obj6;
                }
            }
        }

        ((AutoCrystallModule)obj).state206 = null;
        ((AutoCrystallModule)obj).count449 = -1;
        ((AutoCrystallModule)obj).count450 = 0;
        return null;
    }

    public static Object resolveObject507(Object obj, Object obj2) {
        AABB boundingBox = ((LocalPlayer)obj2).getBoundingBox();
        int i = Mth.floor(((LocalPlayer)obj2).getY() - 0.5);
        double y = ((LocalPlayer)obj2).getY();
        double d = i + 1;
        double d2 = y - d;
        int i2 = d2 != 0.2 ? (!Double.isNaN(d2) && !Double.isNaN(0.2) ? Double.compare(d2, 0.2) : -1) : 0;
        if (i2 > 0) {
            return List.of();
        }

        double x = ((LocalPlayer)obj2).getX();
        double d3 = i;
        double z = ((LocalPlayer)obj2).getZ();
        BlockPos pos = BlockPos.containing(x, d3, z);
        ArrayList list = new ArrayList();
        list.add(pos);
        int i3 = Mth.floor(boundingBox.minX + 0.001);

        while (true) {
            int obj3 = Mth.floor(boundingBox.maxX - 0.001);
            if (i3 > obj3) {
                return list;
            }

            int obj4 = Mth.floor(boundingBox.minZ + 0.001);

            while (true) {
                int obj5 = Mth.floor(boundingBox.maxZ - 0.001);
                if (obj4 > obj5) {
                    i3++;
                    break;
                }

                BlockPos blockPos = new BlockPos(i3, i, obj4);
                if (!blockPos.equals(pos)) {
                    list.add(blockPos);
                }

                obj4++;
            }
        }
    }

    public static boolean evalCheck298(Object obj, Object obj2, Object obj3) {
        ModuleRegistry instance = ModuleRegistry.INSTANCE;
        Class<InventoryMoveModule> clazz = InventoryMoveModule.class;
        InventoryMoveModule inventoryMoveModule = (InventoryMoveModule)instance.getByClass(clazz);
        if (inventoryMoveModule != null) {
            return InventoryMoveModule.runStep353(inventoryMoveModule, obj2, obj3);
        }

        ((Runnable)obj3).run();
        return true;
    }

    public static Object resolveObject523(Object obj, Object obj2) {
        double x = ((Vec3)obj).x;
        double minX = ((AABB)obj2).minX;
        double maxX = ((AABB)obj2).maxX;
        double d = Mth.clamp(x, minX, maxX);
        double y = ((Vec3)obj).y;
        double minY = ((AABB)obj2).minY;
        double maxY = ((AABB)obj2).maxY;
        double d2 = Mth.clamp(y, minY, maxY);
        double z = ((Vec3)obj).z;
        double minZ = ((AABB)obj2).minZ;
        double maxZ = ((AABB)obj2).maxZ;
        double d3 = Mth.clamp(z, minZ, maxZ);
        return new Vec3(d, d2, d3);
    }

    public static boolean evalCheck302(Object obj, int i) {
        Stream obj2 = ((AutoCrystallModule)obj).entries75.stream();
        Predicate pred = resolvePredicate68(i);
        return obj2.anyMatch(pred);
    }

    public static boolean evalCheck303(Object obj, Object obj2, Object obj3, Object obj4) {
        Object obj5 = obj2;
        Object obj6 = obj3;
        Object obj7 = obj4;
        Object obj8 = ((AutoCrystallModule)obj).state198;
        BlockPos blockPos = ((BlockHitResult)obj4).getBlockPos();
        BlockState blockState = ((ClientLevel)obj8).getBlockState(blockPos);
        net.minecraft.world.level.block.Block respawnAnchor = Blocks.RESPAWN_ANCHOR;
        if (blockState.is(respawnAnchor)) {
            IntegerProperty charge = RespawnAnchorBlock.CHARGE;
            Comparable comparable = blockState.getValue(charge);
            if ((Integer)comparable != 0 && !((LocalPlayer)obj3).isSecondaryUseActive()) {
                IntegerProperty charge2 = RespawnAnchorBlock.CHARGE;
                Comparable comparable2 = blockState.getValue(charge2);
                if ((Integer)comparable2 < 4) {
                    ItemStack mainHandItem = ((LocalPlayer)obj3).getMainHandItem();
                    Item glowstone = Items.GLOWSTONE;
                    if (mainHandItem.is(glowstone)) {
                        return false;
                    }

                    ItemStack offhandItem = ((LocalPlayer)obj3).getOffhandItem();
                    Item glowstone2 = Items.GLOWSTONE;
                    if (offhandItem.is(glowstone2)) {
                        return false;
                    }
                }

                EnvironmentAttributeSystem obj9 = ((ClientLevel)((AutoCrystallModule)obj).state198).environmentAttributes();
                EnvironmentAttribute respawnAnchorWorks = EnvironmentAttributes.RESPAWN_ANCHOR_WORKS;
                BlockPos blockPos2 = ((BlockHitResult)obj4).getBlockPos();
                Object obj10 = obj9.getValue(respawnAnchorWorks, blockPos2);
                if (!(Boolean)obj10) {
                    PlayerInputOverride obj11 = ((AutoCrystallModule)obj).playerInputOverride1;
                    float f = ((AutoCrystallModule)obj).ratio1033;
                    float f2 = ((AutoCrystallModule)obj).ratio1034;
                    PlayerInputOverride.execStep128(obj11, obj3, f, f2, false);

                    boolean flag;
                    try {
                        MultiPlayerGameMode gameMode = ((Minecraft)obj5).gameMode;
                        InteractionHand mainHand = InteractionHand.MAIN_HAND;
                        InteractionResult interactionResult = gameMode.useItemOn((LocalPlayer)obj6, mainHand, (BlockHitResult)obj7);
                        if (interactionResult.consumesAction()) {
                            InteractionHand mainHand2 = InteractionHand.MAIN_HAND;
                            SwingAnimation attackAnimation = ((LocalPlayer)obj6).getMainHandItem().getAttackAnimation();
                            ((LocalPlayer)obj6).swing(mainHand2, attackAnimation, true);
                        }

                        flag = interactionResult.consumesAction();
                    } catch (Throwable failure) {
                        PlayerInputOverride.restoreRotationImpl(((AutoCrystallModule)obj).playerInputOverride1);
                        throw Exceptions.rethrow(failure);
                    }

                    PlayerInputOverride.restoreRotationImpl(((AutoCrystallModule)obj).playerInputOverride1);
                    return flag;
                }
            }
        }

        return false;


    }

    public static void execStep678(Object obj) {
        Object obj2 = ((AutoCrystallModule)obj).arrayDeque7.pollFirst();
        BlockPos pos = (BlockPos)obj2;
        ((AutoCrystallModule)obj).state209 = pos;
        Object obj3 = ((AutoCrystallModule)obj).state209;
        Item item;
        if (obj3 == null) {
            item = null;
        } else {
            Map obj4 = ((AutoCrystallModule)obj).table70;
            Object obj5 = ((AutoCrystallModule)obj).state209;
            Object obj6 = obj4.get(obj5);
            item = (Item)obj6;
        }

        ((AutoCrystallModule)obj).state210 = item;
    }

    public static void execStep691(Object obj, Object obj2, Object obj3) {
        if (obj3 != null) {
            int damageCooldownTime = ((Player)obj3).damageCooldownTime;
            int id = ((Player)obj3).getId();
            int i = ((AutoCrystallModule)obj).count456;
            if (id != i) {
                int id2 = ((Player)obj3).getId();
                ((AutoCrystallModule)obj).count456 = id2;
                ((AutoCrystallModule)obj).coord49 = 16.0;
            } else {
                int obj4 = ((AutoCrystallModule)obj).count457;
                if (damageCooldownTime > obj4 && damageCooldownTime >= 18) {
                    boolean obj6;
                    label30: {
                        int obj5 = ((AutoCrystallModule)obj).count458;
                        int id3 = ((Player)obj3).getId();
                        if (obj5 == id3) {
                            int tickCount = ((LocalPlayer)obj2).tickCount;
                            int i2 = ((AutoCrystallModule)obj).count459;
                            int i3 = tickCount - i2;
                            int i4 = calcNum79(obj) + 6;
                            if (i3 <= i4) {
                                obj6 = true;
                                break label30;
                            }
                        }

                        obj6 = false;
                    }

                    double obj7;
                    if (obj6) {
                        obj7 = ((AutoCrystallModule)obj).coord51;
                    } else {
                        obj7 = 16.0;
                    }

                    ((AutoCrystallModule)obj).coord49 = obj7;
                    if (obj6) {
                        ((AutoCrystallModule)obj).count458 = -1;
                    }
                }
            }

            ((AutoCrystallModule)obj).count457 = damageCooldownTime;
        }
    }

    public static void execStep748(Object obj, Object obj2, Object obj3) {
        if (((Minecraft)obj2).gameMode != null && ((Minecraft)obj2).gameMode.isDestroying()) {
            ((Minecraft)obj2).gameMode.stopDestroyBlock();
        }

        ((AutoCrystallModule)obj).state209 = null;
        ((AutoCrystallModule)obj).state210 = null;
        ((AutoCrystallModule)obj).arrayDeque7.clear();
        ((AutoCrystallModule)obj).table70.clear();
        int i = ((LocalPlayer)obj3).tickCount + 30;
        ((AutoCrystallModule)obj).count479 = i;
        execStep11(obj);
    }

    public static Object readValue475(AutoCrystallModule autoCrystallModule) {
        return autoCrystallModule.state203;
    }

    public static boolean evalCheck326(Object obj, Object obj2, Object obj3) {
        Object obj4 = obj;
        Object obj5 = obj2;
        Object obj6 = obj3;
        float health = ((LocalPlayer)obj2).getHealth();
        float absorptionAmount = ((LocalPlayer)obj2).getAbsorptionAmount();
        double d = health + absorptionAmount;
        int i = d != 8.0 ? (!Double.isNaN(d) && !Double.isNaN(8.0) ? Double.compare(d, 8.0) : 1) : 0;
        if (i <= 0) {
            return true;
        }

        double obj7 = 0.0;
        Object obj8 = ((AutoCrystallModule)obj).state198;
        Class<EndCrystal> clazz = EndCrystal.class;
        AABB box = ((LocalPlayer)obj2).getBoundingBox().inflate(6.0);

        for (Object obj9 : ((ClientLevel)obj8).getEntitiesOfClass(clazz, box)) {
            Vec3 obj10 = ((EndCrystal)obj9).position();
            double damageResult2 = AutoCrystallModule.Hit.damageImpl(AutoCrystallModule.Profile.resolveObject694(obj4, obj10, 12.0, obj5, null, null));
            obj7 = Math.max(obj7, damageResult2);
        }

        BlockPos obj11 = ((LocalPlayer)obj5).blockPosition();
        BlockPos pos = obj11.offset(-3, -2, -3);
        BlockPos pos2 = obj11.offset(3, 1, 3);

        for (Object obj12 : BlockPos.betweenClosed(pos, pos2)) {
            BlockPos obj13 = (BlockPos)obj12;
            BlockState blockState = ((ClientLevel)((AutoCrystallModule)obj4).state198).getBlockState(obj13);
            net.minecraft.world.level.block.Block obsidian = Blocks.OBSIDIAN;
            if (!blockState.is(obsidian)) {
                net.minecraft.world.level.block.Block bedrock = Blocks.BEDROCK;
                if (!blockState.is(bedrock)) {
                    continue;
                }
            }

            Object obj14 = ((AutoCrystallModule)obj4).state198;
            BlockPos pos3 = obj13.above();
            if (((ClientLevel)obj14).getBlockState(pos3).isAir()) {
                Object obj15 = ((AutoCrystallModule)obj4).state198;
                BlockPos pos4 = obj13.above(2);
                if (((ClientLevel)obj15).getBlockState(pos4).isAir()) {
                    Object obj16 = resolveObject695(obj13);
                    double d2 = ((Player)obj6).getEyePosition().distanceToSqr((Vec3)obj16);
                    int i2 = d2 != 30.25 ? (!Double.isNaN(d2) && !Double.isNaN(30.25) ? Double.compare(d2, 30.25) : -1) : 0;
                    if (i2 <= 0) {
                        double damageResult = AutoCrystallModule.Hit.damageImpl(
                            AutoCrystallModule.Profile.resolveObject694(obj4, obj16, 12.0, obj5, null, null)
                        );
                        obj7 = Math.max(obj7, damageResult);
                        double d3 = d * 0.5;
                        int i3 = obj7 != d3 ? (!Double.isNaN(obj7) && !Double.isNaN(d3) ? Double.compare(obj7, d3) : -1) : 0;
                        if (i3 >= 0) {
                            return true;
                        }
                    }
                }
            }
        }

        double obj17 = d * 0.5;
        int i4 = obj7 != obj17 ? (!Double.isNaN(obj7) && !Double.isNaN(obj17) ? Double.compare(obj7, obj17) : -1) : 0;
        return i4 >= 0;
    }

    public static int calcNum139(Object obj) {
        return ((ClientLevelAccessor)((AutoCrystallModule)obj).state198).veylance$predictions().currentSequence();
    }

    public static boolean evalCheck352(Object obj, Object obj2) {
        ClientChunkCache chunkSource = ((ClientLevel)((AutoCrystallModule)obj).state198).getChunkSource();
        int i = ((BlockPos)obj2).getX() >> 4;
        int i2 = ((BlockPos)obj2).getZ() >> 4;
        ChunkStatus full = ChunkStatus.FULL;
        LevelChunk chunk = chunkSource.getChunk(i, i2, full, false);
        return chunk != null;
    }

    public static void execStep830(Object obj, Object obj2, Object obj3) {
        Object obj4 = ((AutoCrystallModule)obj).state199;
        if (obj4 != null) {
            double obj5 = AutoCrystallModule.ActionPlan.readRawDamage3((AutoCrystallModule.ActionPlan)obj3);
            int i = obj5 != 0.0 ? (!Double.isNaN(obj5) && !Double.isNaN(0.0) ? Double.compare(obj5, 0.0) : 1) : 0;
            if (i > 0) {
                if (!evalCheck346(obj, obj4)) {
                    int id = ((Player)obj4).getId();
                    ((AutoCrystallModule)obj).count458 = id;
                    int tickCount = ((LocalPlayer)obj2).tickCount;
                    ((AutoCrystallModule)obj).count459 = tickCount;
                    double d = AutoCrystallModule.ActionPlan.readRawDamage3((AutoCrystallModule.ActionPlan)obj3);
                    ((AutoCrystallModule)obj).coord51 = d;
                } else {
                    double obj6 = AutoCrystallModule.ActionPlan.readRawDamage3((AutoCrystallModule.ActionPlan)obj3);
                    double d2 = calcScalar48(obj, obj4);
                    int i2 = obj6 != d2 ? (!Double.isNaN(obj6) && !Double.isNaN(d2) ? Double.compare(obj6, d2) : -1) : 0;
                    if (i2 > 0) {
                        int id2 = ((Player)obj4).getId();
                        ((AutoCrystallModule)obj).count456 = id2;
                        int damageCooldownTime = ((Player)obj4).damageCooldownTime;
                        ((AutoCrystallModule)obj).count457 = damageCooldownTime;
                        double d3 = AutoCrystallModule.ActionPlan.readRawDamage3((AutoCrystallModule.ActionPlan)obj3);
                        ((AutoCrystallModule)obj).coord49 = d3;
                    }
                }

                return;
            }
        }
    }

    public static Object resolveObject651(Object obj, Object obj2, Object obj3) {
        Object obj4 = obj2;
        BlockState blockState = ((ClientLevel)((AutoCrystallModule)obj).state198).getBlockState((BlockPos)obj3);
        Object obj5 = ((AutoCrystallModule)obj).state198;
        float destroySpeed = blockState.getDestroySpeed((BlockGetter)obj5, (BlockPos)obj3);
        int i = destroySpeed != 0.0F ? (!Float.isNaN(destroySpeed) && !Float.isNaN(0.0F) ? Float.compare(destroySpeed, 0.0F) : 1) : 0;
        if (i < 0) {
            return null;
        }

        RegistryAccess obj6 = ((ClientLevel)((AutoCrystallModule)obj).state198).registryAccess();
        ResourceKey enchantment = Registries.ENCHANTMENT;
        Registry registry = obj6.lookupOrThrow(enchantment);
        ResourceKey efficiency = Enchantments.EFFICIENCY;
        Object obj7 = registry.get(efficiency).orElse(null);
        Reference reference = (Reference)obj7;
        Item item2 = null;
        float maxValue = Float.MAX_VALUE;

        for (int i2 = 0; i2 < 36; i2++) {
            ItemStack item = ((LocalPlayer)obj4).getInventory().getItem(i2);
            if (!item.isEmpty()) {
                DataComponentType tool = DataComponents.TOOL;
                if (item.has(tool)) {
                    float destroySpeed2 = item.getDestroySpeed(blockState);
                    int i3 = destroySpeed2 != 1.0F ? (!Float.isNaN(destroySpeed2) && !Float.isNaN(1.0F) ? Float.compare(destroySpeed2, 1.0F) : 1) : 0;
                    if (i3 > 0) {
                        int obj8;
                        if (reference == null) {
                            obj8 = 0;
                        } else {
                            obj8 = EnchantmentHelper.getItemEnchantmentLevel(reference, item);
                        }

                        if (obj8 > 0) {
                            float obj9 = obj8 * obj8 + 1;
                            destroySpeed2 += obj9;
                        }

                        boolean obj10;
                        if (blockState.requiresCorrectToolForDrops() && !item.isCorrectToolForDrops(blockState)) {
                            obj10 = false;
                        } else {
                            obj10 = true;
                        }

                        int obj11 = destroySpeed != 0.0F ? (!Float.isNaN(destroySpeed) && !Float.isNaN(0.0F) ? Float.compare(destroySpeed, 0.0F) : -1) : 0;
                        float f;
                        if (obj11 == 0) {
                            f = 1.0F;
                        } else {
                            byte obj12;
                            if (obj10) {
                                obj12 = 30;
                            } else {
                                obj12 = 100;
                            }

                            float obj13 = obj12;
                            f = (float)Math.ceil(destroySpeed * obj13 / destroySpeed2);
                        }

                        int obj14 = f != maxValue ? (!Float.isNaN(f) && !Float.isNaN(maxValue) ? Float.compare(f, maxValue) : 1) : 0;
                        if (obj14 < 0) {
                            maxValue = f;
                            item2 = item.getItem();
                        }
                    }
                }
            }
        }

        int obj15 = maxValue != 20.0F ? (!Float.isNaN(maxValue) && !Float.isNaN(20.0F) ? Float.compare(maxValue, 20.0F) : 1) : 0;
        Object[] args;
        if (obj15 <= 0) {
            args = new Object[]{item2, null};
            Integer i4 = Math.round(maxValue);
            args[1] = i4;
        } else {
            args = null;
        }

        return args;
    }

    public static Object resolveObject665(Object obj, Object obj2, Object obj3) {
        Item endCrystal = Items.END_CRYSTAL;
        if (!evalCheck79(obj, obj2, endCrystal)) {
            return null;
        }

        int obj4 = ((AutoCrystallModule)obj).count451;
        int id = ((Player)obj3).getId();
        if (obj4 != id) {
            int id2 = ((Player)obj3).getId();
            ((AutoCrystallModule)obj).count451 = id2;
            ((AutoCrystallModule)obj).state207 = null;
            ((AutoCrystallModule)obj).count454 = 0;
        }

        Object obj5 = null;
        if (((AutoCrystallModule)obj).state201 != null
            && AutoCrystallModule.ActionPlan.readBase((AutoCrystallModule.ActionPlan)((AutoCrystallModule)obj).state201) != null
            && !AutoCrystallModule.Action.evalCheck228(
                AutoCrystallModule.ActionPlan.readAction((AutoCrystallModule.ActionPlan)((AutoCrystallModule)obj).state201)
            )) {
            BlockPos obj6 = AutoCrystallModule.ActionPlan.readBase((AutoCrystallModule.ActionPlan)((AutoCrystallModule)obj).state201);
            int tickCount = ((LocalPlayer)obj2).tickCount;
            if (!evalCheck128(obj, obj6, tickCount)) {
                Object obj7 = ((AutoCrystallModule)obj).state198;
                BlockPos pos = AutoCrystallModule.ActionPlan.readBase((AutoCrystallModule.ActionPlan)((AutoCrystallModule)obj).state201);
                obj5 = AutoCrystallModule.PlacePlan.resolveObject221(obj, obj7, obj2, obj3, pos);
            }
        }

        if (obj5 == null && ((AutoCrystallModule)obj).state204 != null) {
            Object obj8 = ((AutoCrystallModule)obj).state204;
            int tickCount2 = ((LocalPlayer)obj2).tickCount;
            if (!evalCheck128(obj, obj8, tickCount2)) {
                Object obj9 = ((AutoCrystallModule)obj).state198;
                Object obj10 = ((AutoCrystallModule)obj).state204;
                obj5 = AutoCrystallModule.PlacePlan.resolveObject221(obj, obj9, obj2, obj3, obj10);
            }
        }

        if (obj5 == null && ((AutoCrystallModule)obj).state207 != null) {
            Object obj11 = ((AutoCrystallModule)obj).state207;
            int tickCount3 = ((LocalPlayer)obj2).tickCount;
            if (!evalCheck128(obj, obj11, tickCount3)) {
                Object obj12 = ((AutoCrystallModule)obj).state198;
                Object obj13 = ((AutoCrystallModule)obj).state207;
                obj5 = AutoCrystallModule.PlacePlan.resolveObject221(obj, obj12, obj2, obj3, obj13);
            }
        }

        int tickCount4 = ((LocalPlayer)obj2).tickCount;
        int i = ((AutoCrystallModule)obj).count454;
        if (tickCount4 >= i) {
            long obj14 = System.nanoTime();
            Object obj15 = ((AutoCrystallModule)obj).state198;
            Object obj16 = AutoCrystallModule.PlacePlan.resolveObject25(obj, obj15, obj2, obj3);
            long l = System.nanoTime() - obj14;
            double d;
            if (obj5 == null) {
                d = 0.0;
            } else {
                label95: {
                    if (((AutoCrystallModule)obj).enabled160) {
                        BlockPos obj17 = AutoCrystallModule.PlacePlan.readBase2((AutoCrystallModule.PlacePlan)obj5);
                        Object obj18 = ((AutoCrystallModule)obj).state204;
                        if (obj17.equals(obj18)) {
                            d = 2.0;
                            break label95;
                        }
                    }

                    d = 0.75;
                }
            }

            label62:
            if (obj16 != null) {
                if (obj5 != null) {
                    double obj19 = AutoCrystallModule.PlacePlan.readScore2((AutoCrystallModule.PlacePlan)obj16);
                    double d2 = AutoCrystallModule.PlacePlan.readScore2((AutoCrystallModule.PlacePlan)obj5) + d;
                    int i2 = obj19 != d2 ? (!Double.isNaN(obj19) && !Double.isNaN(d2) ? Double.compare(obj19, d2) : -1) : 0;
                    if (i2 <= 0) {
                        break label62;
                    }
                }

                obj5 = obj16;
            }

            int tickCount5 = ((LocalPlayer)obj2).tickCount;
            int i3 = calcNum130(l);
            int i4 = tickCount5 + i3;
            ((AutoCrystallModule)obj).count454 = i4;
        }

        if (obj5 == null) {
            return null;
        }

        BlockPos obj20 = AutoCrystallModule.PlacePlan.readBase2((AutoCrystallModule.PlacePlan)obj5);
        ((AutoCrystallModule)obj).state207 = obj20;
        boolean flag = AutoCrystallModule.PlacePlan.readNeedsObsidian((AutoCrystallModule.PlacePlan)obj5);
        AutoCrystallModule.Action action;
        if (flag) {
            action = AutoCrystallModule.Action.OBSIDIAN;
        } else {
            action = AutoCrystallModule.Action.CRYSTAL;
        }

        BlockPos obj21 = AutoCrystallModule.PlacePlan.readBase2((AutoCrystallModule.PlacePlan)obj5);
        BlockHitResult blockHitResult = AutoCrystallModule.PlacePlan.readHit((AutoCrystallModule.PlacePlan)obj5);
        Vec3 location = AutoCrystallModule.PlacePlan.readHit((AutoCrystallModule.PlacePlan)obj5).getLocation();
        double d3 = AutoCrystallModule.PlacePlan.readScore2((AutoCrystallModule.PlacePlan)obj5);
        double d4 = AutoCrystallModule.PlacePlan.readEnemyDamage3((AutoCrystallModule.PlacePlan)obj5);
        double d5 = AutoCrystallModule.PlacePlan.readRawDamage2((AutoCrystallModule.PlacePlan)obj5);
        return new AutoCrystallModule.ActionPlan(action, obj21, blockHitResult, (EndCrystal)null, location, d3, d4, d5, false);
    }

    public static Object resolveObject695(Object obj) {
        double obj2 = ((BlockPos)obj).getX() + 0.5;
        double d = ((BlockPos)obj).getY() + 1;
        double d2 = ((BlockPos)obj).getZ() + 0.5;
        return new Vec3(obj2, d, d2);
    }

    public static boolean evalCheck389(Object obj, Object obj2) {
        Object obj3 = ((AutoCrystallModule)obj).state198;
        Object obj4 = ((AutoCrystallModule)obj).state205;
        BlockState blockState = ((ClientLevel)obj3).getBlockState((BlockPos)obj4);
        if (((AutoCrystallModule)obj).count471 >= 0) {
            int obj5 = ((AutoCrystallModule)obj).count466;
            int i = ((AutoCrystallModule)obj).count471;
            if (obj5 >= i) {
                IntegerProperty charge = RespawnAnchorBlock.CHARGE;
                Comparable comparable = blockState.getValue(charge);
                if ((Integer)comparable == 0) {
                    int obj6 = ((AutoCrystallModule)obj).count474 + 1;
                    ((AutoCrystallModule)obj).count474 = obj6;
                }

                ((AutoCrystallModule)obj).count471 = -1;
            }
        }

        if (((AutoCrystallModule)obj).count472 >= 0) {
            int obj7 = ((AutoCrystallModule)obj).count466;
            int i2 = ((AutoCrystallModule)obj).count472;
            if (obj7 >= i2) {
                int tickCount = ((LocalPlayer)obj2).tickCount;
                int i3 = ((AutoCrystallModule)obj).count473;
                if (tickCount - i3 >= 2) {
                    int obj8 = ((AutoCrystallModule)obj).count474 + 1;
                    ((AutoCrystallModule)obj).count474 = obj8;
                    ((AutoCrystallModule)obj).count472 = -1;
                }
            }
        }

        if (((AutoCrystallModule)obj).count474 < 2) {
            return false;
        }

        Object obj9 = ((AutoCrystallModule)obj).state205;
        int tickCount2 = ((LocalPlayer)obj2).tickCount;
        execStep737(obj, obj9, tickCount2, 40);
        ((AutoCrystallModule)obj).state205 = null;
        ((AutoCrystallModule)obj).count447 = -1;
        ((AutoCrystallModule)obj).count448 = -1;
        ((AutoCrystallModule)obj).count474 = 0;
        ((AutoCrystallModule)obj).state206 = null;
        int i4 = ((AutoCrystallModule)obj).count475 + 1;
        ((AutoCrystallModule)obj).count475 = i4;
        if (i4 >= 2) {
            execStep60(obj, obj2);
            ((AutoCrystallModule)obj).count475 = 0;
        }

        return true;
    }

    public static boolean evalCheck399(Object obj) {
        net.minecraft.world.level.block.Block obsidian = Blocks.OBSIDIAN;
        if (((BlockState)obj).is(obsidian)) {
            return true;
        }

        net.minecraft.world.level.block.Block bedrock = Blocks.BEDROCK;
        return ((BlockState)obj).is(bedrock);
    }

    public static boolean evalCheck6(Object obj, Object obj2, Object obj3, double d, double d2) {
        if (!evalCheck297(obj, obj2, d2)) {
            return false;
        }

        int obj4 = d2 != 1.0 ? (!Double.isNaN(d2) && !Double.isNaN(1.0) ? Double.compare(d2, 1.0) : 1) : 0;
        if (obj4 < 0) {
            return true;
        }

        if (runStep387(obj3, d)) {
            return true;
        }

        Object maxSelfDamageValue = ((AutoCrystallModule)obj).maxSelfDamageSetting.getValue();
        double d3 = ((Integer)maxSelfDamageValue).intValue() / 10.0;
        int i = d2 != d3 ? (!Double.isNaN(d2) && !Double.isNaN(d3) ? Double.compare(d2, d3) : 1) : 0;
        if (i > 0) {
            return false;
        }

        double obj5 = d * 0.8;
        int i2 = d2 != obj5 ? (!Double.isNaN(d2) && !Double.isNaN(obj5) ? Double.compare(d2, obj5) : 1) : 0;
        return i2 <= 0;
    }

    public static ToDoubleFunction readValue523() {
        return resolveToDoubleFunction29();
    }

    public static boolean evalCheck13(Object obj, Object obj2, Object obj3) {
        int tickCount = ((LocalPlayer)obj3).tickCount;
        int i = ((AutoCrystallModule.CrystalChain)obj2).count426;
        int i2 = tickCount - i;
        if (((AutoCrystallModule.CrystalChain)obj2).count430 >= 0 && i2 >= 4) {
            Object obj4 = ((AutoCrystallModule)obj).state198;
            int i3 = ((AutoCrystallModule.CrystalChain)obj2).count430;
            Entity entity = ((ClientLevel)obj4).getEntity(i3);
            boolean flag = entity instanceof EndCrystal;
            if (flag && !((EndCrystal)entity).isRemoved()) {
                int obj5 = ((AutoCrystallModule)obj).count452;
                int i4 = ((AutoCrystallModule.CrystalChain)obj2).count430;
                if (obj5 == i4) {
                    ((AutoCrystallModule)obj).count452 = -1;
                }

                ((AutoCrystallModule)obj).state203 = null;
                return true;
            }
        }

        if (i2 < 4) {
            return false;
        }

        BlockPos obj6 = ((AutoCrystallModule.CrystalChain)obj2).blockPos1;
        int tickCount2 = ((LocalPlayer)obj3).tickCount;
        execStep52(obj, obj6, tickCount2);
        ((AutoCrystallModule)obj).state203 = null;
        return true;
    }

    public static void execStep60(Object obj, Object obj2) {
        Item endCrystal = Items.END_CRYSTAL;
        if (evalCheck79(obj, obj2, endCrystal)) {
            int obj3 = ((LocalPlayer)obj2).tickCount + 100;
            ((AutoCrystallModule)obj).count476 = obj3;
        }
    }

    public static boolean evalCheck125(Object obj, Object obj2, Object obj3) {
        if (!((ClientLevel)obj2).getBlockState((BlockPos)obj3).canBeReplaced()) {
            return false;
        }

        AABB aabb = new AABB((BlockPos)obj3);
        Entity entity = (Entity)null;
        Predicate pred = resolvePredicate115();
        return ((ClientLevel)obj2).getEntities(entity, aabb, pred).isEmpty() && !evalCheck216(obj, obj2, aabb);
    }

    public static boolean evalCheck128(Object obj, Object obj2, int i) {
        Object obj3 = ((AutoCrystallModule)obj).table67.get(obj2);
        Integer i2 = (Integer)obj3;
        if (i2 == null) {
            return false;
        }

        int obj4 = i2;
        if (i < obj4) {
            return true;
        }

        ((AutoCrystallModule)obj).table67.remove(obj2);
        return false;
    }

    public static Object resolveObject250(Object obj, Object obj2, Object obj3, Object obj4, double d) {
        if (((AutoCrystallModule)obj).state201 != null) {
            BlockPos obj5 = AutoCrystallModule.ActionPlan.readBase((AutoCrystallModule.ActionPlan)((AutoCrystallModule)obj).state201);
            if (((BlockPos)obj4).equals(obj5)
                && AutoCrystallModule.Action.evalCheck228(
                    AutoCrystallModule.ActionPlan.readAction((AutoCrystallModule.ActionPlan)((AutoCrystallModule)obj).state201)
                )) {
                Vec3 eyePosition = ((LocalPlayer)obj3).getEyePosition();
                Vec3 vec = AutoCrystallModule.ActionPlan.readAim((AutoCrystallModule.ActionPlan)((AutoCrystallModule)obj).state201).subtract(eyePosition);
                double d2 = vec.lengthSqr();
                int i = d2 != 1.0E-8 ? (!Double.isNaN(d2) && !Double.isNaN(1.0E-8) ? Double.compare(d2, 1.0E-8) : 1) : 0;
                if (i < 0) {
                    return null;
                }

                Vec3 obj6 = vec.normalize().scale(d);
                Vec3 vec2 = eyePosition.add(obj6);
                Block outline = Block.OUTLINE;
                Fluid none = Fluid.NONE;
                ClipContext clipContext = new ClipContext(eyePosition, vec2, outline, none, (Entity)obj3);
                Object throughWallsValue = ((AutoCrystallModule)obj).throughWallsSetting.getValue();
                boolean flag = (Boolean)throughWallsValue;
                BlockHitResult blockHitResult;
                if (flag) {
                    BlockState blockState = ((ClientLevel)obj2).getBlockState((BlockPos)obj4);
                    blockHitResult = clipContext.getBlockShape(blockState, (BlockGetter)obj2, (BlockPos)obj4).clip(eyePosition, vec2, (BlockPos)obj4);
                } else {
                    blockHitResult = ((ClientLevel)obj2).clip(clipContext);
                }

                if (blockHitResult != null) {
                    Type type = blockHitResult.getType();
                    Type block = Type.BLOCK;
                    if (type == block && blockHitResult.getBlockPos().equals(obj4) && !blockHitResult.isInside()) {
                        Vec3 location = blockHitResult.getLocation();
                        double d3 = eyePosition.distanceToSqr(location);
                        double d4 = d * d;
                        int i2 = d3 != d4 ? (!Double.isNaN(d3) && !Double.isNaN(d4) ? Double.compare(d3, d4) : 1) : 0;
                        if (i2 <= 0) {
                            return blockHitResult;
                        }
                    }
                }

                return null;
            }
        }

        return null;
    }

    public static double calcScalar48(Object obj, Object obj2) {
        int id = ((Player)obj2).getId();
        int i = ((AutoCrystallModule)obj).count456;
        double d;
        if (id == i) {
            d = ((AutoCrystallModule)obj).coord49;
        } else {
            d = 16.0;
        }

        return d;
    }

    public static boolean evalCheck190(Object obj, Object obj2) {
        Object obj3 = ((AutoCrystallModule)obj).state198;
        BlockPos blockPos = ((BlockHitResult)obj2).getBlockPos();
        BlockState blockState = ((ClientLevel)obj3).getBlockState(blockPos);
        Object obj4 = ((AutoCrystallModule)obj).state198;
        BlockPos blockPos2 = ((BlockHitResult)obj2).getBlockPos();
        if (!blockState.isCollisionShapeFullBlock((BlockGetter)obj4, blockPos2)) {
            return true;
        }

        Vec3 location = ((BlockHitResult)obj2).getLocation();
        Vec3 vec = Vec3.atLowerCornerWithOffset(((BlockHitResult)obj2).getBlockPos(), 0.0, 0.0, 0.0);
        Vec3 vec2 = location.subtract(vec);
        int[] axisCases = CrystalCalculationSwitches.axisCases;
        int i = ((BlockHitResult)obj2).getDirection().getAxis().ordinal();
        int i2 = axisCases[i];

        return switch (i2) {
            case 1 -> {
                if (evalCheck118(vec2.y, 0.06) && evalCheck118(vec2.z, 0.06)) {
                    yield true;
                } else {
                    yield false;
                }
            }
            case 2 -> {
                if (evalCheck118(vec2.x, 0.06) && evalCheck118(vec2.z, 0.06)) {
                    yield true;
                } else {
                    yield false;
                }
            }
            case 3 -> {
                if (evalCheck118(vec2.x, 0.06) && evalCheck118(vec2.y, 0.06)) {
                    yield true;
                } else {
                    yield false;
                }
            }
            default -> {
                throw Exceptions.rethrow(new MatchException((String)null, (Throwable)null));
            }
        };


    }

    public static int calcNum130(long l) {
        int obj = Long.compare(l, 3000000L);
        byte b;
        if (obj < 0) {
            b = 1;
        } else if (Long.compare(l, 10000000L) < 0) {
            b = 2;
        } else {
            b = 3;
        }

        return b;
    }

    public static void execStep737(Object obj, Object obj2, int i, int i2) {
        if (((AutoCrystallModule)obj).table67.size() > 64) {
            Collection obj3 = ((AutoCrystallModule)obj).table67.values();
            Predicate pred = resolvePredicate76(i);
            obj3.removeIf(pred);
        }

        Map obj4 = ((AutoCrystallModule)obj).table67;
        BlockPos pos = ((BlockPos)obj2).immutable();
        Integer i3 = i + i2;
        BiFunction biFunction = resolveBiFunction8();
        obj4.merge(pos, i3, biFunction);
    }

    public static boolean evalCheck346(Object obj, Object obj2) {
        Object hurtTimeSyncValue = ((AutoCrystallModule)obj).hurtTimeSyncSetting.getValue();
        if (!(Boolean)hurtTimeSyncValue && !evalCheck377(obj, obj2)) {
            return false;
        }

        if (obj2 == null) {
            return false;
        }

        int damageCooldownTime = ((Player)obj2).damageCooldownTime;
        int i = calcNum79(obj);
        return damageCooldownTime - i > 9;
    }

    public static Object resolveObject650(Object obj, Object obj2, Object obj3, Object obj4) {
        Object obj5 = obj;
        Object obj6 = obj2;
        Object obj7 = obj3;
        Object obj8 = obj4;
        Object autoAnchorValue = ((AutoCrystallModule)obj).autoAnchorSetting.getValue();
        if ((Boolean)autoAnchorValue && !((LocalPlayer)obj3).isSecondaryUseActive() && AutoCrystallModule.Profile.evalCheck301(obj4)) {
            int tickCount = ((LocalPlayer)obj3).tickCount;
            int i = ((AutoCrystallModule)obj).count476;
            if (tickCount < i) {
                Item endCrystal = Items.END_CRYSTAL;
                if (evalCheck79(obj, obj3, endCrystal)) {
                    return null;
                }
            }

            Item respawnAnchor = Items.RESPAWN_ANCHOR;
            if (evalCheck79(obj, obj3, respawnAnchor)) {
                Item glowstone = Items.GLOWSTONE;
                if (evalCheck79(obj, obj3, glowstone)) {
                    Object placeDistanceValue = ((AutoCrystallModule)obj).placeDistanceSetting.getValue();
                    double d = ((Integer)placeDistanceValue).intValue() / 10.0;
                    double d2 = ((LocalPlayer)obj3).blockInteractionRange();
                    double d3 = Math.min(d, d2);
                    double d4 = calcScalar136(obj, obj4);
                    Vec3 eyePosition = ((LocalPlayer)obj3).getEyePosition();
                    BlockPos pos = BlockPos.containing(
                        AutoCrystallModule.Profile.readFeet((AutoCrystallModule.Profile)resolveObject724(obj, obj4))
                    );
                    ArrayList list = new ArrayList();
                    int i2 = pos.getY() - 1;

                    while (true) {
                        int obj9 = pos.getY() + 2;
                        if (i2 > obj9) {
                            Comparator obj15 = Comparator.comparingDouble(resolveToDoubleFunction31());
                            Comparator comparator = obj15.reversed();
                            list.sort(comparator);
                            Object obj16 = null;

                            for (Object obj17 : list) {
                                AutoCrystallModule.Candidate obj18 = (AutoCrystallModule.Candidate)obj17;
                                if (obj16 != null) {
                                    double obj19 = AutoCrystallModule.Candidate.readBound(obj18) + 6.0;
                                    double d9 = AutoCrystallModule.ActionPlan.readScore3((AutoCrystallModule.ActionPlan)obj16);
                                    int i5 = obj19 != d9 ? (!Double.isNaN(obj19) && !Double.isNaN(d9) ? Double.compare(obj19, d9) : 1) : 0;
                                    if (i5 <= 0) {
                                        break;
                                    }
                                }

                                BlockPos obj20 = AutoCrystallModule.Candidate.readBase3(obj18);
                                Object obj21 = AutoCrystallModule.Hit.resolveObject478(obj5, obj6, obj7, obj8, obj20, true);
                                if (obj21 != null) {
                                    if (obj16 != null) {
                                        double obj22 = AutoCrystallModule.ActionPlan.readScore3((AutoCrystallModule.ActionPlan)obj21);
                                        double d10 = AutoCrystallModule.ActionPlan.readScore3((AutoCrystallModule.ActionPlan)obj16);
                                        int i6 = obj22 != d10
                                            ? (!Double.isNaN(obj22) && !Double.isNaN(d10) ? Double.compare(obj22, d10) : -1)
                                            : 0;
                                        if (i6 <= 0) {
                                            continue;
                                        }
                                    }

                                    obj16 = obj21;
                                }
                            }

                            return obj16;
                        }

                        int obj10 = pos.getX() - 3;

                        while (true) {
                            int obj11 = pos.getX() + 3;
                            if (obj10 > obj11) {
                                i2++;
                                break;
                            }

                            int obj12 = pos.getZ() - 3;

                            while (true) {
                                int obj13 = pos.getZ() + 3;
                                if (obj12 > obj13) {
                                    obj10++;
                                    break;
                                }

                                BlockPos blockPos = new BlockPos(obj10, i2, obj12);
                                Vec3 vec = Vec3.atCenterOf(blockPos);
                                double d5 = eyePosition.distanceToSqr(vec);
                                double d6 = d3 + 1.0;
                                double d7 = d3 + 1.0;
                                double d8 = d6 * d7;
                                int i3 = d5 != d8 ? (!Double.isNaN(d5) && !Double.isNaN(d8) ? Double.compare(d5, d8) : -1) : 0;
                                if (i3 <= 0 && ((ClientLevel)obj6).getBlockState(blockPos).canBeReplaced()) {
                                    int tickCount2 = ((LocalPlayer)obj7).tickCount;
                                    boolean flag = evalCheck128(obj5, blockPos, tickCount2);
                                    if (!flag) {
                                        double obj14 = AutoCrystallModule.Profile.calcScalar121(obj5, vec, 10.0, obj8);
                                        int i4 = obj14 != d4 ? (!Double.isNaN(obj14) && !Double.isNaN(d4) ? Double.compare(obj14, d4) : 1) : 0;
                                        if (i4 >= 0 || runStep387(obj8, obj14)) {
                                            AutoCrystallModule.Candidate candidate = new AutoCrystallModule.Candidate(blockPos, obj14);
                                            list.add(candidate);
                                        }
                                    }
                                }

                                obj12++;
                            }
                        }
                    }
                }
            }
        }

        return null;
    }

    public static double calcScalar126(Object obj, Object obj2, Object obj3, Object obj4) {
        Object obj5 = obj;
        Object obj6 = obj2;
        Object obj7 = obj3;
        Object obj8 = obj4;
        double d;
        if (obj4 == null) {
            d = 12.0;
        } else {
            d = 10.0;
        }

        double obj9 = 0.0;

        for (Object obj10 : ((ClientLevel)((AutoCrystallModule)obj).state198).players()) {
            Player obj11 = (Player)obj10;
            Object obj12 = ((AutoCrystallModule)obj5).state197;
            if (obj11 != obj12) {
                double obj13 = obj11.distanceToSqr((Vec3)obj6);
                double d2 = d * d;
                int i = obj13 != d2 ? (!Double.isNaN(obj13) && !Double.isNaN(d2) ? Double.compare(obj13, d2) : -1) : 0;
                if (i <= 0) {
                    FriendsManager instance = FriendsManager.INSTANCE;
                    String str = obj11.getGameProfile().name();
                    if (instance.contains(str)) {
                        double obj14 = AutoCrystallModule.Hit.readDamage(
                            (AutoCrystallModule.Hit)AutoCrystallModule.Profile.resolveObject694(obj5, obj6, d, obj11, obj7, obj8)
                        );
                        double d3 = obj14 + 1.0;
                        float health = obj11.getHealth();
                        float absorptionAmount = obj11.getAbsorptionAmount();
                        double d4 = health + absorptionAmount;
                        int i2 = d3 != d4 ? (!Double.isNaN(d3) && !Double.isNaN(d4) ? Double.compare(d3, d4) : -1) : 0;
                        if (i2 >= 0) {
                            return -1.0;
                        }

                        obj9 += obj14;
                    }
                }
            }
        }

        return obj9;
    }

    public static Object readValue558(AutoCrystallModule autoCrystallModule) {
        return autoCrystallModule.state197;
    }

    public static double calcScalar136(Object obj, Object obj2) {
        Object minimumTargetDamageValue = ((AutoCrystallModule)obj).minimumTargetDamageSetting.getValue();
        double d = ((Integer)minimumTargetDamageValue).intValue() / 10.0;
        if (obj2 != null) {
            float health = ((Player)obj2).getHealth();
            float absorptionAmount = ((Player)obj2).getAbsorptionAmount();
            double d2 = health + absorptionAmount;
            Object facePlaceHealthValue = ((AutoCrystallModule)obj).facePlaceHealthSetting.getValue();
            double d3 = ((Integer)facePlaceHealthValue).intValue() / 10.0;
            int i = d2 != d3 ? (!Double.isNaN(d2) && !Double.isNaN(d3) ? Double.compare(d2, d3) : 1) : 0;
            if (i <= 0) {
                d = Math.min(d, 1.0);
            }
        }

        return d;
    }

    public static boolean evalCheck404(Object obj, Object obj2, double d, Object obj3, Object obj4) {
        Object obj5 = obj;
        Object obj6 = obj2;
        double d2 = d;
        Object obj7 = obj3;
        Object obj8 = obj4;
        Object protectLootValue = ((AutoCrystallModule)obj).protectLootSetting.getValue();
        if (!(Boolean)protectLootValue) {
            return false;
        }

        for (Object obj9 : (List)resolveObject468(obj)) {
            ItemEntity obj10 = (ItemEntity)obj9;
            if (!obj10.isRemoved()) {
                double obj11 = obj10.distanceToSqr((Vec3)obj6);
                double d3 = d2 * d2;
                int i = obj11 != d3 ? (!Double.isNaN(obj11) && !Double.isNaN(d3) ? Double.compare(obj11, d3) : -1) : 0;
                if (i <= 0) {
                    float obj12 = calcScalar119(obj6, d2, obj10, obj7, obj8);
                    Map map = ((AutoCrystallModule)obj5).table69;
                    Integer id = obj10.getId();
                    Integer i2 = 5;
                    Object orDefault = map.getOrDefault(id, i2);
                    if ((int)(((Integer)orDefault).intValue() - obj12) <= 1) {
                        return true;
                    }
                }
            }
        }

        return false;
    }

    public static boolean runStep387(Object obj, double d) {
        if (obj == null) {
            return false;
        }

        if (!((Player)obj).isAlive()) {
            return false;
        }

        int obj2 = d != 0.0 ? (!Double.isNaN(d) && !Double.isNaN(0.0) ? Double.compare(d, 0.0) : -1) : 0;
        if (obj2 <= 0) {
            return false;
        }

        double obj3 = d + 0.5;
        float health = ((Player)obj).getHealth();
        float absorptionAmount = ((Player)obj).getAbsorptionAmount();
        double d2 = health + absorptionAmount;
        int i = obj3 != d2 ? (!Double.isNaN(obj3) && !Double.isNaN(d2) ? Double.compare(obj3, d2) : -1) : 0;
        return i >= 0;
    }

    public static boolean evalCheck25(Object obj, Object obj2, Object obj3) {
        if (((AutoCrystallModule)obj).entries73.isEmpty()) {
            return false;
        }

        float explosionResistance = ((BlockState)obj3).getBlock().getExplosionResistance();
        int i = explosionResistance != 600.0F
            ? (!Float.isNaN(explosionResistance) && !Float.isNaN(600.0F) ? Float.compare(explosionResistance, 600.0F) : -1)
            : 0;
        if (i >= 0) {
            return false;
        }

        Vec3 obj4 = Vec3.atCenterOf((Vec3i)obj2);

        for (Object obj5 : ((AutoCrystallModule)obj).entries73) {
            AutoCrystallModule.PendingBlast obj6 = (AutoCrystallModule.PendingBlast)obj5;
            double d = obj6.position1.distanceToSqr(obj4);
            double d2 = obj6.coord38 + 1.5;
            double d3 = obj6.coord38 + 1.5;
            double d4 = d2 * d3;
            int i2 = d != d4 ? (!Double.isNaN(d) && !Double.isNaN(d4) ? Double.compare(d, d4) : 1) : 0;
            if (i2 <= 0) {
                return true;
            }
        }

        return false;
    }

    public static boolean evalCheck118(double d, double d2) {
        int obj = d != d2 ? (!Double.isNaN(d) && !Double.isNaN(d2) ? Double.compare(d, d2) : -1) : 0;
        if (obj < 0) {
            return false;
        }

        double obj2 = 1.0 - d2;
        int i = d != obj2 ? (!Double.isNaN(d) && !Double.isNaN(obj2) ? Double.compare(d, obj2) : 1) : 0;
        return i <= 0;
    }

    public static Object resolveObject273(Object obj, Object obj2, Object obj3, Object obj4, Object obj5, double d) {
        Object throughWallsValue = ((AutoCrystallModule)obj).throughWallsSetting.getValue();
        if ((Boolean)throughWallsValue) {
            return runStep40(obj, obj2, obj3, obj4, obj5, d);
        } else {
            Vec3 obj6 = Vec3.atCenterOf((Vec3i)obj4);
            double d2 = ((Direction)obj5).getStepX() * 0.5;
            double d3 = ((Direction)obj5).getStepY() * 0.5;
            double d4 = ((Direction)obj5).getStepZ() * 0.5;
            Vec3 vec = obj6.add(d2, d3, d4);
            Vec3 eyePosition = ((LocalPlayer)obj3).getEyePosition();
            double d5 = eyePosition.distanceToSqr(vec);
            double d6 = d * d;
            int i = d5 != d6 ? (!Double.isNaN(d5) && !Double.isNaN(d6) ? Double.compare(d5, d6) : -1) : 0;
            if (i > 0) {
                return null;
            } else {
                double stepX = ((Direction)obj5).getStepX();
                double d7 = -0.001;
                double d8 = stepX * d7;
                double stepY = ((Direction)obj5).getStepY();
                double d9 = -0.001;
                double d10 = stepY * d9;
                double stepZ = ((Direction)obj5).getStepZ();
                double d11 = -0.001;
                double d12 = stepZ * d11;
                Vec3 vec2 = vec.add(d8, d10, d12);
                Block outline = Block.OUTLINE;
                Fluid none = Fluid.NONE;
                ClipContext clipContext = new ClipContext(eyePosition, vec2, outline, none, (Entity)obj3);
                BlockHitResult blockHitResult = ((ClientLevel)obj2).clip(clipContext);
                Type type = blockHitResult.getType();
                Type block = Type.BLOCK;
                if (type == block && blockHitResult.getBlockPos().equals(obj4) && blockHitResult.getDirection() == obj5) {
                    return new BlockHitResult(vec, (Direction)obj5, (BlockPos)obj4, false);
                } else {
                    return null;
                }
            }
        }
    }

    public static Function readValue569(DamageSource damageSource) {
        return resolveFunction59(damageSource);
    }

    public static boolean evalCheck216(Object obj, Object obj2, Object obj3) {
        Object obj4 = obj;
        Object obj5 = obj3;

        for (Object obj6 : ((ClientLevel)obj2).players()) {
            Player obj7 = (Player)obj6;
            Object obj8 = ((AutoCrystallModule)obj4).state197;
            if (obj7 != obj8 && !obj7.isRemoved() && !obj7.isSpectator()) {
                Vec3 center = ((AABB)obj5).getCenter();
                double d = obj7.distanceToSqr(center);
                int i = d != 36.0 ? (!Double.isNaN(d) && !Double.isNaN(36.0) ? Double.compare(d, 36.0) : -1) : 0;
                if (i <= 0) {
                    AABB boundingBox = obj7.getBoundingBox();
                    InterpolationHandler interpolation = obj7.getInterpolation();
                    if (interpolation != null && interpolation.hasActiveInterpolation()) {
                        Vec3 obj9 = interpolation.target().position();
                        Vec3 vec = obj7.position();
                        Vec3 vec2 = obj9.subtract(vec);
                        if (boundingBox.move(vec2).inflate(0.05).intersects((AABB)obj5)) {
                            return true;
                        }
                    }

                    Vec3 obj10 = AutoCrystallModule.Profile.readFeet((AutoCrystallModule.Profile)resolveObject724(obj4, obj7));
                    Vec3 vec3 = obj7.position();
                    Vec3 vec4 = obj10.subtract(vec3);
                    if (boundingBox.move(vec4).inflate(0.05).intersects((AABB)obj5)) {
                        return true;
                    }
                }
            }
        }

        return false;
    }

    public static Object resolveObject468(Object obj) {
        Object obj2 = ((AutoCrystallModule)obj).state197;
        int i;
        if (obj2 == null) {
            i = 0;
        } else {
            i = ((LocalPlayer)((AutoCrystallModule)obj).state197).tickCount;
        }

        int obj3 = ((AutoCrystallModule)obj).count477;
        if (i == obj3) {
            return ((AutoCrystallModule)obj).entries74;
        } else {
            ((AutoCrystallModule)obj).count477 = i;
            if (((AutoCrystallModule)obj).state197 != null && ((AutoCrystallModule)obj).state198 != null) {
                DamageSource obj5 = ((ClientLevel)((AutoCrystallModule)obj).state198).damageSources().explosion((Entity)null, (Entity)null);
                Object obj6 = ((AutoCrystallModule)obj).state198;
                Class<ItemEntity> clazz = ItemEntity.class;
                AABB box = ((LocalPlayer)((AutoCrystallModule)obj).state197).getBoundingBox().inflate(20.0);
                Predicate pred = resolvePredicate173(obj5);
                List entitiesOfClass = ((ClientLevel)obj6).getEntitiesOfClass(clazz, box, pred);
                ((AutoCrystallModule)obj).entries74 = entitiesOfClass;
                return entitiesOfClass;
            } else {
                List obj4 = List.of();
                ((AutoCrystallModule)obj).entries74 = obj4;
                return obj4;
            }
        }
    }

    public static boolean evalCheck290(Object obj, Object obj2, Object obj3, Object obj4, Object obj5) {
        BlockPos obj6 = ((BlockPos)obj3).above();
        if (!((ClientLevel)obj2).isEmptyBlock(obj6)) {
            return false;
        }

        double x = ((BlockPos)obj3).getX();
        double d = ((BlockPos)obj3).getY() + 1;
        double z = ((BlockPos)obj3).getZ();
        double d2 = ((BlockPos)obj3).getX() + 1;
        double d3 = ((BlockPos)obj3).getY() + 3;
        double d4 = ((BlockPos)obj3).getZ() + 1;
        AABB aabb = new AABB(x, d, z, d2, d3, d4);
        Entity entity = (Entity)null;
        Predicate pred = resolvePredicate21((Entity)obj5);
        return ((ClientLevel)obj2).getEntities(entity, aabb, pred).isEmpty() && !evalCheck216(obj, obj2, aabb);
    }

    public static boolean evalCheck297(Object obj, Object obj2, double d) {
        double obj3 = d + 1.0;
        float health = ((LocalPlayer)obj2).getHealth();
        float absorptionAmount = ((LocalPlayer)obj2).getAbsorptionAmount();
        double d2 = health + absorptionAmount;
        int i = obj3 != d2 ? (!Double.isNaN(obj3) && !Double.isNaN(d2) ? Double.compare(obj3, d2) : 1) : 0;
        return i < 0;
    }

    public static boolean evalCheck377(Object obj, Object obj2) {
        Object auraComboValue = ((AutoCrystallModule)obj).auraComboSetting.getValue();
        if (!(Boolean)auraComboValue || obj2 == null) {
            return false;
        }

        if (((AutoCrystallModule)obj).state197 == null) {
            return false;
        }

        int id = ((Player)obj2).getId();
        int i = ((AutoCrystallModule)obj).count460;
        if (id != i) {
            return false;
        }

        int tickCount = ((LocalPlayer)((AutoCrystallModule)obj).state197).tickCount;
        int i2 = ((AutoCrystallModule)obj).count461;
        int i3 = tickCount - i2;
        int i4 = calcNum79(obj);
        int i5 = 20 + i4;
        return i3 <= i5;
    }

    public static Object resolveObject724(Object obj, Object obj2) {
        Object obj3 = obj2;
        Object obj4 = ((AutoCrystallModule)obj).state197;
        int i;
        if (obj4 == null) {
            i = 0;
        } else {
            i = ((LocalPlayer)((AutoCrystallModule)obj).state197).tickCount;
        }

        Map obj5 = ((AutoCrystallModule)obj).table68;
        Integer id = ((Player)obj2).getId();
        Object obj6 = obj5.get(id);
        AutoCrystallModule.Profile profile2 = (AutoCrystallModule.Profile)obj6;
        if (profile2 != null && AutoCrystallModule.Profile.readPlayer(profile2) == obj2 && AutoCrystallModule.Profile.readStamp(profile2) == i) {
            Vec3 obj7 = AutoCrystallModule.Profile.readSeen(profile2);
            Vec3 vec = ((Player)obj2).position();
            if (obj7.equals(vec)) {
                return profile2;
            }
        }

        Object obj8 = resolveObject268(obj, obj2);
        int i2 = 25;
        Holder resistance = MobEffects.RESISTANCE;
        if (((Player)obj2).hasEffect(resistance)) {
            Holder resistance2 = MobEffects.RESISTANCE;
            int i3 = (((Player)obj2).getEffect(resistance2).getAmplifier() + 1) * 5;
            i2 -= i3;
        }

        RegistryAccess obj9 = ((Player)obj2).level().registryAccess();
        ResourceKey enchantment = Registries.ENCHANTMENT;
        Registry registry = obj9.lookupOrThrow(enchantment);
        ResourceKey protection = Enchantments.PROTECTION;
        Object obj10 = registry.get(protection).orElse(null);
        Reference reference = (Reference)obj10;
        ResourceKey blastProtection = Enchantments.BLAST_PROTECTION;
        Object obj11 = registry.get(blastProtection).orElse(null);
        Reference reference2 = (Reference)obj11;
        int i4 = 0;
        EquipmentSlot[] equipmentSlotArr = equipmentSlotArray4;
        int length = Array.getLength(equipmentSlotArr);

        for (int i5 = 0; i5 < length; i5++) {
            Object obj12 = equipmentSlotArr[i5];
            ItemStack itemBySlot = ((Player)obj3).getItemBySlot((EquipmentSlot)obj12);
            if (!itemBySlot.isEmpty()) {
                int obj13;
                if (reference == null) {
                    obj13 = 0;
                } else {
                    obj13 = EnchantmentHelper.getItemEnchantmentLevel(reference, itemBySlot);
                }

                int obj14 = i4 + obj13;
                int i6;
                if (reference2 == null) {
                    i6 = 0;
                } else {
                    i6 = EnchantmentHelper.getItemEnchantmentLevel(reference2, itemBySlot);
                }

                int obj15 = i6 * 2;
                i4 = obj14 + obj15;
            }
        }

        Object obj16 = ((AutoCrystallModule)obj).state197;
        ItemStack stack;
        if (obj3 == obj16) {
            stack = null;
        } else {
            stack = ((Player)obj3).getItemBlockingWith();
        }

        BlocksAttacks obj17;
        if (stack == null) {
            obj17 = null;
        } else {
            DataComponentType blocksAttacks = DataComponents.BLOCKS_ATTACKS;
            Object obj18 = stack.get(blocksAttacks);
            obj17 = (BlocksAttacks)obj18;
        }

        Vec3 obj19 = ((Player)obj3).position();
        Vec3 vec2 = ((Player)obj3).position().add((Vec3)obj8);
        AABB box = ((Player)obj3).getBoundingBox().move((Vec3)obj8);
        float armorValue = ((Player)obj3).getArmorValue();
        Holder armorToughness = Attributes.ARMOR_TOUGHNESS;
        float attributeValue = (float)((Player)obj3).getAttributeValue(armorToughness);
        int i7 = Mth.clamp(i4, 0, 20);
        float yHeadRot = ((Player)obj3).getYHeadRot();
        Vec3 vec3 = Entity.calculateViewVector(0.0F, yHeadRot);
        AutoCrystallModule.Profile profile = new AutoCrystallModule.Profile(
            (Player)obj3, i, obj19, vec2, box, armorValue, attributeValue, i7, i2, obj17, vec3
        );
        if (((AutoCrystallModule)obj).table68.size() > 64) {
            ((AutoCrystallModule)obj).table68.clear();
        }

        Map obj20 = ((AutoCrystallModule)obj).table68;
        Integer id2 = ((Player)obj3).getId();
        obj20.put(id2, profile);
        return profile;

    }

    public static Object runStep40(Object obj, Object obj2, Object obj3, Object obj4, Object obj5, double d) {
        Vec3 eyePosition = ((LocalPlayer)obj3).getEyePosition();
        Block outline = Block.OUTLINE;
        Fluid none = Fluid.NONE;
        ClipContext clipContext = new ClipContext(eyePosition, eyePosition, outline, none, (Entity)obj3);
        BlockState blockState = ((ClientLevel)obj2).getBlockState((BlockPos)obj4);
        VoxelShape blockShape = clipContext.getBlockShape(blockState, (BlockGetter)obj2, (BlockPos)obj4);
        if (blockShape.isEmpty()) {
            return null;
        }

        AABB obj6 = blockShape.bounds();
        Vec3 center = obj6.getCenter();
        double x = ((BlockPos)obj4).getX();
        double y = ((BlockPos)obj4).getY();
        double z = ((BlockPos)obj4).getZ();
        Vec3 vec = center.add(x, y, z);
        double stepX = ((Direction)obj5).getStepX();
        double xsize = obj6.getXsize();
        double d2 = stepX * xsize * 0.5;
        double stepY = ((Direction)obj5).getStepY();
        double ysize = obj6.getYsize();
        double d3 = stepY * ysize * 0.5;
        double stepZ = ((Direction)obj5).getStepZ();
        double zsize = obj6.getZsize();
        double d4 = stepZ * zsize * 0.5;
        Vec3 vec2 = vec.add(d2, d3, d4);
        double stepX2 = ((Direction)obj5).getStepX();
        double stepY2 = ((Direction)obj5).getStepY();
        double stepZ2 = ((Direction)obj5).getStepZ();
        Vec3 vec3 = new Vec3(stepX2, stepY2, stepZ2);
        double d5 = eyePosition.subtract(vec2).dot(vec3);
        int i = d5 != 1.0E-6 ? (!Double.isNaN(d5) && !Double.isNaN(1.0E-6) ? Double.compare(d5, 1.0E-6) : 1) : 0;
        if (i > 0) {
            double obj7 = eyePosition.distanceToSqr(vec2);
            double d6 = d * d;
            int i2 = obj7 != d6 ? (!Double.isNaN(obj7) && !Double.isNaN(d6) ? Double.compare(obj7, d6) : -1) : 0;
            if (i2 <= 0) {
                Vec3 obj8 = vec3.scale(0.001);
                Vec3 vec4 = vec2.subtract(obj8);
                BlockHitResult blockHitResult = blockShape.clip(eyePosition, vec4, (BlockPos)obj4);
                if (blockHitResult != null && !blockHitResult.isInside() && blockHitResult.getDirection() == obj5) {
                    Vec3 location = blockHitResult.getLocation();
                    double d7 = eyePosition.distanceToSqr(location);
                    double d8 = d * d;
                    int i3 = d7 != d8 ? (!Double.isNaN(d7) && !Double.isNaN(d8) ? Double.compare(d7, d8) : 1) : 0;
                    if (i3 <= 0) {
                        return blockHitResult;
                    }
                }

                return null;
            }
        }

        return null;
    }

    public static Object resolveObject268(Object obj, Object obj2) {
        Object obj3 = ((AutoCrystallModule)obj).state197;
        if (obj2 != obj3) {
            Object movementPredictionValue = ((AutoCrystallModule)obj).movementPredictionSetting.getValue();
            if ((Boolean)movementPredictionValue) {
                InterpolationHandler interpolation = ((Player)obj2).getInterpolation();
                Vec3 vec;
                if (interpolation != null && interpolation.hasActiveInterpolation()) {
                    vec = interpolation.target().position();
                } else {
                    vec = ((Player)obj2).position();
                }

                Vec3 knownSpeed = ((Player)obj2).getKnownSpeed();
                int i = calcNum79(obj) + 1;
                double d = 0.0;
                if (evalCheck377(obj, obj2) && !((Player)obj2).onGround()) {
                    double y = knownSpeed.y;

                    for (int i2 = 0; i2 < i; i2++) {
                        d += y;
                        y = (y - 0.08) * 0.98;
                    }
                }

                Vec3 obj4 = ((Player)obj2).position();
                Vec3 vec2 = vec.subtract(obj4);
                double x = knownSpeed.x;
                double d2 = i;
                double d3 = x * d2;
                double z = knownSpeed.z;
                double d4 = i;
                double d5 = z * d4;
                Vec3 vec3 = vec2.add(d3, d, d5);
                double d6 = vec3.length();
                int i3 = d6 != 1.0E-4 ? (!Double.isNaN(d6) && !Double.isNaN(1.0E-4) ? Double.compare(d6, 1.0E-4) : 1) : 0;
                if (i3 < 0) {
                    return Vec3.ZERO;
                }

                int obj5 = d6 != 1.5 ? (!Double.isNaN(d6) && !Double.isNaN(1.5) ? Double.compare(d6, 1.5) : -1) : 0;
                if (obj5 > 0) {
                    double obj6 = 1.5 / d6;
                    vec3 = vec3.scale(obj6);
                }

                Level obj7 = ((Player)obj2).level();
                AABB box = ((Player)obj2).getBoundingBox().move(vec3);
                if (!obj7.noCollision((Entity)obj2, box)) {
                    vec3 = Vec3.ZERO;
                }

                return vec3;
            }
        }

        return Vec3.ZERO;
    }

    public static Predicate<AbstractClientPlayer> makeReturn110(AutoCrystallModule autoCrystallModule, Player player, Minecraft mc, LocalPlayer player2, double d) {
        return (_p0) -> AutoCrystallModule.readValue354(autoCrystallModule, player, mc, player2, d, (AbstractClientPlayer)_p0);
    }

    public static ToDoubleFunction makeReturn111(LocalPlayer player) {
        return (_p0) -> AutoCrystallModule.readValue355(player, (Player)_p0);
    }

    public static Predicate<ItemEntity> makeReturn112(DamageSource damageSource) {
        return (_p0) -> AutoCrystallModule.readValue356(damageSource, (ItemEntity)_p0);
    }

    public static Predicate<Integer> makeReturn113(ClientLevel level) {
        return (_p0) -> AutoCrystallModule.readValue357(level, (Integer)_p0);
    }

    public static Predicate<AbstractClientPlayer> makeReturn114(AutoCrystallModule autoCrystallModule, Minecraft mc, LocalPlayer player, double d) {
        return (_p0) -> AutoCrystallModule.readValue358(autoCrystallModule, mc, player, d, (AbstractClientPlayer)_p0);
    }

    public static ToDoubleFunction makeReturn115(LocalPlayer player) {
        return (_p0) -> AutoCrystallModule.readValue359(player, (Player)_p0);
    }

    public static Predicate<Entity> makeReturn116(Entity entity) {
        return (_p0) -> AutoCrystallModule.readValue361(entity, (Entity)_p0);
    }

    public static Function<HolderSet, Boolean> makeReturn117(DamageSource damageSource) {
        return (_p0) -> AutoCrystallModule.readValue363(damageSource, (HolderSet)_p0);
    }

    public static Predicate<ItemEntity> makeReturn118(DamageSource damageSource) {
        return (_p0) -> AutoCrystallModule.readValue364(damageSource, (ItemEntity)_p0);
    }

    public static Predicate<Entity> makeReturn119(AutoCrystallModule.ActionPlan actionPlan) {
        return (_p0) -> AutoCrystallModule.readValue365(actionPlan, (Entity)_p0);
    }

    public static Runnable makeReturn120(Minecraft mc, int i, int i2, LocalPlayer player) {
        return () -> { AutoCrystallModule.writeValue222(mc, i, i2, player); };
    }

    public static Runnable makeReturn121(Minecraft mc, int i, LocalPlayer player) {
        return () -> { AutoCrystallModule.writeValue223(mc, i, player); };
    }

    public static Runnable makeReturn122(Minecraft mc, int i, int i2, LocalPlayer player) {
        return () -> { AutoCrystallModule.writeValue224(mc, i, i2, player); };
    }

    public static Predicate<Item> makeReturn123(AutoCrystallModule autoCrystallModule, LocalPlayer player) {
        return (_p0) -> AutoCrystallModule.readValue366(autoCrystallModule, player, (Item)_p0);
    }

    public static Runnable makeReturn124(AutoCrystallModule autoCrystallModule, List list, LocalPlayer player, Minecraft mc) {
        return () -> { AutoCrystallModule.writeValue225(autoCrystallModule, list, player, mc); };
    }

    public static Predicate<AutoCrystallModule.BorrowedSlot> makeReturn125(int i) {
        return (_p0) -> AutoCrystallModule.readValue367(i, (AutoCrystallModule.BorrowedSlot)_p0);
    }

    public static Runnable makeReturn126(AutoCrystallModule autoCrystallModule, Minecraft mc) {
        return () -> { AutoCrystallModule.writeValue226(autoCrystallModule, mc); };
    }

    public static Predicate<Integer> makeReturn127(int i) {
        return (_p0) -> AutoCrystallModule.readValue369(i, (Integer)_p0);
    }

    public static Predicate<AutoCrystallModule.PendingBlast> makeReturn128(LocalPlayer player, int i) {
        return (_p0) -> AutoCrystallModule.readValue370(player, i, (AutoCrystallModule.PendingBlast)_p0);
    }

    public static Predicate<EndCrystal> makeReturn129(int i) {
        return (_p0) -> AutoCrystallModule.readValue371(i, (EndCrystal)_p0);
    }

    public static boolean readValue354(AutoCrystallModule autoCrystallModule, Player player, Minecraft mc, LocalPlayer player2, double d, AbstractClientPlayer abstractClientPlayer) {
        return autoCrystallModule.lmb_growImpatient_0(player, mc, player2, d, abstractClientPlayer);
    }

    public static double readValue355(LocalPlayer player, Player player2) {
        return lmb_growImpatient_1(player, player2);
    }

    public static boolean readValue356(DamageSource damageSource, ItemEntity itemEntity) {
        return lmb_onExplosion_0(damageSource, itemEntity);
    }

    public static boolean readValue357(ClientLevel level, Integer i) {
        return lmb_onExplosion_1(level, i);
    }

    public static boolean readValue358(AutoCrystallModule autoCrystallModule, Minecraft mc, LocalPlayer player, double d, AbstractClientPlayer abstractClientPlayer) {
        return autoCrystallModule.lmb_findTarget_0(mc, player, d, abstractClientPlayer);
    }

    public static double readValue359(LocalPlayer player, Player player2) {
        return lmb_findTarget_1(player, player2);
    }

    public static boolean readValue360(EndCrystal endCrystal) {
        return lmb_findBreakPlan_0(endCrystal);
    }

    public static boolean readValue361(Entity entity, Entity entity2) {
        return lmb_canOccupyCrystal_0(entity, entity2);
    }

    public static boolean readValue362(Entity entity) {
        return lmb_canPlaceObsidian_0(entity);
    }

    public static Boolean readValue363(DamageSource damageSource, HolderSet holderSet) {
        return lmb_shieldBlock_0(damageSource, holderSet);
    }

    public static boolean readValue364(DamageSource damageSource, ItemEntity itemEntity) {
        return lmb_nearbyLoot_0(damageSource, itemEntity);
    }

    public static boolean readValue365(AutoCrystallModule.ActionPlan actionPlan, Entity entity) {
        return lmb_aimsAtPlan_0(actionPlan, entity);
    }

    public static void writeValue222(Minecraft mc, int i, int i2, LocalPlayer player) {
        lmb_prepareItem_0(mc, i, i2, player);
    }

    public static void writeValue223(Minecraft mc, int i, LocalPlayer player) {
        lmb_prepareDetonation_0(mc, i, player);
    }

    public static void writeValue224(Minecraft mc, int i, int i2, LocalPlayer player) {
        lmb_prepareDetonation_1(mc, i, i2, player);
    }

    public static boolean readValue366(AutoCrystallModule autoCrystallModule, LocalPlayer player, Item item) {
        return autoCrystallModule.lmb_prepareMaterials_0(player, item);
    }

    public static void writeValue225(AutoCrystallModule autoCrystallModule, List list, LocalPlayer player, Minecraft mc) {
        autoCrystallModule.lmb_prepareMaterials_1(list, player, mc);
    }

    public static boolean readValue367(int i, AutoCrystallModule.BorrowedSlot borrowedSlot) {
        return lmb_borrowedHotbar_0(i, borrowedSlot);
    }

    public static void writeValue226(AutoCrystallModule autoCrystallModule, Minecraft mc) {
        autoCrystallModule.lmb_restoreSupplies_0(mc);
    }

    public static boolean readValue368(EndCrystal endCrystal) {
        return lmb_updateCommittedCrystal_0(endCrystal);
    }

    public static boolean readValue369(int i, Integer i2) {
        return lmb_rejectBase_0(i, i2);
    }

    public static boolean readValue370(LocalPlayer player, int i, AutoCrystallModule.PendingBlast pendingBlast) {
        return lmb_updatePending_0(player, i, pendingBlast);
    }

    public static boolean readValue371(int i, EndCrystal endCrystal) {
        return lmb_updatePending_1(i, endCrystal);
    }

    static {
        EquipmentSlot[] obj = new EquipmentSlot[4];
        EquipmentSlot head = EquipmentSlot.HEAD;
        obj[0] = head;
        EquipmentSlot chest = EquipmentSlot.CHEST;
        obj[1] = chest;
        EquipmentSlot legs = EquipmentSlot.LEGS;
        obj[2] = legs;
        EquipmentSlot feet = EquipmentSlot.FEET;
        obj[3] = feet;
        equipmentSlotArray4 = obj;
    }

    public enum Action {
        OBSIDIAN,
        CRYSTAL,
        BREAK,
        ANCHOR,
        CHARGE,
        DETONATE;

        public static Object resolveObject158(Object obj) {
            Enum obj2 = Enum.valueOf(AutoCrystallModule.Action.class, (String)obj);
            return (AutoCrystallModule.Action)obj2;
        }

        public static Object resolveObject247() {
            return (AutoCrystallModule.Action[])values().clone();
        }

        public static Object resolveObject574() {
            AutoCrystallModule.Action[] obj = new AutoCrystallModule.Action[6];
            AutoCrystallModule.Action obsidian = OBSIDIAN;
            obj[0] = obsidian;
            AutoCrystallModule.Action crystal = CRYSTAL;
            obj[1] = crystal;
            AutoCrystallModule.Action action = BREAK;
            obj[2] = action;
            AutoCrystallModule.Action anchor = ANCHOR;
            obj[3] = anchor;
            AutoCrystallModule.Action charge = CHARGE;
            obj[4] = charge;
            AutoCrystallModule.Action detonate = DETONATE;
            obj[5] = detonate;
            return obj;
        }

        public static boolean evalCheck228(Object obj) {
            AutoCrystallModule.Action anchor = ANCHOR;
            if (obj == anchor) {
                return true;
            }

            AutoCrystallModule.Action charge = CHARGE;
            if (obj == charge) {
                return true;
            }

            AutoCrystallModule.Action detonate = DETONATE;
            return obj == detonate;
        }

        public static boolean evalCheck358(Object obj) {
            AutoCrystallModule.Action crystal = CRYSTAL;
            if (obj == crystal) {
                return true;
            }

            AutoCrystallModule.Action charge = CHARGE;
            if (obj == charge) {
                return true;
            }

            AutoCrystallModule.Action detonate = DETONATE;
            return obj == detonate;
        }
    }

    public record ActionPlan(
        AutoCrystallModule.Action action,
        BlockPos base,
        BlockHitResult hit,
        EndCrystal crystal,
        Vec3 aim,
        double score,
        double enemyDamage,
        double rawDamage,
        boolean hold
    ) {
        @Override
        public final String toString() {
            return (String)toStringImpl(this);
        }

        @Override
        public final int hashCode() {
            return hashCodeImpl(this);
        }

        @Override
        public final boolean equals(Object obj) {
            return equalsImpl(this, obj);
        }

        public AutoCrystallModule.Action action() {
            return (AutoCrystallModule.Action)actionImpl(this);
        }

        public BlockPos base() {
            return (BlockPos)baseImpl(this);
        }

        public BlockHitResult hit() {
            return (BlockHitResult)hitImpl(this);
        }

        public EndCrystal crystal() {
            return (EndCrystal)crystalImpl(this);
        }

        public Vec3 aim() {
            return (Vec3)aimImpl(this);
        }

        public double score() {
            return scoreImpl(this);
        }

        public double enemyDamage() {
            return enemyDamageImpl(this);
        }

        public double rawDamage() {
            return rawDamageImpl(this);
        }

        public boolean hold() {
            return holdImpl(this);
        }

        private static String buildText90(AutoCrystallModule.ActionPlan actionPlan) {
            return RecordSupport.toString(
                actionPlan,
                AutoCrystallModule.ActionPlan.class,
                "action;base;hit;crystal;aim;score;enemyDamage;rawDamage;hold",
                "1:action\n1:base\n1:hit\n1:crystal\n1:aim\n1:score\n1:enemyDamage\n1:rawDamage\n1:hold"
            );
        }

        private static int calcNum302(AutoCrystallModule.ActionPlan actionPlan) {
            return RecordSupport.hashCode(
                actionPlan,
                AutoCrystallModule.ActionPlan.class,
                "action;base;hit;crystal;aim;score;enemyDamage;rawDamage;hold",
                "1:action\n1:base\n1:hit\n1:crystal\n1:aim\n1:score\n1:enemyDamage\n1:rawDamage\n1:hold"
            );
        }

        private static boolean evalCheck501(AutoCrystallModule.ActionPlan actionPlan, Object obj) {
            return RecordSupport.equals(
                actionPlan,
                obj,
                AutoCrystallModule.ActionPlan.class,
                "action;base;hit;crystal;aim;score;enemyDamage;rawDamage;hold",
                "1:action\n1:base\n1:hit\n1:crystal\n1:aim\n1:score\n1:enemyDamage\n1:rawDamage\n1:hold"
            );
        }

        public static EndCrystal readCrystal2(AutoCrystallModule.ActionPlan actionPlan) {
            return actionPlan.crystal;
        }

        public static boolean readHold2(AutoCrystallModule.ActionPlan actionPlan) {
            return actionPlan.hold;
        }

        public static AutoCrystallModule.Action readAction(AutoCrystallModule.ActionPlan actionPlan) {
            return actionPlan.action;
        }

        public static Vec3 readAim(AutoCrystallModule.ActionPlan actionPlan) {
            return actionPlan.aim;
        }

        public static Object actionImpl(Object instance) {
            return ((AutoCrystallModule.ActionPlan)instance).action;
        }

        public static Object aimImpl(Object instance) {
            return ((AutoCrystallModule.ActionPlan)instance).aim;
        }

        public static Object baseImpl(Object instance) {
            return ((AutoCrystallModule.ActionPlan)instance).base;
        }

        public static Object crystalImpl(Object instance) {
            return ((AutoCrystallModule.ActionPlan)instance).crystal;
        }

        public static double enemyDamageImpl(Object instance) {
            return ((AutoCrystallModule.ActionPlan)instance).enemyDamage;
        }

        public static boolean equalsImpl(Object instance, Object obj) {
            return evalCheck501((AutoCrystallModule.ActionPlan)instance, obj);
        }

        public static int hashCodeImpl(Object instance) {
            return calcNum302((AutoCrystallModule.ActionPlan)instance);
        }

        public static Object hitImpl(Object instance) {
            return ((AutoCrystallModule.ActionPlan)instance).hit;
        }

        public static boolean holdImpl(Object instance) {
            return ((AutoCrystallModule.ActionPlan)instance).hold;
        }

        public static double rawDamageImpl(Object instance) {
            return ((AutoCrystallModule.ActionPlan)instance).rawDamage;
        }

        public static double scoreImpl(Object instance) {
            return ((AutoCrystallModule.ActionPlan)instance).score;
        }

        public static Object toStringImpl(Object instance) {
            return buildText90((AutoCrystallModule.ActionPlan)instance);
        }

        public static BlockPos readBase(AutoCrystallModule.ActionPlan actionPlan) {
            return actionPlan.base;
        }

        public static double readEnemyDamage2(AutoCrystallModule.ActionPlan actionPlan) {
            return actionPlan.enemyDamage;
        }

        public static Object resolveObject347(Object obj) {
            AutoCrystallModule.Action action = ((AutoCrystallModule.ActionPlan)obj).action;
            BlockPos base = ((AutoCrystallModule.ActionPlan)obj).base;
            BlockHitResult hit = ((AutoCrystallModule.ActionPlan)obj).hit;
            EndCrystal crystal = ((AutoCrystallModule.ActionPlan)obj).crystal;
            Vec3 aim = ((AutoCrystallModule.ActionPlan)obj).aim;
            double score = ((AutoCrystallModule.ActionPlan)obj).score;
            double enemyDamage = ((AutoCrystallModule.ActionPlan)obj).enemyDamage;
            double rawDamage = ((AutoCrystallModule.ActionPlan)obj).rawDamage;
            return new AutoCrystallModule.ActionPlan(action, base, hit, crystal, aim, score, enemyDamage, rawDamage, true);
        }

        public static boolean evalCheck219(Object obj, Object obj2, Object obj3) {
            if (obj2 == null) {
                return false;
            }

            if (obj3 == null) {
                return true;
            }

            double enemyDamage = ((AutoCrystallModule.ActionPlan)obj3).enemyDamage;
            if (AutoCrystallModule.runStep387(obj, enemyDamage)) {
                return false;
            }

            double enemyDamage2 = ((AutoCrystallModule.ActionPlan)obj2).enemyDamage;
            if (AutoCrystallModule.runStep387(obj, enemyDamage2)) {
                return true;
            }

            double enemyDamage3 = ((AutoCrystallModule.ActionPlan)obj2).enemyDamage;
            double d = ((AutoCrystallModule.ActionPlan)obj3).enemyDamage * 1.1 + 0.5;
            int i = enemyDamage3 != d ? (!Double.isNaN(enemyDamage3) && !Double.isNaN(d) ? Double.compare(enemyDamage3, d) : -1) : 0;
            return i >= 0;
        }

        public static double readScore3(AutoCrystallModule.ActionPlan actionPlan) {
            return actionPlan.score;
        }

        public static double readRawDamage3(AutoCrystallModule.ActionPlan actionPlan) {
            return actionPlan.rawDamage;
        }

        public static Object resolveObject730(Object obj, Object obj2, Object obj3, float f, float f2) {
            BlockHitResult obj5;
            label93: {
                Object obj4 = AutoCrystallModule.readPlaceDistanceSetting((AutoCrystallModule)obj).getValue();
                double d = ((Integer)obj4).intValue() / 10.0;
                double d2 = ((LocalPlayer)obj2).blockInteractionRange();
                double d3 = Math.min(d, d2);
                Vec3 eyePosition = ((LocalPlayer)obj2).getEyePosition();
                Vec3 vec = Entity.calculateViewVector(f2, f).scale(d3);
                Vec3 vec2 = eyePosition.add(vec);
                Block outline = Block.OUTLINE;
                Fluid none = Fluid.NONE;
                ClipContext clipContext = new ClipContext(eyePosition, vec2, outline, none, (Entity)obj2);
                obj5 = ((ClientLevel)AutoCrystallModule.readValue442((AutoCrystallModule)obj)).clip(clipContext);
                Type type = obj5.getType();
                Type block = Type.BLOCK;
                if (type == block) {
                    BlockPos blockPos = obj5.getBlockPos();
                    BlockPos blockPos2 = ((AutoCrystallModule.ActionPlan)obj3).hit.getBlockPos();
                    if (blockPos.equals(blockPos2)) {
                        if (AutoCrystallModule.Action.evalCheck358(((AutoCrystallModule.ActionPlan)obj3).action)) {
                            break label93;
                        }

                        Direction direction = obj5.getDirection();
                        Direction direction2 = ((AutoCrystallModule.ActionPlan)obj3).hit.getDirection();
                        if (direction == direction2) {
                            break label93;
                        }
                    }
                }

                Object obj6 = AutoCrystallModule.readThroughWallsSetting((AutoCrystallModule)obj).getValue();
                if (!(Boolean)obj6) {
                    return null;
                }

                BlockHitResult hit = ((AutoCrystallModule.ActionPlan)obj3).hit;
                Vec3 location = hit.getLocation();
                double d4 = eyePosition.distanceToSqr(location);
                double d5 = d3 * d3;
                int i = d4 != d5 ? (!Double.isNaN(d4) && !Double.isNaN(d5) ? Double.compare(d4, d5) : -1) : 0;
                if (i <= 0 && !hit.isInside()) {
                    Direction direction3 = hit.getDirection();
                    double stepX = direction3.getStepX();
                    double stepY = direction3.getStepY();
                    double stepZ = direction3.getStepZ();
                    Vec3 vec3 = new Vec3(stepX, stepY, stepZ);
                    if (!AutoCrystallModule.Action.evalCheck358(((AutoCrystallModule.ActionPlan)obj3).action)) {
                        Vec3 location2 = hit.getLocation();
                        double d6 = eyePosition.subtract(location2).dot(vec3);
                        int i2 = d6 != 1.0E-6 ? (!Double.isNaN(d6) && !Double.isNaN(1.0E-6) ? Double.compare(d6, 1.0E-6) : 1) : 0;
                        if (i2 <= 0) {
                            return null;
                        }
                    }

                    Object obj7 = AutoCrystallModule.readValue442((AutoCrystallModule)obj);
                    BlockPos blockPos3 = hit.getBlockPos();
                    BlockState blockState = ((ClientLevel)obj7).getBlockState(blockPos3);
                    Object obj8 = AutoCrystallModule.readValue442((AutoCrystallModule)obj);
                    BlockPos blockPos4 = hit.getBlockPos();
                    VoxelShape blockShape = clipContext.getBlockShape(blockState, (BlockGetter)obj8, blockPos4);
                    BlockPos blockPos5 = hit.getBlockPos();
                    BlockHitResult blockHitResult = blockShape.clip(eyePosition, vec2, blockPos5);
                    if (blockHitResult != null && !blockHitResult.isInside()) {
                        if (!AutoCrystallModule.Action.evalCheck358(((AutoCrystallModule.ActionPlan)obj3).action) && blockHitResult.getDirection() != direction3
                            )
                         {
                            return null;
                        }

                        Vec3 location3 = blockHitResult.getLocation();
                        double d7 = eyePosition.distanceToSqr(location3);
                        double d8 = d3 * d3;
                        int i3 = d7 != d8 ? (!Double.isNaN(d7) && !Double.isNaN(d8) ? Double.compare(d7, d8) : 1) : 0;
                        if (i3 <= 0) {
                            return blockHitResult;
                        }
                    }

                    return null;
                }

                return null;
            }

            if (!AutoCrystallModule.evalCheck190(obj, obj5)) {
                obj5 = null;
            }

            return obj5;
        }
    }

    public record BorrowedSlot(int source, int hotbar, ItemStack displaced, ItemStack material) {
        @Override
        public final String toString() {
            return (String)toStringImpl(this);
        }

        @Override
        public final int hashCode() {
            return hashCodeImpl(this);
        }

        @Override
        public final boolean equals(Object obj) {
            return equalsImpl(this, obj);
        }

        public int source() {
            Object instance = this;
            return ((AutoCrystallModule.BorrowedSlot)instance).source;
                }

        public int hotbar() {
            return hotbarImpl(this);
        }

        public ItemStack displaced() {
            Object instance = this;
            return (ItemStack)(((AutoCrystallModule.BorrowedSlot)instance).displaced);
                }

        public ItemStack material() {
            Object instance = this;
            return (ItemStack)(((AutoCrystallModule.BorrowedSlot)instance).material);
                }

        private static String buildText59(AutoCrystallModule.BorrowedSlot borrowedSlot) {
            return RecordSupport.toString(
                borrowedSlot, AutoCrystallModule.BorrowedSlot.class, "source;hotbar;displaced;material", "1:source\n1:hotbar\n1:displaced\n1:material"
            );
        }

        private static int calcNum282(AutoCrystallModule.BorrowedSlot borrowedSlot) {
            return RecordSupport.hashCode(
                borrowedSlot, AutoCrystallModule.BorrowedSlot.class, "source;hotbar;displaced;material", "1:source\n1:hotbar\n1:displaced\n1:material"
            );
        }

        private static boolean evalCheck545(AutoCrystallModule.BorrowedSlot borrowedSlot, Object obj) {
            return RecordSupport.equals(
                borrowedSlot, obj, AutoCrystallModule.BorrowedSlot.class, "source;hotbar;displaced;material", "1:source\n1:hotbar\n1:displaced\n1:material"
            );
        }

        public static int readHotbar(AutoCrystallModule.BorrowedSlot borrowedSlot) {
            return borrowedSlot.hotbar;
        }

        public static int readSource(AutoCrystallModule.BorrowedSlot borrowedSlot) {
            return borrowedSlot.source;
        }

        public static ItemStack readDisplaced(AutoCrystallModule.BorrowedSlot borrowedSlot) {
            return borrowedSlot.displaced;
        }

        public static ItemStack readMaterial(AutoCrystallModule.BorrowedSlot borrowedSlot) {
            return borrowedSlot.material;
        }

        public static boolean equalsImpl(Object instance, Object obj) {
            return evalCheck545((AutoCrystallModule.BorrowedSlot)instance, obj);
        }

        public static int hashCodeImpl(Object instance) {
            return calcNum282((AutoCrystallModule.BorrowedSlot)instance);
        }

        public static int hotbarImpl(Object instance) {
            return ((AutoCrystallModule.BorrowedSlot)instance).hotbar;
        }

        public static Object toStringImpl(Object instance) {
            return buildText59((AutoCrystallModule.BorrowedSlot)instance);
        }
    }

    public record BreakPlan(EndCrystal crystal, Vec3 position, double score, double enemyDamage, double rawDamage, boolean hold) {
        @Override
        public final String toString() {
            return (String)toStringImpl(this);
        }

        @Override
        public final int hashCode() {
            return hashCodeImpl(this);
        }

        @Override
        public final boolean equals(Object obj) {
            return equalsImpl(this, obj);
        }

        public EndCrystal crystal() {
            return (EndCrystal)crystalImpl(this);
        }

        public Vec3 position() {
            return (Vec3)positionImpl(this);
        }

        public double score() {
            return scoreImpl(this);
        }

        public double enemyDamage() {
            return enemyDamageImpl(this);
        }

        public double rawDamage() {
            return rawDamageImpl(this);
        }

        public boolean hold() {
            return holdImpl(this);
        }

        private static String buildText55(AutoCrystallModule.BreakPlan breakPlan) {
            return RecordSupport.toString(
                breakPlan,
                AutoCrystallModule.BreakPlan.class,
                "crystal;position;score;enemyDamage;rawDamage;hold",
                "1:crystal\n1:position\n1:score\n1:enemyDamage\n1:rawDamage\n1:hold"
            );
        }

        private static int calcNum233(AutoCrystallModule.BreakPlan breakPlan) {
            return RecordSupport.hashCode(
                breakPlan,
                AutoCrystallModule.BreakPlan.class,
                "crystal;position;score;enemyDamage;rawDamage;hold",
                "1:crystal\n1:position\n1:score\n1:enemyDamage\n1:rawDamage\n1:hold"
            );
        }

        private static boolean evalCheck500(AutoCrystallModule.BreakPlan breakPlan, Object obj) {
            return RecordSupport.equals(
                breakPlan,
                obj,
                AutoCrystallModule.BreakPlan.class,
                "crystal;position;score;enemyDamage;rawDamage;hold",
                "1:crystal\n1:position\n1:score\n1:enemyDamage\n1:rawDamage\n1:hold"
            );
        }

        public static Object crystalImpl(Object instance) {
            return ((AutoCrystallModule.BreakPlan)instance).crystal;
        }

        public static double enemyDamageImpl(Object instance) {
            return ((AutoCrystallModule.BreakPlan)instance).enemyDamage;
        }

        public static boolean equalsImpl(Object instance, Object obj) {
            return evalCheck500((AutoCrystallModule.BreakPlan)instance, obj);
        }

        public static int hashCodeImpl(Object instance) {
            return calcNum233((AutoCrystallModule.BreakPlan)instance);
        }

        public static boolean holdImpl(Object instance) {
            return ((AutoCrystallModule.BreakPlan)instance).hold;
        }

        public static Object positionImpl(Object instance) {
            return ((AutoCrystallModule.BreakPlan)instance).position;
        }

        public static double rawDamageImpl(Object instance) {
            return ((AutoCrystallModule.BreakPlan)instance).rawDamage;
        }

        public static double scoreImpl(Object instance) {
            return ((AutoCrystallModule.BreakPlan)instance).score;
        }

        public static Object toStringImpl(Object instance) {
            return buildText55((AutoCrystallModule.BreakPlan)instance);
        }

        public static EndCrystal readCrystal(AutoCrystallModule.BreakPlan breakPlan) {
            return breakPlan.crystal;
        }

        public static Vec3 readPosition(AutoCrystallModule.BreakPlan breakPlan) {
            return breakPlan.position;
        }

        public static double readScore(AutoCrystallModule.BreakPlan breakPlan) {
            return breakPlan.score;
        }

        public static double readEnemyDamage(AutoCrystallModule.BreakPlan breakPlan) {
            return breakPlan.enemyDamage;
        }

        public static double readRawDamage(AutoCrystallModule.BreakPlan breakPlan) {
            return breakPlan.rawDamage;
        }

        public static boolean readHold(AutoCrystallModule.BreakPlan breakPlan) {
            return breakPlan.hold;
        }

        public static Object resolveObject265(Object obj, Object obj2, Object obj3, Object obj4) {
            Object obj5 = obj;
            Object obj6 = obj2;
            Object obj7 = obj3;
            Object obj8 = obj4;
            ItemStack mainHandItem = ((LocalPlayer)obj3).getMainHandItem();
            DataComponentType piercingWeapon = DataComponents.PIERCING_WEAPON;
            if (!mainHandItem.has(piercingWeapon) && !((LocalPlayer)obj3).cannotAttackWithItem(mainHandItem, 0)) {
                Object obj9 = AutoCrystallModule.readBreakDistanceSetting((AutoCrystallModule)obj).getValue();
                double d = ((Integer)obj9).intValue() / 10.0;
                double d2 = ((LocalPlayer)obj3).entityInteractionRange();
                double d3 = Math.min(d, d2);
                double d4 = AutoCrystallModule.calcScalar136(obj, obj4);
                Vec3 eyePosition = ((LocalPlayer)obj3).getEyePosition();
                AutoCrystallModule.BreakPlan breakPlan = null;
                Class<EndCrystal> clazz = EndCrystal.class;
                AABB boundingBox = ((LocalPlayer)obj3).getBoundingBox();
                double d5 = d3 + 1.0;
                AABB box = boundingBox.inflate(d5);
                Predicate pred = AutoCrystallModule.readValue401();

                for (Object obj10 : ((ClientLevel)obj2).getEntitiesOfClass(clazz, box, pred)) {
                    EndCrystal obj11 = (EndCrystal)obj10;
                    int id = obj11.getId();
                    int i = AutoCrystallModule.readValue410((AutoCrystallModule)obj5);
                    if (id == i) {
                        int tickCount = ((LocalPlayer)obj7).tickCount;
                        int i2 = AutoCrystallModule.readValue414((AutoCrystallModule)obj5);
                        if (tickCount - i2 <= 3) {
                            continue;
                        }
                    }

                    AABB boundingBox2 = obj11.getBoundingBox();
                    Object obj12 = AutoCrystallModule.Hit.resolveObject219(obj7, boundingBox2);
                    double d6 = eyePosition.distanceToSqr((Vec3)obj12);
                    double d7 = d3 * d3;
                    int i3 = d6 != d7 ? (!Double.isNaN(d6) && !Double.isNaN(d7) ? Double.compare(d6, d7) : -1) : 0;
                    if (i3 <= 0) {
                        Object obj13 = AutoCrystallModule.readThroughWallsSetting((AutoCrystallModule)obj5).getValue();
                        if ((Boolean)obj13 || AutoCrystallModule.evalCheck168(obj5, obj6, obj7, obj12)) {
                            Vec3 obj14 = obj11.position();
                            double d8 = AutoCrystallModule.Profile.calcScalar121(obj5, obj14, 12.0, obj8);
                            int i4 = d8 != d4 ? (!Double.isNaN(d8) && !Double.isNaN(d4) ? Double.compare(d8, d4) : 1) : 0;
                            if (i4 >= 0 || AutoCrystallModule.runStep387(obj8, d8)) {
                                Vec3 obj15 = obj11.position();
                                if (!AutoCrystallModule.evalCheck404(obj5, obj15, 12.0, null, null)) {
                                    Vec3 obj16 = obj11.position();
                                    Object obj17 = AutoCrystallModule.Profile.resolveObject694(obj5, obj16, 12.0, obj8, null, null);
                                    Vec3 vec = obj11.position();
                                    Object obj18 = AutoCrystallModule.Profile.resolveObject694(obj5, vec, 12.0, obj7, null, null);
                                    double d9 = AutoCrystallModule.Hit.readDamage((AutoCrystallModule.Hit)obj17);
                                    double d10 = AutoCrystallModule.Hit.readDamage((AutoCrystallModule.Hit)obj18);
                                    if (AutoCrystallModule.Hit.evalCheck283(obj5, obj7, obj8, d9, d10)) {
                                        Vec3 obj19 = obj11.position();
                                        double d11 = AutoCrystallModule.calcScalar126(obj5, obj19, null, null);
                                        int i5 = d11 != 0.0 ? (!Double.isNaN(d11) && !Double.isNaN(0.0) ? Double.compare(d11, 0.0) : 1) : 0;
                                        if (i5 >= 0) {
                                            double obj20 = AutoCrystallModule.Hit.readDamage((AutoCrystallModule.Hit)obj17);
                                            double d12 = AutoCrystallModule.Hit.readDamage((AutoCrystallModule.Hit)obj18);
                                            double d13 = eyePosition.distanceToSqr((Vec3)obj12);
                                            double d14 = AutoCrystallModule.Hit.calcScalar111(obj5, obj7, obj8, obj20, d12, d13);
                                            double d15 = d11 * 1.2;
                                            double d16 = d14 - d15;
                                            double d17 = AutoCrystallModule.Hit.readDamage((AutoCrystallModule.Hit)obj17);
                                            double d18 = AutoCrystallModule.Hit.readRaw((AutoCrystallModule.Hit)obj17);
                                            boolean flag = AutoCrystallModule.Hit.evalCheck349(obj5, obj8, obj17);
                                            AutoCrystallModule.BreakPlan breakPlan2 = new AutoCrystallModule.BreakPlan(
                                                obj11, (Vec3)obj12, d16, d17, d18, flag
                                            );
                                            if (breakPlan != null && (!breakPlan.hold || breakPlan2.hold)) {
                                                boolean hold = breakPlan.hold;
                                                boolean hold2 = breakPlan2.hold;
                                                if (hold != hold2) {
                                                    continue;
                                                }

                                                double score = breakPlan2.score;
                                                double score2 = breakPlan.score;
                                                int i6 = score != score2
                                                    ? (!Double.isNaN(score) && !Double.isNaN(score2) ? Double.compare(score, score2) : -1)
                                                    : 0;
                                                if (i6 <= 0) {
                                                    continue;
                                                }
                                            }

                                            breakPlan = breakPlan2;
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                return breakPlan;
            } else {
                return null;
            }
        }

        public static Object resolveObject364(Object obj, Object obj2, Object obj3) {
            if (AutoCrystallModule.readValue438((AutoCrystallModule)obj) != null) {
                return null;
            }

            Object obj4 = AutoCrystallModule.readValue442((AutoCrystallModule)obj);
            Object obj5 = resolveObject265(obj, obj4, obj2, obj3);
            if (obj5 != null) {
                AutoCrystallModule.Action obj6 = AutoCrystallModule.Action.BREAK;
                EndCrystal crystal = ((AutoCrystallModule.BreakPlan)obj5).crystal;
                Vec3 position = ((AutoCrystallModule.BreakPlan)obj5).position;
                double score = ((AutoCrystallModule.BreakPlan)obj5).score;
                double enemyDamage = ((AutoCrystallModule.BreakPlan)obj5).enemyDamage;
                double rawDamage = ((AutoCrystallModule.BreakPlan)obj5).rawDamage;
                boolean hold = ((AutoCrystallModule.BreakPlan)obj5).hold;
                return new AutoCrystallModule.ActionPlan(obj6, (BlockPos)null, (BlockHitResult)null, crystal, position, score, enemyDamage, rawDamage, hold);
            }

            Item endCrystal = Items.END_CRYSTAL;
            boolean flag = AutoCrystallModule.evalCheck79(obj, obj2, endCrystal);
            Object obj7;
            if (flag) {
                obj7 = AutoCrystallModule.resolveObject665(obj, obj2, obj3);
            } else {
                obj7 = null;
            }

            return obj7;
        }
    }

    public record Candidate(BlockPos base, double bound) {
        @Override
        public final String toString() {
            return (String)toStringImpl(this);
        }

        @Override
        public final int hashCode() {
            return hashCodeImpl(this);
        }

        @Override
        public final boolean equals(Object obj) {
            return equalsImpl(this, obj);
        }

        public BlockPos base() {
            return (BlockPos)baseImpl(this);
        }

        public double bound() {
            Object instance = this;
            return ((AutoCrystallModule.Candidate)instance).bound;
                }

        private static String buildText89(AutoCrystallModule.Candidate candidate) {
            return RecordSupport.toString(candidate, AutoCrystallModule.Candidate.class, "base;bound", "1:base\n1:bound");
        }

        private static int calcNum203(AutoCrystallModule.Candidate candidate) {
            return RecordSupport.hashCode(candidate, AutoCrystallModule.Candidate.class, "base;bound", "1:base\n1:bound");
        }

        private static boolean evalCheck540(AutoCrystallModule.Candidate candidate, Object obj) {
            return RecordSupport.equals(candidate, obj, AutoCrystallModule.Candidate.class, "base;bound", "1:base\n1:bound");
        }

        public static Object baseImpl(Object instance) {
            return ((AutoCrystallModule.Candidate)instance).base;
        }

        public static boolean equalsImpl(Object instance, Object obj) {
            return evalCheck540((AutoCrystallModule.Candidate)instance, obj);
        }

        public static int hashCodeImpl(Object instance) {
            return calcNum203((AutoCrystallModule.Candidate)instance);
        }

        public static Object toStringImpl(Object instance) {
            return buildText89((AutoCrystallModule.Candidate)instance);
        }

        public static double readBound(AutoCrystallModule.Candidate candidate) {
            return candidate.bound;
        }

        public static BlockPos readBase3(AutoCrystallModule.Candidate candidate) {
            return candidate.base;
        }
    }

    public static final class CrystalChain {
        public final BlockPos blockPos1;
        public final int count424;
        public final int count425;
        public Object state196;
        public boolean enabled157;
        public boolean enabled158;
        public int count426;
        public int count427;
        public int count428 = -1;
        public int count429 = -1;
        public int count430 = -1;

        public CrystalChain(BlockPos pos, int i, int i2) {
            this.blockPos1 = pos.immutable();
            this.count424 = i;
            this.count425 = i2;
        }
    }

    public record Hit(double damage, double raw, double now) {
        public static final AutoCrystallModule.Hit NONE;

        @Override
        public final String toString() {
            return (String)toStringImpl(this);
        }

        @Override
        public final int hashCode() {
            return hashCodeImpl(this);
        }

        @Override
        public final boolean equals(Object obj) {
            return equalsImpl(this, obj);
        }

        public double damage() {
            return damageImpl(this);
        }

        public double raw() {
            Object instance = this;
            return ((AutoCrystallModule.Hit)instance).raw;
                }

        public double now() {
            Object instance = this;
            return ((AutoCrystallModule.Hit)instance).now;
                }

        private static String buildText131(AutoCrystallModule.Hit hit) {
            return RecordSupport.toString(hit, AutoCrystallModule.Hit.class, "damage;raw;now", "1:damage\n1:raw\n1:now");
        }

        private static int calcNum239(AutoCrystallModule.Hit hit) {
            return RecordSupport.hashCode(hit, AutoCrystallModule.Hit.class, "damage;raw;now", "1:damage\n1:raw\n1:now");
        }

        private static boolean evalCheck552(AutoCrystallModule.Hit hit, Object obj) {
            return RecordSupport.equals(hit, obj, AutoCrystallModule.Hit.class, "damage;raw;now", "1:damage\n1:raw\n1:now");
        }

        public static double damageImpl(Object instance) {
            return ((AutoCrystallModule.Hit)instance).damage;
        }

        public static boolean equalsImpl(Object instance, Object obj) {
            return evalCheck552((AutoCrystallModule.Hit)instance, obj);
        }

        public static int hashCodeImpl(Object instance) {
            return calcNum239((AutoCrystallModule.Hit)instance);
        }

        public static Object toStringImpl(Object instance) {
            return buildText131((AutoCrystallModule.Hit)instance);
        }

        public static double readDamage(AutoCrystallModule.Hit hit) {
            return hit.damage;
        }

        public static double readRaw(AutoCrystallModule.Hit hit) {
            return hit.raw;
        }

        public static Object resolveObject478(Object obj, Object obj2, Object obj3, Object obj4, Object obj5, boolean flag) {
            boolean obj6 = flag;
            Object obj7 = AutoCrystallModule.readAutoAnchorSetting((AutoCrystallModule)obj).getValue();
            if ((Boolean)obj7
                && !((LocalPlayer)obj3).isSecondaryUseActive()
                && ((ClientLevel)obj2).hasChunkAt((BlockPos)obj5)
                && ((ClientLevel)obj2).getWorldBorder().isWithinBounds((BlockPos)obj5)) {
                EnvironmentAttributeSystem obj8 = ((ClientLevel)obj2).environmentAttributes();
                EnvironmentAttribute respawnAnchorWorks = EnvironmentAttributes.RESPAWN_ANCHOR_WORKS;
                Object obj9 = obj8.getValue(respawnAnchorWorks, (BlockPos)obj5);
                if (!(Boolean)obj9) {
                    Object obj10 = AutoCrystallModule.readPlaceDistanceSetting((AutoCrystallModule)obj).getValue();
                    double d = ((Integer)obj10).intValue() / 10.0;
                    double d2 = ((LocalPlayer)obj3).blockInteractionRange();
                    double d3 = Math.min(d, d2);
                    Vec3 eyePosition = ((LocalPlayer)obj3).getEyePosition();
                    Vec3 vec = Vec3.atCenterOf((Vec3i)obj5);
                    BlockState blockState = ((ClientLevel)obj2).getBlockState((BlockPos)obj5);
                    Object obj15;
                    AutoCrystallModule.Action action;
                    if (obj6) {
                        if (!AutoCrystallModule.evalCheck125(obj, obj2, obj5)) {
                            return null;
                        }

                        Item respawnAnchor = Items.RESPAWN_ANCHOR;
                        if (!AutoCrystallModule.evalCheck79(obj, obj3, respawnAnchor)) {
                            return null;
                        }

                        Item glowstone = Items.GLOWSTONE;
                        if (!AutoCrystallModule.evalCheck79(obj, obj3, glowstone)) {
                            return null;
                        }

                        Optional obj11 = new AABB((BlockPos)obj5).clip(eyePosition, vec);
                        if (obj11.isEmpty()) {
                            return null;
                        }

                        Object obj12 = obj11.get();
                        Vec3 vec2 = (Vec3)obj12;
                        double d4 = eyePosition.distanceToSqr(vec2);
                        double d5 = d3 * d3;
                        int i = d4 != d5 ? (!Double.isNaN(d4) && !Double.isNaN(d5) ? Double.compare(d4, d5) : -1) : 0;
                        if (i > 0) {
                            return null;
                        }

                        Object obj13 = AutoCrystallModule.readThroughWallsSetting((AutoCrystallModule)obj).getValue();
                        if (!(Boolean)obj13) {
                            Object obj14 = obj11.get();
                            Vec3 vec3 = (Vec3)obj14;
                            Block outline = Block.OUTLINE;
                            Fluid none = Fluid.NONE;
                            ClipContext clipContext = new ClipContext(eyePosition, vec3, outline, none, (Entity)obj3);
                            Type type = ((ClientLevel)obj2).clip(clipContext).getType();
                            Type miss = Type.MISS;
                            if (type != miss) {
                                return null;
                            }
                        }

                        obj15 = resolveObject350(obj, obj2, obj3, obj5, d3);
                        action = AutoCrystallModule.Action.ANCHOR;
                    } else {
                        net.minecraft.world.level.block.Block respawnAnchor2 = Blocks.RESPAWN_ANCHOR;
                        if (!blockState.is(respawnAnchor2)) {
                            return null;
                        }

                        IntegerProperty charge = RespawnAnchorBlock.CHARGE;
                        Comparable comparable = blockState.getValue(charge);
                        int i2 = (Integer)comparable;
                        if (i2 == 0 || i2 < 4 && !evalCheck163(obj, obj3)) {
                            action = AutoCrystallModule.Action.CHARGE;
                        } else {
                            action = AutoCrystallModule.Action.DETONATE;
                        }

                        AutoCrystallModule.Action charge2 = AutoCrystallModule.Action.CHARGE;
                        if (action == charge2) {
                            Item glowstone2 = Items.GLOWSTONE;
                            if (!AutoCrystallModule.evalCheck79(obj, obj3, glowstone2)) {
                                return null;
                            }
                        }

                        obj15 = AutoCrystallModule.resolveObject250(obj, obj2, obj3, obj5, d3);
                        if (obj15 == null) {
                            obj15 = resolveObject407(obj, obj2, obj3, obj5, d3);
                        }
                    }

                    if (obj15 == null) {
                        return null;
                    }

                    if (AutoCrystallModule.evalCheck404(obj, vec, 10.0, null, obj5)) {
                        return null;
                    }

                    Object obj16 = AutoCrystallModule.Profile.resolveObject694(obj, vec, 10.0, obj4, null, obj5);
                    Object obj17 = AutoCrystallModule.Profile.resolveObject694(obj, vec, 10.0, obj3, null, obj5);
                    if (obj6) {
                        double damage = ((AutoCrystallModule.Hit)obj16).damage;
                        double damage2 = ((AutoCrystallModule.Hit)obj17).damage;
                        if (!evalCheck283(obj, obj3, obj4, damage, damage2)) {
                            return null;
                        }
                    } else {
                        AutoCrystallModule.Action detonate = AutoCrystallModule.Action.DETONATE;
                        if (action == detonate) {
                            double damage3 = ((AutoCrystallModule.Hit)obj16).damage;
                            double damage4 = ((AutoCrystallModule.Hit)obj17).damage;
                            if (!AutoCrystallModule.evalCheck6(obj, obj3, obj4, damage3, damage4)) {
                                return null;
                            }
                        }
                    }

                    double obj18;
                    if (obj6) {
                        obj18 = AutoCrystallModule.calcScalar126(obj, vec, null, obj5);
                    } else {
                        obj18 = 0.0;
                    }

                    int obj19 = obj18 != 0.0 ? (!Double.isNaN(obj18) && !Double.isNaN(0.0) ? Double.compare(obj18, 0.0) : 1) : 0;
                    if (obj19 < 0) {
                        return null;
                    }

                    boolean obj20;
                    label109: {
                        AutoCrystallModule.Action detonate2 = AutoCrystallModule.Action.DETONATE;
                        if (action == detonate2) {
                            double damage5 = ((AutoCrystallModule.Hit)obj16).damage;
                            int i3 = damage5 != 0.0 ? (!Double.isNaN(damage5) && !Double.isNaN(0.0) ? Double.compare(damage5, 0.0) : -1) : 0;
                            if (i3 > 0 && evalCheck349(obj, obj4, obj16)) {
                                obj20 = true;
                                break label109;
                            }
                        }

                        obj20 = false;
                    }

                    Vec3 location = ((BlockHitResult)obj15).getLocation();
                    double damage6 = ((AutoCrystallModule.Hit)obj16).damage;
                    double damage7 = ((AutoCrystallModule.Hit)obj17).damage;
                    Vec3 location2 = ((BlockHitResult)obj15).getLocation();
                    double d6 = eyePosition.distanceToSqr(location2);
                    double d7 = calcScalar111(obj, obj3, obj4, damage6, damage7, d6);
                    double d8 = obj18 * 1.2;
                    double d9 = d7 - d8;
                    double damage8 = ((AutoCrystallModule.Hit)obj16).damage;
                    double raw = ((AutoCrystallModule.Hit)obj16).raw;
                    return new AutoCrystallModule.ActionPlan(
                        action, (BlockPos)obj5, (BlockHitResult)obj15, (EndCrystal)null, location, d9, damage8, raw, obj20
                    );
                }
            }

            return null;
        }

        public static Object resolveObject583(Object obj, Object obj2, Object obj3) {
            Object obj4 = AutoCrystallModule.readValue475((AutoCrystallModule)obj);
            Object obj5 = ((AutoCrystallModule.CrystalChain)obj4).state196;
            if (obj5 != null && !((EndCrystal)obj5).isRemoved()) {
                Object obj6 = AutoCrystallModule.readValue442((AutoCrystallModule)obj);
                int id = ((EndCrystal)obj5).getId();
                if (((ClientLevel)obj6).getEntity(id) == obj5) {
                    int tickCount = ((LocalPlayer)obj2).tickCount;
                    int i = ((AutoCrystallModule.CrystalChain)obj4).count427;
                    if (tickCount >= i) {
                        ItemStack mainHandItem = ((LocalPlayer)obj2).getMainHandItem();
                        DataComponentType piercingWeapon = DataComponents.PIERCING_WEAPON;
                        if (!mainHandItem.has(piercingWeapon) && !((LocalPlayer)obj2).cannotAttackWithItem(mainHandItem, 0)) {
                            Object obj7 = AutoCrystallModule.readBreakDistanceSetting((AutoCrystallModule)obj).getValue();
                            double d = ((Integer)obj7).intValue() / 10.0;
                            double d2 = ((LocalPlayer)obj2).entityInteractionRange();
                            double d3 = Math.min(d, d2);
                            AABB boundingBox = ((EndCrystal)obj5).getBoundingBox();
                            Object obj8 = resolveObject219(obj2, boundingBox);
                            double d4 = ((LocalPlayer)obj2).getEyePosition().distanceToSqr((Vec3)obj8);
                            double d5 = d3 * d3;
                            int i2 = d4 != d5 ? (!Double.isNaN(d4) && !Double.isNaN(d5) ? Double.compare(d4, d5) : -1) : 0;
                            if (i2 <= 0) {
                                Object obj9 = AutoCrystallModule.readThroughWallsSetting((AutoCrystallModule)obj).getValue();
                                if (!(Boolean)obj9) {
                                    Object obj10 = AutoCrystallModule.readValue442((AutoCrystallModule)obj);
                                    if (!AutoCrystallModule.evalCheck168(obj, obj10, obj2, obj8)) {
                                        return null;
                                    }
                                }

                                Vec3 obj11 = ((EndCrystal)obj5).position();
                                if (AutoCrystallModule.evalCheck404(obj, obj11, 12.0, null, null)) {
                                    return null;
                                }

                                Vec3 obj12 = ((EndCrystal)obj5).position();
                                Object obj13 = AutoCrystallModule.Profile.resolveObject694(obj, obj12, 12.0, obj2, null, null);
                                Vec3 vec = ((EndCrystal)obj5).position();
                                Object obj14 = AutoCrystallModule.Profile.resolveObject694(obj, vec, 12.0, obj3, null, null);
                                double damage = ((AutoCrystallModule.Hit)obj14).damage;
                                double damage2 = ((AutoCrystallModule.Hit)obj13).damage;
                                if (!AutoCrystallModule.evalCheck6(obj, obj2, obj3, damage, damage2)) {
                                    return null;
                                }

                                AutoCrystallModule.Action obj15 = AutoCrystallModule.Action.BREAK;
                                BlockPos pos = ((AutoCrystallModule.CrystalChain)obj4).blockPos1;
                                double damage3 = ((AutoCrystallModule.Hit)obj14).damage;
                                double damage4 = ((AutoCrystallModule.Hit)obj13).damage;
                                double d6 = ((LocalPlayer)obj2).getEyePosition().distanceToSqr((Vec3)obj8);
                                double d7 = calcScalar111(obj, obj2, obj3, damage3, damage4, d6);
                                double damage5 = ((AutoCrystallModule.Hit)obj14).damage;
                                double raw = ((AutoCrystallModule.Hit)obj14).raw;
                                double damage6 = ((AutoCrystallModule.Hit)obj14).damage;
                                int i3 = damage6 != 0.0 ? (!Double.isNaN(damage6) && !Double.isNaN(0.0) ? Double.compare(damage6, 0.0) : -1) : 0;
                                if (i3 > 0 && evalCheck349(obj, obj3, obj14)) {
                                    return new AutoCrystallModule.ActionPlan(
                                        obj15, pos, (BlockHitResult)null, (EndCrystal)obj5, (Vec3)obj8, d7, damage5, raw, true
                                    );
                                }

                                return new AutoCrystallModule.ActionPlan(
                                    obj15, pos, (BlockHitResult)null, (EndCrystal)obj5, (Vec3)obj8, d7, damage5, raw, false
                                );
                            }

                            return null;
                        }

                        return null;
                    }
                }
            }

            return null;
        }

        public static Object resolveObject219(Object obj, Object obj2) {
            Object obj3 = AutoCrystallModule.resolveObject523(((LocalPlayer)obj).getEyePosition(), obj2);
            Vec3 center = ((AABB)obj2).getCenter();
            return ((Vec3)obj3).lerp(center, 0.45);
        }

        public static boolean evalCheck163(Object obj, Object obj2) {
            Object obj3 = obj2;

            for (int i = 0; i < 36; i++) {
                ItemStack item = ((LocalPlayer)obj3).getInventory().getItem(i);
                Item glowstone = Items.GLOWSTONE;
                if (!item.is(glowstone)) {
                    return true;
                }
            }

            return false;
        }

        public static Object resolveObject350(Object obj, Object obj2, Object obj3, Object obj4, double d) {
            Object obj5 = obj;
            Object obj6 = obj2;
            Object obj7 = obj3;
            Object obj8 = obj4;
            double d2 = d;
            Object obj9 = null;
            Direction[] directionArr = Direction.values();
            int length = Array.getLength(directionArr);

            for (int i = 0; i < length; i++) {
                Object obj10 = directionArr[i];
                BlockPos pos = ((BlockPos)obj8).relative((Direction)obj10);
                BlockState blockState = ((ClientLevel)obj6).getBlockState(pos);
                if (!blockState.canBeReplaced()
                    && !blockState.getCollisionShape((BlockGetter)obj6, pos).isEmpty()
                    && evalCheck252(obj5, blockState)
                    && !AutoCrystallModule.evalCheck25(obj5, pos, blockState)) {
                    Direction opposite = ((Direction)obj10).getOpposite();
                    Object obj11 = AutoCrystallModule.resolveObject273(obj5, obj6, obj7, pos, opposite, d2);
                    if (obj11 != null) {
                        if (obj9 != null) {
                            Vec3 eyePosition = ((LocalPlayer)obj7).getEyePosition();
                            Vec3 location = ((BlockHitResult)obj11).getLocation();
                            double d3 = eyePosition.distanceToSqr(location);
                            Vec3 eyePosition2 = ((LocalPlayer)obj7).getEyePosition();
                            Vec3 location2 = ((BlockHitResult)obj9).getLocation();
                            double d4 = eyePosition2.distanceToSqr(location2);
                            int i2 = d3 != d4 ? (!Double.isNaN(d3) && !Double.isNaN(d4) ? Double.compare(d3, d4) : 1) : 0;
                            if (i2 >= 0) {
                                continue;
                            }
                        }

                        obj9 = obj11;
                    }
                }
            }

            return obj9;

        }

        public static Object resolveObject407(Object obj, Object obj2, Object obj3, Object obj4, double d) {
            Object obj5 = obj;
            Object obj6 = obj2;
            Object obj7 = obj3;
            Object obj8 = obj4;
            double d2 = d;
            Direction up = Direction.UP;
            Object obj9 = AutoCrystallModule.resolveObject273(obj, obj2, obj3, obj4, up, d);
            if (obj9 != null) {
                return obj9;
            }

            Object obj10 = null;
            Direction[] directionArr = Direction.values();
            int length = Array.getLength(directionArr);

            for (int i = 0; i < length; i++) {
                Object obj11 = directionArr[i];
                Object obj12 = AutoCrystallModule.resolveObject273(obj5, obj6, obj7, obj8, obj11, d2);
                if (obj12 != null) {
                    if (obj10 != null) {
                        Vec3 eyePosition = ((LocalPlayer)obj7).getEyePosition();
                        Vec3 location = ((BlockHitResult)obj12).getLocation();
                        double d3 = eyePosition.distanceToSqr(location);
                        Vec3 eyePosition2 = ((LocalPlayer)obj7).getEyePosition();
                        Vec3 location2 = ((BlockHitResult)obj10).getLocation();
                        double d4 = eyePosition2.distanceToSqr(location2);
                        int i2 = d3 != d4 ? (!Double.isNaN(d3) && !Double.isNaN(d4) ? Double.compare(d3, d4) : 1) : 0;
                        if (i2 >= 0) {
                            continue;
                        }
                    }

                    obj10 = obj12;
                }
            }

            return obj10;

        }

        public static boolean evalCheck283(Object obj, Object obj2, Object obj3, double d, double d2) {
            double obj4 = AutoCrystallModule.calcScalar136(obj, obj3);
            int i = d != obj4 ? (!Double.isNaN(d) && !Double.isNaN(obj4) ? Double.compare(d, obj4) : 1) : 0;
            return i < 0 && !AutoCrystallModule.runStep387(obj3, d)
                ? false
                : AutoCrystallModule.evalCheck6(obj, obj2, obj3, d, d2);
        }

        public static double calcScalar111(Object obj, Object obj2, Object obj3, double d, double d2, double d3) {
            float health = ((LocalPlayer)obj2).getHealth();
            float absorptionAmount = ((LocalPlayer)obj2).getAbsorptionAmount();
            double d4 = health + absorptionAmount;
            double d5 = 12.0 - d4;
            double d6 = Math.max(0.0, d5) / 12.0 * 1.15;
            double d7 = 0.85 + d6;
            double d8 = calcScalar10(obj3, d);
            double d9 = d + d8;
            double d10 = d2 * d7;
            double d11 = d9 - d10;
            double d12 = d3 * 0.012;
            return d11 - d12;
        }

        public static boolean evalCheck349(Object obj, Object obj2, Object obj3) {
            if (obj2 != null && AutoCrystallModule.evalCheck346(obj, obj2)) {
                double now = ((AutoCrystallModule.Hit)obj3).now;
                if (!AutoCrystallModule.runStep387(obj2, now)) {
                    if (AutoCrystallModule.evalCheck377(obj, obj2)) {
                        double now2 = ((AutoCrystallModule.Hit)obj3).now;
                        double d = ((AutoCrystallModule.Hit)obj3).damage * 0.75;
                        int i = now2 != d ? (!Double.isNaN(now2) && !Double.isNaN(d) ? Double.compare(now2, d) : 1) : 0;
                        if (i < 0) {
                            return true;
                        }
                    }

                    double now3 = ((AutoCrystallModule.Hit)obj3).now;
                    double d2 = Math.max(AutoCrystallModule.calcScalar136(obj, obj2), 1.0);
                    int i2 = now3 != d2 ? (!Double.isNaN(now3) && !Double.isNaN(d2) ? Double.compare(now3, d2) : 1) : 0;
                    return i2 < 0;
                }
            }

            return false;
        }

        public static Object resolveObject705(Object obj, Object obj2, Object obj3, Object obj4, Object obj5, Object obj6) {
            if (((ClientLevel)obj2).hasChunkAt((BlockPos)obj5) && ((ClientLevel)obj2).getWorldBorder().isWithinBounds((BlockPos)obj5)) {
                Object obj7 = AutoCrystallModule.readPlaceDistanceSetting((AutoCrystallModule)obj).getValue();
                double d = ((Integer)obj7).intValue() / 10.0;
                double d2 = ((LocalPlayer)obj3).blockInteractionRange();
                double d3 = Math.min(d, d2);
                Vec3 eyePosition = ((LocalPlayer)obj3).getEyePosition();
                Object obj8 = AutoCrystallModule.resolveObject695(obj5);
                double d4 = eyePosition.distanceToSqr((Vec3)obj8);
                double d5 = d3 + 1.0;
                double d6 = d3 + 1.0;
                double d7 = d5 * d6;
                int i = d4 != d7 ? (!Double.isNaN(d4) && !Double.isNaN(d7) ? Double.compare(d4, d7) : -1) : 0;
                if (i > 0) {
                    return null;
                }

                double obj9 = ((Vec3)obj8).x - 1.0;
                double y = ((Vec3)obj8).y;
                double d8 = ((Vec3)obj8).z - 1.0;
                double d9 = ((Vec3)obj8).x + 1.0;
                double d10 = ((Vec3)obj8).y + 2.0;
                double d11 = ((Vec3)obj8).z + 1.0;
                AABB aabb = new AABB(obj9, y, d8, d9, d10, d11);
                Object obj10 = resolveObject219(obj3, aabb);
                Object obj11 = AutoCrystallModule.readBreakDistanceSetting((AutoCrystallModule)obj).getValue();
                double d12 = ((Integer)obj11).intValue() / 10.0;
                double d13 = ((LocalPlayer)obj3).entityInteractionRange();
                double d14 = Math.min(d12, d13);
                double d15 = eyePosition.distanceToSqr((Vec3)obj10);
                double d16 = d14 * d14;
                int i2 = d15 != d16 ? (!Double.isNaN(d15) && !Double.isNaN(d16) ? Double.compare(d15, d16) : -1) : 0;
                if (i2 > 0) {
                    return null;
                }

                Object obj12 = AutoCrystallModule.readThroughWallsSetting((AutoCrystallModule)obj).getValue();
                if (!(Boolean)obj12 && !AutoCrystallModule.evalCheck168(obj, obj2, obj3, obj10)) {
                    return null;
                }

                boolean obj13 = AutoCrystallModule.evalCheck399(((ClientLevel)obj2).getBlockState((BlockPos)obj5));
                boolean flag;
                boolean flag2;
                if (!obj13) {
                    flag = true;
                    flag2 = true;
                } else {
                    flag = false;
                    flag2 = false;
                }

                if (flag2) {
                    Object obj14 = AutoCrystallModule.readThroughWallsSetting((AutoCrystallModule)obj).getValue();
                    if (!(Boolean)obj14) {
                        if (new AABB((BlockPos)obj5).clip(eyePosition, (Vec3)obj10).isPresent()) {
                            return null;
                        }
                    }
                }

                if (!AutoCrystallModule.evalCheck290(obj, obj2, obj5, obj3, obj6)) {
                    return null;
                }

                if (flag2) {
                    Item obsidian = Items.OBSIDIAN;
                    if (!AutoCrystallModule.evalCheck79(obj, obj3, obsidian)) {
                        return null;
                    }

                    if (!AutoCrystallModule.evalCheck125(obj, obj2, obj5)) {
                        return null;
                    }
                }

                Object obj15;
                if (flag2) {
                    obj15 = resolveObject350(obj, obj2, obj3, obj5, d3);
                } else {
                    obj15 = resolveObject407(obj, obj2, obj3, obj5, d3);
                }

                if (obj15 == null) {
                    return null;
                }

                Object obj16;
                if (flag2) {
                    obj16 = obj5;
                } else {
                    obj16 = null;
                }

                if (AutoCrystallModule.evalCheck404(obj, obj8, 12.0, obj16, null)) {
                    return null;
                }

                Object obj17 = AutoCrystallModule.Profile.resolveObject694(obj, obj8, 12.0, obj4, obj16, null);
                Object obj18 = AutoCrystallModule.Profile.resolveObject694(obj, obj8, 12.0, obj3, obj16, null);
                double damage = ((AutoCrystallModule.Hit)obj17).damage;
                double damage2 = ((AutoCrystallModule.Hit)obj18).damage;
                if (!evalCheck283(obj, obj3, obj4, damage, damage2)) {
                    return null;
                }

                double obj19 = AutoCrystallModule.calcScalar126(obj, obj8, obj16, null);
                int i3 = obj19 != 0.0 ? (!Double.isNaN(obj19) && !Double.isNaN(0.0) ? Double.compare(obj19, 0.0) : 1) : 0;
                if (i3 < 0) {
                    return null;
                }

                double damage3 = ((AutoCrystallModule.Hit)obj17).damage;
                double damage4 = ((AutoCrystallModule.Hit)obj18).damage;
                Vec3 location = ((BlockHitResult)obj15).getLocation();
                double d17 = eyePosition.distanceToSqr(location);
                double d18 = calcScalar111(obj, obj3, obj4, damage3, damage4, d17);
                double d19 = obj19 * 1.2;
                double d20 = d18 - d19;
                double d21;
                if (flag2) {
                    d21 = 0.5;
                } else {
                    d21 = 0.0;
                }

                double obj20 = d20 - d21;
                double damage5 = ((AutoCrystallModule.Hit)obj17).damage;
                double raw = ((AutoCrystallModule.Hit)obj17).raw;
                return new AutoCrystallModule.PlacePlan((BlockPos)obj5, (BlockHitResult)obj15, flag, obj20, damage5, raw);
            } else {
                return null;
            }
        }

        public static double calcScalar10(Object obj, double d) {
            if (!AutoCrystallModule.runStep387(obj, d)) {
                return 0.0;
            }

            ItemStack mainHandItem = ((Player)obj).getMainHandItem();
            Item totemOfUndying = Items.TOTEM_OF_UNDYING;
            if (!mainHandItem.is(totemOfUndying)) {
                ItemStack offhandItem = ((Player)obj).getOffhandItem();
                Item totemOfUndying2 = Items.TOTEM_OF_UNDYING;
                if (!offhandItem.is(totemOfUndying2)) {
                    return 6.0;
                }
            }

            return 1.5;
        }

        public static boolean evalCheck252(Object obj, Object obj2) {
            if (((BlockState)obj2).hasBlockEntity()) {
                return false;
            }

            boolean obj3 = ((BlockState)obj2).getBlock() instanceof DoorBlock;
            if (obj3) {
                return false;
            }

            boolean obj4 = ((BlockState)obj2).getBlock() instanceof TrapDoorBlock;
            if (obj4) {
                return false;
            }

            boolean obj5 = ((BlockState)obj2).getBlock() instanceof FenceGateBlock;
            if (obj5) {
                return false;
            }

            net.minecraft.world.level.block.Block craftingTable = Blocks.CRAFTING_TABLE;
            if (((BlockState)obj2).is(craftingTable)) {
                return false;
            }

            net.minecraft.world.level.block.Block smithingTable = Blocks.SMITHING_TABLE;
            if (((BlockState)obj2).is(smithingTable)) {
                return false;
            }

            net.minecraft.world.level.block.Block loom = Blocks.LOOM;
            if (((BlockState)obj2).is(loom)) {
                return false;
            }

            net.minecraft.world.level.block.Block stonecutter = Blocks.STONECUTTER;
            if (((BlockState)obj2).is(stonecutter)) {
                return false;
            }

            net.minecraft.world.level.block.Block noteBlock = Blocks.NOTE_BLOCK;
            if (((BlockState)obj2).is(noteBlock)) {
                return false;
            }

            net.minecraft.world.level.block.Block respawnAnchor = Blocks.RESPAWN_ANCHOR;
            return !((BlockState)obj2).is(respawnAnchor);
        }

        static {
            AutoCrystallModule.Hit none = new AutoCrystallModule.Hit(0.0, 0.0, 0.0);
            NONE = none;
        }
    }

    public static final class PendingBlast {
        public final Vec3 position1;
        public final double coord38;
        public final int count431;
        public int count432 = -1;

        public PendingBlast(Vec3 vec, double d, int i) {
            this.position1 = vec;
            this.coord38 = d;
            this.count431 = i;
        }
    }

    public static final class PendingPlacement {
        public final BlockPos blockPos6;
        public final AutoCrystallModule.Action action1;
        public final int count433;
        public final int count434;
        public boolean enabled159;
        public int count435;
        public int count436 = -1;

        public PendingPlacement(BlockPos pos, AutoCrystallModule.Action action, int i, int i2) {
            this.blockPos6 = pos;
            this.action1 = action;
            this.count433 = i;
            this.count434 = i2;
        }
    }

    public record PlacePlan(BlockPos base, BlockHitResult hit, boolean needsObsidian, double score, double enemyDamage, double rawDamage) {
        @Override
        public final String toString() {
            return (String)toStringImpl(this);
        }

        @Override
        public final int hashCode() {
            return hashCodeImpl(this);
        }

        @Override
        public final boolean equals(Object obj) {
            return equalsImpl(this, obj);
        }

        public BlockPos base() {
            return (BlockPos)baseImpl(this);
        }

        public BlockHitResult hit() {
            return (BlockHitResult)hitImpl(this);
        }

        public boolean needsObsidian() {
            Object instance = this;
            return ((AutoCrystallModule.PlacePlan)instance).needsObsidian;
                }

        public double score() {
            return scoreImpl(this);
        }

        public double enemyDamage() {
            return enemyDamageImpl(this);
        }

        public double rawDamage() {
            return rawDamageImpl(this);
        }

        private static String buildText13(AutoCrystallModule.PlacePlan placePlan) {
            return RecordSupport.toString(
                placePlan,
                AutoCrystallModule.PlacePlan.class,
                "base;hit;needsObsidian;score;enemyDamage;rawDamage",
                "1:base\n1:hit\n1:needsObsidian\n1:score\n1:enemyDamage\n1:rawDamage"
            );
        }

        private static int calcNum186(AutoCrystallModule.PlacePlan placePlan) {
            return RecordSupport.hashCode(
                placePlan,
                AutoCrystallModule.PlacePlan.class,
                "base;hit;needsObsidian;score;enemyDamage;rawDamage",
                "1:base\n1:hit\n1:needsObsidian\n1:score\n1:enemyDamage\n1:rawDamage"
            );
        }

        private static boolean evalCheck492(AutoCrystallModule.PlacePlan placePlan, Object obj) {
            return RecordSupport.equals(
                placePlan,
                obj,
                AutoCrystallModule.PlacePlan.class,
                "base;hit;needsObsidian;score;enemyDamage;rawDamage",
                "1:base\n1:hit\n1:needsObsidian\n1:score\n1:enemyDamage\n1:rawDamage"
            );
        }

        public static Object baseImpl(Object instance) {
            return ((AutoCrystallModule.PlacePlan)instance).base;
        }

        public static double enemyDamageImpl(Object instance) {
            return ((AutoCrystallModule.PlacePlan)instance).enemyDamage;
        }

        public static boolean equalsImpl(Object instance, Object obj) {
            return evalCheck492((AutoCrystallModule.PlacePlan)instance, obj);
        }

        public static int hashCodeImpl(Object instance) {
            return calcNum186((AutoCrystallModule.PlacePlan)instance);
        }

        public static Object hitImpl(Object instance) {
            return ((AutoCrystallModule.PlacePlan)instance).hit;
        }

        public static double rawDamageImpl(Object instance) {
            return ((AutoCrystallModule.PlacePlan)instance).rawDamage;
        }

        public static double scoreImpl(Object instance) {
            return ((AutoCrystallModule.PlacePlan)instance).score;
        }

        public static Object toStringImpl(Object instance) {
            return buildText13((AutoCrystallModule.PlacePlan)instance);
        }

        public static BlockPos readBase2(AutoCrystallModule.PlacePlan placePlan) {
            return placePlan.base;
        }

        public static BlockHitResult readHit(AutoCrystallModule.PlacePlan placePlan) {
            return placePlan.hit;
        }

        public static double readScore2(AutoCrystallModule.PlacePlan placePlan) {
            return placePlan.score;
        }

        public static double readEnemyDamage3(AutoCrystallModule.PlacePlan placePlan) {
            return placePlan.enemyDamage;
        }

        public static double readRawDamage2(AutoCrystallModule.PlacePlan placePlan) {
            return placePlan.rawDamage;
        }

        public static boolean readNeedsObsidian(AutoCrystallModule.PlacePlan placePlan) {
            return placePlan.needsObsidian;
        }

        public static Object resolveObject25(Object obj, Object obj2, Object obj3, Object obj4) {
            Object obj5 = obj;
            Object obj6 = obj2;
            Object obj7 = obj3;
            Object obj8 = obj4;
            if (!AutoCrystallModule.Profile.evalCheck301(obj4)) {
                return null;
            }

            Object obj9 = AutoCrystallModule.readPlaceDistanceSetting((AutoCrystallModule)obj).getValue();
            double d = ((Integer)obj9).intValue() / 10.0;
            double d2 = ((LocalPlayer)obj3).blockInteractionRange();
            double d3 = Math.min(d, d2);
            double d4 = AutoCrystallModule.calcScalar136(obj, obj4);
            Vec3 eyePosition = ((LocalPlayer)obj3).getEyePosition();
            BlockPos pos = BlockPos.containing(
                AutoCrystallModule.Profile.readFeet((AutoCrystallModule.Profile)AutoCrystallModule.resolveObject724(obj, obj4))
            );
            Item obsidian = Items.OBSIDIAN;
            boolean flag = AutoCrystallModule.evalCheck79(obj, obj3, obsidian);
            int i = pos.getX() - 5;
            int i2 = Mth.floor(eyePosition.x - d3 - 1.0);
            int i3 = Math.max(i, i2);
            int i4 = pos.getX() + 5;
            int i5 = Mth.floor(eyePosition.x + d3 + 1.0);
            int i6 = Math.min(i4, i5);
            int i7 = pos.getZ() - 5;
            int i8 = Mth.floor(eyePosition.z - d3 - 1.0);
            int i9 = Math.max(i7, i8);
            int i10 = pos.getZ() + 5;
            int i11 = Mth.floor(eyePosition.z + d3 + 1.0);
            int i12 = Math.min(i10, i11);
            int i13 = pos.getY() - 2;
            int i14 = Mth.floor(eyePosition.y - d3 - 2.0);
            int i15 = Math.max(i13, i14);
            int i16 = pos.getY() + 1;
            int i17 = Mth.floor(eyePosition.y + d3);
            int i18 = Math.min(i16, i17);
            ArrayList list = new ArrayList();
            MutableBlockPos mutableBlockPos = new MutableBlockPos();

            while (i15 <= i18) {
                for (int i19 = i3; i19 <= i6; i19++) {
                    for (int i20 = i9; i20 <= i12; i20++) {
                        mutableBlockPos.set(i19, i15, i20);
                        Object obj10 = AutoCrystallModule.resolveObject695(mutableBlockPos);
                        double d5 = eyePosition.distanceToSqr((Vec3)obj10);
                        double d6 = d3 + 1.0;
                        double d7 = d3 + 1.0;
                        double d8 = d6 * d7;
                        int i21 = d5 != d8 ? (!Double.isNaN(d5) && !Double.isNaN(d8) ? Double.compare(d5, d8) : -1) : 0;
                        if (i21 <= 0) {
                            int tickCount = ((LocalPlayer)obj7).tickCount;
                            if (!AutoCrystallModule.evalCheck128(obj5, mutableBlockPos, tickCount)) {
                                BlockState blockState = ((ClientLevel)obj6).getBlockState(mutableBlockPos);
                                if (AutoCrystallModule.evalCheck399(blockState) || flag && blockState.canBeReplaced()) {
                                    BlockPos obj11 = mutableBlockPos.above();
                                    if (((ClientLevel)obj6).isEmptyBlock(obj11)) {
                                        double obj12 = AutoCrystallModule.Profile.calcScalar121(obj5, obj10, 12.0, obj8);
                                        int i22 = obj12 != d4 ? (!Double.isNaN(obj12) && !Double.isNaN(d4) ? Double.compare(obj12, d4) : 1) : 0;
                                        if (i22 >= 0 || AutoCrystallModule.runStep387(obj8, obj12)) {
                                            BlockPos obj13 = mutableBlockPos.immutable();
                                            AutoCrystallModule.Candidate candidate = new AutoCrystallModule.Candidate(obj13, obj12);
                                            list.add(candidate);
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                i15++;
            }

            Comparator obj14 = Comparator.comparingDouble(AutoCrystallModule.readValue523());
            Comparator comparator = obj14.reversed();
            list.sort(comparator);
            Object obj15 = null;

            for (Object obj16 : list) {
                AutoCrystallModule.Candidate obj17 = (AutoCrystallModule.Candidate)obj16;
                if (obj15 != null) {
                    double obj18 = AutoCrystallModule.Candidate.readBound(obj17) + 6.0;
                    double score = ((AutoCrystallModule.PlacePlan)obj15).score;
                    int i23 = obj18 != score ? (!Double.isNaN(obj18) && !Double.isNaN(score) ? Double.compare(obj18, score) : 1) : 0;
                    if (i23 <= 0) {
                        break;
                    }
                }

                BlockPos obj19 = AutoCrystallModule.Candidate.readBase3(obj17);
                Object obj20 = resolveObject221(obj5, obj6, obj7, obj8, obj19);
                if (obj20 != null) {
                    if (obj15 != null) {
                        double score2 = ((AutoCrystallModule.PlacePlan)obj20).score;
                        double score3 = ((AutoCrystallModule.PlacePlan)obj15).score;
                        int i24 = score2 != score3 ? (!Double.isNaN(score2) && !Double.isNaN(score3) ? Double.compare(score2, score3) : -1) : 0;
                        if (i24 <= 0) {
                            continue;
                        }
                    }

                    obj15 = obj20;
                }
            }

            return obj15;
        }

        public static Object resolveObject221(Object obj, Object obj2, Object obj3, Object obj4, Object obj5) {
            return AutoCrystallModule.Hit.resolveObject705(obj, obj2, obj3, obj4, obj5, null);
        }
    }

    public record Profile(
        Player player, int stamp, Vec3 seen, Vec3 feet, AABB box, float armor, float toughness, int protection, int resistance, BlocksAttacks shield, Vec3 view
    ) {
        @Override
        public final String toString() {
            return (String)toStringImpl(this);
        }

        @Override
        public final int hashCode() {
            return hashCodeImpl(this);
        }

        @Override
        public final boolean equals(Object obj) {
            return equalsImpl(this, obj);
        }

        public Player player() {
            return (Player)playerImpl(this);
        }

        public int stamp() {
            Object instance = this;
            return ((AutoCrystallModule.Profile)instance).stamp;
                }

        public Vec3 seen() {
            Object instance = this;
            return (Vec3)(((AutoCrystallModule.Profile)instance).seen);
                }

        public Vec3 feet() {
            return (Vec3)feetImpl(this);
        }

        public AABB box() {
            return (AABB)boxImpl(this);
        }

        public float armor() {
            Object instance = this;
            return ((AutoCrystallModule.Profile)instance).armor;
                }

        public float toughness() {
            Object instance = this;
            return ((AutoCrystallModule.Profile)instance).toughness;
                }

        public int protection() {
            Object instance = this;
            return ((AutoCrystallModule.Profile)instance).protection;
                }

        public int resistance() {
            Object instance = this;
            return ((AutoCrystallModule.Profile)instance).resistance;
                }

        public BlocksAttacks shield() {
            Object instance = this;
            return (BlocksAttacks)(((AutoCrystallModule.Profile)instance).shield);
                }

        public Vec3 view() {
            Object instance = this;
            return (Vec3)(((AutoCrystallModule.Profile)instance).view);
                }

        private static String buildText40(AutoCrystallModule.Profile profile) {
            return RecordSupport.toString(
                profile,
                AutoCrystallModule.Profile.class,
                "player;stamp;seen;feet;box;armor;toughness;protection;resistance;shield;view",
                "1:player\n1:stamp\n1:seen\n1:feet\n1:box\n1:armor\n1:toughness\n1:protection\n1:resistance\n1:shield\n1:view"
            );
        }

        private static int calcNum289(AutoCrystallModule.Profile profile) {
            return RecordSupport.hashCode(
                profile,
                AutoCrystallModule.Profile.class,
                "player;stamp;seen;feet;box;armor;toughness;protection;resistance;shield;view",
                "1:player\n1:stamp\n1:seen\n1:feet\n1:box\n1:armor\n1:toughness\n1:protection\n1:resistance\n1:shield\n1:view"
            );
        }

        private static boolean evalCheck507(AutoCrystallModule.Profile profile, Object obj) {
            return RecordSupport.equals(
                profile,
                obj,
                AutoCrystallModule.Profile.class,
                "player;stamp;seen;feet;box;armor;toughness;protection;resistance;shield;view",
                "1:player\n1:stamp\n1:seen\n1:feet\n1:box\n1:armor\n1:toughness\n1:protection\n1:resistance\n1:shield\n1:view"
            );
        }

        public static Object boxImpl(Object instance) {
            return ((AutoCrystallModule.Profile)instance).box;
        }

        public static boolean equalsImpl(Object instance, Object obj) {
            return evalCheck507((AutoCrystallModule.Profile)instance, obj);
        }

        public static Object feetImpl(Object instance) {
            return ((AutoCrystallModule.Profile)instance).feet;
        }

        public static int hashCodeImpl(Object instance) {
            return calcNum289((AutoCrystallModule.Profile)instance);
        }

        public static Object playerImpl(Object instance) {
            return ((AutoCrystallModule.Profile)instance).player;
        }

        public static Object toStringImpl(Object instance) {
            return buildText40((AutoCrystallModule.Profile)instance);
        }

        public static Vec3 readFeet(AutoCrystallModule.Profile profile) {
            return profile.feet;
        }

        public static double calcScalar121(Object obj, Object obj2, double d, Object obj3) {
            if (!evalCheck301(obj3)) {
                return 0.0;
            }

            Object obj4 = AutoCrystallModule.resolveObject724(obj, obj3);
            Vec3 feet = ((AutoCrystallModule.Profile)obj4).feet;
            double d2 = ((Vec3)obj2).distanceTo(feet) / d;
            int i = d2 != 1.0 ? (!Double.isNaN(d2) && !Double.isNaN(1.0) ? Double.compare(d2, 1.0) : -1) : 0;
            if (i > 0) {
                return 0.0;
            }

            double obj5 = 1.0 - d2;
            float f = (float)((obj5 * obj5 + obj5) / 2.0 * 7.0 * d + 1.0);
            float f2 = calcScalar49(obj3, f);
            int i2 = f2 != 0.0F ? (!Float.isNaN(f2) && !Float.isNaN(0.0F) ? Float.compare(f2, 0.0F) : 1) : 0;
            double d3;
            if (i2 <= 0) {
                d3 = 0.0;
            } else {
                int obj6 = d != 10.0 ? (!Double.isNaN(d) && !Double.isNaN(10.0) ? Double.compare(d, 10.0) : -1) : 0;
                boolean flag = obj6 == 0;
                Object obj7 = resolveObject183(obj3, obj2, flag);
                d3 = calcScalar112(obj3, obj4, obj7, f2);
            }

            return d3;
        }

        public static Object resolveObject694(Object obj, Object obj2, double d, Object obj3, Object obj4, Object obj5) {
            if (!evalCheck301(obj3)) {
                return AutoCrystallModule.Hit.NONE;
            }

            Object obj6 = AutoCrystallModule.resolveObject724(obj, obj3);
            Vec3 feet = ((AutoCrystallModule.Profile)obj6).feet;
            double d2 = ((Vec3)obj2).distanceTo(feet) / d;
            int i = d2 != 1.0 ? (!Double.isNaN(d2) && !Double.isNaN(1.0) ? Double.compare(d2, 1.0) : -1) : 0;
            if (i > 0) {
                return AutoCrystallModule.Hit.NONE;
            }

            double obj7 = 1.0 - d2;
            AABB box = ((AutoCrystallModule.Profile)obj6).box;
            double d3 = AutoCrystallModule.calcScalar85(obj2, obj3, box, obj4, obj5);
            double d4 = obj7 * d3;
            float f = (float)((d4 * d4 + d4) / 2.0 * 7.0 * d + 1.0);
            float f2 = calcScalar49(obj3, f);
            boolean flag = obj5 != null;
            Object obj8 = resolveObject183(obj3, obj2, flag);
            float f3 = calcScalar64(obj6, obj8, obj2, f2);
            float f4 = f2 - f3;
            int i2 = f4 != 0.0F ? (!Float.isNaN(f4) && !Float.isNaN(0.0F) ? Float.compare(f4, 0.0F) : 1) : 0;
            if (i2 <= 0) {
                return AutoCrystallModule.Hit.NONE;
            }

            double obj9 = calcScalar112(obj3, obj6, obj8, f4);
            double d5 = obj9;
            Object obj10 = AutoCrystallModule.readValue558((AutoCrystallModule)obj);
            if (obj3 != obj10 && AutoCrystallModule.evalCheck346(obj, obj3)) {
                double obj11 = AutoCrystallModule.calcScalar48(obj, obj3);
                double d6 = f4;
                int i3 = d6 != obj11 ? (!Double.isNaN(d6) && !Double.isNaN(obj11) ? Double.compare(d6, obj11) : -1) : 0;
                if (i3 > 0) {
                    float obj12 = (float)(f4 - obj11);
                    d5 = calcScalar112(obj3, obj6, obj8, obj12);
                } else {
                    d5 = 0.0;
                }
            }

            double obj13 = f4;
            return new AutoCrystallModule.Hit(obj9, obj13, d5);
        }

        public static Object resolveObject183(Object obj, Object obj2, boolean flag) {
            boolean obj3 = flag;
            DamageSource damageSource;
            if (obj3) {
                damageSource = ((Player)obj).level().damageSources().badRespawnPointExplosion((Vec3)obj2);
            } else {
                damageSource = ((Player)obj).level().damageSources().explosion((Entity)null, (Entity)null);
            }

            return damageSource;
        }

        public static float calcScalar49(Object obj, float f) {
            float obj2 = f;
            int[] difficultyCases = CrystalCalculationSwitches.difficultyCases;
            int i = ((Player)obj).level().getDifficulty().ordinal();
            int i2 = difficultyCases[i];
            switch (i2) {
                case 1:
                    obj2 = 0.0F;
                    break;
                case 2:
                    obj2 = Math.min(f / 2.0F + 1.0F, f);
                    break;
                case 3:
                    obj2 = f * 1.5F;
            }

            return obj2;
        }

        public static float calcScalar64(Object obj, Object obj2, Object obj3, float f) {
            BlocksAttacks shield = ((AutoCrystallModule.Profile)obj).shield;
            if (shield != null) {
                Optional obj4 = shield.bypassedBy();
                Function func = AutoCrystallModule.readValue569((DamageSource)obj2);
                Optional opt = obj4.map(func);
                Boolean flag = false;
                Object obj5 = opt.orElse(flag);
                if (!(Boolean)obj5) {
                    Vec3 feet = ((AutoCrystallModule.Profile)obj).feet;
                    Vec3 vec = ((Vec3)obj3).subtract(feet);
                    double x = vec.x;
                    double z = vec.z;
                    Vec3 vec3 = new Vec3(x, 0.0, z);
                    double d = vec3.lengthSqr();
                    int i = d != 1.0E-12 ? (!Double.isNaN(d) && !Double.isNaN(1.0E-12) ? Double.compare(d, 1.0E-12) : 1) : 0;
                    double d2;
                    if (i < 0) {
                        d2 = 0.0;
                    } else {
                        Vec3 obj6 = vec3.normalize();
                        Vec3 view = ((AutoCrystallModule.Profile)obj).view;
                        double d3 = obj6.dot(view);
                        double d4 = -1.0;
                        d2 = Math.acos(Mth.clamp(d3, d4, 1.0));
                    }

                    return shield.resolveBlockedDamage((DamageSource)obj2, f, d2);
                }
            }

            return 0.0F;
        }

        public static boolean evalCheck301(Object obj) {
            return obj != null && ((Player)obj).isAlive() && !((Player)obj).isCreative() && !((Player)obj).isSpectator();
        }

        public static double calcScalar112(Object obj, Object obj2, Object obj3, float f) {
            float armor = ((AutoCrystallModule.Profile)obj2).armor;
            float toughness = ((AutoCrystallModule.Profile)obj2).toughness;
            float damageAfterAbsorb = CombatRules.getDamageAfterAbsorb((LivingEntity)obj, f, (DamageSource)obj3, armor, toughness);
            float resistance = ((AutoCrystallModule.Profile)obj2).resistance;
            float f2 = Math.max(damageAfterAbsorb * resistance / 25.0F, 0.0F);
            int i = f2 != 0.0F ? (!Float.isNaN(f2) && !Float.isNaN(0.0F) ? Float.compare(f2, 0.0F) : 1) : 0;
            if (i <= 0) {
                return 0.0;
            }

            float protection = ((AutoCrystallModule.Profile)obj2).protection;
            return CombatRules.getDamageAfterMagicAbsorb(f2, protection);
        }

        public static Player readPlayer(AutoCrystallModule.Profile profile) {
            return profile.player;
        }

        public static int readStamp(AutoCrystallModule.Profile profile) {
            return profile.stamp;
        }

        public static Vec3 readSeen(AutoCrystallModule.Profile profile) {
            return profile.seen;
        }
    }

}
