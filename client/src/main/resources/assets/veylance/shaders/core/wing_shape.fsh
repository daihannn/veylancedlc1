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
float band(float d, float w) { return 1.0 - smoothstep(0.0, w, abs(d)); }
float angel(vec2 p, out float edge, out float lines) {
float top = 0.48 + 0.5 * pow(p.x, 0.6) - 0.3 * p.x * p.x;
float s = fract(p.x * 5.0);
float lobe = sqrt(max(1.0 - (2.0 * s - 1.0) * (2.0 * s - 1.0), 0.0)) * 0.075 * (1.0 - 0.5 * p.x);
float bottom = 0.1 + 0.58 * pow(p.x, 1.3) - lobe;
float d = min(min(top - p.y, p.y - bottom), (1.0 - p.x) * 0.6);
edge = band(d, 0.022);
float f = fract(p.x * 5.0 + (p.y - 0.3) * 0.8);
lines = band(f - 0.5, 0.035) * smoothstep(top, bottom, p.y) * 0.6
+ band(p.y - mix(bottom, top, 0.55), 0.012) * 0.5;
return d;
}
float demon(vec2 p, out float edge, out float lines) {
float top = 0.6 + 0.42 * p.x - 0.2 * p.x * p.x;
float k = p.x * 3.0;
float tips = 0.06 + 0.72 * pow(p.x, 1.2);
float arc = 0.16 * sin(fract(k) * 3.14159) * (1.0 - 0.55 * p.x);
float bottom = tips + arc;
float d = min(min(top - p.y, p.y - bottom), (1.0 - p.x) * 2.0);
edge = band(d, 0.02);
vec2 wrist = vec2(0.3, 0.75);
lines = 0.0;
for (int i = 1; i <= 3; i++) {
vec2 t = vec2(float(i) / 3.0, 0.06 + 0.72 * pow(float(i) / 3.0, 1.2));
vec2 ab = t - wrist, ap = p - wrist;
float h = clamp(dot(ap, ab) / dot(ab, ab), 0.0, 1.0);
lines = max(lines, band(length(ap - ab * h), 0.014));
}
return d;
}
float butterfly(vec2 p, out float edge, out float lines) {
vec2 a = (p - vec2(0.5, 0.66)) / vec2(0.48, 0.32);
vec2 b = (p - vec2(0.36, 0.24)) / vec2(0.33, 0.23);
float da = 1.0 - length(a), db = 1.0 - length(b);
float d = max(da * 0.32, db * 0.24);
edge = band(d, 0.02);
vec2 eye = (p - vec2(0.62, 0.7)) / vec2(0.09, 0.07);
lines = band(length(eye) - 1.0, 0.25) + (1.0 - smoothstep(0.0, 0.6, length(eye))) * 0.6;
lines += band(da - 0.12, 0.03) * step(0.0, da) + band(db - 0.12, 0.04) * step(0.0, db);
return d;
}
void main() {
float style = floor(trailUv.y / 2.0);
vec2 p = vec2(clamp(trailUv.x, 0.0, 1.0), trailUv.y - style * 2.0);
float edge, lines, d;
if (style < 1.5) d = angel(p, edge, lines);
else if (style < 2.5) d = demon(p, edge, lines);
else d = butterfly(p, edge, lines);
float aa = fwidth(d) * 1.5 + 0.002;
float inside = smoothstep(-aa, aa, d);
float time = GameTime * 1200.0;
vec3 base = vertexColor.rgb;
vec4 color;
if (style > 0.5 && style < 1.5) {
float glow = exp(-abs(d) / 0.03) * 0.5;
float light = max(edge, glow) + lines * 0.55 * inside;
float pulse = 0.85 + 0.15 * sin(time * 2.0 - p.x * 6.0);
color = vec4(mix(base, vec3(1.0), edge * 0.5), vertexColor.a * min(light * pulse, 1.0)) * ColorModulator;
} else {
float fade = mix(0.45, 0.85, smoothstep(0.0, 1.0, p.y)) * (1.0 - 0.35 * p.x);
vec3 rgb = mix(base * 0.85, vec3(1.0), 0.18 + 0.25 * p.y);
rgb = mix(rgb, vec3(1.0), edge * 0.6);
rgb = mix(rgb, style > 2.5 ? base * 0.25 + vec3(0.15) : vec3(1.0), lines * 0.35);
float a = inside * (fade + edge * 0.4);
color = vec4(rgb, vertexColor.a * clamp(a, 0.0, 1.0)) * ColorModulator;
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
