package ru.veylance.client.util;

import com.mojang.blaze3d.platform.NativeImage;
import java.util.function.Consumer;

public final class LambdaAdapterCallback2 implements Consumer {
    private final int capture0;
    private final float capture1;
    private final float capture2;
    private final float capture3;

    public LambdaAdapterCallback2(int i, float f, float f2, float f3) {
        this.capture0 = i;
        this.capture1 = f;
        this.capture2 = f2;
        this.capture3 = f3;
    }

    @Override
    public void accept(Object obj) {
        UiComponentSmooth.writeValue386(this.capture0, this.capture1, this.capture2, this.capture3, (NativeImage)obj);
    }
}
