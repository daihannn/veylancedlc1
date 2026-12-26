#version 330
#extension GL_ARB_separate_shader_objects : require
#include <minecraft:dynamictransforms.glsl>
uniform sampler2D Sampler0;
layout(location = 0) in vec2 screenUv;
layout(location = 0) out vec4 fragColor;
void main() {
vec4 sum = vec4(0.0);
if (ModelOffset.x < 0.5) {
vec2 texel = 1.0 / vec2(textureSize(Sampler0, 0));
sum = texture(Sampler0, screenUv + vec2(-1.0, -1.0) * texel) + texture(Sampler0, screenUv + vec2(1.0, -1.0) * texel)
+ texture(Sampler0, screenUv + vec2(-1.0, 1.0) * texel) + texture(Sampler0, screenUv + vec2(1.0, 1.0) * texel);
sum *= 0.25;
} else {
ivec2 last = textureSize(Sampler0, 0) - 1;
ivec2 base = ivec2(gl_FragCoord.xy) * 2 - 1;
for (int y = 0; y < 4; y++) {
for (int x = 0; x < 4; x++) {
vec4 c = texelFetch(Sampler0, clamp(base + ivec2(x, y), ivec2(0), last), 0);
sum += c * c;
}
}
sum *= 0.0625;
}
float noise = fract(52.9829189 * fract(dot(gl_FragCoord.xy + ModelOffset.z, vec2(0.06711056, 0.00583715))));
fragColor = sqrt(sum) + (noise - 0.5) / 255.0;
}
