package ru.veylance.client.util;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class WardenChestState {
    public static final float ratio1292 = 4.0F;
    public static final float ratio1293 = 1.0F;
    public static final float ratio1294 = 45.0F;
    public static final float ratio1295 = 0.0F;
    private static final int count917 = 20;
    private static final Object LOGGER;
    private static final Object state428;
    private static final Object state429;
    private static long stamp300;
    private static long stamp301;
    public final MillisTimer openingTimer;
    public final MillisTimer millisTimer21;
    public WardenChestStatus status;
    public boolean enabled286;
    public String label384;
    public boolean enabled287;
    private Object state430;
    private boolean enabled288;
    private boolean hasOpeningTimestamp;
    private boolean enabled289;
    private boolean enabled290;
    private boolean enabled291;
    private int count918;
    private boolean enabled292;
    private long stamp302;
    private int openingCycle;
    private int count919;
    private int count920;
    private int count921;
    private long stamp303;
    private long stamp304;

    public WardenChestState() {
        this.openingTimer = new MillisTimer();
        this.millisTimer21 = new MillisTimer();
        this.status = WardenChestStatus.unknown;
        this.label384 = "";
        this.count919 = -1;
        this.count920 = -1;
    }

    public static void reset29() {
        ((List)state428).clear();
        ((List)state429).clear();
        stamp300 = 0L;
        stamp301 = 0L;
        }

    public static long computeKey13() {
        return stamp300;
        }

    public float secondsUntilOpening() {
        return secondsUntilOpeningImpl(this);
    }

    public boolean check176() {
        return runStep61(this);
    }

    public boolean check184() {
        return runStep140(this);
    }

    public void process221(boolean flag, String str, boolean flag2) {
        execStep414(this, flag, str, flag2);
    }

    public void process220() {
        execStep940(this);
    }

    public long openingTimestampMillis() {
        return openingTimestampMillisImpl(this);
    }

    public void restoreOpeningTimestamp(long timestampMillis) {
        restoreOpeningTimestampImpl(this, timestampMillis);
    }

    public boolean check182() {
        return runStep100(this);
    }

    public boolean check183() {
        return runStep81(this);
    }

    public boolean check177() {
        return runStep131(this);
    }

    public boolean check180() {
        return runStep221(this);
    }

    public boolean check178() {
        return runStep304(this);
    }

    public boolean check179() {
        return runStep289(this);
    }

    public boolean check185() {
        return runStep326(this);
    }

    public void process219() {
        execStep700(this);
    }

    public void observeTimerLabel(WardenTimerLabel label) {
        observeTimerLabelImpl(this, label);
    }

    public void process222() {
        execStep55(this);
    }

    public void process223() {
        Object obj = this;
        long l;
        boolean flag;
        label73: {
            l = System.currentTimeMillis();
            if (Long.compare(((WardenChestState)obj).stamp302, 0L) != 0 && Long.compare(stamp301, 0L) > 0) {
                long obj2 = ((WardenChestState)obj).stamp302;
                long l2 = stamp301;
                if (Long.compare(obj2 + l2, l) > 0) {
                    flag = true;
                    break label73;
                }
            }

            flag = false;
        }

        if (((WardenChestState)obj).enabled288) {
            boolean hasOpeningTimestamp = ((WardenChestState)obj).hasOpeningTimestamp;
            if (hasOpeningTimestamp && (flag || Long.compare(stamp300, 0L) > 0) && ((WardenChestState)obj).enabled286 && !runStep81(obj)) {
                long obj3 = ((WardenChestState)obj).stamp303 + 3000L;
                if (Long.compare(l, obj3) >= 0) {
                    long obj5;
                    if (flag) {
                        long obj4 = ((WardenChestState)obj).stamp302;
                        long l3 = stamp301;
                        obj5 = obj4 + l3;
                    } else {
                        obj5 = MillisTimer.timestampMillisImpl(((WardenChestState)obj).openingTimer);
                    }

                    long obj6 = ((WardenChestState)obj).stamp303;
                    long l4 = Math.max(l, obj6);
                    if (Long.compare(obj5, l4) <= 0 && Long.compare(stamp300, 0L) > 0) {
                        long obj7 = l4 - obj5;
                        long l5 = stamp300;
                        long l6 = obj7 / l5 + 1L;
                        long l7 = stamp300;
                        long l8 = l6 * l7;
                        obj5 += l8;
                    }

                    if (Long.compare(obj5, l4) <= 0) {
                        return;
                    }

                    Object logger = LOGGER;
                    Object[] args = new Object[3];
                    String str = ((WardenChestState)obj).label384;
                    args[0] = str;
                    Long l9 = (obj5 - l) / 1000L;
                    args[1] = l9;
                    Long l10 = stamp300 / 1000L;
                    args[2] = l10;
                    ((Logger)logger).info("Сундук {}: прогноз следующего открытия через {} с (цикл {} с)", args);
                    MillisTimer.setTimestampMillisImpl(((WardenChestState)obj).openingTimer, obj5);
                    ((WardenChestState)obj).stamp304 = 0L;
                    ((WardenChestState)obj).enabled288 = false;
                    ((WardenChestState)obj).enabled290 = true;
                    int openingCycle = ((WardenChestState)obj).openingCycle + 1;
                    ((WardenChestState)obj).openingCycle = openingCycle;
                    WardenChestStatus status = WardenChestStatus.waiting;
                    ((WardenChestState)obj).status = status;
                }
            }
        }

        if (runStep131(obj)) {
            float secondsUntilOpeningResult = secondsUntilOpeningImpl(obj);
            if (evalCheck171(obj)) {
                long obj8 = ((WardenChestState)obj).stamp304;
                ((WardenChestState)obj).stamp302 = obj8;
                execStep363(obj);
            } else {
                int obj9 = secondsUntilOpeningResult != 0.0F
                    ? (!Float.isNaN(secondsUntilOpeningResult) && !Float.isNaN(0.0F) ? Float.compare(secondsUntilOpeningResult, 0.0F) : 1)
                    : 0;
                WardenChestStatus status2;
                if (obj9 <= 0) {
                    status2 = WardenChestStatus.ready;
                } else {
                    status2 = WardenChestStatus.waiting;
                }

                ((WardenChestState)obj).status = status2;
            }
        }
        }

    public void process218() {
        execStep363(this);
    }

    public int openingCycle() {
        return openingCycleImpl(this);
    }

    public boolean check181(int i, boolean flag, boolean flag2) {
        return runStep53(this, i, flag, flag2);
    }

    public static boolean runStep61(Object obj) {
        return ((WardenChestState)obj).enabled292;
    }

    public static boolean runStep131(Object obj) {
        if (((WardenChestState)obj).enabled287) {
            return false;
        }

        if (((WardenChestState)obj).enabled292) {
            return false;
        }

        if (!((WardenChestState)obj).enabled286) {
            float secondsUntilOpeningResult = secondsUntilOpeningImpl(obj);
            int i = secondsUntilOpeningResult != 0.0F
                ? (!Float.isNaN(secondsUntilOpeningResult) && !Float.isNaN(0.0F) ? Float.compare(secondsUntilOpeningResult, 0.0F) : -1)
                : 0;
            if (i <= 0) {
                return false;
            }
        }

        if (((WardenChestState)obj).enabled288) {
            return false;
        }

        if (!runStep100(obj)) {
            return false;
        }

        WardenChestStatus status = ((WardenChestState)obj).status;
        WardenChestStatus waiting = WardenChestStatus.waiting;
        if (status == waiting) {
            return true;
        }

        WardenChestStatus status2 = ((WardenChestState)obj).status;
        WardenChestStatus ready = WardenChestStatus.ready;
        return status2 == ready;
    }

    public static int openingCycleImpl(Object instance) {
        return ((WardenChestState)instance).openingCycle;
    }

    public static boolean runStep304(Object obj) {
        if (!runStep289(obj)) {
            return false;
        }

        float secondsUntilOpeningResult = secondsUntilOpeningImpl(obj);
        int i = secondsUntilOpeningResult != 4.0F
            ? (!Float.isNaN(secondsUntilOpeningResult) && !Float.isNaN(4.0F) ? Float.compare(secondsUntilOpeningResult, 4.0F) : 1)
            : 0;
        return i < 0;
    }

    public static boolean runStep289(Object obj) {
        return runStep131(obj) && !evalCheck171(obj) && !runStep326(obj);
    }

    public static boolean runStep221(Object obj) {
        if (!runStep289(obj)) {
            return false;
        }

        if (((WardenChestState)obj).enabled289 && !MillisTimer.hasElapsedImpl(((WardenChestState)obj).millisTimer21, 250L)) {
            return false;
        }

        float secondsUntilOpeningResult = secondsUntilOpeningImpl(obj);
        float f = -0.0F;
        int i = secondsUntilOpeningResult != f
            ? (!Float.isNaN(secondsUntilOpeningResult) && !Float.isNaN(f) ? Float.compare(secondsUntilOpeningResult, f) : 1)
            : 0;
        return i <= 0;
    }

    public static void execStep363(Object obj) {
        if (!((WardenChestState)obj).enabled288) {
            Object logger = LOGGER;
            Object[] args = new Object[3];
            String str = ((WardenChestState)obj).label384;
            args[0] = str;
            long timestampMillisResult = MillisTimer.timestampMillisImpl(((WardenChestState)obj).openingTimer);
            long l = System.currentTimeMillis();
            Long l2 = (timestampMillisResult - l) / 1000L;
            args[1] = l2;
            int i = Long.compare(((WardenChestState)obj).stamp304, 0L);
            long l3;
            if (i == 0) {
                l3 = -1L;
            } else {
                long obj2 = ((WardenChestState)obj).stamp304;
                long l4 = System.currentTimeMillis();
                l3 = (obj2 - l4) / 1000L;
            }

            Long obj3 = l3;
            args[2] = obj3;
            ((Logger)logger).info("Сундук {}: исключён до нового цикла (до открытия {} с, закрытие через {} с)", args);
        }

        ((WardenChestState)obj).enabled289 = false;
        long l5 = ((WardenChestState)obj).stamp303;
        long timestampMillisResult2 = MillisTimer.timestampMillisImpl(((WardenChestState)obj).openingTimer);
        long l6 = ((WardenChestState)obj).stamp304;
        long l7 = Math.max(timestampMillisResult2, l6);
        long l8 = Math.max(l5, l7);
        ((WardenChestState)obj).stamp303 = l8;
        ((WardenChestState)obj).enabled288 = true;
        WardenChestStatus status = WardenChestStatus.unavailable;
        ((WardenChestState)obj).status = status;
    }

    public static boolean runStep53(Object obj, int i, boolean flag, boolean flag2) {
        boolean obj2 = flag;
        boolean flag3 = flag2;
        if (flag3 && Long.compare(((WardenChestState)obj).stamp302, 0L) == 0) {
            long obj3 = System.currentTimeMillis();
            ((WardenChestState)obj).stamp302 = obj3;
        }

        int openingCycle = ((WardenChestState)obj).openingCycle;
        if (i == openingCycle) {
            if (flag3) {
                ((WardenChestState)obj).enabled289 = false;
                ((WardenChestState)obj).count921 = 0;
                long l = ((WardenChestState)obj).stamp303;
                long timestampMillisResult = MillisTimer.timestampMillisImpl(((WardenChestState)obj).openingTimer);
                long l2 = ((WardenChestState)obj).stamp304;
                long l3 = Math.max(timestampMillisResult, l2);
                long l4 = Math.max(l, l3);
                ((WardenChestState)obj).stamp303 = l4;
                ((WardenChestState)obj).enabled288 = true;
                WardenChestStatus status = WardenChestStatus.looted;
                ((WardenChestState)obj).status = status;
            } else {
                int obj4 = ((WardenChestState)obj).count920;
                int openingCycle2 = ((WardenChestState)obj).openingCycle;
                if (obj4 != openingCycle2) {
                    int openingCycle3 = ((WardenChestState)obj).openingCycle;
                    ((WardenChestState)obj).count920 = openingCycle3;
                    ((WardenChestState)obj).count921 = 0;
                }

                int obj5 = ((WardenChestState)obj).count921 + 1;
                ((WardenChestState)obj).count921 = obj5;
                if (obj5 >= 2 || evalCheck171(obj)) {
                    ((WardenChestState)obj).enabled289 = false;
                    long l5 = ((WardenChestState)obj).stamp303;
                    long timestampMillisResult2 = MillisTimer.timestampMillisImpl(((WardenChestState)obj).openingTimer);
                    long l6 = ((WardenChestState)obj).stamp304;
                    long l7 = Math.max(timestampMillisResult2, l6);
                    long l8 = Math.max(l5, l7);
                    ((WardenChestState)obj).stamp303 = l8;
                    ((WardenChestState)obj).enabled288 = true;
                    WardenChestStatus status2 = WardenChestStatus.unavailable;
                    ((WardenChestState)obj).status = status2;
                }
            }
        }

        if (!obj2) {
            return false;
        }

        int obj6 = ((WardenChestState)obj).count919;
        if (i <= obj6) {
            return false;
        }

        ((WardenChestState)obj).count919 = i;
        return true;
    }

    public static boolean runStep100(Object obj) {
        return ((WardenChestState)obj).hasOpeningTimestamp;
    }

    public static void execStep700(Object obj) {
        if (((WardenChestState)obj).enabled286 && !((WardenChestState)obj).enabled287 && !runStep81(obj)) {
            if (((WardenChestState)obj).hasOpeningTimestamp && !((WardenChestState)obj).enabled288) {
                float secondsUntilOpeningResult = secondsUntilOpeningImpl(obj);
                int i = secondsUntilOpeningResult != 0.0F
                    ? (!Float.isNaN(secondsUntilOpeningResult) && !Float.isNaN(0.0F) ? Float.compare(secondsUntilOpeningResult, 0.0F) : -1)
                    : 0;
                if (i > 0) {
                    return;
                }
            }

            int obj2 = ((WardenChestState)obj).count918 + 1;
            ((WardenChestState)obj).count918 = obj2;
            if (obj2 >= 2) {
                ((WardenChestState)obj).count918 = 0;
                Object logger = LOGGER;
                String str = ((WardenChestState)obj).label384;
                ((Logger)logger).info("Сундук {}: дважды осмотрен без таймера, считаю готовым к луту", str);
                MillisTimer openingTimer = ((WardenChestState)obj).openingTimer;
                long l = System.currentTimeMillis();
                MillisTimer.setTimestampMillisImpl(openingTimer, l);
                ((WardenChestState)obj).hasOpeningTimestamp = true;
                ((WardenChestState)obj).enabled288 = false;
                ((WardenChestState)obj).enabled290 = false;
                ((WardenChestState)obj).stamp304 = 0L;
                ((WardenChestState)obj).stamp302 = 0L;
                int openingCycle = ((WardenChestState)obj).openingCycle + 1;
                ((WardenChestState)obj).openingCycle = openingCycle;
                WardenChestStatus status = WardenChestStatus.ready;
                ((WardenChestState)obj).status = status;
                return;
            }
        }
    }

    public static void execStep940(Object obj) {
        ((WardenChestState)obj).enabled286 = false;
        ((WardenChestState)obj).enabled287 = true;
    }

    public static void observeTimerLabelImpl(Object instance, Object label) {
        ((WardenChestState)instance).count918 = 0;
        MillisTimer.resetImpl(((WardenChestState)instance).millisTimer21);
        long l = System.currentTimeMillis();
        Object obj = ((WardenChestState)instance).state430;
        boolean equalsResult = WardenTimerLabel.equalsImpl(label, obj);
        boolean flag = !equalsResult;
        boolean flag2;
        if (((WardenChestState)instance).state430 != null && WardenTimerLabel.openedImpl(((WardenChestState)instance).state430)) {
            flag2 = true;
        } else {
            flag2 = false;
        }

        boolean obj2;
        boolean flag3;
        if (!((WardenChestState)instance).enabled288 && ((WardenChestState)instance).hasOpeningTimestamp && Long.compare(((WardenChestState)instance).stamp304, 0L) == 0) {
            obj2 = false;
            flag3 = false;
        } else {
            obj2 = true;
            flag3 = true;
        }

        ((WardenChestState)instance).state430 = label;
        if (WardenTimerLabel.openedImpl(label)) {
            ((WardenChestState)instance).enabled289 = false;
            if (((WardenChestState)instance).enabled288) {
                if (WardenTimerLabel.closing_secondsImpl(label) >= 0) {
                    long obj3 = ((WardenChestState)instance).stamp303;
                    long l2 = (WardenTimerLabel.closing_secondsImpl(label) + 1L) * 1000L;
                    long l3 = l + l2;
                    long l4 = Math.max(obj3, l3);
                    ((WardenChestState)instance).stamp303 = l4;
                }
            } else {
                if (!((WardenChestState)instance).hasOpeningTimestamp) {
                    int openingCycle = ((WardenChestState)instance).openingCycle + 1;
                    ((WardenChestState)instance).openingCycle = openingCycle;
                }

                if (flag && WardenTimerLabel.closing_secondsImpl(label) >= 0) {
                    long obj4 = (WardenTimerLabel.closing_secondsImpl(label) + 1L) * 1000L;
                    long l5 = l + obj4;
                    ((WardenChestState)instance).stamp304 = l5;
                }

                MillisTimer openingTimer = ((WardenChestState)instance).openingTimer;
                if (((WardenChestState)instance).hasOpeningTimestamp) {
                    l = Math.min(MillisTimer.timestampMillisImpl(((WardenChestState)instance).openingTimer), l);
                }

                MillisTimer.setTimestampMillisImpl(openingTimer, l);
                ((WardenChestState)instance).hasOpeningTimestamp = true;
                WardenChestStatus status = WardenChestStatus.ready;
                ((WardenChestState)instance).status = status;
            }
        } else if (WardenTimerLabel.secondsImpl(label) >= 0) {
            if (!((WardenChestState)instance).enabled288 && WardenTimerLabel.secondsImpl(label) > 20 && ((WardenChestState)instance).hasOpeningTimestamp) {
                float secondsUntilOpeningResult = secondsUntilOpeningImpl(instance);
                int i = secondsUntilOpeningResult != 0.0F
                    ? (!Float.isNaN(secondsUntilOpeningResult) && !Float.isNaN(0.0F) ? Float.compare(secondsUntilOpeningResult, 0.0F) : 1)
                    : 0;
                if (i <= 0) {
                    long obj5 = (WardenTimerLabel.secondsImpl(label) + 1L) * 1000L;
                    long l6 = l + obj5;
                    Object logger = LOGGER;
                    String str = ((WardenChestState)instance).label384;
                    Integer secondsResult = WardenTimerLabel.secondsImpl(label);
                    ((Logger)logger).info("Сундук {}: снова таймер {} с — уже залутан, жду следующего открытия", str, secondsResult);
                    MillisTimer.setTimestampMillisImpl(((WardenChestState)instance).openingTimer, l6);
                    ((WardenChestState)instance).enabled289 = true;
                    ((WardenChestState)instance).stamp304 = 0L;
                    ((WardenChestState)instance).stamp302 = 0L;
                    ((WardenChestState)instance).enabled290 = false;
                    int openingCycle2 = ((WardenChestState)instance).openingCycle + 1;
                    ((WardenChestState)instance).openingCycle = openingCycle2;
                    ((WardenChestState)instance).count921 = 0;
                    WardenChestStatus status2 = WardenChestStatus.waiting;
                    ((WardenChestState)instance).status = status2;
                    return;
                }
            }

            if (!flag) {
                if (!((WardenChestState)instance).enabled288) {
                    ((WardenChestState)instance).enabled289 = true;
                    if (WardenTimerLabel.secondsImpl(label) == 0) {
                        long timestampMillisResult = MillisTimer.timestampMillisImpl(((WardenChestState)instance).openingTimer);
                        long l7 = l + 50L;
                        if (Long.compare(timestampMillisResult, l7) < 0) {
                            MillisTimer openingTimer2 = ((WardenChestState)instance).openingTimer;
                            long l8 = l + 50L;
                            MillisTimer.setTimestampMillisImpl(openingTimer2, l8);
                        }
                    }
                }
            } else {
                long obj6 = (WardenTimerLabel.secondsImpl(label) + 1L) * 1000L;
                long l9 = l + obj6;
                if (!((WardenChestState)instance).enabled288 && Long.compare(((WardenChestState)instance).stamp304, 0L) != 0 && !flag2) {
                    long obj7 = ((WardenChestState)instance).stamp304 + 3000L;
                    if (Long.compare(l9, obj7) <= 0) {
                        return;
                    }
                }

                if (((WardenChestState)instance).enabled288) {
                    if (WardenTimerLabel.secondsImpl(label) == 0) {
                        return;
                    }

                    if (!flag2) {
                        long obj8 = ((WardenChestState)instance).stamp303 + 3000L;
                        if (Long.compare(l9, obj8) <= 0) {
                            return;
                        }
                    }
                }

                ((WardenChestState)instance).enabled289 = true;
                if (Long.compare(((WardenChestState)instance).stamp302, 0L) != 0) {
                    Object obj9 = state429;
                    long l10 = ((WardenChestState)instance).stamp302;
                    long l11 = l9 - l10;
                    long l12 = stamp301;
                    long l13 = calcNum44(obj9, l11, l12);
                    stamp301 = l13;
                } else if (((WardenChestState)instance).hasOpeningTimestamp && flag3 && !((WardenChestState)instance).enabled290) {
                    Object obj10 = state428;
                    long timestampMillisResult2 = MillisTimer.timestampMillisImpl(((WardenChestState)instance).openingTimer);
                    long l14 = l9 - timestampMillisResult2;
                    long l15 = stamp300;
                    long l16 = calcNum44(obj10, l14, l15);
                    stamp300 = l16;
                }

                label147: {
                    ((WardenChestState)instance).stamp302 = 0L;
                    if (!flag3) {
                        long timestampMillisResult3 = MillisTimer.timestampMillisImpl(((WardenChestState)instance).openingTimer);
                        if (Long.compare(Math.abs(l9 - timestampMillisResult3), 5000L) <= 0) {
                            break label147;
                        }
                    }

                    Object logger2 = LOGGER;
                    Object[] args = new Object[5];
                    String str2 = ((WardenChestState)instance).label384;
                    args[0] = str2;
                    Integer secondsResult2 = WardenTimerLabel.secondsImpl(label);
                    args[1] = secondsResult2;
                    boolean hasOpeningTimestamp = ((WardenChestState)instance).hasOpeningTimestamp;
                    long l17;
                    if (hasOpeningTimestamp) {
                        l17 = (MillisTimer.timestampMillisImpl(((WardenChestState)instance).openingTimer) - l) / 1000L;
                    } else {
                        l17 = -1L;
                    }

                    Long obj11 = l17;
                    args[2] = obj11;
                    Boolean flag4 = obj2;
                    args[3] = flag4;
                    Boolean flag5 = ((WardenChestState)instance).enabled290;
                    args[4] = flag5;
                    ((Logger)logger2).info("Сундук {}: таймер с таблички {} с (было {} с, новый цикл {}, прогноз {})", args);
                }

                ((WardenChestState)instance).enabled290 = false;
                MillisTimer.setTimestampMillisImpl(((WardenChestState)instance).openingTimer, l9);
                ((WardenChestState)instance).hasOpeningTimestamp = true;
                ((WardenChestState)instance).stamp304 = 0L;
                if (flag3) {
                    int openingCycle3 = ((WardenChestState)instance).openingCycle + 1;
                    ((WardenChestState)instance).openingCycle = openingCycle3;
                    ((WardenChestState)instance).count921 = 0;
                }

                ((WardenChestState)instance).enabled288 = false;
                WardenChestStatus status3 = WardenChestStatus.waiting;
                ((WardenChestState)instance).status = status3;
            }
        }
    }

    public static void execStep414(Object obj, boolean flag, Object obj2, boolean flag2) {
        boolean obj3 = flag;
        boolean flag3 = flag2;
        if (obj3) {
            ((WardenChestState)obj).enabled292 = false;
        } else if (flag3 && !((WardenChestState)obj).enabled292) {
            ((WardenChestState)obj).enabled292 = true;
            ((WardenChestState)obj).enabled286 = false;
            Object logger = LOGGER;
            String str = ((WardenChestState)obj).label384;
            ((Logger)logger).info("Сундук {}: вблизи на месте «{}», контейнера здесь нет", str, obj2);
        }

        boolean obj4 = ((WardenChestState)obj).enabled291;
        if (obj3 != obj4) {
            Object logger2 = LOGGER;
            Object[] args = new Object[3];
            String str2 = ((WardenChestState)obj).label384;
            args[0] = str2;
            args[1] = obj2;
            Boolean flag4 = ((WardenChestState)obj).enabled291;
            args[2] = flag4;
            ((Logger)logger2).info("Сундук {}: блок на месте теперь «{}» (был контейнером: {})", args);
            ((WardenChestState)obj).enabled291 = flag;
            if (obj3 && !((WardenChestState)obj).enabled287) {
                ((WardenChestState)obj).enabled286 = true;
            }
        }
    }

    public static void execStep55(Object obj) {
        if (((WardenChestState)obj).enabled289) {
            ((WardenChestState)obj).enabled289 = false;
            if (!((WardenChestState)obj).enabled288 && ((WardenChestState)obj).hasOpeningTimestamp) {
                float secondsUntilOpeningResult = secondsUntilOpeningImpl(obj);
                int i = secondsUntilOpeningResult != 1.2F
                    ? (!Float.isNaN(secondsUntilOpeningResult) && !Float.isNaN(1.2F) ? Float.compare(secondsUntilOpeningResult, 1.2F) : 1)
                    : 0;
                if (i <= 0) {
                    MillisTimer openingTimer = ((WardenChestState)obj).openingTimer;
                    long l = System.currentTimeMillis();
                    MillisTimer.setTimestampMillisImpl(openingTimer, l);
                    WardenChestStatus status = WardenChestStatus.ready;
                    ((WardenChestState)obj).status = status;
                }
            }
        }
    }

    public static long openingTimestampMillisImpl(Object instance) {
        return MillisTimer.timestampMillisImpl(((WardenChestState)instance).openingTimer);
    }

    public static boolean runStep81(Object obj) {
        return ((WardenChestState)obj).state430 != null && !MillisTimer.hasElapsedImpl(((WardenChestState)obj).millisTimer21, 3000L);
    }

    public static float secondsUntilOpeningImpl(Object instance) {
        return -MillisTimer.elapsedMillisCappedImpl(((WardenChestState)instance).openingTimer) / 1000.0F;
    }

    public static void restoreOpeningTimestampImpl(Object instance, long timestampMillis) {
        if (!((WardenChestState)instance).hasOpeningTimestamp) {
            MillisTimer.setTimestampMillisImpl(((WardenChestState)instance).openingTimer, timestampMillis);
            ((WardenChestState)instance).hasOpeningTimestamp = true;
            ((WardenChestState)instance).enabled286 = true;
            WardenChestStatus status = WardenChestStatus.waiting;
            ((WardenChestState)instance).status = status;
        }
    }

    public static boolean runStep140(Object obj) {
        if (!runStep131(obj)) {
            return false;
        }

        float secondsUntilOpeningResult = secondsUntilOpeningImpl(obj);
        int i = secondsUntilOpeningResult != 0.0F
            ? (!Float.isNaN(secondsUntilOpeningResult) && !Float.isNaN(0.0F) ? Float.compare(secondsUntilOpeningResult, 0.0F) : -1)
            : 0;
        return i > 0;
    }

    public static boolean runStep326(Object obj) {
        if (((WardenChestState)obj).state430 == null) {
            return false;
        }

        if (WardenTimerLabel.openedImpl(((WardenChestState)obj).state430)) {
            return false;
        }

        if (WardenTimerLabel.secondsImpl(((WardenChestState)obj).state430) <= 20) {
            return false;
        }

        if (MillisTimer.hasElapsedImpl(((WardenChestState)obj).millisTimer21, 1500L)) {
            return false;
        }

        float secondsUntilOpeningResult = secondsUntilOpeningImpl(obj);
        int i = secondsUntilOpeningResult != 0.0F
            ? (!Float.isNaN(secondsUntilOpeningResult) && !Float.isNaN(0.0F) ? Float.compare(secondsUntilOpeningResult, 0.0F) : 1)
            : 0;
        return i <= 0;
    }

    public static long calcNum44(Object obj, long l, long l2) {
        if (Long.compare(l, 30000L) >= 0 && Long.compare(l, 7200000L) <= 0) {
            if (((List)obj).size() == 9) {
                ((List)obj).removeFirst();
            }

            Long obj2 = l;
            ((List)obj).add(obj2);
            ArrayList list = new ArrayList((Collection)obj);
            list.sort((Comparator)null);
            int i = list.size() / 2;
            Object obj3 = list.get(i);
            return (Long)obj3;
        } else {
            return l2;
        }
    }

    public static boolean evalCheck171(Object obj) {
        if (Long.compare(((WardenChestState)obj).stamp304, 0L) == 0) {
            return false;
        }

        long obj2 = System.currentTimeMillis();
        long l = ((WardenChestState)obj).stamp304;
        return Long.compare(obj2, l) >= 0;
    }

    static {
        Logger logger = LoggerFactory.getLogger("veylance/auto-warden");
        LOGGER = logger;
        ArrayList arrayList = new ArrayList();
        state428 = arrayList;
        ArrayList arrayList2 = new ArrayList();
        state429 = arrayList2;
    }
}
