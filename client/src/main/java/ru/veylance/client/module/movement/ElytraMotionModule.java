package ru.veylance.client.module.movement;
import ru.veylance.client.module.combat.killaura.AttackAuraModule;
import ru.veylance.client.module.ClientModule;
import ru.veylance.client.util.FriendsManager;
import ru.veylance.client.module.ModuleCategory;
import ru.veylance.client.module.ModuleRegistry;
import ru.veylance.client.module.SliderSetting;

import java.util.Comparator;
import java.util.function.Predicate;
import java.util.function.ToDoubleFunction;
import java.util.stream.Stream;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class ElytraMotionModule extends ClientModule {
    private final SliderSetting distanceSetting;
    private Object state476;
    private Object state477;
    private Object state478;
    private Object state479;
    private double coord215;
    private boolean enabled343;

    public ElytraMotionModule() {
        super("elytramotion", "ElytraMotion", ModuleCategory.MOVEMENT, "hud-boot", 0.0F, false);
        this.distanceSetting = (SliderSetting)this.addSetting(new SliderSetting("distance", "Distance", 10, 60, 1, 30, "blocks", 10));
    }

    public static ElytraMotionModule active() {
        return (ElytraMotionModule)activeImpl();
    }

    public boolean check217() {
        return runStep338(this);
    }

    @Override
    protected void onDisable() {
        onDisableImpl(this);
    }

    @Override
    public void tick(Minecraft mc) {
        tickImpl(this, mc);
    }

    public void release() {
        releaseImpl(this);
    }

    public void apply17(Vec3 var1_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        if (runStep338(obj)) {
            ((ElytraMotionModule)obj).state479 = obj2;
        }
        }

    public void push(Vec3 var1_arg) {
        Object instance = this;
        Object obj = var1_arg;
        if (runStep338(instance)) {
            Vec3 obj2 = ((Vec3)((ElytraMotionModule)instance).state479).add((Vec3)obj);
            ((ElytraMotionModule)instance).state479 = obj2;
        }
        }

    private static double lmb_target_1(LocalPlayer var0_arg, AbstractClientPlayer var1_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        return runStep341(obj, obj2);
        }

    private static boolean lmb_target_0(LocalPlayer var0_arg, double d, AbstractClientPlayer var3_arg) {
        Object obj = var0_arg;
        Object obj2 = var3_arg;
        if (obj2 == obj) {
            return false;
        }

        if (!((AbstractClientPlayer)obj2).isAlive()) {
            return false;
        }

        if (((AbstractClientPlayer)obj2).isSpectator()) {
            return false;
        }

        FriendsManager instance = FriendsManager.INSTANCE;
        String str = ((AbstractClientPlayer)obj2).getGameProfile().name();
        if (instance.contains(str)) {
            return false;
        }

        double obj3 = runStep341(obj, obj2);
        int i = obj3 != d ? (!Double.isNaN(obj3) && !Double.isNaN(d) ? Double.compare(obj3, d) : 1) : 0;
        return i <= 0;
        }

    private static Predicate<AbstractClientPlayer> resolvePredicate154(LocalPlayer player, double d) {
        return makeReturn384(player, d);
    }

    private static ToDoubleFunction resolveToDoubleFunction(LocalPlayer player) {
        return makeReturn385(player);
    }

    public static Object activeImpl() {
        ModuleRegistry instance = ModuleRegistry.INSTANCE;
        ElytraMotionModule elytraMotionModule;
        if (instance == null) {
            elytraMotionModule = null;
        } else {
            ModuleRegistry instance2 = ModuleRegistry.INSTANCE;
            Class<ElytraMotionModule> clazz = ElytraMotionModule.class;
            elytraMotionModule = (ElytraMotionModule)instance2.getByClass(clazz);
        }

        return elytraMotionModule != null && elytraMotionModule.isEnabled() ? elytraMotionModule : null;
    }

    public static void onDisableImpl(Object instance) {
        releaseImpl(instance);
    }

    public static void releaseImpl(Object obj) {
        if (((ElytraMotionModule)obj).state476 != null) {
            Object obj2 = ((ElytraMotionModule)obj).state476;
            LocalPlayer player = Minecraft.getInstance().player;
            if (obj2 == player) {
                Object obj3 = ((ElytraMotionModule)obj).state476;
                Object obj4 = ((ElytraMotionModule)obj).state478;
                ((LocalPlayer)obj3).setPos((Vec3)obj4);
                Object obj5 = ((ElytraMotionModule)obj).state476;
                Object obj6 = ((ElytraMotionModule)obj).state479;
                ((LocalPlayer)obj5).setDeltaMovement((Vec3)obj6);
            }
        }

        ((ElytraMotionModule)obj).state476 = null;
        ((ElytraMotionModule)obj).state477 = null;
    }

    public static void tickImpl(Object instance, Object obj) {
        LocalPlayer player = ((Minecraft)obj).player;
        if (player == null) {
            ((ElytraMotionModule)instance).state476 = null;
        } else {
            Object distanceValue = ((ElytraMotionModule)instance).distanceSetting.getValue();
            double d = ((Integer)distanceValue).intValue() / 10.0;
            if (((ElytraMotionModule)instance).state476 != null) {
                if (((ElytraMotionModule)instance).state476 == player && player.isAlive()) {
                    boolean obj3;
                    label58: {
                        if (((ElytraMotionModule)instance).state477 != null
                            && ((LivingEntity)((ElytraMotionModule)instance).state477).isAlive()
                            && !((LivingEntity)((ElytraMotionModule)instance).state477).isRemoved()) {
                            Object obj2 = ((ElytraMotionModule)instance).state477;
                            double d2 = runStep341(player, obj2);
                            double d3 = d + 1.5;
                            int i = d2 != d3 ? (!Double.isNaN(d2) && !Double.isNaN(d3) ? Double.compare(d2, d3) : -1) : 0;
                            if (i <= 0) {
                                obj3 = false;
                                break label58;
                            }
                        }

                        obj3 = true;
                    }

                    if (obj3) {
                        releaseImpl(instance);
                        return;
                    }

                    execStep288(instance, player);
                    return;
                }

                ((ElytraMotionModule)instance).state476 = null;
                ((ElytraMotionModule)instance).state477 = null;
            } else if (player.isFallFlying() && ((Minecraft)obj).gui.screen() == null) {
                ModuleRegistry instance2 = ModuleRegistry.INSTANCE;
                Class<AirStuckModule> clazz = AirStuckModule.class;
                AirStuckModule airStuckModule = (AirStuckModule)instance2.getByClass(clazz);
                if (airStuckModule != null && airStuckModule.isEnabled()) {
                    return;
                }

                double obj4 = d + 8.0;
                Object obj5 = resolveObject717(obj, player, obj4);
                if (obj5 != null) {
                    double obj6 = runStep341(player, obj5);
                    int i2 = obj6 != d ? (!Double.isNaN(obj6) && !Double.isNaN(d) ? Double.compare(obj6, d) : -1) : 0;
                    if (i2 <= 0) {
                        ((ElytraMotionModule)instance).state477 = obj5;
                        ((ElytraMotionModule)instance).state476 = player;
                        Vec3 vec = player.position();
                        ((ElytraMotionModule)instance).state478 = vec;
                        Vec3 deltaMovement = player.getDeltaMovement();
                        ((ElytraMotionModule)instance).state479 = deltaMovement;
                        double fallDistance = player.fallDistance;
                        ((ElytraMotionModule)instance).coord215 = fallDistance;
                        boolean flag = player.onGround();
                        ((ElytraMotionModule)instance).enabled343 = flag;
                        execStep288(instance, player);
                        return;
                    }
                }

                return;
            }
        }
    }

    public static boolean runStep338(Object obj) {
        if (!((ElytraMotionModule)obj).isEnabled()) {
            return false;
        }

        if (((ElytraMotionModule)obj).state476 == null) {
            return false;
        }

        Object obj2 = ((ElytraMotionModule)obj).state476;
        LocalPlayer player = Minecraft.getInstance().player;
        return obj2 == player;
    }

    public static void execStep288(Object obj, Object obj2) {
        Object obj3 = ((ElytraMotionModule)obj).state478;
        ((LocalPlayer)obj2).setPos((Vec3)obj3);
        double x = ((Vec3)((ElytraMotionModule)obj).state478).x;
        ((LocalPlayer)obj2).xOld = x;
        ((LocalPlayer)obj2).xo = x;
        double y = ((Vec3)((ElytraMotionModule)obj).state478).y;
        ((LocalPlayer)obj2).yOld = y;
        ((LocalPlayer)obj2).yo = y;
        double z = ((Vec3)((ElytraMotionModule)obj).state478).z;
        ((LocalPlayer)obj2).zOld = z;
        ((LocalPlayer)obj2).zo = z;
        Vec3 zero = Vec3.ZERO;
        ((LocalPlayer)obj2).setDeltaMovement(zero);
        double fallDistance = ((ElytraMotionModule)obj).coord215;
        ((LocalPlayer)obj2).fallDistance = fallDistance;
        boolean flag = ((ElytraMotionModule)obj).enabled343;
        ((LocalPlayer)obj2).setOnGround(flag);
    }

    public static double runStep341(Object obj, Object obj2) {
        Vec3 eyePosition = ((LocalPlayer)obj).getEyePosition();
        AABB boundingBox = ((LivingEntity)obj2).getBoundingBox();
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

    public static Object resolveObject717(Object obj, Object obj2, double d) {
        ModuleRegistry instance = ModuleRegistry.INSTANCE;
        Class<AttackAuraModule> clazz = AttackAuraModule.class;
        AttackAuraModule attackAuraModule = (AttackAuraModule)instance.getByClass(clazz);
        if (attackAuraModule != null && attackAuraModule.isEnabled()) {
            Object obj3 = AttackAuraModule.resolveObject236(attackAuraModule);
            boolean flag = obj3 instanceof Player;
            if (flag) {
                Player obj4 = (Player)obj3;
                if (obj4.isAlive()) {
                    return obj4;
                }
            }
        }

        Stream obj5 = ((Minecraft)obj).level.players().stream();
        Predicate pred = resolvePredicate154((LocalPlayer)obj2, d);
        Stream stream2 = obj5.filter(pred);
        Comparator comparator = Comparator.comparingDouble(resolveToDoubleFunction((LocalPlayer)obj2));
        Object obj6 = stream2.min(comparator).orElse(null);
        return (LivingEntity)obj6;
    }

    public static Predicate<AbstractClientPlayer> makeReturn384(LocalPlayer player, double d) {
        return (_p0) -> ElytraMotionModule.readValue744(player, d, (AbstractClientPlayer)_p0);
    }

    public static ToDoubleFunction makeReturn385(LocalPlayer player) {
        return (_p0) -> ElytraMotionModule.readValue745(player, (AbstractClientPlayer)_p0);
    }

    public static boolean readValue744(LocalPlayer player, double d, AbstractClientPlayer abstractClientPlayer) {
        return lmb_target_0(player, d, abstractClientPlayer);
    }

    public static double readValue745(LocalPlayer player, AbstractClientPlayer abstractClientPlayer) {
        return lmb_target_1(player, abstractClientPlayer);
    }

}
