package ru.veylance.client.module.combat;
import ru.veylance.client.module.combat.killaura.AttackAuraModule;
import ru.veylance.client.module.BooleanSetting;
import ru.veylance.client.module.ChoiceSetting;
import ru.veylance.client.module.ClientModule;
import ru.veylance.client.util.ClientRenderTypes;
import ru.veylance.client.module.combat.killaura.InteractionRotationState;
import ru.veylance.client.module.movement.InventoryMoveModule;
import ru.veylance.client.util.InventoryTransactions;
import ru.veylance.client.module.KeyBindSetting;
import ru.veylance.client.gui.KeybindNames;
import ru.veylance.client.module.ModuleCategory;
import ru.veylance.client.module.ModuleRegistry;
import ru.veylance.client.util.ModuleSuspension;
import ru.veylance.client.hud.NotificationsHudWidget;
import ru.veylance.client.util.RenderColors;
import ru.veylance.client.module.SliderSetting;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Predicate;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.network.protocol.game.ServerboundContainerClosePacket;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.FireworkRocketEntity;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public final class ElytraTargetModule extends ClientModule {
    private static final int count500 = 10;
    private static final long stamp148 = 350L;
    private static final int count501 = 3;
    private static final int count502 = 40;
    private final SliderSetting distanceSetting;
    private final SliderSetting overtakeSetting;
    private final ChoiceSetting fireworksSetting;
    private final BooleanSetting showOvertakePointSetting;
    private final KeyBindSetting hitRunBindSetting;
    private boolean enabled173;
    private boolean enabled174;
    private double coord63;
    private int count503;
    private final Set tracked17;
    private Object state216;
    private Object state217;
    private Vec3 position4;
    private int count504;
    private boolean enabled175;
    private int count505;
    private long stamp149;
    private Object state218;
    private boolean enabled176;
    private boolean enabled177;

    public ElytraTargetModule() {
        super("elytratarget", "ElytraTarget", ModuleCategory.COMBAT, "hud-sword", 0.0F, false);
        this.distanceSetting = (SliderSetting)this.addSetting(new SliderSetting("distance", "Distance", 20, 60, 1, 40, "blocks"));
        this.overtakeSetting = (SliderSetting)this.addSetting(new SliderSetting("lead", "Overtake", 0, 100, 1, 20, "blocks", 10));
        List list = List.of("Manual", "Auto");
        this.fireworksSetting = (ChoiceSetting)this.addSetting(new ChoiceSetting("fireworks", "Fireworks", list, "Auto"));
        this.showOvertakePointSetting = (BooleanSetting)this.addSetting(new BooleanSetting("showpoint", "Show overtake point", true));
        this.hitRunBindSetting = (KeyBindSetting)this.addSetting(new KeyBindSetting("hitRunBind", "Hit & run bind"));
        this.tracked17 = new HashSet();
        this.position4 = Vec3.ZERO;
    }

    public static ElytraTargetModule active() {
        return (ElytraTargetModule)activeImpl();
    }

    public static double range(LocalPlayer var0_arg, LivingEntity var1_arg, double d) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        Object activeResult = activeImpl();
        if (activeResult != null) {
            boolean obj3 = obj2 instanceof Player;
            if (obj3 && evalCheck158(obj)) {
                Object distanceValue = ((ElytraTargetModule)activeResult).distanceSetting.getValue();
                double d2 = ((Integer)distanceValue).intValue();
                return Math.max(d, d2);
            }
        }

        return d;
        }

    @Override
    protected void onDisable() {
        onDisableImpl(this);
    }

    public void update51(Minecraft var1_arg, int i, int i2) {
        Object obj = this;
        Object obj2 = var1_arg;
        if (i2 == 0) {
            Set obj3 = ((ElytraTargetModule)obj).tracked17;
            Integer i3 = i;
            obj3.remove(i3);
        } else if (i2 == 1 && KeybindNames.isValidBind(i)) {
            Set obj4 = ((ElytraTargetModule)obj).tracked17;
            Integer i4 = i;
            if (obj4.add(i4) && ((ElytraTargetModule)obj).isEnabled() && ((Minecraft)obj2).gui.screen() == null) {
                int keyCode = ((ElytraTargetModule)obj).hitRunBindSetting.getKeyCode();
                if (i == keyCode) {
                    boolean obj5 = ((ElytraTargetModule)obj).enabled173;
                    boolean flag = !obj5;
                    ((ElytraTargetModule)obj).enabled173 = flag;
                    ((ElytraTargetModule)obj).enabled174 = false;
                    boolean flag2 = ((ElytraTargetModule)obj).enabled173;
                    String str;
                    if (flag2) {
                        str = "Отлёт после удара: вкл";
                    } else {
                        str = "Отлёт после удара: выкл";
                    }

                    boolean obj6 = ((ElytraTargetModule)obj).enabled173;
                    int i5;
                    if (obj6) {
                        i5 = -9508952;
                    } else {
                        i5 = -39296;
                    }

                    NotificationsHudWidget.icon("ElytraTarget", str, "", i5, "sword");
                    return;
                }
            }
        }
        }

    public float[] compute145(LocalPlayer player, LivingEntity living, float f, float f2, double d) {
        return (float[])resolveObject731(this, player, living, f, f2, d);
    }

    public boolean check83(LocalPlayer player, LivingEntity living) {
        return runStep225(this, player, living);
    }

    public void process154(LivingEntity living) {
        execStep594(this, living);
    }

    public static boolean reachableSoon(Vec3 vec, AABB box, Vec3 vec2, double d) {
        return reachableSoonImpl(vec, box, vec2, d);
    }

    public void beforeActions(Minecraft var1_arg) {
        Object instance = this;
        Object obj = var1_arg;
        LocalPlayer player = ((Minecraft)obj).player;
        if (player != null && ((Minecraft)obj).gameMode != null && ((ElytraTargetModule)instance).isEnabled() && ((ElytraTargetModule)instance).enabled177) {
            if (!InteractionRotationState.hasMatch21()) {
                ((ElytraTargetModule)instance).enabled177 = false;
                long l = System.currentTimeMillis();
                if (evalCheck158(player)) {
                    long obj2 = ((ElytraTargetModule)instance).stamp149;
                    if (Long.compare(l - obj2, 350L) >= 0) {
                        ItemStack offhandItem = player.getOffhandItem();
                        Item fireworkRocket = Items.FIREWORK_ROCKET;
                        if (offhandItem.is(fireworkRocket)) {
                            ((ElytraTargetModule)instance).stamp149 = l;
                            MultiPlayerGameMode gameMode = ((Minecraft)obj).gameMode;
                            InteractionHand offHand = InteractionHand.OFF_HAND;
                            gameMode.useItem(player, offHand);
                            return;
                        }

                        ItemStack mainHandItem = player.getMainHandItem();
                        Item fireworkRocket2 = Items.FIREWORK_ROCKET;
                        if (mainHandItem.is(fireworkRocket2)) {
                            ((ElytraTargetModule)instance).stamp149 = l;
                            MultiPlayerGameMode gameMode2 = ((Minecraft)obj).gameMode;
                            InteractionHand mainHand = InteractionHand.MAIN_HAND;
                            gameMode2.useItem(player, mainHand);
                            return;
                        }

                        int obj3 = calcNum137(player);
                        if (obj3 >= 0) {
                            AbstractContainerMenu containerMenu = player.containerMenu;
                            InventoryMenu inventoryMenu = player.inventoryMenu;
                            if (containerMenu == inventoryMenu && player.inventoryMenu.getCarried().isEmpty()) {
                                int obj4 = InventoryTransactions.toMenuSlot(obj3);
                                boolean empty = player.getOffhandItem().isEmpty();
                                Runnable task = resolveRunnable121((Minecraft)obj, obj4);
                                Runnable task2 = resolveRunnable85((Minecraft)obj, player);
                                Runnable task3;
                                if (empty) {
                                    task3 = resolveRunnable197();
                                } else {
                                    task3 = task;
                                }

                                ModuleRegistry instance2 = ModuleRegistry.INSTANCE;
                                Class<InventoryMoveModule> clazz = InventoryMoveModule.class;
                                InventoryMoveModule inventoryMoveModule = (InventoryMoveModule)instance2.getByClass(clazz);
                                if (inventoryMoveModule != null) {
                                    long obj5 = ((ElytraTargetModule)instance).stamp149;
                                    ((ElytraTargetModule)instance).stamp149 = l;
                                    if (!InventoryMoveModule.runStep143(inventoryMoveModule, obj, task, task2, task3)) {
                                        ((ElytraTargetModule)instance).stamp149 = obj5;
                                    }

                                    return;
                                }

                                ((ElytraTargetModule)instance).stamp149 = l;
                                task.run();
                                task2.run();
                                task3.run();
                                if (((Minecraft)obj).getConnection() != null) {
                                    ClientPacketListener connection = ((Minecraft)obj).getConnection();
                                    ServerboundContainerClosePacket serverboundContainerClosePacket = new ServerboundContainerClosePacket(0);
                                    connection.send(serverboundContainerClosePacket);
                                }

                                return;
                            }
                        }

                        return;
                    }
                }
            }
        }
        }

    public void process155(LevelRenderContext var1_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        if (((ElytraTargetModule)obj).isEnabled()) {
            Object showOvertakePointValue = ((ElytraTargetModule)obj).showOvertakePointSetting.getValue();
            if ((Boolean)showOvertakePointValue && ((ElytraTargetModule)obj).enabled176 && ((ElytraTargetModule)obj).state218 != null && !ModuleSuspension.isSuspended()) {
                Vec3 pos = ((LevelRenderContext)obj2).levelState().cameraRenderState.pos;
                double x = ((Vec3)((ElytraTargetModule)obj).state218).x;
                double x2 = pos.x;
                float f = (float)(x - x2);
                double y = ((Vec3)((ElytraTargetModule)obj).state218).y;
                double y2 = pos.y;
                float f2 = (float)(y - y2);
                double z = ((Vec3)((ElytraTargetModule)obj).state218).z;
                double z2 = pos.z;
                float f3 = (float)(z - z2);
                float f4 = (float)Math.sin(System.nanoTime() / 1.0E9 * 6.0);
                float f5 = 0.25F * f4;
                float f6 = 0.75F + f5;
                float f7 = 0.45F * f6;
                Quaternionf orientation = ((LevelRenderContext)obj2).levelState().cameraRenderState.orientation;
                Vector3f vector3f = new Vector3f(f7, 0.0F, 0.0F);
                Vector3f vector3f3 = orientation.transform(vector3f);
                Vector3f vector3f2 = new Vector3f(0.0F, f7, 0.0F);
                Vector3f vector3f4 = orientation.transform(vector3f2);
                float[] floats = new float[12];
                float x3 = vector3f3.x;
                float f8 = f - x3;
                float x4 = vector3f4.x;
                float f9 = f8 - x4;
                floats[0] = f9;
                float y3 = vector3f3.y;
                float f10 = f2 - y3;
                float y4 = vector3f4.y;
                float f11 = f10 - y4;
                floats[1] = f11;
                float z3 = vector3f3.z;
                float f12 = f3 - z3;
                float z4 = vector3f4.z;
                float f13 = f12 - z4;
                floats[2] = f13;
                float x5 = vector3f3.x;
                float f14 = f - x5;
                float x6 = vector3f4.x;
                float f15 = f14 + x6;
                floats[3] = f15;
                float y5 = vector3f3.y;
                float f16 = f2 - y5;
                float y6 = vector3f4.y;
                float f17 = f16 + y6;
                floats[4] = f17;
                float z5 = vector3f3.z;
                float f18 = f3 - z5;
                float z6 = vector3f4.z;
                float f19 = f18 + z6;
                floats[5] = f19;
                float x7 = vector3f3.x;
                float f20 = f + x7;
                float x8 = vector3f4.x;
                float f21 = f20 + x8;
                floats[6] = f21;
                float y7 = vector3f3.y;
                float f22 = f2 + y7;
                float y8 = vector3f4.y;
                float f23 = f22 + y8;
                floats[7] = f23;
                float z7 = vector3f3.z;
                float f24 = f3 + z7;
                float z8 = vector3f4.z;
                float f25 = f24 + z8;
                floats[8] = f25;
                float x9 = vector3f3.x;
                float f26 = f + x9;
                float x10 = vector3f4.x;
                float f27 = f26 - x10;
                floats[9] = f27;
                float y9 = vector3f3.y;
                float f28 = f2 + y9;
                float y10 = vector3f4.y;
                float f29 = f28 - y10;
                floats[10] = f29;
                float z9 = vector3f3.z;
                float f30 = f3 + z9;
                float z10 = vector3f4.z;
                float f31 = f30 - z10;
                floats[11] = f31;
                float[] floats2 = new float[]{0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F, 1.0F, 0.0F};
                int i = RenderColors.themeRgbPair()[0];
                int i2 = RenderColors.withOpacity(0.9F, i);
                int[] ints = new int[]{i2, i2, i2, i2};
                SubmitNodeCollector submitNodeCollector2 = ((LevelRenderContext)obj2).submitNodeCollector();
                PoseStack poseStack2 = ((LevelRenderContext)obj2).poseStack();
                RenderType renderType = ClientRenderTypes.softDot();
                ClientRenderTypes.submitQuads(submitNodeCollector2, poseStack2, renderType, floats, floats2, ints, 0, 4);
                return;
            }
        }
        }

    private static void lmb_beforeActions_2() {
        }

    private static void lmb_beforeActions_1(Minecraft var0_arg, LocalPlayer var1_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        MultiPlayerGameMode gameMode = ((Minecraft)obj).gameMode;
        InteractionHand offHand = InteractionHand.OFF_HAND;
        gameMode.useItem((Player)obj2, offHand);
        }

    private static void lmb_beforeActions_0(Minecraft var0_arg, int i) {
        Object obj = var0_arg;
        ContainerInput swap = ContainerInput.SWAP;
        InventoryTransactions.click((Minecraft)obj, i, 40, swap);
        }

    private static boolean lmb_boosting_0(LocalPlayer var0_arg, FireworkRocketEntity var1_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        if (!((FireworkRocketEntity)obj2).isAlive()) {
            return false;
        }

        Vec3 deltaMovement = ((FireworkRocketEntity)obj2).getDeltaMovement();
        Vec3 deltaMovement2 = ((LocalPlayer)obj).getDeltaMovement();
        double d = deltaMovement.distanceTo(deltaMovement2);
        int i = d != 0.6 ? (!Double.isNaN(d) && !Double.isNaN(0.6) ? Double.compare(d, 0.6) : 1) : 0;
        return i < 0;
        }

    private static Predicate<FireworkRocketEntity> resolvePredicate171(LocalPlayer player) {
        return makeReturn231(player);
    }

    private static Runnable resolveRunnable121(Minecraft mc, int i) {
        return makeReturn232(mc, i);
    }

    private static Runnable resolveRunnable85(Minecraft mc, LocalPlayer player) {
        return makeReturn233(mc, player);
    }

    private static Runnable resolveRunnable197() {
        return ((Runnable)(() -> { ElytraTargetModule.writeValue379(); }));
    }

    public static Object activeImpl() {
        ModuleRegistry instance = ModuleRegistry.INSTANCE;
        ElytraTargetModule elytraTargetModule;
        if (instance == null) {
            elytraTargetModule = null;
        } else {
            ModuleRegistry instance2 = ModuleRegistry.INSTANCE;
            Class<ElytraTargetModule> clazz = ElytraTargetModule.class;
            elytraTargetModule = (ElytraTargetModule)instance2.getByClass(clazz);
        }

        return elytraTargetModule != null && elytraTargetModule.isEnabled() ? elytraTargetModule : null;
    }

    public static void onDisableImpl(Object instance) {
        execStep882(instance);
        ((ElytraTargetModule)instance).enabled173 = false;
        ((ElytraTargetModule)instance).tracked17.clear();
    }

    public static boolean reachableSoonImpl(Object obj, Object obj2, Object obj3, double d) {
        double obj4 = Math.sqrt(((AABB)obj2).distanceToSqr((Vec3)obj));
        int i = obj4 != d ? (!Double.isNaN(obj4) && !Double.isNaN(d) ? Double.compare(obj4, d) : 1) : 0;
        if (i <= 0) {
            return true;
        } else {
            Vec3 obj5 = ((AABB)obj2).getCenter().subtract((Vec3)obj);
            double d2 = obj5.length();
            int i2 = d2 != 1.0E-6 ? (!Double.isNaN(d2) && !Double.isNaN(1.0E-6) ? Double.compare(d2, 1.0E-6) : -1) : 0;
            if (i2 > 0 && Double.isFinite(((Vec3)obj3).lengthSqr())) {
                double obj6 = -((Vec3)obj3).dot(obj5) / d2;
                double d3 = Math.max(0.0, obj6);
                double d4 = Math.min(8.0, d3) * 3.0;
                double d5 = d + d4;
                int i3 = obj4 != d5 ? (!Double.isNaN(obj4) && !Double.isNaN(d5) ? Double.compare(obj4, d5) : 1) : 0;
                return i3 <= 0;
            } else {
                return false;
            }
        }
    }

    public static boolean runStep225(Object obj, Object obj2, Object obj3) {
        boolean obj4 = obj3 instanceof Player;
        if (!obj4 || !evalCheck158(obj2) || ((ElytraTargetModule)obj).state216 != obj3) {
            return true;
        }

        if (((ElytraTargetModule)obj).enabled174) {
            return false;
        }

        Object overtakeValue = ((ElytraTargetModule)obj).overtakeSetting.getValue();
        return (Integer)overtakeValue == 0 || ((ElytraTargetModule)obj).enabled175;
    }

    public static void execStep594(Object obj, Object obj2) {
        Object obj3 = ((ElytraTargetModule)obj).state216;
        if (obj2 == obj3) {
            ((ElytraTargetModule)obj).enabled175 = false;
            Object overtakeValue = ((ElytraTargetModule)obj).overtakeSetting.getValue();
            byte b;
            if ((Integer)overtakeValue > 0 && !((ElytraTargetModule)obj).enabled173) {
                b = 10;
            } else {
                b = 0;
            }

            ((ElytraTargetModule)obj).count505 = b;
            if (((ElytraTargetModule)obj).enabled173) {
                ((ElytraTargetModule)obj).enabled174 = true;
                ((ElytraTargetModule)obj).count503 = 0;
                double d = ThreadLocalRandom.current().nextDouble() * 2.0;
                double d2 = 5.0 + d;
                ((ElytraTargetModule)obj).coord63 = d2;
            }
        }
    }

    public static Object resolveObject731(Object obj, Object obj2, Object obj3, float f, float f2, double d) {
        Object obj4 = obj;
        ((ElytraTargetModule)obj).enabled176 = false;
        boolean flag = obj3 instanceof Player;
        if (flag && evalCheck158(obj2) && obj3 != obj2 && ((LivingEntity)obj3).isAlive()) {
            if (((LocalPlayer)obj2).isSprinting()) {
                ((LocalPlayer)obj2).setSprinting(false);
            }

            Vec3 obj5 = ((LivingEntity)obj3).position();
            Object obj6 = ((ElytraTargetModule)obj).state216;
            boolean flag2 = obj6 != obj3;
            Vec3 vec;
            if (!flag2 && ((ElytraTargetModule)obj).state217 != null) {
                Object obj7 = ((ElytraTargetModule)obj).state217;
                vec = obj5.subtract((Vec3)obj7);
            } else {
                vec = ((LivingEntity)obj3).getDeltaMovement();
            }

            if (flag2) {
                Vec3 zero = Vec3.ZERO;
                ((ElytraTargetModule)obj).position4 = zero;
                ((ElytraTargetModule)obj).count504 = 0;
                ((ElytraTargetModule)obj).enabled175 = false;
                ((ElytraTargetModule)obj).count505 = 0;
            }

            label437: {
                double obj8 = vec.lengthSqr();
                if (Double.isFinite(obj8)) {
                    int obj9 = obj8 != 9.0E-4 ? (!Double.isNaN(obj8) && !Double.isNaN(9.0E-4) ? Double.compare(obj8, 9.0E-4) : -1) : 0;
                    if (obj9 >= 0) {
                        int obj10 = obj8 != 64.0 ? (!Double.isNaN(obj8) && !Double.isNaN(64.0) ? Double.compare(obj8, 64.0) : 1) : 0;
                        if (obj10 <= 0) {
                            double obj11 = ((ElytraTargetModule)obj).position4.lengthSqr();
                            int i = obj11 != 9.0E-4 ? (!Double.isNaN(obj11) && !Double.isNaN(9.0E-4) ? Double.compare(obj11, 9.0E-4) : 1) : 0;
                            if (i >= 0) {
                                vec = ((ElytraTargetModule)obj).position4.lerp(vec, 0.4);
                            }

                            ((ElytraTargetModule)obj).position4 = vec;
                            ((ElytraTargetModule)obj).count504 = 0;
                            break label437;
                        }
                    }
                }

                if (Double.isFinite(obj8)) {
                    int obj12 = obj8 != 64.0 ? (!Double.isNaN(obj8) && !Double.isNaN(64.0) ? Double.compare(obj8, 64.0) : -1) : 0;
                    if (obj12 <= 0) {
                        int obj13 = ((ElytraTargetModule)obj).count504 + 1;
                        ((ElytraTargetModule)obj).count504 = obj13;
                        if (obj13 <= 4) {
                            break label437;
                        }
                    }
                }

                Vec3 zero2 = Vec3.ZERO;
                ((ElytraTargetModule)obj).position4 = zero2;
            }

            ((ElytraTargetModule)obj).state216 = obj3;
            ((ElytraTargetModule)obj).state217 = obj5;
            Object overtakeValue = ((ElytraTargetModule)obj).overtakeSetting.getValue();
            double d2 = ((Integer)overtakeValue).intValue() / 10.0;
            Object obj14 = resolveObject526(((ElytraTargetModule)obj).position4, obj3);
            Vec3 center = ((LivingEntity)obj3).getBoundingBox().getCenter();
            Vec3 center2 = ((LocalPlayer)obj2).getBoundingBox().getCenter();
            double d3 = ((LocalPlayer)obj2).getDeltaMovement().length();
            double d4 = Math.max(0.6, d3);
            Vec3 vec2 = center;

            for (int i2 = 0; i2 < 2; i2++) {
                double obj15 = center2.distanceTo(vec2) / d4;
                double d5 = Math.min(40.0, obj15);
                Vec3 vec4 = ((ElytraTargetModule)obj4).position4.scale(d5);
                vec2 = center.add(vec4);
            }

            Level obj16 = ((LocalPlayer)obj2).level();
            Block collider = Block.COLLIDER;
            Fluid none = Fluid.NONE;
            ClipContext clipContext = new ClipContext(center, vec2, collider, none, (Entity)obj2);
            Type type = obj16.clip(clipContext).getType();
            Type block = Type.BLOCK;
            if (type == block) {
                vec2 = center;
            }

            Vec3 obj17 = ((Vec3)obj14).scale(d2);
            Vec3 vec5 = vec2.add(obj17);
            Level level2 = ((LocalPlayer)obj2).level();
            Block collider2 = Block.COLLIDER;
            Fluid none2 = Fluid.NONE;
            ClipContext clipContext2 = new ClipContext(vec2, vec5, collider2, none2, (Entity)obj2);
            Type type2 = level2.clip(clipContext2).getType();
            Type block2 = Type.BLOCK;
            boolean flag3 = type2 == block2;
            if (flag3) {
                vec5 = vec2;
            }

            if (flag3) {
                d2 = 0.0;
            }

            ((ElytraTargetModule)obj4).state218 = vec5;
            Vec3 center3 = ((LocalPlayer)obj2).getBoundingBox().getCenter();
            double d6 = center3.distanceTo(vec2);
            if (((ElytraTargetModule)obj4).enabled174) {
                int obj18 = ((ElytraTargetModule)obj4).count503 + 1;
                ((ElytraTargetModule)obj4).count503 = obj18;
                if (obj18 <= 50) {
                    double obj19 = center3.distanceTo(center);
                    double d7 = ((ElytraTargetModule)obj4).coord63;
                    int i3 = obj19 != d7 ? (!Double.isNaN(obj19) && !Double.isNaN(d7) ? Double.compare(obj19, d7) : -1) : 0;
                    if (i3 < 0) {
                        Vec3 obj20 = center3.subtract(center);
                        double d8 = obj20.lengthSqr();
                        int i4 = d8 != 1.0E-4 ? (!Double.isNaN(d8) && !Double.isNaN(1.0E-4) ? Double.compare(d8, 1.0E-4) : 1) : 0;
                        if (i4 < 0) {
                            double obj21 = -1.0;
                            obj20 = ((Vec3)obj14).scale(obj21);
                        }

                        Vec3 obj22 = obj20.normalize();
                        double x = obj22.x;
                        double d9 = Math.max(obj22.y, 0.12);
                        double z = obj22.z;
                        Vec3 vec3 = new Vec3(x, d9, z);
                        double d10 = -vec3.x;
                        double z2 = vec3.z;
                        float f3 = (float)Math.toDegrees(Math.atan2(d10, z2));
                        double y = vec3.y;
                        double x2 = vec3.x;
                        double z3 = vec3.z;
                        double d11 = Math.hypot(x2, z3);
                        float f4 = (float)(-Math.toDegrees(Math.atan2(y, d11)));
                        float f5 = -90.0F;
                        float f6 = Mth.clamp(f4, f5, 90.0F);
                        ((ElytraTargetModule)obj4).enabled176 = true;
                        ((ElytraTargetModule)obj4).enabled175 = false;
                        execStep849(obj4, obj2, vec5, center3, false);
                        float[] floats = new float[2];
                        float f7 = Mth.wrapDegrees(f3 - f);
                        float f8 = f + f7;
                        floats[0] = f8;
                        floats[1] = f6;
                        return floats;
                    }
                }

                ((ElytraTargetModule)obj4).enabled174 = false;
            }

            double obj23;
            double d13;
            boolean flag4;
            double d12;
            label351: {
                d12 = ((LocalPlayer)obj2).getDeltaMovement().length();
                obj23 = Mth.clamp(d12 + 0.4, 0.75, 8.0);
                d13 = center3.subtract(vec2).dot((Vec3)obj14);
                int i5 = d2 != 0.0 ? (!Double.isNaN(d2) && !Double.isNaN(0.0) ? Double.compare(d2, 0.0) : -1) : 0;
                if (i5 != 0) {
                    double obj24 = d2 - obj23;
                    double d14 = Math.max(0.5, obj24);
                    int i6 = d13 != d14 ? (!Double.isNaN(d13) && !Double.isNaN(d14) ? Double.compare(d13, d14) : -1) : 0;
                    if (i6 < 0) {
                        flag4 = false;
                        break label351;
                    }
                }

                flag4 = true;
            }

            double obj25 = Math.max(2.0, d2);
            double d15 = d + obj25;
            double d16 = d12 * 2.0;
            double d17 = d15 + d16;
            int i7 = d6 != d17 ? (!Double.isNaN(d6) && !Double.isNaN(d17) ? Double.compare(d6, d17) : 1) : 0;
            boolean flag5 = i7 <= 0;
            float attackStrengthScale = ((LocalPlayer)obj2).getAttackStrengthScale(3.0F);
            int i8 = attackStrengthScale != 1.0F
                ? (!Float.isNaN(attackStrengthScale) && !Float.isNaN(1.0F) ? Float.compare(attackStrengthScale, 1.0F) : -1)
                : 0;
            boolean flag6 = i8 >= 0;
            Vec3 eyePosition = ((LocalPlayer)obj2).getEyePosition();
            AABB box = BackTrackModule.resolveAABB((LivingEntity)obj3);
            Vec3 vec6 = ((ElytraTargetModule)obj4).position4;
            Vec3 deltaMovement = ((LocalPlayer)obj2).getDeltaMovement();
            Vec3 vec7 = vec6.subtract(deltaMovement);
            boolean reachableSoonResult = reachableSoonImpl(eyePosition, box, vec7, d);
            if (((ElytraTargetModule)obj4).enabled175) {
                double obj26 = d + d2;
                double d18 = d12 * 3.0;
                double d19 = Math.max(8.0, d18);
                double d20 = obj26 + d19;
                int i9 = d6 != d20 ? (!Double.isNaN(d6) && !Double.isNaN(d20) ? Double.compare(d6, d20) : -1) : 0;
                if (i9 > 0) {
                    ((ElytraTargetModule)obj4).enabled175 = false;
                }
            }

            if (!((ElytraTargetModule)obj4).enabled175 && ((ElytraTargetModule)obj4).count505 == 0 && flag6 && (flag4 && flag5 || reachableSoonResult)) {
                ((ElytraTargetModule)obj4).enabled175 = true;
            }

            if (((ElytraTargetModule)obj4).enabled175) {
                execStep849(obj4, obj2, vec5, center3, false);
                return null;
            }

            boolean obj30;
            Object obj27;
            boolean flag7;
            label456: {
                obj27 = vec5.subtract(center3);
                int i10 = d2 != 0.0 ? (!Double.isNaN(d2) && !Double.isNaN(0.0) ? Double.compare(d2, 0.0) : -1) : 0;
                label279:
                if (i10 > 0) {
                    if (((ElytraTargetModule)obj4).count505 <= 0) {
                        double obj28 = d2 - obj23;
                        int i11 = d13 != obj28 ? (!Double.isNaN(d13) && !Double.isNaN(obj28) ? Double.compare(d13, obj28) : -1) : 0;
                        if (i11 < 0) {
                            break label279;
                        }

                        double obj29 = d2 + 4.0;
                        int i12 = d13 != obj29 ? (!Double.isNaN(d13) && !Double.isNaN(obj29) ? Double.compare(d13, obj29) : 1) : 0;
                        if (i12 > 0) {
                            break label279;
                        }
                    }

                    obj30 = true;
                    flag7 = true;
                    break label456;
                }

                obj30 = false;
                flag7 = false;
            }

            if (flag7) {
                obj27 = obj14;
            }

            if (((ElytraTargetModule)obj4).count505 > 0) {
            }

            if (((ElytraTargetModule)obj4).count505 > 0) {
                int obj31 = ((ElytraTargetModule)obj4).count505 - 1;
                ((ElytraTargetModule)obj4).count505 = obj31;
            }

            Vec3 eyePosition2 = ((LocalPlayer)obj2).getEyePosition();
            Vec3 vec8 = vec2.subtract(eyePosition2);
            double d21 = 0.0;
            int i13 = d2 != 0.0 ? (!Double.isNaN(d2) && !Double.isNaN(0.0) ? Double.compare(d2, 0.0) : -1) : 0;
            if (i13 == 0) {
                double obj32 = Mth.clamp((d + 2.0 - d6) / 2.0, 0.0, 1.0);
                double d22 = obj32 * obj32;
                double d23 = 2.0 * obj32;
                double d24 = 3.0 - d23;
                d21 = d22 * d24;
            }

            Vec3 obj33 = ((Vec3)obj27).lerp(vec8, d21);
            if (!flag7) {
                int obj34 = d21 != 0.0 ? (!Double.isNaN(d21) && !Double.isNaN(0.0) ? Double.compare(d21, 0.0) : -1) : 0;
                if (obj34 == 0) {
                    int obj35 = d6 != 16.0 ? (!Double.isNaN(d6) && !Double.isNaN(16.0) ? Double.compare(d6, 16.0) : -1) : 0;
                    if (obj35 > 0) {
                        int obj36 = d12 != 1.1 ? (!Double.isNaN(d12) && !Double.isNaN(1.1) ? Double.compare(d12, 1.1) : 1) : 0;
                        if (obj36 < 0) {
                            double y2 = obj33.y;
                            double d25 = -obj33.horizontalDistance() * 0.6;
                            int i14 = y2 != d25 ? (!Double.isNaN(y2) && !Double.isNaN(d25) ? Double.compare(y2, d25) : -1) : 0;
                            if (i14 > 0) {
                                double x3 = obj33.x;
                                double y3 = obj33.y;
                                double d26 = obj33.horizontalDistance() * 0.35;
                                double d27 = y3 - d26;
                                double z4 = obj33.z;
                                obj33 = new Vec3(x3, d27, z4);
                            }
                        }
                    }
                }
            }

            double obj37 = -obj33.x;
            double z5 = obj33.z;
            float f9 = (float)Math.toDegrees(Math.atan2(obj37, z5));
            double y4 = obj33.y;
            double x4 = obj33.x;
            double z6 = obj33.z;
            double d28 = Math.hypot(x4, z6);
            float f10 = (float)(-Math.toDegrees(Math.atan2(y4, d28)));
            float f11 = -90.0F;
            float f12 = Mth.clamp(f10, f11, 90.0F);
            ((ElytraTargetModule)obj4).enabled176 = true;
            execStep849(obj4, obj2, vec5, center3, obj30);
            float[] floats2 = new float[2];
            float f13 = Mth.wrapDegrees(f9 - f);
            float f14 = f + f13;
            floats2[0] = f14;
            floats2[1] = f12;
            return floats2;
        } else {
            execStep882(obj);
            return null;
        }
        }

    public static boolean evalCheck158(Object obj) {
        Minecraft minecraft = Minecraft.getInstance();
        return obj != null
            && ((LocalPlayer)obj).isAlive()
            && ((LocalPlayer)obj).isFallFlying()
            && !((LocalPlayer)obj).isPassenger()
            && !((LocalPlayer)obj).isSpectator()
            && minecraft.gui.screen() == null;
    }

    public static int calcNum137(Object obj) {
        Object obj2 = obj;
        int i = 35;

        while (true) {
            int selectionSize = Inventory.getSelectionSize();
            if (i < selectionSize) {
                int selectedSlot = ((LocalPlayer)obj2).getInventory().getSelectedSlot();
                int i2 = 0;

                while (true) {
                    int selectionSize2 = Inventory.getSelectionSize();
                    if (i2 >= selectionSize2) {
                        return -1;
                    }

                    if (i2 != selectedSlot) {
                        ItemStack item = ((LocalPlayer)obj2).getInventory().getItem(i2);
                        Item fireworkRocket = Items.FIREWORK_ROCKET;
                        if (item.is(fireworkRocket)) {
                            return i2;
                        }
                    }

                    i2++;
                }
            }

            ItemStack item2 = ((LocalPlayer)obj2).getInventory().getItem(i);
            Item fireworkRocket2 = Items.FIREWORK_ROCKET;
            if (item2.is(fireworkRocket2)) {
                return i;
            }

            i--;
        }
    }

    public static void execStep882(Object obj) {
        ((ElytraTargetModule)obj).state216 = null;
        ((ElytraTargetModule)obj).state217 = null;
        Vec3 zero = Vec3.ZERO;
        ((ElytraTargetModule)obj).position4 = zero;
        ((ElytraTargetModule)obj).count504 = 0;
        ((ElytraTargetModule)obj).enabled175 = false;
        ((ElytraTargetModule)obj).count505 = 0;
        ((ElytraTargetModule)obj).enabled174 = false;
        ((ElytraTargetModule)obj).state218 = null;
        ((ElytraTargetModule)obj).enabled176 = false;
    }

    public static Object resolveObject526(Object obj, Object obj2) {
        double obj3 = ((Vec3)obj).length();
        if (Double.isFinite(obj3)) {
            int obj4 = obj3 != 0.03 ? (!Double.isNaN(obj3) && !Double.isNaN(0.03) ? Double.compare(obj3, 0.03) : 1) : 0;
            if (obj4 >= 0) {
                int obj5 = obj3 != 8.0 ? (!Double.isNaN(obj3) && !Double.isNaN(8.0) ? Double.compare(obj3, 8.0) : -1) : 0;
                if (obj5 <= 0) {
                    double obj6 = 1.0 / obj3;
                    return ((Vec3)obj).scale(obj6);
                }
            }
        }

        boolean fallFlying = ((LivingEntity)obj2).isFallFlying();
        float f;
        if (fallFlying) {
            f = ((LivingEntity)obj2).getXRot();
        } else {
            f = 0.0F;
        }

        float yRot = ((LivingEntity)obj2).getYRot();
        return Vec3.directionFromRotation(f, yRot);
    }

    public static void execStep849(Object obj, Object obj2, Object obj3, Object obj4, boolean flag) {
        ((ElytraTargetModule)obj).enabled177 = false;
        Object fireworksValue = ((ElytraTargetModule)obj).fireworksSetting.getValue();
        if ("Auto".equals(fireworksValue) && !((LocalPlayer)obj2).isUsingItem()) {
            long obj5 = System.currentTimeMillis();
            long l = ((ElytraTargetModule)obj).stamp149;
            if (Long.compare(obj5 - l, 350L) >= 0 && !evalCheck186(obj2)) {
                ModuleRegistry instance = ModuleRegistry.INSTANCE;
                Class<AttackAuraModule> clazz = AttackAuraModule.class;
                AttackAuraModule attackAuraModule = (AttackAuraModule)instance.getByClass(clazz);
                if (attackAuraModule != null && AttackAuraModule.runStep368(attackAuraModule)) {
                    float obj6 = AttackAuraModule.runStep125(attackAuraModule);
                    float f = AttackAuraModule.runStep342(attackAuraModule);
                    Vec3 vec = Vec3.directionFromRotation(obj6, f);
                    Vec3 eyePosition = ((LocalPlayer)obj2).getEyePosition();
                    Level level2 = ((LocalPlayer)obj2).level();
                    Vec3 vec2 = vec.scale(4.0);
                    Vec3 vec3 = eyePosition.add(vec2);
                    Block collider = Block.COLLIDER;
                    Fluid none = Fluid.NONE;
                    ClipContext clipContext = new ClipContext(eyePosition, vec3, collider, none, (Entity)obj2);
                    Type type = level2.clip(clipContext).getType();
                    Type block = Type.BLOCK;
                    if (type != block) {
                        ((ElytraTargetModule)obj).enabled177 = true;
                    }
                }
            }
        }
    }

    public static boolean evalCheck186(Object obj) {
        Level obj2 = ((LocalPlayer)obj).level();
        Class<FireworkRocketEntity> clazz = FireworkRocketEntity.class;
        AABB box = ((LocalPlayer)obj).getBoundingBox().inflate(2.5);
        Predicate pred = resolvePredicate171((LocalPlayer)obj);
        List entitiesOfClass = obj2.getEntitiesOfClass(clazz, box, pred);
        boolean empty = entitiesOfClass.isEmpty();
        return !empty;
    }

    public static Predicate<FireworkRocketEntity> makeReturn231(LocalPlayer player) {
        return (_p0) -> ElytraTargetModule.readValue484(player, (FireworkRocketEntity)_p0);
    }

    public static Runnable makeReturn232(Minecraft mc, int i) {
        return () -> { ElytraTargetModule.writeValue377(mc, i); };
    }

    public static Runnable makeReturn233(Minecraft mc, LocalPlayer player) {
        return () -> { ElytraTargetModule.writeValue378(mc, player); };
    }

    public static boolean readValue484(LocalPlayer player, FireworkRocketEntity fireworkRocketEntity) {
        return lmb_boosting_0(player, fireworkRocketEntity);
    }

    public static void writeValue377(Minecraft mc, int i) {
        lmb_beforeActions_0(mc, i);
    }

    public static void writeValue378(Minecraft mc, LocalPlayer player) {
        lmb_beforeActions_1(mc, player);
    }

    public static void writeValue379() {
        lmb_beforeActions_2();
    }

}
