package ru.veylance.mixin;

import com.google.common.collect.ImmutableList;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.TabButton;
import net.minecraft.client.gui.components.tabs.MenuTabBar;
import net.minecraft.client.gui.components.tabs.Tab;
import net.minecraft.client.gui.components.tabs.TabManager;
import net.minecraft.client.gui.components.tabs.TabNavigationBar;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.veylance.client.ClientRuntimeAdapters;

@Mixin(MenuTabBar.class)
public abstract class MenuTabBarMixin extends TabNavigationBar {
    @Unique
    public float veylance$lineX = Float.NaN;
    @Unique
    public float veylance$lineW;
    @Unique
    public long veylance$last;

    protected MenuTabBarMixin(int i, int i2, int i3, int i4, TabManager tabManager, ImmutableList<TabButton> immutableList, ImmutableList<Tab> immutableList2) {
        super(i, i2, i3, i4, tabManager, immutableList, immutableList2);
    }

    @Inject(method = "extractWidgetRenderState", at = @At("HEAD"), cancellable = true)
    private void hfdd6f(GuiGraphicsExtractor graphics, int i, int i2, float f, CallbackInfo ci) {
        ClientRuntimeAdapters.execStep1012(this, graphics, i, i2, f, ci);
    }
}
