package ru.veylance.client.module;

public final class BooleanSetting extends Setting<Boolean> {
    public BooleanSetting(String id, String displayName, boolean defaultValue) {
        super(id, displayName, defaultValue);
    }

    public void setValue(Boolean flag) {
        this.updateValue(flag == null ? this.getDefaultValue() : flag);
    }

    public void toggle() {
        this.setValue(!this.getValue());
    }

    @Override
    public void load(String str) {
        if ("true".equalsIgnoreCase(str)) {
            this.setValue(true);
        } else if ("false".equalsIgnoreCase(str)) {
            this.setValue(false);
        } else {
            this.setValue(this.getDefaultValue());
        }
    }
}
