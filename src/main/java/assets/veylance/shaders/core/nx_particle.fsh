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
void main() {
vec2 p = trailUv * 2.0 - 1.0;
float r2 = dot(p, p);
float r = sqrt(r2);
float edge = clamp(1.0 - r2, 0.0, 1.0);
edge *= edge;
float soft = max(fwidth(r) * 1.2, 0.055);
float core = 1.0 - smoothstep(0.205 - soft, 0.205 + soft, r);
float hot = exp(-r2 * 120.0);
float glow = (exp(-r2 * 9.0) * 0.55 + exp(-r2 * 3.0) * 0.25) * edge;
float light = core + (1.0 - core) * glow;
float cover = core + (1.0 - core) * glow * 0.45;
float fade = vertexColor.a * ColorModulator.a * (1.0 - total_fog_value(sphericalVertexDistance, cylindricalVertexDistance,
FogEnvironmentalStart, FogEnvironmentalEnd, FogRenderDistanceStart, FogRenderDistanceEnd));
vec3 rgb = mix(vertexColor.rgb, vec3(1.0), hot * 0.35) * ColorModulator.rgb;
vec3 premultiplied = rgb * light * fade;
cover *= fade;
if (cover < 0.002) {
discard;
}
#ifdef OIT_ALPHA_ONLY
executeAlphaOnlyPhase(gl_FragCoord.z, cover);
#else
#ifdef OIT_ACCUMULATE
fragColor = sampleColorForAccumulation(vec4(premultiplied / cover, cover));
#else
fragColor = vec4(premultiplied, cover);
#endif
#endif
}
