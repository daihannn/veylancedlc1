package ru.veylance.client.util;
import ru.veylance.client.module.visuals.AtmosphereModule;
import ru.veylance.client.module.visuals.FullBrightModule;
import ru.veylance.client.module.ModuleRegistry;
import ru.veylance.client.module.visuals.SkyShaderModule;

public final class GlobalRenderFlags {
    private static final int ATMOSPHERE_FLAG = Integer.MIN_VALUE;

    private GlobalRenderFlags() {
    }

    public static int current() {
        ModuleRegistry instance = ModuleRegistry.INSTANCE;
        FullBrightModule fullBrightModule = (FullBrightModule)instance.getByClass(FullBrightModule.class);
        SkyShaderModule skyShaderModule = (SkyShaderModule)instance.getByClass(SkyShaderModule.class);
        AtmosphereModule atmosphereModule = (AtmosphereModule)instance.getByClass(AtmosphereModule.class);
        return (fullBrightModule == null ? 0 : fullBrightModule.packTorchUniformBits())
            | (skyShaderModule == null ? 0 : skyShaderModule.computeIndex155())
            | (atmosphereModule != null && atmosphereModule.check299() ? Integer.MIN_VALUE : 0);
    }
}
