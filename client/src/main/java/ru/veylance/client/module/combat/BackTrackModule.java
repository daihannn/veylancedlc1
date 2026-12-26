package ru.veylance.client.module.combat;
import ru.veylance.client.module.combat.killaura.AttackAuraModule;
import ru.veylance.client.util.BackTrackGeometry;
import ru.veylance.client.module.BooleanSetting;
import ru.veylance.client.module.ChoiceSetting;
import ru.veylance.client.module.ClientModule;
import ru.veylance.client.util.ClientRenderTypes;
import ru.veylance.client.util.FakePlayerEntity;
import ru.veylance.client.util.FriendsManager;
import ru.veylance.client.module.player.GodModeModule;
import ru.veylance.client.module.ModuleCategory;
import ru.veylance.client.module.ModuleRegistry;
import ru.veylance.client.util.ModuleSuspension;
import ru.veylance.client.util.RenderColors;
import ru.veylance.client.module.Setting;
import ru.veylance.client.module.SliderSetting;

import com.mojang.blaze3d.vertex.PoseStack;
import it.unimi.dsi.fastutil.ints.IntList;
import java.lang.reflect.Array;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.BooleanSupplier;
import java.util.function.Function;
import java.util.function.Predicate;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.network.Connection;
import net.minecraft.network.PacketListener;
import net.minecraft.network.PacketProcessor;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.common.ClientboundDisconnectPacket;
import net.minecraft.network.protocol.common.ClientboundKeepAlivePacket;
import net.minecraft.network.protocol.common.ClientboundPingPacket;
import net.minecraft.network.protocol.game.ClientboundBundlePacket;
import net.minecraft.network.protocol.game.ClientboundEntityPositionSyncPacket;
import net.minecraft.network.protocol.game.ClientboundExplodePacket;
import net.minecraft.network.protocol.game.ClientboundLoginPacket;
import net.minecraft.network.protocol.game.ClientboundMoveEntityPacket;
import net.minecraft.network.protocol.game.ClientboundPlayerChatPacket;
import net.minecraft.network.protocol.game.ClientboundPlayerPositionPacket;
import net.minecraft.network.protocol.game.ClientboundRemoveEntitiesPacket;
import net.minecraft.network.protocol.game.ClientboundRespawnPacket;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.network.protocol.game.ClientboundSetHealthPacket;
import net.minecraft.network.protocol.game.ClientboundSystemChatPacket;
import net.minecraft.network.protocol.game.ClientboundTeleportEntityPacket;
import net.minecraft.network.protocol.game.VecDeltaCodec;
import net.minecraft.network.protocol.ping.ClientboundPongResponsePacket;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PositionMoveRotation;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import ru.veylance.mixin.ClientboundMoveEntityPacketAccessor;
import ru.veylance.client.util.RecordSupport;
import ru.veylance.client.util.Exceptions;

public final class BackTrackModule extends ClientModule {
    private static final int count493 = 4096;
    private static final long stamp141 = 4500000000L;
    private static final int count494 = 220;
    private static final int count495 = 2048;
    private static final double coord53 = 2.98;
    private static final double coord54 = 0.2;
    private static final double coord55 = 0.25;
    private static final double coord56 = 0.08;
    private static volatile BackTrackModule backTrackModule1;
    private final ChoiceSetting modeSetting;
    private final SliderSetting packetDelaySetting;
    private final SliderSetting targetDistanceSetting;
    private final BooleanSetting longHoldSetting;
    private final SliderSetting holdTimeSetting;
    private final SliderSetting holdCooldownSetting;
    private final SliderSetting minRangeSetting;
    private final SliderSetting maxRangeSetting;
    private final SliderSetting recoilSetting;
    private final BooleanSetting strictReachSetting;
    private final BooleanSetting onlyAuraTargetSetting;
    private final BooleanSetting onlyRetreatingSetting;
    private final BooleanSetting flushOnApproachSetting;
    private final BooleanSetting flushOnKnockbackSetting;
    private final BooleanSetting showRealPositionSetting;
    private boolean enabled167;
    private final ConcurrentLinkedQueue concurrentLinkedQueue2;
    private final AtomicInteger atomicInteger1;
    private volatile boolean enabled168;
    private volatile boolean enabled169;
    private volatile boolean enabled170;
    private volatile boolean enabled171;
    private long stamp142;
    private long stamp143;
    private volatile int count496;
    private volatile int count497;
    private static volatile long stamp144;
    private int count498;
    private Object state214;
    private int count499;
    private Object state215;
    private long stamp145;
    private long stamp146;
    private Vec3 position3;
    private double coord57;
    private double coord58;
    private double coord59;
    private double coord60;
    private double coord61;
    private double coord62;
    private boolean enabled172;
    private float ratio1037;
    private long stamp147;
    private static final int[][] countArray26;

    public BackTrackModule() {
        super("backtrack", "BackTrack", ModuleCategory.COMBAT, "hud-sword", 0.0F, false);
        List list = List.of("Default", "SpookyTime", "FunTime");
        this.modeSetting = (ChoiceSetting)this.addSetting(new ChoiceSetting("mode", "Mode", list, "FunTime"));
        this.packetDelaySetting = (SliderSetting)this.addSetting(new SliderSetting("delay", "Packet delay", 50, 1500, 10, 120, "ms"));
        this.targetDistanceSetting = (SliderSetting)this.addSetting(new SliderSetting("range", "Target distance", 30, 120, 1, 60, "blocks", 10));
        this.longHoldSetting = (BooleanSetting)this.addSetting(new BooleanSetting("ftLongHold", "Long hold", false));
        this.holdTimeSetting = (SliderSetting)this.addSetting(new SliderSetting("ftHoldTime", "Hold time", 5, 100, 5, 50, "s", 10));
        this.holdCooldownSetting = (SliderSetting)this.addSetting(new SliderSetting("ftHoldCooldown", "Hold cooldown", 50, 1000, 50, 250, "ms"));
        this.minRangeSetting = (SliderSetting)this.addSetting(new SliderSetting("ftMinRange", "Min range", 0, 40, 1, 0, "blocks", 10));
        this.maxRangeSetting = (SliderSetting)this.addSetting(new SliderSetting("ftMaxRange", "Max range", 30, 60, 1, 60, "blocks", 10));
        this.recoilSetting = (SliderSetting)this.addSetting(new SliderSetting("ftRecoil", "Recoil", 0, 500, 20, 500, "ms"));
        this.strictReachSetting = (BooleanSetting)this.addSetting(new BooleanSetting("ftStrictReach", "Strict reach", true));
        this.onlyAuraTargetSetting = (BooleanSetting)this.addSetting(new BooleanSetting("ftOnlyAura", "Only aura target", true));
        this.onlyRetreatingSetting = (BooleanSetting)this.addSetting(new BooleanSetting("ftOnlyRetreating", "Only retreating", false));
        this.flushOnApproachSetting = (BooleanSetting)this.addSetting(new BooleanSetting("ftFlushApproach", "Flush on approach", true));
        this.flushOnKnockbackSetting = (BooleanSetting)this.addSetting(new BooleanSetting("ftFlushKnockback", "Flush on knockback", true));
        this.showRealPositionSetting = (BooleanSetting)this.addSetting(new BooleanSetting("showReal", "Show real position", true));
        this.concurrentLinkedQueue2 = new ConcurrentLinkedQueue();
        this.atomicInteger1 = new AtomicInteger();
        this.count496 = -1;
        this.count497 = -1;
        this.count498 = -1;
        this.count499 = -1;
        this.position3 = Vec3.ZERO;
        SliderSetting packetDelaySetting = this.packetDelaySetting;
        BooleanSupplier booleanSupplier = resolveBooleanSupplier41(this);
        packetDelaySetting.setVisibility(booleanSupplier);
        SliderSetting targetDistanceSetting = this.targetDistanceSetting;
        BooleanSupplier booleanSupplier2 = resolveBooleanSupplier53(this);
        targetDistanceSetting.setVisibility(booleanSupplier2);
        BooleanSetting longHoldSetting = this.longHoldSetting;
        BooleanSupplier booleanSupplier3 = resolveBooleanSupplier20(this);
        longHoldSetting.setVisibility(booleanSupplier3);
        SliderSetting holdTimeSetting = this.holdTimeSetting;
        BooleanSupplier booleanSupplier4 = resolveBooleanSupplier13(this);
        holdTimeSetting.setVisibility(booleanSupplier4);
        SliderSetting holdCooldownSetting = this.holdCooldownSetting;
        BooleanSupplier booleanSupplier5 = resolveBooleanSupplier14(this);
        holdCooldownSetting.setVisibility(booleanSupplier5);
        SliderSetting minRangeSetting = this.minRangeSetting;
        SliderSetting maxRangeSetting = this.maxRangeSetting;
        SliderSetting recoilSetting = this.recoilSetting;

        for (Object obj : List.of(minRangeSetting, maxRangeSetting, recoilSetting)) {
            SliderSetting obj2 = (SliderSetting)obj;
            BooleanSupplier booleanSupplier6 = resolveBooleanSupplier46(this);
            obj2.setVisibility(booleanSupplier6);
        }

        BooleanSetting strictReachSetting = this.strictReachSetting;
        BooleanSetting onlyAuraTargetSetting = this.onlyAuraTargetSetting;
        BooleanSetting onlyRetreatingSetting = this.onlyRetreatingSetting;
        BooleanSetting flushOnApproachSetting = this.flushOnApproachSetting;
        BooleanSetting flushOnKnockbackSetting = this.flushOnKnockbackSetting;

        for (Object obj3 : List.of(strictReachSetting, onlyAuraTargetSetting, onlyRetreatingSetting, flushOnApproachSetting, flushOnKnockbackSetting)) {
            BooleanSetting obj4 = (BooleanSetting)obj3;
            BooleanSupplier booleanSupplier7 = resolveBooleanSupplier27(this);
            obj4.setVisibility(booleanSupplier7);
        }

        Setting[] obj5 = new Setting[14];
        ChoiceSetting modeSetting = this.modeSetting;
        obj5[0] = modeSetting;
        SliderSetting packetDelaySetting2 = this.packetDelaySetting;
        obj5[1] = packetDelaySetting2;
        BooleanSetting longHoldSetting2 = this.longHoldSetting;
        obj5[2] = longHoldSetting2;
        SliderSetting holdTimeSetting2 = this.holdTimeSetting;
        obj5[3] = holdTimeSetting2;
        SliderSetting holdCooldownSetting2 = this.holdCooldownSetting;
        obj5[4] = holdCooldownSetting2;
        SliderSetting minRangeSetting2 = this.minRangeSetting;
        obj5[5] = minRangeSetting2;
        SliderSetting maxRangeSetting2 = this.maxRangeSetting;
        obj5[6] = maxRangeSetting2;
        SliderSetting recoilSetting2 = this.recoilSetting;
        obj5[7] = recoilSetting2;
        BooleanSetting strictReachSetting2 = this.strictReachSetting;
        obj5[8] = strictReachSetting2;
        BooleanSetting onlyAuraTargetSetting2 = this.onlyAuraTargetSetting;
        obj5[9] = onlyAuraTargetSetting2;
        BooleanSetting onlyRetreatingSetting2 = this.onlyRetreatingSetting;
        obj5[10] = onlyRetreatingSetting2;
        BooleanSetting flushOnApproachSetting2 = this.flushOnApproachSetting;
        obj5[11] = flushOnApproachSetting2;
        BooleanSetting flushOnKnockbackSetting2 = this.flushOnKnockbackSetting;
        obj5[12] = flushOnKnockbackSetting2;
        BooleanSetting showRealPositionSetting = this.showRealPositionSetting;
        obj5[13] = showRealPositionSetting;

        for (Object obj6 : List.of(obj5)) {
            Setting obj7 = (Setting)obj6;
            Runnable task = resolveRunnable50(this);
            obj7.setChangeListener(task);
        }

        backTrackModule1 = this;
    }

    public ChoiceSetting resolveChoiceSetting6() {
        Object obj = this;
        return (ChoiceSetting)(((BackTrackModule)obj).modeSetting);
        }

    public SliderSetting resolveSliderSetting18() {
        return (SliderSetting)resolveObject690(this);
    }

    public SliderSetting resolveSliderSetting19() {
        Object obj = this;
        return (SliderSetting)(((BackTrackModule)obj).targetDistanceSetting);
        }

    public BooleanSetting resolveBooleanSetting23() {
        Object obj = this;
        return (BooleanSetting)(((BackTrackModule)obj).showRealPositionSetting);
        }

    public boolean check82() {
        return runStep239(this);
    }

    public static void process150(long l) {
        long obj = Math.max(0L, l);
        stamp144 = obj;
        }

    public static void process152() {
        stamp144 = 0L;
        }

    public static void process151(LivingEntity var0_arg) {
        Object obj = var0_arg;
        BackTrackModule backTrackModule = backTrackModule1;
        if (backTrackModule != null && backTrackModule.isEnabled()) {
            Object modeValue = backTrackModule.modeSetting.getValue();
            if ("SpookyTime".equals(modeValue)) {
                boolean obj2 = obj instanceof Player;
                Player player;
                if (obj2) {
                    player = (Player)obj;
                } else {
                    player = null;
                }

                if (backTrackModule.state214 == player) {
                    return;
                }

                backTrackModule.state214 = player;
                execStep299(backTrackModule);
                Minecraft minecraft = Minecraft.getInstance();
                evalCheck150(backTrackModule, minecraft, player);
                return;
            }
        }
        }

    public static boolean isValid4(LivingEntity var0_arg) {
        Object obj = var0_arg;
        BackTrackModule backTrackModule = backTrackModule1;
        if (obj == null || backTrackModule == null) {
            return false;
        }

        if (!backTrackModule.isEnabled()) {
            return false;
        }

        Object modeValue = backTrackModule.modeSetting.getValue();
        if (!"SpookyTime".equals(modeValue)) {
            return false;
        }

        if (backTrackModule.state215 == null) {
            return false;
        }

        if (backTrackModule.state214 != obj) {
            return false;
        }

        int obj2 = backTrackModule.count498;
        int id = ((LivingEntity)obj).getId();
        return obj2 == id;
        }

    public static AABB resolveAABB(LivingEntity var0_arg) {
        Object obj = var0_arg;
        BackTrackModule backTrackModule = backTrackModule1;
        if (obj != null && backTrackModule != null && backTrackModule.isEnabled()) {
            Object modeValue = backTrackModule.modeSetting.getValue();
            if ("SpookyTime".equals(modeValue) && backTrackModule.state215 != null && backTrackModule.state214 == obj) {
                int obj2 = backTrackModule.count498;
                int id = ((LivingEntity)obj).getId();
                if (obj2 == id) {
                    return (AABB)(backTrackModule.state215);
                }
            }
        }

        return (AABB)(((LivingEntity)obj).getBoundingBox());
        }

    public static boolean check79(Connection var0_arg, Packet var1_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        Object obj3 = resolveObject90(obj, obj2);
        return obj3 == null;
        }

    public static Packet resolvePacket(Connection connection, Packet packet) {
        return (Packet)resolveObject90(connection, packet);
    }

    public static void update50(Minecraft var0_arg) {
        Object obj = var0_arg;
        BackTrackModule backTrackModule = backTrackModule1;
        if (backTrackModule != null) {
            execStep606(backTrackModule, obj);
        }
        }

    private boolean check80() {
        return runStep261(this);
    }

    private boolean check81() {
        return runStep201(this);
    }

    @Override
    public void tick(Minecraft mc) {
        tickImpl(this, mc);
    }

    @Override
    protected void onEnable() {
        Object instance = this;
        execStep80(instance);
        ((BackTrackModule)instance).enabled168 = false;
        ((BackTrackModule)instance).state214 = null;
        ((BackTrackModule)instance).count499 = -1;
        ((BackTrackModule)instance).count496 = -1;
        execStep299(instance);
        Vec3 zero = Vec3.ZERO;
        ((BackTrackModule)instance).position3 = zero;
        ((BackTrackModule)instance).enabled171 = false;
        long l = System.nanoTime();
        ((BackTrackModule)instance).stamp143 = l;
        ((BackTrackModule)instance).stamp142 = l;
        }

    @Override
    protected void onDisable() {
        onDisableImpl(this);
    }

    public void process153(LevelRenderContext var1_arg) {
        Object obj = this;
        Object obj2 = var1_arg;
        Object obj3 = obj;
        if (!ModuleSuspension.isSuspended()) {
            Minecraft minecraft = Minecraft.getInstance();
            long l = System.nanoTime();
            int i = Long.compare(((BackTrackModule)obj).stamp147, 0L);
            float f;
            if (i == 0) {
                f = 0.016666668F;
            } else {
                long obj4 = ((BackTrackModule)obj).stamp147;
                float f2 = (float)(l - obj4) / 1.0E9F;
                f = Math.min(0.05F, f2);
            }

            ((BackTrackModule)obj).stamp147 = l;
            Object obj5 = null;
            Object modeValue = ((BackTrackModule)obj).modeSetting.getValue();
            boolean flag = "SpookyTime".equals(modeValue);
            if (((BackTrackModule)obj).isEnabled()) {
                Object showRealPositionValue = ((BackTrackModule)obj).showRealPositionSetting.getValue();
                if ((Boolean)showRealPositionValue && minecraft.level != null) {
                    if (flag) {
                        ModuleRegistry instance = ModuleRegistry.INSTANCE;
                        Class<AttackAuraModule> clazz = AttackAuraModule.class;
                        AttackAuraModule attackAuraModule = (AttackAuraModule)instance.getByClass(clazz);
                        if (attackAuraModule != null
                            && attackAuraModule.isEnabled()
                            && ((BackTrackModule)obj).state215 != null
                            && ((BackTrackModule)obj).count498 >= 0) {
                            obj5 = ((BackTrackModule)obj).state215;
                        }
                    } else if (runStep239(obj)) {
                        double obj6 = ((BackTrackModule)obj).position3.lengthSqr();
                        int i2 = obj6 != 0.0025 ? (!Double.isNaN(obj6) && !Double.isNaN(0.0025) ? Double.compare(obj6, 0.0025) : -1) : 0;
                        if (i2 > 0) {
                            ClientLevel level = minecraft.level;
                            int i3 = ((BackTrackModule)obj).count499;
                            Entity entity = level.getEntity(i3);
                            boolean flag2 = entity instanceof LivingEntity;
                            if (flag2) {
                                AABB boundingBox = ((LivingEntity)entity).getBoundingBox();
                                Vec3 vec = ((BackTrackModule)obj).position3;
                                obj5 = boundingBox.move(vec);
                            }
                        }
                    }
                }
            }

            float obj7 = ((BackTrackModule)obj).ratio1037;
            byte b;
            if (obj5 != null) {
                b = 1;
            } else {
                b = 0;
            }

            float obj8 = b;
            float f3 = ((BackTrackModule)obj).ratio1037;
            float f4 = obj8 - f3;
            float f5 = (float)Math.exp(-f * 14.0F);
            float f6 = 1.0F - f5;
            float f7 = f4 * f6;
            float f8 = obj7 + f7;
            ((BackTrackModule)obj).ratio1037 = f8;
            if (obj5 != null) {
                double obj10;
                label144: {
                    if (((BackTrackModule)obj).enabled172) {
                        float obj9 = ((BackTrackModule)obj).ratio1037;
                        int i4 = obj9 != 0.05F ? (!Float.isNaN(obj9) && !Float.isNaN(0.05F) ? Float.compare(obj9, 0.05F) : 1) : 0;
                        if (i4 >= 0) {
                            double obj11 = Math.exp(-f * 20.0);
                            obj10 = 1.0 - obj11;
                            break label144;
                        }
                    }

                    obj10 = 1.0;
                }

                double obj12 = ((BackTrackModule)obj).coord57;
                double minX = ((AABB)obj5).minX;
                double d = ((BackTrackModule)obj).coord57;
                double d2 = (minX - d) * obj10;
                double d3 = obj12 + d2;
                ((BackTrackModule)obj).coord57 = d3;
                double d4 = ((BackTrackModule)obj).coord58;
                double minY = ((AABB)obj5).minY;
                double d5 = ((BackTrackModule)obj).coord58;
                double d6 = (minY - d5) * obj10;
                double d7 = d4 + d6;
                ((BackTrackModule)obj).coord58 = d7;
                double d8 = ((BackTrackModule)obj).coord59;
                double minZ = ((AABB)obj5).minZ;
                double d9 = ((BackTrackModule)obj).coord59;
                double d10 = (minZ - d9) * obj10;
                double d11 = d8 + d10;
                ((BackTrackModule)obj).coord59 = d11;
                double d12 = ((BackTrackModule)obj).coord60;
                double maxX = ((AABB)obj5).maxX;
                double d13 = ((BackTrackModule)obj).coord60;
                double d14 = (maxX - d13) * obj10;
                double d15 = d12 + d14;
                ((BackTrackModule)obj).coord60 = d15;
                double d16 = ((BackTrackModule)obj).coord61;
                double maxY = ((AABB)obj5).maxY;
                double d17 = ((BackTrackModule)obj).coord61;
                double d18 = (maxY - d17) * obj10;
                double d19 = d16 + d18;
                ((BackTrackModule)obj).coord61 = d19;
                double d20 = ((BackTrackModule)obj).coord62;
                double maxZ = ((AABB)obj5).maxZ;
                double d21 = ((BackTrackModule)obj).coord62;
                double d22 = (maxZ - d21) * obj10;
                double d23 = d20 + d22;
                ((BackTrackModule)obj).coord62 = d23;
                ((BackTrackModule)obj).enabled172 = true;
            }

            if (((BackTrackModule)obj).enabled172) {
                float obj13 = ((BackTrackModule)obj).ratio1037;
                int i5 = obj13 != 0.004F ? (!Float.isNaN(obj13) && !Float.isNaN(0.004F) ? Float.compare(obj13, 0.004F) : 1) : 0;
                if (i5 >= 0) {
                    Vec3 pos = ((LevelRenderContext)obj2).levelState().cameraRenderState.pos;
                    float[] floats = new float[24];

                    for (int i6 = 0; i6 < 8; i6++) {
                        int obj14 = i6 * 3;
                        int i7 = i6 & 4;
                        double d24;
                        if (i7 == 0) {
                            d24 = ((BackTrackModule)obj3).coord57;
                        } else {
                            d24 = ((BackTrackModule)obj3).coord60;
                        }

                        double x = pos.x;
                        float f9 = (float)(d24 - x);
                        floats[obj14] = f9;
                        int i8 = i6 * 3 + 1;
                        int i9 = i6 & 2;
                        double d25;
                        if (i9 == 0) {
                            d25 = ((BackTrackModule)obj3).coord58;
                        } else {
                            d25 = ((BackTrackModule)obj3).coord61;
                        }

                        double y = pos.y;
                        float f10 = (float)(d25 - y);
                        floats[i8] = f10;
                        int i10 = i6 * 3 + 2;
                        int i11 = i6 & 1;
                        double d26;
                        if (i11 == 0) {
                            d26 = ((BackTrackModule)obj3).coord59;
                        } else {
                            d26 = ((BackTrackModule)obj3).coord62;
                        }

                        double z = pos.z;
                        float f11 = (float)(d26 - z);
                        floats[i10] = f11;
                    }

                    float[] obj15 = new float[72];
                    float[] floats2 = new float[48];
                    int[] ints = new int[24];
                    float f12 = ((BackTrackModule)obj3).ratio1037 * 0.85F;
                    int i12 = RenderColors.themeRgbPair()[0];
                    int i13 = RenderColors.withOpacity(f12, i12);
                    int i14 = 0;
                    int[][] ints2 = countArray26;
                    int length = Array.getLength(ints2);

                    for (int i15 = 0; i15 < length; i15++) {
                        Object obj16 = ((Object[])ints2)[i15];

                        for (int i16 = 0; i16 < 4; i16++) {
                            int obj17 = ((int[])obj16)[i16];
                            int i17 = i14 * 3;
                            int i18 = obj17 * 3;
                            float f13 = floats[i18];
                            obj15[i17] = f13;
                            int i19 = i14 * 3 + 1;
                            int i20 = obj17 * 3 + 1;
                            float f14 = floats[i20];
                            obj15[i19] = f14;
                            int i21 = i14 * 3 + 2;
                            int i22 = obj17 * 3 + 2;
                            float f15 = floats[i22];
                            obj15[i21] = f15;
                            int i23 = i14 * 2;
                            float f16;
                            if (i16 != 1 && i16 != 2) {
                                f16 = 0.0F;
                            } else {
                                f16 = 1.0F;
                            }

                            floats2[i23] = f16;
                            obj17 = i14 * 2 + 1;
                            float f17;
                            if (i16 >= 2) {
                                f17 = 1.0F;
                            } else {
                                f17 = 0.0F;
                            }

                            floats2[obj17] = f17;
                            i18 = i14++;
                            ints[i18] = i13;
                        }
                    }

                    SubmitNodeCollector obj18 = ((LevelRenderContext)obj2).submitNodeCollector();
                    PoseStack poseStack2 = ((LevelRenderContext)obj2).poseStack();
                    RenderType renderType = ClientRenderTypes.glowCube();
                    ClientRenderTypes.submitQuads(obj18, poseStack2, renderType, obj15, floats2, ints, 0, i14);
                    return;
                }
            }
        }

        }

    private static boolean lmb_funTimeTarget_0(Minecraft var0_arg, LocalPlayer var1_arg, LivingEntity var2_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        Object obj3 = var2_arg;
        return runStep111(obj, obj2, obj3);
        }

    private static Boolean lmb_isSelfKnockback_0(Vec3 var0_arg) {
        Object obj = var0_arg;
        double d = ((Vec3)obj).lengthSqr();
        int i = d != 0.0 ? (!Double.isNaN(d) && !Double.isNaN(0.0) ? Double.compare(d, 0.0) : -1) : 0;
        boolean flag = i > 0;
        return (Boolean)(flag);
        }

    private void lmb_new_2() {
        Object obj = this;
        if (!((BackTrackModule)obj).enabled167) {
            execStep80(obj);
            ((BackTrackModule)obj).notifyStateChanged();
        }
        }

    private boolean lmb_new_1() {
        Object obj = this;
        boolean flag = runStep261(obj);
        return !flag;
        }

    private boolean lmb_new_0() {
        Object obj = this;
        Object modeValue = ((BackTrackModule)obj).modeSetting.getValue();
        return !"SpookyTime".equals(modeValue) && !runStep201(obj);
        }

    private static BooleanSupplier resolveBooleanSupplier41(BackTrackModule backTrackModule) {
        return makeReturn302(backTrackModule);
    }

    private static BooleanSupplier resolveBooleanSupplier53(BackTrackModule backTrackModule) {
        return makeReturn303(backTrackModule);
    }

    private static BooleanSupplier resolveBooleanSupplier20(BackTrackModule backTrackModule) {
        return makeReturn304(backTrackModule);
    }

    private static BooleanSupplier resolveBooleanSupplier13(BackTrackModule backTrackModule) {
        return makeReturn305(backTrackModule);
    }

    private static BooleanSupplier resolveBooleanSupplier14(BackTrackModule backTrackModule) {
        return makeReturn306(backTrackModule);
    }

    private static BooleanSupplier resolveBooleanSupplier46(BackTrackModule backTrackModule) {
        return makeReturn307(backTrackModule);
    }

    private static BooleanSupplier resolveBooleanSupplier27(BackTrackModule backTrackModule) {
        return makeReturn308(backTrackModule);
    }

    private static Runnable resolveRunnable50(BackTrackModule backTrackModule) {
        return makeReturn309(backTrackModule);
    }

    private static Function<Vec3, Boolean> resolveFunction41() {
        return ((Function)((_p0) -> BackTrackModule.readValue575((Vec3)_p0)));
    }

    private static Predicate<LivingEntity> resolvePredicate48(Minecraft mc, LocalPlayer player) {
        return makeReturn310(mc, player);
    }

    public static void onDisableImpl(Object instance) {
        ((BackTrackModule)instance).enabled168 = false;
        ((BackTrackModule)instance).state214 = null;
        long maxValue = Long.MAX_VALUE;
        Minecraft minecraft = Minecraft.getInstance();
        execStep107(instance, maxValue, minecraft);
        ((BackTrackModule)instance).count499 = -1;
        ((BackTrackModule)instance).count496 = -1;
        ((BackTrackModule)instance).count497 = -1;
        execStep299(instance);
        Vec3 zero = Vec3.ZERO;
        ((BackTrackModule)instance).position3 = zero;
    }

    public static void tickImpl(Object instance, Object obj) {
        if (!((BackTrackModule)instance).isEnabled() && ((BackTrackModule)instance).atomicInteger1.get() > 0) {
            ((BackTrackModule)instance).enabled168 = false;
            long maxValue = Long.MAX_VALUE;
            execStep107(instance, maxValue, obj);
        }
    }

    public static Object resolveObject90(Object obj, Object obj2) {
        Object obj3 = obj2;
        BackTrackModule backTrackModule = backTrackModule1;
        if (backTrackModule != null) {
            obj3 = resolveObject127(backTrackModule, obj, obj2);
        }

        return obj3;
    }

    public static Object resolveObject690(Object obj) {
        return ((BackTrackModule)obj).packetDelaySetting;
    }

    public static boolean runStep261(Object obj) {
        Object modeValue = ((BackTrackModule)obj).modeSetting.getValue();
        return "FunTime".equals(modeValue);
    }

    public static boolean runStep201(Object obj) {
        if (!runStep261(obj)) {
            return false;
        }

        Object longHoldValue = ((BackTrackModule)obj).longHoldSetting.getValue();
        return (Boolean)longHoldValue;
    }

    public static boolean runStep239(Object obj) {
        return ((BackTrackModule)obj).enabled168 || ((BackTrackModule)obj).atomicInteger1.get() > 0;
    }

    public static void execStep80(Object obj) {
        Object obj2 = obj;
        if (!((BackTrackModule)obj).enabled167 && runStep261(obj)) {
            ((BackTrackModule)obj).enabled167 = true;

            try {
                SliderSetting packetDelaySetting = ((BackTrackModule)obj2).packetDelaySetting;
                Integer i = 120;
                packetDelaySetting.setValue(i);
                BooleanSetting longHoldSetting = ((BackTrackModule)obj2).longHoldSetting;
                Boolean flag = false;
                longHoldSetting.setValue(flag);
                SliderSetting minRangeSetting = ((BackTrackModule)obj2).minRangeSetting;
                Integer i2 = 0;
                minRangeSetting.setValue(i2);
                SliderSetting maxRangeSetting = ((BackTrackModule)obj2).maxRangeSetting;
                Integer i3 = 60;
                maxRangeSetting.setValue(i3);
                SliderSetting recoilSetting = ((BackTrackModule)obj2).recoilSetting;
                Integer i4 = 500;
                recoilSetting.setValue(i4);
                BooleanSetting strictReachSetting = ((BackTrackModule)obj2).strictReachSetting;
                Boolean flag2 = true;
                strictReachSetting.setValue(flag2);
                BooleanSetting onlyAuraTargetSetting = ((BackTrackModule)obj2).onlyAuraTargetSetting;
                Boolean flag3 = true;
                onlyAuraTargetSetting.setValue(flag3);
                BooleanSetting onlyRetreatingSetting = ((BackTrackModule)obj2).onlyRetreatingSetting;
                Boolean flag4 = false;
                onlyRetreatingSetting.setValue(flag4);
                BooleanSetting flushOnApproachSetting = ((BackTrackModule)obj2).flushOnApproachSetting;
                Boolean flag5 = true;
                flushOnApproachSetting.setValue(flag5);
                BooleanSetting flushOnKnockbackSetting = ((BackTrackModule)obj2).flushOnKnockbackSetting;
                Boolean flag6 = true;
                flushOnKnockbackSetting.setValue(flag6);
                BooleanSetting showRealPositionSetting = ((BackTrackModule)obj2).showRealPositionSetting;
                Boolean flag7 = true;
                showRealPositionSetting.setValue(flag7);
            } catch (Throwable failure) {
                ((BackTrackModule)obj).enabled167 = false;
                throw Exceptions.rethrow(failure);
            }

            ((BackTrackModule)obj).enabled167 = false;
        }


    }

    public static void execStep107(Object obj, long l, Object obj2) {
        Object obj3 = obj;
        long l2 = l;
        Object obj4 = obj2;
        if (((BackTrackModule)obj).atomicInteger1.get() != 0) {
            ((BackTrackModule)obj).enabled169 = true;

            try {
                while (true) {
                    Object obj5 = ((BackTrackModule)obj3).concurrentLinkedQueue2.peek();
                    BackTrackModule.Held held = (BackTrackModule.Held)obj5;
                    if (held == null || Long.compare(BackTrackModule.Held.readReceived(held), l2) > 0) {
                        break;
                    }

                    ((BackTrackModule)obj3).concurrentLinkedQueue2.poll();
                    ((BackTrackModule)obj3).atomicInteger1.decrementAndGet();
                    BackTrackModule.Held.execStep570(obj4, held);
                }
            } catch (Throwable failure) {
                ((BackTrackModule)obj3).enabled169 = false;
                throw Exceptions.rethrow(failure);
            }

            ((BackTrackModule)obj3).enabled169 = false;
        }


    }

    public static Object resolveObject127(Object obj, Object obj2, Object obj3) {
        Object obj4 = obj3;
        int i = ((BackTrackModule)obj).atomicInteger1.get();
        boolean flag;
        boolean flag2;
        if (i > 0) {
            flag = true;
            flag2 = true;
        } else {
            flag = false;
            flag2 = false;
        }

        if (!((BackTrackModule)obj).enabled168 && !((BackTrackModule)obj).enabled169 && !flag2) {
            return obj3;
        }

        boolean obj5 = ((Connection)obj2).getPacketListener() instanceof ClientPacketListener;
        if (!obj5) {
            return obj3;
        }

        if (Long.compare(stamp144, 0L) == 0 && runStep261(obj)) {
            return runStep51(obj, obj2, obj3);
        }

        if (evalCheck372(obj, obj2, obj3, flag)) {
            obj4 = null;
        }

        return obj4;
    }

    public static boolean runStep111(Object obj, Object obj2, Object obj3) {
        boolean obj4 = obj3 instanceof Player;
        if (obj4) {
            Player obj5 = (Player)obj3;
            return runStep352(obj, obj2, obj5);
        }

        if (obj3 == obj2) {
            return false;
        }

        if (!((LivingEntity)obj3).isAlive()) {
            return false;
        }

        if (((LivingEntity)obj3).isRemoved()) {
            return false;
        }

        boolean obj6 = obj3 instanceof ArmorStand;
        if (obj6) {
            return false;
        }

        ClientLevel level = ((Minecraft)obj).level;
        int id = ((LivingEntity)obj3).getId();
        return level.getEntity(id) == obj3;
    }

    public static void execStep299(Object obj) {
        ((BackTrackModule)obj).count498 = -1;
        ((BackTrackModule)obj).state215 = null;
        ((BackTrackModule)obj).stamp145 = 0L;
    }

    public static boolean evalCheck150(Object obj, Object obj2, Object obj3) {
        if (obj3 == null) {
            return false;
        }

        if (((Minecraft)obj2).player == null) {
            return false;
        }

        if (((Minecraft)obj2).level == null) {
            return false;
        }

        if (((Minecraft)obj2).getConnection() == null) {
            return false;
        }

        if (((Minecraft)obj2).getConnection().getConnection().isMemoryConnection()) {
            return false;
        }

        LocalPlayer player = ((Minecraft)obj2).player;
        if (!runStep352(obj2, player, obj3)) {
            return false;
        }

        Vec3 eyePosition = ((Minecraft)obj2).player.getEyePosition();
        AABB boundingBox = ((Player)obj3).getBoundingBox();
        double d = calcScalar9(eyePosition, boundingBox);
        Object targetDistanceValue = ((BackTrackModule)obj).targetDistanceSetting.getValue();
        double d2 = ((Integer)targetDistanceValue).intValue() / 10.0;
        int i = d != d2 ? (!Double.isNaN(d) && !Double.isNaN(d2) ? Double.compare(d, d2) : -1) : 0;
        if (i > 0) {
            return false;
        }

        int id = ((Player)obj3).getId();
        ((BackTrackModule)obj).count498 = id;
        AABB boundingBox2 = ((Player)obj3).getBoundingBox();
        ((BackTrackModule)obj).state215 = boundingBox2;
        long l = System.nanoTime();
        ((BackTrackModule)obj).stamp145 = l;
        ((BackTrackModule)obj).enabled172 = false;
        return true;
    }

    public static void execStep606(Object obj, Object obj2) {
        boolean obj3 = ((BackTrackModule)obj).enabled170;
        boolean flag = obj3;
        ((BackTrackModule)obj).enabled170 = false;
        long l = stamp144;
        long l2 = System.nanoTime();
        if (((BackTrackModule)obj).enabled171) {
            ((BackTrackModule)obj).enabled171 = false;
            ((BackTrackModule)obj).stamp142 = l2;
        }

        if (Long.compare(l, 0L) == 0 && runStep261(obj)) {
            execStep507(obj, obj2, l2, obj3);
        } else {
            Object modeValue = ((BackTrackModule)obj).modeSetting.getValue();
            boolean flag2 = "SpookyTime".equals(modeValue);
            boolean flag3;
            if (flag2) {
                ((BackTrackModule)obj).stamp146 = 0L;
                if (flag) {
                    execStep299(obj);
                } else if (((BackTrackModule)obj).isEnabled()) {
                    execStep847(obj, obj2, l2);
                }

                flag3 = false;
            } else {
                if (!flag && ((BackTrackModule)obj).isEnabled() && evalCheck130(obj, obj2)) {
                    flag3 = true;
                } else {
                    flag3 = false;
                }

                if (!flag3) {
                    ((BackTrackModule)obj).stamp146 = 0L;
                } else if (Long.compare(((BackTrackModule)obj).stamp146, 0L) == 0) {
                    ((BackTrackModule)obj).stamp146 = l2;
                } else {
                    long obj4 = ((BackTrackModule)obj).stamp146;
                    long l3 = l2 - obj4;
                    Object packetDelayValue = ((BackTrackModule)obj).packetDelaySetting.getValue();
                    long l4 = ((Integer)packetDelayValue).intValue() * 1000000L;
                    if (Long.compare(l3, l4) >= 0) {
                        ((BackTrackModule)obj).stamp146 = 0L;
                        flag3 = false;
                    }
                }
            }

            boolean obj5;
            boolean flag4;
            if (flag || Long.compare(l, 0L) <= 0 && !flag3) {
                flag4 = false;
                obj5 = false;
            } else {
                flag4 = true;
                obj5 = true;
            }

            ((BackTrackModule)obj).enabled168 = flag4;
            long l5;
            if (!obj5) {
                l5 = Long.MAX_VALUE;
            } else if (Long.compare(l, 0L) > 0 && !flag3) {
                long obj6 = l * 1000000L;
                l5 = l2 - obj6;
            } else {
                l5 = Long.MIN_VALUE;
            }

            execStep107(obj, l5, obj2);
            if (!obj5 && ((BackTrackModule)obj).atomicInteger1.get() == 0) {
                ((BackTrackModule)obj).count496 = -1;
            }
        }
    }

    public static double calcScalar97(Object obj, Object obj2, Object obj3) {
        AABB obj4 = resolveAABB((LivingEntity)obj3);
        Vec3 vec = BackTrackGeometry.aimPoint((Vec3)obj, obj4).subtract((Vec3)obj);
        double d = vec.lengthSqr();
        int i = d != 1.0E-12 ? (!Double.isNaN(d) && !Double.isNaN(1.0E-12) ? Double.compare(d, 1.0E-12) : 1) : 0;
        double d2;
        if (i < 0) {
            d2 = 0.0;
        } else {
            Vec3 obj5 = vec.normalize();
            double d3 = ((Vec3)obj2).dot(obj5);
            d2 = 1.0 - d3;
        }

        return d2;
    }

    public static double calcScalar9(Object obj, Object obj2) {
        double x = ((Vec3)obj).x;
        double minX = ((AABB)obj2).minX;
        double maxX = ((AABB)obj2).maxX;
        double d = Mth.clamp(x, minX, maxX);
        double y = ((Vec3)obj).y;
        double minY = ((AABB)obj2).minY;
        double maxY = ((AABB)obj2).maxY;
        double d2 = Mth.clamp(y, minY, maxY);
        double z = ((Vec3)obj).z;
        double minZ = ((AABB)obj2).minZ;
        double maxZ = ((AABB)obj2).maxZ;
        double d3 = Mth.clamp(z, minZ, maxZ);
        Vec3 vec3 = new Vec3(d, d2, d3);
        return ((Vec3)obj).distanceTo(vec3);
    }

    public static Object runStep51(Object obj, Object obj2, Object obj3) {
        int obj4 = ((BackTrackModule)obj).count496;
        int i = ((BackTrackModule)obj).count497;
        Object obj5 = resolveObject448(obj, obj3, obj4, i);
        boolean flag;
        if (((BackTrackModule)obj).atomicInteger1.get() <= 0 && !((BackTrackModule)obj).enabled169) {
            flag = false;
        } else {
            flag = true;
        }

        BackTrackModule.FunTimePacketAction flush = BackTrackModule.FunTimePacketAction.FLUSH;
        if (obj5 != flush) {
            BackTrackModule.FunTimePacketAction flushRecoil = BackTrackModule.FunTimePacketAction.FLUSH_RECOIL;
            if (obj5 != flushRecoil) {
                BackTrackModule.FunTimePacketAction hold = BackTrackModule.FunTimePacketAction.HOLD;
                if (obj5 != hold) {
                    return obj3;
                }

                if (flag || ((BackTrackModule)obj).enabled168 && obj4 >= 0) {
                    execStep934(obj, obj2, obj3);
                    int i2 = ((BackTrackModule)obj).atomicInteger1.get();
                    Object longHoldValue = ((BackTrackModule)obj).longHoldSetting.getValue();
                    boolean flag2 = (Boolean)longHoldValue;
                    short s;
                    if (flag2) {
                        s = 2048;
                    } else {
                        s = 220;
                    }

                    if (i2 >= s) {
                        ((BackTrackModule)obj).enabled168 = false;
                        ((BackTrackModule)obj).enabled171 = true;
                        ((BackTrackModule)obj).enabled170 = true;
                    }

                    return null;
                }

                return obj3;
            }
        }

        ((BackTrackModule)obj).enabled168 = false;
        BackTrackModule.FunTimePacketAction flushRecoil2 = BackTrackModule.FunTimePacketAction.FLUSH_RECOIL;
        if (obj5 == flushRecoil2) {
            ((BackTrackModule)obj).enabled171 = true;
        }

        ((BackTrackModule)obj).enabled170 = true;
        if (!flag) {
            return obj3;
        }

        execStep934(obj, obj2, obj3);
        return null;
    }

    public static boolean evalCheck130(Object obj, Object obj2) {
        ((BackTrackModule)obj).state214 = null;
        LocalPlayer player = ((Minecraft)obj2).player;
        ClientLevel level = ((Minecraft)obj2).level;
        ClientPacketListener connection = ((Minecraft)obj2).getConnection();
        if (player != null
            && level != null
            && connection != null
            && !connection.getConnection().isMemoryConnection()
            && player.isAlive()
            && !player.isSpectator()) {
            execStep299(obj);
            int id = player.getId();
            ((BackTrackModule)obj).count497 = id;
            Object targetDistanceValue = ((BackTrackModule)obj).targetDistanceSetting.getValue();
            double d = ((Integer)targetDistanceValue).intValue() / 10.0;
            double d2 = d + 3.0;
            Object obj3 = ModuleRegistry.resolveObject318(obj, obj2, player, d2);
            if (obj3 == null) {
                return runStep376(obj);
            }

            Object obj4 = resolveObject244(obj, level, obj3);
            if (obj4 == null) {
                return runStep376(obj);
            }

            int id2 = ((Player)obj3).getId();
            ((BackTrackModule)obj).count499 = id2;
            int id3 = ((Player)obj3).getId();
            ((BackTrackModule)obj).count496 = id3;
            Vec3 vec = ((Player)obj3).position();
            Vec3 vec2 = ((Vec3)obj4).subtract(vec);
            ((BackTrackModule)obj).position3 = vec2;
            Vec3 eyePosition = player.getEyePosition();
            AABB boundingBox = ((Player)obj3).getBoundingBox();
            double d3 = calcScalar9(eyePosition, boundingBox);
            Vec3 vec3 = ((BackTrackModule)obj).position3;
            AABB box = boundingBox.move(vec3);
            double d4 = calcScalar9(eyePosition, box);
            int i = d3 != d ? (!Double.isNaN(d3) && !Double.isNaN(d) ? Double.compare(d3, d) : -1) : 0;
            if (i <= 0) {
                double obj5 = d + 3.0;
                int i2 = d4 != obj5 ? (!Double.isNaN(d4) && !Double.isNaN(obj5) ? Double.compare(d4, obj5) : -1) : 0;
                if (i2 <= 0) {
                    double obj6 = d3 - 0.02;
                    int i3 = d4 != obj6 ? (!Double.isNaN(d4) && !Double.isNaN(obj6) ? Double.compare(d4, obj6) : 1) : 0;
                    if (i3 >= 0) {
                        double obj7 = d3 + 0.02;
                        int i4 = d4 != obj7 ? (!Double.isNaN(d4) && !Double.isNaN(obj7) ? Double.compare(d4, obj7) : -1) : 0;
                        return i4 > 0 || evalCheck93(player, obj3);
                    }
                }
            }

            return false;
        } else {
            ((BackTrackModule)obj).count497 = -1;
            execStep299(obj);
            return runStep376(obj);
        }
    }

    public static void execStep507(Object obj, Object obj2, long l, boolean flag) {
        boolean obj3 = flag;
        ((BackTrackModule)obj).stamp146 = 0L;
        ((BackTrackModule)obj).state214 = null;
        execStep299(obj);
        Object obj4;
        if (!obj3 && ((BackTrackModule)obj).isEnabled()) {
            obj4 = resolveObject335(obj, obj2);
        } else {
            obj4 = null;
        }

        if (obj4 == null) {
            execStep901(obj, obj2, l);
            runStep376(obj);
        } else {
            int var16_id = ((LivingEntity)obj4).getId();
            int i = ((BackTrackModule)obj).count496;
            if (var16_id != i) {
                execStep901(obj, obj2, l);
            }

            int id2 = ((LivingEntity)obj4).getId();
            ((BackTrackModule)obj).count499 = id2;
            int id3 = ((LivingEntity)obj4).getId();
            ((BackTrackModule)obj).count496 = id3;
            Vec3 eyePosition = ((Minecraft)obj2).player.getEyePosition();
            AABB boundingBox = ((LivingEntity)obj4).getBoundingBox();
            double d = calcScalar9(eyePosition, boundingBox);
            Object minRangeValue = ((BackTrackModule)obj).minRangeSetting.getValue();
            int i2 = (Integer)minRangeValue;
            Object maxRangeValue = ((BackTrackModule)obj).maxRangeSetting.getValue();
            int i3 = (Integer)maxRangeValue;
            double d2 = Math.min(i2, i3) / 10.0;
            Object minRangeValue2 = ((BackTrackModule)obj).minRangeSetting.getValue();
            int i4 = (Integer)minRangeValue2;
            Object maxRangeValue2 = ((BackTrackModule)obj).maxRangeSetting.getValue();
            int i5 = (Integer)maxRangeValue2;
            double d3 = Math.max(i4, i5) / 10.0;
            int i6 = ((BackTrackModule)obj).atomicInteger1.get();
            boolean flag2 = i6 > 0;
            Object strictReachValue = ((BackTrackModule)obj).strictReachSetting.getValue();
            boolean flag3 = (Boolean)strictReachValue;
            double d4;
            if (flag3) {
                d4 = 2.98;
            } else {
                d4 = d3;
            }

            boolean obj7;
            label222: {
                int obj5 = d != d2 ? (!Double.isNaN(d) && !Double.isNaN(d2) ? Double.compare(d, d2) : -1) : 0;
                if (obj5 >= 0) {
                    int obj6 = d != d4 ? (!Double.isNaN(d) && !Double.isNaN(d4) ? Double.compare(d, d4) : 1) : 0;
                    if (obj6 <= 0) {
                        obj7 = true;
                        break label222;
                    }
                }

                obj7 = false;
            }

            boolean obj9;
            label210: {
                if (flag2) {
                    double obj8 = d4 + 0.2;
                    int i7 = d != obj8 ? (!Double.isNaN(d) && !Double.isNaN(obj8) ? Double.compare(d, obj8) : 1) : 0;
                    if (i7 <= 0) {
                        obj9 = true;
                        break label210;
                    }
                }

                obj9 = false;
            }

            boolean obj12;
            label198: {
                long obj10 = ((BackTrackModule)obj).stamp143;
                if (Long.compare(l - obj10, 0L) >= 0) {
                    long obj11 = ((BackTrackModule)obj).stamp142;
                    long l2 = l - obj11;
                    Object recoilValue = ((BackTrackModule)obj).recoilSetting.getValue();
                    long l3 = ((Integer)recoilValue).intValue() * 1000000L;
                    if (Long.compare(l2, l3) >= 0) {
                        obj12 = true;
                        break label198;
                    }
                }

                obj12 = false;
            }

            Object obj13;
            if ((obj7 || obj9) && obj12) {
                ClientLevel level = ((Minecraft)obj2).level;
                obj13 = resolveObject244(obj, level, obj4);
            } else {
                obj13 = null;
            }

            if (obj13 == null) {
                execStep901(obj, obj2, l);
                Vec3 zero = Vec3.ZERO;
                ((BackTrackModule)obj).position3 = zero;
            } else {
                label242: {
                    Vec3 obj14 = ((LivingEntity)obj4).position();
                    Vec3 vec = ((Vec3)obj13).subtract(obj14);
                    ((BackTrackModule)obj).position3 = vec;
                    Vec3 vec2 = ((BackTrackModule)obj).position3;
                    AABB box = boundingBox.move(vec2);
                    double d5 = calcScalar9(eyePosition, box);
                    Object strictReachValue2 = ((BackTrackModule)obj).strictReachSetting.getValue();
                    if ((Boolean)strictReachValue2) {
                        int obj15 = d != 3.18 ? (!Double.isNaN(d) && !Double.isNaN(3.18) ? Double.compare(d, 3.18) : -1) : 0;
                        if (obj15 > 0) {
                            break label242;
                        }
                    }

                    double obj16 = d3 + 0.5;
                    int i8 = d != obj16 ? (!Double.isNaN(d) && !Double.isNaN(obj16) ? Double.compare(d, obj16) : -1) : 0;
                    if (i8 <= 0) {
                        double obj17 = d3 + 0.25;
                        int i9 = d5 != obj17 ? (!Double.isNaN(d5) && !Double.isNaN(obj17) ? Double.compare(d5, obj17) : -1) : 0;
                        label129:
                        if (i9 <= 0) {
                            if (flag2) {
                                Object flushOnApproachValue = ((BackTrackModule)obj).flushOnApproachSetting.getValue();
                                if ((Boolean)flushOnApproachValue) {
                                    int obj18 = d5 != 3.08 ? (!Double.isNaN(d5) && !Double.isNaN(3.08) ? Double.compare(d5, 3.08) : 1) : 0;
                                    if (obj18 <= 0) {
                                        double obj19 = d5 + 0.25;
                                        int i10 = obj19 != d ? (!Double.isNaN(obj19) && !Double.isNaN(d) ? Double.compare(obj19, d) : 1) : 0;
                                        if (i10 < 0) {
                                            break label129;
                                        }
                                    }
                                }
                            }

                            if (flag2) {
                                Object onlyRetreatingValue = ((BackTrackModule)obj).onlyRetreatingSetting.getValue();
                                if ((Boolean)onlyRetreatingValue) {
                                    double obj20 = d5 + 0.08;
                                    int i11 = obj20 != d ? (!Double.isNaN(obj20) && !Double.isNaN(d) ? Double.compare(obj20, d) : 1) : 0;
                                    if (i11 < 0) {
                                        break label129;
                                    }
                                }
                            }

                            ((BackTrackModule)obj).enabled168 = true;
                            Object longHoldValue = ((BackTrackModule)obj).longHoldSetting.getValue();
                            if ((Boolean)longHoldValue) {
                                Object obj21 = ((BackTrackModule)obj).concurrentLinkedQueue2.peek();
                                BackTrackModule.Held held = (BackTrackModule.Held)obj21;
                                if (held != null) {
                                    long obj22 = BackTrackModule.Held.readReceived(held);
                                    long l4 = l - obj22;
                                    Object holdTimeValue = ((BackTrackModule)obj).holdTimeSetting.getValue();
                                    long l5 = ((Integer)holdTimeValue).intValue() * 100000000L;
                                    if (Long.compare(l4, l5) >= 0) {
                                        execStep901(obj, obj2, l);
                                    }
                                }
                            } else {
                                Object packetDelayValue = ((BackTrackModule)obj).packetDelaySetting.getValue();
                                long l6 = ((Integer)packetDelayValue).intValue() * 1000000L;
                                long l7 = l - l6;
                                execStep107(obj, l7, obj2);
                            }

                            return;
                        }
                    }
                }

                execStep901(obj, obj2, l);
            }
        }
    }

    public static boolean runStep352(Object obj, Object obj2, Object obj3) {
        if (obj3 == obj2) {
            return false;
        }

        if (!((Player)obj3).isAlive()) {
            return false;
        }

        if (((Player)obj3).isRemoved()) {
            return false;
        }

        if (((Player)obj3).isSpectator()) {
            return false;
        }

        boolean obj4 = obj3 instanceof FakePlayerEntity;
        if (obj4) {
            return false;
        }

        if (GodModeModule.check253((Entity)obj3)) {
            return false;
        }

        ClientLevel level = ((Minecraft)obj).level;
        int id = ((Player)obj3).getId();
        if (level.getEntity(id) != obj3) {
            return false;
        }

        FriendsManager instance = FriendsManager.INSTANCE;
        String str = ((Player)obj3).getGameProfile().name();
        return !instance.contains(str);
    }

    public static void execStep847(Object obj, Object obj2, long l) {
        LocalPlayer player = ((Minecraft)obj2).player;
        ClientLevel level = ((Minecraft)obj2).level;
        ClientPacketListener connection = ((Minecraft)obj2).getConnection();
        if (player != null
            && level != null
            && connection != null
            && !connection.getConnection().isMemoryConnection()
            && player.isAlive()
            && !player.isSpectator()) {
            int id = player.getId();
            ((BackTrackModule)obj).count497 = id;
            ModuleRegistry instance = ModuleRegistry.INSTANCE;
            Class<AttackAuraModule> clazz = AttackAuraModule.class;
            AttackAuraModule attackAuraModule = (AttackAuraModule)instance.getByClass(clazz);
            if (attackAuraModule != null && attackAuraModule.isEnabled()) {
                Object targetDistanceValue = ((BackTrackModule)obj).targetDistanceSetting.getValue();
                double d = ((Integer)targetDistanceValue).intValue() / 10.0;
                Object obj3 = AttackAuraModule.resolveObject236(attackAuraModule);
                boolean flag = obj3 instanceof Player;
                Player player2;
                if (flag) {
                    player2 = (Player)obj3;
                } else {
                    player2 = null;
                }

                if (player2 != null) {
                    Object obj4 = ((BackTrackModule)obj).state214;
                    if (player2 == obj4 && runStep352(obj2, player, player2)) {
                        long obj5 = Math.round(d * 550.0) * 1000000L;
                        long l2 = Math.max(800000000L, obj5);
                        long l3 = Math.min(4500000000L, l2);
                        if (((BackTrackModule)obj).state215 == null) {
                            evalCheck150(obj, obj2, player2);
                        }

                        if (((BackTrackModule)obj).state215 != null) {
                            int obj6 = ((BackTrackModule)obj).count498;
                            int id2 = player2.getId();
                            if (obj6 == id2) {
                                Vec3 eyePosition = player.getEyePosition();
                                AABB boundingBox = player2.getBoundingBox();
                                double d2 = calcScalar9(eyePosition, boundingBox);
                                int i = d2 != d ? (!Double.isNaN(d2) && !Double.isNaN(d) ? Double.compare(d2, d) : -1) : 0;
                                if (i <= 0) {
                                    long obj7 = ((BackTrackModule)obj).stamp145;
                                    if (Long.compare(l - obj7, l3) < 0) {
                                        int id3 = player2.getId();
                                        ((BackTrackModule)obj).count499 = id3;
                                        return;
                                    }
                                }
                            }
                        }

                        execStep299(obj);
                        runStep376(obj);
                        return;
                    }
                }

                ((BackTrackModule)obj).state214 = null;
                execStep299(obj);
                runStep376(obj);
            } else {
                ((BackTrackModule)obj).state214 = null;
                execStep299(obj);
                runStep376(obj);
            }
        } else {
            ((BackTrackModule)obj).count497 = -1;
            ((BackTrackModule)obj).state214 = null;
            execStep299(obj);
            runStep376(obj);
        }
    }

    public static boolean evalCheck372(Object obj, Object obj2, Object obj3, boolean flag) {
        boolean obj4 = flag;
        if (Long.compare(stamp144, 0L) == 0) {
            boolean obj5 = obj3 instanceof ClientboundKeepAlivePacket;
            if (obj5) {
                return false;
            }

            boolean obj6 = obj3 instanceof ClientboundPingPacket;
            if (obj6) {
                return false;
            }

            boolean obj7 = obj3 instanceof ClientboundPongResponsePacket;
            if (obj7) {
                return false;
            }
        }

        if (Long.compare(stamp144, 0L) > 0) {
            boolean obj8 = obj3 instanceof ClientboundSetHealthPacket;
            if (obj8) {
                return false;
            }

            boolean obj9 = obj3 instanceof ClientboundSystemChatPacket;
            if (obj9) {
                return false;
            }

            boolean obj10 = obj3 instanceof ClientboundPlayerChatPacket;
            if (obj10) {
                return false;
            }
        }

        label47: {
            if (!((Packet)obj3).isTerminal()) {
                boolean obj11 = obj3 instanceof ClientboundRespawnPacket;
                if (!obj11) {
                    boolean obj12 = obj3 instanceof ClientboundLoginPacket;
                    if (!obj12) {
                        boolean obj13 = obj3 instanceof ClientboundDisconnectPacket;
                        if (!obj13 && ((BackTrackModule)obj).atomicInteger1.get() < 4096) {
                            break label47;
                        }
                    }
                }
            }

            ((BackTrackModule)obj).enabled168 = false;
            ((BackTrackModule)obj).enabled170 = true;
            if (!obj4 && !((BackTrackModule)obj).enabled169) {
                return false;
            }
        }

        execStep934(obj, obj2, obj3);
        return true;
    }

    public static boolean evalCheck93(Object obj, Object obj2) {
        Vec3 knownSpeed = ((Player)obj2).getKnownSpeed();
        Vec3 vec = ((Player)obj2).position();
        Vec3 vec2 = ((LocalPlayer)obj).position();
        Vec3 vec3 = vec.subtract(vec2);
        double x = vec3.x;
        double x2 = vec3.x;
        double d = x * x2;
        double z = vec3.z;
        double z2 = vec3.z;
        double d2 = z * z2;
        double d3 = Math.sqrt(d + d2);
        int i = d3 != 1.0E-4 ? (!Double.isNaN(d3) && !Double.isNaN(1.0E-4) ? Double.compare(d3, 1.0E-4) : -1) : 0;
        if (i <= 0) {
            return false;
        }

        double x3 = knownSpeed.x;
        double x4 = vec3.x;
        double d4 = x3 * x4;
        double z3 = knownSpeed.z;
        double z4 = vec3.z;
        double d5 = z3 * z4;
        double d6 = (d4 + d5) / d3;
        int i2 = d6 != 0.03 ? (!Double.isNaN(d6) && !Double.isNaN(0.03) ? Double.compare(d6, 0.03) : -1) : 0;
        return i2 > 0;
    }

    public static Object resolveObject244(Object obj, Object obj2, Object obj3) {
        Object obj4 = obj2;
        Object obj5 = obj3;
        VecDeltaCodec vecDeltaCodec = new VecDeltaCodec();
        Vec3 base = ((LivingEntity)obj3).getPositionCodec().getBase();
        vecDeltaCodec.setBase(base);
        Object base2 = vecDeltaCodec.getBase();

        for (Object obj6 : ((BackTrackModule)obj).concurrentLinkedQueue2) {
            Packet obj7 = BackTrackModule.Held.readPacket((BackTrackModule.Held)obj6);
            base2 = resolveObject102(obj4, obj5, obj7, vecDeltaCodec, base2);
            if (base2 == null) {
                return null;
            }
        }

        return base2;
    }

    public static Object resolveObject335(Object obj, Object obj2) {
        LocalPlayer player = ((Minecraft)obj2).player;
        ClientLevel level = ((Minecraft)obj2).level;
        ClientPacketListener connection = ((Minecraft)obj2).getConnection();
        if (player != null
            && level != null
            && connection != null
            && !connection.getConnection().isMemoryConnection()
            && player.isAlive()
            && !player.isSpectator()) {
            int id = player.getId();
            ((BackTrackModule)obj).count497 = id;
            ModuleRegistry instance = ModuleRegistry.INSTANCE;
            Class<AttackAuraModule> clazz = AttackAuraModule.class;
            AttackAuraModule attackAuraModule = (AttackAuraModule)instance.getByClass(clazz);
            Object obj3;
            if (attackAuraModule != null && attackAuraModule.isEnabled()) {
                obj3 = AttackAuraModule.resolveObject236(attackAuraModule);
            } else {
                obj3 = null;
            }

            if (obj3 != null && runStep111(obj2, player, obj3)) {
                return obj3;
            }

            Object onlyAuraTargetValue = ((BackTrackModule)obj).onlyAuraTargetSetting.getValue();
            if ((Boolean)onlyAuraTargetValue) {
                return null;
            }

            Object minRangeValue = ((BackTrackModule)obj).minRangeSetting.getValue();
            int i = (Integer)minRangeValue;
            Object maxRangeValue = ((BackTrackModule)obj).maxRangeSetting.getValue();
            int i2 = (Integer)maxRangeValue;
            double d = Math.max(i, i2) / 10.0;
            Vec3 eyePosition = player.getEyePosition();
            if (((BackTrackModule)obj).count496 >= 0 && ((BackTrackModule)obj).atomicInteger1.get() > 0) {
                int obj4 = ((BackTrackModule)obj).count496;
                Entity entity = level.getEntity(obj4);
                boolean flag = entity instanceof LivingEntity;
                if (flag) {
                    LivingEntity obj5 = (LivingEntity)entity;
                    if (runStep111(obj2, player, obj5)) {
                        AABB boundingBox = obj5.getBoundingBox();
                        double d2 = calcScalar9(eyePosition, boundingBox);
                        double d3 = d + 0.5;
                        int i3 = d2 != d3 ? (!Double.isNaN(d2) && !Double.isNaN(d3) ? Double.compare(d2, d3) : 1) : 0;
                        if (i3 <= 0) {
                            return obj5;
                        }
                    }
                }
            }

            double obj6 = d + 1.0;
            LivingEntity living = null;
            double maxValue = Double.MAX_VALUE;
            Class<LivingEntity> clazz2 = LivingEntity.class;
            AABB box = player.getBoundingBox().inflate(obj6);
            Predicate pred = resolvePredicate48((Minecraft)obj2, player);

            for (Object obj7 : level.getEntitiesOfClass(clazz2, box, pred)) {
                LivingEntity obj8 = (LivingEntity)obj7;
                AABB boundingBox2 = obj8.getBoundingBox();
                double d4 = calcScalar9(eyePosition, boundingBox2);
                int i4 = d4 != obj6 ? (!Double.isNaN(d4) && !Double.isNaN(obj6) ? Double.compare(d4, obj6) : -1) : 0;
                if (i4 <= 0) {
                    boolean obj9 = obj8 instanceof Player;
                    double d5;
                    if (obj9) {
                        d5 = 100.0;
                    } else {
                        d5 = 0.0;
                    }

                    double obj10 = d4 - d5;
                    int i5 = obj10 != maxValue ? (!Double.isNaN(obj10) && !Double.isNaN(maxValue) ? Double.compare(obj10, maxValue) : 1) : 0;
                    if (i5 < 0) {
                        maxValue = obj10;
                        living = obj8;
                    }
                }
            }

            return living;
        } else {
            ((BackTrackModule)obj).count497 = -1;
            return null;
        }
    }

    public static Object resolveObject448(Object obj, Object obj2, int i, int i2) {
        Object obj3 = obj;
        int i3 = i;
        int i4 = i2;
        boolean flag = obj2 instanceof ClientboundBundlePacket;
        if (flag) {
            ClientboundBundlePacket obj4 = (ClientboundBundlePacket)obj2;
            Object pass = BackTrackModule.FunTimePacketAction.PASS;

            for (Object obj5 : obj4.subPackets()) {
                Packet obj6 = (Packet)obj5;
                Object obj7 = resolveObject448(obj3, obj6, i3, i4);
                int i5 = ((BackTrackModule.FunTimePacketAction)obj7).ordinal();
                int i6 = ((BackTrackModule.FunTimePacketAction)pass).ordinal();
                if (i5 > i6) {
                    pass = obj7;
                }
            }

            return pass;
        } else {
            if (!((Packet)obj2).isTerminal()) {
                boolean obj8 = obj2 instanceof ClientboundRespawnPacket;
                if (!obj8) {
                    boolean obj9 = obj2 instanceof ClientboundLoginPacket;
                    if (!obj9) {
                        boolean obj10 = obj2 instanceof ClientboundDisconnectPacket;
                        if (!obj10 && ((BackTrackModule)obj).atomicInteger1.get() < 4096) {
                            boolean obj11 = obj2 instanceof ClientboundPlayerPositionPacket;
                            if (obj11) {
                                return BackTrackModule.FunTimePacketAction.FLUSH_RECOIL;
                            }

                            boolean obj12 = obj2 instanceof ClientboundRemoveEntitiesPacket;
                            if (obj12) {
                                ClientboundRemoveEntitiesPacket obj13 = (ClientboundRemoveEntitiesPacket)obj2;
                                if (i >= 0 && obj13.entityIds().contains(i)) {
                                    return BackTrackModule.FunTimePacketAction.FLUSH;
                                }
                            }

                            Object flushOnKnockbackValue = ((BackTrackModule)obj).flushOnKnockbackSetting.getValue();
                            if ((Boolean)flushOnKnockbackValue && evalCheck236(obj2, i2)) {
                                return BackTrackModule.FunTimePacketAction.FLUSH_RECOIL;
                            }

                            if (i < 0) {
                                return BackTrackModule.FunTimePacketAction.PASS;
                            }

                            boolean obj14 = evalCheck74(obj2, i);
                            BackTrackModule.FunTimePacketAction funTimePacketAction;
                            if (obj14) {
                                funTimePacketAction = BackTrackModule.FunTimePacketAction.HOLD;
                            } else {
                                funTimePacketAction = BackTrackModule.FunTimePacketAction.PASS;
                            }

                            return funTimePacketAction;
                        }
                    }
                }
            }

            return BackTrackModule.FunTimePacketAction.FLUSH;
        }
    }

    public static void execStep901(Object obj, Object obj2, long l) {
        ((BackTrackModule)obj).enabled168 = false;
        if (((BackTrackModule)obj).atomicInteger1.get() != 0) {
            Object longHoldValue = ((BackTrackModule)obj).longHoldSetting.getValue();
            if ((Boolean)longHoldValue) {
                Object holdCooldownValue = ((BackTrackModule)obj).holdCooldownSetting.getValue();
                long l2 = ((Integer)holdCooldownValue).intValue() * 1000000L;
                long l3 = l + l2;
                ((BackTrackModule)obj).stamp143 = l3;
            }

            long maxValue = Long.MAX_VALUE;
            execStep107(obj, maxValue, obj2);
        }
    }

    public static boolean runStep376(Object obj) {
        ((BackTrackModule)obj).count499 = -1;
        if (((BackTrackModule)obj).atomicInteger1.get() == 0) {
            ((BackTrackModule)obj).count496 = -1;
        }

        Vec3 zero = Vec3.ZERO;
        ((BackTrackModule)obj).position3 = zero;
        return false;
    }

    public static void execStep934(Object obj, Object obj2, Object obj3) {
        ConcurrentLinkedQueue obj4 = ((BackTrackModule)obj).concurrentLinkedQueue2;
        long l = System.nanoTime();
        BackTrackModule.Held held = new BackTrackModule.Held((Connection)obj2, (Packet<?>)obj3, l);
        obj4.add(held);
        ((BackTrackModule)obj).atomicInteger1.incrementAndGet();
    }

    public static Object resolveObject102(Object obj, Object obj2, Object obj3, Object obj4, Object obj5) {
        Object obj6 = obj;
        Object obj7 = obj2;
        Object obj8 = obj4;
        Object obj9 = obj5;
        boolean flag = obj3 instanceof ClientboundBundlePacket;
        if (!flag) {
            boolean obj12 = obj3 instanceof ClientboundMoveEntityPacket;
            if (obj12) {
                ClientboundMoveEntityPacket obj13 = (ClientboundMoveEntityPacket)obj3;
                if (obj13.hasPosition() && obj13.getEntity((Level)obj) == obj2) {
                    Vec3 obj14 = obj13.getPositionDelta().decode((VecDeltaCodec)obj4).endPosition();
                    ((VecDeltaCodec)obj4).setBase(obj14);
                    return obj14;
                } else {
                    return obj5;
                }
            } else {
                boolean obj15 = obj3 instanceof ClientboundEntityPositionSyncPacket;
                if (obj15) {
                    ClientboundEntityPositionSyncPacket obj16 = (ClientboundEntityPositionSyncPacket)obj3;
                    int i = obj16.id();
                    int id = ((LivingEntity)obj2).getId();
                    if (i != id) {
                        return obj5;
                    }

                    Vec3 obj17 = obj16.position().endPosition();
                    ((VecDeltaCodec)obj4).setBase(obj17);
                    return obj17;
                } else {
                    boolean obj18 = obj3 instanceof ClientboundTeleportEntityPacket;
                    if (obj18) {
                        ClientboundTeleportEntityPacket obj19 = (ClientboundTeleportEntityPacket)obj3;
                        int i2 = obj19.id();
                        int id2 = ((LivingEntity)obj2).getId();
                        if (i2 != id2) {
                            return obj5;
                        }

                        Vec3 zero = Vec3.ZERO;
                        PositionMoveRotation positionMoveRotation = new PositionMoveRotation((Vec3)obj5, zero, 0.0F, 0.0F);
                        PositionMoveRotation positionMoveRotation2 = obj19.change();
                        Set set = obj19.relatives();
                        return PositionMoveRotation.calculateAbsolute(positionMoveRotation, positionMoveRotation2, set).position();
                    } else {
                        boolean obj20 = obj3 instanceof ClientboundRemoveEntitiesPacket;
                        if (obj20) {
                            IntList obj21 = ((ClientboundRemoveEntitiesPacket)obj3).entityIds();
                            int id3 = ((LivingEntity)obj2).getId();
                            if (obj21.contains(id3)) {
                                return null;
                            }
                        }

                        return obj5;
                    }
                }
            }
        } else {
            for (Object obj10 : ((ClientboundBundlePacket)obj3).subPackets()) {
                Packet obj11 = (Packet)obj10;
                obj9 = resolveObject102(obj6, obj7, obj11, obj8, obj9);
                if (obj9 == null) {
                    return null;
                }
            }

            return obj9;
        }
    }

    public static boolean evalCheck74(Object obj, int i) {
        boolean obj2 = obj instanceof ClientboundMoveEntityPacket;
        if (obj2 && ((ClientboundMoveEntityPacketAccessor)((ClientboundMoveEntityPacket)obj)).veylance$entityId() == i) {
            return true;
        }

        boolean obj3 = obj instanceof ClientboundEntityPositionSyncPacket;
        if (obj3 && ((ClientboundEntityPositionSyncPacket)obj).id() == i) {
            return true;
        }

        boolean obj4 = obj instanceof ClientboundTeleportEntityPacket;
        if (obj4 && ((ClientboundTeleportEntityPacket)obj).id() == i) {
            return true;
        }

        boolean obj5 = obj instanceof ClientboundSetEntityMotionPacket;
        return obj5 && ((ClientboundSetEntityMotionPacket)obj).id() == i;
    }

    public static boolean evalCheck236(Object obj, int i) {
        boolean obj2 = obj instanceof ClientboundSetEntityMotionPacket;
        if (obj2) {
            ClientboundSetEntityMotionPacket obj3 = (ClientboundSetEntityMotionPacket)obj;
            if (i >= 0 && obj3.id() == i) {
                double obj4 = obj3.movement().lengthSqr();
                int i2 = obj4 != 0.0 ? (!Double.isNaN(obj4) && !Double.isNaN(0.0) ? Double.compare(obj4, 0.0) : -1) : 0;
                return i2 > 0;
            }
        }

        boolean obj5 = obj instanceof ClientboundExplodePacket;
        if (!obj5) {
            return false;
        }

        Optional obj6 = ((ClientboundExplodePacket)obj).playerKnockback();
        Function func = resolveFunction41();
        Optional opt = obj6.map(func);
        Boolean flag = false;
        Object obj7 = opt.orElse(flag);
        return (Boolean)obj7;
    }

    public static BooleanSupplier makeReturn302(BackTrackModule backTrackModule) {
        return () -> BackTrackModule.readValue571(backTrackModule);
    }

    public static BooleanSupplier makeReturn303(BackTrackModule backTrackModule) {
        return () -> BackTrackModule.readValue572(backTrackModule);
    }

    public static BooleanSupplier makeReturn304(BackTrackModule backTrackModule) {
        return () -> BackTrackModule.readValue573(backTrackModule);
    }

    public static BooleanSupplier makeReturn305(BackTrackModule backTrackModule) {
        return () -> BackTrackModule.readValue574(backTrackModule);
    }

    public static BooleanSupplier makeReturn306(BackTrackModule backTrackModule) {
        return () -> BackTrackModule.readValue574(backTrackModule);
    }

    public static BooleanSupplier makeReturn307(BackTrackModule backTrackModule) {
        return () -> BackTrackModule.readValue573(backTrackModule);
    }

    public static BooleanSupplier makeReturn308(BackTrackModule backTrackModule) {
        return () -> BackTrackModule.readValue573(backTrackModule);
    }

    public static Runnable makeReturn309(BackTrackModule backTrackModule) {
        return () -> { BackTrackModule.writeValue411(backTrackModule); };
    }

    public static Predicate<LivingEntity> makeReturn310(Minecraft mc, LocalPlayer player) {
        return (_p0) -> BackTrackModule.readValue576(mc, player, (LivingEntity)_p0);
    }

    public static boolean readValue571(BackTrackModule backTrackModule) {
        return backTrackModule.lmb_new_0();
    }

    public static boolean readValue572(BackTrackModule backTrackModule) {
        return backTrackModule.lmb_new_1();
    }

    public static boolean readValue573(BackTrackModule backTrackModule) {
        return backTrackModule.check80();
    }

    public static boolean readValue574(BackTrackModule backTrackModule) {
        return backTrackModule.check81();
    }

    public static void writeValue411(BackTrackModule backTrackModule) {
        backTrackModule.lmb_new_2();
    }

    public static Boolean readValue575(Vec3 vec) {
        return lmb_isSelfKnockback_0(vec);
    }

    public static boolean readValue576(Minecraft mc, LocalPlayer player, LivingEntity living) {
        return lmb_funTimeTarget_0(mc, player, living);
    }

    static {
        int[][] obj = new int[6][];
        int[] ints = new int[]{0, 1, 3, 2};
        ((Object[])obj)[0] = ints;
        int[] ints2 = new int[]{4, 6, 7, 5};
        ((Object[])obj)[1] = ints2;
        int[] ints3 = new int[]{0, 4, 5, 1};
        ((Object[])obj)[2] = ints3;
        int[] ints4 = new int[]{2, 3, 7, 6};
        ((Object[])obj)[3] = ints4;
        int[] ints5 = new int[]{0, 2, 6, 4};
        ((Object[])obj)[4] = ints5;
        int[] ints6 = new int[]{1, 5, 7, 3};
        ((Object[])obj)[5] = ints6;
        countArray26 = obj;
    }

    public enum FunTimePacketAction {
        PASS,
        HOLD,
        FLUSH,
        FLUSH_RECOIL;

        public static Object resolveObject456(Object obj) {
            Enum obj2 = Enum.valueOf(BackTrackModule.FunTimePacketAction.class, (String)obj);
            return (BackTrackModule.FunTimePacketAction)obj2;
        }

        public static Object resolveObject660() {
            return (BackTrackModule.FunTimePacketAction[])values().clone();
        }

        public static Object resolveObject471() {
            BackTrackModule.FunTimePacketAction[] obj = new BackTrackModule.FunTimePacketAction[4];
            BackTrackModule.FunTimePacketAction pass = PASS;
            obj[0] = pass;
            BackTrackModule.FunTimePacketAction hold = HOLD;
            obj[1] = hold;
            BackTrackModule.FunTimePacketAction flush = FLUSH;
            obj[2] = flush;
            BackTrackModule.FunTimePacketAction flushRecoil = FLUSH_RECOIL;
            obj[3] = flushRecoil;
            return obj;
        }
    }

    public record Held(Connection connection, Packet<?> packet, long received) {
        @Override
        public final String toString() {
            Object instance = this;
            return (String)(buildText97((BackTrackModule.Held)instance));
                }

        @Override
        public final int hashCode() {
            Object instance = this;
            return calcNum189((BackTrackModule.Held)instance);
                }

        @Override
        public final boolean equals(Object obj) {
            return equalsImpl(this, obj);
        }

        public Connection connection() {
            Object instance = this;
            return (Connection)(((BackTrackModule.Held)instance).connection);
                }

        public Packet<?> packet() {
            return (Packet<?>)packetImpl(this);
        }

        public long received() {
            return receivedImpl(this);
        }

        private static String buildText97(BackTrackModule.Held held) {
            return RecordSupport.toString(held, BackTrackModule.Held.class, "connection;packet;received", "1:connection\n1:packet\n1:received");
        }

        private static int calcNum189(BackTrackModule.Held held) {
            return RecordSupport.hashCode(held, BackTrackModule.Held.class, "connection;packet;received", "1:connection\n1:packet\n1:received");
        }

        private static boolean evalCheck476(BackTrackModule.Held held, Object obj) {
            return RecordSupport.equals(held, obj, BackTrackModule.Held.class, "connection;packet;received", "1:connection\n1:packet\n1:received");
        }

        public static boolean equalsImpl(Object instance, Object obj) {
            return evalCheck476((BackTrackModule.Held)instance, obj);
        }

        public static Object packetImpl(Object instance) {
            return ((BackTrackModule.Held)instance).packet;
        }

        public static long receivedImpl(Object instance) {
            return ((BackTrackModule.Held)instance).received;
        }

        public static long readReceived(BackTrackModule.Held held) {
            return held.received;
        }

        public static void execStep570(Object obj, Object obj2) {
            if (((BackTrackModule.Held)obj2).connection.isConnected()) {
                PacketListener packetListener = ((BackTrackModule.Held)obj2).connection.getPacketListener();
                if (packetListener != null) {
                    Packet packet = ((BackTrackModule.Held)obj2).packet;
                    if (packetListener.shouldHandleMessage(packet)) {
                        PacketProcessor obj3 = ((Minecraft)obj).packetProcessor();
                        Packet packet2 = ((BackTrackModule.Held)obj2).packet;
                        obj3.scheduleIfPossible(packetListener, packet2);
                        return;
                    }
                }
            }
        }

        public static Packet readPacket(BackTrackModule.Held held) {
            return held.packet;
        }
    }

}
