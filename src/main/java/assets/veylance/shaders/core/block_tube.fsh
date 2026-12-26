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
float aastepw(float edge0, float edge1, float x, float px) {
float mid = 0.5 * (edge0 + edge1);
float halfWidth = max(0.5 * abs(edge1 - edge0), px);
return smoothstep(mid - halfWidth, mid + halfWidth, x);
}
float aastep(float edge0, float edge1, float x) { return aastepw(edge0, edge1, x, fwidth(x)); }
void main() {
float stage = floor(trailUv.y / 2.0);
float span = stage / 8.0;
float across = ((trailUv.y - stage * 2.0) * 2.0 - 1.0) * 3.0;
float along = trailUv.x * (span + 6.0) - 3.0;
float beyond = along < 0.0 ? -along : max(along - span, 0.0);
float d = length(vec2(beyond, across));
float body = 1.0 - aastep(0.82, 1.0, d);
float rim = sqrt(max(0.0, 1.0 - min(d, 1.0) * min(d, 1.0)));
float glow = exp(-max(d - 0.9, 0.0) * 1.35) * 0.55;
vec3 rgb = mix(vertexColor.rgb, vec3(1.0), clamp(0.55 + rim * 0.45, 0.0, 1.0) * body);
float alpha = max(body * (0.75 + 0.25 * rim), glow);
vec4 color = vec4(rgb, vertexColor.a * alpha) * ColorModulator;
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
