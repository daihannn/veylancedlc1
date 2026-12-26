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
void main() {
float style = floor(trailUv.y / 2.0);
float across = (trailUv.y - style * 2.0) * 2.0 - 1.0;
float t = clamp(trailUv.x, 0.0, 1.0);
float wid = sqrt(max(t * (1.06 - t), 0.0)) * 1.95;
float c = abs(across) / max(wid, 0.001);
float time = GameTime * 1200.0;
float shaft = exp(-across * across / 0.004) * (1.0 - t * 0.5);
vec4 color;
if (style < 0.5) {
float edge = 1.0 - smoothstep(0.82, 1.0, c);
float barbs = 0.86 + 0.14 * sin(t * 46.0 - abs(across) * 16.0);
float rim = smoothstep(0.55, 0.95, c) * edge;
float shimmer = 0.92 + 0.08 * sin(time * 2.2 + t * 6.0);
vec3 rgb = mix(vertexColor.rgb, vec3(1.0), clamp(0.35 + t * 0.4 + shaft * 0.5 + rim * 0.25, 0.0, 1.0));
color = vec4(rgb * barbs * shimmer, vertexColor.a * edge * (0.78 + 0.22 * t)) * ColorModulator;
} else {
float line = exp(-pow((1.0 - c) / 0.12, 2.0)) * step(c, 1.25);
float glow = exp(-pow((1.0 - c) / 0.4, 2.0)) * 0.35;
float pulse = 0.8 + 0.2 * sin(time * 4.0 - t * 9.0);
float light = (line + glow + shaft * 0.7) * pulse;
color = vec4(mix(vertexColor.rgb, vec3(1.0), line * 0.4), vertexColor.a * min(light, 1.0)) * ColorModulator;
}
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
