package ru.veylance.client.module;

import java.util.Locale;

public final class ColorSetting extends Setting<Integer> {
    public ColorSetting(String id, String displayName, int defaultValue) {
        super(id, displayName, defaultValue & 16777215);
    }

    public void setValue(Integer i) {
        this.updateValue(i == null ? this.getDefaultValue() : i & 16777215);
    }

    @Override
    public String serialize() {
        return String.format(Locale.ROOT, "%06X", this.getValue());
    }

    @Override
    public void load(String str) {
        if (str == null) {
            this.setValue(this.getDefaultValue());
        } else {
            String obj = str.strip();
            if (obj.startsWith("#")) {
                obj = obj.substring(1);
            }

            try {
                this.setValue(Integer.parseUnsignedInt(obj, 16));
            } catch (NumberFormatException failure) {
                this.setValue(this.getDefaultValue());
            }
        }

    }
}
