package ru.veylance.client.util;

import com.mojang.blaze3d.platform.NativeImage;
import java.util.function.Consumer;

public final class LambdaAdapterCallback implements Consumer {
    private final float capture0;
    private final float capture1;
    private final float capture2;
    private final float capture3;
    private final float capture4;
    private final int capture5;

    public LambdaAdapterCallback(float f, float f2, float f3, float f4, float f5, int i) {
        this.capture0 = f;
        this.capture1 = f2;
        this.capture2 = f3;
        this.capture3 = f4;
        this.capture4 = f5;
        this.capture5 = i;
    }

    @Override
    public void accept(Object obj) {
        UiComponentSmooth.writeValue385(this.capture0, this.capture1, this.capture2, this.capture3, this.capture4, this.capture5, (NativeImage)obj);
    }
}
