#version 330
#extension GL_ARB_separate_shader_objects : require
#include <minecraft:fog.glsl>
#include <minecraft:globals.glsl>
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
bool filled = trailUv.x >= 2.0;
vec2 uv = filled ? vec2(trailUv.x - 2.0, trailUv.y) : trailUv;
vec2 px = max(fwidth(uv), vec2(1.0e-5));
vec2 inset = min(uv, 1.0 - uv) / px;
float edge = min(inset.x, inset.y);
float line = 1.0 - smoothstep(1.0, 2.2, edge);
float glow = exp(-edge / 7.0) * 0.55;
vec2 corner = min(uv, 1.0 - uv);
float bracket = (1.0 - smoothstep(0.18, 0.22, max(corner.x, corner.y))) * (1.0 - smoothstep(1.5, 3.2, edge));
float light = max(line, bracket) + glow;
if (filled) {
float time = GameTime * 1200.0;
float sweep = fract(time * 0.45);
float band = exp(-pow((uv.x + uv.y) * 0.5 - (sweep * 1.6 - 0.3), 2.0) * 90.0);
light += 0.12 + band * 0.35;
}
vec3 rgb = mix(vertexColor.rgb, vec3(1.0), clamp(line * 0.45 + bracket * 0.3, 0.0, 1.0));
vec4 color = vec4(rgb, vertexColor.a * min(light, 1.6)) * ColorModulator;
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
