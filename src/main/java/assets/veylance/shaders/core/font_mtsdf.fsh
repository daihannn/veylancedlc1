#version 330
#extension GL_ARB_separate_shader_objects : require
layout(std140) uniform DynamicTransforms {
mat4 ModelViewMat;
mat4 TextureMat;
vec4 ColorModulator;
vec3 ModelOffset;
};
uniform sampler2D Sampler0;
layout(location = 0) in vec2 atlasUv;
layout(location = 1) in vec4 glyphColor;
layout(location = 0) out vec4 fragColor;
float median3(vec3 value) {
return max(min(value.r, value.g), min(max(value.r, value.g), value.b));
}
float coverageAt(vec2 uv, float screenRange) {
float distanceValue = median3(texture(Sampler0, uv).rgb);
return clamp(screenRange * (distanceValue - 0.5) + 0.5, 0.0, 1.0);
}
void main() {
vec2 dx = dFdx(atlasUv);
vec2 dy = dFdy(atlasUv);
vec2 unitRange = vec2(12.0) / vec2(textureSize(Sampler0, 0));
float screenRange = max(0.5 * dot(unitRange,
1.0 / max(fwidth(atlasUv), vec2(0.000001))), 1.0);
float sampleRange = 2.0 * screenRange;
float coverage = 0.25 * (
coverageAt(atlasUv - 0.25 * dx - 0.25 * dy, sampleRange)
+ coverageAt(atlasUv + 0.25 * dx - 0.25 * dy, sampleRange)
+ coverageAt(atlasUv - 0.25 * dx + 0.25 * dy, sampleRange)
+ coverageAt(atlasUv + 0.25 * dx + 0.25 * dy, sampleRange));
if (coverage <= 0.0) {
discard;
}
fragColor = vec4(glyphColor.rgb, glyphColor.a * coverage);
fragColor.a *= ColorModulator.a;
}
