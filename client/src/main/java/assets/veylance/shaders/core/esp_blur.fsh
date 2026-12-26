#version 330
#extension GL_ARB_separate_shader_objects : require
#include <minecraft:dynamictransforms.glsl>
uniform sampler2D Sampler0;
layout(location = 0) in vec2 screenUv;
layout(location = 0) out vec4 fragColor;
vec4 load(vec2 uv) {
vec4 c = texture(Sampler0, uv);
return c * c;
}
vec4 fetch(vec2 uv, vec2 axis, vec2 size) {
vec2 t = 1.0 / size;
float p = dot(uv * size - 0.5, axis);
float base = floor(p), f = p - base;
vec2 c = uv + axis * ((base + 0.5) * dot(t, axis) - dot(uv, axis));
return mix(load(c), load(c + axis * t), f);
}
const float W[7] = float[7](1.0, 0.8824969, 0.6065307, 0.3246525, 0.1353353, 0.0439369, 0.0111090);
void main() {
vec2 size = vec2(textureSize(Sampler0, 0));
vec2 axis = abs(ModelOffset.x) > 0.0 ? vec2(1.0, 0.0) : vec2(0.0, 1.0);
vec2 stepUv = ModelOffset.xy / size;
vec4 sum = fetch(screenUv, axis, size) * W[0];
float weights = W[0];
for (int i = 1; i <= 6; i++) {
sum += (fetch(screenUv + stepUv * float(i), axis, size) + fetch(screenUv - stepUv * float(i), axis, size)) * W[i];
weights += 2.0 * W[i];
}
float noise = fract(52.9829189 * fract(dot(gl_FragCoord.xy + ModelOffset.z, vec2(0.06711056, 0.00583715))));
fragColor = sqrt(sum / weights) + (noise - 0.5) / 255.0;
}
