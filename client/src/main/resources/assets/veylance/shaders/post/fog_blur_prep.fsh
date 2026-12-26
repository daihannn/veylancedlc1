#version 330
#extension GL_ARB_separate_shader_objects : require
#include <minecraft:veylance_fogblur.glsl>
uniform sampler2D InSampler;
uniform sampler2D DepthSampler;
layout(std140) uniform SamplerInfo {
vec2 OutSize;
vec2 InSize;
vec2 DepthSize;
};
layout(location = 0) in vec2 texCoord;
layout(location = 0) out vec4 fragColor;
void main() {
float factor = fogBlurFactor(texture(DepthSampler, texCoord).r, texCoord, DepthSize.x / DepthSize.y);
fragColor = vec4(texture(InSampler, texCoord).rgb, factor);
}
