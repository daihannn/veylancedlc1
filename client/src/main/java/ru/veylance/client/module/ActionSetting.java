package ru.veylance.client.module;
import ru.veylance.client.gui.LabelTranslations;

import java.util.Objects;
import java.util.function.Supplier;

public final class ActionSetting extends Setting<Boolean> {
    private final String icon;
    private final String description;
    private final String buttonLabel;
    private final Supplier buttonLabelSupplier;
    private final Runnable action;

    public ActionSetting(String str, String str2, String str3, String str4, Runnable task) {
        this(str, str2, str3, str4, "Открыть", task);
    }

    public ActionSetting(String str, String str2, String str3, String str4, String str5, Runnable task) {
        this(str, str2, str3, str4, str5, null, task);
    }

    public ActionSetting(String str, String str2, String str3, String str4, String str5, Supplier supplier, Runnable task) {
        super(str, str2, false);
        this.description = str3 == null ? "" : str3;
        this.icon = str4 == null ? "arrow" : str4;
        this.buttonLabel = str5 == null ? "Открыть" : str5;
        this.buttonLabelSupplier = supplier;
        this.action = Objects.requireNonNull(task);
    }

    public String getButtonLabel() {
        return this.buttonLabelSupplier != null ? (String)this.buttonLabelSupplier.get() : this.buttonLabel;
    }

    public String icon() {
        return this.icon;
    }

    public String getDescription() {
        return LabelTranslations.label(this.description);
    }

    public void execute() {
        this.action.run();
    }

    public void setValue(Boolean flag) {
    }

    @Override
    public void load(String str) {
    }
}
