package ru.veylance.client.module.movement;
import ru.veylance.client.module.BooleanSetting;
import ru.veylance.client.module.ChoiceSetting;
import ru.veylance.client.module.ClientModule;
import ru.veylance.client.module.ModuleCategory;
import ru.veylance.client.module.ModuleRegistry;
import ru.veylance.client.module.SliderSetting;

import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Predicate;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.Holder;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;

public final class SpeedModule extends ClientModule {
    private final ChoiceSetting modeSetting;
    private final SliderSetting speedSetting;
    private final BooleanSetting strafeInAirSetting;
    private final BooleanSetting autoJumpSetting;
    private int count968;
    private int count969;
    private double coord223;
    private double coord224;
    private boolean enabled370;

    public SpeedModule() {
        super("speed", "Speed", ModuleCategory.MOVEMENT, "hud-boot", 0.0F, false);
        List list = List.of("Vanilla", "Entity");
        this.modeSetting = (ChoiceSetting)this.addSetting(new ChoiceSetting("mode", "Mode", list, "Vanilla"));
        this.speedSetting = (SliderSetting)this.addSetting(new SliderSetting("speed", "Speed", 40, 400, 5, 100, "b/s", 10));
        this.strafeInAirSetting = (BooleanSetting)this.addSetting(new BooleanSetting("strafe", "Strafe in air", true));
        this.autoJumpSetting = (BooleanSetting)this.addSetting(new BooleanSetting("autojump", "Auto jump", false));
        SliderSetting speedSetting = this.speedSetting;
        BooleanSupplier booleanSupplier = resolveBooleanSupplier42(this);
        speedSetting.setVisibility(booleanSupplier);
        BooleanSetting strafeInAirSetting = this.strafeInAirSetting;
        BooleanSupplier booleanSupplier2 = resolveBooleanSupplier10(this);
        strafeInAirSetting.setVisibility(booleanSupplier2);
        BooleanSetting autoJumpSetting = this.autoJumpSetting;
        BooleanSupplier booleanSupplier3 = resolveBooleanSupplier67(this);
        autoJumpSetting.setVisibility(booleanSupplier3);
    }

    private boolean vanilla() {
        return vanillaImpl(this);
    }

    public static SpeedModule active() {
        return (SpeedModule)activeImpl();
    }

    @Override
    public void tick(Minecraft mc) {
        tickImpl(this, mc);
    }

    public Vec3 resolveVec312(LocalPlayer var1_arg, Vec3 var2_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        Object obj3 = var2_arg;
        if (!vanillaImpl(obj)) {
            return (Vec3)(resolveObject608(obj, obj2, obj3));
        }

        if (evalCheck238(obj2) && evalCheck64(obj2)) {
            if (!((LocalPlayer)obj2).onGround()) {
                Object strafeInAirValue = ((SpeedModule)obj).strafeInAirSetting.getValue();
                if (!(Boolean)strafeInAirValue) {
                    return (Vec3)(obj3);
                }
            }

            Vec2 moveVector = ((LocalPlayer)obj2).input.getMoveVector();
            double d = Math.sqrt(moveVector.lengthSquared());
            double d2 = moveVector.x / d;
            double d3 = moveVector.y / d;
            float yRot = ((LocalPlayer)obj2).getYRot();
            float f = (float) (Math.PI / 180.0);
            float f2 = yRot * f;
            double d4 = Mth.sin(f2);
            double d5 = Mth.cos(f2);
            double d6 = d2 * d5;
            double d7 = d3 * d4;
            double d8 = d6 - d7;
            double d9 = d3 * d5;
            double d10 = d2 * d4;
            double d11 = d9 + d10;
            Object speedValue = ((SpeedModule)obj).speedSetting.getValue();
            double d12 = ((Integer)speedValue).intValue() / 10.0 / 20.0;
            Holder slowness = MobEffects.SLOWNESS;
            if (((LocalPlayer)obj2).hasEffect(slowness)) {
                Holder slowness2 = MobEffects.SLOWNESS;
                double d13 = ((LocalPlayer)obj2).getEffect(slowness2).getAmplifier() + 1;
                double d14 = 0.15 * d13;
                double d15 = 1.0 - d14;
                double d16 = Math.max(0.0, d15);
                d12 *= d16;
            }

            Vec3 deltaMovement = ((LocalPlayer)obj2).getDeltaMovement();
            double d17 = d8 * d12;
            double y = deltaMovement.y;
            double d18 = d11 * d12;
            ((LocalPlayer)obj2).setDeltaMovement(d17, y, d18);
            double d19 = d8 * d12;
            double y2 = ((Vec3)obj3).y;
            double d20 = d11 * d12;
            return (Vec3)(new Vec3(d19, y2, d20));
        } else {
            return (Vec3)(obj3);
        }
        }

    private static boolean lmb_entity_0(Entity var0_arg) {
        Object obj = var0_arg;
        return ((Entity)obj).isAlive() && !((Entity)obj).isSpectator() && ((Entity)obj).isPushable();
        }

    private static BooleanSupplier resolveBooleanSupplier42(SpeedModule speedModule) {
        return makeReturn328(speedModule);
    }

    private static BooleanSupplier resolveBooleanSupplier10(SpeedModule speedModule) {
        return makeReturn329(speedModule);
    }

    private static BooleanSupplier resolveBooleanSupplier67(SpeedModule speedModule) {
        return makeReturn330(speedModule);
    }

    private static Predicate<Entity> resolvePredicate40() {
        return ((Predicate)((_p0) -> SpeedModule.readValue640((Entity)_p0)));
    }

    public static Object activeImpl() {
        ModuleRegistry instance = ModuleRegistry.INSTANCE;
        Class<SpeedModule> clazz = SpeedModule.class;
        SpeedModule speedModule = (SpeedModule)instance.getByClass(clazz);
        return speedModule != null && speedModule.isEnabled() ? speedModule : null;
    }

    public static void tickImpl(Object instance, Object obj) {
        LocalPlayer player = ((Minecraft)obj).player;
        if (player != null && vanillaImpl(instance)) {
            Object autoJumpValue = ((SpeedModule)instance).autoJumpSetting.getValue();
            if ((Boolean)autoJumpValue && evalCheck238(player)) {
                if (player.onGround() && evalCheck64(player) && !((Minecraft)obj).options.keyJump.isDown()) {
                    player.jumpFromGround();
                }

                return;
            }
        }
    }

    public static boolean vanillaImpl(Object instance) {
        Object modeValue = ((SpeedModule)instance).modeSetting.getValue();
        return "Vanilla".equals(modeValue);
    }

    public static boolean evalCheck64(Object obj) {
        float obj2 = ((LocalPlayer)obj).input.getMoveVector().lengthSquared();
        int i = obj2 != 1.0E-4F ? (!Float.isNaN(obj2) && !Float.isNaN(1.0E-4F) ? Float.compare(obj2, 1.0E-4F) : -1) : 0;
        return i > 0;
    }

    public static boolean evalCheck238(Object obj) {
        return !((Player)obj).isShiftKeyDown()
            && !((Player)obj).isInWater()
            && !((Player)obj).isInLava()
            && !((Player)obj).onClimbable()
            && !((Player)obj).isFallFlying()
            && !((Player)obj).isPassenger()
            && !((Player)obj).isSpectator()
            && !((Player)obj).getAbilities().flying;
    }

    public static Object resolveObject608(Object obj, Object obj2, Object obj3) {
        if (evalCheck64(obj2)
            && !((LocalPlayer)obj2).isPassenger()
            && !((LocalPlayer)obj2).getAbilities().flying
            && !((LocalPlayer)obj2).isFallFlying()
            && !((LocalPlayer)obj2).onClimbable()
            && !((LocalPlayer)obj2).isUnderWater()
            && !((LocalPlayer)obj2).isInLava()) {
            if (((LocalPlayer)obj2).onGround()) {
                double y = ((LocalPlayer)obj2).getDeltaMovement().y;
                int i = y != 0.08 ? (!Double.isNaN(y) && !Double.isNaN(0.08) ? Double.compare(y, 0.08) : 1) : 0;
                if (i <= 0) {
                    ((SpeedModule)obj).enabled370 = false;
                    return obj3;
                }
            }

            double xo = ((LocalPlayer)obj2).xo;
            double x = ((LocalPlayer)obj2).getX();
            double d = xo - x;
            double yo = ((LocalPlayer)obj2).yo;
            double y2 = ((LocalPlayer)obj2).getY();
            double d2 = yo - y2;
            double zo = ((LocalPlayer)obj2).zo;
            double z = ((LocalPlayer)obj2).getZ();
            double d3 = zo - z;
            Vec3 vec3 = new Vec3(d, d2, d3);
            AABB boundingBox = ((LocalPlayer)obj2).getBoundingBox();
            AABB box = ((LocalPlayer)obj2).getBoundingBox().move(vec3);
            AABB box2 = boundingBox.minmax(box).inflate(0.2);
            int i2 = 0;
            Level level2 = ((LocalPlayer)obj2).level();
            Predicate pred = resolvePredicate40();

            for (Object obj4 : level2.getEntities((Entity)obj2, box2, pred)) {
                Entity obj5 = (Entity)obj4;
                i2++;
                byte b = 4;
                if (i2 >= b) {
                    break;
                }
            }

            if (i2 > 0) {
                ((SpeedModule)obj).count969 = i2;
                ((SpeedModule)obj).count968 = 2;
            } else {
                if (((SpeedModule)obj).count968 <= 0) {
                    ((SpeedModule)obj).count969 = 0;
                    ((SpeedModule)obj).enabled370 = false;
                    return obj3;
                }

                int obj6 = ((SpeedModule)obj).count968 - 1;
                ((SpeedModule)obj).count968 = obj6;
                i2 = ((SpeedModule)obj).count969;
            }

            double x2 = ((Vec3)obj3).x;
            double z2 = ((Vec3)obj3).z;
            double d4 = Math.hypot(x2, z2);
            int i3 = d4 != 1.0E-5 ? (!Double.isNaN(d4) && !Double.isNaN(1.0E-5) ? Double.compare(d4, 1.0E-5) : 1) : 0;
            if (i3 <= 0) {
                ((SpeedModule)obj).enabled370 = false;
                return obj3;
            }

            double obj7 = i2;
            double d5 = 0.08 * obj7;
            double d6 = d4 + d5;
            double d7 = Math.min(0.62, d6);
            double d8 = d4 + 1.0E-5;
            int i4 = d7 != d8 ? (!Double.isNaN(d7) && !Double.isNaN(d8) ? Double.compare(d7, d8) : 1) : 0;
            if (i4 <= 0) {
                return obj3;
            }

            Vec2 moveVector = ((LocalPlayer)obj2).input.getMoveVector();
            double d9 = moveVector.lengthSquared();
            int i5 = d9 != 1.0E-8 ? (!Double.isNaN(d9) && !Double.isNaN(1.0E-8) ? Double.compare(d9, 1.0E-8) : -1) : 0;
            double d16;
            double d19;
            if (i5 > 0) {
                double obj8 = Math.sqrt(moveVector.lengthSquared());
                double d10 = moveVector.x / obj8;
                double d11 = moveVector.y / obj8;
                float yRot = ((LocalPlayer)obj2).getYRot();
                float f = (float) (Math.PI / 180.0);
                float f2 = yRot * f;
                double d12 = Mth.sin(f2);
                double d13 = Mth.cos(f2);
                double d14 = d10 * d13;
                double d15 = d11 * d12;
                d16 = d14 - d15;
                double d17 = d11 * d13;
                double d18 = d10 * d12;
                d19 = d17 + d18;
            } else {
                d16 = ((Vec3)obj3).x / d4;
                d19 = ((Vec3)obj3).z / d4;
            }

            double obj9 = d16 * d7;
            double d20 = d19 * d7;
            boolean flag = ((SpeedModule)obj).enabled370;
            double d21;
            if (flag) {
                d21 = ((SpeedModule)obj).coord223;
            } else {
                d21 = ((Vec3)obj3).x;
            }

            boolean obj10 = ((SpeedModule)obj).enabled370;
            double d22;
            if (obj10) {
                d22 = ((SpeedModule)obj).coord224;
            } else {
                d22 = ((Vec3)obj3).z;
            }

            double obj11 = (obj9 - d21) * 0.25;
            double d23 = d21 + obj11;
            double d24 = (d20 - d22) * 0.25;
            double d25 = d22 + d24;
            ((SpeedModule)obj).enabled370 = true;
            double d26 = Math.hypot(d23, d25);
            int i6 = d26 != d4 ? (!Double.isNaN(d26) && !Double.isNaN(d4) ? Double.compare(d26, d4) : 1) : 0;
            if (i6 < 0) {
                double obj12 = Math.max(1.0E-6, d26);
                double d27 = d4 / obj12;
                d23 *= d27;
                d25 *= d27;
                d26 = d4;
            }

            int obj13 = d26 != 0.62 ? (!Double.isNaN(d26) && !Double.isNaN(0.62) ? Double.compare(d26, 0.62) : -1) : 0;
            if (obj13 > 0) {
                double obj14 = 0.62 / d26;
                d23 *= obj14;
                d25 *= obj14;
            }

            ((SpeedModule)obj).coord223 = d23;
            ((SpeedModule)obj).coord224 = d25;
            double y3 = ((Vec3)obj3).y;
            return new Vec3(d23, y3, d25);
        } else {
            ((SpeedModule)obj).count969 = 0;
            ((SpeedModule)obj).count968 = 0;
            ((SpeedModule)obj).enabled370 = false;
            return obj3;
        }
    }

    public static BooleanSupplier makeReturn328(SpeedModule speedModule) {
        return () -> SpeedModule.readValue639(speedModule);
    }

    public static BooleanSupplier makeReturn329(SpeedModule speedModule) {
        return () -> SpeedModule.readValue639(speedModule);
    }

    public static BooleanSupplier makeReturn330(SpeedModule speedModule) {
        return () -> SpeedModule.readValue639(speedModule);
    }

    public static boolean readValue639(SpeedModule speedModule) {
        return speedModule.vanilla();
    }

    public static boolean readValue640(Entity entity) {
        return lmb_entity_0(entity);
    }

}
