#version 330
#extension GL_ARB_separate_shader_objects : require
#include <minecraft:dynamictransforms.glsl>
#include <minecraft:oit.glsl>
layout(location = 0) in vec2 vUv;
layout(location = 1) in vec4 vColor;
layout(location = 2) flat in vec2 vEffect;
layout(location = 3) in vec3 vViewPos;
layout(location = 4) in vec3 vNormal;
#ifndef OIT_ALPHA_ONLY
layout(location = 0) out vec4 fragColor;
#endif
const float TAU = 6.28318530718;
void main() {
float encoded = floor(vEffect.y + 0.001);
float layer = mod(encoded, 8.0);
float energy = clamp(fract(vEffect.y + 0.001) * 10.0, 0.0, 2.0);
float age = vEffect.x;
float rainbow = step(8.0, encoded);
vec3 spectral = 0.58 + 0.42 * cos(TAU * (age * 0.45 + vUv.x * 0.15 + vec3(0.0, 0.33, 0.67)));
vec3 accent = mix(vColor.rgb, spectral, rainbow);
vec3 hot = mix(accent, vec3(0.96, 0.97, 1.0), 0.48);
vec3 normal = normalize(vNormal);
vec3 eye = normalize(-vViewPos);
float facing = clamp(abs(dot(normal, eye)), 0.0, 1.0);
float fresnel = pow(1.0 - facing, 2.5);
vec3 rgb;
float alpha;
if (layer < 0.5) {
float radius = length(vUv * 2.0 - 1.0);
float body = exp(-radius * radius * 4.5) * (1.0 - smoothstep(0.70, 1.0, radius));
float core = exp(-radius * radius * 23.0);
rgb = accent * 0.84 + hot * core * 0.85;
alpha = vColor.a * body * energy;
} else if (layer < 1.5) {
float across = abs(vUv.y * 2.0 - 1.0);
float core = exp(-across * across * 23.0);
float halo = exp(-across * across * 3.8) * (1.0 - smoothstep(0.76, 1.0, across));
float travelling = 0.78 + 0.22 * sin(TAU * (vUv.x * 3.0 - age * 1.7));
rgb = accent * 0.80 + hot * core * 0.69;
alpha = vColor.a * energy * (core * 0.67 + halo * 0.36) * travelling;
} else if (layer < 2.5) {
float litFacet = pow(max(dot(normal, normalize(vec3(0.45, 0.72, 0.55))), 0.0), 3.0);
float glint = pow(facing, 13.0);
float shimmer = 0.86 + 0.14 * sin(age * 19.0 + dot(normal, vec3(4.1, 6.3, 2.7)));
float faceEdge = min(min(vUv.y, vUv.x - vUv.y * 0.5), 1.0 - vUv.x - vUv.y * 0.5);
float razor = 1.0 - smoothstep(0.01, 0.05 + fwidth(faceEdge), faceEdge);
rgb = accent * (0.56 + litFacet * 0.52) + hot * (glint * 0.75 + razor * 0.37 + fresnel * 0.27);
alpha = vColor.a * energy * shimmer * (0.58 + litFacet * 0.20 + glint * 0.20);
} else if (layer < 3.5) {
float across = abs(vUv.y * 2.0 - 1.0);
float crossFade = exp(-across * across * 5.5) * (1.0 - smoothstep(0.70, 1.0, across));
float along = smoothstep(0.0, 0.25, vUv.x);
rgb = accent * 0.75 + hot * vUv.x * 0.75;
alpha = vColor.a * crossFade * along * energy;
} else if (layer < 4.5) {
float warp = sin(vUv.y * TAU * 3.0 + age * 9.0) * 0.28
+ sin(vUv.x * TAU * 2.0 - age * 6.0) * 0.15;
float curve = abs(sin(vUv.x * TAU * 5.0 + warp * 3.3 - age * 9.0));
float arc = 1.0 - smoothstep(0.022, 0.090 + fwidth(curve), curve);
float crossCurve = abs(sin(vUv.y * TAU * 3.0 - warp * 2.4 + age * 5.0));
float crossArc = 1.0 - smoothstep(0.025, 0.075 + fwidth(crossCurve), crossCurve);
float wave = 0.60 + 0.40 * sin(vUv.y * TAU * 2.0 - age * 13.0);
float latitudeFade = smoothstep(0.0, 0.07, vUv.y) * (1.0 - smoothstep(0.93, 1.0, vUv.y));
float rim = fresnel * (0.70 + wave * 0.30);
rgb = accent * (0.65 + rim * 0.28) + hot * (arc * 0.62 + crossArc * 0.40 + rim * 0.25);
alpha = vColor.a * energy * (rim * 0.21 + arc * 0.22 + crossArc * 0.11)
* latitudeFade * (0.72 + wave * 0.28);
} else {
float across = abs(vUv.y * 2.0 - 1.0);
float ray = exp(-across * across * 7.5) * (1.0 - smoothstep(0.72, 1.0, across));
float taper = (1.0 - smoothstep(0.05, 1.0, vUv.x)) * smoothstep(0.0, 0.05, vUv.x);
rgb = accent * 0.82 + hot * (1.0 - vUv.x) * 0.70;
alpha = vColor.a * ray * taper * energy;
}
vec4 color = vec4(min(rgb, vec3(1.35)), clamp(alpha, 0.0, 0.94)) * ColorModulator;
if (color.a <= 0.001) discard;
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
