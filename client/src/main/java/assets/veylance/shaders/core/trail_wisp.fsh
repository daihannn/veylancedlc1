#version 330
#extension GL_ARB_separate_shader_objects : require
#include <minecraft:globals.glsl>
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
float hash(vec2 p) {
return fract(sin(dot(p, vec2(127.1, 311.7))) * 43758.5453);
}
float noise(vec2 p) {
vec2 cell = floor(p), f = fract(p);
f = f * f * (3.0 - 2.0 * f);
return mix(mix(hash(cell), hash(cell + vec2(1.0, 0.0)), f.x),
mix(hash(cell + vec2(0.0, 1.0)), hash(cell + vec2(1.0, 1.0)), f.x), f.y);
}
float fbm(vec2 p) {
return noise(p) * 0.55 + noise(p * 2.03 + vec2(1.7, 9.2)) * 0.3 + noise(p * 4.01 + vec2(8.3, 2.8)) * 0.15;
}
void main() {
float seed = floor(trailUv.x);
vec2 p = vec2((fract(trailUv.x) - 0.02) / 0.96, trailUv.y) * 2.0 - 1.0;
float angle = seed * 2.39996;
p = mat2(cos(angle), sin(angle), -sin(angle), cos(angle)) * p;
float phase = 6.2831853 * fract(GameTime * 240.0 + seed * 0.137);
vec2 churn = vec2(cos(phase), sin(phase)) * 0.35;
float n = fbm(p * 1.3 + vec2(seed * 0.731, seed * 0.413) + churn);
float shape = 1.0 - smoothstep(0.15, 1.0, length(p) + (n - 0.5) * 0.6);
float density = shape * shape * (0.45 + 0.75 * n);
vec4 color = vec4(vertexColor.rgb, vertexColor.a * min(1.0, density)) * ColorModulator;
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
