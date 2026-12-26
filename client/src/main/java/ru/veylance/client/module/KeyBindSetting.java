package ru.veylance.client.module;
import ru.veylance.client.gui.KeybindNames;


public final class KeyBindSetting extends Setting<Integer> {
    public KeyBindSetting(String id, String displayName) {
        this(id, displayName, -1);
    }

    public KeyBindSetting(String id, String displayName, int defaultKeyCode) {
        super(id, displayName, normalizeKey(defaultKeyCode));
    }

    public int getKeyCode() {
        return this.getValue();
    }

    public void setKeyCode(int i) {
        this.setValue(i);
    }

    public String getKeyName() {
        return KeybindNames.bind(this.getValue());
    }

    public void setValue(Integer i) {
        this.updateValue(normalizeKey(i == null ? this.getDefaultValue() : i));
    }

    @Override
    public void load(String str) {
        try {
            this.setValue(str == null ? this.getDefaultValue() : Integer.parseInt(str.strip()));
        } catch (NumberFormatException failure) {
            this.setValue(this.getDefaultValue());
        }

    }

    private static int normalizeKey(int i) {
        return KeybindNames.normalizeBind(i);
    }
}
