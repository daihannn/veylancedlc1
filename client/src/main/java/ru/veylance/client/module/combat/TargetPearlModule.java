package ru.veylance.client.module.combat;
import ru.veylance.client.module.combat.killaura.AttackAuraModule;
import ru.veylance.client.module.ClientModule;
import ru.veylance.client.module.combat.killaura.InteractionRotationState;
import ru.veylance.client.module.ModuleCategory;
import ru.veylance.client.module.ModuleRegistry;
import ru.veylance.client.module.combat.killaura.RotationController;
import ru.veylance.client.module.SliderSetting;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.function.ToDoubleFunction;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownEnderpearl;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemCooldowns;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import ru.veylance.client.util.RecordSupport;

public final class TargetPearlModule extends ClientModule {
    private final SliderSetting minDistanceSetting;
    private final SliderSetting rangeSetting;
    private final SliderSetting accuracySetting;
    private Object state221;
    private final Set tracked18;
    private final Map table71;
    private int count516;
    private static final double coord69 = 1.5;
    private static final double coord70 = 0.03;
    private static final double coord71 = 0.99F;
    private static final int count517 = 300;
    private static final float ratio1039 = -89.0F;
    private static final float ratio1040 = 89.0F;
    private static final float ratio1041 = 3.0F;
    private static final int count518 = 4;
    private static final double coord72 = 16.0;

    public TargetPearlModule() {
        super("targetpearl", "TargetPearl", ModuleCategory.COMBAT, "hud-sword", 0.0F, false);
        this.minDistanceSetting = (SliderSetting)this.addSetting(new SliderSetting("mindistance", "Min distance", 4, 30, 1, 8, "blocks"));
        this.rangeSetting = (SliderSetting)this.addSetting(new SliderSetting("range", "Range", 20, 120, 5, 70, "blocks"));
        this.accuracySetting = (SliderSetting)this.addSetting(new SliderSetting("accuracy", "Accuracy", 1, 8, 1, 3, "blocks"));
        this.tracked18 = new HashSet();
        this.table71 = new HashMap();
        this.count516 = -1;
    }

    @Override
    protected void onDisable() {
        onDisableImpl(this);
    }

    public void update55(Minecraft var1_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        Object obj3 = obj;
        Object obj4 = obj2;
        LocalPlayer player = ((Minecraft)obj2).player;
        if (player == null || ((Minecraft)obj2).level == null) {
            ((TargetPearlModule)obj).state221 = null;
            ((TargetPearlModule)obj).tracked18.clear();
            ((TargetPearlModule)obj).table71.clear();
        } else if (!InteractionRotationState.hasMatch21()) {
            if (((TargetPearlModule)obj).count516 >= 0) {
                Inventory inventory = player.getInventory();
                int i = ((TargetPearlModule)obj).count516;
                inventory.setSelectedSlot(i);
                ((TargetPearlModule)obj).count516 = -1;
            } else if (((TargetPearlModule)obj).isEnabled() && ((Minecraft)obj2).gui.screen() == null && ((Minecraft)obj2).gameMode != null) {
                ModuleRegistry instance = ModuleRegistry.INSTANCE;
                Class<AttackAuraModule> clazz = AttackAuraModule.class;
                AttackAuraModule attackAuraModule = (AttackAuraModule)instance.getByClass(clazz);
                if (attackAuraModule != null && attackAuraModule.isEnabled()) {
                    if (AttackAuraModule.resolveObject236(attackAuraModule) != null) {
                        Object obj5 = AttackAuraModule.resolveObject236(attackAuraModule);
                        ((TargetPearlModule)obj).state221 = obj5;
                    }

                    if (((TargetPearlModule)obj).state221 != null) {
                        if (!((LivingEntity)((TargetPearlModule)obj).state221).isRemoved() || ((LivingEntity)((TargetPearlModule)obj).state221).isAlive()) {
                            for (Object obj6 : ((Minecraft)obj2).level.entitiesForRendering()) {
                                Entity obj7 = (Entity)obj6;
                                boolean flag = obj7 instanceof ThrownEnderpearl;
                                if (flag) {
                                    ThrownEnderpearl obj8 = (ThrownEnderpearl)obj7;
                                    Set set = ((TargetPearlModule)obj3).tracked18;
                                    Integer id = obj8.getId();
                                    if (!set.contains(id)) {
                                        boolean obj12;
                                        label158: {
                                            label157: {
                                                Map obj9 = ((TargetPearlModule)obj3).table71;
                                                Integer id2 = obj8.getId();
                                                Function func = resolveFunction37(obj8);
                                                Object obj10 = obj9.computeIfAbsent(id2, func);
                                                Vec3 vec = (Vec3)obj10;
                                                Entity owner = obj8.getOwner();
                                                Object obj11 = ((TargetPearlModule)obj3).state221;
                                                if (owner != obj11) {
                                                    if (owner != null) {
                                                        break label157;
                                                    }

                                                    Vec3 eyePosition = ((LivingEntity)((TargetPearlModule)obj3).state221).getEyePosition();
                                                    double d = vec.distanceTo(eyePosition);
                                                    int i2 = d != 3.0
                                                        ? (!Double.isNaN(d) && !Double.isNaN(3.0) ? Double.compare(d, 3.0) : 1)
                                                        : 0;
                                                    if (i2 >= 0) {
                                                        break label157;
                                                    }
                                                }

                                                obj12 = true;
                                                break label158;
                                            }

                                            obj12 = false;
                                        }

                                        if (obj12 && obj8.tickCount <= 12) {
                                            Vec3 deltaMovement = obj8.getDeltaMovement();
                                            double d2 = deltaMovement.lengthSqr();
                                            int i3 = d2 != 1.0E-4
                                                ? (!Double.isNaN(d2) && !Double.isNaN(1.0E-4) ? Double.compare(d2, 1.0E-4) : 1)
                                                : 0;
                                            if (i3 < 0) {
                                                Vec3 obj14 = obj8.position();
                                                double xo = obj8.xo;
                                                double yo = obj8.yo;
                                                double zo = obj8.zo;
                                                deltaMovement = obj14.subtract(xo, yo, zo);
                                            }

                                            double obj15 = deltaMovement.lengthSqr();
                                            int i4 = obj15 != 1.0E-4
                                                ? (!Double.isNaN(obj15) && !Double.isNaN(1.0E-4) ? Double.compare(obj15, 1.0E-4) : 1)
                                                : 0;
                                            if (i4 >= 0) {
                                                ClientLevel level = ((Minecraft)obj4).level;
                                                TargetPearlModule.Trace trace = resolveTrace(level, player);
                                                Vec3 vec2 = obj8.position();
                                                double d3 = level.getMinY() - 8;
                                                Object flyResult = flyImpl(trace, vec2, deltaMovement, d3);
                                                if (flyResult != null) {
                                                    Object landingResult = TargetPearlModule.Flight.landingImpl(flyResult);
                                                    Vec3 vec3 = player.position();
                                                    double d4 = ((Vec3)landingResult).distanceTo(vec3);
                                                    Object minDistanceValue = ((TargetPearlModule)obj3).minDistanceSetting.getValue();
                                                    double d5 = ((Integer)minDistanceValue).intValue();
                                                    int i5 = d4 != d5
                                                        ? (!Double.isNaN(d4) && !Double.isNaN(d5) ? Double.compare(d4, d5) : 1)
                                                        : 0;
                                                    if (i5 >= 0) {
                                                        Object rangeValue = ((TargetPearlModule)obj3).rangeSetting.getValue();
                                                        double d6 = ((Integer)rangeValue).intValue();
                                                        int i6 = d4 != d6
                                                            ? (!Double.isNaN(d4) && !Double.isNaN(d6) ? Double.compare(d4, d6) : -1)
                                                            : 0;
                                                        if (i6 <= 0) {
                                                            if (!evalCheck157(obj3, obj4, player, landingResult)) {
                                                                continue;
                                                            }

                                                            Set obj17 = ((TargetPearlModule)obj3).tracked18;
                                                            Integer id3 = obj8.getId();
                                                            obj17.add(id3);
                                                            break;
                                                        }
                                                    }

                                                    Set obj16 = ((TargetPearlModule)obj3).tracked18;
                                                    Integer id4 = obj8.getId();
                                                    obj16.add(id4);
                                                }
                                            }
                                        } else {
                                            Set obj13 = ((TargetPearlModule)obj3).tracked18;
                                            Integer id5 = obj8.getId();
                                            obj13.add(id5);
                                        }
                                    }
                                }
                            }

                            if (((TargetPearlModule)obj3).tracked18.size() > 64) {
                                ((TargetPearlModule)obj3).tracked18.clear();
                            }

                            if (((TargetPearlModule)obj3).table71.size() > 64) {
                                ((TargetPearlModule)obj3).table71.clear();
                            }
                        }
                    }
                }
            }
        }
        }

    public static Vec3 inheritedMotion(Vec3 vec, boolean flag) {
        return (Vec3)inheritedMotionImpl(vec, flag);
    }

    public static float[] solve(TargetPearlModule.Trace trace, Vec3 vec, Vec3 vec2, Vec3 vec3, double d) {
        return (float[])solveImpl(trace, vec, vec2, vec3, d);
    }

    public static float yawOverLanding(float f, Vec3 var1_arg, double d, double d2) {
        Object obj = var1_arg;
        double d3 = Math.cos(Math.toRadians(f));
        double d4 = 1.5 * d3;
        int i = d4 != 1.0E-6 ? (!Double.isNaN(d4) && !Double.isNaN(1.0E-6) ? Double.compare(d4, 1.0E-6) : 1) : 0;
        if (i < 0) {
            return Float.intBitsToFloat(2143289344);
        }

        double obj2 = ((Vec3)obj).z * d;
        double d5 = ((Vec3)obj).x * d2;
        double d6 = obj2 - d5;
        double d7 = ((Vec3)obj).x * d;
        double d8 = ((Vec3)obj).z * d2;
        double d9 = d7 + d8;
        double d10 = -d6 / d4;
        double d11 = Math.abs(d10);
        int i2 = d11 != 1.0 ? (!Double.isNaN(d11) && !Double.isNaN(1.0) ? Double.compare(d11, 1.0) : -1) : 0;
        if (i2 >= 0) {
            return Float.intBitsToFloat(2143289344);
        }

        double obj3 = d10 * d10;
        double d12 = Math.sqrt(1.0 - obj3);
        double d13 = d4 * d12 + d9;
        int i3 = d13 != 0.0 ? (!Double.isNaN(d13) && !Double.isNaN(0.0) ? Double.compare(d13, 0.0) : 1) : 0;
        if (i3 <= 0) {
            return Float.intBitsToFloat(2143289344);
        }

        double obj4 = d12 * d;
        double d14 = d10 * d2;
        double d15 = obj4 - d14;
        double d16 = d12 * d2;
        double d17 = d10 * d;
        double d18 = d16 + d17;
        return (float)Math.toDegrees(Math.atan2(-d15, d18));
        }

    public static Vec3 throwVelocity(float f, float f2) {
        float obj = (float) (Math.PI / 180.0);
        float f3 = f * obj;
        float f4 = (float) (Math.PI / 180.0);
        float f5 = f2 * f4;
        float f6 = -Mth.sin(f3);
        float f7 = Mth.cos(f5);
        double d = f6 * f7;
        double d2 = -Mth.sin(f5);
        float f8 = Mth.cos(f3);
        float f9 = Mth.cos(f5);
        double d3 = f8 * f9;
        return (Vec3)(new Vec3(d, d2, d3).normalize().scale(1.5));
        }

    public static TargetPearlModule.Flight fly(TargetPearlModule.Trace trace, Vec3 vec, Vec3 vec2, double d) {
        return (TargetPearlModule.Flight)flyImpl(trace, vec, vec2, d);
    }

    private static Vec3 lmb_throwAt_0(Level var0_arg, LocalPlayer var1_arg, Vec3 var2_arg, Vec3 var3_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        Object obj3 = var2_arg;
        Object obj4 = var3_arg;
        return (Vec3)(resolveObject745(obj, obj2, obj3, obj4));
        }

    private static Vec3 lmb_beforeActions_1(Level var0_arg, LocalPlayer var1_arg, Vec3 var2_arg, Vec3 var3_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        Object obj3 = var2_arg;
        Object obj4 = var3_arg;
        return (Vec3)(resolveObject745(obj, obj2, obj3, obj4));
        }

    private static Vec3 lmb_beforeActions_0(ThrownEnderpearl var0_arg, Integer var1_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        return (Vec3)(((ThrownEnderpearl)obj).position());
        }

    private static Function<Integer, Vec3> resolveFunction37(ThrownEnderpearl thrownEnderpearl) {
        return makeReturn72(thrownEnderpearl);
    }

    private static TargetPearlModule.Trace resolveTrace(Level level, LocalPlayer player) {
        return makeReturn79(level, player);
    }

    private static TargetPearlModule.Trace resolveTrace2(Level level, LocalPlayer player) {
        return makeReturn80(level, player);
    }

    private static ToDoubleFunction resolveToDoubleFunction7() {
        return ((ToDoubleFunction)((_p0) -> ((TargetPearlModule.Aim)_p0).miss()));
    }

    public static Object flyImpl(Object obj, Object obj2, Object obj3, double d) {
        Object obj4 = obj;
        Object obj5 = obj2;
        double d2 = d;
        double x = ((Vec3)obj3).x;
        double y = ((Vec3)obj3).y;
        double z = ((Vec3)obj3).z;

        for (int i = 1; i <= 300; i++) {
            double obj6 = y - 0.03;
            x *= 0.99F;
            y = obj6 * 0.99F;
            z *= 0.99F;
            Vec3 vec = ((Vec3)obj5).add(x, y, z);
            Vec3 vec2 = ((TargetPearlModule.Trace)obj4).hit((Vec3)obj5, vec);
            if (vec2 != null) {
                return new TargetPearlModule.Flight(vec2, i);
            }

            obj5 = vec;
            int i2 = y != 0.0 ? (!Double.isNaN(y) && !Double.isNaN(0.0) ? Double.compare(y, 0.0) : 1) : 0;
            if (i2 < 0) {
                double y2 = vec.y;
                int i3 = y2 != d2 ? (!Double.isNaN(y2) && !Double.isNaN(d2) ? Double.compare(y2, d2) : 1) : 0;
                if (i3 < 0) {
                    return null;
                }
            }
        }

        return null;
    }

    public static Object inheritedMotionImpl(Object obj, boolean flag) {
        boolean obj2 = flag;
        double x = ((Vec3)obj).x;
        double d;
        if (obj2) {
            d = 0.0;
        } else {
            d = ((Vec3)obj).y;
        }

        double z = ((Vec3)obj).z;
        return new Vec3(x, d, z);
    }

    public static void onDisableImpl(Object instance) {
        ((TargetPearlModule)instance).state221 = null;
        ((TargetPearlModule)instance).tracked18.clear();
        ((TargetPearlModule)instance).table71.clear();
        ((TargetPearlModule)instance).count516 = -1;
    }

    public static Object solveImpl(Object obj, Object obj2, Object obj3, Object obj4, double d) {
        double obj5 = d;
        double x = ((Vec3)obj4).x;
        double x2 = ((Vec3)obj2).x;
        double d2 = x - x2;
        double z = ((Vec3)obj4).z;
        double z2 = ((Vec3)obj2).z;
        double d3 = z - z2;
        double d4 = d2 * d2;
        double d5 = d3 * d3;
        double d6 = Math.sqrt(d4 + d5);
        int i = d6 != 0.001 ? (!Double.isNaN(d6) && !Double.isNaN(0.001) ? Double.compare(d6, 0.001) : -1) : 0;
        if (i <= 0) {
            return null;
        }

        double obj6 = d2 / d6;
        double d7 = d3 / d6;
        TargetPearlModule.Shot shot = new TargetPearlModule.Shot((TargetPearlModule.Trace)obj, (Vec3)obj2, (Vec3)obj3, (Vec3)obj4, obj6, d7);
        byte b = 60;
        TargetPearlModule.Aim[] aimArr = new TargetPearlModule.Aim[b];

        for (int i2 = 0; i2 < b; i2++) {
            float obj7 = -89.0F;
            float f = i2 * 3.0F;
            float f2 = obj7 + f;
            Object obj8 = TargetPearlModule.Shot.resolveObject331(shot, f2);
            aimArr[i2] = (Aim)(obj8);
        }

        ArrayList obj9 = new ArrayList();

        for (int i3 = 0; i3 < b; i3++) {
            if (aimArr[i3] != null) {
                double obj10;
                boolean flag;
                label111: {
                    obj10 = TargetPearlModule.Aim.missImpl(aimArr[i3]);
                    if (i3 != 0) {
                        int obj11 = i3 - 1;
                        if (aimArr[obj11] != null) {
                            int obj12 = i3 - 1;
                            double missResult = TargetPearlModule.Aim.missImpl(aimArr[obj12]);
                            int i4 = missResult != obj10 ? (!Double.isNaN(missResult) && !Double.isNaN(obj10) ? Double.compare(missResult, obj10) : -1) : 0;
                            if (i4 < 0) {
                                flag = false;
                                break label111;
                            }
                        }
                    }

                    flag = true;
                }

                boolean obj16;
                label98: {
                    int obj13 = b - 1;
                    if (i3 != obj13) {
                        int obj14 = i3 + 1;
                        if (aimArr[obj14] != null) {
                            int obj15 = i3 + 1;
                            double missResult2 = TargetPearlModule.Aim.missImpl(aimArr[obj15]);
                            int i5 = missResult2 != obj10
                                ? (!Double.isNaN(missResult2) && !Double.isNaN(obj10) ? Double.compare(missResult2, obj10) : -1)
                                : 0;
                            if (i5 < 0) {
                                obj16 = false;
                                break label98;
                            }
                        }
                    }

                    obj16 = true;
                }

                if (flag && obj16) {
                    Object obj17 = aimArr[i3];
                    obj9.add(obj17);
                }
            }
        }

        Comparator obj18 = Comparator.comparingDouble(resolveToDoubleFunction7());
        obj9.sort(obj18);
        Object obj19 = null;
        int i6 = 0;

        while (true) {
            int obj20 = obj9.size();
            int i7 = Math.min(4, obj20);
            if (i6 >= i7) {
                float[] obj22;
                if (obj19 == null) {
                    obj22 = null;
                } else {
                    obj22 = new float[2];
                    float yawResult = TargetPearlModule.Aim.yawImpl(obj19);
                    obj22[0] = yawResult;
                    float pitchResult = TargetPearlModule.Aim.pitchImpl(obj19);
                    obj22[1] = pitchResult;
                }

                return obj22;
            }

            Object obj21 = obj9.get(i6);
            TargetPearlModule.Aim aim = (TargetPearlModule.Aim)obj21;
            Object refineResult = TargetPearlModule.Shot.refineImpl(shot, aim, 3.0F, 0.25F);
            Object refineResult2 = TargetPearlModule.Shot.refineImpl(shot, refineResult, 0.25F, 0.05F);
            double missResult3 = TargetPearlModule.Aim.missImpl(refineResult2);
            int i8 = missResult3 != obj5 ? (!Double.isNaN(missResult3) && !Double.isNaN(obj5) ? Double.compare(missResult3, obj5) : 1) : 0;
            label74:
            if (i8 <= 0) {
                if (obj19 != null) {
                    int ticksResult = TargetPearlModule.Aim.ticksImpl(refineResult2);
                    int ticksResult2 = TargetPearlModule.Aim.ticksImpl(obj19);
                    if (ticksResult >= ticksResult2) {
                        break label74;
                    }
                }

                obj19 = refineResult2;
            }

            i6++;
        }
    }

    public static boolean evalCheck157(Object obj, Object obj2, Object obj3, Object obj4) {
        int obj5 = calcNum2(obj3);
        if (obj5 < 0) {
            return false;
        }

        ItemCooldowns cooldowns = ((LocalPlayer)obj3).getCooldowns();
        Item enderPearl = Items.ENDER_PEARL;
        ItemStack itemStack = new ItemStack(enderPearl);
        if (cooldowns.isOnCooldown(itemStack)) {
            return false;
        }

        if (InteractionRotationState.hasCachedRotation((Minecraft)obj2, (LocalPlayer)obj3)) {
            return false;
        }

        ClientLevel level = ((Minecraft)obj2).level;
        double x = ((LocalPlayer)obj3).getX();
        double d = ((LocalPlayer)obj3).getEyeY() - 0.1;
        double z = ((LocalPlayer)obj3).getZ();
        Vec3 vec3 = new Vec3(x, d, z);
        Vec3 vec = ((LocalPlayer)obj3).position();
        double xo = ((LocalPlayer)obj3).xo;
        double yo = ((LocalPlayer)obj3).yo;
        double zo = ((LocalPlayer)obj3).zo;
        Vec3 vec2 = vec.subtract(xo, yo, zo);
        TargetPearlModule.Trace trace = resolveTrace2(level, (LocalPlayer)obj3);
        boolean flag = ((LocalPlayer)obj3).onGround();
        Object inheritedMotionResult = inheritedMotionImpl(vec2, flag);
        Object accuracyValue = ((TargetPearlModule)obj).accuracySetting.getValue();
        double d2 = ((Integer)accuracyValue).intValue();
        Object solveResult = solveImpl(trace, vec3, inheritedMotionResult, obj4, d2);
        if (solveResult == null) {
            return false;
        }

        int selectedSlot = ((LocalPlayer)obj3).getInventory().getSelectedSlot();
        ((TargetPearlModule)obj).count516 = selectedSlot;
        ((LocalPlayer)obj3).getInventory().setSelectedSlot(obj5);
        float f = ((float[])solveResult)[0];
        float f2 = ((float[])solveResult)[1];
        RotationController.setRotation((LocalPlayer)obj3, f, f2, 1);
        MultiPlayerGameMode gameMode = ((Minecraft)obj2).gameMode;
        InteractionHand mainHand = InteractionHand.MAIN_HAND;
        gameMode.useItem((Player)obj3, mainHand);
        return true;
    }

    public static Object resolveObject745(Object obj, Object obj2, Object obj3, Object obj4) {
        Block collider = Block.COLLIDER;
        Fluid none = Fluid.NONE;
        ClipContext clipContext = new ClipContext((Vec3)obj3, (Vec3)obj4, collider, none, (Entity)obj2);
        BlockHitResult blockHitResult = ((Level)obj).clip(clipContext);
        Type type = blockHitResult.getType();
        Type miss = Type.MISS;
        Vec3 vec;
        if (type == miss) {
            vec = null;
        } else {
            vec = blockHitResult.getLocation();
        }

        return vec;
    }

    public static int calcNum2(Object obj) {
        Object obj2 = obj;

        for (int i = 0; i < 9; i++) {
            ItemStack item = ((LocalPlayer)obj2).getInventory().getItem(i);
            Item enderPearl = Items.ENDER_PEARL;
            if (item.is(enderPearl)) {
                return i;
            }
        }

        return -1;
    }

    public static Function<Integer, Vec3> makeReturn72(ThrownEnderpearl thrownEnderpearl) {
        return (_p0) -> TargetPearlModule.readValue1049(thrownEnderpearl, (Integer)_p0);
    }

    public static TargetPearlModule.Trace makeReturn79(Level level, LocalPlayer player) {
        return (_p0, _p1) -> TargetPearlModule.readValue1050(level, player, _p0, _p1);
    }

    public static TargetPearlModule.Trace makeReturn80(Level level, LocalPlayer player) {
        return (_p0, _p1) -> TargetPearlModule.readValue1051(level, player, _p0, _p1);
    }

    public static Vec3 readValue1049(ThrownEnderpearl thrownEnderpearl, Integer i) {
        return lmb_beforeActions_0(thrownEnderpearl, i);
    }

    public static Vec3 readValue1050(Level level, LocalPlayer player, Vec3 vec, Vec3 vec2) {
        return lmb_beforeActions_1(level, player, vec, vec2);
    }

    public static Vec3 readValue1051(Level level, LocalPlayer player, Vec3 vec, Vec3 vec2) {
        return lmb_throwAt_0(level, player, vec, vec2);
    }

    public record Aim(float yaw, float pitch, double miss, int ticks) {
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

        public float yaw() {
            return yawImpl(this);
        }

        public float pitch() {
            return pitchImpl(this);
        }

        public double miss() {
            return missImpl(this);
        }

        public int ticks() {
            return ticksImpl(this);
        }

        private static String buildText17(TargetPearlModule.Aim aim) {
            return RecordSupport.toString(aim, TargetPearlModule.Aim.class, "yaw;pitch;miss;ticks", "1:yaw\n1:pitch\n1:miss\n1:ticks");
        }

        private static int calcNum276(TargetPearlModule.Aim aim) {
            return RecordSupport.hashCode(aim, TargetPearlModule.Aim.class, "yaw;pitch;miss;ticks", "1:yaw\n1:pitch\n1:miss\n1:ticks");
        }

        private static boolean evalCheck494(TargetPearlModule.Aim aim, Object obj) {
            return RecordSupport.equals(aim, obj, TargetPearlModule.Aim.class, "yaw;pitch;miss;ticks", "1:yaw\n1:pitch\n1:miss\n1:ticks");
        }

        public static boolean equalsImpl(Object instance, Object obj) {
            return evalCheck494((TargetPearlModule.Aim)instance, obj);
        }

        public static int hashCodeImpl(Object instance) {
            return calcNum276((TargetPearlModule.Aim)instance);
        }

        public static double missImpl(Object instance) {
            return ((TargetPearlModule.Aim)instance).miss;
        }

        public static float pitchImpl(Object instance) {
            return ((TargetPearlModule.Aim)instance).pitch;
        }

        public static int ticksImpl(Object instance) {
            return ((TargetPearlModule.Aim)instance).ticks;
        }

        public static Object toStringImpl(Object instance) {
            return buildText17((TargetPearlModule.Aim)instance);
        }

        public static float yawImpl(Object instance) {
            return ((TargetPearlModule.Aim)instance).yaw;
        }
    }

    public record Flight(Vec3 landing, int ticks) {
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

        public Vec3 landing() {
            return (Vec3)landingImpl(this);
        }

        public int ticks() {
            return ticksImpl(this);
        }

        private static String buildText58(TargetPearlModule.Flight flight) {
            return RecordSupport.toString(flight, TargetPearlModule.Flight.class, "landing;ticks", "1:landing\n1:ticks");
        }

        private static int calcNum227(TargetPearlModule.Flight flight) {
            return RecordSupport.hashCode(flight, TargetPearlModule.Flight.class, "landing;ticks", "1:landing\n1:ticks");
        }

        private static boolean evalCheck519(TargetPearlModule.Flight flight, Object obj) {
            return RecordSupport.equals(flight, obj, TargetPearlModule.Flight.class, "landing;ticks", "1:landing\n1:ticks");
        }

        public static boolean equalsImpl(Object instance, Object obj) {
            return evalCheck519((TargetPearlModule.Flight)instance, obj);
        }

        public static int hashCodeImpl(Object instance) {
            return calcNum227((TargetPearlModule.Flight)instance);
        }

        public static Object landingImpl(Object instance) {
            return ((TargetPearlModule.Flight)instance).landing;
        }

        public static int ticksImpl(Object instance) {
            return ((TargetPearlModule.Flight)instance).ticks;
        }

        public static Object toStringImpl(Object instance) {
            return buildText58((TargetPearlModule.Flight)instance);
        }
    }

    public record Shot(TargetPearlModule.Trace trace, Vec3 origin, Vec3 inherited, Vec3 landing, double ux, double uz) {
        public TargetPearlModule.Aim at(float f) {
            return (TargetPearlModule.Aim)resolveObject331(this, f);
        }

        public TargetPearlModule.Aim refine(TargetPearlModule.Aim aim, float f, float f2) {
            return (TargetPearlModule.Aim)refineImpl(this, aim, f, f2);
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

        public TargetPearlModule.Trace trace() {
            return (TargetPearlModule.Trace)traceImpl(this);
        }

        public Vec3 origin() {
            return (Vec3)originImpl(this);
        }

        public Vec3 inherited() {
            Object instance = this;
            return (Vec3)(((TargetPearlModule.Shot)instance).inherited);
                }

        public Vec3 landing() {
            return (Vec3)landingImpl(this);
        }

        public double ux() {
            Object obj = this;
            return ((TargetPearlModule.Shot)obj).ux;
                }

        public double uz() {
            Object obj = this;
            return ((TargetPearlModule.Shot)obj).uz;
                }

        private static String buildText108(TargetPearlModule.Shot shot) {
            return RecordSupport.toString(
                shot, TargetPearlModule.Shot.class, "trace;origin;inherited;landing;ux;uz", "1:trace\n1:origin\n1:inherited\n1:landing\n1:ux\n1:uz"
            );
        }

        private static int calcNum184(TargetPearlModule.Shot shot) {
            return RecordSupport.hashCode(
                shot, TargetPearlModule.Shot.class, "trace;origin;inherited;landing;ux;uz", "1:trace\n1:origin\n1:inherited\n1:landing\n1:ux\n1:uz"
            );
        }

        private static boolean evalCheck579(TargetPearlModule.Shot shot, Object obj) {
            return RecordSupport.equals(
                shot, obj, TargetPearlModule.Shot.class, "trace;origin;inherited;landing;ux;uz", "1:trace\n1:origin\n1:inherited\n1:landing\n1:ux\n1:uz"
            );
        }

        public static Object resolveObject331(Object obj, float f) {
            Vec3 inherited = ((TargetPearlModule.Shot)obj).inherited;
            double ux = ((TargetPearlModule.Shot)obj).ux;
            double uz = ((TargetPearlModule.Shot)obj).uz;
            float f2 = TargetPearlModule.yawOverLanding(f, inherited, ux, uz);
            if (Float.isNaN(f2)) {
                return null;
            }

            TargetPearlModule.Trace trace = ((TargetPearlModule.Shot)obj).trace;
            Vec3 origin = ((TargetPearlModule.Shot)obj).origin;
            Vec3 vec = TargetPearlModule.throwVelocity(f2, f);
            Vec3 inherited2 = ((TargetPearlModule.Shot)obj).inherited;
            Vec3 vec2 = vec.add(inherited2);
            double d = ((TargetPearlModule.Shot)obj).landing.y - 16.0;
            TargetPearlModule.Flight flight = TargetPearlModule.fly(trace, origin, vec2, d);
            TargetPearlModule.Aim aim;
            if (flight == null) {
                aim = null;
            } else {
                Object landingResult = TargetPearlModule.Flight.landingImpl(flight);
                Vec3 landing = ((TargetPearlModule.Shot)obj).landing;
                double d2 = ((Vec3)landingResult).distanceTo(landing);
                int ticksResult = TargetPearlModule.Flight.ticksImpl(flight);
                aim = new TargetPearlModule.Aim(f2, f, d2, ticksResult);
            }

            return aim;
        }

        public static boolean equalsImpl(Object instance, Object obj) {
            return evalCheck579((TargetPearlModule.Shot)instance, obj);
        }

        public static int hashCodeImpl(Object instance) {
            return calcNum184((TargetPearlModule.Shot)instance);
        }

        public static Object landingImpl(Object instance) {
            return ((TargetPearlModule.Shot)instance).landing;
        }

        public static Object originImpl(Object instance) {
            return ((TargetPearlModule.Shot)instance).origin;
        }

        public static Object refineImpl(Object instance, Object obj, float f, float f2) {
            Object obj2 = instance;
            Object obj3 = obj;
            float f3 = f;
            float f4 = f2;
            Object obj4 = obj;
            int i = Math.round(2.0F * f / f2);

            for (int i2 = 0; i2 <= i; i2++) {
                float obj5 = TargetPearlModule.Aim.pitchImpl(obj3) - f3;
                float f5 = i2 * f4;
                float f6 = obj5 + f5;
                float f7 = -89.0F;
                int i3 = f6 != f7 ? (!Float.isNaN(f6) && !Float.isNaN(f7) ? Float.compare(f6, f7) : 1) : 0;
                if (i3 >= 0) {
                    int obj6 = f6 != 89.0F ? (!Float.isNaN(f6) && !Float.isNaN(89.0F) ? Float.compare(f6, 89.0F) : -1) : 0;
                    if (obj6 <= 0) {
                        Object obj7 = resolveObject331(obj2, f6);
                        if (obj7 != null) {
                            double missResult = TargetPearlModule.Aim.missImpl(obj7);
                            double missResult2 = TargetPearlModule.Aim.missImpl(obj4);
                            int i4 = missResult != missResult2
                                ? (!Double.isNaN(missResult) && !Double.isNaN(missResult2) ? Double.compare(missResult, missResult2) : 1)
                                : 0;
                            if (i4 < 0) {
                                obj4 = obj7;
                            }
                        }
                    }
                }
            }

            return obj4;
        }

        public static Object toStringImpl(Object instance) {
            return buildText108((TargetPearlModule.Shot)instance);
        }

        public static Object traceImpl(Object instance) {
            return ((TargetPearlModule.Shot)instance).trace;
        }

    }

    @FunctionalInterface
    public interface Trace {
        public Vec3 hit(Vec3 vec, Vec3 vec2);
    }
}
