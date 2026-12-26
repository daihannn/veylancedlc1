#version 330
#extension GL_ARB_separate_shader_objects : require
#include <minecraft:fog.glsl>
#include <minecraft:dynamictransforms.glsl>
#include <minecraft:oit.glsl>
layout(location = 0) in float sphericalVertexDistance;
layout(location = 1) in float cylindricalVertexDistance;
layout(location = 2) in vec4 vertexColor;
layout(location = 3) in vec2 trailUv;
#ifndef OIT_ALPHA_ONLY
layout(location = 0) out vec4 fragColor;
#endif
void main() {
float along = trailUv.x;
float across = trailUv.y * 2.0 - 1.0;
float width = mix(1.0, 0.25, along);
float d = abs(across) / max(width, 0.001);
float shape = 1.0 - smoothstep(0.55, 1.0, d);
float fade = pow(1.0 - along, 1.6) * smoothstep(0.0, 0.06, along + 0.02);
float core = exp(-d * d * 6.0);
vec3 rgb = mix(vertexColor.rgb * 0.82, vec3(1.0), core * 0.55 * (1.0 - along));
vec4 color = vec4(rgb, vertexColor.a * shape * fade * (0.55 + 0.45 * core)) * ColorModulator;
if (color.a < 0.003) {
discard;
}
color.a *= 1.0 - total_fog_value(sphericalVertexDistance, cylindricalVertexDistance, FogEnvironmentalStart,
FogEnvironmentalEnd, FogRenderDistanceStart, FogRenderDistanceEnd);
#ifdef OIT_ALPHA_ONLY
executeAlphaOnlyPhase(gl_FragCoord.z, color.a);
#else
#ifdef OIT_ACCUMULATE
fragColor = sampleColorForAccumulation(color);
#else
fragColor = color;
#endif
#endif
}
