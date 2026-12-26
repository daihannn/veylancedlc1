package ru.veylance.client.util;
import ru.veylance.client.module.visuals.ViewModelModule$HandTransform;
import ru.veylance.client.module.ModuleRegistry;
import ru.veylance.client.module.SliderSetting;
import ru.veylance.client.module.visuals.ViewModelModule;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.world.entity.HumanoidArm;

public final class ViewModelDragController {
    private static HumanoidArm draggedArm;
    private static boolean dragDepth;
    private static double startMouseX;
    private static double startMouseY;
    private static int startPrimaryValue;
    private static int startYValue;

    private ViewModelDragController() {
    }

    private static double pixelsPerUnit(Minecraft minecraft) {
        return minecraft.getWindow().getScreenHeight() * 0.0099;
    }

    private static boolean chat(Minecraft minecraft) {
        return minecraft.gui.screen() instanceof ChatScreen && minecraft.player != null;
    }

    public static boolean beginDrag(Minecraft minecraft, double mouseX, double mouseY, boolean dragDepth) {
        if (!chat(minecraft)) {
            return false;
        }

        HumanoidArm draggedArm2 = ChatHandPicker.hovered(minecraft, mouseX, mouseY);
        if (draggedArm2 == null) {
            return false;
        }

        ViewModelModule obj = enabledModule();
        if (obj == null) {
            return false;
        }

        ViewModelModule$HandTransform obj2 = obj.get(draggedArm2);
        draggedArm = draggedArm2;
        dragDepth = dragDepth;
        startPrimaryValue = dragDepth ? obj2.z().getValue() : obj2.x().getValue();
        startYValue = obj2.y().getValue();
        startMouseX = minecraft.mouseHandler.xpos();
        startMouseY = minecraft.mouseHandler.ypos();
        return true;
    }

    public static void release() {
        if (draggedArm != null) {
            draggedArm = null;
            ModuleRegistry.INSTANCE.save();
        }
    }

    public static void updateDrag(Minecraft minecraft) {
        if (draggedArm != null) {
            if (!chat(minecraft)) {
                release();
            } else {
                ViewModelModule viewModelModule = (ViewModelModule)ModuleRegistry.INSTANCE.getByClass(ViewModelModule.class);
                if (viewModelModule != null) {
                    double obj = pixelsPerUnit(minecraft);
                    double d = minecraft.mouseHandler.xpos() - startMouseX;
                    double d2 = minecraft.mouseHandler.ypos() - startMouseY;
                    ViewModelModule$HandTransform handTransform = viewModelModule.get(draggedArm);
                    if (dragDepth) {
                        handTransform.z().setValue((int)Math.round(startPrimaryValue + d2 / obj));
                    } else {
                        int obj2 = draggedArm == HumanoidArm.RIGHT ? 1 : -1;
                        handTransform.x().setValue((int)Math.round(startPrimaryValue + obj2 * d / obj));
                        handTransform.y().setValue((int)Math.round(startYValue - d2 / obj));
                    }
                }
            }
        }
    }

    public static boolean scroll(Minecraft minecraft, double mouseX, double mouseY, double scrollY) {
        if (chat(minecraft) && scrollY != 0.0) {
            HumanoidArm obj = ChatHandPicker.hovered(minecraft, mouseX, mouseY);
            if (obj == null) {
                return false;
            }

            ViewModelModule obj2 = enabledModule();
            if (obj2 == null) {
                return false;
            }

            SliderSetting obj3 = obj2.get(obj).z();
            obj3.setValue(obj3.getValue() + (scrollY > 0.0 ? -4 : 4));
            ModuleRegistry.INSTANCE.save();
            return true;
        } else {
            return false;
        }
    }

    private static ViewModelModule enabledModule() {
        ViewModelModule viewModelModule = (ViewModelModule)ModuleRegistry.INSTANCE.getByClass(ViewModelModule.class);
        if (viewModelModule != null && !viewModelModule.isEnabled()) {
            viewModelModule.setEnabled(true);
        }

        return viewModelModule;
    }
}
