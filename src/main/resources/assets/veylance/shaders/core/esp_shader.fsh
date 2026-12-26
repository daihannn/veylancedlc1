#version 330
#extension GL_ARB_separate_shader_objects : require
#include <minecraft:dynamictransforms.glsl>
uniform sampler2D Sampler0;
uniform sampler2D Sampler1;
uniform sampler2D Sampler2;
uniform sampler2D Sampler3;
layout(location = 0) in vec2 screenUv;
layout(location = 0) out vec4 fragColor;
const float TAU = 6.2831853;
const vec3 ARMOR = vec3(1.0, 2.0, 3.0) / 255.0;
const vec3 ITEM = vec3(4.0, 5.0, 6.0) / 255.0;
const vec3 MATE = vec3(0.0, 1.0, 0.0);
const vec3 MATE_COLOR = vec3(0.30, 0.90, 0.48);
const vec3 MATE_ACCENT = vec3(0.62, 1.0, 0.70);
struct Esp {
vec2 uv;
vec2 p;
vec2 q;
vec2 qp;
float qw;
float zoom;
vec2 sq[4];
float sw[4];
float sz[4];
vec2 o;
vec2 op;
float ow;
float oz;
vec2 texel;
float px;
float scale;
float time;
bool near;
bool inside;
bool body;
float sd;
float reach;
float seam;
float glow;
float depth;
vec3 color;
vec3 accent;
float mate;
bool outline;
float fill;
float brightness;
float glowStrength;
float glowRadius;
};
vec3 turnByQuat(vec4 q, vec3 v) {
return v + 2.0 * cross(q.xyz, cross(q.xyz, v) + q.w * v);
}
vec3 viewRay(vec2 uv) {
vec4 rot = ModelViewMat[3];
if (dot(rot, rot) < 0.5) return vec3(0.0);
vec2 ndc = uv * 2.0 - 1.0;
return normalize(turnByQuat(rot, vec3(ndc.x * ModelOffset.z, ndc.y * ColorModulator.a, -1.0)));
}
vec2 skySpace(vec3 d, vec2 uv, vec2 size, float scale, out vec2 polar, out float polarWeight) {
polar = vec2(0.0);
polarWeight = 0.0;
if (dot(d, d) < 0.5) return uv * size / scale;
float elevation = asin(clamp(d.y, -1.0, 1.0));
float azimuth = atan(-d.x, d.z);
float turn = azimuth - ModelOffset.x;
turn -= TAU * floor(turn / TAU + 0.5);
float k = 0.5 * size.y / (ModelOffset.y * scale);
polarWeight = smoothstep(0.72, 0.98, abs(elevation));
if (polarWeight > 0.0) {
polar = (1.5707963 - abs(elevation)) * k * vec2(cos(azimuth), sin(azimuth));
if (elevation > 0.0) polar += vec2(7919.0, 3571.0);
}
return vec2(ModelOffset.x + turn, elevation) * k;
}
bool anchorPlane(vec4 a, vec3 d, out vec2 plane) {
plane = vec2(0.0);
if (a.z <= 0.0 || dot(d, d) < 0.5) return false;
float level = cos(a.y);
vec3 center = vec3(-sin(a.x) * level, sin(a.y), cos(a.x) * level);
vec3 right = vec3(-cos(a.x), 0.0, -sin(a.x));
vec3 up = cross(right, center);
float facing = dot(d, center);
if (facing <= 0.05) return false;
plane = vec2(dot(d, right), dot(d, up)) / facing;
return true;
}
vec2 anchorSpace(vec4 a, vec2 plane, float focal, float scale, float lo, float hi, out float zoom) {
float unit = 150.0 * scale / focal;
float extent = clamp(a.z, lo * unit, hi * unit);
zoom = extent / unit;
return plane * (150.0 / extent) + a.w * vec2(1.0, 0.618);
}
bool targetSpace(vec3 silhouette, vec3 d, vec2 size, float scale, out vec2 q, out float zoom) {
ivec3 bits = ivec3(floor(silhouette * 255.0 + 0.5)) & ivec3(1);
int slot = bits.r * 4 + bits.g * 2 + bits.b;
if (slot < 1 || slot > 4) return false;
vec4 a = TextureMat[slot - 1];
vec2 plane;
if (!anchorPlane(a, d, plane)) return false;
q = anchorSpace(a, plane, 0.5 * size.y / ColorModulator.a, scale, 0.4, 1000.0, zoom);
return true;
}
void nearSpaces(inout Esp e, vec3 d, vec2 size) {
float focal = 0.5 * size.y / ColorModulator.a;
float effects = 4.0 * e.glowRadius + 24.0 * e.scale;
vec2 space[2] = vec2[2](vec2(0.0), vec2(0.0));
float zoom[2] = float[2](1.0, 1.0);
float near[2] = float[2](0.0, 0.0);
float pull[2] = float[2](0.0, 0.0);
for (int i = 0; i < 4; i++) {
vec4 a = TextureMat[i];
vec2 plane;
if (!anchorPlane(a, d, plane)) continue;
float extent = a.z * focal;
float r = length(plane * focal / vec2(0.5 * extent + effects, extent + effects));
float u = 1.0 - smoothstep(1.0, 1.5, r);
if (u <= 0.0) continue;
float z;
vec2 q = anchorSpace(a, plane, focal, e.scale, 0.6, 2.5, z);
float share = u / (r * r * r * r + 0.001);
if (share > pull[0]) {
space[1] = space[0]; zoom[1] = zoom[0]; near[1] = near[0]; pull[1] = pull[0];
space[0] = q; zoom[0] = z; near[0] = u; pull[0] = share;
} else if (share > pull[1]) {
space[1] = q; zoom[1] = z; near[1] = u; pull[1] = share;
}
}
float owned = max(near[0], near[1]);
float split = pull[0] + pull[1];
e.sq[0] = space[0]; e.sz[0] = zoom[0]; e.sw[0] = split > 0.0 ? owned * pull[0] / split : 0.0;
e.sq[1] = space[1]; e.sz[1] = zoom[1]; e.sw[1] = split > 0.0 ? owned * pull[1] / split : 0.0;
e.sq[2] = e.q; e.sz[2] = 1.0; e.sw[2] = (1.0 - owned) * (1.0 - e.qw);
e.sq[3] = e.qp; e.sz[3] = 1.0; e.sw[3] = (1.0 - owned) * e.qw;
}
vec4 fetchField(sampler2D tex, vec2 uv) {
vec2 size = vec2(textureSize(tex, 0));
vec2 p = uv * size - 0.5;
vec2 base = floor(p), f = p - base;
vec2 t = 1.0 / size;
vec2 c = (base + 0.5) * t;
vec4 a = texture(tex, c), b = texture(tex, c + vec2(t.x, 0.0));
vec4 d = texture(tex, c + vec2(0.0, t.y)), e = texture(tex, c + t);
return mix(mix(a * a, b * b, f.x), mix(d * d, e * e, f.x), f.y);
}
float glowAt(vec2 uv) {
return fetchField(Sampler1, uv).a;
}
float depthAt(vec2 uv) {
return clamp((fetchField(Sampler3, uv).a - 0.5) * 2.0, 0.0, 1.0);
}
vec2 kind(vec4 c) {
if (c.a <= 0.0 || all(lessThan(abs(c.rgb - ITEM), vec3(0.002)))) return vec2(0.0);
return vec2(1.0, all(lessThan(abs(c.rgb - ARMOR), vec3(0.002))) ? 0.0 : 1.0);
}
float hash12(vec2 p) {
vec3 q = fract(vec3(p.xyx) * 0.1031);
q += dot(q, q.yzx + 33.33);
return fract((q.x + q.y) * q.z);
}
vec2 hash22(vec2 p) {
vec3 q = fract(vec3(p.xyx) * vec3(0.1031, 0.1030, 0.0973));
q += dot(q, q.yzx + 33.33);
return fract((q.xx + q.yz) * q.zy);
}
float noise(vec2 p) {
vec2 i = floor(p), f = p - i;
vec2 u = f * f * f * (f * (f * 6.0 - 15.0) + 10.0);
float a = hash12(i), b = hash12(i + vec2(1.0, 0.0));
float c = hash12(i + vec2(0.0, 1.0)), d = hash12(i + vec2(1.0, 1.0));
return mix(mix(a, b, u.x), mix(c, d, u.x), u.y);
}
float fbm(vec2 p) {
const mat2 turn = mat2(1.6, 1.2, -1.2, 1.6);
float sum = 0.0, amp = 0.5;
for (int i = 0; i < 4; i++) {
sum += amp * noise(p);
p = turn * p + 17.3;
amp *= 0.5;
}
return sum / 0.9375;
}
vec3 hue(float h) {
return clamp(abs(fract(h + vec3(0.0, 2.0, 1.0) / 3.0) * 6.0 - 3.0) - 1.0, 0.0, 1.0);
}
vec3 tone(vec3 light) {
return 1.0 - exp(-light);
}
float luma(vec3 c) {
return dot(c, vec3(0.2126, 0.7152, 0.0722));
}
float borderBand(Esp e, float inner, float outer) {
inner = min(inner, e.reach - 0.75);
outer = min(outer, e.reach - 0.75);
return smoothstep(-inner - 0.6, -inner + 0.6, e.sd) * (1.0 - smoothstep(outer - 0.6, outer + 0.6, e.sd));
}
Esp build() {
Esp e;
vec4 a = ModelViewMat[0], b = ModelViewMat[1];
vec2 size = vec2(textureSize(Sampler0, 0));
vec2 texel = 1.0 / size;
e.uv = screenUv;
e.p = vec2(screenUv.x * size.x / size.y, screenUv.y);
vec3 ray = viewRay(screenUv);
e.q = skySpace(ray, screenUv, size, b.z, e.qp, e.qw);
e.zoom = 1.0;
e.px = 1.0 / size.y;
e.texel = texel;
e.scale = b.z;
e.time = b.w;
e.outline = a.y > 0.5;
e.fill = a.z;
e.brightness = a.w;
e.glowStrength = b.x;
e.glowRadius = b.y;
nearSpaces(e, ray, size);
vec4 own = texture(Sampler0, screenUv);
vec2 self = kind(own);
e.inside = self.x > 0.5;
e.body = self.y > 0.5;
e.o = e.q;
e.op = e.qp;
e.ow = e.qw;
e.oz = 1.0;
if (e.body) {
vec2 q;
float zoom;
if (targetSpace(own.rgb, ray, size, b.z, q, zoom)) {
e.o = q;
e.ow = 0.0;
e.oz = zoom;
}
}
vec4 field = fetchField(Sampler1, screenUv);
e.glow = field.a;
e.near = e.inside || e.glow > 0.000002;
vec3 team = e.body ? own.rgb : clamp(field.rgb / max(field.a, 0.000001), 0.0, 1.0);
bool teamColors = a.x > 0.5;
e.color = teamColors ? team : ColorModulator.rgb;
e.accent = teamColors ? mix(team, vec3(1.0), 0.35) : ModelViewMat[2].rgb;
e.mate = e.near ? 1.0 - smoothstep(0.06, 0.3, distance(team, MATE)) : 0.0;
e.color = mix(e.color, MATE_COLOR, e.mate);
e.accent = mix(e.accent, MATE_ACCENT, e.mate);
e.depth = e.body ? depthAt(screenUv) : 0.0;
int reach = int(clamp(ceil(1.5 * e.scale + 1.0), 2.0, 5.0));
e.reach = float(reach) + 0.5;
e.sd = e.inside ? -e.reach : e.reach;
e.seam = e.reach;
if (e.near) {
float sigma = 1.1 * e.scale;
float spread = 0.5 / (sigma * sigma);
float weights = 0.0, covered = 0.0, seam = e.reach;
for (int y = -reach; y <= reach; y++) {
for (int x = -reach; x <= reach; x++) {
vec2 o = vec2(float(x), float(y));
float r2 = dot(o, o);
if (r2 > e.reach * e.reach) continue;
vec2 k = kind(texture(Sampler0, screenUv + o * texel));
float w = exp(-r2 * spread);
weights += w;
covered += w * k.x;
if (e.body && k.x > 0.5 && k.y < 0.5) seam = min(seam, length(max(abs(o) - 0.5, 0.0)));
}
}
float c = clamp(covered / weights, 0.002, 0.998);
e.sd = clamp(-sigma * log(c / (1.0 - c)) / 1.702, -e.reach, e.reach);
e.seam = seam;
}
return e;
}
#if defined(MODE_NEON)
const vec2 NEON_LIGHT = vec2(-0.6, 0.8);
vec3 neonDeep(vec3 c) {
vec3 d = pow(max(c, vec3(0.0)), vec3(1.8));
float top = max(c.r, max(c.g, c.b));
return d * (top / max(max(d.r, max(d.g, d.b)), 0.001));
}
vec3 neonTone(vec3 v) {
float m = max(v.r, max(v.g, v.b));
return m > 0.0001 ? v * ((1.0 - exp(-m)) / m) : v;
}
float neonFlow(vec2 at, float time) {
return 0.5 + 0.5 * sin(TAU * (dot(at, vec2(0.62, 0.78)) * 1.15 - fract(time * 0.07)));
}
float neonGlint(vec2 at, float time) {
float sweepX = (fract(dot(at, vec2(0.86, -0.5)) * 0.28 - fract(time * 0.14)) - 0.5) / 0.28;
return exp(-sweepX * sweepX * 700.0) + 0.3 * exp(-sweepX * sweepX * 90.0);
}
vec4 shade(Esp e) {
if (!e.near) return vec4(0.0);
float s = e.scale;
float b = e.brightness;
float dim = 0.55 + 0.45 * min(b, 1.0);
float flow = 0.0, glint = 0.0;
for (int k = 0; k < 4; k++) {
if (e.sw[k] <= 0.0) continue;
flow += e.sw[k] * neonFlow(e.sq[k] / 1080.0, e.time);
glint += e.sw[k] * neonGlint(e.sq[k] / 1080.0, e.time);
}
vec3 tint = mix(e.color, e.accent, flow);
vec3 deep = neonDeep(tint);
vec3 hot = mix(tint, vec3(1.0), 0.72);
float even = clamp(0.8 / (0.3 + luma(deep)), 0.6, 1.4);
vec3 paint = vec3(0.0);
float cover = 0.0;
vec3 light = vec3(0.0);
if (e.body && e.fill > 0.0) {
float rim = 1.0 - e.depth;
float fres = rim * rim;
float bevel = 0.0;
if (e.depth < 0.995) {
float toward = depthAt(e.uv + NEON_LIGHT * e.texel * 3.0 * s);
bevel = clamp((e.depth - toward) * 3.0, -1.0, 1.0);
}
float lit = max(bevel, 0.0), sunk = max(-bevel, 0.0);
cover = min(0.96, pow(e.fill, 0.8) * mix(0.95, 1.35, fres)) * (0.6 + 0.4 * min(b, 1.0));
vec3 glass = mix(deep * 0.68, mix(deep, tint, 0.55), fres) * (1.0 + 0.5 * lit - 0.3 * sunk);
paint = glass * cover * dim;
float edge = exp(-max(-e.sd - 0.5, 0.0) / (1.2 * s));
float seam = 1.0 - smoothstep(0.5, 1.5, e.seam);
light += deep * e.fill * (0.1 + 1.0 * fres * rim) * even;
light += tint * e.fill * 1.1 * edge * even;
light += hot * e.fill * (seam * 0.6 + lit * 0.45 + glint * (0.3 + 0.8 * fres + 0.5 * edge));
}
if (!e.inside && e.glowStrength > 0.0) {
float g = clamp(e.glow * 2.0, 0.0, 1.0);
float enclosed = smoothstep(0.6, 0.95, e.glow);
float tight = g * g * g;
float wide = pow(g, 0.75);
float hug = 1.0 - smoothstep(0.0, e.reach - 0.5, e.sd);
hug *= hug;
float k = (1.0 - 0.65 * enclosed) * e.glowStrength * (1.0 + 0.5 * glint);
light += (deep * (1.3 * tight + 0.5 * wide) + mix(deep, tint, 0.6) * 1.2 * hug) * k * even;
float veil = min(0.5, (0.25 * tight + 0.08 * wide + 0.25 * hug) * k);
paint = deep * veil;
cover = veil;
}
vec3 under = paint + neonTone(light * b);
vec3 top = vec3(0.0);
float topA = 0.0;
if (e.outline) {
float d = e.sd - 0.35 * s;
float hw = 1.15 * s;
topA = 1.0 - smoothstep(hw - 0.6, hw + 0.6, abs(d));
float x = clamp(abs(d) / hw, 0.0, 1.0);
float gain = mix(dim, b, 0.5);
vec3 tube = neonTone(deep * 2.4 * gain);
vec3 middle = neonTone(mix(tint, vec3(1.0), 0.35) * 2.2 * gain);
top = mix(tube, middle, (1.0 - x * x) * (0.55 + 0.45 * glint)) * topA;
topA *= 0.92;
}
return vec4(top + under * (1.0 - topA), topA + cover * (1.0 - topA));
}
#elif defined(MODE_AURA)
const float AURA_PERIOD = 64.0;
float auraNoise(vec2 q) {
vec2 i = floor(q), f = q - i;
vec2 u = f * f * (3.0 - 2.0 * f);
float y0 = mod(i.y, AURA_PERIOD), y1 = mod(i.y + 1.0, AURA_PERIOD);
float a = hash12(vec2(i.x, y0)), b = hash12(vec2(i.x + 1.0, y0));
float c = hash12(vec2(i.x, y1)), d = hash12(vec2(i.x + 1.0, y1));
return mix(mix(a, b, u.x), mix(c, d, u.x), u.y);
}
float auraScroll(float t, float rate) {
return mod(t * rate, AURA_PERIOD);
}
vec3 auraSat(vec3 c, float k) {
return max(mix(vec3(luma(c)), c, k), 0.0);
}
vec3 auraDeep(vec3 c) {
vec3 d = pow(max(c, vec3(0.0)), vec3(1.7));
float top = max(c.r, max(c.g, c.b));
return d * (top / max(max(d.r, max(d.g, d.b)), 0.001));
}
vec3 auraTone(vec3 v) {
float m = max(v.r, max(v.g, v.b));
return m > 0.0001 ? v * ((1.0 - exp(-m)) / m) : v;
}
void auraTint(vec4 field, out vec3 color, out vec3 accent) {
vec3 team = clamp(field.rgb / max(field.a, 0.000001), 0.0, 1.0);
bool teamColors = ModelViewMat[0].x > 0.5;
color = teamColors ? team : ColorModulator.rgb;
accent = teamColors ? mix(team, vec3(1.0), 0.35) : ModelViewMat[2].rgb;
float mate = 1.0 - smoothstep(0.06, 0.3, distance(team, MATE));
color = mix(color, MATE_COLOR, mate);
accent = mix(accent, MATE_ACCENT, mate);
}
vec3 auraEmbers(Esp e, vec2 pix, float zoom, float R, float L) {
vec2 cell = vec2(max(1.5 * R, 18.0 * e.scale), max(2.4 * R, 26.0 * e.scale));
float column = floor(pix.x / cell.x);
vec2 g = vec2(pix.x / cell.x, pix.y / cell.y - auraScroll(e.time, 0.42) + hash12(vec2(column, 3.7)));
vec2 id = floor(g);
vec2 h = hash22(vec2(id.x, mod(id.y, AURA_PERIOD)) + 7.31);
if (h.x > 0.3) return vec3(0.0);
float wob = 0.1 * sin(TAU * (fract(e.time * 0.21) + h.y));
vec2 center = vec2(0.3 + 0.4 * h.y + wob, 0.22 + 0.56 * fract(h.x * 17.7));
vec2 d = (g - id - center) * cell / vec2(1.0, 1.7);
float r = (1.0 + 0.6 * fract(h.y * 13.1)) * e.scale;
float q = dot(d, d) / (r * r);
if (q > 20.0) return vec3(0.0);
vec2 at = e.uv - (d * vec2(1.0, 1.7)) * zoom * e.texel;
vec4 low = fetchField(Sampler1, at - vec2(0.0, 0.45 * L * e.texel.y));
vec4 high = fetchField(Sampler1, at - vec2(0.0, 1.35 * L * e.texel.y));
float life = smoothstep(0.06, 0.5, max(low.a, 0.6 * high.a));
if (life <= 0.0) return vec3(0.0);
vec3 color, accent;
auraTint(low.a > 0.6 * high.a ? low : high, color, accent);
float twinkle = 0.6 + 0.4 * sin(TAU * (fract(e.time * 0.6) + h.x * 2.5));
return mix(auraSat(color, 1.35), vec3(1.0), 0.45) * (exp(-q) + 0.3 * exp(-q * 0.18)) * life * twinkle;
}
float auraBodyNoise(vec2 own, float t) {
float drift = auraNoise(vec2(own.x / 1.1, own.y / 3.0 - auraScroll(t, 0.6)));
float rise = auraNoise(vec2(own.x / 0.55 + 5.3, own.y / 1.5 - auraScroll(t, 1.1)));
return 0.66 * drift + 0.34 * rise;
}
vec4 auraFlameNoise(vec2 pix, float N, float t) {
float n1 = auraNoise(vec2(pix.x / (0.75 * N), pix.y / (1.8 * N) - auraScroll(t, 0.85)));
float n2 = auraNoise(vec2(pix.x / (0.36 * N) + 5.3, pix.y / (0.85 * N) - auraScroll(t, 1.6)));
float sway = auraNoise(vec2(pix.x / (2.4 * N) + 31.0, pix.y / (2.8 * N) - auraScroll(t, 0.45))) - 0.5;
float strand = auraNoise(vec2(pix.x / (0.22 * N) + 17.0, pix.y / (1.2 * N) - auraScroll(t, 2.1)));
float swell = 0.9 + 0.1 * sin(TAU * (fract(t * 0.16) + pix.x / (9.0 * N)));
return vec4(0.64 * n1 + 0.36 * n2, sway, strand, swell);
}
vec4 shade(Esp e) {
float R = max(e.glowRadius, 2.0 * e.scale);
float L = R * 3.6;
float N = max(R, 8.0 * e.scale);
bool flames = e.glowStrength > 0.0;
if (!e.near && !flames) return vec4(0.0);
float t = e.time;
vec3 sparks = vec3(0.0);
if (flames && !e.inside) {
for (int k = 0; k < 3; k++) {
if (e.sw[k] > 0.0) sparks += e.sw[k] * auraEmbers(e, e.sq[k] * e.scale, e.sz[k], R, L);
}
sparks *= 1.7 * min(e.glowStrength, 1.5);
}
if (!e.near) {
vec2 reachUv = L * e.texel;
float probe = texture(Sampler1, e.uv - vec2(0.0, 0.3 * reachUv.y)).a
+ texture(Sampler1, e.uv + vec2(-0.3, -0.75) * reachUv).a
+ texture(Sampler1, e.uv + vec2(0.3, -0.75) * reachUv).a;
if (probe < 0.003) return vec4(auraTone(sparks * e.brightness), 0.0);
}
vec3 base = auraSat(e.color, 1.35);
vec3 tip = auraSat(e.accent, 1.6);
vec3 light = sparks;
vec3 paint = vec3(0.0);
float cover = 0.0;
if (flames && !e.inside) {
vec4 fn = vec4(0.0);
for (int k = 0; k < 4; k++) {
if (e.sw[k] > 0.0) fn += e.sw[k] * auraFlameNoise(e.sq[k] * e.scale, N, t);
}
float n = fn.x, sway = fn.y, strand = fn.z, swell = fn.w;
float lift = L * swell * (0.12 + 0.88 * smoothstep(0.22, 0.82, n));
float lean = lift * 0.38;
vec4 left = fetchField(Sampler1, e.uv + vec2(sway * R - lean, -lift) * e.texel);
vec4 right = fetchField(Sampler1, e.uv + vec2(sway * R + lean, -lift) * e.texel);
vec4 low = fetchField(Sampler1, e.uv + vec2(sway * 0.4 * R, -lift * 0.42) * e.texel);
vec4 source = left.a > right.a ? left : right;
source = low.a > source.a ? low : source;
vec3 color, accent;
auraTint(source, color, accent);
float own = smoothstep(0.04, 0.2, e.glow);
base = mix(auraSat(color, 1.35), base, own);
tip = mix(auraSat(accent, 1.6), tip, own);
float outer = pow(smoothstep(0.0, 0.8, max(left.a, right.a)), 1.6);
float inner = smoothstep(0.12, 0.7, low.a);
float g = clamp(e.glow * 2.0, 0.0, 1.0);
float wisp = smoothstep(0.0, 0.32, g - 0.95 + 0.95 * n) * smoothstep(0.0, 0.25, e.glow);
outer = max(outer, wisp * 0.75);
float flame = clamp(outer * (0.6 + 0.4 * strand), 0.0, 1.0);
vec3 col = mix(tip, base, smoothstep(0.05, 0.75, inner * 0.7 + g * 0.6));
float k = min(e.glowStrength, 2.5);
light += col * flame * 1.3 * k + mix(base, tip, 0.35) * inner * 0.45 * k + base * g * g * 0.45 * k;
float coat = min(flame * 0.5 * k, 0.72);
paint = auraDeep(col) * 0.8 * coat;
cover = coat;
}
if (e.body && e.fill > 0.0) {
float rim = 1.0 - e.depth;
vec2 own = e.o / 16.0;
float rising = auraBodyNoise(own, t);
if (e.ow > 0.0) rising = mix(rising, auraBodyNoise(e.op / 16.0, t), e.ow);
float tongue = smoothstep(0.5, 0.92, rising);
float coat = e.fill * (0.62 + 0.3 * rim);
paint = mix(paint, auraDeep(base) * (0.32 + 0.22 * tongue), coat);
cover = mix(cover, 1.0, coat);
light += (base * pow(rim, 2.2) * 0.85 + mix(base, tip, 0.5) * tongue * (0.16 + 0.14 * rim)) * e.fill;
}
if (e.outline) {
float line = borderBand(e, 0.75 * e.scale, 0.75 * e.scale);
light += mix(base, tip, 0.4) * line * 1.5;
paint *= 1.0 - line;
cover = mix(cover, 1.0, line * 0.5);
paint += auraDeep(base) * line * 0.5;
}
return vec4(paint * min(e.brightness, 1.0) + auraTone(light * e.brightness), cover);
}
#elif defined(MODE_GALAXY)
float galaxyKernel(vec2 d, float r) {
float k = max(1.0 - dot(d, d) / (r * r), 0.0);
return k * k * k;
}
float galaxyTwinkle(vec2 h, float time, float rate) {
return 0.5 + 0.5 * sin(TAU * fract(time * rate * (0.6 + 0.8 * h.x) + h.y));
}
vec3 galaxyDeep(vec3 c) {
vec3 s = c * c * c;
s /= max(max(s.r, max(s.g, s.b)), 0.0001);
return s * clamp(pow(0.35 / max(luma(s), 0.01), 0.6), 0.5, 1.3);
}
vec3 galaxyShift(vec3 c, float turn) {
const vec3 k = vec3(0.57735);
float a = TAU * turn;
float cs = cos(a);
return max(c * cs + cross(k, c) * sin(a) + k * dot(k, c) * (1.0 - cs), 0.0);
}
vec3 galaxyStars(vec2 q, float cell, float density, float margin, float radius, float bright, float seed, float time, vec3 tint, float scale) {
vec2 g = q / cell;
vec2 id = floor(g);
float pick = hash12(id + seed);
if (pick > density) return vec3(0.0);
float w = pick / density;
vec2 h = hash22(id + seed + 41.7);
float m = margin / cell;
vec2 d = (g - id - m - (1.0 - 2.0 * m) * h) * cell;
float mag = bright * (0.3 + 0.7 * w * w);
float tw = 0.5 + 0.5 * galaxyTwinkle(h.yx, time, 0.45);
vec3 col = mix(vec3(1.0), tint, 0.45 * h.y);
return col * mag * tw * galaxyKernel(d, max(radius * (0.8 + 0.4 * w), 1.5 / scale));
}
vec3 galaxyFlares(vec2 q, float time, vec3 tint) {
const float cell = 60.0;
vec2 g = q / cell;
vec2 id = floor(g);
float pick = hash12(id + 7.3);
if (pick > 0.55) return vec3(0.0);
float w = pick / 0.55;
vec2 h = hash22(id + 93.1);
float m = 17.0 / cell;
vec2 d = (g - id - m - (1.0 - 2.0 * m) * h) * cell;
float tw = galaxyTwinkle(h, time, 0.35);
float len = (5.0 + 11.0 * w * w) * (0.75 + 0.25 * tw);
vec2 a = abs(d);
float rayX = exp(-a.y * a.y * 1.2) * pow(max(1.0 - a.x / len, 0.0), 2.0);
float rayY = exp(-a.x * a.x * 1.2) * pow(max(1.0 - a.y / len, 0.0), 2.0);
float core = galaxyKernel(d, 2.4 + 1.4 * w);
float halo = galaxyKernel(d, 7.0 + 5.0 * w) * 0.3;
vec3 col = mix(vec3(1.0), tint, 0.35 + 0.35 * h.x);
return (vec3(1.3) * core + col * ((rayX + rayY) * (0.5 + 0.6 * w) + halo)) * (0.6 + 0.4 * tw) * (0.6 + 0.6 * w);
}
vec3 galaxyMeteor(vec2 q, float time, vec3 tint) {
const float cell = 320.0;
vec2 id = floor(q / cell);
vec2 h = hash22(id + 3.7);
float period = 3.5 + 3.0 * h.x;
float clock = time / period + h.y;
float slot = floor(clock);
float phase = (clock - slot) * period / 0.8;
vec2 r = hash22(id * 1.31 + vec2(slot * 0.731, slot * 0.419) + 0.5);
if (r.x > 0.55 || phase > 1.0) return vec3(0.0);
float ang = mix(3.55, 4.25, r.y);
vec2 dir = vec2(cos(ang), sin(ang));
vec2 side = vec2(-dir.y, dir.x);
vec2 head = (id + 0.5) * cell + side * (r.x * 120.0 - 33.0) + dir * (phase * 180.0 - 90.0);
vec2 rel = q - head;
float along = dot(rel, dir), across = dot(rel, side);
float trail = clamp(-along / 80.0, 0.0, 1.0);
float width = mix(1.1, 0.55, trail);
float tail = along < 0.0 ? (1.0 - trail) * (1.0 - trail) : 0.0;
float streak = tail * exp(-across * across / (width * width));
float sheen = tail * exp(-across * across / 18.0);
float fade = sin(3.14159 * phase);
return (mix(tint, vec3(1.0), 0.7) * streak * 1.4 + tint * sheen * 0.25 + vec3(1.4) * galaxyKernel(rel, 3.2)) * fade;
}
vec3 galaxyNebula(vec2 p, float time, vec3 deepA, vec3 deepB, vec3 third, out float cloud) {
vec2 n = p * 6.5 + vec2(time * 0.02, -time * 0.012);
vec2 warp = vec2(fbm(n * 0.7 + vec2(3.1, 7.7)), noise(n * 1.3 + vec2(9.2, 1.4))) - 0.5;
float dens = fbm(n + warp * 2.2);
float ridge = 1.0 - abs(2.0 * fbm(n * 1.9 - warp * 1.5 + vec2(5.3, 2.1)) - 1.0);
cloud = smoothstep(0.38, 0.88, dens);
float wisp = pow(ridge, 5.0) * smoothstep(0.3, 0.65, dens);
float hueMix = smoothstep(0.25, 0.75, warp.x + 0.5);
vec3 body = mix(deepB, deepA, hueMix);
vec3 core = mix(third, mix(deepA, vec3(1.0), 0.45), smoothstep(0.65, 0.95, dens));
float lane = smoothstep(0.45, 0.6, ridge) * (1.0 - cloud);
float haze = noise(n * 0.3 + vec2(1.7, 4.3));
float peak = max(max(body.r, max(body.g, body.b)), 0.0001);
vec3 tint = body / peak;
float chroma = 1.0 - min(tint.r, min(tint.g, tint.b));
vec3 neb = tint * (0.04 + 0.11 * chroma + 0.16 * haze * haze) + deepB * 0.05 * dens
+ body * pow(cloud, 1.8) * 0.55
+ core * pow(cloud, 2.5) * 0.8
+ mix(deepA, vec3(1.0), 0.3) * wisp * 0.35;
return neb * (1.0 - 0.4 * lane);
}
vec3 galaxySpace(vec2 q, float sz, float oz, float time, vec3 deepA, vec3 deepB, vec3 third, vec3 color, vec3 accent) {
float cloud;
vec3 neb = galaxyNebula(q / 560.0, time, deepA, deepB, third, cloud);
vec3 stars = galaxyStars(q + vec2(time * 1.5, time * 0.4), 6.0, 0.30, 1.9, 1.7, 0.6, 1.0, time, accent, sz) * smoothstep(0.42, 0.75, oz)
+ galaxyStars(q + vec2(time * 3.0, time * 0.8), 17.0, 0.5, 4.5, 2.5, 1.1, 2.0, time, color, sz)
+ galaxyFlares(q + vec2(time * 4.5, time * 1.2), time, accent)
+ galaxyMeteor(q, time, color);
return neb + stars * (0.8 + 0.6 * cloud);
}
vec4 shade(Esp e) {
if (!e.near) return vec4(0.0);
vec3 deepA = galaxyDeep(e.color);
vec3 deepB = galaxyDeep(e.accent);
vec3 pair = mix(deepB, deepA, 0.3);
vec3 third = galaxyShift(pair, 0.09 * clamp((pair.b - pair.r) * 4.0, -1.0, 1.0) * (1.0 - e.mate));
vec3 hot = mix(e.color, vec3(1.0), 0.55);
vec2 q = e.o;
float sz = e.scale * e.oz;
vec2 sun = vec2(cos(TAU * fract(e.time * 0.015) + 2.2), sin(TAU * fract(e.time * 0.015) + 2.2));
float line = e.outline ? borderBand(e, 0.9 * e.scale, 0.55 * e.scale) : 0.0;
vec3 light = mix(deepB, vec3(1.0), 0.4) * line * 1.15;
vec3 paint = vec3(0.0);
float cover = 0.0;
if (e.body && e.fill > 0.0) {
cover = 1.0 - pow(1.0 - e.fill, 2.8);
vec3 space = galaxySpace(q, sz, e.oz, e.time, deepA, deepB, third, e.color, e.accent);
if (e.ow > 0.0) space = mix(space, galaxySpace(e.op, e.scale, 1.0, e.time, deepA, deepB, third, e.color, e.accent), e.ow);
vec2 stride = 2.0 * e.scale * e.texel;
vec2 grad = vec2(depthAt(e.uv + vec2(stride.x, 0.0)), depthAt(e.uv + vec2(0.0, stride.y))) - e.depth;
vec2 outward = -grad / max(length(grad), 0.12);
float lit = clamp(0.5 + 0.5 * dot(outward, sun), 0.0, 1.0);
paint = vec3(0.006, 0.007, 0.016) * cover;
float rim = 1.0 - e.depth;
vec3 atmo = deepA * (0.2 + 1.2 * lit * lit) * pow(rim, 1.1) + hot * (0.06 + 1.2 * lit * lit) * pow(rim, 3.0);
float seam = 1.0 - smoothstep(0.5, 1.5, e.seam);
light += (space + atmo + hot * seam * 0.6) * cover;
}
if (!e.inside && e.glowStrength > 0.0) {
float g = clamp(e.glow * 2.0, 0.0, 1.0);
float enclosed = smoothstep(0.6, 0.92, e.glow);
float hug = 1.0 - smoothstep(0.0, e.reach - 0.5, e.sd);
float halo = (0.5 * hug * hug + 0.22 * g * g * g) * (1.0 - 0.7 * enclosed);
light += mix(deepA, hot, 0.3) * halo * min(e.glowStrength, 2.0) * 0.55;
}
float rimCoat = line * 0.55;
paint = mix(paint, deepB * 0.3, rimCoat);
cover = mix(cover, 1.0, rimCoat);
return vec4(paint * min(e.brightness, 1.0) + tone(light * e.brightness), cover);
}
#elif defined(MODE_COMIC)
const vec2 COMIC_LIGHT = vec2(-0.6, 0.8);
float comicDots(vec2 q, float cell, float amount, float aa) {
vec2 r = vec2(q.x + q.y, q.y - q.x) * (0.70710678 / cell);
float d = length(fract(r) - 0.5) * cell;
float radius = sqrt(clamp(amount, 0.0, 1.0)) * cell * 0.72;
return amount <= 0.0 ? 0.0 : 1.0 - smoothstep(radius - aa, radius + aa, d);
}
vec3 comicPop(vec3 c) {
vec3 s = max(mix(vec3(luma(c)), c, 1.35), 0.0);
float top = max(s.r, max(s.g, s.b));
return s * mix(1.0, 0.92 / max(top, 0.001), 0.7);
}
vec4 shade(Esp e) {
if (!e.near) return vec4(0.0);
float s = e.scale;
float b = e.brightness;
vec3 base = comicPop(e.color) * min(b, 1.4);
vec3 pop = comicPop(e.accent) * min(b, 1.4);
vec3 ink = mix(vec3(0.035, 0.03, 0.05), comicPop(e.color) * 0.16, 0.5);
vec3 paint = vec3(0.0);
float cover = 0.0;
if (!e.inside && e.glowStrength > 0.0) {
float g = clamp(e.glow * 2.0, 0.0, 1.0);
float enclosed = smoothstep(0.6, 0.95, e.glow);
float ring = 0.5 + 0.5 * sin(TAU * (g * 2.2 + fract(e.time * 0.6)));
float amount = (pow(g, 1.4) * (0.55 + 0.45 * ring)) * min(e.glowStrength, 2.0) * 0.8 * (1.0 - 0.6 * enclosed);
float spot = 0.0;
for (int k = 0; k < 4; k++) {
if (e.sw[k] > 0.0) spot += e.sw[k] * comicDots(e.sq[k], 9.0, amount, 0.75 / (s * e.sz[k]));
}
float a = spot * 0.9 * smoothstep(0.0, 0.12, g);
paint = mix(pop, vec3(1.0), 0.12) * a;
cover = a;
}
if (e.body && e.fill > 0.0) {
float bevel = 0.0;
if (e.depth < 0.995) {
float toward = depthAt(e.uv + COMIC_LIGHT * e.texel * 3.0 * s);
bevel = clamp((e.depth - toward) * 3.5, -1.0, 1.0);
}
float lit = smoothstep(0.12, 0.2, bevel);
float dark = smoothstep(0.1, 0.18, -bevel);
vec3 col = mix(base, mix(base, vec3(1.0), 0.28), lit);
col = mix(col, base * 0.62, dark);
float dots = comicDots(e.o, 6.0, 0.1 + 0.55 * dark, 0.75 / (s * e.oz));
if (e.ow > 0.0) dots = mix(dots, comicDots(e.op, 6.0, 0.1 + 0.55 * dark, 0.75 / s), e.ow);
col = mix(col, base * 0.3, dots * 0.85);
float rimBand = 1.0 - smoothstep(0.35, 0.5, e.depth);
float stroke = noise(e.o / 26.0 + 3.1);
if (e.ow > 0.0) stroke = mix(stroke, noise(e.op / 26.0 + 3.1), e.ow);
float strokes = step(0.38, stroke);
float shine = smoothstep(0.42, 0.5, bevel) * rimBand * strokes;
col = mix(col, vec3(1.0), shine);
cover = 1.0 - pow(1.0 - e.fill, 2.0);
cover = max(cover, shine * 0.95);
paint = col * cover;
float seam = 1.0 - smoothstep(0.6, 1.4, e.seam);
paint = mix(paint, ink, seam * 0.85);
cover = mix(cover, 1.0, seam * 0.85);
}
if (e.outline) {
float frame = floor(e.time * 8.0);
vec2 jump = vec2(frame * 7.13, frame * 3.71);
float boil = -0.5;
for (int k = 0; k < 4; k++) {
if (e.sw[k] > 0.0) boil += e.sw[k] * noise(e.sq[k] / 18.0 + jump);
}
float outer = min((1.35 + 1.3 * boil) * s, e.reach - 0.75);
float inner = min(1.6 * s, e.reach - 0.75);
float line = smoothstep(-inner - 0.6, -inner + 0.6, e.sd) * (1.0 - smoothstep(outer - 0.6, outer + 0.6, e.sd));
paint = mix(paint, ink, line);
cover = mix(cover, 1.0, line);
}
return vec4(paint, cover);
}
#endif
void main() {
if (texture(Sampler2, screenUv).r > 0.0) discard;
Esp e = build();
vec4 c = shade(e);
if (c.a < 0.002 && max(c.r, max(c.g, c.b)) < 0.004) discard;
float grain = (fract(52.9829189 * fract(dot(gl_FragCoord.xy, vec2(0.06711056, 0.00583715)))) - 0.5) / 255.0;
fragColor = vec4(max(c.rgb + grain, 0.0), clamp(c.a, 0.0, 1.0));
}
