#version 330
#extension GL_ARB_separate_shader_objects : require
layout(std140) uniform DynamicTransforms {
mat4 ModelViewMat;
mat4 TextureMat;
vec4 ColorModulator;
vec3 ModelOffset;
};
uniform sampler2D Sampler0;
layout(location=0) in vec2 texUv;
layout(location=1) in vec4 tint;
layout(location=2) in vec2 localUv;
layout(location=3) flat in ivec2 shapeData;
layout(location=0) out vec4 fragColor;
void main() {
vec2 extent = 1.0 / max(fwidth(localUv), vec2(0.00001));
float radius = min(float(shapeData.x) / 16.0, min(extent.x, extent.y) * 0.5);
vec2 q = abs(localUv * extent - extent * 0.5) - (extent * 0.5 - radius);
float edge = length(max(q, 0.0)) + min(max(q.x, q.y), 0.0) - radius;
float coverage = clamp(0.5 - edge, 0.0, 1.0);
fragColor = texture(Sampler0, texUv) * tint;
fragColor.a *= coverage * ColorModulator.a;
if (fragColor.a <= 0.0) discard;
}
