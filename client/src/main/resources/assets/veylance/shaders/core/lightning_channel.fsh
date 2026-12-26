#version 330
#extension GL_ARB_separate_shader_objects : require
#include <minecraft:fog.glsl>
#include <minecraft:dynamictransforms.glsl>
#include <minecraft:oit.glsl>
layout(location = 0) in float sphericalVertexDistance;
layout(location = 1) in float cylindricalVertexDistance;
layout(location = 2) in vec4 vertexColor;
layout(location = 3) in vec2 stroke;
layout(location = 4) flat in float segmentLength;
layout(location = 5) in vec2 joinDistance;
#ifndef OIT_ALPHA_ONLY
layout(location = 0) out vec4 fragColor;
#endif
void main() {
float beyondEnd = stroke.x - clamp(stroke.x, 0.0, segmentLength);
float radius = length(vec2(beyondEnd, stroke.y));
float pixel = max(0.001, 0.5 * length(vec2(dFdx(stroke.y), dFdy(stroke.y))));
float edge = max(pixel, 0.024);
float core = (1.0 - smoothstep(0.095 - edge, 0.095 + edge, radius)) * min(1.0, 0.095 / pixel);
float radiusSquared = radius * radius;
float corona = 0.19 * exp(-radiusSquared * 22.0);
float halo = 0.085 * exp(-radiusSquared * 4.5)
* (1.0 - smoothstep(0.56, 1.0, radius));
float energy = core * 0.86 + corona + halo;
vec3 colorTint = mix(vertexColor.rgb, vec3(1.0), 0.90 * core);
float fog = total_fog_value(sphericalVertexDistance, cylindricalVertexDistance, FogEnvironmentalStart,
FogEnvironmentalEnd, FogRenderDistanceStart, FogRenderDistanceEnd);
vec4 color = vec4(colorTint, vertexColor.a * min(1.0, energy) * (1.0 - fog)) * ColorModulator;
if (joinDistance.x < 0.0 || joinDistance.y <= 0.0 || color.a < 0.0015) {
discard;
}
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
