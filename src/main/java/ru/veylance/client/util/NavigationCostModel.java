package ru.veylance.client.util;

import java.lang.reflect.Array;
import java.util.Collection;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.Predicate;

public final class NavigationCostModel {
    private final EnumMap movementScales;
    private final Map positionPenalties;
    private final Map gaitEstimates;
    private final Random random;
    private long lastPenaltyDecayMillis;
    private static final int MIN_GAIT_OBSERVATIONS = 40;

    public NavigationCostModel() {
        Class<NavigationMoveKind> obj = NavigationMoveKind.class;
        EnumMap enumMap = new EnumMap<>(obj);
        this.movementScales = enumMap;
        this.positionPenalties = new HashMap();
        this.gaitEstimates = new HashMap();
        this.random = new Random();
        NavigationMoveKind[] navigationMoveKindArr = NavigationMoveKind.values();
        int length = Array.getLength(navigationMoveKindArr);

        for (int i = 0; i < length; i++) {
            Object obj2 = navigationMoveKindArr[i];
            EnumMap movementScales = this.movementScales;
            Float f = 1.0F;
            movementScales.put((Enum)obj2, f);
        }

    }

    public float scale(NavigationMoveKind moveKind) {
        return scaleImpl(this, moveKind);
    }

    public void observe(NavigationMoveKind moveKind, float referenceCost, float observedCost) {
        observeImpl(this, moveKind, referenceCost, observedCost);
    }

    public void stuck(long positionKey) {
        stuckImpl(this, positionKey);
    }

    public float penalty(long positionKey) {
        return penaltyImpl(this, positionKey);
    }

    public void decay(long nowMillis) {
        decayImpl(this, nowMillis);
    }

    public boolean chooseJump(Object context) {
        return chooseJumpImpl(this, context);
    }

    public void observeGait(Object context, boolean jumped, float score) {
        observeGaitImpl(this, context, jumped, score);
    }

    public void reset() {
        resetImpl(this);
    }

    private static float[] lmb_observeGait_0(Object context) {
        return (float[])(new float[4]);
        }

    private static float[] lmb_chooseJump_0(Object context) {
        return (float[])(new float[4]);
        }

    private static boolean lmb_decay_1(Float penalty_arg) {
        Object penalty = penalty_arg;
        float f = (Float)penalty;
        int i = f != 0.5F ? (!Float.isNaN(f) && !Float.isNaN(0.5F) ? Float.compare(f, 0.5F) : 1) : 0;
        return i < 0;
        }

    private static Float lmb_decay_0(Long positionKey_arg, Float penalty_arg) {
        Object positionKey = positionKey_arg;
        Object penalty = penalty_arg;
        return (Float)((Float)penalty * 0.94F);
        }

    private static BiFunction<Float, Float, Float> penaltySum() {
        return ((BiFunction)((_p0, _p1) -> new Float(Float.sum(((Float)_p0).floatValue(), ((Float)_p1).floatValue()))));
    }

    private static BiFunction<Long, Float, Float> penaltyDecay() {
        return ((BiFunction)((_p0, _p1) -> NavigationCostModel.readValue821((Long)_p0, (Float)_p1)));
    }

    private static Predicate<Float> expiredPenaltyPredicate() {
        return ((Predicate)((_p0) -> NavigationCostModel.readValue822((Float)_p0)));
    }

    private static Function<Object, float[]> jumpContextFactory() {
        return ((Function)((_p0) -> NavigationCostModel.readValue823(_p0)));
    }

    private static Function<Object, float[]> gaitContextFactory() {
        return ((Function)((_p0) -> NavigationCostModel.readValue824(_p0)));
    }

    public static boolean chooseJumpImpl(Object instance, Object context) {
        Map gaitEstimates = ((NavigationCostModel)instance).gaitEstimates;
        Function func = jumpContextFactory();
        Object obj = gaitEstimates.computeIfAbsent(context, func);
        float[] floats = (float[])obj;
        float f = floats[1];
        int i = f != 40.0F ? (!Float.isNaN(f) && !Float.isNaN(40.0F) ? Float.compare(f, 40.0F) : 1) : 0;
        if (i >= 0) {
            float obj2 = floats[3];
            int i2 = obj2 != 40.0F ? (!Float.isNaN(obj2) && !Float.isNaN(40.0F) ? Float.compare(obj2, 40.0F) : 1) : 0;
            if (i2 >= 0) {
                float obj5 = floats[0];
                float f2 = floats[2] * 1.02F;
                int i5 = obj5 != f2 ? (!Float.isNaN(obj5) && !Float.isNaN(f2) ? Float.compare(obj5, f2) : -1) : 0;
                boolean flag = i5 > 0;
                float f3 = ((NavigationCostModel)instance).random.nextFloat();
                int i6 = f3 != 0.05F ? (!Float.isNaN(f3) && !Float.isNaN(0.05F) ? Float.compare(f3, 0.05F) : 1) : 0;
                boolean flag2 = i6 < 0;
                return flag2 != flag;
            }
        }

        float obj3 = floats[3];
        int i3 = obj3 != 40.0F ? (!Float.isNaN(obj3) && !Float.isNaN(40.0F) ? Float.compare(obj3, 40.0F) : -1) : 0;
        if (i3 >= 0) {
            return true;
        }

        float obj4 = ((NavigationCostModel)instance).random.nextFloat();
        int i4 = obj4 != 0.25F ? (!Float.isNaN(obj4) && !Float.isNaN(0.25F) ? Float.compare(obj4, 0.25F) : -1) : 0;
        return i4 >= 0;
    }

    public static void decayImpl(Object instance, long nowMillis) {
        long lastPenaltyDecayMillis = ((NavigationCostModel)instance).lastPenaltyDecayMillis;
        if (Long.compare(nowMillis - lastPenaltyDecayMillis, 10000L) >= 0) {
            ((NavigationCostModel)instance).lastPenaltyDecayMillis = nowMillis;
            Map positionPenalties = ((NavigationCostModel)instance).positionPenalties;
            BiFunction biFunction = penaltyDecay();
            positionPenalties.replaceAll(biFunction);
            Collection col = ((NavigationCostModel)instance).positionPenalties.values();
            Predicate pred = expiredPenaltyPredicate();
            col.removeIf(pred);
        }
    }

    public static void observeImpl(Object instance, Object moveKind, float referenceCost, float observedCost) {
        int obj = referenceCost != 0.0F ? (!Float.isNaN(referenceCost) && !Float.isNaN(0.0F) ? Float.compare(referenceCost, 0.0F) : 1) : 0;
        if (obj > 0) {
            int obj2 = observedCost != 0.0F ? (!Float.isNaN(observedCost) && !Float.isNaN(0.0F) ? Float.compare(observedCost, 0.0F) : 1) : 0;
            if (obj2 > 0) {
                float obj3 = observedCost / referenceCost;
                float f = Math.min(4.0F, obj3);
                float f2 = Math.max(0.5F, f);
                EnumMap movementScales = ((NavigationCostModel)instance).movementScales;
                Object obj4 = ((NavigationCostModel)instance).movementScales.get(moveKind);
                float f3 = (Float)obj4 * 0.85F;
                float f4 = f2 * 0.15F;
                Float f5 = f3 + f4;
                movementScales.put((Enum)moveKind, f5);
                return;
            }
        }
    }

    public static void observeGaitImpl(Object instance, Object context, boolean jumped, float score) {
        boolean obj = jumped;
        float f = score;
        Map gaitEstimates = ((NavigationCostModel)instance).gaitEstimates;
        Function func = gaitContextFactory();
        Object obj2 = gaitEstimates.computeIfAbsent(context, func);
        float[] floats = (float[])obj2;
        byte b;
        if (obj) {
            b = 0;
        } else {
            b = 2;
        }

        int obj3 = b + 1;
        float f2 = floats[obj3];
        int i = f2 != 0.0F ? (!Float.isNaN(f2) && !Float.isNaN(0.0F) ? Float.compare(f2, 0.0F) : -1) : 0;
        if (i != 0) {
            float obj4 = floats[b] * 0.95F;
            float f3 = score * 0.05F;
            f = obj4 + f3;
        }

        floats[b] = f;
        int i2 = b + 1;
        int i3 = b + 1;
        float f4 = Math.min(floats[i3] + 1.0F, 1000.0F);
        floats[i2] = f4;
    }

    public static float penaltyImpl(Object instance, long positionKey) {
        Map positionPenalties = ((NavigationCostModel)instance).positionPenalties;
        Long l = positionKey;
        Object obj = positionPenalties.get(l);
        Float f = (Float)obj;
        float f2;
        if (f == null) {
            f2 = 0.0F;
        } else {
            f2 = f;
        }

        return f2;
    }

    public static void resetImpl(Object instance) {
        Object obj = instance;
        ((NavigationCostModel)instance).gaitEstimates.clear();
        ((NavigationCostModel)instance).positionPenalties.clear();
        NavigationMoveKind[] navigationMoveKindArr = NavigationMoveKind.values();
        int length = Array.getLength(navigationMoveKindArr);

        for (int i = 0; i < length; i++) {
            Object obj2 = navigationMoveKindArr[i];
            EnumMap movementScales = ((NavigationCostModel)obj).movementScales;
            Float f = 1.0F;
            movementScales.put((Enum)obj2, f);
        }

    }

    public static float scaleImpl(Object instance, Object moveKind) {
        Object obj = ((NavigationCostModel)instance).movementScales.get(moveKind);
        return (Float)obj;
    }

    public static void stuckImpl(Object instance, long positionKey) {
        Map positionPenalties = ((NavigationCostModel)instance).positionPenalties;
        Long l = positionKey;
        Float f = 12.0F;
        BiFunction biFunction = penaltySum();
        positionPenalties.merge(l, f, biFunction);
    }

    public static Float readValue821(Long l, Float f) {
        return lmb_decay_0(l, f);
    }

    public static boolean readValue822(Float f) {
        return lmb_decay_1(f);
    }

    public static float[] readValue823(Object obj) {
        return lmb_chooseJump_0(obj);
    }

    public static float[] readValue824(Object obj) {
        return lmb_observeGait_0(obj);
    }

}
