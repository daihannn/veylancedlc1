#version 330
#extension GL_ARB_separate_shader_objects : require
layout(std140) uniform Uniforms {
mat4 uInvProjection;
mat4 uProjection;
mat4 uViewRot;
vec4 uCamera;
vec4 uScreen;
vec4 uShapes[32];
};
uniform sampler2D Sampler0;
uniform sampler2D Sampler1;
layout(location = 0) in vec2 screenUv;
layout(location = 0) out vec4 fragColor;
float clipZ(float d) { return uScreen.z > 0.5 ? d : d * 2.0 - 1.0; }
bool isSky(float d) { return d <= 0.000001 || d >= 0.99999; }
vec3 viewPos(vec2 uv, float d) {
vec4 v = uInvProjection * vec4(uv * 2.0 - 1.0, clipZ(d), 1.0);
return v.xyz / max(abs(v.w), 0.00001);
}
bool project(vec3 world, out vec2 uv) {
vec3 view = transpose(mat3(uViewRot)) * (world - uCamera.xyz);
vec4 clip = uProjection * vec4(view, 1.0);
if (clip.w <= 0.0001) { uv = vec2(0.5); return false; }
uv = clip.xy / clip.w * 0.5 + 0.5;
return true;
}
float hash(vec3 p) {
p = fract(p * 0.3183099 + 0.1);
p *= 17.0;
return fract(p.x * p.y * p.z * (p.x + p.y + p.z));
}
float noise(vec3 p) {
vec3 i = floor(p), f = fract(p);
f = f * f * (3.0 - 2.0 * f);
return mix(mix(mix(hash(i), hash(i + vec3(1, 0, 0)), f.x), mix(hash(i + vec3(0, 1, 0)), hash(i + vec3(1, 1, 0)), f.x), f.y),
mix(mix(hash(i + vec3(0, 0, 1)), hash(i + vec3(1, 0, 1)), f.x), mix(hash(i + vec3(0, 1, 1)), hash(i + vec3(1, 1, 1)), f.x), f.y), f.z);
}
vec2 awayFrom(vec3 center, vec2 uv) {
vec2 c;
project(center, c);
vec2 aspect = vec2(uScreen.x / uScreen.y, 1.0);
vec2 d = (uv - c) * aspect;
float l = length(d);
return l > 0.0001 ? d / l / aspect : vec2(0.0);
}
float band(float d, float w) { return 1.0 - smoothstep(0.0, w, abs(d)); }
float angel(vec2 p, out float edge, out float lines) {
float top = 0.48 + 0.5 * pow(p.x, 0.6) - 0.3 * p.x * p.x;
float s = fract(p.x * 5.0);
float lobe = sqrt(max(1.0 - (2.0 * s - 1.0) * (2.0 * s - 1.0), 0.0)) * 0.075 * (1.0 - 0.5 * p.x);
float bottom = 0.1 + 0.58 * pow(p.x, 1.3) - lobe;
float d = min(min(top - p.y, p.y - bottom), (1.0 - p.x) * 0.6);
edge = band(d, 0.022);
float f = fract(p.x * 5.0 + (p.y - 0.3) * 0.8);
lines = band(f - 0.5, 0.035) * smoothstep(top, bottom, p.y) * 0.6
+ band(p.y - mix(bottom, top, 0.55), 0.012) * 0.5;
return d;
}
float demon(vec2 p, out float edge, out float lines) {
float top = 0.6 + 0.42 * p.x - 0.2 * p.x * p.x;
float k = p.x * 3.0;
float tips = 0.06 + 0.72 * pow(p.x, 1.2);
float arc = 0.16 * sin(fract(k) * 3.14159) * (1.0 - 0.55 * p.x);
float bottom = tips + arc;
float d = min(min(top - p.y, p.y - bottom), (1.0 - p.x) * 2.0);
edge = band(d, 0.02);
vec2 wrist = vec2(0.3, 0.75);
lines = 0.0;
for (int i = 1; i <= 3; i++) {
vec2 t = vec2(float(i) / 3.0, 0.06 + 0.72 * pow(float(i) / 3.0, 1.2));
vec2 ab = t - wrist, ap = p - wrist;
float h = clamp(dot(ap, ab) / dot(ab, ab), 0.0, 1.0);
lines = max(lines, band(length(ap - ab * h), 0.014));
}
return d;
}
float butterfly(vec2 p, out float edge, out float lines) {
vec2 a = (p - vec2(0.5, 0.66)) / vec2(0.48, 0.32);
vec2 b = (p - vec2(0.36, 0.24)) / vec2(0.33, 0.23);
float da = 1.0 - length(a), db = 1.0 - length(b);
float d = max(da * 0.32, db * 0.24);
edge = band(d, 0.02);
vec2 eye = (p - vec2(0.62, 0.7)) / vec2(0.09, 0.07);
lines = band(length(eye) - 1.0, 0.25) + (1.0 - smoothstep(0.0, 0.6, length(eye))) * 0.6;
lines += band(da - 0.12, 0.03) * step(0.0, da) + band(db - 0.12, 0.04) * step(0.0, db);
return d;
}
vec3 sampleBlur(vec2 uv, float radius) {
if (radius < 0.0005) return texture(Sampler0, uv).rgb;
vec3 sum = texture(Sampler0, uv).rgb;
float weight = 1.0;
vec2 aspect = vec2(uScreen.y / uScreen.x, 1.0);
for (int i = 0; i < 12; i++) {
float a = float(i) * 2.39996;
float r = sqrt((float(i) + 0.5) / 12.0) * radius;
vec2 o = vec2(cos(a), sin(a)) * r * aspect;
float w = 1.0 - float(i) / 14.0;
sum += texture(Sampler0, uv + o).rgb * w;
weight += w;
}
return sum / weight;
}
void main() {
vec2 uv = screenUv;
float depth = texture(Sampler1, uv).r;
bool sky = isSky(depth);
vec3 world = uCamera.xyz + (uViewRot * vec4(viewPos(uv, depth), 0.0)).xyz;
float time = uCamera.w;
vec2 offset = vec2(0.0);
float blur = 0.0, fringe = 0.0, light = 0.0;
float wingCover = 0.0, wingBlur = 0.0, wingTintWeight = 0.0;
vec3 wingTint = vec3(0.0), wingGlow = vec3(0.0);
int count = int(uScreen.w + 0.5);
for (int i = 0; i < 8; i++) {
if (i >= count) break;
vec4 a = uShapes[i * 4], b = uShapes[i * 4 + 1], c = uShapes[i * 4 + 2], e = uShapes[i * 4 + 3];
int type = int(a.x + 0.5);
float strength = a.y;
if (type == 1) {
if (sky) continue;
float d = length(world.xz - b.xz) - b.w;
float near = 1.0 - smoothstep(0.6, 2.2, abs(world.y - b.y));
float x = d / max(c.w, 0.01);
float k = x * exp(-x * x) * near;
offset += awayFrom(b.xyz, uv) * k * strength * 0.035;
fringe += abs(k) * strength;
light += exp(-x * x * 2.0) * near * strength * 0.06 * a.w;
} else if (type == 2) {
float dist = sky ? 1e4 : length(world - b.xyz);
float x = (dist - b.w) / max(c.w, 0.01);
float k = exp(-x * x);
float onScreen = clamp(b.w / max(length(b.xyz - uCamera.xyz), 0.5), 0.0, 2.0);
offset += awayFrom(b.xyz, uv) * x * k * strength * 0.048 * onScreen;
fringe += k * strength * 0.5;
float inside = 1.0 - smoothstep(b.w - c.w, b.w, dist);
blur = max(blur, inside * a.z);
light += k * strength * 0.05;
} else if (type == 4) {
vec3 out3 = c.xyz, up3 = e.xyz;
float width = c.w, bottom = b.w, style = floor(e.w / 100.0 + 0.0001), top = e.w - style * 100.0;
vec3 n = normalize(cross(out3, up3));
vec3 ray = sky ? normalize((uViewRot * vec4(viewPos(uv, 0.5), 0.0)).xyz) : normalize(world - uCamera.xyz);
float denom = dot(ray, n);
if (abs(denom) < 1e-4) continue;
float hit = dot(b.xyz - uCamera.xyz, n) / denom;
if (hit <= 0.05) continue;
if (!sky && length(world - uCamera.xyz) < hit - 0.02) continue;
vec3 rel = uCamera.xyz + ray * hit - b.xyz;
vec2 q = vec2(dot(rel, out3) / max(width, 0.001), (dot(rel, up3) - bottom) / max(top - bottom, 0.001));
if (q.x < 0.0 || q.x > 1.0 || q.y < 0.0 || q.y > 1.0) continue;
float edgeW, linesW, dW;
if (style < 1.5) dW = angel(q, edgeW, linesW);
else if (style < 2.5) dW = demon(q, edgeW, linesW);
else dW = butterfly(q, edgeW, linesW);
float insideW = smoothstep(-0.006, 0.006, dW) * a.y;
if (insideW < 0.002 && edgeW * a.y < 0.002) continue;
float rgbPacked = a.w;
vec3 tint = vec3(floor(rgbPacked / 65536.0), mod(floor(rgbPacked / 256.0), 256.0), mod(rgbPacked, 256.0)) / 255.0;
wingCover = max(wingCover, insideW);
wingBlur = max(wingBlur, a.z);
bool neon = style > 0.5 && style < 1.5;
float fade = neon ? 0.08 : mix(0.18, 0.38, smoothstep(0.0, 1.0, q.y)) * (1.0 - 0.35 * q.x);
vec3 look = mix(tint, vec3(1.0), 0.15 + 0.2 * q.y);
wingTint += insideW * (look * fade + mix(tint, vec3(1.0), 0.6) * edgeW * (neon ? 1.2 : 0.7)
+ vec3(1.0) * linesW * (neon ? 0.5 : 0.18));
wingTintWeight = max(wingTintWeight, insideW * fade);
wingGlow += (neon ? exp(-abs(dW) / 0.03) * 0.5 : 0.0) * a.y * tint;
} else if (type == 3) {
vec3 lo = b.xyz - 0.004, hi = c.xyz + 0.004;
vec3 surface = world;
if (e.w > 0.5) {
vec3 ray = normalize((uViewRot * vec4(viewPos(uv, 0.5), 0.0)).xyz);
vec3 inv = 1.0 / (abs(ray) + 1e-6) * sign(ray + 1e-9);
vec3 t0 = (lo - uCamera.xyz) * inv, t1 = (hi - uCamera.xyz) * inv;
vec3 tMin = min(t0, t1), tMax = max(t0, t1);
float enter = max(max(tMin.x, tMin.y), tMin.z), leave = min(min(tMax.x, tMax.y), tMax.z);
if (leave < max(enter, 0.0)) continue;
surface = uCamera.xyz + ray * max(enter, 0.0);
surface = clamp(surface, lo, hi);
} else {
if (sky) continue;
if (any(lessThan(world, lo)) || any(greaterThan(world, hi))) continue;
}
vec3 edge = min(surface - lo, hi - surface);
float soft = smoothstep(0.0, 0.12, min(min(max(edge.x, edge.y), max(edge.y, edge.z)), max(edge.x, edge.z)));
vec3 q = surface * 3.0;
vec2 wave = vec2(noise(q + vec3(time * 0.9, 0.0, time * 0.6)), noise(q.zyx + vec3(0.0, time * 0.8, time * 0.5))) - 0.5;
offset += wave * strength * 0.03 * (0.4 + 0.6 * soft);
blur = max(blur, a.z * (0.5 + 0.5 * soft));
fringe += strength * 0.5;
}
}
if (dot(offset, offset) < 1e-10 && blur < 0.0005 && light < 0.001 && wingCover < 0.002 && dot(wingGlow, wingGlow) < 1e-6) discard;
vec2 at = clamp(uv + offset, vec2(0.001), vec2(0.999));
vec3 color;
float spread = min(fringe, 1.5) * 0.35;
if (spread > 0.01) {
vec2 sideways = offset * spread;
color = vec3(sampleBlur(at + sideways, blur * 0.012).r, sampleBlur(at, blur * 0.012).g, sampleBlur(at - sideways, blur * 0.012).b);
} else {
color = sampleBlur(at, blur * 0.012);
}
color += vec3(light);
if (wingCover > 0.002) {
vec3 frosted = sampleBlur(at, 0.012 + 0.02 * wingBlur) * 0.92 + 0.04;
vec3 glass = frosted * (1.0 - wingTintWeight) + wingTint;
color = mix(color, glass, wingCover);
}
color += wingGlow;
fragColor = vec4(color, 1.0);
}
