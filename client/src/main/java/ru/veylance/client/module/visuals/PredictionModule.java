package ru.veylance.client.module.visuals;
import ru.veylance.client.module.BooleanSetting;
import ru.veylance.client.module.ClientModule;
import ru.veylance.client.module.ModuleCategory;
import ru.veylance.client.util.ModuleSuspension;
import ru.veylance.client.module.MultiSelectSetting;
import ru.veylance.client.module.misc.NameProtectModule;
import ru.veylance.client.util.PredictionHud;
import ru.veylance.client.util.PredictionKindSwitch;
import ru.veylance.client.gui.PredictionTrailRenderer;
import ru.veylance.client.util.ProjectilePrediction;
import ru.veylance.client.module.SliderSetting;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.ToDoubleFunction;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelExtractionContext;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import ru.veylance.client.util.RecordSupport;

public final class PredictionModule extends ClientModule {
    private static final int count1172 = 24;
    private static final int count1173 = 64;
    private static final int count1174 = 240;
    private static final double coord330 = 65536.0;
    private static final long stamp470 = Long.MIN_VALUE;
    private final BooleanSetting pearlsSetting = new BooleanSetting("pearls", "Ender pearls", true);
    private final BooleanSetting arrowsSetting = new BooleanSetting("arrows", "Arrow projectiles", true);
    private final BooleanSetting booleanSetting38 = new BooleanSetting("items", "Items", true);
    private final BooleanSetting booleanSetting39 = new BooleanSetting("potions", "Potions", true);
    private final BooleanSetting otherprojectilesSetting = new BooleanSetting("otherProjectiles", "Other projectiles", true);
    private final MultiSelectSetting multiSelectSetting6 = (MultiSelectSetting)this.addSetting(
        new MultiSelectSetting("show", "Show", List.of(this.pearlsSetting, this.arrowsSetting, this.booleanSetting38, this.booleanSetting39, this.otherprojectilesSetting))
    );
    private final BooleanSetting booleanSetting40 = (BooleanSetting)this.addSetting(new BooleanSetting("throughWalls", "Through walls", true));
    private final BooleanSetting previewSetting = (BooleanSetting)this.addSetting(new BooleanSetting("preview", "Throw preview", true));
    private final BooleanSetting showownerSetting = (BooleanSetting)this.addSetting(new BooleanSetting("showOwner", "Show owner", true));
    private final BooleanSetting edgemarkersSetting = (BooleanSetting)this.addSetting(new BooleanSetting("edgeMarkers", "Off-screen landings", true));
    private final BooleanSetting landingmarkerSetting = (BooleanSetting)this.addSetting(new BooleanSetting("landingMarker", "Landing marker", true));
    private final SliderSetting sliderSetting67 = (SliderSetting)this.addSetting(new SliderSetting("width", "Width", 1, 8, 1, 3, "blocks", 100));
    private final SliderSetting sliderSetting68 = (SliderSetting)this.addSetting(new SliderSetting("opacity", "Opacity", 10, 100, 5, 100, "%"));
    private final SliderSetting sliderSetting69 = (SliderSetting)this.addSetting(new SliderSetting("glow", "Glow", 0, 100, 5, 100, "%"));
    private final Map table107 = new LinkedHashMap();
    private LocalPlayer player12;
    private ClientLevel level8;
    private long stamp471;
    private long stamp472;
    private List entries139 = List.of();
    private final PredictionHud predictionHud1 = new PredictionHud(this);

    public PredictionModule() {
        super("prediction", "Prediction", ModuleCategory.VISUALS, "hud-arrow-up", 0.0F, false);
        this.addColorSettings(210, 260, "By type", "Rainbow");
    }

    public MultiSelectSetting resolveMultiSelectSetting9() {
        return this.multiSelectSetting6;
    }

    public BooleanSetting resolveBooleanSetting54() {
        return this.pearlsSetting;
    }

    public BooleanSetting resolveBooleanSetting49() {
        return this.arrowsSetting;
    }

    public BooleanSetting resolveBooleanSetting51() {
        return this.booleanSetting38;
    }

    public BooleanSetting resolveBooleanSetting55() {
        return this.booleanSetting39;
    }

    public BooleanSetting resolveBooleanSetting53() {
        return this.otherprojectilesSetting;
    }

    public BooleanSetting resolveBooleanSetting58() {
        return this.booleanSetting40;
    }

    public BooleanSetting resolveBooleanSetting57() {
        return this.showownerSetting;
    }

    public BooleanSetting resolveBooleanSetting50() {
        return this.edgemarkersSetting;
    }

    public BooleanSetting resolveBooleanSetting56() {
        return this.previewSetting;
    }

    public BooleanSetting resolveBooleanSetting52() {
        return this.landingmarkerSetting;
    }

    public SliderSetting resolveSliderSetting39() {
        return this.sliderSetting67;
    }

    public SliderSetting resolveSliderSetting38() {
        return this.sliderSetting68;
    }

    public SliderSetting resolveSliderSetting37() {
        return this.sliderSetting69;
    }

    public List resolveList28() {
        return this.entries139;
    }

    public PredictionHud resolvePredictionHud() {
        return this.predictionHud1;
    }

    private boolean selected(ProjectilePrediction.Kind kind) {
        return switch (PredictionKindSwitch.kindCases[kind.ordinal()]) {
            case 1 -> this.pearlsSetting.getValue();
            case 2 -> this.arrowsSetting.getValue();
            case 3 -> this.booleanSetting38.getValue();
            case 4 -> this.booleanSetting39.getValue();
            case 5 -> this.otherprojectilesSetting.getValue();
            default -> throw new MatchException(null, null);
        };
    }

    @Override
    public void tick(Minecraft mc) {
        if (this.check325(mc) && !mc.options.getCameraType().isFirstPerson()) {
            this.reset39();
        }
    }

    @Override
    protected void onEnable() {
        this.reset39();
    }

    public void process333(LevelExtractionContext levelExtractionContext) {
        Minecraft minecraft = Minecraft.getInstance();
        if (this.check325(minecraft) && levelExtractionContext.level() == this.level8 && minecraft.options.getCameraType().isFirstPerson()) {
            long obj = System.nanoTime();
            float f = this.stamp471 == 0L ? 0.016666668F : Mth.clamp((float)(obj - this.stamp471) / 1.0E9F, 0.0F, 0.1F);
            this.stamp471 = this.stamp472 = obj;

            for (PredictionModule.Track track : (Iterable<PredictionModule.Track>)(Object)(this.table107.values())) {
                track.enabled473 = false;
            }

            float gameTimeDeltaPartialTick = levelExtractionContext.deltaTracker().getGameTimeDeltaPartialTick(!this.level8.tickRateManager().isEntityFrozen(this.player12));
            if (this.isEnabled()) {
                this.update197(minecraft);
                if (this.previewSetting.getValue() && this.player12.isAlive() && !this.player12.isSpectator() && minecraft.gui.screen() == null && minecraft.gui.overlay() == null) {
                    ProjectilePrediction.Launch obj5 = this.resolveLaunch(gameTimeDeltaPartialTick);
                    if (obj5 != null && this.selected(obj5.kind())) {
                        this.apply26(obj5);
                    }
                }
            }

            if (this.table107.size() > 64) {
                Iterator obj6 = this.table107.values().iterator();

                while (this.table107.size() > 64 && obj6.hasNext()) {
                    if (!((PredictionModule.Track)obj6.next()).enabled473) {
                        obj6.remove();
                    }
                }
            }

            ArrayList obj7 = new ArrayList(this.table107.size());
            float f2 = 1.0F - (float)Math.exp(-f * 16.0F);
            float f3 = 1.0F - (float)Math.exp(-f * 9.0F);
            float f4 = 1.0F - (float)Math.pow(0.9, f * 60.0F);
            float f5 = 1.0F - (float)Math.pow(0.7, f * 60.0F);
            Iterator it = this.table107.values().iterator();

            while (it.hasNext()) {
                PredictionModule.Track obj2 = (PredictionModule.Track)it.next();
                boolean flag = obj2.enabled473 && (obj2.stamp469 == Long.MIN_VALUE || obj2.flight1 == null || !isInRange2(obj2.flight1));
                obj2.ratio1588 = obj2.ratio1588 + ((flag ? 1 : 0) - obj2.ratio1588) * (flag ? f2 : f3);
                if (flag) {
                    obj2.ratio1589 = Math.min(1.0F, obj2.ratio1589 + f / 0.28F);
                }

                if (!obj2.enabled473 && obj2.ratio1588 < 0.015F) {
                    it.remove();
                } else if (!(obj2.ratio1588 < 0.015F) && obj2.flight1 != null && obj2.flight1.points().size() >= 2) {
                    ProjectilePrediction.Flight obj3;
                    if (!obj2.enabled473 && obj2.flight6 != null) {
                        obj3 = obj2.flight6;
                    } else if (obj2.stamp469 == Long.MIN_VALUE) {
                        obj3 = resolveFlight2(obj2.flight6, obj2.flight1, f5);
                    } else {
                        obj3 = resolveFlight4(obj2, resolveFlight(obj2, resolveFlight3(obj2.flight5, obj2.flight1, gameTimeDeltaPartialTick), gameTimeDeltaPartialTick), f4);
                    }

                    obj2.flight6 = obj3;
                    AABB box = resolveAABB5(obj3.hit(), gameTimeDeltaPartialTick);
                    HitResult hitResult = obj3.hit();
                    Entity entity;
                    if (hitResult instanceof EntityHitResult) {
                        entity = ((EntityHitResult)hitResult).getEntity();
                    } else {
                        entity = null;
                    }

                    Entity obj4 = entity;
                    if (box != null && obj2.aABB3 != null && obj2.entity3 == obj4 && obj2.aABB3.getCenter().distanceToSqr(box.getCenter()) <= 16.0) {
                        box = resolveAABB4(obj2.aABB3, box, 1.0F - (float)Math.pow(0.9, f * 60.0F));
                    }

                    obj2.aABB3 = box;
                    obj2.entity3 = obj4;
                    Player player = resolvePlayer2(obj2.entity1);
                    obj7.add(
                        new PredictionModule.FlightView(
                            obj2.stamp469,
                            obj2.kind4,
                            obj2.flight6,
                            obj2.stamp469 == Long.MIN_VALUE,
                            smooth(obj2.ratio1588) * this.sliderSetting68.getValue().intValue() / 100.0F,
                            smooth(obj2.ratio1589),
                            box,
                            icon(obj2.entity1, obj2.kind4),
                            player == null ? "Unknown" : (player == this.player12 ? "You" : NameProtectModule.resolveLabel46(player.getName().getString())),
                            player == null ? null : player.getUUID()
                        )
                    );
                }
            }

            this.entries139 = List.copyOf(obj7);
        } else {
            this.reset39();
        }
    }

    public void process334(LevelRenderContext levelRenderContext) {
        if (!ModuleSuspension.isSuspended()
            && !this.entries139.isEmpty()
            && Minecraft.getInstance().level == this.level8
            && Minecraft.getInstance().options.getCameraType().isFirstPerson()) {
            for (PredictionModule.FlightView flightView : (Iterable<PredictionModule.FlightView>)(Object)(this.entries139)) {
                int[] obj = this.blendColor21(flightView.kind(), this.stamp472);
                if (flightView.flight().hit() instanceof EntityHitResult) {
                    obj = new int[]{16726104, 16726104};
                }

                PredictionTrailRenderer.process391(
                    levelRenderContext,
                    flightView.flight().points(),
                    this.landingmarkerSetting.getValue() ? flightView.flight().hit() : null,
                    flightView.targetBox(),
                    obj[0],
                    obj[1],
                    flightView.opacity(),
                    this.sliderSetting67.getValue().intValue() / 100.0F,
                    this.sliderSetting69.getValue().intValue() / 100.0F,
                    this.booleanSetting40.getValue(),
                    this.stamp472,
                    flightView.progress()
                );
            }
        }
    }

    private void update197(Minecraft mc) {
        Entity cameraEntity = mc.getCameraEntity();
        Vec3 vec = cameraEntity == null ? this.player12.position() : cameraEntity.position();
        ArrayList list = new ArrayList();

        for (Entity entity : this.level8.entitiesForRendering()) {
            ProjectilePrediction.Kind obj = ProjectilePrediction.kind(entity);
            if (obj != null && this.selected(obj) && !entity.isRemoved() && entity.distanceToSqr(vec) <= 65536.0) {
                list.add(entity);
            }
        }

        list.sort(Comparator.comparingDouble(makeToDoubleFunction6(vec)));
        int i = 0;

        for (Entity entity2 : (Iterable<Entity>)(Object)(list)) {
            if (i >= 24) {
                break;
            }

            ProjectilePrediction.Launch obj2 = ProjectilePrediction.fromEntity(entity2, 1.0F);
            if (obj2 != null) {
                long obj3 = (long)entity2.getId() << 1;
                PredictionModule.Track track = (PredictionModule.Track)this.table107.get(obj3);
                if (track == null || track.entity1 != entity2 || track.kind4 != obj2.kind()) {
                    track = new PredictionModule.Track(obj3, obj2.kind(), entity2);
                    this.table107.put(obj3, track);
                }

                if (track.count1171 != entity2.tickCount || track.flight1 == null) {
                    ProjectilePrediction.Flight obj4 = ProjectilePrediction.simulate(this.level8, obj2, 240);
                    track.flight5 = track.flight1;
                    track.flight1 = obj4;
                    track.count1171 = entity2.tickCount;
                }

                track.enabled473 = true;
                i++;
            }
        }
    }

    private ProjectilePrediction.Launch resolveLaunch(float f) {
        if (this.player12.isUsingItem()) {
            return this.resolveLaunch2(this.player12.getUsedItemHand(), f);
        }

        ProjectilePrediction.Launch obj = this.resolveLaunch2(InteractionHand.MAIN_HAND, f);
        return obj != null ? obj : this.resolveLaunch2(InteractionHand.OFF_HAND, f);
    }

    private ProjectilePrediction.Launch resolveLaunch2(InteractionHand interactionHand, float f) {
        ProjectilePrediction.Launch obj = ProjectilePrediction.fromHandInterpolated(this.player12, interactionHand, f);
        return obj != null && obj.kind() != ProjectilePrediction.Kind.ITEM ? obj : null;
    }

    private void apply26(ProjectilePrediction.Launch launch) {
        PredictionModule.Track obj = (PredictionModule.Track)this.table107.get(Long.MIN_VALUE);
        if (obj == null || obj.kind4 != launch.kind()) {
            obj = new PredictionModule.Track(Long.MIN_VALUE, launch.kind(), null);
            this.table107.put(Long.MIN_VALUE, obj);
        }

        ProjectilePrediction.Flight obj2 = ProjectilePrediction.simulate(this.level8, launch, 240);
        ArrayList list = new ArrayList(obj2.points().size());
        Vec3 vec = Entity.calculateViewVector(this.player12.getXRot(), this.player12.getYRot());
        Vec3 vec2 = Entity.calculateViewVector(0.0F, this.player12.getYRot() + 90.0F);
        boolean flag = !this.player12.isUsingItem() ? this.resolveLaunch2(InteractionHand.MAIN_HAND, 1.0F) == null : this.player12.getUsedItemHand() == InteractionHand.OFF_HAND;
        HumanoidArm humanoidArm = flag ? this.player12.getMainArm().getOpposite() : this.player12.getMainArm();
        Vec3 vec3 = vec.scale(0.4).add(vec2.scale(humanoidArm == HumanoidArm.RIGHT ? 0.3 : -0.3)).add(0.0, -0.2, 0.0);

        for (int i = 0; i < obj2.points().size(); i++) {
            list.add(obj2.points().get(i).add(vec3.scale(Math.max(0.0, 1.0 - i / 7.0))));
        }

        obj.flight1 = new ProjectilePrediction.Flight(list, obj2.hit(), obj2.ticks());
        obj.enabled473 = true;
    }

    private static ProjectilePrediction.Flight resolveFlight3(ProjectilePrediction.Flight flight, ProjectilePrediction.Flight flight2, float f) {
        if (flight != null && !(f >= 0.999F) && flight.points().size() >= 2) {
            int obj = flight2.points().size();
            ArrayList list = new ArrayList(obj);

            for (int i = 0; i < obj; i++) {
                Vec3 obj2 = i == obj - 1 ? flight.points().getLast() : flight.points().get(Math.min(i, flight.points().size() - 1));
                list.add(obj2.lerp(flight2.points().get(i), f));
            }

            Vec3 last = (Vec3)list.getLast();
            Object obj3 = flight2.hit();
            if (obj3 instanceof BlockHitResult blockHitResult && blockHitResult.getType() == Type.BLOCK) {
                obj3 = new BlockHitResult(last, blockHitResult.getDirection(), blockHitResult.getBlockPos(), blockHitResult.isInside());
                return new ProjectilePrediction.Flight(List.copyOf(list), (HitResult)obj3, flight2.ticks());
            } else {
                if (obj3 instanceof EntityHitResult entityHitResult) {
                    obj3 = new EntityHitResult(entityHitResult.getEntity(), last);
                }

                return new ProjectilePrediction.Flight(List.copyOf(list), (HitResult)obj3, flight2.ticks());
            }
        } else {
            return flight2;
        }
    }

    private static ProjectilePrediction.Flight resolveFlight(PredictionModule.Track track, ProjectilePrediction.Flight flight, float f) {
        if (track.flight5 == null && track.entity1 != null && flight.points().size() >= 2) {
            Vec3 position = track.entity1.getPosition(f);
            if (position.distanceToSqr(flight.points().getFirst()) > 16.0) {
                return flight;
            }

            ArrayList obj = new ArrayList<>(flight.points());
            obj.set(0, position);
            return new ProjectilePrediction.Flight(obj, flight.hit(), flight.ticks());
        } else {
            return flight;
        }
    }

    private static ProjectilePrediction.Flight resolveFlight4(PredictionModule.Track track, ProjectilePrediction.Flight flight, float f) {
        List obj = flight.points();
        Vec3 last = (Vec3)obj.getLast();
        if (track.position14 != null && !(track.position14.distanceToSqr(last) > 36.0)) {
            track.position14 = track.position14.lerp(last, f);
            Vec3 vec = track.position14.subtract(last);
            if (vec.lengthSqr() < 1.0E-8) {
                return flight;
            }

            double[] obj2 = new double[obj.size()];

            for (int i = 1; i < obj.size(); i++) {
                obj2[i] = obj2[i - 1] + ((Vec3)obj.get(i)).distanceTo((Vec3)obj.get(i - 1));
            }

            double obj4 = obj2[obj2.length - 1];
            if (obj4 < 1.0E-4) {
                return flight;
            }

            ArrayList obj3 = new ArrayList(obj.size());

            for (int i2 = 0; i2 < obj.size(); i2++) {
                obj3.add(((Vec3)obj.get(i2)).add(vec.scale(smooth((float)(obj2[i2] / obj4)))));
            }

            return new ProjectilePrediction.Flight(obj3, resolveHitResult(flight.hit(), (Vec3)obj3.getLast()), flight.ticks());
        } else {
            track.position14 = last;
            return flight;
        }
    }

    private static ProjectilePrediction.Flight resolveFlight2(ProjectilePrediction.Flight flight, ProjectilePrediction.Flight flight2, float f) {
        List obj = flight2.points();
        List list = flight == null ? List.of() : flight.points();
        if (list.size() >= 2 && obj.size() >= 2) {
            Vec3 first = (Vec3)obj.getFirst();
            Vec3 first2 = (Vec3)list.getFirst();
            if (((Vec3)list.getLast()).subtract(first2).distanceToSqr(((Vec3)obj.getLast()).subtract(first)) > 144.0) {
                return flight2;
            }

            ArrayList obj2 = new ArrayList(obj.size());
            obj2.add(first);

            for (int i = 1; i < obj.size(); i++) {
                Vec3 obj3 = (i == obj.size() - 1 ? (Vec3)list.getLast() : (Vec3)list.get(Math.min(i, list.size() - 1))).subtract(first2);
                obj2.add(first.add(obj3.lerp(((Vec3)obj.get(i)).subtract(first), f)));
            }

            return new ProjectilePrediction.Flight(obj2, resolveHitResult(flight2.hit(), (Vec3)obj2.getLast()), flight2.ticks());
        } else {
            return flight2;
        }
    }

    private static HitResult resolveHitResult(HitResult hitResult, Vec3 vec) {
        if (hitResult instanceof BlockHitResult blockHitResult && hitResult.getType() == Type.BLOCK) {
            return new BlockHitResult(vec, blockHitResult.getDirection(), blockHitResult.getBlockPos(), blockHitResult.isInside());
        } else {
            return hitResult instanceof EntityHitResult entityHitResult ? new EntityHitResult(entityHitResult.getEntity(), vec) : hitResult;
        }
    }

    private static boolean isInRange2(ProjectilePrediction.Flight flight) {
        if (flight.hit() != null && flight.hit().getType() != Type.MISS) {
            List obj = flight.points();
            double d = 0.0;

            for (int i = 1; i < obj.size() && d < 0.05; i++) {
                d += ((Vec3)obj.get(i)).distanceTo((Vec3)obj.get(i - 1));
            }

            return d < 0.05;
        } else {
            return false;
        }
    }

    private static AABB resolveAABB5(HitResult hitResult, float f) {
        if (hitResult instanceof EntityHitResult) {
            Entity entity = ((EntityHitResult)hitResult).getEntity();
            return entity.getBoundingBox().move(entity.getPosition(f).subtract(entity.position()));
        } else {
            return null;
        }
    }

    private static AABB resolveAABB4(AABB box, AABB box2, float f) {
        return new AABB(
            Mth.lerp(f, box.minX, box2.minX),
            Mth.lerp(f, box.minY, box2.minY),
            Mth.lerp(f, box.minZ, box2.minZ),
            Mth.lerp(f, box.maxX, box2.maxX),
            Mth.lerp(f, box.maxY, box2.maxY),
            Mth.lerp(f, box.maxZ, box2.maxZ)
        );
    }

    private static Player resolvePlayer2(Entity entity) {
        Entity obj;
        if (entity instanceof Projectile) {
            obj = ((Projectile)entity).getOwner();
        } else if (entity instanceof ItemEntity) {
            obj = ((ItemEntity)entity).getOwner();
        } else {
            obj = null;
        }

        return obj instanceof Player player ? player : null;
    }

    private static ItemStack icon(Entity entity, ProjectilePrediction.Kind kind) {
        if (entity instanceof ItemEntity) {
            ItemStack obj2 = ((ItemEntity)entity).getItem().copy();
            obj2.setCount(1);
            return obj2;
        }

        String obj = entity == null ? "" : BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()).getPath();
        if (obj.contains("trident")) {
            return new ItemStack(Items.TRIDENT);
        }

        if (obj.contains("snowball")) {
            return new ItemStack(Items.SNOWBALL);
        }

        if (obj.contains("egg")) {
            return new ItemStack(Items.EGG);
        }

        if (obj.contains("experience_bottle")) {
            return new ItemStack(Items.EXPERIENCE_BOTTLE);
        }

        return new ItemStack(switch (PredictionKindSwitch.kindCases[kind.ordinal()]) {
            case 1 -> Items.ENDER_PEARL;
            case 2 -> Items.ARROW;
            case 3 -> Items.STONE;
            case 4 -> Items.SPLASH_POTION;
            case 5 -> Items.SNOWBALL;
            default -> throw new MatchException(null, null);
        });
    }

    private void reset39() {
        this.table107.clear();
        this.entries139 = List.of();
        this.stamp471 = 0L;
        this.predictionHud1.clear();
    }

    private boolean check325(Minecraft mc) {
        if (this.player12 != mc.player || this.level8 != mc.level) {
            this.reset39();
            this.player12 = mc.player;
            this.level8 = mc.level;
        }

        return this.player12 != null && this.level8 != null;
    }

    private int[] blendColor21(ProjectilePrediction.Kind kind, long l) {
        if (this.colorMode("By type")) {
            return switch (PredictionKindSwitch.kindCases[kind.ordinal()]) {
                case 1 -> new int[]{6415570, 8432127};
                case 2 -> new int[]{16767626, 16753036};
                case 3 -> new int[]{8894207, 12952831};
                case 4 -> new int[]{12884735, 16749768};
                case 5 -> new int[]{8840942, 11838207};
                default -> throw new MatchException(null, null);
            };
        } else if (this.colorMode("Rainbow")) {
            double obj = l / 1.0E9 * 0.08 + kind.ordinal() * 0.06;
            float f = (float)(obj - Math.floor(obj));
            return new int[]{Mth.hsvToRgb(f, 0.5F, 1.0F), Mth.hsvToRgb(Mth.frac(f + 0.14F), 0.5F, 1.0F)};
        } else {
            return this.getColors();
        }
    }

    private static float smooth(float f) {
        float obj = Mth.clamp(f, 0.0F, 1.0F);
        return obj * obj * (3.0F - 2.0F * obj);
    }

    private static double lmb_collectEntities_0(Vec3 vec, Entity entity) {
        return entity.distanceToSqr(vec);
    }

    public static ToDoubleFunction makeToDoubleFunction6(Vec3 vec) {
        return (_p0) -> PredictionModule.readValue1038(vec, (Entity)_p0);
    }

    public static double readValue1038(Vec3 vec, Entity entity) {
        return lmb_collectEntities_0(vec, entity);
    }

    public record FlightView(
        long id,
        ProjectilePrediction.Kind kind,
        ProjectilePrediction.Flight flight,
        boolean preview,
        float opacity,
        float progress,
        AABB targetBox,
        ItemStack icon,
        String ownerName,
        UUID ownerId
    ) {
        @Override
        public final String toString() {
            return RecordSupport.toString(
                this,
                PredictionModule.FlightView.class,
                "id;kind;flight;preview;opacity;progress;targetBox;icon;ownerName;ownerId",
                "1:id\n1:kind\n1:flight\n1:preview\n1:opacity\n1:progress\n1:targetBox\n1:icon\n1:ownerName\n1:ownerId"
            );
        }

        @Override
        public final int hashCode() {
            return RecordSupport.hashCode(
                this,
                PredictionModule.FlightView.class,
                "id;kind;flight;preview;opacity;progress;targetBox;icon;ownerName;ownerId",
                "1:id\n1:kind\n1:flight\n1:preview\n1:opacity\n1:progress\n1:targetBox\n1:icon\n1:ownerName\n1:ownerId"
            );
        }

        @Override
        public final boolean equals(Object obj) {
            return RecordSupport.equals(
                this,
                obj,
                PredictionModule.FlightView.class,
                "id;kind;flight;preview;opacity;progress;targetBox;icon;ownerName;ownerId",
                "1:id\n1:kind\n1:flight\n1:preview\n1:opacity\n1:progress\n1:targetBox\n1:icon\n1:ownerName\n1:ownerId"
            );
        }
    }

    public static final class Track {
        public final long stamp469;
        public final ProjectilePrediction.Kind kind4;
        public final Entity entity1;
        public ProjectilePrediction.Flight flight1;
        public ProjectilePrediction.Flight flight5;
        public ProjectilePrediction.Flight flight6;
        public Vec3 position14;
        public AABB aABB3;
        public Entity entity3;
        public int count1171 = Integer.MIN_VALUE;
        public boolean enabled473;
        public float ratio1588;
        public float ratio1589;

        public Track(long l, ProjectilePrediction.Kind kind, Entity entity) {
            this.stamp469 = l;
            this.kind4 = kind;
            this.entity1 = entity;
        }
    }
}
