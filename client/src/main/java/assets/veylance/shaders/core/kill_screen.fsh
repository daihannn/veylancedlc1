#version 330
#extension GL_ARB_separate_shader_objects : require
#include <minecraft:dynamictransforms.glsl>
uniform sampler2D Sampler0;
layout(location = 0) in vec4 vertexColor;
layout(location = 1) in vec2 texCoord;
layout(location = 0) out vec4 fragColor;
void main() {
vec2 screenUv = gl_FragCoord.xy / (vec2(textureSize(Sampler0, 0)) * 4.0);
vec3 scene = texture(Sampler0, screenUv).rgb;
float gray = dot(scene, vec3(0.2126, 0.7152, 0.0722));
float vignette = smoothstep(0.95, 0.25, length((texCoord - 0.5) * vec2(1.3, 1.0)));
vec3 rgb = vec3(gray * (0.45 + 0.3 * vignette));
fragColor = vec4(rgb, vertexColor.a) * ColorModulator;
}
