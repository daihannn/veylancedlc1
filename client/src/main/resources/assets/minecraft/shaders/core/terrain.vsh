#version 330
#extension GL_ARB_separate_shader_objects : require

#include <minecraft:fog.glsl>
#include <minecraft:globals.glsl>
#include <minecraft:veylance_torch.glsl>
#include <minecraft:veylance_chunkanim.glsl>
#include <minecraft:projection.glsl>
#include <minecraft:sample_lightmap.glsl>
#include <minecraft:terrainglobals.glsl>
#ifndef MULTIDRAW_TERRAIN
    #include <minecraft:chunksection.glsl>
#endif

layout(location = 0) in vec3 Position;
layout(location = 1) in vec4 Color;
layout(location = 2) in vec2 UV0;
layout(location = 3) in ivec2 UV2;
#ifdef MULTIDRAW_TERRAIN
layout(location = 4) in ivec3 ChunkPosition;
layout(location = 5) in float ChunkVisibility;
#endif

#ifndef OIT_ALPHA_ONLY
uniform sampler2D Sampler2;
#endif

layout(location = 0) out float sphericalVertexDistance;
layout(location = 1) out float cylindricalVertexDistance;
layout(location = 2) out vec4 vertexColor;
layout(location = 3) out vec2 texCoord0;
layout(location = 4) out float chunkVisibility;
#ifndef OIT_ALPHA_ONLY
layout(location = 5) out vec3 snowPosition;
layout(location = 6) out vec3 snowLighting;
layout(location = 7) flat out int snowSurface;
#endif

void main() {
    vec3 pos = Position + (ChunkPosition - CameraBlockPos) + CameraOffset;
    float visibility = ChunkVisibility;
    if (visibility >= 2.0) {
        float encoded = visibility - 2.0;
        int shape = int(encoded);
        vec3 sectionOrigin = vec3(ChunkPosition - CameraBlockPos) + CameraOffset;
        pos += veylance_chunk_offset(Position, sectionOrigin, shape, encoded - float(shape), visibility);
    }
    gl_Position = ProjMat * ModelViewMat * vec4(pos, 1.0);

    sphericalVertexDistance = fog_spherical_distance(pos);
    cylindricalVertexDistance = fog_cylindrical_distance(pos);
    #ifndef OIT_ALPHA_ONLY
    vec4 lighting = sample_lightmap(Sampler2, UV2 & ivec2(~1));
    vec3 torchLight = veylance_torch_light(sphericalVertexDistance);
    vertexColor = Color * vec4(veylance_apply_torch_light(lighting.rgb, torchLight), lighting.a);
    snowSurface = (UV2.y & 1) + 2 * (UV2.x & 1);
    snowPosition = vec3(Position.x + float(ChunkPosition.x & 255), Position.y, Position.z + float(ChunkPosition.z & 255));
    float shade = max(Color.r, max(Color.g, Color.b));
    snowLighting = veylance_apply_torch_light(lighting.rgb * mix(0.74, 1.0, shade), torchLight);
    #else
    vertexColor = Color;
    #endif
    texCoord0 = UV0;

    const float chunkFullyVisibleRange = 16.0;
    float dist = length(pos);
    chunkVisibility = mix(1.0, visibility, clamp((dist - chunkFullyVisibleRange) / chunkFullyVisibleRange, 0.0, 1.0));
}
