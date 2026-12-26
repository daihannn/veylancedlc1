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
float snowShape(vec2 p, int variant) {
float seed = float(variant) * 2.39996;
vec2 offset = 0.08 * vec2(cos(seed), sin(seed));
vec2 q = p - offset;
float r = length(q);
float a = atan(q.y, q.x + 0.00001);
float rim = 0.69 + 0.085 * cos(a * 3.0 + seed) + 0.068 * sin(a * 5.0 - seed) + 0.047 * cos(a + seed);
float powder = (1.0 - smoothstep(rim - 0.22, rim + 0.06, r)) * (1.0 - 0.38 * min(r, 1.0));
if (variant != 3) return powder;
float sector = mod(a + 0.523599, 1.047198) - 0.523599;
vec2 arm = vec2(cos(sector), sin(sector)) * r;
float spine = (1.0 - smoothstep(0.018, 0.066, abs(arm.y))) * (1.0 - smoothstep(0.65, 0.88, arm.x));
float branch = 1.0 - smoothstep(0.016, 0.070, abs(abs(arm.y) - (arm.x - 0.29) * 0.79));
branch *= smoothstep(0.27, 0.40, arm.x) * (1.0 - smoothstep(0.59, 0.71, arm.x));
float hub = 1.0 - smoothstep(0.035, 0.21, r);
float crystal = max(hub, max(spine, branch * 0.86));
float detail = 1.0 - smoothstep(1.5, 4.0, sphericalVertexDistance);
return mix(powder, max(powder * 0.18, crystal), detail * 0.84);
}
void main() {
int shape = int(floor(trailUv.x * 0.5));
vec2 p = (trailUv - vec2(float(shape * 2), 0.0)) * 2.0 - 1.0;
float light;
if (shape > 0) {
light = snowShape(p, shape - 1);
} else {
float rr = dot(p, p);
light = exp(-rr * 3.2) * (1.0 - smoothstep(0.55, 1.0, rr));
}
vec4 color = vec4(vertexColor.rgb, vertexColor.a * light) * ColorModulator;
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
