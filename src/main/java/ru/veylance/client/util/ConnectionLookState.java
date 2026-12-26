package ru.veylance.client.util;
import ru.veylance.client.ClientRuntimeAdapters;
import ru.veylance.client.module.combat.killaura.LookRotation;

import net.minecraft.network.protocol.Packet;

public interface ConnectionLookState {
    public LookRotation veylance$lastSentLook();

    public LookRotation veylance$renderedLook(long l);

    public static LookRotation resolveLookRotation4(Packet packet) {
        return (LookRotation)ClientRuntimeAdapters.resolveObject754(packet);
    }

    public record Glide(LookRotation target, long started, double yaw, double pitch, double guideYaw, double guidePitch) {
        private static final double RESPONSE_NANOS = 2.2E7;

        public static ConnectionLookState.Glide update(ConnectionLookState.Glide glide, LookRotation lookRotation, long l, boolean flag) {
            return (ConnectionLookState.Glide)updateImpl(glide, lookRotation, l, flag);
        }

        public LookRotation at(long l) {
            return (LookRotation)resolveObject197(this, l);
        }

        @Override
        public final String toString() {
            Object instance = this;
            return (String)(buildText125((ConnectionLookState.Glide)instance));
                }

        @Override
        public final int hashCode() {
            Object instance = this;
            return calcNum228((ConnectionLookState.Glide)instance);
                }

        @Override
        public final boolean equals(Object obj) {
            return equalsImpl(this, obj);
        }

        public LookRotation target() {
            return (LookRotation)targetImpl(this);
        }

        public long started() {
            Object instance = this;
            return ((ConnectionLookState.Glide)instance).started;
                }

        public double yaw() {
            return yawImpl(this);
        }

        public double pitch() {
            return pitchImpl(this);
        }

        public double guideYaw() {
            Object instance = this;
            return ((ConnectionLookState.Glide)instance).guideYaw;
                }

        public double guidePitch() {
            Object instance = this;
            return ((ConnectionLookState.Glide)instance).guidePitch;
                }

        private static String buildText125(ConnectionLookState.Glide glide) {
            return RecordSupport.toString(
                glide,
                ConnectionLookState.Glide.class,
                "target;started;yaw;pitch;guideYaw;guidePitch",
                "1:target\n1:started\n1:yaw\n1:pitch\n1:guideYaw\n1:guidePitch"
            );
        }

        private static int calcNum228(ConnectionLookState.Glide glide) {
            return RecordSupport.hashCode(
                glide,
                ConnectionLookState.Glide.class,
                "target;started;yaw;pitch;guideYaw;guidePitch",
                "1:target\n1:started\n1:yaw\n1:pitch\n1:guideYaw\n1:guidePitch"
            );
        }

        private static boolean evalCheck546(ConnectionLookState.Glide glide, Object obj) {
            return RecordSupport.equals(
                glide,
                obj,
                ConnectionLookState.Glide.class,
                "target;started;yaw;pitch;guideYaw;guidePitch",
                "1:target\n1:started\n1:yaw\n1:pitch\n1:guideYaw\n1:guidePitch"
            );
        }

        public static Object resolveObject197(Object obj, long l) {
            double obj2 = calcScalar11(obj, l);
            double d = calcScalar91(obj2);
            int i = d != 0.0 ? (!Double.isNaN(d) && !Double.isNaN(0.0) ? Double.compare(d, 0.0) : -1) : 0;
            if (i == 0) {
                return ((ConnectionLookState.Glide)obj).target;
            }

            double pitchResult = LookRotation.pitchImpl(((ConnectionLookState.Glide)obj).target);
            double pitch = ((ConnectionLookState.Glide)obj).pitch;
            double guidePitch = ((ConnectionLookState.Glide)obj).guidePitch;
            float f = (float)calcScalar63(pitchResult, pitch, guidePitch, obj2, d);
            double yawResult = LookRotation.yawImpl(((ConnectionLookState.Glide)obj).target);
            double yaw = ((ConnectionLookState.Glide)obj).yaw;
            double guideYaw = ((ConnectionLookState.Glide)obj).guideYaw;
            float f2 = (float)calcScalar63(yawResult, yaw, guideYaw, obj2, d);
            return new LookRotation(f, f2);
        }

        public static boolean equalsImpl(Object instance, Object obj) {
            return evalCheck546((ConnectionLookState.Glide)instance, obj);
        }

        public static double pitchImpl(Object instance) {
            return ((ConnectionLookState.Glide)instance).pitch;
        }

        public static Object targetImpl(Object instance) {
            return ((ConnectionLookState.Glide)instance).target;
        }

        public static Object updateImpl(Object obj, Object obj2, long l, boolean flag) {
            boolean obj3 = flag;
            if (obj == null || obj3) {
                double yawResult4 = LookRotation.yawImpl(obj2);
                double pitchResult4 = LookRotation.pitchImpl(obj2);
                double yawResult5 = LookRotation.yawImpl(obj2);
                double pitchResult5 = LookRotation.pitchImpl(obj2);
                return new ConnectionLookState.Glide((LookRotation)obj2, l, yawResult4, pitchResult4, yawResult5, pitchResult5);
            }

            if (LookRotation.equalsImpl(((ConnectionLookState.Glide)obj).target, obj2)) {
                return obj;
            }

            double obj4 = calcScalar11(obj, l);
            double d = calcScalar91(obj4);
            double yawResult = LookRotation.yawImpl(((ConnectionLookState.Glide)obj).target);
            double yaw = ((ConnectionLookState.Glide)obj).yaw;
            double guideYaw = ((ConnectionLookState.Glide)obj).guideYaw;
            double d2 = calcScalar63(yawResult, yaw, guideYaw, obj4, d);
            double pitchResult = LookRotation.pitchImpl(((ConnectionLookState.Glide)obj).target);
            double pitch = ((ConnectionLookState.Glide)obj).pitch;
            double guidePitch = ((ConnectionLookState.Glide)obj).guidePitch;
            double d3 = calcScalar63(pitchResult, pitch, guidePitch, obj4, d);
            double d4 = Math.rint((LookRotation.yawImpl(obj2) - d2) / 360.0);
            double d5 = 360.0 * d4;
            double d6 = d2 + d5;
            double yawResult2 = LookRotation.yawImpl(((ConnectionLookState.Glide)obj).target);
            double guideYaw2 = ((ConnectionLookState.Glide)obj).guideYaw;
            double yawResult3 = LookRotation.yawImpl(((ConnectionLookState.Glide)obj).target);
            double d7 = (guideYaw2 - yawResult3) * d;
            double d8 = yawResult2 + d7 + d5;
            double pitchResult2 = LookRotation.pitchImpl(((ConnectionLookState.Glide)obj).target);
            double guidePitch2 = ((ConnectionLookState.Glide)obj).guidePitch;
            double pitchResult3 = LookRotation.pitchImpl(((ConnectionLookState.Glide)obj).target);
            double d9 = (guidePitch2 - pitchResult3) * d;
            double d10 = pitchResult2 + d9;
            return new ConnectionLookState.Glide((LookRotation)obj2, l, d6, d3, d8, d10);
        }

        public static double yawImpl(Object instance) {
            return ((ConnectionLookState.Glide)instance).yaw;
        }

        public static double calcScalar11(Object obj, long l) {
            long started = ((ConnectionLookState.Glide)obj).started;
            double d = (l - started) / 2.2E7;
            return Math.max(0.0, d);
        }

        public static double calcScalar63(double d, double d2, double d3, double d4, double d5) {
            double obj = d2 - d;
            double d6 = (d3 - d) * d4;
            double d7 = (obj + d6) * d5;
            return d + d7;
        }

        public static double calcScalar91(double d) {
            int obj = d != 18.0 ? (!Double.isNaN(d) && !Double.isNaN(18.0) ? Double.compare(d, 18.0) : -1) : 0;
            double d2;
            if (obj >= 0) {
                d2 = 0.0;
            } else {
                d2 = Math.exp(-d);
            }

            return d2;
        }
    }
}
