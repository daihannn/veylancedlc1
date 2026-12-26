#version 330
#extension GL_ARB_separate_shader_objects : require
#include <minecraft:dynamictransforms.glsl>
uniform sampler2D Sampler0;
uniform sampler2D Sampler1;
layout(location = 0) in vec2 screenUv;
layout(location = 0) out vec4 fragColor;
void main() {
vec2 size = vec2(textureSize(Sampler0, 0));
vec4 prev = ModelViewMat * vec4(screenUv * 2.0 - 1.0, 0.5, 1.0);
vec2 prevUv = prev.w > 1e-4 ? prev.xy / prev.w * 0.5 + 0.5 : screenUv;
vec2 velocity = (screenUv - prevUv) * ColorModulator.x;
float pixels = length(velocity * size);
if (pixels > ColorModulator.w) velocity *= ColorModulator.w / pixels;
vec3 color = texture(Sampler0, screenUv).rgb;
if (pixels > 0.5) {
int samples = int(ColorModulator.z);
float noise = fract(52.9829189 * fract(dot(gl_FragCoord.xy, vec2(0.06711056, 0.00583715))));
vec3 sum = vec3(0.0);
float weights = 0.0;
for (int i = 0; i < 32; i++) {
if (i >= samples) break;
float t = (float(i) + noise) / float(samples) - 0.5;
float w = 1.0 - abs(t);
sum += texture(Sampler0, clamp(screenUv + velocity * t, vec2(0.0), vec2(1.0))).rgb * w;
weights += w;
}
color = sum / weights;
}
vec3 history = texture(Sampler1, screenUv).rgb;
fragColor = vec4(mix(color, history, ColorModulator.y), 1.0);
}
