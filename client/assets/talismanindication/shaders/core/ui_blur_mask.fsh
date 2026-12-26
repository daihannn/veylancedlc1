#version 330
#extension GL_ARB_separate_shader_objects : require

uniform sampler2D Sampler0;
uniform sampler2D Sampler1;

layout(location = 0) in vec2 maskUv;
layout(location = 1) in vec2 screenUv;
layout(location = 2) in vec4 vertexColor;

layout(location = 0) out vec4 fragColor;

void main() {
    float alpha = texture(Sampler0, maskUv).a * vertexColor.a;
    if (alpha <= 0.0) discard;
    fragColor = vec4(texture(Sampler1, screenUv).rgb, alpha);
}
