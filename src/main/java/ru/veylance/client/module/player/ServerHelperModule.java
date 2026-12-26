package ru.veylance.client.module.player;
import ru.veylance.client.module.ChoiceSetting;
import ru.veylance.client.util.ClickActionController;
import ru.veylance.client.module.ClientModule;
import ru.veylance.client.module.movement.InventoryMoveModule;
import ru.veylance.client.util.InventoryTransactions;
import ru.veylance.client.module.KeyBindSetting;
import ru.veylance.client.gui.KeybindNames;
import ru.veylance.client.module.ModuleCategory;
import ru.veylance.client.module.ModuleRegistry;
import ru.veylance.client.hud.NotificationsHudWidget;
import ru.veylance.client.gui.PotionSelectionScreen;
import ru.veylance.client.util.ServerActionCooldown;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Random;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.BooleanSupplier;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.util.StringUtil;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult.Success;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.component.BundleContents;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.SwingAnimation;
import net.minecraft.world.phys.Vec3;
import ru.veylance.mixin.MultiPlayerGameModeAccessor1;
import ru.veylance.client.util.RecordSupport;

public final class ServerHelperModule extends ClientModule {
    private static final int count1067 = 15;
    private static final int count1068 = 50;
    private static final int count1069 = 15;
    private static final int count1070 = 150;
    private static final int count1071 = 200;
    private static final int count1072 = 60;
    private static final int count1073 = 200;
    private static final int count1074 = 12;
    private static final int count1075 = 8;
    private static final double coord248 = 0.03;
    private final ChoiceSetting choiceSetting10 = (ChoiceSetting)this.addSetting(new ChoiceSetting("mode", "Mode", List.of("CopyTime", "FunTime", "HolyWorld"), "CopyTime"));
    private final ChoiceSetting potionmodeSetting = (ChoiceSetting)this.addSetting(new ChoiceSetting("potionMode", "Potions", List.of("Bind", "Wheel"), "Bind"));
    private final KeyBindSetting keyBindSetting2 = (KeyBindSetting)this.addSetting(new KeyBindSetting("potionWheel", "Potion wheel bind"));
    private final List entries112 = new ArrayList();
    private final List entries113 = new ArrayList();
    private final List entries114 = new ArrayList();
    private final Set tracked32 = new HashSet();
    private ServerHelperModule.BundleUse bundleUse;
    private ServerHelperModule.Entry entry126;
    private int count1076;
    private boolean enabled430;
    private long stamp392;
    private boolean enabled431;
    private long stamp393;
    private ServerHelperModule.WheelUse wheelUse;
    private static final int count1077 = 3;
    private ServerHelperModule.FullUse fullUse;

    public static int[] computeIndex141() {
        ThreadLocalRandom obj = ThreadLocalRandom.current();
        return new int[]{jitter(obj, 15, 5, 8, 28), jitter(obj, 50, 12, 30, 85), jitter(obj, 15, 5, 8, 28)};
    }

    private static int jitter(Random rng, int i, int i2, int i3, int i4) {
        return (int)Math.round(Math.max(i3, Math.min(i4, i + rng.nextGaussian() * i2)));
    }

    public static String resolveLabel55(ItemStack stack) {
        CustomData obj = stack.get(DataComponents.CUSTOM_DATA);
        if (obj == null) {
            return null;
        }

        CompoundTag obj2 = obj.copyTag();
        return obj2.getCompound("PublicBukkitValues").<String>flatMap((java.util.function.Function<CompoundTag, Optional<String>>)(java.util.function.Function<?, ?>)((Function)((_p0) -> ServerHelperModule.readValue631((CompoundTag)_p0)))).or((java.util.function.Supplier<Optional<String>>)(java.util.function.Supplier<?>)makeSupplier6(obj2)).orElse(null);
    }

    public ServerHelperModule() {
        super("serverhelper", "ServerHelper", ModuleCategory.PLAYER, "hud-user", 0.0F, false);
        this.apply18("disorientation", "Disorientation", Items.ENDER_EYE);
        this.apply18("freeze", "Freeze snowball", Items.SNOWBALL);
        this.apply18("fireball", "Fireball", Items.FIRE_CHARGE);
        this.apply18("dust", "Clear dust", Items.SUGAR);
        this.apply18("layer", "Layer", Items.DRIED_KELP);
        this.apply18("trap", "Trap", Items.NETHERITE_SCRAP);
        this.apply18("aura", "Divine aura", Items.PHANTOM_MEMBRANE);
        this.potion("potion-holy-water", "Святая вода", 16777215, 16777163, true);
        this.potion("potion-paladin", "Зелье Палладина", 65535, 13762395, true);
        this.potion("potion-assassin", "Зелье Ассасина", 3355443, 4277061, true);
        this.potion("potion-radiation", "Зелье Радиации", 3329330, 16774970, false);
        this.potion("potion-drowsiness", "Снотворное", 255, 4132250, false);
        this.potion("potion-rage", "Зелье Гнева", 10040115, 9109504, true);
        this.holy("hw-snowball", "Ком снега", Items.SNOWBALL, "kringeItems", "type", "SnowBall");
        this.holy("hw-explosive-stuff", "Взрывная штучка", Items.FIRE_CHARGE, "kringeItems", "type", "ExplosiveStuff");
        this.holy("hw-stun", "Стан", Items.NETHER_STAR, "pyrotechnic-item", "name", "STUN_STAR");
        this.holy("hw-trap", "Трапка", Items.POPPED_CHORUS_FRUIT, "pyrotechnic-item", "name", "ALTERNATIVE_TRAP");
        this.holy("hw-explosive-trap", "Взрывная трапка", Items.PRISMARINE_SHARD, "pyrotechnic-item", "name", "EXPLOSIVE_TRAP");
        this.potionmodeSetting.setVisibility(makeBooleanSupplier27(this));
        this.keyBindSetting2.setVisibility(makeBooleanSupplier28(this));
    }

    private void apply18(String str, String str2, Item item) {
        KeyBindSetting obj = (KeyBindSetting)this.addSetting(new KeyBindSetting(str, str2));
        obj.setVisibility(makeBooleanSupplier29(this));
        this.entries112.add(new ServerHelperModule.Entry(str2, item, null, -1, -1, obj, false, null));
    }

    private void potion(String str, String str2, int i, int i2, boolean flag) {
        KeyBindSetting obj = (KeyBindSetting)this.addSetting(new KeyBindSetting(str, str2));
        obj.setVisibility(makeBooleanSupplier30(this));
        this.entries113.add(new ServerHelperModule.Entry(str2, Items.SPLASH_POTION, str, i, i2, obj, flag, null));
    }

    private void holy(String str, String str2, Item item, String str3, String str4, String str5) {
        KeyBindSetting obj = (KeyBindSetting)this.addSetting(new KeyBindSetting(str, str2));
        obj.setVisibility(makeBooleanSupplier31(this));
        this.entries114.add(new ServerHelperModule.Entry(str2, item, null, -1, -1, obj, false, new ServerHelperModule.HolyTag(str3, str4, str5)));
    }

    public boolean check276() {
        return "HolyWorld".equals(this.choiceSetting10.getValue());
    }

    public boolean check277() {
        return !this.check276() && "Wheel".equals(this.potionmodeSetting.getValue());
    }

    public List entries() {
        if (this.check276()) {
            return List.copyOf(this.entries114);
        }

        ArrayList obj = new ArrayList(this.entries112);
        if (!this.check277()) {
            obj.addAll(this.entries113);
        }

        return List.copyOf(obj);
    }

    public List potions() {
        return List.copyOf(this.entries113);
    }

    public ChoiceSetting resolveChoiceSetting10() {
        return this.choiceSetting10;
    }

    public KeyBindSetting resolveKeyBindSetting6() {
        return this.keyBindSetting2;
    }

    public boolean isValid20() {
        return this.bundleUse != null && this.bundleUse.taken().needsRestore();
    }

    public void update163(Minecraft mc, int i, int i2) {
        if (i2 == 0) {
            if (this.tracked32.remove(i) && this.isEnabled() && this.check277() && i == this.keyBindSetting2.getKeyCode()) {
                Screen obj = mc.gui.screen();
                if (obj instanceof PotionSelectionScreen) {
                    ((PotionSelectionScreen)obj).check36();
                }
            }
        } else if (i2 == 1 && KeybindNames.isValidBind(i) && this.tracked32.add(i) && this.isEnabled()) {
            if (mc.gui.screen() instanceof PotionSelectionScreen potionSelectionScreen) {
                if (this.check277() && i == this.keyBindSetting2.getKeyCode() && !potionSelectionScreen.check36()) {
                    potionSelectionScreen.onClose();
                }
            } else if (ClickActionController.check245(mc)) {
                if (this.check277() && i == this.keyBindSetting2.getKeyCode()) {
                    mc.gui.setScreen(new PotionSelectionScreen(this));
                } else {
                    for (ServerHelperModule.Entry entry : (Iterable<ServerHelperModule.Entry>)(Object)(this.entries())) {
                        if (entry.bind().getKeyCode() == i) {
                            this.isValid22(mc, entry);
                            return;
                        }
                    }
                }
            }
        }
    }

    public int computeIndex140(LocalPlayer player, ServerHelperModule.Entry entry) {
        if (player == null) {
            return 0;
        }

        int obj = entry.accepts(player.getOffhandItem()) ? player.getOffhandItem().getCount() : 0;

        for (int i = 0; i < 36; i++) {
            if (entry.accepts(player.getInventory().getItem(i))) {
                obj += player.getInventory().getItem(i).getCount();
            }
        }

        return obj + computeIndex139(player, entry);
    }

    private static int computeIndex139(LocalPlayer player, ServerHelperModule.Entry entry) {
        int obj = 0;

        for (int i = 0; i <= 36; i++) {
            ItemStack obj2 = i == 36 ? player.getOffhandItem() : player.getInventory().getItem(i);
            BundleContents bundleContents = obj2.get(DataComponents.BUNDLE_CONTENTS);
            if (bundleContents != null) {
                Iterator obj3 = bundleContents.items().iterator();

                while (obj3.hasNext()) {
                    ItemStack obj4 = ((ItemStackTemplate)obj3.next()).create();
                    if (entry.accepts(obj4)) {
                        obj += obj4.getCount();
                    }
                }
            }
        }

        return obj;
    }

    public boolean isValid22(Minecraft mc, ServerHelperModule.Entry entry) {
        ClickActionModule clickActionModule = (ClickActionModule)ModuleRegistry.INSTANCE.getByClass(ClickActionModule.class);
        LocalPlayer player = mc.player;
        if (this.isEnabled() && clickActionModule != null && player != null && this.bundleUse == null && this.fullUse == null && this.entry126 == null && !clickActionModule.check236()
            )
         {
            Item obj = entry.item();
            Objects.requireNonNull(entry);
            if (ClickActionController.computeIndex135(player, obj, makePredicate21(entry)) >= 0) {
                return this.check278(mc, clickActionModule, entry, -1);
            }

            if (clickActionModule.check237()) {
                return false;
            }

            if (entry.accepts(player.getOffhandItem())) {
                if (mc.gameMode != null && mc.gui.screen() == null && !player.isUsingItem() && !player.getCooldowns().isOnCooldown(player.getOffhandItem())
                    )
                 {
                    update168(mc, player, entry);
                    return true;
                } else {
                    return false;
                }
            } else if (computeIndex139(player, entry) == 0) {
                return false;
            } else if (moving(player)) {
                this.entry126 = entry;
                this.count1076 = player.tickCount;
                this.update164(mc, player);
                return true;
            } else {
                return this.check279(mc, player, entry);
            }
        } else {
            return false;
        }
    }

    private static boolean moving(LocalPlayer player) {
        Vec3 deltaMovement = player.getDeltaMovement();
        return player.isSprinting() || deltaMovement.x * deltaMovement.x + deltaMovement.z * deltaMovement.z > 9.0E-4;
    }

    private boolean check279(Minecraft mc, LocalPlayer player, ServerHelperModule.Entry entry) {
        Objects.requireNonNull(entry);
        InventoryTransactions.Taken taken = InventoryTransactions.takeFrom(mc, makePredicate22(entry));
        if (taken == null) {
            Objects.requireNonNull(entry);
            InventoryTransactions.GridTake gridTake = InventoryTransactions.takeIntoGrid(mc, makePredicate23(entry));
            if (gridTake == null) {
                NotificationsHudWidget.icon("ServerHelper", "Не удалось достать " + entry.name() + " из мешочка: сетка крафта занята", "", -39296, "spark");
                return false;
            } else {
                this.fullUse = new ServerHelperModule.FullUse(player, entry, gridTake);
                this.fullUse.count1065 = player.tickCount;
                this.update164(mc, player);
                return true;
            }
        } else {
            InventoryMoveModule inventoryMoveModule = (InventoryMoveModule)ModuleRegistry.INSTANCE.getByClass(InventoryMoveModule.class);
            long l = inventoryMoveModule == null ? 0L : inventoryMoveModule.computeKey14();
            this.bundleUse = new ServerHelperModule.BundleUse(player, entry, taken, player.tickCount, l);
            this.enabled430 = true;
            this.stamp392 = 0L;
            this.update164(mc, player);
            return true;
        }
    }

    public boolean isValid21(Minecraft mc, PotionSelectionScreen potionSelectionScreen, ServerHelperModule.Entry entry) {
        LocalPlayer player = mc.player;
        if (this.isEnabled() && this.check277() && player != null && mc.gui.screen() == potionSelectionScreen && this.wheelUse == null) {
            this.wheelUse = new ServerHelperModule.WheelUse(player, potionSelectionScreen, entry, player.tickCount);
            return true;
        } else {
            return false;
        }
    }

    private boolean check274() {
        return "CopyTime".equals(this.choiceSetting10.getValue());
    }

    private boolean check275() {
        return "FunTime".equals(this.choiceSetting10.getValue());
    }

    private int computeIndex142() {
        ThreadLocalRandom obj = ThreadLocalRandom.current();
        return this.check275() ? 150 + obj.nextInt(51) : 75 + obj.nextInt(51);
    }

    private boolean check278(Minecraft mc, ClickActionModule clickActionModule, ServerHelperModule.Entry entry, int i) {
        boolean obj = this.check274();
        int[] ints = new int[3];
        if (!obj) {
            ints[1] = this.computeIndex142();
        }

        boolean obj4;
        if (i >= 0) {
            Item obj5 = entry.item();
            Objects.requireNonNull(entry);
            obj4 = clickActionModule.requestExtractedItem(
                mc, obj5, i, makeMcobj5i(entry), makeBooleanSupplier32(this), ints[0], ints[1], ints[2], entry.self()
            );
        } else {
            Item obj3 = entry.item();
            Objects.requireNonNull(entry);
            obj4 = clickActionModule.check241(mc, obj3, makePredicate24(entry), makeBooleanSupplier34(this), ints[0], ints[1], ints[2], entry.self());
        }

        boolean obj2 = obj4;
        if (obj2 && obj) {
            clickActionModule.useSilently();
        } else if (obj2 && this.check275()) {
            clickActionModule.holdInHand(150, 200);
        }

        return obj2;
    }

    private static void update168(Minecraft mc, LocalPlayer player, ServerHelperModule.Entry entry) {
        float xRot = player.getXRot();

        try {
            if (entry.self()) {
                player.setXRot(90.0F);
            }

            SwingAnimation interactAnimation = player.getOffhandItem().getInteractAnimation();
            if (mc.gameMode.useItem(player, InteractionHand.OFF_HAND) instanceof Success) {
                player.swing(InteractionHand.OFF_HAND, interactAnimation, false);
            }
        } finally {
            player.setXRot(xRot);
        }
    }

    private void update167(Minecraft mc, ServerHelperModule.Entry entry, int i) {
        LocalPlayer player = mc.player;
        if (player != null && mc.gameMode != null && entry.accepts(player.getInventory().getItem(i))) {
            Inventory inventory = player.getInventory();
            int selectedSlot = inventory.getSelectedSlot();
            float yRot = player.getYRot();
            float xRot = player.getXRot();
            MultiPlayerGameModeAccessor1 gameMode = (MultiPlayerGameModeAccessor1)mc.gameMode;

            try {
                inventory.setSelectedSlot(i);
                gameMode.veylance$syncSelectedSlot();
                SwingAnimation interactAnimation = player.getInventory().getItem(i).getInteractAnimation();
                if (entry.self()) {
                    player.setXRot(90.0F);
                }

                if (mc.gameMode.useItem(player, InteractionHand.MAIN_HAND) instanceof Success) {
                    player.swing(InteractionHand.MAIN_HAND, interactAnimation, false);
                }
            } finally {
                player.setYRot(yRot);
                player.setXRot(xRot);
                inventory.setSelectedSlot(selectedSlot);
                gameMode.veylance$syncSelectedSlot();
            }
        }
    }

    @Override
    public void tick(Minecraft mc) {
        if (!mc.getWindow().isFocused() || mc.player == null || mc.level == null) {
            this.tracked32.clear();
        }

        LocalPlayer player = mc.player;
        if (this.wheelUse != null) {
            Screen obj = mc.gui.screen();
            if (player == this.wheelUse.player()
                && !player.isDeadOrDying()
                && mc.isWindowActive()
                && this.check277()
                && player.tickCount - this.wheelUse.startedAt() <= 12
                && (obj == null || obj == this.wheelUse.wheel())) {
                if (obj == this.wheelUse.wheel()) {
                    mc.gui.setScreen(null);
                }

                if (ClickActionController.check245(mc) && this.isValid22(mc, this.wheelUse.entry())) {
                    this.wheelUse = null;
                }
            } else {
                this.wheelUse = null;
            }
        }

        this.update164(mc, player);
        if (this.entry126 != null) {
            this.update166(mc, player);
        }

        if (this.fullUse != null) {
            this.update165(mc, player);
        }

        if (this.bundleUse != null) {
            if (player == this.bundleUse.player() && !player.isDeadOrDying()) {
                int obj3 = player.tickCount - this.bundleUse.startedAt();
                InventoryMoveModule inventoryMoveModule = (InventoryMoveModule)ModuleRegistry.INSTANCE.getByClass(InventoryMoveModule.class);
                if (inventoryMoveModule != null && inventoryMoveModule.check227()) {
                    if (this.enabled431) {
                        this.stamp393 = System.nanoTime();
                    }
                } else if (this.enabled430 && inventoryMoveModule != null && inventoryMoveModule.computeKey14() != this.bundleUse.discardRevision()) {
                    this.reset31();
                } else {
                    ClickActionModule clickActionModule = (ClickActionModule)ModuleRegistry.INSTANCE.getByClass(ClickActionModule.class);
                    ServerHelperModule.Entry entry2 = this.bundleUse.entry();
                    InventoryTransactions.Taken taken2 = this.bundleUse.taken();
                    if (this.enabled430) {
                        if (this.isEnabled() && obj3 <= 60) {
                            ItemStack item = player.getInventory().getItem(taken2.slot());
                            if (entry2.accepts(item) && clickActionModule != null && this.check278(mc, clickActionModule, entry2, taken2.slot())) {
                                this.enabled430 = false;
                                this.stamp392 = System.nanoTime();
                                return;
                            }

                            return;
                        }

                        this.enabled430 = false;
                    }

                    if (!taken2.needsRestore()) {
                        this.reset31();
                    } else {
                        boolean obj2 = this.stamp392 != 0L && clickActionModule != null && clickActionModule.computeKey17() - this.stamp392 > 0L;
                        if (clickActionModule == null || obj2 || !clickActionModule.check236() && !clickActionModule.check237()) {
                            if (!this.enabled431) {
                                if (InventoryTransactions.requestResync(mc)) {
                                    this.enabled431 = true;
                                    this.stamp393 = System.nanoTime();
                                } else if (obj3 <= 200) {
                                    return;
                                }
                            }

                            if ((!this.enabled431 || ServerActionCooldown.isReady(mc, this.stamp393) || obj3 > 200)
                                && (clickActionModule == null || !clickActionModule.check236() && !clickActionModule.check237())) {
                                Objects.requireNonNull(entry2);
                                if (InventoryTransactions.restoreFromBundle(mc, taken2, makePredicate25(entry2)) || obj3 > 200) {
                                    this.reset31();
                                }
                            }
                        }
                    }
                }
            } else {
                this.reset31();
            }
        }
    }

    private void update165(Minecraft mc, LocalPlayer player) {
        ServerHelperModule.FullUse obj = this.fullUse;
        if (player == obj.player8 && !player.isDeadOrDying() && mc.getConnection() != null && mc.gameMode != null) {
            int obj2 = obj.gridTake1.hotbar();
            if (!obj.enabled429) {
                MultiPlayerGameModeAccessor1 gameMode = (MultiPlayerGameModeAccessor1)mc.gameMode;
                if (obj.count1066 < 0) {
                    if (player.tickCount - obj.count1065 >= 1 && !player.isUsingItem() && mc.gui.screen() == null) {
                        if (this.check274()) {
                            this.update167(mc, obj.entry125, obj2);
                            obj.count1064++;
                            obj.enabled429 = true;
                            obj.count1065 = player.tickCount;
                            obj.stamp391 = 0L;
                        } else {
                            obj.count1066 = player.getInventory().getSelectedSlot();
                            player.getInventory().setSelectedSlot(obj2);
                            gameMode.veylance$syncSelectedSlot();
                            obj.stamp389 = System.nanoTime();
                            obj.stamp390 = this.computeIndex142() * 1000000L;
                        }
                    }
                } else {
                    long obj3 = System.nanoTime() - obj.stamp389;
                    boolean flag = this.check275() && obj3 >= 150000000L && obj3 + 50000000L > 200000000L;
                    if (obj3 >= obj.stamp390 || flag) {
                        int obj4 = obj.count1066;
                        obj.count1066 = -1;
                        this.update167(mc, obj.entry125, obj2);
                        player.getInventory().setSelectedSlot(obj4);
                        gameMode.veylance$syncSelectedSlot();
                        obj.count1064++;
                        obj.enabled429 = true;
                        obj.count1065 = player.tickCount;
                        obj.stamp391 = 0L;
                    }
                }
            } else if (obj.stamp391 == 0L) {
                if (player.tickCount - obj.count1065 >= 2) {
                    InventoryTransactions.requestResyncDirect(mc);
                    obj.stamp391 = System.nanoTime();
                }
            } else if (ServerActionCooldown.isReady(mc, obj.stamp391)) {
                if (!obj.entry125.accepts(player.getInventory().getItem(obj2))) {
                    InventoryTransactions.finishGrid(mc, obj.gridTake1);
                    this.fullUse = null;
                } else if (obj.count1064 < 3) {
                    obj.enabled429 = false;
                    obj.count1065 = player.tickCount;
                } else {
                    NotificationsHudWidget.icon(
                        "ServerHelper", "Сервер не дал кинуть " + obj.entry125.name() + ". Предмет из хотбара лежит в сетке крафта", "", -39296, "spark"
                    );
                    this.fullUse = null;
                }
            }
        } else {
            this.fullUse = null;
        }
    }

    private void update164(Minecraft mc, LocalPlayer player) {
        if (player != null && (this.bundleUse != null || this.fullUse != null || this.entry126 != null)) {
            InventoryMoveModule inventoryMoveModule = (InventoryMoveModule)ModuleRegistry.INSTANCE.getByClass(InventoryMoveModule.class);
            if (inventoryMoveModule != null) {
                inventoryMoveModule.update138(mc);
            }
        }
    }

    private void update166(Minecraft mc, LocalPlayer player) {
        ServerHelperModule.Entry obj = this.entry126;
        if (player != null && !player.isDeadOrDying() && this.isEnabled() && mc.gui.screen() == null) {
            int obj2 = player.tickCount - this.count1076;
            if (obj2 >= 1 && (!moving(player) || obj2 >= 8)) {
                this.entry126 = null;
                if (computeIndex139(player, obj) > 0) {
                    this.check279(mc, player, obj);
                }
            }
        } else {
            this.entry126 = null;
        }
    }

    private void reset31() {
        this.bundleUse = null;
        this.enabled431 = false;
        this.enabled430 = false;
        this.stamp392 = 0L;
    }

    @Override
    protected void onEnable() {
        this.tracked32.clear();
    }

    @Override
    protected void onDisable() {
        this.tracked32.clear();
        this.enabled430 = false;
        if (!this.isValid20()) {
            this.reset31();
        }

        this.wheelUse = null;
        this.entry126 = null;
    }

    private boolean lmb_potion_0() {
        return !this.check277() && !this.check276();
    }

    private boolean lmb_entry_0() {
        return !this.check276();
    }

    private boolean lmb_new_0() {
        return !this.check276();
    }

    private static Optional lmb_ftid_1(CompoundTag compoundTag) {
        return compoundTag.getString("minecraft:ftid");
    }

    private static Optional lmb_ftid_0(CompoundTag compoundTag) {
        return compoundTag.getString("minecraft:ftid");
    }

    public static Supplier<Optional> makeSupplier6(CompoundTag compoundTag) {
        return () -> ServerHelperModule.readValue632(compoundTag);
    }

    public static BooleanSupplier makeBooleanSupplier27(ServerHelperModule serverHelperModule) {
        return () -> ServerHelperModule.readValue633(serverHelperModule);
    }

    public static BooleanSupplier makeBooleanSupplier28(ServerHelperModule serverHelperModule) {
        return () -> serverHelperModule.check277();
    }

    public static BooleanSupplier makeBooleanSupplier29(ServerHelperModule serverHelperModule) {
        return () -> ServerHelperModule.readValue634(serverHelperModule);
    }

    public static BooleanSupplier makeBooleanSupplier30(ServerHelperModule serverHelperModule) {
        return () -> ServerHelperModule.readValue635(serverHelperModule);
    }

    public static BooleanSupplier makeBooleanSupplier31(ServerHelperModule serverHelperModule) {
        return () -> serverHelperModule.check276();
    }

    public static Predicate<ItemStack> makePredicate21(ServerHelperModule.Entry entry) {
        return (_p0) -> entry.accepts((ItemStack)_p0);
    }

    public static Predicate<ItemStack> makePredicate22(ServerHelperModule.Entry entry) {
        return (_p0) -> entry.accepts((ItemStack)_p0);
    }

    public static Predicate<ItemStack> makePredicate23(ServerHelperModule.Entry entry) {
        return (_p0) -> entry.accepts((ItemStack)_p0);
    }

    public static Predicate<ItemStack> makeMcobj5i(ServerHelperModule.Entry entry) {
        return (_p0) -> entry.accepts((ItemStack)_p0);
    }

    public static BooleanSupplier makeBooleanSupplier32(ServerHelperModule serverHelperModule) {
        return () -> serverHelperModule.isEnabled();
    }

    public static Predicate<ItemStack> makePredicate24(ServerHelperModule.Entry entry) {
        return (_p0) -> entry.accepts((ItemStack)_p0);
    }

    public static BooleanSupplier makeBooleanSupplier34(ServerHelperModule serverHelperModule) {
        return () -> serverHelperModule.isEnabled();
    }

    public static Predicate<ItemStack> makePredicate25(ServerHelperModule.Entry entry) {
        return (_p0) -> entry.accepts((ItemStack)_p0);
    }

    public static Optional readValue631(CompoundTag compoundTag) {
        return lmb_ftid_0(compoundTag);
    }

    public static Optional readValue632(CompoundTag compoundTag) {
        return lmb_ftid_1(compoundTag);
    }

    public static boolean readValue633(ServerHelperModule serverHelperModule) {
        return serverHelperModule.lmb_new_0();
    }

    public static boolean readValue634(ServerHelperModule serverHelperModule) {
        return serverHelperModule.lmb_entry_0();
    }

    public static boolean readValue635(ServerHelperModule serverHelperModule) {
        return serverHelperModule.lmb_potion_0();
    }

    public record BundleUse(LocalPlayer player, ServerHelperModule.Entry entry, InventoryTransactions.Taken taken, int startedAt, long discardRevision) {
        @Override
        public final String toString() {
            return RecordSupport.toString(
                this,
                ServerHelperModule.BundleUse.class,
                "player;entry;taken;startedAt;discardRevision",
                "1:player\n1:entry\n1:taken\n1:startedAt\n1:discardRevision"
            );
        }

        @Override
        public final int hashCode() {
            return RecordSupport.hashCode(
                this,
                ServerHelperModule.BundleUse.class,
                "player;entry;taken;startedAt;discardRevision",
                "1:player\n1:entry\n1:taken\n1:startedAt\n1:discardRevision"
            );
        }

        @Override
        public final boolean equals(Object obj) {
            return RecordSupport.equals(
                this,
                obj,
                ServerHelperModule.BundleUse.class,
                "player;entry;taken;startedAt;discardRevision",
                "1:player\n1:entry\n1:taken\n1:startedAt\n1:discardRevision"
            );
        }
    }

    public record Entry(String name, Item item, String ftid, int color, int nameColor, KeyBindSetting bind, boolean self, ServerHelperModule.HolyTag holy) {
        public boolean accepts(ItemStack stack) {
            if (!stack.is(this.item)) {
                return false;
            }

            if (this.holy != null) {
                return this.holy.matches(stack);
            }

            if (this.ftid == null) {
                return true;
            }

            String obj = ServerHelperModule.resolveLabel55(stack);
            if (obj != null) {
                return this.ftid.equals(obj) || ("minecraft:" + this.ftid).equals(obj);
            }

            PotionContents obj2 = stack.get(DataComponents.POTION_CONTENTS);
            return obj2 != null
                && obj2.customColor().orElse(-1) == this.color
                && this.name.equalsIgnoreCase(StringUtil.stripColor(stack.getHoverName().getString()).replace(' ', ' ').strip());
        }

        public ItemStack icon() {
            ItemStack itemStack = new ItemStack(this.item);
            if (this.ftid == null) {
                return itemStack;
            }

            itemStack.set(DataComponents.POTION_CONTENTS, new PotionContents(Optional.empty(), Optional.of(this.color), List.of(), Optional.empty()));
            itemStack.set(DataComponents.CUSTOM_NAME, Component.literal(this.name).withStyle(makeUnaryOperator2(this)));
            return itemStack;
        }

        @Override
        public final String toString() {
            return RecordSupport.toString(
                this,
                ServerHelperModule.Entry.class,
                "name;item;ftid;color;nameColor;bind;self;holy",
                "1:name\n1:item\n1:ftid\n1:color\n1:nameColor\n1:bind\n1:self\n1:holy"
            );
        }

        @Override
        public final int hashCode() {
            return RecordSupport.hashCode(
                this,
                ServerHelperModule.Entry.class,
                "name;item;ftid;color;nameColor;bind;self;holy",
                "1:name\n1:item\n1:ftid\n1:color\n1:nameColor\n1:bind\n1:self\n1:holy"
            );
        }

        @Override
        public final boolean equals(Object obj) {
            return RecordSupport.equals(
                this,
                obj,
                ServerHelperModule.Entry.class,
                "name;item;ftid;color;nameColor;bind;self;holy",
                "1:name\n1:item\n1:ftid\n1:color\n1:nameColor\n1:bind\n1:self\n1:holy"
            );
        }

        private Style lmb_icon_0(Style style) {
            return style.withColor(this.nameColor).withItalic(false);
        }

        public static UnaryOperator<Style> makeUnaryOperator2(ServerHelperModule.Entry entry) {
            return new ServerHelperModule.Entry.UnaryOperatorHandler(entry);
        }

        public static Style readValue664(ServerHelperModule.Entry entry, Style style) {
            return entry.lmb_icon_0(style);
        }

        public static final class UnaryOperatorHandler implements UnaryOperator {
            private final ServerHelperModule.Entry capture0;

            public UnaryOperatorHandler(ServerHelperModule.Entry entry) {
                this.capture0 = entry;
            }

            @Override
            public Object apply(Object obj) {
                return ServerHelperModule.Entry.readValue664(this.capture0, (Style)obj);
            }
        }
    }

    public static final class FullUse {
        public final LocalPlayer player8;
        public final ServerHelperModule.Entry entry125;
        public final InventoryTransactions.GridTake gridTake1;
        public boolean enabled429;
        public int count1064;
        public int count1065;
        public int count1066 = -1;
        public long stamp389;
        public long stamp390;
        public long stamp391;

        public FullUse(LocalPlayer player, ServerHelperModule.Entry entry, InventoryTransactions.GridTake gridTake) {
            this.player8 = player;
            this.entry125 = entry;
            this.gridTake1 = gridTake;
        }
    }

    public record HolyTag(String compound, String field, String value) {
        public boolean matches(ItemStack stack) {
            CustomData obj = stack.get(DataComponents.CUSTOM_DATA);
            if (obj == null) {
                return false;
            }

            Optional obj2 = obj.copyTag().getCompound(this.compound).flatMap((java.util.function.Function<CompoundTag, Optional<Object>>)(java.util.function.Function<?, ?>)makeFunction17(this));
            String str = this.value;
            Objects.requireNonNull(this.value);
            return obj2.filter(makePredicate31(str)).isPresent();
        }

        @Override
        public final String toString() {
            return RecordSupport.toString(this, ServerHelperModule.HolyTag.class, "compound;field;value", "1:compound\n1:field\n1:value");
        }

        @Override
        public final int hashCode() {
            return RecordSupport.hashCode(this, ServerHelperModule.HolyTag.class, "compound;field;value", "1:compound\n1:field\n1:value");
        }

        @Override
        public final boolean equals(Object obj) {
            return RecordSupport.equals(this, obj, ServerHelperModule.HolyTag.class, "compound;field;value", "1:compound\n1:field\n1:value");
        }

        private Optional lmb_matches_0(CompoundTag compoundTag) {
            return compoundTag.getString(this.field);
        }

        public static Function<CompoundTag, Optional> makeFunction17(ServerHelperModule.HolyTag holyTag) {
            return new ServerHelperModule.HolyTag.FunctionHandler5(holyTag);
        }

        public static Predicate<String> makePredicate31(String str) {
            return new ServerHelperModule.HolyTag.PredicateHandler5(str);
        }

        public static Optional readValue760(ServerHelperModule.HolyTag holyTag, CompoundTag compoundTag) {
            return holyTag.lmb_matches_0(compoundTag);
        }

        public static final class FunctionHandler5 implements Function {
            private final ServerHelperModule.HolyTag capture0;

            public FunctionHandler5(ServerHelperModule.HolyTag holyTag) {
                this.capture0 = holyTag;
            }

            @Override
            public Object apply(Object obj) {
                return ServerHelperModule.HolyTag.readValue760(this.capture0, (CompoundTag)obj);
            }
        }

        public static final class PredicateHandler5 implements Predicate {
            private final String capture0;

            public PredicateHandler5(String str) {
                this.capture0 = str;
            }

            @Override
            public boolean test(Object obj) {
                return this.capture0.equals((String)obj);
            }
        }
    }

    public record WheelUse(LocalPlayer player, PotionSelectionScreen wheel, ServerHelperModule.Entry entry, int startedAt) {
        @Override
        public final String toString() {
            return RecordSupport.toString(this, ServerHelperModule.WheelUse.class, "player;wheel;entry;startedAt", "1:player\n1:wheel\n1:entry\n1:startedAt");
        }

        @Override
        public final int hashCode() {
            return RecordSupport.hashCode(this, ServerHelperModule.WheelUse.class, "player;wheel;entry;startedAt", "1:player\n1:wheel\n1:entry\n1:startedAt");
        }

        @Override
        public final boolean equals(Object obj) {
            return RecordSupport.equals(
                this, obj, ServerHelperModule.WheelUse.class, "player;wheel;entry;startedAt", "1:player\n1:wheel\n1:entry\n1:startedAt"
            );
        }
    }
}
