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
float noise(vec2 p) {
vec2 cell = floor(p), f = fract(p);
f = f * f * (3.0 - 2.0 * f);
return mix(mix(hash(cell), hash(cell + vec2(1.0, 0.0)), f.x),
mix(hash(cell + vec2(0.0, 1.0)), hash(cell + vec2(1.0, 1.0)), f.x), f.y);
}
float circle(vec2 p, vec2 centre, float radius) {
return length(p - centre) - radius;
}
float ellipse(vec2 p, vec2 centre, vec2 radii) {
vec2 q = (p - centre) / radii;
return (length(q) - 1.0) * min(radii.x, radii.y);
}
float roundBox(vec2 p, vec2 centre, vec2 halfSize, float radius) {
vec2 q = abs(p - centre) - halfSize + radius;
return length(max(q, 0.0)) + min(max(q.x, q.y), 0.0) - radius;
}
float smin(float a, float b, float k) {
float h = clamp(0.5 + 0.5 * (b - a) / k, 0.0, 1.0);
return mix(b, a, h) - k * h * (1.0 - h);
}
float boot(vec2 p) {
float fore = roundBox(p, vec2(0.02, 0.33), vec2(0.25, 0.37), 0.235);
float chevron = p.y - 0.16 * abs(p.x - 0.02);
float grooves = min(min(abs(chevron - 0.1), abs(chevron - 0.27)), abs(chevron - 0.44)) - 0.02;
fore = max(fore, -grooves);
float heel = roundBox(p, vec2(-0.01, -0.5), vec2(0.2, 0.2), 0.15);
return min(fore, heel);
}
float barefoot(vec2 p) {
float pad = smin(circle(p, vec2(0.02, -0.52), 0.17), ellipse(p, vec2(0.0, 0.1), vec2(0.25, 0.3)), 0.12);
pad = smin(pad, ellipse(p, vec2(0.08, -0.22), vec2(0.12, 0.26)), 0.1);
float toes = circle(p, vec2(-0.175, 0.555), 0.088);
toes = min(toes, circle(p, vec2(-0.03, 0.625), 0.064));
toes = min(toes, circle(p, vec2(0.09, 0.605), 0.056));
toes = min(toes, circle(p, vec2(0.185, 0.545), 0.05));
toes = min(toes, circle(p, vec2(0.255, 0.465), 0.044));
return min(pad, toes);
}
float paw(vec2 p) {
float pad = smin(circle(p, vec2(0.0, -0.2), 0.25),
smin(circle(p, vec2(-0.2, -0.36), 0.165), circle(p, vec2(0.2, -0.36), 0.165), 0.1), 0.14);
float toes = ellipse(p, vec2(-0.37, 0.08), vec2(0.105, 0.15));
toes = min(toes, ellipse(p, vec2(-0.135, 0.36), vec2(0.115, 0.165)));
toes = min(toes, ellipse(p, vec2(0.135, 0.36), vec2(0.115, 0.165)));
toes = min(toes, ellipse(p, vec2(0.37, 0.08), vec2(0.105, 0.15)));
return min(pad, toes);
}
void main() {
float cell = floor(trailUv.x / 2.0), stage = floor(trailUv.y / 2.0);
vec2 uv = vec2(trailUv.x - cell * 2.0, trailUv.y - stage * 2.0);
float kind = mod(cell, 8.0), seed = floor(cell / 8.0);
float style = floor(kind / 2.0);
float t = stage / 255.0;
vec2 p = uv * 2.0 - 1.0;
float px = max(length(fwidth(p)) * 0.75, 1.0e-4);
float border = 1.0 - smoothstep(0.82, 1.0, max(abs(p.x), abs(p.y)));
float glow, white, imprint;
if (style > 2.5) {
float radius = mix(0.1, 0.84, 1.0 - (1.0 - t) * (1.0 - t));
float width = mix(0.035, 0.07, t) + px;
float band = (length(p) - radius) / width;
glow = exp(-band * band) * pow(1.0 - t, 1.6) * border;
white = glow * 0.35 * (1.0 - t);
imprint = 0.0;
} else {
if (mod(kind, 2.0) > 0.5) p.x = -p.x;
float d = style < 0.5 ? boot(p) : style < 1.5 ? barefoot(p) : paw(p);
float fill = 1.0 - smoothstep(-px, px, d);
float line = max(0.026, px * 1.2);
float rim = exp(-d * d / (line * line));
float halo = exp(-max(d, 0.0) * 8.5) * 0.3 * border;
float sweepAt = -1.0 + 2.2 * fract(t * 4.0 + seed * 0.37);
float sweep = exp(-(p.y - sweepAt) * (p.y - sweepAt) / 0.035);
float flash = exp(-t * 34.0);
float burn = smoothstep(0.52, 1.0, t);
float grain = noise(p * 4.5 + seed * 7.31) * 0.68 + noise(p * 10.0 + seed * 3.17) * 0.32;
float keep = smoothstep(burn * 1.16 - 0.14, burn * 1.16, grain);
float ember = keep * (1.0 - keep) * 4.0 * step(0.001, burn);
glow = (rim * 0.92 + fill * (0.26 + 0.4 * sweep)) * keep + ember * fill * 0.85
+ halo * keep * (1.0 - burn) + flash * (fill * 0.9 + halo);
glow = clamp(glow, 0.0, 1.0);
white = clamp(rim * 0.3 + flash * 0.85 + ember * 0.55 + sweep * fill * 0.3, 0.0, 1.0);
imprint = fill * keep * 0.4;
}
float alpha = max(imprint, glow);
vec3 light = mix(vertexColor.rgb, vec3(1.0), white);
vec3 rgb = mix(vec3(0.015, 0.015, 0.02), light, glow / max(alpha, 1.0e-4));
vec4 color = vec4(rgb, alpha * vertexColor.a) * ColorModulator;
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
