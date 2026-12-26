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
float stage = floor(trailUv.y / 2.0);
float t = stage / 63.0;
vec2 p = vec2(trailUv.x, trailUv.y - stage * 2.0) * 2.0 - 1.0;
float r = length(p);
float width = mix(0.11, 0.2, t);
float d = (r - 0.62) / width;
float light = exp(-d * d) * (1.0 - aastep(0.88, 1.0, r));
vec3 rgb = mix(vertexColor.rgb, vec3(1.0), 0.25 * exp(-d * d * 4.0) * (1.0 - t));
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
