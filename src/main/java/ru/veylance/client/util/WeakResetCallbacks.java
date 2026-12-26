package ru.veylance.client.util;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

public final class WeakResetCallbacks {
    private static final Object CALLBACKS;

    private WeakResetCallbacks() {
    }

    public static synchronized void register(Runnable var0_arg) {
        Object obj = var0_arg;
        Object callbacks = CALLBACKS;
        Predicate pred = resolvePredicate147();
        ((List)callbacks).removeIf(pred);
        Object callbacks2 = CALLBACKS;
        WeakReference weakReference = new WeakReference<>(obj);
        ((List)callbacks2).add(weakReference);
        }

    public static synchronized void runAll() {
        for (Object obj : (List)CALLBACKS) {
            Object obj2 = ((WeakReference)obj).get();
            Runnable task = (Runnable)obj2;
            if (task != null) {
                task.run();
            }
        }
        }

    private static boolean lmb_register_0(WeakReference var0_arg) {
        Object obj = var0_arg;
        Object obj2 = ((WeakReference)obj).get();
        return obj2 == null;
        }

    private static Predicate<WeakReference> resolvePredicate147() {
        return ((Predicate)((_p0) -> WeakResetCallbacks.readValue671((WeakReference)_p0)));
    }

    public static boolean readValue671(WeakReference weakReference) {
        return lmb_register_0(weakReference);
    }

    static {
        ArrayList callbacks = new ArrayList();
        CALLBACKS = callbacks;
    }

}
