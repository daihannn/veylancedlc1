package ru.veylance.client.module;

import java.util.function.BooleanSupplier;

public final class StringSetting extends Setting<String> {
    private int maxLength = 16;

    public StringSetting(String id, String displayName, String defaultValue) {
        super(id, displayName, defaultValue);
        this.setVisibility(((BooleanSupplier)(() -> StringSetting.readValue897())));
    }

    public StringSetting setMaxLength(int i) {
        this.maxLength = Math.max(1, i);
        return this;
    }

    public int getMaxLength() {
        return this.maxLength;
    }

    public void setValue(String str) {
        this.updateValue(str == null ? this.getDefaultValue() : str);
    }

    @Override
    public void load(String str) {
        this.setValue(str);
    }

    private static boolean lmb_new_0() {
        return false;
    }

    public static boolean readValue897() {
        return lmb_new_0();
    }

}
