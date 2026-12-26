package ru.veylance.client.module.misc;
import ru.veylance.client.api.BackgroundClientManager;
import ru.veylance.client.util.BackgroundModule;
import ru.veylance.client.util.BlockInteractionPackets;
import ru.veylance.client.module.BooleanSetting;
import ru.veylance.client.module.ClientModule;
import ru.veylance.client.util.ContainerSignScanner;
import ru.veylance.client.util.InteractionPositionCandidates;
import ru.veylance.client.module.combat.killaura.LookRotation;
import ru.veylance.client.module.ModuleCategory;
import ru.veylance.client.module.ModuleRegistry;
import ru.veylance.client.module.MultiSelectSetting;
import ru.veylance.client.hud.NotificationsHudWidget;
import ru.veylance.client.module.combat.killaura.RotationController;
import ru.veylance.client.module.SliderSetting;
import ru.veylance.client.module.StringSetting;

import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.BiConsumer;
import java.util.function.BooleanSupplier;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.ToDoubleFunction;
import java.util.function.ToIntFunction;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.client.gui.components.LerpingBossEvent;
import net.minecraft.client.multiplayer.ClientChunkCache;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.ClientInput;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundContainerSetContentPacket;
import net.minecraft.network.protocol.game.ServerboundContainerClosePacket;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import net.minecraft.network.protocol.game.ServerboundPunchPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket.Action;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResult.Success;
import net.minecraft.world.InteractionResult.SwingSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.food.Foods;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.item.component.SwingAnimation;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import ru.veylance.mixin.BossHealthOverlayAccessor;
import ru.veylance.mixin.ClientInputAccessor;
import ru.veylance.mixin.MultiPlayerGameModeAccessor1;
import ru.veylance.client.util.RecordSupport;
import ru.veylance.client.util.Exceptions;

public final class AppleFarmerModule extends ClientModule implements BackgroundModule {
    private static final String label320 = "[Apple Farmer] ";
    private static final String label322 = "осталось времени";
    private static final int count600 = 10;
    private static final int count601 = 40;
    private static final int count602 = 3;
    private static final int count603 = 12;
    private static final int count604 = 40;
    private static final int count605 = 3;
    private static final int count606 = 3;
    private static final int count607 = 10;
    private static final int[] countArray29;
    private static final int[] countArray30;
    private static final int[] countArray31;
    private static final int count608 = 14;
    private static final int count609 = 60;
    private static final int count610 = 80;
    private static final int count611 = 20;
    private static final int count612 = 5;
    private static final Object state246;
    private static final Object state247;
    private static final Object state248;
    private static final int count613 = 6;
    private static final int count614 = 80;
    private static final int count615 = 600;
    private static final int count616 = 200;
    private static final int count617 = 10;
    private static final double coord158 = 0.35;
    private static final int count618 = 16;
    private static final float[] ratioArray89;
    private static final double[] coordArray8;
    private static final int count619 = 80;
    private static final double coord159 = 0.4;
    private static final double coord160 = 2.0;
    private static final double coord161 = 12.0;
    private static final int count620 = 100;
    private static final int count621 = 3;
    private static final int count622 = 20;
    private static final int count623 = 20;
    private static final int count624 = 45;
    private static final int count625 = 5;
    private static final int count626 = 4;
    private static final int count627 = 6000;
    private static final double coord162 = 1.0;
    private static final int count628 = 3;
    private static final int count629 = 600;
    private static final int count630 = 20;
    private static final int count631 = 200;
    private static final int count632 = 400;
    private static final int count633 = 600;
    private static final long stamp175 = 500L;
    private final StringSetting stringSetting1;
    private final StringSetting stringSetting4;
    private final StringSetting stringSetting5;
    private final SliderSetting collect_everySetting;
    private final BooleanSetting throw_sticksSetting;
    private final BooleanSetting throw_saplingsSetting;
    private final BooleanSetting throw_logsSetting;
    private final MultiSelectSetting discardSetting;
    private final List entries82;
    private final List entries83;
    private final List entries84;
    private final List entries85;
    private final Map table72;
    private final Map table73;
    private final AppleFarmerModule.ActionQueue actionQueue1;
    private AppleFarmerModule.Visit visit1;
    private Object state249;
    private Set tracked19;
    private int count634;
    private int count635;
    private int count636;
    private int count637;
    private int count638;
    private boolean enabled206;
    private ItemStack itemStack3;
    private boolean enabled207;
    private volatile int count639;
    private volatile Object state250;
    private volatile Object state251;
    private volatile Object state252;
    private BlockPos blockPos7;
    private Item item16;
    private int count640;
    private int count641;
    private int count642;
    private int count643;
    private int count644;
    private int count645;
    private int count646;
    private String label323;
    private final Set tracked20;
    private Object state253;
    private boolean enabled208;
    private boolean enabled209;
    private int count647;
    private boolean enabled210;
    private boolean enabled211;
    private Object state254;
    private int count648;
    private int count649;
    private int count650;
    private int count651;
    private int count652;
    private int count653;
    private int count654;
    private final Set tracked21;
    private Object state255;
    private int count655;
    private final Map table74;
    private int count656;
    private boolean enabled212;
    private int count657;
    private int count658;
    private boolean enabled213;
    private Object state256;
    private volatile Object state257;
    private volatile float ratio1275;
    private int count659;
    private int count660;
    private int count661;
    private int count662;
    private final Set tracked22;
    private Object state258;
    private long stamp176;

    public AppleFarmerModule() {
        super("applefarmer", "AppleFarmer", ModuleCategory.MISC, "hud-box", 0.0F, false);
        Object obj = resolveObject187();
        this.stringSetting1 = (StringSetting)this.addSetting(new StringSetting("loot_label", "Имя сундука для лута", (String)obj).setMaxLength(32));
        Object obj2 = resolveObject187();
        this.stringSetting4 = (StringSetting)this.addSetting(new StringSetting("bones_label", "Имя сундука с костями", (String)obj2).setMaxLength(32));
        Object obj3 = resolveObject187();
        this.stringSetting5 = (StringSetting)this.addSetting(new StringSetting("xp_label", "Имя сундука с опытом", (String)obj3).setMaxLength(32));
        this.collect_everySetting = (SliderSetting)this.addSetting(new SliderSetting("collect_every", "Подбор дропа раз в N деревьев", 4, 30, 1, 6, ""));
        this.throw_sticksSetting = new BooleanSetting("throw_sticks", "Палки", true);
        this.throw_saplingsSetting = new BooleanSetting("throw_saplings", "Лишние саженцы", true);
        this.throw_logsSetting = new BooleanSetting("throw_logs", "Брёвна", false);
        BooleanSetting booleanSetting = this.throw_sticksSetting;
        BooleanSetting booleanSetting2 = this.throw_saplingsSetting;
        BooleanSetting booleanSetting3 = this.throw_logsSetting;
        List list = List.of(booleanSetting, booleanSetting2, booleanSetting3);
        this.discardSetting = (MultiSelectSetting)this.addSetting(new MultiSelectSetting("discard", "Выбрасывать", list));
        this.entries82 = new ArrayList();
        this.entries83 = new ArrayList();
        this.entries84 = new ArrayList();
        this.entries85 = new ArrayList();
        this.table72 = new HashMap();
        this.table73 = new HashMap();
        this.actionQueue1 = new AppleFarmerModule.ActionQueue();
        this.visit1 = AppleFarmerModule.Visit.NONE;
        Set set = Set.of();
        this.tracked19 = set;
        this.count638 = -1;
        this.itemStack3 = ItemStack.EMPTY;
        this.blockPos7 = BlockPos.ZERO;
        this.item16 = Items.AIR;
        this.label323 = "";
        this.tracked20 = new HashSet();
        this.tracked21 = new HashSet();
        this.table74 = new HashMap();
        this.count661 = -1;
        this.tracked22 = new HashSet();
        StringSetting stringSetting = this.stringSetting1;
        BooleanSupplier booleanSupplier = resolveBooleanSupplier44();
        stringSetting.setVisibility(booleanSupplier);
        StringSetting stringSetting2 = this.stringSetting4;
        BooleanSupplier booleanSupplier2 = resolveBooleanSupplier60();
        stringSetting2.setVisibility(booleanSupplier2);
        StringSetting stringSetting3 = this.stringSetting5;
        BooleanSupplier booleanSupplier3 = resolveBooleanSupplier70();
        stringSetting3.setVisibility(booleanSupplier3);
    }

    public LocalPlayer owner() {
        return (LocalPlayer)ownerImpl(this);
    }

    public static AppleFarmerModule of(LocalPlayer player) {
        return (AppleFarmerModule)resolveObject313(player);
    }

    public static AppleFarmerModule of(ClientLevel level) {
        return (AppleFarmerModule)resolveObject264(level);
    }

    @Override
    public boolean canRunInBackground(LocalPlayer player_arg) {
        Object instance = this;
        Object player = player_arg;
        return player != null && ((AppleFarmerModule)instance).state253 == player;
        }

    @Override
    public void toBackground() {
        Object instance = this;
        if (((AppleFarmerModule)instance).enabled211) {
            ((AppleFarmerModule)instance).enabled211 = false;
            Minecraft.getInstance().options.keyUse.setDown(false);
        }
        }

    @Override
    public void parkedPacket(Minecraft var1_arg, Packet var2_arg) {
        Object instance = this;
        Object obj = var1_arg;
        Object obj2 = var2_arg;
        runStep118(instance, obj, obj2);
        }

    @Override
    public boolean opensContainer() {
        Object instance = this;
        AppleFarmerModule.Visit visit = ((AppleFarmerModule)instance).visit1;
        AppleFarmerModule.Visit visit2 = AppleFarmerModule.Visit.OPENING;
        return visit == visit2;
        }

    @Override
    protected void onEnable() {
        Object instance = this;
        Minecraft mc = Minecraft.getInstance();
        execStep568(instance, mc);
        }

    @Override
    protected void onDisable() {
        onDisableImpl(this);
    }

    public void update81(ClientLevel var1_arg, BlockPos var2_arg, BlockState var3_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        Object obj3 = var2_arg;
        Object obj4 = var3_arg;
        if (((AppleFarmerModule)obj).isEnabled()) {
            ClientLevel obj5 = Minecraft.getInstance().level;
            if (obj2 == obj5) {
                BlockPos obj6 = ((BlockPos)obj3).immutable();
                Object obj7 = ((AppleFarmerModule)obj).table73.remove(obj6);
                AppleFarmerModule.Pending pending = (AppleFarmerModule.Pending)obj7;
                Object obj8;
                if (pending != null) {
                    obj8 = AppleFarmerModule.Pending.wasImpl(pending);
                } else {
                    obj8 = resolveObject382(obj, obj6);
                }

                Block obj9 = ((BlockState)obj4).getBlock();
                Object obj10 = resolveObject280(obj, obj9);
                if (obj8 != obj10 && ((AppleFarmerModule)obj).state253 != null) {
                    BlockPos obj11 = ((LocalPlayer)((AppleFarmerModule)obj).state253).blockPosition();
                    if (obj6.closerThan(obj11, 11.0)) {
                        execStep556(obj);
                    }
                }

                Block obj12 = ((BlockState)obj4).getBlock();
                execStep356(obj, obj12, obj6);
                return;
            }
        }
        }

    public static void update82(ClientLevel var0_arg, LevelChunk var1_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        Object obj3 = resolveObject264(obj);
        if (obj3 != null) {
            execStep792(obj3, obj2);
        }
        }

    @Override
    public void tick(Minecraft mc) {
        tickImpl(this, mc);
    }

    public void update83(LocalPlayer var1_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        Minecraft mc = Minecraft.getInstance();
        if (((AppleFarmerModule)obj).isEnabled()) {
            LocalPlayer obj3 = mc.player;
            if (obj2 == obj3 && mc.level != null && mc.gameMode != null) {
                AppleFarmerModule.ActionQueue.stepImpl(((AppleFarmerModule)obj).actionQueue1);
                AppleFarmerModule.ActionQueue.reset_if_emptyImpl(((AppleFarmerModule)obj).actionQueue1);
                return;
            }
        }
        }

    public static AppleFarmerModule.Click craft_step(InventoryMenu inventoryMenu, boolean flag) {
        return (AppleFarmerModule.Click)craft_stepImpl(inventoryMenu, flag);
    }

    public static int grid_bones(InventoryMenu inventoryMenu) {
        return grid_bonesImpl(inventoryMenu);
    }

    public static int stow_slot(InventoryMenu inventoryMenu, ItemStack stack) {
        return stow_slotImpl(inventoryMenu, stack);
    }

    public static boolean junk(Slot slot, Set set, AppleFarmerModule.Discard discard) {
        return junkImpl(slot, set, discard);
    }

    public static int junk_choice(double[] doubles, float[] floats, float f) {
        return junk_choiceImpl(doubles, floats, f);
    }

    public static double junk_reach(List list, Vec3 vec, Vec3 vec2, float f, float f2, double d, Predicate pred) {
        return junk_reachImpl(list, vec, vec2, f, f2, d, pred);
    }

    public static boolean junk_returns(Vec3 vec, Vec3 vec2, double d) {
        return junk_returnsImpl(vec, vec2, d);
    }

    public static Vec3 junk_rest(Vec3 vec, float f, float f2, double d, Predicate pred) {
        return (Vec3)junk_restImpl(vec, f, f2, d, pred);
    }

    public static double junk_slide(double[] doubles, int i, double d, Predicate pred) {
        return junk_slideImpl(doubles, i, d, pred);
    }

    public static boolean invisibility_drink(ItemStack stack) {
        return invisibility_drinkImpl(stack);
    }

    public static int meal_index(List list) {
        return meal_indexImpl(list);
    }

    public static boolean safe_food(ItemStack stack) {
        return safe_foodImpl(stack);
    }

    public static boolean wanted_drop(ItemStack stack, boolean flag, AppleFarmerModule.Discard discard) {
        return wanted_dropImpl(stack, flag, discard);
    }

    public static void update84(LocalPlayer var0_arg) {
        Object obj = var0_arg;
        Object obj2 = resolveObject313(obj);
        if (obj2 != null) {
            Object obj3 = ((AppleFarmerModule)obj2).state257;
            if (obj3 != null) {
                double obj4 = ((Vec3)obj3).x;
                double d = ((LocalPlayer)obj).getX();
                double d2 = obj4 - d;
                double d3 = ((Vec3)obj3).z;
                double d4 = ((LocalPlayer)obj).getZ();
                double d5 = d3 - d4;
                float f = ((AppleFarmerModule)obj2).ratio1275;
                Object obj5 = steer_keysImpl(d2, d5, f);
                if (obj5 != null) {
                    boolean obj6;
                    if (((LocalPlayer)obj).horizontalCollision && ((LocalPlayer)obj).onGround()) {
                        obj6 = true;
                    } else {
                        obj6 = false;
                    }

                    ClientInput obj7 = ((LocalPlayer)obj).input;
                    int i = ((int[])obj5)[0];
                    boolean flag = i > 0;
                    int i2 = ((int[])obj5)[0];
                    boolean flag2 = i2 < 0;
                    int i3 = ((int[])obj5)[1];
                    boolean flag3 = i3 > 0;
                    int i4 = ((int[])obj5)[1];
                    boolean flag4 = i4 < 0;
                    Input input2 = new Input(flag, flag2, flag3, flag4, obj6, false, false);
                    obj7.keyPresses = input2;
                    ClientInputAccessor clientInputAccessor = (ClientInputAccessor)((LocalPlayer)obj).input;
                    float f2 = ((int[])obj5)[1];
                    float f3 = ((int[])obj5)[0];
                    Vec2 vec2 = new Vec2(f2, f3).normalized();
                    clientInputAccessor.veylance$setMoveVector(vec2);
                }
            }
        }
        }

    public static int[] steer_keys(double d, double d2, float f) {
        return (int[])steer_keysImpl(d, d2, f);
    }

    public static BlockPos cheapest(List list, Map map, BlockPos pos, ToDoubleFunction toDoubleFunction, Predicate pred) {
        return (BlockPos)cheapestImpl(list, map, pos, toDoubleFunction, pred);
    }

    public static boolean reachable(BlockPos pos, Vec3 vec, double d) {
        return reachableImpl(pos, vec, d);
    }

    public static double leaf_cost(BlockPos pos, int i, Vec3 vec, double d) {
        return leaf_costImpl(pos, i, vec, d);
    }

    public AABB resolveAABB2(ClientLevel var1_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        Object obj3 = ((AppleFarmerModule)obj).state258;
        if (((AppleFarmerModule)obj).isEnabled() && obj3 != null) {
            long obj4 = System.currentTimeMillis();
            long l = ((AppleFarmerModule)obj).stamp176;
            if (Long.compare(obj4 - l, 500L) <= 0) {
                VoxelShape obj5 = ((ClientLevel)obj2).getBlockState((BlockPos)obj3).getShape((BlockGetter)obj2, (BlockPos)obj3);
                boolean flag = obj5.isEmpty();
                AABB box;
                if (flag) {
                    box = new AABB((BlockPos)obj3);
                } else {
                    box = obj5.bounds().move((BlockPos)obj3);
                }

                return (AABB)(box);
            }
        }

        return null;
        }

    public static AppleFarmerModule.Step next_step(AbstractContainerMenu abstractContainerMenu, AppleFarmerModule.Errand errand, Set set, AppleFarmerModule.Discard discard) {
        return (AppleFarmerModule.Step)next_stepImpl(abstractContainerMenu, errand, set, discard);
    }

    public static int deposit_slot(AbstractContainerMenu abstractContainerMenu, Set set, AppleFarmerModule.Discard discard) {
        return deposit_slotImpl(abstractContainerMenu, set, discard);
    }

    public static Stream loot_slots(AbstractContainerMenu abstractContainerMenu, Set set, AppleFarmerModule.Discard discard) {
        return (Stream)loot_slotsImpl(abstractContainerMenu, set, discard);
    }

    public static int supplies_held(AbstractContainerMenu abstractContainerMenu, List list) {
        return supplies_heldImpl(abstractContainerMenu, list);
    }

    public static int supply_slot(AbstractContainerMenu abstractContainerMenu, List list) {
        return supply_slotImpl(abstractContainerMenu, list);
    }

    public static boolean has_room(AbstractContainerMenu abstractContainerMenu, ItemStack stack, boolean flag) {
        return has_roomImpl(abstractContainerMenu, stack, flag);
    }

    public static boolean label_matches(String str, String str2) {
        return label_matchesImpl(str, str2);
    }

    public boolean isValid7(Minecraft mc, Packet packet) {
        return runStep118(this, mc, packet);
    }

    public int computeIndex91(int i) {
        Object obj = this;
        int i2 = i;
        if (((AppleFarmerModule)obj).isEnabled()) {
            i2 = Math.max(i, 30);
        }

        return i2;
        }

    private static String resolveLabel42() {
        return (String)resolveObject187();
    }

    private static boolean hasMatch15(ItemStack var0_arg) {
        Object obj = var0_arg;
        Object obj2 = state248;
        Item item = ((ItemStack)obj).getItem();
        if (!((List)obj2).contains(item)) {
            TagKey obj3 = ItemTags.HOES;
            if (!((ItemStack)obj).is(obj3)) {
                return false;
            }
        }

        ResourceKey obj4 = Enchantments.EFFICIENCY;
        return runStep164(obj, obj4) >= 3 & true;
        }

    private static boolean hasMatch14(ItemStack var0_arg) {
        Object obj = var0_arg;
        Object obj2 = state247;
        Item item = ((ItemStack)obj).getItem();
        if (!((List)obj2).contains(item)) {
            TagKey obj3 = ItemTags.AXES;
            if (!((ItemStack)obj).is(obj3)) {
                return false;
            }
        }

        ResourceKey obj4 = Enchantments.EFFICIENCY;
        return runStep164(obj, obj4) >= 8 & true;
        }

    private static boolean check121(ItemStack stack) {
        return runStep175(stack);
    }

    private static boolean log(ItemStack stack) {
        return logImpl(stack);
    }

    private static boolean lmb_potion_slot_0(Holder var0_arg, ItemStack var1_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        Object obj3 = obj;
        DataComponentType dataComponentType = DataComponents.POTION_CONTENTS;
        PotionContents potionContents = PotionContents.EMPTY;
        Object obj4 = ((ItemStack)obj2).getOrDefault(dataComponentType, potionContents);

        for (Object obj5 : ((PotionContents)obj4).getAllEffects()) {
            boolean obj6 = ((MobEffectInstance)obj5).getEffect().equals(obj3);
            if (obj6) {
                return true;
            }
        }

        return false;
        }

    private static boolean lmb_slot_of_0(Item var0_arg, ItemStack var1_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        return ((ItemStack)obj2).is((Item)obj);
        }

    private static void lmb_find_containers_0(String var0_arg, RandomizableContainerBlockEntity[] var1_arg, String var2_arg, String var3_arg, RandomizableContainerBlockEntity var4_arg, String var5_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        Object obj3 = var2_arg;
        Object obj4 = var3_arg;
        Object obj5 = var4_arg;
        Object obj6 = var5_arg;
        if (label_matchesImpl(obj6, obj)) {
            ((Object[])obj2)[0] = obj5;
        } else if (label_matchesImpl(obj6, obj3)) {
            ((Object[])obj2)[1] = obj5;
        } else if (label_matchesImpl(obj6, obj4)) {
            ((Object[])obj2)[2] = obj5;
        }
        }

    private static boolean lmb_supplies_held_0(List var0_arg, Slot var1_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        boolean flag = ((Slot)obj2).container instanceof Inventory;
        if (!flag) {
            return false;
        }

        Item obj3 = ((Slot)obj2).getItem().getItem();
        return ((List)obj).contains(obj3);
        }

    private static boolean lmb_loot_slots_0(Set var0_arg, AppleFarmerModule.Discard var1_arg, Slot var2_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        Object obj3 = var2_arg;
        boolean flag = ((Slot)obj3).container instanceof Inventory;
        if (!flag) {
            return false;
        }

        if (((Slot)obj3).getContainerSlot() >= 36) {
            return false;
        }

        if (!((Slot)obj3).hasItem()) {
            return false;
        }

        Integer obj4 = ((Slot)obj3).getContainerSlot();
        if (((Set)obj).contains(obj4)) {
            return false;
        }

        if (evalCheck331(((Slot)obj3).getItem())) {
            return false;
        }

        ItemStack obj5 = ((Slot)obj3).getItem();
        return !AppleFarmerModule.Discard.takesImpl(obj2, obj5);
        }

    private static int lmb_deposit_slot_1(Slot var0_arg) {
        Object obj = var0_arg;
        return ((Slot)obj).index;
        }

    private static boolean lmb_deposit_slot_0(AbstractContainerMenu var0_arg, Slot var1_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        ItemStack stack = ((Slot)obj2).getItem();
        return has_roomImpl(obj, stack, true);
        }

    private static double lmb_chest_point_1(Vec3 var0_arg, Vec3 var1_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        return ((Vec3)obj2).distanceToSqr((Vec3)obj);
        }

    private static boolean lmb_chest_point_0(ClientLevel var0_arg, Vec3 var1_arg, AABB var2_arg, Vec3 var3_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        Object obj3 = var2_arg;
        Object obj4 = var3_arg;
        return InteractionPositionCandidates.is_visible((Level)obj, (Vec3)obj2, (Vec3)obj4, (AABB)obj3);
        }

    private void lmb_visit_0(Minecraft var1_arg, LocalPlayer var2_arg, ClientLevel var3_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        Object obj3 = var2_arg;
        Object obj4 = var3_arg;
        execStep266(obj, obj2, obj3, obj4);
        }

    private void lmb_ensure_tool_1(LocalPlayer var1_arg, Slot var2_arg, Minecraft var3_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        Object obj3 = var2_arg;
        Object obj4 = var3_arg;
        InteractionHand interactionHand = InteractionHand.OFF_HAND;
        execStep553(obj2, interactionHand, obj3);
        InteractionHand interactionHand2 = InteractionHand.MAIN_HAND;
        Predicate pred = resolvePredicate15();
        Object obj5 = resolveObject643(obj2, pred);
        execStep553(obj2, interactionHand2, obj5);
        execStep397(obj2);
        Object obj6 = RotationController.resolveObject413(obj, obj2);
        BlockInteractionPackets.use_item((Minecraft)obj4, (LookRotation)obj6);
        }

    private static boolean lmb_ensure_tool_2(ItemStack var0_arg) {
        Object obj = var0_arg;
        Item item = Items.EXPERIENCE_BOTTLE;
        return ((ItemStack)obj).is(item);
        }

    private static boolean lmb_ensure_tool_0(ItemStack var0_arg) {
        Object obj = var0_arg;
        Item item = Items.EXPERIENCE_BOTTLE;
        return ((ItemStack)obj).is(item);
        }

    private static void lmb_act_0(LocalPlayer var0_arg, Slot var1_arg, Runnable var2_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        Object obj3 = var2_arg;
        InteractionHand interactionHand = InteractionHand.MAIN_HAND;
        execStep553(obj, interactionHand, obj2);
        InteractionHand interactionHand2 = InteractionHand.OFF_HAND;
        Predicate pred = resolvePredicate81();
        Object obj4 = resolveObject643(obj, pred);
        execStep553(obj, interactionHand2, obj4);
        execStep397(obj);
        ((Runnable)obj3).run();
        }

    private static boolean lmb_act_1(ItemStack var0_arg) {
        Object obj = var0_arg;
        Item item = Items.PLAYER_HEAD;
        return ((ItemStack)obj).is(item);
        }

    private static boolean lmb_select_2(BlockPos var0_arg) {
        Object obj = var0_arg;
        return true;
        }

    private static boolean lmb_select_1(Vec3 var0_arg, double d, BlockPos var3_arg) {
        Object obj = var0_arg;
        Object obj2 = var3_arg;
        return reachableImpl(obj2, obj, d);
        }

    private static boolean lmb_select_0(BlockPos var0_arg) {
        Object obj = var0_arg;
        return true;
        }

    private void lmb_consume_0(LocalPlayer var1_arg, Slot var2_arg, Minecraft var3_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        Object obj3 = var2_arg;
        Object obj4 = var3_arg;
        execStep653(obj2, obj3);
        execStep397(obj2);
        ((AppleFarmerModule)obj).enabled210 = true;
        ((AppleFarmerModule)obj).count657 = 0;
        execStep915(obj, obj4, obj2);
        MultiPlayerGameMode multiPlayerGameMode = ((Minecraft)obj4).gameMode;
        InteractionHand interactionHand = InteractionHand.MAIN_HAND;
        multiPlayerGameMode.useItem((Player)obj2, interactionHand);
        }

    private static double lmb_junk_aim_4(Vec3 var0_arg, Vec3 var1_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        return ((Vec3)obj2).distanceToSqr((Vec3)obj);
        }

    private static boolean lmb_junk_aim_3(Vec3 var0_arg, Vec3 var1_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        double d = ((Vec3)obj2).distanceToSqr((Vec3)obj);
        int i = d != 144.0 ? (!Double.isNaN(d) && !Double.isNaN(144.0) ? Double.compare(d, 144.0) : 1) : 0;
        return i < 0;
        }

    private static Vec3 lmb_junk_aim_2(AbstractClientPlayer var0_arg) {
        Object obj = var0_arg;
        return (Vec3)(((AbstractClientPlayer)obj).position());
        }

    private static boolean lmb_junk_aim_1(LocalPlayer var0_arg, AbstractClientPlayer var1_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        return obj2 != obj;
        }

    private static boolean lmb_junk_aim_0(ClientLevel var0_arg, AABB var1_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        boolean flag = ((ClientLevel)obj).noBlockCollision((Entity)null, (AABB)obj2);
        return !flag;
        }

    private static boolean lmb_watch_junk_0(int i, AppleFarmerModule.Discard var1_arg, ItemEntity var2_arg) {
        Object obj = var1_arg;
        Object obj2 = var2_arg;
        if (!((ItemEntity)obj2).isAlive()) {
            return false;
        }

        if (((ItemEntity)obj2).tickCount < 20) {
            return false;
        }

        if (((ItemEntity)obj2).tickCount > i) {
            return false;
        }

        ItemStack obj3 = ((ItemEntity)obj2).getItem();
        return AppleFarmerModule.Discard.takesImpl(obj, obj3);
        }

    private static void lmb_discard_junk_1(Slot var0_arg, Set var1_arg, AppleFarmerModule.Discard var2_arg, LocalPlayer var3_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        Object obj3 = var2_arg;
        Object obj4 = var3_arg;
        if (junkImpl(obj, obj2, obj3) && ((LocalPlayer)obj4).containerMenu.getCarried().isEmpty()) {
            int obj5 = ((Slot)obj).index;
            ContainerInput containerInput = ContainerInput.THROW;
            execStep537(obj4, obj5, 1, containerInput);
        }

        execStep397(obj4);
        }

    private static boolean lmb_discard_junk_0(Set var0_arg, AppleFarmerModule.Discard var1_arg, Slot var2_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        Object obj3 = var2_arg;
        return junkImpl(obj3, obj, obj2);
        }

    private void lmb_plan_10(Minecraft var1_arg, LocalPlayer var2_arg, BlockPos var3_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        Object obj3 = var2_arg;
        Object obj4 = var3_arg;
        BlockPos pos = ((BlockPos)obj4).below();
        if (evalCheck182(obj, obj2, obj3, pos)) {
            ((AppleFarmerModule)obj).entries85.add(obj4);
            Map map = ((AppleFarmerModule)obj).table73;
            int i = ((AppleFarmerModule)obj).count644 + 20;
            AppleFarmerModule.Pending pending = new AppleFarmerModule.Pending((List<BlockPos>)null, i);
            map.put(obj4, pending);
        }
        }

    private void lmb_plan_9(BlockPos var1_arg, Minecraft var2_arg, LocalPlayer var3_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        Object obj3 = var2_arg;
        Object obj4 = var3_arg;
        ((AppleFarmerModule)obj).blockPos7 = (BlockPos)obj2;
        if (evalCheck182(obj, obj3, obj4, obj2)) {
            BlockPos obj5 = ((BlockPos)obj2).above();
            ((AppleFarmerModule)obj).entries84.remove(obj5);
            ((AppleFarmerModule)obj).entries84.add(obj5);
            Map map = ((AppleFarmerModule)obj).table73;
            int i = ((AppleFarmerModule)obj).count644 + 20;
            AppleFarmerModule.Pending pending = new AppleFarmerModule.Pending((List<BlockPos>)null, i);
            map.put(obj5, pending);
            ((AppleFarmerModule)obj).table72.clear();
        }
        }

    private static boolean lmb_plan_8(ClientLevel var0_arg, BlockPos var1_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        BlockPos pos = ((BlockPos)obj2).above();
        return ((ClientLevel)obj).getBlockState(pos).canBeReplaced();
        }

    private void lmb_plan_7(Minecraft var1_arg, LocalPlayer var2_arg, BlockPos var3_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        Object obj3 = var2_arg;
        Object obj4 = var3_arg;
        evalCheck182(obj, obj2, obj3, obj4);
        }

    private void lmb_plan_6(LocalPlayer var1_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        ((AppleFarmerModule)obj).enabled209 = true;
        List list = ((AppleFarmerModule)obj).entries83;
        execStep473(obj, obj2, list, null);
        }

    private static double lmb_plan_5(Vec3 var0_arg, BlockPos var1_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        return Math.sqrt(new AABB((BlockPos)obj2).distanceToSqr((Vec3)obj));
        }

    private void lmb_plan_4(LocalPlayer var1_arg, BlockPos var2_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        Object obj3 = var2_arg;
        List list = ((AppleFarmerModule)obj).entries82;
        execStep473(obj, obj2, list, obj3);
        }

    private static double lmb_plan_3(int i, Vec3 var1_arg, double d, BlockPos var4_arg) {
        Object obj = var1_arg;
        Object obj2 = var4_arg;
        return leaf_costImpl(obj2, i, obj, d);
        }

    private static boolean lmb_plan_2(ItemStack var0_arg) {
        Object obj = var0_arg;
        Item item = Items.APPLE;
        return ((ItemStack)obj).is(item);
        }

    private static boolean lmb_plan_1(Slot var0_arg) {
        Object obj = var0_arg;
        return obj == null ? false : ((Slot)obj).container instanceof Inventory;
        }

    private static boolean lmb_plan_0(ItemStack var0_arg) {
        Object obj = var0_arg;
        Item item = Items.BONE_MEAL;
        return ((ItemStack)obj).is(item);
        }

    private static boolean lmb_forget_chunk_0(int i, int i2, BlockPos var2_arg) {
        Object obj = var2_arg;
        return ((BlockPos)obj).getX() >> 4 == i && ((BlockPos)obj).getZ() >> 4 == i2;
        }

    private static boolean lmb_new_2() {
        return true;
        }

    private static boolean lmb_new_1() {
        return true;
        }

    private static boolean lmb_new_0() {
        return true;
        }

    private static BooleanSupplier resolveBooleanSupplier44() {
        return ((BooleanSupplier)(() -> AppleFarmerModule.readValue31()));
    }

    private static BooleanSupplier resolveBooleanSupplier60() {
        return ((BooleanSupplier)(() -> AppleFarmerModule.readValue33()));
    }

    private static BooleanSupplier resolveBooleanSupplier70() {
        return ((BooleanSupplier)(() -> AppleFarmerModule.readValue34()));
    }

    private static Predicate<ItemStack> resolvePredicate58() {
        return ((Predicate)((_p0) -> AppleFarmerModule.readValue35((ItemStack)_p0)));
    }

    private static Predicate<ItemStack> resolvePredicate70() {
        return ((Predicate)((_p0) -> AppleFarmerModule.readValue36((ItemStack)_p0)));
    }

    private static Predicate<BlockPos> resolvePredicate20(int i, int i2) {
        return makeReturn577(i, i2);
    }

    private static Predicate<ItemStack> resolvePredicate166() {
        return ((Predicate)((_p0) -> AppleFarmerModule.readValue35((ItemStack)_p0)));
    }

    private static Predicate<ItemStack> resolvePredicate118() {
        return ((Predicate)((_p0) -> AppleFarmerModule.readValue36((ItemStack)_p0)));
    }

    private static Predicate<ItemStack> resolvePredicate52() {
        return ((Predicate)((_p0) -> AppleFarmerModule.readValue36((ItemStack)_p0)));
    }

    private static Predicate<ItemStack> resolvePredicate227() {
        return ((Predicate)((_p0) -> AppleFarmerModule.readValue35((ItemStack)_p0)));
    }

    private static Predicate<ItemStack> resolvePredicate46() {
        return ((Predicate)((_p0) -> AppleFarmerModule.readValue38((ItemStack)_p0)));
    }

    private static Predicate<ItemStack> resolvePredicate55() {
        return ((Predicate)((_p0) -> ((ItemStack)_p0).isEmpty()));
    }

    private static Predicate<Slot> resolvePredicate215() {
        return ((Predicate)((_p0) -> AppleFarmerModule.readValue39((Slot)_p0)));
    }

    private static Function<Slot, Integer> resolveFunction38() {
        return ((Function)((_p0) -> new Integer(((Slot)_p0).getContainerSlot())));
    }

    private static Function<Slot, ItemStack> resolveFunction73() {
        return ((Function)((_p0) -> ((Slot)_p0).getItem()));
    }

    private static Predicate<ItemStack> resolvePredicate164() {
        return ((Predicate)((_p0) -> AppleFarmerModule.readValue40((ItemStack)_p0)));
    }

    private static ToIntFunction resolveToIntFunction2() {
        return ((ToIntFunction)((_p0) -> ((ItemStack)_p0).getCount()));
    }

    private static ToDoubleFunction resolveToDoubleFunction2(int i, Vec3 vec, double d) {
        return makeReturn578(i, vec, d);
    }

    private static Runnable resolveRunnable167(AppleFarmerModule appleFarmerModule, LocalPlayer player, BlockPos pos) {
        return makeReturn579(appleFarmerModule, player, pos);
    }

    private static ToDoubleFunction resolveToDoubleFunction19(Vec3 vec) {
        return makeReturn580(vec);
    }

    private static Runnable resolveRunnable70(AppleFarmerModule appleFarmerModule, LocalPlayer player) {
        return makeReturn581(appleFarmerModule, player);
    }

    private static Runnable resolveRunnable45(AppleFarmerModule appleFarmerModule, Minecraft mc, LocalPlayer player, BlockPos pos) {
        return makeReturn582(appleFarmerModule, mc, player, pos);
    }

    private static Predicate<BlockPos> resolvePredicate129(ClientLevel level) {
        return makeReturn583(level);
    }

    private static Runnable resolveRunnable59(AppleFarmerModule appleFarmerModule, BlockPos pos, Minecraft mc, LocalPlayer player) {
        return makeReturn584(appleFarmerModule, pos, mc, player);
    }

    private static Runnable resolveRunnable66(AppleFarmerModule appleFarmerModule, Minecraft mc, LocalPlayer player, BlockPos pos) {
        return makeReturn585(appleFarmerModule, mc, player, pos);
    }

    private static Predicate<Slot> resolvePredicate203(Set set, AppleFarmerModule.Discard discard) {
        return makeReturn586(set, discard);
    }

    private static Runnable resolveRunnable241(Slot slot, Set set, AppleFarmerModule.Discard discard, LocalPlayer player) {
        return makeReturn587(slot, set, discard, player);
    }

    private static Predicate<ItemEntity> resolvePredicate90(int i, AppleFarmerModule.Discard discard) {
        return makeReturn589(i, discard);
    }

    private static Predicate<AABB> resolvePredicate34(ClientLevel level) {
        return makeReturn590(level);
    }

    private static Predicate<AbstractClientPlayer> resolvePredicate161(LocalPlayer player) {
        return makeReturn591(player);
    }

    private static Function<AbstractClientPlayer, Vec3> resolveFunction63() {
        return ((Function)((_p0) -> AppleFarmerModule.readValue49((AbstractClientPlayer)_p0)));
    }

    private static Predicate<Vec3> resolvePredicate95(Vec3 vec) {
        return makeReturn592(vec);
    }

    private static Function<List, Stream> resolveFunction58() {
        return ((Function)((_p0) -> ((List)_p0).stream()));
    }

    private static Function<BlockPos, Vec3> resolveFunction7() {
        return ((Function)((_p0) -> Vec3.atCenterOf((BlockPos)_p0)));
    }

    private static ToDoubleFunction resolveToDoubleFunction22(Vec3 vec) {
        return makeReturn593(vec);
    }

    private static Predicate<ItemStack> resolvePredicate177() {
        return ((Predicate)((_p0) -> AppleFarmerModule.invisibility_drink((ItemStack)_p0)));
    }

    private static Runnable resolveRunnable81(AppleFarmerModule appleFarmerModule, LocalPlayer player, Slot slot, Minecraft mc) {
        return makeReturn594(appleFarmerModule, player, slot, mc);
    }

    private static Function<Slot, ItemStack> resolveFunction51() {
        return ((Function)((_p0) -> ((Slot)_p0).getItem()));
    }

    private static Predicate<BlockPos> resolvePredicate201() {
        return ((Predicate)((_p0) -> AppleFarmerModule.readValue52((BlockPos)_p0)));
    }

    private static Predicate<BlockPos> resolvePredicate120(Vec3 vec, double d) {
        return makeReturn596(vec, d);
    }

    private static Predicate<BlockPos> resolvePredicate17() {
        return ((Predicate)((_p0) -> AppleFarmerModule.readValue54((BlockPos)_p0)));
    }

    private static Runnable resolveRunnable60(LocalPlayer player, Slot slot, Runnable task) {
        return makeReturn597(player, slot, task);
    }

    private static Predicate<ItemStack> resolvePredicate79() {
        return ((Predicate)((_p0) -> AppleFarmerModule.readValue55((ItemStack)_p0)));
    }

    private static Runnable resolveRunnable87(AppleFarmerModule appleFarmerModule, LocalPlayer player, Slot slot, Minecraft mc) {
        return makeReturn598(appleFarmerModule, player, slot, mc);
    }

    private static Runnable resolveRunnable139(AppleFarmerModule appleFarmerModule, Minecraft mc, LocalPlayer player, ClientLevel level) {
        return makeReturn599(appleFarmerModule, mc, player, level);
    }

    private static Predicate<Vec3> resolvePredicate112(ClientLevel level, Vec3 vec, AABB box) {
        return makeReturn600(level, vec, box);
    }

    private static ToDoubleFunction resolveToDoubleFunction27(Vec3 vec) {
        return makeReturn601(vec);
    }

    private static Predicate<Slot> resolvePredicate193(AbstractContainerMenu abstractContainerMenu) {
        return makeReturn603(abstractContainerMenu);
    }

    private static ToIntFunction resolveToIntFunction18() {
        return ((ToIntFunction)((_p0) -> AppleFarmerModule.readValue59((Slot)_p0)));
    }

    private static Predicate<Slot> resolvePredicate135(Set set, AppleFarmerModule.Discard discard) {
        return makeReturn604(set, discard);
    }

    private static Predicate<Slot> resolvePredicate13(List list) {
        return makeReturn605(list);
    }

    private static BiConsumer<RandomizableContainerBlockEntity, String> resolveBiConsumer11(String str, RandomizableContainerBlockEntity[] randomizableContainerBlockEntityArr, String str2, String str3) {
        return makeReturn606(str, randomizableContainerBlockEntityArr, str2, str3);
    }

    private static Predicate<ItemStack> resolvePredicate116(Item item) {
        return makeReturn607(item);
    }

    private static Predicate<ItemStack> resolvePredicate138(Holder holder) {
        return makeReturn608(holder);
    }

    private static Predicate<ItemStack> resolvePredicate15() {
        return ((Predicate)((_p0) -> AppleFarmerModule.readValue64((ItemStack)_p0)));
    }

    private static Predicate<ItemStack> resolvePredicate81() {
        return ((Predicate)((_p0) -> AppleFarmerModule.readValue65((ItemStack)_p0)));
    }

    public static Object cheapestImpl(Object obj, Object obj2, Object obj3, Object obj4, Object obj5) {
        Object obj6 = obj2;
        Object obj7 = obj3;
        Object obj8 = obj4;
        Object obj9 = obj5;
        BlockPos pos = null;
        double d = 0.0;

        for (Object obj10 : (List)obj) {
            BlockPos obj11 = (BlockPos)obj10;
            if (((Predicate)obj9).test(obj11)) {
                Object obj12 = ((Map)obj6).get(obj11);
                Double d2 = (Double)obj12;
                boolean flag = ((BlockPos)obj7).equals(obj11);
                double d3;
                if (flag) {
                    d3 = 999.0;
                } else if (d2 != null) {
                    d3 = d2;
                } else {
                    d3 = ((ToDoubleFunction)obj8).applyAsDouble(obj11);
                }

                if (pos == null || Double.compare(d3, d) < 0) {
                    pos = obj11;
                    d = d3;
                }
            }
        }

        return pos;
    }

    public static Object craft_stepImpl(Object obj, boolean flag) {
        Object obj2 = obj;
        boolean flag2 = flag;
        ItemStack stack = ((InventoryMenu)obj).getCarried();
        int i = grid_bonesImpl(obj);
        if (!stack.isEmpty()) {
            if (!flag2 && evalCheck12(stack) && i < 0 && !((InventoryMenu)obj).getSlot(1).hasItem()) {
                ContainerInput obj3 = ContainerInput.PICKUP;
                return new AppleFarmerModule.Click(1, obj3);
            } else {
                int obj4 = stow_slotImpl(obj, stack);
                ContainerInput containerInput = ContainerInput.PICKUP;
                return new AppleFarmerModule.Click(obj4, containerInput);
            }
        } else if (flag2) {
            if (i >= 0) {
                ItemStack obj5 = ((InventoryMenu)obj).getSlot(i).getItem();
                if (stow_slotImpl(obj, obj5) != -999) {
                    ContainerInput obj6 = ContainerInput.QUICK_MOVE;
                    return new AppleFarmerModule.Click(i, obj6);
                }
            }

            return null;
        } else {
            ItemStack obj7 = ((InventoryMenu)obj).getSlot(0).getItem();
            Item item = Items.BONE_MEAL;
            if (obj7.is(item)) {
                int obj8 = stow_slotImpl(obj, obj7);
                AppleFarmerModule.Click click;
                if (obj8 == -999) {
                    click = AppleFarmerModule.Click.NO_ROOM;
                } else {
                    ContainerInput obj9 = ContainerInput.QUICK_MOVE;
                    click = new AppleFarmerModule.Click(0, obj9);
                }

                return click;
            } else {
                if (i >= 0) {
                    return AppleFarmerModule.Click.WAIT;
                }

                Item obj10 = Items.BONE;
                Item item2 = Items.BONE_BLOCK;

                for (Object obj11 : List.of(obj10, item2)) {
                    Item obj12 = (Item)obj11;

                    for (int i2 = 9; i2 < 45; i2++) {
                        if (((InventoryMenu)obj2).getSlot(i2).getItem().is(obj12)) {
                            ContainerInput obj13 = ContainerInput.PICKUP;
                            return new AppleFarmerModule.Click(i2, obj13);
                        }
                    }
                }

                return null;
            }
        }
    }

    public static int deposit_slotImpl(Object obj, Object obj2, Object obj3) {
        Object obj4 = loot_slotsImpl(obj, obj2, obj3);
        Predicate pred = resolvePredicate193((AbstractContainerMenu)obj);
        Stream stream = ((Stream)obj4).filter(pred);
        ToIntFunction toIntFunction = resolveToIntFunction18();
        return stream.mapToInt(toIntFunction).findFirst().orElse(-1);
    }

    public static int grid_bonesImpl(Object obj) {
        Object obj2 = obj;

        for (int i = 1; i < 5; i++) {
            if (evalCheck12(((InventoryMenu)obj2).getSlot(i).getItem())) {
                return i;
            }
        }

        return -1;
    }

    public static boolean has_roomImpl(Object obj, Object obj2, boolean flag) {
        Object obj3 = obj2;
        boolean flag2 = flag;
        Iterator it = ((AbstractContainerMenu)obj).slots.iterator();

        while (true) {
            if (!it.hasNext()) {
                return false;
            }

            Object obj4 = it.next();
            Slot slot = (Slot)obj4;
            boolean flag3 = slot.container instanceof Inventory;
            if (flag3 != flag2) {
                ItemStack obj5 = slot.getItem();
                if (obj5.isEmpty()) {
                    if (slot.mayPlace((ItemStack)obj3)) {
                        break;
                    }
                } else if (((ItemStack)obj3).isStackable() && ItemStack.isSameItemSameComponents((ItemStack)obj3, obj5)) {
                    int obj6 = obj5.getCount();
                    int i = slot.getMaxStackSize(obj5);
                    if (obj6 < i) {
                        break;
                    }
                }
            }
        }

        return true;
    }

    public static boolean invisibility_drinkImpl(Object obj) {
        Item obj2 = Items.POTION;
        if (!((ItemStack)obj).is(obj2)) {
            return false;
        }

        DataComponentType obj3 = DataComponents.POTION_CONTENTS;
        PotionContents potionContents = PotionContents.EMPTY;
        Object obj4 = ((ItemStack)obj).getOrDefault(obj3, potionContents);

        for (Object obj5 : ((PotionContents)obj4).getAllEffects()) {
            Holder obj6 = ((MobEffectInstance)obj5).getEffect();
            Holder holder = MobEffects.INVISIBILITY;
            boolean flag = obj6.equals(holder);
            if (flag) {
                return true;
            }
        }

        return false;
    }

    public static boolean junkImpl(Object obj, Object obj2, Object obj3) {
        boolean obj4 = ((Slot)obj).container instanceof Inventory;
        if (!obj4) {
            return false;
        }

        if (((Slot)obj).getContainerSlot() >= 36) {
            return false;
        }

        if (!((Slot)obj).hasItem()) {
            return false;
        }

        Integer obj5 = ((Slot)obj).getContainerSlot();
        if (((Set)obj2).contains(obj5)) {
            return false;
        }

        ItemStack obj6 = ((Slot)obj).getItem();
        return AppleFarmerModule.Discard.takesImpl(obj3, obj6);
    }

    public static int junk_choiceImpl(Object obj, Object obj2, float f) {
        Object obj3 = obj;
        Object obj4 = obj2;
        float f2 = f;
        int i = -1;
        double d = Double.NEGATIVE_INFINITY;
        int i2 = 0;

        while (true) {
            int obj5 = Array.getLength(obj3);
            if (i2 >= obj5) {
                return i;
            }

            if (!Double.isNaN(((double[])obj3)[i2])) {
                boolean obj6 = Float.isNaN(f2);
                double d2;
                if (obj6) {
                    d2 = 0.0;
                } else {
                    d2 = Math.abs(Mth.wrapDegrees(((float[])obj4)[i2] - f2)) / 180.0;
                }

                double obj7 = ((double[])obj3)[i2];
                double d3 = d2 * 2.0;
                double d4 = obj7 + d3;
                int i3 = d4 != d ? (!Double.isNaN(d4) && !Double.isNaN(d) ? Double.compare(d4, d) : -1) : 0;
                if (i3 > 0) {
                    d = d4;
                    i = i2;
                }
            }

            i2++;
        }

    }

    public static double junk_reachImpl(Object obj, Object obj2, Object obj3, float f, float f2, double d, Object obj4) {
        Object obj5 = junk_restImpl(obj3, f, f2, d, obj4);

        for (Object obj6 : (List)obj) {
            boolean obj7 = junk_returnsImpl((Vec3)obj6, obj5, 0.4);
            if (obj7) {
                return Double.longBitsToDouble(9221120237041090560L);
            }
        }

        return runStep198(obj2, obj5);
    }

    public static Object junk_restImpl(Object obj, float f, float f2, double d, Object obj2) {
        Object obj3 = obj2;
        double d2 = Math.cos(Math.toRadians(f2));
        double[] doubles = new double[3];
        double d3 = -Math.sin(Math.toRadians(f)) * d2 * 0.3;
        doubles[0] = d3;
        double d4 = -Math.sin(Math.toRadians(f2)) * 0.3 + 0.1 + d;
        doubles[1] = d4;
        double d5 = Math.cos(Math.toRadians(f)) * d2 * 0.3;
        doubles[2] = d5;
        double[] doubles2 = new double[3];
        double d6 = ((Vec3)obj).x;
        doubles2[0] = d6;
        double d7 = ((Vec3)obj).y;
        doubles2[1] = d7;
        double d8 = ((Vec3)obj).z;
        doubles2[2] = d8;

        for (int i = 0; i < 80; i++) {
            double obj4 = doubles[1] - 0.04;
            doubles[1] = obj4;
            boolean flag = false;
            double d9 = Math.abs(doubles[0]);
            double d10 = Math.abs(doubles[2]);
            int i2 = d9 != d10 ? (!Double.isNaN(d9) && !Double.isNaN(d10) ? Double.compare(d9, d10) : 1) : 0;
            int[] ints;
            if (i2 < 0) {
                ints = new int[]{1, 2, 0};
            } else {
                ints = new int[3];
                ints[0] = 1;
                ints[1] = 0;
                ints[2] = 2;
            }

            int obj5 = Array.getLength(ints);

            for (int i3 = 0; i3 < obj5; i3++) {
                int obj6 = ints[i3];
                double d11 = doubles[obj6];
                double d12 = junk_slideImpl(doubles2, obj6, d11, obj3);
                double d13 = doubles2[obj6] + d12;
                doubles2[obj6] = d13;
                double d14 = doubles[obj6];
                int i4 = d12 != d14 ? (!Double.isNaN(d12) && !Double.isNaN(d14) ? Double.compare(d12, d14) : -1) : 0;
                if (i4 != 0) {
                    boolean obj8;
                    label83: {
                        if (obj6 == 1) {
                            double obj7 = doubles[1];
                            int i5 = obj7 != 0.0 ? (!Double.isNaN(obj7) && !Double.isNaN(0.0) ? Double.compare(obj7, 0.0) : 1) : 0;
                            if (i5 < 0) {
                                obj8 = true;
                                break label83;
                            }
                        }

                        obj8 = false;
                    }

                    flag |= obj8;
                    doubles[obj6] = 0.0;
                }
            }

            double obj9;
            if (flag) {
                obj9 = 0.588;
            } else {
                obj9 = 0.98;
            }

            double obj10 = doubles[0] * obj9;
            doubles[0] = obj10;
            double d15 = doubles[1] * 0.98;
            doubles[1] = d15;
            double d16 = doubles[2] * obj9;
            doubles[2] = d16;
            if (flag) {
                double obj11 = doubles[0];
                double d17 = doubles[0];
                double d18 = obj11 * d17;
                double d19 = doubles[2];
                double d20 = doubles[2];
                double d21 = d19 * d20;
                double d22 = d18 + d21;
                int i6 = d22 != 1.0E-5 ? (!Double.isNaN(d22) && !Double.isNaN(1.0E-5) ? Double.compare(d22, 1.0E-5) : 1) : 0;
                if (i6 <= 0) {
                    break;
                }
            }
        }

        double obj12 = doubles2[0];
        double d23 = doubles2[1];
        double d24 = doubles2[2];
        return new Vec3(obj12, d23, d24);

    }

    public static boolean junk_returnsImpl(Object obj, Object obj2, double d) {
        double obj3 = 1.425 + d;
        double d2 = ((Vec3)obj2).x;
        double d3 = ((Vec3)obj).x;
        double d4 = Math.abs(d2 - d3);
        int i = d4 != obj3 ? (!Double.isNaN(d4) && !Double.isNaN(obj3) ? Double.compare(d4, obj3) : 1) : 0;
        if (i >= 0) {
            return false;
        }

        double obj4 = ((Vec3)obj2).z;
        double d5 = ((Vec3)obj).z;
        double d6 = Math.abs(obj4 - d5);
        int i2 = d6 != obj3 ? (!Double.isNaN(d6) && !Double.isNaN(obj3) ? Double.compare(d6, obj3) : 1) : 0;
        if (i2 >= 0) {
            return false;
        }

        double obj5 = ((Vec3)obj2).y + 0.25;
        double d7 = ((Vec3)obj).y - 0.5 - d;
        int i3 = obj5 != d7 ? (!Double.isNaN(obj5) && !Double.isNaN(d7) ? Double.compare(obj5, d7) : -1) : 0;
        if (i3 <= 0) {
            return false;
        }

        double obj6 = ((Vec3)obj2).y;
        double d8 = ((Vec3)obj).y + 1.8 + 0.5 + d;
        int i4 = obj6 != d8 ? (!Double.isNaN(obj6) && !Double.isNaN(d8) ? Double.compare(obj6, d8) : 1) : 0;
        return i4 < 0;
    }

    public static double junk_slideImpl(Object obj, int i, double d, Object obj2) {
        int obj3 = i;
        double d2 = d;
        Object obj4 = obj2;
        int i2 = d != 0.0 ? (!Double.isNaN(d) && !Double.isNaN(0.0) ? Double.compare(d, 0.0) : -1) : 0;
        if (i2 == 0) {
            return 0.0;
        }

        double obj5 = ((double[])obj)[0] - 0.125;
        double d3 = ((double[])obj)[1];
        double d4 = ((double[])obj)[2] - 0.125;
        double d5 = ((double[])obj)[0] + 0.125;
        double d6 = ((double[])obj)[1] + 0.25;
        double d7 = ((double[])obj)[2] + 0.125;
        AABB box = new AABB(obj5, d3, d4, d5, d6, d7);
        Object obj6 = resolveObject175(box, i, d);
        if (!((Predicate)obj2).test(obj6)) {
            return d;
        }

        double obj7 = 0.0;

        for (int i3 = 0; i3 < 10; i3++) {
            double obj8 = (obj7 + d2) / 2.0;
            Object obj9 = resolveObject175(box, obj3, obj8);
            if (((Predicate)obj4).test(obj9)) {
                d2 = obj8;
            } else {
                obj7 = obj8;
            }
        }

        return obj7;
    }

    public static boolean label_matchesImpl(Object obj, Object obj2) {
        String obj3 = ((String)obj2).strip();
        Locale locale = Locale.ROOT;
        String str = obj3.toLowerCase(locale);
        if (str.isEmpty()) {
            return false;
        }

        String obj4 = ((String)obj).strip();
        Locale locale2 = Locale.ROOT;
        return obj4.toLowerCase(locale2).equals(str);
    }

    public static double leaf_costImpl(Object obj, int i, Object obj2, double d) {
        double obj3 = ((BlockPos)obj).getY() - i;
        double d2 = Math.sqrt(new AABB((BlockPos)obj).distanceToSqr((Vec3)obj2));
        double d3 = d + 1.0;
        double d4 = d2 / d3;
        return obj3 + d4;
    }

    public static boolean logImpl(Object obj) {
        Item obj2 = ((ItemStack)obj).getItem();
        boolean flag = obj2 instanceof BlockItem;
        if (!flag) {
            return false;
        }

        BlockItem obj3 = (BlockItem)obj2;
        Object obj4 = state246;
        Block block = obj3.getBlock();
        return ((List)obj4).contains(block);
    }

    public static Object loot_slotsImpl(Object obj, Object obj2, Object obj3) {
        Stream obj4 = ((AbstractContainerMenu)obj).slots.stream();
        Predicate pred = resolvePredicate135((Set)obj2, (AppleFarmerModule.Discard)obj3);
        return obj4.filter(pred);
    }

    public static int meal_indexImpl(Object obj) {
        Object obj2 = obj;
        int i = -1;
        int i2 = -1;
        float f = 0.0F;
        int i3 = 0;

        while (true) {
            int obj3 = ((List)obj2).size();
            if (i3 >= obj3) {
                if (i < 0) {
                    i = i2;
                }

                return i;
            }

            Object obj4 = ((List)obj2).get(i3);
            ItemStack stack = (ItemStack)obj4;
            if (safe_foodImpl(stack)) {
                Item obj5 = Items.APPLE;
                if (stack.is(obj5)) {
                    if (i2 < 0) {
                        i2 = i3;
                    }
                } else {
                    label39: {
                        DataComponentType obj6 = DataComponents.FOOD;
                        Object obj7 = stack.get(obj6);
                        float f2 = ((FoodProperties)obj7).saturation();
                        if (i >= 0) {
                            int obj8 = f2 != f ? (!Float.isNaN(f2) && !Float.isNaN(f) ? Float.compare(f2, f) : -1) : 0;
                            if (obj8 <= 0) {
                                break label39;
                            }
                        }

                        i = i3;
                        f = f2;
                    }
                }
            }

            i3++;
        }
    }

    public static Object next_stepImpl(Object obj, Object obj2, Object obj3, Object obj4) {
        AppleFarmerModule.Errand obj5 = AppleFarmerModule.Errand.DEPOSIT;
        if (obj2 == obj5) {
            int obj6 = deposit_slotImpl(obj, obj3, obj4);
            if (obj6 >= 0) {
                return new AppleFarmerModule.Step(obj6, (String)null);
            }

            boolean obj7 = ((Stream)loot_slotsImpl(obj, obj3, obj4)).findAny().isPresent();
            String str;
            if (obj7) {
                str = "Сундук для лута заполнен";
            } else {
                str = null;
            }

            return new AppleFarmerModule.Step(-1, str);
        } else {
            List obj8 = ((AppleFarmerModule.Errand)obj2).entries81;
            int i = supplies_heldImpl(obj, obj8);
            int i2 = ((AppleFarmerModule.Errand)obj2).count599;
            int i3;
            if (i >= i2) {
                i3 = -1;
            } else {
                List obj9 = ((AppleFarmerModule.Errand)obj2).entries81;
                i3 = supply_slotImpl(obj, obj9);
            }

            if (i3 < 0) {
                String obj11;
                if (i == 0) {
                    String obj10 = ((AppleFarmerModule.Errand)obj2).label319;
                    obj11 = ("Закончились предметы у сундука " + obj10);
                } else {
                    obj11 = null;
                }

                return new AppleFarmerModule.Step(-1, obj11);
            } else {
                ItemStack obj12 = ((AbstractContainerMenu)obj).getSlot(i3).getItem();
                if (!has_roomImpl(obj, obj12, false)) {
                    String obj14;
                    if (i == 0) {
                        String obj13 = ((AppleFarmerModule.Errand)obj2).label319;
                        obj14 = ("В инвентаре нет места для предметов из сундука " + obj13);
                    } else {
                        obj14 = null;
                    }

                    return new AppleFarmerModule.Step(-1, obj14);
                } else {
                    return new AppleFarmerModule.Step(i3, (String)null);
                }
            }
        }
    }

    public static Object resolveObject264(Object obj) {
        Minecraft obj2 = Minecraft.getInstance();
        ClientLevel level2 = obj2.level;
        return obj == level2 && obj2.player != null ? resolveObject313(obj2.player) : null;
    }

    public static Object resolveObject313(Object obj) {
        ModuleRegistry obj2 = ModuleRegistry.INSTANCE;
        Class<AppleFarmerModule> clazz = AppleFarmerModule.class;
        AppleFarmerModule appleFarmerModule = (AppleFarmerModule)obj2.getByClass(clazz);
        if (appleFarmerModule != null && appleFarmerModule.isEnabled() && appleFarmerModule.state253 == obj) {
            return appleFarmerModule;
        }

        BackgroundClientManager obj3 = BackgroundClientManager.INSTANCE;
        Class<AppleFarmerModule> clazz2 = AppleFarmerModule.class;
        return (AppleFarmerModule)BackgroundClientManager.resolveObject570(obj3, obj, clazz2);
    }

    public static void onDisableImpl(Object instance) {
        AppleFarmerModule.ActionQueue.clearImpl(((AppleFarmerModule)instance).actionQueue1);
        execStep510(instance, true);
        RotationController.release(instance);
        ((AppleFarmerModule)instance).state250 = null;
        ((AppleFarmerModule)instance).state251 = null;
        ((AppleFarmerModule)instance).state252 = null;
        execStep637(instance);
        execStep71(instance);
        ((AppleFarmerModule)instance).state253 = null;
        ((AppleFarmerModule)instance).enabled209 = false;
        ((AppleFarmerModule)instance).state258 = null;
        execStep554(instance, 0);
        ((AppleFarmerModule)instance).count652 = 0;
        ((AppleFarmerModule)instance).tracked21.clear();
        ((AppleFarmerModule)instance).state255 = null;
        ((AppleFarmerModule)instance).enabled212 = false;
        ((AppleFarmerModule)instance).table73.clear();
        ((AppleFarmerModule)instance).tracked20.clear();
        ((AppleFarmerModule)instance).count643 = 0;
        ((AppleFarmerModule)instance).count642 = 0;
        ((AppleFarmerModule)instance).count641 = 0;
        ((AppleFarmerModule)instance).count640 = 0;
        ((AppleFarmerModule)instance).count646 = 0;
        ((AppleFarmerModule)instance).count645 = 0;
        ((AppleFarmerModule)instance).label323 = "";
    }

    public static Object ownerImpl(Object instance) {
        return ((AppleFarmerModule)instance).state253;
    }

    public static boolean reachableImpl(Object obj, Object obj2, double d) {
        double obj3 = Math.sqrt(new AABB((BlockPos)obj).deflate(0.01).distanceToSqr((Vec3)obj2));
        int i = obj3 != d ? (!Double.isNaN(obj3) && !Double.isNaN(d) ? Double.compare(obj3, d) : 1) : 0;
        return i < 0;
    }

    public static boolean safe_foodImpl(Object obj) {
        DataComponentType obj2 = DataComponents.FOOD;
        Object obj3 = ((ItemStack)obj).get(obj2);
        FoodProperties foodProperties = (FoodProperties)obj3;
        DataComponentType dataComponentType = DataComponents.CONSUMABLE;
        Object obj4 = ((ItemStack)obj).get(dataComponentType);
        Consumable consumable = (Consumable)obj4;
        if (foodProperties == null || consumable == null) {
            return false;
        }

        if (foodProperties.canAlwaysEat()) {
            return false;
        }

        if (!consumable.onConsumeEffects().isEmpty()) {
            return false;
        }

        DataComponentType obj5 = DataComponents.SUSPICIOUS_STEW_EFFECTS;
        return !((ItemStack)obj).has(obj5);
    }

    public static Object steer_keysImpl(double d, double d2, float f) {
        double obj = d * d;
        double d3 = d2 * d2;
        double d4 = obj + d3;
        int i = d4 != 0.04 ? (!Double.isNaN(d4) && !Double.isNaN(0.04) ? Double.compare(d4, 0.04) : 1) : 0;
        if (i < 0) {
            return null;
        }

        float obj2 = Mth.wrapDegrees((float)Math.toDegrees(Math.atan2(d2, d)) - 90.0F - f);
        float f2 = (float) (Math.PI / 180.0);
        float f3 = obj2 * f2;
        float f4 = Mth.cos(f3);
        float f5 = Mth.sin(f3);
        int i2 = f4 != 0.38F ? (!Float.isNaN(f4) && !Float.isNaN(0.38F) ? Float.compare(f4, 0.38F) : -1) : 0;
        byte b;
        if (i2 > 0) {
            b = 1;
        } else {
            float obj3 = -0.38F;
            int i3 = f4 != obj3 ? (!Float.isNaN(f4) && !Float.isNaN(obj3) ? Float.compare(f4, obj3) : 1) : 0;
            if (i3 < 0) {
                b = -1;
            } else {
                b = 0;
            }
        }

        int obj4 = f5 != 0.38F ? (!Float.isNaN(f5) && !Float.isNaN(0.38F) ? Float.compare(f5, 0.38F) : -1) : 0;
        byte b2;
        if (obj4 > 0) {
            b2 = -1;
        } else {
            float obj5 = -0.38F;
            int i4 = f5 != obj5 ? (!Float.isNaN(f5) && !Float.isNaN(obj5) ? Float.compare(f5, obj5) : 1) : 0;
            if (i4 < 0) {
                b2 = 1;
            } else {
                b2 = 0;
            }
        }

        if (b == 0 && b2 == 0) {
            b = 1;
        }

        return new int[]{b, b2};
    }

    public static int stow_slotImpl(Object obj, Object obj2) {
        Object obj3 = obj;
        Object obj4 = obj2;
        int i = -999;

        for (int i2 = 9; i2 < 45; i2++) {
            ItemStack obj5 = ((InventoryMenu)obj3).getSlot(i2).getItem();
            if (obj5.isEmpty()) {
                if (i == -999) {
                    i = i2;
                }
            } else if (ItemStack.isSameItemSameComponents(obj5, (ItemStack)obj4)) {
                int obj6 = obj5.getCount();
                int i3 = obj5.getMaxStackSize();
                if (obj6 < i3) {
                    return i2;
                }
            }
        }

        return i;
    }

    public static int supplies_heldImpl(Object obj, Object obj2) {
        Stream obj3 = ((AbstractContainerMenu)obj).slots.stream();
        Predicate pred = resolvePredicate13((List)obj2);
        return (int)obj3.filter(pred).count();
    }

    public static int supply_slotImpl(Object obj, Object obj2) {
        Object obj3 = obj;

        for (Object obj4 : (List)obj2) {
            Item obj5 = (Item)obj4;
            Slot slot = null;

            for (Object obj6 : ((AbstractContainerMenu)obj3).slots) {
                Slot obj7 = (Slot)obj6;
                boolean flag = obj7.container instanceof Inventory;
                if (!flag && obj7.getItem().is(obj5)) {
                    if (slot != null) {
                        int obj8 = obj7.getItem().getCount();
                        int i = slot.getItem().getCount();
                        if (obj8 <= i) {
                            continue;
                        }
                    }

                    slot = obj7;
                }
            }

            if (slot != null) {
                return slot.index;
            }
        }

        return -1;
    }

    public static void tickImpl(Object instance, Object obj) {
        LocalPlayer obj2 = ((Minecraft)obj).player;
        ClientLevel level2 = ((Minecraft)obj).level;
        if (((AppleFarmerModule)instance).isEnabled() && obj2 != null && level2 != null && ((Minecraft)obj).gameMode != null) {
            int obj3 = ((AppleFarmerModule)instance).count644 + 1;
            ((AppleFarmerModule)instance).count644 = obj3;
            if (((AppleFarmerModule)instance).state253 != obj2) {
                ((AppleFarmerModule)instance).state253 = obj2;
                ((AppleFarmerModule)instance).enabled208 = true;
                AppleFarmerModule.ActionQueue.clearImpl(((AppleFarmerModule)instance).actionQueue1);
                ((AppleFarmerModule)instance).entries82.clear();
                ((AppleFarmerModule)instance).entries83.clear();
                ((AppleFarmerModule)instance).entries84.clear();
                ((AppleFarmerModule)instance).entries85.clear();
                ((AppleFarmerModule)instance).table73.clear();
                execStep637(instance);
                execStep71(instance);
                execStep510(instance, false);
                ((AppleFarmerModule)instance).enabled209 = false;
            }

            if (((AppleFarmerModule)instance).enabled208) {
                Predicate obj4 = resolvePredicate166();
                if (resolveObject643(obj2, obj4) != null) {
                    Predicate obj5 = resolvePredicate118();
                    if (resolveObject643(obj2, obj5) != null) {
                        BlockPos obj6 = obj2.blockPosition();
                        BlockPos pos = obj6.offset(-10, 0, -10);
                        BlockPos pos2 = obj6.offset(10, 0, 10);
                        if (level2.hasChunksAt(pos, pos2)) {
                            ((AppleFarmerModule)instance).enabled208 = false;
                            execStep42(instance, obj2, level2);
                        }
                    }
                }
            }

            execStep211(instance, level2);
            execStep816(instance, obj, obj2, level2);
            execStep493(instance, obj, obj2);
        }
    }

    public static boolean wanted_dropImpl(Object obj, boolean flag, Object obj2) {
        boolean obj3 = flag;
        Item item = Items.APPLE;
        if (!((ItemStack)obj).is(item)) {
            Item obj4 = Items.STICK;
            if (((ItemStack)obj).is(obj4) && !AppleFarmerModule.Discard.sticksImpl(obj2)) {
                return true;
            } else if (logImpl(obj) && !AppleFarmerModule.Discard.logsImpl(obj2)) {
                return true;
            } else if (!runStep175(obj)) {
                return false;
            } else {
                return obj3 ? true : !AppleFarmerModule.Discard.saplingsImpl(obj2);
            }
        } else {
            return true;
        }
    }

    public static boolean runStep118(Object obj, Object obj2, Object obj3) {
        boolean obj4 = obj3 instanceof ClientboundContainerSetContentPacket;
        if (obj4) {
            ClientboundContainerSetContentPacket obj5 = (ClientboundContainerSetContentPacket)obj3;
            if (obj5.containerId() != 0) {
                int obj6 = obj5.containerId();
                ((AppleFarmerModule)obj).count639 = obj6;
            }
        }

        return false;
    }

    public static Object resolveObject187() {
        StringBuilder obj = new StringBuilder(4);

        for (int i = 0; i < 4; i++) {
            int obj2 = ThreadLocalRandom.current().nextInt(26);
            char ch = (char)(97 + obj2);
            obj.append(ch);
        }

        return obj.toString();
    }

    public static boolean runStep175(Object obj) {
        Item obj2 = ((ItemStack)obj).getItem();
        boolean flag = obj2 instanceof BlockItem;
        return !flag ? false : ((BlockItem)obj2).getBlock() instanceof SaplingBlock;
    }

    public static boolean readValue1074(ItemStack stack) {
        return check121(stack);
    }

    public static boolean readValue1078(ItemStack stack) {
        return log(stack);
    }

    public static void execStep42(Object obj, Object obj2, Object obj3) {
        Object obj4 = obj;
        Object obj5 = obj3;
        ((AppleFarmerModule)obj).entries82.clear();
        ((AppleFarmerModule)obj).entries83.clear();
        ((AppleFarmerModule)obj).entries84.clear();
        ((AppleFarmerModule)obj).entries85.clear();
        ((AppleFarmerModule)obj).table73.clear();
        BlockPos pos = ((LocalPlayer)obj2).blockPosition();

        for (int i = -10; i <= 10; i++) {
            for (int i2 = -10; i2 <= 10; i2++) {
                for (int i3 = -10; i3 <= 10; i3++) {
                    BlockPos obj6 = pos.offset(i, i2, i3);
                    Block block = ((ClientLevel)obj5).getBlockState(obj6).getBlock();
                    execStep356(obj4, block, obj6);
                }
            }
        }
    }

    public static boolean evalCheck12(Object obj) {
        Item obj2 = Items.BONE;
        if (((ItemStack)obj).is(obj2)) {
            return true;
        }

        Item obj3 = Items.BONE_BLOCK;
        return ((ItemStack)obj).is(obj3);
    }

    public static void execStep71(Object obj) {
        if (((AppleFarmerModule)obj).enabled210) {
            Minecraft obj2 = Minecraft.getInstance();
            ((AppleFarmerModule)obj).enabled210 = false;
            if (((AppleFarmerModule)obj).enabled211) {
                ((AppleFarmerModule)obj).enabled211 = false;
                obj2.options.keyUse.setDown(false);
            }

            if (obj2.player != null) {
                LocalPlayer obj3 = obj2.player;
                Object obj4 = ((AppleFarmerModule)obj).state253;
                if (obj3 == obj4 && obj2.gameMode != null && obj2.player.isUsingItem()) {
                    MultiPlayerGameMode obj5 = obj2.gameMode;
                    LocalPlayer player2 = obj2.player;
                    obj5.releaseUsingItem(player2);
                }
            }
        }
    }

    public static Object resolveObject175(Object obj, int i, double d) {
        double obj2 = d;
        double d2;
        if (i == 0) {
            d2 = d;
        } else {
            d2 = 0.0;
        }

        double obj3;
        if (i == 1) {
            obj3 = d;
        } else {
            obj3 = 0.0;
        }

        if (i != 2) {
            obj2 = 0.0;
        }

        return ((AABB)obj).expandTowards(d2, obj3, obj2);
    }

    public static void execStep211(Object obj, Object obj2) {
        Object obj3 = obj;
        Object obj4 = obj2;
        if (!((AppleFarmerModule)obj).table73.isEmpty()) {
            for (Object obj5 : List.copyOf(((AppleFarmerModule)obj).table73.entrySet())) {
                java.util.Map.Entry obj6 = (java.util.Map.Entry)obj5;
                Object obj7 = obj6.getValue();
                int i = AppleFarmerModule.Pending.dueImpl((AppleFarmerModule.Pending)obj7);
                int i2 = ((AppleFarmerModule)obj3).count644;
                if (i <= i2) {
                    Map obj8 = ((AppleFarmerModule)obj3).table73;
                    Object obj9 = obj6.getKey();
                    obj8.remove(obj9);
                    Object obj10 = obj6.getKey();
                    BlockPos pos = (BlockPos)obj10;
                    Block block = ((ClientLevel)obj4).getBlockState(pos).getBlock();
                    Object obj11 = obj6.getKey();
                    BlockPos pos2 = (BlockPos)obj11;
                    execStep356(obj3, block, pos2);
                }
            }
        }
    }

    public static void execStep266(Object obj, Object obj2, Object obj3, Object obj4) {
        AppleFarmerModule.Visit obj5 = ((AppleFarmerModule)obj).visit1;
        AppleFarmerModule.Visit visit = AppleFarmerModule.Visit.OPENING;
        Object obj7;
        if (obj5 == visit) {
            Object obj6 = ((AppleFarmerModule)obj).state249;
            obj7 = resolveObject223(obj, obj6);
        } else {
            obj7 = null;
        }

        if (obj7 != null && ((Minecraft)obj2).gameMode != null) {
            Vec3 obj8 = ((LocalPlayer)obj3).getEyePosition();
            BlockPos pos = ContainerSignScanner.nearestContainerHalf((Level)obj4, (RandomizableContainerBlockEntity)obj7, obj8);
            VoxelShape voxelShape = ((ClientLevel)obj4).getBlockState(pos).getShape((BlockGetter)obj4, pos);
            boolean flag = voxelShape.isEmpty();
            BlockHitResult blockHitResult;
            if (flag) {
                blockHitResult = null;
            } else {
                Object obj9 = LookRotation.directionImpl(RotationController.resolveObject413(obj, obj3), 0.0);
                double d = ((LocalPlayer)obj3).blockInteractionRange();
                Vec3 vec = ((Vec3)obj9).scale(d);
                Vec3 vec2 = obj8.add(vec);
                blockHitResult = voxelShape.clip(obj8, vec2, pos);
            }

            if (blockHitResult == null) {
                ((AppleFarmerModule)obj).enabled207 = true;
            } else {
                ((AppleFarmerModule)obj).count639 = 0;
                MultiPlayerGameMode multiPlayerGameMode = ((Minecraft)obj2).gameMode;
                InteractionHand interactionHand = InteractionHand.MAIN_HAND;
                InteractionResult interactionResult = multiPlayerGameMode.useItemOn((LocalPlayer)obj3, interactionHand, blockHitResult);
                boolean flag2 = interactionResult instanceof Success;
                if (flag2) {
                    SwingSource obj10 = ((Success)interactionResult).swingSource();
                    SwingSource swingSource2 = SwingSource.PREDICTED;
                    if (obj10 == swingSource2) {
                        InteractionHand obj11 = InteractionHand.MAIN_HAND;
                        SwingAnimation swingAnimation = ((LocalPlayer)obj3).getMainHandItem().getInteractAnimation();
                        ((LocalPlayer)obj3).swing(obj11, swingAnimation, false);
                    }
                }
            }
        }
    }

    public static Object resolveObject280(Object obj, Object obj2) {
        boolean obj3 = obj2 instanceof LeavesBlock;
        if (obj3) {
            return ((AppleFarmerModule)obj).entries82;
        }

        if (((List)state246).contains(obj2)) {
            return ((AppleFarmerModule)obj).entries83;
        }

        boolean obj4 = obj2 instanceof SaplingBlock;
        if (obj4) {
            return ((AppleFarmerModule)obj).entries84;
        }

        Block obj5 = Blocks.DIRT;
        List list;
        if (obj2 == obj5) {
            list = ((AppleFarmerModule)obj).entries85;
        } else {
            list = null;
        }

        return list;
    }

    public static void execStep356(Object obj, Object obj2, Object obj3) {
        execStep69(obj, obj3);
        Object obj4 = resolveObject280(obj, obj2);
        if (obj4 != null) {
            ((List)obj4).add(obj3);
        }
    }

    public static boolean evalCheck182(Object obj, Object obj2, Object obj3, Object obj4) {
        Object obj5 = resolveObject673(obj, obj3, obj4);
        if (obj5 == null) {
            return false;
        }

        InteractionHand obj6 = InteractionHand.MAIN_HAND;
        BlockInteractionPackets.place((Minecraft)obj2, obj6, (BlockHitResult)obj5);
        return true;
    }

    public static void execStep397(Object obj) {
        ClientPacketListener obj2 = ((LocalPlayer)obj).connection;
        int i = ((LocalPlayer)obj).containerMenu.containerId;
        ServerboundContainerClosePacket serverboundContainerClosePacket = new ServerboundContainerClosePacket(i);
        obj2.send(serverboundContainerClosePacket);
    }

    public static int runStep164(Object obj, Object obj2) {
        Object obj3 = obj2;

        for (Object obj4 : ((ItemStack)obj).getEnchantments().entrySet()) {
            it.unimi.dsi.fastutil.objects.Object2IntMap.Entry obj5 = (it.unimi.dsi.fastutil.objects.Object2IntMap.Entry)obj4;
            Object obj6 = obj5.getKey();
            boolean flag = ((Holder)obj6).is((ResourceKey)obj3);
            if (flag) {
                return obj5.getIntValue();
            }
        }

        return 0;
    }

    public static void execStep473(Object obj, Object obj2, Object obj3, Object obj4) {
        Object obj5 = obj;
        Object obj6 = obj2;
        ArrayList list = new ArrayList((Collection)obj3);
        if (obj4 != null && list.remove(obj4)) {
            list.add(0, obj4);
        }

        for (Object obj7 : list) {
            BlockPos obj8 = (BlockPos)obj7;
            Object obj9 = resolveObject673(obj5, obj6, obj8);
            if (obj9 != null) {
                obj7 = ((BlockHitResult)obj9).getBlockPos();
                ClientPacketListener clientPacketListener = ((LocalPlayer)obj6).connection;
                Action action = Action.START_DESTROY_BLOCK;
                Direction direction = ((BlockHitResult)obj9).getDirection();
                ServerboundPlayerActionPacket serverboundPlayerActionPacket = new ServerboundPlayerActionPacket(action, (BlockPos)obj7, direction);
                clientPacketListener.send(serverboundPlayerActionPacket);
                InteractionHand interactionHand = InteractionHand.MAIN_HAND;
                SwingAnimation swingAnimation = ((LocalPlayer)obj6).getMainHandItem().getAttackAnimation();
                ((LocalPlayer)obj6).swing(interactionHand, swingAnimation, false);
                ClientPacketListener clientPacketListener2 = ((LocalPlayer)obj6).connection;
                ServerboundPunchPacket serverboundPunchPacket = ServerboundPunchPacket.INSTANCE;
                clientPacketListener2.send(serverboundPunchPacket);
                Map map = ((AppleFarmerModule)obj5).table72;
                Map map2 = ((AppleFarmerModule)obj5).table72;
                Double d = 99.0;
                Object obj10 = map2.getOrDefault(obj7, d);
                Double d2 = (Double)obj10 + 1.0;
                map.put(obj7, d2);
                Map map3 = ((AppleFarmerModule)obj5).table73;
                Object obj11 = resolveObject382(obj5, obj7);
                int i = ((AppleFarmerModule)obj5).count644 + 20;
                AppleFarmerModule.Pending pending = new AppleFarmerModule.Pending((List<BlockPos>)obj11, i);
                map3.put(obj7, pending);
                execStep69(obj5, obj7);
                return;
            }
        }
    }

    public static Object resolveObject382(Object obj, Object obj2) {
        Object obj3 = obj2;
        List list = ((AppleFarmerModule)obj).entries82;
        List list2 = ((AppleFarmerModule)obj).entries83;
        List list3 = ((AppleFarmerModule)obj).entries84;
        List list4 = ((AppleFarmerModule)obj).entries85;

        for (Object obj4 : List.of(list, list2, list3, list4)) {
            List obj5 = (List)obj4;
            boolean flag = obj5.contains(obj3);
            if (flag) {
                return obj5;
            }
        }

        return null;
    }

    public static void execStep493(Object obj, Object obj2, Object obj3) {
        if (!((AppleFarmerModule)obj).enabled213 && !((AppleFarmerModule)obj).enabled210) {
            int obj4 = ((AppleFarmerModule)obj).count645 + 1;
            ((AppleFarmerModule)obj).count645 = obj4;
            if (obj4 % 200 == 0) {
                ((AppleFarmerModule)obj).enabled208 = true;
                ((AppleFarmerModule)obj).table72.clear();
            }

            if (((AppleFarmerModule)obj).count645 >= 400) {
                String obj5 = ((AppleFarmerModule)obj).label323;
                String str = ((LocalPlayer)obj3).getGameProfile().name();
                String str2 = ("§eФерма не меняется 20 с, шаг: " + obj5 + ", аккаунт - " + str);
                execStep112(obj, obj2, "quiet", str2);
            }
        } else {
            execStep556(obj);
        }
    }

    public static double runStep198(Object obj, Object obj2) {
        double obj3 = ((Vec3)obj).x;
        double d = ((Vec3)obj2).x;
        double d2 = obj3 - d;
        double d3 = ((Vec3)obj).z;
        double d4 = ((Vec3)obj2).z;
        double d5 = d3 - d4;
        double d6 = d2 * d2;
        double d7 = d5 * d5;
        return Math.sqrt(d6 + d7);
    }

    public static void execStep510(Object obj, boolean flag) {
        boolean obj2 = flag;
        LocalPlayer player2 = Minecraft.getInstance().player;
        if (obj2 && player2 != null) {
            Object obj3 = ((AppleFarmerModule)obj).state253;
            label18:
            if (player2 == obj3) {
                AppleFarmerModule.Visit obj4 = ((AppleFarmerModule)obj).visit1;
                AppleFarmerModule.Visit visit = AppleFarmerModule.Visit.INSIDE;
                if (obj4 != visit) {
                    AppleFarmerModule.Visit obj5 = ((AppleFarmerModule)obj).visit1;
                    AppleFarmerModule.Visit visit2 = AppleFarmerModule.Visit.CLOSING;
                    if (obj5 != visit2) {
                        break label18;
                    }
                }

                AbstractContainerMenu obj6 = player2.containerMenu;
                InventoryMenu inventoryMenu2 = player2.inventoryMenu;
                if (obj6 != inventoryMenu2) {
                    player2.closeContainer();
                }
            }
        }

        AppleFarmerModule.Visit obj7 = AppleFarmerModule.Visit.NONE;
        ((AppleFarmerModule)obj).visit1 = obj7;
        ((AppleFarmerModule)obj).state249 = null;
        Set set = Set.of();
        ((AppleFarmerModule)obj).tracked19 = set;
        ItemStack stack = ItemStack.EMPTY;
        ((AppleFarmerModule)obj).itemStack3 = stack;
    }

    public static void execStep537(Object obj, int i, int i2, Object obj2) {
        Minecraft obj3 = Minecraft.getInstance();
        if (obj3.gameMode != null) {
            MultiPlayerGameMode obj4 = obj3.gameMode;
            int i3 = ((LocalPlayer)obj).containerMenu.containerId;
            obj4.handleContainerInput(i3, i, i2, (ContainerInput)obj2, (Player)obj);
        }
    }

    public static void execStep553(Object obj, Object obj2, Object obj3) {
        AbstractContainerMenu obj4 = ((LocalPlayer)obj).containerMenu;
        int i = ((LocalPlayer)obj).getInventory().getSelectedSlot();
        InteractionHand interactionHand = InteractionHand.MAIN_HAND;
        Slot slot;
        if (obj2 == interactionHand) {
            NonNullList obj5 = obj4.slots;
            int i2 = obj4.slots.size();
            InventoryMenu inventoryMenu2 = ((LocalPlayer)obj).inventoryMenu;
            byte b;
            if (obj4 == inventoryMenu2) {
                b = 10;
            } else {
                b = 9;
            }

            int obj6 = i2 - b + i;
            Object obj7 = obj5.get(obj6);
            slot = (Slot)obj7;
        } else {
            Object obj8 = ((LocalPlayer)obj).inventoryMenu.slots.getLast();
            slot = (Slot)obj8;
        }

        if (obj3 != null) {
            Item obj9 = slot.getItem().getItem();
            Item item = ((Slot)obj3).getItem().getItem();
            if (obj9 != item && ((Slot)obj3).index != -1) {
                InteractionHand obj10 = InteractionHand.OFF_HAND;
                if (obj2 == obj10) {
                    boolean obj11 = obj4 instanceof InventoryMenu;
                    if (!obj11) {
                        return;
                    }
                }

                InteractionHand obj12 = InteractionHand.MAIN_HAND;
                if (obj2 == obj12 && evalCheck161(obj, obj3)) {
                    return;
                }

                int obj13 = ((Slot)obj3).index;
                InteractionHand interactionHand2 = InteractionHand.MAIN_HAND;
                if (obj2 != interactionHand2) {
                    i = 40;
                }

                ContainerInput obj14 = ContainerInput.SWAP;
                execStep537(obj, obj13, i, obj14);
                return;
            }
        }
    }

    public static void execStep554(Object obj, int i) {
        if (((AppleFarmerModule)obj).state254 != null) {
            RotationController.release(obj);
        }

        ((AppleFarmerModule)obj).state254 = null;
        ((AppleFarmerModule)obj).count649 = i;
        ((AppleFarmerModule)obj).count656 = 0;
        ((AppleFarmerModule)obj).count650 = 0;
        ((AppleFarmerModule)obj).count648 = 0;
        ((AppleFarmerModule)obj).table74.clear();
    }

    public static void execStep556(Object obj) {
        ((AppleFarmerModule)obj).count645 = 0;
        ((AppleFarmerModule)obj).tracked20.remove("quiet");
    }

    public static void execStep568(Object obj, Object obj2) {
        LocalPlayer obj3 = ((Minecraft)obj2).player;
        ClientLevel level2 = ((Minecraft)obj2).level;
        ((AppleFarmerModule)obj).state253 = obj3;
        ((AppleFarmerModule)obj).enabled208 = false;
        if (obj3 != null && level2 != null) {
            Predicate obj4 = resolvePredicate58();
            if (resolveObject643(obj3, obj4) == null) {
                execStep23(obj2, "§cНУЖЕН ТОПОР НА ЭФФЕКТИВНОСТЬ 8+");
            } else {
                Predicate obj5 = resolvePredicate70();
                if (resolveObject643(obj3, obj5) == null) {
                    execStep23(obj2, "§cНУЖНА МОТЫГА НА ЭФФЕКТИВНОСТЬ 3+");
                    ((AppleFarmerModule)obj).setEnabled(false);
                } else {
                    execStep42(obj, obj3, level2);
                }
            }
        }
    }

    public static void execStep637(Object obj) {
        ((AppleFarmerModule)obj).enabled213 = false;
        ((AppleFarmerModule)obj).state257 = null;
        ((AppleFarmerModule)obj).state256 = null;
        ((AppleFarmerModule)obj).count647 = 0;
    }

    public static void execStep653(Object obj, Object obj2) {
        AbstractContainerMenu obj3 = ((LocalPlayer)obj).containerMenu;
        int i = ((LocalPlayer)obj).getInventory().getSelectedSlot();
        NonNullList nonNullList = obj3.slots;
        int i2 = obj3.slots.size();
        InventoryMenu inventoryMenu2 = ((LocalPlayer)obj).inventoryMenu;
        byte b;
        if (obj3 == inventoryMenu2) {
            b = 10;
        } else {
            b = 9;
        }

        int obj4 = i2 - b + i;
        Object obj5 = nonNullList.get(obj4);
        Slot slot = (Slot)obj5;
        if (obj2 != slot && ((Slot)obj2).index != -1 && !evalCheck161(obj, obj2)) {
            int obj6 = ((Slot)obj2).index;
            ContainerInput containerInput = ContainerInput.SWAP;
            execStep537(obj, obj6, i, containerInput);
        }
    }

    public static boolean evalCheck331(Object obj) {
        Item obj2 = Items.PLAYER_HEAD;
        if (((ItemStack)obj).is(obj2)) {
            return true;
        }

        Item obj3 = Items.EXPERIENCE_BOTTLE;
        if (((ItemStack)obj).is(obj3)) {
            return true;
        }

        Item obj4 = Items.BONE_MEAL;
        if (((ItemStack)obj).is(obj4)) {
            return true;
        }

        Item obj5 = Items.BONE;
        if (((ItemStack)obj).is(obj5)) {
            return true;
        }

        Item obj6 = Items.BONE_BLOCK;
        return ((ItemStack)obj).is(obj6) ? true : invisibility_drinkImpl(obj);
    }

    public static void execStep792(Object obj, Object obj2) {
        int obj3 = ((LevelChunk)obj2).getPos().x();
        int i = ((LevelChunk)obj2).getPos().z();
        Predicate pred = resolvePredicate20(obj3, i);
        ((AppleFarmerModule)obj).entries82.removeIf(pred);
        ((AppleFarmerModule)obj).entries83.removeIf(pred);
        ((AppleFarmerModule)obj).entries84.removeIf(pred);
        ((AppleFarmerModule)obj).entries85.removeIf(pred);
    }

    public static void execStep816(Object obj, Object obj2, Object obj3, Object obj4) {
        Predicate obj5 = resolvePredicate52();
        Object obj6 = resolveObject643(obj3, obj5);
        Predicate pred = resolvePredicate227();
        Object obj7 = resolveObject643(obj3, pred);
        Object obj8 = resolveObject137(obj3);
        Predicate pred2 = resolvePredicate46();
        Object obj9 = resolveObject643(obj3, pred2);
        String str = ((LocalPlayer)obj3).getGameProfile().name();
        String str2 = (", аккаунт - " + str);
        execStep411(obj, obj3, obj4);
        if (((AppleFarmerModule)obj).count646 > 0) {
            int obj10 = ((AppleFarmerModule)obj).count646 - 1;
            ((AppleFarmerModule)obj).count646 = obj10;
        }

        if (AppleFarmerModule.ActionQueue.emptyImpl(((AppleFarmerModule)obj).actionQueue1)) {
            Object obj11 = BackgroundClientManager.resolveObject95(BackgroundClientManager.INSTANCE, obj3);
            if (obj11 == null) {
                obj11 = ((Minecraft)obj2).gui.hud.getBossOverlay();
            }

            Iterator obj12 = ((BossHealthOverlayAccessor)obj11).veylance$events().values().iterator();

            boolean flag;
            do {
                if (!obj12.hasNext()) {
                    AppleFarmerModule.Visit obj14 = ((AppleFarmerModule)obj).visit1;
                    AppleFarmerModule.Visit visit = AppleFarmerModule.Visit.NONE;
                    if (obj14 != visit) {
                        String obj15 = ((AppleFarmerModule.Errand)((AppleFarmerModule)obj).state249).label319;
                        String str5 = ("поход к сундуку " + obj15);
                        ((AppleFarmerModule)obj).label323 = str5;
                        execStep312(obj, obj2, obj3, obj4);
                        return;
                    }

                    if (((AppleFarmerModule)obj).enabled213 && evalCheck173(obj, obj3, obj4)) {
                        ((AppleFarmerModule)obj).label323 = "подбор дропа";
                        return;
                    }

                    if (evalCheck70(obj, obj2, obj3)) {
                        ((AppleFarmerModule)obj).label323 = "еда или зелье";
                        return;
                    }

                    boolean obj16 = obj9 != null;
                    if (evalCheck152(obj, obj2, obj3, obj16)) {
                        return;
                    }

                    Stream obj17 = ((LocalPlayer)obj3).getInventory().getNonEquipmentItems().stream();
                    Predicate pred3 = resolvePredicate55();
                    long l = obj17.filter(pred3).count();
                    Slot[] slotArr = new Slot[7];
                    Item item = Items.DIRT;
                    Object obj18 = resolveObject646(obj3, item);
                    slotArr[0] = (Slot)(obj18);
                    Object obj19 = resolveObject637(obj3);
                    slotArr[1] = (Slot)(obj19);
                    Object obj20 = resolveObject405(obj3);
                    slotArr[2] = (Slot)(obj20);
                    Holder holder = MobEffects.INVISIBILITY;
                    Object obj21 = resolveObject494(obj3, holder);
                    slotArr[3] = (Slot)(obj21);
                    slotArr[4] = (Slot)(obj7);
                    slotArr[5] = (Slot)(obj6);
                    slotArr[6] = (Slot)(obj8);
                    Stream stream2 = Stream.of(slotArr);
                    Predicate pred4 = resolvePredicate215();
                    Stream stream3 = stream2.filter(pred4);
                    Function func = resolveFunction38();
                    Stream stream4 = stream3.map(func);
                    Collector collector = Collectors.toSet();
                    Object obj22 = stream4.collect(collector);
                    Set set = (Set)obj22;
                    Object obj23 = resolveObject429(obj);
                    if (evalCheck383(obj, obj2, obj3, obj4, set, obj23)) {
                        ((AppleFarmerModule)obj).label323 = "выброс мусора";
                        return;
                    }

                    Object obj24 = resolveObject163(obj);
                    Object obj25 = loot_slotsImpl(((LocalPlayer)obj3).containerMenu, set, obj24);
                    Function func2 = resolveFunction73();
                    Stream stream5 = ((Stream)obj25).map(func2);
                    Predicate pred5 = resolvePredicate164();
                    Stream stream6 = stream5.filter(pred5);
                    ToIntFunction toIntFunction = resolveToIntFunction2();
                    int i = stream6.mapToInt(toIntFunction).sum();
                    if (i < 64
                        && (Long.compare(l, 5L) >= 0 || !((Stream)loot_slotsImpl(((LocalPlayer)obj3).containerMenu, set, obj24)).findAny().isPresent())) {
                        if (obj9 == null) {
                            ((AppleFarmerModule)obj).label323 = "костная мука кончилась";
                            AppleFarmerModule.Errand errand2 = AppleFarmerModule.Errand.BONES;
                            Set set2 = Set.of();
                            execStep789(obj, obj2, obj3, errand2, set2);
                            return;
                        }

                        if (obj6 != null && obj7 != null) {
                            if (evalCheck8(obj, obj2, obj3, obj6) && evalCheck8(obj, obj2, obj3, obj7)) {
                                Vec3 obj28 = ((LocalPlayer)obj3).getEyePosition();
                                int i2 = ((LocalPlayer)obj3).blockPosition().getY();
                                double d = ((LocalPlayer)obj3).blockInteractionRange();
                                List list = ((AppleFarmerModule)obj).entries82;
                                ToDoubleFunction toDoubleFunction = resolveToDoubleFunction2(i2, obj28, d);
                                Object obj29 = resolveObject434(obj, obj3, list, toDoubleFunction, true);
                                if (obj29 != null) {
                                    ((AppleFarmerModule)obj).label323 = "ломаю листву";
                                    AABB box = new AABB((BlockPos)obj29);
                                    Runnable task = resolveRunnable167((AppleFarmerModule)obj, (LocalPlayer)obj3, (BlockPos)obj29);
                                    execStep304(obj, obj3, obj29, box, obj6, task);
                                    return;
                                }

                                ToDoubleFunction obj30 = resolveToDoubleFunction19(obj28);
                                List list2 = ((AppleFarmerModule)obj).entries83;
                                Object obj31 = resolveObject434(obj, obj3, list2, obj30, true);
                                if (obj31 != null) {
                                    ((AppleFarmerModule)obj).label323 = "рублю брёвна";
                                    AABB box2 = new AABB((BlockPos)obj31);
                                    Runnable task2 = resolveRunnable70((AppleFarmerModule)obj, (LocalPlayer)obj3);
                                    execStep304(obj, obj3, obj31, box2, obj7, task2);
                                    return;
                                }

                                if (((AppleFarmerModule)obj).enabled209) {
                                    ((AppleFarmerModule)obj).enabled209 = false;
                                    int i3 = ((AppleFarmerModule)obj).count647 + 1;
                                    ((AppleFarmerModule)obj).count647 = i3;
                                    Object obj32 = ((AppleFarmerModule)obj).collect_everySetting.getValue();
                                    int i4 = (Integer)obj32;
                                    if (i3 >= i4) {
                                        ((AppleFarmerModule)obj).label323 = "подбор дропа";
                                        execStep761(obj, obj3);
                                        return;
                                    }
                                }

                                List obj33 = ((AppleFarmerModule)obj).entries84;
                                Object obj34 = resolveObject465(obj, obj3, obj33, obj30);
                                if (obj34 != null) {
                                    ((AppleFarmerModule)obj).label323 = "удобряю саженец";
                                    AABB box3 = new AABB((BlockPos)obj34);
                                    Runnable task3 = resolveRunnable45((AppleFarmerModule)obj, (Minecraft)obj2, (LocalPlayer)obj3, (BlockPos)obj34);
                                    execStep304(obj, obj3, obj34, box3, obj9, task3);
                                    return;
                                }

                                List obj35 = ((AppleFarmerModule)obj).entries85;
                                Predicate pred6 = resolvePredicate129((ClientLevel)obj4);
                                Object obj36 = resolveObject53(obj, obj3, obj35, obj30, pred6);
                                if (obj36 != null) {
                                    if (obj8 == null) {
                                        ((AppleFarmerModule)obj).label323 = "нет саженцев";
                                        String str6 = ("§eСаженцы закончились: модуль ищет их на земле рядом" + str2);
                                        execStep112(obj, obj2, "saplings", str6);
                                        if (((AppleFarmerModule)obj).count646 == 0) {
                                            ((AppleFarmerModule)obj).count646 = 600;
                                            execStep761(obj, obj3);
                                        }

                                        return;
                                    }

                                    ((AppleFarmerModule)obj).tracked20.remove("saplings");
                                    ((AppleFarmerModule)obj).label323 = "сажаю саженец";
                                    Object obj37 = resolveObject146(obj36);
                                    Runnable task4 = resolveRunnable59((AppleFarmerModule)obj, (BlockPos)obj36, (Minecraft)obj2, (LocalPlayer)obj3);
                                    execStep304(obj, obj3, obj36, obj37, obj8, task4);
                                    return;
                                }

                                List obj38 = ((AppleFarmerModule)obj).entries85;
                                BlockPos pos = ((AppleFarmerModule)obj).blockPos7;
                                if (!obj38.contains(pos)) {
                                    BlockPos obj39 = ((AppleFarmerModule)obj).blockPos7;
                                    BlockPos pos2 = BlockPos.ZERO;
                                    if (!obj39.equals(pos2)) {
                                        BlockPos obj40 = ((AppleFarmerModule)obj).blockPos7;
                                        if (evalCheck160(obj4, obj40)) {
                                            ((AppleFarmerModule)obj).entries85.add(obj40);
                                            return;
                                        }

                                        Item obj41 = Items.DIRT;
                                        Object obj42 = resolveObject646(obj3, obj41);
                                        if (obj42 != null && ((ClientLevel)obj4).getBlockState(obj40).canBeReplaced()) {
                                            ((AppleFarmerModule)obj).label323 = "возвращаю землю под саженец";
                                            BlockPos pos3 = obj40.below();
                                            Object obj44 = resolveObject146(obj40.below());
                                            Runnable task5 = resolveRunnable66((AppleFarmerModule)obj, (Minecraft)obj2, (LocalPlayer)obj3, obj40);
                                            execStep304(obj, obj3, pos3, obj44, obj42, task5);
                                            return;
                                        }

                                        String obj43;
                                        if (obj42 == null) {
                                            obj43 = "земля под саженец пропала, а блока земли в инвентаре нет";
                                        } else {
                                            obj43 = "на месте земли под саженец стоит другой блок";
                                        }

                                        ((AppleFarmerModule)obj).label323 = obj43;
                                        return;
                                    }
                                }

                                ((AppleFarmerModule)obj).label323 = "рядом нет ни листвы, ни брёвен, ни саженцев, ни свободной земли";
                                return;
                            }

                            ((AppleFarmerModule)obj).label323 = "починка инструмента";
                            return;
                        }

                        String obj26;
                        if (obj7 == null) {
                            obj26 = "топора на эффективность 8+";
                        } else {
                            obj26 = "мотыги на эффективность 3+";
                        }

                        String obj27 = ("нет " + obj26);
                        ((AppleFarmerModule)obj).label323 = obj27;
                        return;
                    }

                    ((AppleFarmerModule)obj).label323 = "сдача лута";
                    AppleFarmerModule.Errand errand = AppleFarmerModule.Errand.DEPOSIT;
                    execStep789(obj, obj2, obj3, errand, set);
                    return;
                }

                Object obj13 = obj12.next();
                flag = ((LerpingBossEvent)obj13).getName().getString().contains("осталось времени");
            } while (!flag);

            String str3 = ((LocalPlayer)obj3).getGameProfile().name();
            String str4 = ("\ud83d\udc6e остановлен: " + str3 + " был вызван на проверку");
            execStep50(obj, obj2, str4);
        }
    }

    public static Object resolveObject643(Object obj, Object obj2) {
        Object obj3 = obj2;

        for (Object obj4 : ((LocalPlayer)obj).containerMenu.slots) {
            Slot obj5 = (Slot)obj4;
            boolean flag = obj5.container instanceof Inventory;
            if (flag) {
                ItemStack obj6 = obj5.getItem();
                if (((Predicate)obj3).test(obj6)) {
                    return obj5;
                }
            }
        }

        return null;
    }

    public static void execStep915(Object obj, Object obj2, Object obj3) {
        if (!BackgroundClientManager.runStep226(BackgroundClientManager.INSTANCE, obj3)) {
            ((Minecraft)obj2).options.keyUse.setDown(true);
            ((AppleFarmerModule)obj).enabled211 = true;
        }
    }

    public static boolean evalCheck8(Object obj, Object obj2, Object obj3, Object obj4) {
        ItemStack obj5;
        if (obj4 != null) {
            obj5 = ((Slot)obj4).getItem();
        } else {
            obj5 = ItemStack.EMPTY;
        }

        Item obj6 = ((AppleFarmerModule)obj).item16;
        Item item = Items.AIR;
        if (obj6 == item) {
            if (!obj5.isEmpty()) {
                double obj7 = obj5.getDamageValue();
                double d = obj5.getMaxDamage();
                double d2 = obj7 / d;
                int i = d2 != 0.9 ? (!Double.isNaN(d2) && !Double.isNaN(0.9) ? Double.compare(d2, 0.9) : -1) : 0;
                if (i > 0) {
                    Item obj8 = obj5.getItem();
                    ((AppleFarmerModule)obj).item16 = obj8;
                }
            }
        } else if (!obj5.isEmpty()) {
            double obj9 = obj5.getDamageValue();
            double d3 = obj5.getMaxDamage();
            double d4 = obj9 / d3;
            int i2 = d4 != 0.01 ? (!Double.isNaN(d4) && !Double.isNaN(0.01) ? Double.compare(d4, 0.01) : 1) : 0;
            if (i2 < 0) {
                Item obj10 = Items.AIR;
                ((AppleFarmerModule)obj).item16 = obj10;
            }
        }

        if (obj5.isEmpty()) {
            return true;
        } else {
            Item obj11 = ((AppleFarmerModule)obj).item16;
            if (!obj5.is(obj11)) {
                return true;
            } else {
                ResourceKey obj12 = Enchantments.MENDING;
                if (runStep164(obj5, obj12) <= 0) {
                    String obj13 = obj5.getHoverName().getString();
                    String str = ((LocalPlayer)obj3).getGameProfile().name();
                    String str2 = ("Инструмент почти сломан, а починки на нём нет: " + obj13 + ", аккаунт - " + str);
                    execStep50(obj, obj2, str2);
                    return false;
                } else if (!AppleFarmerModule.ActionQueue.emptyImpl(((AppleFarmerModule)obj).actionQueue1)) {
                    return false;
                } else {
                    Predicate obj14 = resolvePredicate79();
                    if (resolveObject643(obj3, obj14) == null) {
                        AppleFarmerModule.Errand obj15 = AppleFarmerModule.Errand.EXPERIENCE;
                        Set set = Set.of();
                        execStep789(obj, obj2, obj3, obj15, set);
                        return false;
                    } else {
                        Vec3 obj16 = Vec3.atCenterOf(((LocalPlayer)obj3).blockPosition().below()).add(0.0, 0.5, 0.0);
                        BlockPos pos = ((LocalPlayer)obj3).blockPosition().below();
                        execStep879(obj, obj3, obj16, pos);
                        AppleFarmerModule.ActionQueue actionQueue = ((AppleFarmerModule)obj).actionQueue1;
                        Runnable task = resolveRunnable87((AppleFarmerModule)obj, (LocalPlayer)obj3, (Slot)obj4, (Minecraft)obj2);
                        AppleFarmerModule.ActionQueue.addImpl(actionQueue, task);
                        return false;
                    }
                }
            }
        }
    }

    public static void execStep23(Object obj, Object obj2) {
        if (((Minecraft)obj).gui != null && ((Minecraft)obj).gui.hud != null) {
            ChatComponent obj3 = ((Minecraft)obj).gui.hud.getChat();
            MutableComponent component = Component.literal(("[Apple Farmer] " + obj2));
            obj3.addClientSystemMessage(component);
        }
    }

    public static void execStep50(Object obj, Object obj2, Object obj3) {
        if (((AppleFarmerModule)obj).isEnabled()) {
            execStep23(obj2, obj3);
            NotificationsHudWidget.icon("Apple Farmer", (String)obj3, "", -39296, "spark");
            ((AppleFarmerModule)obj).setEnabled(false);
        }
    }

    public static void execStep69(Object obj, Object obj2) {
        ((AppleFarmerModule)obj).entries82.remove(obj2);
        ((AppleFarmerModule)obj).entries83.remove(obj2);
        ((AppleFarmerModule)obj).entries84.remove(obj2);
        ((AppleFarmerModule)obj).entries85.remove(obj2);
    }

    public static Object resolveObject53(Object obj, Object obj2, Object obj3, Object obj4, Object obj5) {
        Vec3 obj6 = ((LocalPlayer)obj2).getEyePosition();
        double d = ((LocalPlayer)obj2).blockInteractionRange();
        Map map = ((AppleFarmerModule)obj).table72;
        BlockPos pos = ((LocalPlayer)obj2).blockPosition().below();
        Object obj7 = cheapestImpl(obj3, map, pos, obj4, obj5);
        return obj7 != null && reachableImpl(obj7, obj6, d) ? obj7 : null;
    }

    public static void execStep112(Object obj, Object obj2, Object obj3, Object obj4) {
        if (((AppleFarmerModule)obj).tracked20.add(obj3)) {
            execStep23(obj2, obj4);
        }
    }

    public static boolean evalCheck70(Object obj, Object obj2, Object obj3) {
        if (((AppleFarmerModule)obj).enabled210) {
            if (((LocalPlayer)obj3).isUsingItem()) {
                int obj4 = ((AppleFarmerModule)obj).count657 + 1;
                ((AppleFarmerModule)obj).count657 = obj4;
                if (obj4 <= 80) {
                    execStep915(obj, obj2, obj3);
                    return true;
                }
            }

            execStep71(obj);
            ((AppleFarmerModule)obj).count658 = 20;
            return false;
        } else {
            if (((AppleFarmerModule)obj).count658 > 0) {
                int obj5 = ((AppleFarmerModule)obj).count658 - 1;
                ((AppleFarmerModule)obj).count658 = obj5;
                return false;
            }

            int obj6 = calcNum76(obj3);
            Object obj8;
            if (obj6 <= 60) {
                Predicate obj7 = resolvePredicate177();
                obj8 = resolveObject643(obj3, obj7);
            } else {
                obj8 = null;
            }

            if (obj8 == null && ((LocalPlayer)obj3).getFoodData().getFoodLevel() <= 14) {
                obj8 = resolveObject405(obj3);
            }

            if (obj8 == null) {
                return false;
            }

            if (((Minecraft)obj2).gameMode == null) {
                return false;
            }

            AppleFarmerModule.ActionQueue obj9 = ((AppleFarmerModule)obj).actionQueue1;
            Runnable task = resolveRunnable81((AppleFarmerModule)obj, (LocalPlayer)obj3, (Slot)obj8, (Minecraft)obj2);
            AppleFarmerModule.ActionQueue.addImpl(obj9, task);
            return true;
        }
    }

    public static Object resolveObject137(Object obj) {
        Slot obj2 = null;

        for (Object obj3 : ((LocalPlayer)obj).containerMenu.slots) {
            Slot obj4 = (Slot)obj3;
            if (runStep175(obj4.getItem())) {
                if (obj2 != null) {
                    int obj5 = obj4.getItem().getCount();
                    int i = obj2.getItem().getCount();
                    if (obj5 <= i) {
                        continue;
                    }
                }

                obj2 = obj4;
            }
        }

        return obj2;
    }

    public static Object resolveObject146(Object obj) {
        AABB obj2 = new AABB((BlockPos)obj);
        double d = -0.49F;
        return obj2.inflate(0.0, d, 0.0).move(0.0, 0.5, 0.0);
    }

    public static Object resolveObject163(Object obj) {
        boolean obj2 = ((AppleFarmerModule)obj).enabled212;
        Object obj3;
        if (obj2) {
            obj3 = AppleFarmerModule.Discard.NOTHING;
        } else {
            obj3 = resolveObject429(obj);
        }

        return obj3;
    }

    public static Object resolveObject223(Object obj, Object obj2) {
        int obj3 = ((AppleFarmerModule.Errand)obj2).ordinal();

        return switch (obj3) {
            case 0 -> ((AppleFarmerModule)obj).state250;
            case 1 -> ((AppleFarmerModule)obj).state251;
            case 2 -> ((AppleFarmerModule)obj).state252;
            default -> {
                throw Exceptions.rethrow(new MatchException((String)null, (Throwable)null));
            }
        };


    }

    public static void execStep304(Object obj, Object obj2, Object obj3, Object obj4, Object obj5, Object obj6) {
        if (AppleFarmerModule.ActionQueue.emptyImpl(((AppleFarmerModule)obj).actionQueue1)) {
            AABB obj7 = ((AABB)obj4).deflate(0.01);
            Vec3 vec = ((LocalPlayer)obj2).getEyePosition();
            Vec3 vec2 = InteractionPositionCandidates.closestPoint(obj7, vec);
            execStep879(obj, obj2, vec2, obj3);
            AppleFarmerModule.ActionQueue actionQueue = ((AppleFarmerModule)obj).actionQueue1;
            Runnable task = resolveRunnable60((LocalPlayer)obj2, (Slot)obj5, (Runnable)obj6);
            AppleFarmerModule.ActionQueue.addImpl(actionQueue, task);
        }
    }

    public static void execStep312(Object obj, Object obj2, Object obj3, Object obj4) {
        AbstractContainerMenu obj5 = ((LocalPlayer)obj3).containerMenu;
        InventoryMenu inventoryMenu2 = ((LocalPlayer)obj3).inventoryMenu;
        boolean flag;
        if (obj5 != inventoryMenu2 && obj5.containerId != 0) {
            flag = true;
        } else {
            flag = false;
        }

        Object obj6 = ((AppleFarmerModule)obj).state249;
        Object obj7 = resolveObject223(obj, obj6);
        String str = ((LocalPlayer)obj3).getGameProfile().name();
        String str2 = (", аккаунт - " + str);
        if (obj7 != null) {
            ContainerSignScanner.execStep242(obj, obj3, obj4, obj7);
        }

        AppleFarmerModule.Visit obj8 = ((AppleFarmerModule)obj).visit1;
        AppleFarmerModule.Visit visit = AppleFarmerModule.Visit.AIMING;
        if (obj8 == visit) {
            if (obj7 == null) {
                execStep510(obj, false);
            } else if (flag) {
                ((LocalPlayer)obj3).closeContainer();
            } else {
                int obj9 = ((AppleFarmerModule)obj).count634 + 1;
                ((AppleFarmerModule)obj).count634 = obj9;
                if (obj9 >= 2) {
                    AppleFarmerModule.Visit obj10 = AppleFarmerModule.Visit.OPENING;
                    ((AppleFarmerModule)obj).visit1 = obj10;
                    ((AppleFarmerModule)obj).count634 = 0;
                    AppleFarmerModule.ActionQueue actionQueue = ((AppleFarmerModule)obj).actionQueue1;
                    Runnable task = resolveRunnable139((AppleFarmerModule)obj, (Minecraft)obj2, (LocalPlayer)obj3, (ClientLevel)obj4);
                    AppleFarmerModule.ActionQueue.addImpl(actionQueue, task);
                }
            }
        } else {
            AppleFarmerModule.Visit obj11 = ((AppleFarmerModule)obj).visit1;
            AppleFarmerModule.Visit visit2 = AppleFarmerModule.Visit.OPENING;
            if (obj11 == visit2) {
                if (flag) {
                    AppleFarmerModule.Visit obj12 = AppleFarmerModule.Visit.INSIDE;
                    ((AppleFarmerModule)obj).visit1 = obj12;
                    ((AppleFarmerModule)obj).count634 = 0;
                    int i = calcNum27(countArray29);
                    ((AppleFarmerModule)obj).count635 = i;
                    execStep556(obj);
                } else if (((AppleFarmerModule)obj).enabled207) {
                    String obj13 = ((AppleFarmerModule.Errand)((AppleFarmerModule)obj).state249).label319;
                    String str3 = ("До сундука " + obj13 + " не достать" + str2);
                    execStep682(obj, obj2, obj3, str3);
                } else {
                    int obj14 = ((AppleFarmerModule)obj).count634 + 1;
                    ((AppleFarmerModule)obj).count634 = obj14;
                    if (obj14 > 40) {
                        String obj15 = ((AppleFarmerModule.Errand)((AppleFarmerModule)obj).state249).label319;
                        String str4 = ("Сундук " + obj15 + " не открывается" + str2);
                        execStep682(obj, obj2, obj3, str4);
                    }
                }
            } else if (!flag) {
                execStep510(obj, false);
            } else {
                int obj16 = ((AppleFarmerModule)obj).count639;
                int i2 = obj5.containerId;
                if (obj16 != i2) {
                    int obj17 = ((AppleFarmerModule)obj).count634 + 1;
                    ((AppleFarmerModule)obj).count634 = obj17;
                    if (obj17 > 40) {
                        String obj18 = ((AppleFarmerModule.Errand)((AppleFarmerModule)obj).state249).label319;
                        String str5 = ("Сундук " + obj18 + " не прислал содержимое" + str2);
                        execStep682(obj, obj2, obj3, str5);
                    }
                } else if (((AppleFarmerModule)obj).count635 > 0) {
                    int obj19 = ((AppleFarmerModule)obj).count635 - 1;
                    ((AppleFarmerModule)obj).count635 = obj19;
                } else {
                    Object obj20 = ((AppleFarmerModule)obj).state249;
                    Set set = ((AppleFarmerModule)obj).tracked19;
                    Object obj21 = resolveObject163(obj);
                    Object obj22 = next_stepImpl(obj5, obj20, set, obj21);
                    if (AppleFarmerModule.Step.problemImpl(obj22) != null) {
                        String obj23 = ("" + AppleFarmerModule.Step.problemImpl(obj22) + str2);
                        execStep50(obj, obj2, obj23);
                    } else if (AppleFarmerModule.Step.slotImpl(obj22) < 0) {
                        AppleFarmerModule.Visit obj24 = ((AppleFarmerModule)obj).visit1;
                        AppleFarmerModule.Visit visit3 = AppleFarmerModule.Visit.CLOSING;
                        if (obj24 == visit3) {
                            ((LocalPlayer)obj3).closeContainer();
                            execStep510(obj, false);
                        } else {
                            AppleFarmerModule.Visit obj25 = AppleFarmerModule.Visit.CLOSING;
                            ((AppleFarmerModule)obj).visit1 = obj25;
                            int i3 = calcNum27(countArray31);
                            ((AppleFarmerModule)obj).count635 = i3;
                        }
                    } else {
                        ItemStack obj27;
                        boolean flag2;
                        label75: {
                            int obj26 = AppleFarmerModule.Step.slotImpl(obj22);
                            obj27 = obj5.getSlot(obj26).getItem();
                            int i4 = AppleFarmerModule.Step.slotImpl(obj22);
                            int i5 = ((AppleFarmerModule)obj).count638;
                            if (i4 == i5) {
                                ItemStack obj28 = ((AppleFarmerModule)obj).itemStack3;
                                if (ItemStack.matches(obj27, obj28)) {
                                    flag2 = true;
                                    break label75;
                                }
                            }

                            flag2 = false;
                        }

                        if (!flag2) {
                            ((AppleFarmerModule)obj).count637 = 0;
                        } else {
                            if (((AppleFarmerModule)obj).count637 >= 3) {
                                String obj29 = ((AppleFarmerModule.Errand)((AppleFarmerModule)obj).state249).label319;
                                String str6 = ("Сервер отклоняет клики в сундуке " + obj29 + str2);
                                execStep50(obj, obj2, str6);
                                return;
                            }

                            if (!((AppleFarmerModule)obj).enabled206) {
                                ((AppleFarmerModule)obj).enabled206 = true;
                                int i6 = ((AppleFarmerModule)obj).count637 + 1;
                                int i7 = 10 * i6;
                                ((AppleFarmerModule)obj).count635 = i7;
                                return;
                            }
                        }

                        if (flag2) {
                            int obj30 = ((AppleFarmerModule)obj).count637 + 1;
                            ((AppleFarmerModule)obj).count637 = obj30;
                        } else {
                            execStep556(obj);
                        }

                        ((AppleFarmerModule)obj).enabled206 = false;
                        int i8 = AppleFarmerModule.Step.slotImpl(obj22);
                        ((AppleFarmerModule)obj).count638 = i8;
                        ItemStack stack = obj27.copy();
                        ((AppleFarmerModule)obj).itemStack3 = stack;
                        AppleFarmerModule.Visit visit4 = AppleFarmerModule.Visit.INSIDE;
                        ((AppleFarmerModule)obj).visit1 = visit4;
                        int i9 = calcNum27(countArray30);
                        ((AppleFarmerModule)obj).count635 = i9;
                        int i10 = AppleFarmerModule.Step.slotImpl(obj22);
                        ContainerInput containerInput = ContainerInput.QUICK_MOVE;
                        execStep537(obj3, i10, 0, containerInput);
                    }
                }
            }
        }
    }

    public static boolean evalCheck152(Object obj, Object obj2, Object obj3, boolean flag) {
        if (flag) {
            ((AppleFarmerModule)obj).count643 = 0;
            ((AppleFarmerModule)obj).count642 = 0;
        }

        AbstractContainerMenu obj4 = ((LocalPlayer)obj3).containerMenu;
        InventoryMenu inventoryMenu2 = ((LocalPlayer)obj3).inventoryMenu;
        if (obj4 != inventoryMenu2) {
            return false;
        }

        Object obj5 = craft_stepImpl(((LocalPlayer)obj3).inventoryMenu, flag);
        if (obj5 == null) {
            ((AppleFarmerModule)obj).count641 = 0;
            return false;
        }

        String obj6 = ((LocalPlayer)obj3).getGameProfile().name();
        String str = (", аккаунт - " + obj6);
        ((AppleFarmerModule)obj).label323 = "крафт костной муки";
        if (((AppleFarmerModule)obj).count640 > 0) {
            int obj7 = ((AppleFarmerModule)obj).count640 - 1;
            ((AppleFarmerModule)obj).count640 = obj7;
            return true;
        }

        AppleFarmerModule.Click obj8 = AppleFarmerModule.Click.NO_ROOM;
        if (obj5 == obj8) {
            String obj9 = ("В инвентаре нет места для костной муки" + str);
            execStep50(obj, obj2, obj9);
            return true;
        }

        AppleFarmerModule.Click obj10 = AppleFarmerModule.Click.WAIT;
        if (obj5 == obj10) {
            int obj11 = ((AppleFarmerModule)obj).count641 + 1;
            ((AppleFarmerModule)obj).count641 = obj11;
            if (obj11 <= 40) {
                return true;
            }

            int obj12 = ((AppleFarmerModule)obj).count642 + 1;
            ((AppleFarmerModule)obj).count642 = obj12;
            if (obj12 >= 3) {
                String obj13 = ("Сервер не отдаёт костную муку при крафте" + str);
                execStep50(obj, obj2, obj13);
                return true;
            }

            int obj14 = grid_bonesImpl(((LocalPlayer)obj3).inventoryMenu);
            ContainerInput containerInput = ContainerInput.QUICK_MOVE;
            obj5 = new AppleFarmerModule.Click(obj14, containerInput);
        }

        int obj15 = ((AppleFarmerModule)obj).count643 + 1;
        ((AppleFarmerModule)obj).count643 = obj15;
        if (obj15 > 12) {
            String obj16 = ("Костная мука не крафтится: сервер отклоняет клики в инвентаре" + str);
            execStep50(obj, obj2, obj16);
            return true;
        } else {
            ((AppleFarmerModule)obj).count641 = 0;
            int i = AppleFarmerModule.Click.slotImpl(obj5);
            Object obj17 = AppleFarmerModule.Click.inputImpl(obj5);
            execStep537(obj3, i, 0, obj17);
            int i2 = calcNum27(countArray30);
            ((AppleFarmerModule)obj).count640 = i2;
            return true;
        }
    }

    public static boolean evalCheck160(Object obj, Object obj2) {
        BlockState obj3 = Blocks.OAK_SAPLING.defaultBlockState();
        BlockPos pos = ((BlockPos)obj2).above();
        return obj3.canSurvive((LevelReader)obj, pos);
    }

    public static boolean evalCheck161(Object obj, Object obj2) {
        Minecraft obj3 = Minecraft.getInstance();
        boolean flag = ((Slot)obj2).container instanceof Inventory;
        if (!flag) {
            return false;
        }

        if (!Inventory.isHotbarSlot(((Slot)obj2).getContainerSlot())) {
            return false;
        }

        if (obj3.gameMode == null) {
            return false;
        }

        Inventory obj4 = ((LocalPlayer)obj).getInventory();
        int i = ((Slot)obj2).getContainerSlot();
        obj4.setSelectedSlot(i);
        ((MultiPlayerGameModeAccessor1)obj3.gameMode).veylance$syncSelectedSlot();
        return true;
    }

    public static boolean evalCheck173(Object obj, Object obj2, Object obj3) {
        float obj4 = ((LocalPlayer)obj2).getYRot();
        ((AppleFarmerModule)obj).ratio1275 = obj4;
        int i = ((AppleFarmerModule)obj).count659 + 1;
        ((AppleFarmerModule)obj).count659 = i;
        Object obj5;
        if (i > 600) {
            obj5 = null;
        } else {
            obj5 = resolveObject55(obj, obj2, obj3);
        }

        if (obj5 != null) {
            int obj6 = ((ItemEntity)obj5).getId();
            int i2 = ((AppleFarmerModule)obj).count661;
            if (obj6 != i2) {
                int obj7 = ((ItemEntity)obj5).getId();
                ((AppleFarmerModule)obj).count661 = obj7;
                ((AppleFarmerModule)obj).count662 = 0;
            }

            int obj8 = ((AppleFarmerModule)obj).count662 + 1;
            ((AppleFarmerModule)obj).count662 = obj8;
            if (obj8 > 80) {
                Set obj9 = ((AppleFarmerModule)obj).tracked22;
                Integer i3 = ((AppleFarmerModule)obj).count661;
                obj9.add(i3);
            } else {
                Vec3 obj10 = ((ItemEntity)obj5).position();
                ((AppleFarmerModule)obj).state257 = obj10;
            }

            return true;
        } else {
            if (((AppleFarmerModule)obj).count659 <= 10) {
                ((AppleFarmerModule)obj).state257 = null;
                return true;
            }

            Vec3 obj11 = ((LocalPlayer)obj2).position();
            Object obj12 = ((AppleFarmerModule)obj).state256;
            double d = runStep198(obj11, obj12);
            int i4 = d != 0.35 ? (!Double.isNaN(d) && !Double.isNaN(0.35) ? Double.compare(d, 0.35) : -1) : 0;
            if (i4 > 0) {
                int obj13 = ((AppleFarmerModule)obj).count660 + 1;
                ((AppleFarmerModule)obj).count660 = obj13;
                if (obj13 <= 200) {
                    Object obj14 = ((AppleFarmerModule)obj).state256;
                    ((AppleFarmerModule)obj).state257 = obj14;
                    return true;
                }
            }

            execStep637(obj);
            return false;
        }
    }

    public static void execStep411(Object obj, Object obj2, Object obj3) {
        RandomizableContainerBlockEntity[] obj4 = new RandomizableContainerBlockEntity[3];
        Object obj5 = ((AppleFarmerModule)obj).stringSetting4.getValue();
        String str = (String)obj5;
        Object obj6 = ((AppleFarmerModule)obj).stringSetting1.getValue();
        String str2 = (String)obj6;
        Object obj7 = ((AppleFarmerModule)obj).stringSetting5.getValue();
        String str3 = (String)obj7;
        Object obj8 = resolveObject712(obj3, obj2);
        Vec3 vec = ((LocalPlayer)obj2).getEyePosition();
        BiConsumer biConsumer = resolveBiConsumer11(str, obj4, str2, str3);
        ContainerSignScanner.scan((Level)obj3, (Iterable)obj8, vec, biConsumer);
        Object obj9 = obj4[0];
        ((AppleFarmerModule)obj).state251 = obj9;
        Object obj10 = obj4[1];
        ((AppleFarmerModule)obj).state250 = obj10;
        Object obj11 = obj4[2];
        ((AppleFarmerModule)obj).state252 = obj11;
    }

    public static Object resolveObject405(Object obj) {
        NonNullList obj2 = ((LocalPlayer)obj).containerMenu.slots;
        Stream stream2 = obj2.stream();
        Function func = resolveFunction51();
        Stream stream3 = stream2.map(func);
        int i = meal_indexImpl(stream3.toList());
        Slot slot;
        if (i < 0) {
            slot = null;
        } else {
            Object obj3 = obj2.get(i);
            slot = (Slot)obj3;
        }

        return slot;
    }

    public static Object resolveObject429(Object obj) {
        Object obj2 = ((AppleFarmerModule)obj).throw_sticksSetting.getValue();
        boolean flag = (Boolean)obj2;
        Object obj3 = ((AppleFarmerModule)obj).throw_saplingsSetting.getValue();
        boolean flag2 = (Boolean)obj3;
        Object obj4 = ((AppleFarmerModule)obj).throw_logsSetting.getValue();
        boolean flag3 = (Boolean)obj4;
        return new AppleFarmerModule.Discard(flag, flag2, flag3);
    }

    public static Object resolveObject434(Object obj, Object obj2, Object obj3, Object obj4, boolean flag) {
        boolean obj5 = flag;
        Vec3 vec = ((LocalPlayer)obj2).getEyePosition();
        double d = ((LocalPlayer)obj2).blockInteractionRange();
        Predicate pred;
        if (obj5) {
            pred = resolvePredicate120(vec, d);
        } else {
            pred = resolvePredicate17();
        }

        return resolveObject53(obj, obj2, obj3, obj4, pred);
    }

    public static Object resolveObject465(Object obj, Object obj2, Object obj3, Object obj4) {
        Predicate obj5 = resolvePredicate201();
        return resolveObject53(obj, obj2, obj3, obj4, obj5);
    }

    public static Object resolveObject494(Object obj, Object obj2) {
        Predicate obj3 = resolvePredicate138((Holder)obj2);
        return resolveObject643(obj, obj3);
    }

    public static void execStep761(Object obj, Object obj2) {
        ((AppleFarmerModule)obj).enabled213 = true;
        Vec3 vec = ((LocalPlayer)obj2).position();
        ((AppleFarmerModule)obj).state256 = vec;
        ((AppleFarmerModule)obj).count662 = 0;
        ((AppleFarmerModule)obj).count660 = 0;
        ((AppleFarmerModule)obj).count659 = 0;
        ((AppleFarmerModule)obj).count661 = -1;
        ((AppleFarmerModule)obj).tracked22.clear();
        RotationController.release(obj);
    }

    public static void execStep789(Object obj, Object obj2, Object obj3, Object obj4, Object obj5) {
        if (resolveObject223(obj, obj4) == null) {
            String obj6 = String.valueOf(obj4);
            String str = ("chest " + obj6);
            String str2 = ((AppleFarmerModule.Errand)obj4).label319;
            String str3 = ((String)resolveObject740(obj, obj4)).strip();
            String str4 = ((LocalPlayer)obj3).getGameProfile().name();
            String str5 = ("§eСундук " + str2 + " не найден: рядом нужен сундук с настенной табличкой «" + str3 + "», аккаунт - " + str4);
            execStep112(obj, obj2, str, str5);
        } else {
            Set obj7 = ((AppleFarmerModule)obj).tracked20;
            String str6 = String.valueOf(obj4);
            String str7 = ("chest " + str6);
            obj7.remove(str7);
            AbstractContainerMenu abstractContainerMenu = ((LocalPlayer)obj3).containerMenu;
            InventoryMenu inventoryMenu2 = ((LocalPlayer)obj3).inventoryMenu;
            if (abstractContainerMenu != inventoryMenu2) {
                ((LocalPlayer)obj3).closeContainer();
            } else {
                ((AppleFarmerModule)obj).state249 = obj4;
                ((AppleFarmerModule)obj).tracked19 = (Set)obj5;
                AppleFarmerModule.Visit visit = AppleFarmerModule.Visit.AIMING;
                ((AppleFarmerModule)obj).visit1 = visit;
                ((AppleFarmerModule)obj).count634 = 0;
                ((AppleFarmerModule)obj).count635 = 0;
                ((AppleFarmerModule)obj).count636 = 0;
                ((AppleFarmerModule)obj).enabled207 = false;
                ((AppleFarmerModule)obj).count637 = 0;
                ((AppleFarmerModule)obj).enabled206 = false;
                ((AppleFarmerModule)obj).count638 = -1;
                ItemStack stack = ItemStack.EMPTY;
                ((AppleFarmerModule)obj).itemStack3 = stack;
            }
        }
    }

    public static Object resolveObject637(Object obj) {
        Slot obj2 = null;
        float f = 0.0F;

        for (Object obj3 : ((LocalPlayer)obj).containerMenu.slots) {
            Slot obj4 = (Slot)obj3;
            ItemStack stack = obj4.getItem();
            DataComponentType dataComponentType = DataComponents.FOOD;
            FoodProperties foodProperties = Foods.CHORUS_FRUIT;
            Object obj5 = stack.getOrDefault(dataComponentType, foodProperties);
            FoodProperties foodProperties2 = (FoodProperties)obj5;
            if (!foodProperties2.canAlwaysEat()) {
                if (obj2 != null) {
                    float obj6 = foodProperties2.saturation();
                    int i = obj6 != f ? (!Float.isNaN(obj6) && !Float.isNaN(f) ? Float.compare(obj6, f) : 1) : 0;
                    if (i <= 0) {
                        continue;
                    }
                }

                obj2 = obj4;
                f = foodProperties2.saturation();
            }
        }

        return obj2;
    }

    public static Object resolveObject646(Object obj, Object obj2) {
        Predicate obj3 = resolvePredicate116((Item)obj2);
        return resolveObject643(obj, obj3);
    }

    public static Object resolveObject673(Object obj, Object obj2, Object obj3) {
        AABB obj4 = new AABB((BlockPos)obj3);
        Vec3 vec = ((LocalPlayer)obj2).getEyePosition();
        Object obj5 = LookRotation.directionImpl(RotationController.resolveObject413(obj, obj2), 0.0);
        if (obj4.contains(vec)) {
            Direction obj6 = Direction.getApproximateNearest((Vec3)obj5);
            return new BlockHitResult(vec, obj6, (BlockPos)obj3, true);
        } else {
            double obj7 = -((BlockPos)obj3).getX();
            double d = -((BlockPos)obj3).getY();
            double d2 = -((BlockPos)obj3).getZ();
            List list = List.of(obj4.move(obj7, d, d2));
            double d3 = ((LocalPlayer)obj2).blockInteractionRange();
            Vec3 vec2 = ((Vec3)obj5).scale(d3);
            Vec3 vec3 = vec.add(vec2);
            return AABB.clip(list, vec, vec3, (BlockPos)obj3);
        }
    }

    public static boolean evalCheck383(Object obj, Object obj2, Object obj3, Object obj4, Object obj5, Object obj6) {
        execStep237(obj, obj3, obj4, obj6);
        if (((AppleFarmerModule)obj).count649 > 0) {
            int obj7 = ((AppleFarmerModule)obj).count649 - 1;
            ((AppleFarmerModule)obj).count649 = obj7;
            return false;
        }

        Stream obj8 = ((LocalPlayer)obj3).containerMenu.slots.stream();
        Predicate pred = resolvePredicate203((Set)obj5, (AppleFarmerModule.Discard)obj6);
        Object obj9 = obj8.filter(pred).findFirst().orElse(null);
        Slot slot = (Slot)obj9;
        if (slot == null) {
            Object obj10 = ((AppleFarmerModule)obj).state254;
            byte b;
            if (obj10 != null) {
                b = 100;
            } else {
                b = 0;
            }

            execStep554(obj, b);
            ((AppleFarmerModule)obj).enabled212 = false;
            return false;
        } else {
            String obj11 = ((LocalPlayer)obj3).getGameProfile().name();
            String str = (", аккаунт - " + obj11);
            if (((AppleFarmerModule)obj).state254 != null) {
                int obj12 = ((AppleFarmerModule)obj).count644;
                int i = ((AppleFarmerModule)obj).count651;
                if (obj12 - i > 1) {
                    execStep554(obj, 0);
                }
            }

            if (((AppleFarmerModule)obj).state254 == null) {
                label77: {
                    Vec3 obj13 = ((LocalPlayer)obj3).position();
                    if (((AppleFarmerModule)obj).state255 != null) {
                        double obj14 = runStep198(((AppleFarmerModule)obj).state255, obj13);
                        int i2 = obj14 != 1.0 ? (!Double.isNaN(obj14) && !Double.isNaN(1.0) ? Double.compare(obj14, 1.0) : -1) : 0;
                        if (i2 <= 0) {
                            int obj15 = ((AppleFarmerModule)obj).count644;
                            int i3 = ((AppleFarmerModule)obj).count655;
                            if (obj15 - i3 <= 6000) {
                                break label77;
                            }
                        }
                    }

                    ((AppleFarmerModule)obj).tracked21.clear();
                    ((AppleFarmerModule)obj).state255 = obj13;
                    int i4 = ((AppleFarmerModule)obj).count644;
                    ((AppleFarmerModule)obj).count655 = i4;
                }

                int obj16 = ((AppleFarmerModule)obj).tracked21.size();
                Object obj17;
                if (obj16 >= 4) {
                    obj17 = null;
                } else {
                    obj17 = resolveObject106(obj, obj3, obj4);
                }

                ((AppleFarmerModule)obj).state254 = obj17;
                if (((AppleFarmerModule)obj).state254 == null) {
                    ((AppleFarmerModule)obj).enabled212 = true;
                    ((AppleFarmerModule)obj).count649 = 100;
                    String str2 = ("§eМусор выбросить некуда: с этого места он при любом броске падает рядом с игроком. Он пойдёт в сундук для лута вместе с лутом" + str);
                    execStep112(obj, obj2, "junk nowhere", str2);
                    return false;
                }

                ((AppleFarmerModule)obj).enabled212 = false;
                ((AppleFarmerModule)obj).count648 = 0;
            }

            int obj18 = ((AppleFarmerModule)obj).count644;
            ((AppleFarmerModule)obj).count651 = obj18;
            float f = AppleFarmerModule.Throw.yawImpl(((AppleFarmerModule)obj).state254);
            float f2 = AppleFarmerModule.Throw.pitchImpl(((AppleFarmerModule)obj).state254);
            RotationController.setOwnedRotation(obj, (LocalPlayer)obj3, f, f2, 2);
            if (((AppleFarmerModule)obj).count650 > 0) {
                int obj19 = ((AppleFarmerModule)obj).count650 - 1;
                ((AppleFarmerModule)obj).count650 = obj19;
                return true;
            }

            if (!RotationController.check282((LocalPlayer)obj3)) {
                int obj20 = ((AppleFarmerModule)obj).count648 + 1;
                ((AppleFarmerModule)obj).count648 = obj20;
                if (obj20 > 20) {
                    execStep554(obj, 100);
                }

                return true;
            } else {
                ItemStack obj21 = slot.getItem();
                Map map = ((AppleFarmerModule)obj).table74;
                Integer i5 = slot.index;
                ItemStack stack = obj21.copy();
                Object obj22 = map.put(i5, stack);
                ItemStack stack2 = (ItemStack)obj22;
                if (stack2 != null && ItemStack.matches(obj21, stack2)) {
                    int obj23 = ((AppleFarmerModule)obj).count656 + 1;
                    ((AppleFarmerModule)obj).count656 = obj23;
                    if (obj23 >= 3) {
                        String obj24 = obj21.getHoverName().getString();
                        String str3 = ("§eСервер не даёт выбросить мусор: «" + obj24 + "» и другие брошенные стаки вернулись в слоты 3 раза за серию. Выброс встал на паузу на 30 с" + str);
                        execStep112(obj, obj2, "junk refused", str3);
                        execStep554(obj, 600);
                        return false;
                    }
                }

                if (((AppleFarmerModule)obj).count652 == 0) {
                    int obj25 = ((AppleFarmerModule)obj).count644;
                    ((AppleFarmerModule)obj).count652 = obj25;
                    int i6 = AppleFarmerModule.Throw.keyImpl(((AppleFarmerModule)obj).state254);
                    ((AppleFarmerModule)obj).count654 = i6;
                }

                int obj26 = ((AppleFarmerModule)obj).count644;
                ((AppleFarmerModule)obj).count653 = obj26;
                ((AppleFarmerModule)obj).count648 = 0;
                ((AppleFarmerModule)obj).count650 = 3;
                AppleFarmerModule.ActionQueue actionQueue = ((AppleFarmerModule)obj).actionQueue1;
                Runnable task = resolveRunnable241(slot, (Set)obj5, (AppleFarmerModule.Discard)obj6, (LocalPlayer)obj3);
                AppleFarmerModule.ActionQueue.addImpl(actionQueue, task);
                return true;
            }
        }
    }

    public static Object resolveObject55(Object obj, Object obj2, Object obj3) {
        Object obj4;
        Object obj5;
        Object obj6;
        boolean flag;
        label52: {
            obj4 = obj;
            obj5 = obj2;
            obj6 = resolveObject137(obj2);
            if (obj6 != null) {
                int obj7 = ((Slot)obj6).getItem().getCount();
                int i = ((Slot)obj6).getItem().getMaxStackSize();
                if (obj7 >= i) {
                    flag = false;
                    break label52;
                }
            }

            flag = true;
        }

        double obj8 = ((Vec3)((AppleFarmerModule)obj).state256).x - 6.0;
        double d = ((Vec3)((AppleFarmerModule)obj).state256).y - 3.0;
        double d2 = ((Vec3)((AppleFarmerModule)obj).state256).z - 6.0;
        double d3 = ((Vec3)((AppleFarmerModule)obj).state256).x + 6.0;
        double d4 = ((Vec3)((AppleFarmerModule)obj).state256).y + 3.0;
        double d5 = ((Vec3)((AppleFarmerModule)obj).state256).z + 6.0;
        AABB box = new AABB(obj8, d, d2, d3, d4, d5);
        Object obj9 = resolveObject429(obj);
        ItemEntity itemEntity = null;
        double d6 = Double.MAX_VALUE;
        Class<ItemEntity> clazz = ItemEntity.class;

        for (Object obj10 : ((ClientLevel)obj3).getEntitiesOfClass(clazz, box)) {
            ItemEntity obj11 = (ItemEntity)obj10;
            ItemStack stack = obj11.getItem();
            if (obj11.isAlive()) {
                Set obj12 = ((AppleFarmerModule)obj4).tracked22;
                Integer i2 = obj11.getId();
                if (!obj12.contains(i2) && wanted_dropImpl(stack, flag, obj9) && evalCheck226(obj5, stack)) {
                    if (AppleFarmerModule.Discard.saplingsImpl(obj9) && obj6 != null && runStep175(stack)) {
                        Item obj13 = ((Slot)obj6).getItem().getItem();
                        if (!stack.is(obj13)) {
                            continue;
                        }
                    }

                    double obj14 = obj11.distanceToSqr((Entity)obj5);
                    int i3 = obj14 != d6 ? (!Double.isNaN(obj14) && !Double.isNaN(d6) ? Double.compare(obj14, d6) : 1) : 0;
                    if (i3 < 0) {
                        d6 = obj14;
                        itemEntity = obj11;
                    }
                }
            }
        }

        return itemEntity;
    }

    public static Object resolveObject106(Object obj, Object obj2, Object obj3) {
        Object obj4 = obj;
        Vec3 vec = ((LocalPlayer)obj2).position();
        double d = vec.x;
        double d2 = ((LocalPlayer)obj2).getEyeY() - 0.3;
        double d3 = vec.z;
        Vec3 vec2 = new Vec3(d, d2, d3);
        Predicate pred = resolvePredicate34((ClientLevel)obj3);
        Stream stream2 = Stream.of(vec);
        Stream stream3 = ((ClientLevel)obj3).players().stream();
        Predicate pred2 = resolvePredicate161((LocalPlayer)obj2);
        Stream stream4 = stream3.filter(pred2);
        Function func = resolveFunction63();
        Stream stream5 = stream4.map(func);
        Predicate pred3 = resolvePredicate95(vec);
        Stream stream6 = stream5.filter(pred3);
        Stream stream7 = Stream.concat(stream2, stream6);
        List list = stream7.toList();
        int i = Array.getLength(ratioArray89);
        int i2 = 16 * i;
        double[] doubles = new double[i2];
        int i3 = Array.getLength(doubles);
        float[] floats = new float[i3];
        int i4 = 0;

        while (true) {
            int obj5 = Array.getLength(doubles);
            if (i4 >= obj5) {
                Vec3 obj8 = ((LocalPlayer)obj2).getEyePosition();
                BlockPos pos = ((AppleFarmerModule)obj4).blockPos7;
                BlockPos pos2 = BlockPos.ZERO;
                boolean flag2 = pos.equals(pos2);
                Vec3 vec3;
                if (!flag2) {
                    vec3 = Vec3.atCenterOf(((AppleFarmerModule)obj4).blockPos7);
                } else {
                    List[] obj9 = new List[3];
                    List list2 = ((AppleFarmerModule)obj4).entries84;
                    obj9[0] = list2;
                    List list3 = ((AppleFarmerModule)obj4).entries83;
                    obj9[1] = list3;
                    List list4 = ((AppleFarmerModule)obj4).entries85;
                    obj9[2] = list4;
                    Stream stream8 = Stream.of(obj9);
                    Function func2 = resolveFunction58();
                    Stream stream9 = stream8.flatMap(func2);
                    Function func3 = resolveFunction7();
                    Stream stream10 = stream9.map(func3);
                    Comparator comparator = Comparator.comparingDouble(resolveToDoubleFunction22(obj8));
                    Object obj10 = stream10.min(comparator).orElse(null);
                    vec3 = (Vec3)obj10;
                }

                float obj11;
                if (vec3 == null) {
                    obj11 = Float.intBitsToFloat(2143289344);
                } else {
                    obj11 = LookRotation.yawImpl(LookRotation.between(obj8, vec3));
                }

                for (int i8 = junk_choiceImpl(doubles, floats, obj11); i8 >= 0; i8 = junk_choiceImpl(doubles, floats, obj11)) {
                    float[] obj12 = ratioArray89;
                    int i9 = Array.getLength(ratioArray89);
                    int i10 = i8 % i9;
                    float f3 = obj12[i10];
                    boolean flag3 = true;
                    double[] doubles2 = coordArray8;
                    int i11 = Array.getLength(doubles2);

                    for (int i12 = 0; i12 < i11; i12++) {
                        double obj13 = doubles2[i12];
                        float f4 = floats[i8];
                        boolean flag4 = Double.isNaN(junk_reachImpl(list, vec, vec2, f4, f3, obj13, pred));
                        boolean flag5 = !flag4;
                        flag3 &= flag5;
                    }

                    if (flag3) {
                        float obj14 = floats[i8];
                        return new AppleFarmerModule.Throw(i8, obj14, f3);
                    }

                    double obj15 = Double.longBitsToDouble(9221120237041090560L);
                    doubles[i8] = obj15;
                }

                return null;
            }

            int obj6 = Array.getLength(ratioArray89);
            float f = i4 / obj6 * 360.0F / 16.0F;
            floats[i4] = f;
            Set set = ((AppleFarmerModule)obj4).tracked21;
            Integer i5 = i4;
            boolean flag = set.contains(i5);
            double d4;
            if (flag) {
                d4 = Double.longBitsToDouble(9221120237041090560L);
            } else {
                float obj7 = floats[i4];
                float[] floats2 = ratioArray89;
                int i6 = Array.getLength(ratioArray89);
                int i7 = i4 % i6;
                float f2 = floats2[i7];
                d4 = junk_reachImpl(list, vec, vec2, obj7, f2, 0.0, pred);
            }

            doubles[i4] = d4;
            i4++;
        }

    }

    public static int calcNum27(Object obj) {
        ThreadLocalRandom obj2 = ThreadLocalRandom.current();
        int i = ((int[])obj)[0];
        int i2 = ((int[])obj)[1] + 1;
        return obj2.nextInt(i, i2);
    }

    public static void execStep237(Object obj, Object obj2, Object obj3, Object obj4) {
        if (((AppleFarmerModule)obj).count652 != 0) {
            int obj5 = ((AppleFarmerModule)obj).count644;
            int i = ((AppleFarmerModule)obj).count653;
            if (obj5 - i <= 45 && ((AppleFarmerModule)obj).state255 != null) {
                Object obj6 = ((AppleFarmerModule)obj).state255;
                Vec3 vec = ((LocalPlayer)obj2).position();
                double d = runStep198(obj6, vec);
                int i2 = d != 1.0 ? (!Double.isNaN(d) && !Double.isNaN(1.0) ? Double.compare(d, 1.0) : -1) : 0;
                if (i2 <= 0) {
                    int obj7 = ((AppleFarmerModule)obj).count644;
                    int i3 = ((AppleFarmerModule)obj).count652;
                    int i4 = obj7 - i3 + 5;
                    Class<ItemEntity> clazz = ItemEntity.class;
                    AABB box = ((LocalPlayer)obj2).getBoundingBox().inflate(1.0, 0.5, 1.0);
                    List list = ((ClientLevel)obj3).getEntitiesOfClass(clazz, box);
                    Stream stream2 = list.stream();
                    Predicate pred = resolvePredicate90(i4, (AppleFarmerModule.Discard)obj4);
                    if (!stream2.anyMatch(pred)) {
                        return;
                    }

                    Set obj8 = ((AppleFarmerModule)obj).tracked21;
                    Integer i5 = ((AppleFarmerModule)obj).count654;
                    obj8.add(i5);
                    ((AppleFarmerModule)obj).count652 = 0;
                    if (((AppleFarmerModule)obj).state254 != null) {
                        int obj9 = AppleFarmerModule.Throw.keyImpl(((AppleFarmerModule)obj).state254);
                        int i6 = ((AppleFarmerModule)obj).count654;
                        if (obj9 == i6) {
                            ((AppleFarmerModule)obj).state254 = null;
                        }
                    }

                    return;
                }
            }

            ((AppleFarmerModule)obj).count652 = 0;
        }
    }

    public static int calcNum76(Object obj) {
        Holder obj2 = MobEffects.INVISIBILITY;
        MobEffectInstance mobEffectInstance = ((LocalPlayer)obj).getEffect(obj2);
        int i;
        if (mobEffectInstance == null) {
            i = 0;
        } else if (mobEffectInstance.isInfiniteDuration()) {
            i = Integer.MAX_VALUE;
        } else {
            i = mobEffectInstance.getDuration();
        }

        return i;
    }

    public static void execStep682(Object obj, Object obj2, Object obj3, Object obj4) {
        AbstractContainerMenu obj5 = ((LocalPlayer)obj3).containerMenu;
        InventoryMenu inventoryMenu2 = ((LocalPlayer)obj3).inventoryMenu;
        if (obj5 != inventoryMenu2) {
            ((LocalPlayer)obj3).closeContainer();
        }

        int obj6 = ((AppleFarmerModule)obj).count636 + 1;
        ((AppleFarmerModule)obj).count636 = obj6;
        if (obj6 >= 3) {
            execStep50(obj, obj2, obj4);
        } else {
            AppleFarmerModule.Visit obj7 = AppleFarmerModule.Visit.AIMING;
            ((AppleFarmerModule)obj).visit1 = obj7;
            ((AppleFarmerModule)obj).count634 = 0;
            ((AppleFarmerModule)obj).enabled207 = false;
        }
    }

    public static void execStep879(Object obj, Object obj2, Object obj3, Object obj4) {
        LookRotation obj5 = LookRotation.between(((LocalPlayer)obj2).getEyePosition(), (Vec3)obj3);
        float f = LookRotation.yawImpl(obj5);
        float f2 = LookRotation.pitchImpl(obj5);
        RotationController.setOwnedRotation(obj, (LocalPlayer)obj2, f, f2, 1);
        ((AppleFarmerModule)obj).state258 = obj4;
        long l = System.currentTimeMillis();
        ((AppleFarmerModule)obj).stamp176 = l;
    }

    public static Object resolveObject712(Object obj, Object obj2) {
        Object obj3 = obj;
        ArrayList list = new ArrayList();
        int i = ((LocalPlayer)obj2).chunkPosition().x();
        int i2 = ((LocalPlayer)obj2).chunkPosition().z();
        int i3 = i - 1;

        while (true) {
            int obj4 = i + 1;
            if (i3 > obj4) {
                return list;
            }

            int obj5 = i2 - 1;

            while (true) {
                int obj6 = i2 + 1;
                if (obj5 > obj6) {
                    i3++;
                    break;
                }

                ClientChunkCache obj7 = ((ClientLevel)obj3).getChunkSource();
                ChunkStatus chunkStatus = ChunkStatus.FULL;
                LevelChunk levelChunk = obj7.getChunk(i3, obj5, chunkStatus, false);
                boolean flag = levelChunk instanceof LevelChunk;
                if (flag) {
                    Collection obj8 = levelChunk.getBlockEntities().values();
                    list.addAll(obj8);
                }

                obj5++;
            }
        }
    }

    public static Object resolveObject740(Object obj, Object obj2) {
        int obj3 = ((AppleFarmerModule.Errand)obj2).ordinal();
        String str;
        switch (obj3) {
            case 0:
                Object obj4 = ((AppleFarmerModule)obj).stringSetting1.getValue();
                str = (String)obj4;
                break;
            case 1:
                Object obj5 = ((AppleFarmerModule)obj).stringSetting4.getValue();
                str = (String)obj5;
                break;
            case 2:
                Object obj6 = ((AppleFarmerModule)obj).stringSetting5.getValue();
                str = (String)obj6;
                break;
            default:
                throw Exceptions.rethrow(new MatchException((String)null, (Throwable)null));
        }

        return str;


    }

    public static boolean evalCheck226(Object obj, Object obj2) {
        Object obj3 = obj2;
        Iterator it = ((LocalPlayer)obj).getInventory().getNonEquipmentItems().iterator();

        while (true) {
            if (!it.hasNext()) {
                return false;
            }

            Object obj4 = it.next();
            ItemStack stack = (ItemStack)obj4;
            if (stack.isEmpty()) {
                break;
            }

            if (ItemStack.isSameItemSameComponents(stack, (ItemStack)obj3)) {
                int obj5 = stack.getCount();
                int i = stack.getMaxStackSize();
                if (obj5 < i) {
                    break;
                }
            }
        }

        return true;
    }

    public static Object resolveObject711(Object obj, Object obj2, Object obj3) {
        VoxelShape obj4 = ((ClientLevel)obj).getBlockState((BlockPos)obj3).getShape((BlockGetter)obj, (BlockPos)obj3);
        boolean flag = obj4.isEmpty();
        AABB box;
        if (flag) {
            box = new AABB((BlockPos)obj3);
        } else {
            box = obj4.bounds().move((BlockPos)obj3);
        }

        AABB obj5 = box.deflate(0.02);
        Vec3 vec = InteractionPositionCandidates.closestPoint(obj5, (Vec3)obj2);
        if (InteractionPositionCandidates.is_visible((Level)obj, (Vec3)obj2, vec, box)) {
            return vec;
        }

        Vec3 obj6 = new Vec3(0.25, 0.25, 0.25);
        Stream stream2 = InteractionPositionCandidates.resolveList26(obj5, obj6).stream();
        Predicate pred = resolvePredicate112((ClientLevel)obj, (Vec3)obj2, box);
        Stream stream3 = stream2.filter(pred);
        Comparator comparator = Comparator.comparingDouble(resolveToDoubleFunction27((Vec3)obj2));
        Object obj7 = stream3.min(comparator).orElse(vec);
        return (Vec3)obj7;
    }

    public static Predicate<BlockPos> makeReturn577(int i, int i2) {
        return (_p0) -> AppleFarmerModule.readValue37(i, i2, (BlockPos)_p0);
    }

    public static ToDoubleFunction makeReturn578(int i, Vec3 vec, double d) {
        return (_p0) -> AppleFarmerModule.readValue41(i, vec, d, (BlockPos)_p0);
    }

    public static Runnable makeReturn579(AppleFarmerModule appleFarmerModule, LocalPlayer player, BlockPos pos) {
        return () -> { AppleFarmerModule.writeValue15(appleFarmerModule, player, pos); };
    }

    public static ToDoubleFunction makeReturn580(Vec3 vec) {
        return (_p0) -> AppleFarmerModule.readValue43(vec, (BlockPos)_p0);
    }

    public static Runnable makeReturn581(AppleFarmerModule appleFarmerModule, LocalPlayer player) {
        return () -> { AppleFarmerModule.writeValue16(appleFarmerModule, player); };
    }

    public static Runnable makeReturn582(AppleFarmerModule appleFarmerModule, Minecraft mc, LocalPlayer player, BlockPos pos) {
        return () -> { AppleFarmerModule.writeValue17(appleFarmerModule, mc, player, pos); };
    }

    public static Predicate<BlockPos> makeReturn583(ClientLevel level) {
        return (_p0) -> AppleFarmerModule.readValue44(level, (BlockPos)_p0);
    }

    public static Runnable makeReturn584(AppleFarmerModule appleFarmerModule, BlockPos pos, Minecraft mc, LocalPlayer player) {
        return () -> { AppleFarmerModule.writeValue18(appleFarmerModule, pos, mc, player); };
    }

    public static Runnable makeReturn585(AppleFarmerModule appleFarmerModule, Minecraft mc, LocalPlayer player, BlockPos pos) {
        return () -> { AppleFarmerModule.writeValue19(appleFarmerModule, mc, player, pos); };
    }

    public static Predicate<Slot> makeReturn586(Set set, AppleFarmerModule.Discard discard) {
        return (_p0) -> AppleFarmerModule.readValue45(set, discard, (Slot)_p0);
    }

    public static Runnable makeReturn587(Slot slot, Set set, AppleFarmerModule.Discard discard, LocalPlayer player) {
        return () -> { AppleFarmerModule.writeValue20(slot, set, discard, player); };
    }

    public static Predicate<ItemEntity> makeReturn589(int i, AppleFarmerModule.Discard discard) {
        return (_p0) -> AppleFarmerModule.readValue46(i, discard, (ItemEntity)_p0);
    }

    public static Predicate<AABB> makeReturn590(ClientLevel level) {
        return (_p0) -> AppleFarmerModule.readValue47(level, (AABB)_p0);
    }

    public static Predicate<AbstractClientPlayer> makeReturn591(LocalPlayer player) {
        return (_p0) -> AppleFarmerModule.readValue48(player, (AbstractClientPlayer)_p0);
    }

    public static Predicate<Vec3> makeReturn592(Vec3 vec) {
        return (_p0) -> AppleFarmerModule.readValue50(vec, (Vec3)_p0);
    }

    public static ToDoubleFunction makeReturn593(Vec3 vec) {
        return (_p0) -> AppleFarmerModule.readValue51(vec, (Vec3)_p0);
    }

    public static Runnable makeReturn594(AppleFarmerModule appleFarmerModule, LocalPlayer player, Slot slot, Minecraft mc) {
        return () -> { AppleFarmerModule.writeValue22(appleFarmerModule, player, slot, mc); };
    }

    public static Predicate<BlockPos> makeReturn596(Vec3 vec, double d) {
        return (_p0) -> AppleFarmerModule.readValue53(vec, d, (BlockPos)_p0);
    }

    public static Runnable makeReturn597(LocalPlayer player, Slot slot, Runnable task) {
        return () -> { AppleFarmerModule.writeValue23(player, slot, task); };
    }

    public static Runnable makeReturn598(AppleFarmerModule appleFarmerModule, LocalPlayer player, Slot slot, Minecraft mc) {
        return () -> { AppleFarmerModule.writeValue24(appleFarmerModule, player, slot, mc); };
    }

    public static Runnable makeReturn599(AppleFarmerModule appleFarmerModule, Minecraft mc, LocalPlayer player, ClientLevel level) {
        return () -> { AppleFarmerModule.writeValue25(appleFarmerModule, mc, player, level); };
    }

    public static Predicate<Vec3> makeReturn600(ClientLevel level, Vec3 vec, AABB box) {
        return (_p0) -> AppleFarmerModule.readValue56(level, vec, box, (Vec3)_p0);
    }

    public static ToDoubleFunction makeReturn601(Vec3 vec) {
        return (_p0) -> AppleFarmerModule.readValue57(vec, (Vec3)_p0);
    }

    public static Predicate<Slot> makeReturn603(AbstractContainerMenu abstractContainerMenu) {
        return (_p0) -> AppleFarmerModule.readValue58(abstractContainerMenu, (Slot)_p0);
    }

    public static Predicate<Slot> makeReturn604(Set set, AppleFarmerModule.Discard discard) {
        return (_p0) -> AppleFarmerModule.readValue60(set, discard, (Slot)_p0);
    }

    public static Predicate<Slot> makeReturn605(List list) {
        return (_p0) -> AppleFarmerModule.readValue61(list, (Slot)_p0);
    }

    public static BiConsumer<RandomizableContainerBlockEntity, String> makeReturn606(
        String str, RandomizableContainerBlockEntity[] randomizableContainerBlockEntityArr, String str2, String str3
    ) {
        return (_p0, _p1) -> { AppleFarmerModule.writeValue26(str, randomizableContainerBlockEntityArr, str2, str3, (RandomizableContainerBlockEntity)_p0, (String)_p1); };
    }

    public static Predicate<ItemStack> makeReturn607(Item item) {
        return (_p0) -> AppleFarmerModule.readValue62(item, (ItemStack)_p0);
    }

    public static Predicate<ItemStack> makeReturn608(Holder holder) {
        return (_p0) -> AppleFarmerModule.readValue63(holder, (ItemStack)_p0);
    }

    public static boolean readValue31() {
        return lmb_new_0();
    }

    public static boolean readValue33() {
        return lmb_new_1();
    }

    public static boolean readValue34() {
        return lmb_new_2();
    }

    public static boolean readValue35(ItemStack stack) {
        return hasMatch14(stack);
    }

    public static boolean readValue36(ItemStack stack) {
        return hasMatch15(stack);
    }

    public static boolean readValue37(int i, int i2, BlockPos pos) {
        return lmb_forget_chunk_0(i, i2, pos);
    }

    public static boolean readValue38(ItemStack stack) {
        return lmb_plan_0(stack);
    }

    public static boolean readValue39(Slot slot) {
        return lmb_plan_1(slot);
    }

    public static boolean readValue40(ItemStack stack) {
        return lmb_plan_2(stack);
    }

    public static double readValue41(int i, Vec3 vec, double d, BlockPos pos) {
        return lmb_plan_3(i, vec, d, pos);
    }

    public static void writeValue15(AppleFarmerModule appleFarmerModule, LocalPlayer player, BlockPos pos) {
        appleFarmerModule.lmb_plan_4(player, pos);
    }

    public static double readValue43(Vec3 vec, BlockPos pos) {
        return lmb_plan_5(vec, pos);
    }

    public static void writeValue16(AppleFarmerModule appleFarmerModule, LocalPlayer player) {
        appleFarmerModule.lmb_plan_6(player);
    }

    public static void writeValue17(AppleFarmerModule appleFarmerModule, Minecraft mc, LocalPlayer player, BlockPos pos) {
        appleFarmerModule.lmb_plan_7(mc, player, pos);
    }

    public static boolean readValue44(ClientLevel level, BlockPos pos) {
        return lmb_plan_8(level, pos);
    }

    public static void writeValue18(AppleFarmerModule appleFarmerModule, BlockPos pos, Minecraft mc, LocalPlayer player) {
        appleFarmerModule.lmb_plan_9(pos, mc, player);
    }

    public static void writeValue19(AppleFarmerModule appleFarmerModule, Minecraft mc, LocalPlayer player, BlockPos pos) {
        appleFarmerModule.lmb_plan_10(mc, player, pos);
    }

    public static boolean readValue45(Set set, AppleFarmerModule.Discard discard, Slot slot) {
        return lmb_discard_junk_0(set, discard, slot);
    }

    public static void writeValue20(Slot slot, Set set, AppleFarmerModule.Discard discard, LocalPlayer player) {
        lmb_discard_junk_1(slot, set, discard, player);
    }

    public static boolean readValue46(int i, AppleFarmerModule.Discard discard, ItemEntity itemEntity) {
        return lmb_watch_junk_0(i, discard, itemEntity);
    }

    public static boolean readValue47(ClientLevel level, AABB box) {
        return lmb_junk_aim_0(level, box);
    }

    public static boolean readValue48(LocalPlayer player, AbstractClientPlayer abstractClientPlayer) {
        return lmb_junk_aim_1(player, abstractClientPlayer);
    }

    public static Vec3 readValue49(AbstractClientPlayer abstractClientPlayer) {
        return lmb_junk_aim_2(abstractClientPlayer);
    }

    public static boolean readValue50(Vec3 vec, Vec3 vec2) {
        return lmb_junk_aim_3(vec, vec2);
    }

    public static double readValue51(Vec3 vec, Vec3 vec2) {
        return lmb_junk_aim_4(vec, vec2);
    }

    public static void writeValue22(AppleFarmerModule appleFarmerModule, LocalPlayer player, Slot slot, Minecraft mc) {
        appleFarmerModule.lmb_consume_0(player, slot, mc);
    }

    public static boolean readValue52(BlockPos pos) {
        return lmb_select_0(pos);
    }

    public static boolean readValue53(Vec3 vec, double d, BlockPos pos) {
        return lmb_select_1(vec, d, pos);
    }

    public static boolean readValue54(BlockPos pos) {
        return lmb_select_2(pos);
    }

    public static void writeValue23(LocalPlayer player, Slot slot, Runnable task) {
        lmb_act_0(player, slot, task);
    }

    public static boolean readValue55(ItemStack stack) {
        return lmb_ensure_tool_0(stack);
    }

    public static void writeValue24(AppleFarmerModule appleFarmerModule, LocalPlayer player, Slot slot, Minecraft mc) {
        appleFarmerModule.lmb_ensure_tool_1(player, slot, mc);
    }

    public static void writeValue25(AppleFarmerModule appleFarmerModule, Minecraft mc, LocalPlayer player, ClientLevel level) {
        appleFarmerModule.lmb_visit_0(mc, player, level);
    }

    public static boolean readValue56(ClientLevel level, Vec3 vec, AABB box, Vec3 vec2) {
        return lmb_chest_point_0(level, vec, box, vec2);
    }

    public static double readValue57(Vec3 vec, Vec3 vec2) {
        return lmb_chest_point_1(vec, vec2);
    }

    public static boolean readValue58(AbstractContainerMenu abstractContainerMenu, Slot slot) {
        return lmb_deposit_slot_0(abstractContainerMenu, slot);
    }

    public static int readValue59(Slot slot) {
        return lmb_deposit_slot_1(slot);
    }

    public static boolean readValue60(Set set, AppleFarmerModule.Discard discard, Slot slot) {
        return lmb_loot_slots_0(set, discard, slot);
    }

    public static boolean readValue61(List list, Slot slot) {
        return lmb_supplies_held_0(list, slot);
    }

    public static void writeValue26(
        String str, RandomizableContainerBlockEntity[] randomizableContainerBlockEntityArr, String str2, String str3, RandomizableContainerBlockEntity randomizableContainerBlockEntity, String str4
    ) {
        lmb_find_containers_0(str, randomizableContainerBlockEntityArr, str2, str3, randomizableContainerBlockEntity, str4);
    }

    public static boolean readValue62(Item item, ItemStack stack) {
        return lmb_slot_of_0(item, stack);
    }

    public static boolean readValue63(Holder holder, ItemStack stack) {
        return lmb_potion_slot_0(holder, stack);
    }

    public static boolean readValue64(ItemStack stack) {
        return lmb_ensure_tool_2(stack);
    }

    public static boolean readValue65(ItemStack stack) {
        return lmb_act_1(stack);
    }

    static {
        int[] obj = new int[]{6, 12};
        countArray29 = obj;
        int[] ints = new int[]{2, 5};
        countArray30 = ints;
        int[] ints2 = new int[]{4, 10};
        countArray31 = ints2;
        Block[] blockArr = new Block[18];
        Block block = Blocks.OAK_LOG;
        blockArr[0] = block;
        Block block2 = Blocks.SPRUCE_LOG;
        blockArr[1] = block2;
        Block block3 = Blocks.BIRCH_LOG;
        blockArr[2] = block3;
        Block block4 = Blocks.JUNGLE_LOG;
        blockArr[3] = block4;
        Block block5 = Blocks.ACACIA_LOG;
        blockArr[4] = block5;
        Block block6 = Blocks.DARK_OAK_LOG;
        blockArr[5] = block6;
        Block block7 = Blocks.MANGROVE_LOG;
        blockArr[6] = block7;
        Block block8 = Blocks.CHERRY_LOG;
        blockArr[7] = block8;
        Block block9 = Blocks.PALE_OAK_LOG;
        blockArr[8] = block9;
        Block block10 = Blocks.STRIPPED_OAK_LOG;
        blockArr[9] = block10;
        Block block11 = Blocks.STRIPPED_SPRUCE_LOG;
        blockArr[10] = block11;
        Block block12 = Blocks.STRIPPED_BIRCH_LOG;
        blockArr[11] = block12;
        Block block13 = Blocks.STRIPPED_JUNGLE_LOG;
        blockArr[12] = block13;
        Block block14 = Blocks.STRIPPED_ACACIA_LOG;
        blockArr[13] = block14;
        Block block15 = Blocks.STRIPPED_DARK_OAK_LOG;
        blockArr[14] = block15;
        Block block16 = Blocks.STRIPPED_MANGROVE_LOG;
        blockArr[15] = block16;
        Block block17 = Blocks.STRIPPED_CHERRY_LOG;
        blockArr[16] = block17;
        Block block18 = Blocks.STRIPPED_PALE_OAK_LOG;
        blockArr[17] = block18;
        List list = List.of(blockArr);
        state246 = list;
        Item item = Items.WOODEN_AXE;
        Item item2 = Items.STONE_AXE;
        Item item3 = Items.COPPER_AXE;
        Item item4 = Items.IRON_AXE;
        Item item5 = Items.GOLDEN_AXE;
        Item item6 = Items.DIAMOND_AXE;
        Item item7 = Items.NETHERITE_AXE;
        List list2 = List.of(item, item2, item3, item4, item5, item6, item7);
        state247 = list2;
        Item item8 = Items.WOODEN_HOE;
        Item item9 = Items.STONE_HOE;
        Item item10 = Items.COPPER_HOE;
        Item item11 = Items.IRON_HOE;
        Item item12 = Items.GOLDEN_HOE;
        Item item13 = Items.DIAMOND_HOE;
        Item item14 = Items.NETHERITE_HOE;
        List list3 = List.of(item8, item9, item10, item11, item12, item13, item14);
        state248 = list3;
        float[] floats = new float[5];
        float f = -10.0F;
        floats[0] = f;
        float f2 = -30.0F;
        floats[1] = f2;
        float f3 = -55.0F;
        floats[2] = f3;
        float f4 = -75.0F;
        floats[3] = f4;
        floats[4] = 20.0F;
        ratioArray89 = floats;
        double[] doubles = new double[2];
        double d = -0.08;
        doubles[0] = d;
        doubles[1] = 0.08;
        coordArray8 = doubles;
    }

    public static final class ActionQueue {
        private final List entries80;
        private int count597;
        private int count598;

        public ActionQueue() {
            this.entries80 = new ArrayList();
        }

        public boolean empty() {
            return emptyImpl(this);
        }

        public void add(Runnable task) {
            addImpl(this, task);
        }

        public void step() {
            stepImpl(this);
        }

        public void reset_if_empty() {
            reset_if_emptyImpl(this);
        }

        public void clear() {
            clearImpl(this);
        }

        private boolean lmb_step_0(AppleFarmerModule.ActionQueue.Entry var1_arg) {
            Object obj = this;
            Object obj2 = var1_arg;
            int i = ((AppleFarmerModule.ActionQueue)obj).count597;
            int i2 = AppleFarmerModule.ActionQueue.Entry.stepImpl(obj2);
            return i >= i2;
                }

        private static Predicate<AppleFarmerModule.ActionQueue.Entry> resolvePredicate144(AppleFarmerModule.ActionQueue actionQueue) {
            return makeReturn387(actionQueue);
        }

        public static void addImpl(Object instance, Object obj) {
            int obj2 = ((AppleFarmerModule.ActionQueue)instance).count598;
            boolean flag = ((AppleFarmerModule.ActionQueue)instance).entries80.isEmpty();
            byte b;
            if (flag) {
                b = 0;
            } else {
                b = 1;
            }

            int obj3 = obj2 + b;
            ((AppleFarmerModule.ActionQueue)instance).count598 = obj3;
            List list = ((AppleFarmerModule.ActionQueue)instance).entries80;
            int i = ((AppleFarmerModule.ActionQueue)instance).count598;
            AppleFarmerModule.ActionQueue.Entry entry = new AppleFarmerModule.ActionQueue.Entry(i, (Runnable)obj);
            list.add(entry);
        }

        public static void clearImpl(Object instance) {
            ((AppleFarmerModule.ActionQueue)instance).entries80.clear();
            ((AppleFarmerModule.ActionQueue)instance).count597 = 0;
            ((AppleFarmerModule.ActionQueue)instance).count598 = 0;
        }

        public static boolean emptyImpl(Object instance) {
            return ((AppleFarmerModule.ActionQueue)instance).entries80.isEmpty();
        }

        public static void reset_if_emptyImpl(Object instance) {
            if (((AppleFarmerModule.ActionQueue)instance).entries80.isEmpty()) {
                ((AppleFarmerModule.ActionQueue)instance).count597 = 0;
                ((AppleFarmerModule.ActionQueue)instance).count598 = 0;
            }
        }

        public static void stepImpl(Object instance) {
            if (!((AppleFarmerModule.ActionQueue)instance).entries80.isEmpty()) {
                Stream obj = ((AppleFarmerModule.ActionQueue)instance).entries80.stream();
                Predicate pred = resolvePredicate144((AppleFarmerModule.ActionQueue)instance);
                List list = obj.filter(pred).toList();
                ((AppleFarmerModule.ActionQueue)instance).entries80.removeAll(list);
                int i = ((AppleFarmerModule.ActionQueue)instance).count597 + 1;
                ((AppleFarmerModule.ActionQueue)instance).count597 = i;

                for (Object obj2 : list) {
                    ((Runnable)AppleFarmerModule.ActionQueue.Entry.actionImpl((AppleFarmerModule.ActionQueue.Entry)obj2)).run();
                }
            }
        }

        public static Predicate<AppleFarmerModule.ActionQueue.Entry> makeReturn387(AppleFarmerModule.ActionQueue actionQueue) {
            return new AppleFarmerModule.ActionQueue.PredicateHandler4(actionQueue);
        }

        public static boolean readValue747(AppleFarmerModule.ActionQueue actionQueue, AppleFarmerModule.ActionQueue.Entry entry) {
            return actionQueue.lmb_step_0(entry);
        }

        public record Entry(int step, Runnable action) {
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

            public int step() {
                return stepImpl(this);
            }

            public Runnable action() {
                return (Runnable)actionImpl(this);
            }

            private static String buildText15(AppleFarmerModule.ActionQueue.Entry entry) {
                return RecordSupport.toString(entry, AppleFarmerModule.ActionQueue.Entry.class, "step;action", "1:step\n1:action");
            }

            private static int calcNum271(AppleFarmerModule.ActionQueue.Entry entry) {
                return RecordSupport.hashCode(entry, AppleFarmerModule.ActionQueue.Entry.class, "step;action", "1:step\n1:action");
            }

            private static boolean evalCheck528(AppleFarmerModule.ActionQueue.Entry entry, Object obj) {
                return RecordSupport.equals(entry, obj, AppleFarmerModule.ActionQueue.Entry.class, "step;action", "1:step\n1:action");
            }

            public static Object actionImpl(Object instance) {
                return ((AppleFarmerModule.ActionQueue.Entry)instance).action;
            }

            public static boolean equalsImpl(Object instance, Object obj) {
                return evalCheck528((AppleFarmerModule.ActionQueue.Entry)instance, obj);
            }

            public static int hashCodeImpl(Object instance) {
                return calcNum271((AppleFarmerModule.ActionQueue.Entry)instance);
            }

            public static int stepImpl(Object instance) {
                return ((AppleFarmerModule.ActionQueue.Entry)instance).step;
            }

            public static Object toStringImpl(Object instance) {
                return buildText15((AppleFarmerModule.ActionQueue.Entry)instance);
            }
        }

        public static final class PredicateHandler4 implements Predicate {
            private final AppleFarmerModule.ActionQueue capture0;

            public PredicateHandler4(AppleFarmerModule.ActionQueue actionQueue) {
                this.capture0 = actionQueue;
            }

            @Override
            public boolean test(Object obj) {
                return AppleFarmerModule.ActionQueue.readValue747(this.capture0, (AppleFarmerModule.ActionQueue.Entry)obj);
            }
        }
    }

    public record Click(int slot, ContainerInput input) {
        public static final AppleFarmerModule.Click WAIT;
        public static final AppleFarmerModule.Click NO_ROOM;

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

        public int slot() {
            return slotImpl(this);
        }

        public ContainerInput input() {
            return (ContainerInput)inputImpl(this);
        }

        private static String buildText2(AppleFarmerModule.Click click) {
            return RecordSupport.toString(click, AppleFarmerModule.Click.class, "slot;input", "1:slot\n1:input");
        }

        private static int calcNum305(AppleFarmerModule.Click click) {
            return RecordSupport.hashCode(click, AppleFarmerModule.Click.class, "slot;input", "1:slot\n1:input");
        }

        private static boolean evalCheck532(AppleFarmerModule.Click click, Object obj) {
            return RecordSupport.equals(click, obj, AppleFarmerModule.Click.class, "slot;input", "1:slot\n1:input");
        }

        public static boolean equalsImpl(Object instance, Object obj) {
            return evalCheck532((AppleFarmerModule.Click)instance, obj);
        }

        public static int hashCodeImpl(Object instance) {
            return calcNum305((AppleFarmerModule.Click)instance);
        }

        public static Object inputImpl(Object instance) {
            return ((AppleFarmerModule.Click)instance).input;
        }

        public static int slotImpl(Object instance) {
            return ((AppleFarmerModule.Click)instance).slot;
        }

        public static Object toStringImpl(Object instance) {
            return buildText2((AppleFarmerModule.Click)instance);
        }

        static {
            AppleFarmerModule.Click obj = new AppleFarmerModule.Click(-1, (ContainerInput)null);
            WAIT = obj;
            AppleFarmerModule.Click click = new AppleFarmerModule.Click(-2, (ContainerInput)null);
            NO_ROOM = click;
        }
    }

    public record Discard(boolean sticks, boolean saplings, boolean logs) {
        public static final AppleFarmerModule.Discard NOTHING;

        public boolean takes(ItemStack stack) {
            return takesImpl(this, stack);
        }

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

        public boolean sticks() {
            return sticksImpl(this);
        }

        public boolean saplings() {
            return saplingsImpl(this);
        }

        public boolean logs() {
            return logsImpl(this);
        }

        private static String buildText81(AppleFarmerModule.Discard discard) {
            return RecordSupport.toString(discard, AppleFarmerModule.Discard.class, "sticks;saplings;logs", "1:sticks\n1:saplings\n1:logs");
        }

        private static int calcNum301(AppleFarmerModule.Discard discard) {
            return RecordSupport.hashCode(discard, AppleFarmerModule.Discard.class, "sticks;saplings;logs", "1:sticks\n1:saplings\n1:logs");
        }

        private static boolean evalCheck514(AppleFarmerModule.Discard discard, Object obj) {
            return RecordSupport.equals(discard, obj, AppleFarmerModule.Discard.class, "sticks;saplings;logs", "1:sticks\n1:saplings\n1:logs");
        }

        public static boolean equalsImpl(Object instance, Object obj) {
            return evalCheck514((AppleFarmerModule.Discard)instance, obj);
        }

        public static int hashCodeImpl(Object instance) {
            return calcNum301((AppleFarmerModule.Discard)instance);
        }

        public static boolean logsImpl(Object instance) {
            return ((AppleFarmerModule.Discard)instance).logs;
        }

        public static boolean saplingsImpl(Object instance) {
            return ((AppleFarmerModule.Discard)instance).saplings;
        }

        public static boolean sticksImpl(Object instance) {
            return ((AppleFarmerModule.Discard)instance).sticks;
        }

        public static boolean takesImpl(Object instance, Object obj) {
            if (((AppleFarmerModule.Discard)instance).sticks) {
                Item obj2 = Items.STICK;
                if (((ItemStack)obj).is(obj2)) {
                    return true;
                }
            }

            return ((AppleFarmerModule.Discard)instance).saplings && AppleFarmerModule.readValue1074((ItemStack)obj)
                ? true
                : ((AppleFarmerModule.Discard)instance).logs && AppleFarmerModule.readValue1078((ItemStack)obj);
        }

        public static Object toStringImpl(Object instance) {
            return buildText81((AppleFarmerModule.Discard)instance);
        }

        static {
            AppleFarmerModule.Discard obj = new AppleFarmerModule.Discard(false, false, false);
            NOTHING = obj;
        }
    }

    public enum Errand {
        DEPOSIT("для лута", List.of(), 0),
        BONES("с костями", List.of(Items.BONE_BLOCK, Items.BONE, Items.BONE_MEAL), 1),
        EXPERIENCE("с опытом", List.of(Items.EXPERIENCE_BOTTLE), 4);

        public final String label319;
        public final List entries81;
        public final int count599;

        Errand(String str, List list, int i) {
            this.label319 = str;
            this.entries81 = list;
            this.count599 = i;
        }

        public static Object resolveObject551(Object obj) {
            Enum obj2 = Enum.valueOf(AppleFarmerModule.Errand.class, (String)obj);
            return (AppleFarmerModule.Errand)obj2;
        }

        public static Object resolveObject729() {
            return (AppleFarmerModule.Errand[])values().clone();
        }

        public static Object resolveObject564() {
            AppleFarmerModule.Errand[] obj = new AppleFarmerModule.Errand[3];
            AppleFarmerModule.Errand errand = DEPOSIT;
            obj[0] = errand;
            AppleFarmerModule.Errand errand2 = BONES;
            obj[1] = errand2;
            AppleFarmerModule.Errand errand3 = EXPERIENCE;
            obj[2] = errand3;
            return obj;
        }
    }

    public record Pending(List<BlockPos> was, int due) {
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

        public List<BlockPos> was() {
            return (List<BlockPos>)wasImpl(this);
        }

        public int due() {
            return dueImpl(this);
        }

        private static String buildText118(AppleFarmerModule.Pending pending) {
            return RecordSupport.toString(pending, AppleFarmerModule.Pending.class, "was;due", "1:was\n1:due");
        }

        private static int calcNum217(AppleFarmerModule.Pending pending) {
            return RecordSupport.hashCode(pending, AppleFarmerModule.Pending.class, "was;due", "1:was\n1:due");
        }

        private static boolean evalCheck573(AppleFarmerModule.Pending pending, Object obj) {
            return RecordSupport.equals(pending, obj, AppleFarmerModule.Pending.class, "was;due", "1:was\n1:due");
        }

        public static int dueImpl(Object instance) {
            return ((AppleFarmerModule.Pending)instance).due;
        }

        public static boolean equalsImpl(Object instance, Object obj) {
            return evalCheck573((AppleFarmerModule.Pending)instance, obj);
        }

        public static int hashCodeImpl(Object instance) {
            return calcNum217((AppleFarmerModule.Pending)instance);
        }

        public static Object toStringImpl(Object instance) {
            return buildText118((AppleFarmerModule.Pending)instance);
        }

        public static Object wasImpl(Object instance) {
            return ((AppleFarmerModule.Pending)instance).was;
        }
    }

    public record Step(int slot, String problem) {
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

        public int slot() {
            return slotImpl(this);
        }

        public String problem() {
            return (String)problemImpl(this);
        }

        private static String buildText7(AppleFarmerModule.Step step) {
            return RecordSupport.toString(step, AppleFarmerModule.Step.class, "slot;problem", "1:slot\n1:problem");
        }

        private static int calcNum237(AppleFarmerModule.Step step) {
            return RecordSupport.hashCode(step, AppleFarmerModule.Step.class, "slot;problem", "1:slot\n1:problem");
        }

        private static boolean evalCheck512(AppleFarmerModule.Step step, Object obj) {
            return RecordSupport.equals(step, obj, AppleFarmerModule.Step.class, "slot;problem", "1:slot\n1:problem");
        }

        public static boolean equalsImpl(Object instance, Object obj) {
            return evalCheck512((AppleFarmerModule.Step)instance, obj);
        }

        public static int hashCodeImpl(Object instance) {
            return calcNum237((AppleFarmerModule.Step)instance);
        }

        public static Object problemImpl(Object instance) {
            return ((AppleFarmerModule.Step)instance).problem;
        }

        public static int slotImpl(Object instance) {
            return ((AppleFarmerModule.Step)instance).slot;
        }

        public static Object toStringImpl(Object instance) {
            return buildText7((AppleFarmerModule.Step)instance);
        }
    }

    public record Throw(int key, float yaw, float pitch) {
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

        public int key() {
            return keyImpl(this);
        }

        public float yaw() {
            return yawImpl(this);
        }

        public float pitch() {
            return pitchImpl(this);
        }

        private static String buildText28(AppleFarmerModule.Throw val) {
            return RecordSupport.toString(val, AppleFarmerModule.Throw.class, "key;yaw;pitch", "1:key\n1:yaw\n1:pitch");
        }

        private static int calcNum188(AppleFarmerModule.Throw val) {
            return RecordSupport.hashCode(val, AppleFarmerModule.Throw.class, "key;yaw;pitch", "1:key\n1:yaw\n1:pitch");
        }

        private static boolean evalCheck560(AppleFarmerModule.Throw val, Object obj) {
            return RecordSupport.equals(val, obj, AppleFarmerModule.Throw.class, "key;yaw;pitch", "1:key\n1:yaw\n1:pitch");
        }

        public static boolean equalsImpl(Object instance, Object obj) {
            return evalCheck560((AppleFarmerModule.Throw)instance, obj);
        }

        public static int hashCodeImpl(Object instance) {
            return calcNum188((AppleFarmerModule.Throw)instance);
        }

        public static int keyImpl(Object instance) {
            return ((AppleFarmerModule.Throw)instance).key;
        }

        public static float pitchImpl(Object instance) {
            return ((AppleFarmerModule.Throw)instance).pitch;
        }

        public static Object toStringImpl(Object instance) {
            return buildText28((AppleFarmerModule.Throw)instance);
        }

        public static float yawImpl(Object instance) {
            return ((AppleFarmerModule.Throw)instance).yaw;
        }
    }

    public enum Visit {
        NONE,
        AIMING,
        OPENING,
        INSIDE,
        CLOSING;

        public static Object resolveObject696(Object obj) {
            Enum obj2 = Enum.valueOf(AppleFarmerModule.Visit.class, (String)obj);
            return (AppleFarmerModule.Visit)obj2;
        }

        public static Object resolveObject444() {
            return (AppleFarmerModule.Visit[])values().clone();
        }

        public static Object resolveObject700() {
            AppleFarmerModule.Visit[] obj = new AppleFarmerModule.Visit[5];
            AppleFarmerModule.Visit visit = NONE;
            obj[0] = visit;
            AppleFarmerModule.Visit visit2 = AIMING;
            obj[1] = visit2;
            AppleFarmerModule.Visit visit3 = OPENING;
            obj[2] = visit3;
            AppleFarmerModule.Visit visit4 = INSIDE;
            obj[3] = visit4;
            AppleFarmerModule.Visit visit5 = CLOSING;
            obj[4] = visit5;
            return obj;
        }
    }
}
