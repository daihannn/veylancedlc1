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
float across = (trailUv.y - style * 2.0) * 2.0 - 1.0;
float t = clamp(trailUv.x, 0.0, 1.0);
float wid = sqrt(max(t * (1.06 - t), 0.0)) * 1.95;
float c = abs(across) / max(wid, 0.001);
vec4 color = glass(1.0 - smoothstep(0.8, 1.0, c));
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
