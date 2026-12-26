package zako.opt.block;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import lombok.Generated;
import net.minecraft.client.renderer.OrderedSubmitNodeCollector;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import ru.veylance.client.util.RecordSupport;
import ru.veylance.client.util.Exceptions;

public final class SpawnerReplay {
    public static final double DISTANCE = 6.0;
    private static final Map<Object, SpawnerReplay.Recording> CACHE = new IdentityHashMap<>();
    private static long cachedTick = Long.MIN_VALUE;
    private static final PoseStack SCRATCH = new PoseStack();

    public static boolean replay(Object key, long tick, Vec3 camera, SubmitNodeCollector collector) {
        if (tick != cachedTick) {
            CACHE.clear();
            cachedTick = tick;
        }

        SpawnerReplay.Recording recording = CACHE.get(key);
        if (recording != null && recording.replayable) {
            replay(recording, camera, collector);
            return true;
        } else {
            return false;
        }
    }

    public static double distanceSq(BlockPos pos, Vec3 camera) {
        double dx = pos.getX() + 0.5 - camera.x;
        double dy = pos.getY() + 0.5 - camera.y;
        double dz = pos.getZ() + 0.5 - camera.z;
        return dx * dx + dy * dy + dz * dz;
    }

    public static void submit(Object key, Vec3 camera, SubmitNodeCollector collector, Consumer<SubmitNodeCollector> body) {
        if (CACHE.get(key) != null) {
            body.accept(collector);
        } else {
            SpawnerReplay.Recording recording = new SpawnerReplay.Recording(camera);
            CACHE.put(key, recording);
            body.accept((SubmitNodeCollector)recorder(SubmitNodeCollector.class, collector, recording, null, -1));
        }
    }

    private static Object recorder(Class<?> type, Object target, SpawnerReplay.Recording recording, Method order, int orderIndex) {
        return Proxy.newProxyInstance(type.getClassLoader(), new Class[]{type}, makeInvocationHandler(target, order, recording, orderIndex));
    }

    private static void record(SpawnerReplay.Recording recording, Method order, int orderIndex, Method method, Object[] args) {
        Object[] stored = args == null ? null : (Object[])args.clone();
        Pose pose = null;

        for (int i = 0; stored != null && i < stored.length; i++) {
            if (stored[i] instanceof PoseStack stack) {
                if (pose != null) {
                    recording.replayable = false;
                }

                pose = stack.last().copy();
                stored[i] = SCRATCH;
            }
        }

        recording.calls.add(new SpawnerReplay.Call(order, order == null ? null : new Object[]{orderIndex}, method, stored, pose));
    }

    private static void replay(SpawnerReplay.Recording recording, Vec3 camera, SubmitNodeCollector collector) {
        float dx = (float)(recording.x - camera.x);
        float dy = (float)(recording.y - camera.y);
        float dz = (float)(recording.z - camera.z);

        for (SpawnerReplay.Call call : recording.calls) {
            if (call.pose != null) {
                SCRATCH.last().set(call.pose);
                SCRATCH.last().pose().translateLocal(dx, dy, dz);
            }

            Object target = call.order == null ? collector : invoke(call.order, collector, call.orderArgs);
            invoke(call.method, target, call.args);
        }
    }

    private static Object invoke(Method method, Object target, Object[] args) {
        try {
            try {
                return method.invoke(target, args);
            } catch (Throwable failure) {
                if (failure instanceof InvocationTargetException invocationTargetException) {
                    throw invocationTargetException.getCause() instanceof RuntimeException runtimeException ? runtimeException : new RuntimeException(invocationTargetException.getCause());
                } else if (failure instanceof IllegalAccessException illegalAccessException) {
                    throw new RuntimeException(illegalAccessException);
                } else {
                    throw Exceptions.rethrow(failure);
                }
            }
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    @Generated
    private SpawnerReplay() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }

    private static Object lmb_recorder_0(
        Object target, Method order, SpawnerReplay.Recording recording, int orderIndex, Object proxy, Method method, Object[] args
    ) throws Throwable {
        try {
            if (method.getDeclaringClass() == Object.class) {
                return method.getName().equals("equals") ? proxy == args[0] : method.invoke(target, args);
            }

            Object result = invoke(method, target, args);
            if (method.getReturnType() == OrderedSubmitNodeCollector.class && order == null) {
                return recorder(OrderedSubmitNodeCollector.class, result, recording, method, (Integer)args[0]);
            }

            if (method.getReturnType() == void.class) {
                record(recording, order, orderIndex, method, args);
            } else {
                recording.replayable = false;
            }

            return result;
        } catch (Throwable recoveredFailure) {
            throw Exceptions.rethrow(recoveredFailure);
        }
    }

    public static InvocationHandler makeInvocationHandler(Object obj, Method method, SpawnerReplay.Recording recording, int i) {
        return new SpawnerReplay.InvocationHandlerHandler(obj, method, recording, i);
    }

    private record Call(Method order, Object[] orderArgs, Method method, Object[] args, Pose pose) {
        @Override
        public final String toString() {
            return RecordSupport.toString(this, SpawnerReplay.Call.class, "order;orderArgs;method;args;pose", "1:order\n1:orderArgs\n1:method\n1:args\n1:pose");
        }

        @Override
        public final int hashCode() {
            return RecordSupport.hashCode(this, SpawnerReplay.Call.class, "order;orderArgs;method;args;pose", "1:order\n1:orderArgs\n1:method\n1:args\n1:pose");
        }

        @Override
        public final boolean equals(Object o) {
            return RecordSupport.equals(this, o, SpawnerReplay.Call.class, "order;orderArgs;method;args;pose", "1:order\n1:orderArgs\n1:method\n1:args\n1:pose");
        }
    }

    private static final class Recording {
        final List<SpawnerReplay.Call> calls = new ArrayList<>();
        final double x;
        final double y;
        final double z;
        boolean replayable = true;

        Recording(Vec3 camera) {
            this.x = camera.x;
            this.y = camera.y;
            this.z = camera.z;
        }
    }

    public static final class InvocationHandlerHandler implements InvocationHandler {
        private final Object capture0;
        private final Method capture1;
        private final SpawnerReplay.Recording capture2;
        private final int capture3;

        public InvocationHandlerHandler(Object obj, Method method, SpawnerReplay.Recording recording, int i) {
            this.capture0 = obj;
            this.capture1 = method;
            this.capture2 = recording;
            this.capture3 = i;
        }

        @Override
        public Object invoke(Object obj, Method method, Object[] args) {
            try {
                return SpawnerReplay.lmb_recorder_0(this.capture0, this.capture1, this.capture2, this.capture3, obj, method, args);
            } catch (Throwable recoveredFailure) {
                throw Exceptions.rethrow(recoveredFailure);
            }
        }
    }
}
