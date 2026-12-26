package ru.veylance.client.module.combat.killaura;
import ru.veylance.client.gui.RotationEditorScreen;

import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.function.Predicate;
import java.util.function.ToDoubleFunction;
import ru.veylance.client.util.Exceptions;

public final class CustomRotationProfile {
    public static final float MAX_CURVE_TIME = 12.0F;
    public static final float MIN_CURVE_VALUE = -15.0F;
    public static final float MAX_CURVE_VALUE = 40.0F;
    public static final int MAX_POINTS = 8;
    public static final int MAX_KEYS = 16;
    public static final int FRONT = 0;
    public static final int SIDE = 1;
    public static final int BACK = 2;
    public String name;
    public transient boolean builtIn;
    public List<CustomRotationProfile.AimPoint> points;
    public List<CustomRotationProfile.AimPoint> sidePoints;
    public List<CustomRotationProfile.AimPoint> backPoints;
    public List<CustomRotationProfile.Key> curve;
    public float hitT;
    public Map<String, Float> settings;

    public CustomRotationProfile(String name) {
        this.points = new ArrayList<>();
        this.sidePoints = new ArrayList<>();
        this.backPoints = new ArrayList<>();
        this.curve = new ArrayList<>();
        this.hitT = 6.0F;
        this.settings = new HashMap<>();
        this.name = name;
    }

    public CustomRotationProfile copy(String name) {
        return (CustomRotationProfile)copyImpl(this, name);
    }

    public List<CustomRotationProfile.AimPoint> pointsFor(int pointSet) {
        return (List<CustomRotationProfile.AimPoint>)pointsForImpl(this, pointSet);
    }

    public List<CustomRotationProfile.AimPoint> effectivePoints(int pointSet) {
        return (List<CustomRotationProfile.AimPoint>)effectivePointsImpl(this, pointSet);
    }

    public float get(String id) {
        return getImpl(this, id);
    }

    public boolean enabled(String id) {
        return enabledImpl(this, id);
    }

    public int choice(String id) {
        return choiceImpl(this, id);
    }

    public void set(String id, float value) {
        setImpl(this, id, value);
    }

    public CustomRotationProfile sanitize() {
        return (CustomRotationProfile)sanitizeImpl(this);
    }

    public float value(float time) {
        return valueImpl(this, time);
    }

    public static float valueOf(List<CustomRotationProfile.Key> curve, float time) {
        return valueOfImpl(curve, time);
    }

    public static float clamp(float value, float minimum, float maximum) {
        return clampImpl(value, minimum, maximum);
    }

    public static List<CustomRotationProfile> builtIns() {
        return (List<CustomRotationProfile>)builtInsImpl();
    }

    private static double lmb_sanitize_1(CustomRotationProfile.Key var0_arg) {
        Object obj = var0_arg;
        return ((CustomRotationProfile.Key)obj).t;
        }

    private static boolean lmb_sanitize_0(CustomRotationProfile.Key var0_arg) {
        Object obj = var0_arg;
        return obj == null || !Float.isFinite(((CustomRotationProfile.Key)obj).t) || !Float.isFinite(((CustomRotationProfile.Key)obj).value);
        }

    private static Predicate<CustomRotationProfile.Key> invalidKeyPredicate() {
        return ((Predicate)((_p0) -> CustomRotationProfile.readValue274((CustomRotationProfile.Key)_p0)));
    }

    private static ToDoubleFunction keyTimeFunction() {
        return ((ToDoubleFunction)((_p0) -> CustomRotationProfile.readValue275((CustomRotationProfile.Key)_p0)));
    }

    public static Object builtInsImpl() {
        ArrayList obj = new ArrayList();
        CustomRotationProfile customRotationProfile = new CustomRotationProfile("Плавная");
        List points = customRotationProfile.points;
        CustomRotationProfile.AimPoint aimPoint = new CustomRotationProfile.AimPoint(0.0F, 0.85F, 0.3F, 0.04F, false);
        points.add(aimPoint);
        List points2 = customRotationProfile.points;
        CustomRotationProfile.AimPoint aimPoint2 = new CustomRotationProfile.AimPoint(0.0F, 0.6F, 0.5F, 0.08F, true);
        points2.add(aimPoint2);
        List points3 = customRotationProfile.points;
        CustomRotationProfile.AimPoint aimPoint3 = new CustomRotationProfile.AimPoint(0.0F, 0.45F, 0.2F, 0.06F, false);
        points3.add(aimPoint3);
        float[] floats = new float[]{0.0F, 40.0F, 2.0F, 20.0F, 4.0F, 6.0F, 6.0F, 0.0F, 12.0F, 0.0F};
        addCurveKeysImpl(customRotationProfile, floats);
        customRotationProfile.hitT = 6.0F;
        obj.add(customRotationProfile);
        CustomRotationProfile customRotationProfile2 = new CustomRotationProfile("Перелёт и отворот");
        List points4 = customRotationProfile2.points;
        CustomRotationProfile.AimPoint aimPoint4 = new CustomRotationProfile.AimPoint(0.0F, 0.88F, 0.25F, 0.03F, false);
        points4.add(aimPoint4);
        List points5 = customRotationProfile2.points;
        CustomRotationProfile.AimPoint aimPoint5 = new CustomRotationProfile.AimPoint(0.0F, 0.62F, 0.45F, 0.12F, true);
        points5.add(aimPoint5);
        List points6 = customRotationProfile2.points;
        float f = -0.1F;
        CustomRotationProfile.AimPoint aimPoint6 = new CustomRotationProfile.AimPoint(f, 0.45F, 0.2F, 0.06F, false);
        points6.add(aimPoint6);
        List points7 = customRotationProfile2.points;
        CustomRotationProfile.AimPoint aimPoint7 = new CustomRotationProfile.AimPoint(0.0F, 0.2F, 0.1F, 0.04F, false);
        points7.add(aimPoint7);
        float[] floats2 = new float[16];
        floats2[0] = 0.0F;
        floats2[1] = 40.0F;
        floats2[2] = 1.5F;
        floats2[3] = 10.0F;
        floats2[4] = 3.0F;
        floats2[5] = 0.0F;
        floats2[6] = 4.8F;
        float f2 = -3.2F;
        floats2[7] = f2;
        floats2[8] = 7.0F;
        floats2[9] = 0.0F;
        floats2[10] = 8.0F;
        floats2[11] = 0.0F;
        floats2[12] = 9.6F;
        floats2[13] = 9.0F;
        floats2[14] = 12.0F;
        floats2[15] = 0.0F;
        addCurveKeysImpl(customRotationProfile2, floats2);
        customRotationProfile2.hitT = 8.0F;
        obj.add(customRotationProfile2);
        CustomRotationProfile customRotationProfile3 = new CustomRotationProfile("Резкая");
        List points8 = customRotationProfile3.points;
        CustomRotationProfile.AimPoint aimPoint8 = new CustomRotationProfile.AimPoint(0.0F, 0.6F, 1.0F, 0.02F, true);
        points8.add(aimPoint8);
        float[] floats3 = new float[]{0.0F, 40.0F, 1.0F, 0.0F, 12.0F, 0.0F};
        addCurveKeysImpl(customRotationProfile3, floats3);
        customRotationProfile3.hitT = 1.0F;
        obj.add(customRotationProfile3);
        CustomRotationProfile customRotationProfile4 = new CustomRotationProfile("Ленивая");
        List points9 = customRotationProfile4.points;
        CustomRotationProfile.AimPoint aimPoint9 = new CustomRotationProfile.AimPoint(0.0F, 0.7F, 0.6F, 0.1F, true);
        points9.add(aimPoint9);
        List points10 = customRotationProfile4.points;
        CustomRotationProfile.AimPoint aimPoint10 = new CustomRotationProfile.AimPoint(0.0F, 0.5F, 0.4F, 0.1F, false);
        points10.add(aimPoint10);
        float[] floats4 = new float[]{0.0F, 40.0F, 4.0F, 25.0F, 8.0F, 8.0F, 10.0F, 0.0F, 12.0F, 0.0F};
        addCurveKeysImpl(customRotationProfile4, floats4);
        customRotationProfile4.hitT = 10.0F;
        setImpl(customRotationProfile4, "jitter", 1.0F);
        setImpl(customRotationProfile4, "drift", 1.0F);
        obj.add(customRotationProfile4);

        for (Object obj2 : obj) {
            CustomRotationProfile obj3 = (CustomRotationProfile)obj2;
            obj3.builtIn = true;
            sanitizeImpl(obj3);
        }

        return obj;
    }

    public static float clampImpl(float f, float minimum, float maximum) {
        float obj = Math.min(maximum, f);
        return Math.max(minimum, obj);
    }

    public static Object copyImpl(Object instance, Object obj) {
        CustomRotationProfile customRotationProfile = new CustomRotationProfile((String)obj);

        for (Object obj2 : ((CustomRotationProfile)instance).points) {
            CustomRotationProfile.AimPoint obj3 = (CustomRotationProfile.AimPoint)obj2;
            List points = customRotationProfile.points;
            Object copyResult3 = CustomRotationProfile.AimPoint.copyImpl(obj3);
            points.add(copyResult3);
        }

        for (Object obj4 : ((CustomRotationProfile)instance).sidePoints) {
            CustomRotationProfile.AimPoint obj5 = (CustomRotationProfile.AimPoint)obj4;
            List sidePoints = customRotationProfile.sidePoints;
            Object copyResult2 = CustomRotationProfile.AimPoint.copyImpl(obj5);
            sidePoints.add(copyResult2);
        }

        for (Object obj6 : ((CustomRotationProfile)instance).backPoints) {
            CustomRotationProfile.AimPoint obj7 = (CustomRotationProfile.AimPoint)obj6;
            List backPoints = customRotationProfile.backPoints;
            Object copyResult = CustomRotationProfile.AimPoint.copyImpl(obj7);
            backPoints.add(copyResult);
        }

        for (Object obj8 : ((CustomRotationProfile)instance).curve) {
            CustomRotationProfile.Key obj9 = (CustomRotationProfile.Key)obj8;
            List curve = customRotationProfile.curve;
            float t = obj9.t;
            float f = obj9.value;
            CustomRotationProfile.Key key = new CustomRotationProfile.Key(t, f);
            curve.add(key);
        }

        float hitT = ((CustomRotationProfile)instance).hitT;
        customRotationProfile.hitT = hitT;
        Map settings = customRotationProfile.settings;
        Map settings2 = ((CustomRotationProfile)instance).settings;
        settings.putAll(settings2);
        return customRotationProfile;
    }

    public static float getImpl(Object instance, Object id) {
        CustomRotationSettings.Def obj = CustomRotationSettings.find((String)id);
        if (obj == null) {
            String obj2 = ("Unknown rotation setting " + id);
            throw Exceptions.rethrow(new IllegalArgumentException(obj2));
        }

        Object obj3 = ((CustomRotationProfile)instance).settings.get(id);
        Float f = (Float)obj3;
        float f2;
        if (f == null) {
            f2 = CustomRotationSettings.Def.defImpl(obj);
        } else {
            float obj4 = f;
            f2 = CustomRotationSettings.Def.clampImpl(obj, obj4);
        }

        return f2;

    }

    public static float valueImpl(Object instance, float time) {
        return valueOfImpl(((CustomRotationProfile)instance).curve, time);
    }

    public static float valueOfImpl(Object obj, float time) {
        Object obj2 = obj;
        float f = time;
        int i = ((List)obj).size();
        if (i == 0) {
            return 0.0F;
        }

        Object first = ((List)obj).getFirst();
        float t = ((CustomRotationProfile.Key)first).t;
        int i2 = time != t ? (!Float.isNaN(time) && !Float.isNaN(t) ? Float.compare(time, t) : 1) : 0;
        if (i2 <= 0) {
            Object first2 = ((List)obj).getFirst();
            return ((CustomRotationProfile.Key)first2).value;
        }

        Object last = ((List)obj).getLast();
        float t2 = ((CustomRotationProfile.Key)last).t;
        int i3 = time != t2 ? (!Float.isNaN(time) && !Float.isNaN(t2) ? Float.compare(time, t2) : -1) : 0;
        if (i3 >= 0) {
            Object last2 = ((List)obj).getLast();
            return ((CustomRotationProfile.Key)last2).value;
        }

        int obj3 = 0;

        while (true) {
            int obj4 = i - 2;
            if (obj3 >= obj4) {
                break;
            }

            int obj5 = obj3 + 1;
            Object obj6 = ((List)obj2).get(obj5);
            float t3 = ((CustomRotationProfile.Key)obj6).t;
            int i4 = f != t3 ? (!Float.isNaN(f) && !Float.isNaN(t3) ? Float.compare(f, t3) : -1) : 0;
            if (i4 <= 0) {
                break;
            }

            obj3++;
        }

        Object obj7 = ((List)obj2).get(obj3);
        CustomRotationProfile.Key key = (CustomRotationProfile.Key)obj7;
        int i5 = obj3 + 1;
        Object obj8 = ((List)obj2).get(i5);
        CustomRotationProfile.Key key2 = (CustomRotationProfile.Key)obj8;
        float t4 = key2.t;
        float t5 = key.t;
        float f2 = t4 - t5;
        int i6 = f2 != 1.0E-4F ? (!Float.isNaN(f2) && !Float.isNaN(1.0E-4F) ? Float.compare(f2, 1.0E-4F) : 1) : 0;
        if (i6 <= 0) {
            return key2.value;
        }

        float t6 = key.t;
        float f3 = (f - t6) / f2;
        float f4 = tangentImpl(obj2, obj3) * f2;
        int i7 = obj3 + 1;
        float f5 = tangentImpl(obj2, i7) * f2;
        float f6 = f3 * f3;
        float f7 = f6 * f3;
        float f8 = 2.0F * f7;
        float f9 = 3.0F * f6;
        float f10 = f8 - f9 + 1.0F;
        float f11 = key.value;
        float f12 = f10 * f11;
        float f13 = 2.0F * f6;
        float f14 = (f7 - f13 + f3) * f4;
        float f15 = f12 + f14;
        float f16 = -2.0F * f7;
        float f17 = 3.0F * f6;
        float f18 = f16 + f17;
        float f19 = key2.value;
        float f20 = f18 * f19;
        float f21 = f15 + f20;
        float f22 = (f7 - f6) * f5;
        float f23 = f21 + f22;
        float f24 = -15.0F;
        return clampImpl(f23, f24, 40.0F);
    }

    public static int choiceImpl(Object instance, Object id) {
        return Math.round(getImpl(instance, id));
    }

    public static boolean enabledImpl(Object instance, Object id) {
        float obj = getImpl(instance, id);
        int i = obj != 0.5F ? (!Float.isNaN(obj) && !Float.isNaN(0.5F) ? Float.compare(obj, 0.5F) : -1) : 0;
        return i >= 0;
    }

    public static Object pointsForImpl(Object instance, int pointSet) {
        List obj;
        if (pointSet == 1) {
            obj = ((CustomRotationProfile)instance).sidePoints;
        } else if (pointSet == 2) {
            obj = ((CustomRotationProfile)instance).backPoints;
        } else {
            obj = ((CustomRotationProfile)instance).points;
        }

        return obj;
    }

    public static Object effectivePointsImpl(Object instance, int pointSet) {
        Object pointsForResult = pointsForImpl(instance, pointSet);
        if (((List)pointsForResult).isEmpty()) {
            pointsForResult = ((CustomRotationProfile)instance).points;
        }

        return pointsForResult;
    }

    public static Object sanitizeImpl(Object instance) {
        Object obj = instance;
        if (((CustomRotationProfile)instance).name == null || ((CustomRotationProfile)instance).name.isBlank()) {
            ((CustomRotationProfile)instance).name = "Пресет";
        }

        if (((CustomRotationProfile)instance).name.length() > 32) {
            String name = ((CustomRotationProfile)instance).name.substring(0, 32);
            ((CustomRotationProfile)instance).name = name;
        }

        Object points = CustomRotationProfile.AimPoint.sanitizePointsImpl(((CustomRotationProfile)instance).points);
        ((CustomRotationProfile)instance).points = (List<CustomRotationProfile.AimPoint>)points;
        Object sidePoints = CustomRotationProfile.AimPoint.sanitizePointsImpl(((CustomRotationProfile)instance).sidePoints);
        ((CustomRotationProfile)instance).sidePoints = (List<CustomRotationProfile.AimPoint>)sidePoints;
        Object backPoints = CustomRotationProfile.AimPoint.sanitizePointsImpl(((CustomRotationProfile)instance).backPoints);
        ((CustomRotationProfile)instance).backPoints = (List<CustomRotationProfile.AimPoint>)backPoints;
        if (((CustomRotationProfile)instance).points.isEmpty()) {
            List points2 = ((CustomRotationProfile)instance).points;
            CustomRotationProfile.AimPoint aimPoint = new CustomRotationProfile.AimPoint(0.0F, 0.6F, 1.0F, 0.05F, true);
            points2.add(aimPoint);
        }

        if (((CustomRotationProfile)instance).curve == null) {
            ArrayList curve = new ArrayList();
            ((CustomRotationProfile)instance).curve = curve;
        }

        List curve2 = ((CustomRotationProfile)instance).curve;
        Predicate pred = invalidKeyPredicate();
        curve2.removeIf(pred);

        for (Object obj2 : ((CustomRotationProfile)instance).curve) {
            CustomRotationProfile.Key obj3 = (CustomRotationProfile.Key)obj2;
            float t2 = clampImpl(obj3.t, 0.0F, 12.0F);
            obj3.t = t2;
            float f = obj3.value;
            float f2 = -15.0F;
            float clampResult2 = clampImpl(f, f2, 40.0F);
            obj3.value = clampResult2;
        }

        List curve3 = ((CustomRotationProfile)instance).curve;
        Comparator comparator = Comparator.comparingDouble(keyTimeFunction());
        curve3.sort(comparator);

        while (((CustomRotationProfile)obj).curve.size() > 16) {
            List curve6 = ((CustomRotationProfile)obj).curve;
            int i = ((CustomRotationProfile)obj).curve.size() - 2;
            curve6.remove(i);
        }

        label78: {
            if (!((CustomRotationProfile)obj).curve.isEmpty()) {
                Object first = ((CustomRotationProfile)obj).curve.getFirst();
                float t = ((CustomRotationProfile.Key)first).t;
                int i2 = t != 0.0F ? (!Float.isNaN(t) && !Float.isNaN(0.0F) ? Float.compare(t, 0.0F) : -1) : 0;
                if (i2 <= 0) {
                    break label78;
                }
            }

            List curve4 = ((CustomRotationProfile)obj).curve;
            CustomRotationProfile.Key key = new CustomRotationProfile.Key(0.0F, 40.0F);
            curve4.addFirst(key);
        }

        if (((CustomRotationProfile)obj).curve.size() < 2) {
            List curve5 = ((CustomRotationProfile)obj).curve;
            CustomRotationProfile.Key key2 = new CustomRotationProfile.Key(12.0F, 0.0F);
            curve5.add(key2);
        }

        boolean finite = Float.isFinite(((CustomRotationProfile)obj).hitT);
        float hitT;
        if (finite) {
            hitT = clampImpl(((CustomRotationProfile)obj).hitT, 0.5F, 12.0F);
        } else {
            hitT = 6.0F;
        }

        ((CustomRotationProfile)obj).hitT = hitT;
        HashMap settings = new HashMap();
        if (((CustomRotationProfile)obj).settings != null) {
            for (Object obj4 : ((CustomRotationProfile)obj).settings.entrySet()) {
                Entry obj5 = (Entry)obj4;
                Object key3 = obj5.getKey();
                CustomRotationSettings.Def def;
                if (key3 == null) {
                    def = null;
                } else {
                    Object key4 = obj5.getKey();
                    def = CustomRotationSettings.find((String)key4);
                }

                if (def != null) {
                    Object obj6 = obj5.getValue();
                    if (obj6 != null) {
                        Object obj7 = CustomRotationSettings.Def.resolveObject441(def);
                        Object obj8 = obj5.getValue();
                        float f3 = (Float)obj8;
                        Float clampResult = CustomRotationSettings.Def.clampImpl(def, f3);
                        settings.put(obj7, clampResult);
                    }
                }
            }
        }

        ((CustomRotationProfile)obj).settings = settings;
        return obj;
    }

    public static void setImpl(Object instance, Object id, float f) {
        CustomRotationSettings.Def obj = CustomRotationSettings.find((String)id);
        if (obj != null) {
            Map settings = ((CustomRotationProfile)instance).settings;
            Float clampResult = CustomRotationSettings.Def.clampImpl(obj, f);
            settings.put(id, clampResult);
        }
    }

    public static float tangentImpl(Object curve, int index) {
        int obj = ((List)curve).size();
        if (obj < 2) {
            return 0.0F;
        }

        if (index == 0) {
            return CustomRotationProfile.Key.calcScalar8(curve, 0);
        }

        int obj2 = obj - 1;
        if (index == obj2) {
            int obj3 = obj - 2;
            return CustomRotationProfile.Key.calcScalar8(curve, obj3);
        }

        int obj4 = index - 1;
        float f = CustomRotationProfile.Key.calcScalar8(curve, obj4);
        float f2 = CustomRotationProfile.Key.calcScalar8(curve, index);
        float f3 = f * f2;
        int i = f3 != 0.0F ? (!Float.isNaN(f3) && !Float.isNaN(0.0F) ? Float.compare(f3, 0.0F) : 1) : 0;
        if (i <= 0) {
            return 0.0F;
        }

        float obj5 = (f + f2) / 2.0F;
        float f4 = Math.abs(obj5);
        float f5 = Math.abs(f);
        float f6 = 3.0F * f5;
        int i2 = f4 != f6 ? (!Float.isNaN(f4) && !Float.isNaN(f6) ? Float.compare(f4, f6) : -1) : 0;
        if (i2 > 0) {
            float obj6 = Math.signum(obj5) * 3.0F;
            float f7 = Math.abs(f);
            obj5 = obj6 * f7;
        }

        float obj7 = Math.abs(obj5);
        float f8 = Math.abs(f2);
        float f9 = 3.0F * f8;
        int i3 = obj7 != f9 ? (!Float.isNaN(obj7) && !Float.isNaN(f9) ? Float.compare(obj7, f9) : -1) : 0;
        if (i3 > 0) {
            float obj8 = Math.signum(obj5) * 3.0F;
            float f10 = Math.abs(f2);
            obj5 = obj8 * f10;
        }

        return obj5;
    }

    public static void addCurveKeysImpl(Object profile, Object timeValuePairs) {
        Object obj = profile;
        Object obj2 = timeValuePairs;
        int i = 0;

        while (true) {
            int obj3 = i + 1;
            int length = Array.getLength(obj2);
            if (obj3 >= length) {
                return;
            }

            List curve = ((CustomRotationProfile)obj).curve;
            float f = ((float[])obj2)[i];
            int i2 = i + 1;
            float f2 = ((float[])obj2)[i2];
            CustomRotationProfile.Key key = new CustomRotationProfile.Key(f, f2);
            curve.add(key);
            i += 2;
        }

    }

    public static boolean readValue274(CustomRotationProfile.Key key) {
        return lmb_sanitize_0(key);
    }

    public static double readValue275(CustomRotationProfile.Key key) {
        return lmb_sanitize_1(key);
    }

    public static final class AimPoint {
        public float u;
        public float v;
        public float weight;
        public float spread;
        public boolean holdAfterHit;

        public AimPoint(float u, float v, float weight, float spread, boolean holdAfterHit) {
            this.u = u;
            this.v = v;
            this.weight = weight;
            this.spread = spread;
            this.holdAfterHit = holdAfterHit;
        }

        public CustomRotationProfile.AimPoint copy() {
            return (CustomRotationProfile.AimPoint)copyImpl(this);
        }

        public static Object copyImpl(Object instance) {
            float u = ((CustomRotationProfile.AimPoint)instance).u;
            float v = ((CustomRotationProfile.AimPoint)instance).v;
            float weight = ((CustomRotationProfile.AimPoint)instance).weight;
            float spread = ((CustomRotationProfile.AimPoint)instance).spread;
            boolean holdAfterHit = ((CustomRotationProfile.AimPoint)instance).holdAfterHit;
            return new CustomRotationProfile.AimPoint(u, v, weight, spread, holdAfterHit);
        }

        public static Object sanitizePointsImpl(Object points) {
            ArrayList obj = new ArrayList();
            if (points == null) {
                return obj;
            }

            for (Object obj2 : (List)points) {
                CustomRotationProfile.AimPoint obj3 = (CustomRotationProfile.AimPoint)obj2;
                if (obj3 != null && Float.isFinite(obj3.u) && Float.isFinite(obj3.v) && Float.isFinite(obj3.weight) && Float.isFinite(obj3.spread)) {
                    if (obj.size() >= 8) {
                        break;
                    }

                    float u = obj3.u;
                    float f = -0.5F;
                    float u2 = CustomRotationProfile.clampImpl(u, f, 0.5F);
                    obj3.u = u2;
                    float v = CustomRotationProfile.clampImpl(obj3.v, 0.0F, 1.0F);
                    obj3.v = v;
                    float weight = CustomRotationProfile.clampImpl(obj3.weight, 0.01F, 1.0F);
                    obj3.weight = weight;
                    float spread = CustomRotationProfile.clampImpl(obj3.spread, 0.0F, 0.3F);
                    obj3.spread = spread;
                    obj.add(obj3);
                }
            }

            return obj;
        }

        public static float calcScalar78(Object obj, Object obj2) {
            float obj3 = RotationEditorScreen.calcScalar40(obj);
            float f = ((CustomRotationProfile.AimPoint)obj2).u * 0.6F * 230.0F;
            return obj3 + f;
        }

        public static float normalizedWeightImpl(Object points, Object point) {
            float obj = 0.0F;

            for (Object obj2 : (List)points) {
                float weight = ((CustomRotationProfile.AimPoint)obj2).weight;
                obj += weight;
            }

            int obj3 = obj != 0.0F ? (!Float.isNaN(obj) && !Float.isNaN(0.0F) ? Float.compare(obj, 0.0F) : 1) : 0;
            float f;
            if (obj3 <= 0) {
                f = 0.0F;
            } else {
                f = ((CustomRotationProfile.AimPoint)point).weight / obj;
            }

            return f;
        }
    }

    public static final class Key {
        public float t;
        public float value;

        public Key(float time, float value) {
            this.t = time;
            this.value = value;
        }

        public static float calcScalar8(Object obj, int i) {
            Object obj2 = ((List)obj).get(i);
            CustomRotationProfile.Key key = (CustomRotationProfile.Key)obj2;
            int i2 = i + 1;
            Object obj3 = ((List)obj).get(i2);
            CustomRotationProfile.Key key2 = (CustomRotationProfile.Key)obj3;
            float t = key2.t;
            float t2 = key.t;
            float f = t - t2;
            int i3 = f != 1.0E-4F ? (!Float.isNaN(f) && !Float.isNaN(1.0E-4F) ? Float.compare(f, 1.0E-4F) : 1) : 0;
            float f2;
            if (i3 <= 0) {
                f2 = 0.0F;
            } else {
                float obj4 = key2.value;
                float f3 = key.value;
                f2 = (obj4 - f3) / f;
            }

            return f2;
        }

        public static Object resolveObject467(Object obj, Object obj2, float f, float f2) {
            float obj3 = f;
            float f3 = f2;
            CustomRotationProfile.Key key = null;
            float f4 = 100.0F;

            for (Object obj4 : ((CustomRotationProfile)obj2).curve) {
                CustomRotationProfile.Key obj5 = (CustomRotationProfile.Key)obj4;
                float f5 = RotationEditorScreen.calcScalar89(obj5.t) - obj3;
                float f6 = RotationEditorScreen.calcScalar62(obj5.value) - f3;
                float f7 = f5 * f5;
                float f8 = f6 * f6;
                float f9 = f7 + f8;
                int i = f9 != f4 ? (!Float.isNaN(f9) && !Float.isNaN(f4) ? Float.compare(f9, f4) : 1) : 0;
                if (i <= 0) {
                    key = obj5;
                    f4 = f9;
                }
            }

            return key;
        }
    }

}
