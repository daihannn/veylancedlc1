#version 330
#extension GL_ARB_separate_shader_objects : require

#include <minecraft:fog.glsl>
#include <minecraft:dynamictransforms.glsl>
#include <minecraft:projection.glsl>
#include <minecraft:sample_lightmap.glsl>

#ifndef OIT_ALPHA_ONLY
#include <minecraft:veylance_torch.glsl>
#endif

layout(location = 0) in vec3 Position;
layout(location = 1) in vec4 Color;
layout(location = 2) in vec2 UV0;
layout(location = 3) in ivec2 UV2;

#ifndef OIT_ALPHA_ONLY
uniform sampler2D Sampler2;
#endif

layout(location = 0) out float sphericalVertexDistance;
layout(location = 1) out float cylindricalVertexDistance;
layout(location = 2) out vec4 vertexColor;
layout(location = 3) out vec2 texCoord0;

void main() {
    vec3 pos = Position + ModelOffset;
    gl_Position = ProjMat * ModelViewMat * vec4(pos, 1.0);

    sphericalVertexDistance = fog_spherical_distance(pos);
    cylindricalVertexDistance = fog_cylindrical_distance(pos);
    #ifndef OIT_ALPHA_ONLY
    vec4 lighting = sample_lightmap(Sampler2, UV2);
    // Veylance FullBright "Torch": blocks held in hand / rendered as entities glow too (not GUI blocks)
    if (ProjMat[2].w != 0.0) {
        lighting.rgb = veylance_apply_torch_light(lighting.rgb, veylance_torch_light(sphericalVertexDistance));
    }
    vertexColor = Color * lighting;
    #else
    vertexColor = Color;
    #endif
    texCoord0 = UV0;
}
