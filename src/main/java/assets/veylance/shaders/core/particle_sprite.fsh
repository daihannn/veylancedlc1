#version 330
#extension GL_ARB_separate_shader_objects : require
#include <minecraft:fog.glsl>
#include <minecraft:dynamictransforms.glsl>
#include <minecraft:oit.glsl>
uniform sampler2D Sampler0;
layout(location = 0) in float sphericalVertexDistance;
layout(location = 1) in float cylindricalVertexDistance;
layout(location = 2) in vec4 vertexColor;
layout(location = 3) in vec2 trailUv;
#ifndef OIT_ALPHA_ONLY
layout(location = 0) out vec4 fragColor;
#endif
void main() {
float cell = floor(trailUv.x);
vec2 local = vec2(trailUv.x - cell, trailUv.y);
vec2 atlas = (vec2(mod(cell, 4.0), floor(cell / 4.0)) + local) / vec2(4.0, 3.0);
float shape = texture(Sampler0, atlas).a;
vec3 rgb = mix(vertexColor.rgb, vec3(1.0), shape * shape * 0.35);
vec4 color = vec4(rgb, vertexColor.a * shape) * ColorModulator;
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
