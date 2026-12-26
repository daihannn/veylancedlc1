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
layout(location = 4) in float wave;
#ifndef OIT_ALPHA_ONLY
layout(location = 0) out vec4 fragColor;
#endif
void main() {
vec2 cell = floor(trailUv * 0.25);
vec2 t = clamp(trailUv - cell * 4.0 - 1.0, 0.0, 1.0);
int codeU = int(cell.x);
int codeV = int(cell.y);
float fill = float(codeU >> 2) / 15.0;
vec2 px = max(fwidth(t), vec2(1.0e-5));
const float FAR = 1.0e4;
float u0 = (codeU & 1) != 0 ? t.x : FAR;
float u1 = (codeU & 2) != 0 ? 1.0 - t.x : FAR;
float v0 = (codeV & 1) != 0 ? t.y : FAR;
float v1 = (codeV & 2) != 0 ? 1.0 - t.y : FAR;
float edgePx = min(min(u0, u1) / px.x, min(v0, v1) / px.y);
float edgeUv = min(min(u0, u1), min(v0, v1));
float line = 1.0 - smoothstep(0.7, 1.9, edgePx);
float glow = exp(-max(edgePx / 10.0, edgeUv / 0.2));
float seconds = GameTime * 1200.0;
float phase = fract(seconds * 0.16 - wave);
float band = exp(-pow((phase - 0.5) * 7.0, 2.0));
float breathe = 0.88 + 0.12 * sin(seconds * 2.2);
float light = line + glow * (0.34 + 0.26 * band) + fill * (0.55 + 0.45 * band) * breathe;
vec3 rgb = mix(vertexColor.rgb, vec3(1.0), clamp(0.55 * line + 0.2 * band * (fill + glow), 0.0, 0.85));
vec4 color = vec4(rgb, vertexColor.a * min(light, 1.4)) * ColorModulator;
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
