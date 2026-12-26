package ru.veylance.client.module.misc;
import ru.veylance.client.util.AnarchyServerContext;
import ru.veylance.client.module.BooleanSetting;
import ru.veylance.client.module.ClientModule;
import ru.veylance.client.gui.FontRenderer;
import ru.veylance.client.module.movement.InventoryMoveModule;
import ru.veylance.client.module.combat.killaura.LookRotation;
import ru.veylance.client.module.ModuleCategory;
import ru.veylance.client.module.ModuleRegistry;
import ru.veylance.client.module.combat.killaura.MouseRotationQuantizer;
import ru.veylance.client.hud.NotificationsHudWidget;
import ru.veylance.client.util.QueuedCommandScheduler;
import ru.veylance.client.module.combat.killaura.RotationController;
import ru.veylance.client.module.SliderSetting;
import ru.veylance.client.module.StringSetting;
import ru.veylance.client.gui.WidgetDrawing;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.BooleanSupplier;
import java.util.function.Predicate;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.ClientInput;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.DefaultedRegistry;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.Holder.Reference;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ServerboundContainerClosePacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemInstance;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.item.component.SwingAnimation;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import ru.veylance.mixin.ClientInputAccessor;
import ru.veylance.mixin.LocalPlayerAccessor1;

public final class AutoReznyaModule extends ClientModule implements HudElement {
    private static final double coord166 = -61.0;
    private static final double coord167 = 43.0;
    private static final double coord168 = 0.0;
    private static final double coord169 = 96.0;
    private static final double coord170 = 62.0;
    private static final Object state266;
    private static final Object state267;
    private static final Item[] itemArray2;
    private static final EquipmentSlot[] equipmentSlotArray5;
    private static final Object state268;
    private static final Object state269;
    private final StringSetting events_commandSetting;
    private final StringSetting event_keywordSetting;
    private final SliderSetting anarchySetting;
    private final SliderSetting reachSetting;
    private final SliderSetting leave_healthSetting;
    private final SliderSetting hub_secondsSetting;
    private final BooleanSetting showhudSetting;
    private AutoReznyaModule.Stage stage1;
    private AutoReznyaModule.Use use1;
    private Object state270;
    private Object state271;
    private String label325;
    private long stamp182;
    private long stamp183;
    private long stamp184;
    private int count668;
    private int count669;
    private int count670;
    private int count671;
    private int count672;
    private boolean enabled215;
    private boolean enabled216;
    private Object state272;
    private int count673;
    private volatile Object state273;
    private volatile boolean enabled217;
    private volatile float ratio1276;
    private boolean enabled218;
    private float ratio1277;
    private float ratio1278;
    private final float[] ratioArray90;

    @Override
    public boolean isListed() {
        Object instance = this;
        return false;
        }

    public AutoReznyaModule() {
        super("autoreznya", "Auto Reznya", ModuleCategory.MISC, "hud-box", 0.0F, false);
        this.events_commandSetting = (StringSetting)this.addSetting(new StringSetting("events_command", "Команда меню ивентов", "events"));
        this.event_keywordSetting = (StringSetting)this.addSetting(new StringSetting("event_keyword", "Название ивента", "резня"));
        this.anarchySetting = (SliderSetting)this.addSetting(new SliderSetting("anarchy", "Анархия вручную (0 — из меню)", 0, 999, 1, 0, ""));
        this.reachSetting = (SliderSetting)this.addSetting(new SliderSetting("reach", "Дальность удара", 30, 60, 1, 55, "/10"));
        this.leave_healthSetting = (SliderSetting)this.addSetting(new SliderSetting("leave_health", "Выход в /hub при хп", 1, 19, 1, 5, ""));
        this.hub_secondsSetting = (SliderSetting)this.addSetting(new SliderSetting("hub_seconds", "Сколько сидеть в хабе", 3, 60, 1, 10, "с"));
        this.showhudSetting = (BooleanSetting)this.addSetting(new BooleanSetting("showhud", "Информация на экране", true));
        this.stage1 = AutoReznyaModule.Stage.CHECK;
        this.use1 = AutoReznyaModule.Use.NONE;
        this.label325 = "Выключено";
        this.count668 = -1;
        this.count673 = -1;
        this.ratioArray90 = new float[1];
        StringSetting events_commandSetting = this.events_commandSetting;
        BooleanSupplier booleanSupplier = resolveBooleanSupplier68();
        events_commandSetting.setVisibility(booleanSupplier);
        StringSetting event_keywordSetting = this.event_keywordSetting;
        BooleanSupplier booleanSupplier2 = resolveBooleanSupplier36();
        event_keywordSetting.setVisibility(booleanSupplier2);
    }

    @Override
    protected void onEnable() {
        Object instance = this;
        execStep612(instance);
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        ((AutoReznyaModule)instance).state270 = player;
        ClientLevel level = minecraft.level;
        ((AutoReznyaModule)instance).state271 = level;
        ((AutoReznyaModule)instance).label325 = "Начинаю";
        }

    @Override
    protected void onDisable() {
        onDisableImpl(this);
    }

    @Override
    public void tick(Minecraft mc) {
        tickImpl(this, mc);
    }

    public static void steer(LocalPlayer var0_arg) {
        Object obj = var0_arg;
        ModuleRegistry instance = ModuleRegistry.INSTANCE;
        Class<AutoReznyaModule> clazz = AutoReznyaModule.class;
        ClientModule clientModule = instance.getByClass(clazz);
        boolean flag = clientModule instanceof AutoReznyaModule;
        if (flag) {
            AutoReznyaModule obj2 = (AutoReznyaModule)clientModule;
            if (obj2.isEnabled()) {
                Object obj3 = obj2.state270;
                if (obj == obj3) {
                    Object obj4 = obj2.state273;
                    if (obj4 == null) {
                        return;
                    }

                    double x = ((Vec3)obj4).x;
                    double x2 = ((LocalPlayer)obj).getX();
                    double d = x - x2;
                    double z = ((Vec3)obj4).z;
                    double z2 = ((LocalPlayer)obj).getZ();
                    double d2 = z - z2;
                    double d3 = d * d;
                    double d4 = d2 * d2;
                    double d5 = d3 + d4;
                    int i = d5 != 0.04 ? (!Double.isNaN(d5) && !Double.isNaN(0.04) ? Double.compare(d5, 0.04) : 1) : 0;
                    if (i < 0) {
                        return;
                    }

                    float obj5 = (float)Math.toDegrees(Math.atan2(d2, d)) - 90.0F;
                    float f = obj2.ratio1276;
                    float f2 = Mth.wrapDegrees(obj5 - f);
                    float f3 = (float) (Math.PI / 180.0);
                    float f4 = f2 * f3;
                    float f5 = Mth.cos(f4);
                    float f6 = Mth.sin(f4);
                    int i2 = f5 != 0.38F ? (!Float.isNaN(f5) && !Float.isNaN(0.38F) ? Float.compare(f5, 0.38F) : -1) : 0;
                    byte b;
                    if (i2 > 0) {
                        b = 1;
                    } else {
                        float obj6 = -0.38F;
                        int i3 = f5 != obj6 ? (!Float.isNaN(f5) && !Float.isNaN(obj6) ? Float.compare(f5, obj6) : 1) : 0;
                        if (i3 < 0) {
                            b = -1;
                        } else {
                            b = 0;
                        }
                    }

                    int obj7 = f6 != 0.38F ? (!Float.isNaN(f6) && !Float.isNaN(0.38F) ? Float.compare(f6, 0.38F) : -1) : 0;
                    byte b2;
                    if (obj7 > 0) {
                        b2 = -1;
                    } else {
                        float obj8 = -0.38F;
                        int i4 = f6 != obj8 ? (!Float.isNaN(f6) && !Float.isNaN(obj8) ? Float.compare(f6, obj8) : 1) : 0;
                        if (i4 < 0) {
                            b2 = 1;
                        } else {
                            b2 = 0;
                        }
                    }

                    if (b == 0 && b2 == 0) {
                        b = 1;
                    }

                    float obj9 = b2;
                    float f7 = b;
                    Vec2 vec2 = new Vec2(obj9, f7).normalized();
                    boolean flag2;
                    if (((LocalPlayer)obj).horizontalCollision && ((LocalPlayer)obj).onGround()) {
                        flag2 = true;
                    } else {
                        flag2 = false;
                    }

                    boolean obj10 = obj2.enabled217;
                    boolean flag4;
                    boolean flag3;
                    if (obj10 && b > 0) {
                        flag3 = true;
                        flag4 = true;
                    } else {
                        flag3 = false;
                        flag4 = false;
                    }

                    ClientInput input = ((LocalPlayer)obj).input;
                    boolean flag5 = b > 0;
                    boolean flag6 = b < 0;
                    boolean flag7 = b2 > 0;
                    boolean flag8 = b2 < 0;
                    Input keyPresses = new Input(flag5, flag6, flag7, flag8, flag2, false, flag3);
                    input.keyPresses = keyPresses;
                    ((ClientInputAccessor)((LocalPlayer)obj).input).veylance$setMoveVector(vec2);
                    if (flag4) {
                        ((LocalPlayer)obj).setSprinting(true);
                    }

                    return;
                }
            }
        }
        }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
        extractRenderStateImpl(this, graphics, deltaTracker);
    }

    private static void lmb_select_0(Minecraft var0_arg, int i, int i2, int i3, LocalPlayer var4_arg) {
        Object obj = var0_arg;
        Object obj2 = var4_arg;
        MultiPlayerGameMode gameMode = ((Minecraft)obj).gameMode;
        ContainerInput swap = ContainerInput.SWAP;
        gameMode.handleContainerInput(i, i2, i3, swap, (Player)obj2);
        }

    private static boolean lmb_supplies_4(ItemStack var0_arg) {
        Object obj = var0_arg;
        Item goldenCarrot = Items.GOLDEN_CARROT;
        return ((ItemStack)obj).is(goldenCarrot);
        }

    private static boolean lmb_supplies_3(ItemStack var0_arg) {
        Object obj = var0_arg;
        Item goldenCarrot = Items.GOLDEN_CARROT;
        return ((ItemStack)obj).is(goldenCarrot);
        }

    private static boolean lmb_supplies_2(LocalPlayer var0_arg, ItemStack var1_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        Holder strength = MobEffects.STRENGTH;
        if (!evalCheck310(obj, strength)) {
            Holder strength2 = MobEffects.STRENGTH;
            if (runStep366(obj2, strength2)) {
                return true;
            }
        }

        Holder speed = MobEffects.SPEED;
        if (evalCheck310(obj, speed)) {
            return false;
        }

        Holder speed2 = MobEffects.SPEED;
        return runStep366(obj2, speed2);
        }

    private static void lmb_supplies_1(Minecraft var0_arg, int i, int i2, LocalPlayer var3_arg) {
        Object obj = var0_arg;
        Object obj2 = var3_arg;
        MultiPlayerGameMode gameMode = ((Minecraft)obj).gameMode;
        ContainerInput swap = ContainerInput.SWAP;
        gameMode.handleContainerInput(i, i2, 40, swap, (Player)obj2);
        }

    private static boolean lmb_supplies_0(ItemStack var0_arg) {
        Object obj = var0_arg;
        Item totemOfUndying = Items.TOTEM_OF_UNDYING;
        return ((ItemStack)obj).is(totemOfUndying);
        }

    private static boolean lmb_attack_0(ItemStack var0_arg) {
        Object obj = var0_arg;
        Item netheriteSword = Items.NETHERITE_SWORD;
        return ((ItemStack)obj).is(netheriteSword);
        }

    private static boolean lmb_arena_0(LocalPlayer var0_arg, LivingEntity var1_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        if (obj2 == null) {
            return false;
        }

        double obj3 = calcScalar83(obj, obj2);
        int i = obj3 != 2.6 ? (!Double.isNaN(obj3) && !Double.isNaN(2.6) ? Double.compare(obj3, 2.6) : 1) : 0;
        return i < 0;
        }

    private static void lmb_check_1(Minecraft var0_arg, int i, int i2, LocalPlayer var3_arg) {
        Object obj = var0_arg;
        Object obj2 = var3_arg;
        MultiPlayerGameMode gameMode = ((Minecraft)obj).gameMode;
        ContainerInput quickMove = ContainerInput.QUICK_MOVE;
        gameMode.handleContainerInput(i, i2, 0, quickMove, (Player)obj2);
        }

    private static boolean lmb_check_0(Item var0_arg, ItemStack var1_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        return ((ItemStack)obj2).is((Item)obj);
        }

    private static boolean lmb_missing_gear_4(ItemStack var0_arg) {
        Object obj = var0_arg;
        Item totemOfUndying = Items.TOTEM_OF_UNDYING;
        return ((ItemStack)obj).is(totemOfUndying);
        }

    private static boolean lmb_missing_gear_3(ItemStack var0_arg) {
        Object obj = var0_arg;
        Holder strength = MobEffects.STRENGTH;
        if (runStep366(obj, strength)) {
            return true;
        }

        Holder speed = MobEffects.SPEED;
        return runStep366(obj, speed);
        }

    private static boolean lmb_missing_gear_2(ItemStack var0_arg) {
        Object obj = var0_arg;
        Item goldenCarrot = Items.GOLDEN_CARROT;
        return ((ItemStack)obj).is(goldenCarrot);
        }

    private static boolean lmb_missing_gear_1(ItemStack var0_arg) {
        Object obj = var0_arg;
        Item netheriteSword = Items.NETHERITE_SWORD;
        return ((ItemStack)obj).is(netheriteSword);
        }

    private static boolean lmb_missing_gear_0(Item var0_arg, Reference var1_arg, ItemStack var2_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        Object obj3 = var2_arg;
        return ((ItemStack)obj3).is((Item)obj)
            && obj2 != null
            && EnchantmentHelper.getItemEnchantmentLevel((Holder<Enchantment>)obj2, (ItemInstance)obj3) >= 4;
        }

    private static boolean lmb_new_1() {
        return true;
        }

    private static boolean lmb_new_0() {
        return true;
        }

    private static BooleanSupplier resolveBooleanSupplier68() {
        return ((BooleanSupplier)(() -> AutoReznyaModule.readValue1169()));
    }

    private static BooleanSupplier resolveBooleanSupplier36() {
        return ((BooleanSupplier)(() -> AutoReznyaModule.readValue1170()));
    }

    private static Predicate<ItemStack> resolvePredicate196(Item item, Reference reference) {
        return makeReturn521(item, reference);
    }

    private static Predicate<ItemStack> resolvePredicate127() {
        return ((Predicate)((_p0) -> AutoReznyaModule.readValue1172((ItemStack)_p0)));
    }

    private static Predicate<ItemStack> resolvePredicate97() {
        return ((Predicate)((_p0) -> AutoReznyaModule.readValue1173((ItemStack)_p0)));
    }

    private static Predicate<ItemStack> resolvePredicate182() {
        return ((Predicate)((_p0) -> AutoReznyaModule.readValue1174((ItemStack)_p0)));
    }

    private static Predicate<ItemStack> resolvePredicate174() {
        return ((Predicate)((_p0) -> AutoReznyaModule.readValue1175((ItemStack)_p0)));
    }

    private static Predicate<ItemStack> resolvePredicate10(Item item) {
        return makeReturn522(item);
    }

    private static Runnable resolveRunnable229(Minecraft mc, int i, int i2, LocalPlayer player) {
        return makeReturn523(mc, i, i2, player);
    }

    private static Predicate<LivingEntity> resolvePredicate192(LocalPlayer player) {
        return makeReturn524(player);
    }

    private static Predicate<ItemStack> resolvePredicate148() {
        return ((Predicate)((_p0) -> AutoReznyaModule.readValue1178((ItemStack)_p0)));
    }

    private static Predicate<ItemStack> resolvePredicate133() {
        return ((Predicate)((_p0) -> AutoReznyaModule.readValue1179((ItemStack)_p0)));
    }

    private static Runnable resolveRunnable199(Minecraft mc, int i, int i2, LocalPlayer player) {
        return makeReturn525(mc, i, i2, player);
    }

    private static Predicate<ItemStack> resolvePredicate194(LocalPlayer player) {
        return makeReturn526(player);
    }

    private static Predicate<ItemStack> resolvePredicate114() {
        return ((Predicate)((_p0) -> AutoReznyaModule.readValue1181((ItemStack)_p0)));
    }

    private static Predicate<ItemStack> resolvePredicate103() {
        return ((Predicate)((_p0) -> AutoReznyaModule.readValue1182((ItemStack)_p0)));
    }

    private static Runnable resolveRunnable207(Minecraft mc, int i, int i2, int i3, LocalPlayer player) {
        return makeReturn527(mc, i, i2, i3, player);
    }

    public static void extractRenderStateImpl(Object instance, Object obj, Object obj2) {
        Minecraft minecraft = Minecraft.getInstance();
        if (((AutoReznyaModule)instance).isEnabled() && minecraft.player != null && !minecraft.gui.hud.isHidden()) {
            Object showhudValue = ((AutoReznyaModule)instance).showhudSetting.getValue();
            if ((Boolean)showhudValue) {
                FontRenderer.Face obj3 = WidgetDrawing.face24;
                int i = WidgetDrawing.accent();
                WidgetDrawing.text((GuiGraphicsExtractor)obj, obj3, "Auto Reznya", 6.0F, 10.0F, 10.0F, i);
                FontRenderer.Face face = WidgetDrawing.face23;
                String str = ((AutoReznyaModule)instance).label325;
                int i2 = WidgetDrawing.white(0.9F);
                WidgetDrawing.text((GuiGraphicsExtractor)obj, face, str, 6.0F, 22.0F, 10.0F, i2);
                FontRenderer.Face face2 = WidgetDrawing.face23;
                int i3 = ((AutoReznyaModule)instance).count668;
                Object obj4;
                if (i3 > 0) {
                    obj4 = ((AutoReznyaModule)instance).count668;
                } else {
                    obj4 = "?";
                }

                String obj5 = String.valueOf(obj4);
                int i4 = ((AutoReznyaModule)instance).count672;
                String str2 = ("Анархия: " + obj5 + " · Ударов: " + i4);
                int i5 = WidgetDrawing.white(0.9F);
                WidgetDrawing.text((GuiGraphicsExtractor)obj, face2, str2, 6.0F, 34.0F, 10.0F, i5);
                return;
            }
        }
    }

    public static void onDisableImpl(Object instance) {
        execStep194(instance);
        RotationController.process264(instance);
        execStep612(instance);
        ((AutoReznyaModule)instance).label325 = "Выключено";
    }

    public static void tickImpl(Object instance, Object obj) {
        LocalPlayer player = ((Minecraft)obj).player;
        ((AutoReznyaModule)instance).state273 = null;
        ((AutoReznyaModule)instance).enabled217 = false;
        if (player != null && ((Minecraft)obj).level != null && ((Minecraft)obj).gameMode != null) {
            long obj2 = ((AutoReznyaModule)instance).stamp182 + 1L;
            ((AutoReznyaModule)instance).stamp182 = obj2;
            ((AutoReznyaModule)instance).state270 = player;
            float yRot = player.getYRot();
            ((AutoReznyaModule)instance).ratio1276 = yRot;
            Object obj3 = null;
            if (((AutoReznyaModule)instance).count670 > 0) {
                int obj4 = ((AutoReznyaModule)instance).count670 - 1;
                ((AutoReznyaModule)instance).count670 = obj4;
            }

            if (!player.isAlive()) {
                execStep194(instance);
                ((AutoReznyaModule)instance).label325 = "Умер — возрождаюсь";
                if (player.deathTime > 20 && ((AutoReznyaModule)instance).count670 == 0) {
                    player.respawn();
                    ((Minecraft)obj).gui.setScreen((Screen)null);
                    ((AutoReznyaModule)instance).count670 = 40;
                    AutoReznyaModule.Stage check = AutoReznyaModule.Stage.CHECK;
                    execStep836(instance, check);
                }

                execStep514(instance, player, null);
            } else {
                label77: {
                    AutoReznyaModule.Stage obj5 = ((AutoReznyaModule)instance).stage1;
                    AutoReznyaModule.Stage arena = AutoReznyaModule.Stage.ARENA;
                    if (obj5 != arena) {
                        AutoReznyaModule.Stage obj6 = ((AutoReznyaModule)instance).stage1;
                        AutoReznyaModule.Stage portal = AutoReznyaModule.Stage.PORTAL;
                        if (obj6 != portal) {
                            break label77;
                        }
                    }

                    float health = player.getHealth();
                    Object leave_healthValue = ((AutoReznyaModule)instance).leave_healthSetting.getValue();
                    float f = ((Integer)leave_healthValue).intValue();
                    int i = health != f ? (!Float.isNaN(health) && !Float.isNaN(f) ? Float.compare(health, f) : 1) : 0;
                    if (i <= 0) {
                        execStep194(instance);
                        execStep917(instance, obj, "hub");
                        NotificationsHudWidget.icon("Auto Reznya", "Мало хп — выхожу в хаб", "", -11413, "spark");
                        AutoReznyaModule.Stage hub = AutoReznyaModule.Stage.HUB;
                        execStep836(instance, hub);
                        execStep514(instance, player, null);
                        return;
                    }
                }

                int obj7 = ((AutoReznyaModule)instance).stage1.ordinal();
                switch (obj7) {
                    case 0:
                        execStep78(instance, obj, player);
                        break;
                    case 1:
                        execStep79(instance, obj, player);
                        break;
                    case 2:
                    case 7:
                        execStep550(instance, obj, player);
                        break;
                    case 3:
                        execStep628(instance, obj, player);
                        break;
                    case 4:
                        execStep758(instance, obj, player);
                        break;
                    case 5:
                        obj3 = resolveObject97(instance, obj, player);
                        break;
                    case 6:
                        execStep676(instance, obj, player);
                }

                if (((AutoReznyaModule)instance).isEnabled()) {
                    label53: {
                        AutoReznyaModule.Stage obj8 = ((AutoReznyaModule)instance).stage1;
                        AutoReznyaModule.Stage arena2 = AutoReznyaModule.Stage.ARENA;
                        if (obj8 != arena2) {
                            AutoReznyaModule.Stage obj9 = ((AutoReznyaModule)instance).stage1;
                            AutoReznyaModule.Stage portal2 = AutoReznyaModule.Stage.PORTAL;
                            if (obj9 != portal2) {
                                break label53;
                            }
                        }

                        obj3 = resolveObject389(instance, obj, player, obj3);
                    }

                    execStep514(instance, player, obj3);
                }
            }
        }
    }

    public static void execStep78(Object obj, Object obj2, Object obj3) {
        Object obj4 = obj3;
        ((AutoReznyaModule)obj).label325 = "Проверяю сет";
        if (((AutoReznyaModule)obj).count670 <= 0) {
            Object obj5 = resolveObject624(obj, obj3);
            if (obj5 == null) {
                for (int i = 0; i < 4; i++) {
                    Object obj7 = equipmentSlotArray5[i];
                    ItemStack itemBySlot = ((LocalPlayer)obj4).getItemBySlot((EquipmentSlot)obj7);
                    Object obj8 = itemArray2[i];
                    if (!itemBySlot.is((Item)obj8)) {
                        Predicate obj9 = resolvePredicate10(itemArray2[i]);
                        int i2 = calcNum98(obj4, obj9);
                        if (i2 >= 0) {
                            if (i2 < 9) {
                                i2 += 36;
                            }

                            int containerId = ((LocalPlayer)obj4).inventoryMenu.containerId;
                            Runnable task = resolveRunnable229((Minecraft)obj2, containerId, i2, (LocalPlayer)obj4);
                            if (evalCheck373(obj2, obj4, task)) {
                                ((AutoReznyaModule)obj).count670 = 4;
                            }

                            ((AutoReznyaModule)obj).label325 = "Надеваю броню";
                            return;
                        }
                    }
                }

                Object anarchyValue = ((AutoReznyaModule)obj).anarchySetting.getValue();
                int i3 = (Integer)anarchyValue;
                ((AutoReznyaModule)obj).count668 = i3;
                int i4 = ((AutoReznyaModule)obj).count668;
                AutoReznyaModule.Stage stage;
                if (i4 > 0) {
                    stage = AutoReznyaModule.Stage.JOIN;
                } else {
                    stage = AutoReznyaModule.Stage.EVENTS;
                }

                execStep836(obj, stage);
                return;
            }

            String obj6 = ("Не хватает: " + obj5);
            execStep891(obj, obj6);
        }
    }

    public static void execStep79(Object obj, Object obj2, Object obj3) {
        AbstractContainerMenu containerMenu = ((LocalPlayer)obj3).containerMenu;
        InventoryMenu inventoryMenu = ((LocalPlayer)obj3).inventoryMenu;
        if (containerMenu == inventoryMenu) {
            ((AutoReznyaModule)obj).label325 = "Открываю меню ивентов";
            if (((AutoReznyaModule)obj).enabled216 && Long.compare(calcNum171(obj), 80L) <= 0) {
                return;
            }

            if (((AutoReznyaModule)obj).count669 >= 4) {
                ((AutoReznyaModule)obj).label325 = "Меню ивентов не открылось — жду";
                if (Long.compare(calcNum171(obj), 400L) > 0) {
                    AutoReznyaModule.Stage events = AutoReznyaModule.Stage.EVENTS;
                    execStep836(obj, events);
                }
            } else {
                Object events_commandValue = ((AutoReznyaModule)obj).events_commandSetting.getValue();
                String str = ((String)events_commandValue).strip();
                execStep917(obj, obj2, str);
                ((AutoReznyaModule)obj).enabled216 = true;
                int i = ((AutoReznyaModule)obj).count669 + 1;
                ((AutoReznyaModule)obj).count669 = i;
                long l = ((AutoReznyaModule)obj).stamp182;
                ((AutoReznyaModule)obj).stamp183 = l;
            }
        } else if (Long.compare(calcNum171(obj), 8L) >= 0) {
            Object event_keywordValue = ((AutoReznyaModule)obj).event_keywordSetting.getValue();
            String str2 = ((String)event_keywordValue).strip();
            Locale root = Locale.ROOT;
            String str3 = str2.toLowerCase(root);
            int i2 = -1;

            for (Object obj4 : containerMenu.slots) {
                Slot obj5 = (Slot)obj4;
                boolean flag = obj5.container instanceof Inventory;
                if (!flag && obj5.hasItem()) {
                    Object obj6 = resolveObject736(obj5.getItem());
                    Locale root2 = Locale.ROOT;
                    String str4 = ((String)obj6).toLowerCase(root2);
                    if (str4.contains(str3)) {
                        i2 = calcNum48(str4);
                        if (i2 > 0) {
                            break;
                        }
                    }
                }
            }

            ((LocalPlayer)obj3).closeContainer();
            if (i2 <= 0) {
                ((AutoReznyaModule)obj).label325 = "Резня в меню не найдена — жду";
                ((AutoReznyaModule)obj).count670 = 200;
                AutoReznyaModule.Stage events2 = AutoReznyaModule.Stage.EVENTS;
                execStep836(obj, events2);
                long l2 = ((AutoReznyaModule)obj).stamp182 + 200L;
                ((AutoReznyaModule)obj).stamp183 = l2;
            } else {
                ((AutoReznyaModule)obj).count668 = i2;
                String str5 = ("Резня на анархии " + i2);
                NotificationsHudWidget.icon("Auto Reznya", str5, "", -9586689, "spark");
                AutoReznyaModule.Stage join = AutoReznyaModule.Stage.JOIN;
                execStep836(obj, join);
            }
        }
    }

    public static Object resolveObject97(Object obj, Object obj2, Object obj3) {
        Object obj4 = obj;
        Object obj5 = obj3;
        Object obj6 = resolveObject311(obj, obj2, obj3);
        Vec3 vec = ((LocalPlayer)obj3).position();
        if (!evalCheck212(vec) && Long.compare(calcNum171(obj), 200L) > 0 && ((List)obj6).isEmpty()) {
            ((AutoReznyaModule)obj).label325 = "Не на арене — заново";
            AutoReznyaModule.Stage warp = AutoReznyaModule.Stage.WARP;
            execStep836(obj, warp);
            return null;
        }

        if (((AutoReznyaModule)obj).enabled215) {
            int obj7 = Math.round(((LocalPlayer)obj3).getHealth());
            String str = ("Убегаю, хп " + obj7);
            ((AutoReznyaModule)obj).label325 = str;
            float health = ((LocalPlayer)obj3).getHealth();
            float f = Math.min(((LocalPlayer)obj3).getMaxHealth(), 16.0F);
            int i = health != f ? (!Float.isNaN(health) && !Float.isNaN(f) ? Float.compare(health, f) : -1) : 0;
            if (i >= 0 || Long.compare(calcNum171(obj), 1200L) > 0) {
                ((AutoReznyaModule)obj).enabled215 = false;
            }

            execStep835(obj, obj3, obj6, 20.0);
            return null;
        } else {
            LivingEntity obj8 = null;
            double maxValue = Double.MAX_VALUE;

            for (Object obj9 : (List)obj6) {
                LivingEntity obj10 = (LivingEntity)obj9;
                double d = obj10.distanceToSqr((Entity)obj5);
                int id2 = obj10.getId();
                int i2 = ((AutoReznyaModule)obj4).count673;
                byte b;
                if (id2 == i2) {
                    b = -9;
                } else {
                    b = 0;
                }

                double obj11 = b;
                double d2 = d + obj11;
                int i3 = d2 != maxValue ? (!Double.isNaN(d2) && !Double.isNaN(maxValue) ? Double.compare(d2, maxValue) : 1) : 0;
                if (i3 < 0) {
                    maxValue = d2;
                    obj8 = obj10;
                }
            }

            if (obj8 == null) {
                ((AutoReznyaModule)obj4).label325 = "Жду пиглинов";
                ((AutoReznyaModule)obj4).count673 = -1;
                if (!evalCheck212(vec)) {
                    Object obj12 = resolveObject37(vec);
                    ((AutoReznyaModule)obj4).state273 = obj12;
                } else {
                    double obj13 = -9.0;
                    double y = vec.y;
                    Vec3 vec3 = new Vec3(obj13, y, 48.0);
                    double d3 = vec.distanceTo(vec3);
                    int i4 = d3 != 20.0 ? (!Double.isNaN(d3) && !Double.isNaN(20.0) ? Double.compare(d3, 20.0) : -1) : 0;
                    if (i4 > 0) {
                        double obj14 = -9.0;
                        double y2 = vec.y;
                        Vec3 vec32 = new Vec3(obj14, y2, 48.0);
                        ((AutoReznyaModule)obj4).state273 = vec32;
                    }
                }

                return null;
            } else {
                boolean obj15;
                double d4;
                double d5;
                Object obj16;
                label228: {
                    int id = obj8.getId();
                    ((AutoReznyaModule)obj4).count673 = id;
                    Object reachValue = ((AutoReznyaModule)obj4).reachSetting.getValue();
                    d4 = ((Integer)reachValue).intValue() / 10.0;
                    d5 = calcScalar83(obj5, obj8);
                    float attackStrengthScale = ((LocalPlayer)obj5).getAttackStrengthScale(0.5F);
                    int i5 = attackStrengthScale != 0.93F
                        ? (!Float.isNaN(attackStrengthScale) && !Float.isNaN(0.93F) ? Float.compare(attackStrengthScale, 0.93F) : -1)
                        : 0;
                    obj15 = i5 >= 0;
                    obj16 = resolveObject606(obj5, obj8);
                    int i6 = ((List)obj6).size();
                    String str2 = ("Бью пиглина (" + i6 + " рядом)");
                    ((AutoReznyaModule)obj4).label325 = str2;
                    Stream stream2 = ((List)obj6).stream();
                    Predicate pred = resolvePredicate192((LocalPlayer)obj5);
                    boolean flag = stream2.anyMatch(pred);
                    long l = ((AutoReznyaModule)obj4).stamp182;
                    long l2 = ((AutoReznyaModule)obj4).count671;
                    if (Long.compare(l, l2) >= 0 && !flag) {
                        if (obj15) {
                            break label228;
                        }

                        double obj17 = d4 - 0.6;
                        int i7 = d5 != obj17 ? (!Double.isNaN(d5) && !Double.isNaN(obj17) ? Double.compare(d5, obj17) : 1) : 0;
                        if (i7 >= 0) {
                            break label228;
                        }
                    }

                    execStep835(obj4, obj5, obj6, 6.0);
                    if (obj15) {
                        int obj18 = d5 != d4 ? (!Double.isNaN(d5) && !Double.isNaN(d4) ? Double.compare(d5, d4) : 1) : 0;
                        if (obj18 <= 0 && evalCheck175(obj4, obj5, obj8)) {
                            execStep380(obj4, obj2, obj5, obj8);
                        }
                    }

                    return obj16;
                }

                double obj19 = d4 - 0.4;
                int i8 = d5 != obj19 ? (!Double.isNaN(d5) && !Double.isNaN(obj19) ? Double.compare(d5, obj19) : -1) : 0;
                if (i8 > 0) {
                    Vec3 obj20 = obj8.position();
                    ((AutoReznyaModule)obj4).state273 = obj20;
                    double d6 = d4 + 1.5;
                    int i9 = d5 != d6 ? (!Double.isNaN(d5) && !Double.isNaN(d6) ? Double.compare(d5, d6) : -1) : 0;
                    boolean flag2 = i9 > 0;
                    ((AutoReznyaModule)obj4).enabled217 = flag2;
                }

                if (obj15) {
                    int obj21 = d5 != d4 ? (!Double.isNaN(d5) && !Double.isNaN(d4) ? Double.compare(d5, d4) : 1) : 0;
                    if (obj21 <= 0 && evalCheck175(obj4, obj5, obj8)) {
                        execStep380(obj4, obj2, obj5, obj8);
                    }
                }

                return obj16;
            }
        }
    }

    public static void execStep194(Object obj) {
        AutoReznyaModule.Use obj2 = ((AutoReznyaModule)obj).use1;
        AutoReznyaModule.Use none = AutoReznyaModule.Use.NONE;
        if (obj2 != none) {
            Minecraft.getInstance().options.keyUse.setDown(false);
        }

        AutoReznyaModule.Use none2 = AutoReznyaModule.Use.NONE;
        ((AutoReznyaModule)obj).use1 = none2;
    }

    public static Object resolveObject389(Object obj, Object obj2, Object obj3, Object obj4) {
        AutoReznyaModule.Use obj5 = ((AutoReznyaModule)obj).use1;
        AutoReznyaModule.Use none = AutoReznyaModule.Use.NONE;
        if (obj5 == none) {
            ItemStack offhandItem = ((LocalPlayer)obj3).getOffhandItem();
            Item totemOfUndying = Items.TOTEM_OF_UNDYING;
            if (!offhandItem.is(totemOfUndying) && ((AutoReznyaModule)obj).count670 == 0) {
                Predicate obj6 = resolvePredicate133();
                int i = calcNum98(obj3, obj6);
                if (i >= 0) {
                    if (i < 9) {
                        i += 36;
                    }

                    int containerId = ((LocalPlayer)obj3).inventoryMenu.containerId;
                    Runnable task = resolveRunnable199((Minecraft)obj2, containerId, i, (LocalPlayer)obj3);
                    if (evalCheck373(obj2, obj3, task)) {
                        ((AutoReznyaModule)obj).count670 = 3;
                    }
                }
            }
        }

        AutoReznyaModule.Use obj7 = ((AutoReznyaModule)obj).use1;
        AutoReznyaModule.Use none2 = AutoReznyaModule.Use.NONE;
        if (obj7 != none2) {
            execStep160(obj, obj2, obj3);
            return obj4;
        }

        if (((AutoReznyaModule)obj).count670 > 0) {
            return obj4;
        }

        Predicate obj8 = resolvePredicate194((LocalPlayer)obj3);
        if (calcNum98(obj3, obj8) >= 0) {
            if (evalCheck289(obj, obj2, obj3, obj8)) {
                AutoReznyaModule.Use potion = AutoReznyaModule.Use.POTION;
                execStep775(obj, obj2, obj3, potion);
            }

            return obj4;
        } else {
            if (((LocalPlayer)obj3).getFoodData().getFoodLevel() < 20) {
                Predicate obj9 = resolvePredicate114();
                if (calcNum98(obj3, obj9) >= 0) {
                    Predicate obj10 = resolvePredicate103();
                    if (evalCheck289(obj, obj2, obj3, obj10)) {
                        AutoReznyaModule.Use carrot = AutoReznyaModule.Use.CARROT;
                        execStep775(obj, obj2, obj3, carrot);
                    }

                    return obj4;
                }
            }

            return obj4;
        }
    }

    public static void execStep514(Object obj, Object obj2, Object obj3) {
        if (obj3 == null) {
            if (((AutoReznyaModule)obj).enabled218) {
                RotationController.process264(obj);
                ((AutoReznyaModule)obj).enabled218 = false;
            }
        } else {
            if (!((AutoReznyaModule)obj).enabled218 || !RotationController.check281(obj, (LocalPlayer)obj2)) {
                LocalPlayerAccessor1 obj4 = (LocalPlayerAccessor1)obj2;
                float f = obj4.veylance$lastSentYaw();
                ((AutoReznyaModule)obj).ratio1277 = f;
                float f2 = obj4.veylance$lastSentPitch();
                ((AutoReznyaModule)obj).ratio1278 = f2;
                float[] floats = ((AutoReznyaModule)obj).ratioArray90;
                floats[0] = 0.0F;
                ((AutoReznyaModule)obj).enabled218 = true;
            }

            LookRotation obj5 = LookRotation.between(((LocalPlayer)obj2).getEyePosition(), (Vec3)obj3);
            float f3 = ((AutoReznyaModule)obj).ratio1277;
            float f4 = ((AutoReznyaModule)obj).ratio1278;
            float yawResult = LookRotation.yawImpl(obj5);
            float pitchResult = LookRotation.pitchImpl(obj5);
            float[] floats2 = ((AutoReznyaModule)obj).ratioArray90;
            float[] floats3 = MouseRotationQuantizer.compute187(f3, f4, yawResult, pitchResult, floats2, 60.0F);
            float f5 = floats3[0];
            ((AutoReznyaModule)obj).ratio1277 = f5;
            float f6 = floats3[1];
            ((AutoReznyaModule)obj).ratio1278 = f6;
            float f7 = ((AutoReznyaModule)obj).ratio1277;
            float f8 = ((AutoReznyaModule)obj).ratio1278;
            RotationController.setOwnedRotation(obj, (LocalPlayer)obj2, f7, f8, 2);
        }
    }

    public static void execStep550(Object obj, Object obj2, Object obj3) {
        int obj4 = ((AutoReznyaModule)obj).count668;
        String str = ("Захожу на анархию " + obj4);
        ((AutoReznyaModule)obj).label325 = str;
        int i = AnarchyServerContext.anarchy();
        int i2 = ((AutoReznyaModule)obj).count668;
        if (i == i2 && Long.compare(calcNum171(obj), 20L) > 0) {
            AutoReznyaModule.Stage obj5 = ((AutoReznyaModule)obj).stage1;
            AutoReznyaModule.Stage rejoin = AutoReznyaModule.Stage.REJOIN;
            if (obj5 == rejoin && evalCheck212(((LocalPlayer)obj3).position())) {
                ((AutoReznyaModule)obj).enabled215 = true;
                AutoReznyaModule.Stage arena = AutoReznyaModule.Stage.ARENA;
                execStep836(obj, arena);
            } else {
                AutoReznyaModule.Stage warp = AutoReznyaModule.Stage.WARP;
                execStep836(obj, warp);
            }
        } else {
            long obj6 = ((AutoReznyaModule)obj).stamp182;
            long l = ((AutoReznyaModule)obj).stamp184;
            if (Long.compare(obj6 - l, 80L) > 0 || ((AutoReznyaModule)obj).count669 == 0) {
                if (((AutoReznyaModule)obj).count669 >= 8) {
                    int obj7 = ((AutoReznyaModule)obj).count668;
                    String str2 = ("Не получается зайти на анархию " + obj7);
                    execStep891(obj, str2);
                } else {
                    int obj8 = ((AutoReznyaModule)obj).count668;
                    String str3 = ("an" + obj8);
                    execStep917(obj, obj2, str3);
                    int i3 = ((AutoReznyaModule)obj).count669 + 1;
                    ((AutoReznyaModule)obj).count669 = i3;
                }
            }
        }
    }

    public static double calcScalar83(Object obj, Object obj2) {
        Vec3 eyePosition = ((LocalPlayer)obj).getEyePosition();
        AABB boundingBox = ((Entity)obj2).getBoundingBox();
        double x = eyePosition.x;
        double minX = boundingBox.minX;
        double maxX = boundingBox.maxX;
        double d = Mth.clamp(x, minX, maxX);
        double y = eyePosition.y;
        double minY = boundingBox.minY;
        double maxY = boundingBox.maxY;
        double d2 = Mth.clamp(y, minY, maxY);
        double z = eyePosition.z;
        double minZ = boundingBox.minZ;
        double maxZ = boundingBox.maxZ;
        double d3 = Mth.clamp(z, minZ, maxZ);
        Vec3 vec3 = new Vec3(d, d2, d3);
        return eyePosition.distanceTo(vec3);
    }

    public static void execStep612(Object obj) {
        AutoReznyaModule.Stage check = AutoReznyaModule.Stage.CHECK;
        ((AutoReznyaModule)obj).stage1 = check;
        AutoReznyaModule.Use none = AutoReznyaModule.Use.NONE;
        ((AutoReznyaModule)obj).use1 = none;
        ((AutoReznyaModule)obj).state270 = null;
        ((AutoReznyaModule)obj).state271 = null;
        ((AutoReznyaModule)obj).count668 = -1;
        ((AutoReznyaModule)obj).count671 = 0;
        ((AutoReznyaModule)obj).count670 = 0;
        ((AutoReznyaModule)obj).count669 = 0;
        ((AutoReznyaModule)obj).enabled216 = false;
        ((AutoReznyaModule)obj).enabled215 = false;
        ((AutoReznyaModule)obj).state273 = null;
        ((AutoReznyaModule)obj).enabled217 = false;
        ((AutoReznyaModule)obj).enabled218 = false;
        ((AutoReznyaModule)obj).count673 = -1;
    }

    public static void execStep628(Object obj, Object obj2, Object obj3) {
        ((AutoReznyaModule)obj).label325 = "Пишу /warp portal";
        Vec3 vec = ((LocalPlayer)obj3).position();
        Object obj4 = state266;
        double d = vec.distanceTo((Vec3)obj4);
        int i = d != 40.0 ? (!Double.isNaN(d) && !Double.isNaN(40.0) ? Double.compare(d, 40.0) : 1) : 0;
        if (i < 0) {
            AutoReznyaModule.Stage portal = AutoReznyaModule.Stage.PORTAL;
            execStep836(obj, portal);
        } else {
            if (evalCheck212(((LocalPlayer)obj3).position())) {
                double obj5 = Math.abs(((LocalPlayer)obj3).getY() - 62.0);
                int i2 = obj5 != 6.0 ? (!Double.isNaN(obj5) && !Double.isNaN(6.0) ? Double.compare(obj5, 6.0) : 1) : 0;
                if (i2 < 0) {
                    AutoReznyaModule.Stage arena = AutoReznyaModule.Stage.ARENA;
                    execStep836(obj, arena);
                    return;
                }
            }

            long obj6 = ((AutoReznyaModule)obj).stamp182;
            long l = ((AutoReznyaModule)obj).stamp184;
            if (Long.compare(obj6 - l, 100L) <= 0 && ((AutoReznyaModule)obj).count669 != 0) {
                return;
            }

            if (((AutoReznyaModule)obj).count669 >= 5) {
                execStep891(obj, "/warp portal не телепортирует");
            } else {
                execStep917(obj, obj2, "warp portal");
                int i3 = ((AutoReznyaModule)obj).count669 + 1;
                ((AutoReznyaModule)obj).count669 = i3;
            }
        }
    }

    public static void execStep676(Object obj, Object obj2, Object obj3) {
        Object hub_secondsValue = ((AutoReznyaModule)obj).hub_secondsSetting.getValue();
        long l = ((Integer)hub_secondsValue).intValue() * 20L;
        long l2 = calcNum171(obj);
        long l3 = l - l2;
        long l4 = l3 / 20L;
        long l5 = Math.max(0L, l4);
        String str = ("В хабе, возвращаюсь через " + l5 + " с");
        ((AutoReznyaModule)obj).label325 = str;
        if (Long.compare(l3, 0L) <= 0) {
            AutoReznyaModule.Stage rejoin = AutoReznyaModule.Stage.REJOIN;
            execStep836(obj, rejoin);
        }
    }

    public static boolean evalCheck310(Object obj, Object obj2) {
        MobEffectInstance effect = ((LocalPlayer)obj).getEffect((Holder<MobEffect>)obj2);
        return effect != null && effect.getDuration() > 40;
    }

    public static void execStep758(Object obj, Object obj2, Object obj3) {
        ((AutoReznyaModule)obj).label325 = "Иду в портал";
        Vec3 vec = ((LocalPlayer)obj3).position();
        ClientLevel level = ((Minecraft)obj2).level;
        Object obj4 = ((AutoReznyaModule)obj).state271;
        label29:
        if (level == obj4) {
            if (((AutoReznyaModule)obj).state272 != null) {
                Object obj5 = ((AutoReznyaModule)obj).state272;
                double d = vec.distanceTo((Vec3)obj5);
                int i = d != 40.0 ? (!Double.isNaN(d) && !Double.isNaN(40.0) ? Double.compare(d, 40.0) : -1) : 0;
                if (i > 0) {
                    Object obj6 = state266;
                    double d2 = vec.distanceTo((Vec3)obj6);
                    int i2 = d2 != 30.0 ? (!Double.isNaN(d2) && !Double.isNaN(30.0) ? Double.compare(d2, 30.0) : -1) : 0;
                    if (i2 > 0) {
                        break label29;
                    }
                }
            }

            if (Long.compare(calcNum171(obj), 600L) > 0) {
                AutoReznyaModule.Stage warp = AutoReznyaModule.Stage.WARP;
                execStep836(obj, warp);
                return;
            }

            double z = vec.z;
            double z2 = ((Vec3)state267).z;
            double z3 = ((Vec3)state266).z;
            double d3 = Mth.clamp(z, z2, z3);
            double x = ((Vec3)state266).x;
            double y = ((Vec3)state266).y;
            Vec3 vec3 = new Vec3(x, y, d3);
            ((AutoReznyaModule)obj).state273 = vec3;
            ((AutoReznyaModule)obj).enabled217 = true;
            return;
        }

        AutoReznyaModule.Stage arena = AutoReznyaModule.Stage.ARENA;
        execStep836(obj, arena);
    }

    public static void execStep836(Object obj, Object obj2) {
        ((AutoReznyaModule)obj).stage1 = (AutoReznyaModule.Stage)obj2;
        long l = ((AutoReznyaModule)obj).stamp182;
        ((AutoReznyaModule)obj).stamp183 = l;
        ((AutoReznyaModule)obj).count669 = 0;
        ((AutoReznyaModule)obj).enabled216 = false;
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        Vec3 vec;
        if (player != null) {
            vec = minecraft.player.position();
        } else {
            vec = null;
        }

        ((AutoReznyaModule)obj).state272 = vec;
        ClientLevel level = minecraft.level;
        ((AutoReznyaModule)obj).state271 = level;
    }

    public static boolean runStep366(Object obj, Object obj2) {
        Object obj3 = obj2;
        Item potion = Items.POTION;
        if (!((ItemStack)obj).is(potion)) {
            Item splashPotion = Items.SPLASH_POTION;
            if (!((ItemStack)obj).is(splashPotion)) {
                Item lingeringPotion = Items.LINGERING_POTION;
                if (!((ItemStack)obj).is(lingeringPotion)) {
                    return false;
                }
            }
        }

        DataComponentType potionContents = DataComponents.POTION_CONTENTS;
        PotionContents empty = PotionContents.EMPTY;
        Object orDefault = ((ItemStack)obj).getOrDefault(potionContents, empty);

        for (Object obj4 : ((PotionContents)orDefault).getAllEffects()) {
            MobEffectInstance obj5 = (MobEffectInstance)obj4;
            Object getEffectValue = obj5.getEffect().value();
            Object obj6 = ((Holder)obj3).value();
            if (getEffectValue == obj6 && obj5.getAmplifier() >= 2) {
                return true;
            }
        }

        return false;
    }

    public static void execStep917(Object obj, Object obj2, Object obj3) {
        Object obj4 = obj3;
        if (((Minecraft)obj2).player != null) {
            long obj5 = ((AutoReznyaModule)obj).stamp182;
            ((AutoReznyaModule)obj).stamp184 = obj5;
            ClientPacketListener connection = ((Minecraft)obj2).player.connection;
            if (((String)obj3).startsWith("/")) {
                obj4 = ((String)obj3).substring(1);
            }

            QueuedCommandScheduler.sendDirect(connection, (String)obj4, (Runnable)null);
        }
    }

    public static Object resolveObject37(Object obj) {
        double x = ((Vec3)obj).x;
        double d = -59.0;
        double d2 = Mth.clamp(x, d, 41.0);
        double y = ((Vec3)obj).y;
        double d3 = Mth.clamp(((Vec3)obj).z, 2.0, 94.0);
        return new Vec3(d2, y, d3);
    }

    public static void execStep160(Object obj, Object obj2, Object obj3) {
        AutoReznyaModule.Use obj4 = ((AutoReznyaModule)obj).use1;
        AutoReznyaModule.Use carrot = AutoReznyaModule.Use.CARROT;
        boolean flag;
        if (obj4 == carrot) {
            ItemStack mainHandItem = ((LocalPlayer)obj3).getMainHandItem();
            Item goldenCarrot = Items.GOLDEN_CARROT;
            flag = mainHandItem.is(goldenCarrot);
        } else {
            ItemStack mainHandItem2 = ((LocalPlayer)obj3).getMainHandItem();
            Item potion = Items.POTION;
            flag = mainHandItem2.is(potion);
        }

        if (flag) {
            if (((LocalPlayer)obj3).isUsingItem()) {
                return;
            }

            if (Long.compare(((AutoReznyaModule)obj).stamp182 % 5L, 0L) != 0) {
                return;
            }

            if (((AutoReznyaModule)obj).count670 != 0) {
                return;
            }
        }

        if (flag) {
            AutoReznyaModule.Use obj5 = ((AutoReznyaModule)obj).use1;
            AutoReznyaModule.Use carrot2 = AutoReznyaModule.Use.CARROT;
            if ((obj5 != carrot2 || ((LocalPlayer)obj3).getFoodData().getFoodLevel() < 20) && !((LocalPlayer)obj3).isUsingItem()) {
                int obj6 = ((AutoReznyaModule)obj).count669 + 1;
                ((AutoReznyaModule)obj).count669 = obj6;
                if (obj6 > 6) {
                    execStep194(obj);
                    ((AutoReznyaModule)obj).count670 = 10;
                } else {
                    MultiPlayerGameMode gameMode = ((Minecraft)obj2).gameMode;
                    InteractionHand mainHand = InteractionHand.MAIN_HAND;
                    gameMode.useItem((Player)obj3, mainHand);
                }

                return;
            }
        }

        execStep194(obj);
        ((AutoReznyaModule)obj).count670 = 2;
    }

    public static int calcNum48(Object obj) {
        Matcher obj2 = ((Pattern)state268).matcher((CharSequence)obj);
        if (obj2.find()) {
            return Integer.parseInt(obj2.group(1));
        }

        Matcher obj3 = ((Pattern)state269).matcher((CharSequence)obj);
        boolean flag = obj3.find();
        int i;
        if (flag) {
            i = Integer.parseInt(obj3.group(1));
        } else {
            i = -1;
        }

        return i;

    }

    public static void execStep380(Object obj, Object obj2, Object obj3, Object obj4) {
        AutoReznyaModule.Use obj5 = ((AutoReznyaModule)obj).use1;
        AutoReznyaModule.Use none = AutoReznyaModule.Use.NONE;
        if (obj5 == none) {
            ItemStack mainHandItem = ((LocalPlayer)obj3).getMainHandItem();
            Item netheriteSword = Items.NETHERITE_SWORD;
            if (!mainHandItem.is(netheriteSword)) {
                Predicate obj6 = resolvePredicate148();
                evalCheck289(obj, obj2, obj3, obj6);
            } else {
                ((Minecraft)obj2).gameMode.attack((Player)obj3, (Entity)obj4);
                InteractionHand mainHand = InteractionHand.MAIN_HAND;
                SwingAnimation attackAnimation = ((LocalPlayer)obj3).getMainHandItem().getAttackAnimation();
                ((LocalPlayer)obj3).swing(mainHand, attackAnimation, true);
                long l = ((AutoReznyaModule)obj).stamp182 + 7L;
                long l2 = ThreadLocalRandom.current().nextInt(5);
                int i = (int)(l + l2);
                ((AutoReznyaModule)obj).count671 = i;
                int i2 = ((AutoReznyaModule)obj).count672 + 1;
                ((AutoReznyaModule)obj).count672 = i2;
            }
        }
    }

    public static Object resolveObject311(Object obj, Object obj2, Object obj3) {
        Object obj4 = obj3;
        ArrayList list = new ArrayList();

        for (Object obj5 : ((Minecraft)obj2).level.entitiesForRendering()) {
            Entity obj6 = (Entity)obj5;
            boolean flag = obj6 instanceof LivingEntity;
            if (flag) {
                LivingEntity obj7 = (LivingEntity)obj6;
                if (obj7.isAlive() && evalCheck156(obj7) && evalCheck212(obj7.position())) {
                    double obj8 = obj7.distanceToSqr((Entity)obj4);
                    int i = obj8 != 2304.0 ? (!Double.isNaN(obj8) && !Double.isNaN(2304.0) ? Double.compare(obj8, 2304.0) : 1) : 0;
                    if (i < 0) {
                        list.add(obj7);
                    }
                }
            }
        }

        return list;
    }

    public static boolean evalCheck175(Object obj, Object obj2, Object obj3) {
        LocalPlayerAccessor1 obj4 = (LocalPlayerAccessor1)obj2;
        Vec3 eyePosition = ((LocalPlayer)obj2).getEyePosition();
        float f = obj4.veylance$lastSentPitch();
        float f2 = obj4.veylance$lastSentYaw();
        Vec3 vec = Vec3.directionFromRotation(f, f2);
        Object reachValue = ((AutoReznyaModule)obj).reachSetting.getValue();
        double d = ((Integer)reachValue).intValue() / 10.0 + 0.5;
        Vec3 vec2 = vec.scale(d);
        Vec3 vec3 = eyePosition.add(vec2);
        return ((Entity)obj3).getBoundingBox().inflate(0.1).clip(eyePosition, vec3).isPresent();
    }

    public static boolean evalCheck212(Object obj) {
        double x = ((Vec3)obj).x;
        double d = -61.0;
        int i = x != d ? (!Double.isNaN(x) && !Double.isNaN(d) ? Double.compare(x, d) : -1) : 0;
        if (i < 0) {
            return false;
        }

        double x2 = ((Vec3)obj).x;
        int i2 = x2 != 43.0 ? (!Double.isNaN(x2) && !Double.isNaN(43.0) ? Double.compare(x2, 43.0) : 1) : 0;
        if (i2 > 0) {
            return false;
        }

        double z = ((Vec3)obj).z;
        int i3 = z != 0.0 ? (!Double.isNaN(z) && !Double.isNaN(0.0) ? Double.compare(z, 0.0) : -1) : 0;
        if (i3 < 0) {
            return false;
        }

        double z2 = ((Vec3)obj).z;
        int i4 = z2 != 96.0 ? (!Double.isNaN(z2) && !Double.isNaN(96.0) ? Double.compare(z2, 96.0) : 1) : 0;
        return i4 <= 0;
    }

    public static int calcNum98(Object obj, Object obj2) {
        Object obj3 = obj2;
        Inventory inventory = ((LocalPlayer)obj).getInventory();

        for (int i = 0; i < 36; i++) {
            ItemStack item = inventory.getItem(i);
            if (((Predicate)obj3).test(item)) {
                return i;
            }
        }

        return -1;
    }

    public static boolean evalCheck289(Object obj, Object obj2, Object obj3, Object obj4) {
        Object obj5 = obj4;
        Inventory inventory = ((LocalPlayer)obj3).getInventory();
        ItemStack selectedItem = inventory.getSelectedItem();
        if (((Predicate)obj4).test(selectedItem)) {
            return true;
        }

        for (int i = 0; i < 9; i++) {
            ItemStack item2 = inventory.getItem(i);
            if (((Predicate)obj5).test(item2)) {
                inventory.setSelectedSlot(i);
                int i2 = Math.max(((AutoReznyaModule)obj).count670, 1);
                ((AutoReznyaModule)obj).count670 = i2;
                return false;
            }
        }

        if (((AutoReznyaModule)obj).count670 > 0) {
            return false;
        }

        int obj6 = calcNum98(obj3, obj5);
        if (obj6 < 9) {
            return false;
        }

        int obj7 = -1;

        for (int i3 = 0; i3 < 9 && obj7 < 0; i3++) {
            if (inventory.getItem(i3).isEmpty()) {
                obj7 = i3;
            }
        }

        if (obj7 < 0) {
            for (int i4 = 8; i4 >= 0 && obj7 < 0; i4--) {
                ItemStack item = inventory.getItem(i4);
                Item netheriteSword = Items.NETHERITE_SWORD;
                if (!item.is(netheriteSword)) {
                    Item goldenCarrot = Items.GOLDEN_CARROT;
                    if (!item.is(goldenCarrot)) {
                        Item totemOfUndying = Items.TOTEM_OF_UNDYING;
                        if (!item.is(totemOfUndying)) {
                            obj7 = i4;
                        }
                    }
                }
            }
        }

        if (obj7 < 0) {
            obj7 = 8;
        }

        int containerId = ((LocalPlayer)obj3).inventoryMenu.containerId;
        Runnable task = resolveRunnable207((Minecraft)obj2, containerId, obj6, obj7, (LocalPlayer)obj3);
        if (evalCheck373(obj2, obj3, task)) {
            inventory.setSelectedSlot(obj7);
            ((AutoReznyaModule)obj).count670 = 3;
        }

        return false;
    }

    public static void execStep775(Object obj, Object obj2, Object obj3, Object obj4) {
        ItemStack mainHandItem = ((LocalPlayer)obj3).getMainHandItem();
        Item splashPotion = Items.SPLASH_POTION;
        if (!mainHandItem.is(splashPotion)) {
            Item lingeringPotion = Items.LINGERING_POTION;
            if (!mainHandItem.is(lingeringPotion)) {
                ((AutoReznyaModule)obj).use1 = (AutoReznyaModule.Use)obj4;
                ((Minecraft)obj2).options.keyUse.setDown(true);
                MultiPlayerGameMode gameMode = ((Minecraft)obj2).gameMode;
                InteractionHand mainHand = InteractionHand.MAIN_HAND;
                gameMode.useItem((Player)obj3, mainHand);
                return;
            }
        }

        MultiPlayerGameMode gameMode2 = ((Minecraft)obj2).gameMode;
        InteractionHand mainHand2 = InteractionHand.MAIN_HAND;
        gameMode2.useItem((Player)obj3, mainHand2);
        ((AutoReznyaModule)obj).count670 = 6;
    }

    public static Object resolveObject606(Object obj, Object obj2) {
        AABB boundingBox = ((Entity)obj2).getBoundingBox();
        Vec3 eyePosition = ((LocalPlayer)obj).getEyePosition();
        double x = eyePosition.x;
        double d = boundingBox.minX + 0.1;
        double d2 = boundingBox.maxX - 0.1;
        double d3 = Mth.clamp(x, d, d2);
        double y = eyePosition.y;
        double d4 = boundingBox.minY + 0.3;
        double d5 = boundingBox.maxY - 0.15;
        double d6 = Mth.clamp(y, d4, d5);
        double z = eyePosition.z;
        double d7 = boundingBox.minZ + 0.1;
        double d8 = boundingBox.maxZ - 0.1;
        double d9 = Mth.clamp(z, d7, d8);
        return new Vec3(d3, d6, d9);
    }

    public static Object resolveObject624(Object obj, Object obj2) {
        Object obj3 = obj2;
        ArrayList list = new ArrayList();
        RegistryAccess registryAccess2 = ((LocalPlayer)obj2).level().registryAccess();
        ResourceKey enchantment = Registries.ENCHANTMENT;
        Registry registry = registryAccess2.lookupOrThrow(enchantment);
        ResourceKey protection = Enchantments.PROTECTION;
        Object obj4 = registry.get(protection).orElse(null);
        Reference reference = (Reference)obj4;
        String[] strings = new String[]{"шлем", "нагрудник", "поножи", "ботинки"};

        for (int i = 0; i < 4; i++) {
            Predicate obj5 = resolvePredicate196(itemArray2[i], reference);
            Object obj6 = equipmentSlotArray5[i];
            ItemStack itemBySlot = ((LocalPlayer)obj3).getItemBySlot((EquipmentSlot)obj6);
            if (!obj5.test(itemBySlot) && calcNum36(obj3, obj5) == 0) {
                Object obj7 = strings[i];
                String str = ("незер " + obj7 + " з4");
                list.add(str);
            }
        }

        Predicate obj8 = resolvePredicate127();
        if (calcNum36(obj3, obj8) == 0) {
            list.add("незер меч");
        }

        Predicate obj9 = resolvePredicate97();
        if (calcNum36(obj3, obj9) == 0) {
            list.add("золотая морковь");
        }

        Predicate obj10 = resolvePredicate182();
        int i2 = calcNum36(obj3, obj10);
        label39:
        if (i2 == 0) {
            Holder strength = MobEffects.STRENGTH;
            if (evalCheck310(obj3, strength)) {
                Holder speed = MobEffects.SPEED;
                if (evalCheck310(obj3, speed)) {
                    break label39;
                }
            }

            list.add("силка/скорка III");
        }

        Predicate obj11 = resolvePredicate174();
        if (calcNum36(obj3, obj11) == 0) {
            ItemStack offhandItem = ((LocalPlayer)obj3).getOffhandItem();
            Item totemOfUndying = Items.TOTEM_OF_UNDYING;
            if (!offhandItem.is(totemOfUndying)) {
                list.add("тотем");
            }
        }

        boolean empty = list.isEmpty();
        String str2;
        if (empty) {
            str2 = null;
        } else {
            str2 = String.join(", ", list);
        }

        return str2;
    }

    public static void execStep835(Object obj, Object obj2, Object obj3, double d) {
        double obj4 = d;
        Vec3 vec = ((LocalPlayer)obj2).position();
        double d2 = 0.0;
        double d3 = 0.0;

        for (Object obj5 : (List)obj3) {
            Vec3 obj6 = ((LivingEntity)obj5).position();
            Vec3 vec2 = vec.subtract(obj6);
            double d4 = vec2.horizontalDistance();
            double d5 = Math.max(0.5, d4);
            int i = d5 != obj4 ? (!Double.isNaN(d5) && !Double.isNaN(obj4) ? Double.compare(d5, obj4) : -1) : 0;
            if (i <= 0) {
                double x2 = vec2.x;
                double d6 = d5 * d5;
                double d7 = x2 / d6;
                d2 += d7;
                double z = vec2.z;
                double d8 = d5 * d5;
                double d9 = z / d8;
                d3 += d9;
            }
        }

        int obj7 = d2 != 0.0 ? (!Double.isNaN(d2) && !Double.isNaN(0.0) ? Double.compare(d2, 0.0) : -1) : 0;
        if (obj7 == 0) {
            int obj8 = d3 != 0.0 ? (!Double.isNaN(d3) && !Double.isNaN(0.0) ? Double.compare(d3, 0.0) : -1) : 0;
            if (obj8 == 0) {
                return;
            }
        }

        Object obj10;
        label99: {
            Vec3 obj9 = new Vec3(d2, 0.0, d3).normalize();
            Vec3 vec4 = obj9.scale(4.0);
            obj10 = vec.add(vec4);
            if (evalCheck212(obj10)) {
                double obj11 = ((Vec3)resolveObject37(obj10)).distanceTo((Vec3)obj10);
                int i2 = obj11 != 0.1 ? (!Double.isNaN(obj11) && !Double.isNaN(0.1) ? Double.compare(obj11, 0.1) : -1) : 0;
                if (i2 <= 0) {
                    break label99;
                }
            }

            double obj12 = -obj9.z;
            double x = obj9.x;
            Vec3 vec3 = new Vec3(obj12, 0.0, x);
            Vec3 vec5 = vec3.scale(4.0);
            obj10 = resolveObject37(vec.add(vec5));
            double d10 = -4.0;
            Vec3 vec6 = vec3.scale(d10);
            Object obj13 = resolveObject37(vec.add(vec6));
            double d11 = ((Vec3)obj10).distanceTo(vec);
            double d12 = ((Vec3)obj13).distanceTo(vec);
            int i3 = d11 != d12 ? (!Double.isNaN(d11) && !Double.isNaN(d12) ? Double.compare(d11, d12) : -1) : 0;
            if (i3 <= 0) {
                obj10 = obj13;
            }
        }

        Object obj14 = resolveObject37(obj10);
        ((AutoReznyaModule)obj).state273 = obj14;
        ((AutoReznyaModule)obj).enabled217 = true;
    }

    public static boolean evalCheck373(Object obj, Object obj2, Object obj3) {
        AbstractContainerMenu containerMenu = ((LocalPlayer)obj2).containerMenu;
        InventoryMenu inventoryMenu = ((LocalPlayer)obj2).inventoryMenu;
        if (containerMenu != inventoryMenu) {
            return false;
        }

        if (!((LocalPlayer)obj2).inventoryMenu.getCarried().isEmpty()) {
            return false;
        }

        ModuleRegistry instance = ModuleRegistry.INSTANCE;
        Class<InventoryMoveModule> clazz = InventoryMoveModule.class;
        InventoryMoveModule inventoryMoveModule = (InventoryMoveModule)instance.getByClass(clazz);
        if (inventoryMoveModule != null) {
            return InventoryMoveModule.runStep353(inventoryMoveModule, obj, obj3);
        }

        if (((Minecraft)obj).gui.screen() != null) {
            return false;
        }

        ((Runnable)obj3).run();
        ClientPacketListener connection = ((LocalPlayer)obj2).connection;
        ServerboundContainerClosePacket serverboundContainerClosePacket = new ServerboundContainerClosePacket(0);
        connection.send(serverboundContainerClosePacket);
        return true;
    }

    public static void execStep891(Object obj, Object obj2) {
        NotificationsHudWidget.icon("Auto Reznya", (String)obj2, "", -39296, "spark");
        ((AutoReznyaModule)obj).label325 = (String)obj2;
        ((AutoReznyaModule)obj).setEnabled(false);
    }

    public static Object resolveObject736(Object obj) {
        String string = ((ItemStack)obj).getHoverName().getString();
        StringBuilder stringBuilder = new StringBuilder(string);
        DataComponentType lore = DataComponents.LORE;
        ItemLore empty = ItemLore.EMPTY;
        Object orDefault = ((ItemStack)obj).getOrDefault(lore, empty);

        for (Object obj2 : ((ItemLore)orDefault).lines()) {
            Component obj3 = (Component)obj2;
            StringBuilder sb = stringBuilder.append('\n');
            String string2 = obj3.getString();
            sb.append(string2);
        }

        return stringBuilder.toString();
    }

    public static long calcNum171(Object obj) {
        long obj2 = ((AutoReznyaModule)obj).stamp182;
        long l = ((AutoReznyaModule)obj).stamp183;
        return obj2 - l;
    }

    public static int calcNum36(Object obj, Object obj2) {
        Object obj3 = obj2;
        int i = 0;
        Inventory inventory = ((LocalPlayer)obj).getInventory();

        for (int i2 = 0; i2 < 36; i2++) {
            ItemStack item = inventory.getItem(i2);
            if (((Predicate)obj3).test(item)) {
                int count = inventory.getItem(i2).getCount();
                i += count;
            }
        }

        return i;
    }

    public static boolean evalCheck156(Object obj) {
        DefaultedRegistry entityType = BuiltInRegistries.ENTITY_TYPE;
        EntityType type = ((Entity)obj).getType();
        String path = entityType.getKey(type).getPath();
        return path.equals("piglin") || path.equals("zombified_piglin") || path.equals("piglin_brute");
    }

    public static Predicate<ItemStack> makeReturn521(Item item, Reference reference) {
        return (_p0) -> AutoReznyaModule.readValue1171(item, reference, (ItemStack)_p0);
    }

    public static Predicate<ItemStack> makeReturn522(Item item) {
        return (_p0) -> AutoReznyaModule.readValue1176(item, (ItemStack)_p0);
    }

    public static Runnable makeReturn523(Minecraft mc, int i, int i2, LocalPlayer player) {
        return () -> { AutoReznyaModule.writeValue885(mc, i, i2, player); };
    }

    public static Predicate<LivingEntity> makeReturn524(LocalPlayer player) {
        return (_p0) -> AutoReznyaModule.readValue1177(player, (LivingEntity)_p0);
    }

    public static Runnable makeReturn525(Minecraft mc, int i, int i2, LocalPlayer player) {
        return () -> { AutoReznyaModule.writeValue887(mc, i, i2, player); };
    }

    public static Predicate<ItemStack> makeReturn526(LocalPlayer player) {
        return (_p0) -> AutoReznyaModule.readValue1180(player, (ItemStack)_p0);
    }

    public static Runnable makeReturn527(Minecraft mc, int i, int i2, int i3, LocalPlayer player) {
        return () -> { AutoReznyaModule.writeValue888(mc, i, i2, i3, player); };
    }

    public static boolean readValue1169() {
        return lmb_new_0();
    }

    public static boolean readValue1170() {
        return lmb_new_1();
    }

    public static boolean readValue1171(Item item, Reference reference, ItemStack stack) {
        return lmb_missing_gear_0(item, reference, stack);
    }

    public static boolean readValue1172(ItemStack stack) {
        return lmb_missing_gear_1(stack);
    }

    public static boolean readValue1173(ItemStack stack) {
        return lmb_missing_gear_2(stack);
    }

    public static boolean readValue1174(ItemStack stack) {
        return lmb_missing_gear_3(stack);
    }

    public static boolean readValue1175(ItemStack stack) {
        return lmb_missing_gear_4(stack);
    }

    public static boolean readValue1176(Item item, ItemStack stack) {
        return lmb_check_0(item, stack);
    }

    public static void writeValue885(Minecraft mc, int i, int i2, LocalPlayer player) {
        lmb_check_1(mc, i, i2, player);
    }

    public static boolean readValue1177(LocalPlayer player, LivingEntity living) {
        return lmb_arena_0(player, living);
    }

    public static boolean readValue1178(ItemStack stack) {
        return lmb_attack_0(stack);
    }

    public static boolean readValue1179(ItemStack stack) {
        return lmb_supplies_0(stack);
    }

    public static void writeValue887(Minecraft mc, int i, int i2, LocalPlayer player) {
        lmb_supplies_1(mc, i, i2, player);
    }

    public static boolean readValue1180(LocalPlayer player, ItemStack stack) {
        return lmb_supplies_2(player, stack);
    }

    public static boolean readValue1181(ItemStack stack) {
        return lmb_supplies_3(stack);
    }

    public static boolean readValue1182(ItemStack stack) {
        return lmb_supplies_4(stack);
    }

    public static void writeValue888(Minecraft mc, int i, int i2, int i3, LocalPlayer player) {
        lmb_select_0(mc, i, i2, i3, player);
    }

    static {
        double obj = -82.5;
        double d = -11.5;
        Vec3 vec3 = new Vec3(obj, 92.0, d);
        state266 = vec3;
        double d2 = -82.5;
        double d3 = -17.5;
        Vec3 vec32 = new Vec3(d2, 92.0, d3);
        state267 = vec32;
        Item[] itemArr = new Item[4];
        Item netheriteHelmet = Items.NETHERITE_HELMET;
        itemArr[0] = netheriteHelmet;
        Item netheriteChestplate = Items.NETHERITE_CHESTPLATE;
        itemArr[1] = netheriteChestplate;
        Item netheriteLeggings = Items.NETHERITE_LEGGINGS;
        itemArr[2] = netheriteLeggings;
        Item netheriteBoots = Items.NETHERITE_BOOTS;
        itemArr[3] = netheriteBoots;
        itemArray2 = itemArr;
        EquipmentSlot[] equipmentSlotArr = new EquipmentSlot[4];
        EquipmentSlot head = EquipmentSlot.HEAD;
        equipmentSlotArr[0] = head;
        EquipmentSlot chest = EquipmentSlot.CHEST;
        equipmentSlotArr[1] = chest;
        EquipmentSlot legs = EquipmentSlot.LEGS;
        equipmentSlotArr[2] = legs;
        EquipmentSlot feet = EquipmentSlot.FEET;
        equipmentSlotArr[3] = feet;
        equipmentSlotArray5 = equipmentSlotArr;
        Pattern pattern = Pattern.compile("(?:/an|анархи[яиюе]?|\\ban)\\s*[#№:-]?\\s*(\\d{1,4})");
        state268 = pattern;
        Pattern pattern2 = Pattern.compile("#\\s*(\\d{1,4})");
        state269 = pattern2;
    }

    public enum Stage {
        CHECK,
        EVENTS,
        JOIN,
        WARP,
        PORTAL,
        ARENA,
        HUB,
        REJOIN;

        public static Object resolveObject370(Object obj) {
            Enum obj2 = Enum.valueOf(AutoReznyaModule.Stage.class, (String)obj);
            return (AutoReznyaModule.Stage)obj2;
        }

        public static Object resolveObject631() {
            return (AutoReznyaModule.Stage[])values().clone();
        }

        public static Object resolveObject622() {
            AutoReznyaModule.Stage[] obj = new AutoReznyaModule.Stage[8];
            AutoReznyaModule.Stage check = CHECK;
            obj[0] = check;
            AutoReznyaModule.Stage events = EVENTS;
            obj[1] = events;
            AutoReznyaModule.Stage join = JOIN;
            obj[2] = join;
            AutoReznyaModule.Stage warp = WARP;
            obj[3] = warp;
            AutoReznyaModule.Stage portal = PORTAL;
            obj[4] = portal;
            AutoReznyaModule.Stage arena = ARENA;
            obj[5] = arena;
            AutoReznyaModule.Stage hub = HUB;
            obj[6] = hub;
            AutoReznyaModule.Stage rejoin = REJOIN;
            obj[7] = rejoin;
            return obj;
        }
    }

    public enum Use {
        NONE,
        CARROT,
        POTION;

        public static Object resolveObject399(Object obj) {
            Enum obj2 = Enum.valueOf(AutoReznyaModule.Use.class, (String)obj);
            return (AutoReznyaModule.Use)obj2;
        }

        public static Object resolveObject186() {
            return (AutoReznyaModule.Use[])values().clone();
        }

        public static Object resolveObject189() {
            AutoReznyaModule.Use[] obj = new AutoReznyaModule.Use[3];
            AutoReznyaModule.Use none = NONE;
            obj[0] = none;
            AutoReznyaModule.Use carrot = CARROT;
            obj[1] = carrot;
            AutoReznyaModule.Use potion = POTION;
            obj[2] = potion;
            return obj;
        }
    }
}
