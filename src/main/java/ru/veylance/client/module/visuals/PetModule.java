package ru.veylance.client.module.visuals;
import ru.veylance.client.module.combat.AimAssistModule;
import ru.veylance.client.cosmetic.AnimatedCosmeticAsset;
import ru.veylance.client.cosmetic.AnimatedCosmeticMeshRenderer;
import ru.veylance.client.module.combat.killaura.AttackAuraModule;
import ru.veylance.client.module.BooleanSetting;
import ru.veylance.client.module.ChoiceSetting;
import ru.veylance.client.module.ClientModule;
import ru.veylance.client.cosmetic.CosmeticAnimationState;
import ru.veylance.client.module.ModuleCategory;
import ru.veylance.client.util.ModulePreviewSelection;
import ru.veylance.client.module.ModuleRegistry;
import ru.veylance.client.util.ModuleSuspension;
import ru.veylance.client.util.ParticleMeshSubmitter;
import ru.veylance.client.cosmetic.PetFollowerRenderer;
import ru.veylance.client.util.RenderColors;
import ru.veylance.client.module.SliderSetting;
import ru.veylance.client.util.TrailMeshBuilder;

import com.mojang.logging.LogUtils;
import java.io.InputStream;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Function;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelExtractionContext;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.slf4j.Logger;
import ru.veylance.client.util.Exceptions;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import java.util.Objects;
import net.minecraft.core.BlockPos;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.entity.player.Player;
import org.joml.Matrix4f;

public final class PetModule extends ClientModule {
    private static final Logger logger7;
    private static final float ratio1559 = 0.7F;
    private static final float ratio1560 = 0.2F;
    private static final float ratio1561 = 14.4F;
    private static final float ratio1562 = 1.1F;
    private static final float ratio1563 = 0.32F;
    private static final float ratio1564 = 6.5F;
    private static final float ratio1565 = 3.5F;
    private static final float ratio1566 = 5.0F;
    private static final float ratio1567 = 2.2F;
    private static final float ratio1568 = 14.0F;
    private static final float ratio1569 = 0.8F;
    private static final float ratio1570 = 24.0F;
    private static final float ratio1571 = 12.0F;
    private static final float ratio1572 = 4.5F;
    private static final float ratio1573 = 3.2F;
    private static final float ratio1574 = 1.1F;
    private static final float ratio1575 = 1.4F;
    private static final float ratio1576 = 3.6F;
    private static final float ratio1577 = 4.0F;
    private static final float ratio1578 = 6.0F;
    private static final float ratio1579 = 2.5F;
    private static final float ratio1580 = 5.0F;
    private static final int count1169 = 12;
    private static final String label401 = "Claude";
    private static final String label402 = "Codex";
    private static final String label403 = "Both";
    private static final float[][] ratioArray145;
    private static final float ratio1581 = (float) (Math.PI / 180.0);
    private final ChoiceSetting choiceSetting20 = (ChoiceSetting)this.addSetting(new ChoiceSetting("mode", "Mode", List.of("Claude", "Codex", "Both"), "Claude"));
    private final SliderSetting sliderSetting66 = (SliderSetting)this.addSetting(new SliderSetting("size", "Size", 50, 200, 5, 100, "", 100));
    private final BooleanSetting beamSetting = (BooleanSetting)this.addSetting(new BooleanSetting("beam", "Beam", true));
    private final Map table105 = new EnumMap<>(PetModule.Kind.class);
    private final Map table106 = new EnumMap<>(PetModule.Kind.class);
    private Object state550;
    private long stamp468;
    private float ratio1582;
    private float ratio1583;
    private float ratio1584 = -1.0F;
    private float ratio1585 = -1.0F;
    private float ratio1586 = 4.0F;
    private float ratio1587;
    private LivingEntity livingEntity4;
    private int count1170;
    private double coord327;
    private double coord328;
    private double coord329;
    private final float[] ratioArray146 = new float[36];
    private final float[] ratioArray147 = new float[12];
    private final float[] ratioArray148 = new float[12];
    private final int[] countArray75 = new int[12];
    private final int[] countArray76 = new int[12];

    public PetModule() {
        super("pet", "Pet", ModuleCategory.VISUALS, "hud-heart", 0.0F, false);

        for (PetModule.Kind kind : PetModule.Kind.values()) {
            this.table106.put(kind, new PetModule$Follower(this, kind));
        }
    }

    public void process326(LevelExtractionContext levelExtractionContext) {
        Minecraft minecraft = Minecraft.getInstance();
        long l = System.nanoTime();
        float f = minecraft.isPaused() ? 0.0F : (this.stamp468 == 0L ? 0.016666668F : Math.min(0.05F, (float)(l - this.stamp468) / 1.0E9F));
        this.stamp468 = l;
        ClientLevel level = minecraft.level;
        LocalPlayer player = minecraft.player;
        if (level != this.state550) {
            this.state550 = level;
            this.reset38();
        }

        for (PetModule$Follower follower : (Iterable<PetModule$Follower>)(Object)(this.table106.values())) {
            follower.enabled468 = false;
        }

        if (player != null && level != null) {
            boolean obj2 = this.isActive() && player.isAlive() && !player.isSpectator();
            String str = this.choiceSetting20.getValue();
            boolean flag = "Both".equals(str);
            LivingEntity living = target();
            if (living == null && ModulePreviewSelection.isSelectedAndVisible(this)) {
                this.ratio1587 = (this.ratio1587 + f) % 6.5F;
                if (this.ratio1587 > 3.5F) {
                    living = player;
                }
            }

            this.process330(living, player);
            this.ratio1582 = this.ratio1582 + ((living != null ? 1 : 0) - this.ratio1582) * (1.0F - (float)Math.exp(-f * (living != null ? 7 : 4)));
            float gameTimeDeltaPartialTick = levelExtractionContext.deltaTracker().getGameTimeDeltaPartialTick(true);
            if (living != null) {
                this.coord327 = Mth.lerp(gameTimeDeltaPartialTick, living.xo, living.getX());
                this.coord328 = Mth.lerp(gameTimeDeltaPartialTick, living.yo, living.getY()) + living.getBbHeight() * 0.6;
                this.coord329 = Mth.lerp(gameTimeDeltaPartialTick, living.zo, living.getZ());
            }

            this.ratio1583 = (this.ratio1583 + f) % 14.4F;
            if (this.ratio1584 >= 0.0F && (this.ratio1584 += f) >= 1.1F) {
                this.ratio1584 = -1.0F;
            }

            if (this.ratio1585 >= 0.0F && (this.ratio1585 += f) >= 0.32F) {
                this.ratio1585 = -1.0F;
            }

            if (living == null && this.ratio1584 < 0.0F && this.ratio1582 < 0.05F && (this.ratio1586 -= f) <= 0.0F) {
                this.ratio1584 = 0.0F;
                this.ratio1586 = 5.0F + 6.0F * ThreadLocalRandom.current().nextFloat();
            }

            for (PetModule$Follower follower2 : (Iterable<PetModule$Follower>)(Object)(this.table106.values())) {
                PetModule.Kind obj = follower2.kind3;
                boolean flag2 = obj2 && (flag || (obj == PetModule.Kind.CODEX ? "Codex".equals(str) : !"Codex".equals(str)));
                float f2 = flag ? obj.ratio1558 : PetModule.Kind.CLAUDE.ratio1558;
                follower2.extract(level, player, flag2, f2, living != null, f, gameTimeDeltaPartialTick);
            }
        } else {
            this.reset38();
        }
    }

    public void process328(LevelRenderContext levelRenderContext) {
        if (!ModuleSuspension.isSuspended()) {
            Vec3 pos = levelRenderContext.levelState().cameraRenderState.pos;

            for (PetModule$Follower follower : (Iterable<PetModule$Follower>)(Object)(this.table106.values())) {
                if (follower.enabled468) {
                    follower.submit(levelRenderContext, pos);
                    if (follower.ratio1554 > 0.004F) {
                        this.beam(levelRenderContext, pos, follower);
                    }
                }
            }
        }
    }

    private void beam(LevelRenderContext levelRenderContext, Vec3 vec, PetModule$Follower follower) {
        Vec3 vec3 = new Vec3(this.coord327 - follower.coord324, this.coord328 - follower.coord325, this.coord329 - follower.coord326);
        double d = vec3.length();
        if (!(d < 0.001)) {
            Vec3 obj = vec3.scale(1.0 / d);
            float f = follower.kind3.ratio1557 * follower.ratio1553;
            float f2 = (float)(follower.coord324 + obj.x * f - vec.x);
            float f3 = (float)(follower.coord325 + obj.y * f - vec.y);
            float f4 = (float)(follower.coord326 + obj.z * f - vec.z);
            float f5 = (float)(this.coord327 - vec.x);
            float f6 = (float)(this.coord328 - vec.y);
            float f7 = (float)(this.coord329 - vec.z);
            int i = follower.kind3.count1168;
            int i2 = RenderColors.mix(i, 16777215, 0.55F);
            float f8 = follower.ratio1554;

            for (int i3 = 0; i3 < 12; i3++) {
                float obj2 = i3 / 11.0F;
                this.ratioArray146[i3 * 3] = Mth.lerp(obj2, f2, f5);
                this.ratioArray146[i3 * 3 + 1] = Mth.lerp(obj2, f3, f6);
                this.ratioArray146[i3 * 3 + 2] = Mth.lerp(obj2, f4, f7);
                float f9 = 0.5F + 0.5F * Mth.sin((float) (Math.PI * 2) * (obj2 * 2.5F - this.ratio1583 * 2.5F));
                f9 *= f9 * f9;
                this.ratioArray147[i3] = 0.05F * (1.0F - 0.4F * obj2);
                this.ratioArray148[i3] = 0.012F * (1.0F - 0.3F * obj2);
                this.countArray75[i3] = RenderColors.withOpacity(f8 * (0.25F + 0.35F * f9), i);
                this.countArray76[i3] = RenderColors.withOpacity(f8 * (0.55F + 0.45F * f9), i2);
            }

            float[] obj3 = new float[288];
            float[] floats = new float[192];
            int[] ints = new int[96];
            int i4 = TrailMeshBuilder.appendRibbon(obj3, floats, ints, 0, this.ratioArray146, 12, this.ratioArray147, this.countArray75);
            int i5 = TrailMeshBuilder.appendRibbon(obj3, floats, ints, i4, this.ratioArray146, 12, this.ratioArray148, this.countArray76);
            Quaternionf orientation = levelRenderContext.levelState().cameraRenderState.orientation;
            Vector3f vector3f = new Vector3f(1.0F, 0.0F, 0.0F).rotate(orientation);
            Vector3f vector3f2 = new Vector3f(0.0F, 1.0F, 0.0F).rotate(orientation);
            int i6 = dot(obj3, floats, ints, i5, f2, f3, f4, vector3f, vector3f2, 0.2F * follower.ratio1553, RenderColors.withOpacity(f8 * 0.7F, i));
            i6 = dot(obj3, floats, ints, i6, f5, f6, f7, vector3f, vector3f2, 0.14F, RenderColors.withOpacity(f8 * 0.9F, i2));
            ParticleMeshSubmitter.submitSharedBuffer(levelRenderContext.submitNodeCollector(), levelRenderContext.poseStack(), obj3, floats, ints, i4, i5, i6);
        }
    }

    private static LivingEntity target() {
        AttackAuraModule attackAuraModule = (AttackAuraModule)ModuleRegistry.INSTANCE.getByClass(AttackAuraModule.class);
        LivingEntity living = attackAuraModule != null && attackAuraModule.isEnabled() ? attackAuraModule.resolveLivingEntity4() : null;
        if (living == null) {
            living = AimAssistModule.resolveLivingEntity2();
        }

        return living != null && living.isAlive() && !living.isRemoved() ? living : null;
    }

    private void process330(LivingEntity living, LivingEntity living2) {
        if (living != this.livingEntity4) {
            if (this.livingEntity4 != null && this.livingEntity4 != living2 && this.livingEntity4.isDeadOrDying() && this.ratio1584 < 0.0F) {
                this.ratio1584 = 0.0F;
            }

            this.livingEntity4 = living;
        } else if (living != null && living.hurtTime > this.count1170) {
            this.ratio1585 = 0.0F;
        }

        this.count1170 = living == null ? 0 : living.hurtTime;
    }

    private void reset38() {
        for (PetModule$Follower follower : (Iterable<PetModule$Follower>)(Object)(this.table106.values())) {
            follower.enabled467 = false;
            follower.ratio1544 = 0.0F;
        }

        this.livingEntity4 = null;
        this.ratio1582 = 0.0F;
        this.ratio1584 = this.ratio1585 = -1.0F;
    }

    private AnimatedCosmeticAsset model(PetModule.Kind kind) {
        return (AnimatedCosmeticAsset)((java.util.Optional<?>)this.table105.computeIfAbsent(kind, ((Function)((_p0) -> PetModule.readValue913((PetModule.Kind)_p0))))).orElse(null);
    }

    private static Vec3 resolveVec324(double d, double d2, float f, float f2, float f3, int i) {
        float obj = f * (float) (Math.PI / 180.0);
        float f4 = Mth.sin(obj);
        float f5 = Mth.cos(obj);
        float f6 = ratioArray145[i][0] * f3 * f2;
        float f7 = ratioArray145[i][1] * f2;
        return new Vec3(d + f5 * f6 + f4 * f7, 0.0, d2 + f4 * f6 - f5 * f7);
    }

    private static boolean free(ClientLevel level, Vec3 vec, double d) {
        double obj = PetFollowerRenderer.compute78(level, vec.x, d, vec.z);
        return !Double.isNaN(obj) && obj >= d - 1.3;
    }

    private static void process329(float[] floats, int i, int i2, float f) {
        if (i >= 0) {
            floats[i * 9 + i2] = floats[i * 9 + i2] + f;
        }
    }

    private static void process327(float[] floats, int i, float f) {
        if (i >= 0) {
            float obj = Mth.clamp(f * 6.0F, 0.001F, 1.0F);
            floats[i * 9 + 6] = floats[i * 9 + 6] * obj;
            floats[i * 9 + 7] = floats[i * 9 + 7] * Mth.clamp(f, 0.001F, 1.0F);
            floats[i * 9 + 8] = floats[i * 9 + 8] * obj;
        }
    }

    private static int dot(
        float[] floats, float[] floats2, int[] ints, int i, float f, float f2, float f3, Vector3f vector3f, Vector3f vector3f2, float f4, int i2
    ) {
        for (int i3 = 0; i3 < 4; i3++) {
            int obj = i3 != 1 && i3 != 2 ? -1 : 1;
            int i4 = i3 >= 2 ? 1 : -1;
            floats[i * 3] = f + (vector3f.x * obj + vector3f2.x * i4) * f4;
            floats[i * 3 + 1] = f2 + (vector3f.y * obj + vector3f2.y * i4) * f4;
            floats[i * 3 + 2] = f3 + (vector3f.z * obj + vector3f2.z * i4) * f4;
            floats2[i * 2] = obj > 0 ? 1.0F : 0.0F;
            floats2[i * 2 + 1] = i4 > 0 ? 1.0F : 0.0F;
            ints[i++] = i2;
        }

        return i;
    }

    private static double interpolate36(double d) {
        return d * d;
    }

    private static float smooth(float f) {
        f = Mth.clamp(f, 0.0F, 1.0F);
        return f * f * (3.0F - 2.0F * f);
    }

    private static float interpolate35(float f) {
        float obj = Mth.clamp(f, 0.0F, 1.0F) - 1.0F;
        return 1.0F + 2.9F * obj * obj * obj + 1.9F * obj * obj;
    }

    private static Optional lmb_model_0(PetModule.Kind kind) {
        String obj = "/assets/veylance/pet/" + kind.label400;

        try (
            InputStream inputStream = PetModule.class.getResourceAsStream(obj + ".json");
            InputStream inputStream2 = PetModule.class.getResourceAsStream(obj + ".png");
        ) {
            if (inputStream == null || inputStream2 == null) {
                logger7.warn("Pet model {} is missing", kind.label400);
                return Optional.empty();
            } else {
                return Optional.of(AnimatedCosmeticAsset.parse("pet/" + kind.label400, inputStream.readAllBytes(), inputStream2.readAllBytes()));
            }
        } catch (Throwable failure) {
            if (failure instanceof Exception ex) {
                logger7.warn("Unable to load pet model {}", kind.label400, ex);
                return Optional.empty();
            } else {
                throw Exceptions.rethrow(failure);
            }
        }

    }

    public static AnimatedCosmeticAsset readValue925(PetModule petModule, PetModule.Kind kind) {
        return petModule.model(kind);
    }

    public static double readValue926(double d) {
        return interpolate36(d);
    }

    public static SliderSetting readValue927(PetModule petModule) {
        return petModule.sliderSetting66;
    }

    public static float readValue928(PetModule petModule) {
        return petModule.ratio1582;
    }

    public static float readValue929(float f) {
        return smooth(f);
    }

    public static double readValue930(PetModule petModule) {
        return petModule.coord327;
    }

    public static double readValue931(PetModule petModule) {
        return petModule.coord329;
    }

    public static float readValue932(PetModule petModule) {
        return petModule.ratio1583;
    }

    public static void writeValue583(float[] floats, int i, float f) {
        process327(floats, i, f);
    }

    public static float readValue933(PetModule petModule) {
        return petModule.ratio1584;
    }

    public static float readValue934(PetModule petModule) {
        return petModule.ratio1585;
    }

    public static float readValue935(float f) {
        return interpolate35(f);
    }

    public static BooleanSetting readBeamSetting(PetModule petModule) {
        return petModule.beamSetting;
    }

    public static float[][] readValue936() {
        return ratioArray145;
    }

    public static Vec3 readValue937(double d, double d2, float f, float f2, float f3, int i) {
        return resolveVec324(d, d2, f, f2, f3, i);
    }

    public static boolean readValue938(ClientLevel level, Vec3 vec, double d) {
        return free(level, vec, d);
    }

    public static Map readValue939(PetModule petModule) {
        return petModule.table106;
    }

    public static void writeValue585(float[] floats, int i, int i2, float f) {
        process329(floats, i, i2, f);
    }

    public static Optional readValue913(PetModule.Kind kind) {
        return lmb_model_0(kind);
    }

    static {
        Logger logger = LogUtils.getLogger();
        logger7 = logger;
        float[][] floats = new float[4][];
        float[] floats2 = new float[]{1.2F, 1.0F};
        ((Object[])floats)[0] = floats2;
        float[] floats3 = new float[]{0.7F, 1.5F};
        ((Object[])floats)[1] = floats3;
        float[] floats4 = new float[]{0.0F, 1.6F};
        ((Object[])floats)[2] = floats4;
        float[] floats5 = new float[]{0.0F, 0.0F};
        ((Object[])floats)[3] = floats5;
        ratioArray145 = floats;
    }

    public enum Kind {
        CLAUDE("claude", 16748367, 22.0F, 15.0F, 3.3F, -1.0F),
        CODEX("codex", 9434610, 22.0F, 11.75F, 5.4F, 1.0F);

        public final String label400;
        public final int count1168;
        public final float ratio1555;
        public final float ratio1556;
        public final float ratio1557;
        public final float ratio1558;

        Kind(String str, int i, float f, float f2, float f3, float f4) {
            this.label400 = str;
            this.count1168 = i;
            this.ratio1555 = f / 16.0F;
            this.ratio1556 = (f - f2) / 16.0F;
            this.ratio1557 = f3 / 16.0F;
            this.ratio1558 = f4;
        }

        private static PetModule.Kind[] $values() {
            return new PetModule.Kind[]{CLAUDE, CODEX};
        }
    }

}

final class PetModule$Follower {
    public final PetModule this$0;
    public final PetModule.Kind kind3;
    public final CosmeticAnimationState cosmeticAnimationState;
    public boolean enabled467;
    public boolean enabled468;
    public boolean enabled469;
    public boolean enabled470;
    public boolean enabled471;
    public boolean enabled472;
    public float ratio1544;
    public double coord319;
    public double coord320;
    public double coord321;
    public double coord322;
    public double coord323;
    public float ratio1545;
    public float ratio1546;
    public float ratio1547;
    public float ratio1548;
    public float ratio1549;
    public float ratio1550;
    public float ratio1551;
    public float ratio1552;
    public AnimatedCosmeticAsset animatedCosmeticAsset1;
    public Matrix4f[] matrix4fArray;
    public float ratio1553;
    public float ratio1554;
    public int count1167;
    public double coord324;
    public double coord325;
    public double coord326;

    public PetModule$Follower(PetModule petModule, PetModule.Kind kind) {
        Objects.requireNonNull(petModule);
        this.this$0 = petModule;
        super();
        this.cosmeticAnimationState = new CosmeticAnimationState();
        this.ratio1550 = 2.0F;
        this.kind3 = kind;
    }

    public void extract(ClientLevel level, Player player, boolean flag, float f, boolean flag2, float f2, float f3) {
        this.ratio1544 = this.ratio1544 + ((flag ? 1 : 0) - this.ratio1544) * (1.0F - (float)Math.exp(-f2 * 8.0F));
        if (!flag && this.ratio1544 < 0.004F) {
            this.ratio1544 = 0.0F;
            this.enabled467 = false;
        } else {
            AnimatedCosmeticAsset obj = PetModule.readValue925(this.this$0, this.kind3);
            if (obj != null) {
                float scale = player.getScale();
                double d = Mth.lerp(f3, player.xo, player.getX());
                double d2 = Mth.lerp(f3, player.yo, player.getY());
                double d3 = Mth.lerp(f3, player.zo, player.getZ());
                if (!this.enabled467
                    || PetModule.readValue926(d - this.coord319) + PetModule.readValue926(d2 - this.coord320) + PetModule.readValue926(d3 - this.coord321)
                        > PetModule.readValue926(14.0F * scale)) {
                    this.place(level, d, d2, d3, player.getViewYRot(f3), scale, f);
                }

                double obj2 = d - this.coord319;
                double d4 = d3 - this.coord321;
                double d5 = Math.hypot(obj2, d4);
                float f4 = 2.2F * scale;
                if (Math.sqrt(d5 * d5 + PetModule.readValue926(d2 - this.coord320)) > 5.0F * scale) {
                    this.enabled470 = true;
                } else if (this.enabled470 && d5 <= f4) {
                    this.enabled470 = false;
                    this.ratio1550 = 1.0F + 2.0F * ThreadLocalRandom.current().nextFloat();
                }

                if (this.enabled470 || flag2) {
                    this.enabled472 = false;
                    if (flag2) {
                        this.ratio1550 = Math.max(this.ratio1550, 1.5F);
                    }
                } else if (this.enabled472) {
                    if (Math.hypot(this.coord322 - d, this.coord323 - d3) > 4.4F * scale || (this.ratio1551 += f2) > 6.0F) {
                        this.process332();
                    }
                } else if ((this.ratio1550 -= f2) <= 0.0F && !(this.enabled472 = this.check323(level, d, d3, scale))) {
                    this.ratio1550 = 1.0F + ThreadLocalRandom.current().nextFloat();
                }

                double obj3 = this.enabled470 ? d : (this.enabled472 ? this.coord322 : this.coord319);
                double d6 = this.enabled470 ? d3 : (this.enabled472 ? this.coord323 : this.coord321);
                double d7 = obj3 - this.coord319;
                double d8 = d6 - this.coord321;
                double d9 = Math.hypot(d7, d8);
                float f5 = this.enabled470
                    ? (float)Mth.clamp((d5 - f4) * 3.2F, 0.0, 12.0)
                    : (this.enabled472 ? 1.1F * scale * Mth.clamp((float)d9 / 0.6F, 0.35F, 1.0F) : 0.0F);
                this.ratio1546 = this.ratio1546 + (f5 - this.ratio1546) * (1.0F - (float)Math.exp(-f2 * (f5 > this.ratio1546 ? 6 : 9)));
                if (this.ratio1546 < 0.02F) {
                    this.ratio1546 = 0.0F;
                }

                double obj4 = Math.min(Math.max(0.0, d9 - (this.enabled470 ? f4 * 0.8 : 0.0)), this.ratio1546 * f2);
                if (d9 > 1.0E-4 && obj4 > 0.0) {
                    this.coord319 += d7 / d9 * obj4;
                    this.coord321 += d8 / d9 * obj4;
                }

                if (this.enabled472 && d9 - obj4 < 0.06) {
                    this.process332();
                }

                float obj5 = f2 > 0.0F ? (float)(obj4 / f2) : 0.0F;
                this.process331(f, scale, f2);
                this.settle(level, d2, f2);
                float f6 = 0.7F
                    * PetModule.readValue927(this.this$0).getValue().intValue()
                    / 100.0F
                    * scale
                    * (1.0F + 0.2F * PetModule.readValue929(PetModule.readValue928(this.this$0)));
                this.coord324 = this.coord319;
                this.coord325 = this.coord320 + this.kind3.ratio1556 * f6;
                this.coord326 = this.coord321;
                float f7;
                float f8;
                if (flag2) {
                    f7 = (float)Math.toDegrees(
                        Math.atan2(-(PetModule.readValue930(this.this$0) - this.coord324), PetModule.readValue931(this.this$0) - this.coord326)
                    );
                    f8 = 12.0F;
                    this.enabled471 = false;
                } else if (obj5 > 0.3F && d9 > 0.001) {
                    f7 = (float)Math.toDegrees(Math.atan2(-d7, d8));
                    f8 = 10.0F;
                    this.enabled471 = false;
                    this.ratio1552 = 0.0F;
                } else {
                    this.ratio1552 += f2;
                    f7 = d5 > 0.3 ? (float)Math.toDegrees(Math.atan2(-obj2, d4)) : this.ratio1545;
                    float f9 = Math.abs(Mth.wrapDegrees(f7 - this.ratio1545));
                    if (f9 > 45.0F) {
                        this.enabled471 = true;
                    } else if (f9 < 4.0F) {
                        this.enabled471 = false;
                    }

                    f8 = this.enabled471 && this.ratio1552 > 0.8F ? 3.5F : 0.0F;
                }

                this.ratio1545 = Mth.wrapDegrees(this.ratio1545 + Mth.wrapDegrees(f7 - this.ratio1545) * (1.0F - (float)Math.exp(-f2 * f8)));
                this.ratio1548 = this.ratio1548 + (Math.min(1.0F, obj5 / 1.6F) - this.ratio1548) * (1.0F - (float)Math.exp(-f2 * 10.0F));
                this.ratio1549 = (this.ratio1549 + f2 * (6.0F + obj5 * 2.4F)) % (float) (Math.PI * 2);
                float[] floats = this.cosmeticAnimationState
                    .evaluate(
                        obj,
                        "target",
                        PetModule.readValue932(this.this$0),
                        "idle",
                        PetModule.readValue932(this.this$0),
                        PetModule.readValue928(this.this$0),
                        null,
                        PetModule.readValue932(this.this$0)
                    );
                PetModule.writeValue583(floats, obj.computeIndex71("eyes"), 1.0F - PetModule.readValue928(this.this$0) * 2.2F);
                PetModule.writeValue583(floats, obj.computeIndex71("eyes_aim"), PetModule.readValue928(this.this$0) * 2.2F - 1.2F);
                if (PetModule.readValue933(this.this$0) >= 0.0F) {
                    this.cosmeticAnimationState.add(obj, "happy", PetModule.readValue933(this.this$0) / 1.1F, 1.0F);
                }

                if (PetModule.readValue934(this.this$0) >= 0.0F) {
                    this.cosmeticAnimationState.add(obj, "strike", PetModule.readValue934(this.this$0) / 0.32F, 1.0F);
                }

                this.walk(floats, obj);
                this.animatedCosmeticAsset1 = obj;
                this.matrix4fArray = CosmeticAnimationState.resolveMatrix4f(obj, floats, false);
                this.ratio1553 = f6 * PetModule.readValue935(this.ratio1544);
                this.ratio1554 = PetModule.readBeamSetting(this.this$0).getValue() && flag2
                    ? PetModule.readValue929((PetModule.readValue928(this.this$0) - 0.55F) / 0.45F) * this.ratio1544
                    : 0.0F;
                this.count1167 = LightCoordsUtil.getLightCoords(level, BlockPos.containing(this.coord324, this.coord325, this.coord326));
                this.enabled468 = true;
            }
        }
    }

    private void place(ClientLevel level, double d, double d2, double d3, float f, float f2, float f3) {
        int obj = PetModule.readValue936().length - 1;

        for (int i = 0; i < PetModule.readValue936().length - 1; i++) {
            if (PetModule.readValue938(level, PetModule.readValue937(d, d3, f, f2, f3, i), d2)) {
                obj = i;
                break;
            }
        }

        Vec3 obj2 = PetModule.readValue937(d, d3, f, f2, f3, obj);
        this.coord319 = obj2.x;
        this.coord321 = obj2.z;
        double d4 = PetFollowerRenderer.compute78(level, this.coord319, d2, this.coord321);
        this.coord320 = Double.isNaN(d4) ? d2 : d4;
        this.ratio1545 = f;
        this.ratio1546 = this.ratio1547 = this.ratio1548 = 0.0F;
        this.enabled469 = this.enabled470 = this.enabled471 = this.enabled472 = false;
        this.ratio1550 = 1.5F;
        this.enabled467 = true;
    }

    private void process332() {
        this.enabled472 = false;
        this.ratio1550 = 2.5F + 5.0F * ThreadLocalRandom.current().nextFloat();
    }

    private boolean check323(ClientLevel level, double d, double d2, float f) {
        ThreadLocalRandom obj = ThreadLocalRandom.current();

        for (int i = 0; i < 8; i++) {
            double obj2 = obj.nextDouble() * (float) (Math.PI * 2);
            double d3 = Mth.lerp(obj.nextDouble(), 1.4F, 3.6F) * f;
            double d4 = d + Math.cos(obj2) * d3;
            double d5 = d2 + Math.sin(obj2) * d3;
            double d6 = Math.hypot(d4 - this.coord319, d5 - this.coord321);
            if (!(d6 < 0.8 * f) && !(d6 > 4.0F * f) && this.check324(level, d4, d5, d6)) {
                this.coord322 = d4;
                this.coord323 = d5;
                this.ratio1551 = 0.0F;
                return true;
            }
        }

        return false;
    }

    private boolean check324(ClientLevel level, double d, double d2, double d3) {
        int obj = Math.max(1, (int)Math.ceil(d3 / 0.4));
        double d4 = this.coord320;
        int i = 1;

        while (i <= obj) {
            double obj2 = (double)i / obj;
            double d5 = Mth.lerp(obj2, this.coord319, d);
            double d6 = Mth.lerp(obj2, this.coord321, d2);
            double d7 = PetFollowerRenderer.compute78(level, d5, d4, d6);
            if (!Double.isNaN(d7) && !(d7 > d4 + 1.05) && !(d7 < d4 - 1.3)) {
                BlockPos obj3 = BlockPos.containing(d5, d7 + 0.05, d6);
                if (level.getFluidState(obj3).isEmpty() && level.getFluidState(obj3.below()).isEmpty()) {
                    d4 = d7;
                    i++;
                    continue;
                }

                return false;
            }

            return false;
        }

        return true;
    }

    private void process331(float f, float f2, float f3) {
        for (PetModule$Follower follower : (Iterable<PetModule$Follower>)(Object)PetModule.readValue939(this.this$0).values()) {
            if (follower != this && follower.enabled467 && !(follower.ratio1544 <= 0.0F)) {
                double obj = this.coord319 - follower.coord319;
                double d = this.coord321 - follower.coord321;
                double d2 = Math.hypot(obj, d);
                double d3 = 0.8F * f2;
                if (!(d2 >= d3)) {
                    if (d2 < 0.001) {
                        obj = f;
                        d = 0.0;
                        d2 = 1.0;
                    }

                    double obj2 = (d3 - Math.min(d2, d3)) * 0.5 * (1.0 - Math.exp(-f3 * 10.0F));
                    this.coord319 += obj / d2 * obj2;
                    this.coord321 += d / d2 * obj2;
                }
            }
        }
    }

    private void settle(ClientLevel level, double d, float f) {
        double obj = PetFollowerRenderer.compute78(level, this.coord319, Math.max(this.coord320, Math.min(d, this.coord320 + 3.0)), this.coord321);
        if (Double.isNaN(obj)) {
            this.coord320 = this.coord320 + (d - this.coord320) * (1.0F - (float)Math.exp(-f * 8.0F));
            this.ratio1547 = 0.0F;
            this.enabled469 = true;
        } else if (!this.enabled469 && obj > this.coord320 + 0.05) {
            this.ratio1547 = (float)Math.sqrt(48.0 * (obj - this.coord320 + 0.3));
            this.enabled469 = true;
        } else if (!this.enabled469 && !(this.coord320 > obj + 0.02)) {
            this.coord320 = obj;
        } else {
            this.ratio1547 -= 24.0F * f;
            this.coord320 = this.coord320 + this.ratio1547 * f;
            this.enabled469 = true;
            if (this.ratio1547 <= 0.0F && this.coord320 <= obj) {
                this.coord320 = obj;
                this.ratio1547 = 0.0F;
                this.enabled469 = false;
            }
        }
    }

    private void walk(float[] floats, AnimatedCosmeticAsset animatedCosmeticAsset) {
        float obj = Mth.sin(this.ratio1549) * 38.0F * (float) (Math.PI / 180.0) * this.ratio1548;
        float f = Math.abs(Mth.sin(this.ratio1549)) * 0.9F * this.ratio1548;
        int i = animatedCosmeticAsset.computeIndex71("body");
        if (i >= 0) {
            floats[i * 9] = (6.0F * this.ratio1548 - 4.0F * PetModule.readValue928(this.this$0)) * (float) (Math.PI / 180.0);
            floats[i * 9 + 4] = Math.min(0.0F, floats[i * 9 + 4]) - f;
        }

        PetModule.writeValue585(floats, animatedCosmeticAsset.computeIndex71("leg_fl"), 0, obj);
        PetModule.writeValue585(floats, animatedCosmeticAsset.computeIndex71("leg_br"), 0, obj);
        PetModule.writeValue585(floats, animatedCosmeticAsset.computeIndex71("leg_fr"), 0, -obj);
        PetModule.writeValue585(floats, animatedCosmeticAsset.computeIndex71("leg_bl"), 0, -obj);
        PetModule.writeValue585(floats, animatedCosmeticAsset.computeIndex71("leg_l"), 0, obj);
        PetModule.writeValue585(floats, animatedCosmeticAsset.computeIndex71("leg_r"), 0, -obj);
        float f2 = Mth.sin(this.ratio1549) * 25.0F * (float) (Math.PI / 180.0) * this.ratio1548 * (1.0F - PetModule.readValue928(this.this$0));
        int i2 = animatedCosmeticAsset.computeIndex71("arm_l");
        int i3 = animatedCosmeticAsset.computeIndex71("arm_r");
        if (this.kind3 == PetModule.Kind.CODEX) {
            PetModule.writeValue585(floats, i2, 0, -f2);
            PetModule.writeValue585(floats, i3, 0, f2);
        } else {
            PetModule.writeValue585(floats, i2, 1, f2);
            PetModule.writeValue585(floats, i3, 1, f2);
        }
    }

    public void submit(LevelRenderContext levelRenderContext, Vec3 vec) {
        PoseStack obj = levelRenderContext.poseStack();
        obj.pushPose();
        obj.translate(this.coord319 - vec.x, this.coord320 - vec.y, this.coord321 - vec.z);
        obj.rotateDegrees(Axis.YP, 180.0F - this.ratio1545);
        obj.scale(-this.ratio1553, -this.ratio1553, this.ratio1553);
        obj.translate(0.0F, -this.kind3.ratio1555, 0.0F);
        AnimatedCosmeticMeshRenderer.submit(this.animatedCosmeticAsset1, this.matrix4fArray, -1, obj, levelRenderContext.submitNodeCollector(), this.count1167);
        obj.popPose();
    }
}
