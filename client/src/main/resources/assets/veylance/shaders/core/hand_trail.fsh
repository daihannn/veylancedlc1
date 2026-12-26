#version 330
#extension GL_ARB_separate_shader_objects : require
#include <minecraft:dynamictransforms.glsl>
uniform sampler2D Sampler0;
uniform sampler2D Sampler1;
layout(location = 0) in vec2 screenUv;
layout(location = 0) out vec4 fragColor;
float hash(vec2 p) {
vec3 q = fract(p.xyx * 0.1031);
q += dot(q, q.yzx + 33.33);
return fract((q.x + q.y) * q.z);
}
float noise(vec2 p) {
vec2 i = floor(p), f = fract(p);
f = f * f * f * (f * (f * 6.0 - 15.0) + 10.0);
return mix(mix(hash(i), hash(i + vec2(1.0, 0.0)), f.x), mix(hash(i + vec2(0.0, 1.0)), hash(i + vec2(1.0, 1.0)), f.x), f.y);
}
float fbm(vec2 p) {
return noise(p) * 0.6 + noise(p * 2.03 + 5.1) * 0.3 + noise(p * 4.11 + 1.7) * 0.1;
}
vec4 trail(vec2 uv) {
if (uv.x < 0.0 || uv.y < 0.0 || uv.x > 1.0 || uv.y > 1.0) return vec4(0.0);
return texture(Sampler0, uv);
}
void main() {
vec4 p0 = ModelViewMat[0], p1 = ModelViewMat[1], p2 = ModelViewMat[2];
float up = ModelViewMat[3].x < 0.0 ? -1.0 : 1.0;
vec2 size = vec2(textureSize(Sampler0, 0));
vec2 texel = 1.0 / size;
float time = p1.z;
vec4 hand = texture(Sampler1, screenUv);
if (p0.z <= 0.0) {
fragColor = hand;
return;
}
vec2 uv = screenUv - p0.xy;
vec2 q = screenUv * size / max(p2.y, 1.0);
float lift = p1.w * (1.0 - p2.z + 2.0 * p2.z * noise(q * 0.7 + vec2(0.0, -time * 1.3 * p1.y)));
vec2 carried = vec2(0.0, lift * up);
if (p1.x > 0.0) {
vec2 flow = vec2(fbm(q + vec2(0.0, -time * 0.5 * p1.y)) - 0.5, fbm(q * 1.3 + vec2(4.7, -time * 0.7 * p1.y)) - 0.5);
carried += flow * (p1.x * 2.6);
}
uv -= carried * texel;
float r = p0.w;
vec4 old = trail(uv) * 0.4
+ (trail(uv + vec2(r, 0.0) * texel) + trail(uv - vec2(r, 0.0) * texel)
+ trail(uv + vec2(0.0, r) * texel) + trail(uv - vec2(0.0, r) * texel)) * 0.15;
float left = max(old.a * p0.z - p2.x, 0.0);
old = old.a > 1.0e-4 ? old * (left / old.a) : vec4(0.0);
if (dot(p0.xy, p0.xy) > 1.0e-8) {
for (int i = 1; i <= 8; i++) {
vec4 s = texture(Sampler1, screenUv - p0.xy * (float(i) / 8.0));
hand = max(hand, s * (1.0 - float(i) / 10.0));
}
}
fragColor = hand + old * (1.0 - hand.a);
}
