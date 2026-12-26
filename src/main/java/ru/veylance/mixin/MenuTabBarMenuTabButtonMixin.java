package ru.veylance.mixin;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.TabButton;
import net.minecraft.client.gui.components.tabs.Tab;
import net.minecraft.client.gui.components.tabs.TabManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.ClientRuntimeAdapters;

@Mixin(targets = "net.minecraft.client.gui.components.tabs.MenuTabBar$MenuTabButton")
public abstract class MenuTabBarMenuTabButtonMixin extends TabButton {
    @Unique
    public float veylance$hover;
    @Unique
    public float veylance$selected = -1.0F;
    @Unique
    public long veylance$last;

    protected MenuTabBarMenuTabButtonMixin(TabManager tabManager, Tab tab, int i, int i2) {
        super(tabManager, tab, i, i2);
    }

    @Inject(method = "extractWidgetRenderState", at = @At("HEAD"), cancellable = true)
    private void h79ec9(GuiGraphicsExtractor graphics, int i, int i2, float f, CallbackInfo ci) {
        ClientRuntimeAdapters.execStep982(this, graphics, i, i2, f, ci);
    }
}
