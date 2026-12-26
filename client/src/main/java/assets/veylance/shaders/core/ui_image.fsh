#version 330
#extension GL_ARB_separate_shader_objects : require
layout(std140) uniform DynamicTransforms {
mat4 ModelViewMat;
mat4 TextureMat;
vec4 ColorModulator;
vec3 ModelOffset;
};
uniform sampler2D Sampler0;
layout(location = 0) in vec2 uv;
layout(location = 1) in vec4 tint;
layout(location = 0) out vec4 fragColor;
void main() {
vec2 texture_size = vec2(textureSize(Sampler0, 0));
vec2 acrossX = dFdx(uv), acrossY = dFdy(uv);
vec2 covered = vec2(length(acrossX * texture_size), length(acrossY * texture_size));
ivec2 taps = ivec2(clamp(ceil(covered - 0.05), vec2(1.0), vec2(4.0)));
vec4 sum = vec4(0.0);
for (int j = 0; j < taps.y; j++) {
for (int i = 0; i < taps.x; i++) {
vec2 offset = (vec2(float(i), float(j)) + 0.5) / vec2(taps) - 0.5;
vec4 texel = texture(Sampler0, uv + acrossX * offset.x + acrossY * offset.y);
sum += vec4(texel.rgb * texel.a, texel.a);
}
}
sum /= float(taps.x * taps.y);
vec4 color = sum.a > 0.0 ? vec4(sum.rgb / sum.a, sum.a) : vec4(0.0);
fragColor = color * tint;
fragColor.a *= ColorModulator.a;
}
