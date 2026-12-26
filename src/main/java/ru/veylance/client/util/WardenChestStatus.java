package ru.veylance.client.util;

public enum WardenChestStatus {
    unknown,
    waiting,
    ready,
    looted,
    unavailable;

    public static Object resolveObject261(Object obj) {
        Enum obj2 = Enum.valueOf(WardenChestStatus.class, (String)obj);
        return (WardenChestStatus)obj2;
    }

    public static Object resolveObject203() {
        return (WardenChestStatus[])values().clone();
    }

    public static Object resolveObject321() {
        WardenChestStatus[] obj = new WardenChestStatus[5];
        WardenChestStatus unknown2 = unknown;
        obj[0] = unknown2;
        WardenChestStatus waiting2 = waiting;
        obj[1] = waiting2;
        WardenChestStatus ready2 = ready;
        obj[2] = ready2;
        WardenChestStatus looted2 = looted;
        obj[3] = looted2;
        WardenChestStatus unavailable2 = unavailable;
        obj[4] = unavailable2;
        return obj;
    }
}
