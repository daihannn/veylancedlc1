#version 330
#extension GL_ARB_separate_shader_objects : require
uniform sampler2D Sampler0;
layout(location = 0) in vec2 screenUv;
layout(location = 0) out vec4 fragColor;
const vec3 ARMOR = vec3(1.0, 2.0, 3.0) / 255.0;
const vec3 ITEM = vec3(4.0, 5.0, 6.0) / 255.0;
void main() {
vec2 texel = 1.0 / vec2(textureSize(Sampler0, 0));
float coverage = 0.0, bodies = 0.0;
vec3 color = vec3(0.0);
for (int i = 0; i < 4; i++) {
vec4 c = texture(Sampler0, screenUv + (vec2(float(i & 1), float(i >> 1)) - 0.5) * texel);
if (c.a <= 0.0) continue;
if (all(lessThan(abs(c.rgb - ITEM), vec3(0.002)))) continue;
coverage += 0.25;
if (all(lessThan(abs(c.rgb - ARMOR), vec3(0.002)))) continue;
color += c.rgb;
bodies += 1.0;
}
#ifdef FILL_ONLY
fragColor = vec4(sqrt(bodies * 0.25));
#else
vec3 average = bodies > 0.0 ? color / bodies : vec3(1.0);
fragColor = sqrt(vec4(average * coverage, coverage));
#endif
}
