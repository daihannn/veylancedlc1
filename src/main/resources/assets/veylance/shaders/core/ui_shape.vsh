#version 330
#extension GL_ARB_separate_shader_objects : require
layout(std140) uniform DynamicTransforms {
mat4 ModelViewMat;
mat4 TextureMat;
vec4 ColorModulator;
vec3 ModelOffset;
};
layout(std140) uniform Projection {
mat4 ProjMat;
};
layout(location = 0) in vec3 Position;
layout(location = 1) in vec2 UV0;
layout(location = 2) in vec4 Color;
layout(location = 0) out vec2 localUv;
layout(location = 1) out vec4 params;
layout(location = 2) out vec2 backdropUv;
void main() {
gl_Position = ProjMat * ModelViewMat * vec4(Position, 1.0);
backdropUv = gl_Position.xy / gl_Position.w * 0.5 + 0.5;
localUv = UV0;
params = Color;
}
