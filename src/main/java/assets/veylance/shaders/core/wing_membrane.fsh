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
float v = trailUv.y - style * 2.0;
float u = trailUv.x;
float time = GameTime * 1200.0;
vec4 color;
if (style < 0.5) {
float scallop = 1.0 - 0.18 * pow(sin(v * 3.14159), 0.6);
float inside = 1.0 - smoothstep(scallop - 0.04, scallop, u);
float veins = exp(-pow(sin(v * 3.14159 * 3.0 + u * 1.5) / 0.08, 2.0)) * (1.0 - u * 0.3);
float pulse = 0.75 + 0.25 * sin(time * 3.0 - u * 6.0);
float edge = exp(-pow((scallop - u) / 0.05, 2.0));
vec3 skin = vertexColor.rgb * 0.28;
vec3 rgb = skin + vertexColor.rgb * (veins * 0.9 * pulse + edge * 0.8);
color = vec4(rgb, vertexColor.a * inside * (0.62 + 0.3 * veins + 0.3 * edge)) * ColorModulator;
} else {
vec2 p = vec2(u, v) * 2.0 - 1.0;
float r = length(p * vec2(1.0, 1.15));
float shape = 1.0 - smoothstep(0.9, 1.0, r);
float border = smoothstep(0.72, 0.84, r);
vec2 eyeAt = p - vec2(0.25, 0.1);
float eye = exp(-dot(eyeAt, eyeAt) * 22.0);
float ring = exp(-pow((length(eyeAt) - 0.24) / 0.05, 2.0));
float scales = 0.9 + 0.1 * sin((p.x + p.y) * 40.0) * sin((p.x - p.y) * 40.0);
float shimmer = 0.85 + 0.15 * sin(time * 2.5 + r * 5.0);
vec3 base = mix(vertexColor.rgb, vec3(1.0), 0.25 * (1.0 - r));
vec3 rgb = mix(base * scales * shimmer, vertexColor.rgb * 0.18, border) + vec3(1.0) * eye * 0.8
+ vertexColor.rgb * ring * 0.9;
float dots = border * step(0.6, fract(atan(p.y, p.x) * 3.0)) * exp(-pow((r - 0.9) / 0.03, 2.0));
rgb += vec3(dots);
color = vec4(rgb, vertexColor.a * shape * 0.95) * ColorModulator;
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
