package zako.opt.entity;

import lombok.Generated;
import org.lwjgl.system.MemoryStack;
import ru.veylance.client.util.RecordSupport;

public final class CachedStack {
    private static CachedStack.ThreadStack cached = new CachedStack.ThreadStack(null, null);

    public static MemoryStack push() {
        CachedStack.ThreadStack current = cached;
        Thread thread = Thread.currentThread();
        if (current.thread != thread) {
            current = new CachedStack.ThreadStack(thread, MemoryStack.stackGet());
            cached = current;
        }

        return current.stack.push();
    }

    @Generated
    private CachedStack() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }

    private record ThreadStack(Thread thread, MemoryStack stack) {
        @Override
        public final String toString() {
            return RecordSupport.toString(this, CachedStack.ThreadStack.class, "thread;stack", "1:thread\n1:stack");
        }

        @Override
        public final int hashCode() {
            return RecordSupport.hashCode(this, CachedStack.ThreadStack.class, "thread;stack", "1:thread\n1:stack");
        }

        @Override
        public final boolean equals(Object o) {
            return RecordSupport.equals(this, o, CachedStack.ThreadStack.class, "thread;stack", "1:thread\n1:stack");
        }
    }
}
