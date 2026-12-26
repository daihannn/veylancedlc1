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
float across = abs(trailUv.y * 2.0 - 1.0);
float tube = 1.0 - aastep(0.38, 0.6, across);
float core = 1.0 - aastep(0.0, 0.26, across);
float glow = exp(-across * across * 3.5) * (1.0 - across);
float pulse = 0.5 + 0.5 * cos(6.2831853 * fract(trailUv.x));
vec3 rgb = vertexColor.rgb;
float alpha = max(tube * (0.82 + 0.18 * pulse), glow * 0.5);
vec4 color = vec4(rgb, vertexColor.a * alpha) * ColorModulator;
if (color.a < 0.004) {
discard;
}
#ifdef OIT_ALPHA_ONLY
executeAlphaOnlyPhase(gl_FragCoord.z, color.a);
#else
#ifdef OIT_ACCUMULATE
color = sampleColorForAccumulation(color);
vec4 fogColor = vec4(FogColor.rgb * color.a, FogColor.a);
#else
vec4 fogColor = FogColor;
#endif
fragColor = apply_fog(color, sphericalVertexDistance, cylindricalVertexDistance, FogEnvironmentalStart,
FogEnvironmentalEnd, FogRenderDistanceStart, FogRenderDistanceEnd, fogColor);
#endif
}
