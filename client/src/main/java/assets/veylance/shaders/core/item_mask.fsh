#version 330
#extension GL_ARB_separate_shader_objects : require
uniform sampler2D Sampler0;
uniform sampler2D Sampler1;
layout(location = 0) in vec2 screenUv;
layout(location = 0) out vec4 fragColor;
const vec3 ITEM = vec3(4.0, 5.0, 6.0) / 255.0;
void main() {
vec2 texel = 1.0 / vec2(textureSize(Sampler0, 0));
float coverage = 0.0;
vec3 color = vec3(0.0);
for (int y = 0; y < 4; y++) {
for (int x = 0; x < 4; x++) {
vec2 at = screenUv + (vec2(float(x), float(y)) - 1.5) * 0.5 * texel;
vec4 c = texture(Sampler0, at);
if (c.a > 0.0 && all(lessThan(abs(c.rgb - ITEM), vec3(0.002)))) {
coverage += 1.0;
color += texture(Sampler1, at).rgb;
}
}
}
vec3 average = coverage > 0.0 ? color / coverage : vec3(0.0);
coverage /= 16.0;
fragColor = vec4(average * coverage, coverage);
}
