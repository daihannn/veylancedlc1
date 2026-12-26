package ru.veylance.client.util;

import java.util.function.Supplier;

public final class LambdaAdapterCallback5 implements Supplier {
    public static final LambdaAdapterCallback5 INSTANCE = new LambdaAdapterCallback5();

    @Override
    public Object get() {
        return ClientSupportField.readValue914();
    }
}
