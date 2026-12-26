package ru.veylance.client.util;

public enum NavigationMoveKind {
    START(0.0F),
    WALK(4.6F),
    DIAGONAL(6.5F),
    ASCEND(9.0F),
    DESCEND(5.5F),
    FALL(6.0F),
    PARKOUR(12.0F),
    SWIM(11.0F);

    public final float cost;

    NavigationMoveKind(float f) {
        this.cost = f;
    }

    public static Object resolveObject644(Object obj) {
        Enum obj2 = Enum.valueOf(NavigationMoveKind.class, (String)obj);
        return (NavigationMoveKind)obj2;
    }

    public static Object resolveObject359() {
        return (NavigationMoveKind[])values().clone();
    }

    public static Object resolveObject568() {
        NavigationMoveKind[] obj = new NavigationMoveKind[8];
        NavigationMoveKind start = START;
        obj[0] = start;
        NavigationMoveKind walk = WALK;
        obj[1] = walk;
        NavigationMoveKind diagonal = DIAGONAL;
        obj[2] = diagonal;
        NavigationMoveKind ascend = ASCEND;
        obj[3] = ascend;
        NavigationMoveKind descend = DESCEND;
        obj[4] = descend;
        NavigationMoveKind fall = FALL;
        obj[5] = fall;
        NavigationMoveKind parkour = PARKOUR;
        obj[6] = parkour;
        NavigationMoveKind swim = SWIM;
        obj[7] = swim;
        return obj;
    }

    public static boolean evalCheck103(Object obj) {
        NavigationMoveKind walk = WALK;
        if (obj == walk) {
            return true;
        }

        NavigationMoveKind diagonal = DIAGONAL;
        if (obj == diagonal) {
            return true;
        }

        NavigationMoveKind start = START;
        return obj == start;
    }
}
