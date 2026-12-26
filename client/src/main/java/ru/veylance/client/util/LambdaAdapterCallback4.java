package ru.veylance.client.util;

import java.util.function.Function;

public final class LambdaAdapterCallback4 implements Function {
    private final ItemHelperDonate capture0;

    public LambdaAdapterCallback4(ItemHelperDonate donate) {
        this.capture0 = donate;
    }

    @Override
    public Object apply(Object obj) {
        return ItemHelperDonate.readValue1206(this.capture0, (Integer)obj);
    }
}
