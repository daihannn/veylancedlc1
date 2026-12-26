package ru.veylance.client.module.combat;
import ru.veylance.client.module.combat.killaura.AimMath;
import ru.veylance.client.util.AimStyleProfile;
import ru.veylance.client.util.AimTransitionGenerator;
import ru.veylance.client.util.BallisticAimSolver;
import ru.veylance.client.module.BooleanSetting;
import ru.veylance.client.module.ClientModule;
import ru.veylance.client.config.ClientPaths;
import ru.veylance.client.util.FriendsManager;
import ru.veylance.client.module.ModuleCategory;
import ru.veylance.client.module.ModuleRegistry;
import ru.veylance.client.module.combat.killaura.MouseRotationQuantizer;
import ru.veylance.client.module.MultiSelectSetting;
import ru.veylance.client.module.SliderSetting;
import ru.veylance.client.util.TargetMotionHistory;

import java.lang.reflect.Array;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.UUID;
import java.util.function.Function;
import java.util.function.Predicate;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ChargedProjectiles;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import ru.veylance.client.util.RecordSupport;

public final class AimBotModule extends ClientModule {
    private static final double coord31 = 3.0;
    private static final double coord32 = 3.15;
    private static final double coord33 = 0.1;
    private static final long stamp136 = 200L;
    private static final double coord34 = 0.55;
    private static final double coord35 = 1.0;
    private static final double coord36 = 720.0;
    private static final int count423 = 16722474;
    private final BooleanSetting playersSetting;
    private final BooleanSetting mobsSetting;
    private final BooleanSetting animalsSetting;
    private final BooleanSetting invisibleSetting;
    private final MultiSelectSetting targetsSetting;
    private final SliderSetting distanceSetting;
    private final SliderSetting fovSetting;
    private final SliderSetting turnSpeedSetting;
    private final AimStyleProfile aimStyleProfile1;
    private final Map table66;
    private final AimTransitionGenerator aimTransitionGenerator1;
    private final float[] ratioArray66;
    private Object state195;
    private long stamp137;
    private long stamp138;
    private float ratio1018;
    private float ratio1019;
    private float ratio1020;
    private float ratio1021;
    private float ratio1022;
    private float ratio1023;
    private float ratio1024;
    private float ratio1025;
    private boolean enabled153;
    private boolean enabled154;
    private boolean enabled155;
    private boolean enabled156;
    private double coord37;

    public AimBotModule() {
        super("aimbot", "AimBot", ModuleCategory.COMBAT, "hud-sword", 0.0F, false);
        this.playersSetting = new BooleanSetting("players", "Players", true);
        this.mobsSetting = new BooleanSetting("mobs", "Mobs", false);
        this.animalsSetting = new BooleanSetting("animals", "Animals", false);
        this.invisibleSetting = new BooleanSetting("invisible", "Invisible", false);
        BooleanSetting playersSetting = this.playersSetting;
        BooleanSetting mobsSetting = this.mobsSetting;
        BooleanSetting animalsSetting = this.animalsSetting;
        BooleanSetting invisibleSetting = this.invisibleSetting;
        List list = List.of(playersSetting, mobsSetting, animalsSetting, invisibleSetting);
        this.targetsSetting = (MultiSelectSetting)this.addSetting(new MultiSelectSetting("targets", "Targets", list));
        this.distanceSetting = (SliderSetting)this.addSetting(new SliderSetting("range", "Distance", 10, 120, 1, 60, "blocks"));
        this.fovSetting = (SliderSetting)this.addSetting(new SliderSetting("fov", "FOV", 10, 360, 5, 60, "°"));
        this.turnSpeedSetting = (SliderSetting)this.addSetting(new SliderSetting("turnSpeed", "Turn speed", 0, 10, 1, 5, ""));
        this.aimStyleProfile1 = new AimStyleProfile();
        this.table66 = new HashMap();
        Random random = new Random();
        this.aimTransitionGenerator1 = new AimTransitionGenerator(random);
        this.ratioArray66 = new float[2];
    }

    public static boolean check66() {
        Object obj = resolveObject338();
        return obj != null && ((AimBotModule)obj).enabled155;
        }

    public static boolean isValid1(Entity var0_arg) {
        Object obj = var0_arg;
        Object obj2 = resolveObject338();
        if (obj2 != null && obj != null) {
            Object obj3 = ((AimBotModule)obj2).state195;
            return obj != obj3 ? false : ((LivingEntity)((AimBotModule)obj2).state195).isAlive();
        } else {
            return false;
        }
        }

    public static int computeIndex81() {
        return 16722474;
        }

    public static LivingEntity resolveLivingEntity3() {
        Object obj = resolveObject338();
        Object obj2;
        if (obj == null) {
            obj2 = null;
        } else {
            obj2 = ((AimBotModule)obj).state195;
        }

        return (LivingEntity)(obj2 != null && ((LivingEntity)obj2).isAlive() && !((LivingEntity)obj2).isRemoved() ? obj2 : null);
        }

    @Override
    protected void onEnable() {
        Object instance = this;
        if (!((AimBotModule)instance).enabled156) {
            AimStyleProfile obj = ((AimBotModule)instance).aimStyleProfile1;
            Object obj2 = resolveObject336();
            AimStyleProfile.loadImpl(obj, obj2);
            ((AimBotModule)instance).enabled156 = true;
        }

        execStep839(instance);
        }

    @Override
    protected void onDisable() {
        onDisableImpl(this);
    }

    @Override
    public void tick(Minecraft mc) {
        tickImpl(this, mc);
    }

    public static void update30(Minecraft var0_arg) {
        Object obj = var0_arg;
        Object obj2 = resolveObject338();
        if (obj2 != null && ((Minecraft)obj).player != null) {
            float yRot = ((Minecraft)obj).player.getYRot();
            ((AimBotModule)obj2).ratio1018 = yRot;
            float xRot = ((Minecraft)obj).player.getXRot();
            ((AimBotModule)obj2).ratio1019 = xRot;
            ((AimBotModule)obj2).enabled153 = true;
        }
        }

    public static void update29(Minecraft var0_arg) {
        Object obj = var0_arg;
        Object obj2 = resolveObject338();
        if (obj2 != null) {
            execStep57(obj2, obj);
        }
        }

    private double lmb_solve_0(Minecraft var1_arg, double d, double d2, double d3) {
        Object obj = this;
        Object obj2 = var1_arg;
        return runStep256(obj, obj2, d, d2, d3);
        }

    private boolean lmb_tick_1(TargetMotionHistory var1_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        long l = ((AimBotModule)obj).stamp137;
        long l2 = TargetMotionHistory.runStep90(obj2);
        int i = Long.compare(l - l2, 200L);
        return i > 0;
        }

    private static TargetMotionHistory lmb_tick_0(Integer var0_arg) {
        Object obj = var0_arg;
        return (TargetMotionHistory)(new TargetMotionHistory());
        }

    private static Function<Integer, TargetMotionHistory> resolveFunction11() {
        return ((Function)((_p0) -> AimBotModule.readValue403((Integer)_p0)));
    }

    private static Predicate<TargetMotionHistory> resolvePredicate155(AimBotModule aimBotModule) {
        return makeReturn166(aimBotModule);
    }

    private static TargetMotionHistory.GroundProbe resolveGroundProbe(AimBotModule aimBotModule, Minecraft mc) {
        return makeReturn167(aimBotModule, mc);
    }

    public static void onDisableImpl(Object instance) {
        ((AimBotModule)instance).state195 = null;
        ((AimBotModule)instance).table66.clear();
        execStep839(instance);
        if (AimStyleProfile.runStep312(((AimBotModule)instance).aimStyleProfile1) > 0) {
            AimStyleProfile obj = ((AimBotModule)instance).aimStyleProfile1;
            Object obj2 = resolveObject336();
            AimStyleProfile.saveImpl(obj, obj2);
        }
    }

    public static void tickImpl(Object instance, Object obj) {
        Object obj2 = instance;
        LocalPlayer player = ((Minecraft)obj).player;
        if (player != null && ((Minecraft)obj).level != null) {
            long obj3 = ((AimBotModule)instance).stamp137 + 1L;
            ((AimBotModule)instance).stamp137 = obj3;
            Object distanceValue = ((AimBotModule)instance).distanceSetting.getValue();
            double d = (Integer)distanceValue + 8;
            ClientLevel level = ((Minecraft)obj).level;
            Class<LivingEntity> clazz = LivingEntity.class;
            AABB box = player.getBoundingBox().inflate(d);

            for (Object obj4 : level.getEntitiesOfClass(clazz, box)) {
                LivingEntity obj5 = (LivingEntity)obj4;
                if (obj5 != player && obj5.isAlive()) {
                    Map obj6 = ((AimBotModule)obj2).table66;
                    Integer id = obj5.getId();
                    Function func = resolveFunction11();
                    Object obj7 = obj6.computeIfAbsent(id, func);
                    TargetMotionHistory targetMotionHistory = (TargetMotionHistory)obj7;
                    long l = ((AimBotModule)obj2).stamp137;
                    double x = obj5.getX();
                    double y = obj5.getY();
                    double z = obj5.getZ();
                    boolean flag = obj5.onGround();
                    double x2 = player.getX();
                    double z2 = player.getZ();
                    TargetMotionHistory.execStep876(targetMotionHistory, l, x, y, z, flag, x2, z2);
                }
            }

            Collection obj8 = ((AimBotModule)obj2).table66.values();
            Predicate pred = resolvePredicate155((AimBotModule)obj2);
            obj8.removeIf(pred);
            if (AimStyleProfile.runStep312(((AimBotModule)obj2).aimStyleProfile1) >= 25) {
                AimStyleProfile obj9 = ((AimBotModule)obj2).aimStyleProfile1;
                Object obj10 = resolveObject336();
                AimStyleProfile.saveImpl(obj9, obj10);
            }
        } else {
            ((AimBotModule)instance).table66.clear();
            ((AimBotModule)instance).state195 = null;
        }
    }

    public static void execStep57(Object obj, Object obj2) {
        LocalPlayer player = ((Minecraft)obj2).player;
        long l = System.nanoTime();
        int i = Long.compare(((AimBotModule)obj).stamp138, 0L);
        float f;
        if (i == 0) {
            f = 0.0F;
        } else {
            long obj3 = ((AimBotModule)obj).stamp138;
            float f2 = (float)(l - obj3) / 1.0E9F;
            f = Math.min(0.1F, f2);
        }

        ((AimBotModule)obj).stamp138 = l;
        boolean flag = ((AimBotModule)obj).enabled155;
        ((AimBotModule)obj).enabled155 = false;
        if (player != null && ((Minecraft)obj2).level != null && ((AimBotModule)obj).enabled153) {
            ((AimBotModule)obj).enabled153 = false;
            float yRot = player.getYRot();
            float f3 = ((AimBotModule)obj).ratio1018;
            float f4 = AimMath.wrapDegrees(yRot - f3);
            float xRot = player.getXRot();
            float f5 = ((AimBotModule)obj).ratio1019;
            float f6 = xRot - f5;
            Object obj4 = AimBotModule.Weapon.resolveObject589(player);
            boolean flag2 = evalCheck56(obj, obj2, player);
            if (!flag && flag2) {
                int obj5 = f != 0.0F ? (!Float.isNaN(f) && !Float.isNaN(0.0F) ? Float.compare(f, 0.0F) : -1) : 0;
                if (obj5 > 0 && (obj4 != null || player.isUsingItem())) {
                    AimStyleProfile obj6 = ((AimBotModule)obj).aimStyleProfile1;
                    double d = f4;
                    double d2 = f6;
                    double d3 = f;
                    AimStyleProfile.execStep868(obj6, d, d2, d3);
                }
            }

            if (obj4 != null && flag2) {
                int obj7 = f != 0.0F ? (!Float.isNaN(f) && !Float.isNaN(0.0F) ? Float.compare(f, 0.0F) : 1) : 0;
                if (obj7 > 0) {
                    double obj8 = l / 1.0E9;
                    double d4 = f4;
                    double d5 = f6;
                    double d6 = Math.hypot(d4, d5);
                    double d7 = f;
                    double d8 = d6 / d7;
                    int i2 = d8 != 300.0 ? (!Double.isNaN(d8) && !Double.isNaN(300.0) ? Double.compare(d8, 300.0) : -1) : 0;
                    if (i2 > 0) {
                        double obj9 = obj8 + 0.25;
                        ((AimBotModule)obj).coord37 = obj9;
                        AimTransitionGenerator.resetImpl(((AimBotModule)obj).aimTransitionGenerator1);
                    }

                    float gameTimeDeltaPartialTick = ((Minecraft)obj2).getDeltaTracker().getGameTimeDeltaPartialTick(true);
                    Vec3 eyePosition = player.getEyePosition(gameTimeDeltaPartialTick);
                    execStep884(obj, obj2, player, eyePosition, gameTimeDeltaPartialTick);
                    if (((AimBotModule)obj).state195 == null) {
                        execStep336(obj);
                        return;
                    }

                    Object obj10 = resolveObject165(obj, obj2, player, eyePosition, gameTimeDeltaPartialTick, obj4);
                    if (obj10 == null) {
                        execStep336(obj);
                        return;
                    }

                    if (((AimBotModule)obj).enabled154) {
                        float obj11 = (float)Math.exp(-f / 0.06F);
                        float f7 = 1.0F - obj11;
                        float f8 = ((AimBotModule)obj).ratio1022;
                        float f9 = ((float[])obj10)[0];
                        float f10 = ((AimBotModule)obj).ratio1020;
                        float f11 = AimMath.wrapDegrees(f9 - f10) / f;
                        float f12 = ((AimBotModule)obj).ratio1022;
                        float f13 = (f11 - f12) * f7;
                        float f14 = f8 + f13;
                        ((AimBotModule)obj).ratio1022 = f14;
                        float f15 = ((AimBotModule)obj).ratio1023;
                        float f16 = ((float[])obj10)[1];
                        float f17 = ((AimBotModule)obj).ratio1021;
                        float f18 = (f16 - f17) / f;
                        float f19 = ((AimBotModule)obj).ratio1023;
                        float f20 = (f18 - f19) * f7;
                        float f21 = f15 + f20;
                        ((AimBotModule)obj).ratio1023 = f21;
                    }

                    float obj12 = ((float[])obj10)[0];
                    ((AimBotModule)obj).ratio1020 = obj12;
                    float f22 = ((float[])obj10)[1];
                    ((AimBotModule)obj).ratio1021 = f22;
                    ((AimBotModule)obj).enabled154 = true;
                    double d9 = ((AimBotModule)obj).coord37;
                    int i3 = obj8 != d9 ? (!Double.isNaN(obj8) && !Double.isNaN(d9) ? Double.compare(obj8, d9) : 1) : 0;
                    if (i3 < 0) {
                        return;
                    }

                    float obj13 = ((float[])obj10)[0];
                    float yRot2 = player.getYRot();
                    float f23 = AimMath.wrapDegrees(obj13 - yRot2);
                    float f24 = ((float[])obj10)[1];
                    float xRot2 = player.getXRot();
                    float f25 = f24 - xRot2;
                    double d10 = MouseRotationQuantizer.gcd() * 4.0F;
                    double d11 = Math.max(1.5, d10);
                    AimTransitionGenerator aimTransitionGenerator = ((AimBotModule)obj).aimTransitionGenerator1;
                    double d12 = f23;
                    double d13 = f25;
                    double d14 = ((AimBotModule)obj).ratio1022;
                    double d15 = ((AimBotModule)obj).ratio1023;
                    double d16 = f * (0.35 + ((Integer)((AimBotModule)obj).turnSpeedSetting.getValue()).intValue() * 0.13);
                    AimStyleProfile aimStyleProfile = ((AimBotModule)obj).aimStyleProfile1;
                    float[] floats = ((AimBotModule)obj).ratioArray66;
                    AimTransitionGenerator.execStep531(aimTransitionGenerator, d12, d13, d14, d15, d16, aimStyleProfile, 1.0, d11, 720.0, floats);
                    ((AimBotModule)obj).enabled155 = true;
                    float f26 = ((AimBotModule)obj).ratioArray66[0];
                    float f27 = ((AimBotModule)obj).ratioArray66[1];
                    execStep6(obj, player, f26, f27);
                    return;
                }
            }

            ((AimBotModule)obj).state195 = null;
            execStep336(obj);
        } else {
            ((AimBotModule)obj).enabled153 = false;
        }
    }

    public static Object resolveObject336() {
        String[] obj = new String[0];
        return ClientPaths.resolvePath("aimstyle.json", obj);
    }

    public static Object resolveObject338() {
        ModuleRegistry instance = ModuleRegistry.INSTANCE;
        Class<AimBotModule> clazz = AimBotModule.class;
        AimBotModule aimBotModule = (AimBotModule)instance.getByClass(clazz);
        return aimBotModule != null && aimBotModule.isEnabled() ? aimBotModule : null;
    }

    public static double runStep256(Object obj, Object obj2, double d, double d2, double d3) {
        if (((Minecraft)obj2).level != null && ((AimBotModule)obj).state195 != null) {
            ClientLevel level = ((Minecraft)obj2).level;
            Vec3 vec3 = new Vec3(d, d2, d3);
            double d4 = d2 - 48.0;
            Vec3 vec32 = new Vec3(d, d4, d3);
            Block collider = Block.COLLIDER;
            Fluid none = Fluid.NONE;
            Object obj3 = ((AimBotModule)obj).state195;
            ClipContext clipContext = new ClipContext(vec3, vec32, collider, none, (Entity)obj3);
            BlockHitResult blockHitResult = level.clip(clipContext);
            Type type = blockHitResult.getType();
            Type block = Type.BLOCK;
            double d5;
            if (type == block) {
                d5 = blockHitResult.getLocation().y;
            } else {
                d5 = Double.longBitsToDouble(9221120237041090560L);
            }

            return d5;
        } else {
            return Double.longBitsToDouble(9221120237041090560L);
        }
    }

    public static void execStep839(Object obj) {
        AimTransitionGenerator.resetImpl(((AimBotModule)obj).aimTransitionGenerator1);
        ((AimBotModule)obj).enabled153 = false;
        ((AimBotModule)obj).enabled155 = false;
        ((AimBotModule)obj).enabled154 = false;
        ((AimBotModule)obj).ratio1025 = 0.0F;
        ((AimBotModule)obj).ratio1024 = 0.0F;
        ((AimBotModule)obj).ratio1023 = 0.0F;
        ((AimBotModule)obj).ratio1022 = 0.0F;
        ((AimBotModule)obj).stamp138 = 0L;
    }

    public static void execStep6(Object obj, Object obj2, float f, float f2) {
        float obj3 = f;
        float f3 = f2;
        if (Float.isFinite(f) && Float.isFinite(f2)) {
            float obj4 = MouseRotationQuantizer.gcd();
            int i = obj4 != 0.0F ? (!Float.isNaN(obj4) && !Float.isNaN(0.0F) ? Float.compare(obj4, 0.0F) : -1) : 0;
            if (i > 0) {
                float obj5 = ((AimBotModule)obj).ratio1024;
                float f4 = f / obj4;
                float f5 = obj5 + f4;
                ((AimBotModule)obj).ratio1024 = f5;
                float f6 = ((AimBotModule)obj).ratio1025;
                float f7 = f2 / obj4;
                float f8 = f6 + f7;
                ((AimBotModule)obj).ratio1025 = f8;
                int i2 = (int)((AimBotModule)obj).ratio1024;
                int i3 = (int)((AimBotModule)obj).ratio1025;
                float f9 = ((AimBotModule)obj).ratio1024;
                float f10 = i2;
                float f11 = f9 - f10;
                ((AimBotModule)obj).ratio1024 = f11;
                float f12 = ((AimBotModule)obj).ratio1025;
                float f13 = i3;
                float f14 = f12 - f13;
                ((AimBotModule)obj).ratio1025 = f14;
                obj3 = i2 * obj4;
                f3 = i3 * obj4;
            }

            int obj6 = obj3 != 0.0F ? (!Float.isNaN(obj3) && !Float.isNaN(0.0F) ? Float.compare(obj3, 0.0F) : -1) : 0;
            if (obj6 == 0) {
                int obj7 = f3 != 0.0F ? (!Float.isNaN(f3) && !Float.isNaN(0.0F) ? Float.compare(f3, 0.0F) : -1) : 0;
                if (obj7 == 0) {
                    return;
                }
            }

            double obj8 = obj3 / 0.15;
            double d = f3 / 0.15;
            ((LocalPlayer)obj2).turn(obj8, d);
        }
    }

    public static boolean evalCheck56(Object obj, Object obj2, Object obj3) {
        return ((Minecraft)obj2).gui.screen() == null
            && ((Minecraft)obj2).isWindowActive()
            && !((Minecraft)obj2).isPaused()
            && ((LocalPlayer)obj3).isAlive()
            && !((LocalPlayer)obj3).isSpectator()
            && ((Minecraft)obj2).getCameraEntity() == obj3;
    }

    public static Object resolveObject165(Object obj, Object obj2, Object obj3, Object obj4, float f, Object obj5) {
        Object obj6 = obj;
        float f2 = f;
        Object obj7 = obj5;
        Map map = ((AimBotModule)obj).table66;
        Integer id = ((LivingEntity)((AimBotModule)obj).state195).getId();
        Object obj8 = map.get(id);
        TargetMotionHistory targetMotionHistory = (TargetMotionHistory)obj8;
        double d = -0.1;
        Vec3 vec = ((Vec3)obj4).add(0.0, d, 0.0);
        Vec3 zero = Vec3.ZERO;
        if (AimBotModule.Weapon.inheritsMotionImpl(obj5)) {
            Vec3 knownMovement = ((LocalPlayer)obj3).getKnownMovement();
            double x = knownMovement.x;
            boolean flag = ((LocalPlayer)obj3).onGround();
            double d2;
            if (flag) {
                d2 = 0.0;
            } else {
                d2 = knownMovement.y;
            }

            double z = knownMovement.z;
            zero = new Vec3(x, d2, z);
        }

        Vec3 position = ((LivingEntity)((AimBotModule)obj).state195).getPosition(f);
        double d3 = calcScalar120(obj2, obj3);
        double d4 = 1.0 + d3;
        double d5 = ((LivingEntity)((AimBotModule)obj).state195).getBbHeight() * 0.55;
        double d6 = 0.0;
        BallisticAimSolver.Solution solution = null;
        TargetMotionHistory.GroundProbe groundProbe = resolveGroundProbe((AimBotModule)obj, (Minecraft)obj2);

        for (int i = 0; i < 6; i++) {
            Object obj9;
            if (targetMotionHistory == null) {
                obj9 = new double[3];
                double x2 = position.x;
                ((double[])obj9)[0] = x2;
                double y = position.y;
                ((double[])obj9)[1] = y;
                double z2 = position.z;
                ((double[])obj9)[2] = z2;
            } else {
                double x3 = position.x;
                double y2 = position.y;
                double z3 = position.z;
                boolean flag2 = ((LivingEntity)((AimBotModule)obj6).state195).onGround();
                double d7 = (float)((AimBotModule)obj6).stamp137 + f2;
                double d8 = d4 + d6;
                double x4 = vec.x;
                double z4 = vec.z;
                obj9 = TargetMotionHistory.predictImpl(targetMotionHistory, x3, y2, z3, flag2, d7, d8, x4, z4, 1.0, groundProbe);
            }

            double obj10 = ((double[])obj9)[0];
            double x5 = vec.x;
            double d9 = obj10 - x5;
            double d10 = ((double[])obj9)[1] + d5;
            double y3 = vec.y;
            double d11 = d10 - y3;
            double d12 = ((double[])obj9)[2];
            double z5 = vec.z;
            double d13 = d12 - z5;
            double speedResult = AimBotModule.Weapon.speedImpl(obj7);
            double x6 = zero.x;
            double y4 = zero.y;
            double z6 = zero.z;
            BallisticAimSolver.Solution solution2 = BallisticAimSolver.resolveSolution(d9, d11, d13, speedResult, x6, y4, z6, 0.99, 0.05);
            if (solution2 == null) {
                return null;
            }

            boolean obj12;
            label61: {
                if (solution != null) {
                    double obj11 = Math.abs(BallisticAimSolver.Solution.ticksImpl(solution2) - d6);
                    int i2 = obj11 != 0.05 ? (!Double.isNaN(obj11) && !Double.isNaN(0.05) ? Double.compare(obj11, 0.05) : 1) : 0;
                    if (i2 < 0) {
                        obj12 = true;
                        break label61;
                    }
                }

                obj12 = false;
            }

            solution = solution2;
            d6 = BallisticAimSolver.Solution.ticksImpl(solution2);
            if (obj12) {
                break;
            }
        }

        if (solution != null && Float.isFinite(BallisticAimSolver.Solution.yawImpl(solution)) && Float.isFinite(BallisticAimSolver.Solution.pitchImpl(solution))) {
            float[] obj13 = new float[2];
            float yawResult = BallisticAimSolver.Solution.yawImpl(solution);
            obj13[0] = yawResult;
            float f3 = -90.0F;
            float pitchResult = BallisticAimSolver.Solution.pitchImpl(solution);
            float f4 = Math.min(90.0F, pitchResult);
            float f5 = Math.max(f3, f4);
            obj13[1] = f5;
            return obj13;
        } else {
            return null;
        }
    }

    public static void execStep336(Object obj) {
        if (((AimBotModule)obj).enabled154 || AimTransitionGenerator.movingImpl(((AimBotModule)obj).aimTransitionGenerator1)) {
            AimTransitionGenerator.resetImpl(((AimBotModule)obj).aimTransitionGenerator1);
        }

        ((AimBotModule)obj).enabled154 = false;
        ((AimBotModule)obj).ratio1023 = 0.0F;
        ((AimBotModule)obj).ratio1022 = 0.0F;
    }

    public static void execStep884(Object obj, Object obj2, Object obj3, Object obj4, float f) {
        Object obj5 = obj;
        Object obj6 = obj3;
        Object obj7 = obj4;
        float f2 = f;
        if (((AimBotModule)obj).state195 != null) {
            Object obj8 = ((AimBotModule)obj).state195;
            Object fovValue = ((AimBotModule)obj).fovSetting.getValue();
            double d = ((Integer)fovValue).intValue() * 0.75 + 15.0;
            if (evalCheck86(obj, obj3, obj8, obj4, f, d)) {
                return;
            }
        }

        LivingEntity obj9 = null;
        double maxValue = Double.MAX_VALUE;
        Object distanceValue = ((AimBotModule)obj).distanceSetting.getValue();
        double d2 = ((Integer)distanceValue).intValue();
        ClientLevel level = ((Minecraft)obj2).level;
        Class<LivingEntity> clazz = LivingEntity.class;
        AABB box = ((LocalPlayer)obj3).getBoundingBox().inflate(d2);

        for (Object obj10 : level.getEntitiesOfClass(clazz, box)) {
            LivingEntity obj11 = (LivingEntity)obj10;
            Object fovValue2 = ((AimBotModule)obj5).fovSetting.getValue();
            double d3 = ((Integer)fovValue2).intValue() / 2.0;
            if (evalCheck86(obj5, obj6, obj11, obj7, f2, d3)) {
                double obj12 = calcScalar116(obj6, obj7, obj11, f2);
                int i = obj12 != maxValue ? (!Double.isNaN(obj12) && !Double.isNaN(maxValue) ? Double.compare(obj12, maxValue) : 1) : 0;
                if (i < 0) {
                    maxValue = obj12;
                    obj9 = obj11;
                }
            }
        }

        Object obj13 = ((AimBotModule)obj5).state195;
        if (obj9 != obj13) {
            ((AimBotModule)obj5).state195 = obj9;
            AimTransitionGenerator.resetImpl(((AimBotModule)obj5).aimTransitionGenerator1);
            ((AimBotModule)obj5).enabled154 = false;
        }
    }

    public static boolean evalCheck86(Object obj, Object obj2, Object obj3, Object obj4, float f, double d) {
        if (obj3 != obj2 && ((LivingEntity)obj3).isAlive() && !((LivingEntity)obj3).isRemoved() && !((LivingEntity)obj3).isSpectator()) {
            boolean obj5 = obj3 instanceof ArmorStand;
            if (!obj5 && ((LivingEntity)obj3).isPickable()) {
                Level obj6 = ((LivingEntity)obj3).level();
                Level level2 = ((LocalPlayer)obj2).level();
                if (obj6 == level2) {
                    if (((LivingEntity)obj3).isInvisible()) {
                        Object invisibleValue = ((AimBotModule)obj).invisibleSetting.getValue();
                        if (!(Boolean)invisibleValue) {
                            return false;
                        }
                    }

                    boolean obj7 = obj3 instanceof Player;
                    if (obj7) {
                        Player obj8 = (Player)obj3;
                        Object playersValue = ((AimBotModule)obj).playersSetting.getValue();
                        if (!(Boolean)playersValue) {
                            return false;
                        }

                        FriendsManager instance = FriendsManager.INSTANCE;
                        String str = obj8.getGameProfile().name();
                        if (instance.contains(str)) {
                            return false;
                        }
                    } else {
                        boolean obj9 = obj3 instanceof Animal;
                        if (obj9) {
                            Object animalsValue = ((AimBotModule)obj).animalsSetting.getValue();
                            if (!(Boolean)animalsValue) {
                                return false;
                            }
                        } else {
                            boolean obj10 = obj3 instanceof Mob;
                            if (!obj10) {
                                return false;
                            }

                            Object mobsValue = ((AimBotModule)obj).mobsSetting.getValue();
                            if (!(Boolean)mobsValue) {
                                return false;
                            }
                        }
                    }

                    Vec3 position = ((LivingEntity)obj3).getPosition(f);
                    double d2 = ((LivingEntity)obj3).getBbHeight() * 0.82;
                    double d3 = position.add(0.0, d2, 0.0).distanceTo((Vec3)obj4);
                    Object distanceValue = ((AimBotModule)obj).distanceSetting.getValue();
                    double d4 = ((Integer)distanceValue).intValue();
                    int i = d3 != d4 ? (!Double.isNaN(d3) && !Double.isNaN(d4) ? Double.compare(d3, d4) : -1) : 0;
                    if (i > 0) {
                        return false;
                    }

                    double obj11 = calcScalar116(obj2, obj4, obj3, f);
                    int i2 = obj11 != d ? (!Double.isNaN(obj11) && !Double.isNaN(d) ? Double.compare(obj11, d) : -1) : 0;
                    // Full-circle FOV removes the angular gate, including targets behind and above/below.
                    // Keep the original angular metric and retention margin for narrower FOV values.
                    if (((AimBotModule)obj).fovSetting.getValue() < 360 && i2 > 0) {
                        return false;
                    }

                    return ((LocalPlayer)obj2).hasLineOfSight((Entity)obj3);
                }
            }
        }

        return false;
    }

    public static double calcScalar116(Object obj, Object obj2, Object obj3, float f) {
        Vec3 position = ((LivingEntity)obj3).getPosition(f);
        double d = ((LivingEntity)obj3).getBbHeight() * 0.5;
        Vec3 vec = position.add(0.0, d, 0.0).subtract((Vec3)obj2);
        double x = vec.x;
        double z = vec.z;
        double d2 = Math.max(Math.hypot(x, z), 1.0E-4);
        double d3 = -vec.x;
        double z2 = vec.z;
        float f2 = (float)Math.toDegrees(Math.atan2(d3, z2));
        float f3 = (float)(-Math.toDegrees(Math.atan2(vec.y, d2)));
        float yRot = ((LocalPlayer)obj).getYRot();
        double d4 = AimMath.wrapDegrees(f2 - yRot);
        float xRot = ((LocalPlayer)obj).getXRot();
        double d5 = f3 - xRot;
        return Math.hypot(d4, d5);
    }

    public static double calcScalar120(Object obj, Object obj2) {
        if (((Minecraft)obj).getConnection() == null) {
            return 0.0;
        }

        ClientPacketListener connection = ((Minecraft)obj).getConnection();
        UUID uuid = ((LocalPlayer)obj2).getUUID();
        PlayerInfo playerInfo = connection.getPlayerInfo(uuid);
        int i;
        if (playerInfo == null) {
            i = 0;
        } else {
            i = playerInfo.getLatency();
        }

        int obj3 = Math.min(1000, i);
        return Math.max(0, obj3) / 50.0;
    }

    public static Predicate<TargetMotionHistory> makeReturn166(AimBotModule aimBotModule) {
        return (_p0) -> AimBotModule.readValue404(aimBotModule, (TargetMotionHistory)_p0);
    }

    public static TargetMotionHistory.GroundProbe makeReturn167(AimBotModule aimBotModule, Minecraft mc) {
        return (_p0, _p1, _p2) -> AimBotModule.readValue405(aimBotModule, mc, _p0, _p1, _p2);
    }

    public static TargetMotionHistory readValue403(Integer i) {
        return lmb_tick_0(i);
    }

    public static boolean readValue404(AimBotModule aimBotModule, TargetMotionHistory targetMotionHistory) {
        return aimBotModule.lmb_tick_1(targetMotionHistory);
    }

    public static double readValue405(AimBotModule aimBotModule, Minecraft mc, double d, double d2, double d3) {
        return aimBotModule.lmb_solve_0(mc, d, d2, d3);
    }

    public record Weapon(double speed, boolean inheritsMotion) {
        @Override
        public final String toString() {
            Object instance = this;
            return (String)(buildText21((AimBotModule.Weapon)instance));
                }

        @Override
        public final int hashCode() {
            Object instance = this;
            return calcNum257((AimBotModule.Weapon)instance);
                }

        @Override
        public final boolean equals(Object obj) {
            return equalsImpl(this, obj);
        }

        public double speed() {
            return speedImpl(this);
        }

        public boolean inheritsMotion() {
            return inheritsMotionImpl(this);
        }

        private static String buildText21(AimBotModule.Weapon weapon) {
            return RecordSupport.toString(weapon, AimBotModule.Weapon.class, "speed;inheritsMotion", "1:speed\n1:inheritsMotion");
        }

        private static int calcNum257(AimBotModule.Weapon weapon) {
            return RecordSupport.hashCode(weapon, AimBotModule.Weapon.class, "speed;inheritsMotion", "1:speed\n1:inheritsMotion");
        }

        private static boolean evalCheck557(AimBotModule.Weapon weapon, Object obj) {
            return RecordSupport.equals(weapon, obj, AimBotModule.Weapon.class, "speed;inheritsMotion", "1:speed\n1:inheritsMotion");
        }

        public static boolean equalsImpl(Object instance, Object obj) {
            return evalCheck557((AimBotModule.Weapon)instance, obj);
        }

        public static boolean inheritsMotionImpl(Object instance) {
            return ((AimBotModule.Weapon)instance).inheritsMotion;
        }

        public static double speedImpl(Object instance) {
            return ((AimBotModule.Weapon)instance).speed;
        }

        public static Object resolveObject589(Object obj) {
            Object obj2 = obj;
            if (((LocalPlayer)obj).isUsingItem()) {
                boolean obj3 = ((LocalPlayer)obj).getUseItem().getItem() instanceof BowItem;
                if (obj3) {
                    float powerForTime = BowItem.getPowerForTime(((LocalPlayer)obj).getTicksUsingItem());
                    int i = powerForTime != 0.1F ? (!Float.isNaN(powerForTime) && !Float.isNaN(0.1F) ? Float.compare(powerForTime, 0.1F) : 1) : 0;
                    AimBotModule.Weapon weapon;
                    if (i < 0) {
                        weapon = null;
                    } else {
                        double obj4 = powerForTime * 3.0;
                        weapon = new AimBotModule.Weapon(obj4, true);
                    }

                    return weapon;
                }
            }

            if (((LocalPlayer)obj).isUsingItem()) {
                return null;
            }

            InteractionHand[] obj5 = InteractionHand.values();
            int length = Array.getLength(obj5);

            for (int i2 = 0; i2 < length; i2++) {
                Object obj6 = obj5[i2];
                ItemStack itemInHand = ((LocalPlayer)obj2).getItemInHand((InteractionHand)obj6);
                boolean flag = itemInHand.getItem() instanceof CrossbowItem;
                if (flag && CrossbowItem.isCharged(itemInHand)) {
                    DataComponentType chargedProjectiles = DataComponents.CHARGED_PROJECTILES;
                    ChargedProjectiles empty = ChargedProjectiles.EMPTY;
                    Object orDefault = itemInHand.getOrDefault(chargedProjectiles, empty);
                    ChargedProjectiles chargedProjectiles2 = (ChargedProjectiles)orDefault;
                    Item fireworkRocket = Items.FIREWORK_ROCKET;
                    boolean flag2 = chargedProjectiles2.contains(fireworkRocket);
                    AimBotModule.Weapon weapon2;
                    if (flag2) {
                        weapon2 = null;
                    } else {
                        weapon2 = new AimBotModule.Weapon(3.15, false);
                    }

                    return weapon2;
                }
            }

            return null;

        }
    }
}
