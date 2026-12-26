#version 330
#extension GL_ARB_separate_shader_objects : require
#include <minecraft:globals.glsl>
#include <minecraft:dynamictransforms.glsl>
#include <minecraft:oit.glsl>
layout(location = 0) in vec2 vUv;
layout(location = 1) in vec4 vColor;
#ifndef OIT_ALPHA_ONLY
layout(location = 0) out vec4 fragColor;
#endif
float pulse(float x, float width) {
float d = abs(fract(x) - 0.5);
return 1.0 - smoothstep(0.0, width, d);
}
float edgeCoverage(float d, float dPerPixel) {
float pixels = (1.0 - d) / max(dPerPixel, 1e-4);
return smoothstep(0.0, 1.25, pixels);
}
void main() {
float layer = floor(vUv.y);
float lane = fract(vUv.y);
float dPerPixel = 2.0 * fwidth(vUv.y);
vec3 base = vColor.rgb;
vec3 color = base;
float alpha = vColor.a;
if (layer < 1.0) {
float across = (lane - 0.5) * 2.0;
float light = pulse(vUv.x * 0.45, 0.16);
alpha *= exp(-across * across * 4.5) * (0.7 + 0.3 * light);
} else if (layer < 2.0) {
float d = abs(lane - 0.5) * 2.0;
float light = pulse(vUv.x * 0.45, 0.07);
color = mix(base, vec3(1.0), (1.0 - d) * 0.35 + light * 0.45);
alpha *= edgeCoverage(d, dPerPixel);
} else if (layer < 3.0) {
float r = lane;
alpha *= pow(max(0.0, 1.0 - r), 1.6);
} else {
float d = abs(lane - 0.5) * 2.0;
color = mix(base, vec3(1.0), 0.2);
alpha *= edgeCoverage(d, dPerPixel);
}
vec4 outColor = vec4(color, clamp(alpha, 0.0, 1.0)) * ColorModulator;
if (outColor.a <= 0.002) {
discard;
}
#ifdef OIT_ALPHA_ONLY
executeAlphaOnlyPhase(gl_FragCoord.z, outColor.a);
#else
#ifdef OIT_ACCUMULATE
fragColor = sampleColorForAccumulation(outColor);
#else
fragColor = outColor;
#endif
#endif
}
