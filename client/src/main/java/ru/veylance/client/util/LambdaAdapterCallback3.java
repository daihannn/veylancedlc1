package ru.veylance.client.util;

import java.util.function.Supplier;

public final class LambdaAdapterCallback3 implements Supplier {
    public static final LambdaAdapterCallback3 INSTANCE = new LambdaAdapterCallback3();

    @Override
    public Object get() {
        return UiComponentSmooth.readValue525();
    }
}
