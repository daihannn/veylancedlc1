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
float hash(vec2 p) {
return fract(sin(dot(p, vec2(127.1, 311.7))) * 43758.5453);
}
float blocks(float x, float row, float stage) {
if (x < 0.0 || x > 1.0) return 0.0;
float scale = 5.0 + floor(hash(vec2(row, stage + 7.0)) * 9.0);
float segment = floor(x * scale + hash(vec2(row, stage + 3.0)) * scale);
return step(0.48, hash(vec2(segment, row * 1.7 + stage * 13.0)));
}
void main() {
float stage = floor(trailUv.y / 2.0);
vec2 uv = vec2(trailUv.x, trailUv.y - stage * 2.0);
vec2 p = uv * 2.0 - 1.0;
float strength = clamp(vertexColor.a, 0.0, 1.0);
float frame = (1.0 - smoothstep(0.55, 1.0, abs(p.x))) * (1.0 - smoothstep(0.4, 1.0, abs(p.y)));
float rows = 14.0;
float row = floor(uv.y * rows);
float rowOn = step(1.0 - (0.25 + 0.5 * strength), hash(vec2(row, stage)));
float shift = (hash(vec2(row, stage + 17.0)) - 0.5) * 0.45 * strength;
float x = uv.x + shift;
float split = 0.02 + 0.05 * strength;
float red = blocks(x - split, row, stage) * rowOn;
float cyan = blocks(x + split, row, stage) * rowOn;
float scan = 0.7 + 0.3 * step(0.5, fract(uv.y * rows * 3.0));
vec2 cell = floor(uv * vec2(22.0, 14.0));
float pixel = step(1.0 - 0.07 * strength, hash(cell + stage * 3.1));
vec3 tint = vertexColor.rgb;
vec3 rgb = vec3(red, cyan * 0.85, cyan) * scan;
rgb = mix(rgb, tint * max(red, cyan), 0.35) + tint * pixel;
float light = max(max(red, cyan) * scan, pixel);
vec4 color = vec4(rgb / max(light, 0.001), light * frame * strength) * ColorModulator;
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
