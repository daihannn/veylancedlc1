package ru.veylance.client.module.combat;
import ru.veylance.client.module.combat.killaura.AttackAuraModule;
import ru.veylance.client.module.BooleanSetting;
import ru.veylance.client.util.BotPlayerClassifier;
import ru.veylance.client.module.player.ClickActionModule;
import ru.veylance.client.module.ClientModule;
import ru.veylance.client.util.CombatAttackRules;
import ru.veylance.client.util.CriticalHitTiming;
import ru.veylance.client.util.FriendsManager;
import ru.veylance.client.module.player.GodModeModule;
import ru.veylance.client.module.movement.InventoryMoveModule;
import ru.veylance.client.module.ModuleCategory;
import ru.veylance.client.module.ModuleRegistry;
import ru.veylance.client.module.MultiSelectSetting;
import ru.veylance.client.module.SliderSetting;
import ru.veylance.client.util.TriggerSwingState;

import java.util.List;
import java.util.Objects;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.BooleanSupplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.protocol.game.ServerboundPunchPacket;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.SwingAnimation;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

public final class TriggerBotModule extends ClientModule {
    private final BooleanSetting playersSetting;
    private final BooleanSetting mobsSetting;
    private final BooleanSetting animalsSetting;
    private final BooleanSetting npcSetting;
    private final BooleanSetting invisibleSetting;
    private final MultiSelectSetting targetsSetting;
    private final SliderSetting chargeSetting;
    private final SliderSetting reactionSetting;
    private final BooleanSetting onlyCritsSetting;
    private final BooleanSetting smartCritsSetting;
    private final BooleanSetting onlyWithWeaponSetting;
    private final BooleanSetting pauseWhileEatingSetting;
    private final BooleanSetting ignoreFriendsSetting;
    private Object state222;
    private Object cooldownPlayer;
    private int lastAttackTick=Integer.MIN_VALUE;
    private int nextAllowedAttackTick;
    private long stamp153;
    private long stamp154;
    private long stamp155;
    private static final long stamp156 = 300000000L;
    private static final int count519 = 8;
    private int count520;
    private boolean enabled181;

    public TriggerBotModule() {
        super("triggerbot", "TriggerBot", ModuleCategory.COMBAT, "hud-sword", 0.0F, false);
        this.playersSetting = new BooleanSetting("players", "Players", true);
        this.mobsSetting = new BooleanSetting("mobs", "Mobs", false);
        this.animalsSetting = new BooleanSetting("animals", "Animals", false);
        this.npcSetting = new BooleanSetting("npc", "NPC", false);
        this.invisibleSetting = new BooleanSetting("invisible", "Invisible", true);
        BooleanSetting playersSetting = this.playersSetting;
        BooleanSetting mobsSetting = this.mobsSetting;
        BooleanSetting animalsSetting = this.animalsSetting;
        BooleanSetting npcSetting = this.npcSetting;
        BooleanSetting invisibleSetting = this.invisibleSetting;
        List list = List.of(playersSetting, mobsSetting, animalsSetting, npcSetting, invisibleSetting);
        this.targetsSetting = (MultiSelectSetting)this.addSetting(new MultiSelectSetting("targets", "Targets", list));
        this.chargeSetting = (SliderSetting)this.addSetting(new SliderSetting("charge", "Charge", 80, 100, 1, 92, "%"));
        this.reactionSetting = (SliderSetting)this.addSetting(new SliderSetting("reaction", "Reaction", 0, 300, 10, 70, "ms"));
        this.onlyCritsSetting = (BooleanSetting)this.addSetting(new BooleanSetting("onlycrits", "Only crits", true));
        this.smartCritsSetting = (BooleanSetting)this.addSetting(new BooleanSetting("smartcrits", "Smart crits", true));
        this.onlyWithWeaponSetting = (BooleanSetting)this.addSetting(new BooleanSetting("weapononly", "Only with weapon", false));
        this.pauseWhileEatingSetting = (BooleanSetting)this.addSetting(new BooleanSetting("pauseeating", "Pause while eating", true));
        this.ignoreFriendsSetting = (BooleanSetting)this.addSetting(new BooleanSetting("friends", "Ignore friends", true));
        BooleanSetting smartCritsSetting = this.smartCritsSetting;
        BooleanSetting onlyCritsSetting = this.onlyCritsSetting;
        Objects.requireNonNull(onlyCritsSetting);
        BooleanSupplier booleanSupplier = resolveBooleanSupplier77(onlyCritsSetting);
        smartCritsSetting.setVisibility(booleanSupplier);
    }

    public static boolean check88(LocalPlayer var0_arg) {
        Object obj = var0_arg;
        Object activeResult = activeImpl();
        return activeResult != null && ((TriggerBotModule)activeResult).enabled181 && Minecraft.getInstance().player == obj;
        }

    public static TriggerBotModule active() {
        return (TriggerBotModule)activeImpl();
    }

    @Override
    protected void onDisable() {
        onDisableImpl(this);
    }

    public void update56(Minecraft var1_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        ((TriggerBotModule)obj).enabled181 = false;
        LocalPlayer player = ((Minecraft)obj2).player;
        if (((TriggerBotModule)obj).isEnabled()
            && player != null
            && ((Minecraft)obj2).level != null
            && ((Minecraft)obj2).gameMode != null
            && ((Minecraft)obj2).gui.screen() == null) {
            ModuleRegistry instance = ModuleRegistry.INSTANCE;
            Class<AttackAuraModule> clazz = AttackAuraModule.class;
            AttackAuraModule attackAuraModule = (AttackAuraModule)instance.getByClass(clazz);
            if (attackAuraModule != null && attackAuraModule.isEnabled() && AttackAuraModule.resolveObject236(attackAuraModule) != null) {
                ((TriggerBotModule)obj).count520 = 0;
            } else {
                float attackStrengthScale = player.getAttackStrengthScale(0.5F);
                Object chargeValue = ((TriggerBotModule)obj).chargeSetting.getValue();
                float f = ((Integer)chargeValue).intValue() / 100.0F;
                int i = attackStrengthScale != f
                    ? (!Float.isNaN(attackStrengthScale) && !Float.isNaN(f) ? Float.compare(attackStrengthScale, f) : -1)
                    : 0;
                if(this.cooldownPlayer!=player) { this.cooldownPlayer=player;this.lastAttackTick=Integer.MIN_VALUE;this.nextAllowedAttackTick=0; }
                float requiredCharge=this.onlyCritsSetting.getValue()?Math.max(.9F,f):f;
                boolean mace = player.getMainHandItem().is(Items.MACE);
                boolean flag = mace
                    ? ru.veylance.client.util.CombatAttackCooldown.ready(player, player.getMainHandItem(), 0, false)
                        && player.tickCount != this.lastAttackTick
                    : player.getAttackStrengthScale(0F)>=requiredCharge
                        && player.tickCount>=this.nextAllowedAttackTick && player.tickCount!=this.lastAttackTick;
                double fallDistance = player.fallDistance;
                int i2 = fallDistance != 0.0 ? (!Double.isNaN(fallDistance) && !Double.isNaN(0.0) ? Double.compare(fallDistance, 0.0) : -1) : 0;
                boolean flag2;
                if (i2 > 0 && !player.onGround() && !player.onClimbable() && !player.isInWater() && !player.isPassenger() && !player.isMobilityRestricted()) {
                    flag2 = true;
                } else {
                    flag2 = false;
                }

                if (((TriggerBotModule)obj).count520 > 0) {
                    int obj3;
                    if (flag2 && flag) {
                        obj3 = ((TriggerBotModule)obj).count520 - 1;
                    } else {
                        obj3 = 0;
                    }

                    ((TriggerBotModule)obj).count520 = obj3;
                    if (((TriggerBotModule)obj).count520 > 0) {
                        ((TriggerBotModule)obj).enabled181 = true;
                        player.setSprinting(false);
                    }
                }

                long obj4 = System.nanoTime();
                HitResult hitResult = ((Minecraft)obj2).hitResult;
                boolean flag3 = hitResult instanceof EntityHitResult;
                if (flag3) {
                    Entity entity = ((EntityHitResult)hitResult).getEntity();
                    boolean flag4 = entity instanceof LivingEntity;
                    if (flag4) {
                        LivingEntity obj5 = (LivingEntity)entity;
                        if (evalCheck105(obj, player, obj5)) {
                            ((TriggerBotModule)obj).stamp155 = obj4;
                            Object obj7 = ((TriggerBotModule)obj).state222;
                            if (obj5 != obj7) {
                                ((TriggerBotModule)obj).state222 = obj5;
                                ((TriggerBotModule)obj).stamp153 = obj4;
                                Object reactionValue = ((TriggerBotModule)obj).reactionSetting.getValue();
                                double d = ((Integer)reactionValue).intValue();
                                double d2 = ThreadLocalRandom.current().nextDouble() * 0.66;
                                double d3 = 0.67 + d2;
                                long l = (long)(d * d3 * 1000000.0);
                                ((TriggerBotModule)obj).stamp154 = l;
                            }

                            long obj8 = ((TriggerBotModule)obj).stamp153;
                            long l2 = obj4 - obj8;
                            long l3 = ((TriggerBotModule)obj).stamp154;
                            if (Long.compare(l2, l3) < 0) {
                                return;
                            }

                            Object pauseWhileEatingValue = ((TriggerBotModule)obj).pauseWhileEatingSetting.getValue();
                            if ((Boolean)pauseWhileEatingValue && player.isUsingItem()) {
                                return;
                            }

                            ModuleRegistry instance2 = ModuleRegistry.INSTANCE;
                            Class<ClickActionModule> clazz2 = ClickActionModule.class;
                            ClickActionModule clickActionModule = (ClickActionModule)instance2.getByClass(clazz2);
                            ModuleRegistry instance3 = ModuleRegistry.INSTANCE;
                            Class<InventoryMoveModule> clazz3 = InventoryMoveModule.class;
                            InventoryMoveModule inventoryMoveModule = (InventoryMoveModule)instance3.getByClass(clazz3);
                            if (clickActionModule != null && ClickActionModule.runStep208(clickActionModule)) {
                                return;
                            }

                            if (inventoryMoveModule != null && InventoryMoveModule.runStep384(inventoryMoveModule)) {
                                return;
                            }

                            ItemStack mainHandItem = player.getMainHandItem();
                            Object onlyWithWeaponValue = ((TriggerBotModule)obj).onlyWithWeaponSetting.getValue();
                            if ((Boolean)onlyWithWeaponValue && !evalCheck27(mainHandItem)) {
                                return;
                            }

                            if (player.cannotAttackWithItem(mainHandItem, 0)) {
                                return;
                            }

                            if (!flag) {
                                return;
                            }

                            if (mace) {
                                if (!MaceHelperModule.canAttack(player, obj5, 0, false)) return;
                                flag2 = false;
                            } else if(this.onlyCritsSetting.getValue()) {
                                boolean critical=CriticalHitTiming.canCriticalNow(player);
                                boolean smartFallback=this.smartCritsSetting.getValue()
                                    && CriticalHitTiming.smartGroundAttackAllowed((Minecraft)obj2,player);
                                if(!critical && !smartFallback)return;
                                flag2=critical;
                            }

                            if (flag2) {
                                if (CombatAttackRules.check96(player)) {
                                    ((TriggerBotModule)obj).enabled181 = true;
                                    if (((TriggerBotModule)obj).count520 == 0) {
                                        ((TriggerBotModule)obj).count520 = 2;
                                    }

                                    player.setSprinting(false);
                                    return;
                                }

                                player.setSprinting(false);
                                TriggerSwingState.onAttack();
                            }

                            ((Minecraft)obj2).gameMode.attack(player, obj5);
                            if (mace) ru.veylance.client.util.CombatAttackCooldown.onAttack(player, mainHandItem, false);
                            this.lastAttackTick=player.tickCount;
                            this.nextAllowedAttackTick=player.tickCount+Math.max(1,(int)Math.ceil(player.getCurrentItemAttackStrengthDelay()*requiredCharge));
                            InteractionHand mainHand = InteractionHand.MAIN_HAND;
                            SwingAnimation attackAnimation = mainHandItem.getAttackAnimation();
                            player.swing(mainHand, attackAnimation, false);
                            ClientPacketListener connection = player.connection;
                            ServerboundPunchPacket instance4 = ServerboundPunchPacket.INSTANCE;
                            connection.send(instance4);
                            ((TriggerBotModule)obj).enabled181 = false;
                            ((TriggerBotModule)obj).count520 = 0;
                            return;
                        }
                    }
                }

                long obj6 = ((TriggerBotModule)obj).stamp155;
                if (Long.compare(obj4 - obj6, 300000000L) > 0) {
                    ((TriggerBotModule)obj).state222 = null;
                }
            }
        } else {
            ((TriggerBotModule)obj).state222 = null;
            ((TriggerBotModule)obj).count520 = 0;
        }
        }

    private static BooleanSupplier resolveBooleanSupplier77(BooleanSetting booleanSetting) {
        return makeReturn27(booleanSetting);
    }

    public static Object activeImpl() {
        ModuleRegistry instance = ModuleRegistry.INSTANCE;
        Class<TriggerBotModule> clazz = TriggerBotModule.class;
        TriggerBotModule triggerBotModule = (TriggerBotModule)instance.getByClass(clazz);
        return triggerBotModule != null && triggerBotModule.isEnabled() ? triggerBotModule : null;
    }

    public static void onDisableImpl(Object instance) {
        ((TriggerBotModule)instance).state222 = null;
        ((TriggerBotModule)instance).enabled181 = false;
        ((TriggerBotModule)instance).count520 = 0;
    }

    public static boolean evalCheck27(Object obj) {
        TagKey swords = ItemTags.SWORDS;
        if (((ItemStack)obj).is(swords)) {
            return true;
        }

        TagKey axes = ItemTags.AXES;
        if (((ItemStack)obj).is(axes)) {
            return true;
        }

        Item mace = Items.MACE;
        if (((ItemStack)obj).is(mace)) {
            return true;
        }

        Item trident = Items.TRIDENT;
        return ((ItemStack)obj).is(trident);
    }

    public static boolean evalCheck105(Object obj, Object obj2, Object obj3) {
        if (obj3 != obj2
            && !GodModeModule.check253((Entity)obj3)
            && ((LivingEntity)obj3).isAlive()
            && !((LivingEntity)obj3).isRemoved()
            && ((LivingEntity)obj3).isAttackable()
            && !((LivingEntity)obj3).skipAttackInteraction((Entity)obj2)) {
            if (((LivingEntity)obj3).isInvisibleTo((Player)obj2)) {
                Object invisibleValue = ((TriggerBotModule)obj).invisibleSetting.getValue();
                if (!(Boolean)invisibleValue) {
                    return false;
                }
            }

            if (!((LivingEntity)obj3).isSpectator() && BotPlayerClassifier.isBot(Minecraft.getInstance(), (Entity)obj3)) {
                Object npcValue = ((TriggerBotModule)obj).npcSetting.getValue();
                return (Boolean)npcValue;
            }

            boolean obj4 = obj3 instanceof Player;
            if (obj4) {
                Player obj5 = (Player)obj3;
                if (!obj5.isSpectator() && !obj5.isCreative()) {
                    Object ignoreFriendsValue = ((TriggerBotModule)obj).ignoreFriendsSetting.getValue();
                    if ((Boolean)ignoreFriendsValue) {
                        FriendsManager instance = FriendsManager.INSTANCE;
                        String str = obj5.getGameProfile().name();
                        if (instance.contains(str)) {
                            return false;
                        }
                    }

                    Object playersValue = ((TriggerBotModule)obj).playersSetting.getValue();
                    return (Boolean)playersValue;
                } else {
                    return false;
                }
            } else {
                boolean obj6 = obj3 instanceof Animal;
                if (obj6) {
                    Object animalsValue = ((TriggerBotModule)obj).animalsSetting.getValue();
                    return (Boolean)animalsValue;
                }

                boolean obj7 = obj3 instanceof Mob;
                if (!obj7) {
                    return false;
                }

                Object mobsValue = ((TriggerBotModule)obj).mobsSetting.getValue();
                return (Boolean)mobsValue;
            }
        } else {
            return false;
        }
    }

    public static BooleanSupplier makeReturn27(BooleanSetting booleanSetting) {
        return () -> (Boolean)booleanSetting.getValue();
    }

}
