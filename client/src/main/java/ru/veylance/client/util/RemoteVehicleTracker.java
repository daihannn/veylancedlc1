package ru.veylance.client.util;
import ru.veylance.client.api.VeylanceApiClient;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.Map.Entry;
import java.util.function.Predicate;
import java.util.function.ToDoubleFunction;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

public final class RemoteVehicleTracker {
    private static final double TRACKING_RANGE = 48.0;
    private static final double AUDIO_RANGE = 28.0;
    private final Map motionByPlayer = new HashMap();
    private final Map parkedCarsByPlayer = new HashMap();
    private final Map framesByEntityId = new HashMap();
    private ClientLevel lastLevel;

    public boolean update(Minecraft minecraft, float partialTick, float deltaSeconds, long nowMillis, boolean enabled) {
        this.framesByEntityId.clear();
        if (this.lastLevel != minecraft.level) {
            this.lastLevel = minecraft.level;
            this.motionByPlayer.clear();
            this.parkedCarsByPlayer.clear();
        }

        LocalPlayer player = minecraft.player;
        if (enabled && this.lastLevel != null && player != null && minecraft.getCurrentServer() != null) {
            int dimensionHash = this.lastLevel.dimension().identifier().toString().hashCode();
            Vec3 eyePosition = player.getEyePosition(partialTick);
            Vec3 viewVector = player.getViewVector(partialTick);
            Vec3 horizontalRight = new Vec3(-viewVector.z, 0.0, viewVector.x).normalize();
            HashSet activeVehiclePlayers = new HashSet();
            HashSet visiblePlayers = new HashSet();
            ArrayList spatialSources = new ArrayList();
            boolean anyActiveVehicle = false;

            for (AbstractClientPlayer remotePlayer : this.lastLevel.players()) {
                if (remotePlayer != player
                    && remotePlayer.isAlive()
                    && !remotePlayer.isInvisible()
                    && !remotePlayer.isSpectator()
                    && !(remotePlayer.distanceToSqr(player) > 2304.0)) {
                    visiblePlayers.add(remotePlayer.getUUID());
                    VehicleState snapshot = VeylanceApiClient.resolveVehicleState(remotePlayer.getGameProfile().name(), dimensionHash, nowMillis);
                    if (snapshot != null) {
                        UUID uuid = remotePlayer.getUUID();
                        activeVehiclePlayers.add(uuid);
                        this.parkedCarsByPlayer.remove(uuid);
                        RemoteVehicleTracker.Motion motionState = (RemoteVehicleTracker.Motion)this.motionByPlayer.get(uuid);
                        if (motionState == null || RemoteVehicleTracker.Motion.readType(motionState) != snapshot.type()) {
                            motionState = new RemoteVehicleTracker.Motion(snapshot, remotePlayer.getPosition(partialTick));
                            this.motionByPlayer.put(uuid, motionState);
                        }

                        RemoteVehicleTracker.Frame renderFrame = motionState.step(snapshot, remotePlayer.getPosition(partialTick), deltaSeconds);
                        this.framesByEntityId.put(remotePlayer.getId(), renderFrame);
                        anyActiveVehicle |= snapshot.seated() || snapshot.engine();
                        if (snapshot.engine()) {
                            Vec3 audioOffset = renderFrame.position().add(0.0, 0.6, 0.0).subtract(eyePosition);
                            double audioDistance = audioOffset.length();
                            if (!(audioDistance >= 28.0)) {
                                float attenuation = 1.0F - (float)(audioDistance / 28.0);
                                float sourceGain = 0.8F * attenuation * attenuation;
                                float sourcePan = audioDistance > 0.01 ? (float)(horizontalRight.dot(audioOffset) / audioDistance) : 0.0F;
                                spatialSources.add(new VehicleEngineAudio.RemoteSource(uuid, snapshot, sourceGain, Mth.clamp(sourcePan, -1.0F, 1.0F)));
                            }
                        }
                    }
                }
            }

            this.motionByPlayer.entrySet().removeIf(makePredicate6(this, activeVehiclePlayers));
            this.parkedCarsByPlayer.keySet().retainAll(visiblePlayers);
            spatialSources.sort(Comparator.comparingDouble(((ToDoubleFunction)((_p0) -> ((VehicleEngineAudio.RemoteSource)_p0).gain()))).reversed());
            VehicleEngineAudio.INSTANCE.setRemoteSources(spatialSources.subList(0, Math.min(spatialSources.size(), 6)));
            return anyActiveVehicle;
        } else {
            this.motionByPlayer.clear();
            this.parkedCarsByPlayer.clear();
            VehicleEngineAudio.INSTANCE.setRemoteSources(List.of());
            return false;
        }
    }

    public RemoteVehicleTracker.Frame frame(int entityId) {
        return (RemoteVehicleTracker.Frame)this.framesByEntityId.get(entityId);
    }

    public Vec3 fallbackCar(UUID playerId, VehicleModelFactory.Type type, Vec3 position) {
        RemoteVehicleTracker.ParkedCar cachedCar = (RemoteVehicleTracker.ParkedCar)this.parkedCarsByPlayer.get(playerId);
        if (cachedCar == null || cachedCar.type() != type) {
            cachedCar = new RemoteVehicleTracker.ParkedCar(type, position);
            this.parkedCarsByPlayer.put(playerId, cachedCar);
        }

        return cachedCar.position();
    }

    private boolean removeStaleMotion(HashSet activePlayers, Entry entry) {
        if (activePlayers.contains(entry.getKey())) {
            return false;
        }

        RemoteVehicleTracker.Motion entryValue = (RemoteVehicleTracker.Motion)entry.getValue();
        if (!RemoteVehicleTracker.Motion.readType(entryValue).motorcycle) {
            this.parkedCarsByPlayer
                .putIfAbsent(
                    (UUID)entry.getKey(),
                    new RemoteVehicleTracker.ParkedCar(
                        RemoteVehicleTracker.Motion.readType(entryValue), RemoteVehicleTracker.Motion.readParkedPosition(entryValue)
                    )
                );
        }

        return true;
    }

    public static Predicate<Entry> makePredicate6(RemoteVehicleTracker remoteVehicleTracker, HashSet set) {
        return (_p0) -> RemoteVehicleTracker.readValue337(remoteVehicleTracker, set, (Entry)_p0);
    }

    public static boolean readValue337(RemoteVehicleTracker remoteVehicleTracker, HashSet set, Entry entry) {
        return remoteVehicleTracker.removeStaleMotion(set, entry);
    }

    public record Frame(
        VehicleState snapshot,
        Vec3 position,
        float yaw,
        float pitch,
        float roll,
        float steer,
        float spring,
        float height,
        float mount,
        float frontSpin,
        float rearSpin
    ) {
        public VehicleModelFactory.Type type() {
            return this.snapshot.type();
        }

        public boolean seated() {
            return this.snapshot.seated();
        }

        @Override
        public final String toString() {
            return RecordSupport.toString(
                this,
                RemoteVehicleTracker.Frame.class,
                "snapshot;position;yaw;pitch;roll;steer;spring;height;mount;frontSpin;rearSpin",
                "1:snapshot\n1:position\n1:yaw\n1:pitch\n1:roll\n1:steer\n1:spring\n1:height\n1:mount\n1:frontSpin\n1:rearSpin"
            );
        }

        @Override
        public final int hashCode() {
            return RecordSupport.hashCode(
                this,
                RemoteVehicleTracker.Frame.class,
                "snapshot;position;yaw;pitch;roll;steer;spring;height;mount;frontSpin;rearSpin",
                "1:snapshot\n1:position\n1:yaw\n1:pitch\n1:roll\n1:steer\n1:spring\n1:height\n1:mount\n1:frontSpin\n1:rearSpin"
            );
        }

        @Override
        public final boolean equals(Object other) {
            return RecordSupport.equals(
                this,
                other,
                RemoteVehicleTracker.Frame.class,
                "snapshot;position;yaw;pitch;roll;steer;spring;height;mount;frontSpin;rearSpin",
                "1:snapshot\n1:position\n1:yaw\n1:pitch\n1:roll\n1:steer\n1:spring\n1:height\n1:mount\n1:frontSpin\n1:rearSpin"
            );
        }
    }

    public static final class Motion {
        private final VehicleModelFactory.Type type;
        private Vec3 offset;
        private Vec3 parkedPosition;
        private float yaw;
        private float pitch;
        private float roll;
        private float steer;
        private float spring;
        private float height;
        private float mount;
        private float frontSpin;
        private float rearSpin;

        public Motion(VehicleState snapshot, Vec3 playerPosition) {
            this.type = snapshot.type();
            this.offset = snapshot.offset();
            this.parkedPosition = playerPosition.add(this.offset);
            this.yaw = snapshot.yaw();
            this.pitch = snapshot.pitch();
            this.roll = snapshot.roll();
            this.steer = snapshot.steer();
            this.spring = snapshot.spring();
            this.height = snapshot.height();
            this.mount = snapshot.mount();
        }

        public RemoteVehicleTracker.Frame step(VehicleState snapshot, Vec3 playerPosition, float deltaSeconds) {
            float blendFraction = 1.0F - (float)Math.exp(-deltaSeconds * 14.0F);
            this.offset = this.offset.distanceToSqr(snapshot.offset()) > 16.0 ? snapshot.offset() : this.offset.lerp(snapshot.offset(), blendFraction);
            this.yaw = Mth.wrapDegrees(this.yaw + Mth.wrapDegrees(snapshot.yaw() - this.yaw) * blendFraction);
            this.pitch = Mth.lerp(blendFraction, this.pitch, snapshot.pitch());
            this.roll = Mth.lerp(blendFraction, this.roll, snapshot.roll());
            this.steer = Mth.lerp(blendFraction, this.steer, snapshot.steer());
            this.spring = Mth.lerp(blendFraction, this.spring, snapshot.spring());
            this.height = Mth.lerp(blendFraction, this.height, snapshot.height());
            this.mount = Mth.lerp(blendFraction, this.mount, snapshot.mount());
            if (this.type.motorcycle) {
                float travelDistance = snapshot.speed() * deltaSeconds;
                this.rearSpin = spin(this.rearSpin, travelDistance, this.type.rearWheelRadius);
                this.frontSpin = spin(this.frontSpin, travelDistance, this.type.frontWheelRadius);
            }

            Vec3 renderPosition;
            if (this.type.motorcycle) {
                renderPosition = playerPosition.add(this.offset);
            } else {
                Vec3 parkedPosition = playerPosition.add(snapshot.offset());
                if (this.parkedPosition.distanceToSqr(parkedPosition) > 64.0) {
                    this.parkedPosition = parkedPosition;
                }

                renderPosition = this.parkedPosition;
            }

            return new RemoteVehicleTracker.Frame(
                snapshot, renderPosition, this.yaw, this.pitch, this.roll, this.steer, this.spring, this.height, this.mount, this.frontSpin, this.rearSpin
            );
        }

        private static float spin(float angle, float distance, float radius) {
            return Mth.wrapDegrees(angle + (float)Math.toDegrees(distance * 16.0F / radius));
        }

        public static VehicleModelFactory.Type readType(RemoteVehicleTracker.Motion motion) {
            return motion.type;
        }

        public static Vec3 readParkedPosition(RemoteVehicleTracker.Motion motion) {
            return motion.parkedPosition;
        }
    }

    public record ParkedCar(VehicleModelFactory.Type type, Vec3 position) {
        @Override
        public final String toString() {
            return RecordSupport.toString(this, RemoteVehicleTracker.ParkedCar.class, "type;position", "1:type\n1:position");
        }

        @Override
        public final int hashCode() {
            return RecordSupport.hashCode(this, RemoteVehicleTracker.ParkedCar.class, "type;position", "1:type\n1:position");
        }

        @Override
        public final boolean equals(Object other) {
            return RecordSupport.equals(this, other, RemoteVehicleTracker.ParkedCar.class, "type;position", "1:type\n1:position");
        }
    }

}
