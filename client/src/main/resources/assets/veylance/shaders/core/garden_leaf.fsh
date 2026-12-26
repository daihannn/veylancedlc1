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
float rim = clamp(trailUv.y, 0.0, 1.0);
float edge = smoothstep(0.62, 1.0, rim);
float vein = exp(-rim * rim * 90.0) * 0.55 * (1.0 - smoothstep(0.75, 1.0, trailUv.x));
float tipFade = 1.0 - smoothstep(0.96, 1.0, trailUv.x) * 0.3;
float light = (0.07 + 0.93 * edge * edge + vein) * tipFade;
vec3 rgb = mix(vertexColor.rgb, vec3(1.0), edge * 0.55 + vein * 0.4);
vec4 color = vec4(rgb, vertexColor.a * light) * ColorModulator;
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
