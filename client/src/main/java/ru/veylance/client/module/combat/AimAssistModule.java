package ru.veylance.client.module.combat;
import ru.veylance.client.util.AimAssistCurveGenerator;
import ru.veylance.client.module.combat.killaura.AimMath;
import ru.veylance.client.module.combat.killaura.AttackAuraModule;
import ru.veylance.client.module.combat.killaura.AuraRotationController;
import ru.veylance.client.module.BooleanSetting;
import ru.veylance.client.module.ChoiceSetting;
import ru.veylance.client.module.ClientModule;
import ru.veylance.client.util.FriendsManager;
import ru.veylance.client.module.ModuleCategory;
import ru.veylance.client.module.ModuleRegistry;
import ru.veylance.client.module.combat.killaura.MouseRotationQuantizer;
import ru.veylance.client.module.MultiSelectSetting;
import ru.veylance.client.module.SliderSetting;

import java.util.List;
import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class AimAssistModule extends ClientModule {
    private final ChoiceSetting modeSetting;
    private final SliderSetting speedSetting;
    private final SliderSetting distanceSetting;
    private final BooleanSetting playersSetting;
    private final BooleanSetting mobsSetting;
    private final BooleanSetting animalsSetting;
    private final BooleanSetting invisibleSetting;
    private final MultiSelectSetting targetsSetting;
    private final BooleanSetting aimPitchSetting;
    private final BooleanSetting onlyWhileClickingSetting;
    private final BooleanSetting onlyWithWeaponSetting;
    private final BooleanSetting ignoreFriendsSetting;
    private final AimAssistCurveGenerator aimAssistCurveGenerator1;
    private final float[] ratioArray65;
    private Object state194;
    private float ratio1010;
    private float ratio1011;
    private float ratio1012;
    private float ratio1013;
    private float ratio1014;
    private float ratio1015;
    private float ratio1016;
    private float ratio1017;
    private boolean enabled151;
    private boolean enabled152;
    private long stamp135;

    public AimAssistModule() {
        super("aimassist", "Aim Assist", ModuleCategory.COMBAT, "hud-sword", 0.0F, false);
        List list = List.of("Normal", "Bypass");
        this.modeSetting = (ChoiceSetting)this.addSetting(new ChoiceSetting("mode", "Mode", list, "Bypass"));
        this.speedSetting = (SliderSetting)this.addSetting(new SliderSetting("speed", "Speed", 1, 100, 1, 60, "%"));
        this.distanceSetting = (SliderSetting)this.addSetting(new SliderSetting("range", "Distance", 20, 80, 1, 45, "blocks", 10));
        this.playersSetting = new BooleanSetting("players", "Players", true);
        this.mobsSetting = new BooleanSetting("mobs", "Mobs", false);
        this.animalsSetting = new BooleanSetting("animals", "Animals", false);
        this.invisibleSetting = new BooleanSetting("invisible", "Invisible", false);
        BooleanSetting playersSetting = this.playersSetting;
        BooleanSetting mobsSetting = this.mobsSetting;
        BooleanSetting animalsSetting = this.animalsSetting;
        BooleanSetting invisibleSetting = this.invisibleSetting;
        List list2 = List.of(playersSetting, mobsSetting, animalsSetting, invisibleSetting);
        this.targetsSetting = (MultiSelectSetting)this.addSetting(new MultiSelectSetting("targets", "Targets", list2));
        this.aimPitchSetting = (BooleanSetting)this.addSetting(new BooleanSetting("vertical", "Aim Pitch", true));
        this.onlyWhileClickingSetting = (BooleanSetting)this.addSetting(new BooleanSetting("onlyclick", "Only while clicking", false));
        this.onlyWithWeaponSetting = (BooleanSetting)this.addSetting(new BooleanSetting("weapononly", "Only with weapon", false));
        this.ignoreFriendsSetting = (BooleanSetting)this.addSetting(new BooleanSetting("friends", "Ignore friends", true));
        Random random = new Random();
        this.aimAssistCurveGenerator1 = new AimAssistCurveGenerator(random);
        this.ratioArray65 = new float[2];
    }

    public static LivingEntity resolveLivingEntity2() {
        Object obj = resolveObject552();
        Object obj2;
        if (obj == null) {
            obj2 = null;
        } else {
            obj2 = ((AimAssistModule)obj).state194;
        }

        return (LivingEntity)(obj2 != null && ((LivingEntity)obj2).isAlive() && !((LivingEntity)obj2).isRemoved() ? obj2 : null);
        }

    @Override
    protected void onDisable() {
        onDisableImpl(this);
    }

    public static void update28(Minecraft var0_arg) {
        Object obj = var0_arg;
        Object obj2 = resolveObject552();
        if (obj2 != null && ((Minecraft)obj).player != null) {
            float yRot = ((Minecraft)obj).player.getYRot();
            ((AimAssistModule)obj2).ratio1010 = yRot;
            float xRot = ((Minecraft)obj).player.getXRot();
            ((AimAssistModule)obj2).ratio1011 = xRot;
            ((AimAssistModule)obj2).enabled151 = true;
        }
        }

    public static void update27(Minecraft var0_arg) {
        Object obj = var0_arg;
        Object obj2 = resolveObject552();
        if (obj2 != null) {
            execStep433(obj2, obj);
        }
        }

    public static void onDisableImpl(Object instance) {
        ((AimAssistModule)instance).state194 = null;
        execStep278(instance);
    }

    public static void execStep278(Object obj) {
        ((AimAssistModule)obj).enabled152 = false;
        ((AimAssistModule)obj).ratio1017 = 0.0F;
        ((AimAssistModule)obj).ratio1016 = 0.0F;
        ((AimAssistModule)obj).ratio1015 = 0.0F;
        ((AimAssistModule)obj).ratio1014 = 0.0F;
        ((AimAssistModule)obj).stamp135 = 0L;
    }

    public static void execStep433(Object obj, Object obj2) {
        LocalPlayer player = ((Minecraft)obj2).player;
        if (player != null && ((Minecraft)obj2).level != null) {
            float gameTimeDeltaPartialTick = ((Minecraft)obj2).getDeltaTracker().getGameTimeDeltaPartialTick(true);
            Vec3 eyePosition = player.getEyePosition(gameTimeDeltaPartialTick);
            execStep499(obj, obj2, player, eyePosition, gameTimeDeltaPartialTick);
            long l = System.nanoTime();
            int i = Long.compare(((AimAssistModule)obj).stamp135, 0L);
            float f;
            if (i == 0) {
                f = 0.0F;
            } else {
                long obj3 = ((AimAssistModule)obj).stamp135;
                float f2 = (float)(l - obj3) / 1.0E9F;
                f = Math.min(0.1F, f2);
            }

            ((AimAssistModule)obj).stamp135 = l;
            if (((AimAssistModule)obj).enabled151) {
                ((AimAssistModule)obj).enabled151 = false;
                float yRot = player.getYRot();
                float f3 = ((AimAssistModule)obj).ratio1010;
                float f4 = yRot - f3;
                float xRot = player.getXRot();
                float f5 = ((AimAssistModule)obj).ratio1011;
                float f6 = xRot - f5;
                boolean down = ((Minecraft)obj2).options.keyAttack.isDown();
                if (evalCheck10(obj, obj2, player, down)) {
                    int obj4 = f != 0.0F ? (!Float.isNaN(f) && !Float.isNaN(0.0F) ? Float.compare(f, 0.0F) : 1) : 0;
                    if (obj4 > 0) {
                        Object obj5 = resolveObject260(((AimAssistModule)obj).state194, gameTimeDeltaPartialTick);
                        Object obj6 = resolveObject188(eyePosition, obj5);
                        if (((AimAssistModule)obj).enabled152) {
                            float obj7 = (float)Math.exp(-f / 0.05F);
                            float f7 = 1.0F - obj7;
                            float f8 = ((AimAssistModule)obj).ratio1014;
                            float f9 = ((float[])obj6)[0];
                            float f10 = ((AimAssistModule)obj).ratio1012;
                            float f11 = AimMath.wrapDegrees(f9 - f10) / f;
                            float f12 = ((AimAssistModule)obj).ratio1014;
                            float f13 = (f11 - f12) * f7;
                            float f14 = f8 + f13;
                            ((AimAssistModule)obj).ratio1014 = f14;
                            float f15 = ((AimAssistModule)obj).ratio1015;
                            float f16 = ((float[])obj6)[1];
                            float f17 = ((AimAssistModule)obj).ratio1013;
                            float f18 = (f16 - f17) / f;
                            float f19 = ((AimAssistModule)obj).ratio1015;
                            float f20 = (f18 - f19) * f7;
                            float f21 = f15 + f20;
                            ((AimAssistModule)obj).ratio1015 = f21;
                        }

                        float obj8 = ((float[])obj6)[0];
                        ((AimAssistModule)obj).ratio1012 = obj8;
                        float f22 = ((float[])obj6)[1];
                        ((AimAssistModule)obj).ratio1013 = f22;
                        ((AimAssistModule)obj).enabled152 = true;
                        float yRot2 = player.getYRot();
                        float xRot2 = player.getXRot();
                        Vec3 vec = Vec3.directionFromRotation(xRot2, yRot2);
                        if (!((AABB)obj5).contains(eyePosition)) {
                            Object distanceValue = ((AimAssistModule)obj).distanceSetting.getValue();
                            double d = ((Integer)distanceValue).intValue() / 10.0;
                            Vec3 vec2 = vec.scale(d);
                            Vec3 vec4 = eyePosition.add(vec2);
                            if (!((AABB)obj5).clip(eyePosition, vec4).isPresent()) {
                                Object speedValue = ((AimAssistModule)obj).speedSetting.getValue();
                                float f23 = ((Integer)speedValue).intValue() * 4.0F;
                                float f24 = 5.0F + f23;
                                Object modeValue = ((AimAssistModule)obj).modeSetting.getValue();
                                if ("Normal".equals(modeValue)) {
                                    Vec3 obj9 = AuraRotationController.resolveVec34(eyePosition, (AABB)obj5, yRot2, xRot2);
                                    Object obj10 = resolveObject577(eyePosition, obj9);
                                    AimAssistCurveGenerator aimAssistCurveGenerator = ((AimAssistModule)obj).aimAssistCurveGenerator1;
                                    float f25 = AimMath.wrapDegrees(((float[])obj10)[0] - yRot2);
                                    float f26 = ((float[])obj10)[1] - xRot2;
                                    Object aimPitchValue = ((AimAssistModule)obj).aimPitchSetting.getValue();
                                    boolean flag = (Boolean)aimPitchValue;
                                    float[] floats = ((AimAssistModule)obj).ratioArray65;
                                    AimAssistCurveGenerator.normalImpl(aimAssistCurveGenerator, f25, f26, f, f24, flag, floats);
                                } else {
                                    double minX = ((AABB)obj5).minX;
                                    double maxX = ((AABB)obj5).maxX;
                                    double minX2 = ((AABB)obj5).minX;
                                    double d2 = maxX - minX2;
                                    double d3 = AimAssistCurveGenerator.runStep199(((AimAssistModule)obj).aimAssistCurveGenerator1);
                                    double d4 = d2 * d3;
                                    double d5 = minX + d4;
                                    double minY = ((AABB)obj5).minY;
                                    double maxY = ((AABB)obj5).maxY;
                                    double minY2 = ((AABB)obj5).minY;
                                    double d6 = maxY - minY2;
                                    double d7 = AimAssistCurveGenerator.runStep356(((AimAssistModule)obj).aimAssistCurveGenerator1);
                                    double d8 = d6 * d7;
                                    double d9 = minY + d8;
                                    double minZ = ((AABB)obj5).minZ;
                                    double maxZ = ((AABB)obj5).maxZ;
                                    double minZ2 = ((AABB)obj5).minZ;
                                    double d10 = maxZ - minZ2;
                                    double d11 = AimAssistCurveGenerator.runStep199(((AimAssistModule)obj).aimAssistCurveGenerator1);
                                    double d12 = d10 * d11;
                                    double d13 = minZ + d12;
                                    Vec3 vec3 = new Vec3(d5, d9, d13);
                                    Object obj11 = resolveObject577(eyePosition, vec3);
                                    AimAssistCurveGenerator aimAssistCurveGenerator2 = ((AimAssistModule)obj).aimAssistCurveGenerator1;
                                    float f27 = AimMath.wrapDegrees(((float[])obj11)[0] - yRot2);
                                    float f28 = ((float[])obj11)[1] - xRot2;
                                    float f29 = ((float[])obj6)[2];
                                    float f30 = ((float[])obj6)[3];
                                    float f31 = ((AimAssistModule)obj).ratio1014;
                                    float f32 = ((AimAssistModule)obj).ratio1015;
                                    Object aimPitchValue2 = ((AimAssistModule)obj).aimPitchSetting.getValue();
                                    boolean flag2 = (Boolean)aimPitchValue2;
                                    float[] floats2 = ((AimAssistModule)obj).ratioArray65;
                                    AimAssistCurveGenerator.execStep315(
                                        aimAssistCurveGenerator2, f27, f28, f29, f30, f31, f32, f4, f6, f, f24, flag2, floats2
                                    );
                                }

                                float obj12 = f24 * f;
                                double d14 = ((AimAssistModule)obj).ratioArray65[0];
                                double d15 = ((AimAssistModule)obj).ratioArray65[1];
                                float f33 = (float)Math.hypot(d14, d15);
                                int i2 = f33 != obj12 ? (!Float.isNaN(f33) && !Float.isNaN(obj12) ? Float.compare(f33, obj12) : -1) : 0;
                                if (i2 > 0) {
                                    int obj13 = f33 != 0.0F ? (!Float.isNaN(f33) && !Float.isNaN(0.0F) ? Float.compare(f33, 0.0F) : -1) : 0;
                                    if (obj13 > 0) {
                                        float[] obj14 = ((AimAssistModule)obj).ratioArray65;
                                        float f34 = obj14[0];
                                        float f35 = obj12 / f33;
                                        float f36 = f34 * f35;
                                        obj14[0] = f36;
                                        float[] floats3 = ((AimAssistModule)obj).ratioArray65;
                                        float f37 = floats3[1];
                                        float f38 = obj12 / f33;
                                        float f39 = f37 * f38;
                                        floats3[1] = f39;
                                    }
                                }

                                float obj15 = ((AimAssistModule)obj).ratioArray65[0];
                                float f40 = ((AimAssistModule)obj).ratioArray65[1];
                                execStep254(obj, player, obj15, f40);
                                return;
                            }
                        }

                        ((AimAssistModule)obj).ratio1017 = 0.0F;
                        ((AimAssistModule)obj).ratio1016 = 0.0F;
                        return;
                    }
                }

                execStep278(obj);
                ((AimAssistModule)obj).stamp135 = l;
            }
        } else {
            ((AimAssistModule)obj).state194 = null;
            ((AimAssistModule)obj).enabled151 = false;
            execStep278(obj);
        }
    }

    public static Object resolveObject552() {
        ModuleRegistry instance = ModuleRegistry.INSTANCE;
        Class<AimAssistModule> clazz = AimAssistModule.class;
        AimAssistModule aimAssistModule = (AimAssistModule)instance.getByClass(clazz);
        return aimAssistModule != null && aimAssistModule.isEnabled() ? aimAssistModule : null;
    }

    public static boolean evalCheck10(Object obj, Object obj2, Object obj3, boolean flag) {
        boolean obj4 = flag;
        if (((AimAssistModule)obj).state194 != null
            && ((LivingEntity)((AimAssistModule)obj).state194).isAlive()
            && !((LivingEntity)((AimAssistModule)obj).state194).isRemoved()
            && ((Minecraft)obj2).level != null
            && ((Minecraft)obj2).gui.screen() == null
            && ((Minecraft)obj2).isWindowActive()
            && !((Minecraft)obj2).isPaused()
            && ((LocalPlayer)obj3).isAlive()
            && !((LocalPlayer)obj3).isSpectator()
            && ((Minecraft)obj2).getCameraEntity() == obj3) {
            ModuleRegistry instance = ModuleRegistry.INSTANCE;
            Class<AttackAuraModule> clazz = AttackAuraModule.class;
            AttackAuraModule attackAuraModule = (AttackAuraModule)instance.getByClass(clazz);
            if (attackAuraModule != null && attackAuraModule.isEnabled() && AttackAuraModule.resolveObject236(attackAuraModule) != null) {
                return false;
            }

            if (AimBotModule.check66()) {
                return false;
            }

            Object onlyWhileClickingValue = ((AimAssistModule)obj).onlyWhileClickingSetting.getValue();
            if ((Boolean)onlyWhileClickingValue && !obj4) {
                return false;
            }

            Object onlyWithWeaponValue = ((AimAssistModule)obj).onlyWithWeaponSetting.getValue();
            return !(Boolean)onlyWithWeaponValue || evalCheck33(((LocalPlayer)obj3).getMainHandItem());
        } else {
            return false;
        }
    }

    public static Object resolveObject188(Object obj, Object obj2) {
        double x = ((Vec3)obj).x;
        double y = ((Vec3)obj).y;
        double z = ((Vec3)obj).z;
        double minX = ((AABB)obj2).minX;
        double minY = ((AABB)obj2).minY;
        double minZ = ((AABB)obj2).minZ;
        double maxX = ((AABB)obj2).maxX;
        double maxY = ((AABB)obj2).maxY;
        double maxZ = ((AABB)obj2).maxZ;
        return AimMath.compute168(x, y, z, minX, minY, minZ, maxX, maxY, maxZ);
    }

    public static void execStep254(Object obj, Object obj2, float f, float f2) {
        float obj3 = f;
        float f3 = f2;
        float f4 = MouseRotationQuantizer.gcd();
        if (Float.isFinite(f) && Float.isFinite(f2)) {
            int obj4 = f4 != 0.0F ? (!Float.isNaN(f4) && !Float.isNaN(0.0F) ? Float.compare(f4, 0.0F) : -1) : 0;
            if (obj4 > 0) {
                float obj5 = ((AimAssistModule)obj).ratio1016;
                float f5 = f / f4;
                float f6 = obj5 + f5;
                ((AimAssistModule)obj).ratio1016 = f6;
                float f7 = ((AimAssistModule)obj).ratio1017;
                float f8 = f2 / f4;
                float f9 = f7 + f8;
                ((AimAssistModule)obj).ratio1017 = f9;
                int i = (int)((AimAssistModule)obj).ratio1016;
                int i2 = (int)((AimAssistModule)obj).ratio1017;
                float f10 = ((AimAssistModule)obj).ratio1016;
                float f11 = i;
                float f12 = f10 - f11;
                ((AimAssistModule)obj).ratio1016 = f12;
                float f13 = ((AimAssistModule)obj).ratio1017;
                float f14 = i2;
                float f15 = f13 - f14;
                ((AimAssistModule)obj).ratio1017 = f15;
                obj3 = i * f4;
                f3 = i2 * f4;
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

    public static Object resolveObject260(Object obj, float f) {
        AABB boundingBox = ((LivingEntity)obj).getBoundingBox();
        Vec3 position = ((LivingEntity)obj).getPosition(f);
        Vec3 vec = ((LivingEntity)obj).position();
        Vec3 vec2 = position.subtract(vec);
        return boundingBox.move(vec2);
    }

    public static void execStep499(Object obj, Object obj2, Object obj3, Object obj4, float f) {
        Object obj5 = obj;
        Object obj6 = obj3;
        Object obj7 = obj4;
        float f2 = f;
        if (((AimAssistModule)obj).state194 != null) {
            Object obj8 = ((AimAssistModule)obj).state194;
            Object obj9 = resolveObject260(((AimAssistModule)obj).state194, f);
            if (evalCheck286(obj, obj3, obj8, obj4, obj9)) {
                return;
            }
        }

        LivingEntity obj10 = null;
        float maxValue = Float.MAX_VALUE;
        Object distanceValue = ((AimAssistModule)obj).distanceSetting.getValue();
        double d = ((Integer)distanceValue).intValue() / 10.0;
        ClientLevel level = ((Minecraft)obj2).level;
        Class<LivingEntity> clazz = LivingEntity.class;
        AABB boundingBox = ((LocalPlayer)obj3).getBoundingBox();
        double d2 = d + 1.0;
        AABB box = boundingBox.inflate(d2);

        for (Object obj11 : level.getEntitiesOfClass(clazz, box)) {
            LivingEntity obj12 = (LivingEntity)obj11;
            Object obj13 = resolveObject260(obj12, f2);
            if (evalCheck286(obj5, obj6, obj12, obj7, obj13)) {
                float obj14 = calcScalar88(obj6, obj13, obj7);
                int i = obj14 != maxValue ? (!Float.isNaN(obj14) && !Float.isNaN(maxValue) ? Float.compare(obj14, maxValue) : 1) : 0;
                if (i < 0) {
                    maxValue = obj14;
                    obj10 = obj12;
                }
            }
        }

        Object obj15 = ((AimAssistModule)obj5).state194;
        if (obj10 != obj15) {
            ((AimAssistModule)obj5).state194 = obj10;
            AimAssistCurveGenerator.execStep913(((AimAssistModule)obj5).aimAssistCurveGenerator1);
            execStep278(obj5);
        }
    }

    public static Object resolveObject577(Object obj, Object obj2) {
        double x = ((Vec3)obj2).x;
        double x2 = ((Vec3)obj).x;
        double d = x - x2;
        double y = ((Vec3)obj2).y;
        double y2 = ((Vec3)obj).y;
        double d2 = y - y2;
        double z = ((Vec3)obj2).z;
        double z2 = ((Vec3)obj).z;
        double d3 = z - z2;
        double d4 = Math.max(Math.hypot(d, d3), 1.0E-4);
        float[] floats = new float[2];
        float f = (float)Math.toDegrees(Math.atan2(d3, d)) - 90.0F;
        floats[0] = f;
        float f2 = (float)(-Math.toDegrees(Math.atan2(d2, d4)));
        floats[1] = f2;
        return floats;
    }

    public static boolean evalCheck33(Object obj) {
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

    public static float calcScalar88(Object obj, Object obj2, Object obj3) {
        Object obj4 = resolveObject188(obj3, obj2);
        float f = ((float[])obj4)[0];
        float yRot = ((LocalPlayer)obj).getYRot();
        double d = AimMath.wrapDegrees(f - yRot);
        float f2 = ((float[])obj4)[1];
        float xRot = ((LocalPlayer)obj).getXRot();
        double d2 = f2 - xRot;
        return (float)Math.hypot(d, d2);
    }

    public static boolean evalCheck286(Object obj, Object obj2, Object obj3, Object obj4, Object obj5) {
        if (obj3 != obj2 && ((LivingEntity)obj3).isAlive() && !((LivingEntity)obj3).isRemoved() && !((LivingEntity)obj3).isSpectator()) {
            boolean obj6 = obj3 instanceof ArmorStand;
            if (!obj6 && ((LivingEntity)obj3).isPickable()) {
                Level obj7 = ((LivingEntity)obj3).level();
                Level level2 = ((LocalPlayer)obj2).level();
                if (obj7 == level2) {
                    if (((LivingEntity)obj3).isInvisible()) {
                        Object invisibleValue = ((AimAssistModule)obj).invisibleSetting.getValue();
                        if (!(Boolean)invisibleValue) {
                            return false;
                        }
                    }

                    boolean obj8 = obj3 instanceof Player;
                    if (obj8) {
                        Player obj9 = (Player)obj3;
                        Object playersValue = ((AimAssistModule)obj).playersSetting.getValue();
                        if (!(Boolean)playersValue) {
                            return false;
                        }

                        Object ignoreFriendsValue = ((AimAssistModule)obj).ignoreFriendsSetting.getValue();
                        if ((Boolean)ignoreFriendsValue) {
                            FriendsManager instance = FriendsManager.INSTANCE;
                            String str = obj9.getGameProfile().name();
                            if (instance.contains(str)) {
                                return false;
                            }
                        }
                    } else {
                        boolean obj10 = obj3 instanceof Animal;
                        if (obj10) {
                            Object animalsValue = ((AimAssistModule)obj).animalsSetting.getValue();
                            if (!(Boolean)animalsValue) {
                                return false;
                            }
                        } else {
                            boolean obj11 = obj3 instanceof Mob;
                            if (!obj11) {
                                return false;
                            }

                            Object mobsValue = ((AimAssistModule)obj).mobsSetting.getValue();
                            if (!(Boolean)mobsValue) {
                                return false;
                            }
                        }
                    }

                    Object distanceValue = ((AimAssistModule)obj).distanceSetting.getValue();
                    double d = ((Integer)distanceValue).intValue() / 10.0;
                    double d2 = ((float[])resolveObject188(obj4, obj5))[4];
                    int i = d2 != d ? (!Double.isNaN(d2) && !Double.isNaN(d) ? Double.compare(d2, d) : 1) : 0;
                    return i <= 0 && ((LocalPlayer)obj2).hasLineOfSight((Entity)obj3);
                }
            }
        }

        return false;
    }
}
