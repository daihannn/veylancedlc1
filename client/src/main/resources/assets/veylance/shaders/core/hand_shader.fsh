#version 330
#extension GL_ARB_separate_shader_objects : require
#include <minecraft:dynamictransforms.glsl>
uniform sampler2D Sampler0;
uniform sampler2D Sampler1;
uniform sampler2D Sampler2;
layout(location = 0) in vec2 screenUv;
layout(location = 0) out vec4 fragColor;
float hash(vec2 p) {
vec3 q = fract(p.xyx * 0.1031);
q += dot(q, q.yzx + 33.33);
return fract((q.x + q.y) * q.z);
}
float noise(vec2 p) {
vec2 i = floor(p), f = fract(p);
f = f * f * (3.0 - 2.0 * f);
return mix(mix(hash(i), hash(i + vec2(1.0, 0.0)), f.x), mix(hash(i + vec2(0.0, 1.0)), hash(i + vec2(1.0, 1.0)), f.x), f.y);
}
float fbm(vec2 p) {
return noise(p) * 0.55 + noise(p * 2.1 + 3.7) * 0.3 + noise(p * 4.3 + 8.1) * 0.15;
}
vec4 smoothAt(sampler2D tex, vec2 uv) {
vec2 size = vec2(textureSize(tex, 0));
vec2 st = uv * size - 0.5;
vec2 i = floor(st), f = st - i;
vec2 f2 = f * f, f3 = f2 * f;
vec2 w0 = (1.0 - 3.0 * f + 3.0 * f2 - f3) / 6.0, w1 = (4.0 - 6.0 * f2 + 3.0 * f3) / 6.0;
vec2 w3 = f3 / 6.0, w2 = 1.0 - w0 - w1 - w3;
vec2 g0 = w0 + w1, g1 = w2 + w3;
vec2 a = (i + w1 / g0 - 0.5) / size, b = (i + w3 / g1 + 1.5) / size;
return g0.y * (g0.x * texture(tex, vec2(a.x, a.y)) + g1.x * texture(tex, vec2(b.x, a.y)))
+ g1.y * (g0.x * texture(tex, vec2(a.x, b.y)) + g1.x * texture(tex, vec2(b.x, b.y)));
}
bool handAt(vec2 uv) { return texture(Sampler0, uv).r > 0.0; }
vec3 unpremultiply(vec4 c, vec3 fallback) {
vec3 own = c.a > 1.0e-4 ? clamp(c.rgb / c.a, 0.0, 1.0) : fallback;
return mix(fallback, own, smoothstep(0.03, 0.2, c.a));
}
vec3 soft(vec3 light) { return vec3(1.0) - exp(-light); }
void main() {
vec4 p0 = ModelViewMat[0], p1 = ModelViewMat[1], p2 = ModelViewMat[2];
float up = ModelViewMat[3].x < 0.0 ? -1.0 : 1.0;
float mode = p0.x, time = p0.y, intensity = ColorModulator.a;
vec3 first = ColorModulator.rgb, second = p1.rgb;
bool itemColors = p1.w > 0.5;
bool inside = handAt(screenUv);
vec4 glow = max(smoothAt(Sampler1, screenUv), vec4(0.0));
vec4 sharp = max(smoothAt(Sampler2, screenUv), vec4(0.0));
vec2 aspect = vec2(vec2(textureSize(Sampler0, 0)).x / vec2(textureSize(Sampler0, 0)).y, 1.0);
float grain = (fract(52.9829189 * fract(dot(gl_FragCoord.xy, vec2(0.06711056, 0.00583715)))) - 0.5) / 255.0;
if (mode < 0.5) {
if (inside) discard;
float body = clamp(sharp.a * 0.55 + glow.a * 0.8, 0.0, 1.0);
if (body < 0.003) discard;
float n = fbm(screenUv * aspect * 5.0 + vec2(time * 0.05, -time * 0.22 * up));
float m = fbm(screenUv * aspect * 11.0 + vec2(-time * 0.09, -time * 0.4 * up) + 7.3);
float wisps = smoothstep(0.25, 0.85, n * 0.7 + m * 0.3);
float density = clamp(body * (0.35 + 0.8 * wisps) * p2.z * intensity * 0.55, 0.0, 0.55) * smoothstep(0.003, 0.06, body);
vec3 theme = mix(first, second, smoothstep(0.2, 0.8, m));
vec3 tint = itemColors ? unpremultiply(glow, theme) : theme;
float shade = 0.75 + 0.35 * n;
vec3 color = mix(vec3(0.5 * shade), tint * shade, 0.82);
if (density < 0.003) discard;
fragColor = vec4(color * density + grain, density);
return;
}
if (mode < 1.5) {
vec2 px = 1.0 / vec2(textureSize(Sampler0, 0));
float width = max(p0.z, 1.0), differ = 0.0;
for (int i = 0; i < 12; i++) {
float angle = float(i) * 0.5235988;
vec2 dir = vec2(cos(angle), sin(angle));
if (handAt(screenUv + dir * width * px) != inside) differ += 1.0;
if (handAt(screenUv + dir * width * 0.5 * px) != inside) differ += 1.0;
}
float edge = differ / 24.0;
float tube = smoothstep(0.02, 0.4, edge);
float core = smoothstep(0.3, 0.5, edge) * (inside ? 0.5 : 1.0);
float g = clamp(glow.a, 0.0, 1.0);
float halo = inside ? 0.0 : g * g * (3.0 - 2.0 * g) * p2.w * 0.4;
float streak = inside ? 0.0 : clamp(sharp.a, 0.0, 1.0) * 0.3;
float flow = fract(dot(screenUv * aspect, vec2(0.7, 1.0)) * 1.4 - time * p0.w * 0.35);
vec3 theme = mix(first, second, 0.5 + 0.5 * sin(flow * 6.2831853));
vec3 tone = itemColors ? unpremultiply(glow, theme) : theme;
vec3 light = soft((tone * (tube + halo + streak) + mix(tone, vec3(1.0), 0.45) * core * 0.7) * intensity);
float cover = max(light.r, max(light.g, light.b));
if (inside && p2.x > 0.5) {
vec3 tint = tone * (0.8 + 0.25 * screenUv.y);
float a = p2.y;
fragColor = vec4(tint * a + light * (1.0 - 0.5 * a), clamp(a + cover * 0.5, 0.0, 1.0));
return;
}
if (cover < 0.003) discard;
fragColor = vec4(max(light + grain, 0.0), cover * 0.55);
return;
}
if (inside) discard;
float heat = sharp.a * 1.1 + glow.a * 0.3;
if (heat < 0.004) discard;
float n = fbm(vec2(screenUv.x * aspect.x * 22.0, screenUv.y * 15.0 - time * 3.2 * up));
float flicker = fbm(vec2(screenUv.x * aspect.x * 7.0 + 3.1, screenUv.y * 5.0 - time * 1.6 * up));
heat *= 0.5 + 1.0 * n * (0.7 + 0.6 * flicker);
vec3 base = itemColors ? unpremultiply(sharp, first) : first;
vec3 hot = itemColors ? mix(base, vec3(1.0), 0.35) : second;
vec3 color = heat < 0.6 ? mix(base * 0.5, hot, heat / 0.6) : mix(hot, vec3(1.0, 0.97, 0.9), clamp((heat - 0.6) / 0.7, 0.0, 1.0));
vec3 light = soft((color * clamp(heat, 0.0, 1.4) + base * glow.a * 0.25) * intensity);
if (max(light.r, max(light.g, light.b)) < 0.003) discard;
fragColor = vec4(max(light + grain, 0.0), 0.0);
}
