#version 330
#extension GL_ARB_separate_shader_objects : require
#include <minecraft:globals.glsl>
#include <minecraft:dynamictransforms.glsl>
uniform sampler2D Sampler0;
uniform sampler2D Sampler1;
uniform sampler2D Sampler2;
layout(location = 0) in vec2 screenUv;
layout(location = 0) out vec4 fragColor;
const vec3 ITEM = vec3(4.0, 5.0, 6.0) / 255.0;
float item(vec2 uv) {
vec4 c = texture(Sampler0, uv);
return c.a > 0.0 && all(lessThan(abs(c.rgb - ITEM), vec3(0.002))) ? 1.0 : 0.0;
}
vec4 fetch(sampler2D tex, vec2 uv) {
vec2 size = vec2(textureSize(tex, 0));
vec2 p = uv * size - 0.5;
vec2 base = floor(p), f = p - base;
vec2 t = 1.0 / size;
vec2 c = (base + 0.5) * t;
vec4 a = texture(tex, c), b = texture(tex, c + vec2(t.x, 0.0));
vec4 d = texture(tex, c + vec2(0.0, t.y)), e = texture(tex, c + t);
return mix(mix(a, b, f.x), mix(d, e, f.x), f.y);
}
float hash(vec2 p) {
p = fract(p * vec2(123.34, 456.21));
p += dot(p, p + 45.32);
return fract(p.x * p.y);
}
float edge(vec2 uv, vec2 texel) {
float own = item(uv);
float near = 0.0;
for (int i = 0; i < 8; i++) {
float a = float(i) * 0.785398;
near += item(uv + vec2(cos(a), sin(a)) * texel * 1.5);
}
near /= 8.0;
return own > 0.5 ? smoothstep(0.0, 0.5, 1.0 - near) : smoothstep(0.0, 0.4, near) * 0.85;
}
vec3 tone(vec3 light) { return 1.0 - exp(-light); }
void main() {
vec4 p = ModelViewMat[0];
float brightness = p.y, fillOpacity = p.z;
bool own = p.w > 0.5;
vec3 theme = ColorModulator.rgb;
float time = GameTime * 1200.0;
vec2 texel = 1.0 / vec2(textureSize(Sampler0, 0));
vec4 blurred = fetch(Sampler1, screenUv);
vec3 average = blurred.a > 0.002 ? blurred.rgb / blurred.a : theme;
vec3 tint = own ? normalize(average + 0.05) * 1.6 : theme;
if (p.x < 0.5) {
float burst = step(0.6, hash(vec2(floor(time * 6.0), 3.1)));
float row = floor(screenUv.y * 120.0);
float tear = (hash(vec2(row, floor(time * 14.0))) - 0.5) * step(0.8, hash(vec2(row * 0.37, floor(time * 7.0))));
vec2 uv = screenUv + vec2(tear * 0.012 * (0.3 + burst), 0.0);
float body = item(uv);
float line = edge(uv, texel);
vec2 shift = vec2((2.0 + 5.0 * burst) * texel.x * (hash(vec2(floor(time * 9.0), 1.7)) > 0.5 ? 1.0 : -1.0), 0.0);
float ghost = edge(uv + shift, texel) * (1.0 - body);
if (body + line + ghost < 0.001 && blurred.a < 0.003) discard;
vec3 scene = texture(Sampler2, uv).rgb;
float scan = 0.88 + 0.12 * sin(screenUv.y * 900.0 + time * 20.0);
float flicker = 0.9 + 0.1 * step(0.5, hash(vec2(floor(time * 20.0), 7.7)));
vec3 pale = mix(own ? scene : vec3(dot(scene, vec3(0.3, 0.55, 0.15))) * tint, vec3(1.0), 0.35);
vec3 light = (line * mix(tint, vec3(1.0), 0.65) * 1.8 + ghost * tint * 0.9
+ pow(blurred.a, 0.9) * tint * 0.35) * brightness * flicker;
float cover = body * fillOpacity;
fragColor = vec4(tone(light) + pale * cover * scan, cover);
return;
}
float body = item(screenUv);
float rim = edge(screenUv, texel) * body;
float halo = pow(clamp(blurred.a * 1.6, 0.0, 1.0), 0.7) * (1.0 - body);
float wisps = 0.0;
for (int i = 1; i <= 5; i++) {
float k = float(i) / 5.0;
vec2 drift = vec2(sin(time * 1.3 + screenUv.y * 40.0 + k * 3.0) * 0.004 * k, 0.018 * k);
wisps += fetch(Sampler1, screenUv + drift).a * (1.0 - k) * 0.35;
}
wisps *= 1.0 - body;
if (body < 0.001 && halo < 0.003 && wisps < 0.003) discard;
float pulse = 0.85 + 0.15 * sin(time * 3.0);
vec3 light = (tint * halo * 0.9 * pulse + mix(tint, vec3(1.0), 0.5) * rim * 0.9 + tint * wisps) * brightness;
vec3 scene = texture(Sampler2, screenUv).rgb;
float cover = body * fillOpacity * 0.35;
fragColor = vec4(tone(light) + mix(scene, tint, 0.35) * cover, cover);
}
