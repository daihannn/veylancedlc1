#version 330
#extension GL_ARB_separate_shader_objects : require
#include <minecraft:dynamictransforms.glsl>
uniform sampler2D Sampler0;
uniform sampler2D Sampler1;
layout(location = 0) in vec2 screenUv;
layout(location = 0) out vec4 fragColor;
void main() {
vec2 texel = 1.0 / vec2(textureSize(Sampler0, 0));
float coverage = 0.0;
vec3 color = vec3(0.0);
for (int i = 0; i < 4; i++) {
vec2 uv = screenUv + (vec2(float(i & 1), float(i >> 1)) - 0.5) * texel;
if (texture(Sampler0, uv).r > 0.0) {
coverage += 1.0;
if (ModelOffset.x > 0.5) color += textureLod(Sampler1, uv, 0.0).rgb;
}
}
if (coverage <= 0.0) {
fragColor = vec4(0.0);
return;
}
vec3 base;
if (ModelOffset.x > 0.5) {
base = color / coverage;
float peak = max(max(base.r, base.g), base.b);
base = mix(base, base / max(peak, 0.08), 0.7);
float luma = dot(base, vec3(0.299, 0.587, 0.114));
base = clamp(mix(vec3(luma), base, 1.4), 0.0, 1.0);
} else {
base = ColorModulator.rgb;
}
coverage *= 0.25;
fragColor = vec4(base * coverage, coverage);
}
