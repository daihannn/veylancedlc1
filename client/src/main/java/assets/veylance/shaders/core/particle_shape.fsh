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
float star(vec2 p, float points, float inner) {
float angle = atan(p.y, p.x), r = length(p);
float sector = 6.2831853 / points;
float a = mod(angle + sector * 0.25, sector) - sector * 0.5;
float edge = mix(inner, 1.0, pow(abs(cos(a * points * 0.5)), 6.0));
return r / edge;
}
float aastepw(float edge0, float edge1, float x, float px) {
float mid = 0.5 * (edge0 + edge1);
float halfWidth = max(0.5 * abs(edge1 - edge0), px);
return smoothstep(mid - halfWidth, mid + halfWidth, x);
}
float aastep(float edge0, float edge1, float x) { return aastepw(edge0, edge1, x, fwidth(x)); }
void main() {
float shape = floor(trailUv.x);
float px = 2.0 * length(fwidth(trailUv));
vec2 uv = vec2(trailUv.x - shape, trailUv.y);
vec2 p = uv * 2.0 - 1.0;
float core, glow;
if (shape < 0.5) {
float r = dot(p, p);
core = exp(-r * 9.0);
glow = exp(-r * 3.0) * (1.0 - aastepw(0.6, 1.0, r, px));
} else if (shape < 1.5) {
float d = star(p * 1.25, 5.0, 0.42);
core = 1.0 - aastepw(0.85, 1.0, d, px * 1.25);
glow = exp(-d * d * 1.6) * 0.5;
} else if (shape < 2.5) {
vec2 q = p * 1.3;
q.y = -q.y + 0.25;
float a = q.x * q.x + q.y * q.y - 0.35;
float h = a * a * a - q.x * q.x * q.y * q.y * q.y;
core = 1.0 - aastepw(-0.02, 0.01, h, px * 1.3);
glow = exp(-max(h, 0.0) * 40.0) * 0.45 * (1.0 - smoothstep(0.7, 1.0, length(p)));
} else if (shape < 3.5) {
vec2 a = abs(p);
float rays = max(exp(-a.x * 22.0) * (1.0 - a.y), exp(-a.y * 22.0) * (1.0 - a.x));
core = clamp(rays + exp(-dot(p, p) * 25.0), 0.0, 1.0);
glow = exp(-dot(p, p) * 4.0) * 0.4;
} else if (shape < 4.5) {
float angle = atan(p.y, p.x), r = length(p);
float arm = abs(sin(angle * 3.0));
float branch = abs(sin(angle * 3.0 + 1.5708)) * aastepw(0.45, 0.45, r, px) * (1.0 - aastepw(0.75, 0.75, r, px));
core = (exp(-arm * r * 30.0) + exp(-branch * 18.0) * 0.6) * (1.0 - aastepw(0.85, 1.0, r, px));
core = clamp(core + exp(-r * r * 40.0), 0.0, 1.0);
glow = exp(-r * r * 3.0) * 0.35;
} else {
vec2 a = abs(p);
core = 1.0 - aastepw(0.82, 1.0, max(a.x, a.y), px);
glow = 0.0;
}
float light = max(core, glow);
vec3 rgb = mix(vertexColor.rgb, vec3(1.0), core * 0.35);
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
