package ru.veylance.client.module.visuals;
import ru.veylance.client.api.BackgroundClientManager;
import ru.veylance.client.module.BooleanSetting;
import ru.veylance.client.module.ChoiceSetting;
import ru.veylance.client.module.ClientModule;
import ru.veylance.client.util.ClientRenderTypes;
import ru.veylance.client.module.ModuleCategory;
import ru.veylance.client.util.ModulePreviewSelection;
import ru.veylance.client.module.MultiSelectSetting;
import ru.veylance.client.util.ParticleBillboardMesh;
import ru.veylance.client.util.ParticleSimulation;
import ru.veylance.client.module.SliderSetting;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Predicate;
import java.util.function.Supplier;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.protocol.game.ClientboundDamageEventPacket;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.joml.Vector3f;

public final class ParticlesModule extends ClientModule {
    private static final int count1161 = 3000;
    private static final byte rawByte = 35;
    private static final long stamp464 = 600000000L;
    private static final double coord318 = 64.0;
    private static final float ratio1541 = 1.6F;
    private static final float ratio1542 = 2.0F;
    private static final float ratio1543 = 5.6F;
    private static final int count1162 = 2872426;
    private static final int count1163 = 10743899;
    private static final int count1164 = 16759096;
    private static final int count1165 = 16770688;
    private static final RenderType renderType15;
    private static volatile ParticlesModule particlesModule1;
    private final BooleanSetting booleanSetting36 = new BooleanSetting("totem", "Totem", true);
    private final BooleanSetting hitSetting = new BooleanSetting("hit", "Hit", true);
    private final BooleanSetting critSetting = new BooleanSetting("crit", "Crit", true);
    private final BooleanSetting sprintSetting = new BooleanSetting("sprint", "Sprint", true);
    private final BooleanSetting booleanSetting37 = new BooleanSetting("jump", "Jump", true);
    private final BooleanSetting landingSetting = new BooleanSetting("landing", "Touchdown", true);
    private final MultiSelectSetting multiSelectSetting5 = (MultiSelectSetting)this.addSetting(
        new MultiSelectSetting("effects", "Effects", List.of(this.booleanSetting36, this.hitSetting, this.critSetting, this.sprintSetting, this.booleanSetting37, this.landingSetting))
    );
    private final ChoiceSetting totemcolorsSetting = (ChoiceSetting)this.addSetting(new ChoiceSetting("totemColors", "Totem colors", List.of("Totem", "Theme"), "Totem"));
    private final ChoiceSetting moversSetting = (ChoiceSetting)this.addSetting(
        new ChoiceSetting("movers", "Movement particles", List.of("Self", "All players"), "All players")
    );
    private final SliderSetting sliderSetting63 = (SliderSetting)this.addSetting(new SliderSetting("size", "Size", 50, 200, 5, 100, "%"));
    private final SliderSetting sliderSetting64 = (SliderSetting)this.addSetting(new SliderSetting("amount", "Amount", 25, 300, 5, 100, "%"));
    private final SliderSetting lifetimeSetting = (SliderSetting)this.addSetting(new SliderSetting("lifetime", "Lifetime", 50, 200, 5, 100, "%"));
    private final SliderSetting sliderSetting65 = (SliderSetting)this.addSetting(new SliderSetting("brightness", "Brightness", 30, 150, 5, 100, "%"));
    private final BooleanSetting physicsSetting = (BooleanSetting)this.addSetting(new BooleanSetting("physics", "Physics", true));
    private final BooleanSetting hidevanillaSetting = (BooleanSetting)this.addSetting(new BooleanSetting("hideVanilla", "Hide vanilla", true));
    private final ParticleSimulation particleSimulation = new ParticleSimulation(3000);
    private final ParticleBillboardMesh particleBillboardMesh = new ParticleBillboardMesh();
    private final ParticlesModule.BlockCollider blockCollider = new ParticlesModule.BlockCollider();
    private final Map table103 = new HashMap();
    private final Map table104 = new HashMap();
    private Object state549;
    private long stamp465;
    private long stamp466;
    private long stamp467;
    private int count1166;

    public ParticlesModule() {
        super("particles", "Particles", ModuleCategory.VISUALS, "hud-eye", 0.0F, false);
        this.addColorSettings(200, 285);
        particlesModule1 = this;
    }

    private static ParticlesModule active() {
        ParticlesModule obj = particlesModule1;
        return obj != null && obj.isEnabled() ? obj : null;
    }

    public static boolean check322(ParticleOptions particleOptions, double d, double d2, double d3, double d4, double d5, double d6) {
        ParticlesModule obj = active();
        if (obj != null && !BackgroundClientManager.check6()) {
            ParticleType type = particleOptions.getType();
            if (type == ParticleTypes.TOTEM_OF_UNDYING) {
                if (!obj.booleanSetting36.getValue()) {
                    return false;
                }

                obj.process325(d, d2, d3, d4, d5, d6);
            } else if (type != ParticleTypes.CRIT && type != ParticleTypes.ENCHANTED_HIT) {
                if (type != ParticleTypes.DAMAGE_INDICATOR) {
                    return false;
                }

                if (!obj.hitSetting.getValue()) {
                    return false;
                }
            } else {
                if (!obj.critSetting.getValue()) {
                    return false;
                }

                obj.process317(d, d2, d3, d4, d5, d6, type == ParticleTypes.ENCHANTED_HIT);
            }

            return obj.hidevanillaSetting.getValue();
        } else {
            return false;
        }
    }

    public static boolean check321(Entity entity) {
        ParticlesModule obj = active();
        return obj != null && entity.level().isClientSide() && entity instanceof Player player && obj.sprintSetting.getValue() && obj.check320(player) ? obj.hidevanillaSetting.getValue() : false;
    }

    public static void process322(Entity entity, byte b) {
        ParticlesModule obj = active();
        if (obj != null && b == 35 && obj.booleanSetting36.getValue() && entity instanceof LivingEntity living) {
            Minecraft minecraft = Minecraft.getInstance();
            if (minecraft.isSameThread()) {
                obj.update196(minecraft, living);
            } else {
                minecraft.execute(makeRunnable24(obj, minecraft, living));
            }
        }
    }

    public static void apply25(Player player2, Entity entity) {
        ParticlesModule obj = active();
        Minecraft minecraft = Minecraft.getInstance();
        if (obj != null && player2 == minecraft.player && entity != null && obj.hitSetting.getValue()) {
            obj.table104.put(entity.getId(), System.nanoTime());
            Vec3 eyePosition = player2.getEyePosition();
            Vec3 vec = resolveVec322(player2, entity);
            Vec3 vec2 = eyePosition.subtract(vec);
            double d = vec2.length();
            Vec3 vec3 = d > 0.001 ? vec2.scale(1.0 / d) : new Vec3(0.0, 1.0, 0.0);
            obj.process318(vec.add(vec3.scale(Math.min(0.25, d * 0.4))), vec3);
        }
    }

    public static void process321(ClientboundDamageEventPacket clientboundDamageEventPacket) {
        ParticlesModule obj = active();
        Minecraft minecraft = Minecraft.getInstance();
        if (obj != null && obj.hitSetting.getValue() && minecraft.level != null && minecraft.player != null && clientboundDamageEventPacket.sourceCauseId() >= 0) {
            Entity entity = minecraft.level.getEntity(clientboundDamageEventPacket.entityId());
            if (entity instanceof LivingEntity
                && !(entity.distanceToSqr(minecraft.player) > 4096.0)
                && (entity != minecraft.player || !minecraft.options.getCameraType().isFirstPerson())) {
                Long obj2 = (Long)obj.table104.get(entity.getId());
                if (obj2 == null || System.nanoTime() - obj2 >= 600000000L) {
                    Entity entity2 = minecraft.level.getEntity(clientboundDamageEventPacket.sourceDirectId());
                    if (entity2 == null) {
                        entity2 = minecraft.level.getEntity(clientboundDamageEventPacket.sourceCauseId());
                    }

                    AABB boundingBox = entity.getBoundingBox();
                    Vec3 vec3 = new Vec3(
                        (boundingBox.minX + boundingBox.maxX) / 2.0,
                        boundingBox.minY + boundingBox.getYsize() * 0.6,
                        (boundingBox.minZ + boundingBox.maxZ) / 2.0
                    );
                    Vec3 vec = clientboundDamageEventPacket.sourcePosition().orElse(entity2 != null ? entity2.getEyePosition() : null);
                    Vec3 vec2 = vec == null ? new Vec3(0.0, 1.0, 0.0) : new Vec3(vec.x - vec3.x, 0.0, vec.z - vec3.z);
                    if (vec2.lengthSqr() < 1.0E-6) {
                        vec2 = new Vec3(0.0, 1.0, 0.0);
                    }

                    vec2 = vec2.normalize();
                    double d = Math.max(0.2, boundingBox.getXsize() / 2.0);
                    obj.process318(vec3.add(vec2.x * d, 0.0, vec2.z * d), vec2);
                }
            }
        }
    }

    private void process325(double d, double d2, double d3, double d4, double d5, double d6) {
        ThreadLocalRandom obj = ThreadLocalRandom.current();

        for (int i = this.count(1.0F); i > 0; i--) {
            float obj2 = 11.0F * (0.8F + obj.nextFloat() * 0.45F);
            float f = (float)d4 * obj2;
            float f2 = (float)d5 * obj2 + 0.5F;
            float f3 = (float)d6 * obj2;
            double d7 = d + obj.nextGaussian() * 0.04;
            double d8 = d2 + obj.nextGaussian() * 0.04;
            double d9 = d3 + obj.nextGaussian() * 0.04;
            int i2 = this.blendColor20(obj);
            if (obj.nextFloat() < 0.82F) {
                this.dot(
                    d7,
                    d8,
                    d9,
                    f,
                    f2,
                    f3,
                    1.5F + obj.nextFloat() * 1.2F,
                    0.07F + obj.nextFloat() * 0.04F,
                    5.0F,
                    1.4F,
                    i2,
                    0.95F,
                    1,
                    0.0F
                );
            } else {
                this.dot(
                    d7,
                    d8,
                    d9,
                    f * 0.8F,
                    f2 * 0.8F,
                    f3 * 0.8F,
                    1.2F + obj.nextFloat() * 0.8F,
                    0.13F + obj.nextFloat() * 0.04F,
                    5.5F,
                    0.6F,
                    mix(i2, 16777215, 0.2F),
                    1.0F,
                    2,
                    0.0F
                );
            }
        }
    }

    private void update196(Minecraft mc, LivingEntity living) {
        if (mc.level != null
            && mc.player != null
            && !(living.distanceToSqr(mc.player) > 4096.0)
            && (living != mc.player || !mc.options.getCameraType().isFirstPerson())) {
            ThreadLocalRandom obj = ThreadLocalRandom.current();
            double x = living.getX();
            double y = living.getY();
            double z = living.getZ();
            float f = Math.max(0.5F, living.getBbHeight());
            boolean flag = "Theme".equals(this.totemcolorsSetting.getValue());
            int[] colors = this.getColors();
            int i = flag ? colors[0] : 16759096;
            int i2 = flag ? colors[1] : 2872426;
            int i3 = flag ? mix(colors[0], 16777215, 0.5F) : 16770688;
            int i4 = flag ? mix(colors[1], 16777215, 0.3F) : 10743899;
            double d = y + f * 0.55;

            for (int i5 = this.count(26.0F); i5 > 0; i5--) {
                Vec3 obj2 = resolveVec323(obj, Vec3.ZERO, 0.0);
                float f2 = 3.0F + obj.nextFloat() * 3.0F;
                this.dot(
                    x,
                    d,
                    z,
                    (float)obj2.x * f2,
                    (float)obj2.y * f2 + 0.6F,
                    (float)obj2.z * f2,
                    0.7F + obj.nextFloat() * 0.5F,
                    0.09F + obj.nextFloat() * 0.04F,
                    3.5F,
                    0.8F,
                    mix(i, i3, obj.nextFloat()),
                    1.0F,
                    0,
                    0.0F
                );
            }

            int obj4 = Math.max(6, this.count(22.0F));
            float f9 = obj.nextFloat() * (float) (Math.PI * 2);

            for (int i8 = 0; i8 < 2; i8++) {
                for (int i6 = 0; i6 < obj4; i6++) {
                    float obj3 = (float)i6 / (obj4 - 1);
                    float f3 = f9 + i8 * (float) Math.PI + obj3 * (float) Math.PI * 3.0F;
                    float f4 = 0.5F + 0.12F * obj3;
                    float f5 = Mth.cos(f3);
                    float f6 = Mth.sin(f3);
                    float f7 = -f6 * 1.6F + f5 * 0.45F;
                    float f8 = f5 * 1.6F + f6 * 0.45F;
                    int i7 = i8 == 0 ? mix(i2, i4, obj.nextFloat()) : mix(i, i3, obj.nextFloat());
                    boolean flag2 = i6 % 3 == 2;
                    this.dot(
                        x + f5 * f4,
                        y + obj3 * f * 1.1,
                        z + f6 * f4,
                        f7,
                        1.3F + obj.nextFloat() * 0.4F,
                        f8,
                        1.2F + obj.nextFloat() * 0.4F,
                        flag2 ? 0.13F : 0.08F + obj.nextFloat() * 0.025F,
                        1.4F,
                        -0.5F,
                        i7,
                        0.95F,
                        flag2 ? 2 : 0,
                        obj3 * 0.25F
                    );
                }
            }
        }
    }

    private void process317(double d, double d2, double d3, double d4, double d5, double d6, boolean flag) {
        ThreadLocalRandom obj = ThreadLocalRandom.current();
        int[] colors = this.getColors();
        int i = flag ? colors[1] : colors[0];

        for (int i2 = this.count(1.0F); i2 > 0; i2--) {
            float obj2 = 8.0F * (0.9F + obj.nextFloat() * 0.7F);
            float f = (float)d4 * obj2;
            float f2 = (float)d5 * obj2;
            float f3 = (float)d6 * obj2;
            this.dot(
                d,
                d2,
                d3,
                f,
                f2,
                f3,
                0.35F + obj.nextFloat() * 0.3F,
                0.045F + obj.nextFloat() * 0.02F,
                4.5F,
                9.0F,
                mix(i, 16777215, obj.nextFloat() * 0.3F),
                1.0F,
                1,
                0.0F
            );
            if (obj.nextFloat() < 0.2F) {
                this.dot(
                    d,
                    d2,
                    d3,
                    f * 0.3F,
                    f2 * 0.3F,
                    f3 * 0.3F,
                    0.5F + obj.nextFloat() * 0.4F,
                    0.06F + obj.nextFloat() * 0.02F,
                    3.0F,
                    -0.4F,
                    mix(colors[0], colors[1], obj.nextFloat()),
                    0.9F,
                    2,
                    0.0F
                );
            }
        }
    }

    private void process318(Vec3 vec, Vec3 vec2) {
        ThreadLocalRandom obj = ThreadLocalRandom.current();
        int[] colors = this.getColors();

        for (int i = this.count(5.0F); i > 0; i--) {
            Vec3 obj2 = resolveVec323(obj, vec2, 0.5);
            float f = 0.6F + obj.nextFloat() * 0.6F;
            this.dot(
                vec.x,
                vec.y,
                vec.z,
                (float)obj2.x * f,
                (float)obj2.y * f + 0.4F,
                (float)obj2.z * f,
                0.35F + obj.nextFloat() * 0.2F,
                0.12F + obj.nextFloat() * 0.04F,
                2.0F,
                0.0F,
                mix(colors[0], 16777215, 0.3F),
                1.0F,
                0,
                0.0F
            );
        }

        for (int i2 = this.count(14.0F); i2 > 0; i2--) {
            Vec3 obj3 = resolveVec323(obj, vec2, 0.8);
            float f2 = 2.5F + obj.nextFloat() * 3.0F;
            this.dot(
                vec.x,
                vec.y,
                vec.z,
                (float)obj3.x * f2,
                (float)obj3.y * f2 + 0.6F,
                (float)obj3.z * f2,
                0.45F + obj.nextFloat() * 0.35F,
                0.06F + obj.nextFloat() * 0.04F,
                4.5F,
                3.5F,
                mix(colors[0], colors[1], obj.nextFloat()),
                1.0F,
                1,
                0.0F
            );
        }
    }

    private void process323(Player player, float f, float f2) {
        ThreadLocalRandom obj = ThreadLocalRandom.current();
        int[] colors = this.getColors();
        float bbWidth = player.getBbWidth();
        float f3 = (float)Math.sqrt(f * f + f2 * f2);
        float f4 = 0.5F + 0.5F * Mth.sin((float)(System.nanoTime() / 1.0E9 % 10000.0) * 1.7F);

        for (int i = this.count(1.6F * Mth.clamp(f3 / 5.6F, 0.6F, 1.3F)); i > 0; i--) {
            double obj2 = player.getX() + (obj.nextFloat() - 0.5F) * bbWidth;
            double d = player.getZ() + (obj.nextFloat() - 0.5F) * bbWidth;
            float f5 = -f * 0.18F + (obj.nextFloat() - 0.5F) * 0.7F;
            float f6 = -f2 * 0.18F + (obj.nextFloat() - 0.5F) * 0.7F;
            int i2 = mix(colors[0], colors[1], Mth.clamp(f4 + (obj.nextFloat() - 0.5F) * 0.35F, 0.0F, 1.0F));
            this.dot(
                obj2,
                player.getY() + 0.08,
                d,
                f5,
                0.5F + obj.nextFloat() * 0.6F,
                f6,
                0.7F + obj.nextFloat() * 0.5F,
                0.055F + obj.nextFloat() * 0.035F,
                2.4F,
                -0.35F,
                i2,
                0.9F,
                0,
                0.0F
            );
        }
    }

    private void process319(double d, double d2, double d3) {
        ThreadLocalRandom obj = ThreadLocalRandom.current();
        int[] colors = this.getColors();
        int i = this.count(16.0F);
        float f = obj.nextFloat() * (float) (Math.PI * 2);

        for (int i2 = 0; i2 < i; i2++) {
            float obj2 = f + i2 * (float) (Math.PI * 2) / i + (obj.nextFloat() - 0.5F) * 0.3F;
            float f2 = Mth.cos(obj2);
            float f3 = Mth.sin(obj2);
            float f4 = 2.0F + obj.nextFloat();
            this.dot(
                d + f2 * 0.3,
                d2 + 0.08,
                d3 + f3 * 0.3,
                f2 * f4,
                0.4F + obj.nextFloat() * 0.5F,
                f3 * f4,
                0.4F + obj.nextFloat() * 0.25F,
                0.06F + obj.nextFloat() * 0.03F,
                4.5F,
                2.0F,
                mix(colors[0], colors[1], (float)i2 / i),
                0.95F,
                1,
                0.0F
            );
        }

        for (int i3 = this.count(4.0F); i3 > 0; i3--) {
            this.dot(
                d + (obj.nextFloat() - 0.5F) * 0.6,
                d2 + 0.2 + obj.nextFloat() * 0.3,
                d3 + (obj.nextFloat() - 0.5F) * 0.6,
                0.0F,
                1.3F + obj.nextFloat() * 0.6F,
                0.0F,
                0.55F + obj.nextFloat() * 0.3F,
                0.1F + obj.nextFloat() * 0.03F,
                2.5F,
                -0.2F,
                mix(colors[1], 16777215, 0.2F),
                0.9F,
                2,
                obj.nextFloat() * 0.08F
            );
        }
    }

    private void process320(double d, double d2, double d3, double d4) {
        ThreadLocalRandom obj = ThreadLocalRandom.current();
        int[] colors = this.getColors();
        float f = Mth.clamp((float)(d4 - 1.6F) / 10.0F, 0.0F, 1.0F);
        int i = this.count(14.0F + 24.0F * f);
        float f2 = obj.nextFloat() * (float) (Math.PI * 2);

        for (int i2 = 0; i2 < i; i2++) {
            float obj2 = f2 + i2 * (float) (Math.PI * 2) / i + (obj.nextFloat() - 0.5F) * 0.25F;
            float f3 = (1.6F + 3.0F * f) * (0.5F + obj.nextFloat() * 0.5F);
            this.dot(
                d,
                d2 + 0.08,
                d3,
                Mth.cos(obj2) * f3,
                0.2F + obj.nextFloat() * 0.4F,
                Mth.sin(obj2) * f3,
                0.5F + obj.nextFloat() * 0.4F,
                0.06F + obj.nextFloat() * 0.03F,
                3.5F,
                4.0F,
                mix(colors[0], colors[1], obj.nextFloat()),
                0.95F,
                1,
                0.0F
            );
        }

        int obj3 = this.count(8.0F + 16.0F * f);

        for (int i3 = 0; i3 < obj3; i3++) {
            float obj4 = obj.nextFloat() * (float) (Math.PI * 2);
            float f4 = (0.6F + 1.4F * f) * obj.nextFloat();
            this.dot(
                d,
                d2 + 0.1,
                d3,
                Mth.cos(obj4) * f4,
                (1.2F + 2.2F * f) * (0.4F + obj.nextFloat() * 0.6F),
                Mth.sin(obj4) * f4,
                0.5F + obj.nextFloat() * 0.4F,
                0.05F + obj.nextFloat() * 0.035F,
                3.0F,
                7.0F,
                mix(colors[0], 16777215, obj.nextFloat() * 0.3F),
                1.0F,
                1,
                0.0F
            );
        }
    }

    @Override
    public void tick(Minecraft mc) {
        if (mc.level != this.state549) {
            this.reset37(mc.level);
        }

        long obj = System.nanoTime();
        this.table104.values().removeIf(makePredicate8(obj));
        if (mc.level != null && mc.player != null && this.isEnabled() && (this.booleanSetting37.getValue() || this.landingSetting.getValue() || this.sprintSetting.getValue())) {
            this.stamp467++;

            for (Player player2 : mc.level.players()) {
                if (this.check320(player2) && !player2.isSpectator() && !(player2.distanceToSqr(mc.player) > 4096.0)) {
                    ParticlesModule.Motion obj2 = (ParticlesModule.Motion)this.table103.get(player2.getId());
                    double x = player2.getX();
                    double y = player2.getY();
                    double z = player2.getZ();
                    boolean flag = player2.onGround();
                    if (obj2 != null && !(Math.abs(y - obj2.coord315) > 6.0) && !(Math.abs(x - obj2.coord314) + Math.abs(z - obj2.coord316) > 8.0)) {
                        boolean obj3 = player2.isInWater()
                            || player2.isInLava()
                            || player2.onClimbable()
                            || player2.isPassenger()
                            || player2.getAbilities().flying
                            || player2.isFallFlying();
                        if (obj2.enabled466 && !flag) {
                            obj2.coord317 = y;
                            boolean flag2 = player2 == mc.player ? player2.getDeltaMovement().y > 0.05 : y - obj2.coord315 > 0.02;
                            if (this.booleanSetting37.getValue() && flag2 && !obj3) {
                                this.process319(x, obj2.coord315, z);
                            }
                        }

                        if (!flag) {
                            obj2.coord317 = Math.max(obj2.coord317, y);
                        }

                        if (!obj2.enabled466 && flag) {
                            double obj4 = obj2.coord317 - y;
                            if (this.landingSetting.getValue() && obj4 >= 1.6F && !player2.isInWater() && !player2.isInLava()) {
                                this.process320(x, y, z, obj4);
                            }

                            obj2.coord317 = y;
                        }

                        if (this.sprintSetting.getValue() && flag && obj2.enabled466 && !obj3 && !player2.isCrouching() && player2.isAlive()) {
                            float obj5 = (float)(x - obj2.coord314) * 20.0F;
                            float f = (float)(z - obj2.coord316) * 20.0F;
                            float f2 = (float)Math.sqrt(obj5 * obj5 + f * f);
                            if (f2 > 2.0F && f2 < 25.0F) {
                                this.process323(player2, obj5, f);
                            }
                        }

                        obj2.enabled466 = flag;
                    } else {
                        obj2 = new ParticlesModule.Motion();
                        obj2.enabled466 = flag;
                        obj2.coord317 = y;
                        this.table103.put(player2.getId(), obj2);
                    }

                    obj2.coord314 = x;
                    obj2.coord315 = y;
                    obj2.coord316 = z;
                    obj2.stamp463 = this.stamp467;
                }
            }

            this.table103.values().removeIf(makePredicate9(this));
        } else {
            this.table103.clear();
        }
    }

    private void reset37(Object obj) {
        this.state549 = obj;
        this.particleSimulation.clear();
        this.table103.clear();
        this.table104.clear();
    }

    public void process324(LevelRenderContext levelRenderContext) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level != this.state549) {
            this.reset37(minecraft.level);
        }

        long obj = System.nanoTime();
        float f = this.stamp465 == 0L ? 0.0F : Math.min(0.05F, (float)(obj - this.stamp465) / 1.0E9F);
        this.stamp465 = obj;
        if (this.isActive() && minecraft.level != null) {
            if (ModulePreviewSelection.isSelectedAndVisible(this) && minecraft.player != null && obj - this.stamp466 > 1150000000L) {
                this.stamp466 = obj;
                this.preview(minecraft, levelRenderContext.levelState().cameraRenderState.pos);
            }

            if (minecraft.isPaused()) {
                f = 0.0F;
            }

            this.blockCollider.level7 = minecraft.level;
            this.particleSimulation.tick(f, ParticleBillboardMesh.interpolate43(this.sliderSetting63.getValue().intValue() / 100.0F), this.physicsSetting.getValue() ? this.blockCollider : null);
            this.blockCollider.forget();
            if (this.particleSimulation.count() != 0) {
                CameraRenderState cameraRenderState = levelRenderContext.levelState().cameraRenderState;
                Vector3f vector3f = new Vector3f(1.0F, 0.0F, 0.0F).rotate(cameraRenderState.orientation);
                Vector3f vector3f2 = new Vector3f(0.0F, 1.0F, 0.0F).rotate(cameraRenderState.orientation);
                float f2 = Math.abs(cameraRenderState.projectionMatrix.m11());
                int i = Math.max(1, minecraft.getWindow().getHeight());
                float f3 = 2.0F / ((f2 > 0.05F ? f2 : 1.43F) * i);
                this.particleBillboardMesh
                    .build(
                        this.particleSimulation,
                        cameraRenderState.pos.x,
                        cameraRenderState.pos.y,
                        cameraRenderState.pos.z,
                        vector3f.x,
                        vector3f.y,
                        vector3f.z,
                        vector3f2.x,
                        vector3f2.y,
                        vector3f2.z,
                        f3,
                        this.sliderSetting63.getValue().intValue() / 100.0F,
                        this.sliderSetting65.getValue().intValue() / 100.0F
                    );
                if (this.particleBillboardMesh.vertexCount >= 4) {
                    ClientRenderTypes.submitQuads(
                        levelRenderContext.submitNodeCollector(), levelRenderContext.poseStack(), renderType15, this.particleBillboardMesh.positions, this.particleBillboardMesh.uvs, this.particleBillboardMesh.colors, 0, this.particleBillboardMesh.vertexCount
                    );
                }
            }
        } else {
            this.particleSimulation.clear();
        }
    }

    private void preview(Minecraft mc, Vec3 vec) {
        LocalPlayer player = mc.player;
        ThreadLocalRandom threadLocalRandom = ThreadLocalRandom.current();
        Vec3 vec2 = player.position().add(0.0, player.getBbHeight() * 0.6, 0.0);
        Vec3 vec3 = vec.subtract(vec2);
        Vec3 vec4 = vec3.lengthSqr() > 1.0E-4 ? vec3.normalize() : new Vec3(0.0, 0.0, 1.0);
        switch (this.count1166++ % 4) {
            case 0:
                if (this.booleanSetting36.getValue()) {
                    this.update196(mc, player);

                    for (int i3 = 0; i3 < 160; i3++) {
                        double obj2 = threadLocalRandom.nextFloat() * 2.0F - 1.0F;
                        double d3 = threadLocalRandom.nextFloat() * 2.0F - 1.0F;
                        double d4 = threadLocalRandom.nextFloat() * 2.0F - 1.0F;
                        if (!(obj2 * obj2 + d3 * d3 + d4 * d4 > 1.0)) {
                            this.process325(player.getX(obj2 / 4.0), player.getY(0.5 + d3 / 4.0), player.getZ(d4 / 4.0), obj2, d3 + 0.2, d4);
                        }
                    }
                }
                break;
            case 1:
                if (this.hitSetting.getValue()) {
                    this.process318(vec2.add(vec4.scale(0.4)), vec4);
                }

                if (this.critSetting.getValue()) {
                    for (int i2 = 0; i2 < 24; i2++) {
                        double obj = threadLocalRandom.nextFloat() * 2.0F - 1.0F;
                        double d = threadLocalRandom.nextFloat() * 2.0F - 1.0F;
                        double d2 = threadLocalRandom.nextFloat() * 2.0F - 1.0F;
                        if (obj * obj + d * d + d2 * d2 <= 1.0) {
                            this.process317(vec2.x + obj * 0.15, vec2.y + d * 0.4, vec2.z + d2 * 0.15, obj, d + 0.2, d2, i2 % 3 == 0);
                        }
                    }
                }
                break;
            case 2:
                if (this.booleanSetting37.getValue()) {
                    this.process319(player.getX(), player.getY(), player.getZ());
                }

                if (this.sprintSetting.getValue()) {
                    for (int i = 0; i < 8; i++) {
                        this.process323(player, 0.0F, 0.0F);
                    }
                }
                break;
            default:
                if (this.landingSetting.getValue()) {
                    this.process320(player.getX(), player.getY(), player.getZ(), 7.0);
                }
        }
    }

    private void dot(
        double d,
        double d2,
        double d3,
        float f,
        float f2,
        float f3,
        float f4,
        float f5,
        float f6,
        float f7,
        int i,
        float f8,
        int i2,
        float f9
    ) {
        this.particleSimulation
            .spawn(
                d,
                d2,
                d3,
                f,
                f2,
                f3,
                f4 * this.lifetimeSetting.getValue().intValue() / 100.0F,
                f5,
                f6,
                f7,
                i,
                f8,
                i2,
                f9,
                ThreadLocalRandom.current().nextFloat()
            );
    }

    private boolean check320(Player player2) {
        return "All players".equals(this.moversSetting.getValue()) || player2 == Minecraft.getInstance().player;
    }

    private int count(float f) {
        float obj = f * this.sliderSetting64.getValue().intValue() / 100.0F;
        int i = (int)obj;
        return i + (ThreadLocalRandom.current().nextFloat() < obj - i ? 1 : 0);
    }

    private int blendColor20(ThreadLocalRandom threadLocalRandom) {
        if ("Theme".equals(this.totemcolorsSetting.getValue())) {
            int[] colors = this.getColors();
            return mix(colors[0], colors[1], threadLocalRandom.nextFloat());
        } else {
            return threadLocalRandom.nextFloat() < 0.58F ? mix(2872426, 10743899, threadLocalRandom.nextFloat()) : mix(16759096, 16770688, threadLocalRandom.nextFloat());
        }
    }

    private static int mix(int i, int i2, float f) {
        return ParticleBillboardMesh.mix(i, i2, f);
    }

    private static Vec3 resolveVec323(ThreadLocalRandom threadLocalRandom, Vec3 vec, double d) {
        Vec3 vec3 = new Vec3(threadLocalRandom.nextGaussian(), threadLocalRandom.nextGaussian() * 0.6 + 0.4, threadLocalRandom.nextGaussian());
        if (vec3.lengthSqr() < 1.0E-6) {
            vec3 = new Vec3(0.0, 1.0, 0.0);
        }

        vec3 = vec3.normalize().add(vec.scale(d));
        return vec3.lengthSqr() < 1.0E-6 ? new Vec3(0.0, 1.0, 0.0) : vec3.normalize();
    }

    private static Vec3 resolveVec322(Player player, Entity entity) {
        AABB boundingBox = entity.getBoundingBox();
        Vec3 eyePosition = player.getEyePosition();
        Vec3 vec3 = new Vec3(
            (boundingBox.minX + boundingBox.maxX) / 2.0, boundingBox.minY + boundingBox.getYsize() * 0.62, (boundingBox.minZ + boundingBox.maxZ) / 2.0
        );
        return boundingBox.clip(eyePosition, eyePosition.add(player.getViewVector(1.0F).scale(8.0)))
            .orElseGet(makeSupplier4(boundingBox, eyePosition, vec3));
    }

    private static Vec3 lmb_hitPoint_0(AABB box, Vec3 vec, Vec3 vec2) {
        return box.clip(vec, vec2).orElse(vec2);
    }

    private boolean lmb_tick_1(ParticlesModule.Motion motion) {
        return motion.stamp463 != this.stamp467;
    }

    private static boolean lmb_tick_0(long l, Long l2) {
        return l - l2 > 1200000000L;
    }

    private static void lmb_onEntityEvent_0(ParticlesModule particlesModule, Minecraft mc, LivingEntity living) {
        particlesModule.update196(mc, living);
    }

    public static Runnable makeRunnable24(ParticlesModule particlesModule, Minecraft mc, LivingEntity living) {
        return () -> { ParticlesModule.writeValue247(particlesModule, mc, living); };
    }

    public static Predicate<Long> makePredicate8(long l) {
        return (_p0) -> ParticlesModule.readValue395(l, (Long)_p0);
    }

    public static Predicate<ParticlesModule.Motion> makePredicate9(ParticlesModule particlesModule) {
        return (_p0) -> ParticlesModule.readValue396(particlesModule, (ParticlesModule.Motion)_p0);
    }

    public static Supplier<Vec3> makeSupplier4(AABB box, Vec3 vec, Vec3 vec2) {
        return () -> ParticlesModule.readValue397(box, vec, vec2);
    }

    public static void writeValue247(ParticlesModule particlesModule, Minecraft mc, LivingEntity living) {
        lmb_onEntityEvent_0(particlesModule, mc, living);
    }

    public static boolean readValue395(long l, Long l2) {
        return lmb_tick_0(l, l2);
    }

    public static boolean readValue396(ParticlesModule particlesModule, ParticlesModule.Motion motion) {
        return particlesModule.lmb_tick_1(motion);
    }

    public static Vec3 readValue397(AABB box, Vec3 vec, Vec3 vec2) {
        return lmb_hitPoint_0(box, vec, vec2);
    }

    static {
        RenderType obj = ClientRenderTypes.translucentType("nx_particle");
        renderType15 = obj;
    }

    public static final class BlockCollider implements ParticleSimulation.Collider {
        public ClientLevel level7;
        private final MutableBlockPos mutableBlockPos9 = new MutableBlockPos();
        private long stamp462 = Long.MIN_VALUE;
        private boolean enabled465 = true;
        private double coord308;
        private double coord309;
        private double coord310;
        private double coord311;
        private double coord312;
        private double coord313;

        public void forget() {
            this.stamp462 = Long.MIN_VALUE;
            this.level7 = null;
        }

        private void load(double d, double d2, double d3) {
            int obj = Mth.floor(d);
            int i = Mth.floor(d2);
            int i2 = Mth.floor(d3);
            long l = BlockPos.asLong(obj, i, i2);
            if (l != this.stamp462) {
                this.stamp462 = l;
                this.mutableBlockPos9.set(obj, i, i2);
                this.enabled465 = true;
                if (this.level7 != null) {
                    BlockState blockState = this.level7.getBlockState(this.mutableBlockPos9);
                    if (!blockState.isAir()) {
                        VoxelShape collisionShape = blockState.getCollisionShape(this.level7, this.mutableBlockPos9);
                        if (!collisionShape.isEmpty()) {
                            AABB obj2 = collisionShape.bounds();
                            this.coord308 = obj + obj2.minX;
                            this.coord309 = i + obj2.minY;
                            this.coord310 = i2 + obj2.minZ;
                            this.coord311 = obj + obj2.maxX;
                            this.coord312 = i + obj2.maxY;
                            this.coord313 = i2 + obj2.maxZ;
                            this.enabled465 = false;
                        }
                    }
                }
            }
        }

        @Override
        public boolean collidesAt(double x, double y, double z) {
            this.load(x, y, z);
            return !this.enabled465 && x >= this.coord308 && x <= this.coord311 && y >= this.coord309 && y <= this.coord312 && z >= this.coord310 && z <= this.coord313;
        }

        @Override
        public double top(double x, double y, double z) {
            this.load(x, y, z);
            return this.enabled465 ? y : this.coord312;
        }
    }

    public static final class Motion {
        public boolean enabled466;
        public double coord314;
        public double coord315;
        public double coord316;
        public double coord317;
        public long stamp463;
    }

}
