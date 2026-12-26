#version 330
#extension GL_ARB_separate_shader_objects : require
#include <minecraft:dynamictransforms.glsl>
#include <minecraft:oit.glsl>
layout(location = 0) in vec2 vUv;
layout(location = 1) in vec4 vColor;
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
vec2 p = vUv * 2.0 - 1.0;
float r2 = dot(p, p);
vec3 rgb;
float alpha;
#ifdef TARGET_FLAT
rgb = vColor.rgb;
alpha = vColor.a;
#elif defined(TARGET_HALO)
float gaussian = exp(-r2 * 3.4);
float boundary = 1.0 - smoothstep(0.55, 1.0, r2);
rgb = vColor.rgb;
alpha = vColor.a * gaussian * boundary;
#elif defined(TARGET_SOLID)
float edgeDistance = min(min(vUv.x, 1.0 - vUv.x), min(vUv.y, 1.0 - vUv.y));
float edge = 1.0 - aastep(0.008, 0.026, edgeDistance);
float soft = exp(-edgeDistance * 8.0);
float centre = exp(-r2 * 1.8);
float sheen = pow(max(0.0, 1.0 - abs(vUv.x + vUv.y - 1.0) * 3.2), 2.0);
rgb = vColor.rgb * (1.05 + 0.55 * soft + 0.25 * centre) + vec3(0.20) * edge + vec3(0.40) * sheen;
alpha = vColor.a * (0.55 + 0.45 * soft + 0.30 * edge + 0.45 * sheen);
#else
float edgeDistance = min(min(vUv.x, 1.0 - vUv.x), min(vUv.y, 1.0 - vUv.y));
float rimGlow = exp(-edgeDistance * 9.0);
rgb = vColor.rgb * (1.1 + 0.3 * rimGlow) + vec3(0.08);
alpha = vColor.a * (0.05 + 0.60 * rimGlow);
#endif
vec4 color = vec4(min(rgb, vec3(1.3)), clamp(alpha, 0.0, 1.0)) * ColorModulator;
if (color.a <= 0.002) discard;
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
