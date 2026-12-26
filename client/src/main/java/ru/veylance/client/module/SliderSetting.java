package ru.veylance.client.module;
import ru.veylance.client.gui.LabelTranslations;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

public final class SliderSetting extends Setting<Integer> {
    private final int min;
    private final int max;
    private final int step;
    private final String unit;
    private final int divisor;
    private final String formattedMax;

    public SliderSetting(String id, String displayName, int min, int max, int step, int defaultValue) {
        this(id, displayName, min, max, step, defaultValue, "ms");
    }

    public SliderSetting(String id, String displayName, int min, int max, int step, int defaultValue, String unit) {
        this(id, displayName, min, max, step, defaultValue, unit, 1);
    }

    public SliderSetting(String id, String displayName, int min, int max, int step, int defaultValue, String unit, int divisor) {
        super(id, displayName, defaultValue);
        if (min < max
            && step > 0
            && divisor > 0
            && defaultValue >= min
            && defaultValue <= max
            && ((long)defaultValue - min) % step == 0L
            && ((long)max - min) % step == 0L) {
            this.min = min;
            this.max = max;
            this.step = step;
            this.unit = Objects.requireNonNull(unit);
            this.divisor = divisor;
            this.formattedMax = this.format(max);
        } else {
            throw new IllegalArgumentException("Invalid slider range or default: " + id);
        }
    }

    public int getMin() {
        return this.min;
    }

    public int getMax() {
        return this.max;
    }

    public int getStep() {
        return this.step;
    }

    public String getUnit() {
        return this.unit;
    }

    public String getLocalizedUnit() {
        return LabelTranslations.resolveLabel37(this.unit);
    }

    public int getDivisor() {
        return this.divisor;
    }

    public String getFormattedValue() {
        return this.format(this.getValue());
    }

    public String getValueRangeText() {
        return this.getFormattedValue() + "/" + this.formattedMax;
    }

    public String getWidthTemplate() {
        String formattedMax = this.formattedMax;
        if (this.divisor > 1 && !formattedMax.contains(".")) {
            formattedMax = formattedMax + ".0";
        }

        formattedMax = formattedMax.replaceAll("[0-9]", "0");
        return this.min < 0 ? "-" + formattedMax : formattedMax;
    }

    private String format(int i) {
        return BigDecimal.valueOf(i).divide(BigDecimal.valueOf(this.divisor), 3, RoundingMode.HALF_UP).stripTrailingZeros().toPlainString();
    }

    public float getNormalizedValue() {
        return ((float)this.getValue().intValue() - this.min) / ((float)this.max - this.min);
    }

    public void setValue(Integer i) {
        int obj = Math.max(this.min, Math.min(this.max, i == null ? this.getDefaultValue() : i));
        long l = this.min + Math.round(((double)obj - this.min) / this.step) * this.step;
        this.updateValue((int)Math.max(this.min, Math.min(this.max, l)));
    }

    public void setNormalizedValue(float f) {
        if (Float.isFinite(f)) {
            float obj = Math.max(0.0F, Math.min(1.0F, f));
            this.setValue(Math.round(this.min + obj * ((float)this.max - this.min)));
        }
    }

    @Override
    public void load(String str) {
        try {
            this.setValue(str == null ? this.getDefaultValue() : Integer.parseInt(str.strip()));
        } catch (NumberFormatException failure) {
            this.setValue(this.getDefaultValue());
        }

    }
}
