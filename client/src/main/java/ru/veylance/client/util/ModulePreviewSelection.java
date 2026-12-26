package ru.veylance.client.util;
import ru.veylance.client.module.ClientModule;

import java.util.Set;
import net.minecraft.client.Minecraft;

public final class ModulePreviewSelection {
    private static final Set HAND_PREVIEW_MODULE_IDS;
    private static volatile String selectedModuleId;

    private ModulePreviewSelection() {
    }

    public static void setSelectedModuleId(String moduleId) {
        selectedModuleId = moduleId;
    }

    public static String selectedModuleId() {
        return selectedModuleId;
    }

    public static boolean isHandPreviewModule(String moduleId) {
        return moduleId != null && HAND_PREVIEW_MODULE_IDS.contains(moduleId);
    }

    public static boolean isThirdPersonOrPreview() {
        return !Minecraft.getInstance().options.getCameraType().isFirstPerson() || ModulePreviewAnimator.INSTANCE.isCameraOutsidePlayer();
    }

    public static boolean isSelectedAndVisible(ClientModule module) {
        String selectedModuleId2 = selectedModuleId;
        return selectedModuleId2 != null && module != null && selectedModuleId2.equals(module.getId()) && ModulePreviewAnimator.INSTANCE.progress() > 0.3F;
    }

    static {
        Set handPreviewModuleIds = Set.of("shaderhand", "swinganimation", "viewmodel");
        HAND_PREVIEW_MODULE_IDS = handPreviewModuleIds;
    }
}
