#version 330
#extension GL_ARB_separate_shader_objects : require
uniform sampler2D Sampler0;
layout(location = 0) in vec2 screenUv;
layout(location = 0) out vec4 fragColor;
void main() {
vec2 texel = 1.0 / vec2(textureSize(Sampler0, 0));
vec4 sum = texture(Sampler0, screenUv + vec2(-0.5, -0.5) * texel) + texture(Sampler0, screenUv + vec2(0.5, -0.5) * texel)
+ texture(Sampler0, screenUv + vec2(-0.5, 0.5) * texel) + texture(Sampler0, screenUv + vec2(0.5, 0.5) * texel);
fragColor = sum.a > 0.0 ? vec4(sum.rgb / sum.a, 1.0) : vec4(0.0);
}
