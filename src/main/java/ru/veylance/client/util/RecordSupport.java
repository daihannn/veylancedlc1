package ru.veylance.client.util;

import java.lang.invoke.CallSite;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.invoke.MethodHandles.Lookup;
import java.lang.runtime.ObjectMethods;
import java.util.concurrent.ConcurrentHashMap;

public final class RecordSupport {
    private static final ClassValue<ConcurrentHashMap<String, MethodHandle>> CACHE = new ClassValue<ConcurrentHashMap<String, MethodHandle>>() {
        protected ConcurrentHashMap<String, MethodHandle> computeValue(Class<?> type) {
            return new ConcurrentHashMap<>();
        }
    };

    private RecordSupport() {
    }

    private static MethodHandle target(Class<?> owner, String names, String getters, String operation) throws Throwable {
        String key = operation + "\u0000" + names + "\u0000" + getters;
        MethodHandle cached = CACHE.get(owner).get(key);
        if (cached != null) {
            return cached;
        }

        Lookup lookup = MethodHandles.privateLookupIn(owner, MethodHandles.lookup());
        String[] specifications = getters.isEmpty() ? new String[0] : getters.split("\n");
        MethodHandle[] handles = new MethodHandle[specifications.length];

        for (int i = 0; i < handles.length; i++) {
            int separator = specifications[i].indexOf(58);
            int kind = Integer.parseInt(specifications[i].substring(0, separator));
            String name = specifications[i].substring(separator + 1);
            if (kind == 1) {
                handles[i] = lookup.findGetter(owner, name, owner.getDeclaredField(name).getType());
            } else {
                if (kind != 5 && kind != 7 && kind != 9) {
                    throw new IllegalArgumentException("Unsupported record getter kind " + kind);
                }

                MethodType type = MethodType.methodType(owner.getDeclaredMethod(name).getReturnType());
                handles[i] = kind == 7 ? lookup.findSpecial(owner, name, type, owner) : lookup.findVirtual(owner, name, type);
            }
        }
        MethodType type = switch (operation) {
            case "toString" -> MethodType.methodType(String.class, owner);
            case "hashCode" -> MethodType.methodType(int.class, owner);
            case "equals" -> MethodType.methodType(boolean.class, owner, Object.class);
            default -> throw new IllegalArgumentException(operation);
        };
        CallSite site = (CallSite)ObjectMethods.bootstrap(lookup, operation, type, owner, names, handles);
        MethodType generic = operation.equals("equals")
            ? MethodType.methodType(boolean.class, Object.class, Object.class)
            : MethodType.methodType(type.returnType(), Object.class);
        MethodHandle target = site.dynamicInvoker().asType(generic);
        MethodHandle previous = CACHE.get(owner).putIfAbsent(key, target);
        return previous == null ? target : previous;
    }

    public static String toString(Object value, Class<?> owner, String names, String getters) {
        try {
            return (String)target(owner, names, getters, "toString").invokeExact((Object)value);
        } catch (Throwable failure) {
            return throwUnchecked(failure);
        }
    }

    public static int hashCode(Object value, Class<?> owner, String names, String getters) {
        try {
            return (int)target(owner, names, getters, "hashCode").invokeExact((Object)value);
        } catch (Throwable failure) {
            return throwUnchecked(failure);
        }
    }

    public static boolean equals(Object value, Object other, Class<?> owner, String names, String getters) {
        try {
            return (boolean)target(owner, names, getters, "equals").invokeExact((Object)value, (Object)other);
        } catch (Throwable failure) {
            return throwUnchecked(failure);
        }
    }

    @SuppressWarnings("unchecked")
    private static <E extends Throwable, R> R throwUnchecked(Throwable failure) throws E {
        throw (E)failure;
    }
}
