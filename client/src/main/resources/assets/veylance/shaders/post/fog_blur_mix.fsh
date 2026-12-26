#version 330
#extension GL_ARB_separate_shader_objects : require
#include <minecraft:veylance_fogblur.glsl>
uniform sampler2D OrigSampler;
uniform sampler2D BlurSampler;
uniform sampler2D DepthSampler;
layout(std140) uniform SamplerInfo {
vec2 OutSize;
vec2 OrigSize;
vec2 BlurSize;
vec2 DepthSize;
};
layout(location = 0) in vec2 texCoord;
layout(location = 0) out vec4 fragColor;
void main() {
vec4 orig = texture(OrigSampler, texCoord);
float factor = fogBlurFactor(texture(DepthSampler, texCoord).r, texCoord, OutSize.x / OutSize.y);
if (factor <= 0.0) {
fragColor = orig;
return;
}
fragColor = vec4(mix(orig.rgb, texture(BlurSampler, texCoord).rgb, smoothstep(0.0, 0.15, factor)), orig.a);
}
