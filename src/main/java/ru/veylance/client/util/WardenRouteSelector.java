package ru.veylance.client.util;

import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.ToDoubleFunction;
import java.util.stream.Stream;
import net.minecraft.world.phys.Vec3;

public final class WardenRouteSelector {
    private final Map visitedByAnarchy;
    private final Map completedCyclesByAnarchy;
    private final MillisTimer millisTimer52;
    private final MillisTimer millisTimer53;
    private int count936;
    private Object selectedRoute;
    private double bestAimDistance;
    private boolean enabled324;
    private Object aimPosition;

    public WardenRouteSelector() {
        this.visitedByAnarchy = new HashMap();
        this.completedCyclesByAnarchy = new HashMap();
        this.millisTimer52 = new MillisTimer();
        this.millisTimer53 = new MillisTimer();
        this.count936 = -1;
        this.bestAimDistance = Double.POSITIVE_INFINITY;
    }

    public Vec3 aimPosition() {
        return (Vec3)aimPositionImpl(this);
    }

    public boolean check199(Vec3 vec) {
        return runStep162(this, vec);
    }

    public void aim(Vec3 vec) {
        aimImpl(this, vec);
    }

    public int completedCycles(int anarchy) {
        return completedCyclesImpl(this, anarchy);
    }

    public void reset() {
        resetImpl(this);
    }

    public void clearSelection() {
        clearSelectionImpl(this);
    }

    public int visitedCount(int anarchy) {
        return visitedCountImpl(this, anarchy);
    }

    public WardenChestRoute next(WardenWorldState wardenWorldState, int i, Vec3 vec) {
        return (WardenChestRoute)nextImpl(this, wardenWorldState, i, vec);
    }

    private static double lmb_next_2(Vec3 var0_arg, WardenChestRoute var1_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        Object safeResult = WardenChestRoute.safeImpl(obj2);
        return ((Vec3)obj).distanceToSqr((Vec3)safeResult);
        }

    private static boolean lmb_next_1(Set var0_arg, WardenChestRoute var1_arg) {
        Object obj = var0_arg;
        Object obj2 = var1_arg;
        Object chestResult = WardenChestRoute.chestImpl(obj2);
        boolean flag = ((Set)obj).contains(chestResult);
        return !flag;
        }

    private static Set lmb_next_0(Integer var0_arg) {
        Object obj = var0_arg;
        return (Set)(new HashSet());
        }

    private static Function<Integer, Set> resolveFunction36() {
        return ((Function)((_p0) -> WardenRouteSelector.readValue531((Integer)_p0)));
    }

    private static BiFunction<Integer, Integer, Integer> resolveBiFunction7() {
        return ((BiFunction)((_p0, _p1) -> new Integer(Integer.sum(((Integer)_p0).intValue(), ((Integer)_p1).intValue()))));
    }

    private static Predicate<WardenChestRoute> resolvePredicate181(Set set) {
        return makeReturn278(set);
    }

    private static ToDoubleFunction resolveToDoubleFunction12(Vec3 vec) {
        return makeReturn279(vec);
    }

    public static void aimImpl(Object instance, Object obj) {
        ((WardenRouteSelector)instance).aimPosition = obj;
        double bestAimDistance = Double.POSITIVE_INFINITY;
        ((WardenRouteSelector)instance).bestAimDistance = bestAimDistance;
    }

    public static Object nextImpl(Object instance, Object obj, int i, Object obj2) {
        Map visitedByAnarchy = ((WardenRouteSelector)instance).visitedByAnarchy;
        Integer i2 = i;
        Function func = resolveFunction36();
        Object obj3 = visitedByAnarchy.computeIfAbsent(i2, func);
        Set set = (Set)obj3;

        for (Object obj4 : ((Map)WardenWorldState.chestsImpl(obj, i)).entrySet()) {
            Entry obj5 = (Entry)obj4;
            Object obj6 = obj5.getValue();
            if (evalCheck51((WardenChestState)obj6)) {
                Object key2 = obj5.getKey();
                Vec3 vec = (Vec3)key2;
                set.add(vec);
            }
        }

        if (((WardenRouteSelector)instance).count936 != i) {
            clearSelectionImpl(instance);
            ((WardenRouteSelector)instance).count936 = i;
        }

        Object selectedRoute = ((WardenRouteSelector)instance).selectedRoute;
        if (selectedRoute != null) {
            Object aimPosition = ((WardenRouteSelector)instance).aimPosition;
            double bestAimDistance = FixedDepthRouteGeometry.distance((Vec3)obj2, (Vec3)aimPosition);
            double d = ((WardenRouteSelector)instance).bestAimDistance - 0.05;
            int i3 = bestAimDistance != d ? (!Double.isNaN(bestAimDistance) && !Double.isNaN(d) ? Double.compare(bestAimDistance, d) : 1) : 0;
            if (i3 < 0) {
                ((WardenRouteSelector)instance).bestAimDistance = bestAimDistance;
                MillisTimer.resetImpl(((WardenRouteSelector)instance).millisTimer53);
            }

            if (!((WardenRouteSelector)instance).enabled324) {
                Object aimPosition2 = ((WardenRouteSelector)instance).aimPosition;
                double d2 = ((Vec3)obj2).distanceToSqr((Vec3)aimPosition2);
                int i4 = d2 != 4.0 ? (!Double.isNaN(d2) && !Double.isNaN(4.0) ? Double.compare(d2, 4.0) : 1) : 0;
                if (i4 < 0) {
                    ((WardenRouteSelector)instance).enabled324 = true;
                    MillisTimer.resetImpl(((WardenRouteSelector)instance).millisTimer52);
                }
            }

            Object chestResult = WardenChestRoute.chestImpl(((WardenRouteSelector)instance).selectedRoute);
            boolean flag = set.contains(chestResult);
            if (flag
                || ((WardenRouteSelector)instance).enabled324 && MillisTimer.hasElapsedImpl(((WardenRouteSelector)instance).millisTimer52, 750L)
                || MillisTimer.hasElapsedImpl(((WardenRouteSelector)instance).millisTimer53, 2500L)) {
                Object chestsResult = WardenWorldState.chestsImpl(obj, i);
                Object chestResult2 = WardenChestRoute.chestImpl(((WardenRouteSelector)instance).selectedRoute);
                Object obj7 = ((Map)chestsResult).get(chestResult2);
                WardenChestState wardenChestState = (WardenChestState)obj7;
                if (wardenChestState != null && ((WardenRouteSelector)instance).enabled324 && MillisTimer.hasElapsedImpl(((WardenRouteSelector)instance).millisTimer52, 750L)) {
                    WardenChestState.execStep700(wardenChestState);
                }

                Object chestResult3 = WardenChestRoute.chestImpl(((WardenRouteSelector)instance).selectedRoute);
                set.add(chestResult3);
                ((WardenRouteSelector)instance).selectedRoute = null;
            }
        }

        if (((WardenRouteSelector)instance).selectedRoute != null) {
            return ((WardenRouteSelector)instance).selectedRoute;
        }

        int obj8 = set.size();
        int i5 = WardenChestRoutes.ROUTES.size();
        if (obj8 == i5) {
            Map completedCyclesByAnarchy = ((WardenRouteSelector)instance).completedCyclesByAnarchy;
            Integer i6 = i;
            Integer i7 = 1;
            BiFunction biFunction = resolveBiFunction7();
            completedCyclesByAnarchy.merge(i6, i7, biFunction);
            set.clear();

            for (Object obj9 : ((Map)WardenWorldState.chestsImpl(obj, i)).entrySet()) {
                Entry obj10 = (Entry)obj9;
                Object obj11 = obj10.getValue();
                if (evalCheck51((WardenChestState)obj11)) {
                    Object key = obj10.getKey();
                    Vec3 vec2 = (Vec3)key;
                    set.add(vec2);
                }
            }
        }

        Stream obj12 = WardenChestRoutes.ROUTES.stream();
        Predicate pred = resolvePredicate181(set);
        Stream stream2 = obj12.filter(pred);
        Comparator comparator = Comparator.comparingDouble(resolveToDoubleFunction12((Vec3)obj2));
        Object obj13 = stream2.min(comparator).orElse(null);
        WardenChestRoute selectedRoute2 = (WardenChestRoute)obj13;
        ((WardenRouteSelector)instance).selectedRoute = selectedRoute2;
        if (((WardenRouteSelector)instance).selectedRoute == null) {
            return null;
        }

        Object aimPosition3 = WardenChestRoute.safeImpl(((WardenRouteSelector)instance).selectedRoute);
        ((WardenRouteSelector)instance).aimPosition = aimPosition3;
        Object aimPosition4 = ((WardenRouteSelector)instance).aimPosition;
        double bestAimDistance2 = FixedDepthRouteGeometry.distance((Vec3)obj2, (Vec3)aimPosition4);
        ((WardenRouteSelector)instance).bestAimDistance = bestAimDistance2;
        MillisTimer.resetImpl(((WardenRouteSelector)instance).millisTimer53);
        ((WardenRouteSelector)instance).enabled324 = false;
        return ((WardenRouteSelector)instance).selectedRoute;
    }

    public static void resetImpl(Object instance) {
        ((WardenRouteSelector)instance).completedCyclesByAnarchy.clear();
        ((WardenRouteSelector)instance).visitedByAnarchy.clear();
        clearSelectionImpl(instance);
    }

    public static int visitedCountImpl(Object instance, int anarchy) {
        Map visitedByAnarchy = ((WardenRouteSelector)instance).visitedByAnarchy;
        Integer i = anarchy;
        Set set = Set.of();
        Object orDefault = visitedByAnarchy.getOrDefault(i, set);
        return ((Set)orDefault).size();
    }

    public static boolean runStep162(Object obj, Object obj2) {
        return ((WardenRouteSelector)obj).enabled324
            && ((WardenRouteSelector)obj).selectedRoute != null
            && ((Vec3)WardenChestRoute.chestImpl(((WardenRouteSelector)obj).selectedRoute)).equals(obj2);
    }

    public static void clearSelectionImpl(Object instance) {
        ((WardenRouteSelector)instance).count936 = -1;
        ((WardenRouteSelector)instance).selectedRoute = null;
        ((WardenRouteSelector)instance).enabled324 = false;
    }

    public static Object aimPositionImpl(Object instance) {
        return ((WardenRouteSelector)instance).aimPosition;
    }

    public static int completedCyclesImpl(Object instance, int anarchy) {
        Map completedCyclesByAnarchy = ((WardenRouteSelector)instance).completedCyclesByAnarchy;
        Integer i = anarchy;
        Integer i2 = 0;
        Object orDefault = completedCyclesByAnarchy.getOrDefault(i, i2);
        return (Integer)orDefault;
    }

    public static boolean evalCheck51(Object obj) {
        return ((WardenChestState)obj).enabled287
            || WardenChestState.runStep61(obj)
            || WardenChestState.runStep81(obj)
            || WardenChestState.runStep140(obj);
    }

    public static Predicate<WardenChestRoute> makeReturn278(Set set) {
        return (_p0) -> WardenRouteSelector.readValue532(set, (WardenChestRoute)_p0);
    }

    public static ToDoubleFunction makeReturn279(Vec3 vec) {
        return (_p0) -> WardenRouteSelector.readValue533(vec, (WardenChestRoute)_p0);
    }

    public static Set readValue531(Integer i) {
        return lmb_next_0(i);
    }

    public static boolean readValue532(Set set, WardenChestRoute wardenChestRoute) {
        return lmb_next_1(set, wardenChestRoute);
    }

    public static double readValue533(Vec3 vec, WardenChestRoute wardenChestRoute) {
        return lmb_next_2(vec, wardenChestRoute);
    }

}
