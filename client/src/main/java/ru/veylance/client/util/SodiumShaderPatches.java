package ru.veylance.client.util;
import ru.veylance.client.module.visuals.ChunkAnimationModule;
import ru.veylance.client.module.visuals.FullBrightModule;
import ru.veylance.client.module.ModuleRegistry;

import com.mojang.logging.LogUtils;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;

public final class SodiumShaderPatches {
    private static final Object LOGGER;
    private static final String GLOBALS_ANCHOR = "bool u_UseRGSS;";
    private static final String LIGHT_COLOR_ANCHOR = "v_Color = _vert_color * texture(u_LightTex, _vert_tex_light_coord);";
    private static final String TORCH_LIGHT_REPLACEMENT = "v_Color = _vert_color * texture(u_LightTex, _vert_tex_light_coord);\n    #ifdef VEYLANCE_BITS\n    float veylanceTorch = float((u_VeylanceBits >> 24) & 0x7F) / 127.0;\n    if (veylanceTorch > 0.0) {\n        float veylanceRadius = float((u_VeylanceBits >> 16) & 0xFF) * 0.25;\n        float veylanceFall = 1.0 - smoothstep(0.0, veylanceRadius, length(position));\n        vec3 veylanceLight = vec3(1.0, 0.88, 0.68) * (veylanceTorch * veylanceFall * veylanceFall);\n        v_Color.rgb = max(v_Color.rgb, _vert_color.rgb * veylanceLight) + v_Color.rgb * veylanceLight * 0.35;\n    }\n    #endif";
    private static final String CHUNK_VERTEX_INCLUDE = "#include <sodium:chunk_vertex.glsl>";
    private static final String CHUNK_POSITION_ANCHOR = "vec3 position = _vert_position + translation;";
    private static final String CHUNK_FADE_ANCHOR = "fadeFactor = (chunkFade < 0) ? 1.0 : fade;";
    private static final String CHUNK_POSITION_REPLACEMENT = "vec3 position = _vert_position + translation;\n#ifdef VEYLANCE_BITS\n    float veylanceChunkFade = 1.0;\n    int veylanceChunk = (u_VeylanceBits >> 1) & 0x7FFF;\n    if (veylanceChunk != 0) {\n        int veylanceBuilt = texelFetch(u_SectionTimeInfo, int((u_RegionID * 256u) + _draw_id)).r;\n        if (veylanceBuilt >= 0) {\n            float veylanceMillis = float((veylanceChunk >> 9) & 63) * 100.0;\n            float veylanceProgress = float(u_CurrentTime - veylanceBuilt) / max(veylanceMillis, 1.0);\n            if (veylanceProgress < 1.0) {\n                position += veylance_chunk_offset(_vert_position, translation, veylanceChunk & 511,\n                        veylanceProgress, veylanceChunkFade);\n            }\n        }\n    }\n#endif";
    private static final String CHUNK_FADE_REPLACEMENT = "fadeFactor = (chunkFade < 0) ? 1.0 : fade;\n#ifdef VEYLANCE_BITS\n    fadeFactor = min(fadeFactor, veylanceChunkFade);\n#endif";

    private SodiumShaderPatches() {
    }

    public static String patchSource(Identifier shaderId_arg, String source_arg) {
        Object shaderId = shaderId_arg;
        Object source = source_arg;
        String namespace = ((Identifier)shaderId).getNamespace();
        if (!"sodium".equals(namespace)) {
            return (String)(source);
        }

        String path = ((Identifier)shaderId).getPath();
        if (path.endsWith("include/globals.glsl")) {
            return (String)(!((String)source).contains("bool u_UseRGSS;")
                ? resolveObject380(shaderId, source, "FullBright torch and ChunkAnimation stay off")
                : ((((String)source).replace("bool u_UseRGSS;", "int u_VeylanceBits;")) + "\n#define VEYLANCE_BITS\n#define u_UseRGSS ((u_VeylanceBits & 1) != 0)\n"));
        }

        if (path.endsWith("blocks/block_layer_opaque.vsh")) {
            Object obj = source;
            if (((String)source).contains("v_Color = _vert_color * texture(u_LightTex, _vert_tex_light_coord);")) {
                obj = ((String)source)
                    .replace(
                        "v_Color = _vert_color * texture(u_LightTex, _vert_tex_light_coord);",
                        "v_Color = _vert_color * texture(u_LightTex, _vert_tex_light_coord);\n    #ifdef VEYLANCE_BITS\n    float veylanceTorch = float((u_VeylanceBits >> 24) & 0x7F) / 127.0;\n    if (veylanceTorch > 0.0) {\n        float veylanceRadius = float((u_VeylanceBits >> 16) & 0xFF) * 0.25;\n        float veylanceFall = 1.0 - smoothstep(0.0, veylanceRadius, length(position));\n        vec3 veylanceLight = vec3(1.0, 0.88, 0.68) * (veylanceTorch * veylanceFall * veylanceFall);\n        v_Color.rgb = max(v_Color.rgb, _vert_color.rgb * veylanceLight) + v_Color.rgb * veylanceLight * 0.35;\n    }\n    #endif"
                    );
            } else {
                resolveObject380(shaderId, source, "FullBright torch stays off");
            }

            if (((String)obj).contains("#include <sodium:chunk_vertex.glsl>")
                && ((String)obj).contains("vec3 position = _vert_position + translation;")
                && ((String)obj).contains("fadeFactor = (chunkFade < 0) ? 1.0 : fade;")) {
                return ((String)obj)
                    .replace("#include <sodium:chunk_vertex.glsl>", "#include <sodium:chunk_vertex.glsl>\n#include <minecraft:veylance_chunkanim.glsl>")
                    .replace(
                        "vec3 position = _vert_position + translation;",
                        "vec3 position = _vert_position + translation;\n#ifdef VEYLANCE_BITS\n    float veylanceChunkFade = 1.0;\n    int veylanceChunk = (u_VeylanceBits >> 1) & 0x7FFF;\n    if (veylanceChunk != 0) {\n        int veylanceBuilt = texelFetch(u_SectionTimeInfo, int((u_RegionID * 256u) + _draw_id)).r;\n        if (veylanceBuilt >= 0) {\n            float veylanceMillis = float((veylanceChunk >> 9) & 63) * 100.0;\n            float veylanceProgress = float(u_CurrentTime - veylanceBuilt) / max(veylanceMillis, 1.0);\n            if (veylanceProgress < 1.0) {\n                position += veylance_chunk_offset(_vert_position, translation, veylanceChunk & 511,\n                        veylanceProgress, veylanceChunkFade);\n            }\n        }\n    }\n#endif"
                    )
                    .replace(
                        "fadeFactor = (chunkFade < 0) ? 1.0 : fade;",
                        "fadeFactor = (chunkFade < 0) ? 1.0 : fade;\n#ifdef VEYLANCE_BITS\n    fadeFactor = min(fadeFactor, veylanceChunkFade);\n#endif"
                    );
            }

            resolveObject380(shaderId, source, "ChunkAnimation stays off");
            return (String)(obj);
        } else {
            return (String)(source);
        }
        }

    public static int packUniformBits(int originalBits) {
        ModuleRegistry instance = ModuleRegistry.INSTANCE;
        Class<FullBrightModule> clazz = FullBrightModule.class;
        FullBrightModule fullBrightModule = (FullBrightModule)instance.getByClass(clazz);
        ModuleRegistry instance2 = ModuleRegistry.INSTANCE;
        Class<ChunkAnimationModule> clazz2 = ChunkAnimationModule.class;
        ChunkAnimationModule chunkAnimationModule = (ChunkAnimationModule)instance2.getByClass(clazz2);
        int i = originalBits & 1;
        int i2;
        if (fullBrightModule == null) {
            i2 = 0;
        } else {
            i2 = fullBrightModule.packTorchUniformBits();
        }

        int obj = i | i2;
        int i3;
        if (chunkAnimationModule == null) {
            i3 = 0;
        } else {
            i3 = chunkAnimationModule.packAnimationUniformBits();
        }

        return obj | i3;
        }

    public static Object resolveObject380(Object obj, Object obj2, Object obj3) {
        ((Logger)LOGGER).warn("Veylance: unexpected Sodium shader {}, {} under Sodium", obj, obj3);
        return obj2;
    }

    static {
        Logger logger = LogUtils.getLogger();
        LOGGER = logger;
    }
}
