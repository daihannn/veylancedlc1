package ru.veylance.client.util;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.entity.projectile.arrow.ThrownTrident;
import net.minecraft.world.entity.projectile.throwableitemprojectile.AbstractThrownPotion;
import net.minecraft.world.entity.projectile.throwableitemprojectile.Snowball;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownEgg;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownEnderpearl;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownExperienceBottle;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ThrowablePotionItem;
import net.minecraft.world.item.TridentItem;
import net.minecraft.world.item.component.ChargedProjectiles;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import ru.veylance.mixin.ProjectileAccessor;

public final class ProjectilePrediction {
    public static final int MAX_TICKS = 240;
    public static final double MAX_DISTANCE = 256.0;

    private ProjectilePrediction() {
    }

    public static ProjectilePrediction.Kind kind(Entity entity) {
        if (entity instanceof ThrownEnderpearl) {
            return ProjectilePrediction.Kind.PEARL;
        } else if (entity instanceof AbstractThrownPotion) {
            return ProjectilePrediction.Kind.POTION;
        } else if (entity instanceof AbstractArrow) {
            return ProjectilePrediction.Kind.ARROW;
        } else if (!(entity instanceof Snowball) && !(entity instanceof ThrownEgg) && !(entity instanceof ThrownExperienceBottle)) {
            return entity instanceof ItemEntity ? ProjectilePrediction.Kind.ITEM : null;
        } else {
            return ProjectilePrediction.Kind.OTHER;
        }
    }

    public static ProjectilePrediction.Launch fromEntity(Entity entity, float partialTick) {
        ProjectilePrediction.Kind obj = kind(entity);
        if (obj != null && entity.isAlive()) {
            Vec3 deltaMovement = entity.getDeltaMovement();
            if ((obj != ProjectilePrediction.Kind.ARROW || !(deltaMovement.lengthSqr() < 1.0E-9))
                && (
                    obj != ProjectilePrediction.Kind.ITEM
                        || !entity.onGround()
                        || !(deltaMovement.x * deltaMovement.x + deltaMovement.z * deltaMovement.z < 0.001)
                        || !(Math.abs(deltaMovement.y) < 0.1)
                )) {
                Entity obj3;
                if (entity instanceof Projectile) {
                    obj3 = ((Projectile)entity).getOwner();
                } else if (entity instanceof ItemEntity) {
                    obj3 = ((ItemEntity)entity).getOwner();
                } else {
                    obj3 = null;
                }

                Entity obj2 = obj3;
                return new ProjectilePrediction.Launch(
                    obj,
                    entity.getPosition(Mth.clamp(partialTick, 0.0F, 1.0F)),
                    deltaMovement,
                    entity,
                    obj2,
                    entity.getGravity(),
                    airDrag(obj),
                    entity instanceof ThrownTrident ? 0.99F : waterDrag(obj),
                    entity.isNoGravity()
                );
            } else {
                return null;
            }
        } else {
            return null;
        }
    }

    public static ProjectilePrediction.Launch fromHand(LocalPlayer player, InteractionHand hand) {
        return fromHandInterpolated(player, hand, 1.0F);
    }

    public static ProjectilePrediction.Launch fromHandInterpolated(LocalPlayer player, InteractionHand hand, float partialTick) {
        if (player != null && player.isAlive() && !player.isSpectator()) {
            ItemStack itemInHand = player.getItemInHand(hand);
            if (itemInHand.isEmpty()) {
                return null;
            }

            double obj = 0.03;
            double d = 0.8F;
            float f2 = 0.0F;
            boolean flag = true;
            boolean flag2 = false;
            ProjectilePrediction.Kind kind;
            float f;
            if (itemInHand.is(Items.ENDER_PEARL)) {
                kind = ProjectilePrediction.Kind.PEARL;
                f = 1.5F;
            } else if (itemInHand.getItem() instanceof ThrowablePotionItem) {
                kind = ProjectilePrediction.Kind.POTION;
                f = 0.5F;
                obj = 0.05;
                f2 = -20.0F;
            } else if (itemInHand.is(Items.SNOWBALL) || itemInHand.is(Items.EGG)) {
                kind = ProjectilePrediction.Kind.OTHER;
                f = 1.5F;
            } else if (itemInHand.is(Items.EXPERIENCE_BOTTLE)) {
                kind = ProjectilePrediction.Kind.OTHER;
                f = 0.7F;
                obj = 0.07;
                f2 = -20.0F;
            } else if (itemInHand.getItem() instanceof BowItem) {
                float obj2 = player.isUsingItem() && player.getUsedItemHand() == hand ? BowItem.getPowerForTime(player.getTicksUsingItem()) : 1.0F;
                if (obj2 < 0.1F) {
                    return null;
                }

                kind = ProjectilePrediction.Kind.ARROW;
                f = obj2 * 3.0F;
                obj = 0.05;
                d = 0.6F;
            } else if (itemInHand.getItem() instanceof CrossbowItem) {
                if (itemInHand.getOrDefault(DataComponents.CHARGED_PROJECTILES, ChargedProjectiles.EMPTY).contains(Items.FIREWORK_ROCKET)) {
                    return null;
                }

                kind = ProjectilePrediction.Kind.ARROW;
                f = 3.15F;
                obj = 0.05;
                d = 0.6F;
                flag = false;
                flag2 = true;
            } else if (itemInHand.getItem() instanceof TridentItem) {
                if (EnchantmentHelper.getTridentSpinAttackStrength(itemInHand, player) > 0.0F) {
                    return null;
                }

                kind = ProjectilePrediction.Kind.ARROW;
                f = 2.5F;
                obj = 0.05;
                d = 0.99F;
            } else {
                if (hand != InteractionHand.MAIN_HAND) {
                    return null;
                }

                kind = ProjectilePrediction.Kind.ITEM;
                f = 0.3F;
                obj = 0.04;
                d = 0.99F;
                flag = false;
            }

            float obj4 = player.getYRot() * (float) (Math.PI / 180.0);
            float f3 = player.getXRot() * (float) (Math.PI / 180.0);
            Vec3 vec3 = new Vec3(
                -Mth.sin(obj4) * Mth.cos(f3), -Mth.sin((player.getXRot() + f2) * (float) (Math.PI / 180.0)), Mth.cos(obj4) * Mth.cos(f3)
            );
            if (flag2) {
                vec3 = Entity.calculateViewVector(player.getXRot(), player.getYRot());
            }

            Vec3 obj3 = kind == ProjectilePrediction.Kind.ITEM ? vec3.scale(f).add(0.0, 0.1F, 0.0) : vec3.normalize().scale(f);
            if (flag) {
                Vec3 knownMovement = player.getKnownMovement();
                obj3 = obj3.add(knownMovement.x, player.onGround() ? 0.0 : knownMovement.y, knownMovement.z);
            }

            Vec3 obj5 = player.getEyePosition(Mth.clamp(partialTick, 0.0F, 1.0F)).add(0.0, kind == ProjectilePrediction.Kind.ITEM ? -0.3F : -0.1F, 0.0);
            return new ProjectilePrediction.Launch(kind, obj5, obj3, player, player, obj, airDrag(kind), d, false);
        } else {
            return null;
        }
    }

    public static ProjectilePrediction.Flight simulate(ClientLevel level, ProjectilePrediction.Launch launch, int maxTicks) {
        if (level != null && launch != null && launch.kind() != null && isFinite(launch.position()) && isFinite(launch.velocity())) {
            int obj;
            ArrayList list;
            Vec3 vec;
            Vec3 vec2;
            Object obj2;
            int i;
            boolean flag5;
            label188: {
                obj = Mth.clamp(maxTicks, 0, 240);
                list = new ArrayList(obj + 1);
                vec = launch.position();
                vec2 = launch.velocity();
                list.add(vec);
                obj2 = null;
                i = 0;
                if (launch.owner() != null) {
                    Entity obj4 = launch.source();
                    if (!(obj4 instanceof ProjectileAccessor) || !((ProjectileAccessor)obj4).veylance$predictionLeftOwner()) {
                        flag5 = false;
                        break label188;
                    }
                }

                flag5 = true;
            }

            boolean obj3 = flag5;
            double d = launch.noGravity() ? 0.0 : Math.max(0.0, launch.gravity());
            int i2 = launch.source() instanceof Projectile ? Math.max(0, launch.source().tickCount) : 0;

            for (int i3 = 0; i3 < obj && isLoadedPosition(level, vec); i3++) {
                AABB obj5 = boundsAt(launch, vec);
                ProjectilePrediction.FluidProbe fluidProbe = probeFluid(level, obj5, false);
                ProjectilePrediction.FluidProbe fluidProbe2 = probeFluid(level, obj5, true);
                boolean flag = i3 == 0 && launch.kind() != ProjectilePrediction.Kind.ITEM
                    ? launch.source() instanceof Projectile && launch.source().isInWater()
                    : ProjectilePrediction.FluidProbe.readDepth2(fluidProbe) > 0.0;
                if (launch.kind() == ProjectilePrediction.Kind.PEARL
                    || launch.kind() == ProjectilePrediction.Kind.POTION
                    || launch.kind() == ProjectilePrediction.Kind.OTHER) {
                    vec2 = vec2.add(0.0, -d, 0.0).scale(flag ? launch.waterDrag() : launch.airDrag());
                } else if (launch.kind() == ProjectilePrediction.Kind.ITEM) {
                    Vec3 obj8 = applyFluidPush(level, launch, vec2, fluidProbe, fluidProbe2);
                    if (ProjectilePrediction.FluidProbe.readDepth2(fluidProbe) > 0.1F) {
                        vec2 = floatInFluid(obj8, launch.waterDrag());
                    } else if (ProjectilePrediction.FluidProbe.readDepth2(fluidProbe2) > 0.1F) {
                        vec2 = floatInFluid(obj8, 0.95F);
                    } else {
                        vec2 = obj8.add(0.0, -d, 0.0);
                    }
                }

                Vec3 obj6 = vec.add(vec2);
                if (!isFinite(obj6)
                    || vec.distanceToSqr(launch.position()) > 65536.0
                    || obj6.distanceToSqr(launch.position()) > 65536.0
                    || !isLoadedSegment(level, vec, obj6)) {
                    break;
                }

                if (launch.kind() == ProjectilePrediction.Kind.ITEM) {
                    Vec3 obj7 = Entity.collideBoundingBox(
                        launch.source(), vec2, obj5, level, level.getEntityCollisions(launch.source(), obj5.expandTowards(vec2))
                    );
                    Vec3 vec3 = vec.add(obj7);
                    boolean flag2 = Math.abs(obj7.x - vec2.x) > 1.0E-7;
                    boolean flag3 = Math.abs(obj7.y - vec2.y) > 1.0E-7;
                    boolean flag4 = Math.abs(obj7.z - vec2.z) > 1.0E-7;
                    if (flag3 && vec2.y < 0.0) {
                        obj2 = new BlockHitResult(vec3, Direction.UP, BlockPos.containing(vec3.add(0.0, -0.001, 0.0)), false);
                        list.add(vec3);
                        i++;
                        break;
                    }

                    vec = vec3;
                    vec2 = new Vec3(flag2 ? 0.0 : vec2.x, flag3 ? 0.0 : vec2.y, flag4 ? 0.0 : vec2.z).scale(launch.airDrag());
                } else {
                    Vec3 obj9 = launch.kind() == ProjectilePrediction.Kind.ARROW && flag ? vec2.scale(launch.waterDrag()) : vec2;
                    if (launch.kind() == ProjectilePrediction.Kind.ARROW && !obj3) {
                        obj3 = outsideOwner(launch.owner(), obj5.expandTowards(obj9).inflate(1.0));
                    }

                    BlockHitResult obj11 = level.clipIncludingBorder(new ClipContext(vec, obj6, Block.COLLIDER, Fluid.NONE, launch.source()));
                    Vec3 vec4 = obj11.getType() == Type.MISS ? obj6 : obj11.getLocation();
                    HitResult hitResult = entityHit(
                        level,
                        launch,
                        vec,
                        vec4,
                        obj5.expandTowards(obj9).inflate(1.0),
                        obj3,
                        Math.max(0.0F, Math.min(0.3F, (i2 + i3 + 1 - 2) / 20.0F))
                    );
                    if (hitResult == null && obj11.getType() != Type.MISS) {
                        hitResult = obj11;
                    }

                    if (hitResult != null) {
                        obj2 = hitResult;
                        list.add(hitResult.getLocation());
                        i++;
                        break;
                    }

                    vec = obj6;
                    if (launch.kind() == ProjectilePrediction.Kind.ARROW) {
                        vec2 = vec2.scale(flag ? launch.waterDrag() : launch.airDrag()).add(0.0, -d, 0.0);
                    } else if (!obj3) {
                        obj3 = outsideOwner(launch.owner(), boundsAt(launch, obj6).expandTowards(vec2).inflate(1.0));
                    }
                }

                AABB obj10 = boundsAt(launch, vec);
                vec2 = applyFluidPush(level, launch, vec2, probeFluid(level, obj10, false), probeFluid(level, obj10, true));
                list.add(vec);
                i++;
                if (vec2.lengthSqr() < 1.0E-9 && d == 0.0) {
                    break;
                }
            }

            return new ProjectilePrediction.Flight(list, (HitResult)obj2, i);
        } else {
            return new ProjectilePrediction.Flight(List.of(), null, 0);
        }
    }

    private static HitResult entityHit(
        ClientLevel level, ProjectilePrediction.Launch launch, Vec3 from, Vec3 to, AABB searchBounds, boolean leftOwner, float hitboxInflation
    ) {
        Entity obj = null;
        Vec3 vec = null;
        double maxValue = Double.MAX_VALUE;
        Entity entity = launch.source() instanceof Projectile ? launch.source() : null;

        for (Entity entity2 : level.getEntities(entity, searchBounds)) {
            if (entity2.canBeHitByProjectile() && (leftOwner || launch.owner() == null || !launch.owner().isPassengerOfSameVehicle(entity2))) {
                if (launch.kind() == ProjectilePrediction.Kind.ARROW && entity2 instanceof Player player) {
                    Entity obj2 = launch.owner();
                    if (obj2 instanceof Player && !((Player)obj2).canHarmPlayer(player)) {
                        continue;
                    }
                }

                AABB boundingBox = entity2.getBoundingBox();
                Optional opt = boundingBox.clip(from, to);
                if (opt.isEmpty() && hitboxInflation > 0.0F) {
                    opt = boundingBox.inflate(hitboxInflation).clip(from, to);
                    if (launch.kind() == ProjectilePrediction.Kind.ARROW && opt.isPresent()) {
                        Vec3 obj3 = (Vec3)opt.get();
                        Vec3 center = boundingBox.getCenter();
                        BlockHitResult blockHitResult = level.clipIncludingBorder(new ClipContext(obj3, center, Block.COLLIDER, Fluid.NONE, launch.source()));
                        if (blockHitResult.getType() != Type.MISS) {
                            center = blockHitResult.getLocation();
                        }

                        if (boundingBox.clip(obj3, center).isEmpty()) {
                            opt = Optional.empty();
                        }
                    }
                }

                if (opt.isPresent()) {
                    double obj4 = from.distanceToSqr((Vec3)opt.get());
                    if (obj4 < maxValue) {
                        obj = entity2;
                        vec = (Vec3)opt.get();
                        maxValue = obj4;
                    }
                }
            }
        }

        return obj == null ? null : new EntityHitResult(obj, vec);
    }

    private static boolean outsideOwner(Entity owner, AABB bounds) {
        return owner == null || owner.getRootVehicle().getSelfAndPassengers().filter(EntitySelector.CAN_BE_PICKED).noneMatch(makePredicate33(bounds));
    }

    private static AABB boundsAt(ProjectilePrediction.Launch launch, Vec3 position) {
        boolean obj = launch.source() instanceof Projectile || launch.source() instanceof ItemEntity;
        double d = obj ? launch.source().getBbWidth() : (launch.kind() == ProjectilePrediction.Kind.ARROW ? 0.5 : 0.25);
        double d2 = obj ? launch.source().getBbHeight() : (launch.kind() == ProjectilePrediction.Kind.ARROW ? 0.5 : 0.25);
        return new AABB(position.x - d * 0.5, position.y, position.z - d * 0.5, position.x + d * 0.5, position.y + d2, position.z + d * 0.5);
    }

    private static ProjectilePrediction.FluidProbe probeFluid(ClientLevel level, AABB bounds, boolean lava) {
        double obj = 0.0;
        Vec3 zero = Vec3.ZERO;
        AABB box = bounds.deflate(0.001);

        for (int i = Mth.floor(box.minX); i < Mth.ceil(box.maxX); i++) {
            for (int i2 = Mth.floor(box.minY); i2 < Mth.ceil(box.maxY); i2++) {
                for (int i3 = Mth.floor(box.minZ); i3 < Mth.ceil(box.maxZ); i3++) {
                    BlockPos blockPos = new BlockPos(i, i2, i3);
                    FluidState fluidState = level.getFluidState(blockPos);
                    if (fluidState.is(lava ? FluidTags.LAVA : FluidTags.WATER)) {
                        double obj2 = i2 + fluidState.getHeight(level, blockPos);
                        if (obj2 >= box.minY) {
                            obj = Math.max(obj, obj2 - bounds.minY);
                            Vec3 flow = fluidState.getFlow(level, blockPos);
                            zero = zero.add(obj < 0.4 ? flow.scale(obj) : flow);
                        }
                    }
                }
            }
        }

        return new ProjectilePrediction.FluidProbe(obj, zero);
    }

    private static Vec3 applyFluidPush(
        ClientLevel level, ProjectilePrediction.Launch launch, Vec3 velocity, ProjectilePrediction.FluidProbe water, ProjectilePrediction.FluidProbe lava
    ) {
        Entity obj = launch.source();
        if (obj instanceof Projectile && !((Projectile)obj).isPushedByFluid()) {
            return velocity;
        }

        Vec3 obj2 = addFlow(velocity, ProjectilePrediction.FluidProbe.readFlow(water), 0.014);
        double d = level.environmentAttributes().getDimensionValue(EnvironmentAttributes.FAST_LAVA) ? 0.007 : 0.0023333333333333335;
        return addFlow(obj2, ProjectilePrediction.FluidProbe.readFlow(lava), d);
    }

    private static Vec3 addFlow(Vec3 velocity, Vec3 flow, double strength) {
        if (flow.lengthSqr() < 1.0E-5F) {
            return velocity;
        }

        Vec3 obj = flow.normalize().scale(strength);
        if (Math.abs(velocity.x) < 0.003 && Math.abs(velocity.z) < 0.003 && obj.length() < 0.0045) {
            obj = obj.normalize().scale(0.0045);
        }

        return velocity.add(obj);
    }

    private static Vec3 floatInFluid(Vec3 velocity, double drag) {
        return new Vec3(velocity.x * drag, velocity.y + (velocity.y < 0.06F ? 5.0E-4F : 0.0F), velocity.z * drag);
    }

    private static boolean isLoadedPosition(ClientLevel level, Vec3 position) {
        BlockPos obj = BlockPos.containing(position);
        return level.isInWorldBounds(obj) && level.hasChunkAt(obj);
    }

    private static boolean isLoadedSegment(ClientLevel level, Vec3 from, Vec3 to) {
        int obj = Math.max(1, Mth.ceil(from.distanceTo(to) / 8.0));

        for (int i = 1; i <= obj; i++) {
            if (!isLoadedPosition(level, from.lerp(to, (double)i / obj))) {
                return false;
            }
        }

        return true;
    }

    private static boolean isFinite(Vec3 vector) {
        return vector != null && Double.isFinite(vector.x) && Double.isFinite(vector.y) && Double.isFinite(vector.z);
    }

    private static double airDrag(ProjectilePrediction.Kind kind) {
        return kind == ProjectilePrediction.Kind.ITEM ? 0.98F : 0.99F;
    }

    private static double waterDrag(ProjectilePrediction.Kind kind) {
        return kind == ProjectilePrediction.Kind.ARROW ? 0.6F : (kind == ProjectilePrediction.Kind.ITEM ? 0.99F : 0.8F);
    }

    private static boolean lmb_outsideOwner_0(AABB box, Entity entity) {
        return box.intersects(entity.getBoundingBox());
    }

    public static Predicate<Entity> makePredicate33(AABB box) {
        return (_p0) -> ProjectilePrediction.readValue762(box, (Entity)_p0);
    }

    public static boolean readValue762(AABB box, Entity entity) {
        return lmb_outsideOwner_0(box, entity);
    }

    public record Flight(List<Vec3> points, HitResult hit, int ticks) {
        public Flight {
            points = List.copyOf(points);
        }

        @Override
        public final String toString() {
            return RecordSupport.toString(this, ProjectilePrediction.Flight.class, "points;hit;ticks", "1:points\n1:hit\n1:ticks");
        }

        @Override
        public final int hashCode() {
            return RecordSupport.hashCode(this, ProjectilePrediction.Flight.class, "points;hit;ticks", "1:points\n1:hit\n1:ticks");
        }

        @Override
        public final boolean equals(Object obj) {
            return RecordSupport.equals(this, obj, ProjectilePrediction.Flight.class, "points;hit;ticks", "1:points\n1:hit\n1:ticks");
        }
    }

    public record FluidProbe(double depth, Vec3 flow) {
        @Override
        public final String toString() {
            return RecordSupport.toString(this, ProjectilePrediction.FluidProbe.class, "depth;flow", "1:depth\n1:flow");
        }

        @Override
        public final int hashCode() {
            return RecordSupport.hashCode(this, ProjectilePrediction.FluidProbe.class, "depth;flow", "1:depth\n1:flow");
        }

        @Override
        public final boolean equals(Object obj) {
            return RecordSupport.equals(this, obj, ProjectilePrediction.FluidProbe.class, "depth;flow", "1:depth\n1:flow");
        }

        public static double readDepth2(ProjectilePrediction.FluidProbe fluidProbe) {
            return fluidProbe.depth;
        }

        public static Vec3 readFlow(ProjectilePrediction.FluidProbe fluidProbe) {
            return fluidProbe.flow;
        }
    }

    public enum Kind {
        PEARL,
        ARROW,
        ITEM,
        POTION,
        OTHER;

        private static ProjectilePrediction.Kind[] $values() {
            return new ProjectilePrediction.Kind[]{PEARL, ARROW, ITEM, POTION, OTHER};
        }
    }

    public record Launch(
        ProjectilePrediction.Kind kind,
        Vec3 position,
        Vec3 velocity,
        Entity source,
        Entity owner,
        double gravity,
        double airDrag,
        double waterDrag,
        boolean noGravity
    ) {
        @Override
        public final String toString() {
            return RecordSupport.toString(
                this,
                ProjectilePrediction.Launch.class,
                "kind;position;velocity;source;owner;gravity;airDrag;waterDrag;noGravity",
                "1:kind\n1:position\n1:velocity\n1:source\n1:owner\n1:gravity\n1:airDrag\n1:waterDrag\n1:noGravity"
            );
        }

        @Override
        public final int hashCode() {
            return RecordSupport.hashCode(
                this,
                ProjectilePrediction.Launch.class,
                "kind;position;velocity;source;owner;gravity;airDrag;waterDrag;noGravity",
                "1:kind\n1:position\n1:velocity\n1:source\n1:owner\n1:gravity\n1:airDrag\n1:waterDrag\n1:noGravity"
            );
        }

        @Override
        public final boolean equals(Object obj) {
            return RecordSupport.equals(
                this,
                obj,
                ProjectilePrediction.Launch.class,
                "kind;position;velocity;source;owner;gravity;airDrag;waterDrag;noGravity",
                "1:kind\n1:position\n1:velocity\n1:source\n1:owner\n1:gravity\n1:airDrag\n1:waterDrag\n1:noGravity"
            );
        }
    }

}
