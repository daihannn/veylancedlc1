package ru.veylance.client.module.visuals;
import ru.veylance.client.module.BooleanSetting;
import ru.veylance.client.module.ClientModule;
import ru.veylance.client.util.ClientRenderTypes;
import ru.veylance.client.util.DangerZoneDifficultySwitch;
import ru.veylance.client.module.ModuleCategory;
import ru.veylance.client.module.ModuleRegistry;
import ru.veylance.client.util.ModuleSuspension;
import ru.veylance.client.module.SliderSetting;
import ru.veylance.client.gui.UiDrawing;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Predicate;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.core.Holder.Reference;
import net.minecraft.core.registries.Registries;
import net.minecraft.util.Mth;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.damagesource.CombatRules;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RespawnAnchorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import ru.veylance.client.util.RecordSupport;

public final class DangerZoneModule extends ClientModule {
    private static final EquipmentSlot[] equipmentSlotArray7;
    private static final double coord270 = 12.0;
    private static final double coord271 = 10.0;
    private final SliderSetting sliderSetting24 = (SliderSetting)this.addSetting(new SliderSetting("radius", "Radius", 3, 8, 1, 5, "blocks"));
    private final SliderSetting heavySetting = (SliderSetting)this.addSetting(new SliderSetting("heavy", "Heavy damage", 20, 90, 5, 50, "%"));
    private final BooleanSetting anchorsSetting = (BooleanSetting)this.addSetting(new BooleanSetting("anchors", "Respawn anchors", true));
    private final BooleanSetting labelSetting = (BooleanSetting)this.addSetting(new BooleanSetting("label", "Damage under crosshair", true));
    private List entries126 = List.of();
    private float ratio1425 = 0.0F;
    private float ratio1426 = 20.0F;
    private int count1110;
    private List entries127 = List.of();
    private int count1111;
    private float ratio1427;
    private long stamp428;

    public DangerZoneModule() {
        super("dangerzone", "DangerZone", ModuleCategory.VISUALS, "hud-eye", 0.0F, false);
    }

    private static DangerZoneModule active() {
        DangerZoneModule obj = ModuleRegistry.INSTANCE == null ? null : (DangerZoneModule)ModuleRegistry.INSTANCE.getByClass(DangerZoneModule.class);
        return obj != null && obj.isEnabled() && !ModuleSuspension.isSuspended() ? obj : null;
    }

    @Override
    protected void onDisable() {
        this.entries126 = List.of();
        this.ratio1425 = 0.0F;
    }

    @Override
    public void tick(Minecraft mc) {
        LocalPlayer player = mc.player;
        if (this.isEnabled() && player != null && mc.level != null && !player.isCreative() && !player.isSpectator()) {
            if (--this.count1110 <= 0) {
                this.count1110 = 3;
                this.ratio1426 = player.getHealth() + player.getAbsorptionAmount();
                List list = this.resolveList27(mc.level, player);
                if (list.isEmpty()) {
                    this.entries126 = List.of();
                    this.ratio1425 = 0.0F;
                } else {
                    DangerZoneModule.Profile obj = profile(player);
                    int i = this.sliderSetting24.getValue();
                    BlockPos pos = player.blockPosition();
                    ArrayList list2 = new ArrayList();
                    float f = this.ratio1426 * this.heavySetting.getValue().intValue() / 100.0F;

                    for (int i2 = -i; i2 <= i; i2++) {
                        for (int i3 = -i; i3 <= i; i3++) {
                            if (i2 * i2 + i3 * i3 <= i * i + i) {
                                BlockPos obj2 = resolveBlockPos2(mc.level, pos.offset(i2, 0, i3));
                                if (obj2 != null) {
                                    AABB obj3 = player.getDimensions(player.getPose()).makeBoundingBox(Vec3.atBottomCenterOf(obj2));
                                    float f2 = compute212(mc.level, player, obj, list, obj3);
                                    if (f2 >= f) {
                                        list2.add(new DangerZoneModule.Cell(obj2.below(), f2));
                                    }
                                }
                            }
                        }
                    }

                    this.entries126 = list2;
                    this.ratio1425 = compute212(mc.level, player, obj, list, player.getBoundingBox());
                }
            }
        } else {
            this.entries126 = List.of();
            this.ratio1425 = 0.0F;
        }
    }

    private List resolveList27(Level level, LocalPlayer player) {
        ArrayList obj = new ArrayList();
        double d = 12.0 + this.sliderSetting24.getValue().intValue();

        for (EndCrystal endCrystal : (Iterable<EndCrystal>)(Object)level.getEntitiesOfClass(EndCrystal.class, player.getBoundingBox().inflate(d), ((Predicate)((_p0) -> ((EndCrystal)_p0).isAlive())))) {
            obj.add(new DangerZoneModule.Threat(endCrystal.position(), 12.0, false));
        }

        if (this.anchorsSetting.getValue()) {
            if (--this.count1111 <= 0) {
                this.count1111 = 4;
                ArrayList list = new ArrayList();
                int i = (int)(10.0 + this.sliderSetting24.getValue().intValue());
                BlockPos pos = player.blockPosition();

                for (BlockPos pos2 : BlockPos.betweenClosed(pos.offset(-i, -6, -i), pos.offset(i, 6, i))) {
                    BlockState blockState = level.getBlockState(pos2);
                    if (blockState.is(Blocks.RESPAWN_ANCHOR)
                        && blockState.getValue(RespawnAnchorBlock.CHARGE) > 0
                        && !level.environmentAttributes().getValue(EnvironmentAttributes.RESPAWN_ANCHOR_WORKS, pos2)) {
                        list.add(pos2.immutable());
                    }
                }

                this.entries127 = list;
            }

            for (BlockPos pos3 : (Iterable<BlockPos>)(Object)(this.entries127)) {
                obj.add(new DangerZoneModule.Threat(Vec3.atCenterOf(pos3), 10.0, true));
            }
        }

        return obj;
    }

    private static BlockPos resolveBlockPos2(Level level, BlockPos pos) {
        for (int i = 1; i >= -3; i--) {
            BlockPos obj = pos.above(i);
            BlockPos pos2 = obj.below();
            if (level.getBlockState(pos2).isFaceSturdy(level, pos2, Direction.UP)
                && level.getBlockState(obj).getCollisionShape(level, obj).isEmpty()
                && level.getBlockState(obj.above()).getCollisionShape(level, obj.above()).isEmpty()) {
                return obj;
            }
        }

        return null;
    }

    private static DangerZoneModule.Profile profile(LocalPlayer player) {
        Registry obj = player.level().registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
        Reference reference = (Reference)(obj.get(Enchantments.PROTECTION).orElse(null));
        Reference reference2 = (Reference)(obj.get(Enchantments.BLAST_PROTECTION).orElse(null));
        int i = 0;
        int i2 = 0;

        for (EquipmentSlot equipmentSlot : equipmentSlotArray7) {
            ItemStack itemBySlot = player.getItemBySlot(equipmentSlot);
            if (!itemBySlot.isEmpty()) {
                i += reference == null ? 0 : EnchantmentHelper.getItemEnchantmentLevel(reference, itemBySlot);
                i2 += reference2 == null ? 0 : EnchantmentHelper.getItemEnchantmentLevel(reference2, itemBySlot);
            }
        }

        int obj2 = 25;
        if (player.hasEffect(MobEffects.RESISTANCE)) {
            obj2 -= (player.getEffect(MobEffects.RESISTANCE).getAmplifier() + 1) * 5;
        }

        return new DangerZoneModule.Profile(player.getArmorValue(), (float)player.getAttributeValue(Attributes.ARMOR_TOUGHNESS), i, i2, obj2);
    }

    private static float compute212(Level level, LocalPlayer player, DangerZoneModule.Profile profile, List list, AABB box) {
        float obj = 0.0F;

        for (DangerZoneModule.Threat threat : (Iterable<DangerZoneModule.Threat>)(Object)(list)) {
            obj = Math.max(obj, compute210(level, player, profile, threat, box));
        }

        return obj;
    }

    private static float compute210(Level level, LocalPlayer player, DangerZoneModule.Profile profile, DangerZoneModule.Threat threat, AABB box) {
        Vec3 vec3 = new Vec3((box.minX + box.maxX) / 2.0, box.minY, (box.minZ + box.maxZ) / 2.0);
        double d = threat.center().distanceTo(vec3) / threat.power();
        if (d > 1.0) {
            return 0.0F;
        }

        double obj = (1.0 - d) * compute211(level, player, threat.center(), box);
        float f = (float)((obj * obj + obj) / 2.0 * 7.0 * threat.power() + 1.0);

        f = switch (DangerZoneDifficultySwitch.difficultyCases[level.getDifficulty().ordinal()]) {
            case 1 -> 0.0F;
            case 2 -> Math.min(f / 2.0F + 1.0F, f);
            case 3 -> f * 1.5F;
            default -> f;
        };
        if (f <= 0.0F) {
            return 0.0F;
        }

        DamageSource obj2 = threat.anchor() ? level.damageSources().badRespawnPointExplosion(threat.center()) : level.damageSources().explosion(null, null);
        float damageAfterAbsorb = CombatRules.getDamageAfterAbsorb(player, f, obj2, profile.armor(), profile.toughness());
        damageAfterAbsorb = Math.max(damageAfterAbsorb * profile.resistance() / 25.0F, 0.0F);
        int i = Mth.clamp(profile.protection() + profile.blast() * 2, 0, 20);
        return CombatRules.getDamageAfterMagicAbsorb(damageAfterAbsorb, i);
    }

    private static float compute211(Level level, LocalPlayer player, Vec3 vec, AABB box) {
        double obj = 1.0 / ((box.maxX - box.minX) * 2.0 + 1.0);
        double d = 1.0 / ((box.maxY - box.minY) * 2.0 + 1.0);
        double d2 = 1.0 / ((box.maxZ - box.minZ) * 2.0 + 1.0);
        double d3 = (1.0 - Math.floor(1.0 / obj) * obj) / 2.0;
        double d4 = (1.0 - Math.floor(1.0 / d2) * d2) / 2.0;
        int i = 0;
        int i2 = 0;

        for (double d5 = 0.0; d5 <= 1.0; d5 += obj) {
            for (double d6 = 0.0; d6 <= 1.0; d6 += d) {
                for (double d7 = 0.0; d7 <= 1.0; d7 += d2) {
                    Vec3 vec3 = new Vec3(
                        Mth.lerp(d5, box.minX, box.maxX) + d3, Mth.lerp(d6, box.minY, box.maxY), Mth.lerp(d7, box.minZ, box.maxZ) + d4
                    );
                    if (level.clip(new ClipContext(vec3, vec, Block.COLLIDER, Fluid.NONE, player)).getType() == Type.MISS) {
                        i++;
                    }

                    i2++;
                }
            }
        }

        return i2 == 0 ? 0.0F : (float)i / i2;
    }

    public void process289(LevelRenderContext levelRenderContext) {
        if (active() != null && !this.entries126.isEmpty()) {
            Vec3 pos = levelRenderContext.levelState().cameraRenderState.pos;
            float f = 0.75F + 0.25F * (float)Math.sin(System.nanoTime() / 1.0E9 * 5.0);
            float[] floats = new float[this.entries126.size() * 12];
            float[] floats2 = new float[this.entries126.size() * 8];
            int[] ints = new int[this.entries126.size() * 4];
            int i = 0;

            for (DangerZoneModule.Cell cell : (Iterable<DangerZoneModule.Cell>)(Object)(this.entries126)) {
                boolean obj = cell.damage() >= this.ratio1426;
                float f2 = Math.min(1.0F, cell.damage() / Math.max(1.0F, this.ratio1426));
                int i2 = obj ? 16724040 : 16761402;
                float f3 = obj ? 0.55F * f : 0.2F + 0.3F * f2;
                int i3 = Math.round(f3 * 255.0F) << 24 | i2;
                float f4 = (float)(cell.ground().getX() - pos.x);
                float f5 = (float)(cell.ground().getY() + 1.01 - pos.y);
                float f6 = (float)(cell.ground().getZ() - pos.z);
                float[][] floats3 = new float[][]{
                    {f4 + 0.04F, f6 + 0.04F},
                    {f4 + 0.04F, f6 + 1.0F - 0.04F},
                    {f4 + 1.0F - 0.04F, f6 + 1.0F - 0.04F},
                    {f4 + 1.0F - 0.04F, f6 + 0.04F}
                };
                float[][] floats4 = new float[][]{{0.0F, 0.0F}, {0.0F, 1.0F}, {1.0F, 1.0F}, {1.0F, 0.0F}};

                for (int i4 = 0; i4 < 4; i4++) {
                    floats[i * 3] = floats3[i4][0];
                    floats[i * 3 + 1] = f5;
                    floats[i * 3 + 2] = floats3[i4][1];
                    floats2[i * 2] = floats4[i4][0];
                    floats2[i * 2 + 1] = floats4[i4][1];
                    ints[i] = i3;
                    i++;
                }
            }

            ClientRenderTypes.submitQuads(levelRenderContext.submitNodeCollector(), levelRenderContext.poseStack(), ClientRenderTypes.glowCube(), floats, floats2, ints, 0, i);
        }
    }

    public static void render176(GuiGraphicsExtractor graphics) {
        DangerZoneModule obj = active();
        if (obj != null && obj.labelSetting.getValue()) {
            long obj2 = System.nanoTime();
            float f = obj.stamp428 == 0L ? 0.016666668F : Math.min(0.05F, (float)(obj2 - obj.stamp428) / 1.0E9F);
            obj.stamp428 = obj2;
            float f2 = obj.ratio1426 * obj.heavySetting.getValue().intValue() / 100.0F;
            boolean flag = obj.ratio1425 >= f2 && obj.ratio1425 > 0.5F;
            obj.ratio1427 = obj.ratio1427 + ((flag ? 1 : 0) - obj.ratio1427) * (1.0F - (float)Math.exp(-f * 12.0F));
            if (!(obj.ratio1427 < 0.02F)) {
                boolean obj3 = obj.ratio1425 >= obj.ratio1426;
                String str = String.format(Locale.ROOT, "-%.1f ❤", obj.ratio1425 / 2.0F) + (obj3 ? "  СМЕРТЬ" : "");
                int i = Math.round(obj.ratio1427 * 255.0F);
                int i2 = i << 24 | (obj3 ? 16731486 : 16761402);
                float f3 = graphics.guiWidth() / 2.0F;
                float f4 = graphics.guiHeight() / 2.0F + 18.5F;
                UiDrawing.measure8(graphics, UiDrawing.face16, str, f3, f4 + 1.0F, 10.0F, Math.round(i * 0.55F) << 24);
                UiDrawing.measure8(graphics, UiDrawing.face16, str, f3, f4, 10.0F, i2);
            }
        }
    }

    static {
        EquipmentSlot[] obj = new EquipmentSlot[4];
        EquipmentSlot head = EquipmentSlot.HEAD;
        obj[0] = head;
        EquipmentSlot chest = EquipmentSlot.CHEST;
        obj[1] = chest;
        EquipmentSlot legs = EquipmentSlot.LEGS;
        obj[2] = legs;
        EquipmentSlot feet = EquipmentSlot.FEET;
        obj[3] = feet;
        equipmentSlotArray7 = obj;
    }

    public record Cell(BlockPos ground, float damage) {
        @Override
        public final String toString() {
            return RecordSupport.toString(this, DangerZoneModule.Cell.class, "ground;damage", "1:ground\n1:damage");
        }

        @Override
        public final int hashCode() {
            return RecordSupport.hashCode(this, DangerZoneModule.Cell.class, "ground;damage", "1:ground\n1:damage");
        }

        @Override
        public final boolean equals(Object obj) {
            return RecordSupport.equals(this, obj, DangerZoneModule.Cell.class, "ground;damage", "1:ground\n1:damage");
        }
    }

    public record Profile(float armor, float toughness, int protection, int blast, int resistance) {
        @Override
        public final String toString() {
            return RecordSupport.toString(
                this,
                DangerZoneModule.Profile.class,
                "armor;toughness;protection;blast;resistance",
                "1:armor\n1:toughness\n1:protection\n1:blast\n1:resistance"
            );
        }

        @Override
        public final int hashCode() {
            return RecordSupport.hashCode(
                this,
                DangerZoneModule.Profile.class,
                "armor;toughness;protection;blast;resistance",
                "1:armor\n1:toughness\n1:protection\n1:blast\n1:resistance"
            );
        }

        @Override
        public final boolean equals(Object obj) {
            return RecordSupport.equals(
                this,
                obj,
                DangerZoneModule.Profile.class,
                "armor;toughness;protection;blast;resistance",
                "1:armor\n1:toughness\n1:protection\n1:blast\n1:resistance"
            );
        }
    }

    public record Threat(Vec3 center, double power, boolean anchor) {
        @Override
        public final String toString() {
            return RecordSupport.toString(this, DangerZoneModule.Threat.class, "center;power;anchor", "1:center\n1:power\n1:anchor");
        }

        @Override
        public final int hashCode() {
            return RecordSupport.hashCode(this, DangerZoneModule.Threat.class, "center;power;anchor", "1:center\n1:power\n1:anchor");
        }

        @Override
        public final boolean equals(Object obj) {
            return RecordSupport.equals(this, obj, DangerZoneModule.Threat.class, "center;power;anchor", "1:center\n1:power\n1:anchor");
        }
    }
}
