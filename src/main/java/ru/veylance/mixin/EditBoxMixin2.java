package ru.veylance.mixin;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.IMEPreeditOverlay;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.veylance.client.ClientRuntimeAdapters;
import ru.veylance.client.util.ClientScreen2;

@Mixin(EditBox.class)
public abstract class EditBoxMixin2 extends AbstractWidget {
    @Unique
    private static final Identifier veylance$FIELD = Identifier.withDefaultNamespace("widget/text_field");
    @Unique
    private static final Identifier veylance$FIELD_FOCUSED = Identifier.withDefaultNamespace("widget/text_field_highlighted");
    @Shadow
    private String value;
    @Shadow
    private int cursorPos;
    @Shadow
    private int highlightPos;
    @Shadow
    private boolean isEditable;
    @Shadow
    private int textColor;
    @Shadow
    private int textColorUneditable;
    @Shadow
    private @Nullable Component hint;
    @Shadow
    private @Nullable String suggestion;
    @Shadow
    private long focusedTime;
    @Shadow
    private int textX;
    @Shadow
    private int textY;
    @Shadow
    private @Nullable IMEPreeditOverlay preeditOverlay;
    @Unique
    public float veylance$scroll;

    protected EditBoxMixin2(int i, int i2, int i3, int i4, Component component) {
        super(i, i2, i3, i4, component);
    }

    @Shadow
    public abstract boolean isVisible();

    @Shadow
    public abstract boolean isBordered();

    @Shadow
    public abstract int getInnerWidth();

    @Shadow
    public abstract boolean canConsumeInput();

    @Inject(method = "extractWidgetRenderState", at = @At("HEAD"), cancellable = true)
    private void h8d627(GuiGraphicsExtractor graphics, int i, int i2, float f, CallbackInfo ci) {
        ClientRuntimeAdapters.execStep992(this, graphics, i, i2, f, ci);
    }

    @Inject(method = "findClickedPositionInText", at = @At("HEAD"), cancellable = true)
    private void hc29d4(MouseButtonEvent mouseButtonEvent, CallbackInfoReturnable<Integer> cir) {
        if (ClientScreen2.active() || this.veylance$menuContext()) {
            float obj = (float)mouseButtonEvent.x() - this.textX + this.veylance$scroll;
            int i = 0;

            while (i < this.value.length()) {
                int obj2 = this.value.offsetByCodePoints(i, 1);
                if (obj < (ClientScreen2.width(this.value.substring(0, i)) + ClientScreen2.width(this.value.substring(0, obj2))) * 0.5F) {
                    break;
                }

                i = obj2;
            }

            cir.setReturnValue(i);
        }

    }

    @Unique
    private boolean veylance$menuContext() {
        return ClientRuntimeAdapters.evalCheck513(this);
    }
}
