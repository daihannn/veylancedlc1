#version 330
#extension GL_ARB_separate_shader_objects : require

#include <minecraft:fog.glsl>
#include <minecraft:dynamictransforms.glsl>
#include <minecraft:globals.glsl>
#include <minecraft:projection.glsl>

layout(location = 0) in vec3 Position;

layout(location = 0) out float sphericalVertexDistance;
layout(location = 1) out float cylindricalVertexDistance;
layout(location = 2) out vec3 skyDirection;
layout(location = 3) out float skyTop;

void main() {
    vec3 pos = Position;
    bool top = Position.y > 0.0;
    if (top && ((UseRgss >> 4) & 15) != 0) {
        pos.y -= clamp(length(Position.xz) / 512.0, 0.0, 1.0) * 176.0;
    }
    gl_Position = ProjMat * ModelViewMat * vec4(pos, 1.0);

    sphericalVertexDistance = fog_spherical_distance(Position);
    cylindricalVertexDistance = fog_cylindrical_distance(Position);
    skyDirection = pos;
    skyTop = top ? 1.0 : 0.0;
}
