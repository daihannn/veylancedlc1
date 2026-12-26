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
vec2 inset = min(trailUv, 1.0 - trailUv);
float edge = min(inset.x, inset.y);
float pixel = fwidth(edge);
float width = max(0.045, pixel * 1.5);
float line = 1.0 - smoothstep(width - pixel, width + pixel, edge);
float glow = exp(-edge * 11.0);
float corner = exp(-(inset.x + inset.y) * 13.0);
float sheen = exp(-pow((trailUv.x + trailUv.y - 0.72) * 3.6, 2.0));
float fill = 0.10 + 0.10 * sheen;
float light = clamp(fill + 0.42 * glow + 0.85 * line + 0.55 * corner, 0.0, 1.0);
vec3 rgb = mix(vertexColor.rgb, vec3(1.0), clamp(0.5 * line + 0.45 * corner + 0.12 * sheen, 0.0, 0.85));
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
