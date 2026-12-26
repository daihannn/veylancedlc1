#version 330
#extension GL_ARB_separate_shader_objects : require
#include <minecraft:globals.glsl>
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
vec4 glass(float shape) {
vec3 behind = texture(Sampler0, gl_FragCoord.xy / ScreenSize).rgb;
vec3 rgb = mix(behind, vertexColor.rgb, 0.16) * 1.05;
return vec4(rgb, vertexColor.a * shape) * ColorModulator;
}
void main() {
float style = floor(trailUv.y / 2.0);
float v = trailUv.y - style * 2.0;
float u = trailUv.x;
float shape;
if (style < 0.5) {
float scallop = 1.0 - 0.18 * pow(sin(v * 3.14159), 0.6);
shape = 1.0 - smoothstep(scallop - 0.04, scallop, u);
} else {
vec2 p = vec2(u, v) * 2.0 - 1.0;
shape = 1.0 - smoothstep(0.9, 1.0, length(p * vec2(1.0, 1.15)));
}
vec4 color = glass(shape);
if (color.a < 0.003) {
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
