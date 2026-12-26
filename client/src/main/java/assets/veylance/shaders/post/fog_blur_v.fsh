#version 330
#extension GL_ARB_separate_shader_objects : require
#include <minecraft:veylance_fogblur.glsl>
uniform sampler2D InSampler;
layout(std140) uniform SamplerInfo {
vec2 OutSize;
vec2 InSize;
};
layout(location = 0) in vec2 texCoord;
layout(location = 0) out vec4 fragColor;
void main() {
vec4 base = texture(InSampler, texCoord);
float centre = base.a;
float radius = min(centre * fogBlurStrength() * 1.1, 18.0);
if (radius < 0.3) {
fragColor = base;
return;
}
int taps = clamp(int(ceil(radius * 0.5)), 1, 9);
float spacing = radius / float(taps);
float jitter = fract(52.9829189 * fract(dot(gl_FragCoord.xy, vec2(0.06711056, 0.00583715)))) - 0.5;
vec2 stride = vec2(0.0, 1.0) / InSize * spacing;
vec3 sum = base.rgb;
float total = 1.0;
for (int i = 1; i <= taps; i++) {
float offset = float(i) + jitter * 0.9;
float t = offset / float(taps);
float w = exp(-t * t * 2.6);
for (int side = 0; side < 2; side++) {
vec2 uv = texCoord + stride * offset * (side == 0 ? 1.0 : -1.0);
vec4 s = texture(InSampler, uv);
float k = w * mix(0.06, 1.0, smoothstep(centre - 0.35, centre - 0.05, s.a));
sum += s.rgb * k;
total += k;
}
}
fragColor = vec4(sum / total, centre);
}
