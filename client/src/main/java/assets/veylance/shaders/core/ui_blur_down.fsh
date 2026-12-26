#version 330
#extension GL_ARB_separate_shader_objects : require
uniform sampler2D Sampler0;
layout(location = 0) in vec2 screenUv;
layout(location = 0) out vec4 fragColor;
void main() {
vec2 texel = 1.0 / vec2(textureSize(Sampler0, 0));
vec3 color = vec3(0.0);
for (int y = 0; y < 4; y++) {
for (int x = 0; x < 4; x++) {
color += texture(Sampler0, screenUv + texel * vec2(float(x * 2 - 3), float(y * 2 - 3))).rgb;
}
}
fragColor = vec4(color / 16.0, 1.0);
}
