package ru.veylance.client.module.combat.killaura;

import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import ru.veylance.client.util.RecordSupport;
import ru.veylance.client.util.Exceptions;

public final class CustomRotationSettings {
    public static final List GROUPS;
    private static final Object definitions;
    private static final Object byId;
    private static Object currentGroup = "";

    private CustomRotationSettings() {
    }

    public static List definitions() {
        return (List)(Collections.unmodifiableList((List)definitions));
        }

    public static CustomRotationSettings.Def find(String id) {
        return (CustomRotationSettings.Def)findImpl(id);
    }

    public static int count() {
        return countImpl();
    }

    public static int countImpl() {
        return ((List)definitions).size();
    }

    public static Object findImpl(Object id) {
        Object obj = ((Map)byId).get(id);
        return (CustomRotationSettings.Def)obj;
    }

    public static void addToggleImpl(Object id, Object label, Object hint, boolean defaultValue) {
        boolean obj = defaultValue;
        Object currentGroup2 = currentGroup;
        CustomRotationSettings.Kind toggle = CustomRotationSettings.Kind.TOGGLE;
        float f;
        if (obj) {
            f = 1.0F;
        } else {
            f = 0.0F;
        }

        registerImpl(
            new CustomRotationSettings.Def((String)id, (String)currentGroup2, (String)label, (String)hint, toggle, 0.0F, 1.0F, 1.0F, f, "", (String[])null)
        );
    }

    public static void addSliderImpl(Object id, Object label, Object hint, float minimum, float maximum, float step, float defaultValue, Object unit) {
        Object currentGroup2 = currentGroup;
        CustomRotationSettings.Kind slider = CustomRotationSettings.Kind.SLIDER;
        registerImpl(
            new CustomRotationSettings.Def(
                (String)id, (String)currentGroup2, (String)label, (String)hint, slider, minimum, maximum, step, defaultValue, (String)unit, (String[])null
            )
        );
    }

    public static void groupImpl(Object group) {
        currentGroup = group;
    }

    public static void addChoiceImpl(Object id, Object label, Object hint, int defaultIndex, Object options) {
        Object currentGroup2 = currentGroup;
        CustomRotationSettings.Kind choice = CustomRotationSettings.Kind.CHOICE;
        float f = Array.getLength(options) - 1;
        float f2 = defaultIndex;
        registerImpl(
            new CustomRotationSettings.Def(
                (String)id, (String)currentGroup2, (String)label, (String)hint, choice, 0.0F, f, 1.0F, f2, "", (String[])options
            )
        );

    }

    public static void registerImpl(Object definition) {
        ((List)definitions).add(definition);
        Object byId2 = byId;
        Object obj = CustomRotationSettings.Def.resolveObject441(definition);
        ((Map)byId2).put(obj, definition);
    }

    static {
        List groups = List.of("НАВЕДЕНИЕ", "СКОРОСТЬ", "ДЖИТТЕР", "ПЕРЕЛЁТ", "ПОСЛЕ УДАРА", "ОСОБЫЕ", "ТАЙМИНГИ", "СИНХРОНИЗАЦИЯ", "УСЛОВИЯ");
        GROUPS = groups;
        ArrayList definitions2 = new ArrayList();
        definitions = definitions2;
        LinkedHashMap linkedHashMap = new LinkedHashMap();
        byId = linkedHashMap;
        groupImpl("НАВЕДЕНИЕ");
        String[] strings = new String[]{"По весу", "По порядку", "Ближе к прицелу", "Случайно"};
        addChoiceImpl("pick", "Выбор точки", null, 0, strings);
        addSliderImpl("switchMs", "Менять точку каждые", "0 — не менять, пока не ударил", 0.0F, 3000.0F, 50.0F, 0.0F, "мс");
        addToggleImpl("predict", "Предсказывать движение", "Целиться туда, где цель будет", false);
        addSliderImpl("predictTicks", "Предсказание вперёд", null, 0.0F, 6.0F, 0.5F, 2.0F, "т");
        addToggleImpl("pingPredict", "Добавлять пинг к предсказанию", null, false);
        addSliderImpl("margin", "Отступ от края хитбокса", null, 0.0F, 0.15F, 0.01F, 0.02F, "бл");
        addToggleImpl("onlyVisible", "Только видимые точки", "За стеной берётся видимая точка набора", false);
        float f = -0.3F;
        addSliderImpl("headBias", "Сдвиг всех точек вверх", null, f, 0.3F, 0.01F, 0.0F, "");
        float f2 = -0.4F;
        addSliderImpl("sideBias", "Сдвиг всех точек вбок", null, f2, 0.4F, 0.01F, 0.0F, "");
        addSliderImpl("spreadScale", "Множитель разброса", null, 0.0F, 300.0F, 5.0F, 100.0F, "%");
        addSliderImpl("respread", "Новый разброс каждые", "0 — при выборе точки", 0.0F, 40.0F, 1.0F, 0.0F, "т");
        addSliderImpl("lostError", "Цель ушла, если дальше", "Тогда наведение начинается заново", 5.0F, 60.0F, 1.0F, 18.0F, "°");
        groupImpl("СКОРОСТЬ");
        addSliderImpl("timeScale", "Скорость кривой", "Как быстро проигрывается кривая", 25.0F, 300.0F, 5.0F, 100.0F, "%");
        addSliderImpl("timeRandom", "Разброс скорости кривой", null, 0.0F, 50.0F, 1.0F, 0.0F, "%");
        addSliderImpl("yawFactor", "Отставание по горизонтали", "Больше 100% — дальше от точки", 10.0F, 200.0F, 5.0F, 100.0F, "%");
        addSliderImpl("pitchFactor", "Отставание по вертикали", null, 10.0F, 200.0F, 5.0F, 100.0F, "%");
        addSliderImpl("maxYaw", "Макс. поворот по горизонтали", "0 — без ограничения", 0.0F, 180.0F, 1.0F, 0.0F, "°/т");
        addSliderImpl("maxPitch", "Макс. поворот по вертикали", "0 — без ограничения", 0.0F, 90.0F, 1.0F, 0.0F, "°/т");
        addSliderImpl("deadzone", "Мёртвая зона", "Мелкие шаги пропускаются", 0.0F, 5.0F, 0.1F, 0.0F, "°");
        addSliderImpl("snapClose", "Довести рывком, если ближе", null, 0.0F, 10.0F, 0.1F, 0.0F, "°");
        addSliderImpl("accel", "Ограничение ускорения", "0 — без ограничения", 0.0F, 60.0F, 1.0F, 0.0F, "°/т²");
        addToggleImpl("distanceSlow", "Медленнее на дистанции", "Дальше 3 блоков кривая растягивается", false);
        groupImpl("ДЖИТТЕР");
        addToggleImpl("jitter", "Джиттер", null, false);
        addSliderImpl("jitterYaw", "Амплитуда по горизонтали", null, 0.0F, 5.0F, 0.1F, 0.6F, "°");
        addSliderImpl("jitterPitch", "Амплитуда по вертикали", null, 0.0F, 5.0F, 0.1F, 0.4F, "°");
        addSliderImpl("jitterTicks", "Новая цель джиттера каждые", null, 1.0F, 20.0F, 1.0F, 3.0F, "т");
        String[] strings2 = new String[]{"Синус", "Шум", "Рывки"};
        addChoiceImpl("jitterShape", "Форма", null, 1, strings2);
        addSliderImpl("jitterSmooth", "Плавность", null, 0.0F, 100.0F, 5.0F, 50.0F, "%");
        addToggleImpl("jitterOnTarget", "Только когда навёлся", null, true);
        addSliderImpl("jitterHit", "Джиттер после удара", "Множитель на время после удара", 0.0F, 300.0F, 10.0F, 100.0F, "%");
        groupImpl("ПЕРЕЛЁТ");
        addToggleImpl("overshoot", "Случайный перелёт", "Сверх кривой, в момент удара", false);
        addSliderImpl("overshootChance", "Шанс перелёта", null, 0.0F, 100.0F, 1.0F, 35.0F, "%");
        addSliderImpl("overshootAmount", "Величина перелёта", null, 0.0F, 15.0F, 0.5F, 4.0F, "°");
        addSliderImpl("overshootTicks", "Возврат за", null, 1.0F, 10.0F, 1.0F, 3.0F, "т");
        String[] strings3 = new String[]{"Плавно", "Рывком"};
        addChoiceImpl("overshootReturn", "Возврат", null, 0, strings3);
        groupImpl("ПОСЛЕ УДАРА");
        String[] strings4 = new String[]{"По кривой", "Держать", "Отвернуться", "К камере"};
        addChoiceImpl("afterHit", "После удара", null, 0, strings4);
        String[] strings5 = new String[]{"Случайно", "Влево", "Вправо", "Вверх", "Вниз"};
        addChoiceImpl("awaySide", "Куда отворачиваться", null, 0, strings5);
        addSliderImpl("awayScale", "Сила отворота", "Множитель участка после удара", 0.0F, 300.0F, 5.0F, 100.0F, "%");
        addSliderImpl("awayTilt", "Наклон отворота", null, 0.0F, 45.0F, 1.0F, 15.0F, "°");
        addSliderImpl("awayFixed", "Угол «Отвернуться»", null, 0.0F, 60.0F, 1.0F, 15.0F, "°");
        addSliderImpl("afterHitDelay", "Пауза перед отворотом", null, 0.0F, 10.0F, 1.0F, 0.0F, "т");
        String[] strings6 = new String[]{"Как у точки", "Всегда", "Никогда"};
        addChoiceImpl("newPoint", "Новая точка после удара", null, 0, strings6);
        addToggleImpl("restartAfterHit", "Наводиться заново после удара", "Кривая с начала, от текущего взгляда", false);
        groupImpl("ОСОБЫЕ");
        addToggleImpl("spin", "Оборот 360°", "Иногда после удара", false);
        addSliderImpl("spinChance", "Шанс оборота", "На каждый удар", 0.0F, 100.0F, 1.0F, 12.0F, "%");
        addSliderImpl("spinTicks", "Длительность оборота", null, 4.0F, 30.0F, 1.0F, 10.0F, "т");
        String[] strings7 = new String[]{"Случайно", "Влево", "Вправо"};
        addChoiceImpl("spinDir", "Направление оборота", null, 0, strings7);
        addToggleImpl("lookDown", "Взгляд вниз", "Иногда после удара", false);
        addSliderImpl("lookDownChance", "Шанс взгляда вниз", null, 0.0F, 100.0F, 1.0F, 10.0F, "%");
        addSliderImpl("lookDownPitch", "Насколько вниз", null, 20.0F, 90.0F, 1.0F, 60.0F, "°");
        addSliderImpl("lookDownTicks", "Длительность взгляда вниз", null, 2.0F, 20.0F, 1.0F, 5.0F, "т");
        addToggleImpl("lookAside", "Взгляд в сторону", "Иногда после удара", false);
        addSliderImpl("lookAsideChance", "Шанс взгляда в сторону", null, 0.0F, 100.0F, 1.0F, 8.0F, "%");
        addSliderImpl("lookAsideAngle", "Насколько в сторону", null, 10.0F, 90.0F, 1.0F, 35.0F, "°");
        addSliderImpl("lookAsideTicks", "Длительность взгляда в сторону", null, 2.0F, 20.0F, 1.0F, 5.0F, "т");
        addToggleImpl("tremor", "Тремор", "Мелкая дрожь каждый тик", false);
        addSliderImpl("tremorAmount", "Сила тремора", null, 0.0F, 1.0F, 0.05F, 0.15F, "°");
        addToggleImpl("drift", "Дрейф", "Медленное плавание прицела", false);
        addSliderImpl("driftAmount", "Сила дрейфа", null, 0.0F, 3.0F, 0.1F, 0.8F, "°");
        addSliderImpl("driftSpeed", "Скорость дрейфа", null, 1.0F, 100.0F, 1.0F, 20.0F, "%");
        groupImpl("ТАЙМИНГИ");
        addSliderImpl("reaction", "Реакция на новую цель", "Тиков до начала наведения", 0.0F, 20.0F, 1.0F, 0.0F, "т");
        addSliderImpl("reactionRandom", "Разброс реакции", null, 0.0F, 10.0F, 1.0F, 0.0F, "т");
        addToggleImpl("waitCurve", "Бить только на отметке удара", "Иначе Aura бьёт, как только попала", true);
        addSliderImpl("hitWindow", "Окно удара", "0 — без ограничения; потом наведение заново", 0.0F, 20.0F, 1.0F, 0.0F, "т");
        addSliderImpl("firstHitDelay", "Первый удар не раньше", null, 0.0F, 20.0F, 1.0F, 0.0F, "т");
        addSliderImpl("killPause", "Пауза после убийства", null, 0.0F, 40.0F, 1.0F, 0.0F, "т");
        groupImpl("СИНХРОНИЗАЦИЯ");
        addToggleImpl("gcd", "Целые шаги мыши (GCD)", null, true);
        float f3 = -90.0F;
        float f4 = -90.0F;
        addSliderImpl("pitchUp", "Предел взгляда вверх", null, f3, 0.0F, 1.0F, f4, "°");
        addSliderImpl("pitchDown", "Предел взгляда вниз", null, 0.0F, 90.0F, 1.0F, 90.0F, "°");
        addToggleImpl("resetOnSwitch", "Сброс при смене цели", "Иначе кривая продолжается", true);
        addSliderImpl("keepClose", "Без реакции, если новая цель ближе", null, 0.0F, 30.0F, 1.0F, 0.0F, "°");
        groupImpl("УСЛОВИЯ");
        addSliderImpl("fov", "Поле зрения", "Цель дальше от прицела — не поворачивать", 10.0F, 360.0F, 5.0F, 360.0F, "°");
        addToggleImpl("onlyLmb", "Только с зажатой ЛКМ", null, false);
        addToggleImpl("onlyWeapon", "Только с оружием в руке", null, false);
        addToggleImpl("pauseEating", "Пауза во время еды", null, false);
        addToggleImpl("pauseScreen", "Пауза в открытом меню", null, false);
        addToggleImpl("pauseWater", "Пауза в воде", null, false);
        addToggleImpl("pauseElytra", "Пауза на элитрах", null, false);
    }

    public record Def(
        String id,
        String group,
        String label,
        String hint,
        CustomRotationSettings.Kind kind,
        float min,
        float max,
        float step,
        float def,
        String unit,
        String[] options
    ) {
        public float clamp(float value) {
            return clampImpl(this, value);
        }

        public String format(float value) {
            return (String)formatImpl(this, value);
        }

        @Override
        public final String toString() {
            Object instance = this;
            return (String)(recordToString((CustomRotationSettings.Def)instance));
                }

        @Override
        public final int hashCode() {
            Object instance = this;
            return recordHashCode((CustomRotationSettings.Def)instance);
                }

        @Override
        public final boolean equals(Object other) {
            return equalsImpl(this, other);
        }

        public String id() {
            return (String)resolveObject441(this);
        }

        public String group() {
            return (String)groupImpl(this);
        }

        public String label() {
            return (String)labelImpl(this);
        }

        public String hint() {
            return (String)hintImpl(this);
        }

        public CustomRotationSettings.Kind kind() {
            return (CustomRotationSettings.Kind)kindImpl(this);
        }

        public float min() {
            return minImpl(this);
        }

        public float max() {
            return maxImpl(this);
        }

        public float step() {
            return stepImpl(this);
        }

        public float def() {
            return defImpl(this);
        }

        public String unit() {
            return (String)unitImpl(this);
        }

        public String[] options() {
            return (String[])optionsImpl(this);
        }

        private static String recordToString(CustomRotationSettings.Def definition) {
            return RecordSupport.toString(
                definition,
                CustomRotationSettings.Def.class,
                "id;group;label;hint;kind;min;max;step;def;unit;options",
                "1:id\n1:group\n1:label\n1:hint\n1:kind\n1:min\n1:max\n1:step\n1:def\n1:unit\n1:options"
            );
        }

        private static int recordHashCode(CustomRotationSettings.Def definition) {
            return RecordSupport.hashCode(
                definition,
                CustomRotationSettings.Def.class,
                "id;group;label;hint;kind;min;max;step;def;unit;options",
                "1:id\n1:group\n1:label\n1:hint\n1:kind\n1:min\n1:max\n1:step\n1:def\n1:unit\n1:options"
            );
        }

        private static boolean recordEquals(CustomRotationSettings.Def definition, Object other) {
            return RecordSupport.equals(
                definition,
                other,
                CustomRotationSettings.Def.class,
                "id;group;label;hint;kind;min;max;step;def;unit;options",
                "1:id\n1:group\n1:label\n1:hint\n1:kind\n1:min\n1:max\n1:step\n1:def\n1:unit\n1:options"
            );
        }

        public static float clampImpl(Object instance, float value) {
            if (!Float.isFinite(value)) {
                return ((CustomRotationSettings.Def)instance).def;
            }

            CustomRotationSettings.Kind kind = ((CustomRotationSettings.Def)instance).kind;
            CustomRotationSettings.Kind toggle = CustomRotationSettings.Kind.TOGGLE;
            if (kind == toggle) {
                int obj = value != 0.5F ? (!Float.isNaN(value) && !Float.isNaN(0.5F) ? Float.compare(value, 0.5F) : -1) : 0;
                float f;
                if (obj >= 0) {
                    f = 1.0F;
                } else {
                    f = 0.0F;
                }

                return f;
            } else {
                CustomRotationSettings.Kind kind2 = ((CustomRotationSettings.Def)instance).kind;
                CustomRotationSettings.Kind choice = CustomRotationSettings.Kind.CHOICE;
                if (kind2 == choice) {
                    int obj2 = Array.getLength(((CustomRotationSettings.Def)instance).options) - 1;
                    int i = Math.round(value);
                    int i2 = Math.min(obj2, i);
                    return Math.max(0, i2);
                }

                float min = ((CustomRotationSettings.Def)instance).min;
                float f2 = Math.min(((CustomRotationSettings.Def)instance).max, value);
                float f3 = Math.max(min, f2);
                float step = ((CustomRotationSettings.Def)instance).step;
                int i3 = step != 0.0F ? (!Float.isNaN(step) && !Float.isNaN(0.0F) ? Float.compare(step, 0.0F) : -1) : 0;
                if (i3 > 0) {
                    float step2 = ((CustomRotationSettings.Def)instance).step;
                    float f4 = Math.round(f3 / step2);
                    float step3 = ((CustomRotationSettings.Def)instance).step;
                    f3 = f4 * step3;
                }

                return f3;
            }

        }

        public static float defImpl(Object instance) {
            return ((CustomRotationSettings.Def)instance).def;
        }

        public static boolean equalsImpl(Object instance, Object other) {
            return recordEquals((CustomRotationSettings.Def)instance, other);
        }

        public static Object formatImpl(Object instance, float value) {
            int obj = ((CustomRotationSettings.Def)instance).kind.ordinal();

            return switch (obj) {
                case 0 -> {
                    int obj2 = value != 0.5F ? (!Float.isNaN(value) && !Float.isNaN(0.5F) ? Float.compare(value, 0.5F) : -1) : 0;
                    if (obj2 >= 0) {
                        yield "вкл";
                    } else {
                        yield "выкл";
                    }
                }
                case 1 -> {
                    float clampResult = clampImpl(instance, value);
                    float step = ((CustomRotationSettings.Def)instance).step;
                    int i = step != 1.0F ? (!Float.isNaN(step) && !Float.isNaN(1.0F) ? Float.compare(step, 1.0F) : -1) : 0;
                    String str;
                    if (i >= 0) {
                        str = String.valueOf(Math.round(clampResult));
                    } else {
                        float step2 = ((CustomRotationSettings.Def)instance).step;
                        int i2 = step2 != 0.1F ? (!Float.isNaN(step2) && !Float.isNaN(0.1F) ? Float.compare(step2, 0.1F) : -1) : 0;
                        if (i2 >= 0) {
                            Locale root = Locale.ROOT;
                            Object[] args = new Object[1];
                            Float f = clampResult;
                            args[0] = f;
                            str = String.format(root, "%.1f", args);
                        } else {
                            Locale root2 = Locale.ROOT;
                            Object[] args2 = new Object[1];
                            Float f2 = clampResult;
                            args2[0] = f2;
                            str = String.format(root2, "%.2f", args2);
                        }
                    }

                    if (!((CustomRotationSettings.Def)instance).unit.isEmpty()) {
                        String unit = ((CustomRotationSettings.Def)instance).unit;
                        yield (str + " " + unit);
                    }

                    yield str;
                }
                case 2 -> {
                    String[] options = ((CustomRotationSettings.Def)instance).options;
                    int clampResult2 = (int)clampImpl(instance, value);
                    yield options[clampResult2];
                }
                default -> {
                    throw Exceptions.rethrow(new MatchException((String)null, (Throwable)null));
                }
            };

        }

        public static Object groupImpl(Object instance) {
            return ((CustomRotationSettings.Def)instance).group;
        }

        public static Object hintImpl(Object instance) {
            return ((CustomRotationSettings.Def)instance).hint;
        }

        public static Object resolveObject441(Object obj) {
            return ((CustomRotationSettings.Def)obj).id;
        }

        public static Object kindImpl(Object instance) {
            return ((CustomRotationSettings.Def)instance).kind;
        }

        public static Object labelImpl(Object instance) {
            return ((CustomRotationSettings.Def)instance).label;
        }

        public static float maxImpl(Object instance) {
            return ((CustomRotationSettings.Def)instance).max;
        }

        public static float minImpl(Object instance) {
            return ((CustomRotationSettings.Def)instance).min;
        }

        public static Object optionsImpl(Object instance) {
            return ((CustomRotationSettings.Def)instance).options;
        }

        public static float stepImpl(Object instance) {
            return ((CustomRotationSettings.Def)instance).step;
        }

        public static Object unitImpl(Object instance) {
            return ((CustomRotationSettings.Def)instance).unit;
        }
    }

    public enum Kind {
        TOGGLE,
        SLIDER,
        CHOICE;

        public static Object resolveObject294(Object obj) {
            Enum obj2 = Enum.valueOf(CustomRotationSettings.Kind.class, (String)obj);
            return (CustomRotationSettings.Kind)obj2;
        }

        public static Object resolveObject172() {
            return (CustomRotationSettings.Kind[])values().clone();
        }

        public static Object resolveObject205() {
            CustomRotationSettings.Kind[] obj = new CustomRotationSettings.Kind[3];
            CustomRotationSettings.Kind toggle = TOGGLE;
            obj[0] = toggle;
            CustomRotationSettings.Kind slider = SLIDER;
            obj[1] = slider;
            CustomRotationSettings.Kind choice = CHOICE;
            obj[2] = choice;
            return obj;
        }
    }
}
