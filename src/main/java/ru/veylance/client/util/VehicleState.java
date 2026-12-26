package ru.veylance.client.util;

import java.nio.ByteBuffer;
import java.util.Base64;
import java.util.List;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

public record VehicleState(
    VehicleModelFactory.Type type,
    int dimension,
    int sequence,
    Vec3 offset,
    float yaw,
    float pitch,
    float roll,
    float steer,
    float spring,
    float height,
    float speed,
    float throttle,
    float mount,
    int hop,
    boolean seated,
    boolean engine,
    boolean wheelie,
    boolean airborne
) {
    public static final String PREFIX = "vehicle-state:";
    private static final int BYTES = 24;
    private static final int MAX_OFFSET = 32;
    private static final List TYPES;

    public String encode(int sequence) {
        if (!validOffset(this.offset)) {
            return null;
        }

        int typeIndex = TYPES.indexOf(this.type);
        if (typeIndex < 0) {
            return null;
        }

        int flags = typeIndex | (this.seated ? 8 : 0) | (this.engine ? 16 : 0) | (this.wheelie ? 32 : 0) | (this.airborne ? 64 : 0);
        ByteBuffer buffer = ByteBuffer.allocate(24);
        buffer.put((byte)flags).putInt(this.dimension).putShort((short)sequence);
        buffer.putShort((short)Math.round(this.offset.x * 256.0))
            .putShort((short)Math.round(this.offset.y * 256.0))
            .putShort((short)Math.round(this.offset.z * 256.0));
        buffer.putShort((short)Math.round(Mth.wrapDegrees(this.yaw) * 128.0F));
        buffer.put(quantize(this.pitch, 2))
            .put(quantize(this.roll, 2))
            .put(quantize(this.steer, 2))
            .put(quantize(this.spring, 32))
            .put(quantize(this.height, 64))
            .put(quantize(this.speed, 4));
        buffer.put(unit(this.throttle)).put(unit(this.mount)).put((byte)this.hop);
        return "vehicle-state:" + Base64.getUrlEncoder().withoutPadding().encodeToString(buffer.array());
    }

    public static VehicleState decode(String encoded) {
        if (encoded.startsWith("vehicle-state:") && encoded.length() == "vehicle-state:".length() + 32) {
            byte[] bytes;
            try {
                bytes = Base64.getUrlDecoder().decode(encoded.substring("vehicle-state:".length()));
            } catch (IllegalArgumentException failure) {
                return null;
            }

            if (bytes.length != 24) {
                return null;
            } else {
                ByteBuffer buffer = ByteBuffer.wrap(bytes);
                int flags = Byte.toUnsignedInt(buffer.get());
                int typeIndex = flags & 7;
                if (typeIndex < TYPES.size() && (flags & 128) == 0) {
                    int decodedDimension = buffer.getInt();
                    int decodedSequence = Short.toUnsignedInt(buffer.getShort());
                    Vec3 decodedOffset = new Vec3(buffer.getShort() / 256.0, buffer.getShort() / 256.0, buffer.getShort() / 256.0);
                    return !validOffset(decodedOffset)
                        ? null
                        : new VehicleState(
                            (VehicleModelFactory.Type)TYPES.get(typeIndex),
                            decodedDimension,
                            decodedSequence,
                            decodedOffset,
                            buffer.getShort() / 128.0F,
                            buffer.get() / 2.0F,
                            buffer.get() / 2.0F,
                            buffer.get() / 2.0F,
                            buffer.get() / 32.0F,
                            buffer.get() / 64.0F,
                            buffer.get() / 4.0F,
                            Byte.toUnsignedInt(buffer.get()) / 255.0F,
                            Byte.toUnsignedInt(buffer.get()) / 255.0F,
                            Byte.toUnsignedInt(buffer.get()),
                            (flags & 8) != 0,
                            (flags & 16) != 0,
                            (flags & 32) != 0,
                            (flags & 64) != 0
                        );
                } else {
                    return null;
                }
            }
        } else {
            return null;
        }
    }

    private static boolean validOffset(Vec3 offset) {
        return Math.abs(offset.x) <= 32.0 && Math.abs(offset.y) <= 32.0 && Math.abs(offset.z) <= 32.0;
    }

    private static byte quantize(float value, int scale) {
        return (byte)Mth.clamp(Math.round(value * scale), -128, 127);
    }

    private static byte unit(float value) {
        return (byte)Math.round(Mth.clamp(value, 0.0F, 1.0F) * 255.0F);
    }

    @Override
    public final String toString() {
        return RecordSupport.toString(
            this,
            VehicleState.class,
            "type;dimension;sequence;offset;yaw;pitch;roll;steer;spring;height;speed;throttle;mount;hop;seated;engine;wheelie;airborne",
            "1:type\n1:dimension\n1:sequence\n1:offset\n1:yaw\n1:pitch\n1:roll\n1:steer\n1:spring\n1:height\n1:speed\n1:throttle\n1:mount\n1:hop\n1:seated\n1:engine\n1:wheelie\n1:airborne"
        );
    }

    @Override
    public final int hashCode() {
        return RecordSupport.hashCode(
            this,
            VehicleState.class,
            "type;dimension;sequence;offset;yaw;pitch;roll;steer;spring;height;speed;throttle;mount;hop;seated;engine;wheelie;airborne",
            "1:type\n1:dimension\n1:sequence\n1:offset\n1:yaw\n1:pitch\n1:roll\n1:steer\n1:spring\n1:height\n1:speed\n1:throttle\n1:mount\n1:hop\n1:seated\n1:engine\n1:wheelie\n1:airborne"
        );
    }

    @Override
    public final boolean equals(Object other) {
        return RecordSupport.equals(
            this,
            other,
            VehicleState.class,
            "type;dimension;sequence;offset;yaw;pitch;roll;steer;spring;height;speed;throttle;mount;hop;seated;engine;wheelie;airborne",
            "1:type\n1:dimension\n1:sequence\n1:offset\n1:yaw\n1:pitch\n1:roll\n1:steer\n1:spring\n1:height\n1:speed\n1:throttle\n1:mount\n1:hop\n1:seated\n1:engine\n1:wheelie\n1:airborne"
        );
    }

    static {
        VehicleModelFactory.Type pitbike = VehicleModelFactory.Type.PITBIKE;
        VehicleModelFactory.Type gelik = VehicleModelFactory.Type.GELIK;
        VehicleModelFactory.Type bmw = VehicleModelFactory.Type.BMW;
        VehicleModelFactory.Type merc = VehicleModelFactory.Type.MERC;
        VehicleModelFactory.Type lambo = VehicleModelFactory.Type.LAMBO;
        List types = List.of(pitbike, gelik, bmw, merc, lambo);
        TYPES = types;
    }
}
