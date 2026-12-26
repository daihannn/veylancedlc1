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
float aastepw(float edge0, float edge1, float x, float px) {
float mid = 0.5 * (edge0 + edge1);
float halfWidth = max(0.5 * abs(edge1 - edge0), px);
return smoothstep(mid - halfWidth, mid + halfWidth, x);
}
float aastep(float edge0, float edge1, float x) { return aastepw(edge0, edge1, x, fwidth(x)); }
void main() {
vec2 uv = trailUv;
float edge = min(min(uv.x, uv.y), (1.0 - uv.x - uv.y) * 0.70710678);
float cover = aastep(-0.5 * fwidth(edge), 0.5 * fwidth(edge), edge);
if (cover <= 0.0) {
discard;
}
float rim = 1.0 - aastep(0.0, 0.085, edge);
float sheen = 1.0 - smoothstep(0.0, 0.16, abs(uv.x - uv.y * 0.55 - 0.22));
vec3 rgb = mix(vertexColor.rgb, vec3(1.0), clamp(0.5 * rim * rim + 0.45 * sheen, 0.0, 1.0));
vec4 color = vec4(rgb, vertexColor.a * cover * (0.3 + 0.7 * rim + 0.35 * sheen)) * ColorModulator;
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
