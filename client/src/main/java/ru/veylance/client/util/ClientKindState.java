package ru.veylance.client.util;

public enum ClientKindState {
    IDLE,
    DOWNLOADING,
    DONE,
    FAILED;

    public static Object resolveObject109(Object obj) {
        Enum obj2 = Enum.valueOf(ClientKindState.class, (String)obj);
        return (ClientKindState)obj2;
    }

    public static Object resolveObject684() {
        return (ClientKindState[])values().clone();
    }

    public static Object resolveObject439() {
        ClientKindState[] obj = new ClientKindState[4];
        ClientKindState idle = IDLE;
        obj[0] = idle;
        ClientKindState downloading = DOWNLOADING;
        obj[1] = downloading;
        ClientKindState done = DONE;
        obj[2] = done;
        ClientKindState failed = FAILED;
        obj[3] = failed;
        return obj;
    }
}
