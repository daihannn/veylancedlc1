package zako.opt.entity;

import com.mojang.blaze3d.vertex.PoseStack.Pose;
import java.util.ArrayList;
import java.util.List;
import lombok.Generated;
import zako.opt.feature.Features;

public final class PosePool {
    private static final List<Pose> POOL = new ArrayList<>();
    private static int used;
    private static Thread renderThread;

    public static void reset() {
        used = 0;
        renderThread = Thread.currentThread();
    }

    public static boolean pooling() {
        return Features.FEWER_ALLOCATIONS.on && Thread.currentThread() == renderThread;
    }

    public static Pose copy(Pose pose) {
        if (used == POOL.size()) {
            POOL.add(pose.copy());
            return POOL.get(used++);
        } else {
            Pose pooled = POOL.get(used++);
            pooled.set(pose);
            return pooled;
        }
    }

    @Generated
    private PosePool() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }
}
