package ru.veylance.client.module.misc;
import ru.veylance.client.util.AnarchyServerContext;
import ru.veylance.client.module.BooleanSetting;
import ru.veylance.client.module.ClientModule;
import ru.veylance.client.util.ContainerSignScanner;
import ru.veylance.client.gui.FontRenderer;
import ru.veylance.client.util.InteractionPositionCandidates;
import ru.veylance.client.util.LoadedChunkIndex;
import ru.veylance.client.module.combat.killaura.LookRotation;
import ru.veylance.client.module.ModuleCategory;
import ru.veylance.client.module.combat.killaura.MouseRotationQuantizer;
import ru.veylance.client.util.NavigationController;
import ru.veylance.client.util.NavigationCostField;
import ru.veylance.client.hud.NotificationsHudWidget;
import ru.veylance.client.util.QueuedCommandScheduler;
import ru.veylance.client.module.combat.killaura.RotationController;
import ru.veylance.client.module.SliderSetting;
import ru.veylance.client.module.StringSetting;
import ru.veylance.client.gui.WidgetDrawing;
import ru.veylance.client.gui.WorldBoxRenderer;

import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.Map.Entry;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.BooleanSupplier;
import java.util.function.Predicate;
import java.util.function.ToDoubleFunction;
import java.util.stream.Stream;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.LerpingBossEvent;
import net.minecraft.client.multiplayer.ClientChunkCache;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.DefaultedRegistry;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.NonNullList;
import net.minecraft.core.Position;
import net.minecraft.core.SectionPos;
import net.minecraft.core.Vec3i;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.protocol.game.ServerboundSelectTradePacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResult.Success;
import net.minecraft.world.InteractionResult.SwingSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.MerchantMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.component.SwingAnimation;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraft.world.phys.shapes.VoxelShape;
import ru.veylance.mixin.BossHealthOverlayAccessor;

public final class AutoVillagerModule extends ClientModule implements HudElement {
    private static final String label327 = "AutoVillager";
    private static final String label328 = "осталось времени";
    private static final String label329 = "hub";
    private static final int count676 = 100;
    private static final int count677 = 2;
    private static final int count678 = 2;
    private static final int count679 = 4;
    private static final int count680 = 20;
    private static final int count681 = 40;
    private static final int count682 = 40;
    private static final int count683 = 60;
    private static final int count684 = 100;
    private static final int count685 = 100;
    private static final int count686 = 3;
    private static final int count687 = 3;
    private static final int count688 = 3;
    private static final int count689 = 3;
    private static final int count690 = 100;
    private static final int count691 = 100;
    private static final int count692 = 3;
    private static final int count693 = 8;
    private static final int count694 = 40;
    private static final int count695 = 100;
    private static final int count696 = 3;
    private static final int count697 = 60;
    private static final int count698 = 600;
    private static final double coord171 = 0.75;
    private static final int count699 = 4;
    private static final int count700 = 4;
    private static final int count701 = 1;
    private static final int count702 = 6000;
    private static final float ratio1279 = 30.0F;
    private static final double coord172 = 0.5;
    private static final double coord173 = 0.8;
    private static final double coord174 = 0.5;
    private static final double coord175 = 1.0;
    private static final double coord176 = 16.0;
    private static final double coord177 = 200.0;
    private static final float ratio1280 = 40.0F;
    private static final int count703 = 100;
    private static final int count704 = 14;
    private static final int count705 = 80;
    private static final int count706 = 20;
    private static final int count707 = 3;
    private static final int count708 = -1286744214;
    private static final int count709 = -1275934388;
    private static final int count710 = -1284655105;
    private final StringSetting stringSetting6;
    private final StringSetting stringSetting7;
    private final StringSetting stringSetting8;
    private final SliderSetting max_priceSetting;
    private final SliderSetting radiusSetting;
    private final SliderSetting emerald_stacksSetting;
    private final SliderSetting click_delaySetting;
    private final SliderSetting empty_roundsSetting;
    private final BooleanSetting invisibilitySetting;
    private final BooleanSetting eatSetting;
    private final BooleanSetting showhudSetting;
    private AutoVillagerModule.Stage stage4;
    private AutoVillagerModule.Goal goal1;
    private String label334;
    private long stamp186;
    private long stamp187;
    private int count711;
    private Object state274;
    private Object state275;
    private Object state276;
    private Object state277;
    private int count712;
    private Object state278;
    private Object state279;
    private Object state280;
    private Object state281;
    private double coord178;
    private boolean enabled219;
    private int count713;
    private int count714;
    private int count715;
    private long stamp188;
    private Object state282;
    private Object state283;
    private Object state284;
    private Object state285;
    private Object state286;
    private long stamp189;
    private int count716;
    private Object state287;
    private final float[] ratioArray91;
    private int count717;
    private int count718;
    private long stamp190;
    private int count719;
    private int count720;
    private int count721;
    private boolean enabled220;
    private final Set tracked23;
    private final Map table76;
    private int count722;
    private boolean enabled221;
    private int count723;
    private int count724;
    private int count725;
    private int count726;
    private int count727;
    private boolean enabled222;
    private boolean enabled223;
    private boolean enabled224;
    private int count728;
    private int count729;
    private int count730;
    private long stamp191;
    private long stamp192;
    private boolean enabled225;
    private int count731;
    private int count732;
    private int count733;
    private Object state288;
    private Object state289;
    private Set tracked24;

    public AutoVillagerModule() {
        super("autovillager", "AutoVillager", ModuleCategory.MISC, "hud-box", 0.0F, false);
        this.stringSetting6 = (StringSetting)this.addSetting(new StringSetting("emerald_label", "Табличка сундука с изумрудами", "изумруды").setMaxLength(32));
        this.stringSetting7 = (StringSetting)this.addSetting(new StringSetting("goods_label", "Табличка сундука для покупок", "золото").setMaxLength(32));
        this.stringSetting8 = (StringSetting)this.addSetting(
            new StringSetting("goods", "Что покупать (id через запятую)", "gold_ingot, gold_block, gold_nugget").setMaxLength(256)
        );
        this.max_priceSetting = (SliderSetting)this.addSetting(new SliderSetting("max_price", "Макс. цена сделки, изумрудов", 1, 64, 1, 64, ""));
        this.radiusSetting = (SliderSetting)this.addSetting(new SliderSetting("radius", "Радиус поиска жителей", 4, 64, 1, 32, "blocks"));
        this.emerald_stacksSetting = (SliderSetting)this.addSetting(new SliderSetting("emerald_stacks", "Брать изумрудов, стаков", 1, 27, 1, 8, ""));
        this.click_delaySetting = (SliderSetting)this.addSetting(new SliderSetting("click_delay", "Задержка кликов", 1, 10, 1, 3, "ticks"));
        this.empty_roundsSetting = (SliderSetting)this.addSetting(
            new SliderSetting("empty_rounds", "Стоп после кругов без покупок (0 — нет)", 0, 50, 1, 10, "")
        );
        this.invisibilitySetting = (BooleanSetting)this.addSetting(new BooleanSetting("invisibility", "Пить зелья невидимости", true));
        this.eatSetting = (BooleanSetting)this.addSetting(new BooleanSetting("eat", "Есть при голоде", true));
        this.showhudSetting = (BooleanSetting)this.addSetting(new BooleanSetting("showhud", "Информация на экране", true));
        this.stage4 = AutoVillagerModule.Stage.START;
        this.goal1 = AutoVillagerModule.Goal.NONE;
        this.label334 = "Выключено";
        this.count712 = -1;
        this.count716 = -1;
        this.ratioArray91 = new float[1];
        this.count718 = -1;
        this.count719 = -1;
        this.tracked23 = new HashSet();
        this.table76 = new HashMap();
        this.stamp192 = -1L;
        Set set = Set.of();
        this.tracked24 = set;
        StringSetting stringSetting = this.stringSetting6;
        BooleanSupplier booleanSupplier = resolveBooleanSupplier34();
        stringSetting.setVisibility(booleanSupplier);
        StringSetting stringSetting2 = this.stringSetting7;
        BooleanSupplier booleanSupplier2 = resolveBooleanSupplier17();
        stringSetting2.setVisibility(booleanSupplier2);
        StringSetting stringSetting3 = this.stringSetting8;
        BooleanSupplier booleanSupplier3 = resolveBooleanSupplier74();
        stringSetting3.setVisibility(booleanSupplier3);
    }

    @Override
    public boolean isStatePersistent() {
        Object instance = this;
        return false;
        }

    @Override
    protected void onEnable() {
        Object instance = this;
        execStep782(instance);
        ((AutoVillagerModule)instance).label334 = "Начинаю";
        }

    @Override
    protected void onDisable() {
        onDisableImpl(this);
    }

    @Override
    public void tick(Minecraft mc) {
        tickImpl(this, mc);
    }

    public static BlockPos pick_stand(Map map, ToDoubleFunction toDoubleFunction) {
        return (BlockPos)pick_standImpl(map, toDoubleFunction);
    }

    public static int pick_offer(List list, Predicate pred, int i) {
        return pick_offerImpl(list, pred, i);
    }

    public static boolean any_offer(List list, Predicate pred) {
        return any_offerImpl(list, pred);
    }

    public static int emerald_price(MerchantOffer merchantOffer) {
        return emerald_priceImpl(merchantOffer);
    }

    public static int batch(MerchantOffer merchantOffer, int i) {
        return batchImpl(merchantOffer, i);
    }

    private static boolean emerald(ItemStack stack) {
        return emeraldImpl(stack);
    }

    private boolean wanted(ItemStack stack) {
        return wantedImpl(this, stack);
    }

    public static Set parse_ids(String str) {
        return (Set)parse_idsImpl(str);
    }

    public static int room_for(List list, ItemStack stack) {
        return room_forImpl(list, stack);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
        extractRenderStateImpl(this, graphics, deltaTracker);
    }

    public void submit(LevelRenderContext levelRenderContext) {
        submitImpl(this, levelRenderContext);
    }

    private static void lmb_find_chests_0(Vec3 var0_arg, double d, String var3_arg, double[] var4_arg, BlockPos[] var5_arg, String var6_arg, RandomizableContainerBlockEntity var7_arg, String var8_arg) {
        Object obj = var0_arg;
        Object obj2 = var3_arg;
        Object obj3 = var4_arg;
        Object obj4 = var5_arg;
        Object obj5 = var6_arg;
        Object obj6 = var7_arg;
        Object obj7 = var8_arg;
        String str = ((String)obj7).strip();
        double d2 = Vec3.atCenterOf(((RandomizableContainerBlockEntity)obj6).getBlockPos()).distanceTo((Vec3)obj);
        if (!str.isEmpty()) {
            int obj8 = d2 != d ? (!Double.isNaN(d2) && !Double.isNaN(d) ? Double.compare(d2, d) : -1) : 0;
            if (obj8 <= 0) {
                if (str.equals(obj2)) {
                    double obj9 = ((double[])obj3)[0];
                    int i = d2 != obj9 ? (!Double.isNaN(d2) && !Double.isNaN(obj9) ? Double.compare(d2, obj9) : 1) : 0;
                    if (i < 0) {
                        BlockPos blockPos = ((RandomizableContainerBlockEntity)obj6).getBlockPos();
                        ((Object[])obj4)[0] = blockPos;
                        ((double[])obj3)[0] = d2;
                    }
                }

                if (str.equals(obj5)) {
                    double obj10 = ((double[])obj3)[1];
                    int i2 = d2 != obj10 ? (!Double.isNaN(d2) && !Double.isNaN(obj10) ? Double.compare(d2, obj10) : 1) : 0;
                    if (i2 < 0) {
                        BlockPos blockPos2 = ((RandomizableContainerBlockEntity)obj6).getBlockPos();
                        ((Object[])obj4)[1] = blockPos2;
                        ((double[])obj3)[1] = d2;
                    }
                }

                return;
            }
        }
        }

    private static double lmb_chest_point_0(Level var0_arg, Vec3 var1_arg, BlockPos var2_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        Object obj3 = var2_arg;
        return ((AABB)resolveObject194(obj, obj3)).distanceToSqr((Vec3)obj2);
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

    private static BooleanSupplier resolveBooleanSupplier34() {
        return ((BooleanSupplier)(() -> AutoVillagerModule.readValue577()));
    }

    private static BooleanSupplier resolveBooleanSupplier17() {
        return ((BooleanSupplier)(() -> AutoVillagerModule.readValue578()));
    }

    private static BooleanSupplier resolveBooleanSupplier74() {
        return ((BooleanSupplier)(() -> AutoVillagerModule.readValue579()));
    }

    private static Predicate<ItemStack> resolvePredicate122() {
        return ((Predicate)((_p0) -> AutoVillagerModule.readValue580((ItemStack)_p0)));
    }

    private static Predicate<ItemStack> resolvePredicate222(AutoVillagerModule autoVillagerModule) {
        return makeReturn311(autoVillagerModule);
    }

    private static ToDoubleFunction resolveToDoubleFunction10(NavigationCostField navigationCostField) {
        return makeReturn312(navigationCostField);
    }

    private static BiFunction<Integer, Integer, Integer> resolveBiFunction6() {
        return ((BiFunction)((_p0, _p1) -> new Integer(Integer.sum(((Integer)_p0).intValue(), ((Integer)_p1).intValue()))));
    }

    private static ToDoubleFunction resolveToDoubleFunction24(Level level, Vec3 vec) {
        return makeReturn313(level, vec);
    }

    private static Predicate<ItemStack> resolvePredicate(AutoVillagerModule autoVillagerModule) {
        return makeReturn314(autoVillagerModule);
    }

    private static Predicate<ItemStack> resolvePredicate45() {
        return ((Predicate)((_p0) -> AutoVillagerModule.readValue580((ItemStack)_p0)));
    }

    private static Predicate<ItemStack> resolvePredicate61() {
        return ((Predicate)((_p0) -> AutoVillagerModule.readValue580((ItemStack)_p0)));
    }

    private static BiConsumer<RandomizableContainerBlockEntity, String> resolveBiConsumer15(Vec3 vec, double d, String str, double[] doubles, BlockPos[] pos, String str2) {
        return makeReturn315(vec, d, str, doubles, pos, str2);
    }

    private static Predicate<ItemStack> resolvePredicate216(AutoVillagerModule autoVillagerModule) {
        return makeReturn316(autoVillagerModule);
    }

    private static Predicate<ItemStack> resolvePredicate188(AutoVillagerModule autoVillagerModule) {
        return makeReturn317(autoVillagerModule);
    }

    private static Predicate<ItemStack> resolvePredicate83() {
        return ((Predicate)((_p0) -> AutoVillagerModule.readValue580((ItemStack)_p0)));
    }

    private static Predicate<ItemStack> resolvePredicate62() {
        return ((Predicate)((_p0) -> AppleFarmerModule.invisibility_drink((ItemStack)_p0)));
    }

    public static boolean any_offerImpl(Object obj, Object obj2) {
        Object obj3 = obj2;

        for (Object obj4 : (List)obj) {
            MerchantOffer obj5 = (MerchantOffer)obj4;
            if (emerald_priceImpl(obj5) > 0) {
                ItemStack result = obj5.getResult();
                if (((Predicate)obj3).test(result)) {
                    return true;
                }
            }
        }

        return false;
    }

    public static int batchImpl(Object obj, int i) {
        int emerald_priceResult = emerald_priceImpl(obj);
        if (emerald_priceResult <= 0) {
            return 0;
        }

        int maxStackSize = ((MerchantOffer)obj).getCostA().getMaxStackSize();
        int count = ((MerchantOffer)obj).getCostA().getCount();
        int i2 = Math.max(1, count);
        int i3 = maxStackSize / i2;
        int maxUses = ((MerchantOffer)obj).getMaxUses();
        int uses = ((MerchantOffer)obj).getUses();
        int i4 = maxUses - uses;
        int i5 = Math.max(0, i4);
        int i6 = i / emerald_priceResult;
        int i7 = Math.min(i3, i6);
        int i8 = Math.min(i5, i7);
        return Math.max(0, i8);
    }

    public static boolean emeraldImpl(Object obj) {
        Item emerald = Items.EMERALD;
        return ((ItemStack)obj).is(emerald);
    }

    public static int emerald_priceImpl(Object obj) {
        ItemStack costA = ((MerchantOffer)obj).getCostA();
        ItemStack costB = ((MerchantOffer)obj).getCostB();
        if (emeraldImpl(costA)) {
            if (!costB.isEmpty() && !emeraldImpl(costB)) {
                return -1;
            }

            int count = costA.getCount();
            int count2 = costB.getCount();
            return count + count2;
        } else {
            return -1;
        }
    }

    public static void extractRenderStateImpl(Object instance, Object obj, Object obj2) {
        Minecraft minecraft = Minecraft.getInstance();
        if (((AutoVillagerModule)instance).isEnabled() && minecraft.player != null && !minecraft.gui.hud.isHidden()) {
            Object showhudValue = ((AutoVillagerModule)instance).showhudSetting.getValue();
            if ((Boolean)showhudValue) {
                FontRenderer.Face obj3 = WidgetDrawing.face24;
                int i = WidgetDrawing.accent();
                WidgetDrawing.text((GuiGraphicsExtractor)obj, obj3, "AutoVillager", 6.0F, 10.0F, 10.0F, i);
                FontRenderer.Face face = WidgetDrawing.face23;
                String str = ((AutoVillagerModule)instance).label334;
                int i2 = WidgetDrawing.white(0.9F);
                WidgetDrawing.text((GuiGraphicsExtractor)obj, face, str, 6.0F, 22.0F, 10.0F, i2);
                FontRenderer.Face face2 = WidgetDrawing.face23;
                int i3 = ((AutoVillagerModule)instance).count727;
                int i4 = ((AutoVillagerModule)instance).count725 + 1;
                int i5 = ((AutoVillagerModule)instance).tracked23.size();
                String str2 = ("Куплено: " + i3 + " · Круг: " + i4 + " · Пройдено жителей: " + i5);
                int i6 = WidgetDrawing.white(0.9F);
                WidgetDrawing.text((GuiGraphicsExtractor)obj, face2, str2, 6.0F, 34.0F, 10.0F, i6);
                return;
            }
        }
    }

    public static void onDisableImpl(Object instance) {
        NavigationController.releasePathImpl(NavigationController.get(), instance);
        execStep636(instance);
        LocalPlayer player = Minecraft.getInstance().player;
        if (player != null && ((AutoVillagerModule)instance).count718 > 0) {
            int containerId = player.containerMenu.containerId;
            int i = ((AutoVillagerModule)instance).count718;
            if (containerId == i) {
                player.closeContainer();
            }
        }

        execStep782(instance);
        ((AutoVillagerModule)instance).label334 = "Выключено";
    }

    public static Object parse_idsImpl(Object obj) {
        LinkedHashSet linkedHashSet = new LinkedHashSet();
        Locale root = Locale.ROOT;
        String[] strings = ((String)obj).toLowerCase(root).split("[,;\\s]+");
        int length = Array.getLength(strings);

        for (int i = 0; i < length; i++) {
            String obj2 = strings[i].strip();
            if (!obj2.isEmpty()) {
                if (!obj2.contains(":")) {
                    obj2 = ("minecraft:" + obj2);
                }

                linkedHashSet.add(obj2);
            }
        }

        return linkedHashSet;

    }

    public static int pick_offerImpl(Object obj, Object obj2, int i) {
        Object obj3 = obj;
        Object obj4 = obj2;
        int i2 = i;
        int i3 = 0;

        while (true) {
            int obj5 = ((List)obj3).size();
            if (i3 >= obj5) {
                return -1;
            }

            Object obj6 = ((List)obj3).get(i3);
            MerchantOffer merchantOffer = (MerchantOffer)obj6;
            int emerald_priceResult = emerald_priceImpl(merchantOffer);
            if (emerald_priceResult > 0 && emerald_priceResult <= i2 && !merchantOffer.isOutOfStock()) {
                ItemStack result = merchantOffer.getResult();
                if (((Predicate)obj4).test(result)) {
                    return i3;
                }
            }

            i3++;
        }
    }

    public static Object pick_standImpl(Object obj, Object obj2) {
        Object obj3 = obj2;
        BlockPos pos = null;
        double maxValue = Double.MAX_VALUE;

        for (Object obj4 : ((Map)obj).entrySet()) {
            Entry obj5 = (Entry)obj4;
            Object key = obj5.getKey();
            BlockPos pos2 = (BlockPos)key;
            double d = ((ToDoubleFunction)obj3).applyAsDouble(pos2);
            if (!Double.isNaN(d)) {
                Object obj6 = obj5.getValue();
                double d2 = ((Float)obj6).floatValue();
                double d3 = d + d2;
                int i = d3 != maxValue ? (!Double.isNaN(d3) && !Double.isNaN(maxValue) ? Double.compare(d3, maxValue) : 1) : 0;
                if (i < 0) {
                    maxValue = d3;
                    Object key2 = obj5.getKey();
                    pos = (BlockPos)key2;
                }
            }
        }

        return pos;
    }

    public static int room_forImpl(Object obj, Object obj2) {
        Object obj3 = obj2;
        int i = 0;

        for (Object obj4 : (List)obj) {
            ItemStack obj5 = (ItemStack)obj4;
            if (obj5.isEmpty()) {
                int maxStackSize = ((ItemStack)obj3).getMaxStackSize();
                i += maxStackSize;
            } else if (ItemStack.isSameItemSameComponents(obj5, (ItemStack)obj3)) {
                int maxStackSize2 = obj5.getMaxStackSize();
                int count = obj5.getCount();
                int i2 = maxStackSize2 - count;
                int i3 = Math.max(0, i2);
                i += i3;
            }
        }

        return i;
    }

    public static void submitImpl(Object instance, Object obj) {
        ClientLevel level = Minecraft.getInstance().level;
        if (((AutoVillagerModule)instance).isEnabled() && level != null) {
            Object obj2 = ((AutoVillagerModule)instance).state276;
            if (level == obj2) {
                Object obj3 = ((AutoVillagerModule)instance).state278;
                execStep100(obj, level, obj3, -1286744214);
                Object obj4 = ((AutoVillagerModule)instance).state279;
                execStep100(obj, level, obj4, -1275934388);
                AutoVillagerModule.Goal goal = ((AutoVillagerModule)instance).goal1;
                AutoVillagerModule.Goal villager = AutoVillagerModule.Goal.VILLAGER;
                if (goal == villager) {
                    int obj5 = ((AutoVillagerModule)instance).count716;
                    Entity entity = level.getEntity(obj5);
                    boolean flag = entity instanceof Villager;
                    if (flag) {
                        AABB obj6 = ((Villager)entity).getBoundingBox().inflate(0.05);
                        WorldBoxRenderer.submit((LevelRenderContext)obj, obj6, -1284655105, 1.0F, 0.1F);
                    }
                }

                return;
            }
        }
    }

    public static void tickImpl(Object instance, Object obj) {
        LocalPlayer player = ((Minecraft)obj).player;
        if (((AutoVillagerModule)instance).isEnabled() && player != null && ((Minecraft)obj).level != null && ((Minecraft)obj).gameMode != null) {
            long obj2 = ((AutoVillagerModule)instance).stamp186 + 1L;
            ((AutoVillagerModule)instance).stamp186 = obj2;
            if (((AutoVillagerModule)instance).count711 > 0) {
                int obj3 = ((AutoVillagerModule)instance).count711 - 1;
                ((AutoVillagerModule)instance).count711 = obj3;
            }

            if (!player.isAlive()) {
                execStep54(instance, "Игрок умер — остановлен");
            } else if (evalCheck165(obj)) {
                execStep54(instance, "Вызван на проверку — остановлен");
            } else if (((Minecraft)obj).gui.screen() != null
                || !((Minecraft)obj).options.keyUp.isDown()
                    && !((Minecraft)obj).options.keyDown.isDown()
                    && !((Minecraft)obj).options.keyLeft.isDown()
                    && !((Minecraft)obj).options.keyRight.isDown()) {
                AutoVillagerModule.Stage obj4 = ((AutoVillagerModule)instance).stage4;
                AutoVillagerModule.Stage start = AutoVillagerModule.Stage.START;
                if (obj4 != start) {
                    AutoVillagerModule.Stage obj5 = ((AutoVillagerModule)instance).stage4;
                    AutoVillagerModule.Stage leave = AutoVillagerModule.Stage.LEAVE;
                    if (obj5 != leave) {
                        AutoVillagerModule.Stage obj6 = ((AutoVillagerModule)instance).stage4;
                        AutoVillagerModule.Stage hub = AutoVillagerModule.Stage.HUB;
                        if (obj6 != hub) {
                            AutoVillagerModule.Stage obj7 = ((AutoVillagerModule)instance).stage4;
                            AutoVillagerModule.Stage rejoin = AutoVillagerModule.Stage.REJOIN;
                            if (obj7 != rejoin) {
                                ClientLevel level = ((Minecraft)obj).level;
                                Object obj8 = ((AutoVillagerModule)instance).state276;
                                if (level != obj8) {
                                    execStep802(instance, obj, player);
                                    return;
                                }
                            }
                        }
                    }
                }

                if (!evalCheck106(instance, obj, player)) {
                    int obj9 = ((AutoVillagerModule)instance).stage4.ordinal();
                    switch (obj9) {
                        case 0:
                            execStep181(instance, obj, player);
                            break;
                        case 1:
                            execStep908(instance, obj, player);
                            break;
                        case 2:
                            execStep338(instance, obj, player);
                            break;
                        case 3:
                            execStep535(instance, obj, player);
                            break;
                        case 4:
                            execStep487(instance, player);
                            break;
                        case 5:
                            execStep193(instance, obj, player);
                            break;
                        case 6:
                            execStep928(instance, obj, player);
                            break;
                        case 7:
                            execStep719(instance, obj, player);
                            break;
                        case 8:
                            execStep518(instance);
                            break;
                        case 9:
                            execStep749(instance, obj, player);
                    }
                }
            } else {
                execStep54(instance, "Остановлен: нажата клавиша движения");
            }
        }
    }

    public static boolean wantedImpl(Object instance, Object obj) {
        if (((ItemStack)obj).isEmpty()) {
            return false;
        }

        Object obj2 = resolveObject396(instance);
        DefaultedRegistry item = BuiltInRegistries.ITEM;
        Item item2 = ((ItemStack)obj).getItem();
        String str = item.getKey(item2).toString();
        return ((Set)obj2).contains(str);
    }

    public static void execStep54(Object obj, Object obj2) {
        NotificationsHudWidget.icon("AutoVillager", (String)obj2, "", -39296, "spark");
        ((AutoVillagerModule)obj).setEnabled(false);
        ((AutoVillagerModule)obj).label334 = (String)obj2;
    }

    public static void execStep100(Object obj, Object obj2, Object obj3, int i) {
        if (obj3 != null) {
            BlockEntity blockEntity = ((ClientLevel)obj2).getBlockEntity((BlockPos)obj3);
            boolean flag = blockEntity instanceof RandomizableContainerBlockEntity;
            if (flag) {
                RandomizableContainerBlockEntity obj4 = (RandomizableContainerBlockEntity)blockEntity;
                AABB box = ContainerSignScanner.containerBounds((Level)obj2, obj4).inflate(5.0E-4);
                WorldBoxRenderer.submit((LevelRenderContext)obj, box, i, 1.0F, 0.1F);
            }
        }
    }

    public static void execStep181(Object obj, Object obj2, Object obj3) {
        ((AutoVillagerModule)obj).label334 = "Осматриваюсь";
        if (Long.compare(calcNum34(obj), 20L) >= 0) {
            int obj4 = AnarchyServerContext.anarchy();
            ((AutoVillagerModule)obj).count712 = obj4;
            if (((AutoVillagerModule)obj).count712 <= 0 && Long.compare(calcNum34(obj), 120L) < 0) {
                ((AutoVillagerModule)obj).label334 = "Ищу номер анархии";
                return;
            }

            ClientLevel level = ((Minecraft)obj2).level;
            ((AutoVillagerModule)obj).state276 = level;
            ResourceKey resourceKey = ((ClientLevel)((AutoVillagerModule)obj).state276).dimension();
            ((AutoVillagerModule)obj).state275 = resourceKey;
            Vec3 vec = ((LocalPlayer)obj3).position();
            ((AutoVillagerModule)obj).state274 = vec;
            if (((Set)resolveObject396(obj)).isEmpty()) {
                execStep54(obj, "Не задано, что покупать");
            } else {
                Object obj5 = ((AutoVillagerModule)obj).stringSetting6.getValue();
                if (!((String)resolveObject469((String)obj5)).isEmpty()) {
                    Object obj6 = ((AutoVillagerModule)obj).stringSetting7.getValue();
                    if (!((String)resolveObject469((String)obj6)).isEmpty()) {
                        execStep741(obj, obj3);
                        if (((AutoVillagerModule)obj).state278 == null) {
                            Object obj7 = ((AutoVillagerModule)obj).stringSetting6.getValue();
                            String str = ((String)obj7).strip();
                            String str2 = ("Рядом нет сундука с табличкой «" + str + "»");
                            execStep54(obj, str2);
                            return;
                        }

                        if (((AutoVillagerModule)obj).state279 == null) {
                            Object obj8 = ((AutoVillagerModule)obj).stringSetting7.getValue();
                            String str3 = ((String)obj8).strip();
                            String str4 = ("Рядом нет сундука с табличкой «" + str3 + "»");
                            execStep54(obj, str4);
                            return;
                        }

                        if (((AutoVillagerModule)obj).count712 <= 0) {
                            execStep54(obj, "Номер анархии не найден ни в скорборде, ни в табе — без него не вернуться после /hub");
                            return;
                        }

                        execStep824(obj);
                        AutoVillagerModule.Stage plan = AutoVillagerModule.Stage.PLAN;
                        execStep136(obj, plan);
                        return;
                    }
                }

                execStep54(obj, "Не заданы надписи табличек");
            }
        }
    }

    public static void execStep193(Object obj, Object obj2, Object obj3) {
        Object obj4 = obj;
        AbstractContainerMenu containerMenu = ((LocalPlayer)obj3).containerMenu;
        InventoryMenu inventoryMenu = ((LocalPlayer)obj3).inventoryMenu;
        if (containerMenu != inventoryMenu) {
            int containerId = containerMenu.containerId;
            int i = ((AutoVillagerModule)obj).count718;
            if (containerId == i) {
                if (((AutoVillagerModule)obj).count711 > 0) {
                    return;
                }

                Object click_delayValue = ((AutoVillagerModule)obj).click_delaySetting.getValue();
                int i2 = (Integer)click_delayValue;
                AutoVillagerModule.Goal goal = ((AutoVillagerModule)obj).goal1;
                AutoVillagerModule.Goal deposit = AutoVillagerModule.Goal.DEPOSIT;
                if (goal == deposit) {
                    ((AutoVillagerModule)obj).label334 = "Складываю покупки";

                    for (Object obj5 : containerMenu.slots) {
                        Slot obj6 = (Slot)obj5;
                        boolean flag = obj6.container instanceof Inventory;
                        if (flag) {
                            ItemStack item = obj6.getItem();
                            if (wantedImpl(obj4, item)) {
                                Object obj7 = resolveObject424(containerMenu);
                                ItemStack item2 = obj6.getItem();
                                if (room_forImpl(obj7, item2) <= 0) {
                                    execStep260(obj4, obj3);
                                    Object obj8 = ((AutoVillagerModule)obj4).stringSetting7.getValue();
                                    String str = ((String)obj8).strip();
                                    String str2 = ("Сундук «" + str + "» заполнен");
                                    execStep54(obj4, str2);
                                    return;
                                }

                                execStep634(obj2, obj3, containerMenu, obj6);
                                ((AutoVillagerModule)obj4).count711 = i2;
                                return;
                            }
                        }
                    }

                    ((AutoVillagerModule)obj4).enabled223 = false;
                } else {
                    ((AutoVillagerModule)obj).label334 = "Беру изумруды";
                    Predicate pred = resolvePredicate45();
                    int i3 = calcNum49(obj3, pred);
                    Stream stream2 = ((List)resolveObject424(containerMenu)).stream();
                    Predicate pred2 = resolvePredicate61();
                    boolean flag2 = stream2.anyMatch(pred2);
                    if (flag2) {
                        Object emerald_stacksValue = ((AutoVillagerModule)obj).emerald_stacksSetting.getValue();
                        int i4 = (Integer)emerald_stacksValue * 64;
                        if (i3 < i4 && calcNum75(obj3) > 4) {
                            for (Object obj9 : containerMenu.slots) {
                                Slot obj10 = (Slot)obj9;
                                boolean flag3 = obj10.container instanceof Inventory;
                                if (!flag3 && emeraldImpl(obj10.getItem())) {
                                    execStep634(obj2, obj3, containerMenu, obj10);
                                    ((AutoVillagerModule)obj).count711 = i2;
                                    return;
                                }
                            }
                        }
                    }

                    int obj11 = ((AutoVillagerModule)obj).count728;
                    int i5 = Math.max(1, obj11);
                    if (i3 < i5) {
                        if (flag2) {
                            execStep260(obj, obj3);
                            execStep54(obj, "Нет места в инвентаре под изумруды");
                            return;
                        }

                        ((AutoVillagerModule)obj).enabled224 = true;
                    }

                    ((AutoVillagerModule)obj).enabled222 = false;
                    ((AutoVillagerModule)obj).count728 = 0;
                }

                ((AutoVillagerModule)obj4).count722 = 0;
                execStep260(obj4, obj3);
                ((AutoVillagerModule)obj4).count711 = i2;
                AutoVillagerModule.Stage plan = AutoVillagerModule.Stage.PLAN;
                execStep136(obj4, plan);
                return;
            }
        }

        ((AutoVillagerModule)obj).count718 = -1;
        execStep739(obj);
    }

    public static Object resolveObject194(Object obj, Object obj2) {
        VoxelShape shape = ((Level)obj).getBlockState((BlockPos)obj2).getShape((BlockGetter)obj, (BlockPos)obj2);
        boolean empty = shape.isEmpty();
        AABB box;
        if (empty) {
            box = new AABB((BlockPos)obj2);
        } else {
            box = shape.bounds().move((BlockPos)obj2);
        }

        return box;
    }

    public static boolean evalCheck106(Object obj, Object obj2, Object obj3) {
        if (((AutoVillagerModule)obj).enabled225) {
            if (((LocalPlayer)obj3).isUsingItem()) {
                int obj4 = ((AutoVillagerModule)obj).count731 + 1;
                ((AutoVillagerModule)obj).count731 = obj4;
                if (obj4 <= 80) {
                    ((Minecraft)obj2).options.keyUse.setDown(true);
                    Object obj5 = ((AutoVillagerModule)obj).state288;
                    ((AutoVillagerModule)obj).label334 = (String)obj5;
                    AutoVillagerModule.Stage stage = ((AutoVillagerModule)obj).stage4;
                    AutoVillagerModule.Stage walk = AutoVillagerModule.Stage.WALK;
                    return stage != walk;
                }
            }

            int obj6 = ((AutoVillagerModule)obj).count731;
            int i;
            if (obj6 == 0) {
                i = ((AutoVillagerModule)obj).count733 + 1;
            } else {
                i = 0;
            }

            ((AutoVillagerModule)obj).count733 = i;
            execStep636(obj);
            ((AutoVillagerModule)obj).count732 = 20;
            if (((AutoVillagerModule)obj).count733 == 3) {
                execStep332("Сервер не даёт пить и есть — дальше без этого");
            }

            return false;
        } else {
            if (((AutoVillagerModule)obj).count732 > 0) {
                int obj7 = ((AutoVillagerModule)obj).count732 - 1;
                ((AutoVillagerModule)obj).count732 = obj7;
                return false;
            }

            if (((AutoVillagerModule)obj).count733 < 3) {
                AutoVillagerModule.Stage obj8 = ((AutoVillagerModule)obj).stage4;
                AutoVillagerModule.Stage plan = AutoVillagerModule.Stage.PLAN;
                if (obj8 != plan) {
                    AutoVillagerModule.Stage obj9 = ((AutoVillagerModule)obj).stage4;
                    AutoVillagerModule.Stage walk2 = AutoVillagerModule.Stage.WALK;
                    if (obj9 != walk2) {
                        return false;
                    }
                }

                if (((Minecraft)obj2).gui.screen() == null) {
                    AbstractContainerMenu containerMenu = ((LocalPlayer)obj3).containerMenu;
                    InventoryMenu inventoryMenu = ((LocalPlayer)obj3).inventoryMenu;
                    if (containerMenu == inventoryMenu && !((LocalPlayer)obj3).isUsingItem()) {
                        Inventory obj10 = ((LocalPlayer)obj3).getInventory();
                        Object invisibilityValue = ((AutoVillagerModule)obj).invisibilitySetting.getValue();
                        int i2;
                        if ((Boolean)invisibilityValue && calcNum10(obj3) <= 100) {
                            Predicate obj11 = resolvePredicate62();
                            i2 = calcNum157(obj10, obj11);
                        } else {
                            i2 = -1;
                        }

                        ((AutoVillagerModule)obj).state288 = "Пью невидимость";
                        if (i2 < 0) {
                            invisibilityValue = ((AutoVillagerModule)obj).eatSetting.getValue();
                            if ((Boolean)invisibilityValue && ((LocalPlayer)obj3).getFoodData().getFoodLevel() <= 14) {
                                ArrayList obj12 = new ArrayList(36);

                                for (int i3 = 0; i3 < 36; i3++) {
                                    ItemStack item = obj10.getItem(i3);
                                    obj12.add(item);
                                }

                                i2 = AppleFarmerModule.meal_index(obj12);
                                ((AutoVillagerModule)obj).state288 = "Ем";
                            }
                        }

                        if (i2 < 0) {
                            return false;
                        }

                        execStep141(obj2, obj3, i2);
                        ((AutoVillagerModule)obj).enabled225 = true;
                        ((AutoVillagerModule)obj).count731 = 0;
                        ((Minecraft)obj2).options.keyUse.setDown(true);
                        MultiPlayerGameMode gameMode = ((Minecraft)obj2).gameMode;
                        InteractionHand mainHand = InteractionHand.MAIN_HAND;
                        gameMode.useItem((Player)obj3, mainHand);
                        Object obj13 = ((AutoVillagerModule)obj).state288;
                        ((AutoVillagerModule)obj).label334 = (String)obj13;
                        AutoVillagerModule.Stage stage2 = ((AutoVillagerModule)obj).stage4;
                        AutoVillagerModule.Stage walk3 = AutoVillagerModule.Stage.WALK;
                        return stage2 != walk3;
                    }
                }
            }

            return false;
        }
    }

    public static void execStep338(Object obj, Object obj2, Object obj3) {
        NavigationController obj4 = NavigationController.get();
        int i = ((AutoVillagerModule)obj).goal1.ordinal();

        ((AutoVillagerModule)obj).label334 = switch (i) {
            case 1 -> "Иду за изумрудами";
            case 2 -> "Несу покупки в сундук";
            case 3 -> "Иду к жителю";
            case 4 -> "Возвращаюсь к месту старта";
            default -> "Иду";
        };
        AutoVillagerModule.Goal goal = ((AutoVillagerModule)obj).goal1;
        AutoVillagerModule.Goal home = AutoVillagerModule.Goal.HOME;
        if (goal == home) {
            Vec3 obj5 = ((LocalPlayer)obj3).position();
            Vec3 vec = Vec3.atBottomCenterOf((Vec3i)((AutoVillagerModule)obj).state281);
            double d = calcScalar68(obj5, vec);
            int i2 = d != 1.5 ? (!Double.isNaN(d) && !Double.isNaN(1.5) ? Double.compare(d, 1.5) : 1) : 0;
            if (i2 < 0) {
                double y = ((LocalPlayer)obj3).getY();
                double y2 = ((Vec3)((AutoVillagerModule)obj).state274).y;
                double d2 = Math.abs(y - y2);
                int i3 = d2 != 1.5 ? (!Double.isNaN(d2) && !Double.isNaN(1.5) ? Double.compare(d2, 1.5) : 1) : 0;
                if (i3 < 0) {
                    NavigationController.releasePathImpl(obj4, obj);
                    AutoVillagerModule.Stage plan = AutoVillagerModule.Stage.PLAN;
                    execStep136(obj, plan);
                    return;
                }
            }
        } else {
            Object obj6 = null;
            AutoVillagerModule.Goal goal2 = ((AutoVillagerModule)obj).goal1;
            AutoVillagerModule.Goal villager = AutoVillagerModule.Goal.VILLAGER;
            if (goal2 == villager) {
                obj6 = resolveObject632(obj, obj2);
                if (obj6 == null) {
                    NavigationController.releasePathImpl(obj4, obj);
                    execStep664(obj);
                    return;
                }
            }

            boolean obj7;
            if (obj6 != null) {
                obj7 = resolveObject536(obj2, obj3, obj6) != null;
            } else {
                ClientLevel level = ((Minecraft)obj2).level;
                Vec3 eyePosition = ((LocalPlayer)obj3).getEyePosition();
                obj7 = resolveObject662(obj, level, obj3, eyePosition) != null;
            }

            if (((LocalPlayer)obj3).onGround() && obj7) {
                NavigationController.releasePathImpl(obj4, obj);
                if (((AutoVillagerModule)obj).enabled225) {
                    ((AutoVillagerModule)obj).enabled219 = false;
                    return;
                }

                AutoVillagerModule.Stage aim = AutoVillagerModule.Stage.AIM;
                execStep136(obj, aim);
                return;
            }

            if (obj6 != null && Long.compare(calcNum34(obj), 600L) > 0) {
                NavigationController.releasePathImpl(obj4, obj);
                execStep872(obj, obj2, obj3);
                return;
            }

            if (obj6 != null && ((AutoVillagerModule)obj).state283 != null) {
                Vec3 obj8 = ((Villager)obj6).position();
                Object obj9 = ((AutoVillagerModule)obj).state283;
                double d3 = obj8.distanceTo((Vec3)obj9);
                int i4 = d3 != 1.5 ? (!Double.isNaN(d3) && !Double.isNaN(1.5) ? Double.compare(d3, 1.5) : -1) : 0;
                if (i4 > 0) {
                    ClientLevel level2 = ((Minecraft)obj2).level;
                    AABB boundingBox = ((Villager)obj6).getBoundingBox();
                    Object obj10 = resolveObject281(level2, obj3, boundingBox);
                    ((AutoVillagerModule)obj).state282 = obj10;
                    Vec3 vec2 = ((Villager)obj6).position();
                    ((AutoVillagerModule)obj).state283 = vec2;
                    if (((AutoVillagerModule)obj).state281 != null) {
                        Object obj11 = ((AutoVillagerModule)obj).state282;
                        Object obj12 = ((AutoVillagerModule)obj).state281;
                        if (!((Map)obj11).containsKey(obj12)) {
                            NavigationController.releasePathImpl(obj4, obj);
                            ((AutoVillagerModule)obj).state281 = null;
                            ((AutoVillagerModule)obj).enabled219 = false;
                            ((AutoVillagerModule)obj).count713 = 0;
                        }
                    }
                }
            }

            if (((AutoVillagerModule)obj).state281 == null && !evalCheck229(obj, obj2, obj3, obj6)) {
                return;
            }
        }

        label128: {
            if (((AutoVillagerModule)obj).state286 != null) {
                Vec3 obj13 = ((LocalPlayer)obj3).position();
                Object obj14 = ((AutoVillagerModule)obj).state286;
                double d4 = obj13.distanceTo((Vec3)obj14);
                int i5 = d4 != 0.75 ? (!Double.isNaN(d4) && !Double.isNaN(0.75) ? Double.compare(d4, 0.75) : -1) : 0;
                if (i5 <= 0) {
                    if (((AutoVillagerModule)obj).enabled219) {
                        long obj15 = ((AutoVillagerModule)obj).stamp186;
                        long l = ((AutoVillagerModule)obj).stamp189;
                        if (Long.compare(obj15 - l, 60L) > 0) {
                            NavigationController.releasePathImpl(obj4, obj);
                            execStep265(obj, obj2, obj3);
                            return;
                        }
                    }
                    break label128;
                }
            }

            execStep152(obj, obj3);
        }

        if (NavigationController.ownsPathImpl(obj4, obj)) {
            long obj16 = ((AutoVillagerModule)obj).stamp186;
            long l2 = ((AutoVillagerModule)obj).stamp188;
            if (Long.compare(obj16, l2) > 0) {
                NavigationController.releasePathImpl(obj4, obj);
                execStep265(obj, obj2, obj3);
            }
        } else if (((AutoVillagerModule)obj).enabled219) {
            execStep265(obj, obj2, obj3);
        } else if (RotationController.check280((LocalPlayer)obj3)) {
            ((AutoVillagerModule)obj).label334 = "Жду: ротацию держит другой модуль";
            int i6 = ((AutoVillagerModule)obj).count713 + 1;
            ((AutoVillagerModule)obj).count713 = i6;
            if (i6 > 200) {
                execStep54(obj, "Ротацию держит другой модуль — выключи его");
            }
        } else {
            Object obj17 = ((AutoVillagerModule)obj).state281;
            double d5 = ((AutoVillagerModule)obj).coord178;
            if (NavigationController.requestPathImpl(obj4, obj, obj17, d5)) {
                ((AutoVillagerModule)obj).enabled219 = true;
                ((AutoVillagerModule)obj).count713 = 0;
                execStep152(obj, obj3);
            } else {
                ((AutoVillagerModule)obj).label334 = "Жду навигатор";
                int i7 = ((AutoVillagerModule)obj).count713 + 1;
                ((AutoVillagerModule)obj).count713 = i7;
                if (i7 > 100) {
                    execStep265(obj, obj2, obj3);
                }
            }
        }
    }

    public static boolean evalCheck165(Object obj) {
        for (Object obj2 : ((BossHealthOverlayAccessor)((Minecraft)obj).gui.hud.getBossOverlay()).veylance$events().values()) {
            String string = ((LerpingBossEvent)obj2).getName().getString();
            Locale root = Locale.ROOT;
            boolean flag = string.toLowerCase(root).contains("осталось времени");
            if (flag) {
                return true;
            }
        }

        return false;
    }

    public static void execStep487(Object obj, Object obj2) {
        AbstractContainerMenu obj3 = ((LocalPlayer)obj2).containerMenu;
        InventoryMenu inventoryMenu = ((LocalPlayer)obj2).inventoryMenu;
        boolean flag;
        if (obj3 != inventoryMenu && obj3.containerId > 0) {
            flag = true;
        } else {
            flag = false;
        }

        AutoVillagerModule.Goal obj4 = ((AutoVillagerModule)obj).goal1;
        AutoVillagerModule.Goal villager = AutoVillagerModule.Goal.VILLAGER;
        if (obj4 == villager) {
            ((AutoVillagerModule)obj).label334 = "Открываю торговлю";
            if (flag) {
                boolean obj5 = obj3 instanceof MerchantMenu;
                if (obj5) {
                    MerchantMenu obj6 = (MerchantMenu)obj3;
                    int containerId = obj3.containerId;
                    ((AutoVillagerModule)obj).count718 = containerId;
                    if (!obj6.getOffers().isEmpty()) {
                        int obj7 = ((AutoVillagerModule)obj).count723 + 1;
                        ((AutoVillagerModule)obj).count723 = obj7;
                        ((AutoVillagerModule)obj).count719 = -1;
                        ((AutoVillagerModule)obj).enabled220 = false;
                        Predicate pred = resolvePredicate((AutoVillagerModule)obj);
                        int i = calcNum49(obj2, pred);
                        ((AutoVillagerModule)obj).count720 = i;
                        ((AutoVillagerModule)obj).count721 = 0;
                        Object click_delayValue = ((AutoVillagerModule)obj).click_delaySetting.getValue();
                        int i2 = (Integer)click_delayValue;
                        ((AutoVillagerModule)obj).count711 = i2;
                        AutoVillagerModule.Stage trade = AutoVillagerModule.Stage.TRADE;
                        execStep136(obj, trade);
                    } else {
                        long obj8 = ((AutoVillagerModule)obj).stamp186;
                        long l = ((AutoVillagerModule)obj).stamp190 + 40L;
                        if (Long.compare(obj8, l) > 0) {
                            execStep260(obj, obj2);
                            execStep664(obj);
                        }
                    }

                    return;
                }
            }
        } else {
            ((AutoVillagerModule)obj).label334 = "Открываю сундук";
            if (flag) {
                boolean obj9 = obj3 instanceof MerchantMenu;
                if (!obj9) {
                    int containerId2 = obj3.containerId;
                    ((AutoVillagerModule)obj).count718 = containerId2;
                    Object click_delayValue2 = ((AutoVillagerModule)obj).click_delaySetting.getValue();
                    int i3 = (Integer)click_delayValue2 + 1;
                    ((AutoVillagerModule)obj).count711 = i3;
                    AutoVillagerModule.Stage chest = AutoVillagerModule.Stage.CHEST;
                    execStep136(obj, chest);
                    return;
                }
            }
        }

        if (!flag) {
            long obj10 = ((AutoVillagerModule)obj).stamp186;
            long l2 = ((AutoVillagerModule)obj).stamp190;
            if (Long.compare(obj10, l2) <= 0) {
                return;
            }
        }

        if (flag) {
            ((LocalPlayer)obj2).closeContainer();
        }

        ((AutoVillagerModule)obj).count718 = -1;
        AutoVillagerModule.Goal goal = ((AutoVillagerModule)obj).goal1;
        AutoVillagerModule.Goal villager2 = AutoVillagerModule.Goal.VILLAGER;
        if (goal == villager2) {
            execStep664(obj);
        } else {
            execStep739(obj);
        }
    }

    public static Object resolveObject396(Object obj) {
        Object obj2 = ((AutoVillagerModule)obj).stringSetting8.getValue();
        String str = (String)obj2;
        Object obj3 = ((AutoVillagerModule)obj).state289;
        if (!str.equals(obj3)) {
            ((AutoVillagerModule)obj).state289 = str;
            Object parse_idsResult = parse_idsImpl(str);
            ((AutoVillagerModule)obj).tracked24 = (Set)parse_idsResult;
        }

        return ((AutoVillagerModule)obj).tracked24;
    }

    public static void execStep518(Object obj) {
        long obj2 = ((AutoVillagerModule)obj).count730;
        long l = calcNum34(obj);
        long l2 = obj2 - l;
        long l3 = (l2 + 19L) / 20L;
        long l4 = Math.max(0L, l3);
        String str = ("В хабе, возвращаюсь через " + l4 + " с");
        ((AutoVillagerModule)obj).label334 = str;
        if (Long.compare(l2, 0L) <= 0) {
            ((AutoVillagerModule)obj).count729 = 0;
            ((AutoVillagerModule)obj).stamp192 = -1L;
            AutoVillagerModule.Stage rejoin = AutoVillagerModule.Stage.REJOIN;
            execStep136(obj, rejoin);
        }
    }

    public static void execStep535(Object obj, Object obj2, Object obj3) {
        if (!evalCheck20(obj, obj2)) {
            AutoVillagerModule.Goal obj4 = ((AutoVillagerModule)obj).goal1;
            AutoVillagerModule.Goal villager = AutoVillagerModule.Goal.VILLAGER;
            Object obj7;
            if (obj4 == villager) {
                ((AutoVillagerModule)obj).label334 = "Навожусь на жителя";
                Object obj5 = resolveObject632(obj, obj2);
                if (obj5 == null) {
                    execStep664(obj);
                    return;
                }

                if (resolveObject180(obj3, obj5) != null) {
                    int obj6 = ((AutoVillagerModule)obj).count717 + 1;
                    ((AutoVillagerModule)obj).count717 = obj6;
                    if (obj6 >= 2) {
                        execStep805(obj, obj2, obj3, obj5);
                    }

                    return;
                }

                obj7 = resolveObject536(obj2, obj3, obj5);
            } else {
                ((AutoVillagerModule)obj).label334 = "Навожусь на сундук";
                Object obj8 = resolveObject521(obj, obj2, obj3);
                if (obj8 != null) {
                    int obj9 = ((AutoVillagerModule)obj).count717 + 1;
                    ((AutoVillagerModule)obj).count717 = obj9;
                    if (obj9 >= 2) {
                        execStep740(obj, obj2, obj3, obj8);
                    }

                    return;
                }

                ClientLevel level = ((Minecraft)obj2).level;
                Vec3 eyePosition = ((LocalPlayer)obj3).getEyePosition();
                obj7 = resolveObject662(obj, level, obj3, eyePosition);
            }

            ((AutoVillagerModule)obj).count717 = 0;
            if (obj7 != null && Long.compare(calcNum34(obj), 60L) <= 0) {
                LookRotation obj11 = LookRotation.between(((LocalPlayer)obj3).getEyePosition(), (Vec3)obj7);
                float yRot = ((LocalPlayer)obj3).getYRot();
                float xRot = ((LocalPlayer)obj3).getXRot();
                float yawResult = LookRotation.yawImpl(obj11);
                float pitchResult = LookRotation.pitchImpl(obj11);
                float[] floats = ((AutoVillagerModule)obj).ratioArray91;
                float[] floats2 = MouseRotationQuantizer.compute187(yRot, xRot, yawResult, pitchResult, floats, 40.0F);
                float f = floats2[0];
                ((LocalPlayer)obj3).setYRot(f);
                float f2 = floats2[1];
                ((LocalPlayer)obj3).setXRot(f2);
                return;
            }

            int obj10 = ((AutoVillagerModule)obj).count714 + 1;
            ((AutoVillagerModule)obj).count714 = obj10;
            if (obj10 > 3) {
                execStep872(obj, obj2, obj3);
            } else {
                execStep655(obj);
            }
        }
    }

    public static void execStep636(Object obj) {
        if (((AutoVillagerModule)obj).enabled225) {
            Minecraft minecraft = Minecraft.getInstance();
            ((AutoVillagerModule)obj).enabled225 = false;
            minecraft.options.keyUse.setDown(false);
            if (minecraft.player != null && minecraft.gameMode != null && minecraft.player.isUsingItem()) {
                MultiPlayerGameMode gameMode = minecraft.gameMode;
                LocalPlayer player = minecraft.player;
                gameMode.releaseUsingItem(player);
            }
        }
    }

    public static void execStep719(Object obj, Object obj2, Object obj3) {
        ((AutoVillagerModule)obj).label334 = "Выхожу в хаб";
        int i = AnarchyServerContext.anarchy();
        ClientLevel level = ((Minecraft)obj2).level;
        Object obj4 = ((AutoVillagerModule)obj).state276;
        label26:
        if (level == obj4) {
            if (((AutoVillagerModule)obj).count712 >= 0 && i >= 0) {
                int obj5 = ((AutoVillagerModule)obj).count712;
                if (i != obj5) {
                    break label26;
                }
            }

            if (((AutoVillagerModule)obj).count729 != 0) {
                long obj6 = ((AutoVillagerModule)obj).stamp186;
                long l = ((AutoVillagerModule)obj).stamp191;
                if (Long.compare(obj6 - l, 100L) <= 0) {
                    return;
                }
            }

            if (((AutoVillagerModule)obj).count729 >= 3) {
                execStep54(obj, "Команда «/hub» не выводит в хаб");
                return;
            }

            execStep471(obj, obj3, "hub");
            int i2 = ((AutoVillagerModule)obj).count729 + 1;
            ((AutoVillagerModule)obj).count729 = i2;
            return;
        }

        ClientLevel level2 = ((Minecraft)obj2).level;
        ((AutoVillagerModule)obj).state277 = level2;
        ((AutoVillagerModule)obj).count730 = 100;
        AutoVillagerModule.Stage hub = AutoVillagerModule.Stage.HUB;
        execStep136(obj, hub);
    }

    public static void execStep749(Object obj, Object obj2, Object obj3) {
        boolean obj5;
        label50: {
            ((AutoVillagerModule)obj).label334 = "Возвращаюсь на анархию";
            label43:
            if (evalCheck393(obj, obj2, obj3)) {
                if (((AutoVillagerModule)obj).count712 < 0 && ((AutoVillagerModule)obj).state277 != null) {
                    ClientLevel level = ((Minecraft)obj2).level;
                    Object obj4 = ((AutoVillagerModule)obj).state277;
                    if (level == obj4) {
                        break label43;
                    }
                }

                obj5 = true;
                break label50;
            }

            obj5 = false;
        }

        if (obj5) {
            if (Long.compare(((AutoVillagerModule)obj).stamp192, 0L) < 0) {
                long obj6 = ((AutoVillagerModule)obj).stamp186;
                ((AutoVillagerModule)obj).stamp192 = obj6;
            }

            long obj7 = ((AutoVillagerModule)obj).stamp186;
            long l = ((AutoVillagerModule)obj).stamp192;
            if (Long.compare(obj7 - l, 40L) >= 0) {
                ClientLevel level2 = ((Minecraft)obj2).level;
                int i = Mth.floor(((Vec3)((AutoVillagerModule)obj).state274).x);
                int i2 = Mth.floor(((Vec3)((AutoVillagerModule)obj).state274).z);
                if (evalCheck213(level2, i, i2)) {
                    ClientLevel level3 = ((Minecraft)obj2).level;
                    ((AutoVillagerModule)obj).state276 = level3;
                    execStep395(obj, obj3);
                }
            }
        } else {
            ((AutoVillagerModule)obj).stamp192 = -1L;
            if (((AutoVillagerModule)obj).count729 != 0) {
                long obj8 = ((AutoVillagerModule)obj).stamp186;
                long l2 = ((AutoVillagerModule)obj).stamp191;
                if (Long.compare(obj8 - l2, 100L) <= 0) {
                    return;
                }
            }

            if (((AutoVillagerModule)obj).count729 >= 8) {
                execStep54(obj, "Не получается вернуться на анархию");
            } else {
                int obj9 = ((AutoVillagerModule)obj).count712;
                String str = ("an" + obj9);
                execStep471(obj, obj3, str);
                int i3 = ((AutoVillagerModule)obj).count729 + 1;
                ((AutoVillagerModule)obj).count729 = i3;
            }
        }
    }

    public static void execStep782(Object obj) {
        AutoVillagerModule.Stage start = AutoVillagerModule.Stage.START;
        ((AutoVillagerModule)obj).stage4 = start;
        AutoVillagerModule.Goal none = AutoVillagerModule.Goal.NONE;
        ((AutoVillagerModule)obj).goal1 = none;
        ((AutoVillagerModule)obj).stamp187 = 0L;
        ((AutoVillagerModule)obj).stamp186 = 0L;
        ((AutoVillagerModule)obj).count711 = 0;
        ((AutoVillagerModule)obj).state274 = null;
        ((AutoVillagerModule)obj).state275 = null;
        ((AutoVillagerModule)obj).state277 = null;
        ((AutoVillagerModule)obj).state276 = null;
        ((AutoVillagerModule)obj).count712 = -1;
        ((AutoVillagerModule)obj).state281 = null;
        ((AutoVillagerModule)obj).state280 = null;
        ((AutoVillagerModule)obj).state279 = null;
        ((AutoVillagerModule)obj).state278 = null;
        ((AutoVillagerModule)obj).enabled219 = false;
        ((AutoVillagerModule)obj).count715 = 0;
        ((AutoVillagerModule)obj).count714 = 0;
        ((AutoVillagerModule)obj).count713 = 0;
        ((AutoVillagerModule)obj).count716 = -1;
        ((AutoVillagerModule)obj).state287 = null;
        ((AutoVillagerModule)obj).count717 = 0;
        ((AutoVillagerModule)obj).count718 = -1;
        ((AutoVillagerModule)obj).count719 = -1;
        ((AutoVillagerModule)obj).enabled220 = false;
        ((AutoVillagerModule)obj).tracked23.clear();
        ((AutoVillagerModule)obj).table76.clear();
        ((AutoVillagerModule)obj).count722 = 0;
        ((AutoVillagerModule)obj).enabled221 = false;
        ((AutoVillagerModule)obj).count727 = 0;
        ((AutoVillagerModule)obj).count726 = 0;
        ((AutoVillagerModule)obj).count725 = 0;
        ((AutoVillagerModule)obj).count724 = 0;
        ((AutoVillagerModule)obj).count723 = 0;
        ((AutoVillagerModule)obj).enabled224 = false;
        ((AutoVillagerModule)obj).enabled223 = false;
        ((AutoVillagerModule)obj).enabled222 = false;
        ((AutoVillagerModule)obj).count728 = 0;
        ((AutoVillagerModule)obj).count730 = 0;
        ((AutoVillagerModule)obj).count729 = 0;
        ((AutoVillagerModule)obj).state282 = null;
        ((AutoVillagerModule)obj).state286 = null;
        ((AutoVillagerModule)obj).state283 = null;
        ((AutoVillagerModule)obj).state284 = null;
        ((AutoVillagerModule)obj).state285 = null;
        ((AutoVillagerModule)obj).stamp192 = -1L;
        ((AutoVillagerModule)obj).enabled225 = false;
        ((AutoVillagerModule)obj).count733 = 0;
        ((AutoVillagerModule)obj).count732 = 0;
        ((AutoVillagerModule)obj).count731 = 0;
    }

    public static void execStep802(Object obj, Object obj2, Object obj3) {
        NavigationController.releasePathImpl(NavigationController.get(), obj);
        ((AutoVillagerModule)obj).count718 = -1;
        if (evalCheck393(obj, obj2, obj3)) {
            ClientLevel level = ((Minecraft)obj2).level;
            ((AutoVillagerModule)obj).state276 = level;
            AutoVillagerModule.Stage plan = AutoVillagerModule.Stage.PLAN;
            execStep136(obj, plan);
        } else {
            execStep332("Выкинуло с анархии — возвращаюсь");
            ((AutoVillagerModule)obj).state277 = null;
            ((AutoVillagerModule)obj).count730 = 100;
            AutoVillagerModule.Stage hub = AutoVillagerModule.Stage.HUB;
            execStep136(obj, hub);
        }
    }

    public static void execStep908(Object obj, Object obj2, Object obj3) {
        if (!evalCheck20(obj, obj2) && ((AutoVillagerModule)obj).count711 <= 0) {
            ((AutoVillagerModule)obj).label334 = "Выбираю, что делать";
            execStep741(obj, obj3);
            Predicate pred = resolvePredicate122();
            int i = calcNum49(obj3, pred);
            Predicate pred2 = resolvePredicate222((AutoVillagerModule)obj);
            int i2 = calcNum49(obj3, pred2);
            boolean flag = i2 > 0;
            boolean flag2 = ((AutoVillagerModule)obj).enabled222;
            boolean flag3 = flag2 || i == 0;
            boolean[] flags = new boolean[1];
            Object obj4;
            if (!((AutoVillagerModule)obj).enabled223 && !flag3 && !((AutoVillagerModule)obj).enabled224) {
                obj4 = resolveObject541(obj, obj2, obj3, flags);
            } else {
                obj4 = null;
            }

            if (flag && obj4 == null) {
                AutoVillagerModule.Goal deposit = AutoVillagerModule.Goal.DEPOSIT;
                execStep529(obj, deposit);
            } else if (((AutoVillagerModule)obj).enabled223) {
                execStep54(obj, "Инвентарь забит посторонними вещами");
            } else if (((AutoVillagerModule)obj).enabled224) {
                int obj5 = ((AutoVillagerModule)obj).count727;
                String str = ("Изумруды закончились. Куплено: " + obj5);
                execStep54(obj, str);
            } else if (flag3) {
                AutoVillagerModule.Goal emeralds = AutoVillagerModule.Goal.EMERALDS;
                execStep529(obj, emeralds);
            } else if (obj4 != null) {
                execStep774(obj, obj4);
            } else if (flags[0]) {
                ((AutoVillagerModule)obj).label334 = "Жители спят — жду";
                ((AutoVillagerModule)obj).count711 = 100;
            } else {
                execStep759(obj, obj2, obj3);
            }
        }
    }

    public static void execStep928(Object obj, Object obj2, Object obj3) {
        AbstractContainerMenu containerMenu = ((LocalPlayer)obj3).containerMenu;
        boolean flag = containerMenu instanceof MerchantMenu;
        if (flag) {
            MerchantMenu obj4 = (MerchantMenu)containerMenu;
            int containerId = obj4.containerId;
            int i = ((AutoVillagerModule)obj).count718;
            if (containerId == i) {
                if (((AutoVillagerModule)obj).count711 > 0) {
                    return;
                }

                Object click_delayValue = ((AutoVillagerModule)obj).click_delaySetting.getValue();
                int i2 = (Integer)click_delayValue;
                if (((AutoVillagerModule)obj).enabled220) {
                    MultiPlayerGameMode gameMode = ((Minecraft)obj2).gameMode;
                    int containerId2 = obj4.containerId;
                    ContainerInput quickMove = ContainerInput.QUICK_MOVE;
                    gameMode.handleContainerInput(containerId2, 2, 0, quickMove, (Player)obj3);
                    ((AutoVillagerModule)obj).enabled220 = false;
                    ((AutoVillagerModule)obj).count711 = i2;
                    return;
                }

                Predicate obj5 = resolvePredicate216((AutoVillagerModule)obj);
                int i3 = calcNum49(obj3, obj5);
                if (((AutoVillagerModule)obj).count719 >= 0) {
                    int obj6 = ((AutoVillagerModule)obj).count720;
                    if (i3 > obj6) {
                        int obj7 = ((AutoVillagerModule)obj).count727;
                        int i4 = ((AutoVillagerModule)obj).count720;
                        int i5 = i3 - i4;
                        int i6 = obj7 + i5;
                        ((AutoVillagerModule)obj).count727 = i6;
                        int i7 = ((AutoVillagerModule)obj).count724;
                        int i8 = ((AutoVillagerModule)obj).count720;
                        int i9 = i3 - i8;
                        int i10 = i7 + i9;
                        ((AutoVillagerModule)obj).count724 = i10;
                        ((AutoVillagerModule)obj).count721 = 0;
                    } else {
                        int obj8 = ((AutoVillagerModule)obj).count721 + 1;
                        ((AutoVillagerModule)obj).count721 = obj8;
                    }
                }

                ((AutoVillagerModule)obj).count720 = i3;
                MerchantOffers offers = obj4.getOffers();
                Predicate pred = resolvePredicate188((AutoVillagerModule)obj);
                if (any_offerImpl(offers, pred)) {
                    ((AutoVillagerModule)obj).enabled221 = true;
                }

                if (((AutoVillagerModule)obj).count721 >= 3) {
                    execStep476(obj, obj3, true);
                    return;
                }

                Object max_priceValue = ((AutoVillagerModule)obj).max_priceSetting.getValue();
                int i11 = (Integer)max_priceValue;
                int pick_offerResult = pick_offerImpl(offers, pred, i11);
                if (pick_offerResult < 0) {
                    execStep476(obj, obj3, true);
                    return;
                }

                Object obj9 = offers.get(pick_offerResult);
                MerchantOffer merchantOffer = (MerchantOffer)obj9;
                int emerald_priceResult = emerald_priceImpl(merchantOffer);
                Predicate pred2 = resolvePredicate83();
                int i12 = calcNum49(obj3, pred2);
                int i13 = calcNum148(obj4);
                int i14 = i12 + i13;
                String string = merchantOffer.getResult().getHoverName().getString();
                String str = ("Покупаю " + string + " за " + emerald_priceResult);
                ((AutoVillagerModule)obj).label334 = str;
                if (i14 < emerald_priceResult) {
                    ((AutoVillagerModule)obj).enabled222 = true;
                    ((AutoVillagerModule)obj).count728 = emerald_priceResult;
                    execStep476(obj, obj3, false);
                    return;
                }

                NonNullList nonEquipmentItems = ((LocalPlayer)obj3).getInventory().getNonEquipmentItems();
                ItemStack result = merchantOffer.getResult();
                int room_forResult = room_forImpl(nonEquipmentItems, result);
                int batchResult = batchImpl(merchantOffer, i14);
                int count = merchantOffer.getResult().getCount();
                int i15 = batchResult * count;
                if (room_forResult < i15) {
                    ((AutoVillagerModule)obj).enabled223 = true;
                    execStep476(obj, obj3, false);
                    return;
                }

                obj4.setSelectionHint(pick_offerResult);
                obj4.tryMoveItems(pick_offerResult);
                ClientPacketListener connection = ((LocalPlayer)obj3).connection;
                ServerboundSelectTradePacket serverboundSelectTradePacket = new ServerboundSelectTradePacket(pick_offerResult);
                connection.send(serverboundSelectTradePacket);
                ((AutoVillagerModule)obj).count719 = pick_offerResult;
                ((AutoVillagerModule)obj).enabled220 = true;
                ((AutoVillagerModule)obj).count711 = i2;
                return;
            }
        }

        ((AutoVillagerModule)obj).count718 = -1;
        execStep664(obj);
    }

    public static boolean evalCheck20(Object obj, Object obj2) {
        if (((Minecraft)obj2).gui.screen() == null) {
            return false;
        }

        ((AutoVillagerModule)obj).label334 = "Пауза: закрой открытое меню";
        return true;
    }

    public static int calcNum10(Object obj) {
        Holder invisibility = MobEffects.INVISIBILITY;
        MobEffectInstance effect = ((LocalPlayer)obj).getEffect(invisibility);
        int i;
        if (effect == null) {
            i = 0;
        } else if (effect.isInfiniteDuration()) {
            i = Integer.MAX_VALUE;
        } else {
            i = effect.getDuration();
        }

        return i;
    }

    public static void execStep136(Object obj, Object obj2) {
        ((AutoVillagerModule)obj).stage4 = (AutoVillagerModule.Stage)obj2;
        long l = ((AutoVillagerModule)obj).stamp186;
        ((AutoVillagerModule)obj).stamp187 = l;
        ((AutoVillagerModule)obj).count717 = 0;
        float[] floats = ((AutoVillagerModule)obj).ratioArray91;
        floats[0] = 0.0F;
    }

    public static void execStep141(Object obj, Object obj2, int i) {
        Inventory inventory = ((LocalPlayer)obj2).getInventory();
        if (Inventory.isHotbarSlot(i)) {
            inventory.setSelectedSlot(i);
        } else {
            MultiPlayerGameMode gameMode = ((Minecraft)obj).gameMode;
            int containerId = ((LocalPlayer)obj2).inventoryMenu.containerId;
            int selectedSlot = inventory.getSelectedSlot();
            ContainerInput swap = ContainerInput.SWAP;
            gameMode.handleContainerInput(containerId, i, selectedSlot, swap, (Player)obj2);
        }
    }

    public static void execStep152(Object obj, Object obj2) {
        Vec3 obj3;
        if (obj2 == null) {
            obj3 = null;
        } else {
            obj3 = ((LocalPlayer)obj2).position();
        }

        ((AutoVillagerModule)obj).state286 = obj3;
        long l = ((AutoVillagerModule)obj).stamp186;
        ((AutoVillagerModule)obj).stamp189 = l;
    }

    public static Object resolveObject180(Object obj, Object obj2) {
        Vec3 eyePosition = ((LocalPlayer)obj).getEyePosition();
        AABB boundingBox = ((Villager)obj2).getBoundingBox();
        if (boundingBox.contains(eyePosition)) {
            return eyePosition;
        }

        Object obj3 = resolveObject161(obj);
        double d = ((LocalPlayer)obj).entityInteractionRange();
        Vec3 vec = ((Vec3)obj3).scale(d);
        Vec3 vec2 = eyePosition.add(vec);
        Object obj4 = boundingBox.clip(eyePosition, vec2).orElse(null);
        return (Vec3)obj4;
    }

    public static long calcNum34(Object obj) {
        long obj2 = ((AutoVillagerModule)obj).stamp186;
        long l = ((AutoVillagerModule)obj).stamp187;
        return obj2 - l;
    }

    public static void execStep260(Object obj, Object obj2) {
        if (((AutoVillagerModule)obj).count718 > 0) {
            int containerId = ((LocalPlayer)obj2).containerMenu.containerId;
            int i = ((AutoVillagerModule)obj).count718;
            if (containerId == i) {
                ((LocalPlayer)obj2).closeContainer();
            }
        }

        ((AutoVillagerModule)obj).count718 = -1;
    }

    public static void execStep265(Object obj, Object obj2, Object obj3) {
        AutoVillagerModule.Goal obj4 = ((AutoVillagerModule)obj).goal1;
        AutoVillagerModule.Goal home = AutoVillagerModule.Goal.HOME;
        if (obj4 == home) {
            execStep872(obj, obj2, obj3);
        } else {
            if (((AutoVillagerModule)obj).state282 != null && ((AutoVillagerModule)obj).state281 != null) {
                Object obj5 = ((AutoVillagerModule)obj).state282;
                Object obj6 = ((AutoVillagerModule)obj).state281;
                ((Map)obj5).remove(obj6);
            }

            ((AutoVillagerModule)obj).state281 = null;
            ((AutoVillagerModule)obj).enabled219 = false;
            int i = ((AutoVillagerModule)obj).count714 + 1;
            ((AutoVillagerModule)obj).count714 = i;
            if (i <= 3 && ((AutoVillagerModule)obj).state282 != null && !((Map)((AutoVillagerModule)obj).state282).isEmpty()) {
                return;
            }

            execStep872(obj, obj2, obj3);
        }
    }

    public static int calcNum49(Object obj, Object obj2) {
        Object obj3 = obj2;
        int i = 0;

        for (Object obj4 : ((LocalPlayer)obj).getInventory().getNonEquipmentItems()) {
            ItemStack obj5 = (ItemStack)obj4;
            if (((Predicate)obj3).test(obj5)) {
                int count = obj5.getCount();
                i += count;
            }
        }

        return i;
    }

    public static void execStep332(Object obj) {
        NotificationsHudWidget.icon("AutoVillager", (String)obj, "", -11413, "spark");
    }

    public static Object resolveObject281(Object obj, Object obj2, Object obj3) {
        Object obj4 = obj;
        Object obj5 = obj2;
        Object obj6 = obj3;
        double d = ((LocalPlayer)obj2).entityInteractionRange() - 0.5;
        HashMap map = new HashMap();

        for (Object obj7 : (List)resolveObject215(obj, obj3)) {
            BlockPos obj8 = (BlockPos)obj7;
            Vec3 vec = Vec3.atBottomCenterOf(obj8);
            double eyeHeight = ((LocalPlayer)obj5).getEyeHeight();
            Vec3 vec2 = vec.add(0.0, eyeHeight, 0.0);
            if (resolveObject504(obj4, obj5, vec2, obj6, d, true) != null) {
                Float obj9 = 0.0F;
                map.put(obj8, obj9);
            } else if (resolveObject504(obj4, obj5, vec2, obj6, d, false) != null) {
                Float obj10 = 30.0F;
                map.put(obj8, obj10);
            }
        }

        return map;
    }

    public static void execStep395(Object obj, Object obj2) {
        AutoVillagerModule.Goal home = AutoVillagerModule.Goal.HOME;
        ((AutoVillagerModule)obj).goal1 = home;
        ((AutoVillagerModule)obj).count715 = 0;
        Vec3 vec = ((LocalPlayer)obj2).position();
        Object obj3 = ((AutoVillagerModule)obj).state274;
        double d = calcScalar68(vec, obj3);
        int i = d != 1.5 ? (!Double.isNaN(d) && !Double.isNaN(1.5) ? Double.compare(d, 1.5) : 1) : 0;
        if (i < 0) {
            double y = ((LocalPlayer)obj2).getY();
            double y2 = ((Vec3)((AutoVillagerModule)obj).state274).y;
            double d2 = Math.abs(y - y2);
            int i2 = d2 != 1.5 ? (!Double.isNaN(d2) && !Double.isNaN(1.5) ? Double.compare(d2, 1.5) : 1) : 0;
            if (i2 < 0) {
                AutoVillagerModule.Stage plan = AutoVillagerModule.Stage.PLAN;
                execStep136(obj, plan);
                return;
            }
        }

        BlockPos obj4 = BlockPos.containing((Position)((AutoVillagerModule)obj).state274);
        execStep631(obj, obj4, 1.0);
    }

    public static int calcNum75(Object obj) {
        int obj2 = 0;

        for (Object obj3 : ((LocalPlayer)obj).getInventory().getNonEquipmentItems()) {
            if (((ItemStack)obj3).isEmpty()) {
                obj2++;
            }
        }

        return obj2;
    }

    public static void execStep471(Object obj, Object obj2, Object obj3) {
        String obj4 = ((String)obj3).strip();
        if (obj4.startsWith("/")) {
            obj4 = obj4.substring(1);
        }

        long obj5 = ((AutoVillagerModule)obj).stamp186;
        ((AutoVillagerModule)obj).stamp191 = obj5;
        QueuedCommandScheduler.sendDirect(((LocalPlayer)obj2).connection, obj4, (Runnable)null);
    }

    public static void execStep476(Object obj, Object obj2, boolean flag) {
        if (flag && ((AutoVillagerModule)obj).state287 != null) {
            Set obj3 = ((AutoVillagerModule)obj).tracked23;
            Object obj4 = ((AutoVillagerModule)obj).state287;
            obj3.add(obj4);
        }

        execStep260(obj, obj2);
        Object click_delayValue = ((AutoVillagerModule)obj).click_delaySetting.getValue();
        int i = (Integer)click_delayValue;
        ((AutoVillagerModule)obj).count711 = i;
        AutoVillagerModule.Stage plan = AutoVillagerModule.Stage.PLAN;
        execStep136(obj, plan);
    }

    public static boolean evalCheck213(Object obj, int i, int i2) {
        ClientChunkCache chunkSource = ((ClientLevel)obj).getChunkSource();
        int i3 = SectionPos.blockToSectionCoord(i);
        int i4 = SectionPos.blockToSectionCoord(i2);
        return chunkSource.hasChunk(i3, i4);
    }

    public static double calcScalar68(Object obj, Object obj2) {
        double x = ((Vec3)obj).x;
        double x2 = ((Vec3)obj2).x;
        double d = x - x2;
        double z = ((Vec3)obj).z;
        double z2 = ((Vec3)obj2).z;
        double d2 = z - z2;
        return Math.hypot(d, d2);
    }

    public static boolean evalCheck229(Object obj, Object obj2, Object obj3, Object obj4) {
        ((AutoVillagerModule)obj).label334 = "Ищу, откуда подойти";
        if (((AutoVillagerModule)obj).state282 == null) {
            Object obj5;
            if (obj4 != null) {
                ClientLevel level = ((Minecraft)obj2).level;
                AABB boundingBox = ((Villager)obj4).getBoundingBox();
                obj5 = resolveObject281(level, obj3, boundingBox);
            } else {
                ClientLevel level2 = ((Minecraft)obj2).level;
                obj5 = resolveObject49(obj, level2, obj3);
            }

            ((AutoVillagerModule)obj).state282 = obj5;
            Vec3 vec;
            if (obj4 != null) {
                vec = ((Villager)obj4).position();
            } else {
                vec = null;
            }

            ((AutoVillagerModule)obj).state283 = vec;
        }

        if (((Map)((AutoVillagerModule)obj).state282).isEmpty()) {
            execStep513(obj);
            return false;
        }

        label37: {
            BlockPos obj6 = NavigationCostField.start((LocalPlayer)obj3);
            if (((AutoVillagerModule)obj).state284 != null) {
                Object obj7 = ((AutoVillagerModule)obj).state285;
                ClientLevel level3 = ((Minecraft)obj2).level;
                if (obj7 == level3 && ((BlockPos)NavigationCostField.resolveObject107(((AutoVillagerModule)obj).state284)).equals(obj6)) {
                    break label37;
                }
            }

            Object radiusValue = ((AutoVillagerModule)obj).radiusSetting.getValue();
            double d = ((Integer)radiusValue).intValue() + 16.0;
            Vec3 vec2 = ((LocalPlayer)obj3).position();
            Object obj8 = ((AutoVillagerModule)obj).state274;
            double d2 = calcScalar68(vec2, obj8) + 8.0;
            double d3 = Math.max(d, d2);
            double x = ((Vec3)((AutoVillagerModule)obj).state274).x;
            double z = ((Vec3)((AutoVillagerModule)obj).state274).z;
            NavigationCostField navigationCostField = new NavigationCostField((LocalPlayer)obj3, x, z, d3);
            ((AutoVillagerModule)obj).state284 = navigationCostField;
            ClientLevel level4 = ((Minecraft)obj2).level;
            ((AutoVillagerModule)obj).state285 = level4;
        }

        if (!NavigationCostField.advanceImpl(((AutoVillagerModule)obj).state284, 6000)) {
            return false;
        } else {
            Object obj9 = ((AutoVillagerModule)obj).state282;
            Object obj10 = ((AutoVillagerModule)obj).state284;
            Objects.requireNonNull(obj10);
            ToDoubleFunction toDoubleFunction = resolveToDoubleFunction10((NavigationCostField)obj10);
            Object pick_standResult = pick_standImpl(obj9, toDoubleFunction);
            if (pick_standResult == null) {
                execStep513(obj);
                return false;
            } else {
                float costResult = NavigationCostField.costImpl(((AutoVillagerModule)obj).state284, pick_standResult);
                Object obj11 = ((Map)((AutoVillagerModule)obj).state282).get(pick_standResult);
                float f = (Float)obj11;
                float f2 = costResult + f;
                ((AutoVillagerModule)obj).state281 = pick_standResult;
                ((AutoVillagerModule)obj).coord178 = 0.5;
                ((AutoVillagerModule)obj).enabled219 = false;
                ((AutoVillagerModule)obj).count713 = 0;
                long l = ((AutoVillagerModule)obj).stamp186;
                long l2 = Math.round(f2 * 2.5F);
                long l3 = l + l2 + 100L;
                ((AutoVillagerModule)obj).stamp188 = l3;
                execStep152(obj, obj3);
                return true;
            }
        }
    }

    public static void execStep529(Object obj, Object obj2) {
        AutoVillagerModule.Goal emeralds = AutoVillagerModule.Goal.EMERALDS;
        Object obj3;
        if (obj2 == emeralds) {
            obj3 = ((AutoVillagerModule)obj).state278;
        } else {
            obj3 = ((AutoVillagerModule)obj).state279;
        }

        if (obj3 == null) {
            AutoVillagerModule.Goal emeralds2 = AutoVillagerModule.Goal.EMERALDS;
            StringSetting stringSetting;
            if (obj2 == emeralds2) {
                stringSetting = ((AutoVillagerModule)obj).stringSetting6;
            } else {
                stringSetting = ((AutoVillagerModule)obj).stringSetting7;
            }

            Object obj4 = stringSetting.getValue();
            String str = ((String)obj4).strip();
            String str2 = ("Пропал сундук с табличкой «" + str + "»");
            execStep54(obj, str2);
        } else {
            ((AutoVillagerModule)obj).goal1 = (AutoVillagerModule.Goal)obj2;
            ((AutoVillagerModule)obj).state280 = obj3;
            ((AutoVillagerModule)obj).count716 = -1;
            ((AutoVillagerModule)obj).state287 = null;
            ((AutoVillagerModule)obj).count714 = 0;
            execStep655(obj);
        }
    }

    public static Object resolveObject424(Object obj) {
        ArrayList obj2 = new ArrayList();

        for (Object obj3 : ((AbstractContainerMenu)obj).slots) {
            Slot obj4 = (Slot)obj3;
            boolean flag = obj4.container instanceof Inventory;
            if (!flag) {
                ItemStack item = obj4.getItem();
                obj2.add(item);
            }
        }

        return obj2;
    }

    public static Object resolveObject469(Object obj) {
        String obj2;
        if (obj == null) {
            obj2 = "";
        } else {
            String obj3 = ((String)obj).strip();
            Locale root = Locale.ROOT;
            obj2 = obj3.toLowerCase(root);
        }

        return obj2;
    }

    public static void execStep634(Object obj, Object obj2, Object obj3, Object obj4) {
        MultiPlayerGameMode gameMode = ((Minecraft)obj).gameMode;
        int containerId = ((AbstractContainerMenu)obj3).containerId;
        int index = ((Slot)obj4).index;
        ContainerInput quickMove = ContainerInput.QUICK_MOVE;
        gameMode.handleContainerInput(containerId, index, 0, quickMove, (Player)obj2);
    }

    public static void execStep655(Object obj) {
        ((AutoVillagerModule)obj).state282 = null;
        ((AutoVillagerModule)obj).state283 = null;
        ((AutoVillagerModule)obj).state281 = null;
        ((AutoVillagerModule)obj).enabled219 = false;
        ((AutoVillagerModule)obj).count713 = 0;
        AutoVillagerModule.Stage walk = AutoVillagerModule.Stage.WALK;
        execStep136(obj, walk);
    }

    public static void execStep664(Object obj) {
        if (((AutoVillagerModule)obj).state287 != null) {
            Map obj2 = ((AutoVillagerModule)obj).table76;
            Object obj3 = ((AutoVillagerModule)obj).state287;
            Integer i = 1;
            BiFunction biFunction = resolveBiFunction6();
            Object obj4 = obj2.merge(obj3, i, biFunction);
            if ((Integer)obj4 >= 3) {
                Set obj5 = ((AutoVillagerModule)obj).tracked23;
                Object obj6 = ((AutoVillagerModule)obj).state287;
                obj5.add(obj6);
            }
        }

        ((AutoVillagerModule)obj).count711 = 10;
        AutoVillagerModule.Stage plan = AutoVillagerModule.Stage.PLAN;
        execStep136(obj, plan);
    }

    public static Object resolveObject521(Object obj, Object obj2, Object obj3) {
        Vec3 eyePosition = ((LocalPlayer)obj3).getEyePosition();
        Object obj4 = resolveObject161(obj3);
        double d = ((LocalPlayer)obj3).blockInteractionRange() - 0.1;
        Vec3 vec = ((Vec3)obj4).scale(d);
        Vec3 vec2 = eyePosition.add(vec);
        ClientLevel level = ((Minecraft)obj2).level;
        Block outline = Block.OUTLINE;
        Fluid none = Fluid.NONE;
        ClipContext clipContext = new ClipContext(eyePosition, vec2, outline, none, (Entity)obj3);
        BlockHitResult blockHitResult = level.clip(clipContext);
        Type type = blockHitResult.getType();
        Type block = Type.BLOCK;
        if (type == block) {
            ClientLevel level2 = ((Minecraft)obj2).level;
            Object obj5 = ((AutoVillagerModule)obj).state280;
            Object obj6 = resolveObject538(level2, obj5);
            BlockPos blockPos = blockHitResult.getBlockPos();
            if (((List)obj6).contains(blockPos)) {
                return blockHitResult;
            }
        }

        return null;
    }

    public static Object resolveObject536(Object obj, Object obj2, Object obj3) {
        Vec3 eyePosition = ((LocalPlayer)obj2).getEyePosition();
        AABB boundingBox = ((Villager)obj3).getBoundingBox();
        double d = ((LocalPlayer)obj2).entityInteractionRange() - 0.5;
        Object obj4 = resolveObject504(((Minecraft)obj).level, obj2, eyePosition, boundingBox, d, true);
        if (obj4 == null) {
            obj4 = resolveObject504(((Minecraft)obj).level, obj2, eyePosition, boundingBox, d, false);
        }

        return obj4;
    }

    public static Object resolveObject541(Object obj, Object obj2, Object obj3, Object obj4) {
        Object obj5 = obj;
        Object obj6 = obj3;
        Object obj7 = obj4;
        Object radiusValue = ((AutoVillagerModule)obj).radiusSetting.getValue();
        double d = ((Integer)radiusValue).intValue();
        double d2 = ((Vec3)((AutoVillagerModule)obj).state274).x - d;
        double d3 = ((Vec3)((AutoVillagerModule)obj).state274).y - d;
        double d4 = ((Vec3)((AutoVillagerModule)obj).state274).z - d;
        double d5 = ((Vec3)((AutoVillagerModule)obj).state274).x + d;
        double d6 = ((Vec3)((AutoVillagerModule)obj).state274).y + d;
        double d7 = ((Vec3)((AutoVillagerModule)obj).state274).z + d;
        AABB aabb = new AABB(d2, d3, d4, d5, d6, d7);
        Villager villager = null;
        double maxValue = Double.MAX_VALUE;
        ClientLevel level = ((Minecraft)obj2).level;
        Class<Villager> clazz = Villager.class;

        for (Object obj8 : level.getEntitiesOfClass(clazz, aabb)) {
            Villager obj9 = (Villager)obj8;
            if (evalCheck237(obj9)) {
                Set obj10 = ((AutoVillagerModule)obj5).tracked23;
                UUID uuid = obj9.getUUID();
                if (!obj10.contains(uuid)) {
                    Vec3 obj11 = obj9.position();
                    Object obj12 = ((AutoVillagerModule)obj5).state274;
                    double d8 = obj11.distanceTo((Vec3)obj12);
                    int i = d8 != d ? (!Double.isNaN(d8) && !Double.isNaN(d) ? Double.compare(d8, d) : -1) : 0;
                    if (i <= 0) {
                        if (obj9.isSleeping()) {
                            ((boolean[])obj7)[0] = true;
                        } else {
                            double obj13 = obj9.distanceToSqr((Entity)obj6);
                            int i2 = obj13 != maxValue ? (!Double.isNaN(obj13) && !Double.isNaN(maxValue) ? Double.compare(obj13, maxValue) : 1) : 0;
                            if (i2 < 0) {
                                maxValue = obj13;
                                villager = obj9;
                            }
                        }
                    }
                }
            }
        }

        return villager;
    }

    public static void execStep739(Object obj) {
        int obj2 = ((AutoVillagerModule)obj).count722 + 1;
        ((AutoVillagerModule)obj).count722 = obj2;
        if (obj2 >= 3) {
            AutoVillagerModule.Goal obj3 = ((AutoVillagerModule)obj).goal1;
            AutoVillagerModule.Goal emeralds = AutoVillagerModule.Goal.EMERALDS;
            StringSetting stringSetting;
            if (obj3 == emeralds) {
                stringSetting = ((AutoVillagerModule)obj).stringSetting6;
            } else {
                stringSetting = ((AutoVillagerModule)obj).stringSetting7;
            }

            Object obj4 = stringSetting.getValue();
            String str = ((String)obj4).strip();
            String str2 = ("Не получается открыть сундук «" + str + "»");
            execStep54(obj, str2);
        } else {
            ((AutoVillagerModule)obj).count711 = 20;
            AutoVillagerModule.Stage plan = AutoVillagerModule.Stage.PLAN;
            execStep136(obj, plan);
        }
    }

    public static void execStep740(Object obj, Object obj2, Object obj3, Object obj4) {
        ItemStack mainHandItem = ((LocalPlayer)obj3).getMainHandItem();
        MultiPlayerGameMode gameMode = ((Minecraft)obj2).gameMode;
        InteractionHand mainHand = InteractionHand.MAIN_HAND;
        InteractionResult interactionResult = gameMode.useItemOn((LocalPlayer)obj3, mainHand, (BlockHitResult)obj4);
        boolean flag = interactionResult instanceof Success;
        if (flag) {
            SwingSource obj5 = ((Success)interactionResult).swingSource();
            SwingSource predicted = SwingSource.PREDICTED;
            if (obj5 == predicted) {
                InteractionHand mainHand2 = InteractionHand.MAIN_HAND;
                SwingAnimation interactAnimation = mainHandItem.getInteractAnimation();
                ((LocalPlayer)obj3).swing(mainHand2, interactAnimation, false);
            }
        }

        long obj6 = ((AutoVillagerModule)obj).stamp186 + 40L;
        ((AutoVillagerModule)obj).stamp190 = obj6;
        ((AutoVillagerModule)obj).count718 = -1;
        AutoVillagerModule.Stage opening = AutoVillagerModule.Stage.OPENING;
        execStep136(obj, opening);
    }

    public static void execStep741(Object obj, Object obj2) {
        Object obj3 = ((AutoVillagerModule)obj).stringSetting6.getValue();
        Object obj4 = resolveObject469((String)obj3);
        Object obj5 = ((AutoVillagerModule)obj).stringSetting7.getValue();
        Object obj6 = resolveObject469((String)obj5);
        Object obj7 = ((AutoVillagerModule)obj).state274;
        Object obj8;
        if (obj7 != null) {
            obj8 = ((AutoVillagerModule)obj).state274;
        } else {
            obj8 = ((LocalPlayer)obj2).position();
        }

        Object radiusValue = ((AutoVillagerModule)obj).radiusSetting.getValue();
        double d = ((Integer)radiusValue).intValue() + 16.0;
        BlockPos[] pos = new BlockPos[2];
        double[] doubles = new double[2];
        double maxValue = Double.MAX_VALUE;
        doubles[0] = maxValue;
        double maxValue2 = Double.MAX_VALUE;
        doubles[1] = maxValue2;
        Object obj9 = ((AutoVillagerModule)obj).state276;
        List list = LoadedChunkIndex.blockEntities((ClientLevel)((AutoVillagerModule)obj).state276);
        Vec3 vec = ((LocalPlayer)obj2).position();
        BiConsumer biConsumer = resolveBiConsumer15((Vec3)obj8, d, (String)obj4, doubles, pos, (String)obj6);
        ContainerSignScanner.scan((Level)obj9, list, vec, biConsumer);
        Object obj10 = pos[0];
        ((AutoVillagerModule)obj).state278 = obj10;
        Object obj11 = pos[1];
        ((AutoVillagerModule)obj).state279 = obj11;
    }

    public static void execStep759(Object obj, Object obj2, Object obj3) {
        if (((AutoVillagerModule)obj).count723 == 0) {
            Object radiusValue = ((AutoVillagerModule)obj).radiusSetting.getValue();
            String str = String.valueOf(radiusValue);
            String str2 = ("Нет жителей для торговли в радиусе " + str + " блоков");
            execStep54(obj, str2);
        } else if (!((AutoVillagerModule)obj).enabled221) {
            Object obj4 = ((AutoVillagerModule)obj).stringSetting8.getValue();
            String str3 = ((String)obj4).strip();
            String str4 = ("Ни у одного жителя нет сделки за изумруды на: " + str3);
            execStep54(obj, str4);
        } else {
            int obj5 = ((AutoVillagerModule)obj).count725 + 1;
            ((AutoVillagerModule)obj).count725 = obj5;
            int i = ((AutoVillagerModule)obj).count724;
            int i2;
            if (i > 0) {
                i2 = 0;
            } else {
                i2 = ((AutoVillagerModule)obj).count726 + 1;
            }

            ((AutoVillagerModule)obj).count726 = i2;
            Object empty_roundsValue = ((AutoVillagerModule)obj).empty_roundsSetting.getValue();
            int i3 = (Integer)empty_roundsValue;
            if (i3 > 0 && ((AutoVillagerModule)obj).count726 >= i3) {
                String obj6 = (i3 + " кругов подряд без покупок — сброс кд не помогает");
                execStep54(obj, obj6);
                return;
            }

            execStep824(obj);
            ((AutoVillagerModule)obj).count729 = 0;
            AutoVillagerModule.Stage leave = AutoVillagerModule.Stage.LEAVE;
            execStep136(obj, leave);
        }
    }

    public static void execStep774(Object obj, Object obj2) {
        AutoVillagerModule.Goal villager = AutoVillagerModule.Goal.VILLAGER;
        ((AutoVillagerModule)obj).goal1 = villager;
        ((AutoVillagerModule)obj).state280 = null;
        int id = ((Villager)obj2).getId();
        ((AutoVillagerModule)obj).count716 = id;
        UUID uuid = ((Villager)obj2).getUUID();
        ((AutoVillagerModule)obj).state287 = uuid;
        ((AutoVillagerModule)obj).count714 = 0;
        execStep655(obj);
    }

    public static void execStep805(Object obj, Object obj2, Object obj3, Object obj4) {
        execStep252(obj3);
        Object obj5 = resolveObject180(obj3, obj4);
        if (obj5 == null) {
            ((AutoVillagerModule)obj).count717 = 0;
        } else {
            ItemStack mainHandItem = ((LocalPlayer)obj3).getMainHandItem();
            MultiPlayerGameMode gameMode = ((Minecraft)obj2).gameMode;
            EntityHitResult entityHitResult = new EntityHitResult((Entity)obj4, (Vec3)obj5);
            InteractionHand mainHand = InteractionHand.MAIN_HAND;
            InteractionResult interactionResult = gameMode.interact((Player)obj3, (Entity)obj4, entityHitResult, mainHand);
            boolean flag = interactionResult instanceof Success;
            if (flag) {
                SwingSource obj6 = ((Success)interactionResult).swingSource();
                SwingSource predicted = SwingSource.PREDICTED;
                if (obj6 == predicted) {
                    InteractionHand mainHand2 = InteractionHand.MAIN_HAND;
                    SwingAnimation interactAnimation = mainHandItem.getInteractAnimation();
                    ((LocalPlayer)obj3).swing(mainHand2, interactAnimation, false);
                }
            }

            long obj7 = ((AutoVillagerModule)obj).stamp186 + 40L;
            ((AutoVillagerModule)obj).stamp190 = obj7;
            ((AutoVillagerModule)obj).count718 = -1;
            AutoVillagerModule.Stage opening = AutoVillagerModule.Stage.OPENING;
            execStep136(obj, opening);
        }
    }

    public static Object resolveObject632(Object obj, Object obj2) {
        ClientLevel level = ((Minecraft)obj2).level;
        int i = ((AutoVillagerModule)obj).count716;
        Entity entity = level.getEntity(i);
        boolean flag = entity instanceof Villager;
        if (flag) {
            Villager obj3 = (Villager)entity;
            if (obj3.isAlive()) {
                UUID uuid = obj3.getUUID();
                Object obj4 = ((AutoVillagerModule)obj).state287;
                if (uuid.equals(obj4)) {
                    return obj3;
                }
            }
        }

        return null;
    }

    public static void execStep824(Object obj) {
        ((AutoVillagerModule)obj).tracked23.clear();
        ((AutoVillagerModule)obj).table76.clear();
        ((AutoVillagerModule)obj).enabled221 = false;
        ((AutoVillagerModule)obj).count724 = 0;
        ((AutoVillagerModule)obj).count723 = 0;
    }

    public static int calcNum148(Object obj) {
        Object obj2 = obj;
        int i = 0;

        for (int i2 = 0; i2 < 2; i2++) {
            ItemStack item = ((MerchantMenu)obj2).getSlot(i2).getItem();
            if (emeraldImpl(item)) {
                int count = item.getCount();
                i += count;
            }
        }

        return i;
    }

    public static Object resolveObject662(Object obj, Object obj2, Object obj3, Object obj4) {
        Object obj5 = obj2;
        Object obj6 = obj3;
        Object obj7 = obj4;
        double d = ((LocalPlayer)obj3).blockInteractionRange() - 0.8;
        Object obj8 = ((AutoVillagerModule)obj).state280;
        Object obj9 = resolveObject538(obj2, obj8);
        ArrayList list = new ArrayList((Collection)obj9);
        Comparator comparator = Comparator.comparingDouble(resolveToDoubleFunction24((Level)obj2, (Vec3)obj4));
        list.sort(comparator);

        for (Object obj10 : list) {
            BlockPos obj11 = (BlockPos)obj10;
            Object obj12 = resolveObject194(obj5, obj11);
            Vec3 center = ((AABB)obj12).getCenter();
            Vec3 vec = InteractionPositionCandidates.closestPoint(((AABB)obj12).deflate(0.05), (Vec3)obj7);
            double x = center.x;
            double d2 = ((AABB)obj12).maxY - 0.05;
            double z = center.z;
            Vec3 vec3 = new Vec3(x, d2, z);

            for (Object obj13 : List.of(vec, vec3, center)) {
                Vec3 obj14 = (Vec3)obj13;
                double d3 = obj14.distanceTo((Vec3)obj7);
                int i = d3 != d ? (!Double.isNaN(d3) && !Double.isNaN(d) ? Double.compare(d3, d) : -1) : 0;
                if (i <= 0) {
                    Vec3 obj15 = obj14.subtract((Vec3)obj7).normalize().scale(0.1);
                    Vec3 vec2 = obj14.add(obj15);
                    Block outline = Block.OUTLINE;
                    Fluid none = Fluid.NONE;
                    ClipContext clipContext = new ClipContext((Vec3)obj7, vec2, outline, none, (Entity)obj6);
                    BlockHitResult blockHitResult = ((Level)obj5).clip(clipContext);
                    Type type = blockHitResult.getType();
                    Type block = Type.BLOCK;
                    if (type == block) {
                        BlockPos blockPos = blockHitResult.getBlockPos();
                        if (list.contains(blockPos)) {
                            return obj14;
                        }
                    }
                }
            }
        }

        return null;
    }

    public static void execStep872(Object obj, Object obj2, Object obj3) {
        int obj4 = ((AutoVillagerModule)obj).goal1.ordinal();
        switch (obj4) {
            case 1:
            case 2:
                execStep739(obj);
                break;
            case 3:
                execStep664(obj);
                break;
            case 4:
                int obj5 = ((AutoVillagerModule)obj).count715 + 1;
                ((AutoVillagerModule)obj).count715 = obj5;
                if (obj5 >= 3) {
                    execStep54(obj, "Не получается вернуться к месту старта");
                    return;
                }

                BlockPos obj6 = BlockPos.containing((Position)((AutoVillagerModule)obj).state274);
                execStep631(obj, obj6, 1.0);
                break;
            default:
                AutoVillagerModule.Stage plan = AutoVillagerModule.Stage.PLAN;
                execStep136(obj, plan);
        }
    }

    public static int calcNum157(Object obj, Object obj2) {
        Object obj3 = obj;
        Object obj4 = obj2;

        for (int i = 0; i < 36; i++) {
            ItemStack item = ((Inventory)obj3).getItem(i);
            if (((Predicate)obj4).test(item)) {
                return i;
            }
        }

        return -1;
    }

    public static boolean evalCheck393(Object obj, Object obj2, Object obj3) {
        ResourceKey obj4 = ((Minecraft)obj2).level.dimension();
        Object obj5 = ((AutoVillagerModule)obj).state275;
        if (!obj4.equals(obj5)) {
            return false;
        }

        Vec3 obj6 = ((LocalPlayer)obj3).position();
        Object obj7 = ((AutoVillagerModule)obj).state274;
        double d = obj6.distanceTo((Vec3)obj7);
        int i = d != 200.0 ? (!Double.isNaN(d) && !Double.isNaN(200.0) ? Double.compare(d, 200.0) : 1) : 0;
        if (i > 0) {
            return false;
        }

        if (((AutoVillagerModule)obj).count712 < 0) {
            return true;
        }

        int obj8 = AnarchyServerContext.anarchy();
        int i2 = ((AutoVillagerModule)obj).count712;
        return obj8 == i2;
    }

    public static Object resolveObject49(Object obj, Object obj2, Object obj3) {
        Object obj4 = obj;
        Object obj5 = obj2;
        Object obj6 = obj3;
        Object obj7 = null;
        Object obj8 = ((AutoVillagerModule)obj).state280;

        for (Object obj9 : (List)resolveObject538(obj2, obj8)) {
            BlockPos obj10 = (BlockPos)obj9;
            if (obj7 == null) {
                obj7 = resolveObject194(obj5, obj10);
            } else {
                Object obj11 = resolveObject194(obj5, obj10);
                obj7 = ((AABB)obj7).minmax((AABB)obj11);
            }
        }

        HashMap obj12 = new HashMap();

        for (Object obj13 : (List)resolveObject215(obj5, obj7)) {
            BlockPos obj14 = (BlockPos)obj13;
            Vec3 vec = Vec3.atBottomCenterOf(obj14);
            double eyeHeight = ((LocalPlayer)obj6).getEyeHeight();
            Vec3 vec2 = vec.add(0.0, eyeHeight, 0.0);
            if (resolveObject662(obj4, obj5, obj6, vec2) != null) {
                Float obj15 = 0.0F;
                obj12.put(obj14, obj15);
            }
        }

        return obj12;
    }

    public static Object resolveObject161(Object obj) {
        float xRot = ((LocalPlayer)obj).getXRot();
        float yRot = ((LocalPlayer)obj).getYRot();
        return LookRotation.directionImpl(new LookRotation(xRot, yRot), 0.0);
    }

    public static Object resolveObject215(Object obj, Object obj2) {
        int obj3 = Mth.floor(((AABB)obj2).minX) - 4;
        int i = Mth.floor(((AABB)obj2).minY) - 4;
        int i2 = Mth.floor(((AABB)obj2).minZ) - 4;
        int i3 = Mth.floor(((AABB)obj2).maxX) + 4;
        int i4 = Mth.floor(((AABB)obj2).maxY) + 1;
        int i5 = Mth.floor(((AABB)obj2).maxZ) + 4;
        return NavigationCostField.resolveList25((Level)obj, obj3, i, i2, i3, i4, i5);
    }

    public static void execStep252(Object obj) {
        Inventory inventory = ((LocalPlayer)obj).getInventory();
        if (evalCheck382(inventory.getSelectedItem())) {
            int obj2 = 0;

            while (true) {
                int selectionSize = Inventory.getSelectionSize();
                if (obj2 >= selectionSize) {
                    return;
                }

                if (!evalCheck382(inventory.getItem(obj2))) {
                    inventory.setSelectedSlot(obj2);
                    return;
                }

                obj2++;
            }
        }
    }

    public static void execStep513(Object obj) {
        AutoVillagerModule.Goal obj2 = ((AutoVillagerModule)obj).goal1;
        AutoVillagerModule.Goal villager = AutoVillagerModule.Goal.VILLAGER;
        if (obj2 == villager) {
            if (((AutoVillagerModule)obj).state287 != null) {
                Set obj3 = ((AutoVillagerModule)obj).tracked23;
                Object obj4 = ((AutoVillagerModule)obj).state287;
                obj3.add(obj4);
            }

            ((AutoVillagerModule)obj).count711 = 10;
            AutoVillagerModule.Stage plan = AutoVillagerModule.Stage.PLAN;
            execStep136(obj, plan);
        } else {
            execStep739(obj);
        }
    }

    public static boolean evalCheck237(Object obj) {
        if (((Villager)obj).isAlive() && !((Villager)obj).isBaby()) {
            Holder obj2 = ((Villager)obj).getVillagerData().profession();
            ResourceKey none = VillagerProfession.NONE;
            if (obj2.is(none)) {
                return false;
            }

            ResourceKey nitwit = VillagerProfession.NITWIT;
            return !obj2.is(nitwit);
        } else {
            return false;
        }
    }

    public static void execStep631(Object obj, Object obj2, double d) {
        LocalPlayer player = Minecraft.getInstance().player;
        ((AutoVillagerModule)obj).state281 = obj2;
        ((AutoVillagerModule)obj).coord178 = d;
        ((AutoVillagerModule)obj).enabled219 = false;
        ((AutoVillagerModule)obj).count713 = 0;
        double d2;
        if (player == null) {
            d2 = 0.0;
        } else {
            d2 = Math.sqrt(player.blockPosition().distSqr((Vec3i)obj2));
        }

        long obj3 = ((AutoVillagerModule)obj).stamp186 + 200L;
        long l = Math.round(d2 * 8.0);
        long l2 = obj3 + l;
        ((AutoVillagerModule)obj).stamp188 = l2;
        execStep152(obj, player);
        AutoVillagerModule.Stage walk = AutoVillagerModule.Stage.WALK;
        execStep136(obj, walk);
    }

    public static Object resolveObject504(Object obj, Object obj2, Object obj3, Object obj4, double d, boolean flag) {
        Object obj5 = obj;
        Object obj6 = obj2;
        Object obj7 = obj3;
        double d2 = d;
        boolean flag2 = flag;
        Vec3 center = ((AABB)obj4).getCenter();
        double x = center.x;
        double d3 = ((AABB)obj4).maxY - 0.25;
        double z = center.z;
        Vec3 vec3 = new Vec3(x, d3, z);
        double x2 = center.x;
        double d4 = ((AABB)obj4).minY + 0.35;
        double z2 = center.z;
        Vec3 vec32 = new Vec3(x2, d4, z2);

        for (Object obj8 : List.of(center, vec3, vec32)) {
            Vec3 obj9 = (Vec3)obj8;
            double d5 = obj9.distanceTo((Vec3)obj7);
            int i = d5 != d2 ? (!Double.isNaN(d5) && !Double.isNaN(d2) ? Double.compare(d5, d2) : 1) : 0;
            if (i <= 0 && (!flag2 || evalCheck215(obj5, obj6, obj7, obj9))) {
                return obj9;
            }
        }

        return null;
    }

    public static Object resolveObject538(Object obj, Object obj2) {
        BlockState blockState = ((Level)obj).getBlockState((BlockPos)obj2);
        EnumProperty type = ChestBlock.TYPE;
        if (blockState.hasProperty(type)) {
            EnumProperty type2 = ChestBlock.TYPE;
            Comparable comparable = blockState.getValue(type2);
            ChestType single = ChestType.SINGLE;
            if (comparable != single) {
                Direction connectedDirection = ChestBlock.getConnectedDirection(blockState);
                BlockPos pos = ((BlockPos)obj2).relative(connectedDirection);
                net.minecraft.world.level.block.Block block = ((Level)obj).getBlockState(pos).getBlock();
                net.minecraft.world.level.block.Block block2 = blockState.getBlock();
                List list;
                if (block == block2) {
                    list = List.of(obj2, pos);
                } else {
                    list = List.of(obj2);
                }

                return list;
            }
        }

        return List.of(obj2);
    }

    public static boolean evalCheck215(Object obj, Object obj2, Object obj3, Object obj4) {
        Block outline = Block.OUTLINE;
        Fluid none = Fluid.NONE;
        ClipContext clipContext = new ClipContext((Vec3)obj3, (Vec3)obj4, outline, none, (Entity)obj2);
        Type type = ((Level)obj).clip(clipContext).getType();
        Type miss = Type.MISS;
        return type == miss;
    }

    public static boolean evalCheck382(Object obj) {
        Item nameTag = Items.NAME_TAG;
        if (((ItemStack)obj).is(nameTag)) {
            return true;
        }

        Item lead = Items.LEAD;
        return ((ItemStack)obj).is(lead) ? true : ((ItemStack)obj).getItem() instanceof SpawnEggItem;
    }

    public static Predicate<ItemStack> makeReturn311(AutoVillagerModule autoVillagerModule) {
        return (_p0) -> AutoVillagerModule.readValue581(autoVillagerModule, (ItemStack)_p0);
    }

    public static ToDoubleFunction makeReturn312(NavigationCostField navigationCostField) {
        return (_p0) -> navigationCostField.cost((BlockPos)_p0);
    }

    public static ToDoubleFunction makeReturn313(Level level, Vec3 vec) {
        return (_p0) -> AutoVillagerModule.readValue582(level, vec, (BlockPos)_p0);
    }

    public static Predicate<ItemStack> makeReturn314(AutoVillagerModule autoVillagerModule) {
        return (_p0) -> AutoVillagerModule.readValue581(autoVillagerModule, (ItemStack)_p0);
    }

    public static BiConsumer<RandomizableContainerBlockEntity, String> makeReturn315(
        Vec3 vec, double d, String str, double[] doubles, BlockPos[] pos, String str2
    ) {
        return (_p0, _p1) -> {
            AutoVillagerModule.writeValue412(
            vec, d, str, doubles, pos, str2, (RandomizableContainerBlockEntity)_p0, (String)_p1
            );
        };
    }

    public static Predicate<ItemStack> makeReturn316(AutoVillagerModule autoVillagerModule) {
        return (_p0) -> AutoVillagerModule.readValue581(autoVillagerModule, (ItemStack)_p0);
    }

    public static Predicate<ItemStack> makeReturn317(AutoVillagerModule autoVillagerModule) {
        return (_p0) -> AutoVillagerModule.readValue581(autoVillagerModule, (ItemStack)_p0);
    }

    public static boolean readValue577() {
        return lmb_new_0();
    }

    public static boolean readValue578() {
        return lmb_new_1();
    }

    public static boolean readValue579() {
        return lmb_new_2();
    }

    public static boolean readValue580(ItemStack stack) {
        return emerald(stack);
    }

    public static boolean readValue581(AutoVillagerModule autoVillagerModule, ItemStack stack) {
        return autoVillagerModule.wanted(stack);
    }

    public static double readValue582(Level level, Vec3 vec, BlockPos pos) {
        return lmb_chest_point_0(level, vec, pos);
    }

    public static void writeValue412(
        Vec3 vec, double d, String str, double[] doubles, BlockPos[] pos, String str2, RandomizableContainerBlockEntity randomizableContainerBlockEntity, String str3
    ) {
        lmb_find_chests_0(vec, d, str, doubles, pos, str2, randomizableContainerBlockEntity, str3);
    }

    public enum Goal {
        NONE,
        EMERALDS,
        DEPOSIT,
        VILLAGER,
        HOME;

        public static Object resolveObject675(Object obj) {
            Enum obj2 = Enum.valueOf(AutoVillagerModule.Goal.class, (String)obj);
            return (AutoVillagerModule.Goal)obj2;
        }

        public static Object resolveObject227() {
            return (AutoVillagerModule.Goal[])values().clone();
        }

        public static Object resolveObject466() {
            AutoVillagerModule.Goal[] obj = new AutoVillagerModule.Goal[5];
            AutoVillagerModule.Goal none = NONE;
            obj[0] = none;
            AutoVillagerModule.Goal emeralds = EMERALDS;
            obj[1] = emeralds;
            AutoVillagerModule.Goal deposit = DEPOSIT;
            obj[2] = deposit;
            AutoVillagerModule.Goal villager = VILLAGER;
            obj[3] = villager;
            AutoVillagerModule.Goal home = HOME;
            obj[4] = home;
            return obj;
        }
    }

    public enum Stage {
        START,
        PLAN,
        WALK,
        AIM,
        OPENING,
        CHEST,
        TRADE,
        LEAVE,
        HUB,
        REJOIN;

        public static Object resolveObject375(Object obj) {
            Enum obj2 = Enum.valueOf(AutoVillagerModule.Stage.class, (String)obj);
            return (AutoVillagerModule.Stage)obj2;
        }

        public static Object resolveObject152() {
            return (AutoVillagerModule.Stage[])values().clone();
        }

        public static Object resolveObject50() {
            AutoVillagerModule.Stage[] obj = new AutoVillagerModule.Stage[10];
            AutoVillagerModule.Stage start = START;
            obj[0] = start;
            AutoVillagerModule.Stage plan = PLAN;
            obj[1] = plan;
            AutoVillagerModule.Stage walk = WALK;
            obj[2] = walk;
            AutoVillagerModule.Stage aim = AIM;
            obj[3] = aim;
            AutoVillagerModule.Stage opening = OPENING;
            obj[4] = opening;
            AutoVillagerModule.Stage chest = CHEST;
            obj[5] = chest;
            AutoVillagerModule.Stage trade = TRADE;
            obj[6] = trade;
            AutoVillagerModule.Stage leave = LEAVE;
            obj[7] = leave;
            AutoVillagerModule.Stage hub = HUB;
            obj[8] = hub;
            AutoVillagerModule.Stage rejoin = REJOIN;
            obj[9] = rejoin;
            return obj;
        }
    }
}
