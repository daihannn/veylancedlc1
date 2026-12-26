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
vec2 p = trailUv * 2.0 - 1.0;
float r2 = dot(p, p);
float edge = 1.0 - aastep(0.55, 1.0, sqrt(r2));
float core = exp(-r2 * 46.0);
float glow = exp(-r2 * 7.0) * 0.5;
float bloom = 0.11 / (1.0 + r2 * 16.0);
vec2 a = abs(p);
float rays = (exp(-a.x * 34.0 - a.y * 4.2) + exp(-a.y * 34.0 - a.x * 4.2)) * 0.22;
float light = (core + glow + bloom + rays) * edge;
float white = clamp(core * 0.95 + rays * 0.6 + glow * 0.25, 0.0, 1.0);
vec4 color = vec4(mix(vertexColor.rgb, vec3(1.0), white), min(vertexColor.a * light, 1.0)) * ColorModulator;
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
