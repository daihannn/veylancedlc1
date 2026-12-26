#version 330
#extension GL_ARB_separate_shader_objects : require
#include <minecraft:dynamictransforms.glsl>
#include <minecraft:oit.glsl>
layout(location = 0) in vec3 vViewPos;
layout(location = 1) in vec3 vNormal;
layout(location = 2) in vec2 vUv;
layout(location = 3) in vec4 vColor;
layout(location = 4) flat in vec2 vEffect;
#ifndef OIT_ALPHA_ONLY
layout(location = 0) out vec4 fragColor;
#endif
const float TAU = 6.28318530718;
vec3 spectrum(float phase) {
return 0.56 + 0.44 * cos(TAU * (phase + vec3(0.0, 0.33, 0.67)));
}
void main() {
float encoded = floor(vEffect.y + 0.001);
float layer = mod(encoded, 8.0);
float rainbow = step(8.0, encoded);
float energy = clamp(fract(vEffect.y + 0.001) * 10.0, 0.0, 2.0);
float t = vEffect.x;
vec2 uv = vUv;
vec3 n = normalize(vNormal);
vec3 eye = normalize(-vViewPos);
float facing = clamp(abs(dot(n, eye)), 0.0, 1.0);
float fresnel = pow(1.0 - facing, 2.8);
float thinFilm = 0.5 + 0.5 * sin(TAU * (facing * 1.7 + uv.x * 0.16 + uv.y * 0.19 - t * 0.055));
float caustic = pow(0.5 + 0.5 * sin((uv.x + uv.y) * 16.0 + t * 1.75
+ sin(uv.x * 12.0 - t * 0.8) * 1.7), 9.0);
float diagonal = abs(fract(uv.x * 0.62 + uv.y * 0.46 - t * 0.105) - 0.5);
float sweep = exp(-diagonal * diagonal * 240.0);
float edgeDistance = min(min(uv.x, 1.0 - uv.x), min(uv.y, 1.0 - uv.y));
float antialias = max(fwidth(edgeDistance), 0.0008);
float edge = 1.0 - smoothstep(0.027, 0.044 + antialias, edgeDistance);
float edgeHalo = exp(-max(edgeDistance, 0.0) * 18.0);
vec3 accent = max(vColor.rgb, vec3(0.035));
vec3 film = spectrum(thinFilm * 0.19 + t * 0.021 + layer * 0.10);
vec3 themeFilm = mix(accent, accent * 0.58 + film * 0.42, 0.36 + thinFilm * 0.22);
vec3 iridescent = mix(themeFilm, spectrum(t * 0.052 + facing * 0.32 + layer * 0.15), rainbow);
vec3 hot = mix(iridescent, vec3(0.94, 0.97, 1.0), 0.38);
vec3 rgb;
float alpha;
if (layer > 2.5) {
float radius = length(uv * 2.0 - 1.0);
float gaussian = exp(-radius * radius * 3.7);
float boundary = 1.0 - smoothstep(0.70, 1.0, radius);
float breath = 0.88 + 0.12 * sin(t * 1.5);
rgb = iridescent * 0.94 + hot * gaussian * 0.22;
alpha = vColor.a * gaussian * boundary * breath * energy;
} else {
float pulse = 0.90 + 0.10 * sin(t * 1.9 + layer * 1.4);
#ifdef CRYSTAL_EMISSION
float core = step(1.5, layer);
rgb = iridescent * (0.66 + fresnel * 0.44) + hot * (edge * 0.94 + caustic * 0.24 + sweep * 0.22);
alpha = vColor.a * energy * pulse * (edge * 0.98 + edgeHalo * 0.23
+ fresnel * 0.21 + caustic * 0.09 + sweep * 0.06 + core * 0.22);
#else
rgb = iridescent * (0.40 + thinFilm * 0.44 + fresnel * 0.50)
+ hot * (edge * 0.80 + caustic * 0.20 + sweep * 0.20);
alpha = vColor.a * min(energy, 1.0) * (0.19 + fresnel * 0.28 + edge * 0.35
+ caustic * 0.06 + sweep * 0.04 + step(1.5, layer) * 0.15);
#endif
}
vec4 color = vec4(min(rgb, vec3(1.28)), clamp(alpha, 0.0, 0.94)) * ColorModulator;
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
