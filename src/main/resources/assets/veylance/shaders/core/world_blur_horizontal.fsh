#version 330
#extension GL_ARB_separate_shader_objects : require
uniform sampler2D Sampler0;
layout(location = 0) in vec2 screenUv;
layout(location = 0) out vec4 fragColor;
void main() {
vec2 stepUv = vec2(1.0, 0.0) / vec2(textureSize(Sampler0, 0));
vec3 color = vec3(0.0);
float total = 0.0;
for (int i = -30; i <= 30; i++) {
float w = exp(-float(i * i) / 288.0);
color += texture(Sampler0, screenUv + stepUv * float(i)).rgb * w;
total += w;
}
fragColor = vec4(color / total, 1.0);
}
