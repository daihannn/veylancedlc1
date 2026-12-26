package ru.veylance.client.module.combat;

import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ServerboundUseItemPacket;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.EntityHitResult;
import ru.veylance.client.module.BooleanSetting;
import ru.veylance.client.module.ClientModule;
import ru.veylance.client.module.ModuleCategory;
import ru.veylance.client.module.ModuleRegistry;
import ru.veylance.client.module.combat.killaura.AttackAuraModule;
import ru.veylance.client.module.combat.killaura.LookRotation;
import ru.veylance.client.module.combat.killaura.RotationController;
import ru.veylance.client.module.movement.InventoryMoveModule;
import ru.veylance.client.module.player.ClickActionModule;
import ru.veylance.client.util.InventoryTransactions;
import ru.veylance.client.util.MacePhysics;
import ru.veylance.mixin.MultiPlayerGameModeAccessor1;

/** Recoin MaceHelper state machine, adapted to the native inventory/rotation hooks. */
public final class MaceHelperModule extends ClientModule {
    private final BooleanSetting maximumDamage = (BooleanSetting)addSetting(
        new BooleanSetting("maximumDamage", "Maximum damage", true));
    private final BooleanSetting fastRotation = (BooleanSetting)addSetting(
        new BooleanSetting("fastRotation", "Fast rotation", false));
    private LocalPlayer player;
    private int returnSlot = -1, inventorySlot = -1, swapSlot = -1;
    private int restoreDelay, launchWait, swordDelay, lastTick = -1;
    private boolean queued, waitingLaunch, windSession, attackedInAir, swapped, windActivated;
    private boolean inventoryPending;
    private int predictionTick = -1;
    private double predictedFall;

    public MaceHelperModule() {
        super("macehelper", "MaceHelper", ModuleCategory.COMBAT, "hud-sword", 0, false);
    }

    public static MaceHelperModule instance() {
        return (MaceHelperModule)ModuleRegistry.INSTANCE.getByClass(MaceHelperModule.class);
    }

    public boolean windSession() {
        return isEnabled() && player == Minecraft.getInstance().player && windSession;
    }

    public static float aimRangeAddition(LocalPlayer p) {
        MaceHelperModule helper = instance();
        if (helper == null || !helper.isEnabled() || p == null || p.onGround() || p.isFallFlying()) return 0;
        helper.context(p);
        return helper.findMace(true) >= 0 || helper.findMace(false) >= 0
            ? helper.predictedFall() >= 4.5 ? 10 : 0 : 0;
    }

    /** Retains the existing cooldown entry point used by AttackAura. */
    public static boolean isValid5(LocalPlayer p, int lookahead) {
        return !p.getCooldowns().isOnCooldown(p.getMainHandItem()) && MacePhysics.canSmash(p);
    }

    public static boolean canAttack(LocalPlayer p, LivingEntity target, int lead, boolean spookyTime) {
        if (!isValid5(p, lead) || p.getDeltaMovement().y >= 0) return false;
        MaceHelperModule helper = instance();
        if (spookyTime && helper != null && helper.isEnabled() && helper.maximumDamage.getValue()
            && p.fallDistance > 3 && !MacePhysics.landingWithinTwoTicks(p)) return false;
        return MacePhysics.inSmashWindow(p, target, lead);
    }

    public void update54(Minecraft mc, Packet<?> packet) {
        if (!isEnabled() || mc.player == null) return;
        context(mc.player);
        if (!(packet instanceof ServerboundUseItemPacket use)
            || !player.getItemInHand(use.hand()).is(Items.WIND_CHARGE)) return;
        if (findMace(true) < 0 && findMace(false) < 0) {
            queued = waitingLaunch = windSession = false;
            return;
        }
        queued = true;
        windActivated = true;
        swordDelay = 0;
        windSession = waitingLaunch = true;
        attackedInAir = false;
        launchWait = 0;
    }

    public static void onAttack(net.minecraft.world.entity.player.Player attacker, Entity target) {
        MaceHelperModule helper = instance();
        if (helper == null || !helper.isEnabled() || !(target instanceof LivingEntity)
            || attacker != Minecraft.getInstance().player || !attacker.getMainHandItem().is(Items.MACE)) return;
        helper.context((LocalPlayer)attacker);
        if (helper.combatEnabled()) {
            helper.attackedInAir = !attacker.onGround();
            if (!helper.windActivated) helper.swordDelay = 3;
        }
    }

    public void update53(Minecraft mc) {
        context(mc.player);
        if (!isEnabled() || player == null || mc.level == null) return;
        if (lastTick == player.tickCount) return;
        lastTick = player.tickCount;
        if (windActivated && !queued && !busy(mc) && !holdingMace()) {
            windActivated = swapped = false;
            returnSlot = inventorySlot = swapSlot = -1;
            restoreDelay = 0;
        }
        if (player.onGround()) attackedInAir = false;
        if (swordDelay > 0 && (swordDelay > 1 || !busy(mc)) && --swordDelay == 0 && holdingMace()) {
            if (restore(mc)) selectSword(mc);
            else swordDelay = 1;
        }
        if (findMace(true) < 0 && findMace(false) < 0) queued = waitingLaunch = windSession = false;
        if (waitingLaunch) {
            if (player.onGround() && !player.isInWater()) {
                if (++launchWait >= 20) waitingLaunch = false;
            } else waitingLaunch = false;
        }
        if (windSession && !waitingLaunch && (player.onGround() || player.isInWater())) windSession = false;
        if (restoreDelay > 0) restoreDelay--;
        if (!windActivated && !queued && !waitingLaunch && swordDelay <= 0 && swapped
            && (player.isInWater() || player.tickCount < 5 || player.onGround() && restoreDelay <= 0)) {
            if (!restore(mc)) return;
            queued = false;
        }
        if (!queued) {
            LivingEntity target = target(mc);
            if (!swapped && !attackedInAir && !holdingMace() && target != null && target.isAlive()
                && !target.isSpectator() && !player.onGround() && player.fallDistance > 0
                && player.getDeltaMovement().y < 0 && horizontalDistanceSquared(target) <= 36
                && !player.getCooldowns().isOnCooldown(new ItemStack(Items.MACE))
                && predictedFall() >= 4.5 && !busy(mc)) equipMace(mc);
        } else if (!busy(mc) && equipMace(mc)) queued = false;
        snapRotation(mc);
    }

    private void snapRotation(Minecraft mc) {
        if (!fastRotation.getValue() || !holdingMace() || !MacePhysics.canSmash(player)
            || player.getDeltaMovement().y >= 0 || busy(mc)) return;
        AttackAuraModule aura = (AttackAuraModule)ModuleRegistry.INSTANCE.getByClass(AttackAuraModule.class);
        LivingEntity target = aura != null && aura.isEnabled() ? aura.resolveLivingEntity4() : null;
        if (target == null || !target.isAlive() || !MacePhysics.inSmashWindow(player, target, -1)) return;
        float yaw = RotationController.check280(player) ? RotationController.yaw() : player.getYRot();
        float pitch = RotationController.check280(player) ? RotationController.pitch() : player.getXRot();
        var eye = player.getEyePosition();
        if (target.getBoundingBox().clip(eye, eye.add(Entity.calculateViewVector(pitch, yaw).scale(1000))).isPresent()) return;
        LookRotation look = aura.resolveLookRotation(1);
        if (look == null) look = LookRotation.between(eye, target.getBoundingBox().getCenter());
        ThreadLocalRandom random = ThreadLocalRandom.current();
        RotationController.setOwnedRotation(this, player, look.yaw() + random.nextFloat(-2, 2),
            net.minecraft.util.Mth.clamp(look.pitch() + random.nextFloat(-2, 2), -90, 90), 1);
    }

    private boolean combatEnabled() {
        var aura = ModuleRegistry.INSTANCE.getByClass(AttackAuraModule.class);
        var trigger = ModuleRegistry.INSTANCE.getByClass(TriggerBotModule.class);
        return aura != null && aura.isEnabled() || trigger != null && trigger.isEnabled();
    }

    private LivingEntity target(Minecraft mc) {
        AttackAuraModule aura = (AttackAuraModule)ModuleRegistry.INSTANCE.getByClass(AttackAuraModule.class);
        LivingEntity target = aura != null && aura.isEnabled() ? aura.resolveLivingEntity4() : null;
        if (target != null) return target;
        TriggerBotModule trigger = (TriggerBotModule)ModuleRegistry.INSTANCE.getByClass(TriggerBotModule.class);
        return trigger != null && trigger.isEnabled() && mc.hitResult instanceof EntityHitResult hit
            && hit.getEntity() instanceof LivingEntity living ? living : null;
    }

    private double horizontalDistanceSquared(LivingEntity target) {
        double x = player.getX() - target.getX(), z = player.getZ() - target.getZ();
        return x * x + z * z;
    }

    private double predictedFall() {
        if (predictionTick != player.tickCount) {
            predictionTick = player.tickCount;
            predictedFall = MacePhysics.landing(player)
                .map(pos -> player.fallDistance + Math.max(0, player.getY() - pos.y)).orElse(0.0);
        }
        return predictedFall;
    }

    private boolean holdingMace() { return player.getMainHandItem().is(Items.MACE); }

    private int findMace(boolean hotbar) {
        for (int slot = hotbar ? 0 : 9; slot < (hotbar ? 9 : 36); slot++)
            if (player.getInventory().getItem(slot).is(Items.MACE)) return slot;
        return -1;
    }

    private int weaponSlot() {
        for (int slot = 0; slot < 9; slot++) {
            ItemStack stack = player.getInventory().getItem(slot);
            if (!stack.isEmpty() && (stack.is(ItemTags.SWORDS) || stack.is(ItemTags.AXES))) return slot;
        }
        return -1;
    }

    private int restoreSlot() {
        if (returnSlot >= 0 && returnSlot < 9) {
            ItemStack stack = player.getInventory().getItem(returnSlot);
            if (!stack.isEmpty() && !stack.is(Items.WIND_CHARGE) && !stack.is(Items.MACE)) return returnSlot;
        }
        int weapon = weaponSlot();
        if (weapon >= 0) return weapon;
        for (int slot = 0; slot < 9; slot++) {
            ItemStack stack = player.getInventory().getItem(slot);
            if (!stack.is(Items.WIND_CHARGE) && !stack.is(Items.MACE)) return slot;
        }
        return returnSlot >= 0 ? returnSlot : 0;
    }

    private boolean equipMace(Minecraft mc) {
        if (swapped || holdingMace()) return true;
        int hotbar = findMace(true), bag = hotbar < 0 ? findMace(false) : -1;
        if (hotbar < 0 && bag < 0) return false;
        int selected = player.getInventory().getSelectedSlot();
        int previous = player.getInventory().getItem(selected).is(Items.WIND_CHARGE)
            ? Math.max(0, weaponSlot()) : selected;
        if (hotbar >= 0) {
            returnSlot = previous;
            inventorySlot = swapSlot = -1;
            swapped = true;
            restoreDelay = 2;
            select(mc, hotbar);
        } else {
            LocalPlayer expected = player;
            inventoryPending = true;
            boolean accepted = InventoryTransactions.run(mc, () -> {
                try {
                    if (mc.player != expected || !isEnabled()
                        || !expected.getInventory().getItem(bag).is(Items.MACE)) return;
                    InventoryTransactions.click(mc, InventoryTransactions.toMenuSlot(bag), selected, ContainerInput.SWAP);
                    returnSlot = previous;
                    inventorySlot = bag;
                    swapSlot = selected;
                    swapped = true;
                    restoreDelay = 2;
                } finally { if (player == expected) inventoryPending = false; }
            });
            if (!accepted) { inventoryPending = false; return false; }
        }
        return true;
    }

    private boolean restore(Minecraft mc) {
        if (!swapped) return true;
        if (busy(mc)) return false;
        if (inventorySlot >= 0) {
            LocalPlayer expected = player;
            int bag = inventorySlot, hotbar = swapSlot;
            inventoryPending = true;
            boolean accepted = InventoryTransactions.run(mc, () -> {
                try {
                    if (mc.player != expected) return;
                    if (expected.getInventory().getItem(hotbar).is(Items.MACE)) {
                        InventoryTransactions.click(mc, InventoryTransactions.toMenuSlot(bag), hotbar, ContainerInput.SWAP);
                    }
                    finishRestore();
                } finally { if (player == expected) inventoryPending = false; }
            });
            if (!accepted) inventoryPending = false;
            return accepted && !inventoryPending;
        } else select(mc, restoreSlot());
        finishRestore();
        return true;
    }

    private void finishRestore() {
        swapped = false;
        restoreDelay = launchWait = 0;
        waitingLaunch = false;
        returnSlot = inventorySlot = swapSlot = -1;
    }

    private void selectSword(Minecraft mc) {
        for (int slot = 0; slot < 36; slot++) {
            if (!player.getInventory().getItem(slot).is(ItemTags.SWORDS)) continue;
            if (slot < 9) select(mc, slot);
            else {
                int source = slot, selected = player.getInventory().getSelectedSlot();
                LocalPlayer expected = player;
                InventoryTransactions.run(mc, () -> {
                    if (mc.player == expected && isEnabled()) InventoryTransactions.click(mc,
                        InventoryTransactions.toMenuSlot(source), selected, ContainerInput.SWAP);
                });
            }
            return;
        }
    }

    private void select(Minecraft mc, int slot) {
        if (player.getInventory().getSelectedSlot() == slot) return;
        player.getInventory().setSelectedSlot(slot);
        if (mc.gameMode != null) ((MultiPlayerGameModeAccessor1)mc.gameMode).veylance$syncSelectedSlot();
    }

    private boolean busy(Minecraft mc) {
        if (inventoryPending || mc.player == null || mc.gameMode == null || player.containerMenu != player.inventoryMenu
            || !player.inventoryMenu.getCarried().isEmpty() || player.isUsingItem()) return true;
        ClickActionModule click = (ClickActionModule)ModuleRegistry.INSTANCE.getByClass(ClickActionModule.class);
        InventoryMoveModule move = (InventoryMoveModule)ModuleRegistry.INSTANCE.getByClass(InventoryMoveModule.class);
        return click != null && ClickActionModule.runStep208(click)
            || move != null && InventoryMoveModule.runStep384(move);
    }

    private void context(LocalPlayer current) {
        if (player == current) return;
        clear();
        player = current;
    }

    private void clear() {
        returnSlot = inventorySlot = swapSlot = lastTick = predictionTick = -1;
        restoreDelay = launchWait = swordDelay = 0;
        queued = waitingLaunch = windSession = attackedInAir = swapped = windActivated = false;
        predictedFall = 0;
        inventoryPending = false;
    }

    @Override protected void onDisable() {
        Minecraft mc = Minecraft.getInstance();
        if (player != null && player == mc.player && !windActivated) restore(mc);
        RotationController.release(this);
        clear();
        player = null;
    }
}
