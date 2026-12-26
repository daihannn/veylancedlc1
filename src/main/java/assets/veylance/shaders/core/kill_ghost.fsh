#version 330
#extension GL_ARB_separate_shader_objects : require
#include <minecraft:dynamictransforms.glsl>
layout(location = 0) in vec4 vertexColor;
layout(location = 1) in vec2 texCoord;
layout(location = 0) out vec4 fragColor;
void main() {
float mode = floor(texCoord.x / 2.0) * 2.0;
vec2 uv = vec2(texCoord.x - mode, texCoord.y);
vec2 inset = min(uv, 1.0 - uv);
float rim = 1.0 - smoothstep(0.0, 0.12, min(inset.x, inset.y));
float light;
vec3 rgb = vertexColor.rgb;
if (mode < 1.0) {
light = 0.1 + rim * 0.75;
rgb = mix(rgb, vec3(1.0), rim * 0.25);
} else if (mode < 3.0) {
light = 0.65 + rim * 0.35;
rgb = mix(rgb, vec3(1.0), rim * 0.3);
} else {
light = 1.0;
}
fragColor = vec4(rgb, vertexColor.a * light) * ColorModulator;
}
